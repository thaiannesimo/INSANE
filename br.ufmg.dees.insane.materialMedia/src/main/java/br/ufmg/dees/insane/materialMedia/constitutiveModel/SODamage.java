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
import br.ufmg.dees.insane.analysisModel.Axisymmetric;
import br.ufmg.dees.insane.analysisModel.PlaneStrain;
import br.ufmg.dees.insane.analysisModel.PlaneStress;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.SODamageFilter;
import br.ufmg.dees.insane.materialMedia.material.DamageMaterials;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 * This class represents a damage constitutive model.
 * @author Samuel Silva Penna
 * @since 12/06/2008
 */
public class SODamage extends ScalarDamageConstitutiveModel implements Serializable {

	private static final long serialVersionUID = 1L;
	
	private SODamageFilter filter; 

	/**
	 * The default constructor. 
	 */
	public SODamage() {
		filter = new SODamageFilter(); 
	}
	
	/** {@inheritDoc} */
	@Override
	public String getLabel() {
		return "SODamage";
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix mountCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		IMatrix dSL = this.filter.getConstitutiveMatrix(am, mat, cv);
		IMatrix delta = this.filter.getTangetOperatorMatrix(am, mat, cv);

		dSL.add(delta);

		// the strains transformation matrix
		IMatrix te = (IMatrix) cv.get(ScalarDamageConstitutiveModel.TRANSFORMATION_MATRIX);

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
	public IMatrix mountCs(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		// Local secant matrix
		IMatrix dSL = this.filter.getConstitutiveMatrix(am, mat, cv);

		// the strains transformation matrix
		IMatrix te = (IMatrix) cv.get(ScalarDamageConstitutiveModel.TRANSFORMATION_MATRIX);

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
	public IVector mountDualInternalVariableVector(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
		//if (!((Boolean) previous.get(ScalarDamageConstitutiveModel.IS_DAMAGE)).booleanValue()) {
			IVector eigenvalues = am.getPrincipalValues(e);
			cv.put(ScalarDamageConstitutiveModel.STRAIN_EIGENVALUES, eigenvalues);
			cv.put(ScalarDamageConstitutiveModel.LOCAL_STRAINS, eigenvalues);

			IMatrix transMatrix = am.getStrainTransformationMatrix(am.getPrincipalDirection(e));
			cv.put(ScalarDamageConstitutiveModel.TRANSFORMATION_MATRIX, transMatrix);

			this.getEquivalentStrain().setVariables(cv);
			double eqvStrain = this.getEquivalentStrain().getEquivalentStrain();
			cv.put(ScalarDamageConstitutiveModel.EQUIVALENT_STRAIN, eqvStrain);
			 
			// Getting the maximum positive eigenvalue
			double evCur = eigenvalues.getElement(0);
			for (int i = 0; i < eigenvalues.getSize(); i++) {
				double aux = eigenvalues.getElement(i);
				if (evCur <= aux && aux > 0.0) {
					evCur = aux;
				}
			}
			
//			// Computing the crack limit
//			double et = ((DamageMaterials)
//					 mat).getMaterialValues(DamageMaterials.F_T) / ((DamageMaterials)
//					 mat).getMaterialValues(DamageMaterials.E0);
//			
//			// Checking if starts cracking
//			if (Math.abs(et) - Math.abs(evCur) < ScalarDamageConstitutiveModel.ZERO && evCur > 0.0) {
//				cv.put(ScalarDamageConstitutiveModel.IS_DAMAGE, new Boolean(true));
//				previous.put(ScalarDamageConstitutiveModel.TRANSFORMATION_MATRIX, transMatrix);
//			}
//
//		} else {
//			cv.put(ScalarDamageConstitutiveModel.TRANSFORMATION_MATRIX, previous.get(ScalarDamageConstitutiveModel.TRANSFORMATION_MATRIX));
//
//			IVector eigenvalues = am.getPrincipalValues(e);
//			cv.put(ScalarDamageConstitutiveModel.STRAIN_EIGENVALUES, eigenvalues);
//
//			IVector localStrain;
//			if (Math.abs(am.getPrincipalDirection(e)) < SmearedCrackingConstitutiveModel.ZERO) {
//				localStrain = am.getPrincipalValues(e);
//			} else {
//				localStrain = ((IMatrix) cv.get(SmearedCrackingConstitutiveModel.TRANSFORMATION_MATRIX)).mul(e);
//			}
//
//			cv.put(ScalarDamageConstitutiveModel.LOCAL_STRAINS, localStrain);
//			
//			localStrain.setElement(1, 0.0);
//			localStrain.setElement(2, 0.0);
//			
//			
//			cv.put(ScalarDamageConstitutiveModel.STRAIN_EIGENVALUES, localStrain);
//
//			this.getEquivalentStrain().setVariables(cv);
//			double eqvStrain = this.getEquivalentStrain().getEquivalentStrain();
//			cv.put(ScalarDamageConstitutiveModel.EQUIVALENT_STRAIN, eqvStrain);
//
//		}
//
//		IVector eigenvalues = (IVector) cv.get(SODamage.STRAIN_EIGENVALUES);
//		// Getting the maximum positive eigenvalue
//		double evCur = eigenvalues.getElement(0);
//		for (int i = 0; i < eigenvalues.getSize(); i++) {
//			double aux = eigenvalues.getElement(i);
//			if (evCur <= aux && aux > 0.0) {
//				evCur = aux;
//			}
//		}

		//Computing the history variable.
		double preMaxStrain = (Double) previous.get(ScalarDamageConstitutiveModel.KAPPA);
		double curEQVS = evCur;
		if (preMaxStrain <= curEQVS) {
			cv.put(ScalarDamageConstitutiveModel.KAPPA, curEQVS);
		} else {
			cv.put(ScalarDamageConstitutiveModel.KAPPA, preMaxStrain);
		}

		this.unLoadLaw((IVector) cv.get(ScalarDamageConstitutiveModel.STRAIN_EIGENVALUES), am, mat, cv, previous);

		IMatrix dCS = mountCs(am, mat, cv);
		IVector res = dCS.mul(e);

		return res;
	}

	/**
	 * The method computes the unload law.
	 * @param eigenvalues strain eigenvalues.
	 * @param am analysis model.
	 * @param mat material.
	 * @param cv constitutive variables.
	 * @param previous constitutive variables.
	 */
	protected void unLoadLaw(IVector eigenvalues, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		IVector curValues = (IVector) cv.get(SODamage.STRAIN_EIGENVALUES);

		double evCur = 0.0;
		for (int i = 0; i < curValues.getSize(); i++) {
			double aux = curValues.getElement(i);
			if (aux > 0.0) {
				if (evCur < aux) {
					evCur = aux;
				}
			}
		}

		double curEQVStrain = (Double) cv.get(ScalarDamageConstitutiveModel.EQUIVALENT_STRAIN);
		double curSDAMAGE = 0.0;
		double curTDamage = 0.0;
		double prevSDAMAGE = (Double) previous.get(ScalarDamageConstitutiveModel.SDAMAGE);
		
		double k0 = ((DamageMaterials) mat).getMaterialValues(DamageMaterials.F_T) / ((DamageMaterials) mat).getMaterialValues(DamageMaterials.E0);
		double kcur = (Double) cv.get(ScalarDamageConstitutiveModel.KAPPA);
		double kprev = (Double) previous.get(ScalarDamageConstitutiveModel.KAPPA);
		
		double f = evCur - kcur;
		double kp = kcur - kprev;
		double fp = f - ((Double) previous.get(ScalarDamageConstitutiveModel.FUNCTION));
		
		if (f <= 0.0 && kp == 0.0 && fp >= 0.0 && kcur == k0) {
			// Elastic behavior
			cv.put("IS_LOADING", new Boolean(true));
			curSDAMAGE = 0.0;
			curTDamage = 0.0;
		} else if (f == 0.0 && kp >= 0.0 && fp == 0.0 || f == 0.0 && kp >= 0.0 && fp > 0.0) {
			// Loading with damage	
			curSDAMAGE = ((DamageMaterials) mat).getDamageS(curEQVStrain);
			curTDamage = ((DamageMaterials) mat).getDamageT(curEQVStrain);
		} else if (f <= 0.0 && kp == 0.0 && fp < 0.0) {
			// Unloading
			cv.put("IS_LOADING", new Boolean(false));
			curSDAMAGE = prevSDAMAGE;
			curTDamage = 0.0;
		} else if (f <= 0.0 && kp == 0.0 && fp > 0.0 &&  kcur != k0) {
			// Reloading
			cv.put("IS_LOADING", new Boolean(true));
			curSDAMAGE = prevSDAMAGE;
			curTDamage = 0.0;
		} else {
			System.out.println("Tilt");
		}

		cv.put(ScalarDamageConstitutiveModel.FUNCTION, f);
		cv.put(ScalarDamageConstitutiveModel.SDAMAGE, curSDAMAGE);
		cv.put(ScalarDamageConstitutiveModel.TDAMAGE, curTDamage);
	}
	
	/**
	 * The method computes the unload law.
	 * @param eigenvalues strain eigenvalues.
	 * @param am analysis model.
	 * @param mat material.
	 * @param cv constitutive variables.
	 * @param previous constitutive variables.
	 */
	protected void unLoadLaw2(IVector eigenvalues, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		IVector curValues = (IVector) cv.get(SODamage.STRAIN_EIGENVALUES);
		IVector prevValues = (IVector) previous.get(SODamage.STRAIN_EIGENVALUES);

		double evCur = 0.0;
		for (int i = 0; i < curValues.getSize(); i++) {
			double aux = curValues.getElement(i);
			if (aux > 0.0) {
				if (evCur < aux) {
					evCur = aux;
				}
			}
		}

		double evPrev = 0.0;
		for (int i = 0; i < prevValues.getSize(); i++) {
			double aux = prevValues.getElement(i);
			if (aux > 0.0) {
				if (evPrev < aux) {
					evPrev = aux;
				}
			}
		}

		double curEQVStrain = (Double) cv.get(ScalarDamageConstitutiveModel.EQUIVALENT_STRAIN);
		double auxSecant = 0.0;
		double auxTan = 0.0;
		auxSecant = ((DamageMaterials) mat).getDamageS(curEQVStrain);
		auxTan = ((DamageMaterials) mat).getDamageT(curEQVStrain);

		double prevSDAMAGE = (Double) previous.get(ScalarDamageConstitutiveModel.SDAMAGE);
		double maxStrain = (Double) previous.get(ScalarDamageConstitutiveModel.STRAIN_MAX);

		double k0 = ((DamageMaterials) mat).getMaterialValues(DamageMaterials.F_T) / ((DamageMaterials) mat).getMaterialValues(DamageMaterials.E0);
		double k = 0.0;
		if (evCur > k0) {
			k = maxStrain;
		} else {
			k = k0;
		}

		double f = evCur - k;
		// double fp = f - ((Double)
		// previous.get(ScalarDamageConstitutiveModel.FUNCTION));
		double kp = evCur - k;

		cv.put("IS_LOADING", new Boolean(true));
		if (f <= 0.0 && k == k0) {
			// Elastic behavior
			auxSecant = 0.0;
			auxTan = 0.0;
		} else if (f > 0.0 && kp > 0.0) {
			// Loading with damage	
			auxSecant = ((DamageMaterials) mat).getDamageS(curEQVStrain);
			auxTan = ((DamageMaterials) mat).getDamageT(curEQVStrain);
		} else if (f <= 0.0 && kp <= 0.0) {
			// Unloading
			cv.put("IS_LOADING", new Boolean(false));
			auxSecant = prevSDAMAGE;
			auxTan = 0.0;
		} else if (f > 0.0 && kp <= 0.0) {
			// Reloading
			cv.put("IS_LOADING", new Boolean(false));
			auxSecant = prevSDAMAGE;
			auxTan = 0.0;
		}

		cv.put(ScalarDamageConstitutiveModel.SDAMAGE, auxSecant);
		cv.put(ScalarDamageConstitutiveModel.TDAMAGE, auxTan);
	}

	/**
	 * The method computes the unload law.
	 * @param eigenvalues strain eigenvalues.
	 * @param am analysis model.
	 * @param mat material.
	 * @param cv constitutive variables.
	 * @param previous constitutive variables.
	 */
	protected void unLoadLaw1(IVector eigenvalues, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		IVector curValues = (IVector) cv.get(SODamage.STRAIN_EIGENVALUES);
		IVector prevValues = (IVector) previous.get(SODamage.STRAIN_EIGENVALUES);

		double evCur = 0.0;
		for (int i = 0; i < curValues.getSize(); i++) {
			double aux = curValues.getElement(i);
			if (aux > 0.0) {
				if (evCur < aux) {
					evCur = aux;
				}
			}
		}

		double evPrev = 0.0;
		for (int i = 0; i < prevValues.getSize(); i++) {
			double aux = prevValues.getElement(i);
			if (aux > 0.0) {
				if (evPrev < aux) {
					evPrev = aux;
				}
			}
		}

		double curEQVStrain = (Double) cv.get(ScalarDamageConstitutiveModel.EQUIVALENT_STRAIN);
		double auxSecant = 0.0;
		double auxTan = 0.0;
		auxSecant = ((DamageMaterials) mat).getDamageS(curEQVStrain);
		auxTan = ((DamageMaterials) mat).getDamageT(curEQVStrain);

		double prevSDAMAGE = (Double) previous.get(ScalarDamageConstitutiveModel.SDAMAGE);

		cv.put("IS_LOADING", new Boolean(true));
		if (evCur < evPrev) {
			// unloading
			auxSecant = prevSDAMAGE;
			auxTan = 0.0;
			cv.put("IS_LOADING", new Boolean(false));
		} else {
			// reloading test
			if (((Double) cv.get(ScalarDamageConstitutiveModel.STRAIN_MAX)) > evCur && evCur >= evPrev) {
				cv.put("IS_LOADING", new Boolean(false));
				auxSecant = prevSDAMAGE;
				auxTan = 0.0;
			}
		}

		cv.put(ScalarDamageConstitutiveModel.SDAMAGE, auxSecant);
		cv.put(ScalarDamageConstitutiveModel.TDAMAGE, auxTan);
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfPreviousVariables() {
		return 6;
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfVariables() {
		return 6;
	}

	/** {@inheritDoc} */
	@Override
	public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
		int nIV = am.getNumberOfInternalVariables();

		cv.put("IS_LOADING", new Boolean(true));

		previous.put(ScalarDamageConstitutiveModel.STRAIN_EIGENVALUES, new IVector(nIV));
		previous.put(ScalarDamageConstitutiveModel.LOCAL_STRAINS, new IVector(nIV));
		previous.put(ScalarDamageConstitutiveModel.EQUIVALENT_STRAIN, new Double(0.0));
		previous.put(ScalarDamageConstitutiveModel.TRANSFORMATION_MATRIX, new IMatrix(nIV, nIV));
		previous.put(ScalarDamageConstitutiveModel.IS_DAMAGE, new Boolean(false));

		IMatrix e1 = new IMatrix(3, 3);
		e1.setZero();
		previous.put(ScalarDamageConstitutiveModel.SDAMAGE, ((DamageMaterials) mat).getDamageS(0.0));
		previous.put(ScalarDamageConstitutiveModel.TDAMAGE, ((DamageMaterials) mat).getDamageT(0.0));

		double k0 = ((DamageMaterials) mat).getMaterialValues(DamageMaterials.F_T) / ((DamageMaterials) mat).getMaterialValues(DamageMaterials.E0);
		
		previous.put(ScalarDamageConstitutiveModel.FUNCTION, new Double(0.0));
		previous.put(ScalarDamageConstitutiveModel.KAPPA, k0);

		cv.put(ScalarDamageConstitutiveModel.TRANSFORMATION_MATRIX, new IMatrix(nIV, nIV));
		cv.put(ScalarDamageConstitutiveModel.STRAIN_EIGENVALUES, new IVector(nIV));
		cv.put(ScalarDamageConstitutiveModel.LOCAL_STRAINS, new IVector(nIV));
		cv.put(ScalarDamageConstitutiveModel.EQUIVALENT_STRAIN, new Double(0.0));
		cv.put(ScalarDamageConstitutiveModel.SDAMAGE, new Double(0.0));
		cv.put(ScalarDamageConstitutiveModel.TDAMAGE, new Double(0.0));
		cv.put(ScalarDamageConstitutiveModel.IS_DAMAGE, new Boolean(false));

		cv.put(ScalarDamageConstitutiveModel.FUNCTION, new Double(0.0));
		cv.put(ScalarDamageConstitutiveModel.KAPPA, k0);
	}

	/** {@inheritDoc} */
	@Override
	public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
		previous.put(ScalarDamageConstitutiveModel.STRAIN_EIGENVALUES, cv.get(ScalarDamageConstitutiveModel.STRAIN_EIGENVALUES));
		previous.put(ScalarDamageConstitutiveModel.TRANSFORMATION_MATRIX, cv.get(ScalarDamageConstitutiveModel.TRANSFORMATION_MATRIX));
		previous.put(ScalarDamageConstitutiveModel.EQUIVALENT_STRAIN, cv.get(ScalarDamageConstitutiveModel.EQUIVALENT_STRAIN));
		previous.put(ScalarDamageConstitutiveModel.SDAMAGE, cv.get(ScalarDamageConstitutiveModel.SDAMAGE));
		previous.put(ScalarDamageConstitutiveModel.TDAMAGE, cv.get(ScalarDamageConstitutiveModel.TDAMAGE));
		previous.put(ScalarDamageConstitutiveModel.IS_DAMAGE, cv.get(ScalarDamageConstitutiveModel.IS_DAMAGE));
		previous.put(ScalarDamageConstitutiveModel.FUNCTION, cv.get(ScalarDamageConstitutiveModel.FUNCTION));
		previous.put(ScalarDamageConstitutiveModel.KAPPA, cv.get(ScalarDamageConstitutiveModel.KAPPA));
		previous.put(ScalarDamageConstitutiveModel.LOCAL_STRAINS, cv.get(ScalarDamageConstitutiveModel.LOCAL_STRAINS));
	}

	/**
	 * Checks the AnalysisModel and Material of the constitutiveModel owner, and
	 * throws the exception, if necessary.
	 * @param am The AnalysisModel to check.
	 * @param mat The Material to check.
	 * @throws Exception An Exception can be thrown
	 */
	public void check(AnalysisModel am, Material mat) throws Exception {
		try {
			this.check(am);
			this.check(mat);
		} catch (AnalysisModelNotValid e) {
			e.printStackTrace();
			// System.exit(0);
			throw new Exception("Error AnalysisModelNotValid: " + e.getLocalizedMessage());
		} catch (MaterialNotValid e) {
			e.printStackTrace();
			// System.exit(0);
			throw new Exception("Error AnalysisModelNotValid: " + e.getLocalizedMessage());
		}
	}

	/** {@inheritDoc} */
	@Override
	public void check(AnalysisModel am) throws AnalysisModelNotValid {
		if (!(this.isCombinable(am))) {
			throw new AnalysisModelNotValid(this.getLabel() + " and " + am.getLabel());
		}
	}

	/** {@inheritDoc} */
	@Override
	public void check(Material mat) throws MaterialNotValid {
		if (!(mat instanceof DamageMaterials)) {
			throw new MaterialNotValid(this.getLabel() + " and " + mat.getClass());
		}
	}

	/** {@inheritDoc} */
	@Override
	public boolean isCombinable(AnalysisModel am) {
		if (am instanceof PlaneStrain || am instanceof PlaneStress || am instanceof Axisymmetric) {
			return true;
		}
		return true;
	}

}
