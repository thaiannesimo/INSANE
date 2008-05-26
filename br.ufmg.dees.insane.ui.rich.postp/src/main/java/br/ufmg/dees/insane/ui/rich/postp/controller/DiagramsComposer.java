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

import java.awt.Graphics2D;
import java.awt.Point;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;

import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.draw.DeformedShapeDraw;
import br.ufmg.dees.insane.draw.DiagramDraw;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.postp.view.DiagramVisualizable;
import br.ufmg.dees.insane.ui.rich.postp.view.PostpViewState;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * The class compose the element values.
 * @author Samuel Silva Penna
 * @since October 2007
 */
public class DiagramsComposer implements Composable {

	private IView view;
	private ArrayList<Draw> diagramDraw = new ArrayList<Draw>();
	private HalfEdgeDataStructure modelFemMesh;
	private DiagramVisualizable diagramVisualizable;
	public static final String DIAGRAM_COMPOSER = "DIAGRAM_COMPOSER";

	/**
	 * The Constructor method for this class.
	 */
	public DiagramsComposer() {

	}

	/**
	 * The Constructor method for this class.
	 * @param view The view.
	 * @param model The model
	 */
	public DiagramsComposer(IView view, HalfEdgeDataStructure model) {
		this.view = view;
		this.modelFemMesh = model;
		this.diagramVisualizable = ((PostpViewState) view.getViewState()).getDiagramViewState();
	}

	/** {@inheritDoc} */
	public void compose() {
		if (diagramVisualizable.isDiagramOnOff() && !this.view.getViewState().isInAction()) {
			diagramCompose();
		}
	}

	/**
	 * The method compose the element values.
	 */
	@SuppressWarnings("unchecked")
	private void diagramCompose() {
		diagramDraw = new ArrayList<Draw>();
		LinkedList<Face> faces = this.modelFemMesh.getFacesList();
		Iterator<Face> it = faces.iterator();
		
		if (!diagramVisualizable.getKeyValue().equals("Deformed")) {
			while (it.hasNext()) {
				Face face = it.next();
				Vertex vi = this.modelFemMesh.getVerticesFace(face).getFirst();
				Vertex vf = this.modelFemMesh.getVerticesFace(face).getLast();
				DiagramDraw draw = new DiagramDraw((ArrayList<IPoint3d>) face.getValue(diagramVisualizable.getKeyValue()), vi.getCoords(), vf.getCoords(), this.view);
				draw.setAngles((double[]) face.getValue("Angles"));
				diagramDraw.add(draw);
			}
		} else {
			while (it.hasNext()) {
				Face face = it.next();
				Vertex vi = this.modelFemMesh.getVerticesFace(face).getFirst();
				Vertex vf = this.modelFemMesh.getVerticesFace(face).getLast();
				DeformedShapeDraw draw = new DeformedShapeDraw((ArrayList<IPoint3d>) face.getValue(diagramVisualizable.getKeyValue()), vi.getCoords(), vf.getCoords(), this.view);
				draw.setAngles((double[]) face.getValue("Angles"));
				diagramDraw.add(draw);
			}
		}
		
		
	}
	
	
	/** {@inheritDoc} */
	@Override
	public void draw(Graphics2D g) {
		diagramDraw(g);
	}

	/**
	 * The Method draws the element values.
	 * @param g The java graphics 2D.
	 */
	private void diagramDraw(Graphics2D g) {
		if (diagramVisualizable.isDiagramOnOff() && !this.view.getViewState().isInAction()) {
			Iterator<Draw> it = diagramDraw.iterator();
			while (it.hasNext()) {
				Draw draw = it.next();
				draw.draw(g);
			}
		}
	}

	/** {@inheritDoc} */
	@Override
	public void select(Point p) {

	}

	/** {@inheritDoc} */
	@Override
	public void selectAll() {
		// TODO Auto-generated method stub
	}

	/** {@inheritDoc} */
	@Override
	public String getLabel() {
		return DiagramsComposer.DIAGRAM_COMPOSER;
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
		return diagramVisualizable;
	}

	/** {@inheritDoc} */
	@Override
	public void setVisualizable(Visualizable visualizable) {
		this.diagramVisualizable = (DiagramVisualizable) visualizable;

	}

}
