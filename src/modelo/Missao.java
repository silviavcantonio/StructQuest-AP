package pt.structquest.ap.modelo;

import java.util.List;

/**
 * Missão com correção automática (sem executar código).
 * Com "opcoes", a resposta é a letra da opção (a, b, c, ...); sem "opcoes", é texto livre
 * comparado com "respostasAceites".
 */
public record Missao(String id,
                     String mundoId,
                     String titulo,
                     String tipo,
                     String enunciado,
                     String codigo,
                     List<String> opcoes,
                     List<String> respostasAceites,
                     String explicacao,
                     int xpBase) {}
