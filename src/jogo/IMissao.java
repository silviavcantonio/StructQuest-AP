package pt.structquest.ap.jogo;

import pt.structquest.ap.modelo.Vistas.MissaoVista;
import pt.structquest.ap.modelo.Vistas.ResultadoSubmissao;

/** C4: iniciar uma missão e submeter a resposta. */
public interface IMissao {
    MissaoVista iniciarMissao(String idAtividade, String idAluno, String idMissao);
    ResultadoSubmissao submeterResposta(String idAtividade, String idAluno, String idMissao, String resposta);
}
