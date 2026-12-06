package pt.structquest.ap.util;

/** Erro com código HTTP associado (404, 403, ...). É convertido em resposta JSON pelo HttpUtil.safe. */
public class ApiException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final int status;

    public ApiException(int status, String message) {
        super(message);
        this.status = status;
    }

    public int status() {
        return status;
    }
}
