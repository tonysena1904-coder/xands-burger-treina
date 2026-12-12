import com.sun.net.httpserver.HttpExchange;

import java.io.File;
import java.nio.file.Files;

/**
 * Endereço /  -> entrega os arquivos da pasta "site" (index.html, logo.jpg...)
 */
public class RotaArquivos extends Rota {

    public RotaArquivos(SistemaBanco sistema) {
        super(sistema);
    }

    @Override
    protected void responder(HttpExchange requisicao) throws Exception {
        String caminho = requisicao.getRequestURI().getPath();
        if (caminho.equals("/")) {
            caminho = "/index.html";
        }
        // segurança: não deixa sair da pasta site
        if (caminho.contains("..")) {
            Ajudante.enviar(requisicao, 403, "text/plain", "Proibido".getBytes());
            return;
        }

        File arquivo = new File("site" + caminho);
        if (!arquivo.exists()) {
            Ajudante.enviar(requisicao, 404, "text/plain", "Pagina nao encontrada".getBytes());
            return;
        }

        String tipo = "application/octet-stream";
        if (caminho.endsWith(".html")) tipo = "text/html; charset=utf-8";
        else if (caminho.endsWith(".css")) tipo = "text/css; charset=utf-8";
        else if (caminho.endsWith(".js")) tipo = "text/javascript; charset=utf-8";
        else if (caminho.endsWith(".jpg")) tipo = "image/jpeg";
        else if (caminho.endsWith(".png")) tipo = "image/png";

        Ajudante.enviar(requisicao, 200, tipo, Files.readAllBytes(arquivo.toPath()));
    }
}
