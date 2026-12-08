import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.ArrayList;
import java.util.Random;

public class SimpleFlappy extends JPanel implements ActionListener, KeyListener, MouseListener {

    static final int WIDTH       = 800;
    static final int HEIGHT      = 650;
    static final int BIRD_SIZE   = 36;
    static final int PIPE_W      = 70;

    enum Difficulty { EASY, MEDIUM, HARD }

    int     GAP, PIPE_SPEED, SPAWN_EVERY;
    double  GRAVITY, JUMP;

    double  birdY, birdVel;
    int     score, tickCount, highScore;
    boolean gameOver, started;
    Difficulty difficulty;
    boolean choosingDifficulty;

    ArrayList<int[]> pipes = new ArrayList<>();
    Random rand = new Random();
    javax.swing.Timer timer;

    float[] cloudX = {100, 300, 550, 700};
    float[] cloudY = {80,  140, 100, 60};
    int     bgScrollX = 0;

    public SimpleFlappy() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setFocusable(true);
        addKeyListener(this);
        addMouseListener(this);
        timer = new javax.swing.Timer(16, this);
        highScore = 0;
        choosingDifficulty = true;
        difficulty = Difficulty.MEDIUM;
        applyDifficulty();
        timer.start();
    }

    void applyDifficulty() {
        switch (difficulty) {
            case EASY:
                GAP = 190; PIPE_SPEED = 3; SPAWN_EVERY = 110;
                GRAVITY = 0.38; JUMP = -9.0;
                break;
            case MEDIUM:
                GAP = 150; PIPE_SPEED = 4; SPAWN_EVERY = 90;
                GRAVITY = 0.50; JUMP = -9.5;
                break;
            case HARD:
                GAP = 110; PIPE_SPEED = 6; SPAWN_EVERY = 70;
                GRAVITY = 0.65; JUMP = -10.0;
                break;
        }
    }

    void resetGame() {
        birdY     = HEIGHT / 2.0;
        birdVel   = 0;
        score     = 0;
        tickCount = 0;
        gameOver  = false;
        started   = false;
        pipes.clear();
        applyDifficulty();
        timer.start();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (!choosingDifficulty) {
            if (!gameOver && started) {
                updatePhysics();
                updatePipes();
                checkCollision();
                bgScrollX = (bgScrollX + 1) % WIDTH;
                for (int i = 0; i < cloudX.length; i++) {
                    cloudX[i] -= 0.4f;
                    if (cloudX[i] < -120) cloudX[i] = WIDTH + 60;
                }
            }
        }
        repaint();
    }

    void updatePhysics() {
        birdVel += GRAVITY;
        birdY   += birdVel;
    }

    void updatePipes() {
        tickCount++;
        if (tickCount % SPAWN_EVERY == 0) {
            int gapTop = 80 + rand.nextInt(HEIGHT - GAP - 160);
            pipes.add(new int[]{WIDTH, gapTop});
        }
        ArrayList<int[]> toRemove = new ArrayList<>();
        for (int[] p : pipes) {
            p[0] -= PIPE_SPEED;
            if (p[0] + PIPE_W == WIDTH / 2 - BIRD_SIZE / 2) {
                score++;
                if (score > highScore) highScore = score;
            }
            if (p[0] + PIPE_W < 0) toRemove.add(p);
        }
        pipes.removeAll(toRemove);
    }

    void checkCollision() {
        int bx = WIDTH / 2 - BIRD_SIZE / 2;
        int by = (int) birdY;
        if (by + BIRD_SIZE >= HEIGHT - 30 || by <= 0) {
            gameOver = true;
            timer.stop();
            return;
        }
        for (int[] p : pipes) {
            int px = p[0], gapTop = p[1];
            boolean xOverlap = bx + BIRD_SIZE > px + 4 && bx < px + PIPE_W - 4;
            boolean yOverlap = by < gapTop || by + BIRD_SIZE > gapTop + GAP;
            if (xOverlap && yOverlap) {
                gameOver = true;
                timer.stop();
                return;
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        if (choosingDifficulty) {
            drawDifficultyScreen(g2);
            return;
        }

        drawSky(g2);
        drawClouds(g2);
        drawPipes(g2);
        drawGround(g2);
        drawBird(g2);
        drawScore(g2);

        if (!started && !gameOver) drawStartScreen(g2);
        if (gameOver)              drawGameOver(g2);
    }

    void drawSky(Graphics2D g) {
        GradientPaint sky = new GradientPaint(0, 0, new Color(100, 180, 255),
                                              0, HEIGHT, new Color(170, 220, 255));
        g.setPaint(sky);
        g.fillRect(0, 0, WIDTH, HEIGHT);
    }

    void drawClouds(Graphics2D g) {
        g.setColor(new Color(255, 255, 255, 200));
        for (int i = 0; i < cloudX.length; i++) {
            int cx = (int) cloudX[i];
            int cy = (int) cloudY[i];
            g.fillOval(cx,      cy + 10, 80, 40);
            g.fillOval(cx + 20, cy,      70, 50);
            g.fillOval(cx + 55, cy + 12, 65, 38);
        }
    }

    void drawGround(Graphics2D g) {
        GradientPaint grass = new GradientPaint(0, HEIGHT - 30, new Color(90, 190, 60),
                                                0, HEIGHT,      new Color(60, 140, 40));
        g.setPaint(grass);
        g.fillRect(0, HEIGHT - 30, WIDTH, 30);
        g.setColor(new Color(50, 110, 30));
        g.fillRect(0, HEIGHT - 30, WIDTH, 5);
    }

    void drawPipes(Graphics2D g) {
        for (int[] p : pipes) {
            int px = p[0], gapTop = p[1];

            GradientPaint pg = new GradientPaint(px, 0, new Color(60, 200, 60),
                                                 px + PIPE_W, 0, new Color(30, 140, 30));
            g.setPaint(pg);
            g.fillRoundRect(px - 3, 0,          PIPE_W + 6, gapTop,              8, 8);
            g.fillRoundRect(px - 3, gapTop + GAP, PIPE_W + 6, HEIGHT - (gapTop + GAP), 8, 8);

            g.fillRect(px - 3, 0, PIPE_W + 6, gapTop);
            g.fillRect(px - 3, gapTop + GAP, PIPE_W + 6, HEIGHT - (gapTop + GAP));

            g.setPaint(new GradientPaint(px, 0, new Color(80, 220, 80),
                                         px + PIPE_W, 0, new Color(30, 130, 30)));
            g.fillRoundRect(px - 8, gapTop - 22,  PIPE_W + 16, 22, 10, 10);
            g.fillRoundRect(px - 8, gapTop + GAP, PIPE_W + 16, 22, 10, 10);

            g.setColor(new Color(20, 100, 20, 120));
            g.setStroke(new BasicStroke(2));
            g.drawRoundRect(px - 8, gapTop - 22,  PIPE_W + 16, 22, 10, 10);
            g.drawRoundRect(px - 8, gapTop + GAP, PIPE_W + 16, 22, 10, 10);
            g.setStroke(new BasicStroke(1));
        }
    }

    void drawBird(Graphics2D g) {
        int bx = WIDTH / 2 - BIRD_SIZE / 2;
        int by = (int) birdY;

        double angle = Math.min(Math.max(birdVel * 3.5, -30), 70);
        AffineTransform old = g2Save(g);
        g.rotate(Math.toRadians(angle), bx + BIRD_SIZE / 2.0, by + BIRD_SIZE / 2.0);

        GradientPaint body = new GradientPaint(bx, by, new Color(255, 235, 60),
                                               bx + BIRD_SIZE, by + BIRD_SIZE, new Color(255, 170, 0));
        g.setPaint(body);
        g.fillOval(bx, by, BIRD_SIZE, BIRD_SIZE);

        g.setColor(new Color(255, 255, 200));
        g.fillOval(bx + 4, by + 4, BIRD_SIZE - 14, BIRD_SIZE - 14);

        g.setColor(Color.WHITE);
        g.fillOval(bx + BIRD_SIZE / 2 + 1, by + 5, 12, 12);
        g.setColor(new Color(20, 20, 80));
        g.fillOval(bx + BIRD_SIZE / 2 + 4, by + 8,  7, 7);
        g.setColor(Color.WHITE);
        g.fillOval(bx + BIRD_SIZE / 2 + 4, by + 8,  3, 3);

        g.setColor(new Color(255, 110, 0));
        int[] bkX = {bx + BIRD_SIZE - 2, bx + BIRD_SIZE + 10, bx + BIRD_SIZE - 2};
        int[] bkY = {by + BIRD_SIZE / 2 - 3, by + BIRD_SIZE / 2, by + BIRD_SIZE / 2 + 3};
        g.fillPolygon(bkX, bkY, 3);

        g.setTransform(old);
    }

    AffineTransform g2Save(Graphics2D g) {
        return g.getTransform();
    }

    void drawScore(Graphics2D g) {
        g.setFont(new Font("Arial", Font.BOLD, 46));
        String s = String.valueOf(score);
        int sw = g.getFontMetrics().stringWidth(s);

        g.setColor(new Color(0, 0, 0, 80));
        g.drawString(s, WIDTH / 2 - sw / 2 + 3, 68);

        g.setColor(Color.WHITE);
        g.drawString(s, WIDTH / 2 - sw / 2, 65);

        String diff = difficulty.name();
        Color dc = difficulty == Difficulty.EASY ? new Color(80,220,80)
                 : difficulty == Difficulty.HARD ? new Color(255,80,80)
                 : new Color(255,200,60);
        g.setFont(new Font("Arial", Font.BOLD, 16));
        g.setColor(dc);
        g.drawString("⚡ " + diff, 15, 28);

        g.setColor(new Color(200, 220, 255));
        g.setFont(new Font("Arial", Font.PLAIN, 14));
        g.drawString("BEST: " + highScore, WIDTH - 90, 28);
    }

    void drawStartScreen(Graphics2D g) {
        g.setColor(new Color(0, 0, 60, 170));
        g.fillRoundRect(WIDTH / 2 - 200, HEIGHT / 2 - 90, 400, 150, 30, 30);

        g.setFont(new Font("Arial", Font.BOLD, 38));
        String title = "FLAPPY BIRD";
        int tw = g.getFontMetrics().stringWidth(title);
        g.setColor(new Color(255, 220, 0));
        g.drawString(title, WIDTH / 2 - tw / 2 + 2, HEIGHT / 2 - 30 + 2);
        g.setColor(Color.WHITE);
        g.drawString(title, WIDTH / 2 - tw / 2, HEIGHT / 2 - 30);

        g.setFont(new Font("Arial", Font.PLAIN, 18));
        g.setColor(new Color(200, 240, 255));
        drawCentered(g, "Press SPACE or click to start", HEIGHT / 2 + 15);
        g.setFont(new Font("Arial", Font.PLAIN, 14));
        g.setColor(new Color(160, 200, 255));
        drawCentered(g, "Press M to change difficulty", HEIGHT / 2 + 40);
    }

    void drawGameOver(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 180));
        g.fillRoundRect(WIDTH / 2 - 210, HEIGHT / 2 - 110, 420, 200, 30, 30);

        g.setFont(new Font("Arial", Font.BOLD, 40));
        String go = "GAME OVER";
        int gw = g.getFontMetrics().stringWidth(go);
        g.setColor(new Color(255, 80, 60));
        g.drawString(go, WIDTH / 2 - gw / 2 + 2, HEIGHT / 2 - 52 + 2);
        g.setColor(Color.WHITE);
        g.drawString(go, WIDTH / 2 - gw / 2, HEIGHT / 2 - 52);

        g.setFont(new Font("Arial", Font.BOLD, 24));
        g.setColor(new Color(255, 230, 100));
        drawCentered(g, "Score: " + score, HEIGHT / 2);
        g.setColor(new Color(180, 220, 255));
        drawCentered(g, "Best:  " + highScore, HEIGHT / 2 + 32);

        g.setFont(new Font("Arial", Font.PLAIN, 15));
        g.setColor(new Color(200, 200, 200));
        drawCentered(g, "Press SPACE / click to restart  |  M to menu", HEIGHT / 2 + 68);
    }

    void drawDifficultyScreen(Graphics2D g) {
        GradientPaint bg = new GradientPaint(0, 0, new Color(10, 20, 60),
                                              0, HEIGHT, new Color(30, 60, 120));
        g.setPaint(bg);
        g.fillRect(0, 0, WIDTH, HEIGHT);

        for (int i = 0; i < 60; i++) {
            int sx = (i * 137) % WIDTH;
            int sy = (i * 97)  % HEIGHT;
            int br = 100 + (i * 53) % 155;
            g.setColor(new Color(br, br, br, 120));
            g.fillOval(sx, sy, 2, 2);
        }

        g.setFont(new Font("Arial", Font.BOLD, 52));
        String title = "FLAPPY BIRD";
        int tw = g.getFontMetrics().stringWidth(title);
        g.setColor(new Color(255, 220, 0));
        g.drawString(title, WIDTH / 2 - tw / 2 + 3, 110 + 3);
        g.setColor(Color.WHITE);
        g.drawString(title, WIDTH / 2 - tw / 2, 110);

        g.setFont(new Font("Arial", Font.PLAIN, 20));
        g.setColor(new Color(180, 210, 255));
        drawCentered(g, "SELECT DIFFICULTY", 165);

        String[]  labels = { "EASY",                 "MEDIUM",              "HARD"                };
        String[]  descs  = { "Bigger gap · Slower",  "Balanced · Classic",  "Tiny gap · Very Fast"};
        Color[]   cols   = { new Color(60, 210, 80),  new Color(255, 200, 50), new Color(255, 70, 70) };
        Difficulty[] diffs = { Difficulty.EASY, Difficulty.MEDIUM, Difficulty.HARD };
        int[] btnY = { 240, 360, 480 };

        for (int i = 0; i < 3; i++) {
            boolean sel = difficulty == diffs[i];
            int bx = WIDTH / 2 - 160;
            int by = btnY[i];

            if (sel) {
                g.setColor(cols[i].darker());
                g.fillRoundRect(bx - 4, by - 4, 328, 98, 22, 22);
            }
            GradientPaint btnGrad = new GradientPaint(bx, by,
                    sel ? cols[i] : cols[i].darker().darker(),
                    bx, by + 90, sel ? cols[i].darker() : cols[i].darker().darker().darker());
            g.setPaint(btnGrad);
            g.fillRoundRect(bx, by, 320, 90, 20, 20);

            g.setColor(sel ? Color.WHITE : new Color(200, 200, 200, 180));
            g.setStroke(new BasicStroke(sel ? 3 : 1));
            g.drawRoundRect(bx, by, 320, 90, 20, 20);
            g.setStroke(new BasicStroke(1));

            g.setFont(new Font("Arial", Font.BOLD, 30));
            g.setColor(Color.WHITE);
            drawCentered(g, labels[i], by + 42);

            g.setFont(new Font("Arial", Font.PLAIN, 15));
            g.setColor(new Color(220, 240, 255));
            drawCentered(g, descs[i], by + 68);
        }

        g.setFont(new Font("Arial", Font.PLAIN, 15));
        g.setColor(new Color(150, 180, 220));
        drawCentered(g, "Click a button or press 1 / 2 / 3 to select, then SPACE to play", HEIGHT - 28);
    }

    void drawCentered(Graphics2D g, String text, int y) {
        int x = WIDTH / 2 - g.getFontMetrics().stringWidth(text) / 2;
        g.drawString(text, x, y);
    }

    void handleInput() {
        if (choosingDifficulty) {
            choosingDifficulty = false;
            resetGame();
            return;
        }
        if (gameOver) {
            resetGame();
        } else if (!started) {
            started = true;
        } else {
            birdVel = JUMP;
        }
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int k = e.getKeyCode();
        if (choosingDifficulty) {
            if (k == KeyEvent.VK_1) difficulty = Difficulty.EASY;
            if (k == KeyEvent.VK_2) difficulty = Difficulty.MEDIUM;
            if (k == KeyEvent.VK_3) difficulty = Difficulty.HARD;
            if (k == KeyEvent.VK_SPACE) handleInput();
            return;
        }
        if (k == KeyEvent.VK_M) { choosingDifficulty = true; timer.stop(); timer.start(); return; }
        if (k == KeyEvent.VK_SPACE || k == KeyEvent.VK_UP) handleInput();
        if (k == KeyEvent.VK_R && gameOver) resetGame();
    }

    @Override
    public void mousePressed(MouseEvent e) {
        int mx = e.getX(), my = e.getY();
        if (choosingDifficulty) {
            int bx = WIDTH / 2 - 160;
            int[] btnY = {240, 360, 480};
            Difficulty[] diffs = {Difficulty.EASY, Difficulty.MEDIUM, Difficulty.HARD};
            for (int i = 0; i < 3; i++) {
                if (mx >= bx && mx <= bx + 320 && my >= btnY[i] && my <= btnY[i] + 90) {
                    difficulty = diffs[i];
                    handleInput();
                    return;
                }
            }
            return;
        }
        handleInput();
    }

    @Override public void keyReleased(KeyEvent e) {}
    @Override public void keyTyped(KeyEvent e) {}
    @Override public void mouseReleased(MouseEvent e) {}
    @Override public void mouseClicked(MouseEvent e) {}
    @Override public void mouseEntered(MouseEvent e) {}
    @Override public void mouseExited(MouseEvent e) {}

    public static void main(String[] args) {
        JFrame frame = new JFrame("Flappy Bird");
        SimpleFlappy game = new SimpleFlappy();
        frame.add(game);
        frame.pack();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setResizable(false);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        game.requestFocusInWindow();
    }
}
