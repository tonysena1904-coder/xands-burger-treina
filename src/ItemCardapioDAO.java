import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Lê e grava as tabelas item_cardapio, hamburguer e bebida.
 * Devolve objetos Hamburguer ou Bebida (filhos da classe abstrata ItemCardapio).
 */
public class ItemCardapioDAO {

    // O LEFT JOIN com hamburguer e bebida descobre o TIPO de cada item
    private static final String SELECT_ITENS =
            "SELECT i.id_item, i.nome, i.preco, c.id_categoria, c.nome AS nome_categoria, "
            + "h.id_item AS eh_hamburguer, b.id_item AS eh_bebida "
            + "FROM item_cardapio i "
            + "INNER JOIN categoria c ON c.id_categoria = i.id_categoria "
            + "LEFT JOIN hamburguer h ON h.id_item = i.id_item "
            + "LEFT JOIN bebida b ON b.id_item = i.id_item ";

    public List<ItemCardapio> listar() throws SQLException {
        List<ItemCardapio> itens = new ArrayList<>();

        try (Connection conexao = Conexao.conectar()) {
            PreparedStatement comando = conexao.prepareStatement(SELECT_ITENS + "ORDER BY i.id_item");
            ResultSet resultado = comando.executeQuery();

            while (resultado.next()) {
                ItemCardapio item = criarItem(resultado, resultado.getBigDecimal("preco"));
                if (item != null) {
                    itens.add(item);
                }
            }
        }
        return itens;
    }

    public ItemCardapio buscar(int id) throws SQLException {
        for (ItemCardapio item : listar()) {
            if (item.getIdItem() == id) {
                return item;
            }
        }
        return null;
    }

    // Monta o objeto certo (Hamburguer ou Bebida) a partir de uma linha do banco.
    // O preço vem de fora porque, num pedido antigo, usamos o preço do dia da compra.
    // "static": o PedidoDAO também usa este método.
    public static ItemCardapio criarItem(ResultSet resultado, BigDecimal preco) throws SQLException {
        Categoria categoria = new Categoria(resultado.getInt("id_categoria"), resultado.getString("nome_categoria"));
        int id = resultado.getInt("id_item");
        String nome = resultado.getString("nome");

        if (resultado.getObject("eh_hamburguer") != null) {
            return new Hamburguer(id, nome, preco, categoria);
        }
        if (resultado.getObject("eh_bebida") != null) {
            return new Bebida(id, nome, preco, categoria);
        }
        return null;   // item sem tipo não aparece no sistema
    }

    public int proximoId() throws SQLException {
        try (Connection conexao = Conexao.conectar()) {
            ResultSet resultado = conexao.prepareStatement("SELECT COALESCE(MAX(id_item), 0) + 1 FROM item_cardapio").executeQuery();
            resultado.next();
            return resultado.getInt(1);
        }
    }

    // Grava em item_cardapio e na tabela do tipo (hamburguer ou bebida), numa transação
    public void inserir(ItemCardapio item) throws SQLException {
        try (Connection conexao = Conexao.conectar()) {
            conexao.setAutoCommit(false);
            try {
                PreparedStatement comando = conexao.prepareStatement(
                        "INSERT INTO item_cardapio (id_item, nome, preco, id_categoria) VALUES (?, ?, ?, ?)");
                comando.setInt(1, item.getIdItem());
                comando.setString(2, item.getNome());
                comando.setBigDecimal(3, item.getPreco());
                comando.setInt(4, item.getCategoria().getIdCategoria());
                comando.executeUpdate();

                String sqlTipo;
                if (item instanceof Hamburguer) {
                    sqlTipo = "INSERT INTO hamburguer (id_item) VALUES (?)";
                } else {
                    sqlTipo = "INSERT INTO bebida (id_item) VALUES (?)";
                }
                PreparedStatement comandoTipo = conexao.prepareStatement(sqlTipo);
                comandoTipo.setInt(1, item.getIdItem());
                comandoTipo.executeUpdate();

                conexao.commit();
            } catch (SQLException erro) {
                conexao.rollback();
                throw erro;
            }
        }
    }

    // O item aparece em algum pedido?
    public boolean estaEmPedido(int idItem) throws SQLException {
        try (Connection conexao = Conexao.conectar()) {
            PreparedStatement comando = conexao.prepareStatement("SELECT COUNT(*) FROM pedido_item WHERE id_item = ?");
            comando.setInt(1, idItem);
            ResultSet resultado = comando.executeQuery();
            resultado.next();
            return resultado.getInt(1) > 0;
        }
    }

    public void remover(int id) throws SQLException {
        try (Connection conexao = Conexao.conectar()) {
            conexao.setAutoCommit(false);
            try {
                String[] comandos = {
                        "DELETE FROM hamburguer WHERE id_item = ?",
                        "DELETE FROM bebida WHERE id_item = ?",
                        "DELETE FROM item_cardapio WHERE id_item = ?"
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
