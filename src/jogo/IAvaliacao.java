package pt.structquest.ap.jogo;

import pt.structquest.ap.modelo.Missao;
import pt.structquest.ap.modelo.ResultadoAvaliacao;

/** C13: correção de uma resposta. */
public interface IAvaliacao {
    ResultadoAvaliacao corrigir(Missao missao, String resposta);
}
