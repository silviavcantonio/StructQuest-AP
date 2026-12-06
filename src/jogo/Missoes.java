package pt.structquest.ap.jogo;

import pt.structquest.ap.eventos.IRegistoEventos;
import pt.structquest.ap.modelo.Acesso;
import pt.structquest.ap.modelo.Config;
import pt.structquest.ap.modelo.EventoResposta;
import pt.structquest.ap.modelo.Missao;
import pt.structquest.ap.modelo.ResultadoAvaliacao;
import pt.structquest.ap.modelo.Vistas.MissaoVista;
import pt.structquest.ap.modelo.Vistas.ResultadoProgressao;
import pt.structquest.ap.modelo.Vistas.ResultadoSubmissao;
import pt.structquest.ap.persistencia.IRepoConfig;
import pt.structquest.ap.util.ApiException;

/**
 * Missões: orquestra o início e a submissão de uma missão.
 * Lê a missão (C11), verifica acesso e aplica o resultado (C12), corrige (C13) e regista o evento (C14).
 */
public class Missoes implements IMissao {

    private final IRepoConfig repoCfg;
    private final IRegistoEventos eventos;
    private final IProgressao progressao;
    private final IAvaliacao avaliacao;

    public Missoes(IRepoConfig repoCfg, IRegistoEventos eventos, IProgressao progressao, IAvaliacao avaliacao) {
        this.repoCfg = repoCfg;
        this.eventos = eventos;
        this.progressao = progressao;
        this.avaliacao = avaliacao;
    }

    @Override
    public MissaoVista iniciarMissao(String idAtividade, String idAluno, String idMissao) {
        Missao m = missaoComAcesso(idAtividade, idAluno, idMissao);
        return new MissaoVista(m.id(), m.titulo(), m.tipo(), m.enunciado(), m.codigo(), m.opcoes(), m.xpBase());
    }

    @Override
    public ResultadoSubmissao submeterResposta(String idAtividade, String idAluno, String idMissao, String resposta) {
        if (resposta == null || resposta.isBlank()) {
            throw new IllegalArgumentException("Falta a resposta");
        }
        Missao m = missaoComAcesso(idAtividade, idAluno, idMissao);

        ResultadoAvaliacao res = avaliacao.corrigir(m, resposta);                         // C13
        ResultadoProgressao rp = progressao.aplicarResultado(idAtividade, idAluno, m, res); // C12
        eventos.registar(new EventoResposta(idAtividade, idAluno, m.id(), res.correta(),   // C14
                rp.tentativa(), rp.xpGanho(), System.currentTimeMillis()));

        Config cfg = repoCfg.obterConfig(idAtividade).orElse(Config.padrao());
        String feedback = res.correta() ? "Resposta correta!" : "Resposta incorreta.";
        if (Config.MODO_TREINO.equals(cfg.modo()) && res.explicacao() != null) {
            feedback += " " + res.explicacao();
        }
        return new ResultadoSubmissao(res.correta(), feedback, rp.xpGanho(), rp.xpTotal(),
                rp.missaoConcluida(), rp.tentativasRestantes());
    }

    private Missao missaoComAcesso(String idAtividade, String idAluno, String idMissao) {
        Missao m = repoCfg.obterMissao(idMissao)                                         // C11
                .orElseThrow(() -> new ApiException(404, "Missão desconhecida: " + idMissao));
        Acesso a = progressao.verificarAcesso(idAtividade, idAluno, idMissao);           // C12
        if (!a.permitido()) throw new ApiException(403, a.motivo());
        return m;
    }
}
