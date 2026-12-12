import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.OutputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Métodos de apoio das rotas: responder ao navegador e ler o formulário que ele mandou.
 */
public class Ajudante {

    // Envia uma resposta para o navegador (código 200 = deu certo, 400 = erro de regra, 500 = erro no servidor)
    public static void enviar(HttpExchange requisicao, int codigo, String tipo, byte[] conteudo) throws IOException {
        requisicao.getResponseHeaders().set("Content-Type", tipo);
        requisicao.sendResponseHeaders(codigo, conteudo.length);
        OutputStream saida = requisicao.getResponseBody();
        saida.write(conteudo);
        saida.close();
    }

    public static void enviarJson(HttpExchange requisicao, String json) throws IOException {
        enviar(requisicao, 200, "application/json; charset=utf-8", json.getBytes(StandardCharsets.UTF_8));
    }

    public static void enviarErro(HttpExchange requisicao, int codigo, String mensagem) throws IOException {
        String json = "{\"erro\": " + Json.texto(mensagem) + "}";
        enviar(requisicao, codigo, "application/json; charset=utf-8", json.getBytes(StandardCharsets.UTF_8));
    }

    // Lê o formulário enviado pelo site.
    // Chega assim: acao=cadastrar&nome=Maria&tipo=1
    // Vira um Map:  acao -> cadastrar,  nome -> Maria,  tipo -> 1
    public static Map<String, String> lerFormulario(HttpExchange requisicao) throws IOException {
        String corpo = new String(requisicao.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        Map<String, String> campos = new HashMap<>();

        if (corpo.isEmpty()) {
            return campos;
        }
        for (String par : corpo.split("&")) {
            String[] partes = par.split("=", 2);
            String chave = URLDecoder.decode(partes[0], StandardCharsets.UTF_8);
            String valor = partes.length > 1 ? URLDecoder.decode(partes[1], StandardCharsets.UTF_8) : "";
            campos.put(chave, valor.trim());
        }
        return campos;
    }

    // Converte um campo do formulário em número; se vier errado, avisa com uma mensagem clara
    public static int numero(Map<String, String> campos, String nome) {
        try {
            return Integer.parseInt(campos.get(nome));
        } catch (NumberFormatException erro) {
            throw new RegraNegocioException("Campo " + nome + " inválido.");
        }
    }
}
