/*
Tworzy maszynę enigmę składającą się z 3 rotorów(wirnik), łącznicy kablowej i reflektora.
Umożliwia zakodowanie znaku lub całego znaku wg. algorytmu stosowanego w II Wojnie Światowej.
Sygnał z łącznicy kablowej wchodził do rotora prawego, następnie do środkowego i praweg. Stamtąd
trafiał na reflektor, który odwracał sygnał i wpuszczał go do rotora lewego, potem środkowego i prawego.
Ostatecznie sygnał wracał do łącznicy kablowej gdzie zapalała się lampka z zakodowaną literą.

Dostepne litery: A-Z. Nie było spacji -> zamiast niej stosowalo sie X

Konstrunktor(wybor_lewego_rotora,wybor_srodkowego_rotora,wybor_prawego_rotora,ustawienie_poczatkowe_lewego,
             ustawienie_poczatkowe_srodkowego,ustawienie_poczatkowege_prawego);

Metody:
        char    koduj(char) - zwraca zakodowany jeden znak
        String  koduj(String) - zrwaca cały tekst zakodowany
        void    przekrec(int) - przekreca prawy rotor o 1 położenie lub -1.
        String  zwrocKlucz() - zwraca klucz kodowania (poczatkowe ułożenie maszyny)
 */

package pl.cackoa.enigma;

/**
 * @author Arek
 */
public class Enigma {
  public Rotor rotor1, rotor2, rotor3;
  public Plugboard lacznica = new Plugboard();
  public Reflector reflektor = new Reflector();
  public int iloscZnakow;

  public Enigma(int lewyRotor, int srodkowyRotor, int prawyRotor, int polozenieLewy, int polozenieSrodkowy, int polozeniePrawy) {
    rotor1 = new Rotor(lewyRotor, polozenieLewy);
    rotor2 = new Rotor(srodkowyRotor, polozenieSrodkowy);
    rotor3 = new Rotor(prawyRotor, polozeniePrawy);
  }

  public Enigma(int lewyRotor, int srodkowyRotor, int prawyRotor, char polozenieLewy, char polozenieSrodkowy, char polozeniePrawy) {
    this(lewyRotor, srodkowyRotor, prawyRotor, polozenieLewy - 'A', polozenieSrodkowy - 'A', polozeniePrawy - 'A');
  }

  char encode(char znak) {  // zakodowanie znaku przez enigme
    this.step(1);
    return lacznica.encodeBackward(rotor3.encodeBackward(rotor2.encodeBackward(rotor1.encodeBackward(reflektor.reflect(rotor1.encodeForward(rotor2.encodeForward(rotor3.encodeForward(lacznica.encodeForward(znak)))))))));
  }

  String encode(String tekst) {  // zakodowanie tekstu przez enigme
    StringBuilder tmp = new StringBuilder();
    for (int i = 0; i < tekst.length(); i++)
      tmp.append(encode(tekst.charAt(i)));
    return tmp.toString();
  }

  void step(int a) { // po nacisnieciu znaku najpierw pl.cackoa.enigma przekreca prawy rotor
    if (a > 0) { // obrot w przod
      iloscZnakow++;
      int tmp1 = rotor3.step(1);
      if (tmp1 == 1) {
        int tmp2 = rotor2.step(1);
        if (tmp2 == 1) rotor1.step(1);
      } else if (rotor2.getPosition() == rotor2.getNotch()) {  //tzw. podwójny skok
        rotor2.step(1);
        rotor1.step(1);
      }
    }
    if (a < 0 && iloscZnakow > 0) {          //obrót w tył (backspace)
      iloscZnakow--;
      int tmp1 = rotor3.step(-1);
      //System.out.print(" R2:"+rotor2.getPosition()+" R2w+1:"+(rotor2.getNotch()+1)+" R3:"+rotor3.getPosition()+" R3w-1:"+(rotor3.getNotch()+1)%26);
      if (tmp1 == -1) {
        int tmp2 = rotor2.step(-1);
        if (tmp2 == -1) rotor1.step(-1);
      }
      // cofanie podwójnego skoku
      else if (rotor2.getPosition() == (rotor2.getNotch() + 1) % 26 && rotor3.getPosition() == (rotor3.getNotch() + 1) % 26) {
        rotor1.step(-1);
        rotor2.step(-1);
      }
      //System.out.println(this.getPositionInfo());
    }
  }

  String getKeyInfo() { //zwraca klucz kodowania
    int nr = 0;
    StringBuilder klucz = new StringBuilder("<html><b>Symulator Enigmy 3-rotorowej (Wehrmacht Enigma)<br /><br />Pozycja startowa (klucz):<br />Wirniki: ");
    for (int i = 1; i < 4; i++) {
      if (i == 1) nr = rotor1.getRotorNumber();
      if (i == 2) nr = rotor2.getRotorNumber();
      if (i == 3) nr = rotor3.getRotorNumber();

      if (nr == 1) klucz.append("I");
      if (nr == 2) klucz.append("II");
      if (nr == 3) klucz.append("III");
      if (nr == 4) klucz.append("IV");
      if (nr == 5) klucz.append("V");
      if (i < 3) klucz.append(",");
    }
    klucz.append("<br />Pozycja startowa: ").append(this.rotor1.getStartPositionChar()).append(",").append(this.rotor2.getStartPositionChar()).append(",").append(this.rotor3.getStartPositionChar());
    if (lacznica.getSwappedPairs().length() != 0)
      klucz.append("<br />Łącznica: ").append(lacznica.getSwappedPairs());
    return klucz.toString();
  }

  String getPositionInfo() {
    int nr = 0;
    StringBuilder klucz = new StringBuilder("Rotors: ");
    for (int i = 1; i < 4; i++) {
      if (i == 1) nr = rotor1.getRotorNumber();
      if (i == 2) nr = rotor2.getRotorNumber();
      if (i == 3) nr = rotor3.getRotorNumber();

      if (nr == 1) klucz.append("I");
      if (nr == 2) klucz.append("II");
      if (nr == 3) klucz.append("III");
      if (nr == 4) klucz.append("IV");
      if (nr == 5) klucz.append("V");
      if (i < 3) klucz.append(",");
    }
    klucz.append(" Position: ").append(this.rotor1.getPositionChar()).append(",").append(this.rotor2.getPositionChar()).append(",").append(this.rotor3.getPositionChar());
    return klucz.toString();
  }

  void setPositions(int r1, int r2, int r3, int param) { //param==1 - reset do startu
    if (param != 1) {
      iloscZnakow = 0;
      rotor1.setPosition(r1);
      rotor2.setPosition(r2);
      rotor3.setPosition(r3);
    }
    if (param == 1) {  // powrot do startu
      iloscZnakow = 0;
      System.out.println(rotor1.getStartPositionChar() + " " + rotor2.getStartPositionChar() + " " + rotor3.getStartPositionChar());
      rotor1.setPosition(rotor1.getStartPosition());
      rotor2.setPosition(rotor2.getStartPosition());
      rotor3.setPosition(rotor3.getStartPosition());
    }
  }

  void setRotors(int a, int b, int c) {
    rotor1 = new Rotor(a, rotor1.getPosition());
    rotor2 = new Rotor(b, rotor2.getPosition());
    rotor3 = new Rotor(c, rotor3.getPosition());
  }

  int[][] getDiagramData() {
    int[][] dane = new int[90][2];
    int[][] tmp = rotor3.getDiagramData();
    for (int i = 0; i < 29; i++) {
      dane[i][0] = tmp[i][0];
      dane[i][1] = tmp[i][1];
    }
    tmp = rotor2.getDiagramData();
    for (int i = 0; i < 29; i++) {
      dane[29 + i][0] = tmp[i][0];
      dane[29 + i][1] = tmp[i][1];
    }
    tmp = rotor1.getDiagramData();
    for (int i = 0; i < 29; i++) {
      dane[58 + i][0] = tmp[i][0];
      dane[58 + i][1] = tmp[i][1];
    }
    int[] tmp2 = lacznica.getDiagramData();
    dane[87][0] = tmp2[0];
    dane[87][1] = tmp2[1];
    dane[88][0] = tmp2[2];
    dane[88][1] = tmp2[3];
    tmp2 = reflektor.getDiagramData();
    dane[89][0] = tmp2[0];
    dane[89][1] = tmp2[1];
    return dane;
  }
}
