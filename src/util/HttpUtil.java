package pt.structquest.ap.util;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/** Funções auxiliares para ler pedidos e enviar respostas. */
public final class HttpUtil {

    private HttpUtil() {}

    public static final String JSON = "application/json; charset=utf-8";
    public static final String HTML = "text/html; charset=utf-8";

    // ---------------------------------------------------------------- pedido

    /** Parâmetros da query string (?a=1&b=2). */
    public static Map<String, String> query(HttpExchange ex) {
        return parseForm(ex.getRequestURI().getRawQuery());
    }

    /** Decodifica "a=1&b=2" (query string ou application/x-www-form-urlencoded). */
    public static Map<String, String> parseForm(String raw) {
        Map<String, String> m = new LinkedHashMap<>();
        if (raw == null || raw.isEmpty()) return m;
        for (String pair : raw.split("&")) {
            if (pair.isEmpty()) continue;
            int i = pair.indexOf('=');
            String k = i < 0 ? pair : pair.substring(0, i);
            String v = i < 0 ? "" : pair.substring(i + 1);
            m.put(URLDecoder.decode(k, StandardCharsets.UTF_8),
                  URLDecoder.decode(v, StandardCharsets.UTF_8));
        }
        return m;
    }

    public static String readBody(HttpExchange ex) throws IOException {
        try (InputStream in = ex.getRequestBody()) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    public static String contentType(HttpExchange ex) {
        String ct = ex.getRequestHeaders().getFirst("Content-Type");
        return ct == null ? "" : ct.toLowerCase();
    }

    public static boolean isForm(HttpExchange ex) {
        return contentType(ex).contains("application/x-www-form-urlencoded");
    }

    /** Junta a query string com o corpo (JSON ou formulário). O corpo prevalece. */
    public static Map<String, Object> lerPedido(HttpExchange ex) throws IOException {
        Map<String, Object> req = new LinkedHashMap<>(query(ex));
        String body = readBody(ex).trim();
        if (!body.isEmpty()) {
            if (isForm(ex)) req.putAll(parseForm(body));
            else req.putAll(Json.parseObject(body));
        }
        return req;
    }

    /** Valor como texto (números inteiros sem ".0"); null se ausente. */
    public static String texto(Object o) {
        if (o == null) return null;
        if (o instanceof Double d && d == Math.rint(d)) return String.valueOf(d.longValue());
        return String.valueOf(o);
    }

    // ------------------------------------------------------------- resposta

    public static void send(HttpExchange ex, int status, String contentType, String body) throws IOException {
        ex.getResponseHeaders().set("Content-Type", contentType);
        if ("HEAD".equals(ex.getRequestMethod())) {
            ex.sendResponseHeaders(status, -1);
            return;
        }
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }

    public static void sendJson(HttpExchange ex, int status, Object body) throws IOException {
        send(ex, status, JSON, Json.write(body));
    }

    public static void sendError(HttpExchange ex, int status, String message) throws IOException {
        sendJson(ex, status, Map.of("error", message == null ? "Erro" : message));
    }

    /**
     * Envolve um handler: converte ApiException (código próprio), IllegalArgumentException (400)
     * e qualquer outro erro (500) em respostas JSON, em vez de largar a ligação.
     */
    public static HttpHandler safe(HttpHandler h) {
        return ex -> {
            try {
                h.handle(ex);
            } catch (ApiException e) {
                tentarErro(ex, e.status(), e.getMessage());
            } catch (IllegalArgumentException e) {
                tentarErro(ex, 400, e.getMessage());
            } catch (Exception e) {
                e.printStackTrace();
                tentarErro(ex, 500, "Erro interno");
            } finally {
                ex.close();
            }
        };
    }

    private static void tentarErro(HttpExchange ex, int status, String msg) {
        try {
            sendError(ex, status, msg);
        } catch (IOException ignored) {
            // resposta já iniciada ou ligação fechada
        }
    }

    // -------------------------------------------------------------- HTML/URL

    /** Escapa texto para inserir em HTML. */
    public static String esc(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }

    /**
     * URL público do serviço. Ordem: variável BASE_URL; senão, protocolo (X-Forwarded-Proto,
     * enviado pelo proxy do Render) e cabeçalho Host do pedido.
     */
    public static String baseUrl(HttpExchange ex) {
        String env = System.getenv("BASE_URL");
        if (env != null && !env.isBlank()) return env.trim().replaceAll("/+$", "");
        String proto = ex.getRequestHeaders().getFirst("X-Forwarded-Proto");
        proto = (proto != null && proto.trim().toLowerCase().startsWith("https")) ? "https" : "http";
        String host = ex.getRequestHeaders().getFirst("Host");
        if (host == null || host.isBlank()) host = "localhost";
        return proto + "://" + host;
    }
}
