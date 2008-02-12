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
import br.ufmg.dees.insane.materialMedia.constitutiveModel.MicroplaneConstModelPTV;
import br.ufmg.dees.insane.materialMedia.material.MicroplaneDamageMaterial;
import br.ufmg.dees.insane.materialMedia.materialPoint.MaterialPoint;
import br.ufmg.dees.insane.materialMedia.materialPoint.MicroplaneMaterialPoint;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;

/**
 * @author Jamile Fuina, Roque Pitangueira
 * 18/01/2007
 */
public class MicroplaneDegenerationPTV extends MicroplaneDegeneration {

	private static final long serialVersionUID = 1L;
	
	/** 
	 * The constructor.
	 */
	public MicroplaneDegenerationPTV() {
		this.setMicroplaneCM(new MicroplaneConstModelPTV());
		this.setMicroplanePM(new MicroplanePointModelPTV());
	}
	
	/** {@inheritDoc} */ 
	@Override
	public IVector mountDualInternalVariableVector(IVector v) throws Exception {
		this.getRepresentation().getConstitutiveVariables().put(MicroplaneDegenerationPTV.GENERALIZED_STRAINS, v);
		IVector aux1 = new IVector(this.getRepresentation().getAnalysisModel().getNumberOfDualInternalVariables());
		IVector aux2 = new IVector(this.getRepresentation().getAnalysisModel().getNumberOfDualInternalVariables());
		IVector aux3 = new IVector(this.getRepresentation().getAnalysisModel().getNumberOfDualInternalVariables());
		IVector stress = new IVector(this.getRepresentation().getAnalysisModel().getNumberOfDualInternalVariables());
		IVector shearStress = new IVector(3);
		IVector stressMicroplane = new IVector(5);
		IVector i = new IVector(6);
		IVector n = new IVector(6);
		double factor = 6.0 / this.getRadius();
		IVector vol = ((MicroplanePointModelPTV) this.getMaterialPoint(0).getContinuousPointModel()).getVolInternalVariableOperator();
		i.scale(3.0, vol);
		this.getMPInternalVariables(this.getMaterialPoint(0).getLabel(), (IVector) this.getRepresentation().getConstitutiveVariables().get(MicroplaneDegenerationPTV.GENERALIZED_STRAINS));
		aux1.scale(this.getMaterialPoint(0).getCm().mountDualInternalVariableVector(v, ((MicroplanePointModelPTV) this.getMaterialPoint(0).getContinuousPointModel()), this.getMaterialPoint(0).getMaterial(), this.getMaterialPoint(0).getConstitutiveVariables(), this.getMaterialPoint(0).getPreviousVariables()).getElement(0), this.getRepresentation().getAnalysisModel().reducedVector(i));
		ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
		while (mps.hasNext()) {
			MicroplaneMaterialPoint mpt = (MicroplaneMaterialPoint) mps.next();
			IVector normal = mpt.getNormal();
			this.getMPInternalVariables(mpt.getLabel(), (IVector) this.getRepresentation().getConstitutiveVariables().get(MicroplaneDegenerationPTV.GENERALIZED_STRAINS));
			stressMicroplane = mpt.getCm().mountDualInternalVariableVector(v, mpt.getContinuousPointModel(), mpt.getMaterial(), mpt.getConstitutiveVariables(), mpt.getPreviousVariables());
			IVector d = ((MicroplanePointModelPTV) mpt.getContinuousPointModel()).getDevInternalVariableOperator(normal);
			n.add(vol, d);
			aux2.scale(stressMicroplane.getElement(1), this.getRepresentation().getAnalysisModel().reducedVector(n));
			shearStress.setElement(0, stressMicroplane.getElement(2));
			shearStress.setElement(1, stressMicroplane.getElement(3));
			shearStress.setElement(2, stressMicroplane.getElement(4));
			aux3.add(aux2, this.getRepresentation().getAnalysisModel().reducedVector(((MicroplanePointModelPTV) mpt.getContinuousPointModel()).getTSimMulStress(shearStress, normal)));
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
		this.getRepresentation().getPreviousVariables().put(MicroplaneDegenerationPTV.GENERALIZED_STRAINS, new IVector(this.getRepresentation().getAnalysisModel().getNumberOfInternalVariables()));
		this.getRepresentation().getConstitutiveVariables().put(MicroplaneDegenerationPTV.GENERALIZED_STRAINS, new IVector(this.getRepresentation().getAnalysisModel().getNumberOfInternalVariables()));
		ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
		while (mps.hasNext()) {
			MaterialPoint mp = mps.next();
			mp.init();
		}
	}
	
	/** {@inheritDoc} */ 
	@Override
	public void update() {
		this.getRepresentation().getPreviousVariables().put(MicroplaneDegenerationPTV.GENERALIZED_STRAINS, this.getRepresentation().getConstitutiveVariables().get(MicroplaneDegenerationPTV.GENERALIZED_STRAINS));
		ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
		while (mps.hasNext()) {
			MaterialPoint mp = mps.next();
			mp.update();
		}
	}
	
	/** {@inheritDoc} */ 
	@Override
	public IVector getMPInternalVariables(String mplabel, IVector dgintvar) {
		IVector mpintvar = new IVector(5);
		IMatrix def = this.getRepresentation().getAnalysisModel().getInternalVariablesTensor(dgintvar, this.getMaterial().getPs());
		IVector aux = new IVector(6);
		aux.setElement(0, def.getElement(0, 0));
		aux.setElement(1, def.getElement(1, 1));
		aux.setElement(2, def.getElement(2, 2));
		aux.setElement(3, def.getElement(0, 1));
		aux.setElement(4, def.getElement(0, 2));
		aux.setElement(5, def.getElement(1, 2));
		MicroplaneMaterialPoint mp = (MicroplaneMaterialPoint) this.getMaterialPoint(mplabel);
		IVector normal = mp.getNormal();
		IVector v = ((MicroplanePointModelPTV) mp.getContinuousPointModel()).getVolInternalVariableOperator();
		double defVol = v.dot(aux);
		mpintvar.setElement(0, defVol);
		IVector d = ((MicroplanePointModelPTV) mp.getContinuousPointModel()).getDevInternalVariableOperator(normal);
		double defDev = d.dot(aux);
		mpintvar.setElement(1, defDev);
		double dn  = def.getElement(0, 0) * normal.getElement(0) * normal.getElement(0)  +   def.getElement(0, 1) * normal.getElement(0) * normal.getElement(1) + def.getElement(0, 2) * normal.getElement(0) * normal.getElement(2)
		+ def.getElement(1, 0) * normal.getElement(1) * normal.getElement(0) + def.getElement(1, 1) * normal.getElement(1) * normal.getElement(1)  +   def.getElement(1, 2) * normal.getElement(1) * normal.getElement(2)
		+ def.getElement(2, 0) * normal.getElement(2) * normal.getElement(0) + def.getElement(2, 1) * normal.getElement(2) * normal.getElement(1) + def.getElement(2, 2) * normal.getElement(2) * normal.getElement(2);
		IVector defTan = ((MicroplanePointModelPTV) mp.getContinuousPointModel()).getTanInternalVariable(def, normal, dn);
		mpintvar.setElement(2, defTan.getElement(0));
		mpintvar.setElement(3, defTan.getElement(1));
		mpintvar.setElement(4, defTan.getElement(2));
		mp.setConstitutiveVariables(MicroplaneConstModelPTV.STRAINS, mpintvar);
		IVector mpdintvar = new IVector(3);
		IVector ddgintvar = new IVector(dgintvar.getSize());
		ddgintvar.sub(dgintvar, (IVector) this.getRepresentation().getPreviousVariables(MicroplaneDegenerationPTV.GENERALIZED_STRAINS));
		IMatrix ddef = this.getRepresentation().getAnalysisModel().getInternalVariablesTensor(ddgintvar, this.getMaterial().getPs());
		IVector aux2 = new IVector(6);
		aux2.setElement(0, ddef.getElement(0, 0));
		aux2.setElement(1, ddef.getElement(1, 1));
		aux2.setElement(2, ddef.getElement(2, 2));
		aux2.setElement(3, ddef.getElement(0, 1));
		aux2.setElement(4, ddef.getElement(0, 2));
		aux2.setElement(5, ddef.getElement(1, 2));
		double ddefVol = v.dot(aux2);
		mpdintvar.setElement(0, ddefVol);
		double ddefDev = d.dot(aux2);
		mpdintvar.setElement(1, ddefDev);
		double ddn  = ddef.getElement(0, 0) * normal.getElement(0) * normal.getElement(0)  +   ddef.getElement(0, 1) * normal.getElement(0) * normal.getElement(1) + ddef.getElement(0, 2) * normal.getElement(0) * normal.getElement(2)
		+ ddef.getElement(1, 0) * normal.getElement(1) * normal.getElement(0) + ddef.getElement(1, 1) * normal.getElement(1) * normal.getElement(1)  +   ddef.getElement(1, 2) * normal.getElement(1) * normal.getElement(2)
		+ ddef.getElement(2, 0) * normal.getElement(2) * normal.getElement(0) + ddef.getElement(2, 1) * normal.getElement(2) * normal.getElement(1) + ddef.getElement(2, 2) * normal.getElement(2) * normal.getElement(2);
		IMatrix aux3 = new IMatrix(this.getRepresentation().getAnalysisModel().getNumberOfInternalVariables(), this.getRepresentation().getAnalysisModel().getNumberOfInternalVariables());
		aux3.add(def, ddef);
		double aux4 = dn + ddn;
		IVector ddefTan = ((MicroplanePointModelPTV) mp.getContinuousPointModel()).getTanInternalVariable(aux3, normal, aux4);
		double gama = Math.sqrt(mpintvar.getElement(2) * mpintvar.getElement(2) + mpintvar.getElement(3) * mpintvar.getElement(3) + mpintvar.getElement(4) * mpintvar.getElement(4));
		double dgama = Math.sqrt(ddefTan.getElement(0) * ddefTan.getElement(0) + ddefTan.getElement(1) * ddefTan.getElement(1) + ddefTan.getElement(2) * ddefTan.getElement(2));
		mpdintvar.setElement(2, dgama - gama);
		mp.setConstitutiveVariables(MicroplaneConstModelPTV.INC_STRAINS, mpdintvar);
		return mpintvar;
	}
	
	/** {@inheritDoc} */ 
	@Override
	public Object clone() throws CloneNotSupportedException {
		MicroplaneDegenerationPTV mpdg = new MicroplaneDegenerationPTV();
		mpdg.setLabel(this.getLabel());
		mpdg.setOriginalLabel(this.getOriginalLabel());
		mpdg.setRepresentation(this.getRepresentation());
		mpdg.setMaterial(this.getMaterial());
		mpdg.setNumMaxMicroplanes(this.getNumMaxMicroplanes());
		mpdg.setRadius(this.getRadius());
		return mpdg;
	}

	
}
