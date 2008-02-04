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
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.commons.controller.Controller;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.geometry.computationalGeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.util.IPoint3d;

/**
 * The learn processor controller for this application.
 * @author Fernandez, Luiz Henrique & Pitangueira, Roque
 * @since January 2007
 */
public class LearnController extends Controller {

	private Assembler assembler;
	private ArrayList<Vertex> points = new ArrayList<Vertex>();
	private final HashMap<Element, ArrayList<Object>> elementsData = new HashMap<Element, ArrayList<Object>>();

	/**
	 * The Constructor method for this class.
	 */
	public LearnController() {
	}

	/**
	 * The Constructor method for this class.
	 * @param view The view
	 * @param assembler The assembler
	 */
	public LearnController(IView view, Assembler assembler) {
		this.setView(view);
		this.assembler = assembler;
		computeBarycenter();
		init();
		initData();
	}

	/**
	 * The Constructor method for this class.
	 * @param view The view
	 */
	public LearnController(IView view) {
		this.setView(view);
	}

	/**
	 * Return the assembler.
	 * @return assembler The assembler
	 */
	public Assembler getAssembler() {
		return assembler;
	}

	/**
	 * Set the assembler.
	 * @param assembler The assembler
	 */
	public void setAssembler(Assembler assembler) {
		this.assembler = assembler;
		computeBarycenter();
		init();
		initData();
	}

	/** {@inheritDoc} */
	@Override
	public void init() {
		this.clearComposers();

		RestraintsComposer restraintsComposer = new RestraintsComposer(this.getView(), this.assembler);
		this.addComposer(restraintsComposer);

		ElementsComposer elementsComposer = new ElementsComposer(this.getView(), this.assembler);
		this.addComposer(elementsComposer);

		NodesComposer nodesComposer = new NodesComposer(this.getView(), this.assembler);
		this.addComposer(nodesComposer);

		GaussComposer gaussComposer = new GaussComposer(this.getView(), this.assembler);
		this.addComposer(gaussComposer);

		ElementLoadsComposer elementLoadComposer = new ElementLoadsComposer(this.getView(), this.assembler);
		this.addComposer(elementLoadComposer);

		NodalLoadsComposer nodalLoadsComposer = new NodalLoadsComposer(this.getView(), this.assembler);
		this.addComposer(nodalLoadsComposer);

		AxisComposer axisComposer = new AxisComposer(this.getView());
		this.addComposer(axisComposer);

		EquationsComposer equationsComposer = new EquationsComposer(this.getView(), this.assembler);
		this.addComposer(equationsComposer);

		PointsComposer pointsComposer = new PointsComposer(this.getView(), this.assembler);
		this.addComposer(pointsComposer);
	}

	/**
	 * The method initialize the data within the Learn processor works.
	 */
	public void initData() {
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

	/** {@inheritDoc} */
	@Override
	public Vertex computeBarycenter() {
		ArrayList<Node> nodes = this.getAssembler().getModel().getNodesList();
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
	@Override
	protected Rectangle2D.Double findMinMax() {
		ArrayList<Node> nodesList = this.assembler.getModel().getNodesList();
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

		ArrayList<Object> data = elementsData.get(element);
		for (int j = 0; j < this.getSelections().size(); j++) {
			if (data.contains(this.getSelections().get(j))) {
				Vertex vertex = new Vertex();
				if (this.getSelections().get(j) instanceof Node) {
					vertex.setCoords(element.getNaturalCoords(((Node) this.getSelections().get(j)).getPoint()));
					vertex.setId("Node " + ((Node) this.getSelections().get(j)).getLabel());
				} else if (this.getSelections().get(j) instanceof Degeneration) {
					vertex.setCoords(((Degeneration) this.getSelections().get(j)).getRepresentation().getNaturalcoords().toDouble());
					vertex.setId("Gauss " + ((Degeneration) this.getSelections().get(j)).getLabel());
				} else if (this.getSelections().get(j) instanceof Vertex) {
					vertex.setCoords(element.getNaturalCoords(((Vertex) this.getSelections().get(j)).getCoords()));
					vertex.setId(((Vertex) this.getSelections().get(j)).getId());
				}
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
			elementsSelection = assembler.getModel().getElementsList();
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
	 * Set a list of points.
	 * @param points The list of points
	 */
	public void setPoints(ArrayList<Vertex> points) {
		this.points = points;
	}

	/**
	 * Return a list of points.
	 * @return points The points list
	 */
	public ArrayList<Vertex> getPoints() {
		return points;
	}

	/**
	 * Adds a point in the list.
	 * @param point The point to be added
	 */
	public void addPoint(Vertex point) {
		ArrayList<Element> elements = containsElements(point.getCoords());
		for (int i = 0; i < elements.size(); i++) {
			points.add(point);
			elementsData.get(elements.get(i)).add(point);
		}
	}

	/**
	 * Remove a point from the list.
	 * @param point The point to be removed.
	 */
	public void removePoint(Vertex point) {
		ArrayList<Element> elements = containsElements(point.getCoords());
		for (int i = 0; i < elements.size(); i++) {
			points.remove(point);
			elementsData.get(elements.get(i)).remove(point);
		}
	}

	/**
	 * The method unselect all elements that are selected. 
	 */
	public void unSelectAllElements() {
		this.getComposer(ElementsComposer.ELEMENTS_COMPOSER).unSelectAll();
	}

	/**
	 * The method unselect all points that are selected. 
	 */
	public void unSelectAllPoints() {
		this.getComposer(PointsComposer.POINTS_COMPOSER).unSelectAll();
		this.getComposer(GaussComposer.GAUSS_COMPOSER).unSelectAll();
		this.getComposer(NodesComposer.NODES_COMPOSER).unSelectAll();
	}

	/** {@inheritDoc} */
	@Override
	public void add(Object arg0) {
	}

	/** {@inheritDoc} */
	@Override
	public Object get(Point2D arg0) {
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public boolean isSelected() {
		return false;
	}

	/** {@inheritDoc} */
	@Override
	public Point pick(Point arg0) {
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public void remove(Object arg0) {
	}

	/** {@inheritDoc} */
	@Override
	public void removeAll() {
	}

	/** {@inheritDoc} */
	@Override
	public List<ArrayList<Object>> removeSelection() {
		return null;
	}

	/**
	 * Return the element data from INSANE Learn.
	 * It's a HashMap that the key is the element and the value is
	 * a ArrayList containing all points, nodes and gauss on the element.
	 * @return elementsData The element data from INSANE Learn.
	 */
	public HashMap<Element, ArrayList<Object>> getElementsData() {
		return elementsData;
	}
}
