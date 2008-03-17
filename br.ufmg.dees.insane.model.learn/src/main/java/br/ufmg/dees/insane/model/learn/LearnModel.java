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

package br.ufmg.dees.insane.model.learn;

import java.io.Serializable;
import java.util.HashMap;
import java.util.ListIterator;

import br.ufmg.dees.insane.assembler.FemAssembler;
import br.ufmg.dees.insane.model.femModel.FemModel;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.solution.Solution;

/**
 * This class represent the structures of the Learn Model.
 * @author Fernandez, Luiz Henrique & Pitangueira, Roque
 * @since January 2008
 */
public class LearnModel implements Serializable {

	private static final long serialVersionUID = 1L;
	private Solution solution;
	private FemModel femModel;
	private FemAssembler femAssembler;
	private HashMap<Element, ElementValues> elementMap;
	
	public LearnModel(Solution solution) {
		this.solution = solution;
		this.femModel = (FemModel) solution.getAssembler().getModel();
		this.femAssembler = (FemAssembler) solution.getAssembler();
		initElementMap();
	}
	
	private void initElementMap() {
		ListIterator<Element> elmIt = femModel.getElementsList().listIterator();
		while (elmIt.hasNext()) {
			Element element = elmIt.next();
			elementMap.put(element, new ElementValues(element));
		}
	}
	
	public ElementValues getElementValues(Element element) {
		return  elementMap.get(element);
	}
	
	public FemModel getFemModel() {
		return femModel;
	}
	
	public FemAssembler getAssembler() {
		return femAssembler;
	}
	
	public Solution getSolution() {
		return solution;
	}
}
