package typingdefense;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.util.Random;

/**
 * Represents a falling meteor carrying a target word.
 */
public class Meteor {

    public enum Type {
        NORMAL,
        FAST,
        FREEZE,
        BOSS
    }

    private final String word;
    private final Type type;
    private double x;
    private double y;
    private final double vx;
    private final double baseVy;
    private final int radius;
    private int typedIndex;
    private double rotation;
    private final double rotationSpeed;
    private final double[] shapeOffsets;
    private int hitFlashFrames;

    public Meteor(String word, Type type, double x, double y, double vx, double baseVy, Random random) {
        this.word = word;
        this.type = type;
        this.x = x;
        this.y = y;
        this.vx = vx;
        this.baseVy = baseVy;
        this.typedIndex = 0;
        this.rotation = random.nextDouble() * Math.PI * 2;
        this.rotationSpeed = (random.nextDouble() - 0.5) * 0.04;

        switch (type) {
            case FAST:
                this.radius = 18;
                break;
            case FREEZE:
                this.radius = 23;
                break;
            case BOSS:
                this.radius = 36;
                break;
            default:
                this.radius = 24;
                break;
        }

        int vertices = 10;
        this.shapeOffsets = new double[vertices];
        for (int i = 0; i < vertices; i++) {
            this.shapeOffsets[i] = 0.78 + random.nextDouble() * 0.34;
        }
    }

    public void update(double speedMultiplier, int panelWidth) {
        x += vx * speedMultiplier;
        y += baseVy * speedMultiplier;
        rotation += rotationSpeed * speedMultiplier;

        // Gently bounce off side walls so words stay readable on screen
        if (x < radius + 30 && vx < 0) {
            x = radius + 30;
        } else if (x > panelWidth - radius - 30 && vx > 0) {
            x = panelWidth - radius - 30;
        }

        if (hitFlashFrames > 0) {
            hitFlashFrames--;
        }
    }

    public boolean matchesNextChar(char ch) {
        return typedIndex < word.length() && word.charAt(typedIndex) == ch;
    }

    public void advanceTyped() {
        if (typedIndex < word.length()) {
            typedIndex++;
            hitFlashFrames = 5;
        }
    }

    public void resetTyped() {
        typedIndex = 0;
    }

    public boolean isDestroyed() {
        return typedIndex >= word.length();
    }

    public String getWord() {
        return word;
    }

    public Type getType() {
        return type;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public int getRadius() {
        return radius;
    }

    public int getTypedIndex() {
        return typedIndex;
    }

    public Color getPrimaryColor() {
        switch (type) {
            case FAST:
                return new Color(255, 196, 61);
            case FREEZE:
                return new Color(72, 219, 251);
            case BOSS:
                return new Color(214, 93, 255);
            default:
                return new Color(255, 107, 74);
        }
    }

    public void draw(Graphics2D g2, boolean isLocked, Font wordFont) {
        int cx = (int) Math.round(x);
        int cy = (int) Math.round(y);

        // Outer glow
        Color glowColor = getPrimaryColor();
        g2.setColor(new Color(glowColor.getRed(), glowColor.getGreen(), glowColor.getBlue(), isLocked ? 90 : 45));
        int glowRadius = radius + (isLocked ? 12 : 6);
        g2.fillOval(cx - glowRadius, cy - glowRadius, glowRadius * 2, glowRadius * 2);

        // Craggy rock polygon
        Polygon poly = new Polygon();
        for (int i = 0; i < shapeOffsets.length; i++) {
            double angle = rotation + (Math.PI * 2 * i) / shapeOffsets.length;
            double r = radius * shapeOffsets[i];
            int px = cx + (int) Math.round(Math.cos(angle) * r);
            int py = cy + (int) Math.round(Math.sin(angle) * r);
            poly.addPoint(px, py);
        }

        if (hitFlashFrames > 0) {
            g2.setColor(Color.WHITE);
        } else {
            g2.setColor(getBodyColor());
        }
        g2.fillPolygon(poly);

        g2.setStroke(new BasicStroke(isLocked ? 2.6f : 1.6f));
        g2.setColor(isLocked ? Color.WHITE : glowColor);
        g2.drawPolygon(poly);

        // Target reticle when locked
        if (isLocked) {
            g2.setColor(new Color(105, 255, 180));
            g2.setStroke(new BasicStroke(2f));
            int ring = radius + 8;
            g2.drawOval(cx - ring, cy - ring, ring * 2, ring * 2);
        }

        drawWordLabel(g2, cx, cy, isLocked, wordFont);
    }

    private Color getBodyColor() {
        switch (type) {
            case FAST:
                return new Color(138, 86, 24);
            case FREEZE:
                return new Color(27, 94, 130);
            case BOSS:
                return new Color(92, 34, 128);
            default:
                return new Color(110, 48, 42);
        }
    }

    private void drawWordLabel(Graphics2D g2, int cx, int cy, boolean isLocked, Font wordFont) {
        g2.setFont(wordFont);
        FontMetrics fm = g2.getFontMetrics();
        int textWidth = fm.stringWidth(word);
        int textHeight = fm.getHeight();
        int padX = 8;
        int padY = 4;

        int boxW = textWidth + padX * 2;
        int boxH = textHeight + padY;
        int boxX = cx - boxW / 2;
        int boxY = cy + radius + 8;

        // Pill background
        g2.setColor(isLocked ? new Color(15, 32, 48, 235) : new Color(14, 18, 30, 210));
        g2.fillRoundRect(boxX, boxY, boxW, boxH, 10, 10);

        g2.setStroke(new BasicStroke(isLocked ? 1.8f : 1.0f));
        g2.setColor(isLocked ? new Color(105, 255, 180) : new Color(90, 110, 150, 160));
        g2.drawRoundRect(boxX, boxY, boxW, boxH, 10, 10);

        String typedPart = word.substring(0, typedIndex);
        String remainingPart = word.substring(typedIndex);

        int textX = boxX + padX;
        int textY = boxY + fm.getAscent() + 2;

        if (!typedPart.isEmpty()) {
            g2.setColor(new Color(105, 255, 180));
            g2.drawString(typedPart, textX, textY);
            textX += fm.stringWidth(typedPart);
        }

        g2.setColor(type == Type.FREEZE ? new Color(170, 240, 255) : Color.WHITE);
        g2.drawString(remainingPart, textX, textY);
    }
}
