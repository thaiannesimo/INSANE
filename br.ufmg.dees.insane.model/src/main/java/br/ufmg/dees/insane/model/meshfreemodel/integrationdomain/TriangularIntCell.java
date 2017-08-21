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

package br.ufmg.dees.insane.model.meshfreemodel.integrationdomain;

/**
 * A class representing a triangular integration cell.
 * @author Lapo Gori
 * @since march 2017
 *
 */
public class TriangularIntCell extends IntegrationCell {

	/**
	 * Construct a parametric triangular integration cell.
	 */
	public TriangularIntCell() {
		// TODO Auto-generated constructor stub
	}

	@Override
	public void initShape() {
		// TODO Auto-generated method stub

	}

	@Override
	public void initDegenerations(int[] integrationOrder) {
		// TODO Auto-generated method stub

	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationCell#getCoordIntegrationFactor()
	 */
	@Override
	public double getCoordIntegrationFactor() {
		// TODO Auto-generated method stub
		return super.getCoordIntegrationFactor();
	}



}
