package pt.structquest.ap.persistencia;

import pt.structquest.ap.modelo.Config;
import pt.structquest.ap.modelo.Missao;
import pt.structquest.ap.modelo.Mundo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Conteúdo (mundos e missões) partilhado pelas implementações de IRepoConfig. Vive no código, não na BD. */
final class Catalogo {

    private final List<Mundo> mundos = CatalogoPadrao.mundos();
    private final Map<String, Missao> porId = new HashMap<>();

    Catalogo() {
        for (Mundo mu : mundos) {
            for (Missao m : mu.missoes()) porId.put(m.id(), m);
        }
    }

    /** Mundos ativos pela ordem de mundos_ativos. Ids desconhecidos são ignorados. */
    List<Mundo> mundosAtivos(Config cfg) {
        List<Mundo> out = new ArrayList<>();
        for (String id : cfg.mundosAtivos()) {
            mundos.stream().filter(mu -> mu.id().equals(id)).findFirst().ifPresent(out::add);
        }
        return out;
    }

    Optional<Missao> missao(String idMissao) {
        return Optional.ofNullable(porId.get(idMissao));
    }
}
