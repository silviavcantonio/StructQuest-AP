package pt.structquest.ap.api;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import pt.structquest.ap.analytics.IConsultaAnalytics;
import pt.structquest.ap.gestao.IGestaoAtividade;
import pt.structquest.ap.modelo.Config;
import pt.structquest.ap.util.ApiException;
import pt.structquest.ap.util.HttpUtil;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * ProviderAPI (adaptador Inven!RA): recebe os pedidos HTTP da plataforma e do docente e
 * delega em GestaoAtividade (C1) e GeradorAnalytics (C2).
 *
 *   GET        /                mensagem de atividade ativa (também serve de health check)
 *   GET        /config          X1  obterPaginaConfig()   (config_url)
 *   POST       /config          X1  guardarConfig(cfg)
 *   GET        /params          X1  obterParametros()     (json_params_url)
 *   GET|POST   /deploy          X2  deployAtividade(id)   (deploy_url)
 *   GET        /analytics-list  X3  listarAnalytics()     (analytics_list_url)
 *   GET|POST   /analytics       X3  obterAnalytics(id)    (analytics_url)
 *
 * NOTA: caminhos, métodos HTTP e nomes dos campos são os assumidos nas propostas anteriores.
 * Confirmar no documento "Activity Providers na Inven!RA".
 */
public class ProviderAPI {

    private final IGestaoAtividade gestao;
    private final IConsultaAnalytics consulta;

    public ProviderAPI(IGestaoAtividade gestao, IConsultaAnalytics consulta) {
        this.gestao = gestao;
        this.consulta = consulta;
    }

    public void register(HttpServer server) {
        server.createContext("/", HttpUtil.safe(this::handleRoot));
        server.createContext("/config", HttpUtil.safe(this::handleConfig));
        server.createContext("/params", HttpUtil.safe(this::handleParams));
        server.createContext("/deploy", HttpUtil.safe(this::handleDeploy));
        server.createContext("/analytics-list", HttpUtil.safe(this::handleAnalyticsList));
        server.createContext("/analytics", HttpUtil.safe(this::handleAnalytics));
    }

    // ------------------------------------------------------ mensagem inicial

    private void handleRoot(HttpExchange ex) throws IOException {
        String path = ex.getRequestURI().getPath();
        if (!"/".equals(path) && !path.isEmpty()) {
            throw new ApiException(404, "Caminho desconhecido: " + path);
        }
        exigirMetodo(ex, "GET", "HEAD");
        String base = HttpUtil.baseUrl(ex);
        Map<String, Object> endpoints = new LinkedHashMap<>();
        endpoints.put("config_url", base + "/config");
        endpoints.put("json_params_url", base + "/params");
        endpoints.put("deploy_url", base + "/deploy");
        endpoints.put("analytics_list_url", base + "/analytics-list");
        endpoints.put("analytics_url", base + "/analytics");

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("status", "ativo");
        out.put("mensagem", "StructQuest Activity Provider ativo");
        out.put("endpoints", endpoints);
        HttpUtil.sendJson(ex, 200, out);
    }

    // ------------------------------------------------------------------ X1

    private void handleConfig(HttpExchange ex) throws IOException {
        String idAtividade = idObrigatorio(HttpUtil.query(ex).get("activityID"));
        String metodo = ex.getRequestMethod();
        if ("GET".equals(metodo)) {
            HttpUtil.send(ex, 200, HttpUtil.HTML, gestao.obterFormulario(idAtividade, null));
        } else if ("POST".equals(metodo)) {
            if (HttpUtil.isForm(ex)) {
                Map<String, Object> params = formularioTipado(HttpUtil.parseForm(HttpUtil.readBody(ex)));
                gestao.guardarConfig(idAtividade, params);                         // C1
                HttpUtil.send(ex, 200, HttpUtil.HTML, gestao.obterFormulario(idAtividade, "Configuração guardada."));
            } else {
                Map<String, Object> params = HttpUtil.lerPedido(ex);
                Config cfg = gestao.guardarConfig(idAtividade, params);            // C1
                Map<String, Object> out = new LinkedHashMap<>();
                out.put("status", "ok");
                out.put("config", cfg.paraMapa());
                HttpUtil.sendJson(ex, 200, out);
            }
        } else {
            throw new ApiException(405, "Método não permitido");
        }
    }

    /** Converte o formulário HTML para os tipos do esquema (checkbox ausente = false). */
    private Map<String, Object> formularioTipado(Map<String, String> form) {
        Map<String, Object> out = new LinkedHashMap<>();
        for (Map<String, Object> p : gestao.obterParametros()) {
            String nome = (String) p.get("name");
            String tipo = (String) p.get("type");
            if ("boolean".equals(tipo)) {
                out.put(nome, form.containsKey(nome));
            } else if (form.containsKey(nome) && !form.get(nome).isBlank()) {
                out.put(nome, form.get(nome));
            }
        }
        return out;
    }

    private void handleParams(HttpExchange ex) throws IOException {
        exigirMetodo(ex, "GET");
        HttpUtil.sendJson(ex, 200, gestao.obterParametros());                      // C1
    }

    // ------------------------------------------------------------------ X2

    private void handleDeploy(HttpExchange ex) throws IOException {
        exigirMetodo(ex, "GET", "POST");
        Map<String, Object> req = HttpUtil.lerPedido(ex);
        String idAtividade = idObrigatorio(HttpUtil.texto(req.get("activityID")));

        // Parâmetros: ou vêm em "params", ou são os restantes campos do pedido.
        Map<String, Object> params = new LinkedHashMap<>();
        if (req.get("params") instanceof Map<?, ?> m) {
            for (Map.Entry<?, ?> e : m.entrySet()) params.put(String.valueOf(e.getKey()), e.getValue());
        } else {
            params.putAll(req);
            params.remove("activityID");
        }
        if (!params.isEmpty()) gestao.guardarConfig(idAtividade, params);          // C1
        gestao.criarInstancia(idAtividade);                                        // C1

        String url = HttpUtil.baseUrl(ex) + "/activity?activityID="
                + URLEncoder.encode(idAtividade, StandardCharsets.UTF_8);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("activityURL", url);
        HttpUtil.sendJson(ex, 200, out);
    }

    // ------------------------------------------------------------------ X3

    private void handleAnalyticsList(HttpExchange ex) throws IOException {
        exigirMetodo(ex, "GET");
        HttpUtil.sendJson(ex, 200, consulta.listarAnalytics());                    // C2
    }

    private void handleAnalytics(HttpExchange ex) throws IOException {
        exigirMetodo(ex, "GET", "POST");
        Map<String, Object> req = HttpUtil.lerPedido(ex);
        String idAtividade = idObrigatorio(HttpUtil.texto(req.get("activityID")));
        HttpUtil.sendJson(ex, 200, consulta.obterAnalytics(idAtividade));          // C2
    }

    // ------------------------------------------------------------ auxiliares

    private static void exigirMetodo(HttpExchange ex, String... permitidos) {
        for (String m : permitidos) if (m.equals(ex.getRequestMethod())) return;
        throw new ApiException(405, "Método não permitido");
    }

    private static String idObrigatorio(String id) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Falta o campo activityID");
        return id;
    }
}
