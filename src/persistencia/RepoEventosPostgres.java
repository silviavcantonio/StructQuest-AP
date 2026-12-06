package pt.structquest.ap.persistencia;

import pt.structquest.ap.modelo.EventoResposta;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/** IRepoEventos em PostgreSQL. */
public class RepoEventosPostgres implements IRepoEventos {

    private final BaseDados bd;

    public RepoEventosPostgres(BaseDados bd) {
        this.bd = bd;
    }

    @Override
    public void guardarEvento(EventoResposta e) {
        bd.executar(c -> {
            try (PreparedStatement ps = c.prepareStatement("""
                    INSERT INTO evento_resposta
                        (id_atividade, id_aluno, id_missao, correta, tentativa, xp_ganho, instante)
                    VALUES (?, ?, ?, ?, ?, ?, ?)""")) {
                ps.setString(1, e.idAtividade());
                ps.setString(2, e.idAluno());
                ps.setString(3, e.idMissao());
                ps.setBoolean(4, e.correta());
                ps.setInt(5, e.tentativa());
                ps.setInt(6, e.xpGanho());
                ps.setLong(7, e.instante());
                ps.executeUpdate();
            }
            return null;
        });
    }

    @Override
    public List<EventoResposta> listarEventos(String idAtividade) {
        return bd.executar(c -> {
            List<EventoResposta> out = new ArrayList<>();
            try (PreparedStatement ps = c.prepareStatement("""
                    SELECT id_aluno, id_missao, correta, tentativa, xp_ganho, instante
                    FROM evento_resposta WHERE id_atividade = ? ORDER BY id""")) {
                ps.setString(1, idAtividade);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        out.add(new EventoResposta(idAtividade, rs.getString(1), rs.getString(2),
                                rs.getBoolean(3), rs.getInt(4), rs.getInt(5), rs.getLong(6)));
                    }
                }
            }
            return out;
        });
    }
}
