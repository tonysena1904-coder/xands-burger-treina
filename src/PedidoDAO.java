import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Lê e grava as tabelas pedido e pedido_item.
 * Ao ler, monta objetos Pedido com seus PedidoItem, usando as regras da própria classe Pedido.
 */
public class PedidoDAO {

    public List<PedidoGravado> listar() throws SQLException {
        List<PedidoGravado> pedidos = new ArrayList<>();

        String sql = "SELECT p.id_pedido, p.status, DATE_FORMAT(p.data_hora, '%d/%m/%Y %H:%i') AS data_hora, "
                + "pe.id_pessoa, pe.nome "
                + "FROM pedido p "
                + "INNER JOIN pessoa pe ON pe.id_pessoa = p.id_cliente "
                + "ORDER BY p.id_pedido DESC";

        try (Connection conexao = Conexao.conectar()) {
            PreparedStatement comando = conexao.prepareStatement(sql);
            ResultSet resultado = comando.executeQuery();

            while (resultado.next()) {
                Cliente cliente = new Cliente(resultado.getInt("id_pessoa"), resultado.getString("nome"));
                Pedido pedido = new Pedido(resultado.getInt("id_pedido"), cliente);

                adicionarItensDoBanco(conexao, pedido);

                // A classe Pedido começa como ABERTO; se no banco está PAGO, chamamos marcarPago()
                if ("PAGO".equals(resultado.getString("status")) && !pedido.getItens().isEmpty()) {
                    pedido.marcarPago();
                }
                pedidos.add(new PedidoGravado(pedido, resultado.getString("data_hora")));
            }
        }
        return pedidos;
    }

    public PedidoGravado buscar(int id) throws SQLException {
        for (PedidoGravado gravado : listar()) {
            if (gravado.getPedido().getIdPedido() == id) {
                return gravado;
            }
        }
        return null;
    }

    // Lê os itens do pedido e chama pedido.adicionarItem(...), a mesma regra usada no Terminal
    private void adicionarItensDoBanco(Connection conexao, Pedido pedido) throws SQLException {
        String sql = "SELECT pi.quantidade, pi.preco_unitario, i.id_item, i.nome, "
                + "c.id_categoria, c.nome AS nome_categoria, h.id_item AS eh_hamburguer, b.id_item AS eh_bebida "
                + "FROM pedido_item pi "
                + "INNER JOIN item_cardapio i ON i.id_item = pi.id_item "
                + "INNER JOIN categoria c ON c.id_categoria = i.id_categoria "
                + "LEFT JOIN hamburguer h ON h.id_item = i.id_item "
                + "LEFT JOIN bebida b ON b.id_item = i.id_item "
                + "WHERE pi.id_pedido = ?";

        PreparedStatement comando = conexao.prepareStatement(sql);
        comando.setInt(1, pedido.getIdPedido());
        ResultSet resultado = comando.executeQuery();

        while (resultado.next()) {
            // usamos o preço gravado no pedido (preco_unitario), e não o preço de hoje do cardápio
            ItemCardapio item = ItemCardapioDAO.criarItem(resultado, resultado.getBigDecimal("preco_unitario"));
            if (item != null) {
                pedido.adicionarItem(item, resultado.getInt("quantidade"));
            }
        }
    }

    public int proximoId() throws SQLException {
        try (Connection conexao = Conexao.conectar()) {
            ResultSet resultado = conexao.prepareStatement("SELECT COALESCE(MAX(id_pedido), 0) + 1 FROM pedido").executeQuery();
            resultado.next();
            return resultado.getInt(1);
        }
    }

    // Grava o pedido e cada um dos seus itens. TRANSAÇÃO: ou grava tudo, ou nada.
    public void inserir(Pedido pedido) throws SQLException {
        try (Connection conexao = Conexao.conectar()) {
            conexao.setAutoCommit(false);
            try {
                PreparedStatement comando = conexao.prepareStatement(
                        "INSERT INTO pedido (id_pedido, id_cliente, data_hora, status) VALUES (?, ?, ?, ?)");
                comando.setInt(1, pedido.getIdPedido());
                comando.setInt(2, pedido.getCliente().getIdCliente());
                comando.setTimestamp(3, Timestamp.valueOf(pedido.getDataHora()));
                comando.setString(4, pedido.getStatus());
                comando.executeUpdate();

                for (PedidoItem linha : pedido.getItens()) {
                    PreparedStatement comandoItem = conexao.prepareStatement(
                            "INSERT INTO pedido_item (id_pedido, id_item, quantidade, preco_unitario) VALUES (?, ?, ?, ?)");
                    comandoItem.setInt(1, pedido.getIdPedido());
                    comandoItem.setInt(2, linha.getItem().getIdItem());
                    comandoItem.setInt(3, linha.getQuantidade());
                    comandoItem.setBigDecimal(4, linha.getPrecoUnitario());
                    comandoItem.executeUpdate();
                }

                conexao.commit();
            } catch (SQLException erro) {
                conexao.rollback();
                throw erro;
            }
        }
    }

    // Apaga o pedido. Os itens somem junto por causa do ON DELETE CASCADE da tabela pedido_item.
    public void remover(int id) throws SQLException {
        try (Connection conexao = Conexao.conectar()) {
            PreparedStatement comando = conexao.prepareStatement("DELETE FROM pedido WHERE id_pedido = ?");
            comando.setInt(1, id);
            comando.executeUpdate();
        }
    }
}
