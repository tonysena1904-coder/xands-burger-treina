public abstract class Pessoa {
    private final int idPessoa;
    private final String nome;

    protected Pessoa(int idPessoa, String nome) {
        if (idPessoa <= 0) 
            throw new IllegalArgumentException("ID deve ser positivo.");
        if (nome == null || nome.isBlank()) 
            throw new IllegalArgumentException("Nome obrigatório.");

        this.idPessoa = idPessoa;
        this.nome = nome.trim();
    }

    public int getIdPessoa(){ 
        return idPessoa;
    }

    public String getNome(){ 
        return nome; 
    }

    public abstract void exibirDados();
}
