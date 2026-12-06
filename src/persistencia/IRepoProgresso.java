package pt.structquest.ap.persistencia;

import pt.structquest.ap.modelo.Progresso;

import java.util.List;
import java.util.Optional;

/** Repositório do progresso dos alunos. Guarda e devolve cópias. */
public interface IRepoProgresso {

    // C9 (Progressão)
    Optional<Progresso> obterProgresso(String idAtividade, String idAluno);
    void guardarProgresso(Progresso progresso);

    // C7 (GeradorAnalytics)
    List<Progresso> obterProgressoTurma(String idAtividade);
}
