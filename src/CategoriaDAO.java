import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Lê e grava a tabela categoria, devolvendo objetos Categoria.
 */
public class CategoriaDAO {

    public List<Categoria> listar() throws SQLException {
        List<Categoria> categorias = new ArrayList<>();

        try (Connection conexao = Conexao.conectar()) {
            PreparedStatement comando = conexao.prepareStatement("SELECT id_categoria, nome FROM categoria ORDER BY id_categoria");
            ResultSet resultado = comando.executeQuery();

            while (resultado.next()) {
                categorias.add(new Categoria(resultado.getInt("id_categoria"), resultado.getString("nome")));
            }
        }
        return categorias;
    }

    public Categoria buscar(int id) throws SQLException {
        for (Categoria categoria : listar()) {
            if (categoria.getIdCategoria() == id) {
                return categoria;
            }
        }
        return null;
    }

    // Já existe categoria com esse nome? (sem diferenciar maiúscula e minúscula)
    public boolean existeNome(String nome) throws SQLException {
        try (Connection conexao = Conexao.conectar()) {
            PreparedStatement comando = conexao.prepareStatement("SELECT COUNT(*) FROM categoria WHERE LOWER(TRIM(nome)) = LOWER(TRIM(?))");
            comando.setString(1, nome);
            ResultSet resultado = comando.executeQuery();
            resultado.next();
            return resultado.getInt(1) > 0;
        }
    }

    public int proximoId() throws SQLException {
        try (Connection conexao = Conexao.conectar()) {
            ResultSet resultado = conexao.prepareStatement("SELECT COALESCE(MAX(id_categoria), 0) + 1 FROM categoria").executeQuery();
            resultado.next();
            return resultado.getInt(1);
        }
    }

    public void inserir(Categoria categoria) throws SQLException {
        try (Connection conexao = Conexao.conectar()) {
            PreparedStatement comando = conexao.prepareStatement("INSERT INTO categoria (id_categoria, nome) VALUES (?, ?)");
            comando.setInt(1, categoria.getIdCategoria());
            comando.setString(2, categoria.getNome());
            comando.executeUpdate();
        }
    }

    // A categoria tem itens no cardápio?
    public boolean temItens(int idCategoria) throws SQLException {
        try (Connection conexao = Conexao.conectar()) {
            PreparedStatement comando = conexao.prepareStatement("SELECT COUNT(*) FROM item_cardapio WHERE id_categoria = ?");
            comando.setInt(1, idCategoria);
            ResultSet resultado = comando.executeQuery();
            resultado.next();
            return resultado.getInt(1) > 0;
        }
    }

    public void remover(int id) throws SQLException {
        try (Connection conexao = Conexao.conectar()) {
            PreparedStatement comando = conexao.prepareStatement("DELETE FROM categoria WHERE id_categoria = ?");
            comando.setInt(1, id);
            comando.executeUpdate();
        }
    }
}
