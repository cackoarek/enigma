# Enigma Machine Mechanism

## Machine Components

The simulator models a classic 3-rotor Enigma consisting of the following components:

- **Plugboard (Steckerbrett)** — swaps selected pairs of letters before the signal enters the rotors and again after it returns (up to 13 pairs).
- **Three Rotors (I–V)** — each rotor has 26 input and output contacts connected by fixed internal wiring, plus a turnover notch:
  - **I:** notch between `Q–R` (index 16)
  - **II:** notch between `E–F` (index 4)
  - **III:** notch between `V–W` (index 21)
  - **IV:** notch between `J–K` (index 9)
  - **V:** notch between `Z–A` (index 25)
- **Reflector (Umkehrwalze B)** — a stationary reversing drum that connects pairs of contacts and sends the signal back through the rotors.

## Signal Flow

When a key (`A–Z`) is pressed:

1. The rotors step forward first.
2. The signal passes through the **plugboard** (`Plugboard.encodeForward`).
3. It travels through **right → middle → left** rotors (`Rotor.encodeForward`).
4. It is reflected by the **reflector** (`Reflector.reflect`).
5. It returns through **left → middle → right** rotors (`Rotor.encodeBackward`).
6. It passes through the **plugboard** again (`Plugboard.encodeBackward`), producing the encrypted letter.

## Stepping & Double-Stepping

- The right rotor advances by one position on every keystroke.
- When the right rotor passes its notch, it steps the middle rotor.
- When the middle rotor is at its notch, the next step advances both the middle rotor and the left rotor (*double-stepping*).
- Stepping backward (`Backspace`) reverses this mechanism step by step.

## Encryption Symmetry

Because of the reflector and symmetric plugboard, encryption and decryption are identical operations — entering the ciphertext with the same initial settings (rotors, starting positions, plugboard) recovers the plaintext.
