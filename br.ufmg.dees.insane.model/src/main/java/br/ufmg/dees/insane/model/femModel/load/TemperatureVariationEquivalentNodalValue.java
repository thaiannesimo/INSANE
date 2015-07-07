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

import java.util.ListIterator;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.materialMedia.material.LinearElasticIsotropic;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.loads.PointLoad;
import br.ufmg.dees.insane.util.pointValues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointValues.DoublePointValues;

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

	protected IVector getInitrialStrainAtLoadNaturalCoordinate(double[] loadNaturalCoords){	
		//Get the temperature variation at the natural coordinate
		IVector temperatureVariation = this.getLoadVector(loadNaturalCoords);
		AnalysisModel analysisModel = this.getElement().getAnalysisModel();		
		Material material = this.getElement().getDegenerations().get(0).getMaterial();		
		//Get the strain related to the temperature variation:
		int numInternalVariables = analysisModel.getNumberOfInternalVariables();
		//Get the affected components:
		BooleanPointValues bpv = analysisModel.getTemperatureAffectedInternalVariables();
		//Get material thermal expansion
		double thermalExpansion =  material.getMaterialValues(Material.THERMAL_COEFF);			
		IVector temperatureVariationInitialStrainVector = new IVector(numInternalVariables);			
		for(int i=0;i<numInternalVariables;i++){
			if(bpv.getBooleanPointValue(i))
				temperatureVariationInitialStrainVector.setElement(i, thermalExpansion*temperatureVariation.getElement(0));			
		}	
		return temperatureVariationInitialStrainVector; 
	}







}
