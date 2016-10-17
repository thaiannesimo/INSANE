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

package br.ufmg.dees.insane.materialmedia.constitutivemodel;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.material.FractureMechanicsBasedMaterials;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.io.Serializable;
import java.util.HashMap;

/**
 * This class represents a seared constitutive model.
 * 
 * @author Samuel Silva Penna
 * @since 12/06/2008
 */
public class SCRotationalDirectionConstitutiveModel extends SmearedCrackingConstitutiveModel implements Serializable {

  private static final long serialVersionUID = 1L;

  /** Constructs this Constitutive Model. */
  public SCRotationalDirectionConstitutiveModel() {

  }

  /** {@inheritDoc} */
  @Override
  public int getNumberOfPreviousVariables() {
    return 4;
  }

  /** {@inheritDoc} */
  @Override
  public int getNumberOfVariables() {
    return 4;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix mountCs(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    this.check(am, mat);

    // Local secant matrix
    IMatrix dSL = this.getFilter().getConstitutiveMatrix(am, mat, cv);

    // the strains transformation matrix
    IMatrix te = (IMatrix) cv.get(SmearedCrackingConstitutiveModel.TRANSFORMATION_MATRIX);

    IMatrix tet = new IMatrix(te);
    tet.transpose();

    // Operation local to global
    tet.mul(dSL);
    tet.mul(te);

    IMatrix temp = new IMatrix(tet);
    temp.transpose();
    temp.add(tet);
    temp.scale(0.5);

    return temp;
  }

  /** {@inheritDoc} */
  @Override
  public IVector mountDualInternalVariableVector(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) throws Exception {
    this.check(am, mat);

    cv.put(SmearedCrackingConstitutiveModel.STRAINS, e);

    IMatrix aux = am.getActiveInternalVariablesTensor(e);
    aux.trim(2, 2);
    IEigenvalueDecomposition ievd = new IEigenvalueDecomposition(aux);
    IMatrix valuesk = ievd.getD();
    IVector eigenvalues = new IVector(valuesk.getNumCol());
    for (int i = 0; i < 2; i++) {
      eigenvalues.setElement(i, valuesk.getElement(i, i));
    }
    IMatrix ev = new IMatrix(ievd.getV());
    ev.transpose();
    IMatrix transMatrix = am.getStrainTransformationMatrix(ev);

    cv.put(SmearedCrackingConstitutiveModel.STRAIN_EIGENVALUES, eigenvalues);
    cv.put(SmearedCrackingConstitutiveModel.TRANSFORMATION_MATRIX, transMatrix);

    this.unLoadLaw(eigenvalues, am, mat, cv, previous);

    IMatrix dCS = mountCs(am, mat, cv);
    IVector res = dCS.mul(e);

    IVector stresEingevalues = am.getPrincipalValues(res);
    cv.put(SmearedCrackingConstitutiveModel.STRESS_EIGENVALUES, stresEingevalues);

    return res;
  }

  /** {@inheritDoc} */
  @Override
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    int nIV = am.getNumberOfInternalVariables();
    IMatrix e = new IMatrix(3, 3);

    previous.put(SmearedCrackingConstitutiveModel.MAT_CS, mat.getPs(e));
    previous.put(SmearedCrackingConstitutiveModel.MAT_CT, mat.getPt(e));

    double et = ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_T);
    double ec = ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_C);

    previous.put(SmearedCrackingConstitutiveModel.STRESS_EIGENVALUES, new IVector(nIV));
    previous.put(SmearedCrackingConstitutiveModel.STRAINS, new IVector(nIV));
    previous.put(SmearedCrackingConstitutiveModel.STRAIN_EIGENVALUES, new IVector(nIV));
    previous.put(SmearedCrackingConstitutiveModel.TRANSFORMATION_MATRIX, new IMatrix(nIV, nIV));
    previous.put(SmearedCrackingConstitutiveModel.KAPPA_1, et);
    previous.put(SmearedCrackingConstitutiveModel.KAPPA_2, ec);
    previous.put(SmearedCrackingConstitutiveModel.LOADING_FUNCTION_1, 0.0);
    previous.put(SmearedCrackingConstitutiveModel.LOADING_FUNCTION_2, 0.0);

    cv.put(SmearedCrackingConstitutiveModel.TRANSFORMATION_MATRIX, new IMatrix(nIV, nIV));
    cv.put(SmearedCrackingConstitutiveModel.STRAINS, new IVector(nIV));
    cv.put(SmearedCrackingConstitutiveModel.STRAIN_EIGENVALUES, new IVector(nIV));
    cv.put(SmearedCrackingConstitutiveModel.STRESS_EIGENVALUES, new IVector(nIV));
    cv.put(SmearedCrackingConstitutiveModel.MAT_CS, mat.getPs(e));
    cv.put(SmearedCrackingConstitutiveModel.MAT_CT, mat.getPt(e));
    cv.put(SmearedCrackingConstitutiveModel.KAPPA_1, et);
    cv.put(SmearedCrackingConstitutiveModel.KAPPA_2, ec);
    cv.put(SmearedCrackingConstitutiveModel.LOADING_FUNCTION_1, 0.0);
    cv.put(SmearedCrackingConstitutiveModel.LOADING_FUNCTION_2, 0.0);
  }

  /** {@inheritDoc} */
  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(SmearedCrackingConstitutiveModel.STRAINS, cv.get(SmearedCrackingConstitutiveModel.STRAINS));
    previous.put(SmearedCrackingConstitutiveModel.STRAIN_EIGENVALUES,
        cv.get(SmearedCrackingConstitutiveModel.STRAIN_EIGENVALUES));
    previous.put(SmearedCrackingConstitutiveModel.STRESS_EIGENVALUES,
        cv.get(SmearedCrackingConstitutiveModel.STRESS_EIGENVALUES));
    previous.put(SmearedCrackingConstitutiveModel.MAT_CS, cv.get(SmearedCrackingConstitutiveModel.MAT_CS));
    previous.put(SmearedCrackingConstitutiveModel.MAT_CT, cv.get(SmearedCrackingConstitutiveModel.MAT_CT));
    previous.put(SmearedCrackingConstitutiveModel.KAPPA_1, cv.get(SmearedCrackingConstitutiveModel.KAPPA_1));
    previous.put(SmearedCrackingConstitutiveModel.KAPPA_2, cv.get(SmearedCrackingConstitutiveModel.KAPPA_2));
    previous.put(SmearedCrackingConstitutiveModel.LOADING_FUNCTION_1,
        cv.get(SmearedCrackingConstitutiveModel.LOADING_FUNCTION_1));
    previous.put(SmearedCrackingConstitutiveModel.LOADING_FUNCTION_2,
        cv.get(SmearedCrackingConstitutiveModel.LOADING_FUNCTION_2));
  }

}
