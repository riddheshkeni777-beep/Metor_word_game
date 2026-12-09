package typingdefense;

import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/**
 * Core game loop, input handling, and custom 2D Swing renderer for Typing Meteor Defense.
 */
public class GamePanel extends JPanel implements ActionListener {

    public static final int WIDTH = 960;
    public static final int HEIGHT = 640;
    private static final int CITY_Y = HEIGHT - 68;
    private static final int TURRET_X = WIDTH / 2;
    private static final int TURRET_Y = CITY_Y - 6;

    private enum State {
        MENU,
        PLAYING,
        PAUSED,
        GAME_OVER
    }

    private State state = State.MENU;
    private Difficulty selectedDifficulty = Difficulty.EASY;

    private final Random random = new Random();
    private final WordBank wordBank = new WordBank();
    private final HighScoreManager highScoreManager = new HighScoreManager();
    private final Timer timer;

    private final List<Meteor> meteors = new ArrayList<Meteor>();
    private final List<Effects.LaserBeam> lasers = new ArrayList<Effects.LaserBeam>();
    private final List<Effects.Particle> particles = new ArrayList<Effects.Particle>();
    private final List<Effects.FloatingText> floatingTexts = new ArrayList<Effects.FloatingText>();
    private final List<Effects.Star> stars = new ArrayList<Effects.Star>();

    // Skyline building dimensions (pre-generated so they stay static)
    private final int[] buildingX;
    private final int[] buildingW;
    private final int[] buildingH;

    private Meteor lockedMeteor = null;

    // Gameplay metrics
    private int score = 0;
    private int wave = 1;
    private int destroyedInWave = 0;
    private int meteorsPerWave = 10;
    private int hp = 5;
    private final int maxHp = 5;
    private int combo = 0;
    private int maxCombo = 0;
    private int totalDestroyed = 0;
    private int correctKeys = 0;
    private int totalKeys = 0;
    private boolean isNewRecord = false;

    // Timers & feedback
    private int spawnCooldown = 0;
    private int freezeFrames = 0;
    private int waveBannerFrames = 0;
    private int damageFlashFrames = 0;
    private int shakeFrames = 0;
    private long activePlayMillis = 0;
    private long lastTickMillis = 0;
    private double turretAngle = -Math.PI / 2;

    // Fonts
    private final Font titleFont = new Font("SansSerif", Font.BOLD, 44);
    private final Font subtitleFont = new Font("SansSerif", Font.BOLD, 22);
    private final Font hudFont = new Font("Monospaced", Font.BOLD, 16);
    private final Font wordFont = new Font("Monospaced", Font.BOLD, 17);
    private final Font bodyFont = new Font("SansSerif", Font.PLAIN, 16);
    private final Font floatFont = new Font("SansSerif", Font.BOLD, 15);

    public GamePanel() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(new Color(10, 14, 28));
        setFocusable(true);
        setFocusTraversalKeysEnabled(false);

        for (int i = 0; i < 95; i++) {
            stars.add(new Effects.Star(WIDTH, HEIGHT, random));
        }

        // Pre-generate city skyline silhouettes
        int count = 24;
        buildingX = new int[count];
        buildingW = new int[count];
        buildingH = new int[count];
        int bx = 0;
        for (int i = 0; i < count; i++) {
            buildingX[i] = bx;
            buildingW[i] = 32 + random.nextInt(32);
            buildingH[i] = 22 + random.nextInt(44);
            bx += buildingW[i] - 4;
        }

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                handleKeyPressed(e);
            }

            @Override
            public void keyTyped(KeyEvent e) {
                handleKeyTyped(e);
            }
        });

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                requestFocusInWindow();
                if (state == State.MENU) {
                    Difficulty[] diffs = Difficulty.values();
                    for (int i = 0; i < diffs.length; i++) {
                        if (getDifficultyButtonRect(i).contains(e.getPoint())) {
                            selectedDifficulty = diffs[i];
                            repaint();
                            return;
                        }
                    }
                    startNewGame();
                } else if (state == State.PAUSED) {
                    if (getPauseButtonRect(0).contains(e.getPoint())) {
                        resumeGame();
                    } else if (getPauseButtonRect(1).contains(e.getPoint())) {
                        startNewGame();
                    } else if (getPauseButtonRect(2).contains(e.getPoint())) {
                        returnToMenu();
                    }
                } else if (state == State.GAME_OVER) {
                    if (getGameOverButtonRect(0).contains(e.getPoint())) {
                        startNewGame();
                    } else if (getGameOverButtonRect(1).contains(e.getPoint())) {
                        returnToMenu();
                    }
                }
            }
        });

        timer = new Timer(16, this);
        timer.start();
    }

    private void startNewGame() {
        meteors.clear();
        lasers.clear();
        particles.clear();
        floatingTexts.clear();
        lockedMeteor = null;

        score = 0;
        wave = 1;
        destroyedInWave = 0;
        meteorsPerWave = 10;
        hp = maxHp;
        combo = 0;
        maxCombo = 0;
        totalDestroyed = 0;
        correctKeys = 0;
        totalKeys = 0;
        isNewRecord = false;

        spawnCooldown = 35;
        freezeFrames = 0;
        waveBannerFrames = 90;
        damageFlashFrames = 0;
        shakeFrames = 0;
        activePlayMillis = 0;
        lastTickMillis = System.currentTimeMillis();
        turretAngle = -Math.PI / 2;

        state = State.PLAYING;
        spawnMeteor(Meteor.Type.NORMAL);
    }

    private void resumeGame() {
        lastTickMillis = System.currentTimeMillis();
        state = State.PLAYING;
    }

    private void returnToMenu() {
        meteors.clear();
        lasers.clear();
        particles.clear();
        floatingTexts.clear();
        lockedMeteor = null;
        freezeFrames = 0;
        waveBannerFrames = 0;
        damageFlashFrames = 0;
        shakeFrames = 0;
        state = State.MENU;
    }

    private void handleKeyPressed(KeyEvent e) {
        int code = e.getKeyCode();

        if (state == State.MENU) {
            if (code == KeyEvent.VK_1) {
                selectedDifficulty = Difficulty.EASY;
            } else if (code == KeyEvent.VK_2) {
                selectedDifficulty = Difficulty.MEDIUM;
            } else if (code == KeyEvent.VK_3) {
                selectedDifficulty = Difficulty.HARD;
            } else if (code == KeyEvent.VK_LEFT) {
                Difficulty[] diffs = Difficulty.values();
                selectedDifficulty = diffs[(selectedDifficulty.ordinal() + diffs.length - 1) % diffs.length];
            } else if (code == KeyEvent.VK_RIGHT) {
                Difficulty[] diffs = Difficulty.values();
                selectedDifficulty = diffs[(selectedDifficulty.ordinal() + 1) % diffs.length];
            } else if (code == KeyEvent.VK_ENTER || code == KeyEvent.VK_SPACE) {
                startNewGame();
            }
            return;
        }

        if (state == State.GAME_OVER) {
            if (code == KeyEvent.VK_ENTER || code == KeyEvent.VK_SPACE || code == KeyEvent.VK_R) {
                startNewGame();
            } else if (code == KeyEvent.VK_ESCAPE || code == KeyEvent.VK_M) {
                returnToMenu();
            }
            return;
        }

        if (state == State.PAUSED) {
            if (code == KeyEvent.VK_ESCAPE || code == KeyEvent.VK_ENTER) {
                resumeGame();
            } else if (code == KeyEvent.VK_R) {
                startNewGame();
            } else if (code == KeyEvent.VK_M) {
                returnToMenu();
            }
            return;
        }

        // State == PLAYING
        if (code == KeyEvent.VK_ESCAPE) {
            state = State.PAUSED;
        } else if (code == KeyEvent.VK_BACK_SPACE) {
            if (lockedMeteor != null) {
                lockedMeteor.resetTyped();
                lockedMeteor = null;
            }
        }
    }

    private void handleKeyTyped(KeyEvent e) {
        if (state != State.PLAYING) {
            return;
        }
        char raw = e.getKeyChar();
        if (!Character.isLetter(raw)) {
            return;
        }
        char ch = Character.toLowerCase(raw);
        processTypedChar(ch);
    }

    private void processTypedChar(char ch) {
        totalKeys++;

        if (lockedMeteor == null) {
            Meteor bestMatch = null;
            for (Meteor m : meteors) {
                if (m.matchesNextChar(ch)) {
                    if (bestMatch == null || m.getY() > bestMatch.getY()) {
                        bestMatch = m;
                    }
                }
            }
            if (bestMatch != null) {
                lockedMeteor = bestMatch;
                applyHitToLocked(ch);
            } else {
                registerMiss();
            }
        } else {
            if (lockedMeteor.matchesNextChar(ch)) {
                applyHitToLocked(ch);
            } else {
                registerMiss();
            }
        }
    }

    private void applyHitToLocked(char ch) {
        correctKeys++;
        lockedMeteor.advanceTyped();

        // Rotate turret toward target
        turretAngle = Math.atan2(lockedMeteor.getY() - TURRET_Y, lockedMeteor.getX() - TURRET_X);

        Color laserColor = lockedMeteor.isDestroyed() ? new Color(105, 255, 180) : new Color(90, 210, 255);
        float beamWidth = lockedMeteor.isDestroyed() ? 5.0f : 2.6f;
        lasers.add(new Effects.LaserBeam(TURRET_X, TURRET_Y, lockedMeteor.getX(), lockedMeteor.getY(), laserColor, 8, beamWidth));

        // Small hit sparks
        for (int i = 0; i < 4; i++) {
            particles.add(new Effects.Particle(lockedMeteor.getX(), lockedMeteor.getY(), laserColor, random, 1));
        }

        if (lockedMeteor.isDestroyed()) {
            handleMeteorDestroyed(lockedMeteor);
            meteors.remove(lockedMeteor);
            lockedMeteor = null;
        }
    }

    private void registerMiss() {
        combo = 0;
        floatingTexts.add(new Effects.FloatingText(TURRET_X - 24, TURRET_Y - 26, "MISS!", new Color(255, 100, 100)));
    }

    private void handleMeteorDestroyed(Meteor m) {
        combo++;
        if (combo > maxCombo) {
            maxCombo = combo;
        }
        totalDestroyed++;
        destroyedInWave++;

        int multiplier = Math.min(5, 1 + combo / 5);
        int basePoints = m.getWord().length() * 10;
        if (m.getType() == Meteor.Type.FAST) {
            basePoints += 30;
        } else if (m.getType() == Meteor.Type.BOSS) {
            basePoints += 150;
            shakeFrames = 10;
        }
        int gained = (int) Math.round(basePoints * multiplier * selectedDifficulty.getScoreMultiplier());
        score += gained;

        // Explosion particles
        int sparkCount = m.getType() == Meteor.Type.BOSS ? 36 : 18;
        for (int i = 0; i < sparkCount; i++) {
            particles.add(new Effects.Particle(m.getX(), m.getY(), m.getPrimaryColor(), random, m.getType() == Meteor.Type.BOSS ? 2 : 1));
        }

        String label = "+" + gained + (multiplier > 1 ? " (x" + multiplier + ")" : "");
        floatingTexts.add(new Effects.FloatingText(m.getX() - 20, m.getY() - 10, label, new Color(130, 255, 180)));

        if (m.getType() == Meteor.Type.FREEZE) {
            freezeFrames = 210; // ~3.5 seconds slow-motion
            floatingTexts.add(new Effects.FloatingText(m.getX() - 45, m.getY() - 32, "CRYO SLOW!", new Color(110, 235, 255)));
        }

        // Advance wave
        if (destroyedInWave >= meteorsPerWave) {
            wave++;
            destroyedInWave = 0;
            meteorsPerWave = 10 + (wave - 1) * 2;
            waveBannerFrames = 100;
            if (wave % 3 == 0) {
                spawnMeteor(Meteor.Type.BOSS);
            }
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        long now = System.currentTimeMillis();
        for (Effects.Star star : stars) {
            star.update(HEIGHT);
        }

        if (state == State.PLAYING) {
            if (lastTickMillis > 0) {
                activePlayMillis += (now - lastTickMillis);
            }
            lastTickMillis = now;
            updateGame();
        } else {
            lastTickMillis = now;
        }

        repaint();
    }

    private void updateGame() {
        if (freezeFrames > 0) {
            freezeFrames--;
        }
        if (waveBannerFrames > 0) {
            waveBannerFrames--;
        }
        if (damageFlashFrames > 0) {
            damageFlashFrames--;
        }
        if (shakeFrames > 0) {
            shakeFrames--;
        }

        double speedMult = freezeFrames > 0 ? 0.35 : 1.0;

        // Spawn logic
        spawnCooldown--;
        int maxOnScreen = selectedDifficulty.computeMaxOnScreen(wave);
        if (spawnCooldown <= 0 && meteors.size() < maxOnScreen) {
            spawnMeteor(pickMeteorType());
            int minDelay = selectedDifficulty.computeMinSpawnDelay(wave);
            spawnCooldown = minDelay + random.nextInt(32);
        }

        // Update meteors
        Iterator<Meteor> mIt = meteors.iterator();
        while (mIt.hasNext()) {
            Meteor m = mIt.next();
            m.update(speedMult, WIDTH);

            if (m.getY() + m.getRadius() >= CITY_Y) {
                if (m == lockedMeteor) {
                    lockedMeteor = null;
                }
                int dmg = (m.getType() == Meteor.Type.BOSS) ? 2 : 1;
                hp = Math.max(0, hp - dmg);
                combo = 0;
                damageFlashFrames = 16;
                shakeFrames = 14;

                for (int i = 0; i < 20; i++) {
                    particles.add(new Effects.Particle(m.getX(), CITY_Y - 8, new Color(255, 80, 70), random, 2));
                }
                floatingTexts.add(new Effects.FloatingText(m.getX() - 25, CITY_Y - 28, "-" + dmg + " SHIELD", new Color(255, 95, 95)));

                mIt.remove();
                if (hp <= 0) {
                    triggerGameOver();
                    return;
                }
            }
        }

        // Update lasers
        Iterator<Effects.LaserBeam> lIt = lasers.iterator();
        while (lIt.hasNext()) {
            if (!lIt.next().update()) {
                lIt.remove();
            }
        }

        // Update particles
        Iterator<Effects.Particle> pIt = particles.iterator();
        while (pIt.hasNext()) {
            if (!pIt.next().update()) {
                pIt.remove();
            }
        }

        // Update floating text
        Iterator<Effects.FloatingText> fIt = floatingTexts.iterator();
        while (fIt.hasNext()) {
            if (!fIt.next().update()) {
                fIt.remove();
            }
        }
    }

    private Meteor.Type pickMeteorType() {
        double roll = random.nextDouble();
        if (roll < 0.10) {
            return Meteor.Type.FREEZE;
        } else if (wave >= 2 && roll < 0.28) {
            return Meteor.Type.FAST;
        }
        return Meteor.Type.NORMAL;
    }

    private void spawnMeteor(Meteor.Type type) {
        String word = wordBank.nextWord(wave, selectedDifficulty, type, meteors);
        double x = 80 + random.nextInt(WIDTH - 160);
        double y = -30;
        double vx = (random.nextDouble() - 0.5) * 0.45;
        double vy = selectedDifficulty.computeMeteorSpeed(wave, random.nextDouble());

        if (type == Meteor.Type.FAST) {
            vy *= 1.45;
        } else if (type == Meteor.Type.BOSS) {
            vy *= 0.62;
        }
        meteors.add(new Meteor(word, type, x, y, vx, vy, random));
    }

    private void triggerGameOver() {
        state = State.GAME_OVER;
        isNewRecord = highScoreManager.updateAndSave(selectedDifficulty, score, wave, getWpm());
    }

    private int getWpm() {
        if (activePlayMillis < 1000) {
            return 0;
        }
        double minutes = activePlayMillis / 60000.0;
        return (int) Math.round((correctKeys / 5.0) / minutes);
    }

    private int getAccuracy() {
        if (totalKeys == 0) {
            return 100;
        }
        return (int) Math.round((correctKeys * 100.0) / totalKeys);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // Apply subtle screen shake on impact
        if (shakeFrames > 0) {
            int dx = random.nextInt(9) - 4;
            int dy = random.nextInt(9) - 4;
            g2.translate(dx, dy);
        }

        // Background gradient
        GradientPaint sky = new GradientPaint(0, 0, new Color(8, 12, 26), 0, HEIGHT, new Color(20, 28, 52));
        g2.setPaint(sky);
        g2.fillRect(0, 0, WIDTH, HEIGHT);

        // Starfield
        for (Effects.Star star : stars) {
            star.draw(g2);
        }

        // Cryo freeze atmosphere tint
        if (freezeFrames > 0) {
            g2.setColor(new Color(70, 200, 255, 24));
            g2.fillRect(0, 0, WIDTH, HEIGHT);
        }

        drawCityAndTurret(g2);

        // Lasers
        for (Effects.LaserBeam laser : lasers) {
            laser.draw(g2);
        }

        // Meteors (draw non-locked first, locked on top)
        for (Meteor m : meteors) {
            if (m != lockedMeteor) {
                m.draw(g2, false, wordFont);
            }
        }
        if (lockedMeteor != null) {
            lockedMeteor.draw(g2, true, wordFont);
        }

        // Particles and floating text
        for (Effects.Particle p : particles) {
            p.draw(g2);
        }
        for (Effects.FloatingText ft : floatingTexts) {
            ft.draw(g2, floatFont);
        }

        // Red damage vignette
        if (damageFlashFrames > 0) {
            int alpha = Math.min(130, damageFlashFrames * 8);
            g2.setColor(new Color(255, 40, 40, alpha));
            g2.fillRect(0, 0, WIDTH, HEIGHT);
        }

        if (state == State.PLAYING || state == State.PAUSED) {
            drawHud(g2);
        }

        if (state == State.PLAYING && waveBannerFrames > 0) {
            drawWaveBanner(g2);
        }

        if (state == State.MENU) {
            drawMenuOverlay(g2);
        } else if (state == State.PAUSED) {
            drawPauseOverlay(g2);
        } else if (state == State.GAME_OVER) {
            drawGameOverOverlay(g2);
        }

        g2.dispose();
    }

    private void drawCityAndTurret(Graphics2D g2) {
        // Distant glowing horizon shield line
        Color shieldColor = hp > 2 ? new Color(72, 219, 251, 130) : new Color(255, 95, 95, 160);
        g2.setColor(shieldColor);
        g2.setStroke(new BasicStroke(2.5f));
        g2.drawLine(0, CITY_Y, WIDTH, CITY_Y);

        // City silhouettes
        for (int i = 0; i < buildingX.length; i++) {
            int bx = buildingX[i];
            int bw = buildingW[i];
            int bh = buildingH[i];
            int by = HEIGHT - bh;

            g2.setColor(new Color(16, 24, 42));
            g2.fillRect(bx, by, bw, bh);
            g2.setColor(new Color(38, 54, 84));
            g2.drawRect(bx, by, bw, bh);

            // Lit windows if shields remain
            if (hp > 0) {
                g2.setColor(hp > 1 ? new Color(255, 215, 110, 120) : new Color(255, 110, 80, 90));
                for (int wy = by + 6; wy < HEIGHT - 8; wy += 10) {
                    for (int wx = bx + 5; wx < bx + bw - 7; wx += 9) {
                        if ((wx + wy) % 3 != 0) {
                            g2.fillRect(wx, wy, 4, 5);
                        }
                    }
                }
            }
        }

        // Ground strip
        g2.setColor(new Color(12, 16, 30));
        g2.fillRect(0, HEIGHT - 12, WIDTH, 12);

        // Turret barrel
        int barrelLen = 30;
        int endX = TURRET_X + (int) Math.round(Math.cos(turretAngle) * barrelLen);
        int endY = TURRET_Y + (int) Math.round(Math.sin(turretAngle) * barrelLen);

        g2.setStroke(new BasicStroke(7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(new Color(70, 175, 230));
        g2.drawLine(TURRET_X, TURRET_Y, endX, endY);

        // Turret dome
        g2.setColor(new Color(35, 58, 92));
        g2.fillOval(TURRET_X - 20, TURRET_Y - 16, 40, 32);
        g2.setStroke(new BasicStroke(2f));
        g2.setColor(new Color(105, 255, 180));
        g2.drawOval(TURRET_X - 20, TURRET_Y - 16, 40, 32);
    }

    private void drawHud(Graphics2D g2) {
        // Top bar backdrop
        g2.setColor(new Color(10, 14, 26, 190));
        g2.fillRect(0, 0, WIDTH, 44);
        g2.setColor(new Color(60, 85, 130, 140));
        g2.drawLine(0, 44, WIDTH, 44);

        g2.setFont(hudFont);
        g2.setColor(Color.WHITE);
        g2.drawString("SCORE: " + score, 16, 28);

        g2.setColor(new Color(130, 220, 255));
        g2.drawString("WAVE: " + wave, 165, 28);

        g2.setColor(selectedDifficulty.getColor());
        g2.drawString(selectedDifficulty.getLabel(), 265, 28);

        int mult = Math.min(5, 1 + combo / 5);
        g2.setColor(combo >= 5 ? new Color(255, 205, 80) : new Color(180, 200, 225));
        g2.drawString("COMBO: " + combo + " (x" + mult + ")", 355, 28);

        g2.setColor(new Color(105, 255, 180));
        g2.drawString("WPM: " + getWpm() + " ACC: " + getAccuracy() + "%", 525, 28);

        // Shield bars on top right
        g2.setColor(Color.WHITE);
        g2.drawString("SHIELD", WIDTH - 205, 28);
        for (int i = 0; i < maxHp; i++) {
            int sx = WIDTH - 135 + i * 24;
            int sy = 14;
            if (i < hp) {
                g2.setColor(hp <= 2 ? new Color(255, 95, 95) : new Color(72, 219, 251));
                g2.fillRoundRect(sx, sy, 18, 16, 4, 4);
            } else {
                g2.setColor(new Color(45, 55, 75));
                g2.drawRoundRect(sx, sy, 18, 16, 4, 4);
            }
        }

        if (freezeFrames > 0) {
            g2.setFont(floatFont);
            g2.setColor(new Color(110, 235, 255));
            g2.drawString("CRYO FIELD ACTIVE", WIDTH / 2 - 70, 68);
        }
    }

    private void drawWaveBanner(Graphics2D g2) {
        float alpha = Math.min(1f, waveBannerFrames / 30f);
        g2.setFont(titleFont);
        String msg = (wave % 3 == 0) ? "WAVE " + wave + " - BOSS INCOMING!" : "WAVE " + wave;
        FontMetrics fm = g2.getFontMetrics();
        int x = (WIDTH - fm.stringWidth(msg)) / 2;
        int y = HEIGHT / 2 - 40;
        g2.setColor(new Color(255, 220, 110, (int) (alpha * 240)));
        g2.drawString(msg, x, y);
    }

    private Rectangle getDifficultyButtonRect(int index) {
        int btnW = 148;
        int btnH = 38;
        int gap = 18;
        int totalW = Difficulty.values().length * btnW + (Difficulty.values().length - 1) * gap;
        int startX = (WIDTH - totalW) / 2;
        return new Rectangle(startX + index * (btnW + gap), 160, btnW, btnH);
    }

    private void drawMenuOverlay(Graphics2D g2) {
        g2.setColor(new Color(8, 12, 24, 175));
        g2.fillRect(0, 0, WIDTH, HEIGHT);

        drawCenteredText(g2, "TYPING METEOR DEFENSE", titleFont, new Color(105, 255, 180), 95);
        drawCenteredText(g2, wordBank.getTotalWordCount() + " words across 4 tiers - speed & vocabulary scale each wave!", bodyFont, new Color(210, 225, 245), 132);

        // Difficulty selector buttons
        Difficulty[] diffs = Difficulty.values();
        g2.setFont(hudFont);
        for (int i = 0; i < diffs.length; i++) {
            Difficulty d = diffs[i];
            Rectangle r = getDifficultyButtonRect(i);
            boolean selected = (d == selectedDifficulty);

            g2.setColor(selected ? new Color(d.getColor().getRed(), d.getColor().getGreen(), d.getColor().getBlue(), 48) : new Color(18, 26, 48, 210));
            g2.fillRoundRect(r.x, r.y, r.width, r.height, 12, 12);

            g2.setStroke(new BasicStroke(selected ? 2.4f : 1.2f));
            g2.setColor(selected ? d.getColor() : new Color(80, 100, 140));
            g2.drawRoundRect(r.x, r.y, r.width, r.height, 12, 12);

            String btnText = "[" + (i + 1) + "] " + d.getLabel();
            FontMetrics fm = g2.getFontMetrics();
            int tx = r.x + (r.width - fm.stringWidth(btnText)) / 2;
            int ty = r.y + (r.height + fm.getAscent() - fm.getDescent()) / 2;
            g2.setColor(selected ? d.getColor() : new Color(185, 200, 225));
            g2.drawString(btnText, tx, ty);
        }

        String diffSummary = selectedDifficulty.getDescription()
                + "  (" + selectedDifficulty.getScoreMultiplier() + "x Score)";
        drawCenteredText(g2, diffSummary, bodyFont, selectedDifficulty.getColor(), 222);

        // Instructions & legend box
        int boxW = 640;
        int boxH = 198;
        int boxX = (WIDTH - boxW) / 2;
        int boxY = 242;
        g2.setColor(new Color(18, 26, 48, 230));
        g2.fillRoundRect(boxX, boxY, boxW, boxH, 16, 16);
        g2.setColor(new Color(72, 219, 251, 140));
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawRoundRect(boxX, boxY, boxW, boxH, 16, 16);

        int lx = boxX + 26;
        g2.setFont(hudFont);
        g2.setColor(new Color(255, 215, 110));
        g2.drawString("PLEASE READ THE INSTRUCTIONS BEFORE PLAYING:", lx, boxY + 28);

        g2.setFont(bodyFont);
        g2.setColor(new Color(255, 130, 100));
        g2.drawString("- Red Meteor: Standard threat", lx, boxY + 58);
        g2.setColor(new Color(255, 205, 80));
        g2.drawString("- Gold Comet: Fast word, bonus points", lx, boxY + 86);
        g2.setColor(new Color(72, 219, 251));
        g2.drawString("- Cryo Meteor: Slows all meteors for 3.5s", lx, boxY + 114);
        g2.setColor(new Color(214, 93, 255));
        g2.drawString("- Purple Boss: Heavy word every 3 waves (2 shield damage)", lx, boxY + 142);
        g2.setColor(new Color(180, 195, 220));
        g2.drawString("Controls: 1/2/3 or Click Difficulty | Type to fire | Backspace: Unlock | Esc: Pause", lx, boxY + 174);

        int best = highScoreManager.getBestScore(selectedDifficulty);
        if (best > 0) {
            String rec = selectedDifficulty.getLabel() + " RECORD - SCORE: " + best
                    + "   |   WAVE: " + highScoreManager.getBestWave(selectedDifficulty)
                    + "   |   WPM: " + highScoreManager.getBestWpm(selectedDifficulty);
            drawCenteredText(g2, rec, hudFont, new Color(255, 215, 110), 472);
        }

        drawCenteredText(g2, "Press ENTER or SPACE (or Click below) to Launch", subtitleFont, Color.WHITE, 524);
    }

    private Rectangle getPauseButtonRect(int index) {
        int btnW = 240;
        int btnH = 40;
        int gap = 14;
        int x = (WIDTH - btnW) / 2;
        int startY = HEIGHT / 2 - 10;
        return new Rectangle(x, startY + index * (btnH + gap), btnW, btnH);
    }

    private Rectangle getGameOverButtonRect(int index) {
        int btnW = 205;
        int btnH = 40;
        int gap = 22;
        int totalW = btnW * 2 + gap;
        int startX = (WIDTH - totalW) / 2;
        return new Rectangle(startX + index * (btnW + gap), 492, btnW, btnH);
    }

    private void drawButton(Graphics2D g2, Rectangle r, String label, Color accent) {
        g2.setColor(new Color(18, 26, 48, 230));
        g2.fillRoundRect(r.x, r.y, r.width, r.height, 12, 12);
        g2.setStroke(new BasicStroke(1.8f));
        g2.setColor(accent);
        g2.drawRoundRect(r.x, r.y, r.width, r.height, 12, 12);

        g2.setFont(hudFont);
        FontMetrics fm = g2.getFontMetrics();
        int tx = r.x + (r.width - fm.stringWidth(label)) / 2;
        int ty = r.y + (r.height + fm.getAscent() - fm.getDescent()) / 2;
        g2.setColor(Color.WHITE);
        g2.drawString(label, tx, ty);
    }

    private void drawPauseOverlay(Graphics2D g2) {
        g2.setColor(new Color(8, 12, 24, 190));
        g2.fillRect(0, 0, WIDTH, HEIGHT);

        drawCenteredText(g2, "PAUSED", titleFont, new Color(72, 219, 251), HEIGHT / 2 - 55);
        drawButton(g2, getPauseButtonRect(0), "Resume  [ESC / ENTER]", new Color(105, 255, 180));
        drawButton(g2, getPauseButtonRect(1), "Restart  [R]", new Color(255, 205, 80));
        drawButton(g2, getPauseButtonRect(2), "Main Menu  [M]", new Color(72, 219, 251));
    }

    private void drawGameOverOverlay(Graphics2D g2) {
        g2.setColor(new Color(10, 10, 20, 205));
        g2.fillRect(0, 0, WIDTH, HEIGHT);

        drawCenteredText(g2, "CITY SHIELDS DEPLETED", titleFont, new Color(255, 95, 95), 160);

        if (isNewRecord) {
            drawCenteredText(g2, "NEW HIGH SCORE RECORD!", subtitleFont, new Color(255, 215, 90), 204);
        }

        int boxW = 440;
        int boxH = 236;
        int boxX = (WIDTH - boxW) / 2;
        int boxY = 225;
        g2.setColor(new Color(20, 26, 46, 235));
        g2.fillRoundRect(boxX, boxY, boxW, boxH, 16, 16);
        g2.setColor(new Color(255, 95, 95, 160));
        g2.drawRoundRect(boxX, boxY, boxW, boxH, 16, 16);

        g2.setFont(hudFont);
        int sx = boxX + 42;
        g2.setColor(selectedDifficulty.getColor());
        g2.drawString("Difficulty:      " + selectedDifficulty.getLabel(), sx, boxY + 38);
        g2.setColor(Color.WHITE);
        g2.drawString("Final Score:     " + score, sx, boxY + 68);
        g2.drawString("Wave Reached:    " + wave, sx, boxY + 98);
        g2.drawString("Meteors Cleared: " + totalDestroyed, sx, boxY + 128);
        g2.drawString("Typing Speed:    " + getWpm() + " WPM (" + getAccuracy() + "% Acc)", sx, boxY + 158);
        g2.drawString("Max Combo:       " + maxCombo, sx, boxY + 188);
        g2.setColor(new Color(255, 215, 110));
        g2.drawString("Best (" + selectedDifficulty.getLabel() + "):   " + highScoreManager.getBestScore(selectedDifficulty), sx, boxY + 218);

        drawButton(g2, getGameOverButtonRect(0), "Restart  [ENTER / R]", new Color(105, 255, 180));
        drawButton(g2, getGameOverButtonRect(1), "Main Menu  [ESC / M]", new Color(72, 219, 251));
    }

    private void drawCenteredText(Graphics2D g2, String text, Font font, Color color, int y) {
        g2.setFont(font);
        g2.setColor(color);
        FontMetrics fm = g2.getFontMetrics();
        int x = (WIDTH - fm.stringWidth(text)) / 2;
        g2.drawString(text, x, y);
    }
}
