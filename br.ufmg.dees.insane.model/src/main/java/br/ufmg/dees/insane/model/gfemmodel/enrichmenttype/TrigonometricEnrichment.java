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
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;

// WARNING: CLASS STILL NOT FUNCTIONAL - UNDER DEVELOPMENT.

/**
 * A class representing a trigonometric enrichment.
 * @author Yuri Oselieri, Felicio Barros
 * @since May 2014
 */
public class TrigonometricEnrichment extends EnrichmentType {

  private ArrayList<Double> associateFrequency;
  private String label;

  /**
   * getAssociateFrequency.
   * @return associateFrequency.
   **/
  public ArrayList<Double> getAssociateFrequency() {
    return associateFrequency;
  }

  /**
   * set the array of associate frequencies.
   * @param associateFrequency associateFrequency
   */
  public void setAssossiateFrequency(ArrayList<Double> associateFrequency) {
    this.associateFrequency = associateFrequency;
  }

  /**
   * set specific associate frequency in the position n of the array.
   * @param frequency to set
   * @param n n
   */
  public void setAssossiateFrequency(double frequency, int n) {
    this.associateFrequency.set(n, frequency);
  }

  @Override
  public String getLabel() {
    return label;
  }

  @Override
  public void setLabel(String label) {
    this.label = label;
  }

  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode, Element element) {

    IMatrix cN = element.getLocalCartesianNodalCoordsMatrix();
    int problemDimension = cN.getNumCol();

    // Cartesian coordinates of the Gauss point
    double a = naturalCoordsInGlobalCoords.getElement(0);
    //double b = naturalCoordsInGlobalCoords.getElement(1);
    //double c = naturalCoordsInGlobalCoords.getElement(2);

    // Cartesian coordinates of the current node
    double xcn = currentNode.getX();
    //double ycn = currentNode.getY();
    //double zcn = currentNode.getZ();

    ArrayList<Double> multipliers = new ArrayList<Double>();

    // Calculating the multipliers for 1D bar with 2 nodes
    if (problemDimension == 1 & cN.getNumRow() == 2) {
      double length = Math.abs(cN.getElement(0, 0) - cN.getElement(1, 0));
      double rho = element.getDegenerations().get(0).getMaterial().getMaterialValues(Material.DENSITY);
      double young = element.getDegenerations().get(0).getMaterial().getMaterialValues(Material.ELASTICITY);
      double xn1 = element.getNode(0).getX();
      double xn2 = element.getNode(1).getX();
      double beta1 = Math.pow((rho / young), 0.5) * length;

      // Taking into account the number of enrichment levels
      for (int count = 0; count < associateFrequency.size(); count++) {
        double beta = beta1 * associateFrequency.get(count);
        // Calculating the multipliers of the N1 shape function
        if (xcn == xn1) {
          double v1 = Math.sin(beta * a / length);
          multipliers.add(v1);
          double v2 = Math.cos(beta * a / length) - 1;
          multipliers.add(v2);
          // Calculating the multipliers of the N2 shape function
        } else if (xcn == xn2) {
          double v3 = Math.sin(beta * (a / length - 1));
          multipliers.add(v3);
          double v4 = Math.cos(beta * (a / length - 1)) - 1;
          multipliers.add(v4);
        }
      }
    }

    // Considering the same multipliers for all nodal DOFs
    ArrayList<ArrayList<Double>> generalMul = new ArrayList<ArrayList<Double>>();
    int originalDofs = currentNode.getNumberOfOnlyFemDofs();
    for (int i = 0; i < originalDofs; i++) {
      generalMul.add(multipliers);
    }

    return generalMul;
  }

  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, double[] g, ElementNode currentNode, Element localElement) {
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
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode, Element element) {

    IMatrix cN = element.getLocalCartesianNodalCoordsMatrix();
    int problemDimension = cN.getNumCol();

    // Cartesian coordinates of the Gauss point
    double a = naturalCoordsInGlobalCoords.getElement(0);
    //double b = naturalCoordsInGlobalCoords.getElement(1);
    //double c = naturalCoordsInGlobalCoords.getElement(2);

    // Cartesian coordinates of the current node
    double xcn = currentNode.getX();
    //double ycn = currentNode.getY();
    //double zcn = currentNode.getZ();

    ArrayList<Double> yDerivedMult = new ArrayList<Double>();

    // Calculating the multipliers for 1D bar with 2 nodes
    if (problemDimension == 1 & cN.getNumRow() == 2) {
      double length = Math.abs(cN.getElement(0, 0) - cN.getElement(1, 0));
      double rho = element.getDegenerations().get(0).getMaterial().getMaterialValues(Material.DENSITY);
      double young = element.getDegenerations().get(0).getMaterial().getMaterialValues(Material.ELASTICITY);
      double xn1 = element.getNode(0).getX();
      double xn2 = element.getNode(1).getX();
      double beta1 = Math.pow((rho / young), 0.5) * length;

      // Taking into account the number of enrichment levels
      for (int count = 0; count < associateFrequency.size(); count++) {
        double beta = beta1 * associateFrequency.get(count);
        // Calculating the multipliers of the N1 derived shape function (B1)
        if (xcn == xn1) {
          double v1 = (beta / length) * Math.cos(beta * a / length);
          yDerivedMult.add(v1);
          double v2 = (-beta / length) * Math.sin(beta * a / length);
          yDerivedMult.add(v2);
          // Calculating the multipliers of the N2 derived shape function (B2)
        } else if (xcn == xn2) {
          double v3 = (beta / length) * Math.cos(beta * (a / length - 1));
          yDerivedMult.add(v3);
          double v4 = (-beta / length) * Math.sin(beta * (a / length - 1));
          yDerivedMult.add(v4);
        }
      }
    }

    // Considering the same multipliers for all nodal DOFs
    ArrayList<ArrayList<Double>> generalXDerivedMult = new ArrayList<ArrayList<Double>>();
    int originalDofs = currentNode.getNumberOfOnlyFemDofs();
    for (int i = 0; i < originalDofs; i++) {
      generalXDerivedMult.add(yDerivedMult);
    }

    return generalXDerivedMult;

  }

  @Override
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<Double> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, Element element) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, double[] g, ElementNode currentNode, Element localElement) {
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
  public int getNumberOfParameters() {
    return this.associateFrequency.size();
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
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode) {
    // TODO Auto-generated method stub
    return null;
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
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, double[] g, ElementNode currentNode, Element localElement) {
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
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode) {
    // TODO Auto-generated method stub
    return null;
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
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, double[] g, ElementNode currentNode, Element localElement) {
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
  public Shape getOriginalShape() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public void setOriginalShape(Shape originalShape) {
    // TODO Auto-generated method stub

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
    // TODO Auto-generated method stub
    return null;
  }

}