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
import br.ufmg.dees.insane.fundamentalsolution.FundamentalSolution;
import br.ufmg.dees.insane.model.bemmodel.problemdriver.BemProblemDriver;
import br.ufmg.dees.insane.model.discretevalues.DiscreteDomainValue;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.gfemmodel.problemdriver.GFemParametric;
import br.ufmg.dees.insane.model.gfemmodel.problemdriver.GFemPhysicallyNonLinear;
import br.ufmg.dees.insane.model.gfemmodel.problemdriver.GFemPhysicallyNonLinearForCrackSurface;
import br.ufmg.dees.insane.model.hpcloudmodel.problemdriver.HpCloudParametric;
import br.ufmg.dees.insane.model.hpcloudmodel.problemdriver.HpCloudParametricScni;
import br.ufmg.dees.insane.model.hpcloudmodel.problemdriver.HpCloudPhysicallyNonLinear;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationCell;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.SmoothingDomain;
import br.ufmg.dees.insane.model.meshfreemodel.problemdriver.GeometricallyNonlinearTotalLagrangianSmoothedPim;
import br.ufmg.dees.insane.model.meshfreemodel.problemdriver.MeshfreeSolidMech;
import br.ufmg.dees.insane.model.meshfreemodel.problemdriver.PhaseFieldPhysicallyNonLinearMeshfree;
import br.ufmg.dees.insane.model.meshfreemodel.problemdriver.PhaseFieldPhysicallyNonLinearSmoothedPim;
import br.ufmg.dees.insane.model.meshfreemodel.problemdriver.PhaseFieldPhysicallyNonLinearSmoothedPimPressureLoad;
import br.ufmg.dees.insane.model.meshfreemodel.problemdriver.PhysicallyNonlinearMeshfreeSolidMech;
import br.ufmg.dees.insane.model.meshfreemodel.problemdriver.PhysicallyNonlinearSmoothedPim;
import br.ufmg.dees.insane.model.meshfreemodel.problemdriver.SmoothedPim;
import br.ufmg.dees.insane.model.meshfreemodel.supportdomain.SupportDomain;
import br.ufmg.dees.insane.model.xfemmodel.xfemproblemdriver.CohesiveCrackProblemDriver;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * A class defining a problem driver. AX" + BX' + CX = R - F
 * @author Luciana Camara, Roque Pitangueira, Flavio Fonseca
 * @since May 2005, last modified December 2020
 */
public abstract class ProblemDriver implements Serializable {

  private static final long serialVersionUID = 1L;

  /**
   * Returns the label of this ProblemDriver.
   * @return The label of this ProblemDriver.
   */
  public abstract String getLabel();

  
  /**
   * Returns the local stiffness.
   * @param e The element
   * @return c
   */
  public IMatrix getLocalC(Element e) {
    IMatrix c = null;
    try {
      c = this.getC(e);
    } catch (Exception e1) {
      // TODO Auto-generated catch block
      e1.printStackTrace();
    }
    return c;
  }

  /**
   * Mounts the problem equation's matrix A.
   * @param e The element for which the matrix will be mounted
   * @return a matrix with the A values
   */
  public IMatrix getA(Element e) {
    throw new UnsupportedOperationException("Operation not supported");
  }
  
  /**
   * Mounts the problem equation matrix A.
   * 
   * @param sd the support domain for which the matrix will be mounted
   * @return the matrix with the A values
   */
  public IMatrix getA(SupportDomain sd) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Mounts the problem equation's matrix B.
   * @param e The element for which the matrix will be mounted
   * @return a matrix with the B values
   */
  public IMatrix getB(Element e) {
    throw new UnsupportedOperationException("Operation not supported");
  }
  
  /**
   * Mounts the problem equation matrix B.
   * 
   * @param sd the support domain for which the matrix will be mounted
   * @return the matrix with the B values
   */
  public IMatrix getB(SupportDomain sd) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Mounts the problem equation's matrix C.
   * @param e The element for which the matrix will be mounted
   * @return a matrix with the C values
   * @throws Exception An Exception can be thrown
   */
  public IMatrix getC(Element e) throws Exception {
    throw new UnsupportedOperationException("Operation not supported");
  }
  
  /**
   * Mounts the problem equation matrix C.
   * 
   * @param sd the support domain for which the matrix will be mounted
   * @param intCell the integration cell containing the integration point associated to sd
   * @return the matrix with the C values
   * @throws Exception exception
   */
  public IMatrix getC(SupportDomain sd, IntegrationCell intCell) throws Exception {
    throw new UnsupportedOperationException("Operation not supported");
  }
  
  /**
   * Mounts the problem equation matrix C for the informed smoothing domain.
   * @param sd a smoothing domain
   * @return the stiffness matrix
   * @throws Exception exception
   */
  public IMatrix getC(SmoothingDomain sd) throws Exception {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Mounts the problem equation's matrix R.
   * @param e The element for which the matrix will be mounted
   * @return a matrix with the R values
   */
  public IVector getE(Element e) {
    throw new UnsupportedOperationException("Operation not supported");
  }
  
  /**
   * Mounts the problem equation vector R.
   * 
   * @param sd the support domain for which the vector will be mounted
   * @param domainValue the domain value which this sd is associated to
   * @param ipCouter an index defining the integration point of the domain value that is being considered
   * @return the vector with the R values
   */
  public IVector getE(SupportDomain sd, DiscreteDomainValue domainValue, int ipCounter) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Mounts the problem equation's matrix F.
   * @param e The element for which the matrix will be mounted
   * @return a matrix with the F values
   * @throws Exception An Exception can be thrown
   */
  public IVector getF(Element e) throws Exception {
    throw new UnsupportedOperationException("Operation not supported");
  }
  
  /**
   * Mounts the problem equation's cohesive matrix F.
   * @param e The element for which the matrix will be mounted
   * @return a matrix with the F values
   * @throws Exception An Exception can be thrown
   */
  public IVector getCohesiveF(Element e) throws Exception {
    throw new UnsupportedOperationException("Operation not supported");
  }
  
  /**
   * Mounts the problem equation vector F.
   * 
   * @param sd the support domain for which the vector will be mounted
   * @param intCell the integration cell which the support domain refers to
   * @return the vector with the F values
   * @throws Exception exception
   */
  public IVector getF(SupportDomain sd, IntegrationCell intCell) throws Exception {
    throw new UnsupportedOperationException("Operation not supported");
  }
  
  /**
   * Mounts the problem equation vector F.
   * @param smoothingDomain the smoothing domain for which the vector will be mounted
   * @return the vector with the F values
   * @throws Exception exception
   */
  public IVector getF(SmoothingDomain smoothingDomain) throws Exception {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Mounts the problem equation's force vector R (force restraints' vector for penalty method).
   * @param e The element for which the vector will be mounted
   * @return a vector with the R values
   */
  public IVector getRpm(Element e) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Mounts the problem equation's force vector R (force restraints' vector for Nitsche's method).
   * @param e The element for which the vector will be mounted
   * @return a vector with the R values
   */
  public IVector getRNm(Element e) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Mounts the problem equation's incremental form of the complementary force vector R (force restraints' vector for
   * Nitsche's method).
   * @param e The element for which the vector will be mounted
   * @return a vector with the R values
   * @throws Exception exception
   */
  public IVector getIncrementalRNmComplementary(Element e) throws Exception {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Mounts the problem equation's incremental form of the complementary force vector R (force restraints' vector for
   * Nitsche's method).
   * @param e The element for which the vector will be mounted
   * @return a vector with the R values
   * @throws Exception exception
   */
  public IVector getTotalRNmComplementary(Element e) throws Exception {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Mounts the problem equation's complementary force vector R (force restraints' vector for Nitsche's method).
   * @param e The element for which the vector will be mounted
   * @return a vector with the R values
   * @throws Exception exception
   */
  public IVector getRNmComplementary(Element e) throws Exception {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Mounts the problem equation's vector R (restraints' vector for penalty method implemented in GFemParametric).
   * @param e The element for which the vector will be mounted
   * @return a vector with the R values
   */
  public IVector getRpmCauchy(Element e) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Mounts the problem equation's vector force Q (restraints' vector for Lagrange Multipliers method).
   * @param e The element for which the vector will be mounted
   * @return a vector with the Q values
   */
  public IVector getQlm(Element e) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Mounts the problem equation's matrix Cpm (restraints' matrix for Penalty Method).
   * @param e The element for which the matrix will be mounted
   * @return a matrix with the Cpm values
   * @throws Exception exception for this method
   */
  public IMatrix getCpm(Element e) throws Exception {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Mounts the problem equation's matrix Nt.(n.C.B) (restraints' matrix for Nitsche Method).
   * @param e The element for which the matrix will be mounted
   * @return a matrix with the CNm values
   * @throws Exception exception for this method
   */
  public IMatrix getCnm(Element e) throws Exception {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Mounts the problem equation's incremental matrix Cnm from Nitsche's method.
   * @param e The element for which the matrix will be mounted
   * @return a matrix with the Cnm values
   * @throws Exception An Exception can be thrown
   */
  public IMatrix getIncrementalCnm(Element e) throws Exception {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Mounts the problem equation's total matrix C from Nitsche's method.
   * @param e The element for which the matrix will be mounted
   * @return a matrix with the Cnm values
   * @throws Exception An Exception can be thrown
   */
  public IMatrix getTotalCnm(Element e) throws Exception {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Mounts the problem equation's matrix beta.Nt.N (restraints' matrix for Nitsche Method).
   * @param e The element for which the matrix will be mounted
   * @return a matrix with the NtN values
   * @throws Exception exception for this method
   */
  public IMatrix getCpn(Element e) throws Exception {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Mounts the problem equation's matrix C (restraints' matrix for Penalty Method - Cauchy implemented in
   * GFemParametric).
   * @param e The element for which the matrix will be mounted
   * @return a matrix with the C values
   * @throws Exception exception for this method
   */
  public IMatrix getCpmCauchy(Element e) throws Exception {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Mounts the problem equation's matrix Glm (restraints' matrix G for Lagrange Multipliers method).
   * @param e The element for which the matrix will be mounted
   * @return a matrix with the Glm values
   * @throws Exception exception for this method
   */
  public IMatrix getGlm(Element e) throws Exception {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Mounts the problem equation's incremental matrix A.
   * @param e The element for which the matrix will be mounted
   * @return a matrix with the A values
   */
  public IMatrix getIncrementalA(Element e) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Mounts the problem equation's incremental matrix B.
   * @param e The element for which the matrix will be mounted
   * @return a matrix with the B values
   */
  public IMatrix getIncrementalB(Element e) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Mounts the problem equation's incremental matrix C.
   * @param e The element for which the matrix will be mounted
   * @return a matrix with the C values
   * @throws Exception An Exception can be thrown
   */
  public IMatrix getIncrementalC(Element e) throws Exception {
    throw new UnsupportedOperationException("Operation not supported");
  }
  
  /**
   * Mounts the problem equation's cohesive incremental matrix C.
   * @param e The element for which the matrix will be mounted
   * @return a matrix with the C values
   * @throws Exception An Exception can be thrown
   */
  public IMatrix getCohesiveIncrementalC(Element e) throws Exception {
    throw new UnsupportedOperationException("Operation not supported");
  }
  
  /**
   * Mounts the problem equation matrix C.
   * 
   * @param sd the support domain for which the matrix will be mounted
   * @param intCell the integration cell containing the integration point associated to sd
   * @return the matrix with the C values
   * @throws Exception exception
   */
  public IMatrix getIncrementalC(SupportDomain sd, IntegrationCell intCell) throws Exception {
    throw new UnsupportedOperationException("Operation not supported");
  }
  
  /**
   * Mounts the problem equation matrix C.
   * 
   * @param sd the smoothing domain for which the matrix will be mounted
   * @return the matrix with the C values
   * @throws Exception exception
   */
  public IMatrix getIncrementalC(SmoothingDomain sd) throws Exception {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Mounts the problem equation's total matrix A.
   * @param e The element for which the matrix will be mounted
   * @return a matrix with the A values
   */
  public IMatrix getTotalA(Element e) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Mounts the problem equation's total matrix B.
   * @param e The element for which the matrix will be mounted
   * @return a matrix with the B values
   */
  public IMatrix getTotalB(Element e) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Mounts the problem equation's total matrix C.
   * @param e The element for which the matrix will be mounted
   * @return a matrix with the C values
   * @throws Exception An Exception can be thrown
   */
  public IMatrix getTotalC(Element e) throws Exception {
    throw new UnsupportedOperationException("Operation not supported");
  }
  
  /**
   * Mounts the problem equation matrix C.
   * 
   * @param sd the support domain for which the matrix will be mounted
   * @param intCell the integration cell containing the integration point associated to sd
   * @return the matrix with the C values
   * @throws Exception exception
   */
  public IMatrix getTotalC(SupportDomain sd, IntegrationCell intCell) throws Exception {
    throw new UnsupportedOperationException("Operation not supported");
  }
  
  /**
   * Mounts the problem equation matrix C.
   * 
   * @param sd the smoothing domain for which the matrix will be mounted
   * @return the matrix with the C values
   * @throws Exception exception
   */
  public IMatrix getTotalC(SmoothingDomain sd) throws Exception {
    throw new UnsupportedOperationException("Operation not supported");
  }
  
  /**
   * A method to obtain a descritive text for the state variable.
   * @return a String with the State Variable
   */
  public abstract String getStateVariableLabel();

  /**
   * A method to obtain a descritive text for the derived state variable.
   * @return a String with the Derived State Variable
   */
  public abstract String getDerivedStateVariableLabel();

  /**
   * A method to obtain a descritive text for the second derived state variable.
   * @return a String with the Second Derived State Variable
   */
  public abstract String getSecondDerivedStateVariableLabel();

  /**
   * A method to obtain a descritive text for the dual variable.
   * @return a String with the Dual Variable
   */
  public abstract String getDualVariableLabel();

  /**
   * A method to obtain a descritive text for the internal variable.
   * @return a String with the internal Variable
   */
  public abstract String getInternalVariableLabel();

  /**
   * A method to obtain a descritive text for the internal dual variable.
   * @return a String with the internal dual Variable
   */
  public abstract String getInternalDualVariableLabel();

  /**
   * A method to obtain a descritive text for the material point internal variable.
   * @return a String with the material point internal Variable
   */
  public abstract String getMpInternalVariableLabel();

  /**
   * A method to obtain a descritive text for the material point internal dual variable.
   * @return a String with the material point internal dual Variable
   */
  public abstract String getMpInternalDualVariableLabel();

  /**
   * A method to obtain a descritive text for the unknown dual variable.
   * @return a String with the unknown dual state variable
   */
  public abstract String getUnknownDualVariableLabel();

  /**
   * A method to obtain a descritive text for the coefficient A.
   * @return a String with the coefficient A
   */
  public abstract String getCoefficientALabel();

  /**
   * A method to obtain a descritive text for the coefficient B.
   * @return a String with the coefficient B
   */
  public abstract String getCoefficientBLabel();

  /**
   * A method to obtain a descritive text for the coefficient C.
   * @return a String with the coefficient C
   */
  public abstract String getCoefficientCLabel();

  /**
   * Checks if an given analysisModel is combinable with this problem driver.
   * @param a The analysis model to be checked.
   * @return Returns true if the analysis model is combinable with this problem driver.
   */
  public abstract boolean isCombinable(AnalysisModel a);

  /**
   * Generates a list of the problem drivers that combine with a given analysis model.
   * @param am The given analysis model
   * @return An array with the problem drivers that combine with the given problem drivers
   */
  public static ArrayList<Element> getCombinables(AnalysisModel am) {
    ArrayList<Element> elementList = new ArrayList<Element>();
    ArrayList<Element> all = Element.getInstanciables();
    for (int i = 0; i < all.size(); i++) {
      Element e = all.get(i);
      if (e.isCombinable(am)) {
        elementList.add(e);
      }
    }
    return elementList;
  }

  /**
   * Returns a list with all instanciable problem drivers.
   * @return A list with all instanciable problem drivers.
   */
  public static ArrayList<ProblemDriver> getInstanciables() {
    ArrayList<ProblemDriver> ipds = new ArrayList<ProblemDriver>();
    ipds.add(new FluidFlow());
    ipds.add(new Frame());
    ipds.add(new FrameGeometricallyNonLinear());
    ipds.add(new GeometricallyNonLinearTl());
    ipds.add(new GeometricallyNonLinearUl());
    ipds.add(new KirchhoffThinPlate());
    ipds.add(new NonLinearHeatTransfer());
    ipds.add(new Parametric());
    ipds.add(new PhysicallyNonLinear());
    ipds.add(new MfreePhysicallyNonLinear());
    ipds.add(new ReissnerMindlinThinPlate());
    ipds.add(new HeatTransferPd());
    ipds.add(new HpCloudPhysicallyNonLinear());
    return ipds;
  }

  /**
   * Creates a instance of ProblemDriver according with its label.
   * @param s The string label of the ProblemDriver to be created
   * @return A instance of ProblemDriver according with its label
   */
  public static ProblemDriver createInstance(String s) {
    if (s.equals("MfreeParametricSCNI")) {
      return new MfreeParametricScni();
    }
    if (s.equals("HpCloudParametricSCNI")) {
      return new HpCloudParametricScni();
    }
    if (s.equals("FluidFlow")) {
      return new FluidFlow();
    }
    if (s.equals("Frame")) {
      return new Frame();
    }
    if (s.equals("FrameGeometricallyNonLinear")) {
      return new FrameGeometricallyNonLinear();
    }
    if (s.equals("GeometricallyNonLinearPlaneFrameModel1")) {
      return new GeometricallyNonLinearPlaneFrameModel1();
    }
    if (s.equals("GeometricallyNonLinearPlaneFrameModel2")) {
      return new GeometricallyNonLinearPlaneFrameModel2();
    }
    if (s.equals("GeometricallyNonLinearPlaneFrameModel3")) {
      return new GeometricallyNonLinearPlaneFrameModel3();
    }
    if (s.equals("GeometricallyNonLinearTl")) {
      return new GeometricallyNonLinearTl();
    }
    if (s.equals("GeometricallyNonLinearUl")) {
      return new GeometricallyNonLinearUl();
    }
    if (s.equals("KirchhoffThinPlate")) {
      return new KirchhoffThinPlate();
    }
    if (s.equals("NonLinearHeatTransfer")) {
      return new NonLinearHeatTransfer();
    }
    if (s.equals("Parametric")) {
      return new Parametric();
    }
    if (s.equals("GFemParametric")) {
      return new GFemParametric();
    }
    if (s.equals(MicromorphicMediaParametric.class.getSimpleName())) {
      return new MicromorphicMediaParametric();
    }
    if (s.equals("PhysicallyNonLinear")) {
      return new PhysicallyNonLinear();
    }
    if (s.equals(GFemPhysicallyNonLinear.class.getSimpleName())) {
      return new GFemPhysicallyNonLinear();
    }
    if (s.equals(GFemPhysicallyNonLinearForCrackSurface.class.getSimpleName())) {
      return new GFemPhysicallyNonLinearForCrackSurface();
    }
    if (s.equals(MicromorphicMediaPhysicallyNonLinear.class.getSimpleName())) {
      return new MicromorphicMediaPhysicallyNonLinear();
    }
    if (s.equals(PhaseFieldPhysicallyNonLinear.class.getSimpleName())) {
    return new PhaseFieldPhysicallyNonLinear();
    }
    if (s.equals(PhaseFieldPhysicallyNonLinearPressureLoad.class.getSimpleName())) {
        return new PhaseFieldPhysicallyNonLinearPressureLoad();
    }
    if (s.equals("ReissnerMindlinThinPlate")) {
      return new ReissnerMindlinThinPlate();
    }
    if (s.equals("RMThinPlateSubstituteShearStrain")) {
      return new RmThinPlateSubstituteShearStrain();
    }
    if (s.equals(SmoothedPim.class.getSimpleName())) {
      return new SmoothedPim();
    }
    if (s.equals(PhysicallyNonlinearSmoothedPim.class.getSimpleName())) {
      return new PhysicallyNonlinearSmoothedPim();
    }
    if (s.equals(MeshfreeSolidMech.class.getSimpleName())) {
      return new MeshfreeSolidMech();
    }
    if (s.equals(PhysicallyNonlinearMeshfreeSolidMech.class.getSimpleName())) {
      return new PhysicallyNonlinearMeshfreeSolidMech();
    }    
    if (s.equals(PhaseFieldPhysicallyNonLinearMeshfree.class.getSimpleName())) {
      return new PhaseFieldPhysicallyNonLinearMeshfree();
    }
    if (s.equals(PhaseFieldPhysicallyNonLinearSmoothedPim.class.getSimpleName())) {
      return new PhaseFieldPhysicallyNonLinearSmoothedPim();
    }
    if (s.equals(PhaseFieldPhysicallyNonLinearSmoothedPimPressureLoad.class.getSimpleName())) {
      return new PhaseFieldPhysicallyNonLinearSmoothedPimPressureLoad();
    }
    if (s.equals(GeometricallyNonlinearTotalLagrangianSmoothedPim.class.getSimpleName())) {
        return new GeometricallyNonlinearTotalLagrangianSmoothedPim();
    }
    if (s.equals(GeometricallyNonlinearTotalLagragianSolidPlaneFem.class.getSimpleName())) {
        return new GeometricallyNonlinearTotalLagragianSolidPlaneFem();
    }
    if (s.equals("FlatShell")) {
      FlatShell probDriver = new FlatShell();
      probDriver.setBendingProblemDriver(new Parametric());
      probDriver.setMembraneProblemDriver(new Parametric());
      return probDriver;
    }
    if (s.equals("FlatShellRMCI")) {
      FlatShell probDriver = new FlatShell();
      probDriver.setBendingProblemDriver(new RmThinPlateSubstituteShearStrain());
      probDriver.setMembraneProblemDriver(new Parametric());
      return probDriver;
    }
    if (s.equals("FlatShellRMSI")) {
      FlatShell probDriver = new FlatShell();
      probDriver.setBendingProblemDriver(new ReissnerMindlinThinPlate());
      probDriver.setMembraneProblemDriver(new Parametric());
      return probDriver;
    }
    if (s.equals("MfreeParametric")) {
      return new MfreeParametric();
    }
    if (s.equals("HpCloudParametric")) {
      return new HpCloudParametric();
    }
    if (s.equals("HpCloudPhysicallyNonLinear")) {
      return new HpCloudPhysicallyNonLinear();
    }
    if (s.equals("MfreePhysicallyNonLinear")) {
      return new MfreePhysicallyNonLinear();
    }
    if (s.equals("CohesiveCrackProblemDriver")) {
      return new CohesiveCrackProblemDriver();
    }
    if (s.equals("HeatTransferPD")) {
      return new HeatTransferPd();
    }
    if (s.equals(BemProblemDriver.class.getSimpleName())) {
      BemProblemDriver pd = new BemProblemDriver();
      pd.setLabel(s);
      return pd;
    }
    String[] sTokens = s.split("\\p{Punct}");
    if (sTokens.length == 5 && sTokens[0].equals(BemProblemDriver.class.getSimpleName())) {
      BemProblemDriver pd = new BemProblemDriver();
      pd.setFundamentalSolution(FundamentalSolution.createInstance(sTokens[1]));
      pd.setFirstBie(sTokens[2], sTokens[3], sTokens[4]);
      pd.setSecondBie(BemProblemDriver.NONE, BemProblemDriver.NONE, BemProblemDriver.NONE);
      pd.setLabel(s);
      return pd;
    }
    if (sTokens.length == 9 && sTokens[0].equals(BemProblemDriver.class.getSimpleName())) {
      BemProblemDriver pd = new BemProblemDriver();
      pd.setFundamentalSolution(FundamentalSolution.createInstance(sTokens[1]));
      pd.setFirstBie(sTokens[2], sTokens[3], sTokens[4]);
      pd.setSecondBie(sTokens[5], sTokens[6], sTokens[7]);
      pd.setInitialFieldLabel(sTokens[8]);
      pd.setLabel(s);
      return pd;
    }
    if (s.equals("EmbeddedReinforcement")) {
      return new EmbeddedReinforcement();
    }

    return null;
  }

}