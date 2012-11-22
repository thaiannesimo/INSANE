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
package br.ufmg.dees.insane.materialMedia.constitutiveModel.filter;

import java.io.Serializable;
import java.util.HashMap;

import br.ufmg.dees.insane.continuousPointModel.ContinuousPointModel;
import br.ufmg.dees.insane.continuousPointModel.MicroplanePointLeukart;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;

/**
 * This class represents a Microplane Constitutive Model Filter for V-D Split.
 * 
 * @author Anderson Renato Vobornik Wolenski, Samuel Penna, Roque Pitangueira
 * @since 19/07/2012
 * @version 22/11/2012, last modified November 2012
 */
public abstract class VDSplitToMicroplaneModelFilter extends MicroplaneConstitutiveModelFilter implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * Constructs one null MicroplaneConstitutiveModelFilter for V-D Split.
	 */
	public VDSplitToMicroplaneModelFilter() {
	}

	/** {@inheritDoc} */
	@Override
	public IVector getSplitStrain(Tensor strainTensor, ContinuousPointModel cpm, HashMap<Object, Object> cv) throws Exception {
		// Parcel Volumetric
		Tensor vol = new Tensor(2);
		vol = ((MicroplanePointLeukart) cpm).getVolInternalVariableOperator();
		Tensor eV = vol.ijDOTji(strainTensor);
		// Parcel Deviatoric		
		Tensor dev = new Tensor(3);
		dev = ((MicroplanePointLeukart) cpm).getDevInternalVariableOperator((IVector) cv.get(SLFMMLeukartRamm.NORMAL));
		Tensor eD = dev.ijkDOTji(strainTensor);
		// Strain Vector with V-D Split
		IVector splitStrain = new IVector(4);
		splitStrain.setElement(0, eV.getValue());
		splitStrain.setElement(1, eD.getValue(1));
		splitStrain.setElement(2, eD.getValue(2));
		splitStrain.setElement(3, eD.getValue(3));
		cv.put(SLFMMLeukartRamm.STRAINS, splitStrain);
		return splitStrain;
	}

//	/** {@inheritDoc} */
//	@Override
//	public Tensor getVolumetricStrain(Tensor strainTensor, ContinuousPointModel cpm) throws Exception {
//		Tensor vol = new Tensor(2);
//		vol = ((MicroplanePointLeukart) cpm).getVolInternalVariableOperator();
//		Tensor eV = vol.ijDOTji(strainTensor);
//		return eV;
//	}
//
//	/** {@inheritDoc} */
//	@Override
//	public Tensor getDeviatoricStrain(Tensor strainTensor, ContinuousPointModel cpm, HashMap<Object, Object> cv) throws Exception {
//		Tensor dev = new Tensor(3);
//		dev = ((MicroplanePointLeukart) cpm).getDevInternalVariableOperator((IVector) cv.get(SLFMMLeukartRamm.NORMAL));
//		Tensor eD = dev.ijkDOTji(strainTensor);
//		return eD;
//	}
}