import java.math.BigDecimal;
import java.util.Scanner;

// central leitura de dados
public class Servico {
    private final Scanner sc = new Scanner(System.in);

    public String lerTexto(String mensagem){

        while (true) {
            System.out.print(mensagem);

            String valor = sc.nextLine().trim();

            if (!valor.isEmpty()) 
                return valor;
            System.out.println("Preencha o campo.");
        }
    }

    // Pede um número inteiro até o usuário digitar um valor válido.
    public int lerInteiro(String mensagem){

        while (true) {
            System.out.print(mensagem);

            //.trim remove espaços em branco no início e no fim da string
            //.parseInt converte a string para inteiro, se não for possível, lança NumberFormatException
            try {
                
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e){

                System.out.println("Digite um número inteiro.");
            }
        }
    }

    public int lerPositivo(String mensagem){

        while (true) {
            int valor = lerInteiro(mensagem);
            if (valor > 0) 
                return valor;

            System.out.println("O número deve ser positivo.");
        }
    }

    public BigDecimal lerPreco(String mensagem) {

        while (true){
            System.out.print(mensagem);

            try{

                BigDecimal valor = new BigDecimal(sc.nextLine().trim().replace(',', '.'));

                if (valor.signum() >= 0 && valor.scale() <= 2
                        && valor.precision() - valor.scale() <= 8) 
                        return valor;

            } catch (NumberFormatException e) {
                // Repete após texto que não representa um preço.
            }
            
            System.out.println("Preço inválido. Use até duas casas decimais.");
        }
    }
}
