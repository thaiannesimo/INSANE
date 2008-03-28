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
import br.ufmg.dees.insane.analysisModel.PolarPlaneStrain;
import br.ufmg.dees.insane.analysisModel.PolarPlaneStress;
import br.ufmg.dees.insane.continuousPointModel.ContinuousPointModel;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.material.PolarVonMises;
import br.ufmg.dees.insane.materialMedia.material.VonMises;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/** 
 * A class representing a PolarVonMisesConstMod.
 * @author Jamile Fuina
 * @since 16/11/2005
 */
public class PolarVonMisesConstModel implements ConstitutiveModel, Serializable {

	private static final long serialVersionUID = 1L;

	/** The tolerance used to verify plastification.*/ 
	private final double pvmTol = 1.0e-6;    

	/** The plastic multiplier used in associative plasticity.*/
	public static final String PLASTIC_MULTIPLIER = "PLASTIC_MULTIPLIER";    

	/** The plastic multiplier increment used in associative plasticity.*/
	public static final String INC_PLASTIC_MULTIPLIER = "INC_PLASTIC_MULTIPLIER";

	/** The derivative of yield surface w.r.t. stress used in associative plasticity.*/
	public static final String DF_DSIG = "DF_DSIG";

	/** The plastic deformation used in associative plasticity.*/
	public static final String PLASTIC_DEFORM = "PLASTIC_DEFORM";    

	/**Constructs this Constitutive Model.*/
	public PolarVonMisesConstModel() {
	}

	/** {@inheritDoc} */
	@Override
	public String getLabel() {
		return "PolarVonMisesConstModel";
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix mountCt(AnalysisModel am, Material mat, HashMap<Object, Object> hm) throws Exception {
		this.check(am, mat);
		if (Math.abs(((Double) hm.get(PolarVonMisesConstModel.INC_PLASTIC_MULTIPLIER)).doubleValue()) <= this.pvmTol) {
			return (am.getDualInternalVariablesOperator(mat.getPt()));
		}
		IMatrix ct = new IMatrix(am.getNumberOfInternalVariables(), am.getNumberOfInternalVariables());
		ct.setZero();
		IMatrix c = am.getDualInternalVariablesOperator(mat.getPt());
		IMatrix c1 = c.inverse();
		IMatrix h1 = new IMatrix(am.getNumberOfInternalVariables(), am.getNumberOfInternalVariables());
		IMatrix h = new IMatrix(am.getNumberOfInternalVariables(), am.getNumberOfInternalVariables());
		double coeff = 1.5 * ((Double) hm.get(PolarVonMisesConstModel.INC_PLASTIC_MULTIPLIER)).doubleValue() / (((PolarVonMises) mat).getMaterialValues(VonMises.YIELDING).doubleValue() + ((PolarVonMises) mat).getMaterialValues(VonMises.HARDENING_MODULUS).doubleValue() * ((Double) hm.get(PolarVonMisesConstModel.PLASTIC_MULTIPLIER)).doubleValue());
		IMatrix p = am.getPMatrix();
		h1.setZero();
		p.scale(coeff);
		h1.add(c1, p);
		h = h1.inverse();
		IVector hdFdSig = h.mul(((IVector) hm.get(PolarVonMisesConstModel.DF_DSIG)));
		double denom = ((IVector) hm.get(PolarVonMisesConstModel.DF_DSIG)).dot(hdFdSig);
		double sigmaBarra = ((PolarVonMises) mat).getMaterialValues(VonMises.YIELDING).doubleValue() + ((PolarVonMises) mat).getMaterialValues(VonMises.HARDENING_MODULUS).doubleValue() * ((Double) hm.get(PolarVonMisesConstModel.PLASTIC_MULTIPLIER)).doubleValue();
		denom += ((((PolarVonMises) mat).getMaterialValues(VonMises.HARDENING_MODULUS).doubleValue()) * sigmaBarra) / (sigmaBarra - (((PolarVonMises) mat).getMaterialValues(VonMises.HARDENING_MODULUS).doubleValue()) * ((Double) hm.get(PolarVonMisesConstModel.INC_PLASTIC_MULTIPLIER)).doubleValue());
		for (int i = 0; i < am.getNumberOfInternalVariables(); i++) {
			for (int j = 0; j < am.getNumberOfInternalVariables(); j++) {
				ct.setElement(i, j, h.getElement(i, j) - (hdFdSig.getElement(i) * hdFdSig.getElement(j) / denom));
			}
		}
		return ct;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix mountCs(AnalysisModel am, Material mat, HashMap<Object, Object> hm) throws Exception {
		this.check(am, mat);
		return (am.getDualInternalVariablesOperator(mat.getPs()));
	}

	/** {@inheritDoc} */
	@Override
	public IVector mountDualInternalVariableVector(IVector et, AnalysisModel am, Material mat, HashMap<Object, Object> mp, HashMap<Object, Object> previous) throws Exception {
		this.check(am, mat);
		IVector ep = ((IVector) ((IVector) previous.get(PolarVonMisesConstModel.PLASTIC_DEFORM)).clone());
		mp.put(PolarVonMisesConstModel.PLASTIC_MULTIPLIER, previous.get(PolarVonMisesConstModel.PLASTIC_MULTIPLIER));
		IVector stress = new IVector(am.getNumberOfDualInternalVariables());
		IVector ee = new IVector(am.getNumberOfDualInternalVariables());
		IMatrix c = am.getDualInternalVariablesOperator(mat.getPs());
		ee.sub(et, ep);
		stress.mul(c, ee);
		double f = this.yieldFunction(stress, am, mat, mp);
		if (f > this.pvmTol) {
			this.yieldGrad(stress, am, mp);
			double denom = ((PolarVonMises) mat).getMaterialValues(VonMises.HARDENING_MODULUS).doubleValue();
			for (int i = 0; i < am.getNumberOfInternalVariables(); i++) {
				for (int j = 0; j < am.getNumberOfInternalVariables(); j++) {
					denom += ((IVector) mp.get(PolarVonMisesConstModel.DF_DSIG)).getElement(i) * c.getElement(i, j) * ((IVector) mp.get(PolarVonMisesConstModel.DF_DSIG)).getElement(j);
				}
			}
			mp.put(PolarVonMisesConstModel.INC_PLASTIC_MULTIPLIER, f / denom);
			mp.put(PolarVonMisesConstModel.PLASTIC_MULTIPLIER, ((Double) mp.get(PolarVonMisesConstModel.PLASTIC_MULTIPLIER)).doubleValue() + ((Double) mp.get(PolarVonMisesConstModel.INC_PLASTIC_MULTIPLIER)).doubleValue());
			for (int i = 0; i < am.getNumberOfInternalVariables(); i++) {
				for (int j = 0; j < am.getNumberOfInternalVariables(); j++) {
					stress.setElement(i, stress.getElement(i) - ((Double) mp.get(PolarVonMisesConstModel.INC_PLASTIC_MULTIPLIER)).doubleValue() * c.getElement(i, j) * ((IVector) mp.get(PolarVonMisesConstModel.DF_DSIG)).getElement(j));
				}
				ep.setElement(i, ep.getElement(i) + ((Double) mp.get(PolarVonMisesConstModel.INC_PLASTIC_MULTIPLIER)).doubleValue() * ((IVector) mp.get(PolarVonMisesConstModel.DF_DSIG)).getElement(i));
			}
			mp.put(PolarVonMisesConstModel.PLASTIC_DEFORM, ep);
		} else {
			mp.put(PolarVonMisesConstModel.INC_PLASTIC_MULTIPLIER, 0.0);
		}
		return stress;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix mountC(AnalysisModel am, Material mat, HashMap<Object, Object> hm) throws Exception {
		this.check(am, mat);
		return (am.getDualInternalVariablesOperator(mat.getPs()));
	}

	/** {@inheritDoc} */
	@Override
	public void check(AnalysisModel am) throws AnalysisModelNotValid {
		if (!(am instanceof PolarPlaneStrain || am instanceof PolarPlaneStress)) {
			throw new AnalysisModelNotValid(this.getLabel() + " and " + am.getLabel());
		}

	}

	/** {@inheritDoc} */
	@Override
	public void check(ContinuousPointModel am) throws ContinuousPointModelNotValid {
	}

	/** {@inheritDoc} */
	@Override
	public void check(Material mat) throws MaterialNotValid {
		if (!(mat instanceof PolarVonMises)) {
			throw new MaterialNotValid(this.getLabel() + " and " + mat.getClass());
		}
	}

	/** {@inheritDoc} */
	@Override
	public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
		try {
			this.check(am);
			this.check(mat);
		} catch (AnalysisModelNotValid e) {
			e.printStackTrace();
		} catch (MaterialNotValid e) {
			e.printStackTrace();
		}
		previous.put(PolarVonMisesConstModel.PLASTIC_DEFORM, new IVector(am.getNumberOfInternalVariables()));
		previous.put(PolarVonMisesConstModel.PLASTIC_MULTIPLIER, new Double(0.0));
		cv.put(PolarVonMisesConstModel.PLASTIC_DEFORM, new IVector(am.getNumberOfInternalVariables()));
		cv.put(PolarVonMisesConstModel.PLASTIC_MULTIPLIER, new Double(0.0));
		cv.put(PolarVonMisesConstModel.INC_PLASTIC_MULTIPLIER, new Double(0.0));
		cv.put(PolarVonMisesConstModel.DF_DSIG, new IVector(am.getNumberOfInternalVariables()));
	}

	/** {@inheritDoc} */
	@Override
	public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, ContinuousPointModel am, Material mat) {
	}

	/** {@inheritDoc} */
	@Override
	public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
		cv.put(PolarVonMisesConstModel.INC_PLASTIC_MULTIPLIER, 0.0);
		previous.put(PolarVonMisesConstModel.PLASTIC_DEFORM, cv.get(PolarVonMisesConstModel.PLASTIC_DEFORM));
		previous.put(PolarVonMisesConstModel.PLASTIC_MULTIPLIER, cv.get(PolarVonMisesConstModel.PLASTIC_MULTIPLIER));
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfVariables() {
		return 4;
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfPreviousVariables() {
		return 2;
	}

	/**
	 * Returns the yield function value from a given state of stress and internal variable.
	 * @param s s
	 * @param am am
	 * @param mat mat
	 * @param mp mp
	 * @return The yield function value.
	 */
	private double yieldFunction(IVector s, AnalysisModel am, Material mat, HashMap<Object, Object> mp) {
		double j2 = 0.0;
		IMatrix p = am.getPMatrix();
		for (int i = 0; i < am.getNumberOfInternalVariables(); i++) {
			for (int j = 0; j < am.getNumberOfInternalVariables(); j++) {
				j2 += s.getElement(i) * p.getElement(i, j) * s.getElement(j);
			}
		}
		j2 *= 0.5;
		double f = Math.sqrt(3.0 * j2) - (((PolarVonMises) mat).getMaterialValues(VonMises.YIELDING).doubleValue() + ((PolarVonMises) mat).getMaterialValues(VonMises.HARDENING_MODULUS).doubleValue() * ((Double) mp.get(PolarVonMisesConstModel.PLASTIC_MULTIPLIER)).doubleValue());
		return f;
	}

	/**
	 * Returns the gradient of yield surface w.r.t. the stress components.
	 * @param s s
	 * @param am am
	 * @param mp mp
	 */
	private void yieldGrad(IVector s, AnalysisModel am, HashMap<Object, Object> mp) {
		double j2 = 0.0;
		IMatrix p = am.getPMatrix();
		for (int i = 0; i < am.getNumberOfInternalVariables(); i++) {
			for (int j = 0; j < am.getNumberOfInternalVariables(); j++) {
				j2 += s.getElement(i) * p.getElement(i, j) * s.getElement(j);
			}
		}
		j2 *= 0.5;
		double factor = 1.5 / Math.sqrt(3.0 * j2);
		for (int i = 0; i < am.getNumberOfInternalVariables(); i++) {
			((IVector) mp.get(PolarVonMisesConstModel.DF_DSIG)).setElement(i, 0.0);
			for (int j = 0; j < am.getNumberOfInternalVariables(); j++) {
				((IVector) mp.get(PolarVonMisesConstModel.DF_DSIG)).setElement(i, ((IVector) mp.get(PolarVonMisesConstModel.DF_DSIG)).getElement(i) + p.getElement(i, j) * s.getElement(j));
			}
			((IVector) mp.get(PolarVonMisesConstModel.DF_DSIG)).setElement(i, ((IVector) mp.get(PolarVonMisesConstModel.DF_DSIG)).getElement(i) * factor);
		}
	}

	/**
	 * 
	 * @param am am
	 * @param mat mat
	 * @throws Exception Exception
	 */
	private void check(AnalysisModel am, Material mat) throws Exception {
		try {
			this.check(am);
			this.check(mat);
		} catch (AnalysisModelNotValid e) {
			e.printStackTrace();
			throw new Exception("Error AnalysisModelNotValid: " + e.getLocalizedMessage());
		} catch (MaterialNotValid e) {
			e.printStackTrace();
			throw new Exception("Error MaterialNotValid: " + e.getLocalizedMessage());
		}
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix mountC(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public IVector mountDualInternalVariableVector(IVector e, ContinuousPointModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> pr) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix mountCt(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix mountCs(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) {
		// TODO Auto-generated method stub
		return null;
	}

}
