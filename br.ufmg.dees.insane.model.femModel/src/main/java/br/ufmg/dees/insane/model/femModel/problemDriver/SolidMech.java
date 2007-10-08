/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.dees.ufmg.br/insane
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
 * Class representing a solid mech problem driver
 * @author Flavio Fonseca, Roque Pitangueira
 * @since September 2007
 */
public abstract class SolidMech implements ProblemDriver, Serializable {
	
	@Override
	public String getStateVariableLabel() {
		return "Displacement";
	}
	
	@Override
	public String getDerivedStateVariableLabel() {
		return "Velocity";
	}
	
	@Override
	public String getSecondDerivedStateVariableLabel() {
		return "Acceleration";
	}
	
	@Override
	public String getDualVariableLabel() {
		return "Load";
	}
	
	@Override
	public String getUnknownDualVariableLabel() {
		return "Reaction";
	}
	
	@Override
	public String getInternalVariableLabel() {
		return "Generalized Strain";
	}

	@Override
	public String getInternalDualVariableLabel() {
		return "Generalized Stress";
	}
	
	@Override
	public String getMPInternalVariableLabel() {
		return "Strain";
	}
	
	@Override
	public String getMPInternalDualVariableLabel() {
		return "Stress";
	}
	
	@Override
	public String getCoefficientALabel() {
		return "Nodal Mass";
	}

	@Override
	public String getCoefficientBLabel() {
		return "Nodal Damping";
	}

	@Override
	public String getCoefficientCLabel() {
		return "Nodal Stiffness";
	}

}