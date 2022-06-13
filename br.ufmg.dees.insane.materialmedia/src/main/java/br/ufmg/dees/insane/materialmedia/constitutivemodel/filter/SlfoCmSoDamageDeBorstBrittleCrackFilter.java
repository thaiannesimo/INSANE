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
import br.ufmg.dees.insane.materialmedia.constitutivemodel.BrittleCrackConstModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ScalarDamageConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.failurecriterion.FailureCriterion;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.failurecriterion.strength.PrincipalStress;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.failurecriterion.strength.VonMisesCriterion;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.BrittleMaterial;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

/**
 * This class represents a seared constitutive model.
 * 
 * @author
 * @since 11/2021
 */
public class SlfoCmSoDamageDeBorstBrittleCrackFilter extends SlfoCmSoDamageDeBorstFilter {

  public static final String IS_CRACK = "IS_CRACK";
  public static final String IS_EROSION = "IS_EROSION";
  public static final String DANO  = "DANO";
  
  private FailureCriterion criterion;

  /**
   * 
   */
  private static final long serialVersionUID = 1L;

  /** Constructs this Constitutive Model. */
  public SlfoCmSoDamageDeBorstBrittleCrackFilter() {

  }

  @Override
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    super.init(previous, cv, am, mat);

    cv.put(SlfoCmSoDamageDeBorstBrittleCrackFilter.IS_CRACK, false);
    cv.put(SlfoCmSoDamageDeBorstBrittleCrackFilter.IS_EROSION, false);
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
    super.updateConstitutivesVariables(e, am, mat, cv, previous);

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

      double d = (double) cv.get(SlfoCmSoDamageDeBorstBrittleCrackFilter.SDAMAGE);

      // double ft = mat.getMaterialValues().get(BrittleMaterial.F_T);
      double ft = 3.5;

      FailureCriterion criterion = this.getCriterion();
      criterion.setStress(stress);
      criterion.setStrain(e);
      criterion.setAnlModel(am);
      criterion.setMaterialResistance(ft);
      criterion.setMat(mat);

      double v = criterion.computeCriterion();
      double materialResistance = criterion.materialResistanceCalc();
      //
      double alfa = criterion.principalDirection();
      IVector principalD = new IVector(3);
      principalD.setElement(0, Math.sin((-1) * alfa));
      principalD.setElement(1, Math.cos((-1) * alfa));
      principalD.setElement(2, alfa);

      cv.put("PrincipalDirection", principalD);
      cv.put("PRINCIPAL_STRESS", v);
     // System.out.println(v);
      
//     if (v > materialResistance) {
//       cv.put(SlfoCmSoDamageDeBorstBrittleCrackFilter.IS_CRACK, true);
//
//     }

      cv.put(SlfoCmSoDamageDeBorstBrittleCrackFilter.DANO,d);
      
      if (d > 0.95) {
        cv.put(SlfoCmSoDamageDeBorstBrittleCrackFilter.IS_CRACK, true);
      }
      if (d > 0.96) {
        cv.put(SlfoCmSoDamageDeBorstBrittleCrackFilter.IS_EROSION, true);
        
      }
    }

  }

  public FailureCriterion getCriterion() {
    return criterion;
  }

  public void setCriterion(FailureCriterion criterion) {
    this.criterion = criterion;
  }

}