package pt.structquest.ap.modelo;

/** Resultado de verificarAcesso: o aluno pode (ou não) responder a uma missão. */
public record Acesso(boolean permitido, String motivo) {

    public static Acesso permitir() {
        return new Acesso(true, null);
    }

    public static Acesso negar(String motivo) {
        return new Acesso(false, motivo);
    }
}
