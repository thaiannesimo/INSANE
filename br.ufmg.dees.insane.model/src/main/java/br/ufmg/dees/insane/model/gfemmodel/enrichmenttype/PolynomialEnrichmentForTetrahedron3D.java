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
    
    int exponent = this.polynomialEnrichmentDegree - 1;
    int counter = this.polynomialEnrichmentDegree - 1;

    for (int contParameter = 0; contParameter < counter; contParameter++) {
      double mult1 = Math.pow(((a - xi) / h), exponent);
      double mult2 = Math.pow(((b - yi) / h), exponent);
      double mult3 = Math.pow(((c - zi) / h), exponent);
      multipliers.add(mult1);
      multipliers.add(mult2);
      multipliers.add(mult3);
      exponent++;
    }

    // all nodal dofs have the same multiplier, then:
    ArrayList<ArrayList<Double>> generalMul = new ArrayList<ArrayList<Double>>();

    int originalDofs = currentNode.getNumberOfOnlyFemDofs();

    for (int i = 0; i < originalDofs; i++) {
      generalMul.add(multipliers);
    }

    return generalMul;
  }
  
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliersOnSurfaceDiscontinuity(IVector naturalCoordsInGlobalCoords, ElementNode currentNode) {
    ArrayList<Double> multipliers = new ArrayList<Double>(); // for each nodal Dof (in this case all
    // the nodal dofs have the same multiplier)
    
    int counter = this.polynomialEnrichmentDegree - 1;

    for (int contParameter = 0; contParameter < counter; contParameter++) {
      double mult1 = 0.0;
      double mult2 = 0.0;
      double mult3 = 0.0;
      multipliers.add(mult1);
      multipliers.add(mult2);
      multipliers.add(mult3);
    }

    // all nodal dofs have the same multiplier, then:
    ArrayList<ArrayList<Double>> generalMul = new ArrayList<ArrayList<Double>>();

    int originalDofs = currentNode.getNumberOfOnlyFemDofs();

    for (int i = 0; i < originalDofs; i++) {
      generalMul.add(multipliers);
    }

    return generalMul;
  }
  
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliersOnCohesiveSurfaceDiscontinuity(IVector naturalCoordsInGlobalCoords, ElementNode currentNode) {
    ArrayList<Double> multipliers = new ArrayList<Double>(); // for each nodal Dof (in this case all
    // the nodal dofs have the same multiplier)
    
    int counter = this.polynomialEnrichmentDegree - 1;

    for (int contParameter = 0; contParameter < counter; contParameter++) {
      double mult1 = 0.0;
      double mult2 = 0.0;
      double mult3 = 0.0;
      multipliers.add(mult1);
      multipliers.add(mult2);
      multipliers.add(mult3);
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
    
    int exponent = this.polynomialEnrichmentDegree - 1;
    int counter = this.polynomialEnrichmentDegree - 1;

    for (int contParameter = 0; contParameter < counter; contParameter++) {
      double xDev1 = exponent * (1 / h) * Math.pow((a - xi) / h, (exponent - 1));
      double xDev2 = 0;
      double xDev3 = 0;
      xDerivedMult.add(xDev1);
      xDerivedMult.add(xDev2);
      xDerivedMult.add(xDev3);
      exponent++;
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
    
    int exponent = this.polynomialEnrichmentDegree - 1;
    int counter = this.polynomialEnrichmentDegree - 1;

    for (int contParameter = 0; contParameter < counter; contParameter++) {
      double yDev1 = 0;
      double yDev2 = exponent * (1 / h) * Math.pow((b - yi) / h, (exponent - 1));
      double yDev3 = 0;
      yDerivedMult.add(yDev1);
      yDerivedMult.add(yDev2);
      yDerivedMult.add(yDev3);
      exponent++;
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
    
    int exponent = this.polynomialEnrichmentDegree - 1;
    int counter = this.polynomialEnrichmentDegree - 1;

    for (int contParameter = 0; contParameter < counter; contParameter++) {
      double zDev1 = 0;
      double zDev2 = 0;
      double zDev3 = exponent * (1 / h) * Math.pow((c - zi) / h, (exponent - 1));
      zDerivedMult.add(zDev1);
      zDerivedMult.add(zDev2);
      zDerivedMult.add(zDev3);
      exponent++;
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
    // TODO Auto-generated method stub

  }

  @Override
  public String getLabel() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public int getNumberOfParameters() {
    // TODO Auto-generated method stub
    return 0;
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
    
    ArrayList<Double> multipliers = new ArrayList<Double>(); // for each nodal Dof (in this case all
    // the nodal dofs have the same multiplier)
    int counter = this.polynomialEnrichmentDegree - 1;
    for (int contParameter = 0; contParameter < counter; contParameter++) {
      double mult1 = 0.0;
      double mult2 = 0.0;
      double mult3 = 0.0;
      multipliers.add(mult1);
      multipliers.add(mult2);
      multipliers.add(mult3);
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
