import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Abre a conexão com o banco MySQL xands_burger_v2.
 * Todas as classes DAO chamam Conexao.conectar() quando precisam do banco.
 *
 * O usuário "xands" ganha acesso ao banco pelo script banco/permissao_site.sql
 * (rode uma vez no Workbench). Se preferir usar o root, troque as duas linhas abaixo.
 */
public class Conexao {

    // Endereço do banco: servidor (localhost), porta (3306) e nome do banco
    private static final String URL = "jdbc:mysql://localhost:3306/xands_burger_v2"
            + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Recife&characterEncoding=UTF-8";

    private static final String USUARIO = "xands";
    private static final String SENHA = "xands123";

    public static Connection conectar() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, SENHA);
    }
}
