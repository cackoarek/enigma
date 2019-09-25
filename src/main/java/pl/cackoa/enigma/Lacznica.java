/*
Obiekt Łącznica kablowa. Umożliwia zamianę miejscami do 13 par liter jeszcze bardziej
zwiększając stopień szyfrowania tesktu
*/

package pl.cackoa.enigma;

/*

 * @author Arek
 */
public class Lacznica {
    private char [][] styki;
    private boolean czyZmienione;
    private int [] stan={0,0,0,0}; //{we P}{wy L}{we L}{wy P}

    public Lacznica(){
        this.resetuj();
        this.czyZmienione=false;
    }

    void resetuj(){
        styki=new char[][]{{'A','A'},{'B','B'},{'C','C'},{'D','D'},{'E','E'},
                            {'F','F'},{'G','G'},{'H','H'},{'I','I'},{'J','J'},
                            {'K','K'},{'L','L'},{'M','M'},{'N','N'},{'O','O'},
                            {'P','P'},{'Q','Q'},{'R','R'},{'S','S'},{'T','T'},
                            {'U','U'},{'V','V'},{'W','W'},{'X','X'},{'Y','Y'},
                            {'Z','Z'}};
        czyZmienione=false;
    }

    int kodujWPrzod(char Znak) {
        stan[0]=Znak-'A';
        return (stan[1]=styki[stan[0]][1]-'A');
    }


    char kodujWTyl(int indeks) {
        char tmp='?';
        stan[2]=indeks;
        for(int i=0;i<26;i++) {
            if ((styki[i][0]-'A')==indeks) {
                tmp=styki[i][1];
                stan[3]=tmp-'A';
                break;
            }
        }
        return tmp;
    }

    String zamienZnaki(char[] tab){
        String temp=new String(tab);
        tab=temp.toUpperCase().toCharArray();
        if (tab.length%2!=0) return "Błąd! Nieparzysta liczba znakow do zamiany.";
        if (czyZmienione==true) return "Można raz modyfikować. Naciśnij Resetuj.";
        for(int i=0;i<tab.length;i++)
            for(int j=0;j<tab.length;j++)
                if((j!=i) && tab[i]==tab[j]){
                    if(!((i%2==0 && j==i+1) || (j%2==0 && i==j+1)))
                    return "Błąd! Łącznica: Zamieniana litera wystąpiła dwa lub więcej razy.";
                }
        this.resetuj();
        for(int i=0;i<tab.length/2;i++){
            styki[tab[2*i]-'A'][1]=tab[2*i+1];
            for(int j=0;j<styki.length;j++){
                if(styki[j][0]==tab[2*i+1]) styki[j][1]=tab[2*i];
            }
        }

        return "";
    }

    String wypiszLacznice(){ //w celach testowania
        String temp="";
        for(int i=0;i<styki.length;i++)
            temp+=styki[i][0]+" -> "+styki[i][1]+"\n";
        return temp;
    }
    int[] getDaneRysunku() {return stan;}

    String getZamienioneZnaki(){
        String tekst=new String();
        for(int i=0;i<26;i++){
            if(styki[i][0]!=styki[i][1] && tekst.indexOf(styki[i][0])==-1) tekst=tekst+styki[i][0]+styki[i][1]+" ";
        }
        return tekst;
    }


}
