package pt.structquest.ap.api;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import pt.structquest.ap.jogo.IMapa;
import pt.structquest.ap.jogo.IMissao;
import pt.structquest.ap.util.ApiException;
import pt.structquest.ap.util.HttpUtil;

import java.io.IOException;
import java.util.Map;

/**
 * JogoAPI (adaptador aluno): página e API do aluno, que delegam no Motor de Jogo (C3 e C4).
 *
 *   GET   /activity?activityID=&studentID=              X4  abrirAtividade(id): página do aluno
 *   GET   /api/mapa?activityID=&studentID=              X4  obterMapa()
 *   POST  /api/missao/iniciar?activityID=&studentID=&missionID=   X4  iniciarMissao(id)
 *   POST  /api/missao/submeter  (JSON ou formulário)    X4  submeterResposta(id, resp)
 *
 * O identificador do aluno é lido de "studentID" (ou "inveniraStdID"). Confirmar como a
 * Inven!RA o envia.
 */
public class JogoAPI {

    private final IMapa mapa;
    private final IMissao missao;

    public JogoAPI(IMapa mapa, IMissao missao) {
        this.mapa = mapa;
        this.missao = missao;
    }

    public void register(HttpServer server) {
        server.createContext("/activity", HttpUtil.safe(this::handleActivity));
        server.createContext("/api/mapa", HttpUtil.safe(this::handleMapa));
        server.createContext("/api/missao/iniciar", HttpUtil.safe(this::handleIniciar));
        server.createContext("/api/missao/submeter", HttpUtil.safe(this::handleSubmeter));
    }

    private void handleActivity(HttpExchange ex) throws IOException {
        exigirMetodo(ex, "GET", "HEAD");
        Map<String, Object> req = HttpUtil.lerPedido(ex);
        String idAtividade = obrigatorio(req, "activityID");
        String idAluno = idAluno(req);
        mapa.obterMapa(idAtividade, idAluno);                                      // C3: valida e regista o aluno
        HttpUtil.send(ex, 200, HttpUtil.HTML, PaginaAluno.html(idAtividade, idAluno));
    }

    private void handleMapa(HttpExchange ex) throws IOException {
        exigirMetodo(ex, "GET");
        Map<String, Object> req = HttpUtil.lerPedido(ex);
        HttpUtil.sendJson(ex, 200, mapa.obterMapa(obrigatorio(req, "activityID"), idAluno(req)));   // C3
    }

    private void handleIniciar(HttpExchange ex) throws IOException {
        exigirMetodo(ex, "POST");
        Map<String, Object> req = HttpUtil.lerPedido(ex);
        HttpUtil.sendJson(ex, 200, missao.iniciarMissao(                                             // C4
                obrigatorio(req, "activityID"), idAluno(req), obrigatorio(req, "missionID")));
    }

    private void handleSubmeter(HttpExchange ex) throws IOException {
        exigirMetodo(ex, "POST");
        Map<String, Object> req = HttpUtil.lerPedido(ex);
        HttpUtil.sendJson(ex, 200, missao.submeterResposta(                                          // C4
                obrigatorio(req, "activityID"), idAluno(req), obrigatorio(req, "missionID"),
                HttpUtil.texto(req.get("resposta"))));
    }

    // ------------------------------------------------------------ auxiliares

    private static void exigirMetodo(HttpExchange ex, String... permitidos) {
        for (String m : permitidos) if (m.equals(ex.getRequestMethod())) return;
        throw new ApiException(405, "Método não permitido");
    }

    private static String obrigatorio(Map<String, Object> req, String campo) {
        String v = HttpUtil.texto(req.get(campo));
        if (v == null || v.isBlank()) throw new IllegalArgumentException("Falta o campo " + campo);
        return v;
    }

    private static String idAluno(Map<String, Object> req) {
        String v = HttpUtil.texto(req.get("studentID"));
        if (v == null || v.isBlank()) v = HttpUtil.texto(req.get("inveniraStdID"));
        if (v == null || v.isBlank()) throw new IllegalArgumentException("Falta o campo studentID");
        return v;
    }
}
