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
package br.ufmg.dees.insane.materialMedia.degeneration;

import java.util.HashMap;
import java.util.ListIterator;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.Micromorphic;
import br.ufmg.dees.insane.continuousPointModel.MicroplanePointMicropolar;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.MicroplaneConstModelMicropolar;
import br.ufmg.dees.insane.materialMedia.material.MicromorphicMaterial;
import br.ufmg.dees.insane.materialMedia.material.PolarMicroplaneDamage;
import br.ufmg.dees.insane.materialMedia.materialPoint.MaterialPoint;
import br.ufmg.dees.insane.materialMedia.materialPoint.MicroplaneMaterialPoint;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;

/**
 * @author Jamile Fuina
 * 28/08/2008
 */
public class MicroplaneDegenerationMicropolar extends MicroplaneDegeneration {

	private static final long serialVersionUID = 1L;

	/** It indicates if is the first iteration of first step of process incremental iterative.*/
	private int iterationFirst;	
	
	/** The secant constitutive modulus related with the translatory motions.*/
	public static final String EU_SECANT = "EU_SECANT";
	
	/** The secant constitutive modulus related with the micropolar rotations.*/
	public static final String EPHI_SECANT = "EPHI_SECANT";	
	
	/** 
	 * The constructor.
	 */
	public MicroplaneDegenerationMicropolar() {
		this.setMicroplaneCM(new MicroplaneConstModelMicropolar());	
		this.setMicroplanePM(new MicroplanePointMicropolar());
	}
	
	/** {@inheritDoc} */
	@Override
	public IVector mountDualInternalVariableVector(IVector v) throws Exception {
		IVector stress = new IVector(this.getRepresentation().getAnalysisModel().getNumberOfDualInternalVariables());
		IVector aux = new IVector(18);
		ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
		while (mps.hasNext()) {
			MicroplaneMaterialPoint mpt = (MicroplaneMaterialPoint) mps.next();			
			this.getMPInternalVariables(mpt.getLabel(), v);			
			this.damageMultiplier(mpt.getLabel());			
			mpt.getCm().mountDualInternalVariableVector(v, mpt.getContinuousPointModel(), mpt.getMaterial(), mpt.getConstitutiveVariablesMap(), mpt.getPreviousVariablesMap());
		}
		IVector aux2 =  this.getRepresentation().getAnalysisModel().expandVector(v);
		Tensor strain = ((Micromorphic) this.getRepresentation().getAnalysisModel()).getStressOrStrainTensor(aux2);
		Tensor curvature = ((Micromorphic) this.getRepresentation().getAnalysisModel()).getCoupleStressOrCurvaturesTensor(aux2);
		this.mountModulusSecant();
		Tensor sigma = ((Tensor) this.getRepresentation().getConstitutiveVariables().get(MicroplaneDegenerationMicropolar.EU_SECANT)).ijklDOTkl(strain);
		aux.setElement(0, sigma.getElement(0, 0));
		aux.setElement(1, sigma.getElement(0, 1));
		aux.setElement(2, sigma.getElement(0, 2));
		aux.setElement(3, sigma.getElement(1, 0));
		aux.setElement(4, sigma.getElement(1, 1));
		aux.setElement(5, sigma.getElement(1, 2));
		aux.setElement(6, sigma.getElement(2, 0));
		aux.setElement(7, sigma.getElement(2, 1));
		aux.setElement(8, sigma.getElement(2, 2));
		Tensor coupleStress = ((Tensor) this.getRepresentation().getConstitutiveVariables().get(MicroplaneDegenerationMicropolar.EPHI_SECANT)).ijklDOTkl(curvature);
		aux.setElement(9, coupleStress.getElement(0, 0) / this.getMaterialPoint(0).getMaterial().getMaterialValues(MicromorphicMaterial.LENGTH_TORSION));
		aux.setElement(10, coupleStress.getElement(0, 1) / this.getMaterialPoint(0).getMaterial().getMaterialValues(MicromorphicMaterial.LENGTH_BENDING));
		aux.setElement(11, coupleStress.getElement(0, 2) / this.getMaterialPoint(0).getMaterial().getMaterialValues(MicromorphicMaterial.LENGTH_BENDING));
		aux.setElement(12, coupleStress.getElement(1, 0) / this.getMaterialPoint(0).getMaterial().getMaterialValues(MicromorphicMaterial.LENGTH_BENDING));
		aux.setElement(13, coupleStress.getElement(1, 1) / this.getMaterialPoint(0).getMaterial().getMaterialValues(MicromorphicMaterial.LENGTH_TORSION));
		aux.setElement(14, coupleStress.getElement(1, 2) / this.getMaterialPoint(0).getMaterial().getMaterialValues(MicromorphicMaterial.LENGTH_BENDING));
		aux.setElement(15, coupleStress.getElement(2, 0) / this.getMaterialPoint(0).getMaterial().getMaterialValues(MicromorphicMaterial.LENGTH_BENDING));
		aux.setElement(16, coupleStress.getElement(2, 1) / this.getMaterialPoint(0).getMaterial().getMaterialValues(MicromorphicMaterial.LENGTH_BENDING));
		aux.setElement(17, coupleStress.getElement(2, 2) / this.getMaterialPoint(0).getMaterial().getMaterialValues(MicromorphicMaterial.LENGTH_TORSION));		
		stress =  this.getRepresentation().getAnalysisModel().reducedVector(aux);
		return stress;	
		}

	/** {@inheritDoc} */
	@Override
	public IMatrix mountC() throws Exception {
		Representation repr = this.getRepresentation();
		AnalysisModel am = repr.getAnalysisModel();
		return ((MicroplaneConstModelMicropolar) this.getMaterialPoint(0).getCm()).mountC(am, this.getMaterial(), null);
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix mountCt() throws Exception {	
		if (this.iterationFirst != 1) {
			IMatrix ct = new IMatrix(this.getRepresentation().getAnalysisModel().getNumberOfDualInternalVariables(), this.getRepresentation().getAnalysisModel().getNumberOfInternalVariables());
			ct.setZero();
			ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
			while (mps.hasNext()) {
				MicroplaneMaterialPoint mpt = (MicroplaneMaterialPoint) mps.next();
				IVector normal = mpt.getNormal();
				mpt.setConstitutiveVariables(MicroplaneConstModelMicropolar.NORMAL, normal);			
			}
			Tensor euTan = this.mountEuTangent();
			IMatrix euTanM = ((MicroplanePointMicropolar) this.getMaterialPoint(0).getContinuousPointModel()).toMatrix(euTan);
			Tensor ePhiTan = this.mountEPhiTangent();
			IMatrix ePhiTanM = ((MicroplanePointMicropolar) this.getMaterialPoint(0).getContinuousPointModel()).toMatrix(ePhiTan);
			IMatrix aux = new IMatrix(18, 18);
			aux.setZero();
			euTanM.copySubMatrix(0, 0, 9, 9, 0, 0, aux);
			ePhiTanM.copySubMatrix(0, 0, 9, 9, 9, 9, aux);
			ct = this.getRepresentation().getAnalysisModel().reducedDualInternalVariablesOperator(aux);
			return ct;
		} else {
			this.iterationFirst = 0;
			return this.mountC();
		}

	}
	
	/** 
	 * Mounts the tangent constitutive modulus related with the translatory motions (stress x strain).
	 * @return The tangent constitutive modulus related with the translatory motions.
	 * @throws Exception (Added by Luciana, 08/07/07, in order to not break the execution when runned
	 * by web Service - substitution of system.exit)
	 */
	private Tensor mountEuTangent() throws Exception {
		Tensor aux1 = new Tensor(4);
		double factor = 6.0 / this.getRadius();	
		ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
		while (mps.hasNext()) {
			MicroplaneMaterialPoint mpt = (MicroplaneMaterialPoint) mps.next();
			Tensor aux2 = ((MicroplaneConstModelMicropolar) mpt.getCm()).mount2TermEuTan(mpt.getContinuousPointModel(), mpt.getMaterial(), mpt.getConstitutiveVariables());
			Tensor aux7 = aux2.scale(mpt.getWgt());
			aux1.add(aux7);
		}
		Tensor aux8 = aux1.scale(factor);
		Tensor euTan = ((Tensor) this.getRepresentation().getConstitutiveVariables(MicroplaneDegenerationMicropolar.EU_SECANT)).sub3(aux8);
		return euTan;
	}
	
	
	/** 
	 * Mounts the tangent constitutive modulus related with the micropolar rotations (couplestress x microcurvature).
	 * @return The tangent constitutive modulus related with the micropolar rotations.
	 * @throws Exception (Added by Luciana, 08/07/07, in order to not break the execution when runned
	 * by web Service - substitution of system.exit)
	 */
	private Tensor mountEPhiTangent() throws Exception {
		Tensor aux1 = new Tensor(4);
		double factor = 6.0 / this.getRadius();	
		ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
		while (mps.hasNext()) {
			MicroplaneMaterialPoint mpt = (MicroplaneMaterialPoint) mps.next();
			Tensor aux2 = ((MicroplaneConstModelMicropolar) mpt.getCm()).mountEPhiTan(mpt.getContinuousPointModel(), mpt.getMaterial(), mpt.getConstitutiveVariables());
			Tensor aux3 = aux2.scale(mpt.getWgt());
			aux1.add(aux3);			
		}
		Tensor aux4 = aux1.scale(factor);
		Tensor ePhiTan = ((Tensor) this.getRepresentation().getConstitutiveVariables(MicroplaneDegenerationMicropolar.EPHI_SECANT)).sub3(aux4);
		return ePhiTan;
	}

	/** 
	 * Mounts the secant constitutive modulus for the informed internal variable.
	 * @throws Exception (Added by Luciana, 08/07/07, in order to not break the execution when runned
	 * by web Service - substitution of system.exit)
	 */
	private void mountModulusSecant() throws Exception {
			double factor = 6.0 / this.getRadius(); 
			ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
			Tensor aux1 = new Tensor(4);
			Tensor aux7 = new Tensor(4);
			while (mps.hasNext()) {
				MicroplaneMaterialPoint mpt = (MicroplaneMaterialPoint) mps.next();
				IVector normal = mpt.getNormal();
				mpt.setConstitutiveVariables(MicroplaneConstModelMicropolar.NORMAL, normal);
				((MicroplaneConstModelMicropolar) mpt.getCm()).mountModulusSecant(mpt.getContinuousPointModel(), mpt.getMaterial(), mpt.getConstitutiveVariables());
				Tensor aux2 = ((Tensor) mpt.getConstitutiveVariables(MicroplaneConstModelMicropolar.EU_SECANT)).scale(mpt.getWgt());				
				aux1.add(aux2);
				Tensor aux8 = ((Tensor) mpt.getConstitutiveVariables(MicroplaneConstModelMicropolar.EPHI_SECANT)).scale(mpt.getWgt());
				aux7.add(aux8);				
			}
			Tensor aux3 = aux1.scale(factor);
			this.getRepresentation().getConstitutiveVariables().put(MicroplaneDegenerationMicropolar.EU_SECANT, aux3);
			Tensor aux9 = aux7.scale(factor);
			this.getRepresentation().getConstitutiveVariables().put(MicroplaneDegenerationMicropolar.EPHI_SECANT, aux9);			
	}

	/** {@inheritDoc} */
	@Override
	public void init() {
		this.iterationFirst = 1;
		this.getRepresentation().setConstitutiveVariables(new HashMap<Object, Object>(4));
		this.getRepresentation().setPreviousVariables(new HashMap<Object, Object>(2));
		this.getRepresentation().getConstitutiveVariables().put(MicroplaneDegenerationMicropolar.EU_SECANT, new Tensor(4));
		this.getRepresentation().getConstitutiveVariables().put(MicroplaneDegenerationMicropolar.EPHI_SECANT, new Tensor(4));
		ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
		while (mps.hasNext()) {
			MaterialPoint mp = mps.next();
			mp.init();
		}
	}

	/** {@inheritDoc} */
	@Override
	public void update() {
		ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
		while (mps.hasNext()) {
			MaterialPoint mp = mps.next();
			mp.update();
		}
	}

	
	/** {@inheritDoc} */	
	@Override
	public IVector getMPInternalVariables(String mplabel, IVector dgintvar) {	
		IVector mpintvar = new IVector(15);
		MicroplaneMaterialPoint mp = (MicroplaneMaterialPoint) this.getMaterialPoint(mplabel);
		IVector normal = mp.getNormal();
		Tensor v = ((MicroplanePointMicropolar) mp.getContinuousPointModel()).getVolInternalVariableOperator();
		Tensor d = ((MicroplanePointMicropolar) mp.getContinuousPointModel()).getDevInternalVariableOperator(normal);
		Tensor nn = ((MicroplanePointMicropolar) mp.getContinuousPointModel()).getNormalInternalVariableOperator(normal);
		Tensor tSym = ((MicroplanePointMicropolar) mp.getContinuousPointModel()).getTanSymInternalVariableOperator(normal);
		Tensor tSkewSym = ((MicroplanePointMicropolar) mp.getContinuousPointModel()).getTanSkewSymInternalVariableOperator(normal);
		IVector dgstrain = this.getRepresentation().getAnalysisModel().expandVector(dgintvar);
		dgstrain.setElement(9, dgstrain.getElement(9) * mp.getMaterial().getMaterialValues(MicromorphicMaterial.LENGTH_TORSION));
		dgstrain.setElement(10, dgstrain.getElement(10) * mp.getMaterial().getMaterialValues(MicromorphicMaterial.LENGTH_BENDING));
		dgstrain.setElement(11, dgstrain.getElement(11) * mp.getMaterial().getMaterialValues(MicromorphicMaterial.LENGTH_BENDING));
		dgstrain.setElement(12, dgstrain.getElement(12) * mp.getMaterial().getMaterialValues(MicromorphicMaterial.LENGTH_BENDING));
		dgstrain.setElement(13, dgstrain.getElement(13) * mp.getMaterial().getMaterialValues(MicromorphicMaterial.LENGTH_TORSION));
		dgstrain.setElement(14, dgstrain.getElement(14) * mp.getMaterial().getMaterialValues(MicromorphicMaterial.LENGTH_BENDING));
		dgstrain.setElement(15, dgstrain.getElement(15) * mp.getMaterial().getMaterialValues(MicromorphicMaterial.LENGTH_BENDING));
		dgstrain.setElement(16, dgstrain.getElement(16) * mp.getMaterial().getMaterialValues(MicromorphicMaterial.LENGTH_BENDING));
		dgstrain.setElement(17, dgstrain.getElement(17) * mp.getMaterial().getMaterialValues(MicromorphicMaterial.LENGTH_TORSION));
		Tensor strain = ((Micromorphic) this.getRepresentation().getAnalysisModel()).getStressOrStrainTensor(dgstrain);
		Tensor curvature = ((Micromorphic) this.getRepresentation().getAnalysisModel()).getCoupleStressOrCurvaturesTensor(dgstrain);
		Tensor gamaV = v.ijDOTij(strain);
		Tensor gamaD = d.ijDOTij(strain);
		Tensor gamaTSym = tSym.ijkDOTij(strain);
		Tensor gamaTSkewSym = tSkewSym.negate(tSkewSym).ijkDOTij(strain);
		Tensor kappaN = nn.ijDOTij(curvature);
		Tensor kappaTSym = tSym.ijkDOTij(curvature);
		Tensor kappaTSkewSym = tSkewSym.negate(tSkewSym).ijkDOTij(curvature);
		mpintvar.setElement(0, ((MicroplanePointMicropolar) mp.getContinuousPointModel()).toMatrix(gamaV).getElement(0, 0));
		mpintvar.setElement(1, ((MicroplanePointMicropolar) mp.getContinuousPointModel()).toMatrix(gamaD).getElement(0, 0));
		mpintvar.setElement(2, ((MicroplanePointMicropolar) mp.getContinuousPointModel()).toMatrix(gamaTSym).getElement(0, 0));
		mpintvar.setElement(3, ((MicroplanePointMicropolar) mp.getContinuousPointModel()).toMatrix(gamaTSym).getElement(1, 0));
		mpintvar.setElement(4, ((MicroplanePointMicropolar) mp.getContinuousPointModel()).toMatrix(gamaTSym).getElement(2, 0));
		mpintvar.setElement(5, ((MicroplanePointMicropolar) mp.getContinuousPointModel()).toMatrix(gamaTSkewSym).getElement(0, 0));
		mpintvar.setElement(6, ((MicroplanePointMicropolar) mp.getContinuousPointModel()).toMatrix(gamaTSkewSym).getElement(1, 0));
		mpintvar.setElement(7, ((MicroplanePointMicropolar) mp.getContinuousPointModel()).toMatrix(gamaTSkewSym).getElement(2, 0));
		mpintvar.setElement(8, ((MicroplanePointMicropolar) mp.getContinuousPointModel()).toMatrix(kappaN).getElement(0, 0));
		mpintvar.setElement(9, ((MicroplanePointMicropolar) mp.getContinuousPointModel()).toMatrix(kappaTSym).getElement(0, 0));
		mpintvar.setElement(10, ((MicroplanePointMicropolar) mp.getContinuousPointModel()).toMatrix(kappaTSym).getElement(1, 0));
		mpintvar.setElement(11, ((MicroplanePointMicropolar) mp.getContinuousPointModel()).toMatrix(kappaTSym).getElement(2, 0));
		mpintvar.setElement(12, ((MicroplanePointMicropolar) mp.getContinuousPointModel()).toMatrix(kappaTSkewSym).getElement(0, 0));
		mpintvar.setElement(13, ((MicroplanePointMicropolar) mp.getContinuousPointModel()).toMatrix(kappaTSkewSym).getElement(1, 0));
		mpintvar.setElement(14, ((MicroplanePointMicropolar) mp.getContinuousPointModel()).toMatrix(kappaTSkewSym).getElement(2, 0));
		mp.setConstitutiveVariables(MicroplaneConstModelMicropolar.STRAINS, mpintvar);	
		Tensor evu = new Tensor(((PolarMicroplaneDamage) mp.getMaterial()).getEvu());
		Tensor edu = new Tensor(((PolarMicroplaneDamage) mp.getMaterial()).getEdu());
		Tensor etuSym = new Tensor(((PolarMicroplaneDamage) mp.getMaterial()).getEtuSym());
		Tensor etuSkewSym = new Tensor(((PolarMicroplaneDamage) mp.getMaterial()).getEtuSkw());
		Tensor enPhi = new Tensor(((PolarMicroplaneDamage) mp.getMaterial()).getEnphi());
		Tensor etPhiSym = new Tensor(((PolarMicroplaneDamage) mp.getMaterial()).getEtphiSym());
		Tensor etPhiSkewSym = new Tensor(((PolarMicroplaneDamage) mp.getMaterial()).getEtphiSkw());
		Tensor evuTerm =  (evu.scale(3.0 * gamaV.getElement(0, 0))).scale(gamaV.getElement(0, 0));
		Tensor eduTerm =  (edu.scale(3.0 * gamaD.getElement(0, 0))).scale(gamaD.getElement(0, 0));
		Tensor etuSymTerm = gamaTSym.iDOTi(gamaTSym).scale(3.0 * etuSym.getElement(0, 0));
		Tensor etuSkewSymTerm = gamaTSkewSym.iDOTi(gamaTSkewSym).scale(3.0 * etuSkewSym.getElement(0, 0));
		Tensor enPhiTerm =  (enPhi.scale(3.0 * kappaN.getElement(0, 0))).scale(kappaN.getElement(0, 0));
		Tensor etPhiSymTerm = kappaTSym.iDOTi(kappaTSym).scale(3.0 * etPhiSym.getElement(0, 0));
		Tensor etPhiSkewSymTerm = kappaTSkewSym.iDOTi(kappaTSkewSym).scale(3.0 * etPhiSkewSym.getElement(0, 0));
		Tensor aux1 = (evuTerm.add2(eduTerm)).add2(etuSymTerm).add2(etuSkewSymTerm);
		mp.setConstitutiveVariables(MicroplaneConstModelMicropolar.EQUIVALENT_STRAIN, Math.sqrt(aux1.getElement(0, 0)));
		Tensor aux3 = (enPhiTerm.add2(etPhiSymTerm)).add2(etPhiSkewSymTerm);
		mp.setConstitutiveVariables(MicroplaneConstModelMicropolar.EQUIVALENT_CURVATURE, Math.sqrt(aux3.getElement(0, 0)));
		return mpintvar;
	}

	/** {@inheritDoc} */
	@Override
	public Object clone() throws CloneNotSupportedException {
		MicroplaneDegenerationMicropolar mpdg = new MicroplaneDegenerationMicropolar();
		mpdg.setLabel(this.getLabel());
		mpdg.setOriginalLabel(this.getOriginalLabel());
		mpdg.setRepresentation(this.getRepresentation());
		mpdg.setMaterial(this.getMaterial());
		mpdg.setNumMaxMicroplanes(this.getNumMaxMicroplanes());
		mpdg.setRadius(this.getRadius());
		mpdg.setThickness(this.getThickness());
		return mpdg;
	}

	
	/** It calculates a history variable which corresponds to the maximum value of equivalent strain reached
	 * in the previous history of the material.
	 * @param mplabel The label's microplane.
	 */
	public void damageMultiplier(String mplabel) {
		MicroplaneMaterialPoint mp = (MicroplaneMaterialPoint) this.getMaterialPoint(mplabel);
		double kmicStrain = 0.0;
		double kmicCurvature = 0.0;		
				
		if (((Double) mp.getConstitutiveVariables(MicroplaneConstModelMicropolar.EQUIVALENT_STRAIN)) > ((Double) mp.getPreviousVariables(MicroplaneConstModelMicropolar.KMIC_STRAIN))) {
			kmicStrain = ((Double) mp.getConstitutiveVariables(MicroplaneConstModelMicropolar.EQUIVALENT_STRAIN));
		} else {
			kmicStrain = ((Double) mp.getPreviousVariables(MicroplaneConstModelMicropolar.KMIC_STRAIN));
		}
		mp.setConstitutiveVariables(MicroplaneConstModelMicropolar.KMIC_STRAIN, kmicStrain);
		if (((Double) mp.getConstitutiveVariables(MicroplaneConstModelMicropolar.EQUIVALENT_CURVATURE)) > ((Double) mp.getPreviousVariables(MicroplaneConstModelMicropolar.KMIC_CURVATURE))) {
			kmicCurvature = ((Double) mp.getConstitutiveVariables(MicroplaneConstModelMicropolar.EQUIVALENT_CURVATURE));
		} else {
			kmicCurvature = ((Double) mp.getPreviousVariables(MicroplaneConstModelMicropolar.KMIC_CURVATURE));
		}
		mp.setConstitutiveVariables(MicroplaneConstModelMicropolar.KMIC_CURVATURE, kmicCurvature);
		
	}

}
