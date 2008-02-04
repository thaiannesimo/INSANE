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
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.ListIterator;

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.commons.visualizable.NodalLoadVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.draw.NodalLoadDraw;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.ui.rich.learn.view.LearnViewState;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.pointValues.PointValues;

/**
 * EquationsComposer is a class responsible to compose the equations.
 * @author Fernandez, Luiz Henrique & Pitangueira, Roque
 * @since January 2008
 */	
public class EquationsComposer implements Composable {

	private Assembler assembler;
	private IView view;
	private ArrayList<Draw> equationsDraw  = new ArrayList<Draw>();
	public static final String EQUATIONS_COMPOSER = "EQUATIONS_COMPOSER";
	private NodalLoadVisualizable nodalLoadVisualizable;

	/**
	 * The Constructor method for this class.
	 */
	public EquationsComposer() {
	}

	/**
	 * The Constructor method for this class.
	 * @param view The view
	 * @param assembler The assembler
	 */
	public EquationsComposer(IView view, Assembler assembler) {
		this.view = view;
		this.assembler = assembler; 
		this.nodalLoadVisualizable = ((LearnViewState) view.getViewState()).getEquationsVisualizable();
	}

	/** {@inheritDoc} */
	@Override
	public void compose() {
		equationsDraw = new ArrayList<Draw>();
		ArrayList<Node> nodes = ((LearnController) view.getController()).getAssembler().getModel().getNodesList();

		Iterator<Node> it = nodes.iterator();
		while (it.hasNext()) {
			Node node = it.next();
			PointValues pv = node.getNodeValues(Node.EQUATIONS);

			if (pv != null) {

				PointValues labels = node.getNodeValues(Node.DOF_LABELS);
				for (int j = 0; j < labels.getSize(); j++) {
					//Equations	DX
					if (labels.getStringPointValue(j).equals("Dx")) {
						if (pv.getIntPointValue(j) > 0) {
							NodalLoadDraw draw = new NodalLoadDraw.FX(node.getPoint(), this.view, node);
							draw.setRepresents(node);
							draw.setAngle(0);
							draw.setLabel("" + pv.getIntPointValue(j));
							draw.setLoadColor(nodalLoadVisualizable.getColorRX());
							equationsDraw.add(draw);
						}
					}
					//Equations	DY
					if (labels.getStringPointValue(j).equals("Dy")) {
						if  (pv.getIntPointValue(j) > 0) {
							NodalLoadDraw draw = new NodalLoadDraw.FY(node.getPoint(), this.view, node);
							draw.setRepresents(node);
							draw.setAngle(0);
							draw.setLabel("" + pv.getIntPointValue(j));
							draw.setLoadColor(nodalLoadVisualizable.getColorRY());
							equationsDraw.add(draw);
						}
					}
					//Equations	DZ
					if  (labels.getStringPointValue(j).equals("Dz")) {
						if  (pv.getIntPointValue(j) > 0) {
							NodalLoadDraw draw = new NodalLoadDraw.FZ(node.getPoint(), this.view, node);
							draw.setRepresents(node);
							draw.setAngle(0);
							draw.setLabel("" + pv.getIntPointValue(j));
							draw.setLoadColor(nodalLoadVisualizable.getColorRZ());
							equationsDraw.add(draw);
						}
					}
					//Equations	RX
					if  (labels.getStringPointValue(j).equals("Rx")) {
						if  (pv.getIntPointValue(j) > 0) {
							NodalLoadDraw draw = new NodalLoadDraw.MX(node.getPoint(), this.view, node);
							draw.setRepresents(node);
							draw.setAngle(0);
							draw.setLabel("" + pv.getIntPointValue(j));
							draw.setLoadColor(nodalLoadVisualizable.getColorMX());
							equationsDraw.add(draw);
						}
					}
					//Equations	RY
					if   (labels.getStringPointValue(j).equals("Ry")) {
						if   (pv.getIntPointValue(j) > 0) {
							NodalLoadDraw draw = new NodalLoadDraw.MY(node.getPoint(), this.view, node);
							draw.setRepresents(node);
							draw.setAngle(0);
							draw.setLabel("" + pv.getIntPointValue(j));
							draw.setLoadColor(nodalLoadVisualizable.getColorMY());
							equationsDraw.add(draw);
						}
					}
					//Equations	RZ
					if   (labels.getStringPointValue(j).equals("Rz")) {
						if  (pv.getIntPointValue(j) > 0) {
							NodalLoadDraw draw = new NodalLoadDraw.MZ(node.getPoint(), this.view, node);
							draw.setRepresents(node);
							draw.setAngle(0);
							draw.setLabel("" + pv.getIntPointValue(j));
							draw.setLoadColor(nodalLoadVisualizable.getColorMZ());
							equationsDraw.add(draw);
						}
					}
				}
			} 
		}
	}

	/**
	 * Verifies if any draw contains a given point.
	 * @param p2d The given point
	 * @return true if contains and false if else
	 */
	public boolean contains(Point2D p2d) {
		return false;
	}

	/** {@inheritDoc} */
	@Override
	public void draw(Graphics2D g) {
		ListIterator<Draw> sts = equationsDraw.listIterator();
		while (sts.hasNext()) {
			Draw draw = sts.next();

			draw.setLabelColor(nodalLoadVisualizable.getLabelColor());
			draw.setLabelFont(nodalLoadVisualizable.getLabelFontType());
			draw.setLabelOn(nodalLoadVisualizable.isLabelOn());
			draw.setLabelPlace(nodalLoadVisualizable.getLabelPlace());
			draw.setLabelSize(nodalLoadVisualizable.getLabelSize());
			draw.setLabelStyle(nodalLoadVisualizable.getLabelStyle());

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
		return EquationsComposer.EQUATIONS_COMPOSER;
	}

	/** {@inheritDoc} */
	@Override
	public boolean contains(IPoint3d arg0) {
		return false;
	}

	/** {@inheritDoc} */
	@Override
	public void unSelectAll() {
	}

	/** {@inheritDoc} */
	@Override
	public Visualizable getVisualizable() {
		return nodalLoadVisualizable;
	}

	/** {@inheritDoc} */
	@Override
	public void setVisualizable(Visualizable visualizable) {
		this.nodalLoadVisualizable = (NodalLoadVisualizable) visualizable;
	}
}
