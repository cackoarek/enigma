/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package pl.cackoa.enigma;

/**
 *
 * @author Arek
 */
import javax.swing.text.AttributeSet; import javax.swing.text.BadLocationException; import javax.swing.text.PlainDocument;



public class UpperCaseDocument extends PlainDocument {

    public void insertString(int offs, String str, AttributeSet a) throws BadLocationException {
        if (str == null) { return; }
        char[] upper = str.toCharArray();
        char[] wynik={};
        for (int i = 0; i < upper.length; i++) {
            upper[i] = Character.toUpperCase(upper[i]);            
        }
        wynik=dopisz(upper);

        super.insertString(offs, new String(wynik), a);
    }
    char[] dopisz(char[] a){
            int licznik=0;
            for (int i=0;i<a.length;i++)
                if (('Z'-a[i]>=0 && 'Z'-a[i]<26) || 'Z'-a[i]==82) licznik++;
            char [] wynik=new char[licznik];
            int x=0;
            for(int i=0; i<a.length;i++)
                if (('Z'-a[i]>=0 && 'Z'-a[i]<26) || 'Z'-a[i]==82)
                   wynik[x++]=a[i];
            return wynik;
    }
}
