package structquest.ap;


import com.sun.net.httpserver.HttpServer;
import pt.structquest.ap.analytics.GeradorAnalytics;
import pt.structquest.ap.api.JogoAPI;
import pt.structquest.ap.api.ProviderAPI;
import pt.structquest.ap.eventos.ColetorEventos;
import pt.structquest.ap.gestao.GestaoAtividade;
import pt.structquest.ap.jogo.MotorJogo;
import pt.structquest.ap.persistencia.FabricaPersistencia;
import pt.structquest.ap.persistencia.IRepoConfig;
import pt.structquest.ap.persistencia.IRepoEventos;
import pt.structquest.ap.persistencia.IRepoProgresso;

import java.net.InetSocketAddress;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * StructQuest – Activity Provider para a Inven!RA.
 * Liga os componentes da arquitetura e arranca o servidor HTTP.
 *
 * Variáveis de ambiente:
 *   PORT      porta do servidor (o Render define-a; por omissão 8080)
 *   BASE_URL  URL público (opcional): se não for definido, deduz-se do pedido
 *   DATABASE_URL  ligação ao PostgreSQL (o Render injeta-a); sem ela, os dados ficam em memória
 */
public class Main {

    public static void main(String[] args) throws Exception {
        int port = 8080;
        String env = System.getenv("PORT");
        if (env != null && !env.isBlank()) port = Integer.parseInt(env.trim());

        // Persistência: PostgreSQL se DATABASE_URL estiver definida, senão memória
        FabricaPersistencia fabrica = FabricaPersistencia.deAmbiente();
        System.out.println("Persistência: " + fabrica.descricao());
        IRepoConfig repoConfig = fabrica.criarRepoConfig();
        IRepoEventos repoEventos = fabrica.criarRepoEventos();
        IRepoProgresso repoProgresso = fabrica.criarRepoProgresso();

        // Componentes
        ColetorEventos coletor = new ColetorEventos(repoEventos);
        MotorJogo motor = new MotorJogo(repoConfig, repoProgresso, coletor);
        GestaoAtividade gestao = new GestaoAtividade(repoConfig);
        GeradorAnalytics analytics = new GeradorAnalytics(repoEventos, repoProgresso);

        // Adaptadores HTTP
        ProviderAPI providerApi = new ProviderAPI(gestao, analytics);
        JogoAPI jogoApi = new JogoAPI(motor, motor);

        // Escuta em todas as interfaces (0.0.0.0), como o Render exige
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        providerApi.register(server);
        jogoApi.register(server);
        ExecutorService pool = Executors.newFixedThreadPool(16);
        server.setExecutor(pool);
        server.start();

        // O Render envia SIGTERM ao parar ou reiniciar o serviço
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("A terminar o servidor...");
            server.stop(2);
            pool.shutdown();
            fabrica.fechar();
        }));

        System.out.println("StructQuest Activity Provider a escutar na porta " + port);
    }
}
