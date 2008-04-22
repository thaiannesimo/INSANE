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

import br.ufmg.dees.insane.model.femModel.element.Element;

/**
 * InteractiveData is a class that contains information about the interaction with the user.
 * @author Fernandez, Luiz Henrique & Pitangueira, Roque
 * @since January 2008
 */
public class InteractiveData implements Serializable {
	
	private static final long serialVersionUID = 1L;
	private LearnModel learnModel;
	private ModelValues modelValues;
	private HashMap<Element, ElementValues> elementMap = new HashMap<Element, ElementValues>();
	
	/**
	 * Default constructor.
	 * @param learnModel The learnModel
	 */
	public InteractiveData(LearnModel learnModel) {
		this.learnModel = learnModel;
		modelValues = new ModelValues(learnModel);
		initElementMap();
	}
	
	/**
	 * Initializes the map of elements.
	 */
	private void initElementMap() {
		ListIterator<Element> elmIt = learnModel.getFemModel().getElementsList().listIterator();
		while (elmIt.hasNext()) {
			Element element = elmIt.next();
			elementMap.put(element, new ElementValues(element));
		}
	}
	
	/**
	 * Return the elementMap.get(element).
	 * @param element The element
	 * @return elementMap.get(element) The elementMap.get(element)
	 */
	public ElementValues getElementValues(Element element) {
		return  elementMap.get(element);
	}
	
	/**
	 * Return the view state.
	 * @return viewState The view state
	 */
	public ModelValues getModelValues() {
		return modelValues;
	}
	
	/**
	 * Update the interactive data about equations.
	 */
	public void updateEquations() {
		ListIterator<Element> elmIt = learnModel.getFemModel().getElementsList().listIterator();
		while (elmIt.hasNext()) {
			Element element = elmIt.next();
			elementMap.get(element).initEquationsNumbers();
			elementMap.get(element).initRestraints();
		}
		
		modelValues.initEquationsNumbers();
		modelValues.initRestraints();
	}
}
