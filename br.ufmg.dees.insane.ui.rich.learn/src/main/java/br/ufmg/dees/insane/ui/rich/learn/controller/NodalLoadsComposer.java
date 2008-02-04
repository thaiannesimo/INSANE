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
import br.ufmg.dees.insane.commons.visualizable.NodalLoadVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.draw.NodalLoadDraw;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.pointValues.PointValues;

/**
 * NodalLoadsComposer is a class responsible to compose the nodal loads.
 * @author Fernandez, Luiz Henrique & Pitangueira, Roque
 * @since January 2008
 */	
public class NodalLoadsComposer implements Composable {

	private IView view;
	private Assembler assembler;
	private NodalLoadVisualizable nodalLoadVisualizable;
	private ArrayList<Draw> nodalLoadsDraw = new ArrayList<Draw>();
	public static final String NODAL_LOADS_COMPOSER = "NODAL_LOADS_COMPOSER";

	/**
	 * The Constructor method for this class.
	 */
	public NodalLoadsComposer() {
	}

	/**
	 * The Constructor method for this class.
	 * @param view The view
	 * @param assembler The assembler
	 */
	public NodalLoadsComposer(IView view, Assembler assembler) {
		this.view = view;
		this.nodalLoadVisualizable = view.getViewState().getNodalLoadVisualizable();
		this.assembler = assembler;
	}

	/** {@inheritDoc} */
	@Override
	public void compose() {
		nodalLoadsDraw = new ArrayList<Draw>();

		Iterator<Node> it = this.assembler.getModel().getNodesList().iterator();
		while (it.hasNext()) {
			Node node = it.next();
			PointValues pv = node.getNodeValues(Node.DUAL_VARIABLE);

			if (pv != null) {

				PointValues labels = node.getNodeValues(Node.DOF_LABELS);
				for (int j = 0; j < labels.getSize(); j++) {
					//Nodal Load RX
					if (labels.getStringPointValue(j).equals("Dx")) {
						NodalLoadDraw draw = new NodalLoadDraw.FX(node.getPoint(), this.view, node);
						draw.setLabelOn(nodalLoadVisualizable.isLabelOn());
						draw.setLoadColor(nodalLoadVisualizable.getColorRX());
						if (((Double) pv.getPointValue(j)) > 0) {
							draw.setAngle(0);
							draw.setLabel("" + ((Double) pv.getPointValue(j)));
							nodalLoadsDraw.add(draw);
						} else if (((Double) pv.getPointValue(j)) < 0) {
							draw.setAngle(Math.PI);
							draw.setLabel("" + ((Double) pv.getPointValue(j)));
							nodalLoadsDraw.add(draw);
						}
					}
					//Nodal Load RY
					if (labels.getStringPointValue(j).equals("Dy")) {
						NodalLoadDraw draw = new NodalLoadDraw.FY(node.getPoint(), this.view, node);
						draw.setLabelOn(nodalLoadVisualizable.isLabelOn());
						draw.setLoadColor(nodalLoadVisualizable.getColorRY());
						if (((Double) pv.getPointValue(j)) > 0) {
							draw.setAngle(0);
							draw.setLabel("" + ((Double) pv.getPointValue(j)));
							nodalLoadsDraw.add(draw);
						} else if (((Double) pv.getPointValue(j)) < 0) {
							draw.setAngle(Math.PI);
							draw.setLabel("" + ((Double) pv.getPointValue(j)));
							nodalLoadsDraw.add(draw);
						}
					}
					//Nodal Load RZ
					if (labels.getStringPointValue(j).equals("Dz")) {
						NodalLoadDraw draw = new NodalLoadDraw.FZ(node.getPoint(), this.view, node);
						draw.setLabelOn(nodalLoadVisualizable.isLabelOn());
						draw.setLoadColor(nodalLoadVisualizable.getColorRZ());
						if (((Double) pv.getPointValue(j)) > 0) {
							draw.setAngle(0);
							draw.setLabel("" + ((Double) pv.getPointValue(j)));
							nodalLoadsDraw.add(draw);
						} else if (((Double) pv.getPointValue(j)) < 0) {
							draw.setAngle(Math.PI);
							draw.setLabel("" + ((Double) pv.getPointValue(j)));
							nodalLoadsDraw.add(draw);
						}
					}
					//Nodal Load MX
					if (labels.getStringPointValue(j).equals("Rx")) {
						NodalLoadDraw draw = new NodalLoadDraw.MX(node.getPoint(), this.view, node);
						draw.setLabelOn(nodalLoadVisualizable.isLabelOn());
						draw.setLoadColor(nodalLoadVisualizable.getColorMX());
						if (((Double) pv.getPointValue(j)) > 0) {
							draw.setAngle(0);
							draw.setLabel("" + ((Double) pv.getPointValue(j)));
							nodalLoadsDraw.add(draw);
						} else if (((Double) pv.getPointValue(j)) < 0) {
							draw.setAngle(Math.PI);
							draw.setLabel("" + ((Double) pv.getPointValue(j)));
							nodalLoadsDraw.add(draw);
						}
					}
					//Nodal Load MY
					if (labels.getStringPointValue(j).equals("Ry")) {
						NodalLoadDraw draw = new NodalLoadDraw.MY(node.getPoint(), this.view, node);
						draw.setLabelOn(nodalLoadVisualizable.isLabelOn());
						draw.setLoadColor(nodalLoadVisualizable.getColorMY());
						if (((Double) pv.getPointValue(j)) > 0) {
							draw.setAngle(0);
							draw.setLabel("" + ((Double) pv.getPointValue(j)));
							nodalLoadsDraw.add(draw);
						} else if (((Double) pv.getPointValue(j)) < 0) {
							draw.setAngle(Math.PI);
							draw.setLabel("" + ((Double) pv.getPointValue(j)));
							nodalLoadsDraw.add(draw);
						}
					}
					//Nodal Load MZ
					if (labels.getStringPointValue(j).equals("Rz")) {
						NodalLoadDraw draw = new NodalLoadDraw.MZ(node.getPoint(), this.view, node);
						draw.setLabelOn(nodalLoadVisualizable.isLabelOn());
						draw.setLoadColor(nodalLoadVisualizable.getColorMZ());
						if (((Double) pv.getPointValue(j)) > 0) {
							draw.setAngle(0);
							draw.setLabel("" + ((Double) pv.getPointValue(j)));
							nodalLoadsDraw.add(draw);
						} else if (((Double) pv.getPointValue(j)) < 0) {
							draw.setAngle(Math.PI);
							draw.setLabel("" + ((Double) pv.getPointValue(j)));
							nodalLoadsDraw.add(draw);
						}
					}
				}
			}
		}
	}

	/** {@inheritDoc} */
	@Override
	public void draw(Graphics2D g) {
		ListIterator<Draw> sts = nodalLoadsDraw.listIterator();
		while (sts.hasNext()) { 
			Draw draw = sts.next();

			draw.setLabelColor(nodalLoadVisualizable.getLabelColor());
			draw.setLabelFont(nodalLoadVisualizable.getLabelFontType());
			draw.setLabelOn(nodalLoadVisualizable.isLabelOn());
			draw.setLabelPlace(nodalLoadVisualizable.getLabelPlace());
			draw.setLabelSize(nodalLoadVisualizable.getLabelSize());
			draw.setLabelStyle(nodalLoadVisualizable.getLabelStyle());
			draw.setScale(1);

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

	/** {@inheritDoc} */
	@Override
	public String getLabel() {
		return NodalLoadsComposer.NODAL_LOADS_COMPOSER;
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
