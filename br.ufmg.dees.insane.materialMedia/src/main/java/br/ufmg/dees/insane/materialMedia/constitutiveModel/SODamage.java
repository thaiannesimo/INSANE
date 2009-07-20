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
import br.ufmg.dees.insane.materialMedia.material.DamageMaterials;
import br.ufmg.dees.insane.materialMedia.material.FractureMechanicsBasedMaterials;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 * This class represents a damage constitutive model.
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
		
		dSL.add(delta);
		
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
		
	//	if (!((Boolean) previous.get(ScalarDamageConstitutiveModel.IS_DAMAGE)).booleanValue()) {
			IVector eigenvalues = am.getPrincipalValues(e);
			cv.put(ScalarDamageConstitutiveModel.STRAIN_EIGENVALUES, eigenvalues);
			
			IMatrix transMatrix = am.getStrainTransformationMatrix(am.getPrincipalDirection(e));
			cv.put(ScalarDamageConstitutiveModel.TRANSFORMATION_MATRIX, transMatrix);
			
			this.getEquivalentStrain().setVariables(cv);
			double eqvStrain = this.getEquivalentStrain().getEquivalentStrain();
			cv.put(ScalarDamageConstitutiveModel.EQUIVALENT_STRAIN, eqvStrain);
			
			double et = ((DamageMaterials) mat).getMaterialValues(DamageMaterials.F_T) / ((DamageMaterials) mat).getMaterialValues(DamageMaterials.E0);
			if (Math.abs(et) - Math.abs(eqvStrain) < ScalarDamageConstitutiveModel.ZERO) {
				cv.put(ScalarDamageConstitutiveModel.IS_DAMAGE, new Boolean(true));
				previous.put(ScalarDamageConstitutiveModel.TRANSFORMATION_MATRIX, transMatrix);
			}

//		} else {
//			cv.put(ScalarDamageConstitutiveModel.TRANSFORMATION_MATRIX, previous.get(ScalarDamageConstitutiveModel.TRANSFORMATION_MATRIX));
//			
//			IVector eigenvalues = am.getPrincipalValues(e);
//			cv.put(ScalarDamageConstitutiveModel.STRAIN_EIGENVALUES, eigenvalues);
//			
//			this.getEquivalentStrain().setVariables(cv);
//			double eqvStrain = this.getEquivalentStrain().getEquivalentStrain();
//			cv.put(ScalarDamageConstitutiveModel.EQUIVALENT_STRAIN, eqvStrain);
//			
//		}
//		
		double preMaxEQVS = (Double) previous.get(ScalarDamageConstitutiveModel.EQUIVALENT_STRAIN_MAX);
		double curEQVS = (Double) cv.get(ScalarDamageConstitutiveModel.EQUIVALENT_STRAIN);

		if (preMaxEQVS <= curEQVS) {
			cv.put(ScalarDamageConstitutiveModel.EQUIVALENT_STRAIN_MAX, curEQVS);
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
		double curEQVStrain = (Double) cv.get(ScalarDamageConstitutiveModel.EQUIVALENT_STRAIN);
		double curSDAMAGE = (Double) cv.get(ScalarDamageConstitutiveModel.SDAMAGE);
		//double curTDAMAGE = (Double) cv.get(ScalarDamageConstitutiveModel.TDAMAGE);
		
		double prevEQVStrain = (Double) previous.get(ScalarDamageConstitutiveModel.EQUIVALENT_STRAIN);
		double prevSDAMAGE = (Double) previous.get(ScalarDamageConstitutiveModel.SDAMAGE);
		double prevTDAMAGE = (Double) previous.get(ScalarDamageConstitutiveModel.TDAMAGE);
		
		double maxEQVStrain = (Double) cv.get(ScalarDamageConstitutiveModel.EQUIVALENT_STRAIN_MAX);
		
		double e0 = mat.getMaterialValues(FractureMechanicsBasedMaterials.E0);
		double auxSecant = ((DamageMaterials)mat).getDamageS(curEQVStrain);
		double auxTan = ((DamageMaterials)mat).getDamageT(curEQVStrain);
		
		double f = curEQVStrain- maxEQVStrain;
		double fp = f - ((Double) previous.get(ScalarDamageConstitutiveModel.FUNCTION));
		double kp = maxEQVStrain - ((Double) previous.get(ScalarDamageConstitutiveModel.EQUIVALENT_STRAIN_MAX));
		
		
//		if(kp==0.0 && fp<ScalarDamageConstitutiveModel.ZERO && f<ScalarDamageConstitutiveModel.ZERO){
//			auxSecant = ((DamageMaterials)mat).getDamageS(curEQVStrain);
//			auxTan = ((DamageMaterials)mat).getDamageT(curEQVStrain);
//		}
//		
		if(kp<ScalarDamageConstitutiveModel.ZERO && fp<ScalarDamageConstitutiveModel.ZERO){
			auxSecant = prevSDAMAGE;
			auxTan = prevTDAMAGE;
		}
		
		
		
		
		
		
		
		
		
		
		
		
		
//		double evCur = eigenvalues.getElement(0);
//		for(int i = 0;i< eigenvalues.getSize();i++){
//			double aux = eigenvalues.getElement(i);
//			if(evCur<aux){
//				evCur = aux;
//			}
//		}
//		
//		double evPrev = ((IVector)previous.get(ScalarDamageConstitutiveModel.STRAIN_EIGENVALUES)).getElement(0);
//		for(int i = 0;i< ((IVector)previous.get(ScalarDamageConstitutiveModel.STRAIN_EIGENVALUES)).getSize();i++){
//			double aux = ((IVector)previous.get(ScalarDamageConstitutiveModel.STRAIN_EIGENVALUES)).getElement(i);
//			if(evPrev<aux){
//				evPrev = aux;
//			}
//		}
//		
//		
//		//Descarregamento.
//		if(Math.abs(evCur)-Math.abs(evPrev) < ScalarDamageConstitutiveModel.ZERO){
//			auxSecant = prevSDAMAGE;
//			auxTan = prevTDAMAGE;
//		} 
//		
//		//Recarregamento.
//		else {
//			
//			double eCur = e0*(1.0-curSDAMAGE);
//			double ePrev = e0*(1.0-prevSDAMAGE);
//			
////			if (Math.abs(eCur - ePrev) < SmearedCrackingConstitutiveModel.ZERO) {
////				eCur = ePrev;
////			}
//			if((eCur - ePrev) < SmearedCrackingConstitutiveModel.ZERO && curSDAMAGE > 0.0){
//				auxSecant = prevSDAMAGE;
//				auxTan = prevTDAMAGE;
//			}
//			
//		}
		
		
		
		
		
//		if(Math.abs(curEQVStrain)-Math.abs(prevEQVStrain) < ScalarDamageConstitutiveModel.ZERO){
//			auxSecant = prevSDAMAGE;
//			auxTan = prevTDAMAGE;
//		} 
//		else {
//			
//			double eCur = e0*(1.0-curSDAMAGE);
//			double ePrev = e0*(prevSDAMAGE);
//			
//			if (Math.abs(eCur - ePrev) <= SmearedCrackingConstitutiveModel.ZERO && curSDAMAGE!=0.0 && eCur != ePrev) {
//				auxSecant = prevSDAMAGE;
//			}
//			if(eCur - ePrev > SmearedCrackingConstitutiveModel.ZERO && curSDAMAGE > 0.0){
//				auxSecant = prevSDAMAGE;
//				auxTan = prevTDAMAGE;
//			}
//			
//		}
		
		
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

		previous.put(ScalarDamageConstitutiveModel.STRAIN_EIGENVALUES, new IVector(nIV));
		previous.put(ScalarDamageConstitutiveModel.EQUIVALENT_STRAIN, new Double(0.0));
		previous.put(ScalarDamageConstitutiveModel.EQUIVALENT_STRAIN_MAX, new Double(0.0));
		previous.put(ScalarDamageConstitutiveModel.TRANSFORMATION_MATRIX, new IMatrix(nIV, nIV));
		previous.put(ScalarDamageConstitutiveModel.IS_DAMAGE, new Boolean(false));

		IMatrix e1 = new IMatrix(3, 3);
		e1.setZero();
		previous.put(ScalarDamageConstitutiveModel.SDAMAGE, ((DamageMaterials)mat).getDamageS(0.0));
		previous.put(ScalarDamageConstitutiveModel.TDAMAGE, ((DamageMaterials)mat).getDamageT(0.0));
		
		previous.put(ScalarDamageConstitutiveModel.FUNCTION, new Double(0.0));

		cv.put(ScalarDamageConstitutiveModel.TRANSFORMATION_MATRIX, new IMatrix(nIV, nIV));
		cv.put(ScalarDamageConstitutiveModel.STRAIN_EIGENVALUES, new IVector(nIV));
		cv.put(ScalarDamageConstitutiveModel.EQUIVALENT_STRAIN, new Double(0.0));
		cv.put(ScalarDamageConstitutiveModel.EQUIVALENT_STRAIN_MAX, new Double(0.0));
		cv.put(ScalarDamageConstitutiveModel.SDAMAGE, new Double(0.0));
		cv.put(ScalarDamageConstitutiveModel.TDAMAGE, new Double(0.0));
		cv.put(ScalarDamageConstitutiveModel.IS_DAMAGE, new Boolean(false));
		
		cv.put(ScalarDamageConstitutiveModel.FUNCTION, new Double(0.0));
	}

	/** {@inheritDoc} */
	@Override
	public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
		previous.put(ScalarDamageConstitutiveModel.STRAIN_EIGENVALUES, cv.get(ScalarDamageConstitutiveModel.STRAIN_EIGENVALUES));
		previous.put(ScalarDamageConstitutiveModel.TRANSFORMATION_MATRIX, cv.get(ScalarDamageConstitutiveModel.TRANSFORMATION_MATRIX));
		previous.put(ScalarDamageConstitutiveModel.EQUIVALENT_STRAIN, cv.get(ScalarDamageConstitutiveModel.EQUIVALENT_STRAIN));
		previous.put(ScalarDamageConstitutiveModel.EQUIVALENT_STRAIN_MAX, cv.get(ScalarDamageConstitutiveModel.EQUIVALENT_STRAIN_MAX));
		previous.put(ScalarDamageConstitutiveModel.SDAMAGE, cv.get(ScalarDamageConstitutiveModel.SDAMAGE));
		previous.put(ScalarDamageConstitutiveModel.TDAMAGE, cv.get(ScalarDamageConstitutiveModel.TDAMAGE));
		previous.put(ScalarDamageConstitutiveModel.IS_DAMAGE, cv.get(ScalarDamageConstitutiveModel.IS_DAMAGE));
		previous.put(ScalarDamageConstitutiveModel.FUNCTION, cv.get(ScalarDamageConstitutiveModel.FUNCTION));
		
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
