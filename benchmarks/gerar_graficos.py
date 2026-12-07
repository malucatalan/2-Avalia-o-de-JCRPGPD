import csv
import os
import matplotlib.pyplot as plt
import numpy as np

BASE_DIR = os.path.dirname(os.path.abspath(__file__))
CSV_LOCAL = os.path.join(BASE_DIR, "resultados.csv")
CSV_REDE = os.path.join(BASE_DIR, "resultados_rede.csv")
CSV_BAIXO = os.path.join(BASE_DIR, "resultados_baixos.csv")

MODOS = [
    ("CONCORRENTE", "Concorrente", "#e76f51"),
    ("PARALELO", "Paralelo (sem afinidade)", "#2a9d8f"),
    ("PARALELO_AFINIDADE", "Paralelo (com afinidade)", "#264653"),
]


def carregar_dados(csv_path):
    dados = {}
    configs = {}
    with open(csv_path, encoding="utf-8") as f:
        reader = csv.DictReader(f)
        for row in reader:
            if not row or not row.get("questao"):
                continue
            q = row["questao"].strip()
            m = row["modo"].strip()
            c = int(row["clientes"].strip())
            t = int(row["tempo_ms"].strip())
            dados[(q, m, c)] = t
            configs[q] = (row["n"].strip(), row["tamanho_bloco"].strip())
    return dados, configs


def plotar_painel(ax, dados, configs, clientes, questao, titulo, ymax_fixo=None):
    x = np.arange(len(clientes))
    largura = 0.25

    for idx, (chave_modo, label_modo, cor) in enumerate(MODOS):
        valores = [dados.get((questao, chave_modo, c), 0) for c in clientes]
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
    n_fmt = f"{int(n_val):,}".replace(",", ".") if n_val.isdigit() else n_val
    bloco_fmt = f"{int(bloco_val):,}".replace(",", ".") if bloco_val.isdigit() else bloco_val
    ax.set_title(
        f"{titulo}\n(N = {n_fmt} | Bloco = {bloco_fmt})",
        fontsize=11, fontweight="bold", pad=10
    )
    ax.set_xlabel("Clientes (Trabalhadores)", fontsize=10)
    ax.set_ylabel("Tempo de Execução (ms)", fontsize=10)
    ax.set_xticks(x)
    ax.set_xticklabels([f"{c} Cli." for c in clientes])
    ax.grid(axis="y", linestyle="--", alpha=0.4)
    ax.set_axisbelow(True)

    if ymax_fixo is not None:
        ax.set_ylim(0, ymax_fixo)
    else:
        _, ymax = ax.get_ylim()
        ax.set_ylim(0, ymax * 1.15)


def gerar_grafico_individual(dados, configs, clientes, questao, titulo, arquivo_saida):
    fig, ax = plt.subplots(figsize=(9, 5.2), dpi=150)
    plotar_painel(ax, dados, configs, clientes, questao, titulo)
    ax.legend(frameon=True)
    plt.tight_layout()
    caminho = os.path.join(BASE_DIR, arquivo_saida)
    plt.savefig(caminho)
    plt.close(fig)
    print("Gráfico salvo:", caminho)


def gerar_grafico_comparativo(dados, configs, clientes, sufixo_titulo, arquivo_saida):
    max_val = max(dados.values()) if dados else 1000
    ymax_comum = max_val * 1.16

    fig, (ax1, ax2) = plt.subplots(1, 2, figsize=(13.5, 5.5), dpi=150, sharey=True)

    plotar_painel(ax1, dados, configs, clientes, "Q1_SOMA", "Q1 — Soma dos Quadrados (BigInteger / Memória)", ymax_comum)
    plotar_painel(ax2, dados, configs, clientes, "Q2_PRIMOS", "Q2 — Contagem de Primos (CPU-Bound)", ymax_comum)

    ax2.set_ylabel("")
    handles, labels = ax1.get_legend_handles_labels()
    fig.legend(handles, labels, loc="upper center", ncol=3, frameon=True, bbox_to_anchor=(0.5, 0.99))
    fig.suptitle(
        f"Comparação Geral: Questão 1 vs Questão 2{sufixo_titulo} (mesma escala em ms)",
        fontsize=13, fontweight="bold", y=1.05
    )

    plt.tight_layout(rect=[0, 0, 1, 0.92])
    caminho = os.path.join(BASE_DIR, arquivo_saida)
    plt.savefig(caminho, bbox_inches="tight")
    plt.close(fig)
    print("Gráfico salvo:", caminho)


def gerar_conjunto(csv_path, prefixo_arquivo, sufixo_arquivo, sufixo_titulo):
    if not os.path.exists(csv_path):
        return
    dados, configs = carregar_dados(csv_path)
    if not dados:
        return
    clientes = sorted({c for (_, _, c) in dados.keys()})
    gerar_grafico_individual(
        dados, configs, clientes, "Q1_SOMA",
        f"Questão 1 — Soma dos Quadrados{sufixo_titulo}",
        f"grafico_{prefixo_arquivo}q1_soma{sufixo_arquivo}.png"
    )
    gerar_grafico_individual(
        dados, configs, clientes, "Q2_PRIMOS",
        f"Questão 2 — Contagem de Primos{sufixo_titulo}",
        f"grafico_{prefixo_arquivo}q2_primos{sufixo_arquivo}.png"
    )
    gerar_grafico_comparativo(
        dados, configs, clientes, sufixo_titulo,
        f"grafico_{prefixo_arquivo}comparacao_q1_q2{sufixo_arquivo}.png"
    )


if __name__ == "__main__":
    gerar_conjunto(CSV_LOCAL, "", "", " — Modo Local (1 PC)")
    gerar_conjunto(CSV_REDE, "rede_", "", " — Modo Rede (2+ PCs)")
    gerar_conjunto(CSV_BAIXO, "", "_baixo", " (Dados Baixos)")
