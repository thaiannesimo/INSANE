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

import br.ufmg.dees.insane.continuousPointModel.MicroplanePointModel;
import br.ufmg.dees.insane.continuousPointModel.MicroplanePointModelPTV;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.MicroplaneConstModel;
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
		this.getRepresentation().getConstitutiveVariables().put(MicroplaneDegeneration.GENERALIZED_STRAINS, v);
		IVector aux1 = new IVector(this.getRepresentation().getAnalysisModel().getNumberOfDualInternalVariables());
		IVector aux2 = new IVector(this.getRepresentation().getAnalysisModel().getNumberOfDualInternalVariables());
		IVector aux3 = new IVector(this.getRepresentation().getAnalysisModel().getNumberOfDualInternalVariables());
		IVector stress = new IVector(this.getRepresentation().getAnalysisModel().getNumberOfDualInternalVariables());
		IVector shearStress = new IVector(3);
		IVector stressMicroplane = new IVector(5);
		IVector i = new IVector(6);
		IVector n = new IVector(6);
		double factor = 6.0 / this.getRadius();
		IVector vol = ((MicroplanePointModel) this.getMaterialPoint(0).getContinuousPointModel()).getVolInternalVariableOperator();
		i.scale(3.0, vol);
		this.getMPInternalVariables(this.getMaterialPoint(0).getLabel(), (IVector) this.getRepresentation().getConstitutiveVariables().get(MicroplaneDegeneration.GENERALIZED_STRAINS));
		aux1.scale(this.getMaterialPoint(0).getCm().mountDualInternalVariableVector(v, ((MicroplanePointModel) this.getMaterialPoint(0).getContinuousPointModel()), this.getMaterialPoint(0).getMaterial(), this.getMaterialPoint(0).getConstitutiveVariables(), this.getMaterialPoint(0).getPreviousVariables()).getElement(0), this.getRepresentation().getAnalysisModel().reducedVector(i));
		ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
		while (mps.hasNext()) {
			MicroplaneMaterialPoint mpt = (MicroplaneMaterialPoint) mps.next();
			IVector normal = mpt.getNormal();
			this.getMPInternalVariables(mpt.getLabel(), (IVector) this.getRepresentation().getConstitutiveVariables().get(MicroplaneDegeneration.GENERALIZED_STRAINS));
			stressMicroplane = mpt.getCm().mountDualInternalVariableVector(v, mpt.getContinuousPointModel(), mpt.getMaterial(), mpt.getConstitutiveVariables(), mpt.getPreviousVariables());
			IVector d = ((MicroplanePointModel) mpt.getContinuousPointModel()).getDevInternalVariableOperator(normal);
			n.add(vol, d);
			aux2.scale(stressMicroplane.getElement(1), this.getRepresentation().getAnalysisModel().reducedVector(n));
			shearStress.setElement(0, stressMicroplane.getElement(2));
			shearStress.setElement(1, stressMicroplane.getElement(3));
			shearStress.setElement(2, stressMicroplane.getElement(4));
			aux3.add(aux2, this.getRepresentation().getAnalysisModel().reducedVector(((MicroplanePointModel) mpt.getContinuousPointModel()).getTSimMulStress(shearStress, normal)));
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
		IMatrix c = new IMatrix(this.getRepresentation().getAnalysisModel().getNumberOfDualInternalVariables(), this.getRepresentation().getAnalysisModel().getNumberOfInternalVariables());
		c.setZero();
		double factor = 6.0 / this.getRadius();
		double volGrad = ((MicroplaneDamageMaterial) this.getMaterialPoint(0).getMaterial()).getEvo() * ((MicroplaneDamageMaterial) this.getMaterialPoint(0).getMaterial()).volDamageGrad(0.0, this.getMPInternalVariables(this.getMaterialPoint(0).getLabel(), (IVector) this.getRepresentation().getConstitutiveVariables().get(MicroplaneDegeneration.GENERALIZED_STRAINS)).getElement(0));
		IVector i = new IVector(6);
		IVector vol = ((MicroplanePointModel) this.getMaterialPoint(0).getContinuousPointModel()).getVolInternalVariableOperator();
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
			mpt.setConstitutiveVariables(MicroplaneConstModel.NORMAL, normal);
			this.getMPInternalVariables(mpt.getLabel(), (IVector) this.getRepresentation().getConstitutiveVariables().get(MicroplaneDegeneration.GENERALIZED_STRAINS));
			IMatrix aux = mpt.getCm().mountC(mpt.getContinuousPointModel(), mpt.getMaterial(), mpt.getConstitutiveVariables());
			IMatrix aux1 = this.getRepresentation().getAnalysisModel().reducedTensor(aux);
			aux1.setScale(mpt.getWgt());
			c.add(aux1);
		}
		c.scale(factor);
		c.add(aux5);
		return c;
	}

	/** {@inheritDoc} */ 
	@Override
	public IMatrix mountCt() throws Exception {
		IMatrix ct = new IMatrix(this.getRepresentation().getAnalysisModel().getNumberOfDualInternalVariables(), this.getRepresentation().getAnalysisModel().getNumberOfInternalVariables());
		ct.setZero();
		double factor = 6.0 / this.getRadius();
		double volGrad = ((MicroplaneDamageMaterial) this.getMaterialPoint(0).getMaterial()).getEvo() * ((MicroplaneDamageMaterial) this.getMaterialPoint(0).getMaterial()).volDamageGrad(0.0, this.getMPInternalVariables(this.getMaterialPoint(0).getLabel(), (IVector) this.getRepresentation().getConstitutiveVariables().get(MicroplaneDegeneration.GENERALIZED_STRAINS)).getElement(0));
		IVector i = new IVector(6);
		IVector vol = ((MicroplanePointModel) this.getMaterialPoint(0).getContinuousPointModel()).getVolInternalVariableOperator();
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
			mpt.setConstitutiveVariables(MicroplaneConstModel.NORMAL, normal);
			this.getMPInternalVariables(mpt.getLabel(), (IVector) this.getRepresentation().getConstitutiveVariables().get(MicroplaneDegeneration.GENERALIZED_STRAINS));
			IMatrix aux = mpt.getCm().mountC(mpt.getContinuousPointModel(), mpt.getMaterial(), mpt.getConstitutiveVariables());
			IMatrix aux1 = this.getRepresentation().getAnalysisModel().reducedTensor(aux);
			aux1.setScale(mpt.getWgt());
			ct.add(aux1);
		}
		ct.scale(factor);
		ct.add(aux5);
		return ct;
	}

	/** {@inheritDoc} */ 
	@Override
	public IMatrix mountCs() throws Exception {
		IMatrix cs = new IMatrix(this.getRepresentation().getAnalysisModel().getNumberOfDualInternalVariables(), this.getRepresentation().getAnalysisModel().getNumberOfInternalVariables());
		cs.setZero();
		double factor = 6.0 / this.getRadius();
		double volGrad = ((MicroplaneDamageMaterial) this.getMaterialPoint(0).getMaterial()).getEvo() * ((MicroplaneDamageMaterial) this.getMaterialPoint(0).getMaterial()).volDamageGrad(0.0, this.getMPInternalVariables(this.getMaterialPoint(0).getLabel(), (IVector) this.getRepresentation().getConstitutiveVariables().get(MicroplaneDegeneration.GENERALIZED_STRAINS)).getElement(0));
		IVector i = new IVector(6);
		IVector vol = ((MicroplanePointModel) this.getMaterialPoint(0).getContinuousPointModel()).getVolInternalVariableOperator();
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
			mpt.setConstitutiveVariables(MicroplaneConstModel.NORMAL, normal);
			this.getMPInternalVariables(mpt.getLabel(), (IVector) this.getRepresentation().getConstitutiveVariables().get(MicroplaneDegenerationPTV.GENERALIZED_STRAINS));
			IMatrix aux = mpt.getCm().mountC(mpt.getContinuousPointModel(), mpt.getMaterial(), mpt.getConstitutiveVariables());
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
		MicroplaneMaterialPoint mp = (MicroplaneMaterialPoint) this.getMaterialPoint(mplabel);
		IVector normal = mp.getNormal();
		IVector v = ((MicroplanePointModelPTV) mp.getContinuousPointModel()).getVolInternalVariableOperator();
		IVector aux = this.getRepresentation().getAnalysisModel().reducedVector(v);
		double defVol = aux.dot(dgintvar);
		mpintvar.setElement(0, defVol);
		IVector d = ((MicroplanePointModelPTV) mp.getContinuousPointModel()).getDevInternalVariableOperator(normal);
		IVector aux2 = this.getRepresentation().getAnalysisModel().reducedVector(d);
		double defDev = aux2.dot(dgintvar);
		mpintvar.setElement(1, defDev);
		IMatrix def = this.getRepresentation().getAnalysisModel().getInternalVariablesTensor(dgintvar, this.getMaterial().getPs());
		IVector defTan = ((MicroplanePointModelPTV) mp.getContinuousPointModel()).getTanInternalVariable(def, normal);
		mpintvar.setElement(2, defTan.getElement(0));
		mpintvar.setElement(3, defTan.getElement(1));
		mpintvar.setElement(4, defTan.getElement(2));
		mp.setConstitutiveVariables(MicroplaneConstModelPTV.STRAINS, mpintvar);
		IVector mpdintvar = new IVector(5);
		IVector ddgintvar = new IVector(dgintvar.getSize());
		ddgintvar.sub(dgintvar, (IVector) this.getRepresentation().getPreviousVariables(MicroplaneDegenerationPTV.GENERALIZED_STRAINS));
		double ddefVol = aux.dot(ddgintvar);
		mpdintvar.setElement(0, ddefVol);
		double ddefDev = aux2.dot(ddgintvar);
		mpdintvar.setElement(1, ddefDev);
		IMatrix ddef = this.getRepresentation().getAnalysisModel().getInternalVariablesTensor(ddgintvar, this.getMaterial().getPs());
		IVector ddefTan = ((MicroplanePointModelPTV) mp.getContinuousPointModel()).getTanInternalVariable(ddef, normal);
		mpdintvar.setElement(2, ddefTan.getElement(0));
		mpdintvar.setElement(3, ddefTan.getElement(1));
		mpdintvar.setElement(4, ddefTan.getElement(2));
		mp.setConstitutiveVariables(MicroplaneConstModelPTV.INC_STRAINS, mpdintvar);
		return mpintvar;
	}

	
}
