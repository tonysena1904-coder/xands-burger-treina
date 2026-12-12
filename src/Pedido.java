import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Pedido {
    private final int idPedido;
    private final Cliente cliente;
    private final LocalDateTime dataHora;
    private final List<PedidoItem> itens = new ArrayList<>();
    private String status = "ABERTO";

    public Pedido(int idPedido, Cliente cliente){
        if (idPedido <= 0 || cliente == null)
            throw new IllegalArgumentException("Pedido precisa de ID e cliente.");

        this.idPedido = idPedido;
        this.cliente = cliente;
        this.dataHora = LocalDateTime.now();
    }

    public int getIdPedido(){
        return idPedido; 
    }

    public Cliente getCliente(){ 
        return cliente; 
    }

    public LocalDateTime getDataHora(){ 
        return dataHora; 
    }

    public String getStatus(){ 
        return status; 
    }

    public List<PedidoItem> getItens(){ 
        return Collections.unmodifiableList(itens); 
    }

    public void adicionarItem(ItemCardapio item, int quantidade){
        if (!status.equals("ABERTO")) 
            throw new IllegalStateException("Pedido já pago.");

        for (PedidoItem linha : itens){

            if (linha.getItem().getIdItem() == item.getIdItem())
                throw new IllegalArgumentException("Este item já está no pedido.");
        }
        itens.add(new PedidoItem(idPedido, item, quantidade));
    }

    public BigDecimal calcularTotal() {
        BigDecimal total = BigDecimal.ZERO;

        for (PedidoItem linha : itens) total = total.add(linha.calcularSubtotal());
        return total;
    }

    public void marcarPago() {
        if(itens.isEmpty()) 
            throw new IllegalStateException("Pedido sem itens.");
        status = "PAGO";
    }

    public void exibirDados() {
        System.out.println("Pedido " + idPedido + " | Cliente: " + cliente.getNome()
                + " | Status: " + status + " | " + dataHora);

        for(PedidoItem linha : itens){

            System.out.println("  " + linha.getQuantidade() + "x " + linha.getItem().getNome()
                    + " = R$ " + linha.calcularSubtotal().setScale(2));
        }

        System.out.println("Total: R$ " + calcularTotal().setScale(2));
    }
}
