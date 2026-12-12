public class Categoria{

    private final int idCategoria;
    private final String nome;

    public Categoria(int idCategoria, String nome){
        if (idCategoria <= 0 || nome == null || nome.isBlank() || nome.trim().length() > 50)
            throw new IllegalArgumentException("Categoria inválida: ID positivo e nome de 1 a 50 caracteres.");
        
        this.idCategoria = idCategoria;
        this.nome = nome.trim();
    }

    public int getIdCategoria() {
        return idCategoria;
    }

    public String getNome() {
        return nome;
    }

    public void exibirDados() {
        System.out.printf("%d - %s%n", idCategoria, nome);
    }
}
