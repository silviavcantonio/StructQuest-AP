package pt.structquest.ap.jogo;

import pt.structquest.ap.modelo.Missao;
import pt.structquest.ap.modelo.ResultadoAvaliacao;

import java.util.Locale;

/** Avaliação: compara a resposta com as respostas aceites da missão (sem executar código). */
public class Avaliacao implements IAvaliacao {

    @Override
    public ResultadoAvaliacao corrigir(Missao missao, String resposta) {
        String r = normalizar(resposta);
        boolean correta = missao.respostasAceites().stream().map(Avaliacao::normalizar).anyMatch(r::equals);
        return new ResultadoAvaliacao(correta, missao.explicacao());
    }

    /** Minúsculas, vírgulas e pontos e vírgulas tratados como espaços, espaços repetidos colapsados. */
    static String normalizar(String s) {
        if (s == null) return "";
        return s.toLowerCase(Locale.ROOT).replaceAll("[,;]+", " ").replaceAll("\\s+", " ").trim();
    }
}
