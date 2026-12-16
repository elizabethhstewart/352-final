# Turing Machine Simulator

An interactive, deterministic, single-tape Turing Machine that decides the regular language
L = { aⁿbᵐ | n, m ≥ 0 } (regular expression `a*b*`). Written in Java (17 or newer), standard library only.

## Formal definition

M = (Q, Σ, Γ, δ, q0, q_accept, q_reject)

- Q = {q0, q1, q_accept, q_reject}
- Σ = {a, b}
- Γ = {a, b, X, Y, _} where `_` is blank, X marks a read `a`, Y marks a read `b`
- Start state: q0, with the head on cell 0
- Accept state: q_accept. Reject state: q_reject

### Transition function δ : (Q − {q_accept, q_reject}) × Γ → Q × Γ × {L, R}

| State | Read | Next state | Write | Move | Meaning |
|---|---|---|---|---|---|
| q0 | a | q0 | X | R | still in the a block |
| q0 | b | q1 | Y | R | b block begins |
| q0 | _ | q_accept | _ | R | input is all a's, or empty |
| q1 | b | q1 | Y | R | still in the b block |
| q1 | a | q_reject | a | R | `a` after `b` |
| q1 | _ | q_accept | _ | R | valid a*b* |

Every pair not listed (q0 or q1 reading X or Y) goes to q_reject, writing the symbol it read
and moving R. These pairs are unreachable from a valid start.

## Input constraints

- Only lowercase `a` and `b`. Leading and trailing whitespace is trimmed.
- Length 0 to 50. Press Enter at the prompt to test the empty string.

## Build and run

Requires JDK 17 or newer. Check with `javac -version`.

Install the JDK if needed:

- **macOS:** `brew install --cask temurin`, or download from https://adoptium.net
- **Windows:** `winget install EclipseAdoptium.Temurin.21.JDK`, then reopen the terminal
- **Linux (Ubuntu or Debian):** `sudo apt update && sudo apt install default-jdk`

Then, in a terminal inside the project folder (same commands on every system):

```
javac *.java
java TuringMachine
java Tests
```

Controls: Enter steps one cycle, `r` runs to completion, `n` starts a new string, `quit` exits.

## Limitations

- **Tape:** 64 cells, bounded on the left at cell 0 (a true Turing Machine has an unbounded tape).
  Moving off either end rejects.
- **Steps:** capped at 100. A valid input halts in at most 51 steps.
- **Determinism:** exactly one transition per (state, symbol); non-deterministic transitions are not supported.
- **Alphabet:** fixed to {a, b}. The machine is defined in code and cannot be loaded at runtime.
- **Movement:** δ allows L or R, but this language only needs R. The machine therefore behaves like a DFA.
- **Display:** shows up to 10 cells on each side of the head.
