package pt.structquest.ap.persistencia;

import pt.structquest.ap.modelo.Config;
import pt.structquest.ap.modelo.Instancia;
import pt.structquest.ap.modelo.Missao;
import pt.structquest.ap.modelo.Mundo;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/** IRepoConfig em memória (usado quando não há DATABASE_URL). Os dados perdem-se ao reiniciar. */
public class RepoConfigMemoria implements IRepoConfig {

    private final Map<String, Config> configs = new ConcurrentHashMap<>();
    private final Map<String, Instancia> instancias = new ConcurrentHashMap<>();
    private final Catalogo catalogo = new Catalogo();

    @Override public void guardarConfig(String idAtividade, Config cfg) { configs.put(idAtividade, cfg); }
    @Override public Optional<Config> obterConfig(String idAtividade) { return Optional.ofNullable(configs.get(idAtividade)); }
    @Override public void guardarInstancia(Instancia inst) { instancias.put(inst.idAtividade(), inst); }
    @Override public Optional<Instancia> obterInstancia(String idAtividade) { return Optional.ofNullable(instancias.get(idAtividade)); }

    @Override
    public List<Mundo> obterEstruturaMundos(String idAtividade) {
        return catalogo.mundosAtivos(obterConfig(idAtividade).orElse(Config.padrao()));
    }

    @Override
    public Optional<Missao> obterMissao(String idMissao) { return catalogo.missao(idMissao); }
}
