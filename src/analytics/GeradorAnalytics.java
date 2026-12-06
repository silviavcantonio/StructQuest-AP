package pt.structquest.ap.analytics;

import pt.structquest.ap.modelo.EventoResposta;
import pt.structquest.ap.modelo.Progresso;
import pt.structquest.ap.persistencia.IRepoEventos;
import pt.structquest.ap.persistencia.IRepoProgresso;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** GeradorAnalytics: calcula os analytics a partir dos eventos (C6) e do progresso (C7). */
public class GeradorAnalytics implements IConsultaAnalytics {

    private final IRepoEventos repoEv;
    private final IRepoProgresso repoProg;

    public GeradorAnalytics(IRepoEventos repoEv, IRepoProgresso repoProg) {
        this.repoEv = repoEv;
        this.repoProg = repoProg;
    }

    private static Map<String, Object> decl(String name, String type) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("name", name);
        m.put("type", type);
        return m;
    }

    private static Map<String, Object> val(String name, Object value) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("name", name);
        m.put("value", value);
        return m;
    }

    @Override
    public Map<String, Object> listarAnalytics() {
        List<Map<String, Object>> quant = new ArrayList<>();
        quant.add(decl("xp_total", "integer"));
        quant.add(decl("missoes_concluidas", "integer"));
        quant.add(decl("tentativas_totais", "integer"));
        quant.add(decl("respostas_corretas", "integer"));
        quant.add(decl("respostas_erradas", "integer"));
        quant.add(decl("taxa_acerto", "float"));

        List<Map<String, Object>> qual = new ArrayList<>();
        qual.add(decl("estado_atividade", "text/plain"));
        qual.add(decl("missao_com_mais_erros", "text/plain"));

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("quantAnalytics", quant);
        out.put("qualAnalytics", qual);
        return out;
    }

    @Override
    public List<Map<String, Object>> obterAnalytics(String idAtividade) {
        List<EventoResposta> eventos = repoEv.listarEventos(idAtividade);       // C6
        List<Progresso> turma = repoProg.obterProgressoTurma(idAtividade);       // C7
        Map<String, List<EventoResposta>> porAluno =
                eventos.stream().collect(Collectors.groupingBy(EventoResposta::idAluno));

        turma.sort(Comparator.comparing(Progresso::idAluno));
        List<Map<String, Object>> result = new ArrayList<>();
        for (Progresso p : turma) {
            List<EventoResposta> evs = porAluno.getOrDefault(p.idAluno(), List.of());
            int total = evs.size();
            int certas = (int) evs.stream().filter(EventoResposta::correta).count();
            double taxa = total == 0 ? 0.0 : Math.round(100.0 * certas / total) / 100.0;

            List<Map<String, Object>> quant = new ArrayList<>();
            quant.add(val("xp_total", p.xpTotal()));
            quant.add(val("missoes_concluidas", p.missoesConcluidas()));
            quant.add(val("tentativas_totais", total));
            quant.add(val("respostas_corretas", certas));
            quant.add(val("respostas_erradas", total - certas));
            quant.add(val("taxa_acerto", taxa));

            List<Map<String, Object>> qual = new ArrayList<>();
            qual.add(val("estado_atividade", total == 0 ? "sem_respostas" : "em_curso"));
            qual.add(val("missao_com_mais_erros", missaoComMaisErros(evs)));

            Map<String, Object> aluno = new LinkedHashMap<>();
            aluno.put("inveniraStdID", p.idAluno());
            aluno.put("quantAnalytics", quant);
            aluno.put("qualAnalytics", qual);
            result.add(aluno);
        }
        return result;
    }

    private static String missaoComMaisErros(List<EventoResposta> evs) {
        Map<String, Integer> erros = new HashMap<>();
        for (EventoResposta e : evs) {
            if (!e.correta()) erros.merge(e.idMissao(), 1, Integer::sum);
        }
        return erros.entrySet().stream()
                .max(Map.Entry.<String, Integer>comparingByValue().thenComparing(Map.Entry.comparingByKey()))
                .map(Map.Entry::getKey)
                .orElse("nenhuma");
    }
}
