/*
* INSANE - Interactive Structural Analysis Environment
*
* Copyright (C) 2003-2004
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
package br.ufmg.dees.insane.model.xfemModel.enrichmentFunction;

import java.util.List;

import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.xfemModel.enrichmentItem.EnrichmentItem;
import br.ufmg.dees.insane.model.xfemModel.xfemElement.XFEMElement;
import br.ufmg.dees.insane.model.xfemModel.xfemelementNode.XFEMElementNode;

/**
 * @author Kelson Wolff
 *
 */
public abstract class EnrichmentFunction implements java.io.Serializable{
	
	/**
	 * Comment for <code>serialVersionUID</code>
	 */
	private static final long serialVersionUID = 1L;
	
	protected int number;
	protected List<EnrichmentItem> myEnrItems;
	EnrichmentItem activeEnrItem;
	

	/**
	 * 
	 */
	public EnrichmentFunction() {
		super();
		// TODO Auto-generated constructor stub
	}
	

	/**
	 * @return Returns the activeEnrItem.
	 */
	public EnrichmentItem getActiveEnrItem() {
		return activeEnrItem;
	}
	

	/**
	 * @param activeEnrItem The activeEnrItem to set.
	 */
	public void setActiveEnrItem(EnrichmentItem activeEnrItem) {
		this.activeEnrItem = activeEnrItem;
	}
	

	/**
	 * @return Returns the myEnrItems.
	 */
	public List<EnrichmentItem> getMyEnrItems() {
		return myEnrItems;
	}
	

	/**
	 * @param myEnrItems The myEnrItems to set.
	 */
	public void setMyEnrItems(List<EnrichmentItem> myEnrItems) {
		this.myEnrItems = myEnrItems;
	}
	
	/**
	 * 
	 * @param enrItem The enrichment item to set.
	 */
	public void setMyEnrItem(EnrichmentItem enrItem){
		this.getMyEnrItems().add(enrItem);
	}
	
	
	/**
	 * 
	 */
	public abstract double evaluateYourSelfAt(Degeneration gp);
	
	/**
	 * 
	 */
	public abstract double evaluateYourSelfAt(XFEMElement e, XFEMElementNode n);
	
	/**
	 * 
	 */
	public abstract double evaluateYourGradAt(Degeneration gp);

}
