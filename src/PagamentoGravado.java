/**
 * Um Pagamento lido do banco, junto com a data e hora em que foi registrado.
 * Mesmo motivo do PedidoGravado: a classe Pagamento sempre usa a hora atual.
 */
public class PagamentoGravado {

    private final Pagamento pagamento;
    private final String dataHora;

    public PagamentoGravado(Pagamento pagamento, String dataHora) {
        this.pagamento = pagamento;
        this.dataHora = dataHora;
    }

    public Pagamento getPagamento() {
        return pagamento;
    }

    public String getDataHora() {
        return dataHora;
    }
}
