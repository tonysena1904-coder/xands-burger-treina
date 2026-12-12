public class RegraNegocioException extends RuntimeException{
    // contrutor que recebe uma mensagem de erro e passa para a superclasse RuntimeException
    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
