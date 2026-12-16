import java.util.Arrays;
import java.util.Map;
import java.util.Scanner;

/** Deterministic single-tape Turing Machine for L = { a^n b^m | n, m >= 0 }. */
public class TuringMachine {
    static final int MAX_INPUT = 50, TAPE_SIZE = 64, MAX_STEPS = 100;
    static final char BLANK = '_';

    enum State { q0, q1, q_accept, q_reject }

    /** move: +1 = R, -1 = L */
    record Rule(State next, char write, int move) {}

    /** Transition table, keyed by state + symbol. Pairs not listed reject. */
    static final Map<String, Rule> DELTA = Map.of(
        "q0a", new Rule(State.q0, 'X', 1),
        "q0b", new Rule(State.q1, 'Y', 1),
        "q0_", new Rule(State.q_accept, BLANK, 1),
        "q1b", new Rule(State.q1, 'Y', 1),
        "q1a", new Rule(State.q_reject, 'a', 1),
        "q1_", new Rule(State.q_accept, BLANK, 1));

    private final char[] tape = new char[TAPE_SIZE];
    private int head = 0;
    private int steps = 0;
    State state = State.q0;

    TuringMachine(String input) {
        if (input.length() > MAX_INPUT)
            throw new IllegalArgumentException("input is longer than " + MAX_INPUT + " characters");
        if (!input.matches("[ab]*"))
            throw new IllegalArgumentException("only 'a' and 'b' are allowed");
        Arrays.fill(tape, BLANK);
        input.getChars(0, input.length(), tape, 0);
    }

    boolean halted() { return state == State.q_accept || state == State.q_reject; }

    boolean canStep() { return !halted() && steps < MAX_STEPS; }

    Rule rule() {
        return DELTA.getOrDefault("" + state + tape[head], new Rule(State.q_reject, tape[head], 1));
    }

    String describe() {
        Rule r = rule();
        return "delta(" + state + ", " + tape[head] + ") = (" + r.next() + ", " + r.write()
            + ", " + (r.move() > 0 ? "R" : "L") + ")";
    }

    /** One clock cycle. */
    void step() {
        if (!canStep()) return;
        Rule r = rule();
        tape[head] = r.write();
        state = r.next();
        steps++;
        int next = head + r.move();
        if (next < 0 || next >= TAPE_SIZE) state = State.q_reject;
        else head = next;
    }

    void show() {
        int start = Math.max(0, head - 10), end = Math.min(TAPE_SIZE, head + 11);
        System.out.println("\nStep " + steps + " | State: " + state + " | Head: cell " + head);
        System.out.print("Tape (from cell " + start + "): ");
        for (int i = start; i < end; i++)
            System.out.print(i == head ? "[" + tape[i] + "]" : " " + tape[i] + " ");
        System.out.println();
        if (!halted()) System.out.println("Next rule: " + describe());
    }

    void advance() {
        System.out.println("\nApplied: " + describe());
        step();
        show();
    }

    private static String readLine(Scanner in, String prompt) {
        System.out.print(prompt);
        return in.hasNextLine() ? in.nextLine().strip() : null;
    }

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        System.out.println("Turing Machine Simulator: L = { a^n b^m | n, m >= 0 }");
        System.out.println("Alphabet: a, b | Length: 0 to " + MAX_INPUT + " | Initial state: q0, head on cell 0");
        System.out.println("Tape: " + TAPE_SIZE + " cells | Step limit: " + MAX_STEPS);

        String input;
        while ((input = readLine(in, "\nTest string (Enter = empty string, 'quit' = exit): ")) != null
                && !input.equals("quit")) {
            try {
                TuringMachine m = new TuringMachine(input);
                m.show();
                while (m.canStep()) {
                    String cmd = readLine(in, "[Enter] step, [r] run, [n] new string: ");
                    if (cmd == null) return;
                    if (cmd.equals("n")) break;
                    if (cmd.isEmpty()) m.advance();
                    else if (cmd.equals("r")) while (m.canStep()) m.advance();
                    else System.out.println("Unknown command.");
                }
                if (m.state == State.q_accept) System.out.println("\nResult: ACCEPT");
                else if (m.state == State.q_reject) System.out.println("\nResult: REJECT");
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }
}
