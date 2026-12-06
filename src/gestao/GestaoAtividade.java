package pt.structquest.ap.gestao;

import pt.structquest.ap.modelo.Config;
import pt.structquest.ap.modelo.Instancia;
import pt.structquest.ap.persistencia.IRepoConfig;
import pt.structquest.ap.util.HttpUtil;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** GestaoAtividade: esquema de parâmetros, formulário do docente, configuração e criação de instâncias. */
public class GestaoAtividade implements IGestaoAtividade {

    private final IRepoConfig repo;

    public GestaoAtividade(IRepoConfig repo) {
        this.repo = repo;
    }

    private static Map<String, Object> param(String name, String type) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("name", name);
        m.put("type", type);
        return m;
    }

    @Override
    public List<Map<String, Object>> obterParametros() {
        List<Map<String, Object>> l = new ArrayList<>();
        l.add(param("mundos_ativos", "text/plain"));
        l.add(param("modo", "text/plain"));
        l.add(param("max_tentativas", "integer"));
        l.add(param("desbloqueio_sequencial", "boolean"));
        l.add(param("xp_bonus_primeira_tentativa", "integer"));
        l.add(param("penalizacao_erro_xp", "integer"));
        return l;
    }

    @Override
    public Config guardarConfig(String idAtividade, Map<String, Object> params) {
        Config base = repo.obterConfig(idAtividade).orElse(Config.padrao());
        Config nova = Config.deMapa(params, base);
        repo.guardarConfig(idAtividade, nova);                           // C5
        return nova;
    }

    @Override
    public Instancia criarInstancia(String idAtividade) {
        if (repo.obterConfig(idAtividade).isEmpty()) {
            repo.guardarConfig(idAtividade, Config.padrao());            // C5
        }
        return repo.obterInstancia(idAtividade).orElseGet(() -> {
            Instancia inst = new Instancia(idAtividade, System.currentTimeMillis());
            repo.guardarInstancia(inst);                                 // C5
            return inst;
        });
    }

    @Override
    public String obterFormulario(String idAtividade, String mensagem) {
        boolean criada = repo.obterInstancia(idAtividade).isPresent();
        Map<String, Object> valores = repo.obterConfig(idAtividade).orElse(Config.padrao()).paraMapa();

        StringBuilder sb = new StringBuilder();
        sb.append("<h1>StructQuest – configuração</h1>");
        sb.append("<p>Atividade: <code>").append(HttpUtil.esc(idAtividade)).append("</code></p>");
        if (mensagem != null) sb.append("<p class=\"msg\">").append(HttpUtil.esc(mensagem)).append("</p>");
        if (!criada) {
            sb.append("<p class=\"msg\">A instância ainda não foi criada (deploy). A configuração fica guardada e é usada no deploy.</p>");
        }
        sb.append("<form method=\"post\" action=\"/config?activityID=")
          .append(URLEncoder.encode(idAtividade, StandardCharsets.UTF_8)).append("\">");
        for (Map<String, Object> p : obterParametros()) {
            String name = (String) p.get("name");
            String type = (String) p.get("type");
            Object v = valores.get(name);
            sb.append("<label>").append(HttpUtil.esc(name)).append("</label>");
            switch (type) {
                case "boolean" -> sb.append("<input type=\"checkbox\" name=\"").append(HttpUtil.esc(name)).append("\"")
                        .append(Boolean.TRUE.equals(v) ? " checked" : "").append(">");
                case "integer" -> sb.append("<input type=\"number\" min=\"0\" name=\"").append(HttpUtil.esc(name))
                        .append("\" value=\"").append(HttpUtil.esc(String.valueOf(v))).append("\">");
                default -> sb.append("<input type=\"text\" name=\"").append(HttpUtil.esc(name))
                        .append("\" value=\"").append(HttpUtil.esc(String.valueOf(v))).append("\">");
            }
        }
        sb.append("<p class=\"nota\">mundos_ativos: <code>listas</code>, <code>pilhas_filas</code>, <code>arvores</code> "
                + "(separados por vírgulas, pela ordem pretendida) · modo: <code>treino</code> ou <code>avaliativo</code> · "
                + "max_tentativas: 0 = ilimitadas.</p>");
        sb.append("<button type=\"submit\">Guardar</button></form>");
        return Paginas.pagina("Configuração", sb.toString());
    }
}
