/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package pl.cackoa.enigma;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JPanel;

/**
 *
 * @author Arek
 */
class Rysunek extends JPanel {
    int r=0;
    public int[][] dane;
    public boolean czy_rysuj=false;

        public Rysunek(int [][] dane) {
            this.dane=dane;
        }

        public void paintComponent(Graphics gd) {
            super.paintComponent(gd);
            Graphics2D g = (Graphics2D)gd;

            // drawLine(x1,y1, x2,y2);
            Font k=new Font("Courier New",1,12);
                g.setFont(k);
                //g.drawLine(100, 10*dane[0][0], 200, 10*dane[0][1]);
                g.drawString("Łącznica", 500, 320);
                g.drawString("Rotor 3", 385, 320);
                g.drawString("Rotor 2", 265, 320);
                g.drawString("Rotor 1", 145, 320);
                g.drawString("Reflektor", 35, 320);
                g.drawRect(500, 35, 55,270 );//+10
                g.drawRect(380, 35, 55,270);
                g.drawRect(260, 35, 55,270);
                g.drawRect(140, 35, 55,270);
                g.drawRect(50, 35, 25,270);


                for(int i=0;i<26;i++){
                    char a=(char)('A'+i);
                    g.drawString(Character.toString(a), 540, 10*(i+1)+40);
                    g.drawString(Character.toString(a), 510, 10*(i+1)+40);
                }

                for(int i=0;i<26;i++){
                    char a=(char)('A'+dane[i][0]);
                    if(dane[28][0]==a-'A') g.drawLine(380, 10*(i+1)+40, 435, 10*(i+1)+40); //wciecie
                    g.drawString(Character.toString(a), 390, 10*(i+1)+40);
                    g.drawString(Character.toString(a), 420, 10*(i+1)+40);
                }

                for(int i=0;i<26;i++){
                    char a=(char)('A'+dane[29+i][0]);
                    if(dane[57][0]==a-'A') g.drawLine(260, 10*(i+1)+40, 315, 10*(i+1)+40); //wciecie
                    g.drawString(Character.toString(a), 270, 10*(i+1)+40);
                    g.drawString(Character.toString(a), 300, 10*(i+1)+40);
                }

                for(int i=0;i<26;i++){
                    char a=(char)('A'+dane[58+i][0]);
                    if(dane[86][0]==a-'A') g.drawLine(140, 10*(i+1)+40, 195, 10*(i+1)+40); //wciecie
                    g.drawString(Character.toString(a), 150, 10*(i+1)+40);
                    g.drawString(Character.toString(a), 180, 10*(i+1)+40);
                }

                for(int i=0;i<26;i++){
                    char a=(char)('A'+i);
                    g.drawString(Character.toString(a), 60, 10*(i+1)+40);
                }

                if(czy_rysuj){

                    g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,3 * 0.1f));
                    BasicStroke bs = new BasicStroke(5, BasicStroke.CAP_BUTT,BasicStroke.JOIN_ROUND, 1.0f);
                    g.setStroke(bs);
                    
                    g.setColor(Color.darkGray);
                    
                    //g.clearRect(500, 300, 20, 20);
                    //if(this.r>0) g.drawString(Integer.toString(dane[86][0])+Integer.toString(dane[0][0])+Integer.toString(dane[0][1]),55,270 );
                    //this.r++;

                    g.drawLine(570,10*dane[87][0]+45, 600, 10*dane[87][0]+40);//strzałka
                    g.drawLine(570,10*dane[87][0]+45, 600, 10*dane[87][0]+50);//strzałka

                    g.drawLine(600,10*dane[87][0]+45, 540, 10*dane[87][0]+45);
                    g.drawLine(540,10*dane[87][0]+45, 510, 10*dane[87][1]+45);

                    g.drawLine(510, 10*dane[87][1]+45, 420, 10*dane[26][0]+45);
                    g.drawLine(420, 10*dane[26][0]+45, 390, 10*dane[26][1]+45);

                    g.drawLine(390, 10*dane[26][1]+45, 300, 10*dane[55][0]+45);
                    g.drawLine(300, 10*dane[55][0]+45, 270, 10*dane[55][1]+45);

                    g.drawLine(270, 10*dane[55][1]+45, 180, 10*dane[84][0]+45);
                    g.drawLine(180, 10*dane[84][0]+45, 150, 10*dane[84][1]+45);

                    g.drawLine(150, 10*dane[84][1]+45, 60, 10*dane[89][0]+45);
                    g.drawLine(60, 10*dane[89][0]+45, 30, 10*dane[89][0]+45);
                    g.drawLine(30, 10*dane[89][0]+45, 30, 10*dane[89][1]+45);
                    g.drawLine(30, 10*dane[89][1]+45, 30, 10*dane[89][1]+45);
                    g.drawLine(30, 10*dane[89][1]+45, 60, 10*dane[89][1]+45);
                    g.drawLine(60, 10*dane[89][1]+45, 150, 10*dane[85][0]+45);

                    g.drawLine(150, 10*dane[85][0]+45, 180, 10*dane[85][1]+45);
                    g.drawLine(180, 10*dane[85][1]+45, 270, 10*dane[56][0]+45);

                    g.drawLine(270, 10*dane[56][0]+45, 300, 10*dane[56][1]+45);//?
                    g.drawLine(300, 10*dane[56][1]+45, 390, 10*dane[27][0]+45);

                    g.drawLine(390, 10*dane[27][0]+45, 420, 10*dane[27][1]+45);
                    g.drawLine(420, 10*dane[27][1]+45, 510, 10*dane[88][0]+45 );

                    g.drawLine(510, 10*dane[88][0]+45, 540,10*dane[88][1]+45);
                    g.drawLine(600,10*dane[88][1]+45, 540, 10*dane[88][1]+45);

                    g.drawLine(570,10*dane[88][1]+40, 600, 10*dane[88][1]+45);//strzałka
                    g.drawLine(570,10*dane[88][1]+50, 600, 10*dane[88][1]+45);//strzałka
                }

               

               
        }
        public void przyjmijDane(int[][] dane,boolean decyzja){
            this.dane=dane;
            this.czy_rysuj=decyzja;
        }

    }
