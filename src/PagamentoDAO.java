import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Lê e grava a tabela pagamento.
 * Ao registrar um pagamento, também muda o status do pedido para PAGO (na mesma transação).
 */
public class PagamentoDAO {

    // O PagamentoDAO USA o PedidoDAO para montar o Pedido de cada pagamento
    private final PedidoDAO pedidoDAO = new PedidoDAO();

    public List<PagamentoGravado> listar() throws SQLException {
        List<PagamentoGravado> pagamentos = new ArrayList<>();

        String sql = "SELECT id_pagamento, id_pedido, forma, DATE_FORMAT(data_hora, '%d/%m/%Y %H:%i') AS data_hora "
                + "FROM pagamento ORDER BY id_pagamento DESC";

        try (Connection conexao = Conexao.conectar()) {
            PreparedStatement comando = conexao.prepareStatement(sql);
            ResultSet resultado = comando.executeQuery();

            while (resultado.next()) {
                PedidoGravado gravado = pedidoDAO.buscar(resultado.getInt("id_pedido"));
                if (gravado == null) {
                    continue;
                }
                // a classe Pagamento calcula o valor sozinha: valor = total do pedido
                Pagamento pagamento = new Pagamento(resultado.getInt("id_pagamento"), gravado.getPedido(), resultado.getString("forma"));
                pagamentos.add(new PagamentoGravado(pagamento, resultado.getString("data_hora")));
            }
        }
        return pagamentos;
    }

    public int proximoId() throws SQLException {
        try (Connection conexao = Conexao.conectar()) {
            ResultSet resultado = conexao.prepareStatement("SELECT COALESCE(MAX(id_pagamento), 0) + 1 FROM pagamento").executeQuery();
            resultado.next();
            return resultado.getInt(1);
        }
    }

    // Grava o pagamento E muda o pedido para PAGO. TRANSAÇÃO: as duas coisas juntas.
    public void inserir(Pagamento pagamento) throws SQLException {
        try (Connection conexao = Conexao.conectar()) {
            conexao.setAutoCommit(false);
            try {
                PreparedStatement comando = conexao.prepareStatement(
                        "INSERT INTO pagamento (id_pagamento, id_pedido, valor, forma, data_hora) VALUES (?, ?, ?, ?, ?)");
                comando.setInt(1, pagamento.getIdPagamento());
                comando.setInt(2, pagamento.getPedido().getIdPedido());
                comando.setBigDecimal(3, pagamento.getValor());
                comando.setString(4, pagamento.getForma());
                comando.setTimestamp(5, Timestamp.valueOf(pagamento.getDataHora()));
                comando.executeUpdate();

                PreparedStatement status = conexao.prepareStatement("UPDATE pedido SET status = 'PAGO' WHERE id_pedido = ?");
                status.setInt(1, pagamento.getPedido().getIdPedido());
                status.executeUpdate();

                conexao.commit();
            } catch (SQLException erro) {
                conexao.rollback();
                throw erro;
            }
        }
    }
}
