package pt.structquest.ap.persistencia;

import pt.structquest.ap.modelo.Config;
import pt.structquest.ap.modelo.Instancia;
import pt.structquest.ap.modelo.Missao;
import pt.structquest.ap.modelo.Mundo;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/** IRepoConfig em PostgreSQL. Configuração e instâncias ficam na BD; o conteúdo (missões) vem do Catalogo. */
public class RepoConfigPostgres implements IRepoConfig {

    private final BaseDados bd;
    private final Catalogo catalogo = new Catalogo();

    public RepoConfigPostgres(BaseDados bd) {
        this.bd = bd;
    }

    @Override
    public void guardarConfig(String idAtividade, Config cfg) {
        bd.executar(c -> {
            try (PreparedStatement ps = c.prepareStatement("""
                    INSERT INTO config (id_atividade, mundos_ativos, modo, max_tentativas,
                                        desbloqueio_sequencial, xp_bonus_primeira_tentativa, penalizacao_erro_xp)
                    VALUES (?, ?, ?, ?, ?, ?, ?)
                    ON CONFLICT (id_atividade) DO UPDATE SET
                        mundos_ativos = EXCLUDED.mundos_ativos,
                        modo = EXCLUDED.modo,
                        max_tentativas = EXCLUDED.max_tentativas,
                        desbloqueio_sequencial = EXCLUDED.desbloqueio_sequencial,
                        xp_bonus_primeira_tentativa = EXCLUDED.xp_bonus_primeira_tentativa,
                        penalizacao_erro_xp = EXCLUDED.penalizacao_erro_xp""")) {
                ps.setString(1, idAtividade);
                ps.setString(2, String.join(",", cfg.mundosAtivos()));
                ps.setString(3, cfg.modo());
                ps.setInt(4, cfg.maxTentativas());
                ps.setBoolean(5, cfg.desbloqueioSequencial());
                ps.setInt(6, cfg.xpBonusPrimeiraTentativa());
                ps.setInt(7, cfg.penalizacaoErroXp());
                ps.executeUpdate();
            }
            return null;
        });
    }

    @Override
    public Optional<Config> obterConfig(String idAtividade) {
        return bd.executar(c -> {
            try (PreparedStatement ps = c.prepareStatement("""
                    SELECT mundos_ativos, modo, max_tentativas, desbloqueio_sequencial,
                           xp_bonus_primeira_tentativa, penalizacao_erro_xp
                    FROM config WHERE id_atividade = ?""")) {
                ps.setString(1, idAtividade);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) return Optional.<Config>empty();
                    List<String> mundos = Arrays.stream(rs.getString(1).split(","))
                            .map(String::trim).filter(s -> !s.isEmpty()).toList();
                    return Optional.of(new Config(mundos, rs.getString(2), rs.getInt(3),
                            rs.getBoolean(4), rs.getInt(5), rs.getInt(6)));
                }
            }
        });
    }

    @Override
    public void guardarInstancia(Instancia inst) {
        bd.executar(c -> {
            try (PreparedStatement ps = c.prepareStatement("""
                    INSERT INTO instancia (id_atividade, criada_em) VALUES (?, ?)
                    ON CONFLICT (id_atividade) DO UPDATE SET criada_em = EXCLUDED.criada_em""")) {
                ps.setString(1, inst.idAtividade());
                ps.setLong(2, inst.criadaEm());
                ps.executeUpdate();
            }
            return null;
        });
    }

    @Override
    public Optional<Instancia> obterInstancia(String idAtividade) {
        return bd.executar(c -> {
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT criada_em FROM instancia WHERE id_atividade = ?")) {
                ps.setString(1, idAtividade);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? Optional.of(new Instancia(idAtividade, rs.getLong(1))) : Optional.<Instancia>empty();
                }
            }
        });
    }

    @Override
    public List<Mundo> obterEstruturaMundos(String idAtividade) {
        return catalogo.mundosAtivos(obterConfig(idAtividade).orElse(Config.padrao()));
    }

    @Override
    public Optional<Missao> obterMissao(String idMissao) {
        return catalogo.missao(idMissao);
    }
}
