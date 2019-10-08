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
import br.ufmg.dees.insane.analysismodel.Line2D;
import br.ufmg.dees.insane.analysismodel.Line3D;
import br.ufmg.dees.insane.continuouspointmodel.ContinuousPointModel;
import br.ufmg.dees.insane.continuouspointmodel.EulerPoint;
import br.ufmg.dees.insane.continuouspointmodel.KirchhoffPlatePoint;
import br.ufmg.dees.insane.continuouspointmodel.MicroplanePoint;
import br.ufmg.dees.insane.continuouspointmodel.ReissnerMindlinPlatePoint;
import br.ufmg.dees.insane.continuouspointmodel.TimoPoint;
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
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.UnifiedConstitutiveModelFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.nonlocal.MLFICM_NonLocal_VolumetricDamageModelFilter;
import br.ufmg.dees.insane.materialmedia.material.CombinedMaterial;
import br.ufmg.dees.insane.materialmedia.material.LeukartRammMaterial;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;


/**
 * This class represents a combined constitutive model.
 * Implemented to introduce in the program the possibility of using reinforced concrete elements
 * with smeared reinforcement.
 * 
 * @author Pamela Nogueira, Leandro Lopes and Roque Pitangueira
 * @since 25/09/2019
 * @version September, 2019
 */
public class CombinedConstitutiveModel extends ConstitutiveModel implements Serializable {

  private static final long serialVersionUID = 1L;
  public static final double ZERO = 0.000000001;
  private String label; 
  private UnifiedConstitutiveModel ucmConcrete;
  private UnifiedConstitutiveModel ucmSteel;

  /** Constructs this Constitutive Model. */
  public CombinedConstitutiveModel() {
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
  public IMatrix mountC(AnalysisModel amConcrete, Material mat, HashMap<Object, Object> cv) throws Exception { 
    
    // Defines the materials for the concrete and for the steel stored in the object CombinedMaterial
    Material matConcrete = ((CombinedMaterial) mat).getmConcrete();
    Material matSteel = ((CombinedMaterial) mat).getmSteel();
    
    // Defines the constitutive variables for the matrix material and for the reinforcement element stored in the hashmap cv
    HashMap<Object, Object> cvConcrete = (HashMap<Object, Object>) cv.get("MATRIX");
    HashMap<Object, Object> cvSteel = (HashMap<Object, Object>) cv.get("REINFORCEMENT");
    
    // Creates the analysis model for the reinforcement
    AnalysisModel amSteel = null;
    int domMatrixMaterial = amConcrete.getDominion();
    if (domMatrixMaterial == 2) {
      amSteel = new Line2D();
    } else if (domMatrixMaterial == 3) { 
      amSteel = new Line3D();
    }

    // Constitutive matrix for the concrete element
    Tensor elasticTensorConc = ucmConcrete.getFilter().getElasticTensor(amConcrete, matConcrete, cvConcrete);
    IMatrix matrixCconc = amConcrete.reduceToMatrix(elasticTensorConc);
    
    // Constitutive matrix for the smeared reinforcement    
    // Creates the matrix in the local system
    Tensor elasticTensorSteel = ucmSteel.getFilter().getElasticTensor(amSteel, matSteel, cvSteel);
    
    IMatrix matrixCsteelLocal = new IMatrix(matrixCconc.getNumRow(), matrixCconc.getNumCol());
    matrixCsteelLocal.addElement(0, 0, elasticTensorSteel.getValue(1, 1, 1, 1));
    
    // Obtains the stress transformation matrix for the reinforcement
    IMatrix matrixTsteel = amSteel.getStressTransformationMatrix(((CombinedMaterial) mat).getEigenVectors());
   
    // Rotates the matrix C for the reinforcement to the global system
    IMatrix matrixCsteel = new IMatrix(matrixCsteelLocal.getNumRow(), matrixCsteelLocal.getNumCol());
    matrixCsteelLocal.scale(((CombinedMaterial) mat).getReinforRate());
    matrixCsteelLocal.mul(matrixTsteel);
    matrixCsteel.mulTransposeLeft(matrixTsteel, matrixCsteelLocal);
    
    // Adds the constitutive matrix for the concrete and for the reinforcement
    IMatrix matrixC = matrixCconc.add2(matrixCsteel);    
    
    return matrixC;
    
  }
  
  @Override
  public IMatrix mountC(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) throws Exception {
    throw new UnsupportedOperationException("This is not a valid operation!");
  }

  @Override
  public IMatrix mountCs(AnalysisModel amConcrete, Material mat, HashMap<Object, Object> cv) throws Exception {
    
    // Defines the materials for the concrete and for the steel stored in the object CombinedMaterial
    Material matConcrete = ((CombinedMaterial) mat).getmConcrete();
    Material matSteel = ((CombinedMaterial) mat).getmSteel();
    
    // Defines the constitutive variables for the matrix material and for the reinforcement element stored in the hashmap cv
    HashMap<Object, Object> cvConcrete = (HashMap<Object, Object>) cv.get("MATRIX");
    HashMap<Object, Object> cvSteel = (HashMap<Object, Object>) cv.get("REINFORCEMENT");
    
    // Creates the analysis model for the reinforcement
    AnalysisModel amSteel = null;
    int domMatrixMaterial = amConcrete.getDominion();
    if (domMatrixMaterial == 2) {
      amSteel = new Line2D();
    } else if (domMatrixMaterial == 3) { 
      amSteel = new Line3D();
    }
    
    // Secant constitutive matrix for the concrete element
    Tensor secantOperatorConcrete = ucmConcrete.getFilter().getSecantTensor(amConcrete, matConcrete, cvConcrete);
    IMatrix matrixCsConc = amConcrete.reduceToMatrix(secantOperatorConcrete);
    if (cvConcrete.containsKey(UnifiedConstitutiveModelFilter.TRANSFORMATION_MATRIX)) {
      IMatrix tConcrete = new IMatrix((IMatrix) cvConcrete.get(UnifiedConstitutiveModelFilter.TRANSFORMATION_MATRIX));
      IMatrix ttConcrete = new IMatrix(tConcrete);
      ttConcrete.transpose();
      ttConcrete.mul(matrixCsConc);
      ttConcrete.mul(tConcrete);
      matrixCsConc = ttConcrete;
    }
    
    // Secant constitutive matrix for the smeared reinforcement    
    // Creates the matrix in the local system
    Tensor secantTensorSteel = ucmSteel.getFilter().getElasticTensor(amSteel, matSteel, cvSteel);
    
    IMatrix matrixCsSteelLocal = new IMatrix(matrixCsConc.getNumRow(), matrixCsConc.getNumCol());
    matrixCsSteelLocal.addElement(0, 0, secantTensorSteel.getValue(1, 1, 1, 1));
    
    // Obtains the stress transformation matrix for the reinforcement
    IMatrix matrixTsteel = amSteel.getStressTransformationMatrix(((CombinedMaterial) mat).getEigenVectors());
   
    // Rotates the matrix C for the reinforcement to the global system
    IMatrix matrixCsSteel = new IMatrix(matrixCsSteelLocal.getNumRow(), matrixCsSteelLocal.getNumCol());
    matrixCsSteelLocal.scale(((CombinedMaterial) mat).getReinforRate());
    matrixCsSteelLocal.mul(matrixTsteel);
    matrixCsSteel.mulTransposeLeft(matrixTsteel, matrixCsSteelLocal);
    
    // Adds the constitutive matrix for the concrete and for the reinforcement
    IMatrix matrixCs = matrixCsConc.add2(matrixCsSteel);   
    
    
    return matrixCs;
  }

  @Override
  public IMatrix mountCs(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) throws Exception {
    throw new UnsupportedOperationException("This is not a valid operation!");
  }

  @Override
  public IMatrix mountCt(AnalysisModel amConcrete, Material mat, HashMap<Object, Object> cv) throws Exception {
    
    // Defines the materials for the concrete and for the steel stored in the object CombinedMaterial
    Material matConcrete = ((CombinedMaterial) mat).getmConcrete();
    Material matSteel = ((CombinedMaterial) mat).getmSteel();
    
    // Defines the constitutive variables for the matrix material and for the reinforcement element stored in the hashmap cv
    HashMap<Object, Object> cvConcrete = (HashMap<Object, Object>) cv.get("MATRIX");
    HashMap<Object, Object> cvSteel = (HashMap<Object, Object>) cv.get("REINFORCEMENT");
    
    // Creates the analysis model for the reinforcement
    AnalysisModel amSteel = null;
    int domMatrixMaterial = amConcrete.getDominion();
    if (domMatrixMaterial == 2) {
      amSteel = new Line2D();
    } else if (domMatrixMaterial == 3) { 
      amSteel = new Line3D();
    }
    
    // Tangent constitutive matrix for the concrete element
    IMatrix matrixCtConc = this.ucmConcrete.mountCt(amConcrete, matConcrete, cvConcrete);
    
    // Tangent constitutive matrix for the smeared reinforcement
    // Creates the matrix in the local system
    IMatrix tensorCtSteel = this.ucmSteel.mountCt(amSteel, matSteel, cvSteel);
    
    IMatrix matrixCtSteelLocal = new IMatrix(matrixCtConc.getNumRow(), matrixCtConc.getNumCol());
    matrixCtSteelLocal.addElement(0, 0, tensorCtSteel.getElement(0, 0));
    
    // Obtains the stress transformation matrix for the reinforcement
    IMatrix matrixTsteel = amSteel.getStressTransformationMatrix(((CombinedMaterial) mat).getEigenVectors());
   
    // Rotates the matrix Ct for the reinforcement to the global system
    IMatrix matrixCtSteel = new IMatrix(matrixCtSteelLocal.getNumRow(), matrixCtSteelLocal.getNumCol());
    matrixCtSteelLocal.scale(((CombinedMaterial) mat).getReinforRate());
    matrixCtSteelLocal.mul(matrixTsteel);
    matrixCtSteel.mulTransposeLeft(matrixTsteel, matrixCtSteelLocal);
    
    // Adds the tangent constitutive matrix for the concrete and for the reinforcement
    IMatrix matrixCt = matrixCtConc.add2(matrixCtSteel);
    
    return matrixCt;
  }

  @Override
  public IMatrix mountCt(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) throws Exception {
    throw new UnsupportedOperationException("This is not a valid operation!");
  }

  @Override
  public Tensor mountCtTensor(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) throws Exception {
    throw new UnsupportedOperationException("Constitutive model not valid!");
  }

  @Override
  public IVector mountDualInternalVariableVector(IVector e, AnalysisModel amConcrete, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) throws Exception {
    
    IMatrix secantTensor = this.mountCs(amConcrete, mat, cv);
    IVector stress = secantTensor.mul(e);
    
    return stress;
  }

  @Override
  public IVector mountDualInternalVariableVector(IVector e, ContinuousPointModel cpm, Material mat,
      HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    throw new UnsupportedOperationException("This is not a valid operation!");
  }

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    
    // Defines the constitutive variables for the matrix material and for the reinforcement element stored in the hashmap cv
    HashMap<Object, Object> cvConcrete = (HashMap<Object, Object>) cv.get("MATRIX");
    HashMap<Object, Object> cvSteel = (HashMap<Object, Object>) cv.get("REINFORCEMENT");
    
    // Defines the previous constitutive variables 
    HashMap<Object, Object> previousCvConcrete = (HashMap<Object, Object>) previous.get("MATRIX");
    HashMap<Object, Object> previousCvSteel = (HashMap<Object, Object>) previous.get("REINFORCEMENT");
    
    this.ucmConcrete.getFilter().update(previousCvConcrete, cvConcrete);
    this.ucmSteel.getFilter().update(previousCvSteel, cvSteel);
  }

  @Override 
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel amConcrete, Material mat) {
    
    // Defines the materials for the concrete and for the steel stored in the object CombinedMaterial
    Material matConcrete = ((CombinedMaterial) mat).getmConcrete();
    Material matSteel = ((CombinedMaterial) mat).getmSteel();
    
    // Defines the constitutive variables for the matrix material and for the reinforcement element stored in the hashmap cv
    HashMap<Object, Object> cvConcrete = (HashMap<Object, Object>) cv.get("MATRIX");
    HashMap<Object, Object> cvSteel = (HashMap<Object, Object>) cv.get("REINFORCEMENT");
    
    // Defines the previous constitutive variables 
    HashMap<Object, Object> previousCvConcrete = (HashMap<Object, Object>) previous.get("MATRIX");
    HashMap<Object, Object> previousCvSteel = (HashMap<Object, Object>) previous.get("REINFORCEMENT");
    
    // Creates the analysis model for the reinforcement
    AnalysisModel amSteel = null;
    int domMatrixMaterial = amConcrete.getDominion();
    if (domMatrixMaterial == 2) {
      amSteel = new Line2D();
    } else if (domMatrixMaterial == 3) { 
      amSteel = new Line3D();
    }
    
    this.ucmConcrete.getFilter().init(previousCvConcrete, cvConcrete, amConcrete, matConcrete);
    this.ucmSteel.getFilter().init(previousCvSteel, cvSteel, amSteel, matSteel);

  }

  @Override
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, ContinuousPointModel cpm,
      Material mat) {
    throw new UnsupportedOperationException("This is not a valid operation!");
  }

  @Override
  public int getNumberOfPreviousVariables() {
    return 2;
  }

  @Override
  public int getNumberOfVariables() {
    return 2;
  }

  @Override
  public boolean isCombinable(AnalysisModel am) {
    throw new UnsupportedOperationException("This is not a valid parameter!");
  }

  
  /**
   * @return the constitutive model for the concrete
   */
  public UnifiedConstitutiveModel getUcmConcrete() {
    return ucmConcrete;
  }

  /**
   * @param ucmConcrete the constitutive model for the concrete to set
   */
  public void setUcmConcrete(UnifiedConstitutiveModel ucmConcrete) {
    this.ucmConcrete = ucmConcrete;
  }

  /**
   * @return the constitutive model for the steel
   */
  public UnifiedConstitutiveModel getUcmSteel() {
    return ucmSteel;
  }

  /**
   * @param ucmSteel the constitutive model for the steel to set
   */
  public void setUcmSteel(UnifiedConstitutiveModel ucmSteel) {
    this.ucmSteel = ucmSteel;
  }

  
  ////////////////////////
  // VERIFICAR SE ESSE MÉTODO É NECESSÁRIO
  /**
   * @return the filter
   */
  /*public UnifiedConstitutiveModelFilter getFilter() {
    return filter;
  }*/

  ////////////////////////
  // VERIFICAR SE ESSE MÉTODO É NECESSÁRIO
  /**
   * @param filter the filter to set
   */
  /*public void setFilter(UnifiedConstitutiveModelFilter filter) {
    this.filter = filter;
  }*/

  ////////////////////////
  // VERIFICAR SE ESSE MÉTODO É NECESSÁRIO
  /**
   * Returns the constitutive variables labels.
   * 
   * @return Returns the constitutive variables labels.
   */
  /*public String[] getConstitutiveVariablesLabels() {
    return this.filter.getConstitutiveVariablesLabels();
  }*/

  @Override
  public void check(AnalysisModel am) throws AnalysisModelNotValid {
    throw new UnsupportedOperationException("This is not a valid parameter!");
  }


  @Override
  public void check(ContinuousPointModel cpm) throws ContinuousPointModelNotValid {
    throw new UnsupportedOperationException("This is not a valid operation!");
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