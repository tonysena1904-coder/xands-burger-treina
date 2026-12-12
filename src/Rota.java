import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.sql.SQLException;

/**
 * CLASSE-MÃE (abstrata) de todas as rotas do site.
 *
 * - Implementa a interface HttpHandler do Java: o servidor chama handle() a cada requisição.
 * - Cada rota filha escreve o seu próprio responder()  ->  POLIMORFISMO.
 * - Os erros são tratados UMA vez só, aqui (igual ao try/catch do Main no Terminal).
 */
public abstract class Rota implements HttpHandler {

    // Todas as rotas usam o mesmo SistemaBanco (recebido pelo construtor)
    protected final SistemaBanco sistema;

    public Rota(SistemaBanco sistema) {
        this.sistema = sistema;
    }

    @Override
    public void handle(HttpExchange requisicao) throws IOException {
        try {
            responder(requisicao);

        } catch (RegraNegocioException | IllegalArgumentException | IllegalStateException erro) {
            // erro de regra de negócio: a mensagem vai direto para a tela
            Ajudante.enviarErro(requisicao, 400, erro.getMessage());

        } catch (SQLException erro) {
            System.out.println("Erro no banco: " + erro.getMessage());
            Ajudante.enviarErro(requisicao, 500, "Erro no banco de dados: " + erro.getMessage());

        } catch (Exception erro) {
            System.out.println("Erro: " + erro);
            Ajudante.enviarErro(requisicao, 500, "Erro no servidor: " + erro.getMessage());
        }
    }

    protected abstract void responder(HttpExchange requisicao) throws Exception;

    // GET = o site está pedindo dados; POST = o site está mandando dados
    protected boolean ehGet(HttpExchange requisicao) {
        return requisicao.getRequestMethod().equals("GET");
    }
}
