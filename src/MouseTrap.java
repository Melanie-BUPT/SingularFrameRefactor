import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyAdapter;

public class MouseTrap {

    static JFrame mainFrame;
    static JPanel mainPanel;
    static CardLayout cardLayout;
    static GamePanel gamePanel;
    
    private static KeyAdapter listener;
    static Cell mousePos;
    static String currentDirection = "left";
    static boolean isPlayable = false;
    static boolean hasWon = false;
    static boolean showSolution = false;

    private static final String MENU_PANEL = "Menu";
    private static final String GAME_PANEL = "Game";

    private static void showMazeSelectionMenu() {
        cardLayout.show(mainPanel, MENU_PANEL);
        mainFrame.pack();
        mainFrame.setLocationRelativeTo(null);
    }

    public static void startGameWithExistingMaze() throws InterruptedException {
        // Create new game panel with the already selected maze and begin game
        gamePanel = new GamePanel(MazeGenerator.rows, MazeGenerator.cols);
        
        // Remove old game panel if exists (optional, but good for cleanup)
        // Since we use a unique string key, adding again will effectively replace it in CardLayout usage
        // but let's be explicit if needed. For now, just adding.
        mainPanel.add(gamePanel, GAME_PANEL);
        
        setupGameplay();
        cardLayout.show(mainPanel, GAME_PANEL);
        mainFrame.pack();
        mainFrame.setLocationRelativeTo(null);
        gamePanel.requestFocusInWindow();
    }

    private static void setupGameplay() {
        // Begin gameplay mode
        isPlayable = true;
        showSolution = false;
        hasWon = false;
        mousePos = MazeGenerator.cells[0][0];
        currentDirection = "right";
        
        gamePanel.toggleWinOverlay(false);
        setupKeyListener();
        gamePanel.setFocusable(true);
        gamePanel.requestFocusInWindow();
    }

    private static void setupKeyListener() {
        // Arrow keys for player movement
        listener = new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (!isPlayable || hasWon) return;

                int key = e.getKeyCode();
                int newX = mousePos.x;
                int newY = mousePos.y;
                
                // Check for valid move and get new coordinates
                if (key == KeyEvent.VK_UP && !mousePos.up && mousePos.y > 0) newY--;
                else if (key == KeyEvent.VK_DOWN && !mousePos.down && mousePos.y < MazeGenerator.rows - 1) newY++;
                else if (key == KeyEvent.VK_LEFT) {
                    currentDirection = "left";
                    if (!mousePos.left && mousePos.x > 0) newX--;
                }
                else if (key == KeyEvent.VK_RIGHT) {
                    currentDirection = "right";
                    if (!mousePos.right && mousePos.x < MazeGenerator.cols - 1) newX++;
                }

                // Update position if valid move and check win condition
                if (newX != mousePos.x || newY != mousePos.y) {
                    mousePos = MazeGenerator.cells[newX][newY];
                    if (mousePos.x == MazeGenerator.cols - 1 && mousePos.y == MazeGenerator.rows - 1) {
                        hasWon = true;
                        gamePanel.toggleWinOverlay(true);
                    }
                }
                gamePanel.graphics.repaint();
            }
        };
        gamePanel.addKeyListener(listener);
    }

    public static void setShowSolution(boolean newValue) {
        showSolution = newValue;
        if (gamePanel != null) {
            gamePanel.requestFocusInWindow();
            gamePanel.graphics.repaint();
        }
    }

    public static void restartGame() {
        // Reset player position with same maze
        hasWon = false;
        gamePanel.removeKeyListener(listener);
        setupGameplay();
        gamePanel.resetButtons();
        gamePanel.graphics.repaint();
    }

    public static void resetGame() throws InterruptedException {
        // Show maze selection menu for new maze
        showMazeSelectionMenu();
    }

    public static void main(String args[]) {
        SwingUtilities.invokeLater(() -> {
            mainFrame = new JFrame("Mouse Trap");
            mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            
            cardLayout = new CardLayout();
            mainPanel = new JPanel(cardLayout);
            
            mainPanel.add(new MazeSelectionPanel(), MENU_PANEL);
            
            mainFrame.add(mainPanel);
            mainFrame.pack();
            mainFrame.setLocationRelativeTo(null);
            mainFrame.setVisible(true);
            
            showMazeSelectionMenu();
        });
    }
}
