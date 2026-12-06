package pt.structquest.ap.persistencia;

import pt.structquest.ap.modelo.Config;
import pt.structquest.ap.modelo.Instancia;
import pt.structquest.ap.modelo.Mundo;
import pt.structquest.ap.modelo.Missao;

import java.util.List;
import java.util.Optional;

/** Repositório de configuração, instâncias e conteúdo (mundos e missões). */
public interface IRepoConfig {

    // C5 (GestaoAtividade)
    void guardarConfig(String idAtividade, Config cfg);
    Optional<Config> obterConfig(String idAtividade);
    void guardarInstancia(Instancia inst);

    /** Extensão ao diagrama: necessária para saber se o deploy já foi feito. */
    Optional<Instancia> obterInstancia(String idAtividade);

    // C10 (Progressão)
    List<Mundo> obterEstruturaMundos(String idAtividade);

    // C11 (Missões)
    Optional<Missao> obterMissao(String idMissao);
}
