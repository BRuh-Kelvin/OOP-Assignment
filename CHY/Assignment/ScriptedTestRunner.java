package CHY.Assignment;

import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Scripted test runner for the Water Usage Tracker (CHY - Output and Testing).
 *
 * Purpose:
 *   Runs the real menu program (MainNew.WaterTrackerApp) with a prepared list of
 *   user inputs, so every test scenario can be repeated with exactly the same inputs.
 *
 * How it works:
 *   - The test inputs are read from a text file (one input per line).
 *   - System.in is replaced by EchoingInput, which hands the program ONE line at a
 *     time and prints that line to the console, exactly as if a user had typed it.
 *   - The program itself is not changed; it still reads input with its own Scanner.
 *
 * How to run (IntelliJ):
 *   Choose a run configuration "CHY Test 1/2/3 ..." at the top, then click Run.
 *   Program argument = path of the input file, e.g. CHY/test-inputs/test1_normal_use.txt
 *
 * Expected output:
 *   The normal console output of the app, with each scripted input shown after its prompt.
 *
 * Key considerations:
 *   - Records must be dated in the current month, so the dates in the input files
 *     (December 2026) must be updated if the tests are run in a different month.
 *   - If the input file runs out before the program exits, the Scanner throws
 *     NoSuchElementException and the run stops; every input file ends with option 10 (Exit).
 */
public class ScriptedTestRunner {

    public static void main(String[] args) throws IOException {
        if (args.length == 0) {
            System.out.println("Usage: ScriptedTestRunner <input file>");
            return;
        }
        byte[] script = Files.readAllBytes(Path.of(args[0]));
        System.out.println(">>> Scripted test run using inputs from: " + args[0]);
        System.out.println(">>> (Inputs read from the file are shown after each prompt.)");
        System.out.println();

        System.setIn(new EchoingInput(script, System.out));
        MainNew.WaterTrackerApp.main(new String[0]);
    }

    /**
     * InputStream that gives the program one line per read and echoes it to the console.
     * available() returns 0 so the Scanner only asks for the next line when it needs it,
     * which keeps every echoed input next to the prompt that asked for it.
     */
    private static class EchoingInput extends InputStream {
        private final byte[] data;
        private final PrintStream echo;
        private int position = 0;

        EchoingInput(byte[] data, PrintStream echo) {
            this.data = data;
            this.echo = echo;
        }

        @Override
        public int read() {
            byte[] one = new byte[1];
            int n = read(one, 0, 1);
            return n == -1 ? -1 : (one[0] & 0xFF);
        }

        @Override
        public int read(byte[] buffer, int offset, int length) {
            if (position >= data.length) {
                return -1; // end of the script
            }
            // Hand over bytes up to and including the next newline (one input line)
            int count = 0;
            while (count < length && position < data.length) {
                byte b = data[position++];
                buffer[offset + count++] = b;
                if (b == '\n') {
                    break;
                }
            }
            // Show the "typed" input on the console (skip Windows \r)
            for (int i = 0; i < count; i++) {
                if (buffer[offset + i] != '\r') {
                    echo.write(buffer[offset + i]);
                }
            }
            echo.flush();
            return count;
        }

        @Override
        public int available() {
            return 0;
        }
    }
}
