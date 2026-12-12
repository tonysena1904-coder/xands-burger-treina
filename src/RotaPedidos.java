import com.sun.net.httpserver.HttpExchange;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Endereço /api/pedidos
 *   GET                -> lista os pedidos (com itens e total)
 *   POST acao=criar    -> idCliente e itens ("idItem:quantidade,idItem:quantidade")
 *   POST acao=remover  -> id (só pedido ABERTO)
 */
public class RotaPedidos extends Rota {

    public RotaPedidos(SistemaBanco sistema) {
        super(sistema);
    }

    @Override
    protected void responder(HttpExchange requisicao) throws Exception {
        if (ehGet(requisicao)) {
            List<String> lista = new ArrayList<>();
            for (PedidoGravado gravado : sistema.listarPedidos()) {
                lista.add(Json.pedido(gravado));
            }
            Ajudante.enviarJson(requisicao, Json.lista(lista));
            return;
        }

        Map<String, String> campos = Ajudante.lerFormulario(requisicao);
        String acao = campos.getOrDefault("acao", "");

        if (acao.equals("criar")) {
            Pedido pedido = sistema.criarPedido(Ajudante.numero(campos, "idCliente"), campos.get("itens"));
            System.out.println("Pedido " + pedido.getIdPedido() + " gravado. Total: R$ " + Json.dinheiro(pedido.calcularTotal()));
            Ajudante.enviarJson(requisicao, "{\"id\": " + pedido.getIdPedido()
                    + ", \"total\": " + Json.dinheiro(pedido.calcularTotal()) + "}");

        } else if (acao.equals("remover")) {
            sistema.removerPedido(Ajudante.numero(campos, "id"));
            Ajudante.enviarJson(requisicao, "{\"ok\": true}");

        } else {
            throw new RegraNegocioException("Ação inválida.");
        }
    }
}
