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
import br.ufmg.dees.insane.materialMedia.material.DamageMaterials;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 * This class represents a seared constitutive model.
 * @author Samuel Silva Penna
 * @since 12/06/2008
 */
public abstract class SODamage extends ScalarDamageConstitutiveModel implements Serializable {

	private static final long serialVersionUID = 1L;

	/** {@inheritDoc} */
	@Override
	public String getLabel() {
		return "SODamage";
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix mountCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		IMatrix dSL = this.getConstitutiveMatrix(am, mat, cv);
		IMatrix delta = this.getTangentMatrix(am, mat, cv);
		
		delta.add(delta);
		
		// the strains transformation matrix
		IMatrix te = (IMatrix) cv.get(ScalarDamageConstitutiveModel.TRANSFORMATION_MATRIX);

		IMatrix tet = new IMatrix(te);
		tet.transpose();

		// Operation local to global
		tet.mul(dSL);
		tet.mul(te);

		return tet;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix mountCs(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		// Local secant matrix
		IMatrix dSL = this.getConstitutiveMatrix(am, mat, cv);
		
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
		cv.put(ScalarDamageConstitutiveModel.MATERIAL, mat);
		cv.put(ScalarDamageConstitutiveModel.ANALYSIS_MODEL, am);
		this.getEquivalentStrain().setCm(this);
		
		if (!((Boolean) previous.get(ScalarDamageConstitutiveModel.IS_DAMAGE)).booleanValue()) {
			IVector eigenvalues = am.getPrincipalValues(e);
			cv.put(ScalarDamageConstitutiveModel.STRAIN_EIGENVALUES, eigenvalues);
			
			IMatrix transMatrix = am.getStrainTransformationMatrix(am.getPrincipalDirection(e));
			cv.put(ScalarDamageConstitutiveModel.TRANSFORMATION_MATRIX, transMatrix);
			
			double eqvStrain = this.getEquivalentStrain(eigenvalues);
			cv.put(ScalarDamageConstitutiveModel.EQUIVALENT_STRAIN, eqvStrain);
			
			double et = ((DamageMaterials) mat).getMaterialValues(DamageMaterials.F_T) / ((DamageMaterials) mat).getMaterialValues(DamageMaterials.E0);
			if (Math.abs(et) - Math.abs(eqvStrain) < ScalarDamageConstitutiveModel.ZERO) {
				cv.put(ScalarDamageConstitutiveModel.IS_DAMAGE, new Boolean(true));
				previous.put(ScalarDamageConstitutiveModel.TRANSFORMATION_MATRIX, transMatrix);
			}

		} else {
			cv.put(ScalarDamageConstitutiveModel.TRANSFORMATION_MATRIX, previous.get(ScalarDamageConstitutiveModel.TRANSFORMATION_MATRIX));
			IVector localStrain;
			if (Math.abs(am.getPrincipalDirection(e)) < ScalarDamageConstitutiveModel.ZERO) {
				localStrain = am.getPrincipalValues(e);
			} else {
				localStrain = ((IMatrix) cv.get(ScalarDamageConstitutiveModel.TRANSFORMATION_MATRIX)).mul(e);
			}

			double eqvStrain = this.getEquivalentStrain(localStrain);
			cv.put(ScalarDamageConstitutiveModel.EQUIVALENT_STRAIN, eqvStrain);
			cv.put(ScalarDamageConstitutiveModel.STRAIN_EIGENVALUES, localStrain);
		}
		
		double preEQVS = (Double) previous.get(ScalarDamageConstitutiveModel.EQUIVALENT_STRAIN_MAX);
		double curEQVS = (Double) cv.get(ScalarDamageConstitutiveModel.EQUIVALENT_STRAIN_MAX);

		if (preEQVS < curEQVS) {
			previous.put(ScalarDamageConstitutiveModel.EQUIVALENT_STRAIN_MAX, curEQVS);
		}

		this.unLoadLaw((IVector) cv.get(ScalarDamageConstitutiveModel.STRAIN_EIGENVALUES), am, mat, cv, previous);

		IMatrix dCS = mountCs(am, mat, cv);
		IVector res = dCS.mul(e);

		return res;
	}
	
	/**
	 * @param eigenvalues eigenvalues.
	 * @return Mazar's equivalente strain
	 */
	public double getEquivalentStrain(IVector eigenvalues) {
		
		double es = 0.0;
		for (int i = 0; i < eigenvalues.getSize(); i++) {
			double aux = eigenvalues.getElement(i);
			if (aux > 0) {
				aux = Math.pow(eigenvalues.getElement(i), 2);
			} else {
				aux = 0.0;
			}
			es += aux;
		}
		es = Math.sqrt(es);

		return es;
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
//		double previousEQVStrain = (Double) previous.get(ScalarDamageConstitutiveModel.EQUIVALENT_STRAIN);
//		double previousSDAMAGE = (Double) previous.get(ScalarDamageConstitutiveModel.SDAMAGE);
//		double previousTDAMAGE = (Double) previous.get(ScalarDamageConstitutiveModel.TDAMAGE);
//		
//		IMatrix eqvsMatrix = new IMatrix(new double[3][3]);
//		eqvsMatrix.setZero();
//		eqvsMatrix.setElement(0, 0, ((Double) cv.get(ScalarDamageConstitutiveModel.EQUIVALENT_STRAIN)).doubleValue());
//
//		// matrix containing the secant material's properties
//		IMatrix matPs = mat.getPs();
//		cv.put(ScalarDamageConstitutiveModel.MAT_CS, matPs);
//
//		// matrix containing the tangent material's properties
//		IMatrix matPt = mat.getPt(eqvsMatrix);
//		cv.put(ScalarDamageConstitutiveModel.MAT_CT, matPt);
//
//		double aux1Secant = matPs.getElement(0, 0);
//
//		double aux1Tan = matPt.getElement(0, 0);
//
//		if (Math.abs(eqvsMatrix.getElement(0, 0)) - Math.abs(previousEQVStrain) < ScalarDamageConstitutiveModel.ZERO) {
//			aux1Secant = previousMatPs.getElement(0, 0);
//			aux1Tan = previousMatPs.getElement(0, 0);
//		} else {
//			double dam = matPs.getElement(0, 0) / mat.getMaterialValues(FractureMechanicsBasedMaterials.E0);
//			double eCur = matPs.getElement(0, 0);
//			double ePre = previousMatPs.getElement(0, 0);
//			if (Math.abs(eCur - ePre) <= ScalarDamageConstitutiveModel.ZERO) {
//				eCur = ePre;
//			}
//			if ((eCur - ePre) > ScalarDamageConstitutiveModel.ZERO && dam > ScalarDamageConstitutiveModel.ZERO) {
//				aux1Secant = ePre;
//				aux1Tan = ePre;
//			}
//		}
//
//		double e0 = mat.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
//		double bth = mat.getMaterialValues(FractureMechanicsBasedMaterials.BTH).doubleValue();
//		double v = mat.getMaterialValues(FractureMechanicsBasedMaterials.POISSON).doubleValue();
//		double g0 = e0 / (2.0 * (1.0 + v));
//
//		double e1s = aux1Secant;
//		double g12s = (e0 * e1s * e0) / (e0 * e1s + e0 * e0 + 2.0 * v * e1s * e0);
//
//		if (g12s < bth * g0) {
//			g12s = bth * g0;
//		}
//
//		matPs.setElement(0, 0, aux1Secant);
//		matPs.setElement(3, 3, g12s);
//		cv.put(ScalarDamageConstitutiveModel.MAT_CS, matPs);
//
//		matPt.setElement(0, 0, aux1Tan);
//		matPt.setElement(3, 3, 0.0);
//		cv.put(ScalarDamageConstitutiveModel.MAT_CT, matPt);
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
		// if (!(mat instanceof FractureMechanicsBasedMaterials)) {
		// throw new MaterialNotValid(this.getLabel() + " and " +
		// mat.getClass());
		// }
	}

	/** {@inheritDoc} */
	@Override
	public boolean isCombinable(AnalysisModel am) {
		// if (am instanceof PlaneStrain || am instanceof PlaneStress || am
		// instanceof Axisymmetric) {
		// return true;
		// }
		return true;
	}

	/** {@inheritDoc} */
	@Override
	public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
		int nIV = am.getNumberOfInternalVariables();

		previous.put(ScalarDamageConstitutiveModel.STRAIN_EIGENVALUES, new IVector(nIV));
		previous.put(ScalarDamageConstitutiveModel.EQUIVALENT_STRAIN, new Double(0.0));
		previous.put(ScalarDamageConstitutiveModel.TRANSFORMATION_MATRIX, new IMatrix(nIV, nIV));
		previous.put(ScalarDamageConstitutiveModel.IS_DAMAGE, new Boolean(false));

		IMatrix e1 = new IMatrix(3, 3);
		e1.setZero();
		previous.put(ScalarDamageConstitutiveModel.SDAMAGE, mat.getPs(e1));
		previous.put(ScalarDamageConstitutiveModel.TDAMAGE, mat.getPs(e1));

		cv.put(ScalarDamageConstitutiveModel.TRANSFORMATION_MATRIX, new IMatrix(nIV, nIV));
		cv.put(ScalarDamageConstitutiveModel.STRAIN_EIGENVALUES, new IVector(nIV));
		cv.put(ScalarDamageConstitutiveModel.EQUIVALENT_STRAIN, new Double(0.0));
		cv.put(ScalarDamageConstitutiveModel.SDAMAGE, new Double(0.0));
		cv.put(ScalarDamageConstitutiveModel.TDAMAGE, new Double(0.0));
		cv.put(ScalarDamageConstitutiveModel.IS_DAMAGE, new Boolean(false));
		
		cv.put(ScalarDamageConstitutiveModel.MATERIAL, null);
		cv.put(ScalarDamageConstitutiveModel.ANALYSIS_MODEL, null);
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
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfPreviousVariables() {
		return 5;
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfVariables() {
		return 5;
	}

	

}
