package typingdefense;

import java.awt.Color;

/**
 * Game difficulty presets controlling meteor speed, spawn pacing,
 * word complexity progression, and score multipliers.
 */
public enum Difficulty {
    EASY(
            "EASY",
            "Relaxed speed, starter words scaling gradually",
            new Color(105, 255, 180),
            0.65, 0.11, 0.35,
            105, 8, 38,
            4, 10,
            1.0
    ),
    MEDIUM(
            "MEDIUM",
            "Faster meteors, longer words & quicker waves",
            new Color(255, 205, 80),
            0.85, 0.14, 0.40,
            85, 8, 28,
            5, 12,
            1.25
    ),
    HARD(
            "HARD",
            "High velocity, complex vocabulary from wave 1",
            new Color(255, 95, 105),
            1.08, 0.17, 0.45,
            68, 7, 22,
            6, 14,
            1.5
    );

    private final String label;
    private final String description;
    private final Color color;
    private final double baseSpeed;
    private final double speedPerWave;
    private final double speedJitter;
    private final int baseSpawnDelay;
    private final int spawnDelayReductionPerWave;
    private final int minSpawnDelay;
    private final int baseMaxOnScreen;
    private final int maxOnScreenCap;
    private final double scoreMultiplier;

    Difficulty(
            String label,
            String description,
            Color color,
            double baseSpeed,
            double speedPerWave,
            double speedJitter,
            int baseSpawnDelay,
            int spawnDelayReductionPerWave,
            int minSpawnDelay,
            int baseMaxOnScreen,
            int maxOnScreenCap,
            double scoreMultiplier
    ) {
        this.label = label;
        this.description = description;
        this.color = color;
        this.baseSpeed = baseSpeed;
        this.speedPerWave = speedPerWave;
        this.speedJitter = speedJitter;
        this.baseSpawnDelay = baseSpawnDelay;
        this.spawnDelayReductionPerWave = spawnDelayReductionPerWave;
        this.minSpawnDelay = minSpawnDelay;
        this.baseMaxOnScreen = baseMaxOnScreen;
        this.maxOnScreenCap = maxOnScreenCap;
        this.scoreMultiplier = scoreMultiplier;
    }

    public String getLabel() {
        return label;
    }

    public String getDescription() {
        return description;
    }

    public Color getColor() {
        return color;
    }

    public double computeMeteorSpeed(int wave, double randomUnit) {
        return baseSpeed + (wave - 1) * speedPerWave + randomUnit * speedJitter;
    }

    public int computeMinSpawnDelay(int wave) {
        return Math.max(minSpawnDelay, baseSpawnDelay - wave * spawnDelayReductionPerWave);
    }

    public int computeMaxOnScreen(int wave) {
        return Math.min(maxOnScreenCap, baseMaxOnScreen + wave);
    }

    public double getScoreMultiplier() {
        return scoreMultiplier;
    }
}
