# StructQuest – Activity Provider (Inven!RA)

StructQuest é um módulo **Activity Provider** para a arquitetura Inven!RA: uma atividade gamificada para aprender
estruturas de dados em C (listas, pilhas e filas, árvores). O professor configura a atividade, o aluno joga através
de uma página web e a Inven!RA recolhe os dados analíticos.

O serviço é uma API REST em Java, sem frameworks (apenas `com.sun.net.httpserver` do JDK), e implementa a arquitetura
interna descrita no diagrama de componentes UML do projeto.

## Requisitos

- **JDK 17 ou superior** (o código usa *records*). O projeto NetBeans vem configurado para o **JDK 24**
  (`javac.source`/`javac.target` em `nbproject/project.properties`); com um JDK mais antigo, ajusta esses valores
  ou a plataforma do projeto.
- **Apache NetBeans** (projeto Ant) ou a linha de comandos.
- Opcional: driver JDBC do PostgreSQL (`postgresql-42.7.x.jar`), apenas se quiseres persistência em base de dados.

## Como executar

### No NetBeans

1. *File → Open Project* e escolhe a pasta `StructQuest2`.
2. *Run Project* (F6). A classe principal é `structquest.ap.Main`.
3. O serviço fica a escutar em `http://localhost:8080/`.

### Na linha de comandos

```bash
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out structquest.ap.Main
```

No Windows (PowerShell):

```powershell
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp out structquest.ap.Main
```

### Verificação rápida

Com o serviço a correr:

```bash
curl http://localhost:8080/
curl http://localhost:8080/params
curl "http://localhost:8080/deploy?activityID=teste"
curl http://localhost:8080/analytics-list
```

A primeira chamada devolve a mensagem de atividade ativa com a lista de endpoints. Para ver a página do aluno,
abre no navegador `http://localhost:8080/activity?activityID=teste&studentID=aluno1`.

## Configuração (variáveis de ambiente)

| Variável | Efeito | Por omissão |
|---|---|---|
| `PORT` | Porta do servidor | `8080` |
| `BASE_URL` | URL público, usado para construir o `activityURL` | deduzido do pedido |
| `DATABASE_URL` | Ligação ao PostgreSQL: `postgresql://utilizador:palavra-passe@servidor:5432/base` ou `jdbc:postgresql://servidor:5432/base` | sem ela, os dados ficam **em memória** |
| `DB_USER`, `DB_PASSWORD` | Credenciais, só quando `DATABASE_URL` é do tipo `jdbc:` | – |
| `DB_POOL` | Número de ligações do pool | `5` |
| `DB_TENTATIVAS`, `DB_ESPERA_MS` | Tentativas de ligação no arranque e espera entre elas | `5`, `3000` |

**Sem `DATABASE_URL` não é preciso nenhum driver nem base de dados**: o serviço funciona em memória e os dados perdem-se
ao reiniciar. Para usar PostgreSQL, junta o driver às bibliotecas do projeto (*Properties → Libraries → Add JAR/Folder*)
e define `DATABASE_URL` (*Properties → Run → VM Options* ou variável de ambiente do sistema). As tabelas são criadas
automaticamente no arranque.

## Endpoints

| Caminho | Método | Papel |
|---|---|---|
| `/` | GET | Mensagem de atividade ativa e lista de endpoints (serve de *health check*) |
| `/config?activityID=` | GET / POST | `config_url`: formulário do professor / guardar a configuração |
| `/params` | GET | `json_params_url`: parâmetros de configuração em JSON |
| `/deploy?activityID=` | GET / POST | `deploy_url`: cria a instância e devolve `{"activityURL": ...}` |
| `/analytics-list` | GET | `analytics_list_url`: lista de analytics disponíveis |
| `/analytics` | GET / POST | `analytics_url`: valores por `inveniraStdID` |
| `/activity?activityID=&studentID=` | GET | Página da atividade para o aluno |
| `/api/mapa` | GET | Mapa de mundos e missões do aluno |
| `/api/missao/iniciar` | POST | Dados da missão (sem a resposta correta) |
| `/api/missao/submeter` | POST | Corrige a resposta (campo `resposta`) e devolve XP e feedback |

`activityID`, `studentID` (ou `inveniraStdID`) e `missionID` podem vir na query string, em JSON ou em formulário.

## Parâmetros de configuração da atividade

| Parâmetro | Tipo | Efeito |
|---|---|---|
| `mundos_ativos` | texto | Mundos ativos, separados por vírgulas: `listas`, `pilhas_filas`, `arvores` |
| `modo` | texto | `treino` (o feedback inclui a explicação) ou `avaliativo` (só certo/errado) |
| `max_tentativas` | inteiro | Tentativas por missão; `0` = ilimitadas |
| `desbloqueio_sequencial` | booleano | Só se avança depois de resolver a missão anterior |
| `xp_bonus_primeira_tentativa` | inteiro | XP extra por acertar à primeira tentativa |
| `penalizacao_erro_xp` | inteiro | XP descontado por cada erro anterior na mesma missão |

**XP** (pontos de experiência) = XP base da missão − erros × penalização + bónus de primeira tentativa.

## Analytics

- **Quantitativos:** `xp_total`, `missoes_concluidas`, `tentativas_totais`, `respostas_corretas`, `respostas_erradas`,
  `taxa_acerto`.
- **Qualitativos:** `estado_atividade`, `missao_com_mais_erros`.

São calculados a partir dos eventos de resposta e do progresso de cada aluno.

## Hospedar no Render

O projeto inclui um `Dockerfile` (compila o código e descarrega o driver do PostgreSQL) e um `render.yaml`
(*Blueprint* com o serviço web e a base de dados).

1. Põe a pasta `StructQuest2` num repositório GitHub, com o `Dockerfile` e o `render.yaml` na raiz do repositório.
2. No Render: **New → Blueprint**, escolhe o repositório. O Render cria o serviço e a base de dados PostgreSQL e injeta
   o `DATABASE_URL`.
3. Quando o *deploy* terminar, testa `https://<nome>.onrender.com/` e `https://<nome>.onrender.com/deploy?activityID=teste`.

O serviço lê a porta de `PORT` e escuta em todas as interfaces, como o Render exige. Se o `activityURL` sair com
`http://`, define a variável `BASE_URL` no painel com o URL público.

No plano gratuito o serviço adormece após alguns minutos sem tráfego (o primeiro pedido seguinte demora) e a base de
dados expira ao fim de 30 dias (confirma as condições atuais em render.com/docs).

## Arquitetura

Os pacotes seguem os componentes do diagrama UML. Os componentes comunicam por **interfaces Java** e são ligados
manualmente (injeção de dependências) em `Main`, que é a raiz de composição.

| Pacote | Componente | Interface(s) |
|---|---|---|
| `api` | `ProviderAPI` (adaptador Inven!RA), `JogoAPI` e `PaginaAluno` (adaptador do aluno) | HTTP |
| `gestao` | `GestaoAtividade`, `Paginas` | `IGestaoAtividade` |
| `jogo` | `MotorJogo` (composto), `Progressao`, `Missoes`, `Avaliacao` | `IMapa`, `IMissao`, `IProgressao`, `IAvaliacao` |
| `eventos` | `ColetorEventos` | `IRegistoEventos` |
| `analytics` | `GeradorAnalytics` | `IConsultaAnalytics` |
| `persistencia` | Repositórios em memória e em PostgreSQL, `BaseDados`, `Catalogo` | `IRepoConfig`, `IRepoEventos`, `IRepoProgresso` |
| `modelo` | Registos de dados (`Config`, `Missao`, `Progresso`, ...) | – |
| `util` | `Json`, `HttpUtil`, `ApiException` | – |

### Padrão de criação aplicado: Abstract Factory

`persistencia.FabricaPersistencia` é uma **Abstract Factory** (Gamma et al., 1994) que cria a família de três
repositórios. `FabricaPostgres` é usada se `DATABASE_URL` estiver definida e `FabricaMemoria` caso contrário. O resto do
sistema só conhece as interfaces `IRepo*`, por isso a tecnologia de persistência pode mudar sem alterar os clientes, e os
três repositórios vêm sempre da mesma variante.

Outros padrões de criação foram analisados e **não** foram aplicados (Builder, Factory Method, Prototype, Singleton),
por não resolverem um problema real do projeto.

## Limitações e decisões

- Os caminhos, métodos e nomes de campos do contrato com a Inven!RA (`activityID`, `inveniraStdID`, `quantAnalytics`,
  `qualAnalytics`) seguem o que foi assumido durante o desenho. Confirmar no documento "Activity Providers na Inven!RA".
- Não há execução de código C: as missões têm correção automática por opções ou resposta curta.
- O conteúdo das missões está no código (`persistencia/CatalogoPadrao.java`); só a configuração, as instâncias, o
  progresso e os eventos vão para a base de dados.
- O esquema da base de dados é criado no arranque, sem migrações.
- A atualização de progresso é serializada dentro do processo, o que é correto para **uma única instância** do serviço.
- Não há autenticação do chamador.
