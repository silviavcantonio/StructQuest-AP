package pt.structquest.ap.jogo;

import pt.structquest.ap.modelo.Acesso;
import pt.structquest.ap.modelo.Config;
import pt.structquest.ap.modelo.Missao;
import pt.structquest.ap.modelo.Mundo;
import pt.structquest.ap.modelo.Progresso;
import pt.structquest.ap.modelo.Progresso.EstadoMissao;
import pt.structquest.ap.modelo.ResultadoAvaliacao;
import pt.structquest.ap.modelo.Vistas.MapaAluno;
import pt.structquest.ap.modelo.Vistas.MissaoNoMapa;
import pt.structquest.ap.modelo.Vistas.MundoVista;
import pt.structquest.ap.modelo.Vistas.ResultadoProgressao;
import pt.structquest.ap.persistencia.IRepoConfig;
import pt.structquest.ap.persistencia.IRepoProgresso;
import pt.structquest.ap.util.ApiException;

import java.util.ArrayList;
import java.util.List;

/**
 * Progressão: desbloqueio de missões, XP e estado do aluno.
 * Lê a estrutura de mundos (C10) e lê/grava o progresso (C9).
 */
public class Progressao implements IProgressao, IMapa {

    private static final String CONCLUIDA = "concluida";
    private static final String DISPONIVEL = "disponivel";
    private static final String BLOQUEADA = "bloqueada";
    private static final String ESGOTADA = "esgotada";

    private record Linha(Mundo mundo, Missao missao, String estado) {}

    private final IRepoProgresso repoProg;
    private final IRepoConfig repoCfg;

    public Progressao(IRepoProgresso repoProg, IRepoConfig repoCfg) {
        this.repoProg = repoProg;
        this.repoCfg = repoCfg;
    }

    // ------------------------------------------------------------------ C3

    @Override
    public synchronized MapaAluno obterMapa(String idAtividade, String idAluno) {
        exigirInstancia(idAtividade);
        Progresso p = obterOuCriar(idAtividade, idAluno);
        List<Linha> linhas = calcular(idAtividade, p);

        List<MundoVista> mundos = new ArrayList<>();
        MundoVista atual = null;
        List<MissaoNoMapa> missoesAtual = null;
        String idMundoAtual = null;
        for (Linha l : linhas) {
            if (!l.mundo().id().equals(idMundoAtual)) {
                idMundoAtual = l.mundo().id();
                missoesAtual = new ArrayList<>();
                atual = new MundoVista(l.mundo().id(), l.mundo().nome(), missoesAtual);
                mundos.add(atual);
            }
            Missao m = l.missao();
            missoesAtual.add(new MissaoNoMapa(m.id(), m.titulo(), m.tipo(), m.xpBase(), l.estado()));
        }
        int concluidas = (int) linhas.stream().filter(l -> CONCLUIDA.equals(l.estado())).count();
        return new MapaAluno(idAtividade, idAluno, p.xpTotal(), concluidas, linhas.size(), mundos);
    }

    // ----------------------------------------------------------------- C12

    @Override
    public synchronized Acesso verificarAcesso(String idAtividade, String idAluno, String idMissao) {
        exigirInstancia(idAtividade);
        Progresso p = obterOuCriar(idAtividade, idAluno);
        for (Linha l : calcular(idAtividade, p)) {
            if (!l.missao().id().equals(idMissao)) continue;
            return switch (l.estado()) {
                case DISPONIVEL -> Acesso.permitir();
                case CONCLUIDA -> Acesso.negar("Missão já concluída.");
                case ESGOTADA -> Acesso.negar("Número máximo de tentativas esgotado.");
                default -> Acesso.negar("Missão bloqueada: conclui primeiro a missão anterior.");
            };
        }
        return Acesso.negar("Esta missão não faz parte da atividade.");
    }

    @Override
    public synchronized ResultadoProgressao aplicarResultado(String idAtividade, String idAluno,
                                                             Missao missao, ResultadoAvaliacao resultado) {
        Config cfg = repoCfg.obterConfig(idAtividade).orElse(Config.padrao());
        Progresso p = obterOuCriar(idAtividade, idAluno);
        EstadoMissao e = p.estado(missao.id());

        e.tentativas++;
        int xp = 0;
        if (resultado.correta()) {
            xp = Math.max(0, missao.xpBase() - e.erros * cfg.penalizacaoErroXp());
            if (e.tentativas == 1) xp += cfg.xpBonusPrimeiraTentativa();
            e.concluida = true;
            e.xpGanho = xp;
            p.adicionarXp(xp);
        } else {
            e.erros++;
        }
        repoProg.guardarProgresso(p);                                    // C9

        int restantes = cfg.maxTentativas() == 0 ? -1 : Math.max(0, cfg.maxTentativas() - e.tentativas);
        return new ResultadoProgressao(e.tentativas, xp, p.xpTotal(), e.concluida, restantes);
    }

    // ----------------------------------------------------------- auxiliares

    private void exigirInstancia(String idAtividade) {
        if (repoCfg.obterInstancia(idAtividade).isEmpty()) {
            throw new ApiException(404, "Atividade desconhecida: " + idAtividade);
        }
    }

    private Progresso obterOuCriar(String idAtividade, String idAluno) {
        return repoProg.obterProgresso(idAtividade, idAluno).orElseGet(() -> {
            Progresso novo = new Progresso(idAtividade, idAluno);
            repoProg.guardarProgresso(novo);                             // C9
            return novo;
        });
    }

    /** Missões da atividade, pela ordem dos mundos, com o estado de cada uma para este aluno. */
    private List<Linha> calcular(String idAtividade, Progresso p) {
        Config cfg = repoCfg.obterConfig(idAtividade).orElse(Config.padrao());
        List<Mundo> mundos = repoCfg.obterEstruturaMundos(idAtividade);  // C10
        List<Linha> out = new ArrayList<>();
        boolean anteriorResolvida = true;
        for (Mundo mu : mundos) {
            for (Missao m : mu.missoes()) {
                EstadoMissao e = p.estadoDe(m.id());
                String estado;
                if (e.concluida) estado = CONCLUIDA;
                else if (cfg.maxTentativas() > 0 && e.tentativas >= cfg.maxTentativas()) estado = ESGOTADA;
                else if (cfg.desbloqueioSequencial() && !anteriorResolvida) estado = BLOQUEADA;
                else estado = DISPONIVEL;
                out.add(new Linha(mu, m, estado));
                anteriorResolvida = CONCLUIDA.equals(estado) || ESGOTADA.equals(estado);
            }
        }
        return out;
    }
}
