
public class Main {

    public static void main(String[] args) {

        Servico entrada = new Servico();
        Sistema sistema = new Sistema(entrada);

        int opcao = -1;

        while (opcao != 0) {

            mostrarMenu();
            opcao = entrada.lerInteiro("Opção: ");

            try { // cada opcao do menu chama um método do sistema, que pode lançar exceções de regra de negócio ou de estado

                if (opcao == 1) {
                    sistema.cadastrarPessoa();

                } else if (opcao == 2) {
                    sistema.listarPessoas();

                } else if (opcao == 3) {
                    sistema.buscarPessoa();

                } else if (opcao == 4) {
                    sistema.removerPessoa();

                } else if (opcao == 5) {
                    sistema.cadastrarCategoria();

                } else if (opcao == 6) {
                    sistema.listarCategorias();

                } else if (opcao == 7) {
                    sistema.buscarCategoria();

                } else if (opcao == 8) {
                    sistema.removerCategoria();

                } else if (opcao == 9) {
                    sistema.cadastrarItem();

                } else if (opcao == 10) {
                    sistema.listarItens();

                } else if (opcao == 11) {
                    sistema.buscarItem();

                } else if (opcao == 12) {
                    sistema.removerItem();

                } else if (opcao == 13) {
                    sistema.criarPedido();

                } else if (opcao == 14) {
                    sistema.listarPedidos();

                } else if (opcao == 15) {
                    sistema.buscarPedido();

                } else if (opcao == 16) {
                    sistema.removerPedido();

                } else if (opcao == 17) {
                    sistema.pagarPedido();

                } else if (opcao == 18) {
                    sistema.listarPagamentos();

                } else if (opcao == 19) {
                    sistema.buscarPagamento();

                } else if (opcao != 0) {
                    System.out.println("Opção inexistente.");
                }

            } catch (RegraNegocioException | IllegalArgumentException | IllegalStateException e) {
                System.out.println("Erro: " + e.getMessage());
            }
        }

        System.out.println("Programa encerrado.");
    }

    private static void mostrarMenu() {

        System.out.println("\n====================== XANDS BURGER ======================");
        System.out.println("PESSOAS: \n[ 1-cadastrar | 2-listar | 3-buscar | 4-remover ]\n");
        System.out.println("CATEGORIAS: \n[ 5-cadastrar | 6-listar | 7-buscar | 8-remover ]\n");
        System.out.println("CARDÁPIO:\n[ 9-cadastrar | 10-listar | 11-buscar | 12-remover ]\n");
        System.out.println("PEDIDOS:\n[ 13-criar | 14-listar | 15-buscar | 16-remover ]\n");
        System.out.println("PAGAMENTOS:\n[ 17-registrar | 18-listar | 19-buscar ]\n");
        System.out.println("[0 sair]");
    }
}
