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
package br.ufmg.dees.insane.model.xfemModel.xfemElement;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;

import br.ufmg.dees.insane.materialMedia.constitutiveModel.CohesiveCrackConstModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialMedia.degeneration.Representation;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.model.femModel.element.ParametricElement;
import br.ufmg.dees.insane.model.femModel.elementNode.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.xfemModel.XFemModel;
import br.ufmg.dees.insane.model.xfemModel.enrichmentItem.CrackInterior;
import br.ufmg.dees.insane.model.xfemModel.enrichmentItem.CrackTip;
import br.ufmg.dees.insane.model.xfemModel.enrichmentItem.EnrichmentItem;
import br.ufmg.dees.insane.model.xfemModel.integrationRule.IntegrationRule;
import br.ufmg.dees.insane.model.xfemModel.integrationRule.SplitGaussLegendreQuadrature;
import br.ufmg.dees.insane.model.xfemModel.xfemElementNode.XFEMElementNode;
import br.ufmg.dees.insane.model.xfemModel.xfemProblemDriver.CohesiveCrackProblemDriver;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.INaturalCoords;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.IVector;
import br.ufmg.dees.insane.util.pointValues.DoublePointValues;
import br.ufmg.dees.insane.util.pointValues.PointValues;
import br.ufmg.dees.insane.util.xfem.Line;
import br.ufmg.dees.insane.util.xfem.Segment;

/**
 * @author Kelson Wolff
 *
 */
public abstract class XFEMElement extends ParametricElement { 

	/**
	 * A marker to know this XFEMElement is needed to recompute its
	 * stiffness matrix when the EnrichmentItem involves as time goes by.
	 */
	protected boolean isUpdated;
	
	/**
	 * The List that stores every EnrichmentItem object interacting
	 * with this XFEMElement.
	 */
	protected List<EnrichmentItem> enrichmentItemList;
	
	/**
	 * Auxiliar temporary field representing the stress vector associated at each gauss point 
	 * of this element (for NonLocalPrincipalStressDirectionTest).
	 */
	protected Map<Degeneration,IVector> stressMap;
	
	/**
	 * A marker to know this XFEMElement is splited by a cohesive crack.
	 */
	protected boolean isCohesiveCrackSplited;
	
	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.model.femModel.element.ParametricElement#addDegeneration(br.ufmg.dees.insane.materialMedia.degeneration.Degeneration)
	 */
	@Override
	public abstract void addDegeneration(Degeneration dg);
	
	/**
	 * Adds the provided Degeneration list to Degeneration
	 * list that belongs to this XFEMElement.
	 * @param dgs
	 */
	public void addDegenerations(List<Degeneration> dgs){
		
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.model.femModel.element.ParametricElement#getElmCoefficient()
	 */
	@Override
	public abstract double getElmCoefficient(); 

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.model.femModel.element.ParametricElement#initDegenerations()
	 */
	@Override
	public abstract void initDegenerations();
	
	/**
	 * @return Returns the number of nodes that belongs to this element.
	 */
	public int getNbNodes(){
		return (this.getIncidence()).size();
	}
	
	/**
	 * Sets the incidence of this Element and sets this Element at each node inside incidence.
	 * @param a  The incidence of this Element.
	 * @uml.property  name="incidence"
	 */
//	public void setIncidence(ArrayList<ElementNode> a) {
//		incidence = a;
//		ListIterator incid = this.getIncidence().listIterator();
//		while(incid.hasNext()){
//			ElementNode node = (ElementNode) incid.next();
//			((XFEMElementNode)node).setElementsThatIbelongTo(this);
//		}
//	}
	
	/** 
	 * Sets the node to this Element and sets this Element at the node.
	 * @param a A Node a in a specified position b.
	 * @param b The position of the Node in the incidence.
	 */
//	public void setNode(XFEMElementNode a, int b){
//		if (incidence.size() != b) {
//			incidence.remove(b);
//			incidence.add(b, a);
//			a.setElementsThatIbelongTo(this);
//		}
//		else{
//			incidence.add(a);
//			a.setElementsThatIbelongTo(this);
//		}
//	}
	
	/**
	 * Adds the provided elementNode a to this
	 * Element's incidence.
	 * @param a The provided XFEMElementNode.
	 */
//	public void addXFEMElmNode(XFEMElementNode a) {
//		a.setElementsThatIbelongTo(this);
//		incidence.add(a);
//	}

	/**
	 * Gets all neighbors elements around this Element, excluding himself.
	 * @return Returns a List that contains all the elements around this Element, excluding himself.
	 */
	public List<XFEMElement> getMyNeighbors(){
		List<XFEMElement> myNeighbors = new ArrayList<XFEMElement>();
		ListIterator<ElementNode> myIncidence = this.getIncidence().listIterator();
		while(myIncidence.hasNext()){
			ElementNode actualNode = myIncidence.next();
			myNeighbors.addAll(((XFEMElementNode)actualNode).getElementsThatIbelongTo());
		}
		// eliminates the repeated objects inside myNeighbors List
		Collection<XFEMElement> neighbors = new HashSet<XFEMElement>(myNeighbors);
		// eliminates the receiver element
		neighbors.remove(this);
		return (new ArrayList<XFEMElement>(neighbors));
	}
	
	/**
	 * Gets the area of this Element.
	 * @return Returns the area of this Element.
	 */
	public abstract double getMyArea();
	
	/**
	 * Gets the number of faces of this Element.
	 * @return Returns the number of faces of this Element.
	 */
	public abstract int getNbFaces();
	
	/**
	 * Gets the number of nodes pertaining at each face of this Element.
	 * @return Returns the number of nodes pertaining at each face of this Element.
	 */
	public abstract int getNbNodesFace();
	
	/**
	 * Gets the Incidence List (Nodes List) of this Element setted in a counter-clock-wise order.
	 * @return Returns the incidence List of this Element setted in a counter-clock-wise order.
	 */
	public abstract ArrayList<ElementNode> getCCWIncidence();
	
	/**
	 * Gets the Incidence Array (Nodes Array)of this Element that hold the label of each node
	 * getted in a counter-clock-wise order.
	 * @return Returns the Incidence Array of this Element that hold the label of each node
	 * getted in a counter-clock-wise order.
	 */
	public abstract String[] getCCWIncidenceString();
	
	/**
	 * Sets the Incidence List (Nodes List) of this Element in a 
	 * counter-clock-wise order.
	 */
	public abstract void setCCWIncidence();
	
	/**
	 * Gets the List of the nodal coordinates of this Element. This List includes 
	 * all nodes coordinates of this Element.
	 * @return Returns the List of the nodal coordinates of this Element.
	 */
	public ArrayList<double[]> getNodalCoords(){
		ArrayList<double[]> coordsArray = new ArrayList<double[]>();
		ArrayList<ElementNode> incid = new ArrayList<ElementNode>();
		incid.addAll(this.getIncidence());
		ListIterator<ElementNode> nodes = incid.listIterator();
		while(nodes.hasNext()){
			ElementNode node = nodes.next();
			double[] coords = new double[3];
			coords[0] = node.getX();
			coords[1] = node.getY();
			coords[2] = node.getZ();
			coordsArray.add(coords);
		}
		return coordsArray;
	}
	
	/**
	 * Gets the Array of the nodal coordinates of this Element. This List includes 
	 * all nodes coordinates of this Element.
	 * @return Returns the Array of the nodal coordinates of this Element.
	 */
	public double[][] getNodalCoordsDouble(){
		double[][] coordsArray = new double[this.getNbNodes()][3];
		ArrayList<ElementNode> incid = new ArrayList<ElementNode>();
		incid.addAll(this.getIncidence());
		ListIterator<ElementNode> nodes = incid.listIterator();
		int i = 0;
		while(nodes.hasNext()){
			ElementNode node = nodes.next();
			coordsArray[i][0] = node.getX();
			coordsArray[i][1] = node.getY();
			coordsArray[i][2] = node.getZ();
			i++;
		}
		return coordsArray;
	}
	
	/**
	 * Gets the List of incidence labels pertaining to each face (edge) of this Element.
	 * @return Returns the List of incidence labels pertaining to each face (edge) of this Element.
	 */
	public ArrayList<String[]> getFacesIncidenceList(){
		ArrayList<String[]> facesIncidence = new ArrayList<String[]>();
		ArrayList<String> labels = new ArrayList<String>();
		ArrayList<ElementNode> incid = new ArrayList<ElementNode>();
		incid.addAll(this.getIncidence());
		incid.add((this.getIncidence()).get(0));
		incid.trimToSize();
		ListIterator<ElementNode> nodes = incid.listIterator();
		while(nodes.hasNext()){
			ElementNode node = nodes.next();
			labels.add(node.getNode().getLabel());
		}
		String[] faceLabels = new String[this.getNbNodesFace()];
		ListIterator<String> lbls = labels.listIterator();
		for(int i=0; i<this.getNbFaces(); i++){
			for(int j=0; j<this.getNbNodesFace(); j++){
				faceLabels[j] = lbls.next();
			}
			facesIncidence.add(faceLabels);
			lbls.previous();
		}
		return facesIncidence;
	}
	
	/**
	 * Gets the Array of incidence labels pertaining to each face (edge) of this Element.
	 * @return Returns the Array of incidence labels pertaining to each face (edge) of this Element.
	 */
	public String[][] getFacesIncidenceArray(){
		
		String[][] facesIncidence = new String[this.getNbFaces()][this.getNbNodesFace()];
		ArrayList<String> labels = new ArrayList<String>();
		ArrayList<ElementNode> incid = new ArrayList<ElementNode>();
		incid.addAll(this.getIncidence());
		incid.add((this.getIncidence()).get(0));
		ListIterator<ElementNode> nodes = incid.listIterator();
		while(nodes.hasNext()){
			ElementNode node = nodes.next();
			labels.add(node.getNode().getLabel());
		}
		ListIterator<String> lbls = labels.listIterator();
		for(int i=0; i<this.getNbFaces(); i++){
			for(int j=0; j<this.getNbNodesFace(); j++){
				facesIncidence[i][j] = lbls.next();
			}
			lbls.previous();
		}
		return facesIncidence;
	}
	
	/**
	 * Auxiliar temporary method for NonLocalPrincipalStressDirectionTest.
	 * @param sigmas The list of stress vectors of this Element associated at each degeneration.
	 */
	public void setStress(ArrayList<IVector> sigmas){
		ArrayList<Degeneration> dgs = this.getDegenerations();
		stressMap = new HashMap<Degeneration,IVector>(dgs.size());
		int index = 0;
		ListIterator<Degeneration> degens = dgs.listIterator();
		while(degens.hasNext()){
			Degeneration degen = degens.next();
			stressMap.put(degen,sigmas.get(index));
			index++;
		}
	}
	
	/**
	 * Auxiliar temporary method for NonLocalPrincipalStressDirectionTest.
	 * @param dg The degeneration (gauss point) pertaining to this element.
	 * @return The stress vector associated at degeneration dg.
	 */
	public IVector getStress(Degeneration dg){
		return (IVector)stressMap.get(dg);
	}
	
	/**
	 * @return Returns the enrichmentItemList.
	 */
	public List<EnrichmentItem> getEnrichmentItemList() {
		return enrichmentItemList;
	}
	
	/**
	 * @param i The position of the enrichment item.
	 * @return Returns the enrichment item at position i.
	 */
	public EnrichmentItem getEnrichmentItem(int i) {
		return enrichmentItemList.get(i);
	}

	/**
	 * @param enrichmentItemList The enrichmentItemList to set.
	 */
	public void setEnrichmentItemList(List<EnrichmentItem> enrichmentItemList) {
		this.enrichmentItemList = enrichmentItemList;
	}
	
	/**
	 * @param enrichItem The enrichment item to set.
	 */
	public void setEnrichmentItem(EnrichmentItem enrichItem) {
		this.enrichmentItemList.add(enrichItem);
	}

	/**
	 * @return Returns the isUpdated.
	 */
	public boolean isUpdated() {
		return isUpdated;
	}

	/**
	 * @param isUpdated The isUpdated to set.
	 */
	public void setUpdated(boolean isUpdated) {
		this.isUpdated = isUpdated;
	}
	
	/**
	 * Check if this element interacts with each provided enrichment item or not. 
	 * If so, insert this element into the list of each enrichment item.
	 * @param enrItemList The List holding each enrichment item of the XFEM Model.
	 */
	public void treatGeoMeshInteraction(List<EnrichmentItem> enrItemList){
		ListIterator<EnrichmentItem> eItemIt = enrItemList.listIterator();
		while(eItemIt.hasNext()){
			EnrichmentItem enrItem = eItemIt.next();
			if(enrItem instanceof CrackInterior){
				CrackInterior crackInt = (CrackInterior) enrItem;
				crackInt.treatMeshGeoInteraction(this);
			}			
		}
	}
	
	/**
	 * Returns true if this element is enriched (at least one node is enriched)
	 * and false otherwise.
	 * @return True if this element is enriched and false otherwise.
	 */
	public boolean isEnriched(){
		int count = 0;
		ListIterator<ElementNode> nodes = this.getIncidence().listIterator();
		while(nodes.hasNext()){
			XFEMElementNode node = (XFEMElementNode) nodes.next();
			if(node.getIsEnriched() == true)
				count += 1;
		}
		return (count != 0)?true:false ;
	}
	
	/**
	 * If this element is enriched with provided enrichment item enrItem,  
	 * then insert enrItem into the list of enrichment items.
	 * @param enrItem The enrichment item to set.
	 */
	public void isEnrichedWith(EnrichmentItem enrItem){
		if(this.enrichmentItemList == null){
			this.enrichmentItemList = new ArrayList<EnrichmentItem>();
		}
		if(!this.getEnrichmentItemList().contains(enrItem)){
			this.setEnrichmentItem(enrItem);
		}
	}

	/**
	 * Gets the incidence member and enriches each node that belongs
	 * to this XFEMElement. If a node is located on an edge that holds
	 * the crack tip, so this node isn't enriched. Sets the enriched
	 * nodes to enrichedNodesList member of provided XFemModel model.
	 * @param enrItem The provided EnrichmentItem.
	 * @param model The provided XFemModel.
	 */
	public abstract void setEnrichmentForMyNodes(EnrichmentItem enrItem, XFemModel model);
	
	/**
	 * Returns true if provided point testPoint is on any edge of this
	 * XFEMElement or false if it isn't.
	 * @param testPoint The provided point for testing.
	 * @return True if provided point testPoint is on any edge of this
	 * XFEMElement or false if it isn't.
	 */
	public boolean isOnEdge(IPoint3d testPoint){
		List<IPoint3d> pts = new ArrayList<IPoint3d>();
		for(int i=0; i<this.getNbNodes(); i++){
			 XFEMElementNode node = (XFEMElementNode) this.getNode(i);
			 IPoint3d p = new IPoint3d(node.getX(),node.getY());
			 pts.add(p);
		}
		
		boolean found = false;
		Segment s = new Segment();
		int i = 0;
		while((i<pts.size()) && (!found)){
			if(i<(pts.size()-1)){
				s.setFirstPoint((IPoint3d)pts.get(i));
				s.setSecondPoint((IPoint3d)pts.get(i+1));
			}
			if(i == (pts.size()-1)){
				s.setFirstPoint((IPoint3d)pts.get(i));
				s.setSecondPoint((IPoint3d)pts.get(0));	
			}
			double x = s.getSecondPoint().getX()-s.getFirstPoint().getX();
			double y = s.getSecondPoint().getY()-s.getFirstPoint().getY();
			s.setVector(new IPoint3d(x,y));
			
			if(s.on(testPoint))
				found = true;
			i++;
		}
		return found;
	}
	
	/**
	 * Builds a new instance of this XFEMElement making a copy
	 * of each field to the new instance fields.
	 * @return A clone of this XFEMElement.
	 */
	public abstract XFEMElement cloneMyself();
	
	/**
	 * 
	 *
	 */
	public void reinitializeStateOfElement(){
		this.isUpdated = false;
	}
	
	/**
	 * 
	 *
	 */
	public void setStateOfElement(){
		this.isUpdated = true;
	}
	
	/**
	 * Clears the List of Enrichment Items
	 * that belong to this XFEMElement.
	 */
	public void eraseListOfEnrichmentItems(){
		this.enrichmentItemList.clear();
	}
	
	/**
	 * Returns true if there is intersection between this XFEMElement
	 * and provided Segment seg and false if there isn't.
	 * @param seg The provided Segment.
	 * @return True if there is intersection between this XFEMElement
	 * and provided Segment seg and false if there isn't.
	 */
	public boolean intersects(Segment seg){
		
		List<IPoint3d> pts = new ArrayList<IPoint3d>();
		ListIterator<ElementNode> incid = this.getIncidence().listIterator();
		while(incid.hasNext()){
			ElementNode node = incid.next();
			IPoint3d point = new IPoint3d(node.getX(),node.getY());
			pts.add(point);
		}
		
		boolean ret = false;
		Segment s = new Segment();
		for(int i=0; i<pts.size(); i++){
			if(i<(pts.size()-1)){
				s.setFirstPoint((IPoint3d)pts.get(i));
				s.setSecondPoint((IPoint3d)pts.get(i+1));
			}
			if(i == (pts.size()-1)){
				s.setFirstPoint((IPoint3d)pts.get(i));
				s.setSecondPoint((IPoint3d)pts.get(0));	
			}
			double x = s.getSecondPoint().getX()-s.getFirstPoint().getX();
			double y = s.getSecondPoint().getY()-s.getFirstPoint().getY();
			s.setVector(new IPoint3d(x,y));
			
			ret = ret || seg.intersects(s);
		}

		return ret;
	}
	
	/**
	 * Returns true if there is intersection between this XFEMElement
	 * and provided Line line and false if there isn't.
	 * @param line The provided Segment.
	 * @return True if there is intersection between this XFEMElement
	 * and provided Line line and false if there isn't.
	 */
	public boolean intersects(Line line){
		
		List<IPoint3d> pts = new ArrayList<IPoint3d>();
		ListIterator<ElementNode> incid = this.getIncidence().listIterator();
		while(incid.hasNext()){
			ElementNode node = incid.next();
			IPoint3d point = new IPoint3d(node.getX(),node.getY());
			pts.add(point);
		}
		
		boolean ret = false;
		Segment s = new Segment();
		for(int i=0; i<pts.size(); i++){
			if(i<(pts.size()-1)){
				s.setFirstPoint((IPoint3d)pts.get(i));
				s.setSecondPoint((IPoint3d)pts.get(i+1));
			}
			if(i == (pts.size()-1)){
				s.setFirstPoint((IPoint3d)pts.get(i));
				s.setSecondPoint((IPoint3d)pts.get(0));	
			}
			double x = s.getSecondPoint().getX()-s.getFirstPoint().getX();
			double y = s.getSecondPoint().getY()-s.getFirstPoint().getY();
			s.setVector(new IPoint3d(x,y));
			
			ret = ret || line.intersects(s);
		}

		return ret;
	}
	
	/**
	 * Returns true if this XFEMElement is located at mesh's 
	 * boundary (if one edge belonging to this element is
	 * located at mesh's boundary at least) and false if it isn't.
	 * @return True if this XFEMElement is located at mesh's 
	 * boundary and false if it isn't.
	 */
	public boolean isBoundaryElement(){
		int nbNeighSegs = 0;
		int nbMySegs = this.getNbNodes();
		
		List<IPoint3d> myPts = new ArrayList<IPoint3d>();
		ListIterator<ElementNode> myIncid = this.getIncidence().listIterator();
		while(myIncid.hasNext()){
			ElementNode myNode = myIncid.next();
			IPoint3d myPoint = new IPoint3d(myNode.getX(),myNode.getY());
			myPts.add(myPoint);
		}
		Segment mySeg = new Segment();
		for(int i=0; i<myPts.size(); i++){
			if(i<(myPts.size()-1)){
				mySeg.setFirstPoint((IPoint3d)myPts.get(i));
				mySeg.setSecondPoint((IPoint3d)myPts.get(i+1));
			}
			if(i == (myPts.size()-1)){
				mySeg.setFirstPoint((IPoint3d)myPts.get(i));
				mySeg.setSecondPoint((IPoint3d)myPts.get(0));	
			}
			double x = mySeg.getSecondPoint().getX()-mySeg.getFirstPoint().getX();
			double y = mySeg.getSecondPoint().getY()-mySeg.getFirstPoint().getY();
			mySeg.setVector(new IPoint3d(x,y));
			
			ListIterator<XFEMElement> neighbors = this.getMyNeighbors().listIterator();
			while(neighbors.hasNext()){
				XFEMElement neighElm = neighbors.next();
				List<IPoint3d> neighPts = new ArrayList<IPoint3d>();
				ListIterator<ElementNode> neighIncid = neighElm.getIncidence().listIterator();
				while(neighIncid.hasNext()){
					ElementNode neighNode = neighIncid.next();
					IPoint3d neighPoint = new IPoint3d(neighNode.getX(),neighNode.getY());
					neighPts.add(neighPoint);
				}
				Segment neighSeg = new Segment();
				for(int j=0; j<neighPts.size(); j++){
					if(j<(neighPts.size()-1)){
						neighSeg.setFirstPoint((IPoint3d)neighPts.get(j));
						neighSeg.setSecondPoint((IPoint3d)neighPts.get(j+1));
					}
					if(j == (neighPts.size()-1)){
						neighSeg.setFirstPoint((IPoint3d)neighPts.get(j));
						neighSeg.setSecondPoint((IPoint3d)neighPts.get(0));	
					}
					double nx = neighSeg.getSecondPoint().getX()-neighSeg.getFirstPoint().getX();
					double ny = neighSeg.getSecondPoint().getY()-neighSeg.getFirstPoint().getY();
					neighSeg.setVector(new IPoint3d(nx,ny));
					
					if(mySeg.isCoincidental(neighSeg))
						nbNeighSegs = nbNeighSegs + 1;
				}
			}
		}
		return ( (nbNeighSegs != nbMySegs) ? true:false );
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.model.femModel.element.ParametricElement#update()
	 */
	@Override
	public void update() {
		// If this XFEMElement is initially splited, computes new integration points and new degenerations
		// using new Integration Rule with class SplitGaussLegendreQuadrature
		if(this.isUpdated == true){
//			Degeneration oldDg = super.getDegenerations().get(0);
//			int i = 0;
//			if(oldDg instanceof CrossSection)
//				i = 1;
//			else if(oldDg instanceof PrescribedDegeneration)
//				i = 2;
//			else if(oldDg instanceof Thickness)
//				i = 3;
			Degeneration oldDg = super.getDegenerations().get(0);
			Material oldDgMaterial = oldDg.getMaterial();
			double oldDgThickness = ((PrescribedDegeneration)oldDg).getThickness();
			
			this.degenerations.clear();
			
			IntegrationRule integrationRule = new SplitGaussLegendreQuadrature();
			integrationRule.setUpIntegrationPoints(this, this.getIntegrationOrder().getXiIntegOrder());
			
			// Computes new integration points for subtriangles on 2D domain
			List<IPoint3d> integrationPointsListOn2dDomain = ((SplitGaussLegendreQuadrature)integrationRule).getIntegrationPointsListOn2dDomain();
			List<Double> weightListOn2dDomain = ((SplitGaussLegendreQuadrature)integrationRule).getWeightListOn2dDomain();
			ListIterator<IPoint3d> integrationPointsOn2dDomain = integrationPointsListOn2dDomain.listIterator();
			ListIterator<Double> weightsOn2dDomain = weightListOn2dDomain.listIterator();
			int k = 1;
			while(integrationPointsOn2dDomain.hasNext()){
				Degeneration newDg = new PrescribedDegeneration();
//				Degeneration newDg = null;
//				switch(i){
//				case 1: newDg = new CrossSection();
//				case 2: newDg = new PrescribedDegeneration();
//				case 3: newDg = new Thickness();
//				}
				IPoint3d ip = integrationPointsOn2dDomain.next();
				double w = weightsOn2dDomain.next();
				Representation representation = new Representation();
				INaturalCoords nc = new INaturalCoords();
				nc.setCsi1(ip.getX());
				nc.setCsi2(ip.getY());
				representation.setNaturalcoords(nc);
				representation.setWeight(w);
				representation.setAnalysisModel(this.getAnalysisModel());
				// Sets standard constitutive model to degeneration
				representation.setCm(this.getConstitutiveModel());
				newDg.setRepresentation(representation);
				newDg.setLabel("IP-"+k);
				newDg.setOriginalLabel("IP-"+k);
				((PrescribedDegeneration)newDg).setMaterial(oldDgMaterial);
				((PrescribedDegeneration)newDg).setThickness(oldDgThickness);
				this.degenerations.add(newDg);
				k++;
			}
			// Computes new integration points for crack segment on 1D domain
			ConstitutiveModel cohesiveCrackConstModel = null;
			ListIterator<EnrichmentItem> enrItems = this.getEnrichmentItemList().listIterator();
			while(enrItems.hasNext()){
				EnrichmentItem enrItem = enrItems.next();
				if(enrItem instanceof CrackInterior)
					cohesiveCrackConstModel = ((CrackInterior)enrItem).getMyConstitutiveModel();
			}
			List<IPoint3d> integrationPointsListOn1dDomain = ((SplitGaussLegendreQuadrature)integrationRule).getIntegrationPointsListOn1dDomain();
			List<Double> weightListOn1dDomain = ((SplitGaussLegendreQuadrature)integrationRule).getWeightListOn1dDomain();
			ListIterator<IPoint3d> integrationPointsOn1dDomain = integrationPointsListOn1dDomain.listIterator();
			ListIterator<Double> weightsOn1dDomain = weightListOn1dDomain.listIterator();
			while(integrationPointsOn1dDomain.hasNext()){
				Degeneration newDg = new PrescribedDegeneration();
				IPoint3d ip = integrationPointsOn1dDomain.next();
				double w = weightsOn1dDomain.next();
				Representation representation = new Representation();
				INaturalCoords nc = new INaturalCoords();
				nc.setCsi1(ip.getX());
				nc.setCsi2(ip.getY());
				representation.setNaturalcoords(nc);
				representation.setWeight(w);
				representation.setAnalysisModel(this.getAnalysisModel());
				// Sets the Cohesive Crack Constitutive Model to degeneration
				representation.setCm(cohesiveCrackConstModel);
				representation.init();
				representation.getCm().init(representation.getPreviousVariables(), representation.getConstitutiveVariables(), representation.getAnalysisModel(), oldDgMaterial);
				newDg.setRepresentation(representation);
				newDg.setLabel("IP-"+k);
				newDg.setOriginalLabel("IP-"+k);
				((PrescribedDegeneration)newDg).setMaterial(oldDgMaterial);
				((PrescribedDegeneration)newDg).setThickness(oldDgThickness);
				this.degenerations.add(newDg);
				k++;
			}
			this.setCohesiveCrackSplited(true);
		}
		// If this element was splited and was updated (computed new integration points for numerical integration)
		// updates the constitutive variable for its degenerations.
		else if(this.isCohesiveCrackSplited()){
			ListIterator<Degeneration> dgs = this.getDegenerations().listIterator();
	        while(dgs.hasNext()) {
	            Degeneration degeneration = dgs.next();
	            Representation representation = degeneration.getRepresentation();
	            if(representation.getCm() instanceof CohesiveCrackConstModel){
	            	IPoint3d point = new IPoint3d(representation.getNaturalcoords().getCsi1(),representation.getNaturalcoords().getCsi2());
		            HashMap<Object,Object> cv = representation.getConstitutiveVariables();
		            if(cv.containsKey("COHESIVE_CRACK_DISPLACEMENTS")){
		            	IVector cohesiveCrackDisplacements = this.getCohesiveCrackDisplacementsAt(point);
		            	CohesiveCrackConstModel cm = (CohesiveCrackConstModel) representation.getCm();
		            	cm.setCohesiveCrackDisplacements(cohesiveCrackDisplacements, cv);
		            }
		            representation.update();
	            } 
	        }
		}
		else{
			super.update();
		}
		
	}
	
	/**
	 * Makes segments from the edges of this XFEMElement and
	 * returns a List holding these segments. The segments are
	 * defined by each node from incidence and its next neighbor
	 * computed in ccw direction.
	 * @return A List holding segments created from the edges
	 * of this XFEMElement.
	 */
	public List<Segment> getSegmentedEdges(){
		List<Segment> segments = new ArrayList<Segment>();
		
		List<IPoint3d> pts = new ArrayList<IPoint3d>();
		ListIterator<ElementNode> incid = this.getIncidence().listIterator();
		while(incid.hasNext()){
			ElementNode node = incid.next();
			IPoint3d point = new IPoint3d(node.getX(),node.getY());
			pts.add(point);
		}
		
		for(int i=0; i<pts.size(); i++){
			Segment s = new Segment();
			if(i<(pts.size()-1)){
				s.setFirstPoint((IPoint3d)pts.get(i));
				s.setSecondPoint((IPoint3d)pts.get(i+1));
			}
			if(i == (pts.size()-1)){
				s.setFirstPoint((IPoint3d)pts.get(i));
				s.setSecondPoint((IPoint3d)pts.get(0));	
			}
			double x = s.getSecondPoint().getX()-s.getFirstPoint().getX();
			double y = s.getSecondPoint().getY()-s.getFirstPoint().getY();
			s.setVector(new IPoint3d(x,y));
			segments.add(s);
		}
		return segments;
	}
	
	/**
	 * Makes segments from the edges of this XFEMElement and
	 * returns a List holding these segments. The segments are
	 * defined by each corner node from incidence and next corner
	 * node computed in ccw direction.
	 * @return A List holding segments created from the edges
	 * of this XFEMElement.
	 */
	public abstract List<Segment> getSegmentedEdgesCorners();
	
	/**
	 * Gets the edge's incidence in which is located the provided
	 * crack tip.
	 * @param cTip The provided crack tip.
	 * @return A list holding the nodes that composes the element 
	 * edge on which is located the provided crack tip. 
	 */
	public List<XFEMElementNode> getTipEdgeIncidence(CrackTip cTip) {
		List<XFEMElementNode> nodesList = new ArrayList<XFEMElementNode>();
		IPoint3d cTipPoint = new IPoint3d(cTip.getTip().getCoordinates(0),cTip.getTip().getCoordinates(1));
		int i = 0;
		int index = 0;
		boolean found = false;
		ListIterator<Segment> segs = this.getSegmentedEdgesCorners().listIterator();
		while(segs.hasNext() && !found){
			i = i + 1;
			Segment seg = segs.next();
			if(seg.on(cTipPoint)){
				index = i;
				found = true;
			}
		}	
		String[][] nodeLabels = this.getFacesIncidenceArray();
		for(int j=0; j<nodeLabels.length; j++){
			String labelNode = nodeLabels[index - 1][j];
			ListIterator<ElementNode> nodes = this.getIncidence().listIterator();
			while(nodes.hasNext()){
				XFEMElementNode node = (XFEMElementNode)nodes.next();	
				if(labelNode.equals(node.getNode().getLabel()))
					nodesList.add(node);
			}
		}
		return nodesList;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.model.femModel.element.Element#addNode(br.ufmg.dees.insane.model.femModel.node.Node)
	 */
	@SuppressWarnings("unchecked")
	@Override
	public void addNode(Node a) {
		// TODO Auto-generated method stub
		HashMap hm1 = a.getNodeValues();
		HashMap hm2 = (HashMap) hm1.get("XFEM_NODE_VALUES");
		ArrayList<XFEMElement> value = (ArrayList<XFEMElement>) hm2.get("ELEMENTS_THAT_I_BELONG_TO");
		value.add(this);
		XFEMElementNode nd = new XFEMElementNode(a);
		incidence.add(nd);
	}
	
	
	
	/**
	 * Partitions split elements and tip elements into sub-triangles
	 * for numerical integration of the weak form.
	 * For computational cost, these sub-triangles are already defined in local coord. system
	 * of the parent 3 noded triangle element.
	 * @return A List holding the coordinates of sub-triangles in local coord. system.
	 */
	public abstract List<List<IPoint3d>> partitionMySelfInLocalCoords();
	
	/**
	 * Partitions split elements and tip elements into sub-triangles
	 * for numerical integration of the weak form.
	 * In this method, these sub-triangles are defined in global coord. system.
	 * @return A List holding the coordinates of sub-triangles in global coord. system.
	 */
	public abstract List<List<IPoint3d>> partitionMySelfInGlobalCoords();
	
	/**
	 * Transforms the coordinates of a provided cartesian point
	 * to natural coordinates.
	 * @param cartesianPoint The provided point in cartesian coordinates.
	 * @return The local coordinates for provided point that belongs to 
	 * this element.
	 */
	public abstract IPoint3d cartesianCoordsToNaturalCoords(IPoint3d cartesianPoint);
	
	/**
	 * Transforms the coordinates of a provided natural point
	 * to cartesian coordinates.
	 * @param naturalPoint The provided point in natural coordinates.
	 * @return The cartesian coordinates for a provided point that belongs to
	 * this element.
	 */
	public abstract IPoint3d naturalCoordsToCartesianCoords(IPoint3d naturalPoint);
	
	/**
	 * Gets the number of standard degrees of freedom associated
	 * with this element.
	 * @return The number of standard degrees of freedom associated with this element.
	 */
	public int getNumberOfStandardDOFs(){
		return (this.getAnalysisModel().getDominion()*this.getNbNodes());
	}
	
	/**
	 * Gets the number of additional degrees of freedom associated
	 * with this element when it is enriched.
	 * @return The number of additional degrees of freedom associated with this element.
	 */
	public int getNumberOfEnrichedDOFs(){
		int count = 0;
		ListIterator<ElementNode> nodes = this.getIncidence().listIterator();
		while(nodes.hasNext()){
			XFEMElementNode node = (XFEMElementNode) nodes.next();
			if(node.getIsEnriched() == true)
				count += 1;
		}
		return (this.getAnalysisModel().getDominion()*count);
	}
	
	/**
	 * If this element is splited by a cohesive crack, gets the normal 
	 * and tangential displacements associated with cohesive crack
	 * surfaces separation at provided point ([[u]]). The normal 
	 * and tangential displacements are computed in a local system coordinates
	 * relative to normal and tangencial direction, respectively, of crack surface.
	 * This method is valid only for cohesive crack constitutive model computations.
	 * @param aPoint The provided point located at crack line domain (provided in 
	 * local coordinates of this element).
	 * @return The normal and tangential displacements associated with 
	 * cohesive crack surfaces separation at provided point.
	 */
	@SuppressWarnings("static-access")
	public IVector getCohesiveCrackDisplacementsAt(IPoint3d aPoint){
		double[] point = new double[2];
		point[0] = aPoint.getX();
		point[1] = aPoint.getY();
		IVector shapeFunctions = this.getShape().getShapeFunction(point, null);
		int j = 0;
		
		// Computes [[Dx]] and [[Dy]] at provided point in local system coordinates relative to element.
		double localElementEnrichedDx = 0.0;
		double localElementEnrichedDy = 0.0;
		ListIterator<ElementNode> nodes = this.getIncidence().listIterator();
		while(nodes.hasNext()){
			XFEMElementNode node = (XFEMElementNode) nodes.next();
			if(node.getIsEnriched() == true){
				DoublePointValues displacements = (DoublePointValues) node.getNodeValues(node.STATE_VARIABLE);
				ArrayList<Double> displacems = displacements.getDoublePointValue();
				int initCount = node.getNumberOfStandardDOFs();
				localElementEnrichedDx += shapeFunctions.getElement(j) * displacems.get(initCount);
				localElementEnrichedDy += shapeFunctions.getElement(j) * displacems.get(initCount+1);
			}
			j++;
		}
		IVector dx = new IVector(3);
		IVector dy = new IVector(3);
		dx.zero();
		dy.zero();
		dx.setElement(0, localElementEnrichedDx);
		dy.setElement(1, localElementEnrichedDy); 
		
		
		// Computes [[Dn]] and [Dt]] in crack reference coordinates (n = normal direction; t = tangential direction)
		CrackTip crackTip = null;
		ListIterator<EnrichmentItem> enrItems = this.getEnrichmentItemList().listIterator();
		while(enrItems.hasNext()){
			EnrichmentItem enrItem = enrItems.next();
			if(enrItem instanceof CrackTip)
				crackTip = (CrackTip) enrItem;
		}
		IVector normal = crackTip.getNormalCrackVector();
		IVector tangent = new IVector(3);
		tangent.setElement(0, -normal.getElement(1));
		tangent.setElement(1, normal.getElement(0));
		
		double localCrackEnrichedDn = dx.dot(normal) + dy.dot(normal);
		double localCrackEnrichedDt = dx.dot(tangent) + dy.dot(tangent);
		IVector localCrackDisplacements = new IVector(2);
		localCrackDisplacements.setElement(0, localCrackEnrichedDn);
		localCrackDisplacements.setElement(1, localCrackEnrichedDt);
		
		return localCrackDisplacements;
	}
	
//	/**
//	 * If this element is splited by a cohesive crack, gets the normal 
//	 * and tangential displacements associated with cohesive crack
//	 * surfaces separation at provided point ([[u]]). The normal 
//	 * and tangential displacements are computed in a local system coordinates
//	 * relative to normal and tangencial direction, respectively, of crack surface.
//	 * This method is valid only for cohesive crack constitutive model computations.
//	 * @param aPoint The provided point located at crack line domain (provided in 
//	 * local coordinates of this element).
//	 * @return The normal and tangential displacements associated with 
//	 * cohesive crack surfaces separation at provided point.
//	 */
//	@SuppressWarnings("static-access")
//	public IVector getCohesiveCrackDisplacementsAt(IPoint3d aPoint){
//		double[] point = new double[2];
//		point[0] = aPoint.getX();
//		point[1] = aPoint.getY();
//		IVector shapeFunctions = this.getShape().getShapeFunction(point, null);
//		int j = 0;
//		
//		// Computes [[Dx]] and [[Dy]] at provided point in local system coordinates relative to element.
//		double localElementEnrichedDx = 0.0;
//		double localElementEnrichedDy = 0.0;
//		ListIterator nodes = this.getIncidence().listIterator();
//		while(nodes.hasNext()){
//			XFEMElementNode node = (XFEMElementNode) nodes.next();
//			if(node.getIsEnriched() == true){
//				DoublePointValues displacements = (DoublePointValues) node.getNodeValues(node.STATE_VARIABLE);
//				ArrayList<Double> displacems = displacements.getDoublePointValue();
//				int initCount = node.getNumberOfStandardDOFs();
//				localElementEnrichedDx += shapeFunctions.getElement(j) * displacems.get(initCount);
//				localElementEnrichedDy += shapeFunctions.getElement(j) * displacems.get(initCount+1);
//			}
//			j++;
//		}
//		
//		// Computes [[Dn]] and [Dt]] in crack reference coordinates (n = normal direction; t = tangential direction)
//		
//		CrackInterior crackInt = null;
//		ListIterator enrItems = this.getEnrichmentItemList().listIterator();
//		while(enrItems.hasNext()){
//			EnrichmentItem enrItem = (EnrichmentItem) enrItems.next();
//			if(enrItem instanceof CrackInterior)
//				crackInt = (CrackInterior) enrItem;
//		}
//		int lastIndex = crackInt.getMyTips().size() - 1;
//		CrackTip cTip = crackInt.getMyTips().get(lastIndex);
//		Segment crackSegment = cTip.getTipSegment();
//		IMatrix T = new IMatrix(2,2);
//		T.setZero();
//		IPoint3d vectorCrack = new IPoint3d(crackSegment.getFirstPoint().getX()-crackSegment.getSecondPoint().getX(),crackSegment.getFirstPoint().getY()-crackSegment.getSecondPoint().getY());
//		double normVectorCrack = Math.sqrt(Math.pow(vectorCrack.getX(), 2.0) + Math.pow(vectorCrack.getY(), 2.0));
//		double c = vectorCrack.getX()/normVectorCrack;
//		double s = vectorCrack.getY()/normVectorCrack;
//		double localCrackEnrichedDt = c*localElementEnrichedDx + s*localElementEnrichedDy;
//		double localCrackEnrichedDn = -s*localElementEnrichedDx + c*localElementEnrichedDy;
//		IVector localCrackDisplacements = new IVector(2);
//		localCrackDisplacements.setElement(0, localCrackEnrichedDt);
//		localCrackDisplacements.setElement(1, localCrackEnrichedDn);
//		
//		return localCrackDisplacements;
//	}

	/**
	 * Returns true if this XFEMElement is splited by a cohesive crack
	 * and false if it isn't.
	 * @return the isCohesiveCrackSplited
	 */
	public boolean isCohesiveCrackSplited() {
		return isCohesiveCrackSplited;
	}

	/**
	 * Sets true to isCohesiveCrack member if this XFEMElement is
	 * splited by a cohesive crack and false if it isn't.
	 * @param isCohesiveCrackSplited the isCohesiveCrackSplited to set
	 */
	public void setCohesiveCrackSplited(boolean isCohesiveCrackSplited) {
		this.isCohesiveCrackSplited = isCohesiveCrackSplited;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.model.femModel.element.ParametricElement#getStateVariables()
	 */
	@Override
	public double[] getStateVariables() {
		// TODO Auto-generated method stub
		double[] elmNodeStateVariables = new double[(this.getNumberOfDegreesOfFreedom())];
		ListIterator<ElementNode> nodes = incidence.listIterator();
		int j = 0;
		while(nodes.hasNext()) {
			int k = 0;
			ElementNode node = nodes.next();
			PointValues pv = node.getNodeValues(Node.DOF_LABELS);
			for(int i=0; i<pv.getSize(); i++) {
				elmNodeStateVariables[k+j] = node.getNode().getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(i);
				k++;
			}
			j = (j + pv.getSize());
		}
		return(elmNodeStateVariables);
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.model.femModel.element.Element#getPointInternalVariables(br.ufmg.dees.insane.materialMedia.degeneration.Degeneration)
	 */
	@Override
	public IVector getPointInternalVariables(Degeneration dg) {
		// TODO Auto-generated method stub
		IVector displ = new IVector(this.getStateVariables()); 
		IMatrix matrixB = null;
		if(this.isEnriched()){
			IMatrix matrixBu = ((CohesiveCrackProblemDriver)problemDriver).getStandardBmatrixAt(dg, this);
			IMatrix matrixBa = ((CohesiveCrackProblemDriver)problemDriver).getEnrichedBmatrixAt(dg, this);
			matrixBu.followedByAtRight(matrixBa);
			matrixB = matrixBu;
		}	
		else
			matrixB = ((CohesiveCrackProblemDriver)problemDriver).getStandardBmatrixAt(dg, this);
		matrixB = dg.internalVariableOperatorModifier(matrixB);
		return (matrixB.mul(displ));
	}
	
	
	
}
