import csv
import os
import matplotlib.pyplot as plt
import numpy as np

BASE_DIR = os.path.dirname(os.path.abspath(__file__))
CSV_PATH = os.path.join(BASE_DIR, "resultados.csv")

MODOS = [
    ("CONCORRENTE", "Concorrente", "#e76f51"),
    ("PARALELO", "Paralelo (sem afinidade)", "#2a9d8f"),
    ("PARALELO_AFINIDADE", "Paralelo (com afinidade)", "#264653"),
]
CLIENTES = [1, 2, 3, 4]


def carregar_dados(caminho_csv):
    dados = {}
    configs = {}
    with open(caminho_csv, encoding="utf-8") as f:
        reader = csv.DictReader(f)
        for row in reader:
            q = row["questao"].strip()
            m = row["modo"].strip()
            c = int(row["clientes"].strip())
            t = int(row["tempo_ms"].strip())
            dados[(q, m, c)] = t
            configs[q] = (row["n"].strip(), row["tamanho_bloco"].strip())
    return dados, configs


def plotar_painel(ax, dados, configs, questao, titulo, ymax_fixo=None):
    x = np.arange(len(CLIENTES))
    largura = 0.25

    for idx, (chave_modo, label_modo, cor) in enumerate(MODOS):
        valores = [dados.get((questao, chave_modo, c), 0) for c in CLIENTES]
        deslocamento = (idx - 1) * largura
        barras = ax.bar(
            x + deslocamento, valores, largura,
            label=label_modo, color=cor, edgecolor="white", linewidth=0.6
        )
        for barra in barras:
            h = barra.get_height()
            if h > 0:
                ax.annotate(
                    f"{h}",
                    xy=(barra.get_x() + barra.get_width() / 2, h),
                    xytext=(0, 3),
                    textcoords="offset points",
                    ha="center",
                    va="bottom",
                    fontsize=7.5,
                    fontweight="bold",
                )

    n_val, bloco_val = configs.get(questao, ("?", "?"))
    ax.set_title(
        f"{titulo}\n(N = {int(n_val):,} | Bloco = {int(bloco_val):,})".replace(",", "."),
        fontsize=11, fontweight="bold", pad=10
    )
    ax.set_xlabel("Clientes (Trabalhadores)", fontsize=10)
    ax.set_ylabel("Tempo de Execução (ms)", fontsize=10)
    ax.set_xticks(x)
    ax.set_xticklabels([f"{c} Cli." for c in CLIENTES])
    ax.grid(axis="y", linestyle="--", alpha=0.4)
    ax.set_axisbelow(True)

    if ymax_fixo is not None:
        ax.set_ylim(0, ymax_fixo)
    else:
        _, ymax = ax.get_ylim()
        ax.set_ylim(0, ymax * 1.15)


def gerar_grafico_individual(dados, configs, questao, titulo, arquivo_saida):
    fig, ax = plt.subplots(figsize=(9, 5.2), dpi=150)
    plotar_painel(ax, dados, configs, questao, titulo)
    ax.legend(frameon=True)
    plt.tight_layout()
    caminho = os.path.join(BASE_DIR, arquivo_saida)
    plt.savefig(caminho)
    plt.close(fig)
    print("Gráfico salvo:", caminho)


def gerar_grafico_comparativo(dados, configs, arquivo_saida):
    max_val = max(dados.values()) if dados else 1000
    ymax_comum = max_val * 1.16

    fig, (ax1, ax2) = plt.subplots(1, 2, figsize=(13.5, 5.5), dpi=150, sharey=True)

    plotar_painel(ax1, dados, configs, "Q1_SOMA", "Q1 — Soma dos Quadrados (BigInteger / Memória)", ymax_comum)
    plotar_painel(ax2, dados, configs, "Q2_PRIMOS", "Q2 — Contagem de Primos (CPU-Bound)", ymax_comum)

    ax2.set_ylabel("")
    handles, labels = ax1.get_legend_handles_labels()
    fig.legend(handles, labels, loc="upper center", ncol=3, frameon=True, bbox_to_anchor=(0.5, 0.99))
    fig.suptitle(
        "Comparação Geral: Questão 1 vs Questão 2 (mesma escala em ms)",
        fontsize=13, fontweight="bold", y=1.05
    )

    plt.tight_layout(rect=[0, 0, 1, 0.92])
    caminho = os.path.join(BASE_DIR, arquivo_saida)
    plt.savefig(caminho, bbox_inches="tight")
    plt.close(fig)
    print("Gráfico salvo:", caminho)


if __name__ == "__main__":
    if os.path.exists(CSV_PATH):
        dados, configs = carregar_dados(CSV_PATH)
        gerar_grafico_individual(dados, configs, "Q1_SOMA", "Questão 1 — Soma dos Quadrados", "grafico_q1_soma.png")
        gerar_grafico_individual(dados, configs, "Q2_PRIMOS", "Questão 2 — Contagem de Primos", "grafico_q2_primos.png")
        gerar_grafico_comparativo(dados, configs, "grafico_comparacao_q1_q2.png")

    csv_baixo = os.path.join(BASE_DIR, "resultados_baixos.csv")
    if os.path.exists(csv_baixo):
        dados_b, configs_b = carregar_dados(csv_baixo)
        gerar_grafico_individual(dados_b, configs_b, "Q1_SOMA", "Questão 1 — Soma dos Quadrados (Dados Baixos)", "grafico_q1_soma_baixo.png")
        gerar_grafico_individual(dados_b, configs_b, "Q2_PRIMOS", "Questão 2 — Contagem de Primos (Dados Baixos)", "grafico_q2_primos_baixo.png")
        gerar_grafico_comparativo(dados_b, configs_b, "grafico_comparacao_q1_q2_baixo.png")
