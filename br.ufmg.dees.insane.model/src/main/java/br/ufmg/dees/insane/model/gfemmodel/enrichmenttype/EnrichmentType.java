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

package br.ufmg.dees.insane.model.gfemmodel.enrichmenttype;

import java.util.ArrayList;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * A class representing a general enriched.
 * 
 * @author Felicio Barros, Phillipe Alves, Roque Pitangueira
 * @since October 2010, last modified May 2014
 */
public abstract class EnrichmentType {

	/**
	 * setEnrichmentParameters.
	 * 
	 * @param parX parX
	 * @param parY parY
	 * @param parZ parZ
	 */
	public abstract void setEnrichmentParameters(ArrayList<Integer> parX, ArrayList<Integer> parY,
			ArrayList<Integer> parZ);

	/**
	 * setEnrichmentParameterX.
	 * 
	 * @param parX parX
	 */
	public abstract void setEnrichmentParameterX(ArrayList<Integer> parX);

	/**
	 * setEnrichmentParameterY.
	 * 
	 * @param parY parY
	 */
	public abstract void setEnrichmentParameterY(ArrayList<Integer> parY);

	/**
	 * setEnrichmentParameterZ.
	 * 
	 * @param parZ parZ
	 */
	public abstract void setEnrichmentParameterZ(ArrayList<Integer> parZ);

	/**
	 * getEnrichmentMultipliers.
	 * 
	 * @param naturalCoordsInGlobalCoords naturalCoordsInGlobalCoords
	 * @param currentNode                 currentNode
	 * @return EnrichmentMultipliers
	 */
	public abstract ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
			ElementNode currentNode);

	/**
	 * getEnrichmentMultipliers.
	 * 
	 * @param naturalCoordsInGlobalCoords naturalCoordsInGlobalCoords
	 * @param currentNode                 currentNode
	 * @param element                     element
	 * @return EnrichmentMultipliers
	 */
	public abstract ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
			ElementNode currentNode, Element element);

	/**
	 * getEnrichmentMultipliers.
	 * 
	 * @param coordsOfxq coordinates of IPoint3D
	 * @param mfreeNode  mfreeNode for Meshless Methods
	 * @return EnrichmentMultipliers
	 */
	public abstract ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode);

	/**
	 * getEnrichmentMultipliers.
	 * 
	 * @param coordsOfxq        coordinates of IPoint3D
	 * @param currentMfreeNode  mfreeNode for Meshless Methods
	 * @param parametricElement a parametric element for meshless method
	 * @return EnrichmentMultipliers
	 */
	public abstract ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector coordsOfxq,
			MfreeNode currentMfreeNode, Element element, ParametricElement parametricElement,
			AnalysisModel analysisModel);

	/**
	 * getEnrichmentMultipliers.
	 * 
	 * @param naturalCoordsInGlobalCoords naturalCoordsInGlobalCoords
	 * @param g                           Integration point
	 * @param currentNode                 currentNode
	 * @param element                     element
	 * @return EnrichmentMultipliers
	 */
	public abstract ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
			double[] g, ElementNode currentNode, Element element);

	/**
	 * getXDerivedEnrichmentMultipliers.
	 * 
	 * @param naturalCoordsInGlobalCoords naturalCoordsInGlobalCoords
	 * @param currentNode                 currentNode
	 * @return XDerivedEnrichmentMultipliers
	 */
	public abstract ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
			ElementNode currentNode);

	/**
	 * getXDerivedEnrichmentMultipliers.
	 * 
	 * @param naturalCoordsInGlobalCoords naturalCoordsInGlobalCoords
	 * @param element                     element
	 * @return XDerivedEnrichmentMultipliers
	 */
	public abstract ArrayList<Double> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
			Element element);

	/**
	 * getXDerivedEnrichmentMultipliers.
	 * 
	 * @param naturalCoordsInGlobalCoords naturalCoordsInGlobalCoords
	 * @param currentNode                 currentNode
	 * @param localElement                localElement
	 * @return XDerivedEnrichmentMultipliers
	 */
	public abstract ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
			ElementNode currentNode, Element localElement);

	/**
	 * getXDerivedEnrichmentMultipliers.
	 * 
	 * @param coordsOfxq coordinates of IPoint3D
	 * @param mfreeNode  mfreeNode for Meshless Methods
	 * @return XDerivedEnrichmentMultipliers
	 */
	public abstract ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector coordsOfxq,
			MfreeNode mfreeNode);

	/**
	 * getXDerivedEnrichmentMultipliers.
	 * 
	 * @param coordsOfxq        coordinates of IPoint3D
	 * @param mfreeNode         mfreeNode for Meshless Methods
	 * @param parametricElement a parametric element for meshless method
	 * @return XDerivedEnrichmentMultipliers
	 */
	public abstract ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector coordsOfxq,
			MfreeNode mfreeNode, Element element, ParametricElement parametricElement);

	/**
	 * getXDerivedEnrichmentMultipliers.
	 * 
	 * @param naturalCoordsInGlobalCoords naturalCoordsInGlobalCoords
	 * @param g                           Integration point
	 * @param currentNode                 currentNode
	 * @param localElement                localElement
	 * @return XDerivedEnrichmentMultipliers
	 */
	public abstract ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
			double[] g, ElementNode currentNode, Element localElement);

	/**
	 * getYDerivedEnrichmentMultipliers.
	 * 
	 * @param naturalCoordsInGlobalCoords naturalCoordsInGlobalCoords
	 * @param currentNode                 currentNode
	 * @return YDerivedEnrichmentMultipliers
	 */
	public abstract ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
			ElementNode currentNode);

	/**
	 * getYDerivedEnrichmentMultipliers.
	 * 
	 * @param naturalCoordsInGlobalCoords naturalCoordsInGlobalCoords
	 * @param element                     element
	 * @return YDerivedEnrichmentMultipliers
	 */
	public abstract ArrayList<Double> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
			Element element);

	/**
	 * getYDerivedEnrichmentMultipliers.
	 * 
	 * @param naturalCoordsInGlobalCoords naturalCoordsInGlobalCoords
	 * @param currentNode                 currentNode
	 * @param localElement                localElement
	 * @return YDerivedEnrichmentMultipliers
	 */
	public abstract ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
			ElementNode currentNode, Element localElement);

	/**
	 * getYDerivedEnrichmentMultipliers.
	 * 
	 * @param coordsOfxq coordinates of IPoint3D
	 * @param mfreeNode  mfreeNode for Meshless Methods
	 * @return YDerivedEnrichmentMultipliers
	 */
	public abstract ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector coordsOfxq,
			MfreeNode mfreeNode);

	/**
	 * getYDerivedEnrichmentMultipliers.
	 * 
	 * @param coordsOfxq        coordinates of IPoint3D
	 * @param mfreeNode         mfreeNode for Meshless Methods
	 * @param parametricElement a parametric element for meshless method
	 * @return YDerivedEnrichmentMultipliers
	 */
	public abstract ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector coordsOfxq,
			MfreeNode mfreeNode, Element element, ParametricElement parametricElement);

	/**
	 * getYDerivedEnrichmentMultipliers.
	 * 
	 * @param naturalCoordsInGlobalCoords naturalCoordsInGlobalCoords
	 * @param g                           Integration point
	 * @param currentNode                 currentNode
	 * @param localElement                localElement
	 * @return YDerivedEnrichmentMultipliers
	 */
	public abstract ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
			double[] g, ElementNode currentNode, Element localElement);

	/**
	 * getZDerivedEnrichmentMultipliers.
	 * 
	 * @param naturalCoordsInGlobalCoords naturalCoordsInGlobalCoords
	 * @param currentNode                 currentNode
	 * @return ZDerivedEnrichmentMultipliers
	 */
	public abstract ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
			ElementNode currentNode);

	/**
	 * getZDerivedEnrichmentMultipliers.
	 * 
	 * @param naturalCoordsInGlobalCoords naturalCoordsInGlobalCoords
	 * @param element                     element
	 * @return ZDerivedEnrichmentMultipliers
	 */
	public abstract ArrayList<Double> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
			Element element);

	/**
	 * getZDerivedEnrichmentMultipliers.
	 * 
	 * @param naturalCoordsInGlobalCoords naturalCoordsInGlobalCoords
	 * @param currentNode                 currentNode
	 * @param localElement                localElement
	 * @return ZDerivedEnrichmentMultipliers
	 */
	public abstract ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
			ElementNode currentNode, Element localElement);

	/**
	 * getZDerivedEnrichmentMultipliers.
	 * 
	 * @param coordsOfxq coordinates of IPoint3D
	 * @param mfreeNode  mfreeNode for Meshless Methods
	 * @return YDerivedEnrichmentMultipliers
	 */
	public abstract ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector coordsOfxq,
			MfreeNode mfreeNode);

	/**
	 * getZDerivedEnrichmentMultipliers.
	 * 
	 * @param coordsOfxq        coordinates of IPoint3D
	 * @param mfreeNode         mfreeNode for Meshless Methods
	 * @param parametricElement a parametric element for meshless method
	 * @return ZDerivedEnrichmentMultipliers
	 */
	public abstract ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector coordsOfxq,
			MfreeNode mfreeNode, Element element, ParametricElement parametricElement);

	/**
	 * getZDerivedEnrichmentMultipliers.
	 * 
	 * @param naturalCoordsInGlobalCoords naturalCoordsInGlobalCoords
	 * @param g                           Integration point
	 * @param currentNode                 currentNode
	 * @param localElement                localElement
	 * @return ZDerivedEnrichmentMultipliers
	 */
	public abstract ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
			double[] g, ElementNode currentNode, Element localElement);

	/**
	 * Sets label.
	 * 
	 * @param label label
	 */
	public abstract void setLabel(String label);

	/**
	 * Returns Label.
	 * 
	 * @return Label
	 */
	public abstract String getLabel();

	/**
	 * Creates a instance of EnrichmentType according with its label.
	 * 
	 * @param s The string label of the EnrichmentType to be created
	 * @return A instance of PEnrichmentType according with its label
	 */
	public static EnrichmentType createInstance(String s) {
		if (s.equals("CrackEnrichment")) {
			return new CrackEnrichmentMode1();
		} else if (s.equals("GlobalLocalEnrichment")) {
			return new GlobalLocalEnrichment();
		} else if (s.equals("PolynomialEnrichment")) {
			return new PolynomialEnrichment();
		} else if (s.equals("TrigonometricEnrichment")) {
			return new TrigonometricEnrichment();
		}
		return null;
	}

	/**
	 * Returns NumberOfParameters.
	 * 
	 * @return NumberOfParameters
	 */
	public abstract int getNumberOfParameters();

	/**
	 * Returns a list with all instanciable enrichments.
	 * 
	 * @return A list with all instanciable enrichments.
	 */
	public static ArrayList<String> getInstanciables() {
		ArrayList<String> instanciables = new ArrayList<String>();
		instanciables.add("CrackEnrichment");
		instanciables.add("GlobalLocalEnrichment");
		instanciables.add("PolynomialEnrichment");
		instanciables.add("TrigonometricEnrichment");
		return instanciables;
	}

	/**
	 * Get the name of instance of the enrichment.
	 * 
	 * @param enr The enrichment whose the name of instance is required.
	 * @return The name of instance of the enrichment
	 */
	public static String getNameOfInstance(EnrichmentType enr) {
		if (enr instanceof CrackEnrichmentMode1) {
			return CrackEnrichmentMode1.class.getSimpleName();
		}
		if (enr instanceof GlobalLocalEnrichment) {
			return GlobalLocalEnrichment.class.getSimpleName();
		}
		if (enr instanceof PolynomialEnrichment) {
			return PolynomialEnrichment.class.getSimpleName();
		}
		if (enr instanceof TrigonometricEnrichment) {
			return TrigonometricEnrichment.class.getSimpleName();
		}
		if (enr instanceof NearTipEnrichment) {
			return NearTipEnrichment.class.getSimpleName();
		}
		return null;
	}

	/**
	 * Returns the original shape.
	 * 
	 * @return the original shape
	 */
	public abstract Shape getOriginalShape();

	/**
	 * Set the original shape.
	 * 
	 * @param originalShape original shape.
	 */
	public abstract void setOriginalShape(Shape originalShape);

	/**
	 * @return the number of dofs added per node per direction by the enrichment
	 *         multipliers
	 */

	public abstract int getAddedDofs();

	/**
	 * Computes the jump on the value of the enrichment multipliers on a crack
	 * 
	 * @by Thaianne Oliveira
	 * @param naturalCoordsInGlobalCoords vector with global coordinates of crack
	 *                                    point
	 * @param currentNode                 current node
	 * @return an ArrayList containing the value of jump of the enrichment function
	 *         (difference between the values of multipliers on the crack, since the
	 *         function is doubly defined). It was supposed that the problem
	 *         dimension is 2
	 */

	public abstract ArrayList<Double> getJumpAtEnrichmentFunctionOnCrack(IVector naturalCoordsInGlobalCoords,
			ElementNode currentNode);

	/**
	 * Method create to identify the types of enrichment functions used in the
	 * simulation of cohesive crack growth, in order to construct the variables
	 * states operator correctly on the jump
	 * 
	 * @by Thaianne Oliveira
	 * @return true if the enrichment is used in that kind of model, and false if it
	 *         is not
	 */

	public abstract boolean isThisACohesiveCrackEnrichment();

	/**
	 * Method to get initial point of a crack in order to apply the integration
	 * strategy. Suitable only for CrackEnrichmentMode1, CrackEnrichmentMode2 and
	 * CohesiveCrackEnrichment
	 * 
	 * @by Bruna Caroline
	 * @return initialPoint
	 */

	public ArrayList<Double> getInitialPoint() {
		return null;
	}

	/**
	 * Method to get the intersection point of a crack with an edge in order to
	 * apply the integration strategy. Suitable only for CrackEnrichmentMode1,
	 * CrackEnrichmentMode2 and CohesiveCrackEnrichment
	 * 
	 * @by Bruna Caroline
	 * @return intersectionPoint
	 */

	public IPoint3d getCrackIntersectionPoint() {
		return null;
	}

	/**
	 * Method to set the intersection point of a crack with an edge in order to
	 * apply the integration strategy. Suitable only for CrackEnrichmentMode1,
	 * CrackEnrichmentMode2 and CohesiveCrackEnrichment
	 * 
	 * @by Bruna Caroline
	 * @param intersectionPoint
	 */

	public void setCrackIntersectionPoint(IPoint3d crackMouth) {
	}

	/**
	 * Method to get the orientation of a crack in order to apply the integration
	 * strategy. Suitable only for CrackEnrichmentMode1, CrackEnrichmentMode2 and
	 * CohesiveCrackEnrichment
	 * 
	 * @by Bruna Caroline
	 * @return theta0
	 */

	public double getTheta0() {
		return 0.0;
	}

	/**
	 * Method to set the orientation of a crack in order to apply the integration
	 * strategy. Suitable only for CrackEnrichmentMode1, CrackEnrichmentMode2 and
	 * CohesiveCrackEnrichment
	 * 
	 * @by Bruna Caroline
	 * @param theta0
	 */

	public void setTheta0(double theta0) {
	}

	/**
	 * Sets the stable enrichment.
	 * 
	 * @param elm
	 * 
	 */
	public void setStableEnrichment(EnrichmentType enrich) {
		// TODO Auto-generated method stub
	}

	/**
	 * Gets the stable enrichment. * @return null
	 * 
	 */
	public EnrichmentType getStableEnrichment() {
		// TODO Auto-generated method stub
		return null;
	}

	// BRUNA END
	
	/**
   * getStandardEnrichmentMultipliers.
   * 
   * @param naturalCoordsInGlobalCoords naturalCoordsInGlobalCoords
   * @param currentNode                 currentNode
   * @param element                     element
   * @return EnrichmentMultipliers
   */
  public abstract ArrayList<ArrayList<Double>> getStandardEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element element);

}