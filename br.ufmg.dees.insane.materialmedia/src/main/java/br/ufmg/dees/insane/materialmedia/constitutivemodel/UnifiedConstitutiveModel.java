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
import br.ufmg.dees.insane.continuouspointmodel.ContinuousPointModel;
import br.ufmg.dees.insane.continuouspointmodel.EulerPoint;
import br.ufmg.dees.insane.continuouspointmodel.EulerPoint2D;
import br.ufmg.dees.insane.continuouspointmodel.KirchhoffPlatePoint;
import br.ufmg.dees.insane.continuouspointmodel.MicroplanePoint;
import br.ufmg.dees.insane.continuouspointmodel.ReissnerMindlinPlatePoint;
import br.ufmg.dees.insane.continuouspointmodel.TimoPoint;
import br.ufmg.dees.insane.continuouspointmodel.TimoPoint2D;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.ElastoPlasticConstitutiveModelFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.MLFICMVolumetricDamageModelFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.MicromorphicElastoPlasticConstitutiveModelFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SLFEPCMDruckerPrager;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SLFEPCMDruckerPragerMixH;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SLFEPCMLemaitre;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SLFEPCMMaterialPointVonMises;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SLFEPCMMicropolarVonMises;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SLFEPCMMohrCoulomb;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SLFEPCMOttosen;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SLFEPCMRankine;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SLFEPCMTresca;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SLFEPCMVMisesMixHardening;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SLFEPCMVonMises;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SLFEPCM_UnidimensionalPlasticity;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SLFMMLeukartRamm;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SLFOCMSpaceFrameFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfocmPlaneFrameFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.UnifiedConstitutiveModelFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.nonlocal.MLFICM_NonLocal_VolumetricDamageModelFilter;
import br.ufmg.dees.insane.materialmedia.material.LeukartRammMaterial;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/**
 * This class represents a unified constitutive model.
 * 
 * @author Samuel Silva Penna, Anderson Renato Vobornik Wolenski
 * @since 12/05/2010
 * @version 14/12/2012, last modified December 2012
 */
public class UnifiedConstitutiveModel extends ConstitutiveModel implements Serializable {

  private static final long serialVersionUID = 1L;
  public static final double ZERO = 0.000000001;
  private UnifiedConstitutiveModelFilter filter;
  private String label;

  /** Constructs this Constitutive Model. */
  public UnifiedConstitutiveModel() {
  }

  @Override
  public String getLabel() {
    return label;
  }

  /**
   * @param label label.
   */
  public void setLabel(String label) {
    this.label = label;
  }

  @Override
  public IMatrix mountC(AnalysisModel am, Material mat, 
      HashMap<Object, Object> cv) throws Exception {
    Tensor elasticTensor = this.filter.getElasticTensor(am, mat, cv);
    return am.reduceToMatrix(elasticTensor);
  }

  @Override
  public IMatrix mountC(ContinuousPointModel cpm, Material mat, 
      HashMap<Object, Object> cv) throws Exception {
    IMatrix pointCoords = new IMatrix(3, 1);
    IPoint3d mpCoords = ((IPoint3d) cv.get(OnePointConstModel.COORDS));
    pointCoords.setElement(0, 0, mpCoords.getX());
    pointCoords.setElement(1, 0, mpCoords.getY());
    pointCoords.setElement(2, 0, mpCoords.getZ());
    IMatrix l = cpm.getInternalVariableOperator(null, null, null, pointCoords);
    Tensor elasticTensor = this.filter.getElasticTensor(cpm, mat, cv);
    IMatrix c = new IMatrix(l.getNumCol(), l.getNumCol());
    IMatrix aux = new IMatrix(l.getNumCol(), l.getNumRow());
    IMatrix matProps = mat.getPs();
    aux.mulTransposeLeft(l, cpm.reduceToMatrix(elasticTensor));
    c.mul(aux, l);
    cpm.modifyInternalVariableOperator(c, matProps);
    return c;
  }

  @Override
  public IMatrix mountCs(AnalysisModel am, Material mat, 
      HashMap<Object, Object> cv) throws Exception {
    Tensor secantOperator = this.getFilter().getSecantTensor(am, mat, cv);
    IMatrix c = am.reduceToMatrix(secantOperator);
    if (cv.containsKey(UnifiedConstitutiveModelFilter.TRANSFORMATION_MATRIX)) {
      IMatrix t = new IMatrix((IMatrix) cv
          .get(UnifiedConstitutiveModelFilter.TRANSFORMATION_MATRIX));
      IMatrix tt = new IMatrix(t);
      tt.transpose();
      tt.mul(c);
      tt.mul(t);
      c = tt;
    }
    return c;
  }

  @Override
  public IMatrix mountCs(ContinuousPointModel cpm, Material mat,
      HashMap<Object, Object> cv) throws Exception {Tensor secantTensor = this
        .filter.getSecantTensor(cpm, mat, cv);

    IMatrix pointCoords = new IMatrix(3, 1);
    IPoint3d mpCoords = ((IPoint3d) cv.get(OnePointConstModel.COORDS));
    pointCoords.setElement(0, 0, mpCoords.getX());
    pointCoords.setElement(1, 0, mpCoords.getY());
    pointCoords.setElement(2, 0, mpCoords.getZ());
    IMatrix l = cpm.getInternalVariableOperator(null, null, null, pointCoords);

    IMatrix cs = new IMatrix(l.getNumCol(), l.getNumCol());
    IMatrix aux = new IMatrix(l.getNumCol(), l.getNumRow());
    IMatrix matProps = mat.getPs(cpm.toTensor((IVector) cv.get(OnePointConstModel.STRAINS)));

    aux.mulTransposeLeft(l, cpm.reduceToMatrix(secantTensor));
    cs.mul(aux, l);
    cpm.modifyInternalVariableOperator(cs, matProps);
    return cs;
  }

  @Override
  public IMatrix mountCt(AnalysisModel am, Material mat, 
      HashMap<Object, Object> cv) throws Exception {
    throw new UnsupportedOperationException("Constitutive model not valid!");
  }

  @Override
  public IMatrix mountCt(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) throws Exception {
    throw new UnsupportedOperationException("Constitutive model not valid!");
  }

  @Override
  public Tensor mountCtTensor(ContinuousPointModel cpm, Material mat, 
      HashMap<Object, Object> cv) throws Exception {
    throw new UnsupportedOperationException("Constitutive model not valid!");
  }

  @Override
  public IVector mountDualInternalVariableVector(IVector e, AnalysisModel am, 
      Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) throws Exception {
    this.getFilter().updateConstitutivesVariables(e, am, mat, cv, previous);
    IVector stress = null;
    if (this.getFilter() instanceof SLFEPCMVonMises) {
      ((ElastoPlasticConstitutiveModelFilter) this
          .getFilter()).getReturnMappingAlgorithm().returnMappingAlgorithm(e,
          ((ElastoPlasticConstitutiveModelFilter) this.getFilter()), am, mat, cv, previous);
      Tensor s = (Tensor) cv.get(ElastoPlasticConstitutiveModelFilter.STRESS_TENSOR);
      stress = am.getActiveDualInternalVariablesVector(s.getTensor());
    } else if (this.getFilter() instanceof SLFEPCMMicropolarVonMises) {
      ((MicromorphicElastoPlasticConstitutiveModelFilter) this
          .getFilter()).returnMappingAlgorithm(e, am, mat, cv,
          previous);
      Tensor s = (Tensor) cv.get(ElastoPlasticConstitutiveModelFilter.STRESS_TENSOR);
      stress = am.getActiveDualInternalVariablesVector(s.getTensor());
    } else if (this.getFilter() instanceof SLFEPCMLemaitre) {
      ((SLFEPCMLemaitre) this.getFilter()).returnMapping(e, am, mat, cv, previous);
      Tensor s = (Tensor) cv.get(ElastoPlasticConstitutiveModelFilter.STRESS_TENSOR);
      stress = am.getActiveDualInternalVariablesVector(s.getTensor());
    } else if (this.getFilter() instanceof MLFICMVolumetricDamageModelFilter
        || this.getFilter() instanceof MLFICM_NonLocal_VolumetricDamageModelFilter) {
      Tensor s = (Tensor) cv.get(MLFICMVolumetricDamageModelFilter.STRESS_TENSOR);
      stress = am.getActiveDualInternalVariablesVector(s.getTensor());
    } else if (this.getFilter() instanceof SLFEPCMTresca) {
      ((ElastoPlasticConstitutiveModelFilter) this.getFilter())
          .getReturnMappingAlgorithm().returnMappingAlgorithm(e,
          ((ElastoPlasticConstitutiveModelFilter) this.getFilter()), am, mat, cv, previous);
      Tensor s = (Tensor) cv.get(ElastoPlasticConstitutiveModelFilter.STRESS_TENSOR);
      stress = am.getActiveDualInternalVariablesVector(s.getTensor());
    } else if (this.getFilter() instanceof SLFEPCMVMisesMixHardening) {
      ((ElastoPlasticConstitutiveModelFilter) this.getFilter())
          .getReturnMappingAlgorithm().returnMappingAlgorithm(e,
          ((ElastoPlasticConstitutiveModelFilter) this.getFilter()), am, mat, cv, previous);
      Tensor s = (Tensor) cv.get(ElastoPlasticConstitutiveModelFilter.STRESS_TENSOR);
      stress = am.getActiveDualInternalVariablesVector(s.getTensor());
    } else if (this.getFilter() instanceof SLFEPCMDruckerPrager) {
      ((ElastoPlasticConstitutiveModelFilter) this.getFilter())
          .getReturnMappingAlgorithm().returnMappingAlgorithm(e,
          ((ElastoPlasticConstitutiveModelFilter) this.getFilter()), am, mat, cv, previous);
      Tensor s = (Tensor) cv.get(ElastoPlasticConstitutiveModelFilter.STRESS_TENSOR);
      stress = am.getActiveDualInternalVariablesVector(s.getTensor());
    } else if (this.getFilter() instanceof SLFEPCMDruckerPragerMixH) {
      ((ElastoPlasticConstitutiveModelFilter) this.getFilter())
          .getReturnMappingAlgorithm().returnMappingAlgorithm(e,
          ((ElastoPlasticConstitutiveModelFilter) this.getFilter()), am, mat, cv, previous);
      Tensor s = (Tensor) cv.get(ElastoPlasticConstitutiveModelFilter.STRESS_TENSOR);
      stress = am.getActiveDualInternalVariablesVector(s.getTensor());
    } else if (this.getFilter() instanceof SLFEPCMMohrCoulomb) {
      ((ElastoPlasticConstitutiveModelFilter) this.getFilter())
          .getReturnMappingAlgorithm().returnMappingAlgorithm(e,
          ((ElastoPlasticConstitutiveModelFilter) this.getFilter()), am, mat, cv, previous);
      Tensor s = (Tensor) cv.get(ElastoPlasticConstitutiveModelFilter.STRESS_TENSOR);
      stress = am.getActiveDualInternalVariablesVector(s.getTensor());
    } else if (this.getFilter() instanceof SLFEPCMRankine) {
      ((ElastoPlasticConstitutiveModelFilter) this.getFilter())
          .getReturnMappingAlgorithm().returnMappingAlgorithm(e,
          ((ElastoPlasticConstitutiveModelFilter) this.getFilter()), am, mat, cv, previous);
      Tensor s = (Tensor) cv.get(ElastoPlasticConstitutiveModelFilter.STRESS_TENSOR);
      stress = am.getActiveDualInternalVariablesVector(s.getTensor());
    } else if (this.getFilter() instanceof SLFEPCMOttosen) {
      ((ElastoPlasticConstitutiveModelFilter) this.getFilter())
          .getReturnMappingAlgorithm().returnMappingAlgorithm(e,
          ((ElastoPlasticConstitutiveModelFilter) this.getFilter()), am, mat, cv, previous);
      Tensor s = (Tensor) cv.get(ElastoPlasticConstitutiveModelFilter.STRESS_TENSOR);
      stress = am.getActiveDualInternalVariablesVector(s.getTensor());
    } else {
      IMatrix secantTensor = this.mountCs(am, mat, cv);
      stress = secantTensor.mul(e);
    }
    return stress;
  }

  @Override
  public IVector mountDualInternalVariableVector(IVector e, ContinuousPointModel cpm, Material mat,
      HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    IVector stress = null;
    if (this.getFilter() instanceof SLFMMLeukartRamm) {
      stress = (IVector) cv.get(SLFMMLeukartRamm.STRESS);
    } else if (this.getFilter() instanceof SLFEPCMMaterialPointVonMises) {
      // ((SLFEPCMMaterialPointVonMises)
      // this.getFilter()).closestPointProjection(e, cpm, mat, cv, previous);
      Tensor s = (Tensor) cv.get(ElastoPlasticConstitutiveModelFilter.STRESS_TENSOR);
      stress = cpm.getActiveDualInternalVariablesVector(s.getTensor());
    } else if (this.getFilter() instanceof SLFEPCM_UnidimensionalPlasticity) {
      // ((SLFEPCMMaterialPointVonMises)
      // this.getFilter()).closestPointProjection(e, cpm, mat, cv, previous);
      this.getFilter().updateConstitutivesVariables(e, cpm, mat, cv, previous);
      Tensor s = (Tensor) cv.get(SLFEPCM_UnidimensionalPlasticity.STRESS);
      stress = cpm.getActiveDualInternalVariablesVector(s.getTensor());
      cv.put(SLFEPCM_UnidimensionalPlasticity.STRESS, stress);
    } else {
      
      
      //Modified in 07/05 (Slfocmplaneframefilter added). 
      
      if (this.getFilter() instanceof SLFOCMSpaceFrameFilter) {
        
        this.getFilter().updateConstitutivesVariables(e, cpm, mat, cv, previous);
        IMatrix secantTensor = cpm.reduceToMatrix(this.getFilter().getSecantTensor(cpm, mat, cv));
        stress = secantTensor.mul(e);
        cv.put(SLFOCMSpaceFrameFilter.STRESS, stress);
      }
      
      if (this.getFilter() instanceof SlfocmPlaneFrameFilter) {
        
        this.getFilter().updateConstitutivesVariables(e, cpm, mat, cv, previous);
        IMatrix secantTensor = cpm.reduceToMatrix(this.getFilter().getSecantTensor(cpm, mat, cv));
        stress = secantTensor.mul(e);
        cv.put(SlfocmPlaneFrameFilter.STRESS, stress);
      }
      
      //      this.getFilter().updateConstitutivesVariables(e, cpm, mat, cv, previous);
      //      IMatrix secantTensor = cpm.reduceToMatrix(this.getFilter()
      //      .getSecantTensor(cpm, mat, cv));
      //      stress = secantTensor.mul(e);
      //      cv.put(SLFOCMSpaceFrameFilter.STRESS, stress);
    }
    return stress;
  }

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    this.getFilter().update(previous, cv);
  }

  @Override
  public void init(HashMap<Object, Object> previous, 
      HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    this.getFilter().init(previous, cv, am, mat);
  }

  @Override
  public void init(HashMap<Object, Object> previous, 
      HashMap<Object, Object> cv, ContinuousPointModel cpm,
      Material mat) {
    this.getFilter().init(previous, cv, cpm, mat);
  }

  @Override
  public int getNumberOfPreviousVariables() {
    return this.getFilter().getNumberOfPreviousVariables();
  }

  @Override
  public int getNumberOfVariables() {
    return this.getFilter().getNumberOfVariables();
  }

  @Override
  public boolean isCombinable(AnalysisModel am) {
    throw new UnsupportedOperationException("This is not a valid parameter!");
  }

  /**
   * @return the filter
   */
  public UnifiedConstitutiveModelFilter getFilter() {
    return filter;
  }

  /**
   * @param filter the filter to set
   */
  public void setFilter(UnifiedConstitutiveModelFilter filter) {
    this.filter = filter;
  }

  /**
   * Returns the constitutive variables labels.
   * 
   * @return Returns the constitutive variables labels.
   */
  public String[] getConstitutiveVariablesLabels() {
    return this.filter.getConstitutiveVariablesLabels();
  }

  @Override
  public void check(AnalysisModel am) throws AnalysisModelNotValid {
    throw new UnsupportedOperationException("This is not a valid parameter!");
  }

  /**
   * Checks the ContinuousPointModel and Material of the constitutiveModel
   * owner, and throws the exception, if necessary.
   * 
   * @param cpm The ContinuousPointModel to check.
   * @param mat The Material to check.
   * @throws Exception - An exception to the not valid materials
   */
  public void check(ContinuousPointModel cpm, Material mat) throws Exception {
    try {
      this.check(cpm);
      this.check(mat);
    } catch (ContinuousPointModelNotValid e) {
      e.printStackTrace();
      throw new Exception("Error ContinuousPointModelNotValid: " + e.getLocalizedMessage());
    } catch (MaterialNotValid e) {
      e.printStackTrace();
      throw new Exception("Error MaterialNotValid: " + e.getLocalizedMessage());
    }
  }

  @Override
  public void check(ContinuousPointModel cpm) throws ContinuousPointModelNotValid {
    if (!(cpm instanceof EulerPoint || cpm instanceof KirchhoffPlatePoint 
        || cpm instanceof MicroplanePoint || cpm instanceof EulerPoint2D
        || cpm instanceof ReissnerMindlinPlatePoint
        // Including the others ContinuousPointModel.
        || cpm instanceof TimoPoint || cpm instanceof TimoPoint2D)) {
      throw new ContinuousPointModelNotValid(this.getLabel() + " and " + cpm.getLabel());
    }
  }

  @Override
  public void check(Material mat) throws MaterialNotValid {
    if (!(mat instanceof Material
        // Including the others Materials.
        || mat instanceof LeukartRammMaterial)) {
      throw new MaterialNotValid(this.getLabel() + " and " + mat.getClass());
    }
  }
}