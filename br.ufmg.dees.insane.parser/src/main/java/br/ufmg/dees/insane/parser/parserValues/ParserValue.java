/*
 *  INSANE - Interactive Structural Analysis Environment
 *
 *  Copyright (C) 2003-2007
 *  Universidade Federal de Minas Gerais
 *  Escola de Engenharia
 *  Departamento de Engenharia de Estruturas
 *
 *  Author's email :    insane@dees.ufmg.br
 *  Author's website :  http://www.dees.ufmg.br/insane
 *
 *  This program is free software; you can redistribute it and/or
 *  modify it under the terms of the GNU General Public License
 *  as published by the Free Software Foundation; either version 2
 *  of the License, or any later version.
 *
 *  This program is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with this program; if not, write to the Free Software
 *  Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
 */

package br.ufmg.dees.insane.parser.parserValues;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;

import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.load.ElementLoad;
import br.ufmg.dees.insane.model.femModel.load.PointLoad;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.femModel.shape.Shape;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.IVector;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;

public class ParserValue{


	public ParserValue(){

	}

	@SuppressWarnings("unchecked")
	public ArrayList<Value> computeValues(Element element){
		Shape shape = element.getShape().getLineShape();
		ArrayList<ElementLoad> dualVariables = (ArrayList<ElementLoad>)element.getElementValues().get(Element.LINE_DUAL_VARIABLE);
		StringPointValues doflabels = (StringPointValues)element.getIncidence().get(0).getNodeValues(Node.DOF_LABELS);
		ArrayList<Value> values = new ArrayList<Value>();
		
		Iterator<ElementLoad> it = dualVariables.iterator();
		while (it.hasNext()){
			ElementLoad elmLoad = it.next();
			ArrayList<PointLoad> pointLoads = elmLoad.getPointLoadsList();
			ArrayList<IPoint3d> coords = computeCoords(shape, pointLoads);
			HashMap<String,IVector> validValues = getValidValues(elmLoad,doflabels);
			String[] keys = (String[])validValues.keySet().toArray();
			for(int i=0;i<validValues.size();i++){
				values.add(new Value(keys[i],coords,getLineValues(shape,validValues.get(keys[i]))));
			}
		}
		return values;
	}

	public double computeValue(Shape shape,IVector values, double[] natCorods){
		IVector N = shape.getShapeFunction(natCorods, null);
		return N.dot(values);
	}

	public ArrayList<Double> getLineValues(Shape shape,IVector values){
		ArrayList<Double> result = new ArrayList<Double>();
		double delta = 0.2;
		double qsi1 = -1.0;
		for(int i = 0; i <11;i++){
			double[] nC = {qsi1};
			result.add(computeValue(shape,values,nC));
			qsi1+=delta;
		} 
		return result;
	}

	public HashMap<String,IVector> getValidValues(ElementLoad elmLoad, StringPointValues keys){

		
		//o metodo filtra os valores a serem calculados e os organiza em um vector.
		//este vetor é associado a uma grandeza designada pela respectiva chave.
		
		

		return null;	
	}

	
	

	public ArrayList<IPoint3d> computeCoords(Shape shape,ArrayList<PointLoad> pointLoads){
		ArrayList<IPoint3d> coords = new ArrayList<IPoint3d>();
		IVector x = new IVector(pointLoads.size());
		IVector y = new IVector(pointLoads.size());
		IVector z = new IVector(pointLoads.size());
		for(int i=0;i<pointLoads.size();i++){
			IPoint3d aux = pointLoads.get(i).getCoord();
			x.setElement(i,aux.x);
			y.setElement(i,aux.y);
			z.setElement(i,aux.z);
		}
		ArrayList<Double> coordX = getLineValues(shape,x);
		ArrayList<Double> coordY =  getLineValues(shape,y);
		ArrayList<Double> coordZ = getLineValues(shape,z);
		for(int i=0;i<pointLoads.size();i++){
			coords.add(new IPoint3d(coordX.get(i),coordY.get(i),coordZ.get(i)));
		}
		return coords;
	}



	

}//end of this class
