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

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.PointValues;

import java.util.ArrayList;

/**
 * A class that represents a polynomial enrichment.
 * @author Kelson Wolff & Roque Pitangueira
 * @since July 2019
 * @see Pereira J. P. & Duarte C. A. & Guoy D., hp-Generalized FEM and crack surface representation for non-planar 3-D cracks, International Journal for Numerical Methods in Engineering, 2009
 * @link https://doi.org/10.1002/nme.2419
 */
public class PolynomialEnrichmentForTetrahedron3D extends EnrichmentType {
  
  private int polynomialEnrichmentDegree;
  private ArrayList<Integer> enrichmentParametersX;
  private ArrayList<Integer> enrichmentParametersY;
  private ArrayList<Integer> enrichmentParametersZ;
  private String label;

  /**
   * Set the provided polynomial enrichment degree.
   * @param polynomialEnrichmentDegree the polynomialEnrichmentDegree to set
   */
  public void setPolynomialEnrichmentDegree(int polynomialEnrichmentDegree) {
    this.polynomialEnrichmentDegree = polynomialEnrichmentDegree;
  }
  
  /**
   * Get the provided polynomial enrichment degree.
   * @return the polynomial enrichment degree.
   */
  public int getPolynomialEnrichmentDegree() {
    return this.polynomialEnrichmentDegree;
  }

  @Override
  public void setEnrichmentParameters(ArrayList<Integer> parX, ArrayList<Integer> parY, ArrayList<Integer> parZ) {
    this.enrichmentParametersX = parX;
    this.enrichmentParametersY = parY;
    this.enrichmentParametersZ = parZ;
  }

  @Override
  public void setEnrichmentParameterX(ArrayList<Integer> parX) {
    this.enrichmentParametersX = parX;
  }

  @Override
  public void setEnrichmentParameterY(ArrayList<Integer> parY) {
    this.enrichmentParametersY = parY;
  }

  @Override
  public void setEnrichmentParameterZ(ArrayList<Integer> parZ) {
    this.enrichmentParametersZ = parZ;
  }

  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode) {
    double a = naturalCoordsInGlobalCoords.getElement(0);
    double b = naturalCoordsInGlobalCoords.getElement(1);
    double c = naturalCoordsInGlobalCoords.getElement(2);

    ArrayList<Double> multipliers = new ArrayList<Double>(); // for each nodal Dof (in this case all
    // the nodal dofs have the same multiplier)

    double xi = currentNode.getX();
    double yi = currentNode.getY();
    double zi = currentNode.getZ();

    PointValues scf = currentNode.getNode().getNodeValues("SCALING_FACTOR");
    double h = scf.getDoublePointValue(0);
    
    double multResult = 1.0;

    for (int contParameter = 0; contParameter < enrichmentParametersX.size(); contParameter++) {
      double mult = Math.pow(((a - xi) / h), enrichmentParametersX.get(contParameter)) * Math.pow(((b - yi) / h), enrichmentParametersY.get(contParameter))
          * Math.pow(((c - zi) / h), enrichmentParametersZ.get(contParameter));
      multResult = multResult * mult;
    }
    for (int contParameter = 0; contParameter < enrichmentParametersX.size(); contParameter++) {
      multipliers.add(multResult);
    }
  
    // all nodal dofs have the same multiplier, then:
    ArrayList<ArrayList<Double>> generalMul = new ArrayList<ArrayList<Double>>();

    int originalDofs = currentNode.getNumberOfOnlyFemDofs();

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
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector coordsOfxq, MfreeNode currentMfreeNode, Element element, ParametricElement parametricElement, AnalysisModel analysisModel) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, double[] g, ElementNode currentNode, Element element) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode) {
    double a = naturalCoordsInGlobalCoords.getElement(0);
    double b = naturalCoordsInGlobalCoords.getElement(1);
    double c = naturalCoordsInGlobalCoords.getElement(2);

    ArrayList<Double> xDerivedMult = new ArrayList<Double>();

    double xi = currentNode.getX();
    double yi = currentNode.getY();
    double zi = currentNode.getZ();

    PointValues scf = currentNode.getNode().getNodeValues("SCALING_FACTOR");
    double h = scf.getDoublePointValue(0);
    
    double multResult = 1.0;
    
    for (int contParameter = 0; contParameter < enrichmentParametersX.size(); contParameter++) { 
      double xDev;
      if (a == xi && enrichmentParametersX.get(contParameter) == 0) { // condition added in case of Q8 with a odd number of gp
        xDev = 0;
      } else {
        xDev = ((enrichmentParametersX.get(contParameter)) * (Math.pow((1 / h), enrichmentParametersX.get(contParameter))) * (Math.pow(((a - xi)), (enrichmentParametersX.get(contParameter) - 1))))
            * (Math.pow(((b - yi) / h), enrichmentParametersY.get(contParameter))) * (Math.pow(((c - zi) / h), enrichmentParametersZ.get(contParameter)));
      }
      multResult = multResult * xDev;
    }
    for (int contParameter = 0; contParameter < enrichmentParametersX.size(); contParameter++) {
      xDerivedMult.add(multResult);
    }
    
    // all nodal dofs have the same multiplier, then:
    ArrayList<ArrayList<Double>> generalXDerivedMult = new ArrayList<ArrayList<Double>>();

    int originalDofs = currentNode.getNumberOfOnlyFemDofs();

    for (int i = 0; i < originalDofs; i++) {
      generalXDerivedMult.add(xDerivedMult);
    }

    return generalXDerivedMult;
  }

  @Override
  public ArrayList<Double> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, Element element) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode, Element localElement) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode, Element element, ParametricElement parametricElement) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, double[] g, ElementNode currentNode, Element localElement) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode) {
    double a = naturalCoordsInGlobalCoords.getElement(0);
    double b = naturalCoordsInGlobalCoords.getElement(1);
    double c = naturalCoordsInGlobalCoords.getElement(2);

    ArrayList<Double> yDerivedMult = new ArrayList<Double>();

    double xi = currentNode.getX();
    double yi = currentNode.getY();
    double zi = currentNode.getZ();

    PointValues scf = currentNode.getNode().getNodeValues("SCALING_FACTOR");
    double h = scf.getDoublePointValue(0);
    
    double multResult = 1.0;

    for (int contParameter = 0; contParameter < enrichmentParametersY.size(); contParameter++) {
      double yDev;
      if (b == yi && enrichmentParametersY.get(contParameter) == 0) { // condition added in case
        // of Q8 with a odd number of gp
        yDev = 0;
      } else {
        yDev = Math.pow(((a - xi) / h), enrichmentParametersX.get(contParameter)) * enrichmentParametersY.get(contParameter) * (Math.pow((1 / h), enrichmentParametersY.get(contParameter)))
            * Math.pow(((b - yi)), (enrichmentParametersY.get(contParameter) - 1)) * Math.pow(((c - zi) / h), enrichmentParametersZ.get(contParameter));
      }
      multResult = multResult * yDev;
    }
    for (int contParameter = 0; contParameter < enrichmentParametersY.size(); contParameter++) {
      yDerivedMult.add(multResult);
    }
    
    // all nodal dofs have the same multiplier, then:
    ArrayList<ArrayList<Double>> generalYDerivedMult = new ArrayList<ArrayList<Double>>();

    int originalDofs = currentNode.getNumberOfOnlyFemDofs();

    for (int i = 0; i < originalDofs; i++) {
      generalYDerivedMult.add(yDerivedMult);
    }

    return generalYDerivedMult;
  }

  @Override
  public ArrayList<Double> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, Element element) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode, Element localElement) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode, Element element, ParametricElement parametricElement) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, double[] g, ElementNode currentNode, Element localElement) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode) {
    double a = naturalCoordsInGlobalCoords.getElement(0);
    double b = naturalCoordsInGlobalCoords.getElement(1);
    double c = naturalCoordsInGlobalCoords.getElement(2);

    ArrayList<Double> zDerivedMult = new ArrayList<Double>();

    double xi = currentNode.getX();
    double yi = currentNode.getY();
    double zi = currentNode.getZ();

    PointValues scf = currentNode.getNode().getNodeValues("SCALING_FACTOR");
    double h = scf.getDoublePointValue(0);
    
    double multResult = 1.0;
    
    for (int contParameter = 0; contParameter < enrichmentParametersZ.size(); contParameter++) {
      double zDev;
      if (c == zi && enrichmentParametersZ.get(contParameter) == 0) {
        zDev = 0;
      } else {
        zDev = Math.pow(((a - xi) / h), enrichmentParametersX.get(contParameter)) * Math.pow(((b - yi) / h), enrichmentParametersY.get(contParameter))
            * ((enrichmentParametersZ.get(contParameter)) * (Math.pow((1 / h), enrichmentParametersZ.get(contParameter))) * (Math.pow(((c - zi)), (enrichmentParametersZ.get(contParameter) - 1))));
      }
      multResult = multResult * zDev;
    }
    for (int contParameter = 0; contParameter < enrichmentParametersZ.size(); contParameter++) {
      zDerivedMult.add(multResult);
    }
    
    // all nodal dofs have the same multiplier, then:
    ArrayList<ArrayList<Double>> generalZDerivedMult = new ArrayList<ArrayList<Double>>();

    int originalDofs = currentNode.getNumberOfOnlyFemDofs();

    for (int i = 0; i < originalDofs; i++) {
      generalZDerivedMult.add(zDerivedMult);
    }

    return generalZDerivedMult;
  }

  @Override
  public ArrayList<Double> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, Element element) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode, Element localElement) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode, Element element, ParametricElement parametricElement) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, double[] g, ElementNode currentNode, Element localElement) {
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
    return enrichmentParametersX.size();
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
  
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliersForCohesiveCrack(IVector naturalCoordsInGlobalCoords, ElementNode currentNode) {
    double multResult = 1.0;
    
    ArrayList<Double> multipliers = new ArrayList<Double>(); // for each nodal Dof (in this case all
    // the nodal dofs have the same multiplier)
    for (int contParameter = 0; contParameter < enrichmentParametersX.size(); contParameter++) {
      double mult = 0.0;
      multResult = multResult * mult;
    }
    for (int contParameter = 0; contParameter < enrichmentParametersX.size(); contParameter++) {
      multipliers.add(multResult);
    }

    // all nodal dofs have the same multiplier, then:
    ArrayList<ArrayList<Double>> generalMul = new ArrayList<ArrayList<Double>>();

    int originalDofs = currentNode.getNumberOfOnlyFemDofs();

    for (int i = 0; i < originalDofs; i++) {
      generalMul.add(multipliers);
    }

    return generalMul;
  }

  @Override
  public int getAddedDofs() {
    // TODO Auto-generated method stub
    return 0;
  }

  @Override
  public ArrayList<Double> getJumpAtEnrichmentFunctionOnCrack(IVector naturalCoordsInGlobalCoords, ElementNode currentNode) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public boolean isThisACohesiveCrackEnrichment() {
    // TODO Auto-generated method stub
    return false;
  }

  @Override
  public ArrayList<ArrayList<Double>> getStandardEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode, Element element) {
    double a = naturalCoordsInGlobalCoords.getElement(0);
    double b = naturalCoordsInGlobalCoords.getElement(1);
    double c = naturalCoordsInGlobalCoords.getElement(2);

    ArrayList<Double> multipliers = new ArrayList<Double>(); // for each nodal Dof (in this case all
    // the nodal dofs have the same multiplier)

    double xi = currentNode.getX();
    double yi = currentNode.getY();
    double zi = currentNode.getZ();

    PointValues scf = currentNode.getNode().getNodeValues("SCALING_FACTOR");
    double h = scf.getDoublePointValue(0);
    
    double multResult = 0;

    for (int contParameter = 0; contParameter < enrichmentParametersX.size(); contParameter++) {
      double mult = Math.pow(((a - xi) / h), enrichmentParametersX.get(contParameter)) * Math.pow(((b - yi) / h), enrichmentParametersY.get(contParameter))
          * Math.pow(((c - zi) / h), enrichmentParametersZ.get(contParameter));
      multResult = multResult * mult;
    }
    for (int contParameter = 0; contParameter < enrichmentParametersX.size(); contParameter++) {
      multipliers.add(multResult);
    }
  
    // all nodal dofs have the same multiplier, then:
    ArrayList<ArrayList<Double>> generalMul = new ArrayList<ArrayList<Double>>();

    int originalDofs = currentNode.getNumberOfOnlyFemDofs();

    for (int i = 0; i < originalDofs; i++) {
      generalMul.add(multipliers);
    }

    return generalMul;
  }

}
