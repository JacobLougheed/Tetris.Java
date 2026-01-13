import java.awt.*;
import java.awt.event.*;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import javax.swing.*;

public class Tetris extends JFrame {
    private JPanel currentPanel;
    private CardLayout cardLayout;
    private JPanel mainContainer;
    private Set<Integer> completedLevels;

    public Tetris() {
        completedLevels = new HashSet<>();
        setTitle("Tetris");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        
        cardLayout = new CardLayout();
        mainContainer = new JPanel(cardLayout);
        
        // Add menu, level select, and game panels
        mainContainer.add(new MenuPanel(this), "menu");
        mainContainer.add(new LevelSelectPanel(this, completedLevels), "levelSelect");
        
        add(mainContainer);
        pack();
        setLocationRelativeTo(null);
        setResizable(false);
        setVisible(true);
        
        showMenu();
    }

    public void showMenu() {
        cardLayout.show(mainContainer, "menu");
        setSize(400, 600);
        setLocationRelativeTo(null);
    }

    public void showLevelSelect() {
        // Remove and recreate level select panel to show updated completions
        Component[] components = mainContainer.getComponents();
        for (Component comp : components) {
            if (comp instanceof LevelSelectPanel) {
                mainContainer.remove(comp);
            }
        }
        mainContainer.add(new LevelSelectPanel(this, completedLevels), "levelSelect");
        
        cardLayout.show(mainContainer, "levelSelect");
        setSize(600, 700);
        setLocationRelativeTo(null);
    }
    
    public void completeLevel(int level) {
        completedLevels.add(level);
    }
    
    public boolean isLevelCompleted(int level) {
        return completedLevels.contains(level);
    }

    public void startGame(int level) {
        // Remove old game panel if exists
        Component[] components = mainContainer.getComponents();
        for (Component comp : components) {
            if (comp instanceof JPanel && !(comp instanceof MenuPanel) && !(comp instanceof LevelSelectPanel)) {
                mainContainer.remove(comp);
            }
        }
        
        // Create wrapper panel to center the game
        JPanel wrapperPanel = new JPanel(new GridBagLayout());
        wrapperPanel.setBackground(new Color(20, 20, 40));
        
        // Add new game panel centered
        TetrisPanel gamePanel = new TetrisPanel(this, level);
        wrapperPanel.add(gamePanel);
        
        mainContainer.add(wrapperPanel, "game");
        cardLayout.show(mainContainer, "game");
        pack();
        setLocationRelativeTo(null);
        gamePanel.requestFocus();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Tetris());
    }
}

class MenuPanel extends JPanel {
    public MenuPanel(Tetris game) {
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(400, 600));
        setBackground(new Color(20, 20, 40));
        
        // Title
        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setBorder(BorderFactory.createEmptyBorder(100, 0, 50, 0));
        
        JLabel titleLabel = new JLabel("TETRIS");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 60));
        titleLabel.setForeground(Color.CYAN);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        titlePanel.add(titleLabel);
        
        // Buttons panel
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.Y_AXIS));
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(0, 80, 0, 80));
        
        JButton levelsButton = createMenuButton("LEVELS");
        JButton exitButton = createMenuButton("EXIT");
        
        levelsButton.addActionListener(e -> game.showLevelSelect());
        exitButton.addActionListener(e -> System.exit(0));
        
        buttonPanel.add(levelsButton);
        buttonPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        buttonPanel.add(exitButton);
        
        add(titlePanel, BorderLayout.NORTH);
        add(buttonPanel, BorderLayout.CENTER);
    }
    
    private JButton createMenuButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 24));
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(70, 70, 120));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setMaximumSize(new Dimension(240, 50));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                button.setBackground(new Color(100, 100, 160));
            }
            public void mouseExited(MouseEvent e) {
                button.setBackground(new Color(70, 70, 120));
            }
        });
        
        return button;
    }
}

class LevelSelectPanel extends JPanel {
    private Set<Integer> completedLevels;
    
    public LevelSelectPanel(Tetris game, Set<Integer> completedLevels) {
        this.completedLevels = completedLevels;
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(600, 700));
        setBackground(new Color(20, 20, 40));
        
        // Title
        JLabel titleLabel = new JLabel("SELECT LEVEL", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 36));
        titleLabel.setForeground(Color.CYAN);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        
        // Level grid
        JPanel gridPanel = new JPanel(new GridLayout(10, 10, 0, 0));
        gridPanel.setBackground(new Color(20, 20, 40));
        gridPanel.setBorder(null);
        
        for (int i = 1; i <= 100; i++) {
            JButton levelButton = createLevelButton(i, game, completedLevels.contains(i));
            gridPanel.add(levelButton);
        }
        
        JScrollPane scrollPane = new JScrollPane(gridPanel);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setBorder(null);
        scrollPane.setBackground(new Color(20, 20, 40));
        
        // Back button
        JPanel bottomPanel = new JPanel();
        bottomPanel.setOpaque(false);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 20, 0));
        JButton backButton = new JButton("BACK TO MENU");
        backButton.setFont(new Font("Arial", Font.BOLD, 18));
        backButton.setForeground(Color.WHITE);
        backButton.setBackground(new Color(70, 70, 120));
        backButton.setFocusPainted(false);
        backButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backButton.addActionListener(e -> game.showMenu());
        bottomPanel.add(backButton);
        
        add(titleLabel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }
    
    private JButton createLevelButton(int level, Tetris game, boolean completed) {
        // Add checkmark if completed
        String buttonText = completed ? level + " ✓" : String.valueOf(level);
        JButton button = new JButton(buttonText);
        button.setFont(new Font("Arial", Font.BOLD, 10));
        button.setPreferredSize(new Dimension(52, 52));
        button.setMinimumSize(new Dimension(52, 52));
        button.setMaximumSize(new Dimension(52, 52));
        button.setMargin(new Insets(0, 0, 0, 0));
        
        // Color based on difficulty
        Color buttonColor;
        if (completed) {
            buttonColor = new Color(30, 100, 200); // Completed - Blue
        } else if (level <= 20) {
            buttonColor = new Color(50, 150, 50); // Easy - Green
        } else if (level <= 50) {
            buttonColor = new Color(150, 150, 50); // Medium - Yellow
        } else if (level <= 80) {
            buttonColor = new Color(200, 100, 50); // Hard - Orange
        } else {
            buttonColor = new Color(200, 50, 50); // Extreme - Red
        }
        
        button.setBackground(buttonColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(true);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        button.addActionListener(e -> game.startGame(level));
        
        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                button.setBackground(buttonColor.brighter());
            }
            public void mouseExited(MouseEvent e) {
                button.setBackground(buttonColor);
            }
        });
        
        return button;
    }
}

class TetrisPanel extends JPanel {
    private static final int BLOCK_SIZE = 30;
    private static final int BOARD_WIDTH = 10;
    private static final int BOARD_HEIGHT = 20;
    private static final int PANEL_WIDTH = BLOCK_SIZE * BOARD_WIDTH;
    private static final int PANEL_HEIGHT = BLOCK_SIZE * BOARD_HEIGHT;
    
    private Timer timer;
    private int[][] board;
    private Piece currentPiece;
    private Piece nextPiece;
    private int currentX, currentY;
    private int score;
    private boolean gameOver;
    private boolean levelComplete;
    private Random random;
    private Tetris game;
    private int level;
    private int animationFrame;
    private Timer animationTimer;

    public TetrisPanel(Tetris game, int level) {
        this.game = game;
        this.level = level;
        
        // Add extra width for next piece preview (100 pixels)
        int totalWidth = PANEL_WIDTH + 100;
        setPreferredSize(new Dimension(totalWidth, PANEL_HEIGHT));
        setMinimumSize(new Dimension(totalWidth, PANEL_HEIGHT));
        setMaximumSize(new Dimension(totalWidth, PANEL_HEIGHT));
        setBackground(Color.BLACK);
        setFocusable(true);
        setBorder(null);
        
        board = new int[BOARD_HEIGHT][BOARD_WIDTH];
        random = new Random();
        score = 0;
        gameOver = false;
        levelComplete = false;
        animationFrame = 0;
        
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (gameOver || levelComplete) {
                    if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                        if (timer != null) timer.stop();
                        if (animationTimer != null) animationTimer.stop();
                        game.showMenu();
                    } else if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                        if (timer != null) timer.stop();
                        if (animationTimer != null) animationTimer.stop();
                        if (levelComplete) {
                            game.startGame(level + 1);
                        } else {
                            game.startGame(level);
                        }
                    }
                    return;
                }
                
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_LEFT:
                        movePiece(-1, 0);
                        break;
                    case KeyEvent.VK_RIGHT:
                        movePiece(1, 0);
                        break;
                    case KeyEvent.VK_DOWN:
                        movePiece(0, 1);
                        break;
                    case KeyEvent.VK_UP:
                        rotatePiece();
                        break;
                    case KeyEvent.VK_SPACE:
                        dropPiece();
                        break;
                    case KeyEvent.VK_ESCAPE:
                        timer.stop();
                        game.showMenu();
                        break;
                }
                repaint();
            }
        });
        
        // Initialize first piece and next piece
        nextPiece = new Piece(random.nextInt(7));
        newPiece();
        
        // Calculate speed based on level (gets faster with higher levels)
        // Level 1: 500ms, Level 100: 50ms
        int speed = Math.max(50, 550 - (level * 5));
        
        timer = new Timer(speed, e -> {
            if (!gameOver && !levelComplete) {
                if (!movePiece(0, 1)) {
                    placePiece();
                    clearLines();
                    checkLevelCompletion(); // Check after clearing lines
                    if (!levelComplete) {
                        newPiece();
                        if (checkCollision(currentX, currentY)) {
                            gameOver = true;
                        }
                    }
                }
                repaint();
            }
        });
        timer.start();
    }
    
    private void checkLevelCompletion() {
        // Level completion based on score threshold
        // Level 1-20: 500 points, Level 21-50: 800 points, 
        // Level 51-80: 1200 points, Level 81-100: 1500 points
        int requiredScore = 500;
        if (level > 80) {
            requiredScore = 1500;
        } else if (level > 50) {
            requiredScore = 1200;
        } else if (level > 20) {
            requiredScore = 800;
        }
        
        if (score >= requiredScore) {
            game.completeLevel(level);
            levelComplete = true;
            gameOver = false;
            timer.stop();
            startWinAnimation();
        }
    }
    
    private void startWinAnimation() {
        animationFrame = 0;
        animationTimer = new Timer(50, e -> {
            animationFrame++;
            // Keep animation running continuously
            repaint();
        });
        animationTimer.start();
    }

    private void newPiece() {
        currentPiece = nextPiece;
        nextPiece = new Piece(random.nextInt(7));
        currentX = BOARD_WIDTH / 2 - 2;
        currentY = 0;
    }

    private boolean movePiece(int dx, int dy) {
        int newX = currentX + dx;
        int newY = currentY + dy;
        
        if (!checkCollision(newX, newY)) {
            currentX = newX;
            currentY = newY;
            return true;
        }
        return false;
    }

    private void rotatePiece() {
        currentPiece.rotate();
        if (checkCollision(currentX, currentY)) {
            currentPiece.rotateBack();
        }
    }

    private void dropPiece() {
        while (movePiece(0, 1)) {
            // Keep moving down
        }
    }

    private boolean checkCollision(int x, int y) {
        int[][] shape = currentPiece.getShape();
        for (int row = 0; row < shape.length; row++) {
            for (int col = 0; col < shape[row].length; col++) {
                if (shape[row][col] != 0) {
                    int boardX = x + col;
                    int boardY = y + row;
                    
                    if (boardX < 0 || boardX >= BOARD_WIDTH || 
                        boardY >= BOARD_HEIGHT) {
                        return true;
                    }
                    
                    if (boardY >= 0 && board[boardY][boardX] != 0) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private void placePiece() {
        int[][] shape = currentPiece.getShape();
        for (int row = 0; row < shape.length; row++) {
            for (int col = 0; col < shape[row].length; col++) {
                if (shape[row][col] != 0) {
                    int boardY = currentY + row;
                    int boardX = currentX + col;
                    if (boardY >= 0 && boardY < BOARD_HEIGHT && 
                        boardX >= 0 && boardX < BOARD_WIDTH) {
                        board[boardY][boardX] = currentPiece.getType() + 1;
                    }
                }
            }
        }
    }

    private void clearLines() {
        int linesCleared = 0;
        for (int row = BOARD_HEIGHT - 1; row >= 0; row--) {
            boolean fullLine = true;
            for (int col = 0; col < BOARD_WIDTH; col++) {
                if (board[row][col] == 0) {
                    fullLine = false;
                    break;
                }
            }
            
            if (fullLine) {
                linesCleared++;
                for (int r = row; r > 0; r--) {
                    board[r] = board[r - 1].clone();
                }
                board[0] = new int[BOARD_WIDTH];
                row++;
            }
        }
        
        if (linesCleared > 0) {
            score += linesCleared * 100;
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        
        // Draw board
        for (int row = 0; row < BOARD_HEIGHT; row++) {
            for (int col = 0; col < BOARD_WIDTH; col++) {
                if (board[row][col] != 0) {
                    drawBlock(g, col, row, board[row][col] - 1);
                }
            }
        }
        
        // Draw current piece
        if (currentPiece != null) {
            int[][] shape = currentPiece.getShape();
            for (int row = 0; row < shape.length; row++) {
                for (int col = 0; col < shape[row].length; col++) {
                    if (shape[row][col] != 0) {
                        drawBlock(g, currentX + col, currentY + row, currentPiece.getType());
                    }
                }
            }
        }
        
        // Draw grid
        g.setColor(Color.DARK_GRAY);
        for (int i = 0; i <= BOARD_HEIGHT; i++) {
            g.drawLine(0, i * BLOCK_SIZE, PANEL_WIDTH, i * BLOCK_SIZE);
        }
        for (int i = 0; i <= BOARD_WIDTH; i++) {
            g.drawLine(i * BLOCK_SIZE, 0, i * BLOCK_SIZE, PANEL_HEIGHT);
        }
        
        // Draw next piece preview
        if (nextPiece != null && !gameOver && !levelComplete) {
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 14));
            g.drawString("NEXT:", PANEL_WIDTH + 10, 30);
            
            int[][] nextShape = nextPiece.getShape();
            int previewX = PANEL_WIDTH + 10;
            int previewY = 50;
            int previewBlockSize = 20;
            
            // Draw preview background
            g.setColor(new Color(40, 40, 60));
            g.fillRect(previewX, previewY, previewBlockSize * 4, previewBlockSize * 4);
            
            // Center the piece in the preview area
            int offsetX = (4 - nextShape[0].length) * previewBlockSize / 2;
            int offsetY = (4 - nextShape.length) * previewBlockSize / 2;
            
            // Draw the next piece
            for (int row = 0; row < nextShape.length; row++) {
                for (int col = 0; col < nextShape[row].length; col++) {
                    if (nextShape[row][col] != 0) {
                        drawPreviewBlock(g, previewX + offsetX + col * previewBlockSize, 
                                       previewY + offsetY + row * previewBlockSize, 
                                       nextPiece.getType(), previewBlockSize);
                    }
                }
            }
        }
        
        // Draw score
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 16));
        g.drawString("Level: " + level, 10, 20);
        g.drawString("Score: " + score, 10, 40);
        
        // Draw controls in top right
        g.setFont(new Font("Arial", Font.PLAIN, 11));
        g.setColor(new Color(200, 200, 200));
        int rightX = PANEL_WIDTH - 85;
        g.drawString("← → Move", rightX, 15);
        g.drawString("↑ Rotate", rightX, 30);
        g.drawString("↓ Fast", rightX, 45);
        g.drawString("SPACE Drop", rightX - 10, 60);
        g.drawString("ESC Menu", rightX, 75);
        
        // Draw win screen
        if (levelComplete) {
            // Animated background
            int alpha = Math.min(200, animationFrame * 10);
            g.setColor(new Color(0, 100, 0, alpha));
            g.fillRect(0, 0, PANEL_WIDTH, PANEL_HEIGHT);
            
            // Confetti animation
            Random rand = new Random(42);
            for (int i = 0; i < 50; i++) {
                int x = rand.nextInt(PANEL_WIDTH);
                int y = (rand.nextInt(PANEL_HEIGHT) + animationFrame * 5) % (PANEL_HEIGHT + 100);
                Color confettiColor = new Color(rand.nextInt(256), rand.nextInt(256), rand.nextInt(256));
                g.setColor(confettiColor);
                g.fillRect(x, y, 5, 10);
            }
            
            // Victory text with pulse effect
            int scale = animationFrame < 20 ? animationFrame : 20;
            int baseFontSize = 24;  // Reduced base size
            int fontSize = baseFontSize + (scale / 2);  // Less aggressive scaling
            g.setColor(Color.YELLOW);
            g.setFont(new Font("Arial", Font.BOLD, fontSize));
            String msg = "LEVEL COMPLETE!";
            FontMetrics fm = g.getFontMetrics();
            
            // Ensure text fits within panel width with padding
            int maxWidth = PANEL_WIDTH - 40;  // 20px padding on each side
            while (fm.stringWidth(msg) > maxWidth && fontSize > 14) {
                fontSize--;
                g.setFont(new Font("Arial", Font.BOLD, fontSize));
                fm = g.getFontMetrics();
            }
            
            int x = (PANEL_WIDTH - fm.stringWidth(msg)) / 2;
            int y = PANEL_HEIGHT / 2 - 50;
            g.drawString(msg, x, y);
            
            // Score display
            g.setFont(new Font("Arial", Font.BOLD, 20));
            g.setColor(Color.WHITE);
            String scoreMsg = "Score: " + score;
            fm = g.getFontMetrics();
            x = (PANEL_WIDTH - fm.stringWidth(scoreMsg)) / 2;
            g.drawString(scoreMsg, x, PANEL_HEIGHT / 2);
            
            // Next Level button
            g.setFont(new Font("Arial", Font.BOLD, 18));
            g.setColor(Color.GREEN);
            String nextMsg = "Press ENTER for Next Level";
            fm = g.getFontMetrics();
            x = (PANEL_WIDTH - fm.stringWidth(nextMsg)) / 2;
            g.drawString(nextMsg, x, PANEL_HEIGHT / 2 + 45);
            
            // Menu button
            g.setFont(new Font("Arial", Font.PLAIN, 16));
            g.setColor(Color.WHITE);
            String menuMsg = "Press ESC for Menu";
            fm = g.getFontMetrics();
            x = (PANEL_WIDTH - fm.stringWidth(menuMsg)) / 2;
            g.drawString(menuMsg, x, PANEL_HEIGHT / 2 + 75);
        }
        
        // Draw game over
        else if (gameOver) {
            g.setColor(new Color(0, 0, 0, 180));
            g.fillRect(0, 0, PANEL_WIDTH, PANEL_HEIGHT);
            
            g.setColor(Color.RED);
            g.setFont(new Font("Arial", Font.BOLD, 40));
            String msg = "GAME OVER";
            FontMetrics fm = g.getFontMetrics();
            int x = (PANEL_WIDTH - fm.stringWidth(msg)) / 2;
            int y = PANEL_HEIGHT / 2 - 20;
            g.drawString(msg, x, y);
            
            g.setFont(new Font("Arial", Font.PLAIN, 16));
            g.setColor(Color.WHITE);
            String scoreMsg = "Final Score: " + score;
            fm = g.getFontMetrics();
            x = (PANEL_WIDTH - fm.stringWidth(scoreMsg)) / 2;
            g.drawString(scoreMsg, x, PANEL_HEIGHT / 2 + 10);
            
            // Play Again button
            g.setFont(new Font("Arial", Font.BOLD, 18));
            g.setColor(Color.GREEN);
            String playAgainMsg = "Press ENTER to Play Again";
            fm = g.getFontMetrics();
            x = (PANEL_WIDTH - fm.stringWidth(playAgainMsg)) / 2;
            g.drawString(playAgainMsg, x, PANEL_HEIGHT / 2 + 45);
            
            // Menu button
            g.setFont(new Font("Arial", Font.PLAIN, 16));
            g.setColor(Color.WHITE);
            String escMsg = "Press ESC for Menu";
            fm = g.getFontMetrics();
            x = (PANEL_WIDTH - fm.stringWidth(escMsg)) / 2;
            g.drawString(escMsg, x, PANEL_HEIGHT / 2 + 75);
        }
    }

    private void drawBlock(Graphics g, int x, int y, int type) {
        Color[] colors = {
            Color.CYAN,    // I
            Color.BLUE,    // J
            Color.ORANGE,  // L
            Color.YELLOW,  // O
            Color.GREEN,   // S
            Color.MAGENTA, // T
            Color.RED      // Z
        };
        
        Color color = colors[type % colors.length];
        g.setColor(color);
        g.fillRect(x * BLOCK_SIZE + 1, y * BLOCK_SIZE + 1, 
                   BLOCK_SIZE - 2, BLOCK_SIZE - 2);
        
        g.setColor(color.brighter());
        g.drawLine(x * BLOCK_SIZE + 1, y * BLOCK_SIZE + 1,
                   (x + 1) * BLOCK_SIZE - 2, y * BLOCK_SIZE + 1);
        g.drawLine(x * BLOCK_SIZE + 1, y * BLOCK_SIZE + 1,
                   x * BLOCK_SIZE + 1, (y + 1) * BLOCK_SIZE - 2);
        
        g.setColor(color.darker());
        g.drawLine((x + 1) * BLOCK_SIZE - 2, y * BLOCK_SIZE + 1,
                   (x + 1) * BLOCK_SIZE - 2, (y + 1) * BLOCK_SIZE - 2);
        g.drawLine(x * BLOCK_SIZE + 1, (y + 1) * BLOCK_SIZE - 2,
                   (x + 1) * BLOCK_SIZE - 2, (y + 1) * BLOCK_SIZE - 2);
    }
    
    private void drawPreviewBlock(Graphics g, int x, int y, int type, int size) {
        Color[] colors = {
            Color.CYAN,    // I
            Color.BLUE,    // J
            Color.ORANGE,  // L
            Color.YELLOW,  // O
            Color.GREEN,   // S
            Color.MAGENTA, // T
            Color.RED      // Z
        };
        
        Color color = colors[type % colors.length];
        g.setColor(color);
        g.fillRect(x + 1, y + 1, size - 2, size - 2);
        
        g.setColor(color.brighter());
        g.drawLine(x + 1, y + 1, x + size - 2, y + 1);
        g.drawLine(x + 1, y + 1, x + 1, y + size - 2);
        
        g.setColor(color.darker());
        g.drawLine(x + size - 2, y + 1, x + size - 2, y + size - 2);
        g.drawLine(x + 1, y + size - 2, x + size - 2, y + size - 2);
    }
}

class Piece {
    private int[][][] shapes = {
        // I piece
        {{1, 1, 1, 1}},
        // J piece
        {{1, 0, 0}, {1, 1, 1}},
        // L piece
        {{0, 0, 1}, {1, 1, 1}},
        // O piece
        {{1, 1}, {1, 1}},
        // S piece
        {{0, 1, 1}, {1, 1, 0}},
        // T piece
        {{0, 1, 0}, {1, 1, 1}},
        // Z piece
        {{1, 1, 0}, {0, 1, 1}}
    };
    
    private int type;
    private int rotation;

    public Piece(int type) {
        this.type = type;
        this.rotation = 0;
    }

    public int[][] getShape() {
        int[][] shape = shapes[type];
        int[][] rotated = shape;
        
        for (int i = 0; i < rotation; i++) {
            rotated = rotateMatrix(rotated);
        }
        
        return rotated;
    }

    public void rotate() {
        rotation = (rotation + 1) % 4;
    }

    public void rotateBack() {
        rotation = (rotation + 3) % 4;
    }

    public int getType() {
        return type;
    }

    private int[][] rotateMatrix(int[][] matrix) {
        int rows = matrix.length;
        int cols = matrix[0].length;
        int[][] rotated = new int[cols][rows];
        
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                rotated[c][rows - 1 - r] = matrix[r][c];
            }
        }
        
        return rotated;
    }
}
