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



/**
 * Class representing ConcreteCohesiveCrack.
 * @author Kelson Wolff, Flavio Fonseca
 * @since 2006, last modified September 2007
 */
public class ConcreteCohesiveCrack extends LinearElasticIsotropic implements Concrete {

	private static final long serialVersionUID = 1L;

	/** The initial crack shear stiffness for this material. */
	public static final String INITIAL_CRACK_SHEAR_STIFFNESS = "INITIAL_CRACK_SHEAR_STIFFNESS";

	/**
	 * Constructor method.
	 */
	public ConcreteCohesiveCrack() {
		super();
		this.setLabel("ConcreteCohesiveCrack");
	}

	/**
	 * @param elast elast
	 * @param shearmod shearmod
	 * @param ni ni
	 * @param gf gf
	 * @param ft ft
	 */
	public ConcreteCohesiveCrack(double elast, double shearmod, double ni, double gf, double ft) {
		super(elast, shearmod, ni);
		this.setMaterialValues(Concrete.GF, gf);
		this.setMaterialValues(Concrete.F_T, ft);
		this.setLabel("ConcreteCohesiveCrack");
	}

	/**
	 * @param elast elast
	 * @param shearmod shearmod
	 * @param ni ni
	 * @param thermalcoeff thermalcoeff
	 * @param gf gf
	 * @param ft ft
	 */
	public ConcreteCohesiveCrack(double elast, double shearmod, double ni, double thermalcoeff, double gf, double ft) {
		super(elast, shearmod, ni, thermalcoeff);
		this.setMaterialValues(Concrete.GF, gf);
		this.setMaterialValues(Concrete.F_T, ft);
		this.setLabel("ConcreteCohesiveCrack");
	}

}
