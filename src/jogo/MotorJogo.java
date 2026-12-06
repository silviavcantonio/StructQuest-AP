package pt.structquest.ap.jogo;

import pt.structquest.ap.eventos.IRegistoEventos;
import pt.structquest.ap.modelo.Vistas.MapaAluno;
import pt.structquest.ap.modelo.Vistas.MissaoVista;
import pt.structquest.ap.modelo.Vistas.ResultadoSubmissao;
import pt.structquest.ap.persistencia.IRepoConfig;
import pt.structquest.ap.persistencia.IRepoProgresso;

/**
 * MotorJogo (componente composto): expõe IMapa (pMapa) e IMissao (pMissao) e delega nos
 * subcomponentes Progressão e Missões. Avaliação é usada pelas Missões (C13).
 */
public class MotorJogo implements IMapa, IMissao {

    private final Progressao progressao;
    private final Missoes missoes;

    public MotorJogo(IRepoConfig repoCfg, IRepoProgresso repoProg, IRegistoEventos eventos) {
        Avaliacao avaliacao = new Avaliacao();
        this.progressao = new Progressao(repoProg, repoCfg);
        this.missoes = new Missoes(repoCfg, eventos, progressao, avaliacao);
    }

    @Override
    public MapaAluno obterMapa(String idAtividade, String idAluno) {
        return progressao.obterMapa(idAtividade, idAluno);
    }

    @Override
    public MissaoVista iniciarMissao(String idAtividade, String idAluno, String idMissao) {
        return missoes.iniciarMissao(idAtividade, idAluno, idMissao);
    }

    @Override
    public ResultadoSubmissao submeterResposta(String idAtividade, String idAluno, String idMissao, String resposta) {
        return missoes.submeterResposta(idAtividade, idAluno, idMissao, resposta);
    }
}
