import csv
import os
import matplotlib.pyplot as plt
import numpy as np

BASE_DIR = os.path.dirname(os.path.abspath(__file__))
CSV_PATH = os.path.join(BASE_DIR, "resultados.csv")

def carregar_dados():
    dados = {}
    configs = {}
    with open(CSV_PATH, encoding="utf-8") as f:
        reader = csv.DictReader(f)
        for row in reader:
            q = row["questao"].strip()
            m = row["modo"].strip()
            c = int(row["clientes"].strip())
            t = int(row["tempo_ms"].strip())
            dados[(q, m, c)] = t
            configs[q] = (row["n"].strip(), row["tamanho_bloco"].strip())
    return dados, configs

def gerar_grafico(dados, configs, questao, titulo, arquivo_saida):
    clientes = [1, 2, 3, 4]
    modos = [
        ("CONCORRENTE", "Concorrente", "#e76f51"),
        ("PARALELO", "Paralelo (sem afinidade)", "#2a9d8f"),
        ("PARALELO_AFINIDADE", "Paralelo (com afinidade)", "#264653"),
    ]

    x = np.arange(len(clientes))
    largura = 0.25

    fig, ax = plt.subplots(figsize=(9, 5.2), dpi=150)

    for idx, (chave_modo, label_modo, cor) in enumerate(modos):
        valores = [dados.get((questao, chave_modo, c), 0) for c in clientes]
        deslocamento = (idx - 1) * largura
        barras = ax.bar(x + deslocamento, valores, largura, label=label_modo, color=cor, edgecolor="white", linewidth=0.6)
        for barra in barras:
            h = barra.get_height()
            if h > 0:
                ax.annotate(
                    f"{h} ms",
                    xy=(barra.get_x() + barra.get_width() / 2, h),
                    xytext=(0, 3),
                    textcoords="offset points",
                    ha="center",
                    va="bottom",
                    fontsize=8,
                    fontweight="bold",
                )

    n_val, bloco_val = configs.get(questao, ("?", "?"))
    ax.set_title(f"{titulo}\n(N = {int(n_val):,} | Bloco = {int(bloco_val):,})".replace(",", "."), fontsize=12, fontweight="bold", pad=12)
    ax.set_xlabel("Quantidade de Clientes (Trabalhadores)", fontsize=10.5)
    ax.set_ylabel("Tempo de Execução (ms)", fontsize=10.5)
    ax.set_xticks(x)
    ax.set_xticklabels([f"{c} Cliente{'s' if c > 1 else ''}" for c in clientes])
    ax.grid(axis="y", linestyle="--", alpha=0.4)
    ax.set_axisbelow(True)
    ax.legend(frameon=True)

    # Folga no topo para os rótulos
    ymin, ymax = ax.get_ylim()
    ax.set_ylim(0, ymax * 1.15)

    plt.tight_layout()
    caminho = os.path.join(BASE_DIR, arquivo_saida)
    plt.savefig(caminho)
    plt.close(fig)
    print("Gráfico salvo:", caminho)

if __name__ == "__main__":
    dados, configs = carregar_dados()
    gerar_grafico(dados, configs, "Q1_SOMA", "Questão 1 — Soma dos Quadrados", "grafico_q1_soma.png")
    gerar_grafico(dados, configs, "Q2_PRIMOS", "Questão 2 — Contagem de Primos", "grafico_q2_primos.png")
