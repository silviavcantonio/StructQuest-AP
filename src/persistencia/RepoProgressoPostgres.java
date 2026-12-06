package pt.structquest.ap.persistencia;

import pt.structquest.ap.modelo.Progresso;
import pt.structquest.ap.modelo.Progresso.EstadoMissao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** IRepoProgresso em PostgreSQL. Cada leitura devolve um objeto novo; a gravação é uma transação. */
public class RepoProgressoPostgres implements IRepoProgresso {

    private final BaseDados bd;

    public RepoProgressoPostgres(BaseDados bd) {
        this.bd = bd;
    }

    @Override
    public Optional<Progresso> obterProgresso(String idAtividade, String idAluno) {
        return bd.executar(c -> {
            Progresso p;
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT xp_total FROM progresso WHERE id_atividade = ? AND id_aluno = ?")) {
                ps.setString(1, idAtividade);
                ps.setString(2, idAluno);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) return Optional.<Progresso>empty();
                    p = new Progresso(idAtividade, idAluno);
                    p.adicionarXp(rs.getInt(1));
                }
            }
            try (PreparedStatement ps = c.prepareStatement("""
                    SELECT id_missao, tentativas, erros, concluida, xp_ganho
                    FROM progresso_missao WHERE id_atividade = ? AND id_aluno = ? ORDER BY id_missao""")) {
                ps.setString(1, idAtividade);
                ps.setString(2, idAluno);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) aplicar(p, rs);
                }
            }
            return Optional.of(p);
        });
    }

    @Override
    public void guardarProgresso(Progresso p) {
        bd.transacao(c -> {
            try (PreparedStatement ps = c.prepareStatement("""
                    INSERT INTO progresso (id_atividade, id_aluno, xp_total) VALUES (?, ?, ?)
                    ON CONFLICT (id_atividade, id_aluno) DO UPDATE SET xp_total = EXCLUDED.xp_total""")) {
                ps.setString(1, p.idAtividade());
                ps.setString(2, p.idAluno());
                ps.setInt(3, p.xpTotal());
                ps.executeUpdate();
            }
            try (PreparedStatement ps = c.prepareStatement("""
                    INSERT INTO progresso_missao
                        (id_atividade, id_aluno, id_missao, tentativas, erros, concluida, xp_ganho)
                    VALUES (?, ?, ?, ?, ?, ?, ?)
                    ON CONFLICT (id_atividade, id_aluno, id_missao) DO UPDATE SET
                        tentativas = EXCLUDED.tentativas, erros = EXCLUDED.erros,
                        concluida = EXCLUDED.concluida, xp_ganho = EXCLUDED.xp_ganho""")) {
                for (Map.Entry<String, EstadoMissao> e : p.todas().entrySet()) {
                    ps.setString(1, p.idAtividade());
                    ps.setString(2, p.idAluno());
                    ps.setString(3, e.getKey());
                    ps.setInt(4, e.getValue().tentativas);
                    ps.setInt(5, e.getValue().erros);
                    ps.setBoolean(6, e.getValue().concluida);
                    ps.setInt(7, e.getValue().xpGanho);
                    ps.addBatch();
                }
                ps.executeBatch();
            }
            return null;
        });
    }

    @Override
    public List<Progresso> obterProgressoTurma(String idAtividade) {
        return bd.executar(c -> {
            Map<String, Progresso> porAluno = new LinkedHashMap<>();
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT id_aluno, xp_total FROM progresso WHERE id_atividade = ? ORDER BY id_aluno")) {
                ps.setString(1, idAtividade);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Progresso p = new Progresso(idAtividade, rs.getString(1));
                        p.adicionarXp(rs.getInt(2));
                        porAluno.put(p.idAluno(), p);
                    }
                }
            }
            try (PreparedStatement ps = c.prepareStatement("""
                    SELECT id_aluno, id_missao, tentativas, erros, concluida, xp_ganho
                    FROM progresso_missao WHERE id_atividade = ?""")) {
                ps.setString(1, idAtividade);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Progresso p = porAluno.get(rs.getString(1));
                        if (p != null) aplicarLinha(p, rs.getString(2), rs.getInt(3), rs.getInt(4), rs.getBoolean(5), rs.getInt(6));
                    }
                }
            }
            return new ArrayList<>(porAluno.values());
        });
    }

    private static void aplicar(Progresso p, ResultSet rs) throws SQLException {
        aplicarLinha(p, rs.getString(1), rs.getInt(2), rs.getInt(3), rs.getBoolean(4), rs.getInt(5));
    }

    private static void aplicarLinha(Progresso p, String idMissao, int tentativas, int erros,
                                     boolean concluida, int xpGanho) {
        EstadoMissao e = p.estado(idMissao);
        e.tentativas = tentativas;
        e.erros = erros;
        e.concluida = concluida;
        e.xpGanho = xpGanho;
    }

}
