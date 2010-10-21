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
package br.ufmg.dees.insane.assembler;

import java.util.HashMap;
import java.util.ListIterator;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.NonLocalApproach;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 * A class representing an assembler FemModel equation Ax" + Bx' + Cx = R - F 
 * partitioned in the form. <br>
 * 
 * |  Auu  |  Aup  | |X"u|   |  Buu  |  Bup  | |X'u|   |  Cuu  |  Cup  | |Xu|   |Rp|   |Fp| <br>
 * |-------|-------| |---| + |-------|-------| |---| + |-------|-------| |--| = |--| - |--| <br>
 * |  Apu  |  App  | |X"p|   |  Bpu  |  Bpp  | |X'p|   |  Cpu  |  Cpp  | |Xp|   |Ru|   |Fu| <br>	
 *
 * @author Roque Pitangueira, Marcos Fonseca, Samir Silva, Flavio Fonseca, Jamile Fuina
 * @since July 2005, last modified September 2007
 */
public class NonLocalFemAssembler extends FemAssembler implements NonLocalApproach {

	private static final long serialVersionUID = 1L;

	/** {@inheritDoc} */
	public IVector getFp() throws Exception {
		this.updateNonLocalVariables();
		IVector efv = super.getFp();
		return efv;
	}
	
	
	public void updateNonLocalVariables() {
		ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
		while (elements.hasNext()) {
			Element element = elements.next();
			element.updateNonLocalVariables();
		}
	}

	public IVector computeNonLocalVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous){
		throw new UnsupportedOperationException("Operation not supported");
	}

}
