package org.example;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

public class FighterBackgroundPanel extends JPanel {
    private Fighter p1 = new Fighter(100, 320, "LEFT");
    private Fighter p2 = new Fighter(1000, 320, "RIGHT");
    private BufferedImage bg;
    private KeyListener keyListener;
    private JButton rematchButton;
    private boolean gameOver = false;
    private boolean isPaused = false; // כאן התיקון: משתנה ההשהיה

    private JButton menuButton;
    private JPanel mainContainer;
    private CardLayout masterLayout;

    public FighterBackgroundPanel(JPanel mainContainer, CardLayout masterLayout) {
        this.mainContainer = mainContainer;
        this.masterLayout = masterLayout;

        setLayout(null);
        setFocusable(true);
        keyListener = new KeyListener(p1, p2, this); // כאן התיקון: העברנו את this (הפאנל) לבנאי של המקלדת
        addKeyListener(keyListener);

        try { bg = ImageIO.read(getClass().getResourceAsStream("/background.png")); }
        catch (Exception e) { e.printStackTrace(); }

        rematchButton = new JButton("REMATCH");
        rematchButton.setBounds(500, 450, 200, 60);
        rematchButton.setFont(new Font("Impact", Font.PLAIN, 28));
        rematchButton.setBackground(Color.BLACK);
        rematchButton.setForeground(Color.WHITE);
        rematchButton.setVisible(false);
        rematchButton.addActionListener(e -> resetGame());
        add(rematchButton);

        menuButton = new JButton("MAIN MENU");
        menuButton.setBounds(750, 450, 200, 60);
        menuButton.setFont(new Font("Impact", Font.PLAIN, 28));
        menuButton.setBackground(Color.BLACK);
        menuButton.setForeground(Color.WHITE);
        menuButton.setVisible(false);
        menuButton.addActionListener(e -> {
            resetGame();
            masterLayout.show(mainContainer, "menu");
        });
        add(menuButton);

        gameLoop();
    }

    private void gameLoop() {
        new Thread(() -> {
            while (true) {
                update();
                repaint();
                try {
                    Thread.sleep(16);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }).start();
    }

    private void resetGame() {
        p1.reset(100);
        p2.reset(1000);
        gameOver = false;
        isPaused = false; // כאן התיקון: איפוס פאוז בתחילת משחק חדש
        p1.isPaused = false; // כאן התיקון: איפוס פאוז ללוחם 1
        p2.isPaused = false; // כאן התיקון: איפוס פאוז ללוחם 2
        rematchButton.setVisible(false);
        menuButton.setVisible(false);
        this.requestFocusInWindow();
    }

    public void togglePause() { // כאן התיקון: פונקציית שינוי המצב שעוצרת גם את האנימציה של הלוחמים
        isPaused = !isPaused;
        p1.isPaused = isPaused; // כאן התיקון: מעדכן גם את שחקן 1
        p2.isPaused = isPaused; // כאן התיקון: מעדכן גם את שחקן 2
    }

    public boolean isPaused() { // כאן התיקון: פונקציה שהמקלדת שואלת דרכה מה המצב
        return isPaused;
    }

    public void update() {
        p1.setScreenWidth(getWidth());
        p2.setScreenWidth(getWidth());

        if (gameOver) return;

        if (isPaused) return; // כאן התיקון: עוצר את חישובי הפיזיקה והתנועה אם אנחנו בפאוז

        p1.update(keyListener.isP1Left(), keyListener.isP1Right());
        p2.update(keyListener.isP2Left(), keyListener.isP2Right());

        checkHit(p1, p2);
        checkHit(p2, p1);

        if (p1.isDead() || p2.isDead()) {
            gameOver = true;
            rematchButton.setVisible(true);
            menuButton.setVisible(true);
        }
    }

    private void checkHit(Fighter attacker, Fighter target) {
        Rectangle attackArea = attacker.getAttackBounds();
        if (attackArea != null && attackArea.intersects(target.getBounds()) && !attacker.hasHitTarget()) {
            attacker.setHasHitTarget(true);
            target.takeDamage(attacker.isKicking() ? Fighter.KICK_DAMAGE : Fighter.PUNCH_DAMAGE);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (bg != null) g.drawImage(bg, 0, 0, getWidth(), getHeight(), null);
        p1.paint(g);
        p2.paint(g);
        drawUI(g);
    }

    private void drawUI(Graphics g) {
        g.setColor(Color.RED); g.fillRect(50, 30, p1.getHp() * 4, 30);
        g.setColor(Color.BLUE); g.fillRect(getWidth() - 450, 30, p2.getHp() * 4, 30);
        g.setColor(Color.WHITE); g.drawRect(50, 30, 400, 30); g.drawRect(getWidth() - 450, 30, 400, 30);

        // stamina! ציור מד הכוח מתחת לחיים
        g.setColor(Color.GREEN);
        g.fillRect(50, 65, p1.getStamina() * 4, 10); // מד ירוק שחקן 1
        g.fillRect(getWidth() - 450, 65, p2.getStamina() * 4, 10); // מד ירוק שחקן 2
        g.setColor(Color.WHITE);
        g.drawRect(50, 65, 400, 10); // מסגרת שחקן 1
        g.drawRect(getWidth() - 450, 65, 400, 10); // מסגרת שחקן 2

        if (isPaused && !gameOver) { // כאן התיקון: מצייר את המילה פאוז על המסך הריק
            g.setColor(Color.WHITE);
            g.setFont(new Font("Impact", Font.BOLD, 80));
            g.drawString("PAUSED", getWidth()/2 - 130, getHeight()/2);
        }

        if (gameOver) {
            g.setColor(new Color(0, 0, 0, 150));
            g.fillRect(0, 0, getWidth(), getHeight());
            g.setColor(Color.YELLOW);
            g.setFont(new Font("Impact", Font.BOLD, 80));
            String winner = p1.isDead() ? "PLAYER BLUE WINS!" : "PLAYER RED WINS!";
            g.drawString(winner, getWidth()/2 - 250, 350);
        }
    }
}