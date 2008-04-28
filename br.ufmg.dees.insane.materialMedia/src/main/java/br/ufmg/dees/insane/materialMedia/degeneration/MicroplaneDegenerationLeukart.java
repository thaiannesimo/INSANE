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
import br.ufmg.dees.insane.continuousPointModel.MicroplanePointModelLeukart;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.MicroplaneConstModelLeukart;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.MicroplaneConstModelOzbolt;
import br.ufmg.dees.insane.materialMedia.material.Leukart;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.material.MicroplaneMaterial;
import br.ufmg.dees.insane.materialMedia.materialPoint.MaterialPoint;
import br.ufmg.dees.insane.materialMedia.materialPoint.MicroplaneMaterialPoint;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;

/**
 * @author Jamile Fuina, Roque Pitangueira
 * 15/04/2008
 */
public class MicroplaneDegenerationLeukart extends MicroplaneDegeneration {

	private static final long serialVersionUID = 1L;

	/** It indicates if is the first iteration of first step of process incremental iterative.*/
	private int iterationFirst;

	/** The generalized stress of the MicroplaneDegeneration.*/
	public static final String GENERALIZED_STRESS = "GENERALIZED_STRESS";
	
	/** 
	 * The constructor.
	 */
	public MicroplaneDegenerationLeukart() {
		this.setMicroplaneCM(new MicroplaneConstModelLeukart());
		this.setMicroplanePM(new MicroplanePointModelLeukart());
	}
	
	/** {@inheritDoc} */
	@Override
	public IVector mountDualInternalVariableVector(IVector v) throws Exception {
		this.getRepresentation().getConstitutiveVariables().put(MicroplaneDegenerationLeukart.GENERALIZED_STRAINS, v);
		IVector stress = new IVector(this.getRepresentation().getAnalysisModel().getNumberOfDualInternalVariables());
		ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
		while (mps.hasNext()) {
			MicroplaneMaterialPoint mpt = (MicroplaneMaterialPoint) mps.next();
			this.getMPInternalVariables(mpt.getLabel(), v);
			this.damageMultiplier(mpt.getLabel());
			this.damageParameter(mpt.getMaterial(), (Double) mpt.getConstitutiveVariables(MicroplaneConstModelLeukart.KMIC), mpt.getPreviousVariablesMap(), mpt.getLabel());
			mpt.getCm().mountDualInternalVariable(v, mpt.getContinuousPointModel(), mpt.getMaterial(), mpt.getConstitutiveVariablesMap(), mpt.getPreviousVariablesMap());
		}
		stress.mul(this.mountCs(), v);
		return stress;	
		}

	/** {@inheritDoc} */
	@Override
	public IMatrix mountC() throws Exception {
		Representation repr = this.getRepresentation();
		AnalysisModel am = repr.getAnalysisModel();
		return ((MicroplaneConstModelLeukart) this.getMaterialPoint(0).getCm()).mountC(am, this.getMaterial(), null);
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix mountCt() throws Exception {
		if (this.iterationFirst != 1) {
			IMatrix ct = new IMatrix(this.getRepresentation().getAnalysisModel().getNumberOfDualInternalVariables(), this.getRepresentation().getAnalysisModel().getNumberOfInternalVariables());
			ct.setZero();
			Tensor aux1 = new Tensor(4);
			double factor = 3.0 / this.getRadius();
			ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
			while (mps.hasNext()) {
				MicroplaneMaterialPoint mpt = (MicroplaneMaterialPoint) mps.next();
				IVector normal = mpt.getNormal();
				mpt.setConstitutiveVariables(MicroplaneConstModelOzbolt.NORMAL, normal);
				Tensor aux2 = mpt.getCm().mountConstTan(mpt.getContinuousPointModel(), mpt.getMaterial(), mpt.getConstitutiveVariables(), mpt.getPreviousVariables());
				aux2.scale(mpt.getWgt());
				aux1.add(aux2);
			}
			aux1.scale(factor);
			IMatrix aux3 = this.symmetrizationTensor(aux1);
			ct = this.getRepresentation().getAnalysisModel().reducedTensor(aux3);
			return ct;
		} else {
			this.iterationFirst = 0;
			return this.mountC();
		}

	}

	/** {@inheritDoc} */
	@Override
	public IMatrix mountCs() throws Exception {
		if (this.iterationFirst != 1) {
			IMatrix cs = new IMatrix(this.getRepresentation().getAnalysisModel().getNumberOfDualInternalVariables(), this.getRepresentation().getAnalysisModel().getNumberOfInternalVariables());
			cs.setZero();
			Tensor aux1 = new Tensor(4); 
			double factor = 3.0 / this.getRadius();
			ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
			while (mps.hasNext()) {
				MicroplaneMaterialPoint mpt = (MicroplaneMaterialPoint) mps.next();
				IVector normal = mpt.getNormal();
				mpt.setConstitutiveVariables(MicroplaneConstModelLeukart.NORMAL, normal);
				Tensor aux2 = mpt.getCm().mountConstSec(mpt.getContinuousPointModel(), mpt.getMaterial(), mpt.getConstitutiveVariables());
				aux2.scale(mpt.getWgt());
				aux1.add(aux2);
			}
			aux1.scale(factor);
			IMatrix aux3 = this.symmetrizationTensor(aux1);
			cs = this.getRepresentation().getAnalysisModel().reducedTensor(aux3);
			return cs;
		} else {
			this.iterationFirst = 0;
			return this.mountC();
		}
	}

	/** {@inheritDoc} */
	@Override
	public void init() {
		this.iterationFirst = 1;
		this.getRepresentation().setConstitutiveVariables(new HashMap<Object, Object>(2));
		this.getRepresentation().setPreviousVariables(new HashMap<Object, Object>(2));
		this.getRepresentation().getPreviousVariables().put(MicroplaneDegenerationLeukart.GENERALIZED_STRAINS, new IVector(this.getRepresentation().getAnalysisModel().getNumberOfInternalVariables()));
		this.getRepresentation().getConstitutiveVariables().put(MicroplaneDegenerationLeukart.GENERALIZED_STRAINS, new IVector(this.getRepresentation().getAnalysisModel().getNumberOfInternalVariables()));
		this.getRepresentation().getPreviousVariables().put(MicroplaneDegenerationLeukart.GENERALIZED_STRESS, new IVector(this.getRepresentation().getAnalysisModel().getNumberOfDualInternalVariables()));
		this.getRepresentation().getConstitutiveVariables().put(MicroplaneDegenerationLeukart.GENERALIZED_STRESS, new IVector(this.getRepresentation().getAnalysisModel().getNumberOfDualInternalVariables()));
		ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
		while (mps.hasNext()) {
			MaterialPoint mp = mps.next();
			mp.init();
		}
	}

	/** {@inheritDoc} */
	@Override
	public void update() {
		this.getRepresentation().getPreviousVariables().put(MicroplaneDegenerationLeukart.GENERALIZED_STRAINS, this.getRepresentation().getConstitutiveVariables().get(MicroplaneDegenerationLeukart.GENERALIZED_STRAINS));
		this.getRepresentation().getPreviousVariables().put(MicroplaneDegenerationLeukart.GENERALIZED_STRESS, this.getRepresentation().getConstitutiveVariables().get(MicroplaneDegenerationLeukart.GENERALIZED_STRESS));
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
		MicroplaneMaterialPoint mp = (MicroplaneMaterialPoint) this.getMaterialPoint(mplabel);
		IVector normal = mp.getNormal();
		Tensor v = ((MicroplanePointModelLeukart) mp.getContinuousPointModel()).getVolInternalVariableOperator();
		IMatrix aux = this.getRepresentation().getAnalysisModel().toTensor(dgintvar);
		Tensor e = ((MicroplanePointModelLeukart) mp.getContinuousPointModel()).toTensor(aux);
		Tensor ev = v.ijDOTij(e);
		Tensor dev = ((MicroplanePointModelLeukart) mp.getContinuousPointModel()).getDevInternalVariableOperator(normal);
		Tensor ed = dev.ijkDOTij(e);
		mpintvar.setElement(0, ((MicroplanePointModelLeukart) mp.getContinuousPointModel()).toMatrix(ev).getElement(0, 0));
		mpintvar.setElement(1, ((MicroplanePointModelLeukart) mp.getContinuousPointModel()).toMatrix(ed).getElement(0, 0));
		mpintvar.setElement(2, ((MicroplanePointModelLeukart) mp.getContinuousPointModel()).toMatrix(ed).getElement(1, 0));
		mpintvar.setElement(3, ((MicroplanePointModelLeukart) mp.getContinuousPointModel()).toMatrix(ed).getElement(2, 0));
		mp.setConstitutiveVariables(MicroplaneConstModelLeukart.STRAINS, mpintvar);
		IVector mpdintvar = new IVector(4);
		mpdintvar.setElement(0, ((IVector) mp.getConstitutiveVariables(MicroplaneConstModelOzbolt.STRAINS)).getElement(0) - ((IVector) mp.getPreviousVariables(MicroplaneConstModelOzbolt.STRAINS)).getElement(0));
		mpdintvar.setElement(1, ((IVector) mp.getConstitutiveVariables(MicroplaneConstModelOzbolt.STRAINS)).getElement(1) - ((IVector) mp.getPreviousVariables(MicroplaneConstModelOzbolt.STRAINS)).getElement(1));
		mpdintvar.setElement(2, ((IVector) mp.getConstitutiveVariables(MicroplaneConstModelOzbolt.STRAINS)).getElement(2) - ((IVector) mp.getPreviousVariables(MicroplaneConstModelOzbolt.STRAINS)).getElement(2));
		mpdintvar.setElement(3, ((IVector) mp.getConstitutiveVariables(MicroplaneConstModelOzbolt.STRAINS)).getElement(3) - ((IVector) mp.getPreviousVariables(MicroplaneConstModelOzbolt.STRAINS)).getElement(3));
		mp.setConstitutiveVariables(MicroplaneConstModelOzbolt.INC_STRAINS, mpdintvar);
		this.equivalentStrain(ev, ed, mp.getMaterial());
		return mpintvar;
	}

	/** {@inheritDoc} */
	@Override
	public Object clone() throws CloneNotSupportedException {
		MicroplaneDegenerationLeukart mpdg = new MicroplaneDegenerationLeukart();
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
		double kmic = 0.0;
		if (((Double) mp.getConstitutiveVariables(MicroplaneConstModelLeukart.EQUIVALENTSTRAIN)) > ((Double) mp.getPreviousVariables(MicroplaneConstModelLeukart.KMIC))) {
			kmic = ((Double) mp.getConstitutiveVariables(MicroplaneConstModelLeukart.EQUIVALENTSTRAIN));
		} else {
			kmic = ((Double) mp.getPreviousVariables(MicroplaneConstModelLeukart.KMIC));
		}
		mp.setConstitutiveVariables(MicroplaneConstModelLeukart.KMIC, kmic);
	}
	
	/** It calculates the equivalent strain according to the modified von Mises.
	 * @param ed  Deviatoric strain vector.
	 * @param mat The material's microplane.
	 * @param ev  Volumetric strain.
	 */
	public void equivalentStrain(Tensor ev, Tensor ed, Material mat) {
		ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
		while (mps.hasNext()) {	
			MicroplaneMaterialPoint mpt = (MicroplaneMaterialPoint) mps.next();
			Tensor aux1 = ev.scale(3.0 * ((Leukart) mat).getK0K1());
			Tensor aux2 = (ed.iDOTi(ed)).scale(1.5 * ((Leukart) mat).getK2());
			double aux3 = aux1.getElement(0, 0) + Math.sqrt(aux1.getElement(0, 0) * aux1.getElement(0, 0) + aux2.getElement(0, 0));
			mpt.setConstitutiveVariables(MicroplaneConstModelLeukart.EQUIVALENTSTRAIN, aux3);
		}
		
		
	}
	
	/** It calculates the damage variable that bounds between the value zero, which corresponds to the undamaged state and the value
	 * one, which defines the complete rupture of the material.
	 * @param mat The material's microplane.
	 * @param var The variable that represents the equivalent strain current or the maximum equivalent strain.
	 * @param previous  The map with the previous constitutive variables one, which defines the complete rupture of the material.
	 * @param mplabel The label's microplane.
	 */
	public void damageParameter(Material mat, double var, HashMap<Object, Object> previous, String mplabel) {
		MicroplaneMaterialPoint mp = (MicroplaneMaterialPoint) this.getMaterialPoint(mplabel);	
		double dmic = 0.0;
		double aux1 = mat.getMaterialValues(MicroplaneMaterial.KO) / var;
		double aux2 = mat.getMaterialValues(MicroplaneMaterial.ALFA) * Math.exp(mat.getMaterialValues(MicroplaneMaterial.BETA) * (mat.getMaterialValues(MicroplaneMaterial.KO) - var));
		dmic = 1.0 - aux1 * (1.0 - mat.getMaterialValues(MicroplaneMaterial.ALFA) + aux2);
		mp.setConstitutiveVariables(MicroplaneConstModelLeukart.DMIC, dmic);
	}
	
	

}
