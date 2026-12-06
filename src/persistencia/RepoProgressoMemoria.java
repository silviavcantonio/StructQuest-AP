package pt.structquest.ap.persistencia;

import pt.structquest.ap.modelo.Progresso;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/** IRepoProgresso em memória. Guarda e devolve cópias para evitar alterações partilhadas. */
public class RepoProgressoMemoria implements IRepoProgresso {

    private final Map<String, Map<String, Progresso>> dados = new ConcurrentHashMap<>();

    @Override
    public Optional<Progresso> obterProgresso(String idAtividade, String idAluno) {
        Map<String, Progresso> turma = dados.get(idAtividade);
        Progresso p = turma == null ? null : turma.get(idAluno);
        return Optional.ofNullable(p == null ? null : p.copia());
    }

    @Override
    public void guardarProgresso(Progresso progresso) {
        dados.computeIfAbsent(progresso.idAtividade(), k -> new ConcurrentHashMap<>())
             .put(progresso.idAluno(), progresso.copia());
    }

    @Override
    public List<Progresso> obterProgressoTurma(String idAtividade) {
        List<Progresso> out = new ArrayList<>();
        Map<String, Progresso> turma = dados.get(idAtividade);
        if (turma != null) for (Progresso p : turma.values()) out.add(p.copia());
        return out;
    }
}
