/*
Obiekt Łącznica kablowa. Umożliwia zamianę miejscami do 13 par liter jeszcze bardziej
zwiększając stopień szyfrowania tesktu
*/

package pl.cackoa.enigma;

/*

 * @author Arek
 */
public class Plugboard {
  private char[][] styki;
  private boolean czyZmienione;
  private final int[] stan = {0, 0, 0, 0}; //{we P}{wy L}{we L}{wy P}

  public Plugboard() {
    this.reset();
    this.czyZmienione = false;
  }

  void reset() {
    styki = new char[][]{{'A', 'A'}, {'B', 'B'}, {'C', 'C'}, {'D', 'D'}, {'E', 'E'},
        {'F', 'F'}, {'G', 'G'}, {'H', 'H'}, {'I', 'I'}, {'J', 'J'},
        {'K', 'K'}, {'L', 'L'}, {'M', 'M'}, {'N', 'N'}, {'O', 'O'},
        {'P', 'P'}, {'Q', 'Q'}, {'R', 'R'}, {'S', 'S'}, {'T', 'T'},
        {'U', 'U'}, {'V', 'V'}, {'W', 'W'}, {'X', 'X'}, {'Y', 'Y'},
        {'Z', 'Z'}};
    czyZmienione = false;
  }

  int encodeForward(char Znak) {
    stan[0] = Znak - 'A';
    return (stan[1] = styki[stan[0]][1] - 'A');
  }


  char encodeBackward(int indeks) {
    char tmp = '?';
    stan[2] = indeks;
    for (int i = 0; i < 26; i++) {
      if ((styki[i][0] - 'A') == indeks) {
        tmp = styki[i][1];
        stan[3] = tmp - 'A';
        break;
      }
    }
    return tmp;
  }

  String setPairs(char[] tab) {
    String temp = new String(tab);
    tab = temp.toUpperCase().toCharArray();
    if (tab.length % 2 != 0) return "Error! Odd number of characters to swap.";
    if (czyZmienione) return "Already modified. Click Reset Plugboard.";
    for (int i = 0; i < tab.length; i++)
      for (int j = 0; j < tab.length; j++)
        if ((j != i) && tab[i] == tab[j]) {
          if (!((i % 2 == 0 && j == i + 1) || (j % 2 == 0 && i == j + 1)))
            return "Error! Plugboard: duplicate letter in pairs.";
        }
    this.reset();
    for (int i = 0; i < tab.length / 2; i++) {
      styki[tab[2 * i] - 'A'][1] = tab[2 * i + 1];
      for (int j = 0; j < styki.length; j++) {
        if (styki[j][0] == tab[2 * i + 1]) styki[j][1] = tab[2 * i];
      }
    }

    return "";
  }

  String formatConnections() { //w celach testowania
    StringBuilder temp = new StringBuilder();
    for (char[] chars : styki) temp.append(chars[0]).append(" -> ").append(chars[1]).append("\n");
    return temp.toString();
  }

  int[] getDiagramData() {
    return stan;
  }

  char[][] getWiring() {
    return styki;
  }

  String getSwappedPairs() {
    StringBuilder tekst = new StringBuilder();
    for (int i = 0; i < 26; i++) {
      if (styki[i][0] != styki[i][1] && tekst.toString().indexOf(styki[i][0]) == -1)
        tekst.append(styki[i][0]).append(styki[i][1]).append(" ");
    }
    return tekst.toString();
  }


}
