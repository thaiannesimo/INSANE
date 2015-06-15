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
package br.ufmg.dees.insane.materialMedia.constitutiveModel;

import java.io.Serializable;
import java.util.HashMap;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.continuousPointModel.ContinuousPointModel;
import br.ufmg.dees.insane.continuousPointModel.EulerPoint;
import br.ufmg.dees.insane.continuousPointModel.KirchhoffPlatePoint;
import br.ufmg.dees.insane.continuousPointModel.MicroplanePoint;
import br.ufmg.dees.insane.continuousPointModel.ReissnerMindlinPlatePoint;
import br.ufmg.dees.insane.continuousPointModel.TimoPoint;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.MLFICMBiDissipativeDamageModelFilter;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.MLFICMVolumetricDamageKirchhoffPlateFilter;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.MLFICMVolumetricDamageModelFilter;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.MLFICMVolumetricDeviatoricDamageModelFilter;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.MLFOCMFixedSCAxisymmetricFilter;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.MLFOCMFixedSCPlaneStrainFilter;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.MLFOCMFixedSCPlaneStressFilter;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.MLFOCMFixedSCSolidFilter;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.MLFOCMKirchhoffPlateFilter;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.MLFOCMReissnerMindlinPlateFilter;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.MLFOCMRotationalSCAxisymmetricFilter;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.MLFOCMRotationalSCPlaneStrainFilter;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.MLFOCMRotationalSCPlaneStressFilter;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.MLFOCMRotationalSCSolidFilter;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.MLFOCMThemodynamicalForceDamageModelFilter;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.MLFOCMThemodynamicalForceEPTFilter;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.MicromorphicElastoPlasticConstitutiveModelFilter;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.SLFEPCMDruckerPrager;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.SLFEPCMLemaitre;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.SLFEPCMMaterialPointVonMises;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.SLFEPCMMicropolarVonMises;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.SLFEPCMOttosen;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.SLFEPCMRankine;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.SLFEPCMVMisesMixHardening;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.SLFEPCMVonMises;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.SLFEPCM_UnidimensionalPlasticity;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.SLFICMDeVree;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.SLFICMIFIDamage;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.SLFICMJu;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.SLFICMKPlateSIDamageMazars;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.SLFICMLemaitreChaboche;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.SLFICMMazars;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.SLFICMMazarsLemaitre;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.SLFICMMicropolarDeVree;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.SLFICMMicropolarMazarsLemaitre;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.SLFICMRMPlateSIDamageMazars;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.SLFICMSIDamageMazars;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.SLFICMSimoJu;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.SLFMMLeukartRamm;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.SLFOCMPseudoRankine;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.SLFOCMPseudoRankinePlaneStress;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.SLFOCMSODamageDeBorstFilter;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.SLFOCMSpaceFrameFilter;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.UnifiedConstitutiveModelFilter;
import br.ufmg.dees.insane.materialMedia.material.LeukartRammMaterial;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;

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

	/** {@inheritDoc} */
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

	/** {@inheritDoc} */
	@Override
	public IMatrix mountC(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		Tensor elasticTensor = this.filter.getElasticTensor(am, mat, cv);
		return am.reduceToMatrix(elasticTensor);
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix mountC(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) throws Exception {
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

	/** {@inheritDoc} */
	@Override
	public IMatrix mountCs(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		Tensor secantOperator = this.getFilter().getSecantTensor(am, mat, cv);
		IMatrix c = am.reduceToMatrix(secantOperator);
		if (cv.containsKey(UnifiedConstitutiveModelFilter.TRANSFORMATION_MATRIX)) {
			IMatrix t = new IMatrix((IMatrix) cv.get(UnifiedConstitutiveModelFilter.TRANSFORMATION_MATRIX));
			IMatrix tt = new IMatrix(t);
			tt.transpose();
			tt.mul(c);
			tt.mul(t);
			c = tt;
		}
		return c;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix mountCs(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) throws Exception {
		Tensor secantTensor = this.filter.getSecantTensor(cpm, mat, cv);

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

	/** {@inheritDoc} */
	@Override
	public IMatrix mountCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		throw new UnsupportedOperationException("Constitutive model not valid!");
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix mountCt(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
		throw new UnsupportedOperationException("Constitutive model not valid!");
	}

	/** {@inheritDoc} */
	@Override
	public Tensor mountCtTensor(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) throws Exception {
		throw new UnsupportedOperationException("Constitutive model not valid!");
	}

	/** {@inheritDoc} */
	@Override
	public IVector mountDualInternalVariableVector(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
		this.getFilter().updateConstitutivesVariables(e, am, mat, cv, previous);
		IVector stress = null;
		if (this.getFilter() instanceof SLFEPCMVonMises) {
			((ElastoPlasticConstitutiveModelFilter) this.getFilter()).getReturnMappingAlgorithm().returnMappingAlgorithm(e, ((ElastoPlasticConstitutiveModelFilter) this.getFilter()), am, mat, cv, previous);
			Tensor s = (Tensor) cv.get(ElastoPlasticConstitutiveModelFilter.STRESS_TENSOR);
			stress = am.getActiveDualInternalVariablesVector(s.getTensor());
		} else if (this.getFilter() instanceof SLFEPCMMicropolarVonMises) {
			((MicromorphicElastoPlasticConstitutiveModelFilter) this.getFilter()).returnMappingAlgorithm(e, am, mat, cv, previous);
			Tensor s = (Tensor) cv.get(ElastoPlasticConstitutiveModelFilter.STRESS_TENSOR);
			stress = am.getActiveDualInternalVariablesVector(s.getTensor());
		} else if (this.getFilter() instanceof SLFEPCMLemaitre) {
			((SLFEPCMLemaitre) this.getFilter()).returnMapping(e, am, mat, cv, previous);
			Tensor s = (Tensor) cv.get(ElastoPlasticConstitutiveModelFilter.STRESS_TENSOR);
			stress = am.getActiveDualInternalVariablesVector(s.getTensor());
		} else if (this.getFilter() instanceof MLFICMVolumetricDamageModelFilter) {
			Tensor s = (Tensor) cv.get(MLFICMVolumetricDamageModelFilter.STRESS_TENSOR);
			stress = am.getActiveDualInternalVariablesVector(s.getTensor());
		} else if (this.getFilter() instanceof SLFEPCMVMisesMixHardening) {
			((ElastoPlasticConstitutiveModelFilter) this.getFilter()).getReturnMappingAlgorithm().returnMappingAlgorithm(e, ((ElastoPlasticConstitutiveModelFilter) this.getFilter()), am, mat, cv, previous);
			Tensor s = (Tensor) cv.get(ElastoPlasticConstitutiveModelFilter.STRESS_TENSOR);
			stress = am.getActiveDualInternalVariablesVector(s.getTensor());
		} else if (this.getFilter() instanceof SLFEPCMDruckerPrager) {
			((ElastoPlasticConstitutiveModelFilter) this.getFilter()).getReturnMappingAlgorithm().returnMappingAlgorithm(e, ((ElastoPlasticConstitutiveModelFilter) this.getFilter()), am, mat, cv, previous);
			Tensor s = (Tensor) cv.get(ElastoPlasticConstitutiveModelFilter.STRESS_TENSOR);
			stress = am.getActiveDualInternalVariablesVector(s.getTensor());
		} else if (this.getFilter() instanceof SLFEPCMRankine) {
			((ElastoPlasticConstitutiveModelFilter) this.getFilter()).getReturnMappingAlgorithm().returnMappingAlgorithm(e, ((ElastoPlasticConstitutiveModelFilter) this.getFilter()), am, mat, cv, previous);
			Tensor s = (Tensor) cv.get(ElastoPlasticConstitutiveModelFilter.STRESS_TENSOR);
			stress = am.getActiveDualInternalVariablesVector(s.getTensor());
		}else if (this.getFilter() instanceof SLFEPCMOttosen) {
			((ElastoPlasticConstitutiveModelFilter) this.getFilter()).getReturnMappingAlgorithm().returnMappingAlgorithm(e, ((ElastoPlasticConstitutiveModelFilter) this.getFilter()), am, mat, cv, previous);
			Tensor s = (Tensor) cv.get(ElastoPlasticConstitutiveModelFilter.STRESS_TENSOR);
			//IVector a = am.getActiveDualInternalVariablesVector(s.getTensor());
			//IMatrix t = (IMatrix) cv.get(SLFEPCMOttosen.TRANSFORMATION_MATRIX);
			
			stress = am.getActiveDualInternalVariablesVector(s.getTensor());
		} else {
			IMatrix secantTensor = this.mountCs(am, mat, cv);
			stress = secantTensor.mul(e);
		}
		return stress;
	}

	/** {@inheritDoc} */
	@Override
	public IVector mountDualInternalVariableVector(IVector e, ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
		IVector stress = null;
		if (this.getFilter() instanceof SLFMMLeukartRamm) {
			stress = (IVector) cv.get(SLFMMLeukartRamm.STRESS);
		} else if (this.getFilter() instanceof SLFEPCMMaterialPointVonMises) {
			//((SLFEPCMMaterialPointVonMises) this.getFilter()).closestPointProjection(e, cpm, mat, cv, previous);
			Tensor s = (Tensor) cv.get(ElastoPlasticConstitutiveModelFilter.STRESS_TENSOR);
			stress = cpm.getActiveDualInternalVariablesVector(s.getTensor());
		}  else if (this.getFilter() instanceof SLFEPCM_UnidimensionalPlasticity) {
			//((SLFEPCMMaterialPointVonMises) this.getFilter()).closestPointProjection(e, cpm, mat, cv, previous);
			this.getFilter().updateConstitutivesVariables(e, cpm, mat, cv, previous);
			Tensor s = (Tensor) cv.get(SLFEPCM_UnidimensionalPlasticity.STRESS);
			stress = cpm.getActiveDualInternalVariablesVector(s.getTensor());
			cv.put(SLFEPCM_UnidimensionalPlasticity.STRESS, stress);
		} else {
			this.getFilter().updateConstitutivesVariables(e, cpm, mat, cv, previous);
			IMatrix secantTensor = cpm.reduceToMatrix(this.getFilter().getSecantTensor(cpm, mat, cv));
			stress = secantTensor.mul(e);
			cv.put(SLFOCMSpaceFrameFilter.STRESS, stress);
		}
		return stress;
	}

	/** {@inheritDoc} */
	@Override
	public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
		this.getFilter().update(previous, cv);
	}

	/** {@inheritDoc} */
	@Override
	public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
		this.getFilter().init(previous, cv, am, mat);
	}

	/** {@inheritDoc} */
	@Override
	public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, ContinuousPointModel cpm, Material mat) {
		this.getFilter().init(previous, cv, cpm, mat);
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfPreviousVariables() {
		return this.getFilter().getNumberOfPreviousVariables();
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfVariables() {
		return this.getFilter().getNumberOfVariables();
	}

	/** {@inheritDoc} */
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

	/**
	 * @param constModel the label of the constitutive model.
	 * @return the filter.
	 */
	public UnifiedConstitutiveModelFilter createFilter(String constModel) {
		// SLFICM: Single Loading Function Isotropic Constitutive Model
		// MLFOCM: Multiple Loading Function Orthotropic Constitutive Model
		// SLFMM: Single Loading Function Microplane Model
		UnifiedConstitutiveModelFilter filter = null;
		if (constModel.equals("SLFICM_MazarsLemaitre")) {
			filter = new SLFICMMazarsLemaitre();
			return filter;
		} else if (constModel.equals("SLFICM_Micropolar_MazarsLemaitre")) {
			filter = new SLFICMMicropolarMazarsLemaitre();
		} else if (constModel.equals("SLFICM_SimoJu")) {
			filter = new SLFICMSimoJu();
			return filter;
		} else if (constModel.equals("SLFICM_IFIDamage")) {
			filter = new SLFICMIFIDamage();
			return filter;
		} else if (constModel.equals("SLFICM_Ju")) {
			filter = new SLFICMJu();
			return filter;
		} else if (constModel.equals("SLFEPCM_Lemaitre")) {
			filter = new SLFEPCMLemaitre();
			return filter;
		} else if (constModel.equals("SLFICM_SIDamage_Mazars")) {
			filter = new SLFICMSIDamageMazars();
			return filter;
		} else if (constModel.equals("SLFICM_SIDamage_DeVree")) {
			filter = new SLFICMDeVree();
			return filter;
		} else if (constModel.equals("SLFICM_SIDamage_Micropolar_DeVree")) {
			filter = new SLFICMMicropolarDeVree();
			return filter;
		} else if (constModel.equals("SLFICM_SIDamage_LemaitreChaboche")) {
			filter = new SLFICMLemaitreChaboche();
			return filter;
		} else if (constModel.equals("SLFICM_Mazars")) {
			filter = new SLFICMMazars();
			return filter;
		} else if (constModel.equals("SLFOCM_SODamage_DeBorst_PlaneStress") || constModel.equals("SLFOCM_SODamage_DeBorst_PlaneStressMfree")) {
			filter = new SLFOCMSODamageDeBorstFilter();
			return filter;
		} else if (constModel.equals("SLFOCM_Kirchhoff_Plate_SIDamage_Mazars")) {
			filter = new SLFICMKPlateSIDamageMazars();
			return filter;
		} else if (constModel.equals("SLFICM_ReissnerMindlin_Plate_SIDamage_Mazars")) {
			filter = new SLFICMRMPlateSIDamageMazars();
			return filter;
		} else if (constModel.equals("MLFOCM_Themodynamical_Force_Damage")) {
			filter = new MLFOCMThemodynamicalForceDamageModelFilter();
			return filter;
		} else if (constModel.equals("MLFOCM_Themodynamical_Force_Damage_PlaneStress") || constModel.equals("MLFOCM_Themodynamical_Force_Damage_PlaneStressMfree")) {
			filter = new MLFOCMThemodynamicalForceEPTFilter();
			return filter;
		} else if (constModel.equals("SLFOCM_PseudoRankine_PlaneStress") || constModel.equals("SLFOCM_PseudoRankine_PlaneStressMfree")) {
			filter = new SLFOCMPseudoRankinePlaneStress();
			return filter;
		} else if (constModel.equals("SLFOCM_PseudoRankine_PlaneStrain")) {
			filter = new SLFOCMPseudoRankine();
			return filter;
		} else if (constModel.equals("SLFOCM_PseudoRankine_Axisymmetric")) {
			filter = new SLFOCMPseudoRankine();
			return filter;
		} else if (constModel.equals("SLFOCM_PseudoRankine_Solid")) {
			filter = new SLFOCMPseudoRankine();
			return filter;
		} else if (constModel.equals("SLFOCM_SpaceFrame")) {
			filter = new SLFOCMSpaceFrameFilter();
			return filter;
		} else if (constModel.equals("MLFICM_BD_DamageModel")) {
			filter = new MLFICMBiDissipativeDamageModelFilter();
			return filter;
		} else if (constModel.equals("MLFICM_Volumetric_DamageModel")) {
			filter = new MLFICMVolumetricDamageModelFilter();
			return filter;
		} else if (constModel.equals("MLFICM_Volumetric_Deviatoric_DamageModel")) {
			filter = new MLFICMVolumetricDeviatoricDamageModelFilter();
			return filter;
		} else if (constModel.equals("MLFOCM_SCM_FD_PlaneStress") || constModel.equals("MLFOCM_SCM_FD_PlaneStressMfree")) {
			filter = new MLFOCMFixedSCPlaneStressFilter();
			return filter;
		} else if (constModel.equals("MLFOCM_SCM_FD_PlaneStrain")) {
			filter = new MLFOCMFixedSCPlaneStrainFilter();
			return filter;
		} else if (constModel.equals("MLFOCM_SCM_FD_Axisymmetric")) {
			filter = new MLFOCMFixedSCAxisymmetricFilter();
			return filter;
		} else if (constModel.equals("MLFOCM_SCM_FD_Solid")) {
			filter = new MLFOCMFixedSCSolidFilter();
			return filter;
		} else if (constModel.equals("MLFOCM_SCM_RD_PlaneStress") || constModel.equals("MLFOCM_SCM_RD_PlaneStressMfree")) {
			filter = new MLFOCMRotationalSCPlaneStressFilter();
			return filter;
		} else if (constModel.equals("MLFOCM_SCM_RD_PlaneStrain")) {
			filter = new MLFOCMRotationalSCPlaneStrainFilter();
			return filter;
		} else if (constModel.equals("MLFOCM_SCM_RD_Axisymmetric")) {
			filter = new MLFOCMRotationalSCAxisymmetricFilter();
			return filter;
		} else if (constModel.equals("MLFOCM_SCM_RD_Solid")) {
			filter = new MLFOCMRotationalSCSolidFilter();
			return filter;
		} else if (constModel.equals("MLFOCM_SCM_FD_KirchhoffPlate")) {
			filter = new MLFOCMKirchhoffPlateFilter();
			return filter;
		} else if (constModel.equals("MLFOCM_SCM_FD_ReissnerMindlinPlate")) {
			filter = new MLFOCMReissnerMindlinPlateFilter();
			return filter;
		} else if (constModel.equals("MLFICM_Volumetric_Damage_KirchhoffPlate")) {
			filter = new MLFICMVolumetricDamageKirchhoffPlateFilter();
			return filter;
		} else if (constModel.equals("SLFOCM_Plasticity_VonMises")) {
			filter = new SLFEPCMVonMises();
			return filter;
		} else if (constModel.equals("SLFEPCM_Micromorphic_Plasticity_VonMises")) {
			filter = new SLFEPCMMicropolarVonMises();
			return filter;
		} else if (constModel.equals("SLFEPCM_UnidimensionalPlasticity")) {
			filter = new SLFEPCM_UnidimensionalPlasticity();
			return filter;
		} else if (constModel.equals("SLFEPCM_MP_VonMises")) {
			filter = new SLFEPCMMaterialPointVonMises();
			return filter;
		} else if (constModel.equals("SLFEPCM_Mix_Hardening_VonMises")) {
			filter = new SLFEPCMVMisesMixHardening();
			return filter;
		} else if (constModel.equals("SLFEPCM_DruckerPrager")) {
			filter = new SLFEPCMDruckerPrager();
			return filter;
		} else if (constModel.equals("SLFEPCM_Rankine")) {
			filter = new SLFEPCMDruckerPrager();
			return filter;
		} else if (constModel.equals("SLFEPCM_Ottosen")) {
			filter = new SLFEPCMDruckerPrager();
			return filter;
		} else if (constModel.equals("SLFMMLeukartRamm")) {
			filter = new SLFMMLeukartRamm();
			return filter;
		} else {
			filter = null;
		}
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public void check(AnalysisModel am) throws AnalysisModelNotValid {
		throw new UnsupportedOperationException("This is not a valid parameter!");
	}

	/**
	 * Checks the ContinuousPointModel and Material of the constitutiveModel owner, and throws the exception, if necessary.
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

	/** {@inheritDoc} */
	@Override
	public void check(ContinuousPointModel cpm) throws ContinuousPointModelNotValid {
		if (!(cpm instanceof EulerPoint || cpm instanceof KirchhoffPlatePoint || cpm instanceof MicroplanePoint || cpm instanceof ReissnerMindlinPlatePoint
		// Including the others ContinuousPointModel.
		|| cpm instanceof TimoPoint)) {
			throw new ContinuousPointModelNotValid(this.getLabel() + " and " + cpm.getLabel());
		}
	}

	/** {@inheritDoc} */
	@Override
	public void check(Material mat) throws MaterialNotValid {
		if (!(mat instanceof Material
		// Including the others Materials.
		|| mat instanceof LeukartRammMaterial)) {
			throw new MaterialNotValid(this.getLabel() + " and " + mat.getClass());
		}
	}
}