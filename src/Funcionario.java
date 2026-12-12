public class Funcionario extends Pessoa{

    public Funcionario(int idFuncionario, String nome) {
        super(idFuncionario, nome);
    }

    public int getIdFuncionario(){ 
        return getIdPessoa(); 
    }

    @Override
    public void exibirDados() {
        System.out.println("Funcionário " + getIdFuncionario() + " - " + getNome());
    }
}
