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
import br.ufmg.dees.insane.commons.visualizable.RestraintsVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.draw.RestraintsDraw;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.pointValues.PointValues;

/**
 * RestraintsComposer is a class responsible to compose the restraints.
 * @author Fernandez, Luiz Henrique & Pitangueira, Roque
 * @since January 2008
 */	
public class RestraintsComposer implements Composable {

	private Assembler assembler;
	private IView view;
	private ArrayList<Draw> restraintsDraw  = new ArrayList<Draw>();
	private RestraintsVisualizable restraintsVisualizable;
	public static final String RESTRAINTS_COMPOSER = "RESTRAINTS_COMPOSER";

	/**
	 * The Constructor method for this class.
	 */
	public RestraintsComposer() {
	}

	/**
	 * The Constructor method for this class.
	 * @param view The view
	 * @param assembler The assembler
	 */
	public RestraintsComposer(IView view, Assembler assembler) {
		this.view = view;
		this.assembler = assembler; 
		this.restraintsVisualizable = view.getViewState().getRestraintsVisualizable();
	}

	/** {@inheritDoc} */
	@Override
	public void compose() {
		restraintsDraw = new ArrayList<Draw>();
		ArrayList<Node> nodes = this.assembler.getModel().getNodesList();
		
		//compute the delta value
		Node n = nodes.get(0);
		IPoint3d aux = n.getPoint();
		Point auxView = view.getDrawingArea().getViewPoint(aux.getX(), aux.getY());
		Point auxView2 = new Point(auxView.x + 10, auxView.y + 10);
		IPoint3d aux2 = new IPoint3d(view.getDrawingArea().getWorldPoint(auxView2));
		double delta = aux2.distance(aux);
		
		Iterator<Node> it = nodes.iterator();
		while (it.hasNext()) {
			Node node = it.next();
			PointValues pv = node.getNodeValues(Node.RESTRAINTS);
			if (pv != null) {
				
				PointValues labels = node.getNodeValues(Node.DOF_LABELS);
				
				for (int j = 0; j < labels.getSize(); j++) {
					//adding supports and springs
					if (labels.getStringPointValue(j).equals("Dx") && pv.getBooleanPointValue(j)) {
						drawDX(node, delta);
					}
					if (labels.getStringPointValue(j).equals("Dy") && pv.getBooleanPointValue(j)) {
						drawDY(node, delta);
					}
					if (labels.getStringPointValue(j).equals("Dz") && pv.getBooleanPointValue(j)) {
						drawDZ(node, delta);
					}
					if (labels.getStringPointValue(j).equals("Rx") && pv.getBooleanPointValue(j)) {
						drawRX(node, delta);
					}
					if (labels.getStringPointValue(j).equals("Ry") && pv.getBooleanPointValue(j)) {
						drawRY(node, delta);
					}
					if (labels.getStringPointValue(j).equals("Rz") && pv.getBooleanPointValue(j)) {
						drawRZ(node, delta);
					}
				}
			}
		}
	}

	/**
	 * The method to draw the Restraint DX.
	 * @param node The node
	 * @param delta The delta
	 */
	public void drawDX(Node node, double delta) {
		IPoint3d p0 = new IPoint3d(node.getPoint().getX(), node.getPoint().getY(), node.getPoint().getZ());
		Draw draw = new RestraintsDraw.DX(p0, this.view, node);
		draw.setRepresents(node);
		restraintsDraw.add(draw);
	}

	/**
	 * The method to draw the Restraint DY.
	 * @param node The node
	 * @param delta The delta
	 */
	public void drawDY(Node node, double delta) {
	    IPoint3d p0 = new IPoint3d(node.getPoint().getX(), node.getPoint().getY(), node.getPoint().getZ());
        Draw draw = new RestraintsDraw.DY(p0, this.view, node);
        draw.setRepresents(node);
        restraintsDraw.add(draw);
	}

	/**
	 * The method to draw the Restraint DZ.
	 * @param node The node
	 * @param delta The delta
	 */
	public void drawDZ(Node node, double delta) {
	    IPoint3d p0 = new IPoint3d(node.getPoint().getX(), node.getPoint().getY(), node.getPoint().getZ());
        Draw draw = new RestraintsDraw.DZ(p0, this.view, node);
        draw.setRepresents(node);
        restraintsDraw.add(draw);
	}

	/**
	 * The method to draw the Restraint RX.
	 * @param node The node
	 * @param delta The delta
	 */
	public void drawRX(Node node, double delta) {
	    IPoint3d p0 = new IPoint3d(node.getPoint().getX(), node.getPoint().getY(), node.getPoint().getZ());
        Draw draw = new RestraintsDraw.RX(p0, this.view, node);
        draw.setRepresents(node);
        restraintsDraw.add(draw);
	}

	/**
	 * The method to draw the Restraint RY.
	 * @param node The node
	 * @param delta The delta
	 */
	public void drawRY(Node node, double delta) {
	    IPoint3d p0 = new IPoint3d(node.getPoint().getX(), node.getPoint().getY(), node.getPoint().getZ());
        Draw draw = new RestraintsDraw.RY(p0, this.view, node);
        draw.setRepresents(node);
        restraintsDraw.add(draw);
	}

	/**
	 * The method to draw the Restraint RZ.
	 * @param node The node
	 * @param delta The delta
	 */
	public void drawRZ(Node node, double delta) {
	    IPoint3d p0 = new IPoint3d(node.getPoint().getX(), node.getPoint().getY(), node.getPoint().getZ());
        Draw draw = new RestraintsDraw.RZ(p0, this.view, node);
        draw.setRepresents(node);
        restraintsDraw.add(draw);
	}

	/** {@inheritDoc} */
	@Override
	public void draw(Graphics2D g) {
		ListIterator<Draw> sts = restraintsDraw.listIterator();
		while (sts.hasNext()) {
			Draw draw = sts.next();
			draw.draw(g);
		}
	}
	
	/** {@inheritDoc} */
	@Override
	public void select(Point arg0) {
	}

	/** {@inheritDoc} */
	@Override
	public void selectAll() {
		ArrayList<Object> selections = this.view.getController().getSelection();
		Draw draw;
		ListIterator<Draw> pts = restraintsDraw.listIterator();
		while (pts.hasNext()) {
			draw = pts.next();
			draw.setSelected(true);
			selections.add(draw.getRepresents());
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

	/** {@inheritDoc} */
	@Override
	public String getLabel() {
		return RestraintsComposer.RESTRAINTS_COMPOSER;
	}

	/** {@inheritDoc} */
	@Override
	public boolean contains(IPoint3d arg0) {
		return false;
	}

	/** {@inheritDoc} */
	@Override
	public void unSelectAll() {
		ArrayList<Object> selections = this.view.getController().getSelection();
		Draw draw;
		ListIterator<Draw> pts = restraintsDraw.listIterator();
		while (pts.hasNext()) {
			draw = pts.next();
			draw.setSelected(false);
			selections.remove(draw.getRepresents());
		}
	}

	/** {@inheritDoc} */
	@Override
	public Visualizable getVisualizable() {
		return restraintsVisualizable;
	}
	
	/** {@inheritDoc} */
	@Override
	public void setVisualizable(Visualizable visualizable) {
		this.restraintsVisualizable = (RestraintsVisualizable) visualizable;
	}
}
