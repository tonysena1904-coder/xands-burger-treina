import java.math.BigDecimal;

public class Hamburguer extends ItemCardapio {

    public Hamburguer(int idItem, String nome, BigDecimal preco, Categoria categoria) {
        super(idItem, nome, preco, categoria);
    }

    @Override
    public String getTipo(){ 
        return "Hambúrguer"; 
    }
}
