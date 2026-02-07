import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

public class SnakeAndLadderGUI extends JFrame {

    private static final int BOARD_SIZE = 100;
    private static final int MIN_PLAYERS = 2;
    private static final int MAX_PLAYERS = 4;

    private static final Map<Integer, Integer> snakes = new HashMap<>();
    private static final Map<Integer, Integer> ladders = new HashMap<>();
    private static final Random rand = new Random();

    static {
        snakes.put(16, 6);
        snakes.put(48, 26);
        snakes.put(49, 11);
        snakes.put(56, 53);
        snakes.put(62, 19);
        snakes.put(64, 60);
        snakes.put(87, 24);
        snakes.put(93, 73);
        snakes.put(95, 75);
        snakes.put(98, 78);

        ladders.put(1, 38);
        ladders.put(4, 14);
        ladders.put(9, 31);
        ladders.put(21, 42);
        ladders.put(28, 84);
        ladders.put(36, 44);
        ladders.put(51, 67);
        ladders.put(71, 91);
        ladders.put(80, 100);
    }

    private int numPlayers;
    private String[] playerNames;
    private int[] positions;
    private boolean[] finished;
    private int[] rankOrder;

    private int currentPlayer = 0;
    private int finishedCount = 0;

    private JTextArea gameLog;
    private JButton rollButton;

    public SnakeAndLadderGUI() {
        setTitle("Snake and Ladder - Markov Chain Game");
        setSize(600, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        setupGame();
        setupUI();
    }

    private void setupGame() {
        while (true) {
            String input = JOptionPane.showInputDialog(
                    this, "Enter number of players (2–4):");

            try {
                numPlayers = Integer.parseInt(input);
                if (numPlayers >= MIN_PLAYERS && numPlayers <= MAX_PLAYERS)
                    break;
            } catch (Exception ignored) {}
            JOptionPane.showMessageDialog(this,
                    "Invalid input! Enter 2–4 players.");
        }

        playerNames = new String[numPlayers];
        for (int i = 0; i < numPlayers; i++) {
            playerNames[i] = JOptionPane.showInputDialog(
                    this, "Enter name for Player " + (i + 1));
        }

        positions = new int[numPlayers];
        finished = new boolean[numPlayers];
        rankOrder = new int[numPlayers];
        Arrays.fill(rankOrder, -1);
    }

    private void setupUI() {
        gameLog = new JTextArea();
        gameLog.setEditable(false);
        gameLog.setFont(new Font("Monospaced", Font.PLAIN, 13));

        rollButton = new JButton("Roll Dice");
        rollButton.addActionListener(e -> playTurn());

        add(new JScrollPane(gameLog), BorderLayout.CENTER);
        add(rollButton, BorderLayout.SOUTH);

        gameLog.append("🎲 Game Started!\n");
        gameLog.append("First turn: " + playerNames[currentPlayer] + "\n\n");
    }

    private void playTurn() {
        if (finishedCount >= numPlayers - 1) {
            showFinalRanks();
            rollButton.setEnabled(false);
            return;
        }

        if (finished[currentPlayer]) {
            currentPlayer = (currentPlayer + 1) % numPlayers;
            return;
        }

        int dice = rand.nextInt(6) + 1;
        gameLog.append(playerNames[currentPlayer] + " rolled " + dice + "\n");

        int newPos = positions[currentPlayer] + dice;

        if (newPos <= BOARD_SIZE) {
            positions[currentPlayer] = newPos;
            gameLog.append("Moved to " + newPos + "\n");

            if (snakes.containsKey(newPos)) {
                positions[currentPlayer] = snakes.get(newPos);
                gameLog.append("🐍 Snake! Down to " + positions[currentPlayer] + "\n");
            } else if (ladders.containsKey(newPos)) {
                positions[currentPlayer] = ladders.get(newPos);
                gameLog.append("🪜 Ladder! Up to " + positions[currentPlayer] + "\n");
            }

            if (positions[currentPlayer] == BOARD_SIZE) {
                finished[currentPlayer] = true;
                rankOrder[finishedCount++] = currentPlayer;
                gameLog.append("🎉 " + playerNames[currentPlayer] + " FINISHED!\n");
            }
        } else {
            gameLog.append("Roll exceeds 100. Stay at " + positions[currentPlayer] + "\n");
        }

        gameLog.append("\n");
        currentPlayer = (currentPlayer + 1) % numPlayers;
    }

    private void showFinalRanks() {
        StringBuilder result = new StringBuilder("🏆 FINAL RANKINGS\n\n");

        for (int i = 0; i < numPlayers - 1; i++) {
            result.append("Rank ").append(i + 1)
                  .append(": ").append(playerNames[rankOrder[i]]).append("\n");
        }

        for (int i = 0; i < numPlayers; i++) {
            if (!finished[i]) {
                result.append("Loose: ").append(playerNames[i]).append("\n");
            }
        }

        JOptionPane.showMessageDialog(this, result.toString());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SnakeAndLadderGUI().setVisible(true));
    }
}
