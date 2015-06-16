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

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.element.ParametricElement;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.shape.Shape;
import br.ufmg.dees.insane.model.mfreeModel.node.MfreeNode;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 * A class representing an enrichment function of the discontinuity type.
 * 
 * @author Leandro Lopes, Roque Pitangueira
 * @since May 2015
 */
public class DiscontinuousEnrichment extends EnrichmentType {
	
	/** The label of this Enrichment. */
	private String label;
	
	/** The first point of the discontinuity. */
	private IPoint3d firstPoint;

	/** The second point of the discontinuity. */
	private IPoint3d secondPoint;

	@Override
	public void setEnrichmentParameters(ArrayList<Integer> parX, ArrayList<Integer> parY, ArrayList<Integer> parZ) {
		// TODO Auto-generated method stub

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
	public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode) {
		ArrayList<Double> multipliers = new ArrayList<Double>();
		
		IPoint3d ab = new IPoint3d(secondPoint.getX() - firstPoint.getX(), secondPoint.getY() - firstPoint.getY(), secondPoint.getZ() - firstPoint.getZ());
		IPoint3d ac = new IPoint3d(naturalCoordsInGlobalCoords.getElement(0) - firstPoint.getX(), naturalCoordsInGlobalCoords.getElement(1) - firstPoint.getY(), naturalCoordsInGlobalCoords.getElement(2) - firstPoint.getZ());
		
		double abxac = ab.getX() * ac.getY() - ab.getY() * ac.getX();
		
		if (abxac < 0) { // On the right.
			multipliers.add(1.0);
		} else {		 // On the left.
			multipliers.add(0.0);
		}
		
		// all nodal dofs have the same multiplier, then:

		ArrayList<ArrayList<Double>> generalMul = new ArrayList<ArrayList<Double>>();

		int originalDofs = currentNode.getNumberOfOnlyFemDOFs();

		for (int i = 0; i < originalDofs; i++) {
			generalMul.add(multipliers);
		}

		return generalMul;
	}

	@Override
	public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode, Element element) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode) {
		ArrayList<Double> xDerivedMult = new ArrayList<Double>();
		
		xDerivedMult.add(0.0);

		// all nodal dofs have the same multiplier, then:

		ArrayList<ArrayList<Double>> generalXDerivedMult = new ArrayList<ArrayList<Double>>();

		int originalDofs = currentNode.getNumberOfOnlyFemDOFs();

		for (int i = 0; i < originalDofs; i++) {
			generalXDerivedMult.add(xDerivedMult);
		}

		return generalXDerivedMult;
	}

	@Override
	public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode) {
		ArrayList<Double> yDerivedMult = new ArrayList<Double>();
		
		yDerivedMult.add(0.0);
		
		// all nodal dofs have the same multiplier, then:

		ArrayList<ArrayList<Double>> generalYDerivedMult = new ArrayList<ArrayList<Double>>();

		int originalDofs = currentNode.getNumberOfOnlyFemDOFs();

		for (int i = 0; i < originalDofs; i++) {
			generalYDerivedMult.add(yDerivedMult);
		}

		return generalYDerivedMult;
	}

	@Override
	public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode) {
		ArrayList<Double> zDerivedMult = new ArrayList<Double>();
		
		zDerivedMult.add(0.0);

		// all nodal dofs have the same multiplier, then:

		ArrayList<ArrayList<Double>> generalZDerivedMult = new ArrayList<ArrayList<Double>>();

		int originalDofs = currentNode.getNumberOfOnlyFemDOFs();

		for (int i = 0; i < originalDofs; i++) {
			generalZDerivedMult.add(zDerivedMult);
		}

		return generalZDerivedMult;		
	}

	@Override
	public ArrayList<Double> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, Element element) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ArrayList<Double> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, Element element) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ArrayList<Double> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, Element element) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void setLabel(String label) {
		this.label = label;
	}

	@Override
	public String getLabel() {
		return this.label;
	}

	@Override
	public int getNumberOfParameters() {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode, Element localElement) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode, Element localElement) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode, Element localElement) {
		// TODO Auto-generated method stub
		return null;
	}

	/**
	 * @return the firstPoint
	 */
	public IPoint3d getFirstPoint() {
		return firstPoint;
	}

	/**
	 * @param firstPoint the firstPoint to set
	 */
	public void setFirstPoint(IPoint3d firstPoint) {
		this.firstPoint = firstPoint;
	}

	/**
	 * @return the secondPoint
	 */
	public IPoint3d getSecondPoint() {
		return secondPoint;
	}

	/**
	 * @param secondPoint the secondPoint to set
	 */
	public void setSecondPoint(IPoint3d secondPoint) {
		this.secondPoint = secondPoint;
	}

	@Override
	public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(
			IVector coordsOfxq, MfreeNode mfreeNode) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(
			IVector coordsOfxq, MfreeNode mfreeNode) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(
			IVector coordsOfxq, MfreeNode mfreeNode) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(
			IVector coordsOfxq, MfreeNode mfreeNode) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(
			IVector coordsOfxq, MfreeNode currentMfreeNode, Element element,
			ParametricElement parametricElement, AnalysisModel analysisModel) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(
			IVector coordsOfxq, MfreeNode mfreeNode, Element element,
			ParametricElement parametricElement) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(
			IVector coordsOfxq, MfreeNode mfreeNode, Element element,
			ParametricElement parametricElement) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(
			IVector coordsOfxq, MfreeNode mfreeNode, Element element,
			ParametricElement parametricElement) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(
			IVector naturalCoordsInGlobalCoords, double[] g,
			ElementNode currentNode, Element element) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(
			IVector naturalCoordsInGlobalCoords, double[] g,
			ElementNode currentNode, Element localElement) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(
			IVector naturalCoordsInGlobalCoords, double[] g,
			ElementNode currentNode, Element localElement) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(
			IVector naturalCoordsInGlobalCoords, double[] g,
			ElementNode currentNode, Element localElement) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Shape getOriginalShape() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void setOriginalShape(Shape originalShape) {
		// TODO Auto-generated method stub
		
	}

}
