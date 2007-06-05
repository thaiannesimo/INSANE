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
package br.ufmg.dees.insane.model.xfemModel.xfemElementNode;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.ListIterator;

import br.ufmg.dees.insane.model.femModel.elementNode.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.xfemModel.XFemModel;
import br.ufmg.dees.insane.model.xfemModel.enrichmentItem.CrackInterior;
import br.ufmg.dees.insane.model.xfemModel.enrichmentItem.EnrichmentItem;
import br.ufmg.dees.insane.model.xfemModel.xfemElement.XFEMElement;
import br.ufmg.dees.insane.util.pointValues.PointValues;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;

/**
 * @author Kelson Wolff
 *
 */
public class XFEMElementNode extends ElementNode { 
	
	private static final long serialVersionUID = 1L;
	
	public final String STANDARD_DOF_LABELS = "STANDARD_DOF_LABELS";
	public final String ENRICHED_DOF_LABELS = "ENRICHED_DOF_LABELS";
	
//	public static final String XFEM_NODE_VALUES = "XFEM_NODE_VALUES";
	
	/** List of elements that hold this Node. */
//	protected List<XFEMElement> elementsThatIbelongTo;
//	public static final String ELEMENTS_THAT_I_BELONG_TO = "ELEMENTS_THAT_I_BELONG_TO";
	
	/**
	 * The List of Enrichment Items that enrich this XFEMElementNode.
	 */
//	protected List<EnrichmentItem> enrichmentItemListOfNode;
//	public static final String ENRICHMENT_ITEM_LIST_OF_NODE = "ENRICHMENT_ITEM_LIST_OF_NODE";
	
	/**
	 * The parameter that holds TRUE if this XFEMElementNode is
	 * enriched and FALSE if this XFEMElementNode isn't enriched
	 * with anyone Enrichment Item.
	 */
//	protected boolean isEnriched;
//	public static final String IS_ENRICHED = "IS_ENRICHED";
	
//	protected boolean isUpdated;
//	public static final String IS_UPDATED = "IS_UPDATED";

	/**
	 * @param n
	 */
	public XFEMElementNode(Node n) {
		super(n);
//		HashMap<String,Object> xfemNodeValues = new HashMap<String,Object>();
//		xfemNodeValues.put(ELEMENTS_THAT_I_BELONG_TO, new ArrayList<XFEMElement>());
//		xfemNodeValues.put(ENRICHMENT_ITEM_LIST_OF_NODE, new ArrayList<EnrichmentItem>());
//		xfemNodeValues.put(IS_ENRICHED, false);
//		xfemNodeValues.put(IS_UPDATED, false);
//      n.setNodeValues(XFEM_NODE_VALUES, xfemNodeValues);
//		this.elementsThatIbelongTo = new ArrayList<XFEMElement>();
//		this.isEnriched = false;
//		this.isUpdated = false;
//		this.enrichmentItemListOfNode = new ArrayList<EnrichmentItem>();
	}

	/**
	 * 
	 */
	public XFEMElementNode() {
		super();
//		this.elementsThatIbelongTo = new ArrayList<XFEMElement>();
//		this.isEnriched = false;
//		this.isUpdated = false;
//		this.enrichmentItemListOfNode = new ArrayList<EnrichmentItem>();
	}
	
	/**
	 * @return Returns the elementsThatIbelongTo.
	 */
	@SuppressWarnings("unchecked")
	public ArrayList<XFEMElement> getElementsThatIbelongTo() {
		HashMap hm1 = this.getNode().getNodeValues();
		HashMap hm2 = (HashMap) hm1.get("XFEM_NODE_VALUES");
		ArrayList<XFEMElement> value = (ArrayList<XFEMElement>) hm2.get("ELEMENTS_THAT_I_BELONG_TO");
		return value;
		//return this.elementsThatIbelongTo;
	}

	/**
	 * @param elementsThatIbelongTo The elementsThatIbelongTo to set.
	 */
	@SuppressWarnings("unchecked")
	public void setElementsThatIbelongTo(XFEMElement element) {
		HashMap hm1 = this.getNode().getNodeValues();
		HashMap hm2 = (HashMap) hm1.get("XFEM_NODE_VALUES");
		ArrayList<XFEMElement> value = (ArrayList<XFEMElement>) hm2.get("ELEMENTS_THAT_I_BELONG_TO");
		value.add(element);
		//this.elementsThatIbelongTo.add(element);
	}
	
	/**
	 * @return Returns the isUpdated.
	 */
	public boolean isUpdated() {
		HashMap hm1 = this.getNode().getNodeValues();
		HashMap hm2 = (HashMap) hm1.get("XFEM_NODE_VALUES");
		Boolean value = (Boolean) hm2.get("IS_UPDATED");
		return value;
		//return isUpdated;
	}

	/**
	 * @param isUpdated The isUpdated to set.
	 */
	@SuppressWarnings("unchecked")
	public void setUpdated(boolean isUpdated) {
		HashMap hm1 = this.getNode().getNodeValues();
		HashMap hm2 = (HashMap) hm1.get("XFEM_NODE_VALUES");
		Boolean value = isUpdated;
		hm2.put("IS_UPDATED", value);
		//this.isUpdated = isUpdated;
	}
	
	/**
	 * Sets true to isUpdated.
	 */
	public void setIsUpdated(){
		this.update();
		this.setUpdated(true);
	}

	/**
	 * @return Returns the isEnriched.
	 */
	public boolean getIsEnriched() {
		HashMap hm1 = this.getNode().getNodeValues();
		HashMap hm2 = (HashMap) hm1.get("XFEM_NODE_VALUES");
		Boolean value = (Boolean) hm2.get("IS_ENRICHED");
		return value;
		//return isEnriched;
	}

	/**
	 * @param isEnriched The isEnriched to set.
	 */
	@SuppressWarnings("unchecked")
	public void setIsEnriched(boolean isEnriched) {
		HashMap hm1 = this.getNode().getNodeValues();
		HashMap hm2 = (HashMap) hm1.get("XFEM_NODE_VALUES");
		Boolean value = isEnriched;
		hm2.put("IS_ENRICHED", value);
		//this.isEnriched = isEnriched;
	}

	/**
	 * @return Returns the enrichmentItemListOfNode.
	 */
	@SuppressWarnings("unchecked")
	public ArrayList<EnrichmentItem> getEnrichmentItemListOfNode() {
		HashMap hm1 = this.getNode().getNodeValues();
		HashMap hm2 = (HashMap) hm1.get("XFEM_NODE_VALUES");
		ArrayList<EnrichmentItem> value = (ArrayList<EnrichmentItem>) hm2.get("ENRICHMENT_ITEM_LIST_OF_NODE");
		return value;
		//return enrichmentItemListOfNode;
	}

	/**
	 * @param enrichmentItemListOfNode The enrichmentItemListOfNode to set.
	 */
	@SuppressWarnings("unchecked")
	public void setEnrichmentItemListOfNode(ArrayList<EnrichmentItem> enrichmentItemListOfNode) {
		HashMap hm1 = this.getNode().getNodeValues();
		HashMap hm2 = (HashMap) hm1.get("XFEM_NODE_VALUES");
		ArrayList<EnrichmentItem> value = (ArrayList<EnrichmentItem>) enrichmentItemListOfNode;
		hm2.put("ENRICHMENT_ITEM_LIST_OF_NODE",value);
		//this.enrichmentItemListOfNode = enrichmentItemListOfNode;
	}
	
	/**
	 * Adds the provided enrichmentItem at the List of
	 * Enrichment Items that belong to this XFEMElementNode.
	 * @param enrichmentItem The provided Enrichment Item.
	 */
	@SuppressWarnings("unchecked")
	public void setEnrichmentItemListOfNode(EnrichmentItem enrichmentItem) {
		HashMap hm1 = this.getNode().getNodeValues();
		HashMap hm2 = (HashMap) hm1.get("XFEM_NODE_VALUES");
		ArrayList<EnrichmentItem> value = (ArrayList<EnrichmentItem>) hm2.get("ENRICHMENT_ITEM_LIST_OF_NODE");
		value.add(enrichmentItem);
		//this.enrichmentItemListOfNode.add(enrichmentItem);
	}

	/**
	 * Clears the List of Enrichment Items
	 * that belong to this XFEMElementNode.
	 */
	@SuppressWarnings("unchecked")
	public void eraseListOfEnrichmentItems(){
		HashMap hm1 = this.getNode().getNodeValues();
		HashMap hm2 = (HashMap) hm1.get("XFEM_NODE_VALUES");
		ArrayList<EnrichmentItem> value = (ArrayList<EnrichmentItem>) hm2.get("ENRICHMENT_ITEM_LIST_OF_NODE");
		value.clear();
		//this.enrichmentItemListOfNode.clear();
	}
	
	/**
	 * Verifies if the list of Enrichment Items of this Node contains both 
	 * a CrackTip and a CrackInterior then remove the CrackInterior
	 * from the list.
	 */
	public void resolveConflictsInEnrichment(){
		
	}
	
	/**
	 * Returns true if this XFEMElementNode is enriched by the step function
	 * and false if it isn't.
	 * @return True if this XFEMElementNode is enriched by the step function
	 * and false if it isn't.
	 */
	public boolean isStepEnriched(){
		if(this.getIsEnriched() == false){
			return false;
		}
		int itEnrItem = 0;
		int itEnd = this.getEnrichmentItemListOfNode().size();
		ListIterator liEnrItem = this.getEnrichmentItemListOfNode().listIterator();
		while(liEnrItem.hasNext()){
			EnrichmentItem eItem = (EnrichmentItem) liEnrItem.next();
			if(eItem instanceof CrackInterior){
				itEnrItem = itEnrItem + 1;
			}
		}
		return ((itEnrItem != itEnd) ? true : false);	
	}
	
	/**
	 * If this XFEMElementNode is enriched with EnrichmentItem enrItem, 
	 * then insert enrItem into the list of Enrichment Items and insert
	 * this XFEMElementNode into the list of enriched nodes belonging to
	 * provided XFemModel model. Also sets member isEnriched equals to 1.
	 * @param enrItem The provided Enrichment Item.
	 * @param model The provided XFemModel.
	 */
	public void isEnrichedWith(EnrichmentItem enrItem, XFemModel model){
		if(!(this.getEnrichmentItemListOfNode().contains(enrItem))){
			this.setEnrichmentItemListOfNode(enrItem);
		}
		this.setIsEnriched(true);
		this.setIsUpdated();
		model.setEnrichedNodesList(this);
	}
	
	/**
	 * Removes the provided EnrichmentItem enrItem from
	 * enrichmentItemListOfNode member.
	 * @param enrItem The provided Enrichment Item.
	 */
	public void deleteEnrichmentItem(EnrichmentItem enrItem){
		this.getEnrichmentItemListOfNode().remove(enrItem);
	}
	
	/**
	 * 
	 * @param enrItem The provided Enrichment Item.
	 */
	public void resolveLinearDependency(EnrichmentItem enrItem){
//		00498 // Using the area inclusion criterion to remove discontinuous enriched nodes
//		00499 // NVP 2005-06-04
//		00500 {
//		00503   double eps = 0.0001 ;
//		00504   
//		00505   // get the support of this Node from the Domain
//		00506   map<Node*,vector<Element*> > nodeElemMap = this->domain->giveNodalSupports();
//		00507   vector<Element*>  mySupport = nodeElemMap[this] ; 
//		00508 
//		00509   double A   = 0.0 ;   // A is the area of the support
//		00510   double A1  = 0.0 ;   // the area above the CrackInterior
//		00511   double temp = 0.0 ;
//		00512 
//		00513   vector<Element*>* elemList = enrItem->giveElementsInteractWithMe(); 
//		00514   vector<Element*> :: iterator iter ;
//		00515   // Loop on elements in nodal support, say e. If e intersects with enrItem, then
//		00516   // compute the area of e above enrItem by e->giveAreaAboveEnrItem() ;
//		00517   for(size_t i = 0 ; i < mySupport.size() ; i++)
//		00518   {
//		00519          A  += mySupport[i]->area();
//		00520          iter = find(elemList->begin(),elemList->end(),mySupport[i]); 
//		00521          if (iter != elemList->end()) 
//		00522          {
//		00523                 A1 += mySupport[i]->computeAreaAboveEnrItem(enrItem); // area of part of element above the enrItem
//		00524                 temp += mySupport[i]->area() ; // area of elements in nodal support which are split by the crack
//		00525          }
//		00526   }
//		00527   GeometryEntity *geoOfEnrItem = enrItem->giveMyGeo() ;
//		00528   Mu::Point *p = this->makePoint() ;
//		00529   int check = geoOfEnrItem->givePositionComparedTo(p);
//		00530 
//		00531   if(check == 1)       // node is above the crack 
//		00532          A1 += A - temp ;
//		00533   double A2 = A - A1 ; // the area below the Crack
//		00534 
//		00535   // finally the area inclusion criteria is applied
//		00536   if ((A1/A < eps) || (A2/A < eps))
//		00537   {
//		00538          enrichmentItemListOfNode->remove(enrItem); //do not enrich this node with H(x) any more 
//		00539          // after being removed enrichment, if enrichmentItemListOfNode does not contain any
//		00540          // enrichment item, then this node is a classical node !!! NVP 2005-07-12 
//		00541          if(enrichmentItemListOfNode->size() == 0 )
//		00542          {
//		00543                 isEnriched = 0 ;
//		00544                 // update the enriched-nodes-list of DOMAIN !!!
//		00545                 this->domain->removeNodeFromEnrichedNodesList(this); 
//		00546          }
//		00547   }
//		00548 
//		00549   delete p ;
//		00550   /*
//		00551   // ------------------------- DEBUG --------------------------------------------
//		00552   std::cout<< " checking node " << number << " " << std::endl ;
//		00553   std::cout<< " The first  ratio  :     " << A1/A    << std::endl;
//		00554   std::cout<< " The second ratio  :     " << A2/A   << std::endl;
//		00555   // ----------------------------------------------------------------------------
//		00556   */
//		00557 }
	}
	
	/**
	 * Compares the provided label with label of this
	 * XFEMElementNode. If it matches, returns this
	 * XFEMElementNode, else returns null.
	 * @param label The provided label.
	 * @return This XFEMElementNode if its label matches
	 * with provided label or null if it don't matches.
	 */
//	public XFEMElementNode getNode(String label){
//		if(this.getLabel().equals(label))
//			return this;
//		return null;
//	}
	
	/**
	 * If this Node is enriched, then adds the new
	 * degrees of freedom at this Node.
	 */
	@SuppressWarnings("unchecked")
	public void update(){
		if(this.getIsEnriched() == true){
			// Adds new DOF labels to Node
			Node node = this.getNode();
			PointValues stdDofLabels = new StringPointValues();
			PointValues enrDofLabels = new StringPointValues();
			PointValues newDofLabels = new StringPointValues();
			
			ArrayList<String> stdDofLbls = new ArrayList<String>();
			stdDofLbls.addAll(node.getNodeValues(node.DOF_LABELS).getStringPointValue());
			
			ArrayList<String> enrDofLbls = new ArrayList<String>();
			ListIterator myEnrItems = this.getEnrichmentItemListOfNode().listIterator();
			while(myEnrItems.hasNext()){
				EnrichmentItem myEnrItem = (EnrichmentItem) myEnrItems.next();
				enrDofLbls.addAll(myEnrItem.getMyEnrichedDofLabels().getStringPointValue());
			}
			
			ArrayList<String> newDofLbls = new ArrayList<String>();
			for(int i=0; i<stdDofLbls.size(); i++)
				newDofLbls.add(stdDofLbls.get(i));
			for(int j=0; j<enrDofLbls.size(); j++)
				newDofLbls.add(enrDofLbls.get(j));
			
			stdDofLabels.setPointValueAsString(stdDofLbls);
			enrDofLabels.setPointValueAsString(enrDofLbls);
			newDofLabels.setPointValueAsString(newDofLbls);
			
			if(node.nodeValuesContainsKey(node.DOF_LABELS)){
				node.getNodeValues().put(this.STANDARD_DOF_LABELS, stdDofLabels);
				node.getNodeValues().put(this.ENRICHED_DOF_LABELS, enrDofLabels);
				node.setNodeValues(node.DOF_LABELS, newDofLabels);
			}
			this.nodeValues.put(this.STANDARD_DOF_LABELS, stdDofLabels);
			this.nodeValues.put(this.ENRICHED_DOF_LABELS, enrDofLabels);
			this.nodeValues.put(this.DOF_LABELS, newDofLabels);
			
			//Adds new State Variables, Dual Variables, Unknown Variables and new Equations to Node
			int numberOfNewDofs = enrDofLbls.size();
			ArrayList<Double> newStateVars = new ArrayList<Double>(numberOfNewDofs);
			ArrayList<Double> newDualVars = new ArrayList<Double>(numberOfNewDofs);
			ArrayList<Double> newUnknowDualVars = new ArrayList<Double>(numberOfNewDofs);
			ArrayList<Integer>  newEquations = new ArrayList<Integer>(numberOfNewDofs);
			for(int i=0; i<numberOfNewDofs; i++){
				newStateVars.add(0.0);
				newDualVars.add(0.0);
				newUnknowDualVars.add(0.0);
				newEquations.add(0);
			}
			
			(node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue()).addAll(newStateVars);
			(node.getNodeValues(Node.DUAL_VARIABLE).getDoublePointValue()).addAll(newDualVars);
			(node.getNodeValues(Node.UNKNOWN_DUAL_VARIABLE).getDoublePointValue()).addAll(newUnknowDualVars);
			(node.getNodeValues(node.EQUATIONS).getIntPointValue()).addAll(newEquations);
			
			//debug
//			ListIterator newdoflblsIt = (this.getNode().getNodeValues(node.DOF_LABELS)).getStringPointValue().listIterator();
//			System.out.println();
//			while(newdoflblsIt.hasNext()){
//				String ndl = (String) newdoflblsIt.next();
//				System.out.print(ndl+" ");	
//			}
//			System.out.println();
//			
//			ListIterator newStateVarsIt = (this.getNode().getNodeValues(Node.STATE_VARIABLE)).getDoublePointValue().listIterator();
//			System.out.println();
//			while(newStateVarsIt.hasNext()){
//				double nst = (Double) newStateVarsIt.next();
//				System.out.print(nst+" ");	
//			}
//			System.out.println();
//			
//			ListIterator newDualVarsIt = (this.getNode().getNodeValues(Node.DUAL_VARIABLE)).getDoublePointValue().listIterator();
//			System.out.println();
//			while(newDualVarsIt.hasNext()){
//				double ndv = (Double) newDualVarsIt.next();
//				System.out.print(ndv+" ");	
//			}
//			System.out.println();
//			
//			ListIterator newUnknowDualVarsIt = (this.getNode().getNodeValues(Node.UNKNOWN_DUAL_VARIABLE)).getDoublePointValue().listIterator();
//			System.out.println();
//			while(newUnknowDualVarsIt.hasNext()){
//				double nudv = (Double) newUnknowDualVarsIt.next();
//				System.out.print(nudv+" ");	
//			}
//			System.out.println();
//			
//			ListIterator newEquationsIt = (this.getNode().getNodeValues(node.EQUATIONS)).getIntPointValue().listIterator();
//			System.out.println();
//			while(newEquationsIt.hasNext()){
//				int ne = (Integer) newEquationsIt.next();
//				System.out.print(ne+" ");	
//			}
//			System.out.println();
			//debug
		}
	}
	
	/**
	 * Gets the number of standard degrees of freedom associated
	 * with this node.
	 * @return The number of standard degrees of freedom associated with this node.
	 */
	public int getNumberOfStandardDOFs(){
		if(this.getIsEnriched() == true){
			PointValues pv = this.getNodeValues(this.STANDARD_DOF_LABELS);
			return pv.getSize();
		}
		else
			return (this.getNumberOfDegreesOfFreedom());
		
	}
	
	/**
	 * Gets the number of additional degrees of freedom associated
	 * with this node when it is enriched.
	 * @return The number of additional degrees of freedom associated with this node.
	 */
	public int getNumberOfEnrichedDOFs(){
		if(this.getIsEnriched() == true){
			PointValues pv = this.getNodeValues(this.ENRICHED_DOF_LABELS);
			return pv.getSize();
		}
		else
			return 0;
	}

}
