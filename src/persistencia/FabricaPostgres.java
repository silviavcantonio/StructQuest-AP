package pt.structquest.ap.persistencia;

/** ConcreteFactory: repositórios em PostgreSQL, todos sobre a mesma BaseDados (um só pool). */
public class FabricaPostgres implements FabricaPersistencia {

    private final BaseDados bd;

    public FabricaPostgres(BaseDados bd) {
        this.bd = bd;
    }

    @Override public IRepoConfig criarRepoConfig() { return new RepoConfigPostgres(bd); }
    @Override public IRepoEventos criarRepoEventos() { return new RepoEventosPostgres(bd); }
    @Override public IRepoProgresso criarRepoProgresso() { return new RepoProgressoPostgres(bd); }
    @Override public String descricao() { return "PostgreSQL"; }
    @Override public void fechar() { bd.fecharTudo(); }
}
