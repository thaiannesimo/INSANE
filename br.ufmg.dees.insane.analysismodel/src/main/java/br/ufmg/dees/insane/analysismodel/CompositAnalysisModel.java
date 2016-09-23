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

package br.ufmg.dees.insane.analysismodel;

import br.ufmg.dees.insane.util.geometricproperties.GeometricProperties;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import java.util.ArrayList;
import java.util.ListIterator;

/**
 * 
 * A class representing an analysis model Composite Quadrilateral.
 * 
 * @author Saulo Silvestre
 * @since February 2012,
 */

public class CompositAnalysisModel extends AnalysisModel {

  private static final long serialVersionUID = 1L;

  /** instance responsible to represent the analysis model of the parent element. */
  private AnalysisModel parentAnalysisModel;

  /** instance responsible to represent the analysis model of the embedded element. */
  private ArrayList<AnalysisModel> layerAnalysisModel = new ArrayList<AnalysisModel>();

  /** instance responsible to represent the analysis model of the bond element. */
  private ArrayList<AnalysisModel> bondAnalysisModel = new ArrayList<AnalysisModel>();

  /** Label analysis Model. */
  private String label = "CompositeQuadrilateral";

  /**
   * @param label the label to set
   */
  public void setLabel(String label) {
    this.label = label;
  }

  /**
   * Returns the layer AnalysisModel with the specified label.
   * 
   * @param a The label of the desired AnalysisModel.
   * @return The AnalysisModel with the specified label.
   */
  public AnalysisModel getLayerAnalysisModel(String a) {
    AnalysisModel am;
    ListIterator<AnalysisModel> ams = layerAnalysisModel.listIterator();
    while (ams.hasNext()) {
      am = ams.next();
      if (am.getLabel().equals(a)) {
        return (am);
      }
    }
    return (null);
  }

  /**
   * Returns the layer AnalysisModel with the specified label.
   * 
   * @param a The label of the desired AnalysisModel.
   * @return The AnalysisModel with the specified label.
   */
  public AnalysisModel getBondAnalysisModel(String a) {
    AnalysisModel am;
    ListIterator<AnalysisModel> ams = bondAnalysisModel.listIterator();
    while (ams.hasNext()) {
      am = ams.next();
      if (am.getLabel().equals(a)) {
        return (am);
      }
    }
    return (null);
  }

  /**
   * add layer Analysis Model.
   * 
   * @param layerAM the layer bond AnalysisModel
   */
  public void addlayerAnalysisModel(AnalysisModel layerAM) {
    layerAnalysisModel.add(layerAM);
  }

  /**
   * add bond Anlysis Model.
   * 
   * @param bondAM the layer bond AnalysisModel
   */
  public void addBondAnalysisModel(AnalysisModel bondAM) {
    bondAnalysisModel.add(bondAM);
  }

  /**
   * @return the layerAnalysisModel
   */
  public ArrayList<AnalysisModel> getLayerAnalysisModel() {
    return layerAnalysisModel;
  }

  /**
   * @param layerAnalysisModel the layerAnalysisModel to set
   */
  public void setLayerAnalysisModel(ArrayList<AnalysisModel> layerAnalysisModel) {
    this.layerAnalysisModel = layerAnalysisModel;
  }

  /**
   * @return the bondAnalysisModel
   */
  public ArrayList<AnalysisModel> getBondAnalysisModel() {
    return bondAnalysisModel;
  }

  /**
   * @param bondAnalysisModel the bondAnalysisModel to set
   */
  public void setBondAnalysisModel(ArrayList<AnalysisModel> bondAnalysisModel) {
    this.bondAnalysisModel = bondAnalysisModel;
  }

  /**
   * @return the parentAnalysisModel
   */
  public AnalysisModel getParentAnalysisModel() {
    return parentAnalysisModel;
  }

  /**
   * @param parentAnalysisModel the parentAnalysisModel to set
   */
  public void setParentAnalysisModel(AnalysisModel parentAnalysisModel) {
    this.parentAnalysisModel = parentAnalysisModel;
  }

  /**
   * Returns the number of degrees of freedom of parent element.
   * 
   * @param n The number of nodes.
   * @return the number of degrees of freedom.
   */
  public int getParentNumberOfDOF(int n) {

    return parentAnalysisModel.getNumberOfDOF(n);
  }

  /**
   * Returns the number of degrees of freedom of embedded element.
   * 
   * @param n The number of nodes.
   * @param layerAnalysisModel id of layer analysis Model
   * @return the number of degrees of freedom.
   */
  public int getLayerNumberOfDOF(String layerAnalysisModel, int n) {

    return this.getLayerAnalysisModel(layerAnalysisModel).getNumberOfDOF(n);
  }

  /**
   * Returns the number of degrees of freedom of embedded element.
   * 
   * @param n The number of nodes.
   * @param bondAnalysisModel id of bond analysis Model
   * @return the number of degrees of freedom.
   */
  public int getBondNumberOfDOF(String bondAnalysisModel, int n) {

    return this.getBondAnalysisModel(bondAnalysisModel).getNumberOfDOF(n);
  }

  /**
   * Returns the Embedded layer jacobian transformation ac.
   * 
   * @param dl The matrix containing local derivates of shape functions.
   * @param cN The matrix containing the nodal coordinates in cartesian system.
   * @return The Embedded jacobian transformation.
   */
  public double getlayerJacobianTransformation(IMatrix dl, IMatrix cN) {

    IVector derivadas = new IVector(2);
    IVector layerCoor = new IVector(cN.getNumRow() * 2);
    layerCoor.add2(cN.getColumn(0), 0);
    layerCoor.add2(cN.getColumn(1), cN.getNumRow());
    IMatrix aux = dl;
    IMatrix derivedShape = new IMatrix(2, layerCoor.getSize());
    derivedShape.add(aux, 0, 0);
    derivedShape.add(aux, 1, cN.getNumRow());
    derivadas = derivedShape.mul(layerCoor);
    double a = Math.pow(derivadas.getElement(0), 2);
    double b = Math.pow(derivadas.getElement(1), 2);
    double j = 1 / (Math.sqrt(a + b));
    return j;
  }

  /**
   * Returns the Embedded Internal Variable Operator (Bs).
   * 
   * @param d The matrix containing local derivates of parent shape functions.
   * @param cN The matrix containing the parent nodal coordinates in cartesian system.
   * @param cosDir The vector containing directors cosines.
   * @return The matrix representing the transformation between internal variable and state variable
   *         in the steel (Bs)
   */
  public IMatrix getBs(IMatrix d, IMatrix cN, IVector cosDir) {

    IMatrix bS = new IMatrix(1, 2 * cN.getNumRow());
    IMatrix j = (d.mul2(cN)).inverse();
    double cos = cosDir.getElement(0);
    double sin = cosDir.getElement(1);
    IMatrix dG = j.mul2(d);

    IMatrix dGX = dG.getRow2(0);
    IMatrix dGY = dG.getRow2(1);
    dGX.scale(cos * cos);
    dGY.scale(cos * sin);
    bS.add(dGX.add2(dGY), 0, 0);

    dGX = dG.getRow2(0);
    dGY = dG.getRow2(1);
    dGX.scale(cos * sin);
    dGY.scale(sin * sin);
    bS.add(dGX.add2(dGY), 0, cN.getNumRow());

    return bS;
  }

  /**
   * Returns the Bond Internal Variable Operator (Bb).
   * 
   * @param d The matrix containing local derivates of embedde shape functions.
   * @param cN The matrix containing the layer nodal coordinates in cartesian system.
   * @param bondAnalysisModel bondAnalysisModel
   * @return The matrix representing the transformation between internal variable and state variable
   *         (B)
   */
  public IMatrix getBondInternalVariablesOperator(IMatrix d, IMatrix cN, String bondAnalysisModel) {

    IMatrix bB = this.getBondAnalysisModel(bondAnalysisModel).getInternalVariablesOperator(d, null,
        null, null);
    bB.scale(getlayerJacobianTransformation(d, cN));
    return bB;

  }

  /**
   * Returns the Internal Variable Operator matrix related to analysis model the parente element.
   * 
   * @param d The matrix containing local derivates of shape functions.
   * @param d2 The matrix containing local second derivates of shape functions.
   * @param n The vector containing shape functions in natural coordinates.
   * @param c The matrix containing nodal coordinates in cartesian system.
   * @return The matrix representing the transformation between internal variable and state variable
   *         (B)
   */
  public IMatrix getParentInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {

    return this.getParentAnalysisModel().getInternalVariablesOperator(d, d2, n, c);
  }

  /**
   * Returns the Internal Variable Operator matrix related to analysis model the bond element.
   * 
   * @param d The matrix containing local derivates of shape functions.
   * @param d2 The matrix containing local second derivates of shape functions.
   * @param n The vector containing shape functions in natural coordinates.
   * @param c The matrix containing nodal coordinates in cartesian system.
   * @param layerAnalysisModel layerAnalysisModel
   * @return The matrix representing the transformation between internal variable and state variable
   *         (B)
   */
  public IMatrix getLayerInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c,
      String layerAnalysisModel) {

    return this.getLayerAnalysisModel(layerAnalysisModel).getInternalVariablesOperator(d, d2, n, c);

  }

  /**
   * Returns the Internal Variable Operator matrix related to analysis model the bond element.
   * 
   * @param d The matrix containing local derivates of shape functions.
   * @param d2 The matrix containing local second derivates of shape functions.
   * @param n The vector containing shape functions in natural coordinates.
   * @param c The matrix containing nodal coordinates in cartesian system.
   * @param bondAnalysisModel
   * @return The matrix representing the transformation between internal variable and state variable
   *         (B)
   */
  public IMatrix getBondInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c,
      String bondAnalysisModel) {

    return this.getBondAnalysisModel(bondAnalysisModel).getInternalVariablesOperator(d, d2, n, c);
  }

  /**
   * Mounts the matrix of the material properties for the analysis model the Parent Element.
   * 
   * @param e The matrix of material properties.
   * @return The matrix representing the transformation between dual internal variable and the
   *         internal variable (D)
   */
  public IMatrix getParentDualInternalVariablesOperator(IMatrix e) {

    return this.getParentAnalysisModel().getDualInternalVariablesOperator(e);
  }

  /**
   * Mounts the matrix of the material properties for the analysis model the Parent Element.
   * 
   * @param e The matrix of material properties.
   * @param analysismodel analysismodel
   * @return The matrix representing the transformation between dual internal variable and the
   *         internal variable (D)
   */
  public IMatrix getEmbeddedLayerDualInternalVariablesOperator(IMatrix e, String analysismodel) {

    return this.getLayerAnalysisModel(analysismodel).getDualInternalVariablesOperator(e);
  }

  /**
   * Mounts the matrix of the material properties for the analysis model the Parent Element.
   * 
   * @param e The matrix of material properties.
   * @param bondAnalysisModel;
   * @param bondAnalysisModel bondAnalysisModel;
   * @return The matrix representing the transformation between dual internal variable and the
   *         internal variable (D)
   */
  public IMatrix getBondDualInternalVariablesOperator(IMatrix e, String bondAnalysisModel) {

    return this.getBondAnalysisModel(bondAnalysisModel).getDualInternalVariablesOperator(e);
  }

  /**
   * Modifies matrix of the Dual Internal Variable Operator for the analysis model the parent
   * element. the parent Element
   * 
   * @param e The matrix representing the transformation between dual internal variable and the
   *          internal variable (D).
   * @param gps The GeometricProperties of Degeneration.
   * @return The Dual Internal Variable Operator modified.
   */
  public IMatrix modifyDualInternalVariablesOperatorOfParenteElement(IMatrix e,
      GeometricProperties gps) {

    return this.getParentAnalysisModel().modifyDualInternalVariablesOperator(e, gps);
  }

  /**
   * Modifies matrix of the Dual Internal Variable Operator for the analysis model the emebedded
   * layer. the parent Element
   * 
   * @param e The matrix representing the transformation between dual internal variable and the
   *          internal variable (D).
   * @param gps The GeometricProperties of Degeneration.
   * @param layerAnalysisModel
   * @return The Dual Internal Variable Operator modified.
   */
  public IMatrix modifyDualInternalVariablesOperatorOfEmbeddeLayerElement(IMatrix e,
      GeometricProperties gps, String layerAnalysisModel) {

    return this.getLayerAnalysisModel(layerAnalysisModel).modifyDualInternalVariablesOperator(e,
        gps);
  }

  /**
   * Modifies matrix of the Dual Internal Variable Operator for the analysis model the bond part.
   * the parent Element
   * 
   * @param e The matrix representing the transformation between dual internal variable and the
   *          internal variable (D).
   * @param gps The GeometricProperties of Degeneration.
   * @param bondAnalysisModel bondAnalysisModel
   * @return The Dual Internal Variable Operator modified.
   */
  public IMatrix modifyDualInternalVariablesOperatorOfBond(IMatrix e, GeometricProperties gps,
      String bondAnalysisModel) {

    return this.getBondAnalysisModel(bondAnalysisModel).modifyDualInternalVariablesOperator(e, gps);
  }

  /**
   * Modifies vector of the Dual Internal Variable Operator for the analysis the parent element.
   * 
   * @param s The Dual Internal Variable Vector.
   * @param gps The GeometricProperties of Degeneration.
   * @return The Dual Internal Variable Vector modified.
   */
  public IVector modifyDualInternalVariablesVectorOfParenteElement(IVector s,
      GeometricProperties gps) {

    return this.getParentAnalysisModel().modifyDualInternalVariablesVector(s, gps);
  }

  /**
   * Modifies vector of the Dual Internal Variable Operator for the analysis model the embedded
   * layer.
   * 
   * @param s The Dual Internal Variable Vector.
   * @param gps The GeometricProperties of Degeneration.
   * @param layerAnalysisModel layerAnalysisModel
   * @return The Dual Internal Variable Vector modified.
   */
  public IVector modifyDualInternalVariablesVectorOfEmbeddeLayerElement(IVector s,
      GeometricProperties gps, String layerAnalysisModel) {

    return this.getLayerAnalysisModel(layerAnalysisModel).modifyDualInternalVariablesVector(s, gps);
  }

  /**
   * Modifies vector of the Dual Internal Variable Operator for the analysis model the bond.
   * 
   * @param s The Dual Internal Variable Vector.
   * @param gps The GeometricProperties of Degeneration.
   * @param layerAnalysisModel layerAnalysisModel
   * @return The Dual Internal Variable Vector modified.
   */
  public IVector modifyDualInternalVariablesVectorOfBond(IVector s, GeometricProperties gps,
      String layerAnalysisModel) {

    return this.getLayerAnalysisModel(layerAnalysisModel).modifyDualInternalVariablesVector(s, gps);
  }

  /**
   * Mounts the State Variable operator matrix accordingly to the parente elemente AnalysisModel.
   * 
   * @param d The matrix containing local derivates of shape functions.
   * @param n The vector containing shape functions in natural coordinates.
   * @param c The matrix containing nodal coordinates in cartesian system.
   * @return The State Variable operator matrix accordingly to the AnalysisModel type.
   */
  public IMatrix getParenteStateVariablesOperator(IMatrix d, IVector n, IMatrix c) {

    return this.getParentAnalysisModel().getStateVariablesOperator(d, n, c);
  }

  /**
   * Mounts the State Variable operator matrix accordingly to the embedded layer AnalysisModel.
   * 
   * @param d The matrix containing local derivates of shape functions.
   * @param n The vector containing shape functions in natural coordinates.
   * @param c The matrix containing nodal coordinates in cartesian system.
   * @param layerAnalysisModel layerAnalysisModel
   * @return The State Variable operator matrix accordingly to the AnalysisModel type.
   */
  public IMatrix getEmbeddedLayerStateVariablesOperator(IMatrix d, IVector n, IMatrix c,
      String layerAnalysisModel) {

    return this.getLayerAnalysisModel(layerAnalysisModel).getStateVariablesOperator(d, n, c);
  }

  /**
   * Mounts the State Variable operator matrix accordingly to the bond element AnalysisModel.
   * 
   * @param d The matrix containing local derivates of shape functions.
   * @param n The vector containing shape functions in natural coordinates.
   * @param c The matrix containing nodal coordinates in cartesian system.
   * @param bondAnalysisModel bondAnalysisModel
   * @return The State Variable operator matrix accordingly to the AnalysisModel type.
   */
  public IMatrix getBondParenteStateVariablesOperator(IMatrix d, IVector n, IMatrix c,
      String bondAnalysisModel) {

    return this.getBondAnalysisModel(bondAnalysisModel).getStateVariablesOperator(d, n, c);
  }

  /** {@inheritDoc} */
  @Override
  public int getNumberOfInternalVariables() {

    return 5;

  }

  /** {@inheritDoc} */
  @Override
  public int getNumberOfDualInternalVariables() {

    return 5;
  }

  /** {@inheritDoc} */
  @Override
  public String[] getInternalVariablesLabels() {

    String[] dLabels = { "Strain_exx", "Strain_eyy", "Strain_exy", "Strain_es", "Slip" };

    return dLabels;
  }

  /** {@inheritDoc} */
  @Override
  public String[] getDualInternalVariablesLabels() {

    String[] dLabels = { "Stress_Sxx", "Stress_Syy", "Stress_Sxy", "Stress_Ss", "Bond" };

    return dLabels;
  }

  /** {@inheritDoc} */
  @Override
  public String getLabel() {

    return label;
  }

  /** {@inheritDoc} */
  @Override
  public int getDominion() {

    return 3;
  }

  /** {@inheritDoc} */
  @Override
  public StringPointValues getDOFLabels() {
    StringPointValues spv = new StringPointValues();
    spv.addPointValue("Dx");
    spv.addPointValue("Dy");
    spv.addPointValue("w");
    return spv;
  }

  /** {@inheritDoc} */
  @Override
  public ArrayList<StringPointValues> getDOFLabels(int n) {

    ArrayList<StringPointValues> al = new ArrayList<StringPointValues>();
    StringPointValues spv = this.getDOFLabels();
    for (int i = 0; i < n; i++) {
      al.add(i, spv);
    }
    return al;
  }

  /** {@inheritDoc} */
  @Override
  public int getNumberOfDOF(int n) {

    return this.getDominion() * n;
  }

  /** {@inheritDoc} */
  @Override
  public int getDOFindex(String s, int nDOF) {

    if (s.trim().equals("DX")) {
      return 0;
    } else if (s.trim().equals("Dy")) {
      return 1;
    } else if (s.trim().equals("w")) {
      return 2;
    } else {
      return -1;
    }

  }

  /** {@inheritDoc} */
  @Override
  public boolean containsDOFlabel(String s) {

    boolean b = false;
    if (s.trim().equals("Dx") || s.trim().equals("Dy") || s.trim().equals("w")) {
      b = true;
    }
    return b;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {

    return null;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cN) {

    return null;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getDualInternalVariablesOperator(IMatrix e) {

    return null;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix modifyDualInternalVariablesOperator(IMatrix e, GeometricProperties gps) {

    return null;
  }

  /** {@inheritDoc} */
  @Override
  public IVector modifyDualInternalVariablesVector(IVector s, GeometricProperties gps) {

    return null;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getStateVariablesOperator(IMatrix d, IVector n, IMatrix c) {

    return null;
  }

}