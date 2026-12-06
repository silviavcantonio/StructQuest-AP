package pt.structquest.ap.eventos;

import pt.structquest.ap.modelo.EventoResposta;
import pt.structquest.ap.persistencia.IRepoEventos;

/** ColetorEventos: recebe os eventos do Motor de Jogo (C14) e guarda-os no repositório (C8). */
public class ColetorEventos implements IRegistoEventos {

    private final IRepoEventos repo;

    public ColetorEventos(IRepoEventos repo) {
        this.repo = repo;
    }

    @Override
    public void registar(EventoResposta evento) {
        repo.guardarEvento(evento);                                   // C8
    }
}
