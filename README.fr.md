<div align="center">

# PUISSANCE 4 IA

**Puissance 4 contre une IA Minimax avec élagage Alpha-Bêta — livré en application desktop Java Swing et en version web autonome zéro dépendance.**

[![Jouer en ligne](https://img.shields.io/badge/Jouer_en_ligne-GitHub_Pages-111111?style=flat-square&logo=githubpages&logoColor=white)](https://tangozozo.github.io/puissance-4-ia/)
[![Java](https://img.shields.io/badge/Java-Swing_JDK_8%2B-ED8B00?style=flat-square&logo=openjdk&logoColor=white)](#lancer-la-version-desktop-java)
[![Version Web](https://img.shields.io/badge/Web-HTML%2FJS_Natif-F7DF1E?style=flat-square&logo=javascript&logoColor=black)](#jouer-dans-le-navigateur)
[![Zéro Dépendance](https://img.shields.io/badge/D%C3%A9pendances-0-10b981?style=flat-square)](#structure-du-projet)

[🇬🇧 English](README.md) · **🇫🇷 Français** · [Jouer en ligne](https://tangozozo.github.io/puissance-4-ia/) · [Moteur IA](#moteur-ia--heuristique) · [Niveaux](#niveaux-de-difficulté) · [Démarrage rapide](#démarrage-rapide)

</div>

---

## Présentation

**Puissance 4 IA** implémente le jeu classique sur plateau 6 × 7 contre une IA de recherche adversaire en deux éditions autonomes monofichiers partageant exactement la même logique de jeu et la même fonction d'évaluation :

1. **Édition Desktop Java Swing (`ConnectFour.java`)** — Plateau peint sur mesure (`BoardPanel`), suivi des scores et calculs de l'IA exécutés sur un thread secondaire `SwingWorker` pour garder l'interface fluide.
2. **Édition Web autonome (`index.html`)** — Portage HTML/CSS/JS zéro dépendance déployé sur GitHub Pages, avec grille accessible ARIA (`role="grid"`, `aria-live="polite"`) et support tactile mobile.

## Niveaux de difficulté

| Niveau | Algorithme | Profondeur | Comportement |
| :--- | :--- | :---: | :--- |
| **Facile** | Colonne légale aléatoire uniforme | 0 | Partie détente, sans anticipation |
| **Moyen** | Minimax + élagage Alpha-Bêta | 4 coups | Blocages tactiques et fourchettes courtes |
| **Difficile** | Minimax + élagage Alpha-Bêta | 6 coups | Contrôle du centre, détection de pièges et calcul de victoires forcées |

## Moteur IA & heuristique

```mermaid
flowchart LR
    Board["Grille 6 × 7"] --> Order["Ordre des coups centre-d'abord<br/>(colonnes : 3, 2, 4, 1, 5, 0, 6)"]
    Order --> Search["Minimax + Élagage Alpha-Bêta<br/>(Profondeur 4 ou 6)"]
    Search --> Term{"État terminal<br/>(Victoire / Nul / Profondeur 0) ?"}
    Term -- "Victoire IA / Humain" --> WinScore["±(1 000 000 + profondeur)<br/>Favorise les victoires rapides"]
    Term -- "Profondeur 0" --> Eval["Évaluation heuristique statique"]
    Eval --> Center["Bonus contrôle du centre<br/>(3 - |3 - col|)"]
    Eval --> Windows["Fenêtres glissantes de 4 cases<br/>(Horizontale, Verticale, 2 Diagonales)"]
```

### Pondération de la fonction d'évaluation

Chaque fenêtre de 4 cases sur les quatre directions (horizontale, verticale, diagonale montante, diagonale descendante) est notée ainsi :

| Motif | Score | Rôle |
| :--- | :---: | :--- |
| **4 pions IA** | `+100 000` | Alignement gagnant immédiat |
| **4 pions Humain** | `-100 000` | Alignement perdant immédiat |
| **3 Humain + 1 Vide** | `-100` | Priorité défensive élevée pour bloquer les menaces |
| **3 IA + 1 Vide** | `+90` | Création de menace offensive directe |
| **2 IA + 2 Vides** | `+12` | Développement de lignes ouvertes |
| **2 Humain + 2 Vides** | `-10` | Limitation du jeu adverse |
| **Contrôle du centre** | `+(3 - |3 - c|)` | Maximise les connexions horizontales et diagonales |

L'**exploration centre-d'abord** (`[3, 2, 4, 1, 5, 0, 6]`) multiplie les coupures Alpha-Bêta à profondeur 6 sans altérer le coup optimal.

## Structure du projet

```text
puissance-4-ia/
├── ConnectFour.java   # Application desktop Java Swing autonome + IA SwingWorker
├── index.html         # Édition web responsive autonome (GitHub Pages)
├── README.md          # Documentation (EN)
└── README.fr.md       # Documentation (FR)
```

## Démarrage rapide

### Jouer dans le navigateur

Ouvre la version déployée sur **[tangozozo.github.io/puissance-4-ia](https://tangozozo.github.io/puissance-4-ia/)** ou ouvre `index.html` localement dans ton navigateur.

### Lancer la version desktop Java

Nécessite un **JDK 8 ou supérieur** :

```bash
git clone https://github.com/Tangozozo/puissance-4-ia.git
cd puissance-4-ia
javac ConnectFour.java
java ConnectFour
```

---

<div align="center">

Développé par **[Tanguy Delalandre](https://tangozozo.github.io/portfolio/)** · [GitHub](https://github.com/Tangozozo)

</div>
