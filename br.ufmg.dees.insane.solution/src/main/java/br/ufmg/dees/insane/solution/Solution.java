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

import java.util.Observer;

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.model.femModel.load.LoadCombination;

/** 
 * An interface defining a solution for the discretized equation Ax" + Bx' + Cx = R - F.
 * @author Jamile Fuina, Roque Pitangueira
 * @since March 2005
 */
public interface Solution {

	/** 
	 * Solves the discretized equation Ax" + Bx' + Cx = R - F.
	 * @throws Exception (Added by Luciana, 08/07/07, in order to not break the execution when runned
	 * by web Service - substitution of system.exit)
	 */
	public void execute() throws Exception;

	/**
	 * @return this Assembler
	 */
	public Assembler getAssembler();

	/**
	 * Sets the assembler.
	 * @param assembler the assmbler to set.
	 */
	public void setAssembler(Assembler assembler);

	/**
	 * @param label The label to set.
	 */
	public void setLabel(String label);

	/**
	 * @return Returns the label.
	 */
	public String getLabel();
	
	/**
	 * Adds an observer.
	 * @param arg0 the observer to add
	 */
	public abstract void addObserver(Observer arg0);
	
	/**
	 * @return the loadCombination
	 */
	public LoadCombination getLoadCombination();

	/**
	 * @param loadCombination the loadCombination to set
	 */
	public void setLoadCombination(LoadCombination loadCombination);

}
