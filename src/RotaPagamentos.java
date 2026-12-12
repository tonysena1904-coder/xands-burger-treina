import com.sun.net.httpserver.HttpExchange;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Endereço /api/pagamentos
 *   GET               -> lista os pagamentos
 *   POST acao=pagar   -> idPedido e forma (Pix, Cartão, Dinheiro)
 */
public class RotaPagamentos extends Rota {

    public RotaPagamentos(SistemaBanco sistema) {
        super(sistema);
    }

    @Override
    protected void responder(HttpExchange requisicao) throws Exception {
        if (ehGet(requisicao)) {
            List<String> lista = new ArrayList<>();
            for (PagamentoGravado gravado : sistema.listarPagamentos()) {
                lista.add(Json.pagamento(gravado));
            }
            Ajudante.enviarJson(requisicao, Json.lista(lista));
            return;
        }

        Map<String, String> campos = Ajudante.lerFormulario(requisicao);

        if (campos.getOrDefault("acao", "").equals("pagar")) {
            Pagamento pagamento = sistema.pagarPedido(Ajudante.numero(campos, "idPedido"), campos.get("forma"));
            System.out.println("Pedido " + pagamento.getPedido().getIdPedido() + " PAGO com " + pagamento.getForma()
                    + ": R$ " + Json.dinheiro(pagamento.getValor()));
            Ajudante.enviarJson(requisicao, "{\"id\": " + pagamento.getIdPagamento()
                    + ", \"valor\": " + Json.dinheiro(pagamento.getValor()) + "}");
        } else {
            throw new RegraNegocioException("Ação inválida.");
        }
    }
}
