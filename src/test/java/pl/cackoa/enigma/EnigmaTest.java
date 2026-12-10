package pl.cackoa.enigma;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class EnigmaTest {

  @Test
  void shouldEncryptAndDecryptSymmetrically() {
    Enigma encoder = new Enigma(1, 2, 3, 'A', 'A', 'A');
    String plaintext = "HELLOENIGMAWORLD";
    String ciphertext = encoder.encode(plaintext);

    assertNotEquals(plaintext, ciphertext);
    assertEquals(plaintext.length(), ciphertext.length());

    Enigma decoder = new Enigma(1, 2, 3, 'A', 'A', 'A');
    assertEquals(plaintext, decoder.encode(ciphertext));
  }

  @Test
  void shouldEncryptAndDecryptWithPlugboard() {
    Enigma encoder = new Enigma(2, 4, 5, 'M', 'C', 'K');
    assertEquals("", encoder.lacznica.setPairs("AB CD EF".replace(" ", "").toCharArray()));
    String plaintext = "TAJNAWIADOMOSC";
    String ciphertext = encoder.encode(plaintext);

    Enigma decoder = new Enigma(2, 4, 5, 'M', 'C', 'K');
    assertEquals("", decoder.lacznica.setPairs("AB CD EF".replace(" ", "").toCharArray()));
    assertEquals(plaintext, decoder.encode(ciphertext));
  }

  @Test
  void shouldHandleDoubleStepping() {
    // Rotor 2 (II) has notch at E (index 4). Rotor 3 (III) has notch at V (index
    // 21).
    Enigma enigma = new Enigma(1, 2, 3, 'A', 'E', 'V');
    enigma.encode('A');
    // After stepping: R3 V->W, R2 E->F, R1 A->B (double-stepping)
    assertEquals('B', enigma.rotor1.getPositionChar());
    assertEquals('F', enigma.rotor2.getPositionChar());
    assertEquals('W', enigma.rotor3.getPositionChar());
  }

  @Test
  void shouldStepBackwardCorrectly() {
    Enigma enigma = new Enigma(1, 2, 3, 'A', 'A', 'A');
    enigma.encode("TEST");
    enigma.step(-1);
    enigma.step(-1);
    enigma.step(-1);
    enigma.step(-1);

    assertEquals('A', enigma.rotor1.getPositionChar());
    assertEquals('A', enigma.rotor2.getPositionChar());
    assertEquals('A', enigma.rotor3.getPositionChar());
  }

  @Test
  void shouldRejectInvalidPlugboardInput() {
    Plugboard lacznica = new Plugboard();
    assertFalse(lacznica.setPairs("ABC".toCharArray()).isEmpty());
    assertFalse(lacznica.setPairs("ABAC".toCharArray()).isEmpty());
  }

  @Test
  void shouldMatchHistoricalWehrmachtVector() {
    // Rotors I, II, III, UKW-B, start A, A, A, no plugboard: AAAAA -> BDZGO
    Enigma enigma = new Enigma(1, 2, 3, 'A', 'A', 'A');
    assertEquals("BDZGO", enigma.encode("AAAAA"));
  }

  @Test
  void shouldEncryptFileAndRestoreRotorPositions(@TempDir Path tempDir) throws IOException {
    Path inputFile = tempDir.resolve("plain.txt");
    Path encryptedFile = tempDir.resolve("encrypted.txt");
    Files.writeString(inputFile, "Hello World!");

    Enigma enigma = new Enigma(1, 2, 3, 'A', 'A', 'A');
    FileHandler.encodeFile(inputFile, encryptedFile, enigma);

    // Rotor positions should be restored after file encryption
    assertEquals('A', enigma.rotor1.getPositionChar());
    assertEquals('A', enigma.rotor2.getPositionChar());
    assertEquals('A', enigma.rotor3.getPositionChar());

    String encrypted = Files.readString(encryptedFile).trim();
    assertEquals("HELLOWORLD".length(), encrypted.length());
    assertEquals("HELLOWORLD", enigma.encode(encrypted));
  }
}
