package pt.structquest.ap.gestao;

import pt.structquest.ap.util.HttpUtil;

/** Esqueleto HTML partilhado pelas páginas simples. */
final class Paginas {

    private Paginas() {}

    static String pagina(String titulo, String corpo) {
        return "<!DOCTYPE html><html lang=\"pt\"><head><meta charset=\"utf-8\">"
             + "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">"
             + "<title>" + HttpUtil.esc(titulo) + "</title>"
             + "<style>body{font-family:system-ui,sans-serif;max-width:640px;margin:2rem auto;padding:0 1rem}"
             + "label{display:block;margin-top:.8rem;font-weight:600}"
             + "input[type=text],input[type=number]{width:100%;padding:.4rem;box-sizing:border-box}"
             + "button{margin-top:1rem;padding:.5rem 1rem}.msg{background:#eef;padding:.5rem;border-radius:4px}"
             + ".nota{font-size:.85rem;color:#555}code{background:#f2f2f2;padding:0 .2rem}</style></head><body>"
             + corpo + "</body></html>";
    }
}
