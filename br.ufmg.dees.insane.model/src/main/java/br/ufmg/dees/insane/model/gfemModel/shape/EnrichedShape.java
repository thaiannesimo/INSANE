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

package br.ufmg.dees.insane.model.gfemModel.shape;

import java.io.Serializable;
import java.util.ArrayList;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.element.ParametricElement;
import br.ufmg.dees.insane.model.femModel.node.ElementArea;
import br.ufmg.dees.insane.model.femModel.node.ElementLine;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.ElementVolume;
import br.ufmg.dees.insane.model.femModel.shape.Shape;
import br.ufmg.dees.insane.model.gfemModel.enrichmentType.EnrichmentType;
import br.ufmg.dees.insane.model.gfemModel.enrichmentType.GlobalLocalEnrichment;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 * A class representing a general enriched shape.
 *
 * @author Felício Barros, Phillipe Alves, Roque Pitangueira
 * @since October 2010
 */
public class EnrichedShape extends Shape implements Serializable  {
	
	private static final long serialVersionUID = 1L;
	
	private Shape originalShape;
	
	
	/** 
	 * Returns the shape function (gfem implementation).
	 * @param g g
	 * @param natCoordsInGlobCoords natCoordsInGlobCoords
	 * @param cN cN
	 * @param incidence incidence
	 * @return shape function (gfem implementation)
	 **/
	public IVector getShapeFunction(double[] g, IVector natCoordsInGlobCoords, IMatrix cN, ArrayList<ElementNode> incidence) {
		
		IVector originalShapeFunction = originalShape.getShapeFunction(g, cN);
		IVector nCgC = natCoordsInGlobCoords;
		ArrayList<Double> newShapeFunction = new ArrayList<Double>(); //the new shape function (original + enriched) will be stored in this variable
		ArrayList<EnrichmentType> enrichmentArray = new ArrayList<EnrichmentType>();		
		
		//loop all nodes and store each multiplier
		int numberOfNodes = incidence.size();
		for (int contNode = 0; contNode < numberOfNodes; contNode++) { //loop in number of nodes --> contNode=currentNode
			
			ArrayList<Double> multipliers = new ArrayList<Double>();
			newShapeFunction.add(originalShapeFunction.getElement(contNode)); //store the original shape function in the new Shape function 
			enrichmentArray = incidence.get(contNode).getNode().getArrayNodeValues("ENRICHMENT_TYPE"); //storing the enrichment matrix
			int numberOfEnrichmentTypes = enrichmentArray.size();
			int indexMult = 0;
			
			for (int contEnrich = 0; contEnrich < numberOfEnrichmentTypes; contEnrich++) { //loop in the differents Belytschko
				int numberOfEnrichmentParameters = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, incidence.get(contNode)).size();
				for (int contParameters = 0; contParameters  < numberOfEnrichmentParameters; contParameters++) {
					multipliers.add(indexMult, enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, incidence.get(contNode)).get(contParameters)); //cada tipo de enriquecimento vai ter o seu array de multiplicação
					indexMult++;
				}
			}
			
			for (int contMultiplier = 0; contMultiplier < multipliers.size(); contMultiplier++) {
				double nextShapeValue = originalShapeFunction.getElement(contNode) * multipliers.get(contMultiplier);
				newShapeFunction.add(nextShapeValue);
			}
			
		}	
		
		IVector n = new IVector(newShapeFunction.size());
		
		for (int i = 0; i < n.getSize(); i++) {
			n.setElement(i, newShapeFunction.get(i));
		}
		
		return n;		
	}
	
	/** 
	 * Returns the shape function (gfem implementation).
	 * @param g g
	 * @param e element to be enriched
	 * @return shape function (gfem implementation)
	 **/
	public IVector getShapeFunction(double[] g, Element e) {
		
		IMatrix cN = e.getLocalCartesianNodalCoordsMatrix();
		IVector originalShapeFunction = originalShape.getShapeFunction(g, cN);
		IVector nCgC = e.getCartesianPointCoords(g);
		ArrayList<ElementNode> incidence = e.getIncidence(); 
		ArrayList<Double> newShapeFunction = new ArrayList<Double>(); //the new shape function (original + enriched) will be stored in this variable
		ArrayList<EnrichmentType> enrichmentArray = new ArrayList<EnrichmentType>();		
		
		//loop all nodes and store each multiplier and multiply by PU
		int numberOfNodes = incidence.size();
		for (int contNode = 0; contNode < numberOfNodes; contNode++) { //loop in number of nodes --> contNode=currentNode
			
			ArrayList<Double> multipliers = new ArrayList<Double>();
			newShapeFunction.add(originalShapeFunction.getElement(contNode)); //store the original shape function in the new Shape function 
			enrichmentArray = incidence.get(contNode).getNode().getArrayNodeValues("ENRICHMENT_TYPE"); //storing the enrichment matrix
			int numberOfEnrichmentTypes = enrichmentArray.size();
			int indexMult = 0;
			
			//obtaining array of parameters to multiply the partition of unity
			for (int contEnrich = 0; contEnrich < numberOfEnrichmentTypes; contEnrich++) { //loop in the differents Belytschko
				int numberOfEnrichmentParameters = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, incidence.get(contNode)).size();
				for (int contParameters = 0; contParameters  < numberOfEnrichmentParameters; contParameters++) {
					if (enrichmentArray.get(contEnrich) instanceof GlobalLocalEnrichment) {
						multipliers.add(indexMult, enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, e).get(contParameters)); //para o caso do enriquecimento do tipo global local
					} else {
						multipliers.add(indexMult, enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, incidence.get(contNode)).get(contParameters)); //cada tipo de enriquecimento vai ter o seu array de multiplicação
					}
					indexMult++;
				}
			}
			
			//multiplying the partition of unity by the parameters that was obtained above
			for (int contMultiplier = 0; contMultiplier < multipliers.size(); contMultiplier++) {
				double nextShapeValue = originalShapeFunction.getElement(contNode) * multipliers.get(contMultiplier);
				newShapeFunction.add(nextShapeValue);
			}
			
		}	
		
		IVector n = new IVector(newShapeFunction.size());
		
		for (int i = 0; i < n.getSize(); i++) {
			n.setElement(i, newShapeFunction.get(i));
		}
		
		return n;		
	}

	/** 
	 * Returns the IMatrix containing the values of shape function derived and evalueted in provided points (considering enrichment).
	 * @param g The array containing the natural coordinates in which the shape function will be evaluated.
	 * @param natCoordsInGlobCoords natural coordinates from element in global coordinates.
	 * @param cN The matrix containing nodal coordinates in cartesian system.
	 * @param incidence The incidence from element.
	 * @return The IMatrix containing the values of shape function derived in and evaluated in provided points (considering enrichment).
	 */
	public IMatrix getDerivedShapeFunction(double[] g, IVector natCoordsInGlobCoords, IMatrix cN, ArrayList<ElementNode> incidence) {

		IVector originalShapeFunction = originalShape.getShapeFunction(g, cN);
		IMatrix puLocalDerivedShapeFunction = originalShape.getDerivedShapeFunction(g, cN); 
		IVector nCgC = natCoordsInGlobCoords;
		
		//calculing jacobian
		int jacobianNumRows = puLocalDerivedShapeFunction.getNumRow();
		int jacobianNumCol = cN.getNumCol();
		IMatrix jacobian = new IMatrix(jacobianNumRows, jacobianNumCol);
		jacobian.setZero();
		jacobian.mul(puLocalDerivedShapeFunction, cN);
	
		int problemDimension = cN.getNumCol();
		IMatrix j1 = new IMatrix(jacobianNumRows, jacobianNumCol);
		
		//inverse of jacobian
		if (jacobianNumRows == jacobianNumCol) {
			if (problemDimension == 1) {
				j1.setElement(0, 0, (1 / jacobian.getElement(0, 0)));
			} else if (problemDimension == 2) {
				j1.setZero();
				j1.setElement(0, 0, jacobian.getElement(1, 1));
				j1.setElement(0, 1, -1.0 * jacobian.getElement(1, 0));
				j1.setElement(1, 0, -1.0 * jacobian.getElement(0, 1));
				j1.setElement(1, 1, jacobian.getElement(0, 0));
				j1.transpose();
				j1.setScale(1.0 / jacobian.determinantLU());
			} else if (problemDimension == 3) {
				j1.setElement(0, 0, (((jacobian.getElement(1, 1)) * (jacobian.getElement(2, 2))) - ((jacobian.getElement(1, 2)) * (jacobian.getElement(2, 1)))));
				j1.setElement(0, 1, (-1) * (((jacobian.getElement(1, 0)) * (jacobian.getElement(2, 2))) - ((jacobian.getElement(1, 2)) * (jacobian.getElement(2, 0)))));
				j1.setElement(0, 2, (((jacobian.getElement(1, 0)) * (jacobian.getElement(2, 1))) - ((jacobian.getElement(1, 1)) * (jacobian.getElement(2, 0)))));
				j1.setElement(1, 0, (-1) * (((jacobian.getElement(0, 1)) * (jacobian.getElement(2, 2))) - ((jacobian.getElement(0, 2)) * (jacobian.getElement(2, 1)))));
				j1.setElement(1, 1, (((jacobian.getElement(0, 0)) * (jacobian.getElement(2, 2))) - ((jacobian.getElement(0, 2)) * (jacobian.getElement(2, 0)))));
				j1.setElement(1, 2, (-1) * (((jacobian.getElement(0, 0)) * (jacobian.getElement(2, 1))) - ((jacobian.getElement(0, 1)) * (jacobian.getElement(2, 0)))));
				j1.setElement(2, 0, (((jacobian.getElement(0, 1)) * (jacobian.getElement(1, 2))) - ((jacobian.getElement(0, 2)) * (jacobian.getElement(1, 1)))));
				j1.setElement(2, 1, (-1) * (((jacobian.getElement(0, 0)) * (jacobian.getElement(1, 2))) - ((jacobian.getElement(0, 2)) * (jacobian.getElement(1, 0)))));
				j1.setElement(2, 2, (((jacobian.getElement(0, 0)) * (jacobian.getElement(1, 1))) - ((jacobian.getElement(0, 1)) * (jacobian.getElement(1, 0)))));

				j1.transpose();
				j1.setScale((1.0 / (jacobian.determinantLU())));
			}
		} else {
			j1 = new IMatrix(1, 1);
			j1.setElement(0, 0, 1 / (Math.sqrt(Math.pow(jacobian.getElement(0, 0), 2.0) + Math.pow(jacobian.getElement(0, 1), 2.0) + Math.pow(jacobian.getElement(0, 2), 2.0)))); 
			problemDimension = 1;
		}
		
		//calculing PUGlobalDerived
		IMatrix puGlobalDerivedShapeFunction = new IMatrix(problemDimension, puLocalDerivedShapeFunction.getNumCol());
		puGlobalDerivedShapeFunction.mul(j1, puLocalDerivedShapeFunction);
		
		//creating news ArrayList (final DerivedShapeFunction)
		ArrayList<Double> newXDerivedShapeFunction = new ArrayList<Double>();
		ArrayList<Double> newYDerivedShapeFunction = new ArrayList<Double>();
		ArrayList<Double> newZDerivedShapeFunction = new ArrayList<Double>();
		ArrayList<EnrichmentType> enrichmentArray = new ArrayList<EnrichmentType>();		
		
		//loop nodes adding multipliers contribution of each node
		int numberOfNodes = incidence.size();
		for (int contNode = 0; contNode < numberOfNodes; contNode++) { //loop in nodes (cont = node analyzed)
			
			ArrayList<Double> multipliers = new ArrayList<Double>();
			ArrayList<Double> xDevMultipliers = new ArrayList<Double>();
			ArrayList<Double> yDevMultipliers = new ArrayList<Double>();
			ArrayList<Double> zDevMultipliers = new ArrayList<Double>();
			if (problemDimension == 1) {
				newXDerivedShapeFunction.add(puGlobalDerivedShapeFunction.getElement(0, contNode));
			} else if (problemDimension == 2) {
				newXDerivedShapeFunction.add(puGlobalDerivedShapeFunction.getElement(0, contNode));
				newYDerivedShapeFunction.add(puGlobalDerivedShapeFunction.getElement(1, contNode));
			} else if (problemDimension == 3) {
				newXDerivedShapeFunction.add(puGlobalDerivedShapeFunction.getElement(0, contNode));
				newYDerivedShapeFunction.add(puGlobalDerivedShapeFunction.getElement(1, contNode));
				newZDerivedShapeFunction.add(puGlobalDerivedShapeFunction.getElement(2, contNode));
			}
			
			enrichmentArray = incidence.get(contNode).getNode().getArrayNodeValues("ENRICHMENT_TYPE"); //taking all types of enrichments
			int numberOfEnrichmentTypes = enrichmentArray.size();
			int indexMult = 0;
			
			for (int contEnrich = 0; contEnrich < numberOfEnrichmentTypes; contEnrich++) {
				int numberOfEnrichmentParameters = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, incidence.get(contNode)).size();
				for (int contParameters = 0; contParameters < numberOfEnrichmentParameters; contParameters++) {
					multipliers.add(indexMult, enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, incidence.get(contNode)).get(contParameters)); //aux
					xDevMultipliers.add(indexMult, enrichmentArray.get(contEnrich).getXDerivedEnrichmentMultipliers(nCgC, incidence.get(contNode)).get(contParameters)); //auxX	
					yDevMultipliers.add(indexMult, enrichmentArray.get(contEnrich).getYDerivedEnrichmentMultipliers(nCgC, incidence.get(contNode)).get(contParameters)); //auxY
					zDevMultipliers.add(indexMult, enrichmentArray.get(contEnrich).getZDerivedEnrichmentMultipliers(nCgC, incidence.get(contNode)).get(contParameters)); //auxZ
					indexMult++;
				}
			}
			
			if (problemDimension == 1) {
				for (int contMultiplier = 0; contMultiplier < xDevMultipliers.size(); contMultiplier++) {
					double nextXDevShapeValue = (originalShapeFunction.getElement(contNode) * xDevMultipliers.get(contMultiplier)) + (puGlobalDerivedShapeFunction.getElement(0, contNode) * multipliers.get(contMultiplier));
					newXDerivedShapeFunction.add(nextXDevShapeValue);
				}
			} else if (problemDimension == 2) {
				for (int contMultiplier = 0; contMultiplier < xDevMultipliers.size(); contMultiplier++) {
					double nextXDevShapeValue = (originalShapeFunction.getElement(contNode) * xDevMultipliers.get(contMultiplier)) + (puGlobalDerivedShapeFunction.getElement(0, contNode) * multipliers.get(contMultiplier));
					newXDerivedShapeFunction.add(nextXDevShapeValue);
				}
				for (int contMultiplier = 0; contMultiplier < yDevMultipliers.size(); contMultiplier++) {
					double nextYDevShapeValue = (originalShapeFunction.getElement(contNode) * yDevMultipliers.get(contMultiplier)) + (puGlobalDerivedShapeFunction.getElement(1, contNode) * multipliers.get(contMultiplier));
					newYDerivedShapeFunction.add(nextYDevShapeValue);
				}
			} else if (problemDimension == 3) {
				for (int contMultiplier = 0; contMultiplier < xDevMultipliers.size(); contMultiplier++) {
					double nextXDevShapeValue = (originalShapeFunction.getElement(contNode) * xDevMultipliers.get(contMultiplier)) + (puGlobalDerivedShapeFunction.getElement(0, contNode) * multipliers.get(contMultiplier));
					newXDerivedShapeFunction.add(nextXDevShapeValue);
				}
				for (int contMultiplier = 0; contMultiplier < yDevMultipliers.size(); contMultiplier++) {
					double nextYDevShapeValue = (originalShapeFunction.getElement(contNode) * yDevMultipliers.get(contMultiplier)) + (puGlobalDerivedShapeFunction.getElement(1, contNode) * multipliers.get(contMultiplier));
					newYDerivedShapeFunction.add(nextYDevShapeValue);
				}
				for (int contMultiplier = 0; contMultiplier < zDevMultipliers.size(); contMultiplier++) {
					double nextZDevShapeValue = (originalShapeFunction.getElement(contNode) * zDevMultipliers.get(contMultiplier)) + (puGlobalDerivedShapeFunction.getElement(2, contNode) * multipliers.get(contMultiplier));
					newZDerivedShapeFunction.add(nextZDevShapeValue);
				}
			}
		}	
		
		IMatrix d = new IMatrix(problemDimension, newXDerivedShapeFunction.size());
		
		for (int i = 0; i < newXDerivedShapeFunction.size(); i++) {
			if (problemDimension == 1) {
				d.setElement(0, i, newXDerivedShapeFunction.get(i)); 
			} else if (problemDimension == 2) {
				d.setElement(0, i, newXDerivedShapeFunction.get(i));
				d.setElement(1, i, newYDerivedShapeFunction.get(i)); 
			} else if (problemDimension == 3) {
				d.setElement(0, i, newXDerivedShapeFunction.get(i));
				d.setElement(1, i, newYDerivedShapeFunction.get(i));
				d.setElement(2, i, newZDerivedShapeFunction.get(i));
			}
		}
		return d;
	}
	
	/** 
	 * Returns the IMatrix containing the values of shape function derived and evalueted in provided points (considering enrichment).
	 * @param g The array containing the natural coordinates in which the shape function will be evaluated.
	 * @param e LocalElement.
	 * @return The IMatrix containing the values of shape function derived in and evaluated in provided points (considering enrichment).
	 */
	public IMatrix getDerivedShapeFunction(double[] g, Element e) {

		IMatrix cN = e.getLocalCartesianNodalCoordsMatrix();
		IVector originalShapeFunction = originalShape.getShapeFunction(g, cN);
		IVector nCgC = e.getCartesianPointCoords(g);
		ArrayList<ElementNode> incidence = e.getIncidence(); 
		IMatrix puLocalDerivedShapeFunction = originalShape.getDerivedShapeFunction(g, cN); 
		
		//calculing jacobian
		int jacobianNumRows = puLocalDerivedShapeFunction.getNumRow();
		int jacobianNumCol = cN.getNumCol();
		IMatrix jacobian = new IMatrix(jacobianNumRows, jacobianNumCol);
		jacobian.setZero();
		jacobian.mul(puLocalDerivedShapeFunction, cN);
	
		int problemDimension = cN.getNumCol();
		IMatrix j1 = new IMatrix(jacobianNumRows, jacobianNumCol);
		
		//inverse of jacobian
		if (jacobianNumRows == jacobianNumCol) {
			if (problemDimension == 1) {
				j1.setElement(0, 0, (1 / jacobian.getElement(0, 0)));
			} else if (problemDimension == 2) {
				j1.setZero();
				j1.setElement(0, 0, jacobian.getElement(1, 1));
				j1.setElement(0, 1, -1.0 * jacobian.getElement(1, 0));
				j1.setElement(1, 0, -1.0 * jacobian.getElement(0, 1));
				j1.setElement(1, 1, jacobian.getElement(0, 0));
				j1.transpose();
				j1.setScale(1.0 / jacobian.determinantLU());
			} else if (problemDimension == 3) {
				j1.setElement(0, 0, (((jacobian.getElement(1, 1)) * (jacobian.getElement(2, 2))) - ((jacobian.getElement(1, 2)) * (jacobian.getElement(2, 1)))));
				j1.setElement(0, 1, (-1) * (((jacobian.getElement(1, 0)) * (jacobian.getElement(2, 2))) - ((jacobian.getElement(1, 2)) * (jacobian.getElement(2, 0)))));
				j1.setElement(0, 2, (((jacobian.getElement(1, 0)) * (jacobian.getElement(2, 1))) - ((jacobian.getElement(1, 1)) * (jacobian.getElement(2, 0)))));
				j1.setElement(1, 0, (-1) * (((jacobian.getElement(0, 1)) * (jacobian.getElement(2, 2))) - ((jacobian.getElement(0, 2)) * (jacobian.getElement(2, 1)))));
				j1.setElement(1, 1, (((jacobian.getElement(0, 0)) * (jacobian.getElement(2, 2))) - ((jacobian.getElement(0, 2)) * (jacobian.getElement(2, 0)))));
				j1.setElement(1, 2, (-1) * (((jacobian.getElement(0, 0)) * (jacobian.getElement(2, 1))) - ((jacobian.getElement(0, 1)) * (jacobian.getElement(2, 0)))));
				j1.setElement(2, 0, (((jacobian.getElement(0, 1)) * (jacobian.getElement(1, 2))) - ((jacobian.getElement(0, 2)) * (jacobian.getElement(1, 1)))));
				j1.setElement(2, 1, (-1) * (((jacobian.getElement(0, 0)) * (jacobian.getElement(1, 2))) - ((jacobian.getElement(0, 2)) * (jacobian.getElement(1, 0)))));
				j1.setElement(2, 2, (((jacobian.getElement(0, 0)) * (jacobian.getElement(1, 1))) - ((jacobian.getElement(0, 1)) * (jacobian.getElement(1, 0)))));

				j1.transpose();
				j1.setScale((1.0 / (jacobian.determinantLU())));
			}
		} else {
			j1 = new IMatrix(1, 1);
			j1.setElement(0, 0, 1 / (Math.sqrt(Math.pow(jacobian.getElement(0, 0), 2.0) + Math.pow(jacobian.getElement(0, 1), 2.0) + Math.pow(jacobian.getElement(0, 2), 2.0)))); 
			problemDimension = 1;
		}
		
		//calculing PUGlobalDerived
		IMatrix puGlobalDerivedShapeFunction = new IMatrix(problemDimension, puLocalDerivedShapeFunction.getNumCol());
		puGlobalDerivedShapeFunction.mul(j1, puLocalDerivedShapeFunction);
		
		//creating news ArrayList (final DerivedShapeFunction)
		ArrayList<Double> newXDerivedShapeFunction = new ArrayList<Double>();
		ArrayList<Double> newYDerivedShapeFunction = new ArrayList<Double>();
		ArrayList<Double> newZDerivedShapeFunction = new ArrayList<Double>();
		ArrayList<EnrichmentType> enrichmentArray = new ArrayList<EnrichmentType>();		
		
		//loop nodes adding multipliers contribution of each node
		int numberOfNodes = incidence.size();
		for (int contNode = 0; contNode < numberOfNodes; contNode++) { //loop in nodes (cont = node analyzed)
			
			ArrayList<Double> multipliers = new ArrayList<Double>();
			ArrayList<Double> xDevMultipliers = new ArrayList<Double>();
			ArrayList<Double> yDevMultipliers = new ArrayList<Double>();
			ArrayList<Double> zDevMultipliers = new ArrayList<Double>();
			if (problemDimension == 1) {
				newXDerivedShapeFunction.add(puGlobalDerivedShapeFunction.getElement(0, contNode));
			} else if (problemDimension == 2) {
				newXDerivedShapeFunction.add(puGlobalDerivedShapeFunction.getElement(0, contNode));
				newYDerivedShapeFunction.add(puGlobalDerivedShapeFunction.getElement(1, contNode));
			} else if (problemDimension == 3) {
				newXDerivedShapeFunction.add(puGlobalDerivedShapeFunction.getElement(0, contNode));
				newYDerivedShapeFunction.add(puGlobalDerivedShapeFunction.getElement(1, contNode));
				newZDerivedShapeFunction.add(puGlobalDerivedShapeFunction.getElement(2, contNode));
			}
			
			enrichmentArray = incidence.get(contNode).getNode().getArrayNodeValues("ENRICHMENT_TYPE"); //taking all types of enrichments
			int numberOfEnrichmentTypes = enrichmentArray.size();
			int indexMult = 0;
			
			for (int contEnrich = 0; contEnrich < numberOfEnrichmentTypes; contEnrich++) {
				int numberOfEnrichmentParameters = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, incidence.get(contNode)).size();
				for (int contParameters = 0; contParameters < numberOfEnrichmentParameters; contParameters++) {
					if (enrichmentArray.get(contEnrich) instanceof GlobalLocalEnrichment){
						multipliers.add(indexMult, enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, e).get(contParameters)); //aux
						xDevMultipliers.add(indexMult, enrichmentArray.get(contEnrich).getXDerivedEnrichmentMultipliers(nCgC, e).get(contParameters)); //auxX	
						yDevMultipliers.add(indexMult, enrichmentArray.get(contEnrich).getYDerivedEnrichmentMultipliers(nCgC, e).get(contParameters)); //auxY
						zDevMultipliers.add(indexMult, enrichmentArray.get(contEnrich).getZDerivedEnrichmentMultipliers(nCgC, e).get(contParameters)); //auxZ
						indexMult++;
					} else {
						multipliers.add(indexMult, enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, incidence.get(contNode)).get(contParameters)); //aux
						xDevMultipliers.add(indexMult, enrichmentArray.get(contEnrich).getXDerivedEnrichmentMultipliers(nCgC, incidence.get(contNode)).get(contParameters)); //auxX	
						yDevMultipliers.add(indexMult, enrichmentArray.get(contEnrich).getYDerivedEnrichmentMultipliers(nCgC, incidence.get(contNode)).get(contParameters)); //auxY
						zDevMultipliers.add(indexMult, enrichmentArray.get(contEnrich).getZDerivedEnrichmentMultipliers(nCgC, incidence.get(contNode)).get(contParameters)); //auxZ
						indexMult++;
					}
					
				}
			}
			
			if (problemDimension == 1) {
				for (int contMultiplier = 0; contMultiplier < xDevMultipliers.size(); contMultiplier++) {
					double nextXDevShapeValue = (originalShapeFunction.getElement(contNode) * xDevMultipliers.get(contMultiplier)) + (puGlobalDerivedShapeFunction.getElement(0, contNode) * multipliers.get(contMultiplier));
					newXDerivedShapeFunction.add(nextXDevShapeValue);
				}
			} else if (problemDimension == 2) {
				for (int contMultiplier = 0; contMultiplier < xDevMultipliers.size(); contMultiplier++) {
					double nextXDevShapeValue = (originalShapeFunction.getElement(contNode) * xDevMultipliers.get(contMultiplier)) + (puGlobalDerivedShapeFunction.getElement(0, contNode) * multipliers.get(contMultiplier));
					newXDerivedShapeFunction.add(nextXDevShapeValue);
				}
				for (int contMultiplier = 0; contMultiplier < yDevMultipliers.size(); contMultiplier++) {
					double nextYDevShapeValue = (originalShapeFunction.getElement(contNode) * yDevMultipliers.get(contMultiplier)) + (puGlobalDerivedShapeFunction.getElement(1, contNode) * multipliers.get(contMultiplier));
					newYDerivedShapeFunction.add(nextYDevShapeValue);
				}
			} else if (problemDimension == 3) {
				for (int contMultiplier = 0; contMultiplier < xDevMultipliers.size(); contMultiplier++) {
					double nextXDevShapeValue = (originalShapeFunction.getElement(contNode) * xDevMultipliers.get(contMultiplier)) + (puGlobalDerivedShapeFunction.getElement(0, contNode) * multipliers.get(contMultiplier));
					newXDerivedShapeFunction.add(nextXDevShapeValue);
				}
				for (int contMultiplier = 0; contMultiplier < yDevMultipliers.size(); contMultiplier++) {
					double nextYDevShapeValue = (originalShapeFunction.getElement(contNode) * yDevMultipliers.get(contMultiplier)) + (puGlobalDerivedShapeFunction.getElement(1, contNode) * multipliers.get(contMultiplier));
					newYDerivedShapeFunction.add(nextYDevShapeValue);
				}
				for (int contMultiplier = 0; contMultiplier < zDevMultipliers.size(); contMultiplier++) {
					double nextZDevShapeValue = (originalShapeFunction.getElement(contNode) * zDevMultipliers.get(contMultiplier)) + (puGlobalDerivedShapeFunction.getElement(2, contNode) * multipliers.get(contMultiplier));
					newZDerivedShapeFunction.add(nextZDevShapeValue);
				}
			}
		}	
		
		IMatrix d = new IMatrix(problemDimension, newXDerivedShapeFunction.size());
		
		for (int i = 0; i < newXDerivedShapeFunction.size(); i++) {
			if (problemDimension == 1) {
				d.setElement(0, i, newXDerivedShapeFunction.get(i)); 
			} else if (problemDimension == 2) {
				d.setElement(0, i, newXDerivedShapeFunction.get(i));
				d.setElement(1, i, newYDerivedShapeFunction.get(i)); 
			} else if (problemDimension == 3) {
				d.setElement(0, i, newXDerivedShapeFunction.get(i));
				d.setElement(1, i, newYDerivedShapeFunction.get(i));
				d.setElement(2, i, newZDerivedShapeFunction.get(i));
			}
		}
		return d;
	}
	
	/** 
	 * Returns the IMatrix containing the values of shape function derived and evalueted in provided points.
	 * @param g The array containing the natural coordinates in which the shape function will be evaluated.
	 * @param cN The matrix containing nodal coordinates in cartesian system.
	 * @return The IMatrix containing the values of shape function derived in and evaluated in provided points.
	 */
	public IMatrix getDerivedShapeFunction(double[] g, IMatrix cN) {
		return this.originalShape.getDerivedShapeFunction(g, cN);
	}
	
	/** 
	 * Return the IMatrix containing nodal coordinates of this shape in natural system.
	 * @return The IMatrix with nodal coordinates of this shape in natural system.
	 */
	public IMatrix getNaturalNodalCoords() {
		return originalShape.getNaturalNodalCoords();
	}
	
	/** 
	 * Returns the type of this PU shape function.
	 * @return The type of this PU shape function.
	 */
	public String getType() {
		return "originalShape.getType()";
	}
	
	/**
	 * Returns the number of points in one direction to exact integration of PU shape function times itself (element with same iO in all coodinates is necessary).
	 * @param element The current element.
	 * @return The number of points to exact integration
	 */
	public int getIntegrationOrder(Element element) {
		int[] io = ((ParametricElement) element).getIntegrationOrder();
		return io[0];
	}
	
	/**
	 * Returns the number of points in one direction to exact integration of PU shape function times itself.
	 * @return The number of points to exact integration
	 */
	public int getIntegrationOrder() {
		return originalShape.getIntegrationOrder();
	}
	
	/** 
	 * Returns the integration order to exact integration of the derived of PU shape function times itself.
	 * @return An array of 3 positions with the integration orders.
	 */
	public int[] getDerivedIntegrationOrder() {
		return originalShape.getDerivedIntegrationOrder();
	}
	
	/**
	 * Returns the number of nodes of PU shape.
	 * @return The number of nodes of PU shape.
	 */
	public int getNumberOfNodes() {
		return originalShape.getNumberOfNodes();
	}
	
	/** 
	 * Sets the PU shape (for GFem model).
	 * @param originalShape The PU shape to be set.
	 */
	public void setOriginalShape(Shape originalShape) {
		this.originalShape = originalShape;
	}

	@Override
	public Shape getAreaShape() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ArrayList<ElementArea> getAreas(ArrayList<ElementNode> incidence) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Element getElement() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Shape getLineShape() {
		this.originalShape.getLineShape();
		return null;
	}

	@Override
	public ArrayList<ElementLine> getLines(ArrayList<ElementNode> incidence) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IMatrix getSecondDerivedShapeFunction(double[] g, IMatrix cn) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Shape getVolumeShape() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ArrayList<ElementVolume> getVolumes(ArrayList<ElementNode> incidence) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public boolean isCombinable(Element a) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public IVector getShapeFunction(double[] g, IMatrix cn) {
		IVector shapeFunc = this.originalShape.getShapeFunction(g, cn);
		return shapeFunc;
	}
	
	/** 
	 * Returns the original shape (PU shape from original FEM shape).
	 * @return The OriginalShape (PU shape from original FEM shape).
	 */
	public Shape getOriginalShape() {
		return this.originalShape;
	}
	
}


