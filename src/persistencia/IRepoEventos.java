package pt.structquest.ap.persistencia;

import pt.structquest.ap.modelo.EventoResposta;

import java.util.List;

/** Repositório de eventos de resposta. */
public interface IRepoEventos {

    // C8 (ColetorEventos)
    void guardarEvento(EventoResposta evento);

    // C6 (GeradorAnalytics)
    List<EventoResposta> listarEventos(String idAtividade);
}
