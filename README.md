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

- **Q1 (Soma dos Quadrados):** `N = 10.000.000` | `Bloco = 500.000` (20 blocos)
- **Q2 (Contagem de Primos):** `N = 5.000.000` | `Bloco = 250.000` (20 blocos)

| Questão | Modo de Execução | 1 Cliente | 2 Clientes | 3 Clientes | 4 Clientes |
| :--- | :--- | :---: | :---: | :---: | :---: |
| Q1 (Soma) | Concorrente | 374 ms | 227 ms | 203 ms | 169 ms |
| Q1 (Soma) | Paralelo (sem afinidade) | 91 ms | 99 ms | 72 ms | 99 ms |
| Q1 (Soma) | Paralelo (com afinidade) | 119 ms | 84 ms | 73 ms | 74 ms |
| Q2 (Primos) | Concorrente | 643 ms | 512 ms | 508 ms | 506 ms |
| Q2 (Primos) | Paralelo (sem afinidade) | 108 ms | 73 ms | 86 ms | 77 ms |
| Q2 (Primos) | Paralelo (com afinidade) | 149 ms | 108 ms | 97 ms | 107 ms |

### Gráficos Comparativos

![Gráfico Q1 - Soma dos Quadrados](benchmarks/grafico_q1_soma.png)

![Gráfico Q2 - Contagem de Primos](benchmarks/grafico_q2_primos.png)
