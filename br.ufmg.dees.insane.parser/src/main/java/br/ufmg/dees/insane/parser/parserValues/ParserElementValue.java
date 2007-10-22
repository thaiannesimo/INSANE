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
import java.util.Set;

import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.load.ElementLoad;
import br.ufmg.dees.insane.model.femModel.load.PointLoad;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.femModel.shape.Shape;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.IVector;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;

public abstract class ParserElementValue{

    protected Shape geometricShape;
    protected String elementValues;

    public ParserElementValue(Shape geometricShape){
	this.geometricShape = geometricShape;
    }

    public ParserElementValue(){

    }

    protected abstract ArrayList<Double> getValues(Shape shape,IVector values);

    @SuppressWarnings("unchecked")
    public ArrayList<Value> computeValues(Element element){
	Shape shape = geometricShape;
	ArrayList<ElementLoad> dualVariables = (ArrayList<ElementLoad>)element.getElementValues().get(elementValues);
	StringPointValues doflabels = (StringPointValues)element.getIncidence().get(0).getNodeValues(Node.DOF_LABELS);
	
	
//	String dualVariableslabels = element.getIncidence().get(0).getNodeLabels(Node.DUAL_VARIABLE);
//	System.out.print(""+dualVariableslabels);
	
	
	ArrayList<Value> values = new ArrayList<Value>();

	Iterator<ElementLoad> it = dualVariables.iterator();
	while (it.hasNext()){
	    ElementLoad elmLoad = it.next();
	    ArrayList<PointLoad> pointLoads = elmLoad.getPointLoadsList();
	    ArrayList<IPoint3d> coords = computeCoords(shape, pointLoads);
	    HashMap<String,IVector> validValues = getValidValues(elmLoad,doflabels);
	    String[] keys = getKeys(validValues.keySet());
	    for(int i=0;i<validValues.size();i++){
		values.add(new Value(keys[i],coords,getValues(shape,validValues.get(keys[i]))));
	    }
	}
	return values;
    }

    private String[] getKeys(Set<String> keys){
	String[] result = new String[keys.size()];
	for(int i=0;i<keys.size();i++){
	    result[i] = (String)keys.toArray()[i];
	}
	return result;
    }
    
    protected double computeValue(Shape shape,IVector values, double[] natCorods){
	IVector N = shape.getShapeFunction(natCorods, null);
	return N.dot(values);
    }


    private IVector getValue(ArrayList<PointLoad> points, int i){
	IVector result = new IVector(points.size());
	for(int j=0; j<points.size();j++){
	    result.setElement(j,points.get(j).getLoad(i));
	}
	return result;
    }

    private HashMap<String,IVector> getValidValues(ElementLoad elmLoad, StringPointValues keys){
	double tol = 0.000000000000001;
	IVector values = new IVector(elmLoad.getPointLoadsList().size());
	HashMap<String,IVector> result = new HashMap<String, IVector>();
	for(int k=0;k<keys.getSize();k++){
	    String key = keys.getStringPointValue(k);
	    ArrayList<PointLoad> points = elmLoad.getPointLoadsList();
	    for(int j=0; j<points.size();j++){
		PointLoad point = points.get(j);
		if(Math.abs(point.getLoad(k)) > tol ){
		    values = getValue(points,k);
		    result.put(key,values);
		    break;
		}
	    }
	}
	return result;	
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
	ArrayList<Double> coordX = getValues(shape,x);
	ArrayList<Double> coordY =  getValues(shape,y);
	ArrayList<Double> coordZ = getValues(shape,z);
	for(int i=0;i<coordX.size();i++){
	    coords.add(new IPoint3d(coordX.get(i),coordY.get(i),coordZ.get(i)));
	}
	return coords;
    }

}//end of this class
