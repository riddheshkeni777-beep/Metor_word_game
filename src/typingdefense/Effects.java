package typingdefense;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.util.Random;

/**
 * Visual effects: turret laser beams, explosion particles, and floating text popups.
 */
public class Effects {

    public static class LaserBeam {
        private final double x1, y1, x2, y2;
        private final Color color;
        private int life;
        private final int maxLife;
        private final float width;

        public LaserBeam(double x1, double y1, double x2, double y2, Color color, int life, float width) {
            this.x1 = x1;
            this.y1 = y1;
            this.x2 = x2;
            this.y2 = y2;
            this.color = color;
            this.life = life;
            this.maxLife = life;
            this.width = width;
        }

        public boolean update() {
            life--;
            return life > 0;
        }

        public void draw(Graphics2D g2) {
            float alpha = Math.max(0f, Math.min(1f, (float) life / maxLife));
            g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), (int) (alpha * 220)));
            g2.setStroke(new BasicStroke(width * alpha, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine((int) x1, (int) y1, (int) x2, (int) y2);

            // Bright inner core
            g2.setColor(new Color(255, 255, 255, (int) (alpha * 240)));
            g2.setStroke(new BasicStroke(Math.max(1f, width * 0.4f * alpha)));
            g2.drawLine((int) x1, (int) y1, (int) x2, (int) y2);
        }
    }

    public static class Particle {
        private double x, y;
        private double vx, vy;
        private final Color color;
        private int life;
        private final int maxLife;
        private final int size;

        public Particle(double x, double y, Color color, Random random, int speedScale) {
            this.x = x;
            this.y = y;
            double angle = random.nextDouble() * Math.PI * 2;
            double speed = (1.0 + random.nextDouble() * 3.5) * speedScale;
            this.vx = Math.cos(angle) * speed;
            this.vy = Math.sin(angle) * speed;
            this.color = color;
            this.maxLife = 18 + random.nextInt(18);
            this.life = maxLife;
            this.size = 3 + random.nextInt(4);
        }

        public boolean update() {
            x += vx;
            y += vy;
            vx *= 0.95;
            vy *= 0.95;
            life--;
            return life > 0;
        }

        public void draw(Graphics2D g2) {
            float alpha = Math.max(0f, (float) life / maxLife);
            g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), (int) (alpha * 255)));
            g2.fillOval((int) x - size / 2, (int) y - size / 2, size, size);
        }
    }

    public static class FloatingText {
        private double x, y;
        private final String text;
        private final Color color;
        private int life;
        private final int maxLife;

        public FloatingText(double x, double y, String text, Color color) {
            this.x = x;
            this.y = y;
            this.text = text;
            this.color = color;
            this.maxLife = 45;
            this.life = maxLife;
        }

        public boolean update() {
            y -= 0.9;
            life--;
            return life > 0;
        }

        public void draw(Graphics2D g2, Font font) {
            float alpha = Math.max(0f, (float) life / maxLife);
            g2.setFont(font);
            g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), (int) (alpha * 255)));
            g2.drawString(text, (int) x, (int) y);
        }
    }

    public static class Star {
        private final int x;
        private double y;
        private final double speed;
        private final int size;
        private final int alpha;

        public Star(int width, int height, Random random) {
            this.x = random.nextInt(width);
            this.y = random.nextInt(height);
            this.speed = 0.2 + random.nextDouble() * 0.7;
            this.size = random.nextDouble() < 0.2 ? 2 : 1;
            this.alpha = 80 + random.nextInt(150);
        }

        public void update(int height) {
            y += speed;
            if (y >= height) {
                y = 0;
            }
        }

        public void draw(Graphics2D g2) {
            g2.setColor(new Color(220, 235, 255, alpha));
            g2.fillRect(x, (int) y, size, size);
        }
    }
}
