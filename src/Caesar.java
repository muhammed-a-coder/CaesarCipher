import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * A Caesar cipher: every letter is moved a fixed number of places along the
 * alphabet, and everything else is left exactly where it was.
 *
 * <p>The cipher itself is four lines of arithmetic. The interesting part of this
 * class is {@link #crack(String)}, which tries all 25 shifts and ranks them by
 * how much the result looks like English.
 */
public final class Caesar {

    private static final int LETTERS = 26;

    /** How often each letter appears in English text, as a percentage. */
    private static final double[] ENGLISH_FREQUENCY = {
        8.167, 1.492, 2.782, 4.253, 12.702, 2.228, 2.015, 6.094, 6.966, 0.153,
        0.772, 4.025, 2.406, 6.749, 7.507, 1.929, 0.095, 5.987, 6.327, 9.056,
        2.758, 0.978, 2.360, 0.150, 1.974, 0.074
    };

    /** The small words that show up in almost every English sentence. */
    private static final Set<String> COMMON_WORDS = new HashSet<String>(Arrays.asList(
        "the", "and", "of", "to", "in", "is", "it", "you", "that", "he", "was", "for",
        "on", "are", "with", "as", "his", "they", "at", "be", "this", "have", "from",
        "or", "had", "by", "not", "but", "what", "all", "were", "when", "we", "there",
        "can", "an", "your", "which", "their", "said", "if", "do", "will", "each",
        "about", "how", "up", "out", "them", "then", "she", "many", "some", "so",
        "these", "would", "other", "into", "has", "more", "her", "two", "like", "him",
        "see", "time", "could", "no", "make", "than", "been", "its", "who", "now",
        "people", "my", "over", "did", "down", "only", "way", "find", "use", "may",
        "little", "very", "after", "just", "where", "most", "know", "hello", "world"
    ));

    private Caesar() {
        // A helper class: there is nothing to construct.
    }

    /** Wraps any shift, however large or negative, into 0..25. */
    public static int normalizeShift(int shift) {
        int wrapped = shift % LETTERS;
        return wrapped < 0 ? wrapped + LETTERS : wrapped;
    }

    /** Encrypts by moving every letter forward by {@code shift} places. */
    public static String encrypt(String text, int shift) {
        return shiftLetters(text, normalizeShift(shift));
    }

    /** Decrypts by moving every letter back by {@code shift} places. */
    public static String decrypt(String text, int shift) {
        return shiftLetters(text, LETTERS - normalizeShift(shift));
    }

    /**
     * The whole cipher. Letters move and wrap; case is kept; anything that is
     * not a letter (spaces, punctuation, digits, accents) is copied through.
     */
    private static String shiftLetters(String text, int shift) {
        StringBuilder out = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c >= 'a' && c <= 'z') {
                out.append((char) ('a' + (c - 'a' + shift) % LETTERS));
            } else if (c >= 'A' && c <= 'Z') {
                out.append((char) ('A' + (c - 'A' + shift) % LETTERS));
            } else {
                out.append(c);
            }
        }
        return out.toString();
    }

    /**
     * How much a piece of text looks like English. Higher is better.
     *
     * <p>Two things are measured: how far the letter mix is from normal English
     * (the chi-square distance, which is a penalty) and how many common short
     * words appear (which is a bonus). The right shift usually wins on both.
     */
    public static double englishScore(String text) {
        String lower = text.toLowerCase();
        int[] counts = new int[LETTERS];
        int letters = 0;
        for (int i = 0; i < lower.length(); i++) {
            char c = lower.charAt(i);
            if (c >= 'a' && c <= 'z') {
                counts[c - 'a']++;
                letters++;
            }
        }
        if (letters == 0) {
            return -1000000.0;
        }

        double chiSquare = 0.0;
        for (int i = 0; i < LETTERS; i++) {
            double expected = ENGLISH_FREQUENCY[i] / 100.0 * letters;
            if (expected < 0.000001) {
                expected = 0.000001;
            }
            double difference = counts[i] - expected;
            chiSquare += difference * difference / expected;
        }
        double penalty = chiSquare / letters;

        double words = 0.0;
        for (String word : lower.split("[^a-z]+")) {
            if (!word.isEmpty() && COMMON_WORDS.contains(word)) {
                words += 1.0 + word.length() / 4.0;
            }
        }
        return words - penalty * 20.0;
    }

    /** One guess from the cracker: the shift used, the text it produced, its score. */
    public static final class Candidate {
        public final int shift;
        public final String text;
        public final double score;

        Candidate(int shift, String text, double score) {
            this.shift = shift;
            this.text = text;
            this.score = score;
        }
    }

    /**
     * Tries all 25 shifts (1 to 25) and returns them best guess first.
     *
     * <p>Shift 0 is not tried because it would just hand the text back.
     */
    public static List<Candidate> crack(String text) {
        List<Candidate> guesses = new ArrayList<Candidate>();
        for (int shift = 1; shift < LETTERS; shift++) {
            String guess = decrypt(text, shift);
            guesses.add(new Candidate(shift, guess, englishScore(guess)));
        }
        guesses.sort((a, b) -> Double.compare(b.score, a.score));
        return guesses;
    }
}
