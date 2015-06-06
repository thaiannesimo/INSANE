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
package br.ufmg.dees.insane.model.femModel.load;

import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 * A class to obtain the equivalent nodal values associated with a 
 * temperature variation dual value prescribed in an element.
 * 
 * @author Guilherme Botelho, Roque Pitangueira
 * @since May 2015, last modified October 2015
 * @see Element
 * @see ElementLoad
 */
public class TemperatureVariationEquivalentNodalValue extends
InitialStrainEquivalentNodalValue {
	
	/**
	 * Constructor.
	 * 
	 * @param element The element that contains the prescribed dual value
	 * @param load The dual value prescribed in the element
	 */
	public TemperatureVariationEquivalentNodalValue(Element element, ElementLoad load) {
		super(element,load);
	}
	
	
	protected IVector getInitrialStrainAtNaturalCoordinate(double[] naturalCoords){

		return null; //TODO: Implementar método para cálculo das deformações iniciais
		//no ponto de Gauss com base na variação nodal da temperatura.
	}
	
	
	
	
	
	
	
	
	
	
	
	
	
}
