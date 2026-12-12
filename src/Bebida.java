import java.math.BigDecimal;

public class Bebida extends ItemCardapio{

    public Bebida(int idItem, String nome, BigDecimal preco, Categoria categoria) {
        super(idItem, nome, preco, categoria);
    }

    @Override
    public String getTipo() { 
        return "Bebida"; 
    }
}
