package pt.structquest.ap.modelo;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Configuração de uma atividade, definida pelo docente (parâmetros de json_params_url). */
public record Config(List<String> mundosAtivos,
                     String modo,
                     int maxTentativas,
                     boolean desbloqueioSequencial,
                     int xpBonusPrimeiraTentativa,
                     int penalizacaoErroXp) {

    public static final String MODO_TREINO = "treino";
    public static final String MODO_AVALIATIVO = "avaliativo";

    public Config {
        mundosAtivos = List.copyOf(mundosAtivos);
    }

    public static Config padrao() {
        return new Config(List.of("listas", "pilhas_filas"), MODO_TREINO, 0, true, 5, 2);
    }

    /**
     * Aplica sobre "base" os valores presentes em "m" (chaves = nomes dos parâmetros).
     * Chaves desconhecidas são ignoradas. Lança IllegalArgumentException se um valor for inválido.
     */
    public static Config deMapa(Map<String, Object> m, Config base) {
        List<String> mundos = base.mundosAtivos();
        String modo = base.modo();
        int max = base.maxTentativas();
        boolean seq = base.desbloqueioSequencial();
        int bonus = base.xpBonusPrimeiraTentativa();
        int pen = base.penalizacaoErroXp();

        if (m.get("mundos_ativos") != null) {
            mundos = lista(m.get("mundos_ativos"));
            if (mundos.isEmpty()) throw new IllegalArgumentException("mundos_ativos não pode ser vazio");
        }
        if (m.get("modo") != null) {
            modo = String.valueOf(m.get("modo")).trim().toLowerCase(Locale.ROOT);
            if (!modo.equals(MODO_TREINO) && !modo.equals(MODO_AVALIATIVO)) {
                throw new IllegalArgumentException("modo deve ser 'treino' ou 'avaliativo'");
            }
        }
        if (m.get("max_tentativas") != null) max = inteiro("max_tentativas", m.get("max_tentativas"));
        if (m.get("desbloqueio_sequencial") != null) seq = booleano(m.get("desbloqueio_sequencial"));
        if (m.get("xp_bonus_primeira_tentativa") != null)
            bonus = inteiro("xp_bonus_primeira_tentativa", m.get("xp_bonus_primeira_tentativa"));
        if (m.get("penalizacao_erro_xp") != null)
            pen = inteiro("penalizacao_erro_xp", m.get("penalizacao_erro_xp"));
        return new Config(mundos, modo, max, seq, bonus, pen);
    }

    /** Representação com os nomes dos parâmetros (para mostrar e guardar). */
    public Map<String, Object> paraMapa() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("mundos_ativos", String.join(",", mundosAtivos));
        m.put("modo", modo);
        m.put("max_tentativas", maxTentativas);
        m.put("desbloqueio_sequencial", desbloqueioSequencial);
        m.put("xp_bonus_primeira_tentativa", xpBonusPrimeiraTentativa);
        m.put("penalizacao_erro_xp", penalizacaoErroXp);
        return m;
    }

    private static List<String> lista(Object o) {
        List<String> out = new ArrayList<>();
        if (o instanceof Collection<?> c) {
            for (Object x : c) add(out, String.valueOf(x));
        } else {
            for (String s : String.valueOf(o).split(",")) add(out, s);
        }
        return out;
    }

    private static void add(List<String> out, String s) {
        String t = s.trim();
        if (!t.isEmpty()) out.add(t);
    }

    private static int inteiro(String nome, Object o) {
        int v;
        try {
            v = (o instanceof Number n) ? n.intValue() : Integer.parseInt(String.valueOf(o).trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(nome + " deve ser um número inteiro");
        }
        if (v < 0) throw new IllegalArgumentException(nome + " deve ser maior ou igual a 0");
        return v;
    }

    private static boolean booleano(Object o) {
        if (o instanceof Boolean b) return b;
        String s = String.valueOf(o).trim().toLowerCase(Locale.ROOT);
        return s.equals("true") || s.equals("on") || s.equals("1") || s.equals("sim") || s.equals("yes");
    }
}
