/*
* INSANE - Interactive Structural Analysis Environment
*
* Copyright (C) 2003-2010
* Universidade Federal de Minas Gerais
* Escola de Engenharia
* Departamento de Engenharia de Estruturas
*
* Author's email : insane@dees.ufmg.br
* Author's Website : http://www.dees.ufmg.br/insane
*
* This program is free software; you can redistribute it and/or
* modify it under the terms of the GNU General Public License
* as published by the Free Software Foundation; either version 2
* of the License, or any later version.
*
* This program is distributed in the hope that it will be useful,
* but WITHOUT ANY WARRANTY; without even the implied warranty of
* MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
* GNU General Public License for more details.
*
* You should have received a copy of the GNU General Public License
* along with this program; if not, write to the Free Software
* Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA 02111-1307, USA.
*
*/
package br.ufmg.dees.insane.model.gfemModel.model;

import java.util.ArrayList;
import java.util.ListIterator;

import br.ufmg.dees.insane.model.femModel.FemModel;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.gfemModel.enrichmentType.EnrichmentType;

public class GFemModel extends FemModel { 
	
	/**
	 * Comment for <code>serialVersionUID</code>
	 */
	private static final long serialVersionUID = 1L;
	
	private final ArrayList<EnrichmentType> enrich = new ArrayList<EnrichmentType>();

	public ArrayList<EnrichmentType> getEnrichList() {
		return enrich;
	}

	public void add(EnrichmentType enrich){
		this.enrich.add(enrich);
	}
	
	public EnrichmentType getEnrichmentType(String label){
		ListIterator<EnrichmentType> enrich = this.enrich.listIterator();
		while(enrich.hasNext()){
			EnrichmentType enrichType = (EnrichmentType) enrich.next();
			if(enrichType.getLabel().equals(label)){
				return (enrichType);
			}
		}
		return null;
	}
	
	/** {@inheritDoc} */
	public void init() {
		this.initKeys();

		ListIterator<Element> j = this.getElementsList().listIterator();
		while (j.hasNext()) {
			Element elem = j.next();
			elem.setGlobalAnalysisModel(this.getGlobalAnalysisModel());
			elem.init();
		}
	}
}

