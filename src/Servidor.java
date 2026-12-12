import com.sun.net.httpserver.HttpServer;

import java.net.InetSocketAddress;

/**
 * PONTO DE PARTIDA DA VERSÃO WEB (o Main.java continua sendo a versão do Terminal).
 *
 * Liga um servidor na porta 8080 e diz qual classe atende cada endereço:
 *
 *   /                 -> RotaArquivos     (as páginas do site)
 *   /api/pessoas      -> RotaPessoas      (clientes e funcionários)
 *   /api/categorias   -> RotaCategorias
 *   /api/itens        -> RotaItens        (cardápio)
 *   /api/pedidos      -> RotaPedidos
 *   /api/pagamentos   -> RotaPagamentos
 *
 * Caminho de um pedido:  Site -> Rota -> SistemaBanco (regras) -> DAO -> MySQL
 */
public class Servidor {

    public static void main(String[] args) throws Exception {
        int porta = 8080;

        // Um único SistemaBanco, compartilhado por todas as rotas
        SistemaBanco sistema = new SistemaBanco();

        // Testa a conexão antes de ligar o site
        try {
            Conexao.conectar().close();
            System.out.println("Conectado ao MySQL (banco xands_burger_v2).");
        } catch (Exception erro) {
            System.out.println("ATENÇÃO: não consegui conectar ao MySQL: " + erro.getMessage());
            System.out.println("Confira o usuário e a senha em Conexao.java e se o banco xands_burger_v2 existe.");
        }

        HttpServer servidor = HttpServer.create(new InetSocketAddress(porta), 0);
        servidor.createContext("/", new RotaArquivos(sistema));
        servidor.createContext("/api/pessoas", new RotaPessoas(sistema));
        servidor.createContext("/api/categorias", new RotaCategorias(sistema));
        servidor.createContext("/api/itens", new RotaItens(sistema));
        servidor.createContext("/api/pedidos", new RotaPedidos(sistema));
        servidor.createContext("/api/pagamentos", new RotaPagamentos(sistema));
        servidor.start();

        System.out.println("=========================================");
        System.out.println(" Xands Burger rodando!");
        System.out.println(" Abra no navegador: http://localhost:" + porta);
        System.out.println(" Para parar: Ctrl + C");
        System.out.println("=========================================");
    }
}
