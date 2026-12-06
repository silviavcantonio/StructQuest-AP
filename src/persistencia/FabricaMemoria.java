package pt.structquest.ap.persistencia;

/** ConcreteFactory: repositórios em memória (os dados perdem-se ao reiniciar). */
public class FabricaMemoria implements FabricaPersistencia {

    @Override public IRepoConfig criarRepoConfig() { return new RepoConfigMemoria(); }
    @Override public IRepoEventos criarRepoEventos() { return new RepoEventosMemoria(); }
    @Override public IRepoProgresso criarRepoProgresso() { return new RepoProgressoMemoria(); }
    @Override public String descricao() { return "memória (os dados perdem-se ao reiniciar)"; }
}
