package pt.structquest.ap.persistencia;

import pt.structquest.ap.util.ApiException;

import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * Acesso ao PostgreSQL via JDBC: ligação a partir de DATABASE_URL, pequeno pool de ligações,
 * criação automática do esquema e transações.
 *
 * Variáveis (ambiente ou propriedade -D):
 *   DATABASE_URL     postgresql://utilizador:palavra-passe@servidor:5432/base  (formato do Render)
 *                    ou jdbc:postgresql://servidor:5432/base  (com DB_USER e DB_PASSWORD)
 *   DB_POOL          nº de ligações (por omissão 5)
 *   DB_TENTATIVAS    tentativas de ligação no arranque (por omissão 5)
 *   DB_ESPERA_MS     espera entre tentativas (por omissão 3000)
 */
public final class BaseDados {

    /** Trabalho a executar com uma ligação. */
    @FunctionalInterface
    public interface Trabalho<T> {
        T executar(Connection c) throws SQLException;
    }

    /** Destino de ligação já interpretado. A descrição nunca contém a palavra-passe. */
    record Destino(String jdbcUrl, String user, String password, String descricao) {}

    private static final class Slot {
        Connection ligacao;
    }

    private final Destino destino;
    private final BlockingQueue<Slot> livres;

    private BaseDados(Destino destino, int tamanhoPool) {
        this.destino = destino;
        this.livres = new ArrayBlockingQueue<>(tamanhoPool);
        for (int i = 0; i < tamanhoPool; i++) livres.add(new Slot());
    }

    /** True se há uma base de dados configurada no ambiente. */
    public static boolean configurada() {
        String raw = config("DATABASE_URL");
        if (raw == null || raw.isBlank()) raw = config("JDBC_DATABASE_URL");
        return raw != null && !raw.isBlank();
    }

    /** Liga à base de dados configurada e cria o esquema. Lança IllegalStateException se não conseguir. */
    public static BaseDados deAmbiente() {
        String raw = config("DATABASE_URL");
        if (raw == null || raw.isBlank()) raw = config("JDBC_DATABASE_URL");
        if (raw == null || raw.isBlank()) throw new IllegalStateException("DATABASE_URL não está definida");

        Destino d = interpretar(raw.trim(), config("DB_USER"), config("DB_PASSWORD"));
        BaseDados bd = new BaseDados(d, Math.max(1, inteiro(config("DB_POOL"), 5)));
        bd.iniciar(Math.max(1, inteiro(config("DB_TENTATIVAS"), 5)), inteiro(config("DB_ESPERA_MS"), 3000));
        return bd;
    }

    // ----------------------------------------------------------- configuração

    private static String config(String nome) {
        String v = System.getenv(nome);
        return (v != null && !v.isBlank()) ? v : System.getProperty(nome);
    }

    private static int inteiro(String s, int omissao) {
        if (s == null || s.isBlank()) return omissao;
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            return omissao;
        }
    }

    /** Aceita postgres://..., postgresql://... (Render) ou jdbc:postgresql://... */
    static Destino interpretar(String raw, String userJdbc, String passJdbc) {
        if (raw.startsWith("jdbc:")) {
            String descricao = raw.replaceAll("\\?.*$", "").replaceAll("//[^/@]*@", "//***@");
            return new Destino(raw, userJdbc, passJdbc, descricao);
        }
        String formato = "formato esperado: postgresql://utilizador:palavra-passe@servidor:5432/base";
        URI u;
        try {
            u = new URI(raw);
        } catch (URISyntaxException e) {
            // não incluir o valor na mensagem: contém a palavra-passe
            throw new IllegalArgumentException("DATABASE_URL inválida (" + formato + ")");
        }
        String esquema = u.getScheme();
        if (!"postgres".equals(esquema) && !"postgresql".equals(esquema)) {
            throw new IllegalArgumentException("DATABASE_URL deve começar por postgresql:// ou jdbc:postgresql:// (" + formato + ")");
        }
        if (u.getHost() == null) {
            throw new IllegalArgumentException("DATABASE_URL sem servidor (" + formato + ")");
        }
        String user = null, pass = null;
        String info = u.getRawUserInfo();
        if (info != null) {
            int i = info.indexOf(':');
            user = decodificar(i < 0 ? info : info.substring(0, i));
            pass = i < 0 ? null : decodificar(info.substring(i + 1));
        }
        int porta = u.getPort() < 0 ? 5432 : u.getPort();
        String base = u.getRawPath() == null ? "" : u.getRawPath().replaceFirst("^/", "");
        String query = u.getRawQuery() == null ? "" : "?" + u.getRawQuery();
        String url = "jdbc:postgresql://" + u.getHost() + ":" + porta + "/" + base + query;
        return new Destino(url, user, pass, u.getHost() + ":" + porta + "/" + base);
    }

    private static String decodificar(String s) {
        return URLDecoder.decode(s, StandardCharsets.UTF_8);
    }

    // -------------------------------------------------------------- arranque

    private void iniciar(int tentativas, long esperaMs) {
        SQLException ultimo = null;
        for (int i = 1; i <= tentativas; i++) {
            try (Connection c = abrir()) {
                criarEsquema(c);
                System.out.println("PostgreSQL ligado: " + destino.descricao());
                return;
            } catch (SQLException e) {
                ultimo = e;
                System.err.println("Ligação à base de dados falhou (" + i + "/" + tentativas + "): " + e.getMessage());
                if (i < tentativas) dormir(esperaMs);
            }
        }
        String dica = (ultimo != null && String.valueOf(ultimo.getMessage()).contains("No suitable driver"))
                ? ". Falta o driver JDBC do PostgreSQL no classpath (ficheiro lib/postgresql-*.jar)"
                : "";
        throw new IllegalStateException("Não foi possível ligar à base de dados " + destino.descricao() + dica, ultimo);
    }

    private static void dormir(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private Connection abrir() throws SQLException {
        Properties p = new Properties();
        if (destino.user() != null) p.setProperty("user", destino.user());
        if (destino.password() != null) p.setProperty("password", destino.password());
        p.setProperty("connectTimeout", "10");   // segundos
        p.setProperty("socketTimeout", "30");    // segundos
        p.setProperty("ApplicationName", "structquest-ap");
        return DriverManager.getConnection(destino.jdbcUrl(), p);
    }

    private static void criarEsquema(Connection c) throws SQLException {
        String[] ddl = {
            """
            CREATE TABLE IF NOT EXISTS config (
                id_atividade TEXT PRIMARY KEY,
                mundos_ativos TEXT NOT NULL,
                modo TEXT NOT NULL,
                max_tentativas INTEGER NOT NULL,
                desbloqueio_sequencial BOOLEAN NOT NULL,
                xp_bonus_primeira_tentativa INTEGER NOT NULL,
                penalizacao_erro_xp INTEGER NOT NULL
            )""",
            """
            CREATE TABLE IF NOT EXISTS instancia (
                id_atividade TEXT PRIMARY KEY,
                criada_em BIGINT NOT NULL
            )""",
            """
            CREATE TABLE IF NOT EXISTS progresso (
                id_atividade TEXT NOT NULL,
                id_aluno TEXT NOT NULL,
                xp_total INTEGER NOT NULL,
                PRIMARY KEY (id_atividade, id_aluno)
            )""",
            """
            CREATE TABLE IF NOT EXISTS progresso_missao (
                id_atividade TEXT NOT NULL,
                id_aluno TEXT NOT NULL,
                id_missao TEXT NOT NULL,
                tentativas INTEGER NOT NULL,
                erros INTEGER NOT NULL,
                concluida BOOLEAN NOT NULL,
                xp_ganho INTEGER NOT NULL,
                PRIMARY KEY (id_atividade, id_aluno, id_missao),
                FOREIGN KEY (id_atividade, id_aluno) REFERENCES progresso ON DELETE CASCADE
            )""",
            """
            CREATE TABLE IF NOT EXISTS evento_resposta (
                id BIGSERIAL PRIMARY KEY,
                id_atividade TEXT NOT NULL,
                id_aluno TEXT NOT NULL,
                id_missao TEXT NOT NULL,
                correta BOOLEAN NOT NULL,
                tentativa INTEGER NOT NULL,
                xp_ganho INTEGER NOT NULL,
                instante BIGINT NOT NULL
            )""",
            "CREATE INDEX IF NOT EXISTS idx_evento_atividade ON evento_resposta (id_atividade)"
        };
        try (Statement st = c.createStatement()) {
            for (String sql : ddl) st.execute(sql);
        }
    }

    // ------------------------------------------------------------- utilização

    /** Executa o trabalho com uma ligação do pool (auto-commit ligado). */
    public <T> T executar(Trabalho<T> trabalho) {
        Slot s;
        try {
            s = livres.poll(15, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ApiException(503, "Pedido interrompido");
        }
        if (s == null) throw new ApiException(503, "Base de dados ocupada, tenta novamente");
        try {
            garantirLigacao(s);
            return trabalho.executar(s.ligacao);
        } catch (SQLException e) {
            fechar(s);   // a próxima utilização volta a abrir a ligação
            throw new IllegalStateException("Erro na base de dados: " + e.getMessage(), e);
        } finally {
            livres.offer(s);
        }
    }

    /** Como executar, mas numa transação: commit se correr bem, rollback se falhar. */
    public <T> T transacao(Trabalho<T> trabalho) {
        return executar(c -> {
            c.setAutoCommit(false);
            try {
                T r = trabalho.executar(c);
                c.commit();
                return r;
            } catch (SQLException | RuntimeException e) {
                try {
                    c.rollback();
                } catch (SQLException ignored) {
                    // a ligação é descartada pelo chamador
                }
                throw e;
            } finally {
                try {
                    c.setAutoCommit(true);
                } catch (SQLException ignored) {
                    // idem
                }
            }
        });
    }

    private void garantirLigacao(Slot s) throws SQLException {
        if (s.ligacao != null && !s.ligacao.isValid(2)) fechar(s);
        if (s.ligacao == null) {
            s.ligacao = abrir();
            s.ligacao.setAutoCommit(true);
        }
    }

    private static void fechar(Slot s) {
        if (s.ligacao != null) {
            try {
                s.ligacao.close();
            } catch (SQLException ignored) {
                // já inutilizável
            }
            s.ligacao = null;
        }
    }

    /** Fecha todas as ligações livres (chamado ao terminar o serviço). */
    public void fecharTudo() {
        Slot s;
        while ((s = livres.poll()) != null) fechar(s);
    }
}
