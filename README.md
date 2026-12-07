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

### 1. Questões 1 e 2 (`sistema-distribuido/`)
```powershell
cd sistema-distribuido
javac -encoding UTF-8 -cp ".;lib/*" *.java
java -cp ".;lib/*" Main
```
Pelo menu do `Main`, é possível executar localmente a **Q1**, a **Q2**, consultar a **Comparação Geral** (`benchmarks/resultados.csv`), ou iniciar **Coordenador** / **Trabalhador(es)** em **Modo Rede (2+ PCs)**.

### 2. Questão 3 (`q3-grpc-java/`)
1. Acessar a pasta `q3-grpc-java/`.
2. Iniciar o servidor (`grpc.Server`) e executar o cliente (`grpc.Client`) via Maven ou IDE.

---

## Comparação de Desempenho (Benchmarks)

Os resultados dos testes variando a **quantidade de clientes** e os **modos de execução** (Concorrente, Paralelo sem afinidade e Paralelo com afinidade) estão registrados em [benchmarks/resultados.csv](benchmarks/resultados.csv) e resumidos abaixo:

- **Q1 (Soma dos Quadrados):** `N = 200.000.000` | `Bloco = 10.000.000` (20 blocos)
- **Q2 (Contagem de Primos):** `N = 30.000.000` | `Bloco = 1.500.000` (20 blocos)

| Questão | Modo de Execução | 1 Cliente | 2 Clientes | 3 Clientes | 4 Clientes |
| :--- | :--- | :---: | :---: | :---: | :---: |
| Q1 (Soma) | Concorrente | 3606 ms | 3544 ms | 3585 ms | 3564 ms |
| Q1 (Soma) | Paralelo (sem afinidade) | 1376 ms | 1310 ms | 1304 ms | 1416 ms |
| Q1 (Soma) | Paralelo (com afinidade) | 1538 ms | 1441 ms | 1563 ms | 1650 ms |
| Q2 (Primos) | Concorrente | 6430 ms | 6286 ms | 6291 ms | 6262 ms |
| Q2 (Primos) | Paralelo (sem afinidade) | 1153 ms | 973 ms | 885 ms | 898 ms |
| Q2 (Primos) | Paralelo (com afinidade) | 1408 ms | 1201 ms | 1112 ms | 1117 ms |

### Gráficos Comparativos

![Comparação Geral Q1 vs Q2](benchmarks/grafico_comparacao_q1_q2.png)

![Gráfico Q1 - Soma dos Quadrados](benchmarks/grafico_q1_soma.png)

![Gráfico Q2 - Contagem de Primos](benchmarks/grafico_q2_primos.png)

---

### Comparação com Valores Baixos (`N = 10.000`, `Bloco = 500`)

Registrado em [benchmarks/resultados_baixos.csv](benchmarks/resultados_baixos.csv) para evidenciar o impacto do *overhead* de rede, threads e chamadas JNA quando o volume de cálculo é pequeno:

| Questão | Modo de Execução | 1 Cliente | 2 Clientes | 3 Clientes | 4 Clientes |
| :--- | :--- | :---: | :---: | :---: | :---: |
| Q1 (Soma) | Concorrente | 135 ms* | 12 ms | 15 ms | 8 ms |
| Q1 (Soma) | Paralelo (sem afinidade) | 8 ms | 11 ms | 6 ms | 6 ms |
| Q1 (Soma) | Paralelo (com afinidade) | 28 ms | 32 ms | 10 ms | 10 ms |
| Q2 (Primos) | Concorrente | 9 ms | 8 ms | 4 ms | 6 ms |
| Q2 (Primos) | Paralelo (sem afinidade) | 6 ms | 5 ms | 6 ms | 5 ms |
| Q2 (Primos) | Paralelo (com afinidade) | 37 ms | 24 ms | 23 ms | 14 ms |

*\*A primeira execução (`135 ms`) inclui o aquecimento inicial da JVM e carregamento da biblioteca JNA.*

![Comparação Geral (Dados Baixos)](benchmarks/grafico_comparacao_q1_q2_baixo.png)

![Gráfico Q1 - Soma dos Quadrados (Dados Baixos)](benchmarks/grafico_q1_soma_baixo.png)

![Gráfico Q2 - Contagem de Primos (Dados Baixos)](benchmarks/grafico_q2_primos_baixo.png)
