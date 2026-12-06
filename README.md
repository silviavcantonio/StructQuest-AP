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

Para ver a página do aluno, abre no navegador `http://localhost:8080/activity?activityID=teste&studentID=aluno1`.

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

