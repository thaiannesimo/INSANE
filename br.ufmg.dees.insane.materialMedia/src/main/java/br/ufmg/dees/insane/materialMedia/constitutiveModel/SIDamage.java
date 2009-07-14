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
import br.ufmg.dees.insane.materialMedia.material.FractureMechanicsBasedMaterials;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 * This class represents a seared constitutive model.
 * @author Samuel Silva Penna
 * @since 12/06/2008
 */
public class SIDamage extends ScalarDamageConstitutiveModel implements Serializable {

	private static final long serialVersionUID = 1L;

	/** The transformation matrix. */
	public static final String TRANSFORMATION_MATRIX = "TRANSFORMATION_MATRIX";

	/** The strain eigenvalues matrix. */
	public static final String STRAIN_EIGENVALUES = "STRAIN_EIGENVALUES";

	/** The strain eigenvalues matrix. */
	public static final String EQUIVALENT_STRAIN = "EQUIVALENT_STRAIN";

	/** The strain eigenvalues matrix. */
	public static final String STRESS_EIGENVALUES = "STRESS_EIGENVALUES";

	/** The strains matrix. */
	public static final String STRAINS = "STRAINS";

	/** The stresses matrix. */
	public static final String STRESSES = "STRESSES";

	/** The first damage variable. */
	public static final String W1 = "W1";

	/** The second damage variable. */
	public static final String W2 = "W2";

	/** The secant material properties. */
	public static final String MAT_CS = "MAT_CS";

	/** The tangent material properties. */
	public static final String MAT_CT = "MAT_CT";

	public static final double ZERO = 0.000000001;

	public static final String IS_DAMAGE = "IS_DAMAGE";

	/** Constructs this Constitutive Model. */
	public SIDamage() {

	}

	/** {@inheritDoc} */
	@Override
	public String getLabel() {
		return "SIDamage";
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix mountC(AnalysisModel am, Material mat, HashMap<Object, Object> mp) throws Exception {
		this.check(am, mat);
		IMatrix ds = am.getDualInternalVariablesOperator(mat.getPs());
		return ds;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix mountCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		IMatrix dS = mountCs(am, mat, cv);
		return dS;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix mountCs(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		// Local secant matrix
		// matrix containing the secant material's properties
		IMatrix matPs = (IMatrix) cv.get(SIDamage.MAT_CS);
		IMatrix dSL = am.getDualInternalVariablesOperator(matPs);
		double w = matPs.getElement(0, 3);
		// the strains transformation matrix
		IMatrix te = (IMatrix) cv.get(SmearedCrackingConstitutiveModel.TRANSFORMATION_MATRIX);

		IMatrix tet = new IMatrix(te);
		tet.transpose();

		dSL.scale((1 - w));
		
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

		if (!((Boolean) previous.get(SIDamage.IS_DAMAGE)).booleanValue()) {

			IVector eigenvalues = am.getPrincipalValues(e);
			IMatrix transMatrix = am.getStrainTransformationMatrix(am.getPrincipalDirection(e));

			double eqvStrain = this.getEquivalentStrain(eigenvalues);

			cv.put(SIDamage.STRAIN_EIGENVALUES, eigenvalues);
			cv.put(SIDamage.EQUIVALENT_STRAIN, eqvStrain);
			cv.put(SIDamage.TRANSFORMATION_MATRIX, transMatrix);

			double et = ((DamageMaterials) mat).getMaterialValues(DamageMaterials.F_T) / ((DamageMaterials) mat).getMaterialValues(DamageMaterials.E0);

			if (Math.abs(et) - Math.abs(eqvStrain) < SIDamage.ZERO) {
				cv.put(SIDamage.IS_DAMAGE, new Boolean(true));
				previous.put(SIDamage.TRANSFORMATION_MATRIX, transMatrix);
			}

		} else {
			cv.put(SIDamage.TRANSFORMATION_MATRIX, previous.get(SIDamage.TRANSFORMATION_MATRIX));
			IVector localStrain;
			if (Math.abs(am.getPrincipalDirection(e)) < SIDamage.ZERO) {
				localStrain = am.getPrincipalValues(e);
			} else {
				localStrain = ((IMatrix) cv.get(SIDamage.TRANSFORMATION_MATRIX)).mul(e);
			}

			double eqvStrain = this.getEquivalentStrain(localStrain);
			cv.put(SIDamage.EQUIVALENT_STRAIN, eqvStrain);
			cv.put(SIDamage.STRAIN_EIGENVALUES, localStrain);
		}

		this.unLoadLaw((IVector) cv.get(SIDamage.STRAIN_EIGENVALUES), am, mat, cv, previous);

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
		double previousEQVStrain = (Double) previous.get(SIDamage.EQUIVALENT_STRAIN);
		IMatrix previousMatPs = (IMatrix) previous.get(SIDamage.MAT_CS);

		IMatrix eqvsMatrix = new IMatrix(new double[3][3]);
		eqvsMatrix.setZero();
		eqvsMatrix.setElement(0, 0, ((Double) cv.get(SIDamage.EQUIVALENT_STRAIN)).doubleValue());

		// matrix containing the secant material's properties
		IMatrix matPs = mat.getPs(eqvsMatrix);
		cv.put(SIDamage.MAT_CS, matPs);

		// matrix containing the tangent material's properties
		IMatrix matPt = mat.getPt(eqvsMatrix);
		cv.put(SIDamage.MAT_CT, matPt);

		double aux1Secant = matPs.getElement(0, 0);

		double aux1Tan = matPt.getElement(0, 0);

		if (Math.abs(eqvsMatrix.getElement(0, 0)) - Math.abs(previousEQVStrain) < SIDamage.ZERO) {
			aux1Secant = previousMatPs.getElement(0, 0);
			aux1Tan = previousMatPs.getElement(0, 0);
		} else {
			double dam = matPs.getElement(0, 0) / mat.getMaterialValues(FractureMechanicsBasedMaterials.E0);
			double eCur = matPs.getElement(0, 0);
			double ePre = previousMatPs.getElement(0, 0);
			if (Math.abs(eCur - ePre) <= SIDamage.ZERO) {
				eCur = ePre;
			}
			if ((eCur - ePre) > SIDamage.ZERO && dam > SIDamage.ZERO) {
				aux1Secant = ePre;
				aux1Tan = ePre;
			}
		}

		double e0 = mat.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
		double bth = mat.getMaterialValues(FractureMechanicsBasedMaterials.BTH).doubleValue();
		double v = mat.getMaterialValues(FractureMechanicsBasedMaterials.POISSON).doubleValue();
		double g0 = e0 / (2.0 * (1.0 + v));

		double e1s = aux1Secant;
		double g12s = (e0 * e1s * e0) / (e0 * e1s + e0 * e0 + 2.0 * v * e1s * e0);

		if (g12s < bth * g0) {
			g12s = bth * g0;
		}

		matPs.setElement(0, 0, aux1Secant);
		matPs.setElement(3, 3, g12s);
		cv.put(SIDamage.MAT_CS, matPs);

		matPt.setElement(0, 0, aux1Tan);
		matPt.setElement(3, 3, 0.0);
		cv.put(SIDamage.MAT_CT, matPt);

	}

	/**
	 * @param eigenvalues the vector containing the eigenvalues.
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
	 * @param eigenvalues a vector containing the eigenvalues.
	 * @return the eigenvalues in a diagonal matrix.
	 */
	protected IMatrix diagonalize(IVector eigenvalues) {
		IMatrix diag = new IMatrix(eigenvalues.getSize(), eigenvalues.getSize());
		diag.setZero();
		for (int i = 0; i < diag.getNumRow(); i++) {
			for (int j = 0; j < diag.getNumCol(); j++) {
				if (i == j) {
					diag.setElement(i, j, eigenvalues.getElement(i));
				}
			}
		}
		return diag;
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

		previous.put(SIDamage.STRAIN_EIGENVALUES, new IVector(nIV));
		previous.put(SIDamage.EQUIVALENT_STRAIN, new Double(0.0));
		previous.put(SIDamage.TRANSFORMATION_MATRIX, new IMatrix(nIV, nIV));
		previous.put(SIDamage.IS_DAMAGE, new Boolean(false));

		IMatrix e1 = new IMatrix(3, 3);
		e1.setZero();
		previous.put(SIDamage.MAT_CS, mat.getPs(e1));
		previous.put(SIDamage.MAT_CT, mat.getPs(e1));

		cv.put(SIDamage.TRANSFORMATION_MATRIX, new IMatrix(nIV, nIV));
		cv.put(SIDamage.STRAIN_EIGENVALUES, new IVector(nIV));
		cv.put(SIDamage.EQUIVALENT_STRAIN, new Double(0.0));
		cv.put(SIDamage.MAT_CS, mat.getPs(e1));
		cv.put(SIDamage.MAT_CT, mat.getPs(e1));
		cv.put(SIDamage.IS_DAMAGE, new Boolean(false));
	}

	/** {@inheritDoc} */
	@Override
	public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
		previous.put(SIDamage.STRAIN_EIGENVALUES, cv.get(SIDamage.STRAIN_EIGENVALUES));
		previous.put(SIDamage.TRANSFORMATION_MATRIX, cv.get(SIDamage.TRANSFORMATION_MATRIX));
		previous.put(SIDamage.EQUIVALENT_STRAIN, cv.get(SIDamage.EQUIVALENT_STRAIN));
		previous.put(SmearedCrackingConstitutiveModel.MAT_CS, cv.get(SIDamage.MAT_CS));
		previous.put(SmearedCrackingConstitutiveModel.MAT_CT, cv.get(SIDamage.MAT_CT));
		previous.put(SIDamage.IS_DAMAGE, cv.get(SIDamage.IS_DAMAGE));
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

	/** {@inheritDoc} */
	@Override
	public IMatrix getConstitutiveMatrix(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getTangentMatrix(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		// TODO Auto-generated method stub
		return null;
	}

}
