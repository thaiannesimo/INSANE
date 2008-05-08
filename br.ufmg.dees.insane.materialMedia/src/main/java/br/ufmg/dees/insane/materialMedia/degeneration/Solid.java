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
package br.ufmg.dees.insane.materialMedia.degeneration;

import java.util.HashMap;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/** 
 * A class representing Solid Degeneration.
 * @author Marcos Fonseca
 * @since 02/12/2005
 */
public class Solid extends Degeneration {

	private static final long serialVersionUID = 1L;

	/** {@inheritDoc} */
	@Override
	public void init() {
		// TODO
		super.init();
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix mountC() throws Exception {
		// TODO
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix mountCs() throws Exception {
		// TODO
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix mountCt() throws Exception {
		// TODO
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public IVector mountDualInternalVariableVector(IVector v) throws Exception {
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public void update() {
		// TODO
		super.update();
	}
	
	/** {@inheritDoc} */
	public boolean isCombinable(AnalysisModel am) {
		if (am instanceof br.ufmg.dees.insane.analysisModel.Solid) {
			return true;
		}
		return false;
	}
	
	/** {@inheritDoc} */
	@Override
	public HashMap<String, Double> getDegenerationValues() {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public void setDegenerationValues(String key, double d) {
		// TODO Auto-generated method stub
		
	}
}
