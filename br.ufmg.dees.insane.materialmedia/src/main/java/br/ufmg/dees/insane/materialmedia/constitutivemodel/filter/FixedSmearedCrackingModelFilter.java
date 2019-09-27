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

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.Axisymmetric;
import br.ufmg.dees.insane.analysismodel.PlaneStrain;
import br.ufmg.dees.insane.analysismodel.PlaneStress;
import br.ufmg.dees.insane.analysismodel.Solid;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.SmearedCrackingConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.FractureMechanicsBasedMaterials;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * This class represents a seared constitutive model.
 * 
 * @author Samuel Silva Penna
 * @since 12/06/2008
 */
public class FixedSmearedCrackingModelFilter extends ConstitutiveModelFilter implements Serializable {

  private static final long serialVersionUID = 1L;

  /** Constructs this Constitutive Model. */
  public FixedSmearedCrackingModelFilter() {

  }

  @Override
  public IMatrix getConstitutiveMatrix(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    if (am instanceof PlaneStress) {
      return getEPTSecantMatrix(am, mat, cv);
    }
    if (am instanceof PlaneStrain) {
      return getEPDSecantMatrix(am, mat, cv);
    }
    if (am instanceof Axisymmetric) {
      return null;
    }
    if (am instanceof Solid) {
      return null;
    }
    return null;
  }

  @Override
  public IMatrix getTangetOperatorMatrix(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    if (am instanceof PlaneStress) {
      return getEPTTangetOperator(am, mat, cv);
    }
    if (am instanceof PlaneStrain) {
      return getEPDTangetOperator(am, mat, cv);
    }
    if (am instanceof Axisymmetric) {
      return null;
    }
    if (am instanceof Solid) {
      return null;
    }
    return null;
  }

  /**
   * The constitutive matrix.
   * 
   * @param am Analysis model.
   * @param mat material.
   * @param cv constitutive variables.
   * @return the constitutive matrix.
   */
  public IMatrix getEPTSecantMatrix(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    IMatrix d = new IMatrix(3, 3);

    IMatrix matPs = (IMatrix) cv.get(SmearedCrackingConstitutiveModel.MAT_CS);

    double e1 = matPs.getElement(0, 0);
    double e2 = matPs.getElement(1, 1);
    double e0 = mat.getMaterialValues(FractureMechanicsBasedMaterials.E0);
    double v = mat.getMaterialValues(FractureMechanicsBasedMaterials.POISSON);
    double g12 = matPs.getElement(3, 3);

    double coef = 1.0 / (1.0 - ((e1 * e2 * v * v) / (e0 * e0)));

    d.setElement(0, 0, e1);
    d.setElement(0, 1, (v * e1 * e2) / e0);
    d.setElement(0, 2, 0.0);
    d.setElement(1, 0, (v * e1 * e2) / e0);
    d.setElement(1, 1, e2);
    d.setElement(1, 2, 0.0);
    d.setElement(2, 0, 0.0);
    d.setElement(2, 1, 0.0);
    d.setElement(2, 2, (1.0 - ((e1 * e2 * v * v) / (e0 * e0))) * g12);

    d.scale(coef);

    return d;
  }

  /**
   * The tangent operator matrix.
   * 
   * @param am Analysis model.
   * @param mat material.
   * @param cv constitutive variables.
   * @return the constitutive matrix.
   */
  public IMatrix getEPTTangetOperator(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    IVector strainsEigenvalues = (IVector) cv.get(SmearedCrackingConstitutiveModel.STRAIN_EIGENVALUES);

    // matrix containing the tangent material's properties
    IMatrix matPt = (IMatrix) cv.get(SmearedCrackingConstitutiveModel.MAT_CT);

    // matrix containing the secant material's properties
    IMatrix matPs = (IMatrix) cv.get(SmearedCrackingConstitutiveModel.MAT_CS);

    // Local secant matrix differentiation
    IMatrix derivedMatrix = new IMatrix(3, 3);
    if (am instanceof PlaneStrain) {
      derivedMatrix = new IMatrix(4, 4);
    }

    double e0 = mat.getMaterialValues(FractureMechanicsBasedMaterials.E0);
    double v = mat.getMaterialValues(FractureMechanicsBasedMaterials.POISSON);

    double e1 = matPs.getElement(0, 0);
    double e2 = matPs.getElement(1, 1);

    double e1l = 0.0;
    if (Math.abs(strainsEigenvalues.getElement(0)) > SmearedCrackingConstitutiveModel.ZERO) {
      e1l = (matPt.getElement(0, 0) - matPs.getElement(0, 0)) / strainsEigenvalues.getElement(0);
    }

    double e2l = 0.0;
    if (Math.abs(strainsEigenvalues.getElement(1)) > SmearedCrackingConstitutiveModel.ZERO) {
      e2l = (matPt.getElement(1, 1) - matPs.getElement(1, 1)) / strainsEigenvalues.getElement(1);
    }

    double coef = Math.pow((e0 * e0) - ((v * v) * e1 * e2), 2);

    double d11de1 = (Math.pow(e0, 4) * e1l) / coef;
    double d11de2 = (Math.pow(v, 2) * Math.pow(e0, 2) * Math.pow(e1, 2) * e2l) / coef;
    double d12de1 = (v * Math.pow(e0, 3) * e1l * e2) / coef;
    double d12de2 = (v * Math.pow(e0, 3) * e1 * e2l) / coef;
    double d22de1 = (Math.pow(v, 2) * Math.pow(e0, 2) * Math.pow(e2, 2) * e1l) / coef;
    double d22de2 = (Math.pow(e0, 4) * e2l) / coef;

    derivedMatrix.setElement(0, 0,
        d11de1 * strainsEigenvalues.getElement(0) + d12de1 * strainsEigenvalues.getElement(1));
    derivedMatrix.setElement(0, 1,
        d11de2 * strainsEigenvalues.getElement(0) + d12de2 * strainsEigenvalues.getElement(1));
    derivedMatrix.setElement(1, 0,
        d12de1 * strainsEigenvalues.getElement(0) + d22de1 * strainsEigenvalues.getElement(1));
    derivedMatrix.setElement(1, 1,
        d12de2 * strainsEigenvalues.getElement(0) + d22de2 * strainsEigenvalues.getElement(1));

    // making the matrix symmetric
    IMatrix temp = new IMatrix(derivedMatrix);
    temp.transpose();
    temp.add(derivedMatrix);
    temp.scale(0.5);

    return temp;
  }

  /**
   * The tangent operator matrix.
   * 
   * @param am Analysis model.
   * @param mat material.
   * @param cv constitutive variables.
   * @return the constitutive matrix.
   */
  public IMatrix getEPDSecantMatrix(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    IMatrix cpl = new IMatrix(3, 3);

    IMatrix matPs = (IMatrix) cv.get(SmearedCrackingConstitutiveModel.MAT_CS);

    double e1 = matPs.getElement(0, 0);
    double e2 = matPs.getElement(1, 1);
    double e0 = mat.getMaterialValues(FractureMechanicsBasedMaterials.E0);
    double v = mat.getMaterialValues(FractureMechanicsBasedMaterials.POISSON);
    double g12 = matPs.getElement(3, 3);

    double a = 1.0 - (e2 / e0) * (v * v);
    double b = v + (v * v);
    double d = 1.0 - (e1 / e0) * (v * v);

    double cst = 1.0 / (1.0 - (((e1 * e2) / (e0 * e0)) * ((b * b) / (a * d))));

    cpl.setElement(0, 0, e1 / d);
    cpl.setElement(0, 1, (b / (d * a)) * ((e1 * e2) / (e0)));
    cpl.setElement(0, 2, 0.0);

    cpl.setElement(1, 0, (b / (d * a)) * ((e1 * e2) / (e0)));
    cpl.setElement(1, 1, e2 / a);
    cpl.setElement(1, 2, 0.0);

    cpl.setElement(2, 0, 0.0);
    cpl.setElement(2, 1, 0.0);
    cpl.setElement(2, 2, (1.0 - (((e1 * e2) / (e0 * e0)) * ((b * b) / (a * d)))) * g12);
    cpl.scale(cst);

    return cpl;
  }

  /**
   * The tangent operator matrix.
   * 
   * @param am Analysis model.
   * @param mat material.
   * @param cv constitutive variables.
   * @return the constitutive matrix.
   */
  public IMatrix getEPDTangetOperator(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    return this.getEPTTangetOperator(am, mat, cv);
  }

  @Override
  public void getDegenerationAverageValues(Degeneration dgn, ArrayList<Degeneration> previousDegenerations) {
    // TODO Auto-generated method stub
    
  }

  @Override
  public void extrapolate(Degeneration dgn, ArrayList<Degeneration> previousDegenerations) {
    // TODO Auto-generated method stub
    
  }

}
