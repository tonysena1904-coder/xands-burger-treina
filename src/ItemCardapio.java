import java.math.BigDecimal;

public abstract class ItemCardapio{

    private final int idItem;
    private final String nome;
    private final BigDecimal preco;
    private final Categoria categoria;

    public ItemCardapio(int idItem, String nome, BigDecimal preco, Categoria categoria){
        if (idItem <= 0 || nome == null || nome.isBlank() || nome.trim().length() > 100)
            throw new IllegalArgumentException("Item inválido: ID positivo e nome de 1 a 100 caracteres.");

        if (preco == null || preco.signum() < 0 || preco.scale() > 2 || preco.precision() - preco.scale() > 8)
            throw new IllegalArgumentException("Preço inválido para DECIMAL(10,2).");

        if (categoria == null) 
            throw new IllegalArgumentException("Categoria obrigatória.");
        this.idItem = idItem;
        this.nome = nome.trim();
        this.preco = preco;
        this.categoria = categoria;
    }

    public int getIdItem() {
        return idItem;
    }

    public String getNome() {
        return nome;
    }

    public BigDecimal getPreco() {
        return preco;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public abstract String getTipo();

    public void exibirDados() {
        System.out.printf("%d - %s (%s) | R$ %s | Categoria: %s%n",
                idItem, nome, getTipo(), preco.setScale(2).toPlainString(), categoria.getNome());
    }
}
