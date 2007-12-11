/*
* INSANE - Interactive Structural Analysis Environment
*
* Copyright (C) 2003-2005
* Universidade Federal de Minas Gerais
* Escola de Engenharia
* Departamento de Engenharia de Estruturas
* 
* Author's email :    insane@dees.ufmg.br
* Author's website :  http://www.dees.ufmg.br/insane
* 
* This program is free software; you can redistribute it and/or
* modify it under the terms of the GNU General Public License
* as published by the Free Software Foundation; either version 2
* of the License, or any later version.
* 
* This program is distributed in the hope that it will be useful,
* but WITHOUT ANY WARRANTY; without even the implied warranty of
* MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
* GNU General Public License for more details.
* 
* You should have received a copy of the GNU General Public License
* along with this program; if not, write to the Free Software
* Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
*/
package br.ufmg.dees.insane.xyplot;

import java.util.ArrayList;
import java.util.List;

import junit.framework.TestCase;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.xyplot.model.Axis;
import br.ufmg.dees.insane.xyplot.model.ISequence;
import br.ufmg.dees.insane.xyplot.model.XYPlot;

/** A class representing 
 * @author Samuel
 * @since 03/10/2005
 */
public class XYPlotTest extends TestCase {

	IPoint3d originX;
	IPoint3d endX;
	IPoint3d originY;
	IPoint3d endY;
	Axis x;
	Axis y;
	IPoint3d pt1;
	IPoint3d pt2;
	IPoint3d pt3;
	IPoint3d pt4;
	IPoint3d pt5;
	IPoint3d pt6;
	IPoint3d pt7;
	ISequence sequenceOne;
	ISequence sequenceTwo;
	XYPlot graphicTest;
	ArrayList<Axis> axisList;
	List<IPoint3d> pointsListOne;
	List<IPoint3d> pointsListTwo;
	ArrayList<ISequence> sequenceList;
	
    /*
     * @see TestCase#setUp()
     */
    @Override
	protected void setUp()throws Exception {
//   	 criando pontos de origen do eixo x    
    	originX = new IPoint3d(1.0, 1.0);  
    	endX = new IPoint3d(8.0, 1.0);
//    	criando eixo x
    	x = new Axis("Deforma��o (uc)",originX,endX);
//    	definindo as marca��es principais do  eixo x
    	x.setMainMark(1.0);

//    	 criando pontos de origen do eixo y
    	originY = new IPoint3d(1.0, 1.0); 
    	endY= new IPoint3d(1.0, 8.0);  
//    	criando eixo x
    	y = new Axis("Tens�o (uf/uc2)",originY,endY);
//    	definindo as marca��es principais do  eixo y
    	y.setMainMark(1.0);

//    	criando lista de eixos
    	axisList = new ArrayList<Axis>();

//    	adicionando eixos � lista
    	axisList.add(x);
    	axisList.add(y);

//    	  criando pontos de uma sequencia
    	pt1 = new IPoint3d(1.0,1.0);
    	pt2 = new IPoint3d(2.0,4.0);
    	pt3 = new IPoint3d(3.0,4.0);
    	pt4 = new IPoint3d(4.0,5.5);
    	pt5 = new IPoint3d(5.0,5.5);
    	pt6 = new IPoint3d(6.0,5.0);
    	pt7 = new IPoint3d(7.0,4.0);
//    	criando lista de pontos de uma sequencias
    	pointsListOne = new ArrayList<IPoint3d>();
//    	adicionando pontos � lista
    	pointsListOne.add(pt1);
    	pointsListOne.add(pt2);
    	pointsListOne.add(pt3);
    	pointsListOne.add(pt4);
    	pointsListOne.add(pt6);  
    	pointsListOne.add(pt7);
//    	criando list de pontos de outra sequencia
    	pointsListTwo = new ArrayList<IPoint3d>();
//    	adicionando pontos � lista
    	pointsListTwo.add(pt1);
    	pointsListTwo.add(pt4);
    	pointsListTwo.add(pt7);

//    	definindo limites superior e inferior da sequencia
    	IPoint3d inf2 = new IPoint3d(pt1.getX(),pt1.getY());
    	IPoint3d sup2 = new IPoint3d(pt7.getX(),pt7.getY());
//    	definindo limites superior e inferior da sequencia
    	IPoint3d inf1 = new IPoint3d(0.0,0.0);
    	IPoint3d sup1= new IPoint3d(10.0,10.0);

//    	criando as sequencias
    	sequenceOne = 
    			new ISequence("seq#1",pointsListOne, inf1,sup1);
    	sequenceTwo = 
    			new ISequence("seq#2",pointsListTwo, inf2,sup2);

//    	criando lista de sequencias
    	sequenceList = new ArrayList<ISequence>();

//    	adicionando as sequencia � lista
    	sequenceList.add(sequenceOne);
    	sequenceList.add(sequenceTwo);

//    	criando o modelo gr�fico
    	graphicTest = new XYPlot("Exemplos", axisList, sequenceList);
    }
   
    /*	Testa os m�todo getFaces(). O m�todo retorna as faces 
     *  incidentes em um determinado vertice. 
     */
    public void testNumbersListGraphicsElements(){
    	assertEquals("error",2,this.graphicTest.getSequencesList().size(),0);
    	assertEquals("error",6,this.graphicTest.getSequence(0).getNumberOfPoints(),0);
    	assertEquals("error",3,this.graphicTest.getSequence(1).getNumberOfPoints(),0);
    	assertEquals("error",2,this.graphicTest.getAxisList().size(),0);
    }

    public void testPointsList() {
    	
    	IPoint3d p1 = new IPoint3d(1.0,1.0);
    	IPoint3d p2 = new IPoint3d(2.0,4.0);
    	IPoint3d p3 = new IPoint3d(3.0,4.0);
    	IPoint3d p4 = new IPoint3d(4.0,5.5);
    	//IPoint3d p5 = new IPoint3d(5.0,5.5);
    	IPoint3d p6 = new IPoint3d(6.0,5.0);
    	IPoint3d p7 = new IPoint3d(7.0,4.0);
    	
    	assertEquals("error",p1.getX(),this.graphicTest.getSequence(0).getPoint(0).getX(),0);
    	assertEquals("error",p1.getY(),this.graphicTest.getSequence(0).getPoint(0).getY(),0);
    	assertEquals("error",p2.getX(),this.graphicTest.getSequence(0).getPoint(1).getX(),0);
    	assertEquals("error",p2.getY(),this.graphicTest.getSequence(0).getPoint(1).getY(),0);
    	assertEquals("error",p3.getX(),this.graphicTest.getSequence(0).getPoint(2).getX(),0);
    	assertEquals("error",p3.getY(),this.graphicTest.getSequence(0).getPoint(2).getY(),0);
    	assertEquals("error",p4.getX(),this.graphicTest.getSequence(0).getPoint(3).getX(),0);
    	assertEquals("error",p4.getY(),this.graphicTest.getSequence(0).getPoint(3).getY(),0);
    	assertEquals("error",p6.getX(),this.graphicTest.getSequence(0).getPoint(4).getX(),0);
    	assertEquals("error",p6.getY(),this.graphicTest.getSequence(0).getPoint(4).getY(),0);
    	assertEquals("error",p7.getX(),this.graphicTest.getSequence(0).getPoint(5).getX(),0);
    	assertEquals("error",p7.getY(),this.graphicTest.getSequence(0).getPoint(5).getY(),0);
    	
    	assertEquals("error",p1.getX(),this.graphicTest.getSequence(1).getPoint(0).getX(),0);
    	assertEquals("error",p1.getY(),this.graphicTest.getSequence(1).getPoint(0).getY(),0);
    	assertEquals("error",p4.getX(),this.graphicTest.getSequence(1).getPoint(1).getX(),0);
    	assertEquals("error",p4.getY(),this.graphicTest.getSequence(1).getPoint(1).getY(),0);
    	assertEquals("error",p7.getX(),this.graphicTest.getSequence(1).getPoint(2).getX(),0);
    	assertEquals("error",p7.getY(),this.graphicTest.getSequence(1).getPoint(2).getY(),0);
    	
    }
    
    public void testAxis() {
    	//eixo x
    	assertEquals("error",1.0,this.graphicTest.getAxis(0).getP1().getX(),0);
    	assertEquals("error",1.0,this.graphicTest.getAxis(0).getP1().getY(),0);
    	assertEquals("error",8.0,this.graphicTest.getAxis(0).getP2().getX(),0);
    	assertEquals("error",1.0,this.graphicTest.getAxis(0).getP2().getY(),0);
    	assertEquals("error",1.0,this.graphicTest.getAxis(0).getMainMark(),0);
    	assertEquals("error",0,this.graphicTest.getAxis(0).getSecondaryMark(),0);
    	assertEquals("error","Deforma��o (uc)",this.graphicTest.getAxis(0).getLabel());
    	//eixo y
    	assertEquals("error",1.0,this.graphicTest.getAxis(1).getP1().getX(),0);
    	assertEquals("error",1.0,this.graphicTest.getAxis(1).getP1().getY(),0);
    	assertEquals("error",1.0,this.graphicTest.getAxis(1).getP2().getX(),0);
    	assertEquals("error",8.0,this.graphicTest.getAxis(1).getP2().getY(),0);
    	assertEquals("error",1.0,this.graphicTest.getAxis(1).getMainMark(),0);
    	assertEquals("error",0,this.graphicTest.getAxis(1).getSecondaryMark(),0);
    	assertEquals("error","Tens�o (uf/uc2)",this.graphicTest.getAxis(1).getLabel());
   
    }

    public void testSequences() {
    	assertEquals("error",3,this.graphicTest.getSequence(0).indexOf(this.graphicTest.getSequence(0).getPoint(3)),0);
    	assertEquals("error",this.pt4,this.graphicTest.getSequence(0).getPoint(3));
    	assertEquals("error",this.pt6,this.graphicTest.getSequence(0).getPoint(4));
    	assertEquals("error","seq#1",this.graphicTest.getSequence(0).getLabel());
    }
    
    public void testXYPlot() {
        
    }
}
