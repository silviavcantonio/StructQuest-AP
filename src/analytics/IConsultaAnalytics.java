package pt.structquest.ap.analytics;

import java.util.List;
import java.util.Map;

/** C2: consulta de analytics usada pelo ProviderAPI. */
public interface IConsultaAnalytics {

    /** Analytics declarados (analytics_list_url): {quantAnalytics[], qualAnalytics[]}. */
    Map<String, Object> listarAnalytics();

    /** Valores por aluno (analytics_url). Lista vazia se não há dados. */
    List<Map<String, Object>> obterAnalytics(String idAtividade);
}
