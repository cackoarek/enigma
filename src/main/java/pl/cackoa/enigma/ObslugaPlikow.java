package pl.cackoa.enigma;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Pomocnicze operacje plikowe dla symulatora Enigmy (Java NIO).
 */
public class ObslugaPlikow {

  public static void koduj(Path wejscie, Path wyjscie, Enigma maszyna) throws IOException {
    int[] zapamietaj = {
        maszyna.rotor1.getPolozenie(),
        maszyna.rotor2.getPolozenie(),
        maszyna.rotor3.getPolozenie()
    };

    StringBuilder wynik = new StringBuilder();
    for (String linia : Files.readAllLines(wejscie, StandardCharsets.UTF_8)) {
      String upper = linia.toUpperCase();
      for (int i = 0; i < upper.length(); i++) {
        char c = upper.charAt(i);
        if (c >= 'A' && c <= 'Z') {
          wynik.append(maszyna.koduj(c));
        }
      }
      wynik.append(System.lineSeparator());
    }

    Files.writeString(wyjscie, wynik.toString(), StandardCharsets.UTF_8);
    maszyna.ustawPolozenie(zapamietaj[0], zapamietaj[1], zapamietaj[2], 0);
  }

  public static void zapisz(Path sciezka, String tekst) throws IOException {
    Files.writeString(sciezka, tekst, StandardCharsets.UTF_8);
  }
}
