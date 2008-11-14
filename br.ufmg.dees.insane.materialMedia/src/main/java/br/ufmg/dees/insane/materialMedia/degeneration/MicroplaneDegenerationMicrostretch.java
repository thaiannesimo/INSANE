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
import br.ufmg.dees.insane.continuousPointModel.MicroplanePoint;
import br.ufmg.dees.insane.continuousPointModel.MicroplanePointMicrostretch;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.MicroplaneConstModelMicrostretch;
import br.ufmg.dees.insane.materialMedia.material.MicromorphicMaterial;
import br.ufmg.dees.insane.materialMedia.material.StretchPolarMicroplaneDamage;
import br.ufmg.dees.insane.materialMedia.materialPoint.MaterialPoint;
import br.ufmg.dees.insane.materialMedia.materialPoint.MicroplaneMaterialPoint;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;

/**
 * @author Jamile Fuina
 * 05/08/2008
 */
public class MicroplaneDegenerationMicrostretch extends MicroplaneDegeneration {

	private static final long serialVersionUID = 1L;

	/** It indicates if is the first iteration of first step of process incremental iterative.*/
	private int iterationFirst;	
	
	/** The secant constitutive modulus related with the translatory motions.*/
	public static final String EU_SECANT = "EU_SECANT";
	
	/** The secant constitutive modulus related with the translatory motions and volumetric microexpansion.*/
	public static final String ESIGMAEXP_SECANT = "ESIGMAEXP_SECANT";
	
	/** The secant constitutive modulus related with the micropolar rotations.*/
	public static final String EPHI_SECANT = "EPHI_SECANT";
	
	/** The secant constitutive modulus related with the volumetric microexpansion.*/
	public static final String EMICROSTRESS_SECANT = "EMICROSTRESS_SECANT";
	
	/** The secant constitutive modulus related with the gradient of the volumetric microexpansion.*/
	public static final String EMICROFORCE_SECANT = "EMICROFORCE_SECANT";	
	
	
	/** 
	 * The constructor.
	 */
	public MicroplaneDegenerationMicrostretch() {
		this.setMicroplaneCM(new MicroplaneConstModelMicrostretch());	
		this.setMicroplanePM(new MicroplanePointMicrostretch());
	}
	
	/** {@inheritDoc} */
	@Override
	public IVector mountDualInternalVariableVector(IVector v) throws Exception {
		IVector stress = new IVector(this.getRepresentation().getAnalysisModel().getNumberOfDualInternalVariables());
		IVector aux = new IVector(22);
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
		Tensor microexpansion = new Tensor(aux2.getElement(18));		
		Tensor gradMicroexpansion = ((Micromorphic) this.getRepresentation().getAnalysisModel()).getMicroforceOrGradMicroexpansionTensor(aux2);
		this.mountModulusSecant();
		Tensor sigma = ((Tensor) this.getRepresentation().getConstitutiveVariables().get(MicroplaneDegenerationMicrostretch.EU_SECANT)).ijklDOTkl(strain);
		sigma = sigma.add2(((Tensor) this.getRepresentation().getConstitutiveVariables().get(MicroplaneDegenerationMicrostretch.ESIGMAEXP_SECANT)).scale(microexpansion.getElement(0, 0)));
		aux.setElement(0, sigma.getElement(0, 0));
		aux.setElement(1, sigma.getElement(0, 1));
		aux.setElement(2, sigma.getElement(0, 2));
		aux.setElement(3, sigma.getElement(1, 0));
		aux.setElement(4, sigma.getElement(1, 1));
		aux.setElement(5, sigma.getElement(1, 2));
		aux.setElement(6, sigma.getElement(2, 0));
		aux.setElement(7, sigma.getElement(2, 1));
		aux.setElement(8, sigma.getElement(2, 2));
		Tensor coupleStress = ((Tensor) this.getRepresentation().getConstitutiveVariables().get(MicroplaneDegenerationMicrostretch.EPHI_SECANT)).ijklDOTkl(curvature);
		aux.setElement(9, coupleStress.getElement(0, 0) / this.getMaterialPoint(0).getMaterial().getMaterialValues(MicromorphicMaterial.LENGTH_TORSION));
		aux.setElement(10, coupleStress.getElement(0, 1) / this.getMaterialPoint(0).getMaterial().getMaterialValues(MicromorphicMaterial.LENGTH_BENDING));
		aux.setElement(11, coupleStress.getElement(0, 2) / this.getMaterialPoint(0).getMaterial().getMaterialValues(MicromorphicMaterial.LENGTH_BENDING));
		aux.setElement(12, coupleStress.getElement(1, 0) / this.getMaterialPoint(0).getMaterial().getMaterialValues(MicromorphicMaterial.LENGTH_BENDING));
		aux.setElement(13, coupleStress.getElement(1, 1) / this.getMaterialPoint(0).getMaterial().getMaterialValues(MicromorphicMaterial.LENGTH_TORSION));
		aux.setElement(14, coupleStress.getElement(1, 2) / this.getMaterialPoint(0).getMaterial().getMaterialValues(MicromorphicMaterial.LENGTH_BENDING));
		aux.setElement(15, coupleStress.getElement(2, 0) / this.getMaterialPoint(0).getMaterial().getMaterialValues(MicromorphicMaterial.LENGTH_BENDING));
		aux.setElement(16, coupleStress.getElement(2, 1) / this.getMaterialPoint(0).getMaterial().getMaterialValues(MicromorphicMaterial.LENGTH_BENDING));
		aux.setElement(17, coupleStress.getElement(2, 2) / this.getMaterialPoint(0).getMaterial().getMaterialValues(MicromorphicMaterial.LENGTH_TORSION));		
		Tensor microstress = ((Tensor) this.getRepresentation().getConstitutiveVariables().get(MicroplaneDegenerationMicrostretch.EMICROSTRESS_SECANT)).scale(microexpansion.getElement(0, 0));
		microstress = microstress.add2(((Tensor) this.getRepresentation().getConstitutiveVariables().get(MicroplaneDegenerationMicrostretch.ESIGMAEXP_SECANT)).ijDOTij(strain));
		aux.setElement(18, microstress.getElement(0, 0));
		Tensor microforce = ((Tensor) this.getRepresentation().getConstitutiveVariables().get(MicroplaneDegenerationMicrostretch.EMICROFORCE_SECANT)).ijDOTj(gradMicroexpansion);
		aux.setElement(19, microforce.getElement(0, 0) / this.getMaterialPoint(0).getMaterial().getMaterialValues(MicromorphicMaterial.LENGTH_TENSION));
		aux.setElement(20, microforce.getElement(1, 0) / this.getMaterialPoint(0).getMaterial().getMaterialValues(MicromorphicMaterial.LENGTH_TENSION));
		aux.setElement(21, microforce.getElement(2, 0) / this.getMaterialPoint(0).getMaterial().getMaterialValues(MicromorphicMaterial.LENGTH_TENSION));
		stress =  this.getRepresentation().getAnalysisModel().reducedVector(aux);
		return stress;	
		}

	/** {@inheritDoc} */
	@Override
	public IMatrix mountC() throws Exception {
		Representation repr = this.getRepresentation();
		AnalysisModel am = repr.getAnalysisModel();
		return ((MicroplaneConstModelMicrostretch) this.getMaterialPoint(0).getCm()).mountC(am, this.getMaterial(), null);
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
				mpt.setConstitutiveVariables(MicroplaneConstModelMicrostretch.NORMAL, normal);			
			}
			Tensor euTan = this.mountEuTangent();
			//IMatrix euTanM = ((MicroplanePointMicrostretch) this.getMaterialPoint(0).getContinuousPointModel()).toMatrix(euTan);
			IMatrix euTanM = this.fourthOrderTensorToMatrix9x9(euTan);
			Tensor eSigmaPhiTan = this.mountEsigmaPhiTan();
			IMatrix eSigmaPhiTanM = ((MicroplanePointMicrostretch) this.getMaterialPoint(0).getContinuousPointModel()).toMatrix(eSigmaPhiTan);
			Tensor ePhiTan = this.mountEPhiTangent();
		//	IMatrix ePhiTanM = ((MicroplanePointMicrostretch) this.getMaterialPoint(0).getContinuousPointModel()).toMatrix(ePhiTan);
			IMatrix ePhiTanM = this.fourthOrderTensorToMatrix9x9(ePhiTan);
			double eMicrostressTan = this.mountEmicrostressTangent();
			Tensor eMicrostressGammaTan = this.mountEmicrostressGammaTan();
			IMatrix eMicrostressGammaTanM = ((MicroplanePointMicrostretch) this.getMaterialPoint(0).getContinuousPointModel()).toMatrix(eMicrostressGammaTan);
			Tensor eLambdaTan = this.mountELambdaTan();
			IMatrix eLambdaTanM = ((MicroplanePointMicrostretch) this.getMaterialPoint(0).getContinuousPointModel()).toMatrix(eLambdaTan);
			IMatrix aux = new IMatrix(22, 22);
			aux.setZero();
			euTanM.copySubMatrix(0, 0, 9, 9, 0, 0, aux);
			ePhiTanM.copySubMatrix(0, 0, 9, 9, 9, 9, aux);
			eLambdaTanM.copySubMatrix(0, 0, 3, 3, 19, 19, aux);
			aux.setElement(18, 18, eMicrostressTan);
			IVector eMicrostressGammaTanV = eMicrostressGammaTanM.toVectorByRow();
			eSigmaPhiTanM.transpose();
			IVector eSigmaPhiTanV = eSigmaPhiTanM.toVectorByColumn();
			for (int i = 0; i < eMicrostressGammaTanV.getSize(); i++) {
				aux.setElement(18, i, eMicrostressGammaTanV.getElement(i));
			}
			for (int i = 0; i < eSigmaPhiTanV.getSize(); i++) {
				aux.setElement(i, 18, eSigmaPhiTanV.getElement(i));
			}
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
			Tensor aux2 = ((MicroplaneConstModelMicrostretch) mpt.getCm()).mount2TermEuTan(mpt.getContinuousPointModel(), mpt.getMaterial(), mpt.getConstitutiveVariables());
			Tensor aux3 = ((MicroplaneConstModelMicrostretch) mpt.getCm()).mount3TermEuTan(mpt.getContinuousPointModel(), mpt.getMaterial(), mpt.getConstitutiveVariables());
			Tensor aux4 = ((MicroplaneConstModelMicrostretch) mpt.getCm()).mount4TermEuTan(mpt.getContinuousPointModel(), mpt.getMaterial(), mpt.getConstitutiveVariables());
			Tensor aux6 = (aux2.add2(aux3)).add2(aux4);
			Tensor aux7 = aux6.scale(mpt.getWgt());
			aux1.add(aux7);
		}
		Tensor aux8 = aux1.scale(factor);
		Tensor euTan = ((Tensor) this.getRepresentation().getConstitutiveVariables(MicroplaneDegenerationMicrostretch.EU_SECANT)).sub3(aux8);
		return euTan;
	}
	
	/** 
	 * Mounts the tangent constitutive modulus related with the translatory motions and volumetric microexpansion and used to calculate the stress related with the translatory motions.
	 * @return The tangent constitutive modulus related with the translatory motions and volumetric microexpansion and used to calculate the stress related with the translatory motions.
	 * @throws Exception (Added by Luciana, 08/07/07, in order to not break the execution when runned
	 * by web Service - substitution of system.exit)
	 */
	private Tensor mountEsigmaPhiTan() throws Exception {
		Tensor aux1 = new Tensor(2);
		double factor = 6.0 / this.getRadius();	
		ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
		while (mps.hasNext()) {
			MicroplaneMaterialPoint mpt = (MicroplaneMaterialPoint) mps.next();
			Tensor aux2 = ((MicroplaneConstModelMicrostretch) mpt.getCm()).mountEstressPhiTan(mpt.getContinuousPointModel(), mpt.getMaterial(), mpt.getConstitutiveVariables());
			Tensor aux3 = aux2.scale(mpt.getWgt());
			aux1.add(aux3);		
		}
		Tensor aux4 = aux1.scale(factor);
		Tensor eSigmaPhiTan = ((Tensor) this.getRepresentation().getConstitutiveVariables(MicroplaneDegenerationMicrostretch.ESIGMAEXP_SECANT)).sub3(aux4);
		return eSigmaPhiTan;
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
			Tensor aux2 = ((MicroplaneConstModelMicrostretch) mpt.getCm()).mountEPhiTan(mpt.getContinuousPointModel(), mpt.getMaterial(), mpt.getConstitutiveVariables());
			Tensor aux3 = aux2.scale(mpt.getWgt());
			aux1.add(aux3);			
		}
		Tensor aux4 = aux1.scale(factor);
		Tensor ePhiTan = ((Tensor) this.getRepresentation().getConstitutiveVariables(MicroplaneDegenerationMicrostretch.EPHI_SECANT)).sub3(aux4);
		return ePhiTan;
	}
	
	/** 
	 * Mounts the tangent constitutive modulus related with the micropolar rotations (microstress x microexpansion).
	 * @return The tangent constitutive modulus related with the micropolar rotations.
	 * @throws Exception (Added by Luciana, 08/07/07, in order to not break the execution when runned
	 * by web Service - substitution of system.exit)
	 */
	private double mountEmicrostressTangent() throws Exception {
		double aux1 = 0.0;
		double factor = 6.0 / this.getRadius();	
		ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
		while (mps.hasNext()) {
			MicroplaneMaterialPoint mpt = (MicroplaneMaterialPoint) mps.next();
			double aux2 = ((MicroplaneConstModelMicrostretch) mpt.getCm()).mountEMicrostressTan(mpt.getContinuousPointModel(), mpt.getMaterial(), mpt.getConstitutiveVariables());
			double aux3 = aux2 * mpt.getWgt();
			aux1 = aux1 + aux3;		
		}
		double aux4 = aux1 * factor;
		double eMicrostressTan = ((Tensor) this.getRepresentation().getConstitutiveVariables(MicroplaneDegenerationMicrostretch.EMICROSTRESS_SECANT)).getElement(0, 0) - aux4;
		return eMicrostressTan;
	}
	
	/** 
	 * Mounts the tangent constitutive modulus related with the translatory motions and volumetric microexpansion and used to calculate the microstress related with the volumetric microexpansion.
	 * @return The tangent constitutive modulus related with the translatory motions and volumetric microexpansion and used to calculate the microstress related with the volumetric microexpansion.
	 * @throws Exception (Added by Luciana, 08/07/07, in order to not break the execution when runned
	 * by web Service - substitution of system.exit)
	 */
	private Tensor mountEmicrostressGammaTan() throws Exception {
		Tensor aux1 = new Tensor(2);
		double factor = 6.0 / this.getRadius();	
		ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
		while (mps.hasNext()) {
			MicroplaneMaterialPoint mpt = (MicroplaneMaterialPoint) mps.next();
			Tensor aux2 = ((MicroplaneConstModelMicrostretch) mpt.getCm()).mountEmicrostressGammaTan(mpt.getContinuousPointModel(), mpt.getMaterial(), mpt.getConstitutiveVariables());
			Tensor aux3 = aux2.scale(mpt.getWgt());
			aux1.add(aux3);		
		}
		Tensor aux4 = aux1.scale(factor);
		Tensor eMicrostressGammaTan = ((Tensor) this.getRepresentation().getConstitutiveVariables(MicroplaneDegenerationMicrostretch.ESIGMAEXP_SECANT)).sub3(aux4);
		return eMicrostressGammaTan;
	}
	
	/** 
	 * Mounts the tangent constitutive modulus related with the gradient of the volumetric microexpansion (microforce x gradient of the volumetric microexpansion).
	 * @return The tangent constitutive modulus related with the gradient of the volumetric microexpansion.
	 * @throws Exception (Added by Luciana, 08/07/07, in order to not break the execution when runned
	 * by web Service - substitution of system.exit)
	 */
	private Tensor mountELambdaTan() throws Exception {
		Tensor aux1 = new Tensor(2);
		double factor = 6.0 / this.getRadius();	
		ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
		while (mps.hasNext()) {
			MicroplaneMaterialPoint mpt = (MicroplaneMaterialPoint) mps.next();
			Tensor aux2 = ((MicroplaneConstModelMicrostretch) mpt.getCm()).mountELambdaTan(mpt.getContinuousPointModel(), mpt.getMaterial(), mpt.getConstitutiveVariables());
			Tensor aux3 = aux2.scale(mpt.getWgt());
			aux1.add(aux3);		
		}
		Tensor aux4 = aux1.scale(factor);
		Tensor eLambdaTan = ((Tensor) this.getRepresentation().getConstitutiveVariables(MicroplaneDegenerationMicrostretch.EMICROFORCE_SECANT)).sub3(aux4);
		return eLambdaTan;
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
			Tensor aux4 = new Tensor(2);
			Tensor aux7 = new Tensor(4);
			Tensor aux10 = new Tensor(0);
			Tensor aux13 = new Tensor(2);
			while (mps.hasNext()) {
				MicroplaneMaterialPoint mpt = (MicroplaneMaterialPoint) mps.next();
				IVector normal = mpt.getNormal();
				mpt.setConstitutiveVariables(MicroplaneConstModelMicrostretch.NORMAL, normal);
				((MicroplaneConstModelMicrostretch) mpt.getCm()).mountModulusSecant(mpt.getContinuousPointModel(), mpt.getMaterial(), mpt.getConstitutiveVariables());
				Tensor aux2 = ((Tensor) mpt.getConstitutiveVariables(MicroplaneConstModelMicrostretch.EU_SECANT)).scale(mpt.getWgt());				
				aux1.add(aux2);
				Tensor aux5 = ((Tensor) mpt.getConstitutiveVariables(MicroplaneConstModelMicrostretch.ESIGMAEXP_SECANT)).scale(mpt.getWgt());
				aux4.add(aux5);
				Tensor aux8 = ((Tensor) mpt.getConstitutiveVariables(MicroplaneConstModelMicrostretch.EPHI_SECANT)).scale(mpt.getWgt());
				aux7.add(aux8);
				Tensor aux11 = ((Tensor) mpt.getConstitutiveVariables(MicroplaneConstModelMicrostretch.EMICROSTRESS_SECANT)).scale(mpt.getWgt());
				aux10.add(aux11);
				Tensor aux14 = ((Tensor) mpt.getConstitutiveVariables(MicroplaneConstModelMicrostretch.EMICROFORCE_SECANT)).scale(mpt.getWgt());
				aux13.add(aux14);
			}
			Tensor aux3 = aux1.scale(factor);
			this.getRepresentation().getConstitutiveVariables().put(MicroplaneDegenerationMicrostretch.EU_SECANT, aux3);
			Tensor aux6 = aux4.scale(factor);
			this.getRepresentation().getConstitutiveVariables().put(MicroplaneDegenerationMicrostretch.ESIGMAEXP_SECANT, aux6);
			Tensor aux9 = aux7.scale(factor);
			this.getRepresentation().getConstitutiveVariables().put(MicroplaneDegenerationMicrostretch.EPHI_SECANT, aux9);
			Tensor aux12 = aux10.scale(factor);
			this.getRepresentation().getConstitutiveVariables().put(MicroplaneDegenerationMicrostretch.EMICROSTRESS_SECANT, aux12);
			Tensor aux15 = aux13.scale(factor);
			this.getRepresentation().getConstitutiveVariables().put(MicroplaneDegenerationMicrostretch.EMICROFORCE_SECANT, aux15);
	}

	/** {@inheritDoc} */
	@Override
	public void init() {
		this.iterationFirst = 1;
		this.getRepresentation().setConstitutiveVariables(new HashMap<Object, Object>(7));
		this.getRepresentation().setPreviousVariables(new HashMap<Object, Object>(2));
		this.getRepresentation().getConstitutiveVariables().put(MicroplaneDegenerationMicrostretch.EU_SECANT, new Tensor(4));
		this.getRepresentation().getConstitutiveVariables().put(MicroplaneDegenerationMicrostretch.ESIGMAEXP_SECANT, new Tensor(2));
		this.getRepresentation().getConstitutiveVariables().put(MicroplaneDegenerationMicrostretch.EPHI_SECANT, new Tensor(4));
		this.getRepresentation().getConstitutiveVariables().put(MicroplaneDegenerationMicrostretch.EMICROSTRESS_SECANT, new Tensor(0));
		this.getRepresentation().getConstitutiveVariables().put(MicroplaneDegenerationMicrostretch.EMICROFORCE_SECANT, new Tensor(2));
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
		IVector mpintvar = new IVector(17);
		MicroplaneMaterialPoint mp = (MicroplaneMaterialPoint) this.getMaterialPoint(mplabel);
		IVector normal = mp.getNormal();
		IMatrix normalMatrix = normal.toMatrix();
		Tensor v = ((MicroplanePointMicrostretch) mp.getContinuousPointModel()).getVolInternalVariableOperator();
		Tensor d = ((MicroplanePointMicrostretch) mp.getContinuousPointModel()).getDevInternalVariableOperator(normal);
		Tensor nn = ((MicroplanePointMicrostretch) mp.getContinuousPointModel()).getNormalInternalVariableOperator(normal);
		Tensor tSym = ((MicroplanePointMicrostretch) mp.getContinuousPointModel()).getTanSymInternalVariableOperator(normal);
		Tensor tSkewSym = ((MicroplanePointMicrostretch) mp.getContinuousPointModel()).getTanSkewSymInternalVariableOperator(normal);
		IVector dgstrain = this.getRepresentation().getAnalysisModel().expandVector(dgintvar);
		dgstrain.setElement(9, dgstrain.getElement(9) / mp.getMaterial().getMaterialValues(MicromorphicMaterial.LENGTH_TORSION));
		dgstrain.setElement(10, dgstrain.getElement(10) / mp.getMaterial().getMaterialValues(MicromorphicMaterial.LENGTH_BENDING));
		dgstrain.setElement(11, dgstrain.getElement(11) / mp.getMaterial().getMaterialValues(MicromorphicMaterial.LENGTH_BENDING));
		dgstrain.setElement(12, dgstrain.getElement(12) / mp.getMaterial().getMaterialValues(MicromorphicMaterial.LENGTH_BENDING));
		dgstrain.setElement(13, dgstrain.getElement(13) / mp.getMaterial().getMaterialValues(MicromorphicMaterial.LENGTH_TORSION));
		dgstrain.setElement(14, dgstrain.getElement(14) / mp.getMaterial().getMaterialValues(MicromorphicMaterial.LENGTH_BENDING));
		dgstrain.setElement(15, dgstrain.getElement(15) / mp.getMaterial().getMaterialValues(MicromorphicMaterial.LENGTH_BENDING));
		dgstrain.setElement(16, dgstrain.getElement(16) / mp.getMaterial().getMaterialValues(MicromorphicMaterial.LENGTH_BENDING));
		dgstrain.setElement(17, dgstrain.getElement(17) / mp.getMaterial().getMaterialValues(MicromorphicMaterial.LENGTH_TORSION));
		dgstrain.setElement(19, dgstrain.getElement(19) / mp.getMaterial().getMaterialValues(MicromorphicMaterial.LENGTH_TENSION));
		dgstrain.setElement(20, dgstrain.getElement(20) / mp.getMaterial().getMaterialValues(MicromorphicMaterial.LENGTH_TENSION));
		dgstrain.setElement(21, dgstrain.getElement(21) / mp.getMaterial().getMaterialValues(MicromorphicMaterial.LENGTH_TENSION));
		Tensor strain = ((Micromorphic) this.getRepresentation().getAnalysisModel()).getStressOrStrainTensor(dgstrain);
		Tensor curvature = ((Micromorphic) this.getRepresentation().getAnalysisModel()).getCoupleStressOrCurvaturesTensor(dgstrain);
		Tensor microexpansion = new Tensor(dgstrain.getElement(18));		
		Tensor gradMicroexpansion = ((Micromorphic) this.getRepresentation().getAnalysisModel()).getMicroforceOrGradMicroexpansionTensor(dgstrain);
		Tensor gamaV = v.ijDOTij(strain);
		Tensor gamaD = d.ijDOTij(strain);
		Tensor gamaTSym = tSym.ijkDOTij(strain);
		Tensor gamaTSkewSym = tSkewSym.negate(tSkewSym).ijkDOTij(strain);
		Tensor kappaN = nn.ijDOTij(curvature);
		Tensor kappaTSym = tSym.ijkDOTij(curvature);
		Tensor kappaTSkewSym = tSkewSym.negate(tSkewSym).ijkDOTij(curvature);
		Tensor phiGrad = gradMicroexpansion.iDOTi(((MicroplanePoint) mp.getContinuousPointModel()).toTensor(normalMatrix));		
		mpintvar.setElement(0, ((MicroplanePointMicrostretch) mp.getContinuousPointModel()).toMatrix(gamaV).getElement(0, 0));
		mpintvar.setElement(1, ((MicroplanePointMicrostretch) mp.getContinuousPointModel()).toMatrix(gamaD).getElement(0, 0));
		mpintvar.setElement(2, ((MicroplanePointMicrostretch) mp.getContinuousPointModel()).toMatrix(gamaTSym).getElement(0, 0));
		mpintvar.setElement(3, ((MicroplanePointMicrostretch) mp.getContinuousPointModel()).toMatrix(gamaTSym).getElement(1, 0));
		mpintvar.setElement(4, ((MicroplanePointMicrostretch) mp.getContinuousPointModel()).toMatrix(gamaTSym).getElement(2, 0));
		mpintvar.setElement(5, ((MicroplanePointMicrostretch) mp.getContinuousPointModel()).toMatrix(gamaTSkewSym).getElement(0, 0));
		mpintvar.setElement(6, ((MicroplanePointMicrostretch) mp.getContinuousPointModel()).toMatrix(gamaTSkewSym).getElement(1, 0));
		mpintvar.setElement(7, ((MicroplanePointMicrostretch) mp.getContinuousPointModel()).toMatrix(gamaTSkewSym).getElement(2, 0));
		mpintvar.setElement(8, ((MicroplanePointMicrostretch) mp.getContinuousPointModel()).toMatrix(kappaN).getElement(0, 0));
		mpintvar.setElement(9, ((MicroplanePointMicrostretch) mp.getContinuousPointModel()).toMatrix(kappaTSym).getElement(0, 0));
		mpintvar.setElement(10, ((MicroplanePointMicrostretch) mp.getContinuousPointModel()).toMatrix(kappaTSym).getElement(1, 0));
		mpintvar.setElement(11, ((MicroplanePointMicrostretch) mp.getContinuousPointModel()).toMatrix(kappaTSym).getElement(2, 0));
		mpintvar.setElement(12, ((MicroplanePointMicrostretch) mp.getContinuousPointModel()).toMatrix(kappaTSkewSym).getElement(0, 0));
		mpintvar.setElement(13, ((MicroplanePointMicrostretch) mp.getContinuousPointModel()).toMatrix(kappaTSkewSym).getElement(1, 0));
		mpintvar.setElement(14, ((MicroplanePointMicrostretch) mp.getContinuousPointModel()).toMatrix(kappaTSkewSym).getElement(2, 0));
		mpintvar.setElement(15, ((MicroplanePointMicrostretch) mp.getContinuousPointModel()).toMatrix(microexpansion).getElement(0, 0));
		mpintvar.setElement(16, ((MicroplanePointMicrostretch) mp.getContinuousPointModel()).toMatrix(phiGrad).getElement(0, 0));
		mp.setConstitutiveVariables(MicroplaneConstModelMicrostretch.STRAINS, mpintvar);	
		Tensor evu = new Tensor(((StretchPolarMicroplaneDamage) mp.getMaterial()).getEvu());
		Tensor edu = new Tensor(((StretchPolarMicroplaneDamage) mp.getMaterial()).getEdu());
		Tensor etuSym = new Tensor(((StretchPolarMicroplaneDamage) mp.getMaterial()).getEtuSym());
		Tensor etuSkewSym = new Tensor(((StretchPolarMicroplaneDamage) mp.getMaterial()).getEtuSkw());
		Tensor enPhi = new Tensor(((StretchPolarMicroplaneDamage) mp.getMaterial()).getEnphi());
		Tensor etPhiSym = new Tensor(((StretchPolarMicroplaneDamage) mp.getMaterial()).getEtphiSym());
		Tensor etPhiSkewSym = new Tensor(((StretchPolarMicroplaneDamage) mp.getMaterial()).getEtphiSkw());
		Tensor ePhi = new Tensor(((StretchPolarMicroplaneDamage) mp.getMaterial()).getEphi());
		Tensor ePhiGrad = new Tensor(((StretchPolarMicroplaneDamage) mp.getMaterial()).getEphiGrad());
		Tensor ePhiGamma = new Tensor(((StretchPolarMicroplaneDamage) mp.getMaterial()).getEphiGamma());
		Tensor evuTerm =  (evu.scale(3.0 * gamaV.getElement(0, 0))).scale(gamaV.getElement(0, 0));
		Tensor eduTerm =  (edu.scale(3.0 * gamaD.getElement(0, 0))).scale(gamaD.getElement(0, 0));
		Tensor etuSymTerm = gamaTSym.iDOTi(gamaTSym).scale(3.0 * etuSym.getElement(0, 0));
		Tensor etuSkewSymTerm = gamaTSkewSym.iDOTi(gamaTSkewSym).scale(3.0 * etuSkewSym.getElement(0, 0));
		Tensor enPhiTerm =  (enPhi.scale(3.0 * kappaN.getElement(0, 0))).scale(kappaN.getElement(0, 0));
		Tensor etPhiSymTerm = kappaTSym.iDOTi(kappaTSym).scale(3.0 * etPhiSym.getElement(0, 0));
		Tensor etPhiSkewSymTerm = kappaTSkewSym.iDOTi(kappaTSkewSym).scale(3.0 * etPhiSkewSym.getElement(0, 0));
		Tensor ePhiTerm =  (ePhi.scale(3.0 * microexpansion.getElement(0, 0))).scale(microexpansion.getElement(0, 0));
		Tensor ePhiGradTerm =  (ePhiGrad.scale(3.0 * gradMicroexpansion.getElement(0, 0))).scale(gradMicroexpansion.getElement(0, 0));
		Tensor ePhiGammaTerm =  (ePhiGamma.scale(6.0 * microexpansion.getElement(0, 0))).scale(gamaV.getElement(0, 0));
		Tensor aux1 = (evuTerm.add2(ePhiTerm)).add2(ePhiGammaTerm);
		mp.setConstitutiveVariables(MicroplaneConstModelMicrostretch.EQUIVALENT_STRAIN_VOLUMETRIC, Math.sqrt(aux1.getElement(0, 0)));
		mp.setConstitutiveVariables(MicroplaneConstModelMicrostretch.EQUIVALENT_STRAIN_DEVIATORIC, Math.sqrt(eduTerm.getElement(0, 0)));
		Tensor aux2 = etuSymTerm.add2(etuSkewSymTerm);
		mp.setConstitutiveVariables(MicroplaneConstModelMicrostretch.EQUIVALENT_STRAIN_TANGENTIAL, Math.sqrt(aux2.getElement(0, 0)));
		Tensor aux3 = (enPhiTerm.add2(etPhiSymTerm)).add2(etPhiSkewSymTerm);
		mp.setConstitutiveVariables(MicroplaneConstModelMicrostretch.EQUIVALENT_CURVATURE, Math.sqrt(aux3.getElement(0, 0)));
		mp.setConstitutiveVariables(MicroplaneConstModelMicrostretch.EQUIVALENT_MICROEXPANSION_GRAD, Math.sqrt(ePhiGradTerm.getElement(0, 0)));
		return mpintvar;
	}

	/** {@inheritDoc} */
	@Override
	public Object clone() throws CloneNotSupportedException {
		MicroplaneDegenerationMicrostretch mpdg = new MicroplaneDegenerationMicrostretch();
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
		double kmicStrainVol = 0.0;
		double kmicStrainDev = 0.0;
		double kmicStrainTan = 0.0;
		double kmicCurvature = 0.0;		
		double kmicMicroexpansionGrad = 0.0;
		
		if (((Double) mp.getConstitutiveVariables(MicroplaneConstModelMicrostretch.EQUIVALENT_STRAIN_VOLUMETRIC)) > ((Double) mp.getPreviousVariables(MicroplaneConstModelMicrostretch.KMIC_STRAIN_VOLUMETRIC))) {
			kmicStrainVol = ((Double) mp.getConstitutiveVariables(MicroplaneConstModelMicrostretch.EQUIVALENT_STRAIN_VOLUMETRIC));
		} else {
			kmicStrainVol = ((Double) mp.getPreviousVariables(MicroplaneConstModelMicrostretch.KMIC_STRAIN_VOLUMETRIC));
		}
		mp.setConstitutiveVariables(MicroplaneConstModelMicrostretch.KMIC_STRAIN_VOLUMETRIC, kmicStrainVol);
		if (((Double) mp.getConstitutiveVariables(MicroplaneConstModelMicrostretch.EQUIVALENT_STRAIN_DEVIATORIC)) > ((Double) mp.getPreviousVariables(MicroplaneConstModelMicrostretch.KMIC_STRAIN_DEVIATORIC))) {
			kmicStrainDev = ((Double) mp.getConstitutiveVariables(MicroplaneConstModelMicrostretch.EQUIVALENT_STRAIN_DEVIATORIC));
		} else {
			kmicStrainDev = ((Double) mp.getPreviousVariables(MicroplaneConstModelMicrostretch.KMIC_STRAIN_DEVIATORIC));
		}
		mp.setConstitutiveVariables(MicroplaneConstModelMicrostretch.KMIC_STRAIN_DEVIATORIC, kmicStrainDev);
		if (((Double) mp.getConstitutiveVariables(MicroplaneConstModelMicrostretch.EQUIVALENT_STRAIN_TANGENTIAL)) > ((Double) mp.getPreviousVariables(MicroplaneConstModelMicrostretch.KMIC_STRAIN_TANGENTIAL))) {
			kmicStrainTan = ((Double) mp.getConstitutiveVariables(MicroplaneConstModelMicrostretch.EQUIVALENT_STRAIN_TANGENTIAL));
		} else {
			kmicStrainTan = ((Double) mp.getPreviousVariables(MicroplaneConstModelMicrostretch.KMIC_STRAIN_TANGENTIAL));
		}
		mp.setConstitutiveVariables(MicroplaneConstModelMicrostretch.KMIC_STRAIN_TANGENTIAL, kmicStrainTan);
		if (((Double) mp.getConstitutiveVariables(MicroplaneConstModelMicrostretch.EQUIVALENT_CURVATURE)) > ((Double) mp.getPreviousVariables(MicroplaneConstModelMicrostretch.KMIC_CURVATURE))) {
			kmicCurvature = ((Double) mp.getConstitutiveVariables(MicroplaneConstModelMicrostretch.EQUIVALENT_CURVATURE));
		} else {
			kmicCurvature = ((Double) mp.getPreviousVariables(MicroplaneConstModelMicrostretch.KMIC_CURVATURE));
		}
		mp.setConstitutiveVariables(MicroplaneConstModelMicrostretch.KMIC_CURVATURE, kmicCurvature);
		if (((Double) mp.getConstitutiveVariables(MicroplaneConstModelMicrostretch.EQUIVALENT_MICROEXPANSION_GRAD)) > ((Double) mp.getPreviousVariables(MicroplaneConstModelMicrostretch.KMIC_MICROEXPANSION_GRAD))) {
			kmicMicroexpansionGrad = ((Double) mp.getConstitutiveVariables(MicroplaneConstModelMicrostretch.EQUIVALENT_MICROEXPANSION_GRAD));
		} else {
			kmicMicroexpansionGrad = ((Double) mp.getPreviousVariables(MicroplaneConstModelMicrostretch.KMIC_MICROEXPANSION_GRAD));
		}
		mp.setConstitutiveVariables(MicroplaneConstModelMicrostretch.KMIC_MICROEXPANSION_GRAD, kmicMicroexpansionGrad);
		
	}

}
