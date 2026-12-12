
import java.math.BigDecimal;
import java.util.*;
import java.util.function.*;

public class Sistema {
    private final Servico entrada;
    private final List<Pessoa> pessoas = new ArrayList<>();
    private final List<Categoria> categorias = new ArrayList<>();
    private final List<ItemCardapio> cardapio = new ArrayList<>();
    private final List<Pedido> pedidos = new ArrayList<>();
    private final List<Pagamento> pagamentos = new ArrayList<>();
    private final Set<String> nomesCategorias = new HashSet<>();


    // Um contador único gera IDs para clientes e funcionários.
    private int proximaPessoa = 1, proximaCategoria = 1;
    private int proximoItem = 1, proximoPedido = 1, proximoPagamento = 1;

    public Sistema(Servico entrada) {

        this.entrada = entrada;
        // categorias fixadas.
        Categoria l = new Categoria(proximaCategoria++, "Lanches");
        Categoria b = new Categoria(proximaCategoria++, "Bebidas");
        Categoria s = new Categoria(proximaCategoria++, "Sobremesas");
        categorias.addAll(Arrays.asList(l, b, s));

        for (Categoria c : categorias)
            nomesCategorias.add(chave(c.getNome()));

        // pedido fixado.
        // Item inicial do cardápio para testar o sistema.
        cardapio.add(new Hamburguer(proximoItem++, "Hambúrguer clássico", new BigDecimal("15.90"), l));
    }

    private String chave(String n) {
        return n.trim().toLowerCase(Locale.ROOT);
    }

    private <T> T buscar(List<T> lista, int id, Function<T, Integer> getId) {

        for (T x : lista)
            if (getId.apply(x) == id)
                return x;
        return null;
    }

    private <T> void listar(List<T> lista, String vazio, Consumer<T> exibir) {

        if (lista.isEmpty())
            System.out.println(vazio);

        for (T x : lista)
            exibir.accept(x);
    }

    private Pessoa pessoa(int id) {
        return buscar(pessoas, id, Pessoa::getIdPessoa);
    }

    private Categoria categoria(int id) {
        return buscar(categorias, id, Categoria::getIdCategoria);
    }

    private ItemCardapio item(int id) {
        return buscar(cardapio, id, ItemCardapio::getIdItem);
    }

    private Pedido pedido(int id) {
        return buscar(pedidos, id, Pedido::getIdPedido);
    }

    private Pagamento pagamento(int id) {
        return buscar(pagamentos, id, Pagamento::getIdPagamento);
    }

    private Cliente cliente(int id) {
        Pessoa p = pessoa(id);
        return p instanceof Cliente ? (Cliente) p : null;
    }

    public void cadastrarPessoa() {
        int t = entrada.lerInteiro("1 - Cliente | 2 - Funcionário: ");
        if (t != 1 && t != 2)
            throw new RegraNegocioException("Tipo inválido.");

        String nome = entrada.lerTexto("Nome: ");

        Pessoa p = t == 1
                ? new Cliente(proximaPessoa, nome)
                : new Funcionario(proximaPessoa, nome);

        pessoas.add(p);
        // outra forma de criar o objeto Pessoa,
        // é a mesma coisa que : Pessoa p; if (t == 1) p = new Cliente(proximaPessoa,nome); else p = new Funcionario(proximaPessoa, nome);

        System.out.println("Pessoa cadastrada. ID: " + proximaPessoa++);
    }

    public void listarPessoas() {
        listar(pessoas, "Nenhuma pessoa cadastrada.", Pessoa::exibirDados);
    }

    public void buscarPessoa() {
        Pessoa p = pessoa(entrada.lerPositivo("ID da pessoa: "));

        if (p == null)
            System.out.println("Pessoa não encontrada.");
        else
            p.exibirDados();
    }

    public void removerPessoa() {
        Pessoa p = pessoa(entrada.lerPositivo("ID da pessoa: "));

        if (p == null)
            throw new RegraNegocioException("Pessoa não encontrada.");

        if (p instanceof Cliente)

            for (Pedido x : pedidos)

                if (x.getCliente().getIdCliente() == p.getIdPessoa())
                    throw new RegraNegocioException("Cliente possui pedidos.");
        pessoas.remove(p);
        System.out.println("Pessoa removida.");
    }

    public void cadastrarCategoria() {
        String n = entrada.lerTexto("Nome da categoria: ");

        if (!nomesCategorias.add(chave(n)))
            throw new RegraNegocioException("Categoria já cadastrada.");

        Categoria c = new Categoria(proximaCategoria++, n);

        categorias.add(c);

        System.out.println("Categoria cadastrada. ID: " + c.getIdCategoria());
    }

    public void listarCategorias() {
        listar(categorias, "Nenhuma categoria.", Categoria::exibirDados);
    }

    public void buscarCategoria() {
        Categoria c = categoria(entrada.lerPositivo("ID da categoria: "));

        if (c == null)
            System.out.println("Categoria não encontrada.");
        else
            c.exibirDados();
    }

    public void removerCategoria() {
        Categoria c = categoria(entrada.lerPositivo("ID da categoria: "));
        if (c == null)
            throw new RegraNegocioException("Categoria não encontrada.");

        for (ItemCardapio i : cardapio)
            if (i.getCategoria().getIdCategoria() == c.getIdCategoria())
                throw new RegraNegocioException("Remova os itens desta categoria primeiro.");
        categorias.remove(c);
        nomesCategorias.remove(chave(c.getNome()));
        System.out.println("Categoria removida.");
    }

    public void cadastrarItem() {

        if (categorias.isEmpty())
            throw new RegraNegocioException("Cadastre uma categoria primeiro.");

        int t = entrada.lerInteiro("1 Hambúrguer | 2 Bebida: ");

        if (t != 1 && t != 2)
            throw new RegraNegocioException("Tipo inválido.");

        String n = entrada.lerTexto("Nome do item: ");

        BigDecimal preco = entrada.lerPreco("Preço: ");

        listarCategorias();

        Categoria c = categoria(entrada.lerPositivo("ID da categoria: "));

        if (c == null)
            throw new RegraNegocioException("Categoria não encontrada.");

        ItemCardapio i = t == 1 ? new Hamburguer(proximoItem, n, preco, c) : new Bebida(proximoItem, n, preco, c);
        cardapio.add(i);
        System.out.println("Item cadastrado. ID: " + proximoItem++);
    }

    public void listarItens() {
        listar(cardapio, "Cardápio vazio.", ItemCardapio::exibirDados);
    }

    public void buscarItem() {
        ItemCardapio i = item(entrada.lerPositivo("ID do item: "));
        if (i == null)
            System.out.println("Item não encontrado.");
        else
            i.exibirDados();
    }

    public void removerItem() {
        ItemCardapio i = item(entrada.lerPositivo("ID do item: "));
        if (i == null)
            throw new RegraNegocioException("Item não encontrado.");

        // percorre os pedidos e seus itens para verificar se o item a ser removido
        // consta em algum pedido
        for (Pedido p : pedidos)
            for (PedidoItem x : p.getItens())

                if (x.getItem().getIdItem() == i.getIdItem())
                    throw new RegraNegocioException("Item consta em pedido. Não pode ser removido.");
        cardapio.remove(i);
        System.out.println("Item removido.");
    }

    public void criarPedido() {
        if (cardapio.isEmpty())
            throw new RegraNegocioException("Cardápio vazio.");

        Cliente c = cliente(entrada.lerPositivo("ID do cliente: "));

        if (c == null)
            throw new RegraNegocioException("Cliente não encontrado.");
        Pedido p = new Pedido(proximoPedido, c);

        while (true) {
            listarItens();
            int id = entrada.lerInteiro("ID do item (0 para concluir): ");
            if (id == 0)
                break;
            ItemCardapio i = item(id);
            if (i == null) {
                System.out.println("Item não encontrado.");
                continue;
            }

            p.adicionarItem(i, entrada.lerPositivo("Quantidade: "));
        }
        if (p.getItens().isEmpty()) {
            System.out.println("Pedido vazio descartado.");
            return;
        }

        pedidos.add(p);
        System.out.println("Pedido criado. ID: " + proximoPedido++);
        p.exibirDados();
    }

    public void listarPedidos() {
        listar(pedidos, "Nenhum pedido.", Pedido::exibirDados);
    }

    public void buscarPedido() {
        Pedido p = pedido(entrada.lerPositivo("ID do pedido: "));
        if (p == null)
            System.out.println("Pedido não encontrado.");
        else
            p.exibirDados();
    }

    public void removerPedido() {
        Pedido p = pedido(entrada.lerPositivo("ID do pedido: "));
        if (p == null)
            throw new RegraNegocioException("Pedido não encontrado.");

        if (!p.getStatus().equals("ABERTO"))
            throw new RegraNegocioException("Pedido pago não pode ser removido.");
        pedidos.remove(p);
        System.out.println("Pedido removido.");
    }

    public void pagarPedido() {

        Pedido p = pedido(entrada.lerPositivo("ID do pedido: "));

        if (p == null)
            throw new RegraNegocioException("Pedido não encontrado.");

        if (p.getStatus().equals("PAGO"))
            throw new RegraNegocioException("Pedido já pago.");
        Pagamento pg = new Pagamento(proximoPagamento++, p, entrada.lerTexto("Forma de pagamento: "));
        p.marcarPago();
        pagamentos.add(pg);
        pg.exibirDados();
    }

    public void listarPagamentos() {
        listar(pagamentos, "Nenhum pagamento.", Pagamento::exibirDados);
    }

    public void buscarPagamento() {
        Pagamento p = pagamento(entrada.lerPositivo("ID do pagamento: "));

        if (p == null)
            System.out.println("Pagamento não encontrado.");
        else
            p.exibirDados();
    }
}
