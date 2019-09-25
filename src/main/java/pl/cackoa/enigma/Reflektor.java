/*
Reflektor (bębnen odwracający) - występuje z lewej strony maszyny (obok 1 rotora) i ma za zadanie dokonać
kolejnegej zamiany liter oraz przesłać sygnał w drugą stronę (sporotorem do rotora 1).
Występuje tutaj bęben UKW B. W czasie wojny stosowany był też bęben UKW C z innymi podmianami liter.
 */

package pl.cackoa.enigma;
/**
 *
 * @author Arek
 */
public class Reflektor {
    char [][] styki={{'A','Y'},{'B','R'},{'C','U'},{'D','H'},{'E','Q'},
                     {'F','S'},{'G','L'},{'H','D'},{'I','P'},{'J','X'},
                     {'K','N'},{'L','G'},{'M','O'},{'N','K'},{'O','M'},
                     {'P','I'},{'Q','E'},{'R','B'},{'S','F'},{'T','Z'},
                     {'U','C'},{'V','W'},{'W','V'},{'X','J'},{'Y','A'},
                     {'Z','T'}};
    int[] stan={0,0};
    int koduj(int n){
        stan[0]=n;
        char tmp=styki[n][1];
        int indeks=tmp-'A'; //System.out.print(" Reflektor:"+styki[n][1]+" ind:"+indeks);
        stan[1]=indeks;
        return indeks;
    }
    int[] getDaneRysunku(){return stan;}
}
