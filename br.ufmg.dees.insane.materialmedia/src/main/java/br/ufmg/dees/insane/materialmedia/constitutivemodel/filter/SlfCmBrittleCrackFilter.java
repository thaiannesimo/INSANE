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

package br.ufmg.dees.insane.materialmedia.constitutivemodel.filter;

import java.util.HashMap;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.failurecriterion.FailureCriterion;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.failurecriterion.strength.PrincipalStress;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.nonlocal.NonLocalApproach;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.io.IConsole;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

/**
 * This class represents a Brittle Crack Filter applied to any SLF constitutive
 * model
 * 
 * @author
 * @since 27/06/2022 /
 */
public class SlfCmBrittleCrackFilter extends UnifiedConstitutiveModelFilter implements NonLocalApproach {

  public UnifiedConstitutiveModelFilter damageFilter;

  public static final String IS_CRACK = "IS_CRACK";
  public static final String SECOND_DUPLICATION = "SECOND_DUPLICATION";
  public static final String DAMAGE_CRACK = "DAMAGE_CRACK";
  public static final String IS_DAMAGE_GROWTH = "IS_DAMAGE_GROWTH";
  public static final String IS_EROSION = "IS_EROSION";
  public static final String SDAMAGE = "SDAMAGE";
  public static final String FIRST_INVARIANT = "FIRST_INVARIANT";

  public static double MAX_DAMAGE = 0.95;
  public static boolean IS_MAX_DAMAGE = true;

  public static double MAX_DAMAGE_EROSION = 0.99;
  public static boolean IS_MAX_DAMAGE_EROSION = true;

  public static boolean IS_MAX_STRESS = false;
  public static double MAX_STRESS = 3.5;

  public static double MAX_STRAIN = 1E-03;
  public static boolean IS_MAX_STRAIN = false;

  public static double MAX_STRAIN_EROSION = 1E-03;
  public static boolean IS_MAX_STRAIN_EROSION = false;

  private FailureCriterion criterion;

  /**
   * 
   */
  private static final long serialVersionUID = 1L;

  /** Constructs this Constitutive Model. */
  public SlfCmBrittleCrackFilter() {

  }

  /**
   * getSecantTensor.
   * 
   * @param am The analysis model.
   * @param mat The material model.
   * @param cv The constitutives variables.
   * @return The secant tensor for Analysis Model.
   */
  public Tensor getSecantTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    return damageFilter.getSecantTensor(am, mat, cv);
  }

  public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    return damageFilter.getInelasticPotential(am, mat, cv);
  }

  public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    return damageFilter.getLoadingFunctionPotential(am, mat, cv);
  }

  public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    return damageFilter.getHardeningSofteningPotential(am, mat, cv);
  }

  public IMatrix mountCs(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    Tensor secantOperator = this.getSecantTensor(am, mat, cv);
    IMatrix c = am.reduceToMatrix(secantOperator);
    if (cv.containsKey(UnifiedConstitutiveModelFilter.TRANSFORMATION_MATRIX)) {
      IMatrix t = new IMatrix((IMatrix) cv.get(UnifiedConstitutiveModelFilter.TRANSFORMATION_MATRIX));
      IMatrix tt = new IMatrix(t);
      tt.transpose();
      tt.mul(c);
      tt.mul(t);
      c = tt;
    }
    if (cv.containsKey("ELEMENT_TRANSFORMATION_MATRIX")) {
      IMatrix t = new IMatrix((IMatrix) cv.get("ELEMENT_TRANSFORMATION_MATRIX"));
      IMatrix tt = new IMatrix(t);
      tt.transpose();
      tt.mul(c);
      tt.mul(t);
      c = tt;
    }
    return c;
  }

  @Override
  public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    damageFilter.updateConstitutivesVariables(e, am, mat, cv, previous);

    criterion = new PrincipalStress();
    this.setCriterion(criterion);

    if (cv.containsKey(Degeneration.NODAL_DEGENERATION)) {

      IVector stress = null;
      if (cv.containsKey(UnifiedConstitutiveModelFilter.STRESS_TENSOR)) {
        Tensor s = (Tensor) cv.get(UnifiedConstitutiveModelFilter.STRESS_TENSOR);
        stress = am.getActiveDualInternalVariablesVector(s.getTensor());
      } else {
        IMatrix secantTensor = this.mountCs(am, mat, cv);
        stress = secantTensor.mul(e);
      }
      // double ft = mat.getMaterialValues().get(BrittleMaterial.F_T);
      double ft = MAX_STRESS;
      //
      // FailureCriterion criterion = this.getCriterion();
      criterion.setStress(stress);
      criterion.setStrain(e);
      criterion.setAnlModel(am);
      criterion.setMaterialResistance(ft);
      criterion.setMat(mat);

      double v = criterion.computeCriterion();
      double materialResistance = criterion.materialResistanceCalc();

      double alfa = criterion.principalDirection();
      IVector principalD = new IVector(3);
      principalD.setElement(0, Math.sin(alfa));
      principalD.setElement(1, Math.cos(alfa));
      principalD.setElement(2, alfa);

      cv.put("PrincipalDirection", principalD);
      cv.put("PRINCIPAL_STRESS", v);

      // ------------------------------------------------------------------
      // CRITÉRIOS DE NUCLEAÇÃO DA TRINCA
      // ------------------------------------------------------------------
      boolean isCracked = (boolean) cv.get(SlfCmBrittleCrackFilter.IS_CRACK);

      
//      Tensor principalStrain = new Tensor(2);
//
//      IMatrix ps = am.getActiveInternalVariablesTensor(e);
//      ps.trim(2, 2);
//      IEigenvalueDecomposition psvd = new IEigenvalueDecomposition(ps);
//      IMatrix psvalues = psvd.getD();
//
//      principalStrain = new Tensor(2);
//      principalStrain.setTensor(psvalues);
//      cv.put(MlfoCmFixedScPlaneStressFilter.STRAIN_EIGENVALUES, principalStrain);
//
//      IMatrix eigenvectors = new IMatrix(3, 3);
//      eigenvectors = new IMatrix(psvd.getV());
//      eigenvectors.transpose();
//      IMatrix transMatrix = am.getStrainTransformationMatrix(eigenvectors);
//      cv.put(MlfoCmFixedScPlaneStressFilter.TRANSFORMATION_MATRIX, transMatrix);
      
      
      if (!isCracked) {
        // ------------------------------------------------------------------
        // verificação de nucleação de trinca por tensão principal
        if (IS_MAX_STRESS) {
          if (v > materialResistance) {
            cv.put(SlfCmBrittleCrackFilter.IS_CRACK, true);
          }
        }

        // ------------------------------------------------------------------
        // verificação de nucleação por critério de dano máximo
        if (IS_MAX_DAMAGE) {

          double d = (double) cv.get(SlfConstitutiveModelFilter.SDAMAGE);

          // double damHist =
          // (Double)cv.get(SlfCmBrittleCrackFilter.DAMAGE_CRACK);
          // if(isCracked && d>damHist) {
          // cv.put(SlfCmBrittleCrackFilter.IS_DAMAGE_GROWTH, true);
          // IConsole.println("Passou");
          // }

          if (d > MAX_DAMAGE) {

            cv.put(SlfCmBrittleCrackFilter.IS_CRACK, true);
            cv.put(SlfCmBrittleCrackFilter.DAMAGE_CRACK, d);

          }
        }

        // ------------------------------------------------------------------
        if (IS_MAX_STRAIN || IS_MAX_STRAIN_EROSION) {
          Tensor strainEigenvalues = new Tensor(2);
          IMatrix aux = am.getActiveInternalVariablesTensor(e);
          aux.trim(2, 2);
          IEigenvalueDecomposition ievd = new IEigenvalueDecomposition(aux);
          IMatrix values = ievd.getD();

          strainEigenvalues = new Tensor(2);
          strainEigenvalues.setTensor(values);

          IMatrix acv = am.getInternalVariablesTensor(e, mat.getPs());
          double first_invariant = acv.getElement(0, 0) + acv.getElement(1, 1) + acv.getElement(2, 2);
          
          cv.put(SlfCmBrittleCrackFilter.FIRST_INVARIANT, first_invariant);

          if (IS_MAX_STRAIN) {
            if ((first_invariant) > MAX_STRAIN) {

              cv.put(SlfCmBrittleCrackFilter.IS_CRACK, true);

            }
          }
        }

        // verificacao para uma segunda duplicação nodal
      } else if (isCracked){
        
        
//        double d = (double) cv.get(SlfConstitutiveModelFilter.SDAMAGE);
//        if (d > 0.99) {
//          cv.put(SlfCmBrittleCrackFilter.SECOND_DUPLICATION, true);
//        }
       
        IMatrix acv = am.getInternalVariablesTensor(e, mat.getPs());
        double first_invariant = acv.getElement(0, 0) + acv.getElement(1, 1) + acv.getElement(2, 2);
        if(first_invariant>0.04) {
       //   cv.put(SlfCmBrittleCrackFilter.SECOND_DUPLICATION, true);
        }
        
      }
        
        
      
      
      // ------------------------------------------------------------------
      // CRITÉRIOS DE EROSÃO
      // ------------------------------------------------------------------

      // verificação de nucleação por critério de dano máximo
      if (IS_MAX_DAMAGE_EROSION) {
        double d = (double) cv.get(SlfConstitutiveModelFilter.SDAMAGE);
        if (d > MAX_DAMAGE_EROSION) {
          cv.put(SlfCmBrittleCrackFilter.IS_EROSION, true);
        }
      }

    }

  }

  @Override
  public int getNumberOfPreviousVariables() {
    return this.damageFilter.getNumberOfPreviousVariables();
  }

  @Override
  public int getNumberOfVariables() {
    return this.damageFilter.getNumberOfVariables();
  }

  public FailureCriterion getCriterion() {
    return criterion;
  }

  public void setCriterion(FailureCriterion criterion) {
    this.criterion = criterion;
  }

  public UnifiedConstitutiveModelFilter getDamageFilter() {
    return damageFilter;
  }

  public void setDamageFilter(UnifiedConstitutiveModelFilter filter) {
    this.damageFilter = filter;
  }

  public UnifiedConstitutiveModelFilter getFilter() {
    return damageFilter;
  }

  public void setFilter(UnifiedConstitutiveModelFilter filter) {
    this.damageFilter = filter;
  }

  @Override
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    damageFilter.init(previous, cv, am, mat);
    cv.put(SlfCmBrittleCrackFilter.IS_CRACK, false);
    cv.put(SlfCmBrittleCrackFilter.IS_EROSION, false);
    cv.put(SlfCmBrittleCrackFilter.DAMAGE_CRACK, 0.0);
    cv.put(SlfCmBrittleCrackFilter.IS_DAMAGE_GROWTH, false);
    cv.put(SlfCmBrittleCrackFilter.SECOND_DUPLICATION, false);
  }

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    damageFilter.update(previous, cv);
    previous.put(SlfCmBrittleCrackFilter.IS_CRACK, cv.get(SlfCmBrittleCrackFilter.IS_CRACK));
    previous.put(SlfCmBrittleCrackFilter.IS_EROSION, cv.get(SlfCmBrittleCrackFilter.IS_EROSION));
    previous.put(SlfCmBrittleCrackFilter.DAMAGE_CRACK, cv.get(SlfCmBrittleCrackFilter.DAMAGE_CRACK));
    previous.put(SlfCmBrittleCrackFilter.IS_DAMAGE_GROWTH, cv.get(SlfCmBrittleCrackFilter.IS_DAMAGE_GROWTH));
  }

  @Override
  public void updateNonLocalVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    ((NonLocalApproach) damageFilter).updateNonLocalVariables(e, am, mat, cv, previous);
  }

  @Override
  public void updateLocalVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    ((NonLocalApproach) damageFilter).updateLocalVariables(e, am, mat, cv, previous);
  }

  /**
   * Returns the constitutive variables labels.
   * 
   * @return Returns the constitutive variables labels.
   */
  public String[] getConstitutiveVariablesLabels() {
    return damageFilter.getConstitutiveVariablesLabels();
  }

  public String[] getDamageVariablesLabels() {
    return damageFilter.getDamageVariablesLabels();
  }
  
}