package pt.structquest.ap.modelo;

import java.util.List;

/** Objetos devolvidos ao aluno pela API de jogo. Os campos viram chaves do JSON. */
public final class Vistas {

    private Vistas() {}

    /** Missão no mapa. estado: concluida | disponivel | bloqueada | esgotada. */
    public record MissaoNoMapa(String id, String titulo, String tipo, int xpBase, String estado) {}

    public record MundoVista(String id, String nome, List<MissaoNoMapa> missoes) {}

    public record MapaAluno(String idAtividade, String idAluno, int xpTotal,
                            int missoesConcluidas, int missoesTotal, List<MundoVista> mundos) {}

    /** Missão enviada ao aluno: nunca inclui a resposta nem a explicação. */
    public record MissaoVista(String id, String titulo, String tipo, String enunciado,
                              String codigo, List<String> opcoes, int xpBase) {}

    /** Resultado de aplicar uma correção ao progresso. tentativasRestantes = -1 se ilimitadas. */
    public record ResultadoProgressao(int tentativa, int xpGanho, int xpTotal,
                                      boolean missaoConcluida, int tentativasRestantes) {}

    public record ResultadoSubmissao(boolean correta, String feedback, int xpGanho, int xpTotal,
                                     boolean missaoConcluida, int tentativasRestantes) {}
}
