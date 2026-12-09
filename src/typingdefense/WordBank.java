package typingdefense;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Provides broad, tiered word lists and smart word selection that scales
 * complexity with both Difficulty and Wave while avoiding active collisions.
 */
public class WordBank {

    // Tier 1: Short, common 3-5 letter words across space, tech, nature, and action
    private static final List<String> EASY_WORDS = Arrays.asList(
            "star", "moon", "mars", "void", "nova", "beam", "code", "java",
            "byte", "loop", "fire", "rock", "dust", "glow", "warp", "ship",
            "crew", "fuel", "core", "ring", "zoom", "bolt", "dash", "wave",
            "wind", "sky", "sun", "ray", "ion", "orb", "gem", "key",
            "map", "net", "cpu", "ram", "bit", "hex", "arc", "jet",
            "wing", "tail", "hull", "dock", "base", "scan", "ping", "echo",
            "atom", "axis", "blur", "burn", "calm", "chip", "claw", "coil",
            "cold", "cone", "data", "dawn", "deep", "disk", "dome", "drop",
            "dusk", "edge", "epic", "exit", "fast", "flux", "foam", "fog",
            "gear", "grid", "gust", "halo", "haze", "heat", "helm", "hint",
            "hold", "hope", "hunt", "iron", "jade", "jump", "keen", "kick",
            "kite", "lamp", "land", "lane", "lava", "leaf", "leap", "lens",
            "lift", "line", "link", "lock", "loft", "luck", "lure", "lynx",
            "mask", "mass", "maze", "melt", "mesh", "mind", "mint", "mist",
            "mode", "moss", "move", "myth", "neon", "node", "noon", "note",
            "oath", "onyx", "open", "oval", "pace", "pack", "path", "peak",
            "pier", "pike", "plan", "play", "plot", "plum", "plus", "pole",
            "port", "puff", "pull", "pump", "pure", "push", "quad", "race",
            "rack", "rail", "rain", "ramp", "rank", "rare", "rate", "reed",
            "reef", "rift", "rise", "road", "roam", "roar", "rope", "ruby",
            "rush", "rust", "safe", "sage", "sail", "salt", "sand", "save",
            "seal", "seed", "seek", "shot", "shut", "side", "sign", "silk",
            "silo", "sink", "site", "size", "skip", "slam", "slip", "slot",
            "slow", "snap", "snow", "soar", "soft", "soil", "solo", "song",
            "sort", "soul", "spin", "spot", "spur", "stab", "stay", "stem",
            "step", "stir", "stop", "suit", "surf", "swap", "swim", "sync",
            "tack", "tale", "tank", "tape", "task", "team", "tech", "term",
            "test", "text", "tide", "tile", "time", "tiny", "tone", "tool",
            "torn", "tour", "trap", "tray", "tree", "trek", "trim", "trip",
            "true", "tube", "tune", "turf", "turn", "twig", "twin", "type",
            "unit", "urge", "user", "vane", "vast", "veil", "vein", "vent",
            "verb", "vest", "vibe", "view", "vine", "volt", "vote", "wade",
            "wake", "walk", "wall", "wand", "ward", "warm", "warn", "wasp",
            "web", "weld", "well", "west", "whip", "wide", "wild", "will",
            "wipe", "wire", "wise", "wish", "wolf", "wood", "wool", "word",
            "work", "worm", "wrap", "yard", "year", "yell", "zero", "zinc",
            "zone"
    );

    // Tier 2: 6-8 letter words with moderate letter patterns
    private static final List<String> MEDIUM_WORDS = Arrays.asList(
            "meteor", "planet", "galaxy", "nebula", "cosmos", "rocket", "launch",
            "shield", "turret", "photon", "plasma", "pulsar", "quasar", "zenith",
            "orbit", "crater", "impact", "thrust", "vector", "matrix", "stream",
            "socket", "thread", "object", "method", "import", "string", "syntax",
            "binary", "cipher", "beacon", "signal", "sensor", "module", "engine",
            "fusion", "cobalt", "quartz", "prism", "shadow", "tunnel", "bridge",
            "horizon", "eclipse", "gravity", "aurora", "comet", "capsule",
            "airlock", "alchemy", "android", "antenna", "archive", "arsenal",
            "balance", "ballast", "barrier", "battery", "blaster", "blizzard",
            "booster", "boulder", "bracket", "breaker", "burner", "caliber",
            "canyon", "carbon", "cascade", "catalyst", "caution", "chamber",
            "channel", "charger", "circuit", "cluster", "cockpit", "collide",
            "command", "compass", "compile", "conduit", "console", "control",
            "convoy", "corridor", "crystal", "current", "cyclone", "decimal",
            "decoder", "defense", "density", "deploy", "destroy", "diamond",
            "digital", "display", "dynamic", "element", "emerald", "emitter",
            "encoder", "energy", "entropy", "equator", "escapee", "exhaust",
            "factory", "falcon", "fission", "flanker", "flicker", "forward",
            "foundry", "freight", "freezer", "fulcrum", "furnace", "gateway",
            "genesis", "glacier", "glimmer", "goliath", "granite", "griffin",
            "habitat", "halcyon", "harpoon", "harvest", "hazard", "helium",
            "ignite", "impulse", "inbound", "inertia", "inferno", "isotope",
            "javelin", "journey", "kinetic", "krypton", "lantern", "lattice",
            "lighter", "lightning", "magenta", "magnet", "mercury", "mirage",
            "missile", "mission", "monitor", "monolith", "monsoon", "neutron",
            "network", "nitrogen", "nomadic", "nucleus", "obscure", "obsidian",
            "octane", "odyssey", "officer", "optical", "orbital", "outpost",
            "overrun", "oxygen", "package", "paradox", "pattern", "payload",
            "pendulum", "phantom", "phoenix", "pioneer", "pixel", "polymer",
            "portal", "powerup", "precise", "predict", "primary", "process",
            "program", "project", "proton", "protocol", "pursuit", "pylon",
            "quantum", "radiant", "reactor", "rebound", "reflect", "release",
            "remnant", "replica", "resolve", "restart", "reticle", "reverse",
            "rhythm", "riptide", "rupture", "salvo", "scanner", "scatter",
            "science", "scooter", "segment", "seismic", "sentinel", "sequent",
            "shatter", "shuttle", "silence", "silicon", "skyline", "soldier",
            "solstice", "sonic", "sparkle", "spectra", "spindle", "station",
            "stealth", "stellar", "storage", "striker", "subzero", "summit",
            "surface", "surplus", "sustain", "switch", "tactics", "tangent",
            "target", "tempest", "tension", "terrain", "thermal", "thunder",
            "titanic", "torpedo", "tracker", "transit", "trigger", "trinity",
            "triumph", "turbine", "typhoon", "upgrade", "uranium", "vacuum",
            "valiant", "vanguard", "variant", "velocity", "venture", "vertex",
            "vortex", "voyager", "warhead", "warrior", "weather", "whirlpool",
            "whisper", "wildfire", "wingman", "zircon"
    );

    // Tier 3: 9-12 letter words
    private static final List<String> HARD_WORDS = Arrays.asList(
            "asteroid", "supernova", "hyperdrive", "starlight", "trajectory",
            "atmosphere", "blackhole", "constellation", "magnetosphere",
            "singularity", "telemetry", "algorithm", "polymorphism",
            "encapsulation", "inheritance", "interface", "constructor",
            "exception", "concurrency", "compilation", "acceleration",
            "stratosphere", "interstellar", "photonburst", "deflector",
            "cybernetic", "overdrive", "forcefield", "spectrograph", "cataclysm",
            "afterburner", "antimatter", "artillery", "astrophysics", "automation",
            "avalanche", "barricade", "battleship", "benchmark", "blacksmith",
            "blueprint", "bombardment", "calibration", "camouflage", "capacitor",
            "catapult", "celestial", "centrifuge", "chronicle", "collision",
            "commander", "compression", "coordinate", "countdown", "crossfire",
            "cryogenic", "darkmatter", "decryption", "detonation", "dimension",
            "directive", "disruption", "divergence", "dominator", "earthquake",
            "efficiency", "electricity", "emergency", "encryption", "endurance",
            "equilibrium", "evacuation", "evolution", "exosphere", "expedition",
            "explosion", "extraction", "fibonacci", "firepower", "firestorm",
            "flamethrower", "frequency", "frontline", "generation", "geothermal",
            "glaciation", "gravitation", "gyroscope", "heliosphere", "hemisphere",
            "holography", "hydrocarbon", "hypersonic", "illuminate", "implosion",
            "incursion", "induction", "infinitude", "infrastructure", "innovation",
            "instrument", "integration", "interceptor", "ionosphere", "kaleidoscope",
            "kilowatt", "labyrinth", "lightspeed", "lithosphere", "logarithm",
            "luminance", "machinery", "magnetism", "mainframe", "malfunction",
            "maneuver", "mechanism", "megahertz", "mesosphere", "metallurgy",
            "meteorite", "microchip", "microwave", "millennium", "momentum",
            "moonlight", "navigation", "nightfall", "nightmare", "nightvision",
            "observatory", "onslaught", "oscillator", "overcharge", "overload",
            "parabolic", "parameter", "particle", "pathfinder", "pendulums",
            "perimeter", "perpetual", "perturbation", "planetoid", "polarization",
            "precision", "prediction", "projection", "propulsion", "protection",
            "prototype", "proximity", "radiation", "radiowave", "railgun",
            "randomizer", "refraction", "regulation", "relativity", "resistance",
            "resonance", "resonator", "retaliate", "satellite", "scavenger",
            "schematic", "semiconductor", "shockwave", "simulator", "solarflare",
            "spacecraft", "spacewalk", "stabilizer", "starboard", "starfield",
            "subroutine", "substation", "supergiant", "suppression", "surveillance",
            "synchrony", "synthesis", "tachyon", "targeting", "technology",
            "tectonics", "telescope", "temperature", "terminator", "thermostat",
            "threshold", "thunderbolt", "timekeeper", "transceiver", "transform",
            "transistor", "transmission", "transmitter", "turbulence", "ultraviolet",
            "underworld", "ventilation", "vibration", "visualizer", "wavelength",
            "weathering", "whirlwind", "wormhole"
    );

    // Tier 4: Long, complex 12+ letter words for high waves and Hard difficulty
    private static final List<String> EXPERT_WORDS = Arrays.asList(
            "astrophotography", "bioluminescence", "chronometer", "countermeasure",
            "crystallization", "deceleration", "decompression", "electromagnetic",
            "extraterrestrial", "fragmentation", "geostationary", "gravitational",
            "hypervelocity", "initialization", "intercontinental", "interplanetary",
            "microprocessor", "multithreading", "nanotechnology", "neuroscience",
            "nucleosynthesis", "oscilloscope", "parallelism", "photosphere",
            "quantummechanics", "radiotelescope", "reconnaissance", "reconstruction",
            "recalibration", "serialization", "supercomputer", "superconductor",
            "synchronization", "telecommunication", "terraformer", "thermodynamics",
            "transcendence", "triangulation", "troubleshooting", "unbreakable",
            "virtualization", "acknowledgement", "astromech", "centrifugal",
            "circumference", "configuration", "disintegration", "documentation",
            "encapsulations", "establishment", "experimentation", "implementation",
            "incompatibility", "instrumentation", "interpretability", "magnetometer",
            "mathematician", "observational", "photomultiplier", "piezoelectric",
            "reconfiguration", "spectrometer", "standardization", "teleoperation",
            "unstoppable"
    );

    private final Random random = new Random();

    /**
     * Picks a word matching the current Difficulty, wave progression, and meteor type,
     * prioritizing unique words and unique starting letters among active meteors.
     */
    public String nextWord(int wave, Difficulty difficulty, Meteor.Type type, List<Meteor> activeMeteors) {
        List<String> pool = getPoolFor(wave, difficulty, type);

        Set<String> activeWords = new HashSet<String>();
        Set<Character> activeFirstLetters = new HashSet<Character>();
        for (Meteor m : activeMeteors) {
            activeWords.add(m.getWord());
            if (!m.getWord().isEmpty()) {
                activeFirstLetters.add(m.getWord().charAt(0));
            }
        }

        List<String> ideal = new ArrayList<String>();
        List<String> fallback = new ArrayList<String>();

        for (String w : pool) {
            if (!activeWords.contains(w)) {
                fallback.add(w);
                if (!activeFirstLetters.contains(w.charAt(0))) {
                    ideal.add(w);
                }
            }
        }

        if (!ideal.isEmpty()) {
            return ideal.get(random.nextInt(ideal.size()));
        }
        if (!fallback.isEmpty()) {
            return fallback.get(random.nextInt(fallback.size()));
        }
        return pool.get(random.nextInt(pool.size()));
    }

    private List<String> getPoolFor(int wave, Difficulty difficulty, Meteor.Type type) {
        double roll = random.nextDouble();

        if (type == Meteor.Type.FAST) {
            if (difficulty == Difficulty.HARD && wave >= 3) {
                return roll < 0.55 ? MEDIUM_WORDS : EASY_WORDS;
            }
            return EASY_WORDS;
        }

        if (type == Meteor.Type.BOSS) {
            if (difficulty == Difficulty.HARD || (difficulty == Difficulty.MEDIUM && wave >= 6) || wave >= 9) {
                return EXPERT_WORDS;
            }
            return HARD_WORDS;
        }

        if (difficulty == Difficulty.EASY) {
            // Preserves original Easy curve, adding Expert words only in deep waves
            if (wave <= 2) {
                return roll < 0.75 ? EASY_WORDS : MEDIUM_WORDS;
            } else if (wave <= 5) {
                if (roll < 0.30) {
                    return EASY_WORDS;
                } else if (roll < 0.85) {
                    return MEDIUM_WORDS;
                } else {
                    return HARD_WORDS;
                }
            } else if (wave <= 8) {
                if (roll < 0.45) {
                    return MEDIUM_WORDS;
                } else {
                    return HARD_WORDS;
                }
            } else {
                if (roll < 0.30) {
                    return MEDIUM_WORDS;
                } else if (roll < 0.80) {
                    return HARD_WORDS;
                } else {
                    return EXPERT_WORDS;
                }
            }
        } else if (difficulty == Difficulty.MEDIUM) {
            if (wave <= 2) {
                if (roll < 0.30) {
                    return EASY_WORDS;
                } else if (roll < 0.85) {
                    return MEDIUM_WORDS;
                } else {
                    return HARD_WORDS;
                }
            } else if (wave <= 5) {
                if (roll < 0.50) {
                    return MEDIUM_WORDS;
                } else if (roll < 0.90) {
                    return HARD_WORDS;
                } else {
                    return EXPERT_WORDS;
                }
            } else {
                if (roll < 0.25) {
                    return MEDIUM_WORDS;
                } else if (roll < 0.70) {
                    return HARD_WORDS;
                } else {
                    return EXPERT_WORDS;
                }
            }
        } else {
            // Difficulty.HARD
            if (wave <= 2) {
                if (roll < 0.45) {
                    return MEDIUM_WORDS;
                } else if (roll < 0.90) {
                    return HARD_WORDS;
                } else {
                    return EXPERT_WORDS;
                }
            } else if (wave <= 5) {
                if (roll < 0.20) {
                    return MEDIUM_WORDS;
                } else if (roll < 0.70) {
                    return HARD_WORDS;
                } else {
                    return EXPERT_WORDS;
                }
            } else {
                return roll < 0.45 ? HARD_WORDS : EXPERT_WORDS;
            }
        }
    }

    public int getTotalWordCount() {
        return EASY_WORDS.size() + MEDIUM_WORDS.size() + HARD_WORDS.size() + EXPERT_WORDS.size();
    }
}
