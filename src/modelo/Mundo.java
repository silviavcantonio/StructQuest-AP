package pt.structquest.ap.modelo;

import java.util.List;

/** Um mundo agrupa as missões de uma estrutura de dados (listas, pilhas e filas, árvores). */
public record Mundo(String id, String nome, List<Missao> missoes) {}
