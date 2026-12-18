<div align="center">

# PUISSANCE 4 IA

**Connect Four played against a Minimax + Alpha-Beta Pruning AI — shipped as both a Java Swing desktop application and a standalone zero-dependency web app.**

[![Live Demo](https://img.shields.io/badge/Play_Online-GitHub_Pages-111111?style=flat-square&logo=githubpages&logoColor=white)](https://tangozozo.github.io/puissance-4-ia/)
[![Java](https://img.shields.io/badge/Java-Swing_JDK_8%2B-ED8B00?style=flat-square&logo=openjdk&logoColor=white)](#run-the-java-desktop-version)
[![Web Edition](https://img.shields.io/badge/Web-Vanilla_HTML%2FJS-F7DF1E?style=flat-square&logo=javascript&logoColor=black)](#play-in-the-browser)
[![Zero Dependencies](https://img.shields.io/badge/Dependencies-0-10b981?style=flat-square)](#project-structure)

**🇬🇧 English** · [🇫🇷 Français](README.fr.md) · [Play Online](https://tangozozo.github.io/puissance-4-ia/) · [AI Engine](#ai-engine--heuristic) · [Difficulty Levels](#difficulty-levels) · [Quick Start](#quick-start)

</div>

---

## Overview

**Puissance 4 IA** implements the classic 6 × 7 Connect Four game with an adversarial search AI in two self-contained single-file implementations that share the same game logic and evaluation heuristic:

1. **Java Swing Desktop Edition (`ConnectFour.java`)** — Custom-painted board (`BoardPanel`), score tracking, and non-blocking AI turns executed on a background `SwingWorker` thread so the UI remains responsive during deep searches.
2. **Standalone Web Edition (`index.html`)** — Zero-dependency responsive HTML/CSS/JS port deployed directly to GitHub Pages with accessible ARIA grid roles (`role="grid"`, `aria-live="polite"`) and mobile touch support.

## Difficulty Levels

| Level | Algorithm | Search Depth | Behavior |
| :--- | :--- | :---: | :--- |
| **Facile** *(Easy)* | Uniform random legal column | 0 | Casual play, no lookahead |
| **Moyen** *(Medium)* | Minimax + Alpha-Beta pruning | 4 plies | Tactical blocks and short-term forks |
| **Difficile** *(Hard)* | Minimax + Alpha-Beta pruning | 6 plies | Strong center control, trap detection, and forced win/loss calculation |

## AI Engine & Heuristic

```mermaid
flowchart LR
    Board["6 × 7 Grid State"] --> Order["Center-First Move Ordering<br/>(cols: 3, 2, 4, 1, 5, 0, 6)"]
    Order --> Search["Minimax + Alpha-Beta Pruning<br/>(Depth 4 or 6)"]
    Search --> Term{"Terminal State<br/>(Win / Draw / Depth 0)?"}
    Term -- "AI Win / Human Win" --> WinScore["±(1,000,000 + depth)<br/>Prefer faster wins"]
    Term -- "Depth 0" --> Eval["Static Heuristic Evaluation"]
    Eval --> Center["Center Column Bonus<br/>(3 - |3 - col|)"]
    Eval --> Windows["4-Cell Sliding Windows<br/>(Horizontal, Vertical, 2 Diagonals)"]
```

### Evaluation Function Breakdown

Every 4-cell window across all four directions (horizontal, vertical, ascending diagonal, descending diagonal) is scored as follows:

| Pattern | Score | Purpose |
| :--- | :---: | :--- |
| **4 AI discs** | `+100,000` | Immediate winning line |
| **4 Human discs** | `-100,000` | Immediate losing line |
| **3 Human + 1 Empty** | `-100` | High defensive priority to block imminent threats |
| **3 AI + 1 Empty** | `+90` | Strong offensive threat creation |
| **2 AI + 2 Empty** | `+12` | Developing open lines |
| **2 Human + 2 Empty** | `-10` | Limiting opponent development |
| **Center column control** | `+(3 - |3 - c|)` | Maximizes diagonal and horizontal connectivity |

**Center-first move ordering** evaluates columns in order `[3, 2, 4, 1, 5, 0, 6]`, significantly increasing Alpha-Beta cutoffs at depth 6 without altering the optimal result.

## Project Structure

```text
puissance-4-ia/
├── ConnectFour.java   # Self-contained Java Swing desktop app + SwingWorker AI
├── index.html         # Self-contained responsive web edition (GitHub Pages)
└── README.md          # Documentation
```

## Quick Start

### Play in the Browser

Open the live GitHub Pages deployment at **[tangozozo.github.io/puissance-4-ia](https://tangozozo.github.io/puissance-4-ia/)**, or open `index.html` locally in any modern browser.

### Run the Java Desktop Version

Requires **JDK 8 or newer**:

```bash
git clone https://github.com/Tangozozo/puissance-4-ia.git
cd puissance-4-ia
javac ConnectFour.java
java ConnectFour
```

---

<div align="center">

Built by **[Tanguy Delalandre](https://tangozozo.github.io/portfolio/)** · [GitHub](https://github.com/Tangozozo)

</div>
