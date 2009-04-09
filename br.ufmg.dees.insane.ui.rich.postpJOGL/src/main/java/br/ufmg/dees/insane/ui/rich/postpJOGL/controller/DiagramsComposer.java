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
package br.ufmg.dees.insane.ui.rich.postpJOGL.controller;

import java.awt.Color;
import java.awt.Point;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;

import javax.media.opengl.GL;
import javax.media.opengl.GLAutoDrawable;

import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.drawJOGL.DeformedShapeDraw;
import br.ufmg.dees.insane.drawJOGL.DiagramDraw;
import br.ufmg.dees.insane.drawJOGL.Draw;
import br.ufmg.dees.insane.drawingAreaJOGL.controller.Composable;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.postpJOGL.view.DiagramVisualizable;
import br.ufmg.dees.insane.ui.rich.postpJOGL.view.PostpViewState;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.plotModel.ISequence;
import br.ufmg.dees.insane.util.scalarFunction.Increment;

/**
 * The class compose the element values.
 * @author Samuel Silva Penna
 * @since October 2007
 */
public class DiagramsComposer implements Composable {

	private IViewJOGL view;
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
	public DiagramsComposer(IViewJOGL view, HalfEdgeDataStructure model) {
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
	 * The method compose the diagrams.
	 */
	private void diagramCompose() {
		diagramDraw = new ArrayList<Draw>();
		LinkedList<Face> faces = this.modelFemMesh.getFacesList();

		for (int i = 0; i < diagramVisualizable.getKeyValues().size(); i++) {
			Iterator<Face> it = faces.iterator();
			String key = diagramVisualizable.getKeyValues().get(i);
			Color color = diagramVisualizable.getColorsMap().get(key);
			
			
			double maxAbsValue = 0.0;
			if (!key.equals("DeformedShape")) {
				maxAbsValue = findMaxAbsValue(key);
			}
			if (!key.equals("DeformedShape")) {
				while (it.hasNext()) {
					Face face = it.next();
					Vertex vi = this.modelFemMesh.getVerticesFace(face).getFirst();
					Vertex vf = this.modelFemMesh.getVerticesFace(face).getLast();
					ISequence diagram = ((ISequence) face.getValue(key));
					DiagramDraw draw = new DiagramDraw((ArrayList<IPoint3d>) diagram.getPointsList(), vi.getCoords(), vf.getCoords(), this.view);
					draw.setWidth(diagramVisualizable.getWidth());
					draw.setColor(color);
					draw.setLineOnOff(diagramVisualizable.isLineOn());
					draw.setFillOnOff(diagramVisualizable.isFillOn());
					draw.setPixelSize(diagramVisualizable.getDiagramSize());
					draw.setRepresents(diagram);
					draw.setFactor(maxAbsValue);
					draw.setRotationMatrix((IMatrix) face.getValue("RotationMatrix"));
					diagramDraw.add(draw);
				}
			} else {
				while (it.hasNext()) {
					Face face = it.next();
					Vertex vi = this.modelFemMesh.getVerticesFace(face).getFirst();
					Vertex vf = this.modelFemMesh.getVerticesFace(face).getLast();
					Increment deformedShape = ((Increment) face.getValue(key));
					DeformedShapeDraw draw = new DeformedShapeDraw(deformedShape.getPointsList(), deformedShape.getDeltaList(), vi.getCoords(), vf.getCoords(), this.view);
					draw.setWidth(diagramVisualizable.getWidth());
					draw.setColor(color);
					draw.setDeformedScale(diagramVisualizable.getDeformedScale());
					draw.setRepresents(deformedShape);
					draw.setRotationMatrix((IMatrix) face.getValue("RotationMatrix"));
					diagramDraw.add(draw);
				}
			}
		}
	}

	/**
	 * Find min and max of a specified diagram.
	 * @param key The label of the value of the diagram.
	 * @return the max and min values.
	 */
	private double findMaxAbsValue(String key) {
		double maxAbsValue = 1.0;
		double max = Math.abs(((ISequence) this.modelFemMesh.getFacesList().get(0).getValue(key)).getMax());
		double min = Math.abs(((ISequence) this.modelFemMesh.getFacesList().get(0).getValue(key)).getMin());
		Iterator<Face> it = this.modelFemMesh.getFacesList().iterator();
		while (it.hasNext()) {
			Face face = it.next();
			double fmax = Math.abs(((ISequence) face.getValue(key)).getMax());
			double fmin = Math.abs(((ISequence) face.getValue(key)).getMin());
			if (fmax > max) {
				max = fmax;
			}
			if (fmin < min) {
				min = fmin;
			}
		}
		if (max >= min) {
			maxAbsValue = max;
		}
		if (min >= max) {
			maxAbsValue = min;
		}

		return maxAbsValue;
	}

	/** {@inheritDoc} */
	public void display(GLAutoDrawable dr) {
		diagramDraw(dr);
	}

	/**
	 * The Method draws the element values.
	 * @param dr The jogl drawable.
	 */
	private void diagramDraw(GLAutoDrawable dr) {
		GL gl = dr.getGL();
		if (diagramVisualizable.isDiagramOnOff() && !this.view.getViewState().isInAction()) {
			Iterator<Draw> it = diagramDraw.iterator();
			while (it.hasNext()) {
				Draw draw = it.next();
				draw.draw(gl);
			}
		}
	}

	/** {@inheritDoc} */
	public void select(Point p) {

	}

	/** {@inheritDoc} */
	public void selectAll() {
		// TODO Auto-generated method stub
	}

	/** {@inheritDoc} */
	public String getLabel() {
		return DiagramsComposer.DIAGRAM_COMPOSER;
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

	/** {@inheritDoc} */
	public Visualizable getVisualizable() {
		// TODO Auto-generated method stub
		return diagramVisualizable;
	}

	/** {@inheritDoc} */
	public void setVisualizable(Visualizable visualizable) {
		this.diagramVisualizable = (DiagramVisualizable) visualizable;

	}

	/** {@inheritDoc} */
	public boolean isOn() {
		return this.diagramVisualizable.isOn();
	}

	/** {@inheritDoc} */
	public void setIsOn(boolean isOn) {
		this.diagramVisualizable.setIsOn(isOn);
	}

	/** {@inheritDoc} */
	public void unSelectAll() {
		// TODO Auto-generated method stub
	}

	/** {@inheritDoc} */
	public void removeAll() {
		// TODO Auto-generated method stub
	}
	
	/** {@inheritDoc} */
	public HalfEdgeDataStructure getDataStructure() {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public void setDataStructure(HalfEdgeDataStructure dataStructure) {
		// TODO Auto-generated method stub
	}

	/** {@inheritDoc} */
	public void select(IPoint3d p) {
		// TODO Auto-generated method stub
	}

}
