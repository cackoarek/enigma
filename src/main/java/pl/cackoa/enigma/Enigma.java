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
 *
 * @author Arek
 */
public class Enigma {
    public Rotor rotor1, rotor2, rotor3;
    public Lacznica lacznica=new Lacznica();
    public Reflektor reflektor=new Reflektor();
    public int iloscZnakow;

    public Enigma(int lewyRotor, int srodkowyRotor, int prawyRotor,int polozenieLewy, int polozenieSrodkowy, int polozeniePrawy){
        rotor1=new Rotor(lewyRotor,polozenieLewy);
        rotor2=new Rotor(srodkowyRotor,polozenieSrodkowy);
        rotor3=new Rotor(prawyRotor,polozeniePrawy);
    }
    public Enigma(int lewyRotor, int srodkowyRotor, int prawyRotor,char polozenieLewy, char polozenieSrodkowy, char polozeniePrawy){
        this(lewyRotor,srodkowyRotor,prawyRotor,polozenieLewy-'A',polozenieSrodkowy-'A',polozeniePrawy-'A');
    }
    char koduj(char znak){  // zakodowanie znaku przez enigme
        this.przekrec(1);
        return lacznica.kodujWTyl(rotor3.kodujWTyl(rotor2.kodujWTyl(rotor1.kodujWTyl(reflektor.koduj(rotor1.kodujWPrzod(rotor2.kodujWPrzod(rotor3.kodujWPrzod(lacznica.kodujWPrzod(znak)))))))));
    }
    String koduj(String tekst){  // zakodowanie tekstu przez enigme
        String tmp="";
        for(int i=0;i<tekst.length();i++)
            tmp=tmp+koduj(tekst.charAt(i));
        return tmp;
    }

    void przekrec(int a) { // po nacisnieciu znaku najpierw pl.cackoa.enigma przekreca prawy rotor
        if (a>0) { // obrot w przod
            iloscZnakow++;
            int tmp1=rotor3.przekrec(1); 
            if (tmp1==1){
                int tmp2=rotor2.przekrec(1);
                if (tmp2==1) rotor1.przekrec(1);
            }
            else if (rotor2.getPolozenie()==rotor2.getWciecie()) {  //tzw. podwójny skok
                rotor2.przekrec(1);
                rotor1.przekrec(1);
            }
        }
        if (a<0 && iloscZnakow>0) {          //obrót w tył (backspace)
            iloscZnakow--;
            int tmp1=rotor3.przekrec(-1);
            //System.out.print(" R2:"+rotor2.getPolozenie()+" R2w+1:"+(rotor2.getWciecie()+1)+" R3:"+rotor3.getPolozenie()+" R3w-1:"+(rotor3.getWciecie()+1)%26);
            if (tmp1==-1){
                int tmp2=rotor2.przekrec(-1);
                if (tmp2==-1) rotor1.przekrec(-1);
            }
            // cofanie podwójnego skoku
            else if (rotor2.getPolozenie()==(rotor2.getWciecie()+1)%26 && rotor3.getPolozenie()==(rotor3.getWciecie()+1)%26){
                rotor1.przekrec(-1);
                rotor2.przekrec(-1);
            }
            //System.out.println(this.zwrocPolozenie());
        }
    }
    String zwrocKlucz() { //zwraca klucz kodowania
        int nr=0;
        String klucz="<html><b>Symulator Enigmy 3-rotorowej (Wehrmacht Enigma)<br /><br />Pozycja startowa (klucz):<br />Wirniki: ";
        for(int i=1;i<4;i++) {
            if (i==1) nr=rotor1.getNrRotora();
            if (i==2) nr=rotor2.getNrRotora();
            if (i==3) nr=rotor3.getNrRotora();

            if (nr==1) klucz=klucz+"I";
            if (nr==2) klucz=klucz+"II";
            if (nr==3) klucz=klucz+"III";
            if (nr==4) klucz=klucz+"IV";
            if (nr==5) klucz=klucz+"V";
            if (i<3) klucz=klucz+",";
        }
        klucz=klucz+"<br />Pozycja startowa: "+this.rotor1.getPozycjaStartowa()+","+this.rotor2.getPozycjaStartowa()+","+this.rotor3.getPozycjaStartowa();
        if(lacznica.getZamienioneZnaki().length()!=0)
            klucz=klucz+"<br />Łącznica: "+lacznica.getZamienioneZnaki();
        return klucz;
    }
    String zwrocPolozenie(){
        int nr=0;
        String klucz="Wirniki: ";
        for(int i=1;i<4;i++) {
            if (i==1) nr=rotor1.getNrRotora();
            if (i==2) nr=rotor2.getNrRotora();
            if (i==3) nr=rotor3.getNrRotora();

            if (nr==1) klucz=klucz+"I";
            if (nr==2) klucz=klucz+"II";
            if (nr==3) klucz=klucz+"III";
            if (nr==4) klucz=klucz+"IV";
            if (nr==5) klucz=klucz+"V";
            if (i<3) klucz=klucz+",";
        }
        klucz=klucz+" Pozycja: "+this.rotor1.getPolozenieChar()+","+this.rotor2.getPolozenieChar()+","+this.rotor3.getPolozenieChar();
        return klucz;
    }
    void ustawPolozenie(int r1, int r2, int r3,int param){ //param==1 - reset do startu
        if(param!=1){
            iloscZnakow=0;
            rotor1.ustawPolozenie(r1);
            rotor2.ustawPolozenie(r2);
            rotor3.ustawPolozenie(r3);
        }
        if(param==1){  // powrot do startu
            iloscZnakow=0;
            System.out.println(rotor1.getPozycjaStartowa()+" "+rotor2.getPozycjaStartowa()+" "+rotor3.getPozycjaStartowa());
            rotor1.ustawPolozenie(rotor1.getPozycjaStartowa2());
            rotor2.ustawPolozenie(rotor2.getPozycjaStartowa2());
            rotor3.ustawPolozenie(rotor3.getPozycjaStartowa2());
        }
    }
    void ustawRotory(int a,int b, int c){
        rotor1=new Rotor(a,rotor1.getPolozenie());
        rotor2=new Rotor(b,rotor2.getPolozenie());
        rotor3=new Rotor(c,rotor3.getPolozenie());
    }
    int[][] getDaneRysunku(){
        int[][] dane=new int[90][2];
        int[][] tmp=rotor3.getDaneRysunku();
        for(int i=0;i<29;i++){
            dane[i][0]=tmp[i][0];
            dane[i][1]=tmp[i][1];
        }
        tmp=rotor2.getDaneRysunku();
        for(int i=0;i<29;i++){
            dane[29+i][0]=tmp[i][0];
            dane[29+i][1]=tmp[i][1];
        }
        tmp=rotor1.getDaneRysunku();
        for(int i=0;i<29;i++){
            dane[58+i][0]=tmp[i][0];
            dane[58+i][1]=tmp[i][1];
        }
        int [] tmp2=lacznica.getDaneRysunku();
        dane[87][0]=tmp2[0];
        dane[87][1]=tmp2[1];
        dane[88][0]=tmp2[2];
        dane[88][1]=tmp2[3];
        tmp2=reflektor.getDaneRysunku();
        dane[89][0]=tmp2[0];
        dane[89][1]=tmp2[1];
        return dane;
    }
}
