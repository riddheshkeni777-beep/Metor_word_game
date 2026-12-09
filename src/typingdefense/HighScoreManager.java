package typingdefense;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.EnumMap;
import java.util.Map;
import java.util.Properties;

/**
 * Persists best score, wave, and WPM per Difficulty to a local properties file.
 */
public class HighScoreManager {

    private static final String FILE_NAME = "typing_defense_records.properties";

    private final Map<Difficulty, Integer> bestScores = new EnumMap<Difficulty, Integer>(Difficulty.class);
    private final Map<Difficulty, Integer> bestWaves = new EnumMap<Difficulty, Integer>(Difficulty.class);
    private final Map<Difficulty, Integer> bestWpms = new EnumMap<Difficulty, Integer>(Difficulty.class);

    public HighScoreManager() {
        for (Difficulty d : Difficulty.values()) {
            bestScores.put(d, 0);
            bestWaves.put(d, 1);
            bestWpms.put(d, 0);
        }
        load();
    }

    public void load() {
        File file = new File(FILE_NAME);
        if (!file.exists()) {
            return;
        }
        Properties props = new Properties();
        FileInputStream in = null;
        try {
            in = new FileInputStream(file);
            props.load(in);
            for (Difficulty d : Difficulty.values()) {
                String prefix = d.name().toLowerCase() + ".";
                int score = parseIntOrDefault(props.getProperty(prefix + "bestScore"), -1);
                int wave = parseIntOrDefault(props.getProperty(prefix + "bestWave"), -1);
                int wpm = parseIntOrDefault(props.getProperty(prefix + "bestWpm"), -1);

                // Fallback to legacy unprefixed keys for EASY
                if (d == Difficulty.EASY && score < 0) {
                    score = parseIntOrDefault(props.getProperty("bestScore"), 0);
                    wave = parseIntOrDefault(props.getProperty("bestWave"), 1);
                    wpm = parseIntOrDefault(props.getProperty("bestWpm"), 0);
                }

                bestScores.put(d, Math.max(0, score));
                bestWaves.put(d, Math.max(1, wave));
                bestWpms.put(d, Math.max(0, wpm));
            }
        } catch (IOException ignored) {
            // Keep defaults if file cannot be read
        } finally {
            if (in != null) {
                try {
                    in.close();
                } catch (IOException ignored) {
                }
            }
        }
    }

    public boolean updateAndSave(Difficulty difficulty, int score, int wave, int wpm) {
        boolean newRecord = false;
        if (score > getBestScore(difficulty)) {
            bestScores.put(difficulty, score);
            newRecord = true;
        }
        if (wave > getBestWave(difficulty)) {
            bestWaves.put(difficulty, wave);
        }
        if (wpm > getBestWpm(difficulty)) {
            bestWpms.put(difficulty, wpm);
        }

        Properties props = new Properties();
        for (Difficulty d : Difficulty.values()) {
            String prefix = d.name().toLowerCase() + ".";
            props.setProperty(prefix + "bestScore", String.valueOf(getBestScore(d)));
            props.setProperty(prefix + "bestWave", String.valueOf(getBestWave(d)));
            props.setProperty(prefix + "bestWpm", String.valueOf(getBestWpm(d)));
        }

        FileOutputStream out = null;
        try {
            out = new FileOutputStream(FILE_NAME);
            props.store(out, "Typing Meteor Defense Records");
        } catch (IOException ignored) {
            // Non-fatal if disk write fails
        } finally {
            if (out != null) {
                try {
                    out.close();
                } catch (IOException ignored) {
                }
            }
        }
        return newRecord;
    }

    private int parseIntOrDefault(String value, int fallback) {
        if (value == null) {
            return fallback;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    public int getBestScore(Difficulty difficulty) {
        return bestScores.get(difficulty);
    }

    public int getBestWave(Difficulty difficulty) {
        return bestWaves.get(difficulty);
    }

    public int getBestWpm(Difficulty difficulty) {
        return bestWpms.get(difficulty);
    }
}
