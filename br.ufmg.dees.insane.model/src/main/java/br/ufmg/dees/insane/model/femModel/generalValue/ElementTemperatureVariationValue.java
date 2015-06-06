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
package br.ufmg.dees.insane.model.femModel.generalValue;

import br.ufmg.dees.insane.model.femModel.load.ElementLoad;

/**
 * A class representing a distributed value.<br>
 * @author  Guilherme Botelho, Roque Pitangueira
 * @since  May 2015
 */
public class ElementTemperatureVariationValue extends ElementValue {

	private static final long serialVersionUID = 1L;

	/**
	 * Constructs a new ElementLoad.
	 */
	public ElementTemperatureVariationValue(){
		super();
	}
		
	/**
	 * Constructs a new ElementLoad as a copy of the given one.
	 * @param el the ElementLoad to be copied
	 */
	public ElementTemperatureVariationValue(ElementValue el) {
		super(el);
		this.initShape();
	}
	

	/**
	 * Constructs a new ElementValue from an ElementLoad.
	 * @param el the ElementLoad to be copied.
	 */
	public ElementTemperatureVariationValue(ElementLoad el) {
		super(el);
		this.initShape();
	}	

	public void initShape() {
		// TODO Método não aplicável,
		//uma vez que não é possível
		//determinar a geometria do
		//elemento para selecionar a
		//função de interpolação apenas
		//pelo número de pontos de valor.

	}

	@Override
	public String getBoundaryElementType(String modelLabel) {
		// TODO Definir o método,
		//uma vez que o carregamento
		//de variação de temperatura não está associado à geometria
		//do elemento, e sim aos valores nodais interpolados.		
		return null;
	}

	@Override
	public String getBoundaryElementAnalysisModelLabel(String modelLabel,
			int dominion) {
		// TODO Definir o método,
		//uma vez que o carregamento
		//de variação de temperatura não está associado à geometria
		//do elemento, e sim aos valores nodais interpolados.	
		return null;
	}

}
