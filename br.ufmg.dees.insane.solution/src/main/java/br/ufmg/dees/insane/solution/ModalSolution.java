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
package br.ufmg.dees.insane.solution;

import br.ufmg.dees.insane.util.IVector;
import br.ufmg.dees.insane.util.imodal.IModal;


/** 
 * An interface defining a modal solution
 * @author Flavio Fonseca, Roque Pitangueira
 * @since October 2007
 */
public interface ModalSolution{

	/**
	 * @return the modalSolver
	 */
	public IModal getModalSolver();

	/**
	 * @param modalSolver the modalSolver to set
	 */
	public void setModalSolver(IModal modalSolver);

	/**
	 * @return the naturalFrequencies
	 */
	public IVector getNaturalFrequencies();

	/**
	 * @param naturalFrequencies the naturalFrequencies to set
	 */
	//public void setNaturalFrequencies(IVector naturalFrequencies);

	/**
	 * @return the naturalVibrationModes
	 */
	//public IMatrix getNaturalVibrationModes();

	/**
	 * @param naturalVibrationModes the naturalVibrationModes to set
	 */
	//public void setNaturalVibrationModes(IMatrix naturalVibrationModes);
	
	/**
	 * @return the numberOfModes
	 */
	public int getNumberOfModes();
	
	/**
	 * @param numberOfModes the numberOfModes to set
	 */
	public void setNumberOfModes(int numberOfModes);
	
	/**
	 * @return the precision
	 */
	public double getPrecision();

	/**
	 * @param precision the precision to set
	 */
	public void setPrecision(double precision);

}