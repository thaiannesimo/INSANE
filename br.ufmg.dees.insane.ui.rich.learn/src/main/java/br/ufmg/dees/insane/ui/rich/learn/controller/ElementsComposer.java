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
import java.util.ArrayList;
import java.util.Iterator;
import java.util.ListIterator;

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.commons.visualizable.FaceVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.draw.ElementDraw;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.util.IPoint3d;

/**
 * ElementsComposer is a class responsible to compose the elements.
 * @author Fernandez, Luiz Henrique & Pitangueira, Roque
 * @since January 2008
 */	
public class ElementsComposer implements Composable {

	private Assembler assembler;
	private IView view;
	private ArrayList<Draw> elements  = new ArrayList<Draw>();
	private FaceVisualizable faceVisualizable;
	public static final String ELEMENTS_COMPOSER = "ELEMENTS_COMPOSER";

	/**
	 * The Constructor method for this class.
	 */
	public ElementsComposer() {
	}

	/**
	 * The Constructor method for this class.
	 * @param view The view
	 * @param assembler The assembler
	 */
	public ElementsComposer(IView view, Assembler assembler) {
		this.view = view;
		this.assembler = assembler; 
		this.faceVisualizable = view.getViewState().getFaceVisualizable();
	}

	/** {@inheritDoc} */
	@Override
	public void compose() {
		elements = new ArrayList<Draw>();

		Element element;
		Iterator<Element> it = assembler.getModel().getElementsList().iterator();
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
			if (view.getController().getSelection().contains(element)) {
				draw.setSelected(true);
			}
			elements.add(draw);
		}

	}

	/** {@inheritDoc} */
	@Override
	public void draw(Graphics2D g) {
		ListIterator<Draw> elms = elements.listIterator();
		while (elms.hasNext()) {
			ElementDraw ed = (ElementDraw) elms.next();
			ed.setFillColor(faceVisualizable.getColor());

			if (faceVisualizable.getFillType().equals("NONE")) {
				ed.setFillType((byte) 1);
			}
			if (faceVisualizable.getFillType().equals("Transparent")) {
				ed.setFillType((byte) 2);
				ed.setIntensity(faceVisualizable.getIntensity());
			}
			if (faceVisualizable.getFillType().equals("Opaque")) {
				ed.setFillType((byte) 3);
			}
			ed.draw(g);
		}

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
	}

	/**
	 * Return the view.
	 * @return view The view
	 */
	public IView getView() {
		return view;
	}

	/**
	 * Set the view.
	 * @param view The view
	 */
	public void setView(IView view) {
		this.view = view;
	}

	/** {@inheritDoc} */
	@Override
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
	@Override
	public void selectAll() {
		ListIterator<Draw> elms = elements.listIterator();
		while (elms.hasNext()) {
			Draw draw = elms.next();
			draw.setSelected(true);
			view.getController().getSelection().add(draw.getRepresents());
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
	@Override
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
	@Override
	public String getLabel() {
		return ElementsComposer.ELEMENTS_COMPOSER;
	}

	/** {@inheritDoc} */
	@Override
	public void unSelectAll() {
		ListIterator<Draw> elms = elements.listIterator();
		while (elms.hasNext()) {
			Draw draw = elms.next();
			draw.setSelected(false);
			view.getController().getSelection().remove(draw.getRepresents());
		}
	}

	/** {@inheritDoc} */
	@Override
	public Visualizable getVisualizable() {
		// TODO Auto-generated method stub
		return faceVisualizable;
	}

	/** {@inheritDoc} */
	@Override
	public void setVisualizable(Visualizable visualizable) {
		this.faceVisualizable = (FaceVisualizable) visualizable;
		
	}
}
