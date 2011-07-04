/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.insane.dees.ufmg.br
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

package br.ufmg.dees.insane.model.gfemModel.enrichmentType;

import java.util.ArrayList;

import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.gfemModel.shape.EnrichedShape;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 * A class representing a polynomial enriched.
 *
 * @author Felício Barros, Phillipe Alves, Roque Pitangueira
 * @since October 2010
 */
public class GlobalLocalEnrichment extends EnrichmentType {

	public String label;
	
	public String getLabel(){
		return this.label;
	}
	
	public void setLabel(String label){
		this.label = label;
	}

	@Override
	public int getNumberOfParameters() {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public ArrayList<Double> getXDerivedEnrichmentMultipliers(
			IVector naturalCoordsInGlobalCoords, ElementNode currentNode) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ArrayList<Double> getYDerivedEnrichmentMultipliers(
			IVector naturalCoordsInGlobalCoords, ElementNode currentNode) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ArrayList<Double> getZDerivedEnrichmentMultipliers(
			IVector naturalCoordsInGlobalCoords, ElementNode currentNode) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void setEnrichmentParameterX(ArrayList<Integer> parX) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void setEnrichmentParameterY(ArrayList<Integer> parY) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void setEnrichmentParameterZ(ArrayList<Integer> parZ) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void setEnrichmentParameters(ArrayList<Integer> parX,
			ArrayList<Integer> parY, ArrayList<Integer> parZ) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public ArrayList<Double> getEnrichmentMultipliers(
			IVector naturalCoordsInGlobalCoords, ElementNode currentNode) {
		// TODO Auto-generated method stub
		return null;
	}
	
	@Override
	public ArrayList<Double> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, Element localElement) {
		
		ArrayList<Double> multipliers = new ArrayList<Double>();
		
		double a = naturalCoordsInGlobalCoords.getElement(0);
		double b = naturalCoordsInGlobalCoords.getElement(1);
		double c = naturalCoordsInGlobalCoords.getElement(2);
		
		double[] g = new double[3];
		g[0] = a;
		g[1] = b;
		g[2] = c;
		
		IVector shapeFunction = ((EnrichedShape) localElement.getShape()).getShapeFunction(g, localElement);
		
		double[] nodalDisplacementOnDouble = localElement.getStateVariables();
		IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
		for (int i = 0; i < nodalDisplacement.getNumRow(); i++) {
			nodalDisplacement.setElement(i, 0, nodalDisplacementOnDouble[2 * i]);
			nodalDisplacement.setElement(i, 1, nodalDisplacementOnDouble[2 * i + 1]);
		}
	   
		IVector multip = new IVector(nodalDisplacement.getNumCol());
		multip.mult(shapeFunction, nodalDisplacement);
		
		for (int i = 0; i < multip.getSize(); i++) {
			multipliers.add(multip.getElement(i));
		}
		
		return multipliers;
	}

	@Override
	public ArrayList<Double> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, Element localElement) {
		
		ArrayList<Double> xDerivedMult = new ArrayList<Double>();
		
		double a = naturalCoordsInGlobalCoords.getElement(0);
		double b = naturalCoordsInGlobalCoords.getElement(1);
		double c = naturalCoordsInGlobalCoords.getElement(2);
		
		double[] g = new double[3];
		g[0] = a;
		g[1] = b;
		g[2] = c;
		
		IMatrix derivedShapeFunction = ((EnrichedShape) localElement.getShape()).getDerivedShapeFunction(g, localElement);
		
		double[] nodalDisplacementOnDouble = localElement.getStateVariables();
		IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
		for (int i = 0; i < nodalDisplacement.getNumRow(); i++) {
			nodalDisplacement.setElement(i, 0, nodalDisplacementOnDouble[2 * i]);
			nodalDisplacement.setElement(i, 1, nodalDisplacementOnDouble[2 * i + 1]);
		}
		
		IMatrix derivedShapeFunctionX = derivedShapeFunction.getRow2(0);
		
		IMatrix xDevMultMatrix = derivedShapeFunctionX.mul2(nodalDisplacement);
		
		for (int i = 0; i < xDevMultMatrix.getNumCol(); i++) {
			xDerivedMult.set(i, xDevMultMatrix.getElement(0, i));
		}
		
		return xDerivedMult;
	}

	@Override
	public ArrayList<Double> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, Element localElement) {
		
        ArrayList<Double> yDerivedMult = new ArrayList<Double>();
		
		double a = naturalCoordsInGlobalCoords.getElement(0);
		double b = naturalCoordsInGlobalCoords.getElement(1);
		double c = naturalCoordsInGlobalCoords.getElement(2);
		
		double[] g = new double[3];
		g[0] = a;
		g[1] = b;
		g[2] = c;
		
		IMatrix derivedShapeFunction = ((EnrichedShape) localElement.getShape()).getDerivedShapeFunction(g, localElement);
		
		double[] nodalDisplacementOnDouble = localElement.getStateVariables();
		IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
		for (int i = 0; i < nodalDisplacement.getNumRow(); i++) {
			nodalDisplacement.setElement(i, 0, nodalDisplacementOnDouble[2 * i]);
			nodalDisplacement.setElement(i, 1, nodalDisplacementOnDouble[2 * i + 1]);
		}
		
		IMatrix derivedShapeFunctionY = derivedShapeFunction.getRow2(1);
		
		IMatrix yDevMultMatrix = derivedShapeFunctionY.mul2(nodalDisplacement);
		
		for (int i = 0; i < yDevMultMatrix.getNumCol(); i++) {
			yDerivedMult.set(i, yDevMultMatrix.getElement(0, i));
		}
		
		return yDerivedMult;
	}

	@Override
	public ArrayList<Double> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, Element localElement) {
		
        ArrayList<Double> zDerivedMult = new ArrayList<Double>();
		
		double a = naturalCoordsInGlobalCoords.getElement(0);
		double b = naturalCoordsInGlobalCoords.getElement(1);
		double c = naturalCoordsInGlobalCoords.getElement(2);
		
		double[] g = new double[3];
		g[0] = a;
		g[1] = b;
		g[2] = c;
		
		IMatrix derivedShapeFunction = ((EnrichedShape) localElement.getShape()).getDerivedShapeFunction(g, localElement);
		
		double[] nodalDisplacementOnDouble = localElement.getStateVariables();
		IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
		for (int i = 0; i < nodalDisplacement.getNumRow(); i++) {
			nodalDisplacement.setElement(i, 0, nodalDisplacementOnDouble[2 * i]);
			nodalDisplacement.setElement(i, 1, nodalDisplacementOnDouble[2 * i + 1]);
		}
		
		IMatrix derivedShapeFunctionZ = derivedShapeFunction.getRow2(2);
		
		IMatrix zDevMultMatrix = derivedShapeFunctionZ.mul2(nodalDisplacement);
		
		for (int i = 0; i < zDevMultMatrix.getNumCol(); i++) {
			zDerivedMult.set(i, zDevMultMatrix.getElement(0, i));
		}
		
		return zDerivedMult;
	}
		
}

