package pl.cackoa.enigma;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EnigmaTest {

  @Test
  void shouldEncryptAndDecryptSymmetrically() {
    Enigma encoder = new Enigma(1, 2, 3, 'A', 'A', 'A');
    String plaintext = "HELLOENIGMAWORLD";
    String ciphertext = encoder.koduj(plaintext);

    assertNotEquals(plaintext, ciphertext);
    assertEquals(plaintext.length(), ciphertext.length());

    Enigma decoder = new Enigma(1, 2, 3, 'A', 'A', 'A');
    assertEquals(plaintext, decoder.koduj(ciphertext));
  }

  @Test
  void shouldEncryptAndDecryptWithPlugboard() {
    Enigma encoder = new Enigma(2, 4, 5, 'M', 'C', 'K');
    assertEquals("", encoder.lacznica.zamienZnaki("AB CD EF".replace(" ", "").toCharArray()));
    String plaintext = "TAJNAWIADOMOSC";
    String ciphertext = encoder.koduj(plaintext);

    Enigma decoder = new Enigma(2, 4, 5, 'M', 'C', 'K');
    assertEquals("", decoder.lacznica.zamienZnaki("AB CD EF".replace(" ", "").toCharArray()));
    assertEquals(plaintext, decoder.koduj(ciphertext));
  }

  @Test
  void shouldHandleDoubleStepping() {
    // Rotor 2 (II) has notch at E (index 4). Rotor 3 (III) has notch at V (index
    // 21).
    Enigma enigma = new Enigma(1, 2, 3, 'A', 'E', 'V');
    enigma.koduj('A');
    // After stepping: R3 V->W, R2 E->F, R1 A->B (double-stepping)
    assertEquals('B', enigma.rotor1.getPolozenieChar());
    assertEquals('F', enigma.rotor2.getPolozenieChar());
    assertEquals('W', enigma.rotor3.getPolozenieChar());
  }

  @Test
  void shouldStepBackwardCorrectly() {
    Enigma enigma = new Enigma(1, 2, 3, 'A', 'A', 'A');
    enigma.koduj("TEST");
    enigma.przekrec(-1);
    enigma.przekrec(-1);
    enigma.przekrec(-1);
    enigma.przekrec(-1);

    assertEquals('A', enigma.rotor1.getPolozenieChar());
    assertEquals('A', enigma.rotor2.getPolozenieChar());
    assertEquals('A', enigma.rotor3.getPolozenieChar());
  }

  @Test
  void shouldRejectInvalidPlugboardInput() {
    Lacznica lacznica = new Lacznica();
    assertFalse(lacznica.zamienZnaki("ABC".toCharArray()).isEmpty());
    assertFalse(lacznica.zamienZnaki("ABAC".toCharArray()).isEmpty());
  }
}
