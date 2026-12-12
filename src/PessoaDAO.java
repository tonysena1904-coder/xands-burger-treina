import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO = classe que fala com o banco.
 * PessoaDAO lê e grava as tabelas pessoa, cliente e funcionario,
 * e devolve objetos das nossas classes Cliente e Funcionario.
 */
public class PessoaDAO {

    // Lista todas as pessoas. O LEFT JOIN descobre se a pessoa é cliente ou funcionário.
    public List<Pessoa> listar() throws SQLException {
        List<Pessoa> pessoas = new ArrayList<>();

        String sql = "SELECT p.id_pessoa, p.nome, c.id_cliente, f.id_funcionario "
                + "FROM pessoa p "
                + "LEFT JOIN cliente c ON c.id_cliente = p.id_pessoa "
                + "LEFT JOIN funcionario f ON f.id_funcionario = p.id_pessoa "
                + "ORDER BY p.id_pessoa";

        try (Connection conexao = Conexao.conectar()) {
            PreparedStatement comando = conexao.prepareStatement(sql);
            ResultSet resultado = comando.executeQuery();

            while (resultado.next()) {
                int id = resultado.getInt("id_pessoa");
                String nome = resultado.getString("nome");

                // HERANÇA: Cliente e Funcionario são filhos de Pessoa
                if (resultado.getObject("id_cliente") != null) {
                    pessoas.add(new Cliente(id, nome));
                } else if (resultado.getObject("id_funcionario") != null) {
                    pessoas.add(new Funcionario(id, nome));
                }
            }
        }
        return pessoas;
    }

    // Procura uma pessoa pelo id (devolve null se não achar)
    public Pessoa buscar(int id) throws SQLException {
        for (Pessoa pessoa : listar()) {
            if (pessoa.getIdPessoa() == id) {
                return pessoa;
            }
        }
        return null;
    }

    // Procura um CLIENTE pelo id (devolve null se não existir ou se for funcionário)
    public Cliente buscarCliente(int id) throws SQLException {
        Pessoa pessoa = buscar(id);
        if (pessoa instanceof Cliente) {
            return (Cliente) pessoa;
        }
        return null;
    }

    // Os IDs do banco não são AUTO_INCREMENT, então calculamos o próximo: maior id + 1
    public int proximoId() throws SQLException {
        try (Connection conexao = Conexao.conectar()) {
            ResultSet resultado = conexao.prepareStatement("SELECT COALESCE(MAX(id_pessoa), 0) + 1 FROM pessoa").executeQuery();
            resultado.next();
            return resultado.getInt(1);
        }
    }

    // Grava a pessoa em DUAS tabelas: pessoa e (cliente OU funcionario).
    // Usamos uma TRANSAÇÃO: ou grava nas duas, ou não grava em nenhuma.
    public void inserir(Pessoa pessoa) throws SQLException {
        try (Connection conexao = Conexao.conectar()) {
            conexao.setAutoCommit(false);
            try {
                PreparedStatement comando = conexao.prepareStatement("INSERT INTO pessoa (id_pessoa, nome) VALUES (?, ?)");
                comando.setInt(1, pessoa.getIdPessoa());
                comando.setString(2, pessoa.getNome());
                comando.executeUpdate();

                String sqlTipo;
                if (pessoa instanceof Cliente) {
                    sqlTipo = "INSERT INTO cliente (id_cliente) VALUES (?)";
                } else {
                    sqlTipo = "INSERT INTO funcionario (id_funcionario) VALUES (?)";
                }
                PreparedStatement comandoTipo = conexao.prepareStatement(sqlTipo);
                comandoTipo.setInt(1, pessoa.getIdPessoa());
                comandoTipo.executeUpdate();

                conexao.commit();
            } catch (SQLException erro) {
                conexao.rollback();
                throw erro;
            }
        }
    }

    // O cliente já fez algum pedido?
    public boolean clienteTemPedidos(int idCliente) throws SQLException {
        try (Connection conexao = Conexao.conectar()) {
            PreparedStatement comando = conexao.prepareStatement("SELECT COUNT(*) FROM pedido WHERE id_cliente = ?");
            comando.setInt(1, idCliente);
            ResultSet resultado = comando.executeQuery();
            resultado.next();
            return resultado.getInt(1) > 0;
        }
    }

    // Apaga primeiro da tabela filha (cliente/funcionario) e depois de pessoa, por causa da chave estrangeira
    public void remover(int id) throws SQLException {
        try (Connection conexao = Conexao.conectar()) {
            conexao.setAutoCommit(false);
            try {
                String[] comandos = {
                        "DELETE FROM cliente WHERE id_cliente = ?",
                        "DELETE FROM funcionario WHERE id_funcionario = ?",
                        "DELETE FROM pessoa WHERE id_pessoa = ?"
                };
                for (String sql : comandos) {
                    PreparedStatement comando = conexao.prepareStatement(sql);
                    comando.setInt(1, id);
                    comando.executeUpdate();
                }
                conexao.commit();
            } catch (SQLException erro) {
                conexao.rollback();
                throw erro;
            }
        }
    }
}
