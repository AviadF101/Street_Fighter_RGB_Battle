package org.example;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class KeyListener extends KeyAdapter {
    private boolean[] keys = new boolean[256];
    private Fighter p1, p2;
    private FighterBackgroundPanel panel; // כאן התיקון: הוספת רפרנס לפאנל

    public KeyListener(Fighter p1, Fighter p2, FighterBackgroundPanel panel) { // כאן התיקון: הוספת הפאנל לבנאי
        this.p1 = p1;
        this.p2 = p2;
        this.panel = panel; // כאן התיקון: שמירת הפאנל
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();

        // כאן התיקון: בדיקת ESC ראשונה כדי לאפשר כניסה ויציאה מפאוז
        if (code == KeyEvent.VK_ESCAPE) panel.togglePause();

        // כאן התיקון: אם הפאנל מדווח שאנחנו בפאוז - עוצרים פה ואל קולטים מכות או תנועה!
        if (panel.isPaused()) return;

        if (code < 256) keys[code] = true;

        if (code == KeyEvent.VK_R) p1.punch();
        if (code == KeyEvent.VK_T) p1.kick();
        if (code == KeyEvent.VK_W) p1.jump();

        if (code == KeyEvent.VK_O) p2.punch();
        if (code == KeyEvent.VK_P) p2.kick();
        if (code == KeyEvent.VK_UP) p2.jump();
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int code = e.getKeyCode();
        if (code < 256) keys[code] = false;
    }

    public boolean isP1Left() { return keys[KeyEvent.VK_A]; }
    public boolean isP1Right() { return keys[KeyEvent.VK_D]; }
    public boolean isP2Left() { return keys[KeyEvent.VK_LEFT]; }
    public boolean isP2Right() { return keys[KeyEvent.VK_RIGHT]; }
}