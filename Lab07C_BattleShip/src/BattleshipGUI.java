import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class BattleshipGUI extends JFrame {
    private final JButton[][] buttons = new JButton[Board.SIZE][Board.SIZE];
    private Board board = new Board();
    private int missCounter = 0;
    private int strikeCounter = 0;
    private int totalMiss = 0;
    private int totalHit = 0;
    private final JLabel missLabel = new JLabel("MISS (streak): 0");
    private final JLabel strikeLabel = new JLabel("STRIKE: 0");
    private final JLabel totalMissLabel = new JLabel("TOTAL MISS: 0");
    private final JLabel totalHitLabel = new JLabel("TOTAL HIT: 0");

    public BattleshipGUI() {
        super("Battleship - Single Player");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));
        add(createTopPanel(), BorderLayout.NORTH);
        add(createBoardPanel(), BorderLayout.CENTER);
        add(createBottomPanel(), BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(null);
        startNewGame();
    }

    private JPanel createTopPanel() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 5));
        JLabel title = new JLabel("Battleship");
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        p.add(title);
        return p;
    }

    private JPanel createBoardPanel() {
        JPanel p = new JPanel(new GridLayout(Board.SIZE, Board.SIZE));
        for (int r = 0; r < Board.SIZE; r++) {
            for (int c = 0; c < Board.SIZE; c++) {
                JButton b = new JButton("~");
                b.setFont(new Font("Monospaced", Font.PLAIN, 18));
                b.putClientProperty("r", r);
                b.putClientProperty("c", c);
                b.addActionListener(cellListener);
                buttons[r][c] = b;
                p.add(b);
            }
        }
        return p;
    }

    private JPanel createBottomPanel() {
        JPanel p = new JPanel(new BorderLayout());
        JPanel counters = new JPanel(new GridLayout(2, 2));
        counters.add(missLabel);
        counters.add(strikeLabel);
        counters.add(totalMissLabel);
        counters.add(totalHitLabel);
        p.add(counters, BorderLayout.CENTER);
        JPanel controls = new JPanel();
        JButton playAgain = new JButton("Play Again");
        JButton quit = new JButton("Quit");
        playAgain.addActionListener(e -> {
            int ans = JOptionPane.showConfirmDialog(this, "Are you sure you want to start a new game?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (ans == JOptionPane.YES_OPTION) startNewGame();
        });
        quit.addActionListener(e -> {
            int ans = JOptionPane.showConfirmDialog(this, "Quit the game?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (ans == JOptionPane.YES_OPTION) System.exit(0);
        });
        controls.add(playAgain);
        controls.add(quit);
        p.add(controls, BorderLayout.EAST);
        return p;
    }

    private final ActionListener cellListener = new ActionListener() {
        @Override
        public void actionPerformed(ActionEvent e) {
            JButton b = (JButton) e.getSource();
            int r = (int) b.getClientProperty("r");
            int c = (int) b.getClientProperty("c");
            Board.FireResult result = board.fireAt(r, c);
            if (result.status == Board.FireStatus.ALREADY) return;
            b.setEnabled(false);
            if (result.status == Board.FireStatus.HIT) {
                totalHit++;
                missCounter = 0;
                b.setText("X");
                b.setForeground(Color.WHITE);
                b.setBackground(Color.RED);
                if (result.sunkShip != null)
                    JOptionPane.showMessageDialog(BattleshipGUI.this, "You sunk a ship of size " + result.sunkShip.size() + "!");
                if (result.allSunk) {
                    updateCounters();
                    int ans = JOptionPane.showConfirmDialog(BattleshipGUI.this, "You won! Play again?", "Victory", JOptionPane.YES_NO_OPTION);
                    if (ans == JOptionPane.YES_OPTION) startNewGame();
                    else System.exit(0);
                    return;
                }
            } else {
                totalMiss++;
                missCounter++;
                b.setText("M");
                b.setForeground(Color.BLACK);
                b.setBackground(Color.YELLOW);
                if (missCounter >= 5) {
                    strikeCounter++;
                    missCounter = 0;
                    JOptionPane.showMessageDialog(BattleshipGUI.this, "5 misses in a row -> Strike " + strikeCounter + "!");
                    if (strikeCounter >= 3) {
                        updateCounters();
                        int ans = JOptionPane.showConfirmDialog(BattleshipGUI.this, "You lost (3 strikes). Play again?", "Defeat", JOptionPane.YES_NO_OPTION);
                        if (ans == JOptionPane.YES_OPTION) startNewGame();
                        else System.exit(0);
                        return;
                    }
                }
            }
            updateCounters();
        }
    };

    private void updateCounters() {
        missLabel.setText("MISS (streak): " + missCounter);
        strikeLabel.setText("STRIKE: " + strikeCounter);
        totalMissLabel.setText("TOTAL MISS: " + totalMiss);
        totalHitLabel.setText("TOTAL HIT: " + totalHit);
    }

    private void startNewGame() {
        board = new Board();
        missCounter = 0;
        strikeCounter = 0;
        totalMiss = 0;
        totalHit = 0;
        for (int r = 0; r < Board.SIZE; r++) {
            for (int c = 0; c < Board.SIZE; c++) {
                JButton b = buttons[r][c];
                b.setEnabled(true);
                b.setText("~");
                b.setBackground(null);
                b.setForeground(null);
            }
        }
        updateCounters();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
            new BattleshipGUI().setVisible(true);
        });
    }
}
