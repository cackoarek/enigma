/*
Rotor (wirnik) - główny element szyfrujący. Posiada styki wejściowe i wyjściowe (po 26),
    które były w różny sposób połączone ze sobą (zależnie od wersji I, II, III, IV, V).
 */

package pl.cackoa.enigma;
/**
 *
 * @author Arek
 */
public class Rotor {
    private int polozenie;   
    private int pozycjaStartowa; // poczatkowe ustawienie rotora
    private char [][] styki; // schemat elektryczny połączenia styków
    private int wciecie;    // miejsce wystąpienie wcięcia w rotorze
    private int nrRotora;
    private int[] we_wy; //we1,wy1,we2,wy2 - przesył sygnałów przez rotor

    public Rotor(int numer_rotora, int p_startowy){
      if (numer_rotora==1){
        styki=new char[][]{{'A','E'},{'B','K'},{'C','M'},{'D','F'},{'E','L'},
                           {'F','G'},{'G','D'},{'H','Q'},{'I','V'},{'J','Z'},
                           {'K','N'},{'L','T'},{'M','O'},{'N','W'},{'O','Y'},
                           {'P','H'},{'Q','X'},{'R','U'},{'S','S'},{'T','P'},
                           {'U','A'},{'V','I'},{'W','B'},{'X','R'},{'Y','C'},
                           {'Z','J'}};
        wciecie=16; //między Q-R
      }
      if (numer_rotora==2){
        styki=new char[][]{{'A','A'},{'B','J'},{'C','D'},{'D','K'},{'E','S'},
                           {'F','I'},{'G','R'},{'H','U'},{'I','X'},{'J','B'},
                           {'K','L'},{'L','H'},{'M','W'},{'N','T'},{'O','M'},
                           {'P','C'},{'Q','Q'},{'R','G'},{'S','Z'},{'T','N'},
                           {'U','P'},{'V','Y'},{'W','F'},{'X','V'},{'Y','O'},
                           {'Z','E'}};
        wciecie=4; //między E-F
      }
      if (numer_rotora==3){
        styki=new char[][]{{'A','B'},{'B','D'},{'C','F'},{'D','H'},{'E','J'},
                           {'F','L'},{'G','C'},{'H','P'},{'I','R'},{'J','T'},
                           {'K','X'},{'L','V'},{'M','Z'},{'N','N'},{'O','Y'},
                           {'P','E'},{'Q','I'},{'R','W'},{'S','G'},{'T','A'},
                           {'U','K'},{'V','M'},{'W','U'},{'X','S'},{'Y','Q'},
                           {'Z','O'}};
        wciecie=21; //miedzy V-W
      }
      if (numer_rotora==4){
        styki=new char[][]{{'A','E'},{'B','S'},{'C','O'},{'D','V'},{'E','P'},
                           {'F','Z'},{'G','J'},{'H','A'},{'I','Y'},{'J','Q'},
                           {'K','U'},{'L','I'},{'M','R'},{'N','H'},{'O','X'},
                           {'P','L'},{'Q','N'},{'R','F'},{'S','T'},{'T','G'},
                           {'U','K'},{'V','D'},{'W','C'},{'X','M'},{'Y','W'},
                           {'Z','B'}};
        wciecie=9; //miedzy J-K
      }
      if (numer_rotora==5){
        styki=new char[][]{{'A','V'},{'B','Z'},{'C','B'},{'D','R'},{'E','G'},
                           {'F','I'},{'G','T'},{'H','Y'},{'I','U'},{'J','P'},
                           {'K','S'},{'L','D'},{'M','N'},{'N','H'},{'O','L'},
                           {'P','X'},{'Q','A'},{'R','W'},{'S','M'},{'T','J'},
                           {'U','Q'},{'V','O'},{'W','F'},{'X','E'},{'Y','C'},
                           {'Z','K'}};
        wciecie=25; //miedzy Z-A

      }
      polozenie=p_startowy;
      pozycjaStartowa=p_startowy;
      nrRotora=numer_rotora;
      we_wy=new int[]{0,0,0,0};
    }

    int kodujWPrzod(int n){
        int indeks=n+polozenie;
        if (indeks>25) indeks%=26;
        we_wy[0]=n;
        char tmp=styki[indeks][1];
        int indeks2=tmp-'A'-polozenie;
        if (indeks2<0) indeks2=26+indeks2;
        we_wy[1]=indeks2;
        return indeks2;
    }

    int kodujWTyl(int n){
        char tmp='?';
        int indeks=n+polozenie;
        if (indeks>25) indeks%=26;
        we_wy[2]=n;
        char k=(char)('A'+indeks); 
        for(int i=0;i<26;i++){
            if (styki[i][1]-k==0){
                tmp=styki[i][0];    
                break;
            } 
        }
        int indeks2=tmp-'A'-polozenie;
        if (indeks2<0) indeks2=26+indeks2;
        we_wy[3]=indeks2;
        return indeks2;
    }
    int przekrec(int a){ 
        int tmp=polozenie;
        if (a>0) {
            polozenie+=1;
            if (polozenie>25) polozenie%=26;
            if (tmp==wciecie) { return 1; }
            else return 0;
        }
         else if (a<0) {
            polozenie-=1;
            if (polozenie<0) polozenie=26+polozenie;
            if (tmp==(wciecie+1)%26) return -1;
            else return 0;
        }
        else return 0;
    }
    void ustawPolozenie(int polozenie){  // możliwość dowolnego ustawienia rotora
        if (polozenie<0) polozenie=polozenie+26;
        this.polozenie=polozenie%26;
        this.pozycjaStartowa=polozenie%26;
    }
    int getPolozenie() { return polozenie; }
    char getPolozenieChar() {
        char K=(char)('A'+polozenie);
        return K;
    }
    int getWciecie() { return wciecie; }
    int getNrRotora() { return nrRotora; }
    char getPozycjaStartowa() {
        char K=(char)('A'+pozycjaStartowa);
        return K;
    }
    int getPozycjaStartowa2() { return pozycjaStartowa; }
    int[][] getDaneRysunku(){
        int[][] dane=new int[29][2];
        int indeks;
        for(int i=0;i<26;i++){
            indeks=(polozenie+i)%26;
            dane[i][0]=styki[indeks][0]-'A';
            dane[i][1]=styki[indeks][1]-'A';
        }
        dane[26][0]=we_wy[0];
        dane[26][1]=we_wy[1];
        dane[27][0]=we_wy[2];
        dane[27][1]=we_wy[3];
        dane[28][0]=wciecie;
        dane[28][1]=nrRotora;
        return dane;
    }
}
