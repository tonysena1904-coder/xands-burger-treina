import com.sun.net.httpserver.HttpExchange;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Endereço /api/categorias
 *   GET                   -> lista as categorias
 *   POST acao=cadastrar   -> nome
 *   POST acao=remover     -> id
 */
public class RotaCategorias extends Rota {

    public RotaCategorias(SistemaBanco sistema) {
        super(sistema);
    }

    @Override
    protected void responder(HttpExchange requisicao) throws Exception {
        if (ehGet(requisicao)) {
            List<String> lista = new ArrayList<>();
            for (Categoria categoria : sistema.listarCategorias()) {
                lista.add(Json.categoria(categoria));
            }
            Ajudante.enviarJson(requisicao, Json.lista(lista));
            return;
        }

        Map<String, String> campos = Ajudante.lerFormulario(requisicao);
        String acao = campos.getOrDefault("acao", "");

        if (acao.equals("cadastrar")) {
            Categoria categoria = sistema.cadastrarCategoria(campos.get("nome"));
            Ajudante.enviarJson(requisicao, Json.categoria(categoria));

        } else if (acao.equals("remover")) {
            sistema.removerCategoria(Ajudante.numero(campos, "id"));
            Ajudante.enviarJson(requisicao, "{\"ok\": true}");

        } else {
            throw new RegraNegocioException("Ação inválida.");
        }
    }
}
