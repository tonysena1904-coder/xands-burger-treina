public class Cliente extends Pessoa{
    
    public Cliente(int idCliente, String nome) {
        super(idCliente, nome);
    }

    public int getIdCliente(){ 
        return getIdPessoa(); 
    }

    @Override
    public void exibirDados() {
        System.out.println("Cliente " + getIdCliente() + " - " + getNome());
    }
}
