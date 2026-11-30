import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

/** Puissance 4 contre une IA minimax avec élagage alpha-bêta. */
public class ConnectFour extends JFrame {
    private static final int ROWS = 6, COLS = 7;
    private static final int EMPTY = 0, HUMAN = 1, AI = 2;
    private static final Color BG = new Color(13, 20, 38), BOARD = new Color(32, 74, 150);
    private final int[][] grid = new int[ROWS][COLS];
    private final BoardPanel boardPanel = new BoardPanel();
    private final JLabel status = new JLabel("À toi de jouer — choisis une colonne", SwingConstants.CENTER);
    private final JLabel score = new JLabel("TOI  0     •     IA  0", SwingConstants.CENTER);
    private int humanWins, aiWins, difficulty = 2;
    private boolean gameOver, thinking;

    public ConnectFour() {
        super("PUISSANCE 4  /  VS IA");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(720, 700));
        setSize(820, 790);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG);
        setLayout(new BorderLayout(0, 12));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BG);
        header.setBorder(BorderFactory.createEmptyBorder(22, 24, 4, 24));
        JLabel title = new JLabel("PUISSANCE 4", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 30));
        title.setForeground(Color.WHITE);
        score.setForeground(new Color(170, 190, 225));
        score.setFont(new Font("SansSerif", Font.BOLD, 13));
        header.add(title, BorderLayout.NORTH);
        header.add(score, BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);

        boardPanel.setPreferredSize(new Dimension(650, 500));
        boardPanel.setBorder(BorderFactory.createEmptyBorder(10, 22, 10, 22));
        add(boardPanel, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout(10, 10));
        footer.setBackground(BG);
        footer.setBorder(BorderFactory.createEmptyBorder(0, 28, 22, 28));
        status.setForeground(Color.WHITE);
        status.setFont(new Font("SansSerif", Font.BOLD, 15));
        footer.add(status, BorderLayout.NORTH);
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        controls.setBackground(BG);
        JComboBox<String> levels = new JComboBox<>(new String[]{"Facile", "Moyen", "Difficile"});
        levels.setSelectedIndex(1);
        levels.addActionListener(e -> difficulty = levels.getSelectedIndex());
        JButton reset = new JButton("Nouvelle partie");
        reset.setFocusPainted(false);
        reset.addActionListener(e -> resetGame());
        controls.add(new JLabel("NIVEAU"));
        controls.add(levels);
        controls.add(reset);
        footer.add(controls, BorderLayout.SOUTH);
        add(footer, BorderLayout.SOUTH);
        boardPanel.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { playHuman(boardPanel.columnAt(e.getX())); }
        });
        setVisible(true);
    }

    private void playHuman(int col) {
        if (col < 0 || gameOver || thinking || grid[0][col] != EMPTY) return;
        drop(grid, col, HUMAN);
        boardPanel.repaint();
        if (won(grid, HUMAN)) { finish("Bien joué, tu as gagné !", true); return; }
        if (full(grid)) { finish("Match nul !", false); return; }
        thinking = true;
        status.setText("L’IA réfléchit…");
        new SwingWorker<Integer, Void>() {
            @Override protected Integer doInBackground() { return chooseMove(); }
            @Override protected void done() {
                try {
                    int move = get();
                    if (move >= 0) drop(grid, move, AI);
                    boardPanel.repaint();
                    if (won(grid, AI)) finish("L’IA remporte la partie.", false);
                    else if (full(grid)) finish("Match nul !", false);
                    else status.setText("À toi de jouer — choisis une colonne");
                } catch (Exception ex) { status.setText("Erreur pendant le coup de l’IA."); }
                thinking = false;
            }
        }.execute();
    }

    private int chooseMove() {
        int depth = difficulty == 0 ? 1 : difficulty == 1 ? 4 : 6;
        if (difficulty == 0) {
            java.util.List<Integer> moves = validMoves(grid);
            return moves.get(new Random().nextInt(moves.size()));
        }
        int best = Integer.MIN_VALUE, bestCol = -1;
        int[][] copy = copy(grid);
        for (int c : orderedMoves(copy)) {
            drop(copy, c, AI);
            int value = minimax(copy, depth - 1, Integer.MIN_VALUE, Integer.MAX_VALUE, false);
            undo(copy, c);
            if (value > best) { best = value; bestCol = c; }
        }
        return bestCol;
    }

    private int minimax(int[][] b, int depth, int alpha, int beta, boolean maximizing) {
        if (won(b, AI)) return 1_000_000 + depth;
        if (won(b, HUMAN)) return -1_000_000 - depth;
        if (depth == 0 || full(b)) return evaluate(b);
        if (maximizing) {
            int value = Integer.MIN_VALUE;
            for (int c : orderedMoves(b)) {
                drop(b, c, AI); value = Math.max(value, minimax(b, depth - 1, alpha, beta, false)); undo(b, c);
                alpha = Math.max(alpha, value); if (alpha >= beta) break;
            }
            return value;
        } else {
            int value = Integer.MAX_VALUE;
            for (int c : orderedMoves(b)) {
                drop(b, c, HUMAN); value = Math.min(value, minimax(b, depth - 1, alpha, beta, true)); undo(b, c);
                beta = Math.min(beta, value); if (alpha >= beta) break;
            }
            return value;
        }
    }

    private int evaluate(int[][] b) {
        int s = 0;
        for (int r = 0; r < ROWS; r++) for (int c = 0; c < COLS; c++) if (b[r][c] == AI) s += 3 - Math.abs(3 - c);
        for (int r = 0; r < ROWS; r++) for (int c = 0; c < COLS - 3; c++) s += scoreWindow(b[r][c], b[r][c+1], b[r][c+2], b[r][c+3]);
        for (int r = 0; r < ROWS - 3; r++) for (int c = 0; c < COLS; c++) s += scoreWindow(b[r][c], b[r+1][c], b[r+2][c], b[r+3][c]);
        for (int r = 0; r < ROWS - 3; r++) for (int c = 0; c < COLS - 3; c++) s += scoreWindow(b[r][c], b[r+1][c+1], b[r+2][c+2], b[r+3][c+3]);
        for (int r = 3; r < ROWS; r++) for (int c = 0; c < COLS - 3; c++) s += scoreWindow(b[r][c], b[r-1][c+1], b[r-2][c+2], b[r-3][c+3]);
        return s;
    }
    private int scoreWindow(int a, int b, int c, int d) {
        int ai = 0, human = 0, empty = 0;
        for (int v : new int[]{a,b,c,d}) { if (v == AI) ai++; else if (v == HUMAN) human++; else empty++; }
        if (ai > 0 && human > 0) return 0;
        if (ai == 4) return 100_000; if (human == 4) return -100_000;
        if (ai == 3 && empty == 1) return 90; if (ai == 2 && empty == 2) return 12;
        if (human == 3 && empty == 1) return -100; if (human == 2 && empty == 2) return -10;
        return 0;
    }
    private java.util.List<Integer> orderedMoves(int[][] b) {
        java.util.List<Integer> m = validMoves(b);
        m.sort(Comparator.comparingInt(c -> Math.abs(3 - c)));
        return m;
    }
    private java.util.List<Integer> validMoves(int[][] b) {
        java.util.List<Integer> m = new ArrayList<>(); for (int c = 0; c < COLS; c++) if (b[0][c] == EMPTY) m.add(c); return m;
    }
    private static void drop(int[][] b, int col, int player) { for (int r = ROWS - 1; r >= 0; r--) if (b[r][col] == EMPTY) { b[r][col] = player; return; } }
    private static void undo(int[][] b, int col) { for (int r = 0; r < ROWS; r++) if (b[r][col] != EMPTY) { b[r][col] = EMPTY; return; } }
    private static int[][] copy(int[][] b) { int[][] n = new int[ROWS][COLS]; for (int r = 0; r < ROWS; r++) n[r] = b[r].clone(); return n; }
    private static boolean full(int[][] b) { for (int c = 0; c < COLS; c++) if (b[0][c] == EMPTY) return false; return true; }
    private static boolean won(int[][] b, int p) {
        for (int r = 0; r < ROWS; r++) for (int c = 0; c < COLS; c++) if (b[r][c] == p) {
            if (c + 3 < COLS && b[r][c+1] == p && b[r][c+2] == p && b[r][c+3] == p) return true;
            if (r + 3 < ROWS && b[r+1][c] == p && b[r+2][c] == p && b[r+3][c] == p) return true;
            if (r + 3 < ROWS && c + 3 < COLS && b[r+1][c+1] == p && b[r+2][c+2] == p && b[r+3][c+3] == p) return true;
            if (r >= 3 && c + 3 < COLS && b[r-1][c+1] == p && b[r-2][c+2] == p && b[r-3][c+3] == p) return true;
        } return false;
    }
    private void finish(String message, boolean humanWon) {
        gameOver = true; if (humanWon) humanWins++; else if (!message.startsWith("Match nul")) aiWins++;
        status.setText(message); score.setText("TOI  " + humanWins + "     •     IA  " + aiWins); boardPanel.repaint();
    }
    private void resetGame() { for (int[] row : grid) Arrays.fill(row, EMPTY); gameOver = false; thinking = false; status.setText("À toi de jouer — choisis une colonne"); boardPanel.repaint(); }

    private class BoardPanel extends JPanel {
        BoardPanel() { setOpaque(false); setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); }
        int columnAt(int x) { int cell = Math.min(getWidth() - 44, (getHeight() - 20) * 7 / 6) / COLS; int left = (getWidth() - cell * COLS) / 2; return x < left || x >= left + cell * COLS ? -1 : (x - left) / cell; }
        @Override protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics); Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int cell = Math.min((getWidth() - 44) / COLS, (getHeight() - 20) / ROWS), w = cell * COLS, h = cell * ROWS;
            int x0 = (getWidth() - w) / 2, y0 = (getHeight() - h) / 2;
            g.setColor(BOARD); g.fillRoundRect(x0 - 8, y0 - 8, w + 16, h + 16, 25, 25);
            for (int r = 0; r < ROWS; r++) for (int c = 0; c < COLS; c++) {
                g.setColor(new Color(18, 29, 51)); g.fillOval(x0 + c * cell + 7, y0 + r * cell + 7, cell - 14, cell - 14);
                if (grid[r][c] != EMPTY) {
                    g.setColor(grid[r][c] == HUMAN ? new Color(255, 193, 70) : new Color(255, 91, 113));
                    g.fillOval(x0 + c * cell + 7, y0 + r * cell + 7, cell - 14, cell - 14);
                    g.setColor(new Color(255,255,255,70)); g.drawArc(x0 + c * cell + 12, y0 + r * cell + 11, cell - 25, cell - 25, 20, 125);
                }
            }
            g.dispose();
        }
    }
    public static void main(String[] args) { SwingUtilities.invokeLater(ConnectFour::new); }
}
