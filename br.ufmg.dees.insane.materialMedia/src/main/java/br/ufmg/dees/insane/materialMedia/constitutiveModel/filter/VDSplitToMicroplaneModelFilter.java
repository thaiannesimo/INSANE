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
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.material.MicroplaneMaterial;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;

/**
 * This class represents a Microplane Constitutive Model Filter for V-D Split.
 * @author Anderson Renato Vobornik Wolenski
 * @since 19/07/2012, last modified August 2012
 */
public abstract class VDSplitToMicroplaneModelFilter extends MicroplaneConstitutiveModelFilter implements Serializable {
	
	private static final long serialVersionUID = 1L;
	
	/** The Equivalent Strain of a microplane.*/
	public static final String EQUIVALENT_STRAIN = "EQUIVALENT_STRAIN";
	
	/** The Derived of the Equivalent Strain in relation the Volumetric Deformation. */
	public static final String DER_EQUIV_STRAIN_EV = "DER_EQUIV_STRAIN_EV";

	/** The Derived of the Equivalent Strain in relation the Deviatoric Deformation. */
	public static final String DER_EQUIV_STRAIN_ED = "DER_EQUIV_STRAIN_ED";

	/** Parcel of Volumetric Deformation of the Strain Tensor. */
	public static final String EV_DEFORMATION = "EV_DEFORMATION";

	/** Parcel of Deviatoric Deformation of the Strain Tensor. */
	public static final String ED_DEFORMATION = "ED_DEFORMATION";

	/** The damage multiplier.*/
	public static final String KMIC = "KMIC";
	
	/** The damage multiplier increment.*/
	public static final String DELTA_KMIC = "DELTA_KMIC";
	
	/** The damage variable.*/
	public static final String DMIC = "DMIC";
	
	/** The secant material properties. */
	public static final String SDAMAGE = "SDAMAGE";

	/** The tangent material properties. */
	public static final String TDAMAGE = "TDAMAGE";
	
	
	/** 
	 * Constructs one null MicroplaneConstitutiveModelFilter for V-D Split.
	 */
	public VDSplitToMicroplaneModelFilter() {
	}
	
	
	/** {@inheritDoc} */
	public abstract Tensor mountCtTensor(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) throws Exception;
		
	
//	/** {@inheritDoc} */
//	public abstract IVector mountDualInternalVariableVector(IVector et, ContinuousPointModel cpm, Material mat, 
//			HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception;
	
	
//	/** {@inheritDoc} */ Verificar se este método pode ser abstrato ou se pode permanecer aqui nesta classe.
//	public abstract Tensor mountCsTensor(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) throws Exception;
	/** {@inheritDoc} */
	public Tensor mountCsTensor(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) throws Exception {
		this.check(cpm, mat);
		Tensor cs = new Tensor(4);
		Tensor productVol = ((MicroplanePointLeukart) cpm).getVolumetricFourthOrderOperator();
		Tensor aux1 = productVol.scale(((MicroplaneMaterial) mat).getEvo()); // Implementing Unit Test
		Tensor productDev = ((MicroplanePointLeukart) cpm).getDeviatoricFourthOrderOperator((IVector) cv.get(MicroplaneConstitutiveModelFilter.NORMAL));
		Tensor aux2 = productDev.scale(((MicroplaneMaterial) mat).getEdo()); // Implementing Unit Test
		cs = (aux1.add2(aux2)).scale(1.0 - ((Double) cv.get(VDSplitToMicroplaneModelFilter.DMIC))); // Implementing Unit Test
		return cs;
	}
	
}
