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
import br.ufmg.dees.insane.continuousPointModel.MicroplanePointLeukart;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.MicroplaneConstModelLeukart;
import br.ufmg.dees.insane.materialMedia.materialPoint.MaterialPoint;
import br.ufmg.dees.insane.materialMedia.materialPoint.MicroplaneMaterialPoint;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;

/**
 * @author Jamile Fuina, Roque Pitangueira
 * 15/04/2008
 */
public abstract class MicroplaneDegenerationLeukart extends MicroplaneDegeneration {

	private static final long serialVersionUID = 1L;

	/** It indicates if is the first iteration of first step of process incremental iterative.*/
	private int iterationFirst;
	
	
	
	/** {@inheritDoc} */
	@Override
	public IVector mountDualInternalVariableVector(IVector v) throws Exception {
		IVector stress = new IVector(this.getRepresentation().getAnalysisModel().getNumberOfDualInternalVariables());
		ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
		while (mps.hasNext()) {
			MicroplaneMaterialPoint mpt = (MicroplaneMaterialPoint) mps.next();
			this.getMPInternalVariables(mpt.getLabel(), v);
			this.damageMultiplier(mpt.getLabel());
			mpt.getCm().mountDualInternalVariableVector(v, mpt.getContinuousPointModel(), mpt.getMaterial(), mpt.getConstitutiveVariablesMap(), mpt.getPreviousVariablesMap());
		}
		IMatrix def = this.getRepresentation().getAnalysisModel().getInternalVariablesTensor(v, this.getMaterial().getPt());
		Tensor strain = ((MicroplanePointLeukart) this.getMaterialPoint(0).getContinuousPointModel()).toTensor(def);
		Tensor cs = ((MicroplanePointLeukart) this.getMaterialPoint(0).getContinuousPointModel()).toTensor(this.mountCs());
		
//		NumberFormat format;
//		format = NumberFormat.getNumberInstance(Locale.UK);
//		format.setMaximumFractionDigits(8);
//		format.setMinimumFractionDigits(8);
//		Tensor temp = new Tensor(4);
//		for (int i = 0; i < 9; i++) {
//			for (int j = 0; j < 9; j++) {
//				String s = format.format(cs.getElement(i, j));
//				s = s.replace(",", "");
//				temp.setElement(i, j, Double.parseDouble(s));
//			}
//		}
//		cs = temp;
		
		
		Tensor s = cs.ijklDOTkl(strain);
		IMatrix st = ((MicroplanePointLeukart) this.getMaterialPoint(0).getContinuousPointModel()).toMatrix(s);
		
//		IMatrix sttranspopse = new IMatrix(3, 3);
//		sttranspopse.transpose(st);
//		st.add(st, sttranspopse);
//		st.scale(0.5);
		IVector aux = this.getRepresentation().getAnalysisModel().getDualInternalVariablesVector(st, this.getMaterialPoint(0).getMaterial().getPt());
		stress =  this.getRepresentation().getAnalysisModel().reducedVector(aux);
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
			double factor = 6.0 / this.getRadius();
			ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
			while (mps.hasNext()) {
				MicroplaneMaterialPoint mpt = (MicroplaneMaterialPoint) mps.next();
				IVector normal = mpt.getNormal();
				mpt.setConstitutiveVariables(MicroplaneConstModelLeukart.NORMAL, normal);
				Tensor aux2 = mpt.getCm().mountCtTensor(mpt.getContinuousPointModel(), mpt.getMaterial(), mpt.getConstitutiveVariables());
				Tensor aux3 = aux2.scale(mpt.getWgt());
				aux1.add(aux3);
			}
			Tensor aux4 = aux1.scale(factor);
			
//			NumberFormat format;
//			format = NumberFormat.getNumberInstance(Locale.UK);
//			format.setMaximumFractionDigits(8);
//			format.setMinimumFractionDigits(8);
//			Tensor temp = new Tensor(4);
//			for (int i = 0; i < 9; i++) {
//				for (int j = 0; j < 9; j++) {
//					String s = format.format(aux4.getElement(i, j));
//					s = s.replace(",", "");
//					temp.setElement(i, j, Double.parseDouble(s));
//				}
//			}
//			aux4 = temp;
			
			
			
			IMatrix aux5 = this.fourthOrderTensorToMatrix6x6(aux4);
			ct = this.getRepresentation().getAnalysisModel().reducedDualInternalVariablesOperator(aux5);
			return ct;
		} else {
			this.iterationFirst = 0;
			return this.mountC();
		}

	}

	/** {@inheritDoc} */
	@Override
	public IMatrix mountCs() throws Exception {
			IMatrix cs = new IMatrix(9, 9);
			cs.setZero();
			Tensor aux1 = new Tensor(4); 
			double factor = 6.0 / this.getRadius();
			ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
			while (mps.hasNext()) {
				MicroplaneMaterialPoint mpt = (MicroplaneMaterialPoint) mps.next();
				IVector normal = mpt.getNormal();
				mpt.setConstitutiveVariables(MicroplaneConstModelLeukart.NORMAL, normal);
				Tensor aux2 = mpt.getCm().mountCsTensor(mpt.getContinuousPointModel(), mpt.getMaterial(), mpt.getConstitutiveVariables());
				Tensor aux3 = aux2.scale(mpt.getWgt());
				aux1.add(aux3);
			}
			Tensor aux4 = aux1.scale(factor);			
			cs = ((MicroplanePointLeukart) this.getMaterialPoint(0).getContinuousPointModel()).toMatrix(aux4);
			return cs;
	}

	/** {@inheritDoc} */
	@Override
	public void init() {
		this.iterationFirst = 1;
		this.getRepresentation().setConstitutiveVariables(new HashMap<Object, Object>(2));
		this.getRepresentation().setPreviousVariables(new HashMap<Object, Object>(2));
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


	
	/** {@inheritDoc} */	
	@Override
	public abstract IVector getMPInternalVariables(String mplabel, IVector dgintvar);

	/** {@inheritDoc} */
	@Override
	public abstract Object clone()  throws CloneNotSupportedException;

	
	
}
