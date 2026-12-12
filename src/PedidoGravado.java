/**
 * Um Pedido lido do banco, junto com a data e hora em que foi gravado.
 *
 * Por que esta classe existe? A classe Pedido (feita em POO) sempre usa a hora
 * atual (LocalDateTime.now()) e não tem como receber outra data. Para não mudar
 * a classe Pedido, guardamos aqui a data que veio do banco.
 */
public class PedidoGravado {

    private final Pedido pedido;
    private final String dataHora;

    public PedidoGravado(Pedido pedido, String dataHora) {
        this.pedido = pedido;
        this.dataHora = dataHora;
    }

    public Pedido getPedido() {
        return pedido;
    }

    public String getDataHora() {
        return dataHora;
    }
}
