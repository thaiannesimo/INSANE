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

import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.ListIterator;

import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.commons.visualizable.EdgeVisualizable;
import br.ufmg.dees.insane.commons.visualizable.FaceVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.draw.ElementDraw;
import br.ufmg.dees.insane.draw.StringDraw;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.learn.LearnModel;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

/**
 * ElementsComposer is a class responsible to compose the elements.
 * @author Fernandez, Luiz Henrique & Pitangueira, Roque
 * @since January 2008
 */	
public class ElementsComposer implements Composable {

	private LearnModel learnModel;
	private IView view;
	private ArrayList<Draw> elements  = new ArrayList<Draw>();
	private ArrayList<Draw> labels = new ArrayList<Draw>();
	private FaceVisualizable faceVisualizable;
	private EdgeVisualizable edgeVisualizable;
	public static final String ELEMENTS_COMPOSER = "ELEMENTS_COMPOSER";

	/**
	 * The Constructor method for this class.
	 * @param view The view
	 * @param learnModel The learnModel
	 */
	public ElementsComposer(IView view, LearnModel learnModel) {
		this.view = view;
		this.learnModel = learnModel; 
		this.edgeVisualizable = view.getViewState().getEdgeVisualizable();
		this.faceVisualizable = view.getViewState().getFaceVisualizable();
	}

	/** {@inheritDoc} */
	public void compose() {
		elements = new ArrayList<Draw>();
		labels = new ArrayList<Draw>();
		
		Element element;
		Iterator<Element> it = learnModel.getFemModel().getElementsList().iterator();
		while (it.hasNext()) {
			element = it.next();
			Iterator<ElementNode> incid = element.getIncidence().iterator();
			ArrayList<IPoint3d> points = new ArrayList<IPoint3d>();

			while (incid.hasNext()) {
				Node node = incid.next();
				points.add(node.getPoint());
			}

			ElementDraw draw = new ElementDraw(points, this.view, element);
			draw.setLabel(element.getLabel());
			draw.setLocation(this.view.getDrawingArea().getViewPoint(center(element)[0], center(element)[1]));
			if (view.getController().getSelection().contains(element)) {
				draw.setSelected(true);
			}
			elements.add(draw);

			StringDraw label = new StringDraw();
			Point locT = this.view.getDrawingArea().getViewPoint(center(element)[0], center(element)[1]);
			label.setString(element.getLabel());
			label.setCentre(locT);
			label.setLocation(locT);
			label.setFontType(faceVisualizable.getLabelFontType());
			label.setFontSize(faceVisualizable.getLabelSize());
			label.setFontStyle(faceVisualizable.getLabelStyle());
			labels.add(label);
		}
	}

	/** {@inheritDoc} */
	public void draw(Graphics2D g) {
		ListIterator<Draw> elms = elements.listIterator();
		while (elms.hasNext()) {
			ElementDraw ed = (ElementDraw) elms.next();
			ed.setFillColor(faceVisualizable.getColor());
			ed.setFaceColor(edgeVisualizable.getColor());
			ed.setLineWidth(edgeVisualizable.getWidth());
			if (faceVisualizable.getFillType().equals("NONE")) {
				ed.setFillType((byte) 1);
			}
			if (faceVisualizable.getFillType().equals("TRANSPARENT")) {
				ed.setFillType((byte) 2);
				ed.setIntensity(faceVisualizable.getIntensity());
			}
			if (faceVisualizable.getFillType().equals("OPAQUE")) {
				ed.setFillType((byte) 3);
			}
			ed.setSelectColor(this.view.getViewState().getGeneralVisualizable().getSelectColor());
			ed.draw(g);
		}
		if (faceVisualizable.isLabelOn()) {
			for (int i = 0; i < labels.size(); i++) {
				g.setColor(faceVisualizable.getLabelColor());
				labels.get(i).draw(g);
			}
		}
	}

	/**
	 * The method return the center's coordinates of the face passed as parameter.
	 * @param elem the elem.
	 * @return the coordinates.
	 */
	private double[] center(Element elem) {
		ArrayList<ElementNode> incidence = elem.getIncidence();
		double x = 0;
		double y = 0;
		double z = 0;
		for (int i = 0; i < incidence.size(); i++) {
			IMatrix m = new IMatrix(4, 4);
			m = this.view.getViewState().getGeoTransform().getMatrix();
			IMatrix pt = new IMatrix(1, 4);
			pt.setElement(0, 0, (incidence.get(i)).getNode().getX());
			pt.setElement(0, 1, (incidence.get(i)).getNode().getY());
			pt.setElement(0, 2, (incidence.get(i)).getNode().getZ());
			pt.setElement(0, 3, 1);
			pt.mul(m);
			x += pt.getElement(0, 0);
			y += pt.getElement(0, 1);
			z += pt.getElement(0, 2);
		}
		double[] d = new double[2];
		d[0] = x / incidence.size();
		d[1] = y / incidence.size();
		return d;
	}


	/** {@inheritDoc} */
	public void select(Point p) {
		if (faceVisualizable.isSelectable()) {
			ListIterator<Draw> elmsDrawIt = elements.listIterator();
			while (elmsDrawIt.hasNext()) {
				Draw draw = elmsDrawIt.next();
				if (draw.contains(p)) {
					if (view.getController().getSelection().contains(draw.getRepresents())) {
						view.getController().getSelection().remove(draw.getRepresents());
						draw.setSelected(false);
					} else {
						view.getController().getSelection().add(draw.getRepresents());
						draw.setSelected(true);
					}
				}
			}
		}
	}
	
	/** {@inheritDoc} */
	public void select(Rectangle2D rect) {
		if (faceVisualizable.isSelectable()) {
			ListIterator<Draw> elmsDrawIt = elements.listIterator();
			while (elmsDrawIt.hasNext()) {
				Draw draw = elmsDrawIt.next();
				if (rect.contains(draw.getLocation())) {
					if (view.getController().getSelection().contains(draw.getRepresents())) {
						view.getController().getSelection().remove(draw.getRepresents());
						draw.setSelected(false);
					} else {
						view.getController().getSelection().add(draw.getRepresents());
						draw.setSelected(true);
					}
				}
			}
		}
	}
	
	/** {@inheritDoc} */
	public void selectAll() {
		if (faceVisualizable.isSelectable()) {
			ListIterator<Draw> elms = elements.listIterator();
			while (elms.hasNext()) {
				Draw draw = elms.next();
				draw.setSelected(true);
				view.getController().getSelection().add(draw.getRepresents());
			}
		}
	}

	/**
	 * Verifies if any draw contains a given point.
	 * @param p3d The given point
	 * @return containsElements The array with the elements that contains that point
	 */
	public ArrayList<Element> containsElements(IPoint3d p3d) {
		Point p = view.getDrawingArea().getViewPoint(p3d);
		ArrayList<Element> containsElements = new ArrayList<Element>();
		ListIterator<Draw> pts = elements.listIterator();
		while (pts.hasNext()) {
			ElementDraw draw = (ElementDraw) pts.next();
			if (draw.contains(p)) {
				containsElements.add((Element) draw.getRepresents());
			}
		}
		return containsElements;
	}

	/** {@inheritDoc} */
	public boolean contains(IPoint3d p3d) {
		Point p = view.getDrawingArea().getViewPoint(p3d);

		ListIterator<Draw> pts = elements.listIterator();
		while (pts.hasNext()) {
			ElementDraw draw = (ElementDraw) pts.next();
			if (draw.contains(p)) {
				return true;
			}
		}
		return false;
	}

	/** {@inheritDoc} */
	public String getLabel() {
		return ElementsComposer.ELEMENTS_COMPOSER;
	}

	/** {@inheritDoc} */
	public void deSelectAll() {
		ListIterator<Draw> elms = elements.listIterator();
		while (elms.hasNext()) {
			Draw draw = elms.next();
			draw.setSelected(false);
			view.getController().getSelection().remove(draw.getRepresents());
		}
	}

	/** {@inheritDoc} */
	public Visualizable getVisualizable() {
		// TODO Auto-generated method stub
		return faceVisualizable;
	}

	/** {@inheritDoc} */
	public void setVisualizable(Visualizable visualizable) {
		this.faceVisualizable = (FaceVisualizable) visualizable;

	}
}
