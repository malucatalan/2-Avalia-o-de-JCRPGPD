# 2ª Avaliação de JCRPGPD – Programação Paralela e Distribuída

Repositório referente à **2ª Avaliação da disciplina de Programação Paralela e Distribuída (JCRPGPD)** — IFSP.

O projeto aborda a resolução distribuída de problemas matemáticos em intervalos gigantes utilizando **Sockets TCP em Java**, comparando execuções **concorrentes**, **paralelas sem afinidade de processador** e **paralelas com afinidade de processador**, além de uma pesquisa e implementação prática com **gRPC em Java**.

---

## Integrantes do Grupo

- Grazielly Galeano
- Maria Luiza Catalan
- Thales Vialta

---

## Estrutura do Repositório

```text
2-Avalia-o-de-JCRPGPD/
├── sistema-distribuido/   # Q1 e Q2: Coordenador e Trabalhador via Sockets TCP (Java)
├── q3-grpc-java/          # Q3: Exemplo funcional de gRPC (Servidor + Cliente em Java)
├── docs/                  # Q3: Pesquisa sobre gRPC (máx. 2 páginas) e materiais de apoio
├── benchmarks/            # Dados de testes, tabelas e gráficos de desempenho
└── README.md              # Documentação principal do projeto
```

---

## Descrição das Questões

### Questão 1 — Soma dos Quadrados em um Intervalo Gigante
Cálculo de $\sum_{i=1}^{N} i^2$ utilizando apenas laços de repetição (sem fórmula fechada), com precisão arbitrária (`BigInteger`), distribuído entre:
- **1 Coordenador (Servidor TCP):** divide o intervalo $[1, N]$ em blocos menores e consolida as somas parciais.
- **Múltiplos Trabalhadores (Clientes TCP):** solicitam blocos, calculam a soma dos quadrados localmente e retornam o resultado parcial.

### Questão 2 — Contagem de Primos em um Intervalo Gigante
Contagem da quantidade de números primos no intervalo $[1, N]$, reaproveitando a arquitetura distribuída da Questão 1 com foco em:
- **Balanceamento dinâmico por fila de blocos** (trabalhadores solicitam novos blocos sob demanda);
- **Resiliência:** caso um trabalhador desconecte ou falhe durante o processamento de um bloco, o coordenador reencaminha esse bloco para outro trabalhador disponível.

### Modos de Execução Avaliados (Q1 e Q2)
Para ambas as questões, o sistema implementa e compara:
1. **Concorrente:** múltiplas tarefas/threads executando de forma concorrente sem paralelismo multi-core simultâneo.
2. **Paralelo sem afinidade:** múltiplas threads executando em paralelo em múltiplos núcleos gerenciados livremente pelo escalonador do sistema operacional.
3. **Paralelo com afinidade de processador:** múltiplas threads executando em paralelo com fixação explícita (*pinning*) em núcleos específicos da CPU.

### Questão 3 — Pesquisa e Exemplo Prático de gRPC
- **Pesquisa (`docs/`):** documento (máximo de 2 páginas) explicando o que é gRPC, funcionamento sobre HTTP/2 e Protocol Buffers, tipos de chamadas e principais casos de uso.
- **Exemplo em Java (`q3-grpc-java/`):** aplicação Java demonstrando a definição de serviço em `.proto`, servidor gRPC e cliente gRPC em execução.

---

## Pré-requisitos

- **Java JDK** instalado (ex.: OpenJDK 25 LTS ou compatível).
- Rede local ou `localhost` liberado na porta configurada pelo Coordenador (para execução distribuída entre múltiplas máquinas).

---

## Como Executar

> **Nota:** Os comandos exatos de compilação e execução serão atualizados conforme os módulos em `sistema-distribuido/` e `q3-grpc-java/` forem finalizados.

### 1. Questões 1 e 2 (`sistema-distribuido/`)
1. Compilar os arquivos `.java` dentro de `sistema-distribuido/`.
2. Iniciar o **Coordenador** informando o modo de operação (`SOMA` ou `PRIMOS`), o valor de `N`, o tamanho do bloco e a porta TCP.
3. Iniciar um ou mais **Trabalhadores** informando o IP/porta do Coordenador e o modo de execução (`concorrente`, `paralelo-sem-afinidade` ou `paralelo-com-afinidade`).

### 2. Questão 3 (`q3-grpc-java/`)
1. Acessar a pasta `q3-grpc-java/`.
2. Executar o build e iniciar o **Servidor gRPC** e o **Cliente gRPC** via wrapper do projeto.

---

## Comparação de Desempenho (Benchmarks)

Os resultados dos testes variando a **quantidade de clientes** e os **modos de execução** (Concorrente, Paralelo sem afinidade e Paralelo com afinidade) serão registrados em `benchmarks/` e resumidos abaixo:

| Questão | Modo de Execução | 1 Cliente | 2 Clientes | 3 Clientes | 4 Clientes |
| :--- | :--- | :---: | :---: | :---: | :---: |
| Q1 (Soma) | Concorrente | - | - | - | - |
| Q1 (Soma) | Paralelo (sem afinidade) | - | - | - | - |
| Q1 (Soma) | Paralelo (com afinidade) | - | - | - | - |
| Q2 (Primos) | Concorrente | - | - | - | - |
| Q2 (Primos) | Paralelo (sem afinidade) | - | - | - | - |
| Q2 (Primos) | Paralelo (com afinidade) | - | - | - | - |

*(Preencher com os tempos medidos em segundos/milissegundos e anexar os gráficos gerados.)*
