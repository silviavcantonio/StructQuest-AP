package pt.structquest.ap.jogo;

import pt.structquest.ap.modelo.Acesso;
import pt.structquest.ap.modelo.Missao;
import pt.structquest.ap.modelo.ResultadoAvaliacao;
import pt.structquest.ap.modelo.Vistas.ResultadoProgressao;

/** C12: regras de acesso e de atualização do progresso. */
public interface IProgressao {
    Acesso verificarAcesso(String idAtividade, String idAluno, String idMissao);
    ResultadoProgressao aplicarResultado(String idAtividade, String idAluno, Missao missao, ResultadoAvaliacao resultado);
}
