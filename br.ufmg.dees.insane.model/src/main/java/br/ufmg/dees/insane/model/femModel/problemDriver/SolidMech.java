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
package br.ufmg.dees.insane.model.femModel.problemDriver;

import java.io.Serializable;

/**
 * Class representing a solid mech problem driver.
 * @author Flavio Fonseca, Roque Pitangueira
 * @since September 2007
 */
public abstract class SolidMech extends ProblemDriver implements Serializable {
	
	private static final long serialVersionUID = 1L;

	/** {@inheritDoc} */
	@Override
	public String getStateVariableLabel() {
		return "Displacement";
	}

	/** {@inheritDoc} */
	@Override
	public String getDerivedStateVariableLabel() {
		return "Velocity";
	}

	/** {@inheritDoc} */
	@Override
	public String getSecondDerivedStateVariableLabel() {
		return "Acceleration";
	}

	/** {@inheritDoc} */
	@Override
	public String getDualVariableLabel() {
		return "Force";
	}

	/** {@inheritDoc} */
	@Override
	public String getUnknownDualVariableLabel() {
		return "Reaction";
	}

	/** {@inheritDoc} */
	@Override
	public String getInternalVariableLabel() {
		return "Generalized Strain";
	}

	/** {@inheritDoc} */
	@Override
	public String getInternalDualVariableLabel() {
		return "Generalized Stress";
	}

	/** {@inheritDoc} */
	@Override
	public String getMPInternalVariableLabel() {
		return "Strain";
	}

	/** {@inheritDoc} */
	@Override
	public String getMPInternalDualVariableLabel() {
		return "Stress";
	}

	/** {@inheritDoc} */
	@Override
	public String getCoefficientALabel() {
		return "Nodal Mass";
	}

	/** {@inheritDoc} */
	@Override
	public String getCoefficientBLabel() {
		return "Nodal Damping";
	}

	/** {@inheritDoc} */
	@Override
	public String getCoefficientCLabel() {
		return "Nodal Stiffness";
	}

}
