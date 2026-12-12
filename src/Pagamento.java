import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Pagamento {
    private final int idPagamento;
    private final Pedido pedido;
    private final BigDecimal valor;
    private final String forma;
    private final LocalDateTime dataHora;

    public Pagamento(int idPagamento, Pedido pedido, String forma){
        if (idPagamento <= 0 || pedido == null || pedido.getItens().isEmpty())
            throw new IllegalArgumentException("Pagamento precisa de pedido com itens.");

        if (forma == null || forma.isBlank()) 
            throw new IllegalArgumentException("Forma de pagamento obrigatória.");

        this.idPagamento = idPagamento;
        this.pedido = pedido;
        this.valor = pedido.calcularTotal();
        this.forma = forma.trim();
        this.dataHora = LocalDateTime.now();
    }

    public int getIdPagamento(){
        return idPagamento; 
    }

    public Pedido getPedido(){ 
        return pedido; 
    }

    public BigDecimal getValor(){ 
        return valor; 
    }

    public String getForma(){ 
        return forma; 
    }

    public LocalDateTime getDataHora(){ 
        return dataHora; 
    }

    public void exibirDados() {
        System.out.println("Pagamento " + idPagamento + " | Pedido: " + pedido.getIdPedido()
                + " | " + forma + " | R$ " + valor.setScale(2) + " | " + dataHora);
    }
}
