import com.sun.net.httpserver.HttpExchange;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Endereço /api/pessoas
 *   GET                          -> lista clientes e funcionários
 *   POST acao=cadastrar          -> tipo (1 cliente, 2 funcionário) e nome
 *   POST acao=remover            -> id
 */
public class RotaPessoas extends Rota {

    public RotaPessoas(SistemaBanco sistema) {
        super(sistema);
    }

    @Override
    protected void responder(HttpExchange requisicao) throws Exception {
        if (ehGet(requisicao)) {
            List<String> lista = new ArrayList<>();
            for (Pessoa pessoa : sistema.listarPessoas()) {
                lista.add(Json.pessoa(pessoa));
            }
            Ajudante.enviarJson(requisicao, Json.lista(lista));
            return;
        }

        Map<String, String> campos = Ajudante.lerFormulario(requisicao);
        String acao = campos.getOrDefault("acao", "");

        if (acao.equals("cadastrar")) {
            Pessoa pessoa = sistema.cadastrarPessoa(Ajudante.numero(campos, "tipo"), campos.get("nome"));
            System.out.println("Pessoa cadastrada: " + pessoa.getIdPessoa() + " - " + pessoa.getNome());
            Ajudante.enviarJson(requisicao, Json.pessoa(pessoa));

        } else if (acao.equals("remover")) {
            sistema.removerPessoa(Ajudante.numero(campos, "id"));
            Ajudante.enviarJson(requisicao, "{\"ok\": true}");

        } else {
            throw new RegraNegocioException("Ação inválida.");
        }
    }
}
