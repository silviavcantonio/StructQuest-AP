package pt.structquest.ap.jogo;

import pt.structquest.ap.modelo.Vistas.MapaAluno;

/** C3: mapa de mundos e missões de um aluno. */
public interface IMapa {
    /** Também regista o aluno na atividade, se ainda não tinha progresso. */
    MapaAluno obterMapa(String idAtividade, String idAluno);
}
