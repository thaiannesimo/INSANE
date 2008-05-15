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

package br.ufmg.dees.insane.ui.rich.learn.controller;

import java.awt.Point;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import br.ufmg.dees.insane.commons.controller.Controller;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.geometry.computationalGeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.learn.LearnModel;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * The learn processor controller for this application.
 * @author Fernandez, Luiz Henrique & Pitangueira, Roque
 * @since January 2007
 */
public class LearnController extends Controller {

	private LearnModel learnModel;
	private ArrayList<Node> nodeList = new ArrayList<Node>();

	/**
	 * The Constructor method for this class.
	 */
	public LearnController() {
	}

	/**
	 * The Constructor method for this class.
	 * @param view The view
	 * @param learnModel The learnModel
	 */
	public LearnController(IView view, LearnModel learnModel) {
		this.setView(view);
		this.learnModel = learnModel;
		computeBarycenter();
	}

	/**
	 * The Constructor method for this class.
	 * @param view The view
	 */
	public LearnController(IView view) {
		this.setView(view);
	}

	/**
	 * Return the model.
	 * @return learnModel The learnModel
	 */
	public LearnModel getLearnModel() {
		return learnModel;
	}

	/**
	 * Set the model.
	 * @param learnModel The learnModel
	 */
	public void setLearnModel(LearnModel learnModel) {
		this.learnModel = learnModel;
		computeBarycenter();
	}

	/** {@inheritDoc} */
	public void init() {
		this.clearComposers();

		RestraintsComposer restraintsComposer = new RestraintsComposer(this.getView(), this.learnModel);
		this.addComposer(restraintsComposer);

		ElementsComposer elementsComposer = new ElementsComposer(this.getView(), this.learnModel);
		this.addComposer(elementsComposer);

		NodesComposer nodesComposer = new NodesComposer(this.getView(), this.learnModel);
		this.addComposer(nodesComposer);

		GaussComposer gaussComposer = new GaussComposer(this.getView(), this.learnModel);
		this.addComposer(gaussComposer);

		ElementLoadsComposer elementLoadComposer = new ElementLoadsComposer(this.getView(), this.learnModel);
		this.addComposer(elementLoadComposer);

		NodalLoadsComposer nodalLoadsComposer = new NodalLoadsComposer(this.getView(), this.learnModel);
		this.addComposer(nodalLoadsComposer);

		AxisComposer axisComposer = new AxisComposer(this.getView());
		this.addComposer(axisComposer);

		EquationsComposer equationsComposer = new EquationsComposer(this.getView(), this.learnModel);
		this.addComposer(equationsComposer);

		PointsComposer pointsComposer = new PointsComposer(this.getView(), this.learnModel);
		this.addComposer(pointsComposer);
	}

	/** {@inheritDoc} */
	public Vertex computeBarycenter() {
		ArrayList<Node> nodes = learnModel.getFemModel().getNodesList();
		ArrayList<Vertex> vertices = new ArrayList<Vertex>();
		Iterator<Node> it = nodes.iterator();
		int cont = 0;
		while (it.hasNext()) {
			Node node = it.next();
			Vertex v = new Vertex("" + cont++, node.getPoint());
			vertices.add(v);
		}
		this.setBarycenter(ComputationalGeometry.barycentre(vertices));

		return this.getBarycenter();
	}
	
	/** {@inheritDoc} */
	protected Rectangle2D.Double findMinMax() {
		ArrayList<Node> nodesList = learnModel.getFemModel().getNodesList();
		IPoint3d pI = nodesList.get(0).getPoint();

		double xMin = pI.getX();
		double yMin = pI.getY();
		double xMax = pI.getX();
		double yMax = pI.getY();

		Iterator<Node> it = nodesList.iterator();
		while (it.hasNext()) {

			Node temp = it.next();

			if (temp.getPoint().getX() > xMax) {
				xMax = temp.getPoint().getX();
			}
			if (temp.getPoint().getY() > yMax) {
				yMax = temp.getPoint().getY();
			}
			if (temp.getPoint().getX() < xMin) {
				xMin = temp.getPoint().getX();
			}
			if (temp.getPoint().getY() < yMin) {
				yMin = temp.getPoint().getY();
			}
		}

		Rectangle2D.Double r = new Rectangle2D.Double(xMin, yMin, Math.abs(xMax - xMin), Math.abs(yMax - yMin));
		r.width = r.x + r.width;
		r.height = r.y + r.height;
		return r;
	}

	/**
	 * Verifies if any draw contains a given point.
	 * @param p3d The given point
	 * @return ((ElementsComposer) this.getComposer(ElementsComposer.ELEMENTS_COMPOSER)).containsElements(p3d) The array with elements that contains the given point
	 */
	public ArrayList<Element> containsElements(IPoint3d p3d) {
		return ((ElementsComposer) this.getComposer(ElementsComposer.ELEMENTS_COMPOSER)).containsElements(p3d);
	}
	
	/**
	 * Return all the vertex selected in a element.
	 * @param element The element which contains the vertex
	 * @return vertexSelection The vertex selection
	 */
	public ArrayList<Vertex> getVertexSelection(Element element) {
		ArrayList<Vertex> vertexSelection = new ArrayList<Vertex>();

		for (int j = 0; j < this.getSelections().size(); j++) {
			Vertex vertex = new Vertex();
			if (this.getSelections().get(j) instanceof Node) {
				for (int i = 0; i < element.getIncidence().size(); i++) {
					if (element.getIncidence().get(i).getNode().equals(this.getSelections().get(j))) {
						vertex.setCoords(element.getNaturalCoords(((Node) this.getSelections().get(j)).getPoint()));
						vertex.setId("Node " + ((Node) this.getSelections().get(j)).getLabel());
						vertexSelection.add(vertex);
						break;
					}
				}
			} else if (element.getDegenerations().contains(this.getSelection().get(j))) {
				vertex.setCoords(((Degeneration) this.getSelections().get(j)).getRepresentation().getNaturalcoords().toDouble());
				vertex.setId("Gauss " + ((Degeneration) this.getSelections().get(j)).getLabel());
				vertexSelection.add(vertex);
			} else if (learnModel.getInteractiveData().getElementValues(element).getPoints().contains(this.getSelection().get(j))) {
				vertex.setCoords(element.getNaturalCoords(((Vertex) this.getSelections().get(j)).getCoords()));
				vertex.setId(((Vertex) this.getSelections().get(j)).getId());
				vertexSelection.add(vertex);
			}
		}
		return vertexSelection;
	}

	/**
	 * Return all elements selected.
	 * @return elementsSelection The elements selection
	 */
	public ArrayList<Element> getElementsSelection() {
		ArrayList<Element> elementsSelection = new ArrayList<Element>();
		for (int count = 0; count < this.getSelections().size(); count++) {
			if (this.getSelections().get(count) instanceof Element) {
				elementsSelection.add((Element) this.getSelections().get(count));
			}
		}

		if (elementsSelection.size() < 1) {
			elementsSelection = learnModel.getFemModel().getElementsList();
		}

		return elementsSelection;
	}
	
	/**
	 * Return all nodes selected.
	 * @return nodesSelection The nodes selection
	 */
	public ArrayList<Node> getNodesSelection() {
		ArrayList<Node> nodesSelection = new ArrayList<Node>();
		for (int count = 0; count < this.getSelections().size(); count++) {
			if (this.getSelections().get(count) instanceof Node) {
				nodesSelection.add((Node) this.getSelections().get(count));
			}
		}
		return nodesSelection;
	}
	
	/**
	 * Return all points selected.
	 * @return pointsSelection The points selection
	 */
	public ArrayList<Vertex> getPointsSelection() {
		ArrayList<Vertex> pointsSelection = new ArrayList<Vertex>();
		for (int count = 0; count < this.getSelections().size(); count++) {
			if (this.getSelections().get(count) instanceof Vertex) {
				pointsSelection.add((Vertex) this.getSelections().get(count));
			}
		}
		return pointsSelection;
	}
	
	/**
	 * Return all points selected.
	 * @return pointsSelection The points selection
	 */
	public int getNumberVertexSelection() {
		int numberVertexSelection = 0;
		for (int count = 0; count < this.getSelections().size(); count++) {
			if (this.getSelections().get(count) instanceof Vertex) {
				numberVertexSelection++;
			} else if (this.getSelections().get(count) instanceof Node) {
				numberVertexSelection++;
			} else if (this.getSelections().get(count) instanceof Degeneration) {
				numberVertexSelection++;
			}
		}
		return numberVertexSelection;
	}

	/**
	 * Adds a point in the list.
	 * @param point The point to be added
	 */
	public void addPoint(Vertex point) {
		ArrayList<Element> elements = containsElements(point.getCoords());
		for (int i = 0; i < elements.size(); i++) {
			learnModel.getInteractiveData().getElementValues(elements.get(i)).addPoint(point);
		}
	}

	/**
	 * Remove a point from the list.
	 * @param point The point to be removed.
	 */
	public void removePoint(Vertex point) {
		ArrayList<Element> elements = containsElements(point.getCoords());
		for (int i = 0; i < elements.size(); i++) {
			learnModel.getInteractiveData().getElementValues(elements.get(i)).removePoint(point);
		}
	}
	
	/**
	 * Selects a node.
	 * @param point The given point.
	 */
	public void getNode(Point point) {
		((NodesComposer) this.getComposer(NodesComposer.NODES_COMPOSER)).getNode(point);
	}
	
	/**
	 * Selects a rectangle that contains the draw.
	 * @param rect The given rectangle
	 */
	public void select(Rectangle2D rect) {
		((ElementsComposer) this.getComposer(ElementsComposer.ELEMENTS_COMPOSER)).select(rect);
		((PointsComposer) this.getComposer(PointsComposer.POINTS_COMPOSER)).select(rect);
		((NodesComposer) this.getComposer(NodesComposer.NODES_COMPOSER)).select(rect);
		((GaussComposer) this.getComposer(GaussComposer.GAUSS_COMPOSER)).select(rect);
	}
	
	/**
	 * Returns the nodeList.
	 * @return nodeList
	 */
	public ArrayList<Node> getNodeList() {
		return nodeList;
	}
	
	/**
	 * Clear the nodeList.
	 */
	public void clearNodeList() {
		nodeList.clear();
	}
	
	/**
	 * The method deselect all elements that are selected.
	 */
	public void deSelectAllElements() {
		this.getComposer(ElementsComposer.ELEMENTS_COMPOSER).deSelectAll();
	}

	/**
	 * The method deselect all points that are selected. 
	 */
	public void deSelectAllPoints() {
		this.getComposer(PointsComposer.POINTS_COMPOSER).deSelectAll();
	}
	
	/**
	 * The method deselect all nodes that are selected. 
	 */
	public void deSelectAllNodes() {
		this.getComposer(NodesComposer.NODES_COMPOSER).deSelectAll();
	}
	
	/**
	 * The method deselect all gauss that are selected. 
	 */
	public void deSelectAllGauss() {
		this.getComposer(GaussComposer.GAUSS_COMPOSER).deSelectAll();
	}

	/** {@inheritDoc} */
	public void add(Object arg0) {
	}

	/** {@inheritDoc} */
	public Object get(Point2D arg0) {
		return null;
	}

	/** {@inheritDoc} */
	public boolean isSelected() {
		return false;
	}

	/** {@inheritDoc} */
	public Point pick(Point arg0) {
		return null;
	}

	/** {@inheritDoc} */
	public void remove(Object arg0) {
	}

	/** {@inheritDoc} */
	public void removeAll() {
	}

	/** {@inheritDoc} */
	public List<ArrayList<Object>> removeSelection() {
		return null;
	}
}
