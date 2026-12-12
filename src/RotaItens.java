import com.sun.net.httpserver.HttpExchange;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Endereço /api/itens
 *   GET                   -> lista o cardápio
 *   POST acao=cadastrar   -> tipo (1 hambúrguer, 2 bebida), nome, preco, idCategoria
 *   POST acao=remover     -> id
 */
public class RotaItens extends Rota {

    public RotaItens(SistemaBanco sistema) {
        super(sistema);
    }

    @Override
    protected void responder(HttpExchange requisicao) throws Exception {
        if (ehGet(requisicao)) {
            List<String> lista = new ArrayList<>();
            for (ItemCardapio item : sistema.listarItens()) {
                lista.add(Json.item(item));
            }
            Ajudante.enviarJson(requisicao, Json.lista(lista));
            return;
        }

        Map<String, String> campos = Ajudante.lerFormulario(requisicao);
        String acao = campos.getOrDefault("acao", "");

        if (acao.equals("cadastrar")) {
            ItemCardapio item = sistema.cadastrarItem(
                    Ajudante.numero(campos, "tipo"),
                    campos.get("nome"),
                    campos.get("preco"),
                    Ajudante.numero(campos, "idCategoria"));
            System.out.println("Item cadastrado: " + item.getIdItem() + " - " + item.getNome());
            Ajudante.enviarJson(requisicao, Json.item(item));

        } else if (acao.equals("remover")) {
            sistema.removerItem(Ajudante.numero(campos, "id"));
            Ajudante.enviarJson(requisicao, "{\"ok\": true}");

        } else {
            throw new RegraNegocioException("Ação inválida.");
        }
    }
}
