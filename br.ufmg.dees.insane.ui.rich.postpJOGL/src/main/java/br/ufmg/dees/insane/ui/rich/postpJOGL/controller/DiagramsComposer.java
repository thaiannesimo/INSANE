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
import javax.media.opengl.glu.GLU;
import javax.media.opengl.glu.GLUtessellator;

import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.view.jogl.IViewJOGL;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.drawJOGL.DeformedShapeDraw;
import br.ufmg.dees.insane.drawJOGL.DiagramDraw;
import br.ufmg.dees.insane.drawJOGL.Draw;
import br.ufmg.dees.insane.drawJOGL.TessellatorCallBackFunction;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.PlanarSubdivision;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.postp.StepPostp;
import br.ufmg.dees.insane.ui.rich.postpJOGL.view.DiagramVisualizable;
import br.ufmg.dees.insane.ui.rich.postpJOGL.view.PostpViewStateJOGL;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.loads.DomainPontualLoad;
import br.ufmg.dees.insane.util.loads.Loading;
import br.ufmg.dees.insane.util.loads.PointLoad;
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

	/*Jogl Variables*/
	private int startList;
	private GLU glu;
	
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
		this.diagramVisualizable = ((PostpViewStateJOGL) view.getViewStateJOGL()).getDiagramViewState();
	}

	/** {@inheritDoc} */
	public void compose() {
		if (diagramVisualizable.isDiagramOnOff() && !this.view.getViewStateJOGL().isInAction()) {
			diagramCompose();
		}
	}
	
	/**
	 * The method compose the diagrams.
	 */
	private void diagramCompose() {
		diagramDraw = new ArrayList<Draw>();
		LinkedList<PlanarSubdivision> solids = this.modelFemMesh.getSolidList();

		for (int i = 0; i < diagramVisualizable.getKeyValues().size(); i++) {
			Iterator<PlanarSubdivision> it = solids.iterator();
			String key = diagramVisualizable.getKeyValues().get(i);
			
			Color color = diagramVisualizable.getColorsMap().get(key);
			
			double maxAbsValue = 0.0;
			if (!key.equals("DeformedShape")) {
				maxAbsValue = findMaxAbsValue2(key);
			}
			if (!key.equals("DeformedShape")) {
				while (it.hasNext()) {
					PlanarSubdivision solid = it.next();
					Vertex vi = solid.getVertexList().getFirst();
					Vertex vf = solid.getVertexList().getLast();
					ISequence diagram = ((ISequence) solid.getValue(key));
					DiagramDraw draw = new DiagramDraw((ArrayList<IPoint3d>) diagram.getPointsList(), vi.getCoords(), vf.getCoords(), this.view);
					draw.setWidth(diagramVisualizable.getWidth());
					draw.setColor(color);
					draw.setLineOnOff(diagramVisualizable.isLineOn());
					draw.setFillOnOff(diagramVisualizable.isFillOn());
					draw.setPixelSize(diagramVisualizable.getDiagramSize());
					draw.setRepresents(diagram);
					draw.setFactor(maxAbsValue);
					draw.setRotationMatrix((IMatrix) solid.getValue("RotationMatrix"));
					diagramDraw.add(draw);
				}
			} else {
				while (it.hasNext()) {
					PlanarSubdivision solid = it.next();
					Vertex vi = solid.getVertexList().getFirst();
					Vertex vf = solid.getVertexList().getLast();
					Increment deformedShape = ((Increment) solid.getValue(key));
					DeformedShapeDraw draw = new DeformedShapeDraw(deformedShape.getPointsList(), deformedShape.getDeltaList(), vi.getCoords(), vf.getCoords(), this.view);
					draw.setWidth(diagramVisualizable.getWidth());
					draw.setColor(color);
					draw.setDeformedScale(diagramVisualizable.getDeformedScale());
					draw.setRepresents(deformedShape);
					draw.setRotationMatrix((IMatrix) solid.getValue("RotationMatrix"));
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
		double maxAbsValue = 0.0;
		double max = Math.abs(((ISequence) this.modelFemMesh.getSolidList().get(0).getValue(key)).getMax());
		double min = Math.abs(((ISequence) this.modelFemMesh.getSolidList().get(0).getValue(key)).getMin());
		Iterator<PlanarSubdivision> it = this.modelFemMesh.getSolidList().iterator();
		while (it.hasNext()) {
			PlanarSubdivision solid = it.next();
			double fmax = Math.abs(((ISequence) solid.getValue(key)).getMax());
			double fmin = Math.abs(((ISequence) solid.getValue(key)).getMin());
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
	
	/**
	 * Find min and max of a specified diagram.
	 * @param key The label of the value of the diagram.
	 * @return the max and min values.
	 */
	private double findMaxAbsValue2(String key) {
		double maxAbsValue = 0.0;
		double max = Math.abs(((ISequence) this.modelFemMesh.getSolidList().get(0).getValue(key)).getMax());
		
		Iterator<PlanarSubdivision> it = this.modelFemMesh.getSolidList().iterator();
		while (it.hasNext()) {
			PlanarSubdivision solid = it.next();
			ISequence seq = ((ISequence) solid.getValue(key));
			for (int j = 0; j < seq.getPointsList().size(); j++) {
				double y = Math.abs(seq.getPointsList().get(j).getY());
				if (y > max) {
					max = y;
				}
			}

		}

		maxAbsValue = max;
		return maxAbsValue;
	}
	
	/**
	 * Find min and max of a specified diagram.
	 * @param key The label of the value of the diagram.
	 * @return the max and min values.
	 */
	private double findMaxAbsValue3(String key) {
		double maxAbsValue = 0.0;
		double max = Math.abs(((ISequence) this.modelFemMesh.getSolidList().get(0).getValue(key)).getMax());
		double min = Math.abs(((ISequence) this.modelFemMesh.getSolidList().get(0).getValue(key)).getMin());
		Iterator<PlanarSubdivision> it = this.modelFemMesh.getSolidList().iterator();
		while (it.hasNext()) {
			PlanarSubdivision solid = it.next();
			double fmax = Math.abs(((ISequence) solid.getValue(key)).getMax());
			double fmin = Math.abs(((ISequence) solid.getValue(key)).getMin());
			if (fmax > max) {
				max = fmax;
			}
			if (fmin > max) {
				max = fmin;
			}
		}

		return max;
	}

	/** {@inheritDoc} */
	public void display(GLAutoDrawable dr) {
		if (diagramVisualizable.isDiagramOnOff() && !this.view.getViewStateJOGL().isInAction()) {
			diagramDraw(dr);
			//diagramDrawT(dr);
		}
	}

	/**
	 * The Method draws the element values.
	 * @param dr The jogl drawable.
	 */
	private void diagramDraw(GLAutoDrawable dr) {
		GL gl = dr.getGL();
		if (diagramVisualizable.isDiagramOnOff() && !this.view.getViewStateJOGL().isInAction()) {
			Iterator<Draw> it = diagramDraw.iterator();
			while (it.hasNext()) {
				Draw draw = it.next();
				draw.draw(gl);
			}
		}
	}
	
	/**
	 * The method draws the faces.
	 * @param dr the jogl drawable.
	 */
	public void diagramDrawT(GLAutoDrawable dr) {
		GL gl = dr.getGL();
		float[] colorsB = new float[3];

		glu = new GLU();
		TessellatorCallBackFunction tessCallback = new TessellatorCallBackFunction(gl);
		gl.glClearColor(0.0f, 0.0f, 0.0f, 0.0f);
		startList = gl.glGenLists(diagramDraw.size());
		GLUtessellator tobj;

		for (int i = 0; i < diagramDraw.size(); i++) {
			tobj = glu.gluNewTess();
			DiagramDraw fD = (DiagramDraw) diagramDraw.get(i);
			//Face f = (Face) fD.getRepresents();

			

			ArrayList<IPoint3d> pointsList = fD.getPoints();
			LinkedList<double[]> coordsList = new LinkedList<double[]>();
			double[] temp = new double[3];
			temp[0] = fD.getVi().getX();
			temp[1] = fD.getVi().getY();
			temp[2] = fD.getVi().getZ();
			coordsList.add(temp);
			for (int j = 0; j < pointsList.size(); j++) {
				IPoint3d p = fD.toGlobal(pointsList.get(j));
				temp = new double[3];
				temp[0] = p.getX();
				temp[1] = p.getY();
				temp[2] = p.getZ();

				coordsList.add(temp);
			}
			temp = new double[3];
			temp[0] = fD.getVf().getX();
			temp[1] = fD.getVf().getY();
			temp[2] = fD.getVf().getZ();
			coordsList.add(temp);

			glu.gluTessCallback(tobj, GLU.GLU_TESS_VERTEX, tessCallback); // glVertex3dv);
			glu.gluTessCallback(tobj, GLU.GLU_TESS_BEGIN, tessCallback); // beginCallback);
			glu.gluTessCallback(tobj, GLU.GLU_TESS_END, tessCallback); // endCallback);
			glu.gluTessCallback(tobj, GLU.GLU_TESS_ERROR, tessCallback); // errorCallback);
			glu.gluTessCallback(tobj, GLU.GLU_TESS_COMBINE, tessCallback); // combineCallback);

			glu.gluTessProperty(tobj, GLU.GLU_TESS_WINDING_ABS_GEQ_TWO, GLU.GLU_TESS_WINDING_ODD);

			gl.glNewList(startList + i, GL.GL_COMPILE);
			gl.glShadeModel(GL.GL_FLAT);

			// start the face
			glu.gluTessBeginPolygon(tobj, null);

			// draw the outer contour
			glu.gluTessBeginContour(tobj);
			for (int a = 0; a < coordsList.size(); a++) {
				glu.gluTessVertex(tobj, coordsList.get(a), 0, coordsList.get(a));
			}
			glu.gluTessEndContour(tobj);

			// finish the face
			glu.gluTessEndPolygon(tobj);
			gl.glEndList();
			glu.gluDeleteTess(tobj);

			fD.getColor().getRGBColorComponents(colorsB);

			gl.glColor3f(colorsB[0], colorsB[1], colorsB[2]);
			gl.glCallList(startList + i);
			gl.glFlush();

		}
	}

	/** {@inheritDoc} */
	public void select(Point p) {

	}

	/** {@inheritDoc} */
	public void select(IPoint3d p) {
		// TODO Auto-generated method stub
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

}
