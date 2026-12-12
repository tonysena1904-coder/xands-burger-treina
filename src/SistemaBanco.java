import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

/**
 * O "Sistema" da versão com banco de dados.
 *
 * Tem as MESMAS regras da classe Sistema (a do menu no Terminal), mas:
 *   - em vez de ler do teclado (Scanner), recebe os dados do site;
 *   - em vez de guardar em listas na memória, grava no MySQL pelos DAOs.
 *
 * As validações das nossas classes continuam valendo: os construtores de
 * Cliente, Categoria, Hamburguer, Pedido, Pagamento... é que conferem os dados.
 */
public class SistemaBanco {

    private final PessoaDAO pessoaDAO = new PessoaDAO();
    private final CategoriaDAO categoriaDAO = new CategoriaDAO();
    private final ItemCardapioDAO itemDAO = new ItemCardapioDAO();
    private final PedidoDAO pedidoDAO = new PedidoDAO();
    private final PagamentoDAO pagamentoDAO = new PagamentoDAO();

    // ===================== PESSOAS =====================

    public List<Pessoa> listarPessoas() throws SQLException {
        return pessoaDAO.listar();
    }

    // tipo 1 = Cliente, tipo 2 = Funcionário (igual ao menu do Terminal)
    public Pessoa cadastrarPessoa(int tipo, String nome) throws SQLException {
        if (tipo != 1 && tipo != 2) {
            throw new RegraNegocioException("Tipo inválido.");
        }
        int id = pessoaDAO.proximoId();

        Pessoa pessoa;
        if (tipo == 1) {
            pessoa = new Cliente(id, nome);        // o construtor valida o nome
        } else {
            pessoa = new Funcionario(id, nome);
        }
        pessoaDAO.inserir(pessoa);
        return pessoa;
    }

    public void removerPessoa(int id) throws SQLException {
        Pessoa pessoa = pessoaDAO.buscar(id);
        if (pessoa == null) {
            throw new RegraNegocioException("Pessoa não encontrada.");
        }
        if (pessoa instanceof Cliente && pessoaDAO.clienteTemPedidos(id)) {
            throw new RegraNegocioException("Cliente possui pedidos.");
        }
        pessoaDAO.remover(id);
    }

    // ===================== CATEGORIAS =====================

    public List<Categoria> listarCategorias() throws SQLException {
        return categoriaDAO.listar();
    }

    public Categoria cadastrarCategoria(String nome) throws SQLException {
        if (nome != null && categoriaDAO.existeNome(nome)) {
            throw new RegraNegocioException("Categoria já cadastrada.");
        }
        Categoria categoria = new Categoria(categoriaDAO.proximoId(), nome);
        categoriaDAO.inserir(categoria);
        return categoria;
    }

    public void removerCategoria(int id) throws SQLException {
        if (categoriaDAO.buscar(id) == null) {
            throw new RegraNegocioException("Categoria não encontrada.");
        }
        if (categoriaDAO.temItens(id)) {
            throw new RegraNegocioException("Remova os itens desta categoria primeiro.");
        }
        categoriaDAO.remover(id);
    }

    // ===================== CARDÁPIO =====================

    public List<ItemCardapio> listarItens() throws SQLException {
        return itemDAO.listar();
    }

    // tipo 1 = Hambúrguer, tipo 2 = Bebida
    public ItemCardapio cadastrarItem(int tipo, String nome, String precoTexto, int idCategoria) throws SQLException {
        if (tipo != 1 && tipo != 2) {
            throw new RegraNegocioException("Tipo inválido.");
        }
        BigDecimal preco = lerPreco(precoTexto);

        Categoria categoria = categoriaDAO.buscar(idCategoria);
        if (categoria == null) {
            throw new RegraNegocioException("Categoria não encontrada.");
        }

        int id = itemDAO.proximoId();
        ItemCardapio item;
        if (tipo == 1) {
            item = new Hamburguer(id, nome, preco, categoria);   // o construtor valida nome e preço
        } else {
            item = new Bebida(id, nome, preco, categoria);
        }
        itemDAO.inserir(item);
        return item;
    }

    public void removerItem(int id) throws SQLException {
        if (itemDAO.buscar(id) == null) {
            throw new RegraNegocioException("Item não encontrado.");
        }
        if (itemDAO.estaEmPedido(id)) {
            throw new RegraNegocioException("Item consta em pedido. Não pode ser removido.");
        }
        itemDAO.remover(id);
    }

    // Mesmo jeito do Servico.lerPreco(): aceita vírgula e no máximo 2 casas decimais
    private BigDecimal lerPreco(String texto) {
        try {
            BigDecimal valor = new BigDecimal(texto.trim().replace(',', '.'));
            if (valor.signum() >= 0 && valor.scale() <= 2 && valor.precision() - valor.scale() <= 8) {
                return valor;
            }
        } catch (NumberFormatException | NullPointerException erro) {
            // cai na mensagem abaixo
        }
        throw new RegraNegocioException("Preço inválido. Use até duas casas decimais.");
    }

    // ===================== PEDIDOS =====================

    public List<PedidoGravado> listarPedidos() throws SQLException {
        return pedidoDAO.listar();
    }

    // O site manda os itens assim: "idItem:quantidade,idItem:quantidade"
    // Exemplo: "2:1,5:2"  =  1 X-Bacon e 2 Refrigerantes
    public Pedido criarPedido(int idCliente, String itensTexto) throws SQLException {
        if (itemDAO.listar().isEmpty()) {
            throw new RegraNegocioException("Cardápio vazio.");
        }
        Cliente cliente = pessoaDAO.buscarCliente(idCliente);
        if (cliente == null) {
            throw new RegraNegocioException("Cliente não encontrado.");
        }

        Pedido pedido = new Pedido(pedidoDAO.proximoId(), cliente);

        if (itensTexto != null && !itensTexto.isBlank()) {
            for (String parte : itensTexto.split(",")) {
                String[] numeros = parte.split(":");
                int idItem = Integer.parseInt(numeros[0].trim());
                int quantidade = Integer.parseInt(numeros[1].trim());

                ItemCardapio item = itemDAO.buscar(idItem);
                if (item == null) {
                    throw new RegraNegocioException("Item não encontrado.");
                }
                pedido.adicionarItem(item, quantidade);   // regra da classe Pedido
            }
        }

        if (pedido.getItens().isEmpty()) {
            throw new RegraNegocioException("Pedido vazio. Escolha pelo menos um item.");
        }
        pedidoDAO.inserir(pedido);
        return pedido;
    }

    public void removerPedido(int id) throws SQLException {
        PedidoGravado gravado = pedidoDAO.buscar(id);
        if (gravado == null) {
            throw new RegraNegocioException("Pedido não encontrado.");
        }
        if (!gravado.getPedido().getStatus().equals("ABERTO")) {
            throw new RegraNegocioException("Pedido pago não pode ser removido.");
        }
        pedidoDAO.remover(id);
    }

    // ===================== PAGAMENTOS =====================

    public List<PagamentoGravado> listarPagamentos() throws SQLException {
        return pagamentoDAO.listar();
    }

    public Pagamento pagarPedido(int idPedido, String forma) throws SQLException {
        PedidoGravado gravado = pedidoDAO.buscar(idPedido);
        if (gravado == null) {
            throw new RegraNegocioException("Pedido não encontrado.");
        }
        Pedido pedido = gravado.getPedido();
        if (pedido.getStatus().equals("PAGO")) {
            throw new RegraNegocioException("Pedido já pago.");
        }

        Pagamento pagamento = new Pagamento(pagamentoDAO.proximoId(), pedido, forma);  // calcula o valor
        pedido.marcarPago();
        pagamentoDAO.inserir(pagamento);
        return pagamento;
    }
}
