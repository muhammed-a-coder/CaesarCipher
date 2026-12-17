import java.util.List;

/**
 * Tests for the cipher, with no test library at all.
 *
 * <p>Run them with:
 * <pre>
 *   javac -d out src/Caesar.java test/CaesarTest.java
 *   java -cp out CaesarTest
 * </pre>
 * Every check prints a line, and the program exits with 1 if anything failed,
 * so it works in a script or in CI without any dependency.
 */
public final class CaesarTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        // The cipher itself.
        check("encrypts a known sentence", "Khoor, Zruog!", Caesar.encrypt("Hello, World!", 3));
        check("decrypts it back", "Hello, World!", Caesar.decrypt("Khoor, Zruog!", 3));
        check("wraps forward past z", "abc", Caesar.encrypt("xyz", 3));
        check("wraps backward past a", "xyz", Caesar.encrypt("abc", -3));
        check("a shift of 26 changes nothing", "Hello", Caesar.encrypt("Hello", 26));
        check("a shift of 52 changes nothing", "Hello", Caesar.encrypt("Hello", 52));
        check("a shift of -26 changes nothing", "Hello", Caesar.encrypt("Hello", -26));
        check("a shift bigger than the alphabet wraps", "Khoor", Caesar.encrypt("Hello", 29));
        check("keeps the case of every letter", "IFMMP ifmmp", Caesar.encrypt("HELLO hello", 1));
        check("leaves punctuation and digits alone", "Jk, 42! (vguv)?", Caesar.encrypt("Hi, 42! (test)?", 2));
        check("leaves accents and other scripts alone", "dbgé 日本語", Caesar.encrypt("café 日本語", 1));
        check("handles an empty string", "", Caesar.encrypt("", 5));
        check("decrypt and encrypt undo each other", "The quick brown fox jumps over the lazy dog.",
                Caesar.decrypt(Caesar.encrypt("The quick brown fox jumps over the lazy dog.", 7), 7));

        // Shifts.
        check("normalizes 27 to 1", 1, Caesar.normalizeShift(27));
        check("normalizes -1 to 25", 25, Caesar.normalizeShift(-1));
        check("normalizes 100 to 22", 22, Caesar.normalizeShift(100));
        check("normalizes -100 to 4", 4, Caesar.normalizeShift(-100));
        check("normalizes 0 to 0", 0, Caesar.normalizeShift(0));

        // Scoring.
        String english = "The quick brown fox jumps over the lazy dog";
        String noise = "Qwrtp zxcvb nmjhg fdskl poiu ytre";
        check("English scores higher than noise", true,
                Caesar.englishScore(english) > Caesar.englishScore(noise));
        check("text with no letters scores very low", true, Caesar.englishScore("12345 !!!") < -999999);

        // Cracking.
        String secret = "The quick brown fox jumps over the lazy dog";
        String scrambled = Caesar.encrypt(secret, 3);
        List<Caesar.Candidate> guesses = Caesar.crack(scrambled);
        check("crack tries 25 shifts", 25, guesses.size());
        check("crack finds the right shift", 3, guesses.get(0).shift);
        check("crack returns the plain text", secret, guesses.get(0).text);
        check("the ranking is best first", true, isSorted(guesses));

        String otherSecret = "Meet me at the library at seven and bring the book";
        String otherScrambled = Caesar.encrypt(otherSecret, 11);
        check("crack works for a different shift", 11, Caesar.crack(otherScrambled).get(0).shift);

        System.out.println();
        System.out.println(passed + " passed, " + failed + " failed");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static boolean isSorted(List<Caesar.Candidate> guesses) {
        for (int i = 1; i < guesses.size(); i++) {
            if (guesses.get(i - 1).score < guesses.get(i).score) {
                return false;
            }
        }
        return true;
    }

    private static void check(String name, Object expected, Object actual) {
        boolean ok = expected.equals(actual);
        if (ok) {
            passed++;
            System.out.println("  ok    " + name);
        } else {
            failed++;
            System.out.println("  FAIL  " + name);
            System.out.println("        expected: " + expected);
            System.out.println("        actual:   " + actual);
        }
    }
}
