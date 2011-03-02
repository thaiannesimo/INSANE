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
package br.ufmg.dees.insane.ui.rich.postp.controller;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.util.ArrayList;
import java.util.ListIterator;

import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.commons.visualizable.CrackPathVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.draw.LineDraw;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.ui.rich.postp.view.PostpViewState;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * The class compose a crack path.
 * @author Samuel Silva Penna
 * @since September 2007
 */
public class CrackPathComposer implements Composable {

	private IView view;
	private HalfEdgeDataStructure modelFemMesh;

	private ArrayList<LineDraw> crackDraw;
	private CrackPathVisualizable crackPathVisualizable;

	public static final String CRACK_PATH_COMPOSER = "CRACK_PATH_COMPOSER";

	/**
	 * The Default constructor.
	 */
	public CrackPathComposer() {

	}

	/**
	 * The Constructor method for this class.
	 * @param view The view of this controller.
	 * @param model The halfEdgeDataStrucutre.
	 */
	public CrackPathComposer(IView view, HalfEdgeDataStructure model) {
		this.view = view;
		this.crackPathVisualizable = ((PostpViewState) view.getViewState()).getCrackPathVisualizable();
		this.modelFemMesh = model;
	}

	/** {@inheritDoc} */
	public synchronized void compose() {
		if (this.crackPathVisualizable.isCrackOn()) {
			crackCompose();
		}
	}

	/**
	 * Compose crack path.
	 */
	private synchronized void crackCompose() {
		crackDraw = new ArrayList<LineDraw>();
		for (int i = 0; i < this.modelFemMesh.getFacesList().size(); i++) {
			Face face = this.modelFemMesh.getFacesList().get(i);
			if (face.getValues().containsKey("GlobalCrackPoints")) {
				IPoint3d[] aux = (IPoint3d[]) face.getValue("GlobalCrackPoints");
				LineDraw line = new LineDraw(aux[0], aux[1], this.view, null);
				crackDraw.add(line);
			}
		}
	}

	/** {@inheritDoc} */
	public synchronized void draw(Graphics2D g) {
		if (crackPathVisualizable.isCrackOn()) {
			Draw draw;
			g.setColor(Color.GREEN);
			g.setStroke(new BasicStroke((float) 1.0, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			ListIterator<LineDraw> sts = crackDraw.listIterator();
			while (sts.hasNext()) {
				draw = sts.next();
				((LineDraw) draw).setColor(Color.DARK_GRAY);
				((LineDraw) draw).setWidth(2.0f);
				draw.draw(g);
			}
		}
	}

	/** {@inheritDoc} */
	public void select(Point arg0) {
		// TODO Auto-generated method stub
	}

	/** {@inheritDoc} */
	public void selectAll() {
		// TODO Auto-generated method stub

	}

	/** {@inheritDoc} */
	public String getLabel() {
		return CrackPathComposer.CRACK_PATH_COMPOSER;
	}

	/** {@inheritDoc} */
	public boolean contains(IPoint3d arg0) {
		// TODO Auto-generated method stub
		return false;
	}

	/** {@inheritDoc} */
	public void deSelectAll() {
		// TODO Auto-generated method stub
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see br.ufmg.dees.insane.commons.controller.Composable#getVisualizable()
	 */
	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.commons.controller.Composable#getVisualizable()
	 * @return v.
	 */
	public Visualizable getVisualizable() {
		return this.crackPathVisualizable;
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * br.ufmg.dees.insane.commons.controller.Composable#setVisualizable(br.ufmg.dees.insane.commons
	 * .visualizable.Visualizable)
	 */
	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.commons.controller.Composable#setVisualizable(br.ufmg.dees.insane.commons.visualizable.Visualizable)
	 * @param visualizable v.
	 */
	public void setVisualizable(Visualizable visualizable) {
		this.crackPathVisualizable = (CrackPathVisualizable) visualizable;
	}

}
