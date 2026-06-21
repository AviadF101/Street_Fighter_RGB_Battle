package org.example;

import java.awt.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

public class Fighter {
    private static final int WIDTH = 350, HEIGHT = 350, GROUND_Y = 550;
    private static final double GRAVITY = 1.2;
    private static final int JUMP_FORCE = -24, SPEED = 10;
    public static final int PUNCH_DAMAGE = 5, KICK_DAMAGE = 15;

    private int x, y, animationTick = 0, hp = 100, stamina = 100; // stamina! הוספת משתנה כוח
    private double velocityY = 0;
    private int screenWidth = 1920;
    private String corner;
    private boolean isWalking = false, isPunching = false, isKicking = false, isJumping = false, facingRight = true;
    private boolean isHurt = false, isDead = false, hasHitTarget = false;
    private int hurtTimer = 0, jumpCooldownTimer = 0;
    public boolean isPaused = false; // כאן התיקון: משתנה חדש שאומר ללוחם לעצור את האנימציה

    private BufferedImage[] idleE, idleW, walkE, walkW, punchE, punchW, kickE, kickW, hurtE, hurtW, jumpE, jumpW, deathE, deathW;

    public Fighter(int x, int y, String corner) {
        this.x = x;
        this.y = GROUND_Y;
        this.corner = corner;
        this.facingRight = corner.equals("LEFT");
        loadResources();
    }

    private void loadResources() {
        idleE  = loadArray("/animations/Fight_Stance_Idle-1b93d718/east/frame_", 8);
        idleW  = loadArray("/animations/Fight_Stance_Idle-1b93d718/west/frame_", 8);
        walkE  = loadArray("/animations/Running-0a9f6f1d/east/frame_", 4);
        walkW  = loadArray("/animations/Running-0a9f6f1d/west/frame_", 4);
        punchE = loadArray("/animations/Lead_Jab-4996f7a3/east/frame_", 3);
        punchW = loadArray("/animations/Lead_Jab-4996f7a3/west/frame_", 3);
        kickE  = loadArray("/animations/High_Kick-a13fa397/east/frame_", 7);
        kickW  = loadArray("/animations/High_Kick-a13fa397/west/frame_", 7);
        hurtE  = loadArray("/animations/Taking_Punch-fa7259b3/east/frame_", 6);
        hurtW  = loadArray("/animations/Taking_Punch-fa7259b3/west/frame_", 6);
        jumpE  = loadArray("/animations/Jumping-32d0b5c9/east/frame_", 6);
        jumpW  = loadArray("/animations/Jumping-32d0b5c9/west/frame_", 6);
        deathE = loadArray("/animations/Falling_Back_Death-30632829/east/frame_", 6);
        deathW = loadArray("/animations/Falling_Back_Death-30632829/west/frame_", 6);

        if ("RIGHT".equals(corner)) {
            invertArray(idleE); invertArray(idleW); invertArray(walkE); invertArray(walkW);
            invertArray(punchE); invertArray(punchW); invertArray(kickE); invertArray(kickW);
            invertArray(hurtE); invertArray(hurtW); invertArray(jumpE); invertArray(jumpW); invertArray(deathE); invertArray(deathW);
        }
    }

    public void update(boolean left, boolean right) {
        if (isDead) return;
        if (hurtTimer > 0) { hurtTimer--; if (hurtTimer == 0) isHurt = false; return; }
        if (jumpCooldownTimer > 0) jumpCooldownTimer--;

        y += velocityY;
        if (y < GROUND_Y) {
            velocityY += GRAVITY;
            isJumping = true;
        } else {
            if (isJumping) { isJumping = false; animationTick = 0; jumpCooldownTimer = 15; }
            y = GROUND_Y;
            velocityY = 0;
        }

        if (!isPunching && !isKicking) {
            isWalking = false;
            if (right) {
                facingRight = true; isWalking = true;
                if (x < screenWidth - WIDTH + 100) x += SPEED;
            } else if (left) {
                facingRight = false; isWalking = true;
                if (x > -100) x -= SPEED;
            }
        }

        if (isPunching && animationTick >= 18) { isPunching = false; animationTick = 0; hasHitTarget = false; }
        if (isKicking && animationTick >= 42) { isKicking = false; animationTick = 0; hasHitTarget = false; }

        // stamina! התאוששות כוח איטית רק אם הוא חי (הסתברות של 20% בכל פריים למילוי נקודה)
        if (stamina < 100 && !isDead && Math.random() < 0.2) stamina++;
    }

    public void paint(Graphics g) {
        BufferedImage[] set;
        int div = 8;

        if (isDead) { set = facingRight ? deathE : deathW; div = 10; }
        else if (isHurt) { set = facingRight ? hurtE : hurtW; div = 5; }
        else if (isJumping) { set = facingRight ? jumpE : jumpW; div = 10; }
        else if (isPunching) { set = facingRight ? punchE : punchW; div = 6; }
        else if (isKicking) { set = facingRight ? kickE : kickW; div = 6; }
        else if (isWalking) { set = facingRight ? walkE : walkW; div = 7; }
        else { set = facingRight ? idleE : idleW; div = 12; }

        if (set != null && set.length > 0) {
            int idx = (animationTick / div) % set.length;
            if ((isDead || isHurt || isJumping) && idx >= set.length - 1) idx = set.length - 1;
            g.drawImage(set[idx], x, (int)y, WIDTH, HEIGHT, null);

            if (!isPaused) animationTick++; // כאן התיקון: האנימציה מתקדמת (זזה) רק אם אנחנו לא בפאוז
        }
    }

    public void takeDamage(int amount) {
        if (isDead) return;
        this.hp -= amount;
        if (this.hp <= 0) {
            this.hp = 0; this.isDead = true; this.animationTick = 0;
        } else {
            this.isHurt = true; this.hurtTimer = 15; this.animationTick = 0;
        }
    }

    public void reset(int startX) {
        this.x = startX; this.y = GROUND_Y; this.hp = 100; this.isDead = false;
        this.stamina = 100; // stamina! איפוס כוח במשחק חוזר
        this.animationTick = 0; this.velocityY = 0; this.isHurt = false; this.isPunching = false; this.isKicking = false;
    }

    public void setScreenWidth(int w) { this.screenWidth = w; }
    public boolean isDead() { return isDead; }
    public boolean isKicking() { return isKicking; }
    public boolean isPunching() { return isPunching; }
    public int getHp() { return hp; }
    public int getStamina() { return stamina; } // stamina! שליפת נתוני הכוח עבור ה-UI
    public boolean hasHitTarget() { return hasHitTarget; }
    public void setHasHitTarget(boolean v) { this.hasHitTarget = v; }
    public Rectangle getBounds() { return new Rectangle(x + 100, y + 50, 150, 250); }

    public Rectangle getAttackBounds() {
        if ((!isPunching && !isKicking) || isDead) return null;
        return new Rectangle(facingRight ? x + 250 : x, y + 100, 100, 100);
    }

    public void jump() {
        if (!isJumping && !isDead && jumpCooldownTimer <= 0 && !isHurt) {
            velocityY = JUMP_FORCE;
            animationTick = 0;
        }
    }

    public void punch() {
        if (!isPunching && !isKicking && !isDead && !isHurt && stamina >= 40) { // stamina! דורש לפחות 40 כוח
            isPunching = true;
            animationTick = 0;
            stamina -= 40; // stamina! מוריד 40 כוח
        }
    }
    public void kick() {
        if (!isKicking && !isPunching && !isDead && !isHurt && stamina >= 70) { // stamina! דורש לפחות 70 כוח
            isKicking = true;
            animationTick = 0;
            stamina -= 70; // stamina! מוריד 70 כוח
        }
    }

    private void invertArray(BufferedImage[] a) { if (a != null) for (int i = 0; i < a.length; i++) a[i] = invertSingle(a[i]); }
    private BufferedImage invertSingle(BufferedImage s) {
        if (s == null) return null;
        BufferedImage o = new BufferedImage(s.getWidth(), s.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for (int i = 0; i < s.getWidth(); i++) {
            for (int j = 0; j < s.getHeight(); j++) {
                int rgba = s.getRGB(i, j);
                Color c = new Color(rgba, true);
                if (c.getAlpha() > 0) c = new Color(255-c.getRed(), 255-c.getGreen(), 255-c.getBlue(), c.getAlpha());
                o.setRGB(i, j, c.getRGB());
            }
        }
        return o;
    }
    private BufferedImage[] loadArray(String p, int c) {
        BufferedImage[] f = new BufferedImage[c];
        for (int i = 0; i < c; i++) f[i] = img(p + String.format("%03d.png", i));
        return f;
    }
    private BufferedImage img(String p) {
        try { return ImageIO.read(getClass().getResourceAsStream(p)); } catch (Exception e) { return null; }
    }
}