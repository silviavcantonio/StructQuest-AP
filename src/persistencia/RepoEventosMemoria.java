package pt.structquest.ap.persistencia;

import pt.structquest.ap.modelo.EventoResposta;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/** IRepoEventos em memória. */
public class RepoEventosMemoria implements IRepoEventos {

    private final Map<String, List<EventoResposta>> porAtividade = new ConcurrentHashMap<>();

    @Override
    public void guardarEvento(EventoResposta evento) {
        porAtividade.computeIfAbsent(evento.idAtividade(), k -> new CopyOnWriteArrayList<>()).add(evento);
    }

    @Override
    public List<EventoResposta> listarEventos(String idAtividade) {
        List<EventoResposta> l = porAtividade.get(idAtividade);
        return l == null ? new ArrayList<>() : new ArrayList<>(l);
    }
}
