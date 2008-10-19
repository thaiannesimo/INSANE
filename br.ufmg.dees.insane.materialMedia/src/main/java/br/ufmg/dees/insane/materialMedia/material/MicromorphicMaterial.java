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
package br.ufmg.dees.insane.materialMedia.material;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.PolarPlaneStrain;
import br.ufmg.dees.insane.analysisModel.PolarPlaneStress;
import br.ufmg.dees.insane.analysisModel.StretchPolarPlaneStress;

/**
 * A class representing MicromorphicMaterial.
 *
 * @author Jamile Fuina
 * @since 12/06/2008
 */
public abstract class MicromorphicMaterial extends Material {
	
	private static final long serialVersionUID = 1L;
	
	/* The keys for the Map. */
    /** Proportionality coefficient among strain and stress antisymmetric tensors.*/
	public static final String ALPHA = "ALPHA";
	
	/** Proportionality coefficient among strain and couple-stress antisymmetric tensors.*/
	public static final String ETA = "ETA";
	
	/** Characteristic length of the Material to the bending.*/
	public static final String LENGTH_BENDING = "LENGTH_BENDING";
	
	/** Characteristic length of the Material to the torsion. */
	public static final String LENGTH_TORSION = "LENGTH_TORSION";
	
	/** Proportionality coefficient among the microstress and the increment of microstretch. */
	public static final String H = "H";
	
	/** The parameter that relates the normal strains with the microstretch. */
	public static final String C = "C";
	
	/** Characteristic length of the Material to the tension. */
	public static final String LENGTH_TENSION = "LENGTH_TENSION";
	
	/** The yielding stress of this Material.*/
	public static final String YIELDING = "YIELDING";
	
	/** The isotropic hardening modulus of this Material.*/
	public static final String HARDENING_MODULUS = "HARDENING_MODULUS";
	
	/** {@inheritDoc} */
	@Override
	public boolean isCombinable(AnalysisModel a) {
		if (a instanceof PolarPlaneStress 
				|| a instanceof PolarPlaneStrain
				|| a instanceof StretchPolarPlaneStress) {
			return true;
		}
		return false;
	}
}
