/*
 * > /*
 >  * INSANE - Interactive Structural Analysis Environment
 >  *
 >  * Copyright (C) 2003-2004
 >  * Universidade Federal de Minas Gerais
 >  * Escola de Engenharia
 >  * Departamento de Engenharia de Estruturas
 >  *
 >  * Author's email :     insane@dees.ufmg.br
 >  * Author's Website :   http://www.dees.ufmg.br/insane
 >  *
 >  * This program is free software; you can redistribute it and/or
 >  * modify it under the terms of the GNU General Public License
 >  * as published by the Free Software Foundation; either version 2
 >  * of the License, or any later version.
 >  *
 >  * This program is distributed in the hope that it will be useful,
 >  * but WITHOUT ANY WARRANTY; without even the implied warranty of
 >  * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 >  * GNU General Public License for more details.
 >  *
 >  * You should have received a copy of the GNU General Public License
 >  * along with this program; if not, write to the Free Software
 >  * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-
 > 1307, USA.
 *
 */

package br.ufmg.dees.insane.xyplot.xyplot_view;

import java.awt.Dimension;
import java.awt.Toolkit;
import java.util.ArrayList;
import java.util.List;

import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.xyplot.xyplot_model.Axis;
import br.ufmg.dees.insane.xyplot.xyplot_model.ISequence;
import br.ufmg.dees.insane.xyplot.xyplot_model.XYPlot;

public class InsaneXYPlot{

    /**
     * @param args
     */
    public static void main(String[] args) {

        //***************************************************************************
        //inicializa o Desktop
        DesktopXYPlot frame = new DesktopXYPlot();
        frame.validate();

        //Centers the window
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        Dimension frameSize = frame.getSize();
        if (frameSize.height > screenSize.height)
            frameSize.height = screenSize.height;
        if (frameSize.width > screenSize.width)
            frameSize.width = screenSize.width;
        frame.setLocation((screenSize.width - frameSize.width) / 2, (screenSize.height - frameSize.height) / 2);
        frame.setVisible(true);
//      ***************************************************************************



        InternalInterfaceXYPlot xyframe = new InternalInterfaceXYPlot();
        xyframe.validate();
        InternalInterfaceXYPlot frame1 = new InternalInterfaceXYPlot();
        frame1.validate();
        InternalInterfaceXYPlot frame2 = new InternalInterfaceXYPlot();
        frame2.validate();
        InternalInterfaceXYPlot frame3 = new InternalInterfaceXYPlot();
        frame3.validate();
        InternalInterfaceXYPlot frame4 = new InternalInterfaceXYPlot();
        frame4.validate();
        InternalInterfaceXYPlot frame5 = new InternalInterfaceXYPlot();
        frame5.validate();
        InternalInterfaceXYPlot frame6 = new InternalInterfaceXYPlot();
        frame6.validate();

        xyframe.setModel(createSequence()[0]);
        frame1.setModel(createModel());
        frame2.setModel(createPolinomio());
        frame3.setModel(createPolinomioTwo());
        frame4.setModel(createTrigon());
        frame5.setModel(createTrigonTwo());
        frame6.setModel(naoLinear());
        xyframe.show();
        frame1.show();
        frame2.show();
        frame3.show();
        frame4.show();
        frame5.show();
        frame6.show();

        frame.addInternalFrame(xyframe);
        frame.addInternalFrame(frame1);
        frame.addInternalFrame(frame2);
        frame.addInternalFrame(frame3);
        frame.addInternalFrame(frame4);
        frame.addInternalFrame(frame5);
        frame.addInternalFrame(frame6);

        frame.setVisible(true);

    }

//  *****************************************************************************

    private static XYPlot[] createSequence(){ 
        // criando eixos    
        IPoint3d originX = new IPoint3d(1.0, 1.0);  
        IPoint3d endX= new IPoint3d(15.0, 1.0);
        Axis xx = new Axis("Tensao (uf/uc2)",originX,endX);
        xx.setMainMark(1.0);

        IPoint3d originY = new IPoint3d(1.0, 1.0); 
        IPoint3d endY= new IPoint3d(1.0, 9.0);  
        Axis yy = new Axis("Deforma��o (mm/mm)",originY,endY);
        yy.setMainMark(1.0);
        ArrayList<Axis> axis = new ArrayList<Axis>();

        //adicionando eixos
        axis.add(xx);
        axis.add(yy);

        //  criando pontos de uma sequencia
        IPoint3d pt1 = new IPoint3d(1.0,1.0);
        IPoint3d pt2 = new IPoint3d(2.56666,2.566666);
        IPoint3d pt3 = new IPoint3d(5.0,5.0);
        IPoint3d pt4 = new IPoint3d(6.5,5.0);
        IPoint3d pt5 = new IPoint3d(7.0,6.5);
        IPoint3d pt6 = new IPoint3d(7.5,7.3);
        IPoint3d pt7 = new IPoint3d(8.0,8.0);
        IPoint3d pt8 = new IPoint3d(9.0,8.0);
        IPoint3d pt9 = new IPoint3d(10.0,7.5);
        IPoint3d pt10 = new IPoint3d(10.522222,6.5555555);
        IPoint3d pt11 = new IPoint3d(11.0,5.5);
        IPoint3d pt12 = new IPoint3d(11.5,5.0);
        IPoint3d pt13 = new IPoint3d(12.5,4.5);
        IPoint3d pt14 = new IPoint3d(13.0,4.0);
        IPoint3d pt15 = new IPoint3d(13.5,3.5);

        List<IPoint3d> sequenceOne = new ArrayList<IPoint3d>();

        sequenceOne.add(pt1);
        sequenceOne.add(pt2);
        sequenceOne.add(pt3);
        sequenceOne.add(pt4);
        sequenceOne.add(pt6);  
        sequenceOne.add(pt7);
        sequenceOne.add(pt8);
        sequenceOne.add(pt9);
        sequenceOne.add(pt10);
        sequenceOne.add(pt11);  
        sequenceOne.add(pt12);
        sequenceOne.add(pt13);
        sequenceOne.add(pt14);
        sequenceOne.add(pt15);

        IPoint3d inf1 = new IPoint3d(0.0,0.0);
        IPoint3d sup1 = new IPoint3d(10.0,10.0);

        List<IPoint3d> sequenceTwo = new ArrayList<IPoint3d>();
        sequenceTwo.add(pt1);
        sequenceTwo.add(pt5);
        sequenceTwo.add(pt15);

        //IPoint3d inf2 = new IPoint3d(pt1.x,pt1.y);
        //IPoint3d sup2 = new IPoint3d(pt15.x,pt15.y);

        ISequence seqOne = new ISequence("sequence#1",sequenceOne, inf1,sup1);
        // ISequence seqTwo = new ISequence("sequence#2",sequenceTwo, inf2,sup2);
        ArrayList<ISequence> seqList = new ArrayList<ISequence>();

        // adicionando uma sequencia
        seqList.add(seqOne);
        //seqList.add(seqTwo);
        double cont = 0.5;
        List<IPoint3d> sequence;
        for(int i =2;i<=7;i++){ 
            IPoint3d p1 = new IPoint3d(1.0,1.0);
            IPoint3d p2 = new IPoint3d(2.5-(cont*0.1),2.5-(cont*0.2));
            IPoint3d p3 = new IPoint3d(5.0-(cont*0.1),5.0-(cont*0.2));
            IPoint3d p4 = new IPoint3d(6.5-(cont*0.1),5.0-(cont*0.2));
            //IPoint3d p5 = new IPoint3d(7.0,6.5-(cont*0.2));
            IPoint3d p6 = new IPoint3d(7.5,7.3-(cont*0.2));
            IPoint3d p7 = new IPoint3d(8.0,8.0-(cont*0.2));
            IPoint3d p8 = new IPoint3d(9.0,8.0-(cont*0.2));
            IPoint3d p9 = new IPoint3d(10.0,7.5-(cont*0.2));
            IPoint3d p10 = new IPoint3d(10.5,6.5-(cont*0.2));
            IPoint3d p11 = new IPoint3d(11.0,5.5-(cont*0.2));
            IPoint3d p12 = new IPoint3d(11.5,5.0-(cont*0.2));
            IPoint3d p13 = new IPoint3d(12.5,4.5-(cont*0.2));
            IPoint3d p14 = new IPoint3d(13.0,4.0-(cont*0.2));
            IPoint3d p15 = new IPoint3d(13.5,3.5-(cont*0.2));
            cont++;
            sequence = new ArrayList<IPoint3d>();
            sequence.add(p1);
            sequence.add(p2);
            sequence.add(p3);
            sequence.add(p4);
            sequence.add(p6);  
            sequence.add(p7);
            sequence.add(p8);
            sequence.add(p9);
            sequence.add(p10);
            sequence.add(p11);  
            sequence.add(p12);
            sequence.add(p13);
            sequence.add(p14);
            sequence.add(p15);
            ISequence seq = new ISequence("sequence#"+i,sequence, inf1,sup1);
            seqList.add(seq);
        }

        XYPlot[] graphicTest= new XYPlot[10];

        // adicionando um gr�fico
        graphicTest[0] = new XYPlot("Exemplos", axis, seqList);


        return graphicTest;
    }

    private static XYPlot createModel(){
//      criando pontos de origen do eixo x    
        IPoint3d originX = new IPoint3d(1.0, 1.0);  
        IPoint3d endX= new IPoint3d(8.0, 1.0);
//      criando eixo x
        Axis x = new Axis("Deforma��o (uc)",originX,endX);
//      definindo as marca��es principais do  eixo x
        x.setMainMark(1.0);

//      criando pontos de origen do eixo y
        IPoint3d originY = new IPoint3d(1.0, 1.0); 
        IPoint3d endY= new IPoint3d(1.0, 8.0);  
//      criando eixo x
        Axis y = new Axis("Tens�o (uf/uc2)",originY,endY);
//      definindo as marca��es principais do  eixo y
        y.setMainMark(1.0);

//      criando lista de eixos
        ArrayList<Axis> axisList = new ArrayList<Axis>();

//      adicionando eixos � lista
        axisList.add(x);
        axisList.add(y);

//      criando pontos de uma sequencia
        IPoint3d pt1 = new IPoint3d(1.0,1.0);
        IPoint3d pt2 = new IPoint3d(2.0,4.0);
        IPoint3d pt3 = new IPoint3d(3.0,4.0);
        IPoint3d pt4 = new IPoint3d(4.0,5.5);
        //IPoint3d pt5 = new IPoint3d(5.0,5.5);
        IPoint3d pt6 = new IPoint3d(6.0,5.0);
        IPoint3d pt7 = new IPoint3d(7.0,4.0);
//      criando lista de pontos de uma sequencias
        List<IPoint3d> pointsListOne = new ArrayList<IPoint3d>();
//      adicionando pontos � lista
        pointsListOne.add(pt1);
        pointsListOne.add(pt2);
        pointsListOne.add(pt3);
        pointsListOne.add(pt4);
        pointsListOne.add(pt6);  
        pointsListOne.add(pt7);
//      criando list de pontos de outra sequencia
        List<IPoint3d> pointsListTwo = new ArrayList<IPoint3d>();
//      adicionando pontos � lista
        pointsListTwo.add(pt1);
        pointsListTwo.add(pt4);
        pointsListTwo.add(pt7);

//      definindo limites superior e inferior da sequencia
        IPoint3d inf2 = new IPoint3d(pt1.x,pt1.y);
        IPoint3d sup2 = new IPoint3d(pt7.x,pt7.y);
//      definindo limites superior e inferior da sequencia
        IPoint3d inf1 = new IPoint3d(0.0,0.0);
        IPoint3d sup1= new IPoint3d(10.0,10.0);

//      criando as sequencias
        ISequence sequenceOne = 
            new ISequence("seq#1",pointsListOne, inf1,sup1);
        ISequence sequenceTwo = 
            new ISequence("seq#2",pointsListTwo, inf2,sup2);

//      criando lista de sequencias
        ArrayList<ISequence> sequenceList = new ArrayList<ISequence>();

//      adicionando as sequencia � lista
        sequenceList.add(sequenceOne);
        sequenceList.add(sequenceTwo);

//      criando o modelo gr�fico
        XYPlot graphicTest = new XYPlot("Exemplos", axisList, sequenceList);

        return graphicTest;

    }

    private static XYPlot createPolinomio(){
//      criando pontos de origen do eixo x    
        IPoint3d originX = new IPoint3d(-4, 0);  
        IPoint3d endX= new IPoint3d(6, 0);
//      criando eixo x
        Axis x = new Axis("Deforma��o (uc)",originX,endX);
//      definindo as marca��es principais do  eixo x
        x.setMainMark(1.0);

//      criando pontos de origen do eixo y
        IPoint3d originY = new IPoint3d(0, -10.0); 
        IPoint3d endY= new IPoint3d(0, 10.0);  
//      criando eixo x
        Axis y = new Axis("Tens�o (uf/uc2)",originY,endY);
//      definindo as marca��es principais do  eixo y
        y.setMainMark(1.0);

//      criando lista de eixos
        ArrayList<Axis> axisList = new ArrayList<Axis>();

//      adicionando eixos � lista
        axisList.add(x);
        axisList.add(y);

        double fx = 0;
        double j = -3;

        List<IPoint3d> pointsListOne = new ArrayList<IPoint3d>();

        for(int i=0;i<225;i++){
            fx = (j*j*j)+(j*j)-5*j-5;
            IPoint3d pt = new IPoint3d(j,fx);
            j+=0.025;
            pointsListOne.add(pt);

        }

//      definindo limites superior e inferior da sequencia
        //IPoint3d inf2 = new IPoint3d(0,0);
        //IPoint3d sup2 = new IPoint3d(0,0);
//      definindo limites superior e inferior da sequencia
        IPoint3d inf1 = new IPoint3d(0.0,0.0);
        IPoint3d sup1= new IPoint3d(10.0,10.0);

//      criando as sequencias
        ISequence sequenceOne = 
            new ISequence("seq#1",pointsListOne, inf1,sup1);

//      criando lista de sequencias
        ArrayList<ISequence> sequenceList = new ArrayList<ISequence>();

//      adicionando as sequencia � lista
        sequenceList.add(sequenceOne);


//      criando o modelo gr�fico
        XYPlot graphicTest = new XYPlot("Exemplos", axisList, sequenceList);


        return graphicTest;

    } 

    private static XYPlot createPolinomioTwo(){
//      criando pontos de origen do eixo x    
        IPoint3d originX = new IPoint3d(-5, 0);  
        IPoint3d endX= new IPoint3d(5, 0);
//      criando eixo x
        Axis x = new Axis("Deforma��o (uc)",originX,endX);
//      definindo as marca��es principais do  eixo x
        x.setMainMark(1.0);

//      criando pontos de origen do eixo y
        IPoint3d originY = new IPoint3d(0, -10.0); 
        IPoint3d endY= new IPoint3d(0, 14.0);  
//      criando eixo x
        Axis y = new Axis("Tens�o (uf/uc2)",originY,endY);
//      definindo as marca��es principais do  eixo y
        y.setMainMark(1.0);

//      criando lista de eixos
        ArrayList<Axis> axisList = new ArrayList<Axis>();

//      adicionando eixos � lista
        axisList.add(x);
        axisList.add(y);

        double fx = 0;
        double j = -2.2;

        List<IPoint3d> pointsListOne = new ArrayList<IPoint3d>();

        for(int i=0;i<90;i++){
            fx = (j*j*j*j*j)+(j*j)-5*(j*j*j);
            IPoint3d pt = new IPoint3d(j,fx);
            j+=0.05;
            pointsListOne.add(pt);

        }

//      definindo limites superior e inferior da sequencia
        //IPoint3d inf2 = new IPoint3d(0,0);
        //IPoint3d sup2 = new IPoint3d(0,0);
//      definindo limites superior e inferior da sequencia
        IPoint3d inf1 = new IPoint3d(0.0,0.0);
        IPoint3d sup1= new IPoint3d(10.0,10.0);

//      criando as sequencias
        ISequence sequenceOne = 
            new ISequence("seq#1",pointsListOne, inf1,sup1);

//      criando lista de sequencias
        ArrayList<ISequence> sequenceList = new ArrayList<ISequence>();

//      adicionando as sequencia � lista
        sequenceList.add(sequenceOne);


//      criando o modelo gr�fico
        XYPlot graphicTest = new XYPlot("Exemplos", axisList, sequenceList);


        return graphicTest;

    } 

    private static XYPlot createTrigonTwo(){
//      criando pontos de origen do eixo x    
        IPoint3d originX = new IPoint3d(-10, 0);  
        IPoint3d endX= new IPoint3d(11, 0);
//      criando eixo x
        Axis x = new Axis("Deforma��o (uc)",originX,endX);
//      definindo as marca��es principais do  eixo x
        x.setMainMark(1.0);

//      criando pontos de origen do eixo y
        IPoint3d originY = new IPoint3d(0, -5.0); 
        IPoint3d endY= new IPoint3d(0, 5.0);  
//      criando eixo x
        Axis y = new Axis("Tens�o (uf/uc2)",originY,endY);
//      definindo as marca��es principais do  eixo y
        y.setMainMark(1.0);

//      criando lista de eixos
        ArrayList<Axis> axisList = new ArrayList<Axis>();

//      adicionando eixos � lista
        axisList.add(x);
        axisList.add(y);

        double fx1 = 0;
        double fx2 = 0;
        double j = -10;

        List<IPoint3d> pointsListOne = new ArrayList<IPoint3d>();
        List<IPoint3d> pointsListTwo = new ArrayList<IPoint3d>();

        for(int i=0;i<100;i++){
            fx1 = Math.sin(j);
            fx2 = Math.cos(j);
            IPoint3d pt1 = new IPoint3d(j,fx1);
            IPoint3d pt2 = new IPoint3d(j,fx2);
            j+=0.2;
            pointsListOne.add(pt1);
            pointsListTwo.add(pt2);

        }

//      definindo limites superior e inferior da sequencia
        //IPoint3d inf2 = new IPoint3d(0,0);
        //IPoint3d sup2 = new IPoint3d(0,0);
//      definindo limites superior e inferior da sequencia
        IPoint3d inf1 = new IPoint3d(0.0,0.0);
        IPoint3d sup1= new IPoint3d(10.0,10.0);

//      criando as sequencias
        ISequence sequenceOne = 
            new ISequence("seq#1",pointsListOne, inf1,sup1);
//      criando as sequencias
        ISequence sequenceTwo = 
            new ISequence("seq#1",pointsListTwo, inf1,sup1);

//      criando lista de sequencias
        ArrayList<ISequence> sequenceList = new ArrayList<ISequence>();

//      adicionando as sequencia � lista
        sequenceList.add(sequenceOne);
        sequenceList.add(sequenceTwo);


//      criando o modelo gr�fico
        XYPlot graphicTest = new XYPlot("Exemplos", axisList, sequenceList);


        return graphicTest;

    }   

    private static XYPlot createTrigon(){
//      criando pontos de origen do eixo x    
        IPoint3d originX = new IPoint3d(-10, 0);  
        IPoint3d endX= new IPoint3d(8, 0);
//      criando eixo x
        Axis x = new Axis("Deforma��o (uc)",originX,endX);
//      definindo as marca��es principais do  eixo x
        x.setMainMark(1.0);

//      criando pontos de origen do eixo y
        IPoint3d originY = new IPoint3d(0, -5.0); 
        IPoint3d endY= new IPoint3d(0, 5.0);  
//      criando eixo x
        Axis y = new Axis("Tens�o (uf/uc2)",originY,endY);
//      definindo as marca��es principais do  eixo y
        y.setMainMark(1.0);

//      criando lista de eixos
        ArrayList<Axis> axisList = new ArrayList<Axis>();

//      adicionando eixos � lista
        axisList.add(x);
        axisList.add(y);

        double fx = 0;
        double j = -10;

        List<IPoint3d> pointsListOne = new ArrayList<IPoint3d>();

        for(int i=0;i<90;i++){
            fx = 2*Math.sin(j)+Math.cos(2*j);
            IPoint3d pt = new IPoint3d(j,fx);
            j+=0.2;
            pointsListOne.add(pt);

        }

//      definindo limites superior e inferior da sequencia
        //IPoint3d inf2 = new IPoint3d(0,0);
        //IPoint3d sup2 = new IPoint3d(0,0);
//      definindo limites superior e inferior da sequencia
        IPoint3d inf1 = new IPoint3d(0.0,0.0);
        IPoint3d sup1= new IPoint3d(10.0,10.0);

//      criando as sequencias
        ISequence sequenceOne = 
            new ISequence("seq#1",pointsListOne, inf1,sup1);

//      criando lista de sequencias
        ArrayList<ISequence> sequenceList = new ArrayList<ISequence>();

//      adicionando as sequencia � lista
        sequenceList.add(sequenceOne);


//      criando o modelo gr�fico
        XYPlot graphicTest = new XYPlot("Exemplos", axisList, sequenceList);


        return graphicTest;

    }   


    private static XYPlot naoLinear(){
//      criando pontos de origen do eixo x    
        IPoint3d originX = new IPoint3d(0, 0);  
        IPoint3d endX= new IPoint3d(2, 0);
//      criando eixo x
        Axis x = new Axis("Deforma��o (uc)",originX,endX);
//      definindo as marca��es principais do  eixo x
        x.setMainMark(0.1);

//      criando pontos de origen do eixo y
        IPoint3d originY = new IPoint3d(0, 0); 
        IPoint3d endY= new IPoint3d(0, 1.5);  
//      criando eixo x
        Axis y = new Axis("Tens�o (uf/uc2)",originY,endY);
//      definindo as marca��es principais do  eixo y
        y.setMainMark(0.1);

//      criando lista de eixos
        ArrayList<Axis> axisList = new ArrayList<Axis>();

//      adicionando eixos � lista
        axisList.add(x);
        axisList.add(y);

        double fx = 0;
        double fx2 = 0;
        double fx3 = 0;
        double fx4 = 0;
        double fx5 = 0;
        double fx6 = 0;
        double fx7 = 0;
        double j = 0;

        List<IPoint3d> pointsListOne = new ArrayList<IPoint3d>();
        List<IPoint3d> pointsListTwo= new ArrayList<IPoint3d>();
        List<IPoint3d> pointsListThree= new ArrayList<IPoint3d>();
        List<IPoint3d> pointsListFour= new ArrayList<IPoint3d>();
        List<IPoint3d> pointsListFive= new ArrayList<IPoint3d>();
        List<IPoint3d> pointsListSix= new ArrayList<IPoint3d>();
        List<IPoint3d> pointsListSeven= new ArrayList<IPoint3d>();


        for(int i=0;i<20;i++){
            fx = Math.pow(j,0.5);
            IPoint3d pt = new IPoint3d(j,fx);
            pointsListOne.add(pt);

            fx2 = Math.pow(j,0.5)*0.1;
            IPoint3d pt2 = new IPoint3d(j,fx2);
            pointsListTwo.add(pt2);

            fx3 = Math.pow(j,0.5)*0.2;
            IPoint3d pt3 = new IPoint3d(j,fx3);
            pointsListThree.add(pt3);

            fx4 = Math.pow(j,0.5)*0.3;
            IPoint3d pt4 = new IPoint3d(j,fx4);
            pointsListFour.add(pt4);

            fx5 = Math.pow(j,0.5)*0.4;
            IPoint3d pt5 = new IPoint3d(j,fx5);
            pointsListFive.add(pt5);

            fx6 = Math.pow(j,0.5)*0.5;
            IPoint3d pt6 = new IPoint3d(j,fx6);
            pointsListSix.add(pt6);

            fx7 = Math.pow(j,0.5)*0.6;
            IPoint3d pt7 = new IPoint3d(j,fx7);

            pointsListSeven.add(pt7);

            j+=0.1;
        }

//      definindo limites superior e inferior da sequencia
        //IPoint3d inf2 = new IPoint3d(0,0);
        //IPoint3d sup2 = new IPoint3d(0,0);
//      definindo limites superior e inferior da sequencia
        IPoint3d inf1 = new IPoint3d(0.0,0.0);
        IPoint3d sup1= new IPoint3d(10.0,10.0);

//      criando as sequencias
        ISequence sequenceOne = 
            new ISequence("seq#1",pointsListOne, inf1,sup1);

        ISequence sequenceTwo = 
            new ISequence("seq#1",pointsListTwo, inf1,sup1);

        ISequence sequenceThree = 
            new ISequence("seq#1",pointsListThree, inf1,sup1);

        ISequence sequenceFour = 
            new ISequence("seq#1",pointsListFour, inf1,sup1);

        ISequence sequenceFive = 
            new ISequence("seq#1",pointsListFive, inf1,sup1);

        ISequence sequenceSix = 
            new ISequence("seq#1",pointsListSix, inf1,sup1);

        ISequence sequenceSeven = 
            new ISequence("seq#1",pointsListSeven, inf1,sup1);



//      criando lista de sequencias
        ArrayList<ISequence> sequenceList = new ArrayList<ISequence>();

//      adicionando as sequencia � lista
        sequenceList.add(sequenceOne);
        sequenceList.add(sequenceTwo);
        sequenceList.add(sequenceThree);
        sequenceList.add(sequenceFour);
        sequenceList.add(sequenceFive);
        sequenceList.add(sequenceSix);
        sequenceList.add(sequenceSeven);



//      criando o modelo gr�fico
        XYPlot graphicTest = new XYPlot("Exemplos", axisList, sequenceList);


        return graphicTest;

    }




}