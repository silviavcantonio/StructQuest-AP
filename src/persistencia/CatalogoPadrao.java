package pt.structquest.ap.persistencia;

import pt.structquest.ap.modelo.Missao;
import pt.structquest.ap.modelo.Mundo;

import java.util.List;

/** Conteúdo por omissão: mundos e missões sobre estruturas de dados em C, com correção automática. */
final class CatalogoPadrao {

    private CatalogoPadrao() {}

    private static Missao m(String id, String mundo, String titulo, String tipo, String enunciado,
                            String codigo, List<String> opcoes, List<String> aceites,
                            String explicacao, int xp) {
        return new Missao(id, mundo, titulo, tipo, enunciado, codigo, opcoes, aceites, explicacao, xp);
    }

    static List<Mundo> mundos() {
        String semCodigo = "";

        String codPrever = """
                typedef struct No { int v; struct No *prox; } No;

                /* lista: 1 -> 2 -> 3 -> NULL  (cab aponta para o nó com o valor 1) */
                No *p = cab;
                p = p->prox;
                printf("%d", p->v);
                """;

        String codRemover = """
                void remover_inicio(No **cab) {
                    free(*cab);
                    *cab = (*cab)->prox;
                }
                """;

        Mundo listas = new Mundo("listas", "Listas ligadas", List.of(
                m("listas-1", "listas", "Seguir o ponteiro", "prever",
                        "A lista é 1 -> 2 -> 3 -> NULL e cab aponta para o nó com o valor 1. O que imprime o código?",
                        codPrever, List.of(), List.of("2"),
                        "p começa no nó com 1; p = p->prox avança para o nó com 2, por isso imprime 2.", 10),
                m("listas-2", "listas", "Inserir no início", "escolher",
                        "Qual é a complexidade de inserir um elemento no início de uma lista simplesmente ligada, tendo um ponteiro para a cabeça?",
                        semCodigo, List.of("O(1)", "O(n)", "O(log n)", "O(n²)"), List.of("a"),
                        "Basta criar o nó, apontá-lo para a antiga cabeça e atualizar a cabeça: não há travessia, logo O(1).", 10),
                m("listas-3", "listas", "Caça ao erro", "depurar",
                        "O que está errado nesta função, que remove o primeiro nó da lista?",
                        codRemover,
                        List.of("Fuga de memória (leak)",
                                "Uso de memória depois de libertada (use-after-free)",
                                "Dupla libertação (double free)",
                                "Não há erro"),
                        List.of("b"),
                        "Depois de free(*cab), o nó já não pode ser lido: (*cab)->prox acede a memória libertada. Guarda o próximo nó numa variável antes do free.", 15),
                m("listas-4", "listas", "Inserir no fim", "escolher",
                        "O que é preciso manter para inserir no fim de uma lista simplesmente ligada em O(1)?",
                        semCodigo,
                        List.of("Um ponteiro para o último nó (cauda)", "Um contador de elementos",
                                "Ligações duplas em todos os nós", "Nada: já é O(1) sem mais nada"),
                        List.of("a"),
                        "Sem a cauda é preciso percorrer a lista toda (O(n)). Com um ponteiro para o último nó, liga-se o novo nó diretamente e atualiza-se a cauda.", 15)
        ));

        Mundo pilhasFilas = new Mundo("pilhas_filas", "Pilhas e filas", List.of(
                m("pilhas-1", "pilhas_filas", "Pilha em ação", "prever",
                        "Uma pilha começa vazia e executa-se: push(1), push(2), push(3), pop(). Que valor está agora no topo?",
                        semCodigo, List.of(), List.of("2"),
                        "A pilha é LIFO: o pop remove o 3 e o topo passa a ser o 2.", 10),
                m("pilhas-2", "pilhas_filas", "Política da fila", "escolher",
                        "Qual é a política de acesso de uma fila (queue)?",
                        semCodigo,
                        List.of("LIFO: o último a entrar é o primeiro a sair",
                                "FIFO: o primeiro a entrar é o primeiro a sair",
                                "Acesso aleatório", "Por ordem de prioridade"),
                        List.of("b"),
                        "Numa fila, os elementos saem pela ordem de chegada (FIFO).", 10),
                m("pilhas-3", "pilhas_filas", "Fila vazia", "depurar",
                        "Uma fila usa uma lista ligada com ponteiros inicio e fim. Ao remover o último elemento, o que tens de fazer além de libertar o nó?",
                        semCodigo,
                        List.of("Nada de especial", "Pôr fim = NULL (a fila ficou vazia)",
                                "Pôr fim = inicio->prox", "Trocar inicio e fim"),
                        List.of("b"),
                        "Se fim continuar a apontar para o nó libertado, a próxima inserção escreve em memória inválida. Quando a fila fica vazia, inicio e fim têm de ser NULL.", 15),
                m("pilhas-4", "pilhas_filas", "A estrutura certa", "escolher",
                        "Que estrutura é a mais adequada para verificar se os parênteses de uma expressão estão balanceados?",
                        semCodigo,
                        List.of("Fila", "Pilha", "Árvore binária", "Tabela de hash"),
                        List.of("b"),
                        "Cada parêntese de abertura é empilhado e cada fecho desempilha o último aberto: o comportamento LIFO da pilha encaixa na perfeição.", 15)
        ));

        Mundo arvores = new Mundo("arvores", "Árvores", List.of(
                m("arvores-1", "arvores", "O menor elemento", "escolher",
                        "Numa árvore binária de pesquisa, onde está o menor elemento?",
                        semCodigo,
                        List.of("Na raiz", "No nó mais à esquerda", "No nó mais à direita", "Numa folha qualquer"),
                        List.of("b"),
                        "Os valores menores ficam sempre na subárvore esquerda: desce-se pela esquerda até não haver filho esquerdo.", 15),
                m("arvores-2", "arvores", "Percurso em ordem", "prever",
                        "Inserem-se, por esta ordem, os valores 5, 3, 8, 1, 4 numa árvore binária de pesquisa. Que sequência produz o percurso em ordem (esquerda, raiz, direita)? Separa os valores por espaços.",
                        semCodigo, List.of(), List.of("1 3 4 5 8"),
                        "O percurso em ordem de uma árvore de pesquisa devolve os valores ordenados: 1 3 4 5 8.", 15),
                m("arvores-3", "arvores", "Pior caso", "escolher",
                        "Qual é a altura (no pior caso) de uma árvore binária de pesquisa simples onde se inserem n valores já ordenados por ordem crescente?",
                        semCodigo,
                        List.of("O(log n)", "O(n)", "O(1)", "O(n log n)"),
                        List.of("b"),
                        "Cada valor fica sempre à direita do anterior e a árvore degenera numa lista, com altura n.", 20)
        ));

        return List.of(listas, pilhasFilas, arvores);
    }
}
