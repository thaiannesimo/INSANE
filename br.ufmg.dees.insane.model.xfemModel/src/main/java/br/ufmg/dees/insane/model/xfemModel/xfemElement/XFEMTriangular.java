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
import java.util.List;
import java.util.ListIterator;

import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialMedia.degeneration.Representation;
import br.ufmg.dees.insane.materialMedia.degeneration.Thickness;
import br.ufmg.dees.insane.materialMedia.materialPoint.MaterialPoint;
import br.ufmg.dees.insane.model.femModel.elementNode.ElementNode;
import br.ufmg.dees.insane.model.xfemModel.XFemModel;
import br.ufmg.dees.insane.model.xfemModel.enrichmentItem.CrackInterior;
import br.ufmg.dees.insane.model.xfemModel.enrichmentItem.CrackTip;
import br.ufmg.dees.insane.model.xfemModel.enrichmentItem.EnrichmentItem;
import br.ufmg.dees.insane.model.xfemModel.geometryEntity.PiecewiseLinear;
import br.ufmg.dees.insane.model.xfemModel.geometryEntity.Vertex;
import br.ufmg.dees.insane.model.xfemModel.phenomenaDetector.CohesiveCrackPropagation;
import br.ufmg.dees.insane.model.xfemModel.xfemElementNode.XFEMElementNode;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.INaturalCoords;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.IVector;
import br.ufmg.dees.insane.util.extrapolation.TriangularLagrangeanExtrapolation2D;
import br.ufmg.dees.insane.util.numericalIntegration.AreaGaussPoint;
import br.ufmg.dees.insane.util.numericalIntegration.IntegrationPoint;
import br.ufmg.dees.insane.util.xfem.Partitioning2D;
import br.ufmg.dees.insane.util.xfem.Segment;

/**
 * @author Kelson Wolff
 *
 */
public abstract class XFEMTriangular extends XFEMElement { 
	
	/**
	 * Comment for <code>serialVersionUID</code>
	 */
	private static final long serialVersionUID = 1L;

	/**
	 * 
	 */
	public XFEMTriangular() {
		super();
		// TODO Auto-generated constructor stub
	}
	
	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.model.femModel.element.ParametricElement#initDegenerations()
	 */
	@Override
	public void initDegenerations()
    {
		int k = 1;
		IntegrationPoint ip = new AreaGaussPoint();
		for(int i = 0; i < (this.integrationOrder.getXiIntegOrder()); i++)
		{
			Representation representation = new Representation();
			INaturalCoords nc = new INaturalCoords();
			nc.setCsi1(ip.getCoord(this.integrationOrder.getXiIntegOrder()-1,(3*i)));
			nc.setCsi2(ip.getCoord(this.integrationOrder.getXiIntegOrder()-1,(3*i+1)));
			representation.setNaturalcoords(nc);
			representation.setWeight(ip.getWeight(this.integrationOrder.getXiIntegOrder()-1,i));
			representation.setAnalysisModel(this.getAnalysisModel());
			representation.setCm(this.getConstitutiveModel());
			(this.getDegenerations().get(k-1)).setRepresentation(representation);
			(this.getDegenerations().get(k-1)).setLabel("IP-"+k);
			k++;
		}
    }

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.model.femModel.element.ParametricElement#getElmCoefficient()
	 */
	@Override
	/** Return the element integrationCoefficient
	*@return The thickness * 1/2 of this triangular parametric element.
	*/
	public double getElmCoefficient()
	{
		return 0.5;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.model.femModel.element.ParametricElement#addDegeneration(br.ufmg.dees.insane.materialMedia.degeneration.Degeneration)
	 */
	@Override
	public void addDegeneration(Degeneration dg){
		if (dg instanceof PrescribedDegeneration) {
		    try {
			this.degenerations.add((PrescribedDegeneration)(((PrescribedDegeneration)dg).clone()));
		    }
		    catch (CloneNotSupportedException e) {
			e.printStackTrace();
		    }
		}
		else {
		    Degeneration dgn = new Thickness();
		    dgn.setOriginalLabel(dg.getOriginalLabel());

		    for(int i = 0; i<dg.getMaterialPoints().size(); i++){
		    	try {
		    		(dgn).add((MaterialPoint)(dg.getMaterialPoint(i)).clone());
		    	}
		    	catch (CloneNotSupportedException e) {
		    		e.printStackTrace();
		    	}
		    }
		    this.degenerations.add(dgn);
		}
	}
	
	@Override
	public void addDegenerations(List<Degeneration> dgs){
		this.degenerations.addAll(dgs);
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.model.xfemModel.element.XFEMElement#getMyArea()
	 */
	@Override
	public abstract double getMyArea(); 
	
	/**
	 * Gets the number of faces of this Element.
	 * @return Returns the number of faces of this Element.
	 */
	@Override
	public abstract int getNbFaces();
	
	/**
	 * Gets the number of nodes pertaining at each face of this Element.
	 * @return Returns the number of nodes pertaining at each face of this Element.
	 */
	@Override
	public abstract int getNbNodesFace();
	
	/**
	 * Gets the Incidence List (Nodes List) of this Element setted in a counter-clock-wise order.
	 * @return Returns the incidence List of this Element setted in a counter-clock-wise order.
	 */
	@Override
	public abstract ArrayList<ElementNode> getCCWIncidence();
	
	/**
	 * Gets the Incidence Array (Nodes Array)of this Element that hold the label of each node
	 * getted in a counter-clock-wise order.
	 * @return Returns the Incidence Array of this Element that hold the label of each node
	 * getted in a counter-clock-wise order.
	 */
	@Override
	public abstract String[] getCCWIncidenceString();
	
	/**
	 * Gets the Incidence Array (Nodes Array)of this Element that hold the label of each node
	 * getted in a counter-clock-wise order.
	 * @return Returns the Incidence Array of this Element that hold the label of each node
	 * getted in a counter-clock-wise order.
	 */
	public abstract String[] getIncidenceString();
	
	/**
	 * Sets the Incidence List (Nodes List) of this Element in a 
	 * counter-clock-wise order.
	 */
	@Override
	public abstract void setCCWIncidence();
	
	@Override
	public IVector extrapolatesToNodes(ArrayList<INaturalCoords> natCoords, ArrayList<Double> value) {
		TriangularLagrangeanExtrapolation2D extra = new TriangularLagrangeanExtrapolation2D(natCoords,value);
		IMatrix nodeNatCoords = this.Shape.getNaturalNodalCoords();
		IVector values = new IVector(nodeNatCoords.getNumCol());
		for (int i = 0; i < nodeNatCoords.getNumCol(); i++) {
		    IPoint3d p = new IPoint3d(nodeNatCoords.getElement(0,i),nodeNatCoords.getElement(1,i));
		    values.setElement(i,extra.extrapolateTo(p));
		}
		return values;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.model.xfemModel.xfemElement.XFEMElement#setEnrichmentForMyNodes(br.ufmg.dees.insane.model.xfemModel.enrichmentItem.EnrichmentItem)
	 */
	@Override
	public void setEnrichmentForMyNodes(EnrichmentItem enrItem, XFemModel model) {
		// TODO Auto-generated method stub
		if(model.getCrackPropagation() instanceof CohesiveCrackPropagation){
			if(enrItem instanceof CrackInterior){
				ListIterator<CrackTip> tips = ((CrackInterior)enrItem).getMyTips().listIterator();
				while(tips.hasNext()){
					CrackTip tip = tips.next();
					if(!tip.isStillInTipElement() && (tip.isOnElementEdge() || tip.isOnNode())){
						// Enriches all non-conflicting nodes that belongs to this XFEMElement
						ListIterator<ElementNode> nodes = this.getIncidence().listIterator();
						List<XFEMElementNode> tipEdgeNodes = this.getTipEdgeIncidence(tip);
						while(nodes.hasNext()){
							XFEMElementNode node = (XFEMElementNode) nodes.next();
							if(!tipEdgeNodes.contains(node))
								node.isEnrichedWith(enrItem, model);
						}
					}	
				}
			}
		}
/////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
//		if(model.getCrackPropagation() instanceof CohesiveCrackPropagation){
//			List<CrackTip> interactedTips = new ArrayList<CrackTip>();
//			List<XFEMElementNode> tipEdgeNodes = new ArrayList<XFEMElementNode>();
//			ListIterator enrItems = model.getEnrichmentItemList().listIterator();
//			while(enrItems.hasNext()){
//				EnrichmentItem enrichItem = (EnrichmentItem) enrItems.next();
//				if(enrichItem instanceof CrackTip){
//					CrackTip cTip = (CrackTip)enrichItem;
//					IPoint3d tipPoint = new IPoint3d(cTip.getTip().getCoordinates(0),cTip.getTip().getCoordinates(1));
//					if(this.isOnEdge(tipPoint)){
//						interactedTips.add(cTip);
//						tipEdgeNodes.addAll(this.getTipEdgeIncidence(cTip));
//					}	
//				}
//			}
//			ListIterator interTips = interactedTips.listIterator();
//			while(interTips.hasNext()){
//				CrackTip crTip = (CrackTip) interTips.next();
//				ListIterator nodes = this.getIncidence().listIterator();
//				while(nodes.hasNext()){
//					XFEMElementNode node = (XFEMElementNode) nodes.next();
//					if(!tipEdgeNodes.contains(node))
//						node.isEnrichedWith(crTip.getMyCrackInterior(),model);
//				}
//			}
//		}
///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
	}
	
	@Override
	public abstract List<Segment> getSegmentedEdgesCorners();

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.model.xfemModel.xfemElement.XFEMElement#partitionMySelf()
	 */
	@SuppressWarnings("unchecked")
	@Override
	public List<List<IPoint3d>> partitionMySelfInLocalCoords() {
		// TODO Auto-generated method stub		
		// Nodal incidence labels
		String[] nodIncid = this.getCCWIncidenceString();
		// Nodal local coordinates
		double[][] nodCoords = new double[this.getNbNodes()][3];
		IMatrix natNodCoords = this.getShape().getNaturalNodalCoords();
		for(int i=0; i<this.getNbNodes(); i++)
			for(int j=0; j<2; j++)
				nodCoords[i][j] = natNodCoords.getElement(j,i);
		for(int i=0; i<this.getNbNodes(); i++)
			nodCoords[i][2] = 0.0;
		// Faces incidence labels
		String[][] facIncid = this.getFacesIncidenceArray();
		// Number of nodes of this element
		int nNodes = this.getNbNodes();
		// Number of faces of this element
		int nFaces = this.getNbFaces();
		// Number of nodes by face
		int nNodesFace = this.getNbNodesFace();
		// Crack point and cracked surface normal vector 
		double[] point = new double[3];
		double[] normal = new double[3];
		ListIterator enrichItems = this.getEnrichmentItemList().listIterator();
		while(enrichItems.hasNext()){
			EnrichmentItem enrItem = (EnrichmentItem) enrichItems.next();
			if(enrItem instanceof CrackInterior){
				int lastIndex = ((PiecewiseLinear)((CrackInterior)enrItem).getMyGeometry()).getVertexList().size() - 1;
				Vertex oldTip = ((PiecewiseLinear)((CrackInterior)enrItem).getMyGeometry()).getVertexList().get(lastIndex-1);
				Vertex currentTip = ((PiecewiseLinear)((CrackInterior)enrItem).getMyGeometry()).getVertexList().get(lastIndex);
				IPoint3d cartPoint = new IPoint3d(oldTip.getCoordinates(0),oldTip.getCoordinates(1));
				IPoint3d natPoint = this.cartesianCoordsToNaturalCoords(cartPoint);
				point[0] = natPoint.getX();
				point[1] = natPoint.getY();
				point[2] = natPoint.getZ();
				double x = currentTip.getCoordinates(0) - oldTip.getCoordinates(0);
				double y = currentTip.getCoordinates(1) - oldTip.getCoordinates(1);
				double norm = Math.sqrt(Math.pow(x, 2.0) + Math.pow(y, 2.0));
				IPoint3d cartNormal = new IPoint3d(y/norm,-x/norm);
				IPoint3d natNormal = this.cartesianCoordsToNaturalCoords(cartNormal);
				normal[0] = natNormal.getX();
				normal[1] = natNormal.getY();
				normal[2] = natNormal.getZ();
			}
		}
		// Partitioning of this element in sub-triangles
		Partitioning2D part = new Partitioning2D(nodIncid,nodCoords,facIncid,nNodes,nFaces,nNodesFace,point,normal);
		
		List<List<IPoint3d>> fResult = new ArrayList<List<IPoint3d>>();
		
		// Sets subtriangles coordinates located above the crack
		ListIterator subTrianglesAbove = part.getSubElementsCoordsAboveCrack().listIterator();
		while(subTrianglesAbove.hasNext()){
			List<IPoint3d> pResultAbove = new ArrayList<IPoint3d>();
			List<double[]> subTriangleAbove = (List<double[]>) subTrianglesAbove.next();
			ListIterator subTriCoordsAbove = subTriangleAbove.listIterator();
			while(subTriCoordsAbove.hasNext()){
				double[] nodalcoordsAbove = (double[]) subTriCoordsAbove.next();
				IPoint3d ndCoordAbove = new IPoint3d(nodalcoordsAbove[0],nodalcoordsAbove[1],nodalcoordsAbove[2]);
				pResultAbove.add(ndCoordAbove);
			}
			fResult.add(pResultAbove);
		}
		
		// Sets subtriangles coordinates located below the crack
		ListIterator subTrianglesBelow = part.getSubElementsCoordsBelowCrack().listIterator();
		while(subTrianglesBelow.hasNext()){
			List<IPoint3d> pResultBelow = new ArrayList<IPoint3d>();
			List<double[]> subTriangleBelow = (List<double[]>) subTrianglesBelow.next();
			ListIterator subTriCoordsBelow = subTriangleBelow.listIterator();
			while(subTriCoordsBelow.hasNext()){
				double[] nodalcoordsBelow = (double[]) subTriCoordsBelow.next();
				IPoint3d ndCoordBelow = new IPoint3d(nodalcoordsBelow[0],nodalcoordsBelow[1],nodalcoordsBelow[2]);
				pResultBelow.add(ndCoordBelow);
			}
			fResult.add(pResultBelow);
		}
		return fResult;
	}
	
	/**
	 * Transforms the coordinates of a provided cartesian point
	 * to natural coordinates. This method is valid only for cartesian 
	 * points that belong to triangular elements.
	 * @param cartesianPoint The provided point in cartesian coordinates.
	 * @return The local coordinates for provided point that belongs to 
	 * a triangular element.
	 */
	@Override
	public IPoint3d cartesianCoordsToNaturalCoords(IPoint3d cartesianPoint){
		double area = this.getMyArea();
		XFEMElementNode node1 = this.getMyCorners().get(0);
		XFEMElementNode node2 = this.getMyCorners().get(1);
		XFEMElementNode node3 = this.getMyCorners().get(2);
		double x1 = node1.getX();
		double x2 = node2.getX();
		double x3 = node3.getX();
		double y1 = node1.getY();
		double y2 = node2.getY();
		double y3 = node3.getY();
		double a11 = x2*y3 - x3*y2;
		double a12 = -(y3 - y2);
		double a13 = x3 - x2;
		double a21 = x3*y1 - x1*y3;
		double a22 = -(y1 - y3);
		double a23 = x1 - x3;
		double a31 = x1*y2 - x2*y1;
		double a32 = -(y2 - y1);
		double a33 = x2 - x1;
		IMatrix a = new IMatrix(3,3);
		a.setElement(0, 0, a11);
		a.setElement(0, 1, a12);
		a.setElement(0, 2, a13);
		a.setElement(1, 0, a21);
		a.setElement(1, 1, a22);
		a.setElement(1, 2, a23);
		a.setElement(2, 0, a31);
		a.setElement(2, 1, a32);
		a.setElement(2, 2, a33);
		IMatrix b = new IMatrix(3,1);
		b.setElement(0, 0, 1.0);
		b.setElement(1, 0, cartesianPoint.getX());
		b.setElement(2, 0, cartesianPoint.getY());
		a.mul(b);
		a.scale(1/(2*area));
		double qsi1 = a.getElement(0, 0);
		double qsi2 = a.getElement(1, 0);
		double qsi3 = a.getElement(2, 0);
		return new IPoint3d(qsi1,qsi2,qsi3);
	}
	
	
	
	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.model.xfemModel.xfemElement.XFEMElement#naturalCoordsToCartesianCoords(br.ufmg.dees.insane.util.IPoint3d)
	 */
	@Override
	public IPoint3d naturalCoordsToCartesianCoords(IPoint3d naturalPoint) {
		// TODO Auto-generated method stub
		double qsi1 = naturalPoint.getX();
		double qsi2 = naturalPoint.getY();
		double qsi3 = 1.0 - qsi1 - qsi2;
		
		XFEMElementNode node1 = this.getMyCorners().get(0);
		XFEMElementNode node2 = this.getMyCorners().get(1);
		XFEMElementNode node3 = this.getMyCorners().get(2);
		double x1 = node1.getX();
		double x2 = node2.getX();
		double x3 = node3.getX();
		double y1 = node1.getY();
		double y2 = node2.getY();
		double y3 = node3.getY();
		
		double x = qsi1*x1 + qsi2*x2 + qsi3*x3;
		double y = qsi1*y1 + qsi2*y2 + qsi3*y3;
		double z = 0.0;
		return new IPoint3d(x,y,z);
	}

	/**
	 * Gets the corner nodes of this element
	 * @return A list of corner nodes of this element.
	 */
	public abstract List<XFEMElementNode> getMyCorners();

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.model.xfemModel.xfemElement.XFEMElement#partitionMySelfInGlobalCoords()
	 */
	@SuppressWarnings("unchecked")
	@Override
	public List<List<IPoint3d>> partitionMySelfInGlobalCoords() {
		// TODO Auto-generated method stub
		// Nodal incidence labels
		String[] nodIncid = this.getIncidenceString();
		// Nodal local coordinates
		double[][] nodCoords = new double[this.getNbNodes()][3];
		ListIterator nodes = this.getIncidence().listIterator();
		int i = 0;
		while(nodes.hasNext()){
			XFEMElementNode node = (XFEMElementNode) nodes.next();
			nodCoords[i][0] = node.getX();
			nodCoords[i][1] = node.getY();
			nodCoords[i][2] = node.getZ();
			i++;
		}
		// Faces incidence labels
		String[][] facIncid = this.getFacesIncidenceArray();
		// Number of nodes of this element
		int nNodes = this.getNbNodes();
		// Number of faces of this element
		int nFaces = this.getNbFaces();
		// Number of nodes by face
		int nNodesFace = this.getNbNodesFace();
		// Crack point and cracked surface normal vector 
		double[] point = new double[3];
		double[] normal = new double[3];
		ListIterator enrichItems = this.getEnrichmentItemList().listIterator();
		while(enrichItems.hasNext()){
			EnrichmentItem enrItem = (EnrichmentItem) enrichItems.next();
			if(enrItem instanceof CrackTip){
				IPoint3d oldTip = ((CrackTip)enrItem).getTipSegment().getFirstPoint();
				IPoint3d currentTip = ((CrackTip)enrItem).getTipSegment().getSecondPoint();
				point[0] = oldTip.getX();
				point[1] = oldTip.getY();
				point[2] = oldTip.getZ();
				double x = currentTip.getX() - oldTip.getX();
				double y = currentTip.getY() - oldTip.getY();
				double norm = Math.sqrt(Math.pow(x, 2.0) + Math.pow(y, 2.0));
				IPoint3d cartNormal = new IPoint3d(y/norm,-x/norm);
				normal[0] = cartNormal.getX();
				normal[1] = cartNormal.getY();
				normal[2] = cartNormal.getZ();
			}
		}
		// Partitioning of this element in sub-triangles
		Partitioning2D part = new Partitioning2D(nodIncid,nodCoords,facIncid,nNodes,nFaces,nNodesFace,point,normal);
		
		List<List<IPoint3d>> fResult = new ArrayList<List<IPoint3d>>();
		
		// Sets subtriangles coordinates located above the crack
		ListIterator subTrianglesAbove = part.getSubElementsCoordsAboveCrack().listIterator();
		while(subTrianglesAbove.hasNext()){
			List<IPoint3d> pResultAbove = new ArrayList<IPoint3d>();
			List<double[]> subTriangleAbove = (List<double[]>) subTrianglesAbove.next();
			ListIterator subTriCoordsAbove = subTriangleAbove.listIterator();
			while(subTriCoordsAbove.hasNext()){
				double[] nodalcoordsAbove = (double[]) subTriCoordsAbove.next();
				IPoint3d ndCoordAbove = new IPoint3d(nodalcoordsAbove[0],nodalcoordsAbove[1],nodalcoordsAbove[2]);
				pResultAbove.add(ndCoordAbove);
			}
			fResult.add(pResultAbove);
		}
		
		// Sets subtriangles coordinates located below the crack
		ListIterator subTrianglesBelow = part.getSubElementsCoordsBelowCrack().listIterator();
		while(subTrianglesBelow.hasNext()){
			List<IPoint3d> pResultBelow = new ArrayList<IPoint3d>();
			List<double[]> subTriangleBelow = (List<double[]>) subTrianglesBelow.next();
			ListIterator subTriCoordsBelow = subTriangleBelow.listIterator();
			while(subTriCoordsBelow.hasNext()){
				double[] nodalcoordsBelow = (double[]) subTriCoordsBelow.next();
				IPoint3d ndCoordBelow = new IPoint3d(nodalcoordsBelow[0],nodalcoordsBelow[1],nodalcoordsBelow[2]);
				pResultBelow.add(ndCoordBelow);
			}
			fResult.add(pResultBelow);
		}
		return fResult;
	}
	
	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.model.femModel.element.Element#getDegenerations()
	 */
//	@Override
//	public ArrayList<Degeneration> getDegenerations() {
//		// TODO Auto-generated method stub
//		
//		// If this XFEMElement isn't enriched, returns standard degenerations
//		if(this.isUpdated == false)
//			return super.getDegenerations();
//		
//		// If this XFEMElement is enriched, computes new integration points and new degenerations
//		// using new Integration Rule with class SplitGaussLegendreQuadrature
//		else{
//			Degeneration oldDg = super.getDegenerations().get(0);
//			int i = 0;
//			if(oldDg instanceof CrossSection)
//				i = 1;
//			else if(oldDg instanceof PrescribedDegeneration)
//				i = 2;
//			else if(oldDg instanceof Thickness)
//				i = 3;
//			
//			this.degenerations.clear();
//			
//			IntegrationRule integrationRule = new SplitGaussLegendreQuadrature();
//			integrationRule.setUpIntegrationPoints(this, this.getIntegrationOrder().getXiIntegOrder());
//			List<IPoint3d> integrationPointsList = integrationRule.getIntegrationPointsList();
//			List<Double> weightList = integrationRule.getWeightList();
//			ListIterator integrationPoints = integrationPointsList.listIterator();
//			ListIterator weights = weightList.listIterator();
//			int k = 1;
//			while(integrationPoints.hasNext()){
//				Degeneration newDg = null;
//				switch(i){
//				case 1: newDg = new CrossSection();
//				case 2: newDg = new PrescribedDegeneration();
//				case 3: newDg = new Thickness();
//				}
//				IPoint3d ip = (IPoint3d) integrationPoints.next();
//				double w = (Double) weights.next();
//				Representation representation = new Representation();
//				INaturalCoords nc = new INaturalCoords();
//				nc.setCsi1(ip.getX());
//				nc.setCsi2(ip.getY());
//				representation.setNaturalcoords(nc);
//				representation.setWeight(w);
//				representation.setAnalysisModel(this.getAnalysisModel());
//				representation.setCm(this.getConstitutiveModel());
//				newDg.setRepresentation(representation);
//				newDg.setLabel("IP-"+k);
//				this.degenerations.add(newDg);
//				k++;
//			}
//			
//			return this.degenerations;
//		}	
//	}

}
