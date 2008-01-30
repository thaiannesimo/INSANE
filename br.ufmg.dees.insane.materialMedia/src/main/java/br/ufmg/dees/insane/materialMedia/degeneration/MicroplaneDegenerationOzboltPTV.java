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
import br.ufmg.dees.insane.continuousPointModel.MicroplanePointModelPTV;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.MicroplaneConstModelOzboltPTV;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.MicroplaneConstModelPTV;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.material.MicroplaneDamageMaterial;
import br.ufmg.dees.insane.materialMedia.materialPoint.MaterialPoint;
import br.ufmg.dees.insane.materialMedia.materialPoint.MicroplaneMaterialPoint;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;

/**
 * @author Jamile Fuina, Roque Pitangueira
 * 30/01/2007
 */
public class MicroplaneDegenerationOzboltPTV extends MicroplaneDegeneration {

	private static final long serialVersionUID = 1L;

	/** The generalized stress of the MicroplaneDegeneration.*/
	public static final String GENERALIZED_STRESS = "GENERALIZED_STRESS";

	/** 
	 * The constructor.
	 */
	public MicroplaneDegenerationOzboltPTV() {
		this.setMicroplaneCM(new MicroplaneConstModelOzboltPTV());
		this.setMicroplanePM(new MicroplanePointModelPTV());
	}

	/** {@inheritDoc} */ 
	@Override
	public IVector mountDualInternalVariableVector(IVector v) throws Exception {
		this.getRepresentation().getConstitutiveVariables().put(MicroplaneDegenerationOzboltPTV.GENERALIZED_STRAINS, v);
		IVector aux1 = new IVector(this.getRepresentation().getAnalysisModel().getNumberOfDualInternalVariables());
		IVector aux2 = new IVector(this.getRepresentation().getAnalysisModel().getNumberOfDualInternalVariables());
		IVector aux3 = new IVector(this.getRepresentation().getAnalysisModel().getNumberOfDualInternalVariables());
		IVector stress = new IVector(this.getRepresentation().getAnalysisModel().getNumberOfDualInternalVariables());
		IVector stressMicroplane = new IVector(4);
		IVector i = new IVector(6);
		IVector n = new IVector(6);
		IVector aux4 = new IVector(6);
		double factor = 6.0 / this.getRadius();
		IVector vol = ((MicroplanePointModelPTV) this.getMaterialPoint(0).getContinuousPointModel()).getVolInternalVariableOperator();
		i.scale(3.0, vol);
		this.getMPInternalVariables(this.getMaterialPoint(0).getLabel(), (IVector) this.getRepresentation().getConstitutiveVariables().get(MicroplaneDegenerationOzboltPTV.GENERALIZED_STRAINS));
		aux1.scale(this.getMaterialPoint(0).getCm().mountDualInternalVariableVector(v, ((MicroplanePointModelPTV) this.getMaterialPoint(0).getContinuousPointModel()), this.getMaterialPoint(0).getMaterial(), this.getMaterialPoint(0).getConstitutiveVariables(), this.getMaterialPoint(0).getPreviousVariables()).getElement(0), this.getRepresentation().getAnalysisModel().reducedVector(i));
		ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
		while (mps.hasNext()) {
			MicroplaneMaterialPoint mpt = (MicroplaneMaterialPoint) mps.next();
			IVector normal = mpt.getNormal();
			this.getMPInternalVariables(mpt.getLabel(), (IVector) this.getRepresentation().getConstitutiveVariables().get(MicroplaneDegenerationOzboltPTV.GENERALIZED_STRAINS));
			stressMicroplane = mpt.getCm().mountDualInternalVariableVector(v, mpt.getContinuousPointModel(), mpt.getMaterial(), mpt.getConstitutiveVariables(), mpt.getPreviousVariables());
			IVector d = ((MicroplanePointModelPTV) mpt.getContinuousPointModel()).getDevInternalVariableOperator(normal);
			n.add(vol, d);
			aux2.scale(stressMicroplane.getElement(1), this.getRepresentation().getAnalysisModel().reducedVector(n));
			double m1 = (Double) mpt.getConstitutiveVariables(MicroplaneConstModelOzboltPTV.M1);
			double m2 = (Double) mpt.getConstitutiveVariables(MicroplaneConstModelOzboltPTV.M2);
			double m3 = (Double) mpt.getConstitutiveVariables(MicroplaneConstModelOzboltPTV.M3);
			double n1 = normal.getElement(0);
			double n2 = normal.getElement(1);
			double n3 = normal.getElement(2);
			double k1 = (Double) mpt.getConstitutiveVariables(MicroplaneConstModelOzboltPTV.K1);
			double k2 = (Double) mpt.getConstitutiveVariables(MicroplaneConstModelOzboltPTV.K2);
			double k3 = (Double) mpt.getConstitutiveVariables(MicroplaneConstModelOzboltPTV.K3);
			double tM = stressMicroplane.getElement(2);
			double tL = stressMicroplane.getElement(3);
			aux4.setElement(0, m1 * n1 * tM + k1 * n1 * tL);
			aux4.setElement(1, m2 * n2 * tM + k2 * n2 * tL);
			aux4.setElement(2, m3 * n3 * tM + k3 * n3 * tL);
			aux4.setElement(3, 0.5 * ((m1 * n2 + m2 * n1) * tM + (k1 * n2 + k2 * n1) * tL));
			aux4.setElement(4, 0.5 * ((m1 * n3 + m3 * n1) * tM + (k1 * n3 + k3 * n1) * tL));
			aux4.setElement(5, 0.5 * ((m2 * n3 + m3 * n2) * tM + (k2 * n3 + k3 * n2) * tL));
			aux3.add(aux2, this.getRepresentation().getAnalysisModel().reducedVector(aux4));
			aux3.scale(mpt.getWgt());
			stress.add(aux3);
		}
		stress.scale(factor);
		stress.add(aux1);
		return stress;
	}

	/** {@inheritDoc} */ 
	@Override
	public IMatrix mountC() throws Exception {
		Representation repr = this.getRepresentation();
		AnalysisModel am = repr.getAnalysisModel();
		return ((MicroplaneConstModelPTV) this.getMaterialPoint(0).getCm()).mountC(am, this.getMaterial(), null);
	}


	/** {@inheritDoc} */ 
	@Override
	public IMatrix mountCt() throws Exception {
		IMatrix ct = new IMatrix(this.getRepresentation().getAnalysisModel().getNumberOfDualInternalVariables(), this.getRepresentation().getAnalysisModel().getNumberOfInternalVariables());
		ct.setZero();
		IMatrix aux6 = new IMatrix(this.getRepresentation().getAnalysisModel().getNumberOfDualInternalVariables(), this.getRepresentation().getAnalysisModel().getNumberOfInternalVariables());
		aux6.setZero();
		double factor = 6.0 / this.getRadius();
		//IMatrix m = ((MicroplaneConstModelPTV) this.getMaterialPoint(0).getCm()).getM(this.getMaterialPoint(0).getConstitutiveVariablesMap());
		double volGrad = ((MicroplaneConstModelPTV) this.getMaterialPoint(0).getCm()).checkVolLoading(((MicroplaneDamageMaterial) this.getMaterialPoint(0).getMaterial()), ((MicroplanePointModelPTV) this.getMaterialPoint(0).getContinuousPointModel()), this.getMaterialPoint(0).getConstitutiveVariablesMap()).getElement(1);		
		IVector i = new IVector(6);
		IVector vol = ((MicroplanePointModelPTV) this.getMaterialPoint(0).getContinuousPointModel()).getVolInternalVariableOperator();
		i.scale(3.0, vol);
		IMatrix aux2 = new IMatrix(6, 1);
		IMatrix aux3 = i.toMatrix();
		aux2.transpose(aux3);	
		IMatrix aux4 = aux3.kroneckerProduct(aux2);
		aux4.scale(volGrad / 3.0);
		IMatrix aux5 = this.getRepresentation().getAnalysisModel().reducedTensor(aux4);
		ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
		while (mps.hasNext()) {
			MicroplaneMaterialPoint mpt = (MicroplaneMaterialPoint) mps.next();
			IVector normal = mpt.getNormal();
			mpt.setConstitutiveVariables(MicroplaneConstModelPTV.NORMAL, normal);
			this.getMPInternalVariables(mpt.getLabel(), (IVector) this.getRepresentation().getConstitutiveVariables().get(MicroplaneDegenerationPTV.GENERALIZED_STRAINS));
			IMatrix aux = mpt.getCm().mountCt(mpt.getContinuousPointModel(), mpt.getMaterial(), mpt.getConstitutiveVariables());
			IMatrix aux1 = this.getRepresentation().getAnalysisModel().reducedTensor(aux);
			aux1.setScale(mpt.getWgt());
			ct.add(aux1);
		}
		ct.scale(factor);
		aux6.transpose(ct);
		ct.add(ct, aux6);
		ct.scale(0.5);
		ct.add(aux5);
		return ct;
	}

	/** {@inheritDoc} */ 
	@Override
	public IMatrix mountCs() throws Exception {
		IMatrix cs = new IMatrix(this.getRepresentation().getAnalysisModel().getNumberOfDualInternalVariables(), this.getRepresentation().getAnalysisModel().getNumberOfInternalVariables());
		cs.setZero();
		double factor = 6.0 / this.getRadius();
		//IMatrix m = ((MicroplaneConstModelPTV) this.getMaterialPoint(0).getCm()).getM(this.getMaterialPoint(0).getConstitutiveVariablesMap());
		double volGrad = ((MicroplaneConstModelPTV) this.getMaterialPoint(0).getCm()).checkVolLoading(((MicroplaneDamageMaterial) this.getMaterialPoint(0).getMaterial()), ((MicroplanePointModelPTV) this.getMaterialPoint(0).getContinuousPointModel()), this.getMaterialPoint(0).getConstitutiveVariablesMap()).getElement(1);		
		IVector i = new IVector(6);
		IVector vol = ((MicroplanePointModelPTV) this.getMaterialPoint(0).getContinuousPointModel()).getVolInternalVariableOperator();
		i.scale(3.0, vol);
		IMatrix aux2 = new IMatrix(6, 1);
		IMatrix aux3 = i.toMatrix();
		aux2.transpose(aux3);	
		IMatrix aux4 = aux3.kroneckerProduct(aux2);
		aux4.scale(volGrad / 3.0);
		IMatrix aux5 = this.getRepresentation().getAnalysisModel().reducedTensor(aux4);
		ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
		while (mps.hasNext()) {
			MicroplaneMaterialPoint mpt = (MicroplaneMaterialPoint) mps.next();
			IVector normal = mpt.getNormal();
			mpt.setConstitutiveVariables(MicroplaneConstModelPTV.NORMAL, normal);
			this.getMPInternalVariables(mpt.getLabel(), (IVector) this.getRepresentation().getConstitutiveVariables().get(MicroplaneDegenerationPTV.GENERALIZED_STRAINS));
			IMatrix aux = mpt.getCm().mountCs(mpt.getContinuousPointModel(), mpt.getMaterial(), mpt.getConstitutiveVariables());
			IMatrix aux1 = this.getRepresentation().getAnalysisModel().reducedTensor(aux);
			aux1.setScale(mpt.getWgt());
			cs.add(aux1);
		}
		cs.scale(factor);
		cs.add(aux5);
		return cs;
	}

	/** {@inheritDoc} */ 
	@Override
	public void init() {
		this.getRepresentation().setConstitutiveVariables(new HashMap<Object, Object>(1));
		this.getRepresentation().setPreviousVariables(new HashMap<Object, Object>(1));
		this.getRepresentation().getPreviousVariables().put(MicroplaneDegenerationOzboltPTV.GENERALIZED_STRAINS, new IVector(this.getRepresentation().getAnalysisModel().getNumberOfInternalVariables()));
		this.getRepresentation().getConstitutiveVariables().put(MicroplaneDegenerationOzboltPTV.GENERALIZED_STRAINS, new IVector(this.getRepresentation().getAnalysisModel().getNumberOfInternalVariables()));
		this.getRepresentation().getConstitutiveVariables().put(MicroplaneDegenerationOzboltPTV.GENERALIZED_STRESS, new IVector(this.getRepresentation().getAnalysisModel().getNumberOfDualInternalVariables()));
		ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
		while (mps.hasNext()) {
			MaterialPoint mp = mps.next();
			mp.init();
		}
	}

	/** {@inheritDoc} */ 
	@Override
	public void update() {
		this.getRepresentation().getPreviousVariables().put(MicroplaneDegenerationOzboltPTV.GENERALIZED_STRAINS, this.getRepresentation().getConstitutiveVariables().get(MicroplaneDegenerationOzboltPTV.GENERALIZED_STRAINS));
		ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
		while (mps.hasNext()) {
			MaterialPoint mp = mps.next();
			mp.update();
		}
	}

	/** {@inheritDoc} */ 
	@Override
	public IVector getMPInternalVariables(String mplabel, IVector dgintvar) {
		IVector mpintvar = new IVector(4);
		IMatrix def = this.getRepresentation().getAnalysisModel().getInternalVariablesTensor(dgintvar, this.getMaterial().getPs());
		IVector aux = new IVector(6);
		aux.setElement(0, def.getElement(0, 0));
		aux.setElement(1, def.getElement(1, 1));
		aux.setElement(2, def.getElement(2, 2));
		aux.setElement(3, def.getElement(0, 1));
		aux.setElement(4, def.getElement(0, 2));
		aux.setElement(5, def.getElement(1, 2));
		IVector ddgintvar = new IVector(dgintvar.getSize());
		ddgintvar.sub(dgintvar, (IVector) this.getRepresentation().getPreviousVariables(MicroplaneDegenerationOzboltPTV.GENERALIZED_STRAINS));
		IMatrix ddef = this.getRepresentation().getAnalysisModel().getInternalVariablesTensor(ddgintvar, this.getMaterial().getPs());
		IVector aux2 = new IVector(6);
		aux2.setElement(0, ddef.getElement(0, 0));
		aux2.setElement(1, ddef.getElement(1, 1));
		aux2.setElement(2, ddef.getElement(2, 2));
		aux2.setElement(3, ddef.getElement(0, 1));
		aux2.setElement(4, ddef.getElement(0, 2));
		aux2.setElement(5, ddef.getElement(1, 2));
		MicroplaneMaterialPoint mp = (MicroplaneMaterialPoint) this.getMaterialPoint(mplabel);
		IVector normal = mp.getNormal();
		IVector v = ((MicroplanePointModelPTV) mp.getContinuousPointModel()).getVolInternalVariableOperator();
		double defVol = v.dot(aux);
		mpintvar.setElement(0, defVol);
		IVector d = ((MicroplanePointModelPTV) mp.getContinuousPointModel()).getDevInternalVariableOperator(normal);
		double defDev = d.dot(aux);
		IVector psi = this.discontinuityFunction(defDev, defVol, mp.getMaterial());
		mpintvar.setElement(1, defDev * psi.getElement(0));
		mpintvar.setElement(2, this.tanStrainComponents(normal.getElement(0), normal.getElement(1), normal.getElement(2), aux, aux2, mp.getLabel()).getElement(0) * psi.getElement(1));
		mpintvar.setElement(3, this.tanStrainComponents(normal.getElement(0), normal.getElement(1), normal.getElement(2), aux, aux2, mp.getLabel()).getElement(1) * psi.getElement(1));
		mp.setConstitutiveVariables(MicroplaneConstModelOzboltPTV.STRAINS, mpintvar);
		IVector mpdintvar = new IVector(4);
		double ddefVol = v.dot(aux2);
		mpdintvar.setElement(0, ddefVol);
		double ddefDev = d.dot(aux2);
		mpdintvar.setElement(1, ddefDev * psi.getElement(0));
		mpdintvar.setElement(2, this.tanStrainComponents(normal.getElement(0), normal.getElement(1), normal.getElement(2), aux, aux2, mp.getLabel()).getElement(2) * psi.getElement(1));
		mpdintvar.setElement(3, this.tanStrainComponents(normal.getElement(0), normal.getElement(1), normal.getElement(2), aux, aux2, mp.getLabel()).getElement(3) * psi.getElement(1));
		mp.setConstitutiveVariables(MicroplaneConstModelOzboltPTV.INC_STRAINS, mpdintvar);
		return mpintvar;
	}

	/** {@inheritDoc} */ 
	@Override
	public Object clone() throws CloneNotSupportedException {
		MicroplaneDegenerationOzboltPTV mpdg = new MicroplaneDegenerationOzboltPTV();
		mpdg.setLabel(this.getLabel());
		mpdg.setOriginalLabel(this.getOriginalLabel());
		mpdg.setRepresentation(this.getRepresentation());
		mpdg.setMaterial(this.getMaterial());
		mpdg.setNumMaxMicroplanes(this.getNumMaxMicroplanes());
		mpdg.setRadius(this.getRadius());
		return mpdg;
	}

	/** It calculates the discontinuity functions that introduces a relaxes the kinematic constraint.
	 * @param ed  Deviatoric strain.
	 * @param mat The material's microplane.
	 * @param ev  Volumetric strain.
	 * @return The discontinuity functions that introduces a relaxes the kinematic constraint.
	 */
	public IVector discontinuityFunction(double ed, double ev, Material mat) {
		IVector functions = new IVector(2);
		double psiDev = 0.0;
		double psiTan = 0.0;
		double princS1Min = -60.0;
		double f = 0.0;
		double princStress1 = this.getRepresentation().getAnalysisModel().getPrincipalDualInternalVariables((IVector) this.getRepresentation().getConstitutiveVariables(MicroplaneDegenerationOzboltPTV.GENERALIZED_STRESS)).getElement(0);
		if ((princStress1 >= princS1Min) && (princStress1 <= 0.0)) {
			double aux = Math.abs(princStress1 / princS1Min);
			double pi2 = Math.PI / 2.0;
			f = 1.0 - Math.sin(pi2 * aux);
		}
		if (princStress1 > 0.0) {
			f = 1.0; 
		}
		if (princStress1 < princS1Min) {
			f = 0.0; 
		}
		// Deviatoric component
		if ((ed < 0.0) && (ev > 0.0) && (princStress1 > princS1Min)) {
			double a = Math.pow(Math.abs(f * ev / mat.getMaterialValues(MicroplaneDamageMaterial.A1)), mat.getMaterialValues(MicroplaneDamageMaterial.M));
			if (a > 700) {
				a = 700; 
			}
			psiDev = Math.exp(-a);
		} else {
			psiDev = 1.0;
		}    
		// Shear component
		if ((ev > 0.0) && (princStress1 > princS1Min)) {
			double a =  Math.pow(Math.abs(f * ev / mat.getMaterialValues(MicroplaneDamageMaterial.A1)), mat.getMaterialValues(MicroplaneDamageMaterial.M));
			if (a > 700) {
				a = 700;
			} 
			psiTan = Math.exp(-a);
		} else {
			psiTan = 1.0;
		}
		functions.setElement(0, psiDev);
		functions.setElement(1, psiTan);
		return functions;
	}

	/** Return the tangential strain components and its increments.
	 * @param n1  The component of the normal vector to microplane in the direction 1.
	 * @param n2  The component of the normal vector to microplane in the direction 2.
	 * @param n3  The component of the normal vector to microplane in the direction 3.
	 * @param strain The strain vector.
	 * @param dStrain The increment strain vector.
	 * @param mplabel The label's microplane. 
	 * @return The tangential strain components and its increments.
	 */
	public IVector tanStrainComponents(double n1, double n2, double n3, IVector strain, IVector dStrain, String mplabel) {
		MicroplaneMaterialPoint mp = (MicroplaneMaterialPoint) this.getMaterialPoint(mplabel);
		IVector tanStrainComponents = new IVector(4);
		if ((n1 == 0.0) && (n2 == 0.0)) {
			mp.setConstitutiveVariables(MicroplaneConstModelOzboltPTV.M1, 1.0);
			mp.setConstitutiveVariables(MicroplaneConstModelOzboltPTV.M2, 0.0);
			mp.setConstitutiveVariables(MicroplaneConstModelOzboltPTV.M3, 0.0);
		} else {
			mp.setConstitutiveVariables(MicroplaneConstModelOzboltPTV.M1, n2 / Math.sqrt(n1 * n1 + n2 * n2));
			mp.setConstitutiveVariables(MicroplaneConstModelOzboltPTV.M2, -n1 / Math.sqrt(n1 * n1 + n2 * n2));
			mp.setConstitutiveVariables(MicroplaneConstModelOzboltPTV.M3, 0.0);

		}
		double m1 = (Double) mp.getConstitutiveVariables(MicroplaneConstModelOzboltPTV.M1);
		double m2 = (Double) mp.getConstitutiveVariables(MicroplaneConstModelOzboltPTV.M2);
		double m3 = (Double) mp.getConstitutiveVariables(MicroplaneConstModelOzboltPTV.M3);
		double k1 = m2 * n3 - m3 * n2;
		double k2 = m3 * n1 - m1 * n3;
		double k3 = m1 * n2 - m2 * n1;
		mp.setConstitutiveVariables(MicroplaneConstModelOzboltPTV.K1, k1);
		mp.setConstitutiveVariables(MicroplaneConstModelOzboltPTV.K2, k2);
		mp.setConstitutiveVariables(MicroplaneConstModelOzboltPTV.K3, k3);
		double eM  = strain.getElement(0) * m1 * n1 + strain.getElement(1) * m2 * n2 + strain.getElement(2) * m3 * n3 + strain.getElement(3) * (m1 * n2 + m2 * n1) 
		+ strain.getElement(4) * (m1 * n3 + m3 * n1) + strain.getElement(5) * (m2 * n3 + m3 * n2);
		double eL  = strain.getElement(0) * k1 * n1 + strain.getElement(1) * k2 * n2 + strain.getElement(2) * k3 * n3 + strain.getElement(3) * (k1 * n2 + k2 * n1) 
		+ strain.getElement(4) * (k1 * n3 + k3 * n1) + strain.getElement(5) * (k2 * n3 + k3 * n2);
		double deM  = dStrain.getElement(0) * m1 * n1 + dStrain.getElement(1) * m2 * n2 + dStrain.getElement(2) * m3 * n3 + dStrain.getElement(3) * (m1 * n2 + m2 * n1) 
		+ dStrain.getElement(4) * (m1 * n3 + m3 * n1) + dStrain.getElement(5) * (m2 * n3 + m3 * n2);
		double deL  = dStrain.getElement(0) * k1 * n1 + dStrain.getElement(1) * k2 * n2 + dStrain.getElement(2) * k3 * n3 + dStrain.getElement(3) * (k1 * n2 + k2 * n1) 
		+ dStrain.getElement(4) * (k1 * n3 + k3 * n1) + dStrain.getElement(5) * (k2 * n3 + k3 * n2);
		if (eM < 10e-300) {
			eM = 10e-300; 
		}
		if (deM < 10e-300) {
			deM = 10e-300; 
		}
		if (eL < 10e-300) {
			eL = 10e-300;
		}
		if (deL < 10e-300) {
			deL = 10e-300;
		}
		tanStrainComponents.setElement(0, eM);
		tanStrainComponents.setElement(1, eL);
		tanStrainComponents.setElement(2, deM);
		tanStrainComponents.setElement(3, deL);
		return tanStrainComponents;
	}



}
