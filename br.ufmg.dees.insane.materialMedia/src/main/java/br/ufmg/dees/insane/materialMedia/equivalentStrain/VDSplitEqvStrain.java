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

package br.ufmg.dees.insane.materialMedia.equivalentStrain;

import java.io.Serializable;
import java.util.HashMap;

import br.ufmg.dees.insane.continuousPointModel.ContinuousPointModel;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;

/**
 * This abstract class represents the Equivalent Strain with a V-D Split.
 * @author Anderson Renato Vobornik Wolenski
 * @since 01/08/2012
 * @version 02/08/2012, last modified August 2012
 */
public abstract class VDSplitEqvStrain extends EquivalentStrain implements Serializable {

	private static final long serialVersionUID = 1L;

	
	/**
	 * Constructs one null VDSplitEqvStrain.
	 */
	public VDSplitEqvStrain() {
	}

	
	/** {@inheritDoc} */
	public abstract double getEquivalentStrain(Tensor strainTensor, Tensor eV, Tensor eD, ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv);

	/**
	 * This method return the derived of Equivalent Strain in relation the Ev.
	 * 
	 * @param strainEv
	 * @return The derived of Equivalent Strain in relation the Ev.
	 */
	public abstract double getDerEqvStrainEv(Tensor strainTensor, Tensor eV, Tensor eD, ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv);

	/**
	 * This method return the derived of Equivalent Strain in relation the Ed.
	 * 
	 * @param strainEd
	 * @return The derived of Equivalent Strain in relation the Ed.
	 */
	public abstract double getDerEqvStrainEd(Tensor strainTensor, Tensor eV, Tensor eD, ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv);

}
