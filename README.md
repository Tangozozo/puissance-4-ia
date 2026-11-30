# Puissance 4 contre une IA

Petit jeu de Puissance 4 réalisé en Java avec Swing. Joue en cliquant sur une colonne. L’IA propose trois niveaux : coups aléatoires, recherche minimax sur 4 coups, puis minimax avec élagage alpha-bêta sur 6 coups.

## Lancer le jeu

Avec un JDK installé (Java 8 ou plus récent), depuis ce dossier :

```bash
javac ConnectFour.java
java ConnectFour
```

## Pistes pour le portfolio

- Expliquer le plateau représenté par une matrice de 6 × 7.
- Présenter la recherche minimax et l’élagage alpha-bêta.
- Montrer la fonction d’évaluation : menaces de quatre pions, contrôle du centre et blocage de l’adversaire.
- Ajouter ensuite un écran d’accueil, des animations ou un mode deux joueurs.
