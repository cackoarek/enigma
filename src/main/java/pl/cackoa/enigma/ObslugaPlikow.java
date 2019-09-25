/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package pl.cackoa.enigma;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author Arek
 */
public class ObslugaPlikow {

    public static int koduj(String filename,String filename2,Enigma maszyna) throws IOException{

        int[] zapamietaj={maszyna.rotor1.getPolozenie(),maszyna.rotor2.getPolozenie(),maszyna.rotor3.getPolozenie()};
            BufferedReader in = null;     //BufferedReader do odczytu pliku linijka po linijce
        try {
            in = new BufferedReader(new FileReader(filename));
        } catch (FileNotFoundException ex) {
            Logger.getLogger(ObslugaPlikow.class.getName()).log(Level.SEVERE, null, ex);
        }


            BufferedWriter out = null;
        try {
            out = new BufferedWriter(new FileWriter(filename2));
        } catch (IOException ex) {
            Logger.getLogger(ObslugaPlikow.class.getName()).log(Level.SEVERE, null, ex);
        }


            String we; String wy=new String();

            while((we=in.readLine())!=null){
                we=we.toUpperCase();
                System.out.println(we);
                for (int i=0; i<we.length();i++)
                    if ('Z'-we.charAt(i)>=0 && 'Z'-we.charAt(i)<26)
                        wy=wy+maszyna.koduj(we.charAt(i));
                out.write(wy, 0, wy.length());
                System.out.println(wy);
            }
            out.close();
            maszyna.ustawPolozenie(zapamietaj[0], zapamietaj[1], zapamietaj[2], 0);
            return 0;
    }

    public static int zapisz(String filename, String tekst) throws IOException{

            BufferedWriter out = null;
        try {
            out = new BufferedWriter(new FileWriter(filename));
        } catch (IOException ex) {
            Logger.getLogger(ObslugaPlikow.class.getName()).log(Level.SEVERE, null, ex);
        }
        out.write(tekst, 0, tekst.length());
        out.close();
        return 0;
    }
}


