package pt.structquest.ap.modelo;

/** Evento registado por cada resposta submetida; é a base dos analytics. */
public record EventoResposta(String idAtividade,
                             String idAluno,
                             String idMissao,
                             boolean correta,
                             int tentativa,
                             int xpGanho,
                             long instante) {}
