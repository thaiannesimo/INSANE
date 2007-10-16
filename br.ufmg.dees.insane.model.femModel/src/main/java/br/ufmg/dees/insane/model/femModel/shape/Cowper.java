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
package br.ufmg.dees.insane.model.femModel.shape;

import java.io.Serializable;
import java.util.ArrayList;

import br.ufmg.dees.insane.model.femModel.node.ElementArea;
import br.ufmg.dees.insane.model.femModel.node.ElementLine;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.ElementVolume;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;

/** 
 * A class representing shape referring to the
 * triangular plate-bending element conforming of 
 * three nodes developed by Cowper, Kosko, Lindberg and Olson, 
 * called Cowper triangle.
 * @author Samir Silva
 * @since 08/11/2006
 */
public class Cowper extends NCSTriangular implements Serializable  {

	private static final long serialVersionUID = 1L;

	@Override
	public IVector getShapeFunction(double[] g, IMatrix cN){
		double A1 = g[0];
		double A2 = g[1];
		double A3 = 1-g[0]-g[1];

		double x1 = cN.getElement(0,0);
		double x2 = cN.getElement(1,0);
		double x3 = cN.getElement(2,0);

		double y1 = cN.getElement(0,1);
		double y2 = cN.getElement(1,1);
		double y3 = cN.getElement(2,1);

		double r = Math.sqrt(Math.pow((x2-x1),2)+Math.pow((y2-y1),2));

		double a = ((x2-x3)*(x2-x1)+(y2-y3)*(y2-y1))/r;
		double b = ((x3-x1)*(x2-x1)+(y3-y1)*(y2-y1))/r;
		double c = ((x2-x1)*(y3-y1)-(x3-x1)*(y2-y1))/r;

		double e = -b*A1 + a*A2;
		double n = c*A3;

		IMatrix T2 = this.T2(this.T(a,b,c));
		IMatrix R = this.R(x1,x2,y1,y2);
		IMatrix Fi = this.Fi(e,n);

		IMatrix aux = new IMatrix(1,18);        aux.setZero();
		aux.mul(Fi,T2);
		IMatrix N = new IMatrix(1,18);        N.setZero();
		N.mul(aux,R);

		return (this.reduceTensor(N));
	}

	@Override
	public IMatrix getDerivedShapeFunction(double[] g, IMatrix cN) {
		// Utilizado as 1as. derivadas do elemento T3.

		// Derivadas do elemento parametrico de 3 nos (T3)
		IMatrix dl = new IMatrix(2,3);

		//derivadas em relacao a xi_1 (a = xi_1 e b = xi_2)
		double dl0 = (1);
		double dl1 = (0);
		double dl2 = (-1);
		//derivadas em relacao a xi_2 (a = xi_1 e b = xi_2)
		double dl3 = (0);
		double dl4 = (1);
		double dl5 = (-1);

		//derivadas em relacao a xi_1 na linha 0 da IMatrix
		dl.setElement(0,0,dl0);
		dl.setElement(0,1,dl1);
		dl.setElement(0,2,dl2);
		//derivadas em relacao a xi_2 na linha 1 da IMatrix
		dl.setElement(1,0,dl3);
		dl.setElement(1,1,dl4);
		dl.setElement(1,2,dl5);

		return (dl);
	}

	@Override
	public IMatrix getSecondDerivedShapeFunction(double[] g, IMatrix cN) {
		double A1 = g[0];
		double A2 = g[1];
		double A3 = 1-g[0]-g[1];

		double x1 = cN.getElement(0,0);
		double x2 = cN.getElement(1,0);
		double x3 = cN.getElement(2,0);

		double y1 = cN.getElement(0,1);
		double y2 = cN.getElement(1,1);
		double y3 = cN.getElement(2,1);

		double r = Math.sqrt(Math.pow((x2-x1),2)+Math.pow((y2-y1),2));

		double a = ((x2-x3)*(x2-x1)+(y2-y3)*(y2-y1))/r;
		double b = ((x3-x1)*(x2-x1)+(y3-y1)*(y2-y1))/r;
		double c = ((x2-x1)*(y3-y1)-(x3-x1)*(y2-y1))/r;

		double e = -b*A1 + a*A2;
		double n = c*A3;

		IMatrix dll = new IMatrix(3,18);        dll.setZero();

		IMatrix fiee = this.Fiee(e,n);
		IMatrix finn = this.Finn(e,n);
		IMatrix fien = this.Fien(e,n);

		IMatrix auxee = new IMatrix(1,18);		auxee.setZero();
		IMatrix auxnn = new IMatrix(1,18);		auxnn.setZero();
		IMatrix auxen = new IMatrix(1,18);		auxen.setZero();

		IMatrix wee = new IMatrix(1,18);		wee.setZero();
		IMatrix wnn = new IMatrix(1,18);		wnn.setZero();
		IMatrix wen = new IMatrix(1,18);		wen.setZero();

		IMatrix T2 = this.T2(this.T(a,b,c));
		IMatrix R = this.R(x1,x2,y1,y2);

		auxee.mul(fiee,T2);
		auxnn.mul(finn,T2);
		auxen.mul(fien,T2);

		wee.mul(auxee,R);
		wnn.mul(auxnn,R);
		wen.mul(auxen,R);

		for (int i = 0; i < 18; i++) {
			dll.setElement(0,i,wee.getElement(0,i));
			dll.setElement(1,i,wnn.getElement(0,i));
			dll.setElement(2,i,wen.getElement(0,i));
		}

		return (dll);
	}

	@Override
	public IMatrix getNaturalNodalCoords() {
		IMatrix natCoords = new IMatrix(2,3);

		//coordenadas naturais de xi_1
		natCoords.setElement(0,0,1);
		natCoords.setElement(0,1,0);
		natCoords.setElement(0,2,0);

		//coordenadas naturais de xi_2
		natCoords.setElement(1,0,0);
		natCoords.setElement(1,1,1);
		natCoords.setElement(1,2,0);

		return natCoords;
	}

	@Override
	public String getType() {
		return "Cowper";
	}

	private IMatrix T(double a, double b, double c){
		IMatrix T = new IMatrix(20,20);
		T.setZero();

		T.setElement(0,0,1);  T.setElement(0,1,-b);  T.setElement(0,3,Math.pow(b,2));
		T.setElement(0,6,-Math.pow(b,3));  T.setElement(0,10,Math.pow(b,4));  T.setElement(0,15,-Math.pow(b,5));

		T.setElement(1,1,1);  T.setElement(1,3,-2*b);  T.setElement(1,6,3*Math.pow(b,2));
		T.setElement(1,10,-4*Math.pow(b,3));  T.setElement(1,15,5*Math.pow(b,4));

		T.setElement(2,2,1);  T.setElement(2,4,-b);  T.setElement(2,7,Math.pow(b,2));
		T.setElement(2,11,-Math.pow(b,3));

		T.setElement(3,3,2);  T.setElement(3,6,-6*b);  T.setElement(3,10,12*Math.pow(b,2));
		T.setElement(3,15,-20*Math.pow(b,3));

		T.setElement(4,4,1);  T.setElement(4,7,-2*b);  T.setElement(4,11,3*Math.pow(b,2));

		T.setElement(5,5,2);  T.setElement(5,8,-2*b);  T.setElement(5,12,2*Math.pow(b,2));
		T.setElement(5,16,-2*Math.pow(b,3));

		T.setElement(6,0,1);  T.setElement(6,1,a);  T.setElement(6,3,Math.pow(a,2));
		T.setElement(6,6,Math.pow(a,3));  T.setElement(6,10,Math.pow(a,4));  T.setElement(6,15,Math.pow(a,5));

		T.setElement(7,1,1);  T.setElement(7,3,2*a);  T.setElement(7,6,3*Math.pow(a,2));
		T.setElement(7,10,4*Math.pow(a,3));  T.setElement(7,15,5*Math.pow(a,4));

		T.setElement(8,2,1);  T.setElement(8,4,a);  T.setElement(8,7,Math.pow(a,2));
		T.setElement(8,11,Math.pow(a,3));

		T.setElement(9,3,2);  T.setElement(9,6,6*a);  T.setElement(9,10,12*Math.pow(a,2));
		T.setElement(9,15,20*Math.pow(a,3));

		T.setElement(10,4,1);  T.setElement(10,7,2*a);  T.setElement(10,11,3*Math.pow(a,2));

		T.setElement(11,5,2);  T.setElement(11,8,2*a);  T.setElement(11,12,2*Math.pow(a,2));
		T.setElement(11,16,2*Math.pow(a,3));

		T.setElement(12,0,1);  T.setElement(12,2,c);  T.setElement(12,5,Math.pow(c,2));
		T.setElement(12,9,Math.pow(c,3));  T.setElement(12,14,Math.pow(c,4));  T.setElement(12,19,Math.pow(c,5));

		T.setElement(13,1,1);  T.setElement(13,4,c);  T.setElement(13,8,Math.pow(c,2));
		T.setElement(13,13,Math.pow(c,3));  T.setElement(13,18,Math.pow(c,4));

		T.setElement(14,2,1);  T.setElement(14,5,2*c);  T.setElement(14,9,3*Math.pow(c,2));
		T.setElement(14,14,4*Math.pow(c,3));  T.setElement(14,19,5*Math.pow(c,4));

		T.setElement(15,3,2);  T.setElement(15,7,2*c);  T.setElement(15,12,2*Math.pow(c,2));
		T.setElement(15,17,2*Math.pow(c,3));

		T.setElement(16,4,1);  T.setElement(16,8,2*c);  T.setElement(16,13,3*Math.pow(c,2));
		T.setElement(16,18,4*Math.pow(c,3));

		T.setElement(17,5,2);  T.setElement(17,9,6*c);  T.setElement(17,14,12*Math.pow(c,2));
		T.setElement(17,19,20*Math.pow(c,3));

		T.setElement(18,15,5*Math.pow(a,4)*c);  
		T.setElement(18,16,(3*Math.pow(a,2)*Math.pow(c,3)-2*Math.pow(a,4)*c));
		T.setElement(18,17,(-2*a*Math.pow(c,4)+3*Math.pow(a,3)*Math.pow(c,2)));
		T.setElement(18,18,(Math.pow(c,5)-4*Math.pow(a,2)*Math.pow(c,3)));
		T.setElement(18,19,5*a*Math.pow(c,4));

		T.setElement(19,15,5*Math.pow(b,4)*c);  
		T.setElement(19,16,(3*Math.pow(b,2)*Math.pow(c,3)-2*Math.pow(b,4)*c));
		T.setElement(19,17,(2*b*Math.pow(c,4)-3*Math.pow(b,3)*Math.pow(c,2)));
		T.setElement(19,18,(Math.pow(c,5)-4*Math.pow(b,2)*Math.pow(c,3)));
		T.setElement(19,19,-5*b*Math.pow(c,4));

		return T;
	}

	private IMatrix R(double x1, double x2, double y1, double y2){
		IMatrix R = new IMatrix(18,18);
		R.setZero();

		double r = Math.sqrt(Math.pow((x2-x1),2)+Math.pow((y2-y1),2));
		double cos = (x2-x1)/r;
		double sen = (y2-y1)/r;

		R.setElement(0,0,1);
		R.setElement(1,1,cos);  R.setElement(1,2,sen);
		R.setElement(2,1,-sen);  R.setElement(2,2,cos);
		R.setElement(3,3,Math.pow(cos,2));  R.setElement(3,4,2*sen*cos);  R.setElement(3,5,Math.pow(sen,2));
		R.setElement(4,3,-sen*cos);  R.setElement(4,4,(Math.pow(cos,2)-Math.pow(sen,2)));  R.setElement(4,5,sen*cos);
		R.setElement(5,3,Math.pow(sen,2));  R.setElement(5,4,-2*sen*cos);  R.setElement(5,5,Math.pow(cos,2));

		R.setElement(6,6,1);
		R.setElement(7,7,cos);  R.setElement(7,8,sen);
		R.setElement(8,7,-sen);  R.setElement(8,8,cos);
		R.setElement(9,9,Math.pow(cos,2));  R.setElement(9,10,2*sen*cos);  R.setElement(9,11,Math.pow(sen,2));
		R.setElement(10,9,-sen*cos);  R.setElement(10,10,(Math.pow(cos,2)-Math.pow(sen,2)));  R.setElement(10,11,sen*cos);
		R.setElement(11,9,Math.pow(sen,2));  R.setElement(11,10,-2*sen*cos);  R.setElement(11,11,Math.pow(cos,2));

		R.setElement(12,12,1);
		R.setElement(13,13,cos);  R.setElement(13,14,sen);
		R.setElement(14,13,-sen);  R.setElement(14,14,cos);
		R.setElement(15,15,Math.pow(cos,2));  R.setElement(15,16,2*sen*cos);  R.setElement(15,17,Math.pow(sen,2));
		R.setElement(16,15,-sen*cos);  R.setElement(16,16,(Math.pow(cos,2)-Math.pow(sen,2)));  R.setElement(16,17,sen*cos);
		R.setElement(17,15,Math.pow(sen,2));  R.setElement(17,16,-2*sen*cos);  R.setElement(17,17,Math.pow(cos,2));

		return R;
	}

	private IMatrix T2(IMatrix T){
		IMatrix T2 = new IMatrix(20,18);
		T2.setZero();

		IMatrix invT = T.pseudoInverse();

		for(int i = 0; i < 20; i++){
			for(int j = 0; j < 18; j++){
				T2.setElement(i,j,invT.getElement(i,j));
			}
		}

		return T2;
	}

	private IMatrix Fi(double e, double n){
		IMatrix fi = new IMatrix(1,20);
		fi.setZero();

		fi.setElement(0,0,1);		   fi.setElement(0,1,e);		  fi.setElement(0,2,n);		     fi.setElement(0,3,e*e);
		fi.setElement(0,4,e*n);		   fi.setElement(0,5,n*n);	      fi.setElement(0,6,e*e*e);	     fi.setElement(0,7,e*e*n);
		fi.setElement(0,8,e*n*n);	   fi.setElement(0,9,n*n*n);	  fi.setElement(0,10,e*e*e*e);   fi.setElement(0,11,e*e*e*n);
		fi.setElement(0,12,e*e*n*n);   fi.setElement(0,13,e*n*n*n);   fi.setElement(0,14,n*n*n*n);	 fi.setElement(0,15,e*e*e*e*e);
		fi.setElement(0,16,e*e*e*n*n); fi.setElement(0,17,e*e*n*n*n); fi.setElement(0,18,e*n*n*n*n); fi.setElement(0,19,n*n*n*n*n);

		return fi;
	}

	private IMatrix Fiee(double e, double n){
		IMatrix fi = new IMatrix(1,20);
		fi.setZero();

		fi.setElement(0,3,2);		   fi.setElement(0,6,6*e);		  fi.setElement(0,7,2*n);
		fi.setElement(0,10,12*e*e);    fi.setElement(0,11,6*e*n);     fi.setElement(0,12,2*n*n);
		fi.setElement(0,15,20*e*e*e);  fi.setElement(0,16,6*e*n*n);   fi.setElement(0,17,2*n*n*n);

		return fi;
	}

	private IMatrix Finn(double e, double n){
		IMatrix fi = new IMatrix(1,20);
		fi.setZero();

		fi.setElement(0,5,2);		   fi.setElement(0,8,2*e);		 fi.setElement(0,9,6*n);
		fi.setElement(0,12,2*e*e);     fi.setElement(0,13,6*e*n);	 fi.setElement(0,14,12*n*n);
		fi.setElement(0,16,2*e*e*e);   fi.setElement(0,17,6*e*e*n);  fi.setElement(0,18,12*e*n*n);
		fi.setElement(0,19,20*n*n*n);

		return fi;
	}

	private IMatrix Fien(double e, double n){
		IMatrix fi = new IMatrix(1,20);
		fi.setZero();

		fi.setElement(0,4,1);         fi.setElement(0,7,2*e);       fi.setElement(0,8,2*n);
		fi.setElement(0,11,3*e*e);    fi.setElement(0,12,4*e*n);    fi.setElement(0,13,3*n*n);
		fi.setElement(0,16,6*e*e*n);  fi.setElement(0,17,6*e*n*n);  fi.setElement(0,18,4*n*n*n);

		return fi;
	}

	private IVector reduceTensor(IMatrix a){
		IVector Vector = new IVector(18);
		for (int i = 0; i < 18; i++) {
			Vector.setElement(i,a.getElement(0,i));
		}
		return Vector;
	}

	@Override
	public NaturalCoordsShape getLineShape() {
		return new L2();
	}

	@Override
	public NaturalCoordsShape getAreaShape() {
		return new T3();
	}

	@Override
	public NaturalCoordsShape getVolumeShape() {
		return new T3();
	}
	
	@Override
	public int[] getDerivedIntegrationOrder() {
		int[] a = {6};
		return a;
	}

	@Override
	public int getIntegrationOrder() {
		return 6;
	}

	@Override
	public ArrayList<ElementArea> getAreas(ArrayList<ElementNode> incidence) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IMatrix getIntegrationPointsNaturalCoords() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IVector getIntegrationPointsWeights() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ArrayList<ElementLine> getLines(ArrayList<ElementNode> incidence) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ArrayList<ElementVolume> getVolumes(ArrayList<ElementNode> incidence) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public int getNumberOfNodes() {
		// TODO Auto-generated method stub
		return 0;
	}
	
}