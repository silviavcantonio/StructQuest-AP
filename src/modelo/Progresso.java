package pt.structquest.ap.modelo;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** Progresso de um aluno numa atividade: XP e estado de cada missão. */
public class Progresso {

    /** Estado de uma missão para um aluno. */
    public static class EstadoMissao {
        public int tentativas;
        public int erros;
        public boolean concluida;
        public int xpGanho;

        EstadoMissao copia() {
            EstadoMissao e = new EstadoMissao();
            e.tentativas = tentativas;
            e.erros = erros;
            e.concluida = concluida;
            e.xpGanho = xpGanho;
            return e;
        }
    }

    private final String idAtividade;
    private final String idAluno;
    private int xpTotal;
    private final Map<String, EstadoMissao> missoes = new LinkedHashMap<>();

    public Progresso(String idAtividade, String idAluno) {
        this.idAtividade = idAtividade;
        this.idAluno = idAluno;
    }

    public String idAtividade() { return idAtividade; }
    public String idAluno() { return idAluno; }
    public int xpTotal() { return xpTotal; }

    public void adicionarXp(int xp) {
        xpTotal += xp;
    }

    /** Estado da missão; cria-o (e guarda-o) se ainda não existe. Para alterar. */
    public EstadoMissao estado(String idMissao) {
        return missoes.computeIfAbsent(idMissao, k -> new EstadoMissao());
    }

    /** Estado da missão para consulta; se não existe, devolve um estado vazio sem o guardar. */
    public EstadoMissao estadoDe(String idMissao) {
        EstadoMissao e = missoes.get(idMissao);
        return e != null ? e : new EstadoMissao();
    }

    public Map<String, EstadoMissao> todas() {
        return Collections.unmodifiableMap(missoes);
    }

    public int missoesConcluidas() {
        int n = 0;
        for (EstadoMissao e : missoes.values()) if (e.concluida) n++;
        return n;
    }

    /** Cópia profunda (os repositórios guardam e devolvem cópias). */
    public Progresso copia() {
        Progresso p = new Progresso(idAtividade, idAluno);
        p.xpTotal = xpTotal;
        for (Map.Entry<String, EstadoMissao> e : missoes.entrySet()) {
            p.missoes.put(e.getKey(), e.getValue().copia());
        }
        return p;
    }
}
