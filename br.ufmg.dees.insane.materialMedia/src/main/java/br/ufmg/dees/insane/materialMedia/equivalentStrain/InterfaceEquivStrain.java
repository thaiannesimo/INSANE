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

/**
 * This interface represents the Equivalent Strain of the material.
 * 
 * @author Anderson Renato Vobornik Wolenski, Samuel Penna, Roque Pitangueira
 * @since 10/09/2012
 * @version 10/09/2012, last modified September 2012
 */
public interface InterfaceEquivStrain {
	
	/**
	 * Return the EquivalentStrain.
	 * @return equivStrain The Equivalent Strain.
	 */
	public EquivalentStrain getEquivalentStrain();
	
	/**
	 * Set the EquivalentStrain to Equivalent Strain.
	 * @param equivStrain The Equivalent Strain.
	 */
	public void setEquivalentStrain(EquivalentStrain equivStrain);	
}
