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
import java.util.LinkedList;
import java.util.ListIterator;

import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.commons.visualizable.EdgeVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.draw.LineDraw;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.postp.view.MeshVisualizable;
import br.ufmg.dees.insane.ui.rich.postp.view.PostpViewState;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * The class compose the edges.
 * @author Samuel Silva Penna
 * @since September 2007
 */
public class EdgesStateComposer implements Composable {

	private IView view;
	private ArrayList<Draw> edgesOnMeshStateDraw = new ArrayList<Draw>();
	private LinkedList<Edge> edges;
	private EdgeVisualizable edgeStateVisualizable;
	private EdgeVisualizable edgeVisualizable;
	private MeshVisualizable meshVisualizable;

	public static final String EDGES_COMPOSER = "EDGES_COMPOSER";

	/**
	 * The Default constructor.
	 */
	public EdgesStateComposer() {

	}

	/**
	 * The Constructor method for this class.
	 * @param view The view of this controller.
	 * @param edges The The vertices list that is associated with the degeneration.
	 */
	public EdgesStateComposer(IView view, LinkedList<Edge> edges) {
		this.view = view;
		this.edges = edges;
		this.edgeStateVisualizable = view.getViewState().getEdgeStateVisualizable();
		this.edgeVisualizable = view.getViewState().getEdgeVisualizable();
		this.meshVisualizable = ((PostpViewState) view.getViewState()).getMeshVisualizable();
	}

	/** {@inheritDoc} */
	@Override
	public synchronized void compose() {
		if (this.edgeStateVisualizable.isOn() && meshVisualizable.isMeshStateOnOff() && !this.view.getViewState().isInAction()) {
			if (((PostpController) view.getController()).getVisibleEdgesList().size() == 0) {
				edgesCompose();
			} else {
				edgesComposeSelection();
			}
		}
	}

	/**
	 * Compose the edges.
	 */
	private synchronized void edgesCompose() {
		String keyX = meshVisualizable.getXKey();
		String keyY = meshVisualizable.getYKey();
		String keyZ = meshVisualizable.getZKey();
		edgesOnMeshStateDraw = new ArrayList<Draw>();

		for (int i = 0; i < this.edges.size(); i++) {
			Edge edge = this.edges.get(i);
			if (!edgeVisualizable.getInvisibleList().contains(edge)) {
				Vertex v1 = edge.getVStart();
				Vertex v2 = edge.getVEnd();

				if (v1.getValue(keyX) == null) {
					v1.setValue(keyX, new Double(0));
				}
				if (v1.getValue(keyY) == null) {
					v1.setValue(keyY, new Double(0));
				}
				if (v1.getValue(keyZ) == null) {
					v1.setValue(keyZ, new Double(0));
				}

				if (v2.getValue(keyX) == null) {
					v2.setValue(keyX, new Double(0));
				}
				if (v2.getValue(keyY) == null) {
					v2.setValue(keyY, new Double(0));
				}
				if (v2.getValue(keyZ) == null) {
					v2.setValue(keyZ, new Double(0));
				}

				double x1 = v1.getCoords().getX() + ((Double) v1.getValue(keyX)).doubleValue() * meshVisualizable.getXScale();
				double y1 = v1.getCoords().getY() + ((Double) v1.getValue(keyY)).doubleValue() * meshVisualizable.getYScale();
				double z1 = v1.getCoords().getZ() + ((Double) v1.getValue(keyZ)).doubleValue() * meshVisualizable.getZScale();

				double x2 = v2.getCoords().getX() + ((Double) v2.getValue(keyX)).doubleValue() * meshVisualizable.getXScale();
				double y2 = v2.getCoords().getY() + ((Double) v2.getValue(keyY)).doubleValue() * meshVisualizable.getYScale();
				double z2 = v2.getCoords().getZ() + ((Double) v2.getValue(keyZ)).doubleValue() * meshVisualizable.getZScale();

				LineDraw line = new LineDraw(new IPoint3d(x1, y1, z1), new IPoint3d(x2, y2, z2), this.view, edge);
				edgesOnMeshStateDraw.add(line);
			}
		}
	}
	
	/**
	 * Compose the edges.
	 */
	private synchronized void edgesComposeSelection() {
		String keyX = meshVisualizable.getXKey();
		String keyY = meshVisualizable.getYKey();
		String keyZ = meshVisualizable.getZKey();
		edgesOnMeshStateDraw = new ArrayList<Draw>();

		for (int i = 0; i < this.edges.size(); i++) {
			Edge edge = this.edges.get(i);
			if (((PostpController) view.getController()).getVisibleEdgesList().contains(edge)) {
				Vertex v1 = edge.getVStart();
				Vertex v2 = edge.getVEnd();

				if (v1.getValue(keyX) == null) {
					v1.setValue(keyX, new Double(0));
				}
				if (v1.getValue(keyY) == null) {
					v1.setValue(keyY, new Double(0));
				}
				if (v1.getValue(keyZ) == null) {
					v1.setValue(keyZ, new Double(0));
				}

				if (v2.getValue(keyX) == null) {
					v2.setValue(keyX, new Double(0));
				}
				if (v2.getValue(keyY) == null) {
					v2.setValue(keyY, new Double(0));
				}
				if (v2.getValue(keyZ) == null) {
					v2.setValue(keyZ, new Double(0));
				}

				double x1 = v1.getCoords().getX() + ((Double) v1.getValue(keyX)).doubleValue() * meshVisualizable.getXScale();
				double y1 = v1.getCoords().getY() + ((Double) v1.getValue(keyY)).doubleValue() * meshVisualizable.getYScale();
				double z1 = v1.getCoords().getZ() + ((Double) v1.getValue(keyZ)).doubleValue() * meshVisualizable.getZScale();

				double x2 = v2.getCoords().getX() + ((Double) v2.getValue(keyX)).doubleValue() * meshVisualizable.getXScale();
				double y2 = v2.getCoords().getY() + ((Double) v2.getValue(keyY)).doubleValue() * meshVisualizable.getYScale();
				double z2 = v2.getCoords().getZ() + ((Double) v2.getValue(keyZ)).doubleValue() * meshVisualizable.getZScale();

				LineDraw line = new LineDraw(new IPoint3d(x1, y1, z1), new IPoint3d(x2, y2, z2), this.view, edge);
				edgesOnMeshStateDraw.add(line);
			}
		}
	}

	/** {@inheritDoc} */
	@Override
	public synchronized void draw(Graphics2D g) {
		if (this.edgeStateVisualizable.isOn() && meshVisualizable.isMeshStateOnOff() && !this.view.getViewState().isInAction()) {
			Draw draw;
			g.setColor(Color.GREEN);
			g.setStroke(new BasicStroke((float) 1.0, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			ListIterator<Draw> sts = edgesOnMeshStateDraw.listIterator();
			while (sts.hasNext()) {
				draw = sts.next();
				((LineDraw) draw).setColor(this.edgeStateVisualizable.getColor());
				((LineDraw) draw).setWidth(this.edgeStateVisualizable.getWidth());
				draw.draw(g);
			}
		}
	}

	/** {@inheritDoc} */
	@Override
	public void select(Point arg0) {
		// TODO Auto-generated method stub

	}

	/** {@inheritDoc} */
	@Override
	public void selectAll() {
		// TODO Auto-generated method stub

	}

	/** {@inheritDoc} */
	@Override
	public String getLabel() {
		return EdgesStateComposer.EDGES_COMPOSER;
	}

	/** {@inheritDoc} */
	@Override
	public boolean contains(IPoint3d arg0) {
		// TODO Auto-generated method stub
		return false;
	}

	/** {@inheritDoc} */
	@Override
	public void deSelectAll() {
		// TODO Auto-generated method stub

	}

	/** {@inheritDoc} */
	@Override
	public Visualizable getVisualizable() {
		// TODO Auto-generated method stub
		return edgeStateVisualizable;
	}

	/** {@inheritDoc} */
	@Override
	public void setVisualizable(Visualizable visualizable) {
		this.edgeStateVisualizable = (EdgeVisualizable) visualizable;

	}

}
