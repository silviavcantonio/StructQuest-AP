package pt.structquest.ap.persistencia;

/**
 * Abstract Factory (GoF): cria a família de repositórios da camada de Persistência.
 * Garante que os três repositórios pertencem sempre à mesma variante (memória ou PostgreSQL).
 */
public interface FabricaPersistencia {

    IRepoConfig criarRepoConfig();
    IRepoEventos criarRepoEventos();
    IRepoProgresso criarRepoProgresso();

    /** Descrição para o log de arranque. */
    String descricao();

    /** Liberta recursos (ligações) ao terminar o serviço. */
    default void fechar() {}

    /** PostgreSQL se DATABASE_URL estiver definida; caso contrário, memória. */
    static FabricaPersistencia deAmbiente() {
        return BaseDados.configurada() ? new FabricaPostgres(BaseDados.deAmbiente()) : new FabricaMemoria();
    }
}
