import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Transforma os objetos das nossas classes em JSON, o formato de texto que o site entende.
 * Exemplo: um Cliente vira  {"id": 1, "nome": "Ana Silva", "tipo": "Cliente"}
 */
public class Json {

    // Coloca aspas no texto e trata caracteres especiais
    public static String texto(String valor) {
        if (valor == null) {
            return "null";
        }
        String limpo = valor.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ").replace("\r", " ");
        return "\"" + limpo + "\"";
    }

    public static String dinheiro(BigDecimal valor) {
        return valor.setScale(2).toPlainString();
    }

    public static String pessoa(Pessoa pessoa) {
        // POLIMORFISMO: a mesma variável Pessoa pode ser um Cliente ou um Funcionario
        String tipo = (pessoa instanceof Cliente) ? "Cliente" : "Funcionário";
        return "{\"id\": " + pessoa.getIdPessoa()
                + ", \"nome\": " + texto(pessoa.getNome())
                + ", \"tipo\": " + texto(tipo) + "}";
    }

    public static String categoria(Categoria categoria) {
        return "{\"id\": " + categoria.getIdCategoria() + ", \"nome\": " + texto(categoria.getNome()) + "}";
    }

    public static String item(ItemCardapio item) {
        // getTipo() é abstrato em ItemCardapio: Hamburguer responde "Hambúrguer", Bebida responde "Bebida"
        return "{\"id\": " + item.getIdItem()
                + ", \"nome\": " + texto(item.getNome())
                + ", \"preco\": " + dinheiro(item.getPreco())
                + ", \"tipo\": " + texto(item.getTipo())
                + ", \"idCategoria\": " + item.getCategoria().getIdCategoria()
                + ", \"categoria\": " + texto(item.getCategoria().getNome()) + "}";
    }

    public static String pedido(PedidoGravado gravado) {
        Pedido pedido = gravado.getPedido();

        List<String> linhas = new ArrayList<>();
        for (PedidoItem linha : pedido.getItens()) {
            linhas.add("{\"nome\": " + texto(linha.getItem().getNome())
                    + ", \"quantidade\": " + linha.getQuantidade()
                    + ", \"precoUnitario\": " + dinheiro(linha.getPrecoUnitario())
                    + ", \"subtotal\": " + dinheiro(linha.calcularSubtotal()) + "}");
        }

        return "{\"id\": " + pedido.getIdPedido()
                + ", \"cliente\": " + texto(pedido.getCliente().getNome())
                + ", \"idCliente\": " + pedido.getCliente().getIdCliente()
                + ", \"dataHora\": " + texto(gravado.getDataHora())
                + ", \"status\": " + texto(pedido.getStatus())
                + ", \"total\": " + dinheiro(pedido.calcularTotal())
                + ", \"itens\": [" + String.join(", ", linhas) + "]}";
    }

    public static String pagamento(PagamentoGravado gravado) {
        Pagamento pagamento = gravado.getPagamento();
        return "{\"id\": " + pagamento.getIdPagamento()
                + ", \"idPedido\": " + pagamento.getPedido().getIdPedido()
                + ", \"cliente\": " + texto(pagamento.getPedido().getCliente().getNome())
                + ", \"valor\": " + dinheiro(pagamento.getValor())
                + ", \"forma\": " + texto(pagamento.getForma())
                + ", \"dataHora\": " + texto(gravado.getDataHora()) + "}";
    }

    // Junta vários textos JSON numa lista: [ ..., ... ]
    public static String lista(List<String> itens) {
        return "[" + String.join(", ", itens) + "]";
    }
}
