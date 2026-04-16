import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

public class PacmanApp extends JFrame {
    public PacmanApp() {
        setTitle("Pac-Man App");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        add(new GamePanel());
        pack();
        setLocationRelativeTo(null);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            PacmanApp app = new PacmanApp();
            app.setVisible(true);
        });
    }

    private static class GamePanel extends JPanel implements ActionListener {
        private static final int TILE_SIZE = 28;
        private static final int HUD_HEIGHT = 70;
        private static final int TIMER_DELAY = 260;

        private static final String[] MAZE_TEMPLATE = {
            "###############",
            "#.............#",
            "#.###.###.###.#",
            "#o#...#.#...#o#",
            "#.#.#.#.#.#.#.#",
            "#...#.....#...#",
            "###.#.###.#.###",
            "#.....#.#.....#",
            "#.###.#.#.###.#",
            "#.#...#.#...#.#",
            "#.#.###.###.#.#",
            "#...#.....#...#",
            "#.###.#.#.###.#",
            "#.............#",
            "###############"
        };

        private static final Color WALL_COLOR = new Color(49, 111, 255);
        private static final Color FLOOR_COLOR = new Color(10, 12, 34);
        private static final Color PELLET_COLOR = new Color(255, 244, 184);
        private static final Color POWER_COLOR = new Color(255, 135, 220);
        private static final Color HUD_COLOR = new Color(255, 211, 61);
        private static final Color OVERLAY_COLOR = new Color(0, 0, 0, 170);
        private static final int[][] GHOST_STARTS = {
            {7, 7},
            {7, 9},
            {13, 1}
        };
        private static final Color[] GHOST_COLORS = {
            new Color(255, 91, 91),
            new Color(87, 220, 255),
            new Color(255, 136, 214)
        };

        private final Timer timer = new Timer(TIMER_DELAY, this);
        private final Random random = new Random();

        private char[][] maze;
        private int rows;
        private int cols;
        private int pacmanX;
        private int pacmanY;
        private Direction pacmanDirection;
        private Direction requestedDirection;
        private List<Ghost> ghosts;
        private int pelletsRemaining;
        private int score;
        private int lives;
        private boolean gameOver;
        private boolean win;
        private int frightenedTicks;
        private int animationTick;

        GamePanel() {
            loadMaze();
            setPreferredSize(new Dimension(cols * TILE_SIZE, rows * TILE_SIZE + HUD_HEIGHT));
            setBackground(Color.BLACK);
            setFocusable(true);
            setupKeyBindings();

            timer.start();
        }

        private void setupKeyBindings() {
            InputMap inputMap = getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
            ActionMap actionMap = getActionMap();

            bindKey(inputMap, actionMap, "UP", "moveUp", Direction.UP);
            bindKey(inputMap, actionMap, "DOWN", "moveDown", Direction.DOWN);
            bindKey(inputMap, actionMap, "LEFT", "moveLeft", Direction.LEFT);
            bindKey(inputMap, actionMap, "RIGHT", "moveRight", Direction.RIGHT);

            bindKey(inputMap, actionMap, "W", "moveUpW", Direction.UP);
            bindKey(inputMap, actionMap, "S", "moveDownS", Direction.DOWN);
            bindKey(inputMap, actionMap, "A", "moveLeftA", Direction.LEFT);
            bindKey(inputMap, actionMap, "D", "moveRightD", Direction.RIGHT);

            inputMap.put(KeyStroke.getKeyStroke('R'), "restart");
            actionMap.put("restart", new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent event) {
                    loadMaze();
                    repaint();
                }
            });
        }

        private void bindKey(InputMap inputMap, ActionMap actionMap, String key, String actionName, Direction direction) {
            inputMap.put(KeyStroke.getKeyStroke(key), actionName);
            actionMap.put(actionName, new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent event) {
                    if (!gameOver && !win) {
                        requestedDirection = direction;
                    }
                }
            });
        }

        @Override
        public void actionPerformed(ActionEvent event) {
            if (gameOver || win) {
                repaint();
                return;
            }

            animationTick++;
            movePacman();
            moveGhosts();
            checkCollisions();

            if (frightenedTicks > 0) {
                frightenedTicks--;
            }

            if (pelletsRemaining == 0) {
                win = true;
            }

            repaint();
        }

        private void loadMaze() {
            rows = MAZE_TEMPLATE.length;
            cols = MAZE_TEMPLATE[0].length();
            maze = new char[rows][cols];
            pelletsRemaining = 0;

            for (int y = 0; y < rows; y++) {
                for (int x = 0; x < cols; x++) {
                    char cell = MAZE_TEMPLATE[y].charAt(x);
                    maze[y][x] = cell;
                    if (cell == '.' || cell == 'o') {
                        pelletsRemaining++;
                    }
                }
            }

            score = 0;
            lives = 3;
            gameOver = false;
            win = false;
            frightenedTicks = 0;
            animationTick = 0;
            resetRoundPositions();
        }

        private void resetRoundPositions() {
            pacmanX = 1;
            pacmanY = 1;
            pacmanDirection = null;
            requestedDirection = null;
            ghosts = new ArrayList<>();

            for (int i = 0; i < GHOST_STARTS.length; i++) {
                ghosts.add(new Ghost(
                    GHOST_STARTS[i][0],
                    GHOST_STARTS[i][1],
                    Direction.LEFT,
                    GHOST_COLORS[i],
                    GHOST_STARTS[i][0],
                    GHOST_STARTS[i][1]
                ));
            }

            consumePellet(pacmanX, pacmanY);
        }

        private void movePacman() {
            if (requestedDirection != null && canMove(pacmanX, pacmanY, requestedDirection)) {
                pacmanDirection = requestedDirection;
            }

            if (pacmanDirection != null && canMove(pacmanX, pacmanY, pacmanDirection)) {
                pacmanX += pacmanDirection.dx;
                pacmanY += pacmanDirection.dy;
            }

            consumePellet(pacmanX, pacmanY);
        }

        private void consumePellet(int x, int y) {
            if (maze[y][x] == '.') {
                maze[y][x] = ' ';
                pelletsRemaining--;
                score += 10;
            } else if (maze[y][x] == 'o') {
                maze[y][x] = ' ';
                pelletsRemaining--;
                score += 50;
                frightenedTicks = 45;
            }
        }

        private void moveGhosts() {
            for (Ghost ghost : ghosts) {
                List<Direction> options = new ArrayList<>();
                for (Direction direction : Direction.values()) {
                    if (canMove(ghost.x, ghost.y, direction)) {
                        options.add(direction);
                    }
                }

                if (options.isEmpty()) {
                    continue;
                }

                options.remove(ghost.direction.opposite());
                if (options.isEmpty()) {
                    options = new ArrayList<>(Collections.singletonList(ghost.direction.opposite()));
                }

                Direction chosenDirection = chooseGhostDirection(ghost, options);
                ghost.direction = chosenDirection;
                ghost.x += chosenDirection.dx;
                ghost.y += chosenDirection.dy;
            }
        }

        private Direction chooseGhostDirection(Ghost ghost, List<Direction> options) {
            if (frightenedTicks > 0) {
                return options.get(random.nextInt(options.size()));
            }

            if (options.size() == 1) {
                return options.get(0);
            }

            if (random.nextDouble() < 0.25) {
                return options.get(random.nextInt(options.size()));
            }

            Direction bestDirection = options.get(0);
            int bestDistance = Integer.MAX_VALUE;

            for (Direction direction : options) {
                int nextX = ghost.x + direction.dx;
                int nextY = ghost.y + direction.dy;
                int distance = Math.abs(nextX - pacmanX) + Math.abs(nextY - pacmanY);
                if (distance < bestDistance) {
                    bestDistance = distance;
                    bestDirection = direction;
                }
            }

            return bestDirection;
        }

        private void checkCollisions() {
            for (Ghost ghost : ghosts) {
                if (ghost.x == pacmanX && ghost.y == pacmanY) {
                    if (frightenedTicks > 0) {
                        score += 200;
                        ghost.reset();
                    } else {
                        lives--;
                        if (lives <= 0) {
                            gameOver = true;
                        } else {
                            frightenedTicks = 0;
                            resetRoundPositions();
                        }
                        return;
                    }
                }
            }
        }

        private boolean canMove(int x, int y, Direction direction) {
            if (direction == null) {
                return false;
            }

            int nextX = x + direction.dx;
            int nextY = y + direction.dy;

            if (nextX < 0 || nextY < 0 || nextX >= cols || nextY >= rows) {
                return false;
            }

            return maze[nextY][nextX] != '#';
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics;
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            drawHud(g);
            drawMaze(g);
            drawPellets(g);
            drawPacman(g);
            drawGhosts(g);
            drawOverlay(g);
        }

        private void drawHud(Graphics2D g) {
            g.setColor(new Color(16, 18, 44));
            g.fillRect(0, 0, getWidth(), HUD_HEIGHT);

            g.setColor(HUD_COLOR);
            g.setFont(new Font("SansSerif", Font.BOLD, 24));
            g.drawString("PAC-MAN", 18, 30);

            g.setFont(new Font("SansSerif", Font.BOLD, 16));
            g.drawString("Score: " + score, 18, 56);
            g.drawString("Lives: " + lives, 150, 56);
            g.drawString("R = restart", 235, 56);
        }

        private void drawMaze(Graphics2D g) {
            int topOffset = HUD_HEIGHT;

            g.setColor(FLOOR_COLOR);
            g.fillRoundRect(8, topOffset + 8, cols * TILE_SIZE - 16, rows * TILE_SIZE - 16, 28, 28);

            for (int y = 0; y < rows; y++) {
                for (int x = 0; x < cols; x++) {
                    if (maze[y][x] == '#') {
                        int drawX = x * TILE_SIZE;
                        int drawY = topOffset + y * TILE_SIZE;
                        g.setColor(WALL_COLOR);
                        g.fillRoundRect(drawX + 3, drawY + 3, TILE_SIZE - 6, TILE_SIZE - 6, 10, 10);
                        g.setColor(new Color(137, 187, 255));
                        g.drawRoundRect(drawX + 4, drawY + 4, TILE_SIZE - 8, TILE_SIZE - 8, 10, 10);
                    }
                }
            }
        }

        private void drawPellets(Graphics2D g) {
            int topOffset = HUD_HEIGHT;

            for (int y = 0; y < rows; y++) {
                for (int x = 0; x < cols; x++) {
                    if (maze[y][x] == '.') {
                        int drawX = x * TILE_SIZE + TILE_SIZE / 2 - 3;
                        int drawY = topOffset + y * TILE_SIZE + TILE_SIZE / 2 - 3;
                        g.setColor(PELLET_COLOR);
                        g.fillOval(drawX, drawY, 6, 6);
                    } else if (maze[y][x] == 'o') {
                        int pulse = (animationTick % 8 < 4) ? 0 : 2;
                        int drawX = x * TILE_SIZE + TILE_SIZE / 2 - 6 - pulse / 2;
                        int drawY = topOffset + y * TILE_SIZE + TILE_SIZE / 2 - 6 - pulse / 2;
                        g.setColor(POWER_COLOR);
                        g.fillOval(drawX, drawY, 12 + pulse, 12 + pulse);
                    }
                }
            }
        }

        private void drawPacman(Graphics2D g) {
            int topOffset = HUD_HEIGHT;
            int drawX = pacmanX * TILE_SIZE + 2;
            int drawY = topOffset + pacmanY * TILE_SIZE + 2;
            int mouth = (animationTick % 4 == 0) ? 10 : 35;
            Direction facing = pacmanDirection != null ? pacmanDirection : Direction.RIGHT;

            g.setColor(new Color(255, 220, 58));
            g.fillArc(drawX, drawY, TILE_SIZE - 4, TILE_SIZE - 4, facing.arcStart + mouth / 2, 360 - mouth);
        }

        private void drawGhosts(Graphics2D g) {
            int topOffset = HUD_HEIGHT;

            for (Ghost ghost : ghosts) {
                int drawX = ghost.x * TILE_SIZE + 3;
                int drawY = topOffset + ghost.y * TILE_SIZE + 3;

                g.setColor(frightenedTicks > 0 ? new Color(78, 103, 255) : ghost.color);
                g.fillArc(drawX, drawY, TILE_SIZE - 6, TILE_SIZE - 8, 0, 180);
                g.fillRect(drawX, drawY + (TILE_SIZE - 8) / 2, TILE_SIZE - 6, (TILE_SIZE - 8) / 2);
                g.fillOval(drawX, drawY + TILE_SIZE - 12, 6, 6);
                g.fillOval(drawX + 6, drawY + TILE_SIZE - 12, 6, 6);
                g.fillOval(drawX + 12, drawY + TILE_SIZE - 12, 6, 6);
                g.fillOval(drawX + 18, drawY + TILE_SIZE - 12, 6, 6);

                g.setColor(Color.WHITE);
                g.fillOval(drawX + 5, drawY + 7, 7, 9);
                g.fillOval(drawX + 15, drawY + 7, 7, 9);

                g.setColor(frightenedTicks > 0 ? Color.WHITE : new Color(33, 76, 221));
                g.fillOval(drawX + 8, drawY + 10, 3, 4);
                g.fillOval(drawX + 18, drawY + 10, 3, 4);
            }
        }

        private void drawOverlay(Graphics2D g) {
            if (!gameOver && !win) {
                g.setColor(new Color(255, 255, 255, 180));
                g.setFont(new Font("SansSerif", Font.PLAIN, 15));
                g.drawString("Use arrow keys or WASD to move. R restarts.", 18, getHeight() - 28);
                g.drawString("Pac-Man waits for your input. Eat pellets. Avoid ghosts.", 18, getHeight() - 10);
                return;
            }

            g.setColor(OVERLAY_COLOR);
            g.fillRect(0, HUD_HEIGHT, getWidth(), getHeight() - HUD_HEIGHT);

            String title = gameOver ? "Game Over" : "You Win!";
            String subtitle = "Press R to play again";

            g.setColor(gameOver ? new Color(255, 110, 110) : new Color(120, 255, 160));
            g.setFont(new Font("SansSerif", Font.BOLD, 34));
            drawCenteredText(g, title, HUD_HEIGHT + 155);

            g.setColor(Color.WHITE);
            g.setFont(new Font("SansSerif", Font.PLAIN, 18));
            drawCenteredText(g, subtitle, HUD_HEIGHT + 195);
        }

        private void drawCenteredText(Graphics2D g, String text, int y) {
            FontMetrics metrics = g.getFontMetrics();
            int x = (getWidth() - metrics.stringWidth(text)) / 2;
            g.drawString(text, x, y);
        }
    }

    private enum Direction {
        UP(0, -1, 135),
        DOWN(0, 1, 315),
        LEFT(-1, 0, 225),
        RIGHT(1, 0, 45);

        final int dx;
        final int dy;
        final int arcStart;

        Direction(int dx, int dy, int arcStart) {
            this.dx = dx;
            this.dy = dy;
            this.arcStart = arcStart;
        }

        Direction opposite() {
            if (this == UP) {
                return DOWN;
            }
            if (this == DOWN) {
                return UP;
            }
            if (this == LEFT) {
                return RIGHT;
            }
            return LEFT;
        }
    }

    private static class Ghost {
        int x;
        int y;
        Direction direction;
        final Color color;
        final int homeX;
        final int homeY;

        Ghost(int x, int y, Direction direction, Color color, int homeX, int homeY) {
            this.x = x;
            this.y = y;
            this.direction = direction;
            this.color = color;
            this.homeX = homeX;
            this.homeY = homeY;
        }

        void reset() {
            x = homeX;
            y = homeY;
            direction = Direction.LEFT;
        }
    }
}
