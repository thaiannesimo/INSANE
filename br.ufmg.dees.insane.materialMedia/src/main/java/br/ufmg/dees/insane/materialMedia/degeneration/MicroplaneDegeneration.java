/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2005
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.dees.ufmg.br/insane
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
/** A class representing Microplane
 * @author Jamile Fuina
 * @since 19/09/2007
 */
package br.ufmg.dees.insane.materialMedia.degeneration;

import java.util.ListIterator;

import br.ufmg.dees.insane.continuousPointModel.MicroplanePointModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.MicroplaneConstModel;
import br.ufmg.dees.insane.materialMedia.materialPoint.MaterialPoint;
import br.ufmg.dees.insane.materialMedia.materialPoint.MicroplaneMaterialPoint;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;


public class MicroplaneDegeneration extends Degeneration {
	
	private static final long serialVersionUID = 1L;
	
	/** The maximum number of microplanes.*/
	protected int numMaxMicroplanes;
	
	
	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.degeneration.Degeneration#getNumberOfPoints()
	 */
	@Override
	public int getNumberOfPoints(){
		return this.numMaxMicroplanes;
	}
	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.degeneration.Degeneration#init()
	 */
	@Override
	public void init() {
		Representation repr = this.getRepresentation();
		repr.init();
		ListIterator<MaterialPoint> mps = materialPoints.listIterator();
		while(mps.hasNext()) {
			MaterialPoint mp = mps.next();
			mp.init();
		}
	}
	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.degeneration.Degeneration#update()
	 */
	@Override
	public void update(){
		Representation repr = this.getRepresentation();
		repr.update();
		ListIterator<MaterialPoint> mps = materialPoints.listIterator();
		while(mps.hasNext()) {
			MaterialPoint mp = mps.next();
			mp.update();
		}
	}
	
	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.degeneration.Degeneration#modifyInternalVariableOperator(br.ufmg.dees.insane.util.IMatrix)
	 */
	@Override
	public IMatrix internalVariableOperatorModifier(IMatrix B) {
		return this.getRepresentation().getAnalysisModel().modifyInternalVariableOperator(B,this.getMaterial().getPt());
	}
	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.degeneration.Degeneration#mountDualInternalVariableVector(br.ufmg.dees.insane.util.IVector)
	 */
	@Override
	public IVector mountDualInternalVariableVector(IVector v) throws Exception {
		ListIterator<MaterialPoint> mps = materialPoints.listIterator();
		while(mps.hasNext()) {
			MaterialPoint mp = mps.next();
			mp.init();
		}
		return null;
	}
	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.degeneration.Degeneration#getMPInternalVariables(String,br.ufmg.dees.insane.util.IVector)
	 */
	@Override
	public IVector getMPInternalVariables(String mplabel, IVector dgintvar) {
		IVector mpintvar = new IVector(3);
		MicroplaneMaterialPoint mp=(MicroplaneMaterialPoint)this.getMaterialPoint(mplabel);
		IMatrix normal = new IMatrix(3,1);
		normal.setElement(0,0,mp.n1);
		normal.setElement(1,0,mp.n2);
		normal.setElement(2,0,mp.n3);
		IVector V =((MicroplanePointModel)mp.getContinuousPointModel()).getVolInternalVariableOperator(null, null, null, null);
		IVector aux = this.representation.getAnalysisModel().reducedVector(V);
		double defVol= aux.dot(dgintvar);
		mpintvar.setElement(0, defVol);
		mp.setConstitutiveVariables(MicroplaneConstModel.VOLUMETRIC_STRAIN, defVol);
		IVector D =((MicroplanePointModel)mp.getContinuousPointModel()).getDevInternalVariableOperator(null, null, null, normal);
		IVector aux2 = this.representation.getAnalysisModel().reducedVector(D);
		double defDev= aux2.dot(dgintvar);
		mpintvar.setElement(1, defDev);
		mp.setConstitutiveVariables(MicroplaneConstModel.DEVIATORIC_STRAIN, defDev);
		IMatrix def = this.representation.getAnalysisModel().getInternalVariablesTensor(dgintvar, this.getMaterial().getPs());
		IVector defTan =((MicroplanePointModel)mp.getContinuousPointModel()).getTanInternalVariableOperator(null, def, null, normal);
		mpintvar.setElement(2, defTan.getElement(0));
		mpintvar.setElement(3, defTan.getElement(1));
		mpintvar.setElement(4, defTan.getElement(2));
		mp.setConstitutiveVariables(MicroplaneConstModel.SHEAR_STRAIN, defTan);
		return mpintvar;
	}

	
}
