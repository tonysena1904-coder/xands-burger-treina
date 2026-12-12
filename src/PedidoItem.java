import java.math.BigDecimal;

public class PedidoItem{
    private final int idPedido;
    private final ItemCardapio item;
    private final int quantidade;
    private final BigDecimal precoUnitario;

    public PedidoItem(int idPedido, ItemCardapio item, int quantidade){
        if (idPedido <= 0 || item == null || quantidade <= 0)
            throw new IllegalArgumentException("Item ou quantidade inválida.");

        this.idPedido = idPedido;
        this.item = item;
        this.quantidade = quantidade;
        this.precoUnitario = item.getPreco();
    }

    public int getIdPedido(){ 
        return idPedido; 
    }

    public ItemCardapio getItem(){
        return item; 
    }

    public int getQuantidade(){ 
        return quantidade; 
    }

    public BigDecimal getPrecoUnitario(){ 
        return precoUnitario; 
    }

    public BigDecimal calcularSubtotal(){
        return precoUnitario.multiply(BigDecimal.valueOf(quantidade));
    }
}
