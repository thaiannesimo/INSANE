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
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.MLFOCMFixedSCAxisymmetricFilter;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.MLFOCMFixedSCPlaneStrainFilter;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.MLFOCMFixedSCPlaneStressFilter;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.MLFOCMFixedSCSolidFilter;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.SLFICMJu;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.SLFICMMazarsLemaitre;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.SLFICMSIDamage;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.SLFICMSimoJu;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.SLFOCMFixedEPTScalarDamageFilter;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.SLFOCMSpaceFrameFilter;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.UnifiedConstitutiveModelFilter;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;

/**
 * This class represents a unified constitutive model. 
 * @author Samuel Silva Penna  
 * @since 12/05/2010
 */
public class UnifiedConstitutiveModel extends ConstitutiveModel implements Serializable {

	private static final long serialVersionUID = 1L;
	public static final double ZERO = 0.000000001;
	private UnifiedConstitutiveModelFilter filter; 
	private String label;

	/**Constructs this Constitutive Model.*/
	public UnifiedConstitutiveModel() {

	}

	/** {@inheritDoc} */
	@Override
	public String getLabel() {
		return label;
	}
	
	public void setLabel(String label){
		this.label = label;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix mountC(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		Tensor secantOperator = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs())); 
		return am.getReducedTensor(secantOperator);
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
		
		Tensor elasticTensor = this.filter.getElasticTensor(null, mat, cv);
		
		IMatrix c = new IMatrix(l.getNumCol(), l.getNumCol());
		IMatrix aux = new IMatrix(l.getNumCol(), l.getNumRow());
		
		IMatrix matProps = mat.getPs(cpm.toTensor((IVector) cv.get(OnePointConstModel.STRAINS)));
		aux.mulTransposeLeft(l, cpm.getReducedTensor(elasticTensor));
		c.mul(aux, l);
		cpm.modifyInternalVariableOperator(c, matProps);
		return c;
	}
	
	/** {@inheritDoc} */
	@Override
	public IMatrix mountCs(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		Tensor secantOperator = new Tensor(this.getFilter().getSecantTensor(am, mat, cv)); 
		IMatrix c = am.getReducedTensor(secantOperator);
		if(cv.containsKey(SLFOCMFixedEPTScalarDamageFilter.TRANSFORMATION_MATRIX)){
			IMatrix t = new IMatrix((IMatrix)cv.get(SLFOCMFixedEPTScalarDamageFilter.TRANSFORMATION_MATRIX));
			IMatrix tt = new IMatrix(t);
			tt.transpose();
			tt.mul(c);
			tt.mul(t);
			c = tt;
		}
		IMatrix rt = new IMatrix(c);
		rt.transpose();
		c.add(rt);
		c.scale(0.5);
		return c;
	}
	
	/** {@inheritDoc} */
	@Override
	public IMatrix mountCs(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) throws Exception {
		Tensor secantTensor = this.filter.getSecantTensor(null, mat, cv);
		
		IMatrix pointCoords = new IMatrix(3, 1);
		IPoint3d mpCoords = ((IPoint3d) cv.get(OnePointConstModel.COORDS));
		pointCoords.setElement(0, 0, mpCoords.getX());
		pointCoords.setElement(1, 0, mpCoords.getY());
		pointCoords.setElement(2, 0, mpCoords.getZ());
		IMatrix l = cpm.getInternalVariableOperator(null, null, null, pointCoords);
		
		IMatrix cs = new IMatrix(l.getNumCol(), l.getNumCol());
		IMatrix aux = new IMatrix(l.getNumCol(), l.getNumRow());
		aux.mulTransposeLeft(l, cpm.getReducedTensor(secantTensor));
		cs.mul(aux, l);
		IMatrix matProps = mat.getPs(cpm.toTensor((IVector) cv.get(OnePointConstModel.STRAINS)));
		cpm.modifyInternalVariableOperator(cs, matProps);
		return cs;
	}
	
	/** {@inheritDoc} */
	@Override
	public IMatrix mountCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		throw new UnsupportedOperationException("Constituive model not valid!");
	}

	/** {@inheritDoc} */
	@Override
	public IVector mountDualInternalVariableVector(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
		this.getFilter().updateConstitutivesVariables(e, am, mat, cv, previous);
		IMatrix secantTensor = this.mountCs(am, mat, cv);
		IVector stress = secantTensor.mul(e);
		return stress;
	}
	
	/** {@inheritDoc} */
	@Override
	public IVector mountDualInternalVariableVector(IVector e, ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
		this.getFilter().updateConstitutivesVariables(e, null, mat, cv, previous);
		Tensor operator = new Tensor(this.getFilter().getSecantTensor(null, mat, cv)); 
		IMatrix secantTensor = cpm.getReducedTensor(operator);
		IVector stress = secantTensor.mul(e);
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
	public void check(AnalysisModel am) throws AnalysisModelNotValid {
		throw new UnsupportedOperationException("This is not a valid parameter!");
	}

	/** {@inheritDoc} */
	@Override
	public void check(Material mat) throws MaterialNotValid {
		throw new UnsupportedOperationException("This is not a valid parameter!");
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
	
	public UnifiedConstitutiveModelFilter createFilter(String constModel){
		UnifiedConstitutiveModelFilter filter = null;
		if(constModel.equals("SLFICM_MazarsLemaitre")){
			filter = new SLFICMMazarsLemaitre();
			return filter;
		} else if(constModel.equals("SLFICM_SimoJu")){
			filter = new SLFICMSimoJu();
			return filter;
		} else if(constModel.equals("SLFICM_Ju")){
			filter = new SLFICMJu();
			return filter;
		} else if(constModel.equals("SLFICM_NeilsenSchreyer")){
			
		} else if(constModel.equals("SLFICM_Lemaitre")){
			
		} else if(constModel.equals("SLFICM_Mazars")){
			
		} else if(constModel.equals("SLFICM_DeVree")){
			
		} else if(constModel.equals("SLFICM_SIDamage")){
			filter = new SLFICMSIDamage();
			return filter;
		}  else if(constModel.equals("SLFOCM_SODamage_EPT")){
			filter = new SLFOCMFixedEPTScalarDamageFilter();
			return filter;
		} else if(constModel.equals("SLFOCM_CarolPseudoRankine")){
			
		} else if(constModel.equals("MLFOCM_SCM_FD_PlaneStress")){ 
			// MLFOCM_SCM_FD_EPT = Multiple Loading Function Orthotropic Constitutive Model Fixed Direction PlaneStresds
			filter = new MLFOCMFixedSCPlaneStressFilter();
			return filter;
		} else if(constModel.equals("MLFOCM_SCM_FD_PlaneStrain")){ 
			// MLFOCM_SCM_FD_EPD = Multiple Loading Function Orthotropic Constitutive Model Fixed Direction EPD
			filter = new MLFOCMFixedSCPlaneStrainFilter();
			return filter;
		} else if(constModel.equals("MLFOCM_SCM_FD_Axisymmetric")){ 
			// MLFOCM_SCM_FD_SOLID = Multiple Loading Function Orthotropic Constitutive Model Fixed Direction Axisymmetric
			filter = new MLFOCMFixedSCAxisymmetricFilter();
			return filter;
		} else if(constModel.equals("MLFOCM_SCM_FD_Solid")){ 
			// MLFOCM_SCM_FD_SOLID = Multiple Loading Function Orthotropic Constitutive Model Fixed Direction SOLID
			filter = new MLFOCMFixedSCSolidFilter();
			return filter;
		} else if(constModel.equals("MLFOCM_PrattBazantMicroplane")){
			
		} else if(constModel.equals("SLFOCM_SpaceFrame")){
			filter = new SLFOCMSpaceFrameFilter();
			return filter;
		} else{
			filter = null;
		}
		
		return null;
	}

}
