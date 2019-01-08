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

package br.ufmg.dees.insane.model.femmodel.problemdriver;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.PlaneShell;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.shape.FlatShellShape;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * Class representing a FlatShell problem driver.
 * @author Samuel Penna, Roque Pitangueira, Flavio Ajeje
 * @since 23/03/2009
 */
public class FlatShell extends SolidMech {

  private static final long serialVersionUID = 1L;
  private ProblemDriver bendingProblemDriver;
  private ProblemDriver membraneProblemDriver;

  @Override
  public String getLabel() {
    return "FlatShell";
  }

  @Override
  public IMatrix getA(Element e) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getB(Element e) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getC(Element e) throws Exception {
    PlaneShell initialAnalysisModel = (PlaneShell) e.getAnalysisModel();

    e.setAnalysisModel(initialAnalysisModel.getPlaneAnalysisModel());
    e.setProblemDriver(this.getMembraneProblemDriver());

    for (int i = 0; i < e.getDegenerations().size(); i++) {
      Degeneration dgn = e.getDegenerations().get(i);
      dgn.getRepresentation().setAnalysisModel(e.getAnalysisModel());
    }

    IMatrix km = e.getProblemDriver().getC(e);

    e.setAnalysisModel(initialAnalysisModel.getPlateAnalysisModel());
    e.setProblemDriver(this.getBendingProblemDriver());
    e.setShape(((FlatShellShape) e.getShape()).getBendingShapeFunction());

    for (int i = 0; i < e.getDegenerations().size(); i++) {
      Degeneration dgn = e.getDegenerations().get(i);
      dgn.getRepresentation().setAnalysisModel(e.getAnalysisModel());
    }

    IMatrix kf = e.getProblemDriver().getC(e);

    ProblemDriver initialProblemDriver = e.getProblemDriver();
    Shape initialShape = e.getShape();

    e.setAnalysisModel(initialAnalysisModel);
    e.setProblemDriver(initialProblemDriver);
    e.setShape(initialShape);

    for (int i = 0; i < e.getDegenerations().size(); i++) {
      Degeneration dgn = e.getDegenerations().get(i);
      dgn.getRepresentation().setAnalysisModel(e.getAnalysisModel());
    }

    int nNodes = e.getIncidence().size();
    int numberOfDegreesOfFreedom = 5 * nNodes;
    IMatrix globalStiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);

    for (int i = 0; i < nNodes; i++) {
      for (int j = 0; j < nNodes; j++) {
        km.copySubMatrix(2 * i, 2 * j, 2, 2, 5 * i, 5 * j, globalStiffnessMatrix);
        kf.copySubMatrix(3 * i, 3 * j, 3, 3, 5 * i + 2, 5 * j + 2, globalStiffnessMatrix);
      }
    }

    IMatrix matrixT = e.getAnalysisModel().getTransformationMatrix(null, e.getGlobalCartesianNodalCoordsMatrix());
    globalStiffnessMatrix.mul(matrixT);
    matrixT.transpose();
    matrixT.mul(globalStiffnessMatrix);

    return matrixT;
  }

  @Override
  public IVector getE(Element e) {
    IVector e1 = new IVector(e.getNumberOfDegreesOfFreedom());
    return e1;
  }

  @Override
  public IVector getF(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getIncrementalA(Element e) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getIncrementalB(Element e) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getIncrementalC(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getTotalA(Element e) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getTotalB(Element e) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getTotalC(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getRpm(Element e) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getRpmCauchy(Element e) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getCpm(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getCpmCauchy(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public boolean isCombinable(AnalysisModel a) {
    // TODO Auto-generated method stub
    return false;
  }

  /**
   * Return the bending problemdriver.
   * @return the problemDrive
   */
  public ProblemDriver getBendingProblemDriver() {
    return bendingProblemDriver;
  }

  /**
   * Sets BendingProblemDriver.
   * @param bendingProblemDriver the problemdriver
   */
  public void setBendingProblemDriver(ProblemDriver bendingProblemDriver) {
    this.bendingProblemDriver = bendingProblemDriver;
  }

  /**
   * Return the membrane problemdriver.
   * @return the problemDrive
   */
  public ProblemDriver getMembraneProblemDriver() {
    return membraneProblemDriver;
  }

  /**
   * Sets MembraneProblemDriver.
   * @param membraneProblemDriver the problemdriver
   */
  public void setMembraneProblemDriver(ProblemDriver membraneProblemDriver) {
    this.membraneProblemDriver = membraneProblemDriver;
  }

  @Override
  public IMatrix getGlm(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getQlm(Element e) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getCnm(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getCpn(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getRNm(Element e) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getRNmComplementary(Element e) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getIncrementalCnm(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getTotalCnm(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getIncrementalRNmComplementary(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getTotalRNmComplementary(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getH(Element e, double factor) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

}