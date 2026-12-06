package pt.structquest.ap.gestao;

import pt.structquest.ap.modelo.Config;
import pt.structquest.ap.modelo.Instancia;

import java.util.List;
import java.util.Map;

/** C1: operações de gestão da atividade usadas pelo ProviderAPI. */
public interface IGestaoAtividade {

    /** Página HTML de configuração (config_url). "mensagem" pode ser null. */
    String obterFormulario(String idAtividade, String mensagem);

    /** Esquema de parâmetros (json_params_url). */
    List<Map<String, Object>> obterParametros();

    /** Valida e guarda a configuração; lança IllegalArgumentException se for inválida. */
    Config guardarConfig(String idAtividade, Map<String, Object> params);

    /** Cria a instância (deploy). É idempotente: repetir o deploy devolve a mesma instância. */
    Instancia criarInstancia(String idAtividade);
}
