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

package br.ufmg.dees.insane.ui.rich.postp.postp_view;

import java.awt.Dimension;
import java.awt.Toolkit;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdgeModel;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.xyplot.xyplot_model.Axis;
import br.ufmg.dees.insane.xyplot.xyplot_model.ISequence;
import br.ufmg.dees.insane.xyplot.xyplot_model.XYPlot;

public class InsanePostp {

	/**
	 * @param args
	 */
	public static void main(String[] args) {
		
		DesktopPostp frame = new DesktopPostp();
		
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
        
	}
     /*  IPoint3d p1 = new IPoint3d(0,0);
       IPoint3d p2 = new IPoint3d(1,0);
       IPoint3d p3 = new IPoint3d(2,0);
       IPoint3d p4 = new IPoint3d(2,1);
       IPoint3d p5 = new IPoint3d(1,1);
       IPoint3d p6 = new IPoint3d(0,1);
       IPoint3d p7 = new IPoint3d(3,0);
       IPoint3d p8 = new IPoint3d(3,1);
       IPoint3d p9 = new IPoint3d(2,2);
       IPoint3d p10 = new IPoint3d(1,2);
       IPoint3d p11 = new IPoint3d(2.5,-1);
       IPoint3d p12 = new IPoint3d(1,-1);
       IPoint3d p13 = new IPoint3d(0,-1);

        Vertex v1 = new Vertex("1", p1);
		Vertex v2 = new Vertex("2", p2);
		Vertex v3 = new Vertex("3", p3);
		Vertex v4 = new Vertex("4", p4);
		Vertex v5 = new Vertex("5", p5);
		Vertex v6 = new Vertex("6", p6);
		Vertex v7 = new Vertex("7", p7);
		Vertex v8 = new Vertex("8", p8);
		Vertex v9 = new Vertex("9", p9);
		Vertex v10 = new Vertex("10", p10);
		Vertex v11 = new Vertex("11", p11);
		Vertex v12 = new Vertex("12", p12);
		Vertex v13 = new Vertex("13", p13);
		
		LinkedList f1 = new LinkedList();
		f1.add(v1);
		f1.add(v2);
		f1.add(v5);
		f1.add(v6);
		
		LinkedList f2 = new LinkedList();
		f2.add(v2);
		f2.add(v3);
		f2.add(v4);
		f2.add(v5);
		
		LinkedList f3 = new LinkedList();
		f3.add(v3);
		f3.add(v7);
		f3.add(v8);
		f3.add(v4);
		
		LinkedList f4 = new LinkedList();
		f4.add(v5);
		f4.add(v4);
		f4.add(v9);
		f4.add(v10);
		
		LinkedList f5 = new LinkedList();
		f5.add(v7);
		f5.add(v3);
		f5.add(v11);
			
		LinkedList f6 = new LinkedList();
		f6.add(v1);
		f6.add(v13);
		f6.add(v12);
		f6.add(v2);
			
		HalfEdgeModel m = new HalfEdgeModel();
		HalfEdgeModel m2 = new HalfEdgeModel();
	/*	
		m.fillModelFromAFace(f1,"1");
		m.fillModelFromAFace(f2,"2");
		m.fillModelFromAFace(f3,"3");
		m.fillModelFromAFace(f4,"4");
		m.fillModelFromAFace(f5,"5");
		m.fillModelFromAFace(f6,"6");
		m.initModel("1");

		m2.fillModelFromAFace(f5,"5");
		m2.fillModelFromAFace(f6,"6");
		m2.initModel("2");
*/
//***************************************************************************

		//inicializa o Desktop
		
//      ***************************************************************************
   /*
        InterfacePostp intFrame = new InterfacePostp();
        intFrame.validate();
        intFrame.setModel(m);
        frame.addInternalFrame(intFrame);
      
        InterfacePostp intFrame2 = new InterfacePostp();
        intFrame2.validate();
        intFrame2.setModel(m2);
        frame.addInternalFrame(intFrame2);
    
        InterfacePostp intFrame3 = new InterfacePostp();
        intFrame3.validate();
        intFrame3.setModel(heModel());
        frame.addInternalFrame(intFrame3);
      
        InterfacePostp intFrame4 = new InterfacePostp();
        intFrame4.validate();
        intFrame4.setModel(heModel1());
        frame.addInternalFrame(intFrame4);
       
   
  
      InterfaceXYPlot xyframe = new InterfaceXYPlot();
      xyframe.validate();
      InterfaceXYPlot frame1 = new InterfaceXYPlot();
      frame1.validate();
      InterfaceXYPlot frame2 = new InterfaceXYPlot();
      frame2.validate();
      InterfaceXYPlot frame3 = new InterfaceXYPlot();
      frame3.validate();
      InterfaceXYPlot frame4 = new InterfaceXYPlot();
      frame4.validate();
      InterfaceXYPlot frame5 = new InterfaceXYPlot();
      frame5.validate();
      InterfaceXYPlot frame6 = new InterfaceXYPlot();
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
   */
      
	
	
//	*****************************************************************************
  
	@SuppressWarnings("unused")
	private static XYPlot[] createSequence(){ 
        
        // criando eixos    
        IPoint3d originX = new IPoint3d(1.0, 1.0);  
        IPoint3d endX= new IPoint3d(15.0, 1.0);
        Axis xx = new Axis("Tensao (uf/uc2)",originX,endX);
        xx.setMainMark(1.0);
        
        IPoint3d originY = new IPoint3d(1.0, 1.0); 
        IPoint3d endY= new IPoint3d(1.0, 9.0);  
        Axis yy = new Axis("Deformação (mm/mm)",originY,endY);
        yy.setMainMark(1.0);
        List<Axis> axis = new ArrayList<Axis>();
        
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
       
       IPoint3d inf2 = new IPoint3d(pt1.x,pt1.y);
       IPoint3d sup2 = new IPoint3d(pt15.x,pt15.y);
       
       ISequence seqOne = new ISequence("sequence#1",sequenceOne, inf1,sup1);
       ISequence seqTwo = new ISequence("sequence#2",sequenceTwo, inf2,sup2);
       List<ISequence> seqList = new ArrayList<ISequence>();
       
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
        IPoint3d p5 = new IPoint3d(7.0,6.5-(cont*0.2));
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
     
       // adicionando um grï¿½fico
       graphicTest[0] = new XYPlot("Exemplos", axis, seqList);
       

       return graphicTest;
    }
    
    @SuppressWarnings("unused")
	private static XYPlot createModel(){
//    	 criando pontos de origen do eixo x    
    	IPoint3d originX = new IPoint3d(1.0, 1.0);  
    	IPoint3d endX= new IPoint3d(8.0, 1.0);
//    	criando eixo x
    	Axis x = new Axis("Deformação (uc)",originX,endX);
//    	definindo as marcações principais do  eixo x
    	x.setMainMark(1.0);

//    	 criando pontos de origen do eixo y
    	IPoint3d originY = new IPoint3d(1.0, 1.0); 
    	IPoint3d endY= new IPoint3d(1.0, 8.0);  
//    	criando eixo x
    	Axis y = new Axis("Tensão (uf/uc2)",originY,endY);
//    	definindo as marcações principais do  eixo y
    	y.setMainMark(1.0);

//    	criando lista de eixos
    	List<Axis> axisList = new ArrayList<Axis>();

//    	adicionando eixos à lista
    	axisList.add(x);
    	axisList.add(y);

//    	  criando pontos de uma sequencia
    	IPoint3d pt1 = new IPoint3d(1.0,1.0);
    	IPoint3d pt2 = new IPoint3d(2.0,4.0);
    	IPoint3d pt3 = new IPoint3d(3.0,4.0);
    	IPoint3d pt4 = new IPoint3d(4.0,5.5);
    	IPoint3d pt5 = new IPoint3d(5.0,5.5);
    	IPoint3d pt6 = new IPoint3d(6.0,5.0);
    	IPoint3d pt7 = new IPoint3d(7.0,4.0);
//    	criando lista de pontos de uma sequencias
    	List<IPoint3d> pointsListOne = new ArrayList<IPoint3d>();
//    	adicionando pontos à lista
    	pointsListOne.add(pt1);
    	pointsListOne.add(pt2);
    	pointsListOne.add(pt3);
    	pointsListOne.add(pt4);
    	pointsListOne.add(pt6);  
    	pointsListOne.add(pt7);
//    	criando list de pontos de outra sequencia
    	List<IPoint3d> pointsListTwo = new ArrayList<IPoint3d>();
//    	adicionando pontos à lista
    	pointsListTwo.add(pt1);
    	pointsListTwo.add(pt4);
    	pointsListTwo.add(pt7);

//    	definindo limites superior e inferior da sequencia
    	IPoint3d inf2 = new IPoint3d(pt1.x,pt1.y);
    	IPoint3d sup2 = new IPoint3d(pt7.x,pt7.y);
//    	definindo limites superior e inferior da sequencia
    	IPoint3d inf1 = new IPoint3d(0.0,0.0);
    	IPoint3d sup1= new IPoint3d(10.0,10.0);

//    	criando as sequencias
    	ISequence sequenceOne = 
    			new ISequence("seq#1",pointsListOne, inf1,sup1);
    	ISequence sequenceTwo = 
    			new ISequence("seq#2",pointsListTwo, inf2,sup2);

//    	criando lista de sequencias
    	List<ISequence> sequenceList = new ArrayList<ISequence>();

//    	adicionando as sequencia à lista
    	sequenceList.add(sequenceOne);
    	sequenceList.add(sequenceTwo);

//    	criando o modelo gráfico
    	XYPlot graphicTest = new XYPlot("Exemplos", axisList, sequenceList);
    	
    	
    	return graphicTest;
    	
    }
    
    @SuppressWarnings("unused")
	private static XYPlot createPolinomio(){
//   	 criando pontos de origen do eixo x    
   	IPoint3d originX = new IPoint3d(-4, 0);  
   	IPoint3d endX= new IPoint3d(6, 0);
//   	criando eixo x
   	Axis x = new Axis("Deformação (uc)",originX,endX);
//   	definindo as marcações principais do  eixo x
   	x.setMainMark(1.0);

//   	 criando pontos de origen do eixo y
   	IPoint3d originY = new IPoint3d(0, -10.0); 
   	IPoint3d endY= new IPoint3d(0, 10.0);  
//   	criando eixo x
   	Axis y = new Axis("Tensão (uf/uc2)",originY,endY);
//   	definindo as marcações principais do  eixo y
   	y.setMainMark(1.0);

//   	criando lista de eixos
   	List<Axis> axisList = new ArrayList<Axis>();

//   	adicionando eixos à lista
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
   
//   	definindo limites superior e inferior da sequencia
   	IPoint3d inf2 = new IPoint3d(0,0);
   	IPoint3d sup2 = new IPoint3d(0,0);
//   	definindo limites superior e inferior da sequencia
   	IPoint3d inf1 = new IPoint3d(0.0,0.0);
   	IPoint3d sup1= new IPoint3d(10.0,10.0);

//   	criando as sequencias
   	ISequence sequenceOne = 
   			new ISequence("seq#1",pointsListOne, inf1,sup1);
   	
//   	criando lista de sequencias
   	List<ISequence> sequenceList = new ArrayList<ISequence>();

//   	adicionando as sequencia à lista
   	sequenceList.add(sequenceOne);
   

//   	criando o modelo gráfico
   	XYPlot graphicTest = new XYPlot("Exemplos", axisList, sequenceList);
   	
   	
   	return graphicTest;
   	
   } 
    
    @SuppressWarnings("unused")
	private static XYPlot createPolinomioTwo(){
//  	 criando pontos de origen do eixo x    
  	IPoint3d originX = new IPoint3d(-5, 0);  
  	IPoint3d endX= new IPoint3d(5, 0);
//  	criando eixo x
  	Axis x = new Axis("Deformação (uc)",originX,endX);
//  	definindo as marcações principais do  eixo x
  	x.setMainMark(1.0);

//  	 criando pontos de origen do eixo y
  	IPoint3d originY = new IPoint3d(0, -10.0); 
  	IPoint3d endY= new IPoint3d(0, 14.0);  
//  	criando eixo x
  	Axis y = new Axis("Tensão (uf/uc2)",originY,endY);
//  	definindo as marcações principais do  eixo y
  	y.setMainMark(1.0);

//  	criando lista de eixos
  	List<Axis> axisList = new ArrayList<Axis>();

//  	adicionando eixos à lista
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
  
//  	definindo limites superior e inferior da sequencia
  	IPoint3d inf2 = new IPoint3d(0,0);
  	IPoint3d sup2 = new IPoint3d(0,0);
//  	definindo limites superior e inferior da sequencia
  	IPoint3d inf1 = new IPoint3d(0.0,0.0);
  	IPoint3d sup1= new IPoint3d(10.0,10.0);

//  	criando as sequencias
  	ISequence sequenceOne = 
  			new ISequence("seq#1",pointsListOne, inf1,sup1);
  	
//  	criando lista de sequencias
  	List<ISequence> sequenceList = new ArrayList<ISequence>();

//  	adicionando as sequencia à lista
  	sequenceList.add(sequenceOne);
  

//  	criando o modelo gráfico
  	XYPlot graphicTest = new XYPlot("Exemplos", axisList, sequenceList);
  	
  	
  	return graphicTest;
  	
  } 
    
    @SuppressWarnings("unused")
	private static XYPlot createTrigonTwo(){
// 	 criando pontos de origen do eixo x    
 	IPoint3d originX = new IPoint3d(-10, 0);  
 	IPoint3d endX= new IPoint3d(11, 0);
// 	criando eixo x
 	Axis x = new Axis("Deformação (uc)",originX,endX);
// 	definindo as marcações principais do  eixo x
 	x.setMainMark(1.0);

// 	 criando pontos de origen do eixo y
 	IPoint3d originY = new IPoint3d(0, -5.0); 
 	IPoint3d endY= new IPoint3d(0, 5.0);  
// 	criando eixo x
 	Axis y = new Axis("Tensão (uf/uc2)",originY,endY);
// 	definindo as marcações principais do  eixo y
 	y.setMainMark(1.0);

// 	criando lista de eixos
 	List<Axis> axisList = new ArrayList<Axis>();

// 	adicionando eixos à lista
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
 
// 	definindo limites superior e inferior da sequencia
 	IPoint3d inf2 = new IPoint3d(0,0);
 	IPoint3d sup2 = new IPoint3d(0,0);
// 	definindo limites superior e inferior da sequencia
 	IPoint3d inf1 = new IPoint3d(0.0,0.0);
 	IPoint3d sup1= new IPoint3d(10.0,10.0);

// 	criando as sequencias
 	ISequence sequenceOne = 
 			new ISequence("seq#1",pointsListOne, inf1,sup1);
// 	criando as sequencias
 	ISequence sequenceTwo = 
 			new ISequence("seq#1",pointsListTwo, inf1,sup1);
 	
// 	criando lista de sequencias
 	List<ISequence> sequenceList = new ArrayList<ISequence>();

// 	adicionando as sequencia à lista
 	sequenceList.add(sequenceOne);
 	sequenceList.add(sequenceTwo);
 

// 	criando o modelo gráfico
 	XYPlot graphicTest = new XYPlot("Exemplos", axisList, sequenceList);
 	
 	
 	return graphicTest;
 	
 }   
    
    @SuppressWarnings("unused")
	private static XYPlot createTrigon(){
//    	 criando pontos de origen do eixo x    
    	IPoint3d originX = new IPoint3d(-10, 0);  
    	IPoint3d endX= new IPoint3d(8, 0);
//    	criando eixo x
    	Axis x = new Axis("Deformação (uc)",originX,endX);
//    	definindo as marcações principais do  eixo x
    	x.setMainMark(1.0);

//    	 criando pontos de origen do eixo y
    	IPoint3d originY = new IPoint3d(0, -5.0); 
    	IPoint3d endY= new IPoint3d(0, 5.0);  
//    	criando eixo x
    	Axis y = new Axis("Tensão (uf/uc2)",originY,endY);
//    	definindo as marcações principais do  eixo y
    	y.setMainMark(1.0);

//    	criando lista de eixos
    	List<Axis> axisList = new ArrayList<Axis>();

//    	adicionando eixos à lista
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
    
//    	definindo limites superior e inferior da sequencia
    	IPoint3d inf2 = new IPoint3d(0,0);
    	IPoint3d sup2 = new IPoint3d(0,0);
//    	definindo limites superior e inferior da sequencia
    	IPoint3d inf1 = new IPoint3d(0.0,0.0);
    	IPoint3d sup1= new IPoint3d(10.0,10.0);

//    	criando as sequencias
    	ISequence sequenceOne = 
    			new ISequence("seq#1",pointsListOne, inf1,sup1);
    	
//    	criando lista de sequencias
    	List<ISequence> sequenceList = new ArrayList<ISequence>();

//    	adicionando as sequencia à lista
    	sequenceList.add(sequenceOne);
    

//    	criando o modelo gráfico
    	XYPlot graphicTest = new XYPlot("Exemplos", axisList, sequenceList);
    	
    	
    	return graphicTest;
    	
    }   
    
    
    @SuppressWarnings("unused")
	private static XYPlot naoLinear(){
//    	 criando pontos de origen do eixo x    
    	IPoint3d originX = new IPoint3d(0, 0);  
    	IPoint3d endX= new IPoint3d(2, 0);
//    	criando eixo x
    	Axis x = new Axis("Deformação (uc)",originX,endX);
//    	definindo as marcações principais do  eixo x
    	x.setMainMark(0.1);

//    	 criando pontos de origen do eixo y
    	IPoint3d originY = new IPoint3d(0, 0); 
    	IPoint3d endY= new IPoint3d(0, 1.5);  
//    	criando eixo x
    	Axis y = new Axis("Tensão (uf/uc2)",originY,endY);
//    	definindo as marcações principais do  eixo y
    	y.setMainMark(0.1);

//    	criando lista de eixos
    	List<Axis> axisList = new ArrayList<Axis>();

//    	adicionando eixos à lista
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
    
//    	definindo limites superior e inferior da sequencia
    	IPoint3d inf2 = new IPoint3d(0,0);
    	IPoint3d sup2 = new IPoint3d(0,0);
//    	definindo limites superior e inferior da sequencia
    	IPoint3d inf1 = new IPoint3d(0.0,0.0);
    	IPoint3d sup1= new IPoint3d(10.0,10.0);

//    	criando as sequencias
    	ISequence sequenceOne = 
    			new ISequence("seq#1",pointsListOne, inf1,sup1);
    	
    	ISequence sequenceTwo = 
			new ISequence("seq#2",pointsListTwo, inf1,sup1);
    	
    	ISequence sequenceThree = 
			new ISequence("seq#3",pointsListThree, inf1,sup1);
    	
    	ISequence sequenceFour = 
			new ISequence("seq#4",pointsListFour, inf1,sup1);
    	
    	ISequence sequenceFive = 
			new ISequence("seq#5",pointsListFive, inf1,sup1);
    	
    	ISequence sequenceSix = 
			new ISequence("seq#6",pointsListSix, inf1,sup1);
    	
    	ISequence sequenceSeven = 
			new ISequence("seq#7",pointsListSeven, inf1,sup1);
    	
    	
    	
//    	criando lista de sequencias
    	List<ISequence> sequenceList = new ArrayList<ISequence>();

//    	adicionando as sequencia à lista
    	sequenceList.add(sequenceOne);
    	sequenceList.add(sequenceTwo);
    	sequenceList.add(sequenceThree);
    	sequenceList.add(sequenceFour);
    	sequenceList.add(sequenceFive);
    	sequenceList.add(sequenceSix);
    	sequenceList.add(sequenceSeven);
    	
    

//    	criando o modelo gráfico
    	XYPlot graphicTest = new XYPlot("Exemplos", axisList, sequenceList);
    	
    	
    	return graphicTest;
    	
    }   
    
    @SuppressWarnings("unused")
	private static HalfEdgeModel heModel(){
   	
    	IPoint3d p1 = new IPoint3d(0,0);	Vertex v1 = new Vertex("1",p1);
        IPoint3d p2 = new IPoint3d(2,0);	Vertex v2 = new Vertex("2",p2);
        IPoint3d p3 = new IPoint3d(4,0);	Vertex v3 = new Vertex("3",p3);
        IPoint3d p4 = new IPoint3d(6,0);	Vertex v4 = new Vertex("4",p4);
        IPoint3d p5 = new IPoint3d(8,0);    Vertex v5 = new Vertex("5",p5);
        IPoint3d p6 = new IPoint3d(10,0);	Vertex v6 = new Vertex("6",p6);
        
        IPoint3d p7 = new IPoint3d(0,1);	Vertex v7 = new Vertex("7",p7);
        IPoint3d p8 = new IPoint3d(2,1);	Vertex v8 = new Vertex("8",p8);
        IPoint3d p9 = new IPoint3d(4,1);	Vertex v9 = new Vertex("9",p9);
        IPoint3d p10 = new IPoint3d(6,1);	Vertex v10 = new Vertex("10",p10);
        IPoint3d p11 = new IPoint3d(8,1);	Vertex v11 = new Vertex("11",p11);
        IPoint3d p12 = new IPoint3d(10,1);	Vertex v12 = new Vertex("12",p12);
    	
        IPoint3d p13 = new IPoint3d(0,2);	Vertex v13 = new Vertex("13",p13);
        IPoint3d p14 = new IPoint3d(2,2);	Vertex v14 = new Vertex("14",p14);
        IPoint3d p15 = new IPoint3d(4,2);	Vertex v15 = new Vertex("15",p15);
        IPoint3d p16 = new IPoint3d(6,2);	Vertex v16 = new Vertex("16",p16);
        IPoint3d p17 = new IPoint3d(8,2);	Vertex v17 = new Vertex("17",p17);
        IPoint3d p18 = new IPoint3d(10,2);	Vertex v18 = new Vertex("18",p18);
    	
        IPoint3d p19 = new IPoint3d(0,3);	Vertex v19 = new Vertex("19",p19);
        IPoint3d p20 = new IPoint3d(2,3);	Vertex v20 = new Vertex("20",p20);
        IPoint3d p21 = new IPoint3d(4,3);	Vertex v21 = new Vertex("21",p21);
        IPoint3d p22 = new IPoint3d(6,3);	Vertex v22 = new Vertex("22",p22);
        IPoint3d p23 = new IPoint3d(8,3);	Vertex v23 = new Vertex("23",p23);
        IPoint3d p24 = new IPoint3d(10,3);	Vertex v24 = new Vertex("24",p24);
        
        IPoint3d p25 = new IPoint3d(0,4);	Vertex v25 = new Vertex("25",p25);
        IPoint3d p26 = new IPoint3d(2,4);	Vertex v26 = new Vertex("26",p26);
        IPoint3d p27 = new IPoint3d(4,4);	Vertex v27 = new Vertex("27",p27);
        IPoint3d p28= new IPoint3d(6,4);	Vertex v28 = new Vertex("28",p28);
        IPoint3d p29 = new IPoint3d(8,4);	Vertex v29 = new Vertex("29",p29);
        IPoint3d p30 = new IPoint3d(10,4);	Vertex v30 = new Vertex("30",p30);
    	
        IPoint3d p31 = new IPoint3d(0,5);	Vertex v31 = new Vertex("31",p31);
        IPoint3d p32 = new IPoint3d(2,5);	Vertex v32 = new Vertex("32",p32);
        IPoint3d p33 = new IPoint3d(4,5);	Vertex v33 = new Vertex("33",p33);
        IPoint3d p34 = new IPoint3d(6,5);	Vertex v34 = new Vertex("34",p34);
        IPoint3d p35 = new IPoint3d(8,5);	Vertex v35 = new Vertex("35",p35);
        IPoint3d p36 = new IPoint3d(10,5);	Vertex v36 = new Vertex("36",p36);
    	
        
        LinkedList<Vertex> f1 = new LinkedList<Vertex>();	
		f1.add(v1);							
		f1.add(v2);							
		f1.add(v8);							
		f1.add(v7);							
        
		LinkedList<Vertex> f2 = new LinkedList<Vertex>();	
		f2.add(v2);							
		f2.add(v3);							
		f2.add(v9);							
		f2.add(v8);							
        
		LinkedList<Vertex> f3 = new LinkedList<Vertex>();
		f3.add(v3);
		f3.add(v4);
		f3.add(v10);
		f3.add(v9);
		
		LinkedList<Vertex> f4 = new LinkedList<Vertex>();
		f4.add(v4);
		f4.add(v5);
		f4.add(v11);
		f4.add(v10);
		
		LinkedList<Vertex> f5 = new LinkedList<Vertex>();
		f5.add(v5);
		f5.add(v6);
		f5.add(v12);
		f5.add(v11);
                
		LinkedList<Vertex> f6 = new LinkedList<Vertex>();
		f6.add(v7);
		f6.add(v8);
		f6.add(v14);
		f6.add(v13);
		
		LinkedList<Vertex> f7 = new LinkedList<Vertex>();
		f7.add(v8);
		f7.add(v9);
		f7.add(v15);
		f7.add(v14);
		
		LinkedList<Vertex> f8 = new LinkedList<Vertex>();
		f8.add(v9);
		f8.add(v10);
		f8.add(v16);
		f8.add(v15);
		
		LinkedList<Vertex> f9 = new LinkedList<Vertex>();
		f9.add(v10);
		f9.add(v11);
		f9.add(v17);
		f9.add(v16);
		
		LinkedList<Vertex> f10 = new LinkedList<Vertex>();
		f10.add(v11);
		f10.add(v12);
		f10.add(v18);
		f10.add(v17);
		
		LinkedList<Vertex> f11 = new LinkedList<Vertex>();
		f11.add(v13);
		f11.add(v14);
		f11.add(v20);
		f11.add(v19);
		
		LinkedList<Vertex> f12 = new LinkedList<Vertex>();
		f12.add(v14);
		f12.add(v15);
		f12.add(v21);
		f12.add(v20);
		
		LinkedList<Vertex> f13 = new LinkedList<Vertex>();
		f13.add(v15);
		f13.add(v16);
		f13.add(v22);
		f13.add(v21);
		
		LinkedList<Vertex> f14 = new LinkedList<Vertex>();
		f14.add(v16);
		f14.add(v17);
		f14.add(v23);
		f14.add(v22);
		
		LinkedList<Vertex> f15 = new LinkedList<Vertex>();
		f15.add(v17);
		f15.add(v18);
		f15.add(v24);
		f15.add(v23);
	
		LinkedList<Vertex> f16 = new LinkedList<Vertex>();
		f16.add(v19);
		f16.add(v20);
		f16.add(v26);
		f16.add(v25);
		
		LinkedList<Vertex> f17 = new LinkedList<Vertex>();
		f17.add(v20);
		f17.add(v21);
		f17.add(v27);
		f17.add(v26);
		
		LinkedList<Vertex> f18 = new LinkedList<Vertex>();
		f18.add(v21);
		f18.add(v22);
		f18.add(v28);
		f18.add(v27);
		
		LinkedList<Vertex> f19 = new LinkedList<Vertex>();
		f19.add(v22);
		f19.add(v23);
		f19.add(v29);
		f19.add(v28);
		
		LinkedList<Vertex> f20 = new LinkedList<Vertex>();
		f20.add(v23);
		f20.add(v24);
		f20.add(v30);
		f20.add(v29);
		
		LinkedList<Vertex> f21 = new LinkedList<Vertex>();
		f21.add(v25);
		f21.add(v26);
		f21.add(v32);
		f21.add(v31);
		
		LinkedList<Vertex> f22 = new LinkedList<Vertex>();
		f22.add(v26);
		f22.add(v27);
		f22.add(v33);
		f22.add(v32);
		
		LinkedList<Vertex> f23 = new LinkedList<Vertex>();
		f23.add(v27);
		f23.add(v28);
		f23.add(v34);
		f23.add(v33);
		
		LinkedList<Vertex> f24 = new LinkedList<Vertex>();
		f24.add(v28);
		f24.add(v29);
		f24.add(v35);
		f24.add(v34);
		
		LinkedList<Vertex> f25 = new LinkedList<Vertex>();
		f25.add(v29);
		f25.add(v30);
		f25.add(v36);
		f25.add(v35);
		
		HalfEdgeModel m = new HalfEdgeModel();
		
		/*
		m.fillModelFromAFace(f1,"1");
		m.fillModelFromAFace(f2,"2");
		m.fillModelFromAFace(f3,"3");
		m.fillModelFromAFace(f4,"4");
		m.fillModelFromAFace(f5,"5");
		m.fillModelFromAFace(f6,"6");
		m.fillModelFromAFace(f7,"7");
		m.fillModelFromAFace(f8,"8");
		m.fillModelFromAFace(f9,"9");
		m.fillModelFromAFace(f10,"10");
		m.fillModelFromAFace(f11,"11");
		m.fillModelFromAFace(f12,"12");
		m.fillModelFromAFace(f13,"13");
		m.fillModelFromAFace(f14,"14");
		m.fillModelFromAFace(f15,"15");
		m.fillModelFromAFace(f16,"16");
		m.fillModelFromAFace(f17,"17");
		m.fillModelFromAFace(f18,"18");
		m.fillModelFromAFace(f19,"19");
		m.fillModelFromAFace(f20,"20");
		m.fillModelFromAFace(f21,"21");
		m.fillModelFromAFace(f22,"22");
		m.fillModelFromAFace(f23,"23");
		m.fillModelFromAFace(f24,"24");
		m.fillModelFromAFace(f25,"25");
		
		m.initModel("10");
		*/
		
    	return m;
    }
    
    
    @SuppressWarnings("unused")
	private static HalfEdgeModel heModel1(){
   	
    	IPoint3d p1 = new IPoint3d(0,0);	Vertex v1 = new Vertex("1",p1);
        IPoint3d p2 = new IPoint3d(2,0);	Vertex v2 = new Vertex("2",p2);
        IPoint3d p3 = new IPoint3d(4,0);	Vertex v3 = new Vertex("3",p3);
        IPoint3d p4 = new IPoint3d(6,0);	Vertex v4 = new Vertex("4",p4);
        IPoint3d p5 = new IPoint3d(8,0);    Vertex v5 = new Vertex("5",p5);
        IPoint3d p6 = new IPoint3d(10,0);	Vertex v6 = new Vertex("6",p6);
        
        IPoint3d p7 = new IPoint3d(0,1);	Vertex v7 = new Vertex("7",p7);
        IPoint3d p8 = new IPoint3d(2,1);	//Vertex v8 = new Vertex("8",p8);
        IPoint3d p9 = new IPoint3d(4,1);	Vertex v9 = new Vertex("9",p9);
        IPoint3d p10 = new IPoint3d(6,1);	Vertex v10 = new Vertex("10",p10);
        IPoint3d p11 = new IPoint3d(8,1);	Vertex v11 = new Vertex("11",p11);
        IPoint3d p12 = new IPoint3d(10,1);	Vertex v12 = new Vertex("12",p12);
    	
        IPoint3d p13 = new IPoint3d(0,2);	Vertex v13 = new Vertex("13",p13);
        IPoint3d p14 = new IPoint3d(2,2);	Vertex v14 = new Vertex("14",p14);
        IPoint3d p15 = new IPoint3d(4,2);	Vertex v15 = new Vertex("15",p15);
        IPoint3d p16 = new IPoint3d(6,2);	Vertex v16 = new Vertex("16",p16);
        IPoint3d p17 = new IPoint3d(8,2);	Vertex v17 = new Vertex("17",p17);
        IPoint3d p18 = new IPoint3d(10,2);	Vertex v18 = new Vertex("18",p18);
    	
        IPoint3d p19 = new IPoint3d(0,3);	Vertex v19 = new Vertex("19",p19);
        IPoint3d p20 = new IPoint3d(2,3);	Vertex v20 = new Vertex("20",p20);
        IPoint3d p21 = new IPoint3d(4,3);	Vertex v21 = new Vertex("21",p21);
        IPoint3d p22 = new IPoint3d(6,3);	Vertex v22 = new Vertex("22",p22);
        IPoint3d p23 = new IPoint3d(8,3);	Vertex v23 = new Vertex("23",p23);
        IPoint3d p24 = new IPoint3d(10,3);	Vertex v24 = new Vertex("24",p24);
        
        IPoint3d p25 = new IPoint3d(0,4);	Vertex v25 = new Vertex("25",p25);
        IPoint3d p26 = new IPoint3d(2,4);	Vertex v26 = new Vertex("26",p26);
        IPoint3d p27 = new IPoint3d(4,4);	Vertex v27 = new Vertex("27",p27);
        IPoint3d p28= new IPoint3d(6,4);	Vertex v28 = new Vertex("28",p28);
        IPoint3d p29 = new IPoint3d(8,4);	Vertex v29 = new Vertex("29",p29);
        IPoint3d p30 = new IPoint3d(10,4);	Vertex v30 = new Vertex("30",p30);
    	
        IPoint3d p31 = new IPoint3d(0,5);	Vertex v31 = new Vertex("31",p31);
        IPoint3d p32 = new IPoint3d(2,5);	Vertex v32 = new Vertex("32",p32);
        IPoint3d p33 = new IPoint3d(4,5);	Vertex v33 = new Vertex("33",p33);
        IPoint3d p34 = new IPoint3d(6,5);	Vertex v34 = new Vertex("34",p34);
        IPoint3d p35 = new IPoint3d(8,5);	Vertex v35 = new Vertex("35",p35);
        IPoint3d p36 = new IPoint3d(10,5);	Vertex v36 = new Vertex("36",p36);
    	
        
        LinkedList<Vertex> f1 = new LinkedList<Vertex>();	
		f1.add(v1);							
		f1.add(v2);							
		f1.add(v3);							
		f1.add(v14);
		
		LinkedList<Vertex> f2 = new LinkedList<Vertex>();	
		f2.add(v1);							
		f2.add(v14);							
		f2.add(v25);	
		f2.add(v19);
		f2.add(v13);
		f2.add(v7);
        
		LinkedList<Vertex> f3 = new LinkedList<Vertex>();
		f3.add(v14);
		f3.add(v20);
		f3.add(v26);
		f3.add(v32);
		f3.add(v25);
		
		LinkedList<Vertex> f4 = new LinkedList<Vertex>();
		f4.add(v25);
		f4.add(v32);
		f4.add(v31);
		
		LinkedList<Vertex> f5 = new LinkedList<Vertex>();
		f5.add(v3);
		f5.add(v9);
		f5.add(v15);
		f5.add(v21);
		f5.add(v14);
                
		LinkedList<Vertex> f6 = new LinkedList<Vertex>();
		f6.add(v14);
		f6.add(v21);
		f6.add(v27);
		f6.add(v33);
		
		LinkedList<Vertex> f7 = new LinkedList<Vertex>();
		f7.add(v14);
		f7.add(v33);
		f7.add(v32);
		f7.add(v26);
		f7.add(v20);
		
		LinkedList<Vertex> f8 = new LinkedList<Vertex>();
		f8.add(v3);
		f8.add(v4);
		f8.add(v15);
		f8.add(v9);
		
		LinkedList<Vertex> f9 = new LinkedList<Vertex>();
		f9.add(v4);
		f9.add(v10);
		f9.add(v16);
		f9.add(v22);
		f9.add(v15);
		
		LinkedList<Vertex> f10 = new LinkedList<Vertex>();
		f10.add(v22);
		f10.add(v33);
		f10.add(v27);
		f10.add(v21);
		
		LinkedList<Vertex> f11 = new LinkedList<Vertex>();
		f11.add(v22);
		f11.add(v28);
		f11.add(v34);
		f11.add(v33);
				
		LinkedList<Vertex> f12 = new LinkedList<Vertex>();
		f12.add(v4);
		f12.add(v5);
		f12.add(v11);
		f12.add(v17);
		f12.add(v4);
		
		LinkedList<Vertex> f13 = new LinkedList<Vertex>();
		f13.add(v4);
		f13.add(v17);
		f13.add(v22);
		f13.add(v16);
		f13.add(v10);
		
		LinkedList<Vertex> f14 = new LinkedList<Vertex>();
		f14.add(v17);
		f14.add(v23);
		f14.add(v29);
		f14.add(v35);
		f14.add(v22);
		
		LinkedList<Vertex> f15 = new LinkedList<Vertex>();
		f15.add(v22);
		f15.add(v35);
		f15.add(v34);
		f15.add(v28);
		
		LinkedList<Vertex> f17 = new LinkedList<Vertex>();
		f17.add(v5);
		f17.add(v6);
		f17.add(v12);
				
		LinkedList<Vertex> f18 = new LinkedList<Vertex>();
		f18.add(v5);
		f18.add(v12);
		f18.add(v23);
		f18.add(v17);
		f18.add(v11);
		
		LinkedList<Vertex> f19 = new LinkedList<Vertex>();
		f19.add(v12);
		f19.add(v18);
		f19.add(v24);
		f19.add(v30);
		f19.add(v36);
		f19.add(v23);
		
		LinkedList<Vertex> f20 = new LinkedList<Vertex>();
		f20.add(v23);
		f20.add(v36);
		f20.add(v35);
		f20.add(v29);
		
		HalfEdgeModel m = new HalfEdgeModel();
		/*	
		m.fillModelFromAFace(f1,"1");
		m.fillModelFromAFace(f2,"2");
		m.fillModelFromAFace(f3,"3");
		m.fillModelFromAFace(f4,"4");
		m.fillModelFromAFace(f5,"5");
		m.fillModelFromAFace(f6,"6");
		m.fillModelFromAFace(f7,"7");
		m.fillModelFromAFace(f8,"8");
		m.fillModelFromAFace(f9,"9");
		m.fillModelFromAFace(f10,"10");
		m.fillModelFromAFace(f11,"11");
		m.fillModelFromAFace(f12,"12");
		m.fillModelFromAFace(f13,"13");
		m.fillModelFromAFace(f14,"14");
		m.fillModelFromAFace(f15,"15");
		m.fillModelFromAFace(f17,"17");
		m.fillModelFromAFace(f19,"19");
		m.fillModelFromAFace(f20,"20");
		*/
		
		
		m.initModel("10");
		
		
    	return m;
    }
    
    
    
    
    
}