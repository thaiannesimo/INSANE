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

package br.ufmg.dees.insane.materialMedia.constitutiveModel;

import java.io.Serializable;
import java.util.HashMap;

/**
 * @author Samuel Silva Penna
 * @since 13/07/2009
 *
 */
public abstract class EquivalenteStrain implements Serializable{

	private static final long serialVersionUID = 1L;
	
	private ConstitutiveModel cm;
	private HashMap<Object, Object> variables;
	
	/**
	 * @return the equivalente strain
	 */
	public abstract double getEquivalentStrain();

	/**
	 * @return the cm.
	 */
	public ConstitutiveModel getCm() {
		return cm;
	}

	/**
	 * @param cm the cm to set.
	 */
	public void setCm(ConstitutiveModel cm) {
		this.cm = cm;
	}

	/**
	 * @return the variables
	 */
	public HashMap<Object, Object> getVariables() {
		return variables;
	}

	/**
	 * @param variables the variables to set
	 */
	public void setVariables(HashMap<Object, Object> variables) {
		this.variables = variables;
	}

}
