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
import br.ufmg.dees.insane.analysisModel.EulerSpaceFrame;
import br.ufmg.dees.insane.analysisModel.TimoSpaceFrame;

/**
 * A class representing MicroplaneMaterial.
 *
 * @author Flavio Fonseca, Roque Pitangueira
 * @since September 2007
 */
public abstract class FractureMechanicsBasedMaterials extends Material {
	
	private static final long serialVersionUID = 1L;
	
	/* The keys for the Map. */
	
	/** The initial modulus of elasticity of this Material.*/
	public static final String E0 = "E0";
	
	/** The initial modulus of elasticity of descending branch of this Material.*/
	public static final String E2 = "E2";
	
	/** The modulus of Poisson of this Material.*/
	public static final String POISSON = "POISSON";
	
	/**The fracture energy of this Material .*/
	public static final String GF = "gf";
	
	/**The characteristic length of this Material .*/
	public static final String H = "h";
	
	
	public static final String BTH = "Bth";
	
	
	public static final String KC = "KC";
	
	
	public static final String KT = "KT";
	
	/** The Concrete Fc. */
	public static final String F_C = "Fc";

	/**The tension resistance limit of this Material .*/
	public static final String F_T = "Ft";
	
	/** The compression stretch limit of this Material.*/
	public static final String E_C = "ec";
	
	/** The tension stretch limit of this Material.*/
    public static final String E_T = "et";
	
    /** The variable controls the material shear modulus in a cracked state. */
	private boolean isC12 = false;
	
	 /** The variable controls the material shear modulus in a cracked state. */
	private boolean isC13 = false;
	
	 /** The variable controls the material shear modulus in a cracked state. */
	private boolean isC23 = false;

	/** The tangent shear modulus in a cracked state. */
	private double g12TCS = 0.0;
	
	/** The tangent shear modulus in a cracked state. */
	private double g13TCS = 0.0;
	
	/** The tangent shear modulus in a cracked state. */
	private double g23TCS = 0.0;
    
    /** {@inheritDoc} */
	@Override
	public boolean isCombinable(AnalysisModel a) {
		if (a instanceof TimoSpaceFrame || a instanceof EulerSpaceFrame) {
			return true;
		}
		return false;
	}

	/**The method return the isC12.
	 * @return the isC12
	 */
	public boolean isC12() {
		return isC12;
	}

	/**The method sets the boolean.
	 * @param isC12 the isC12 to set
	 */
	public void setC12(boolean isC12) {
		this.isC12 = isC12;
	}

	/**The method return the isC13.
	 * @return the isC13
	 */
	public boolean isC13() {
		return isC13;
	}

	/**The method sets the boolean.
	 * @param isC13 the isC13 to set
	 */
	public void setC13(boolean isC13) {
		this.isC13 = isC13;
	}

	/**The method return the isC23.
	 * @return the isC23
	 */
	public boolean isC23() {
		return isC23;
	}

	/**The method sets the boolean.
	 * @param isC23 the isC23 to set
	 */
	public void setC23(boolean isC23) {
		this.isC23 = isC23;
	}

	/**The method return the getG12TCS.
	 * @return the g12TCS
	 */
	public double getG12TCS() {
		return g12TCS;
	}

	/**The method sets the double.
	 * @param g12tcs the g12TCS to set
	 */
	public void setG12TCS(double g12tcs) {
		g12TCS = g12tcs;
	}

	/**The method return the getG13TCS.
	 * @return the g13TCS
	 */
	public double getG13TCS() {
		return g13TCS;
	}

	/**The method sets the double.
	 * @param g13tcs the g13TCS to set
	 */
	public void setG13TCS(double g13tcs) {
		g13TCS = g13tcs;
	}

	/**The method return the getG23TCS.
	 * @return the g23TCS
	 */
	public double getG23TCS() {
		return g23TCS;
	}

	/**The method sets the double.
	 * @param g23tcs the g23TCS to set
	 */
	public void setG23TCS(double g23tcs) {
		g23TCS = g23tcs;
	}
	
}
