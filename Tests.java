public class Tests {
    static int failures = 0;

    static void check(String input, TuringMachine.State want) {
        TuringMachine m = new TuringMachine(input);
        while (m.canStep()) m.step();
        if (m.state != want) {
            System.out.println("FAIL: \"" + input + "\"");
            failures++;
        }
    }

    static void checkInvalid(String input) {
        try {
            new TuringMachine(input);
            System.out.println("FAIL: accepted invalid input \"" + input + "\"");
            failures++;
        } catch (IllegalArgumentException expected) {
            // correct
        }
    }

    public static void main(String[] args) {
        for (String s : new String[] {"", "a", "b", "aaabb", "a".repeat(50)})
            check(s, TuringMachine.State.q_accept);
        for (String s : new String[] {"ba", "aba", "abab"})
            check(s, TuringMachine.State.q_reject);
        for (String s : new String[] {"abc", "A", "a".repeat(51)})
            checkInvalid(s);
        System.out.println(failures == 0 ? "All tests passed" : "Tests failed");
        System.exit(failures == 0 ? 0 : 1);
    }
}
