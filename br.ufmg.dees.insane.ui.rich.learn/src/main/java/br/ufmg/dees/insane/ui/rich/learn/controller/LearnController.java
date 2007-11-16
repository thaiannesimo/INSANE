/*
 * > /*
 >  * INSANE - Interactive Structural Analysis Environment
 >  *
 >  * Copyright (C) 2003-2004
 >  * Universidade Federal de Minas Gerais
 >  * Escola de Engenharia
 >  * Departamento de Engenharia de Estruturas
 >  *
 >  * Author's email :     insane@dees.ufmg.br
 >  * Author's Website :   http://www.dees.ufmg.br/insane
 >  *
 >  * This program is free software; you can redistribute it and/or
 >  * modify it under the terms of the GNU General Public License
 >  * as published by the Free Software Foundation; either version 2
 >  * of the License, or any later version.
 >  *
 >  * This program is distributed in the hope that it will be useful,
 >  * but WITHOUT ANY WARRANTY; without even the implied warranty of
 >  * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 >  * GNU General Public License for more details.
 >  *
 >  * You should have received a copy of the GNU General Public License
 >  * along with this program; if not, write to the Free Software
 >  * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-
 > 1307, USA.
 *
 */
package br.ufmg.dees.insane.ui.rich.learn.controller;

import java.awt.Point;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.commons.controller.Controller;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.geo.computationalGeometry.ComputationalGeometry;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.util.IPoint3d;

/**
 * The learn processor controller for this application.
 * @author Fernandez, Luiz Henrique & Pitangueira, Roque
 * @since july 2007
 */
public class LearnController extends Controller{

	private Assembler assembler;
	private ArrayList<Vertex> points = new ArrayList<Vertex>();
	private HashMap<Element, ArrayList<Object>> elementsData = new HashMap<Element, ArrayList<Object>>();

	public LearnController(){
	}

	public LearnController(IView view,Assembler assembler) {
		this.view = view;
		this.assembler = assembler;
		computeBarycenter();
		init();
		initData();
	}

	public LearnController(IView view) {
		this.view = view;
	}

	public Assembler getAssembler() {
		return assembler;
	}

	public void setAssembler(Assembler assembler) {
		this.assembler = assembler;
		computeBarycenter();
		init();
		initData();
	}

	public void init(){
		this.clearComposers();

		RestraintsComposer restraintsComposer = new RestraintsComposer(this.view,this.assembler);
		restraintsComposer.setIsOn(true);
		this.addComposer(restraintsComposer);

		ElementsComposer elementsComposer = new ElementsComposer(this.view,this.assembler);
		elementsComposer.setIsOn(true);
		this.addComposer(elementsComposer);

		NodesComposer nodesComposer = new NodesComposer(this.view,this.assembler);
		nodesComposer.setIsOn(true);
		this.addComposer(nodesComposer);

		GaussComposer gaussComposer = new GaussComposer(this.view,this.assembler);
		gaussComposer.setIsOn(true);
		this.addComposer(gaussComposer);

		ElementLoadsComposer elementLoadComposer = new ElementLoadsComposer(this.view,this.assembler);
		elementLoadComposer.setIsOn(true);
		this.addComposer(elementLoadComposer);

		NodalLoadsComposer nodalLoadsComposer = new NodalLoadsComposer(this.view, this.assembler);
		nodalLoadsComposer.setIsOn(true);
		this.addComposer(nodalLoadsComposer);

		AxisComposer axisComposer = new AxisComposer(this.view);
		axisComposer.setIsOn(true);
		this.addComposer(axisComposer);

		EquationsComposer equationsComposer = new EquationsComposer(this.view,this.assembler);
		equationsComposer.setIsOn(false);
		this.addComposer(equationsComposer);

		PointsComposer pointsComposer = new PointsComposer(this.view,this.assembler);
		pointsComposer.setIsOn(true);
		this.addComposer(pointsComposer);
	}

	public void initData(){
		ListIterator<Element> elmIt = assembler.getModel().getElementsList().listIterator();
		while (elmIt.hasNext()) {
			Element element = elmIt.next();
			ArrayList<Object> data = new ArrayList<Object>();
			for (int i = 0; i < element.getIncidence().size(); i++) {
				data.add(element.getIncidence().get(i).getNode());
			}
			for (int j = 0; j < element.getDegenerations().size(); j++) {
				data.add(element.getDegenerations().get(j));
			}
			elementsData.put(element, data);
		}
	}

	public Vertex computeBarycenter(){
		ArrayList<Node> nodes = this.getAssembler().getModel().getNodesList();
		ArrayList<Vertex> vertices = new ArrayList<Vertex>();
		Iterator<Node> it = nodes.iterator();
		int cont = 0;
		while(it.hasNext()){
			Node node = it.next();
			Vertex v = new Vertex(""+cont++,node.getPoint());
			vertices.add(v);
		}
		this.barycenter = ComputationalGeometry.barycentre(vertices);

		return this.barycenter;
	}

	protected Rectangle2D.Double findMinMax(){
		ArrayList<Node> nodesList = this.assembler.getModel().getNodesList();
		IPoint3d pI = nodesList.get(0).getPoint();

		double xMin = pI.x;
		double yMin = pI.y;
		double xMax = pI.x;
		double yMax = pI.y;

		Iterator<Node> it = nodesList.iterator();
		while(it.hasNext()){

			Node temp = it.next();

			if(temp.getPoint().x>xMax){
				xMax = temp.getPoint().x;
			}
			if(temp.getPoint().y>yMax){
				yMax = temp.getPoint().y;
			}

			if(temp.getPoint().x<xMin){
				xMin = temp.getPoint().x;
			}
			if(temp.getPoint().y<yMin){
				yMin = temp.getPoint().y;
			}
		}

		Rectangle2D.Double r = new Rectangle2D.Double(xMin, yMin, Math.abs(xMax-xMin), Math.abs(yMax-yMin));

		return r;
	}

	public ArrayList<Element> containsElements(IPoint3d p3d) {
		return ((ElementsComposer) this.getComposer(ElementsComposer.ELEMENTS_COMPOSER)).containsElements(p3d);
	}

	public ArrayList<Vertex> getVertexSelection(Element element){
		ArrayList<Vertex> vertexSelection = new ArrayList<Vertex>();

		ArrayList<Object> data = elementsData.get(element);
		for(int j = 0; j < selections.size(); j++) {
			if (data.contains(selections.get(j))){
				Vertex vertex = new Vertex();
				if (selections.get(j) instanceof Node){
					vertex.setCoords(element.getNaturalCoords(((Node)selections.get(j)).getPoint()));
					vertex.setId("Node "+((Node)selections.get(j)).getLabel());
				} else if (selections.get(j) instanceof Degeneration) {
					vertex.setCoords(((Degeneration)selections.get(j)).getRepresentation().getNaturalcoords().toDouble());
					vertex.setId("Gauss "+((Degeneration)selections.get(j)).getLabel());
				} else if (selections.get(j) instanceof Vertex){
					vertex.setCoords(element.getNaturalCoords(((Vertex)selections.get(j)).getCoords()));
					vertex.setId(((Vertex)selections.get(j)).getId());
				}
				vertexSelection.add(vertex);
			}
		}
		return vertexSelection;
	}

	public ArrayList<Element> getElementsSelection() {
		ArrayList<Element> elementsSelection = new ArrayList<Element>();
		for(int count = 0; count < selections.size(); count++) {
			if (selections.get(count) instanceof Element){
				elementsSelection.add((Element)selections.get(count));
			}
		}

		if (elementsSelection.size() < 1){
			elementsSelection = assembler.getModel().getElementsList();
		}

		return elementsSelection;
	}

	public ArrayList<Node> getNodesSelection() {
		ArrayList<Node> nodesSelection = new ArrayList<Node>();
		for(int count = 0; count < selections.size(); count++) {
			if (selections.get(count) instanceof Node){
				nodesSelection.add((Node)selections.get(count));
			}
		}
		return nodesSelection;
	}

	public ArrayList<Vertex> getPointsSelection() {
		ArrayList<Vertex> pointsSelection = new ArrayList<Vertex>();
		for(int count = 0; count < selections.size(); count++) {
			if (selections.get(count) instanceof Vertex){
				pointsSelection.add((Vertex)selections.get(count));
			}
		}
		return pointsSelection;
	}

	public void setPoints(ArrayList<Vertex> points){
		this.points = points;
	}

	public ArrayList<Vertex> getPoints(){
		return points;
	}

	public void addPoint(Vertex point) {
		ArrayList<Element> elements = containsElements(point.getCoords());
		for (int i = 0; i < elements.size(); i++) {
			points.add(point);
			elementsData.get(elements.get(i)).add(point);
		}
	}

	public void removePoint(Vertex point) {
		ArrayList<Element> elements = containsElements(point.getCoords());
		for (int i = 0; i < elements.size(); i++) {
			points.remove(point);
			elementsData.get(elements.get(i)).remove(point);
		}
	}

	public void unSelectAllElements(){
		this.getComposer(ElementsComposer.ELEMENTS_COMPOSER).unSelectAll();
	}

	public void unSelectAllPoints(){
		this.getComposer(PointsComposer.POINTS_COMPOSER).unSelectAll();
		this.getComposer(GaussComposer.GAUSS_COMPOSER).unSelectAll();
		this.getComposer(NodesComposer.NODES_COMPOSER).unSelectAll();
	}

	public void unSelecAll(){
	}

	public void add(Object arg0) {
	}

	public Object get(Point2D arg0) {
		return null;
	}

	public boolean isSelected() {
		return false;
	}

	public Point pick(Point arg0) {
		return null;
	}

	public void remove(Object arg0) {
	}

	public void removeAll() {
	}

	public List<ArrayList<Object>> removeSelection() {
		return null;
	}
}//End of this class
