import java.util.List;

/**
 * The command line for the cipher.
 *
 * <pre>
 *   java -cp out Main encrypt "Hello, World!" 3
 *   java -cp out Main decrypt "Khoor, Zruog!" 3
 *   java -cp out Main crack "Khoor, Zruog! Wkh txlfn eurzq ira..."
 * </pre>
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        if (args.length == 0) {
            printUsage();
            System.exit(2);
        }

        String mode = args[0].toLowerCase();
        if (mode.equals("encrypt") || mode.equals("decrypt")) {
            runShift(mode, args);
        } else if (mode.equals("crack")) {
            runCrack(args);
        } else if (mode.equals("help") || mode.equals("--help") || mode.equals("-h")) {
            printUsage();
        } else {
            System.err.println("Unknown mode: " + args[0]);
            printUsage();
            System.exit(2);
        }
    }

    private static void runShift(String mode, String[] args) {
        if (args.length < 3) {
            System.err.println("Give me the text and a shift, like: " + mode + " \"Hello\" 3");
            System.exit(2);
        }
        int shift;
        try {
            shift = Integer.parseInt(args[2].trim());
        } catch (NumberFormatException error) {
            System.err.println("The shift has to be a whole number, like 3 or -3. You gave: " + args[2]);
            System.exit(2);
            return;
        }
        String text = args[1];
        String result = mode.equals("encrypt") ? Caesar.encrypt(text, shift) : Caesar.decrypt(text, shift);
        System.out.println(result);
    }

    private static void runCrack(String[] args) {
        if (args.length < 2) {
            System.err.println("Give me some text to crack, like: crack \"Khoor, Zruog!\"");
            System.exit(2);
        }
        StringBuilder joined = new StringBuilder();
        for (int i = 1; i < args.length; i++) {
            if (i > 1) {
                joined.append(' ');
            }
            joined.append(args[i]);
        }

        List<Caesar.Candidate> guesses = Caesar.crack(joined.toString());
        System.out.println("Trying all 25 shifts, best guess first:");
        System.out.println();
        System.out.printf("%5s  %8s  %s%n", "shift", "score", "guess");
        for (int i = 0; i < guesses.size(); i++) {
            Caesar.Candidate guess = guesses.get(i);
            String mark = i == 0 ? "  <-- most likely" : "";
            System.out.printf("%5d  %+8.2f  %s%s%n", guess.shift, guess.score, shorten(guess.text, 64), mark);
        }
    }

    private static String shorten(String text, int limit) {
        String flat = text.replace("\n", " ");
        return flat.length() <= limit ? flat : flat.substring(0, limit - 3) + "...";
    }

    private static void printUsage() {
        System.out.println("Caesar cipher");
        System.out.println();
        System.out.println("  encrypt <text> <shift>   move every letter forward by shift places");
        System.out.println("  decrypt <text> <shift>   move every letter back by shift places");
        System.out.println("  crack <text>             try all 25 shifts and rank them by how English they look");
        System.out.println();
        System.out.println("A shift can be any whole number, including negative and bigger than 25:");
        System.out.println("it wraps around the alphabet.");
        System.out.println();
        System.out.println("Examples");
        System.out.println("  java -cp out Main encrypt \"Hello, World!\" 3");
        System.out.println("  java -cp out Main decrypt \"Khoor, Zruog!\" 3");
        System.out.println("  java -cp out Main crack \"Wkh txlfn eurzq ira mxpsv ryhu wkh odcb grj\"");
    }
}
