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

import java.awt.Point;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.ListIterator;

import javax.media.opengl.GLAutoDrawable;

import br.ufmg.dees.insane.commons.visualizable.FaceVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.drawJOGL.Draw;
import br.ufmg.dees.insane.drawJOGL.FaceDraw;
import br.ufmg.dees.insane.drawingAreaJOGL.controller.Composable;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.postpJOGL.view.MeshVisualizable;
import br.ufmg.dees.insane.ui.rich.postpJOGL.view.PostpJOGLView;
import br.ufmg.dees.insane.ui.rich.postpJOGL.view.PostpJOGLViewState;
import br.ufmg.dees.insane.ui.rich.postpJOGL.view.PostpViewState;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

/**
 * The class compose the faces.
 * @author Samuel Silva Penna
 * @since September 2007
 */
public class FacesComposer implements Composable {

	private PostpJOGLView view;
	private LinkedList<Face> selectedFaces = new LinkedList<Face>();
	private ArrayList<Draw> facesDraw = new ArrayList<Draw>();

	private HalfEdgeDataStructure modelFemMesh;
	private FaceVisualizable faceVisualizable;
	private MeshVisualizable meshVisualizable;

	public static final String FACES_COMPOSER = "FACES_COMPOSER";

	/**
	 * The Constructor method for this class.
	 */
	public FacesComposer() {

	}

	/**
	 * The Constructor method for this class.
	 * @param view The view
	 * @param model The model
	 */
	public FacesComposer(PostpJOGLView view, HalfEdgeDataStructure model) {
		this.view = view;
		this.modelFemMesh = model;
		this.faceVisualizable = ((PostpJOGLViewState) view.getViewStateJOGL()).getFaceVisualizable();
		this.meshVisualizable = ((PostpJOGLViewState) view.getViewStateJOGL()).getMeshVisualizable();
	}

	/** {@inheritDoc} */

	public synchronized void compose() {
		if (meshVisualizable.isMeshOnOff()) {
			if (((PostpJOGLController) view.getControllerJOGL()).getVisibleFacesList().size() == 0) {
				facesCompose();
			} else {
				facesComposeSelection();
			}
		}
	}

	/**
	 * The method compose the faces.
	 */
	private synchronized void facesCompose() {
		facesDraw = new ArrayList<Draw>();
		LinkedList<Face> faces = this.modelFemMesh.getFacesList();
		for (int k = 0; k < faces.size(); k++) {
			Face face = faces.get(k);
			if (!faceVisualizable.getInvisibleList().contains(face)) {
				LinkedList<Vertex> verticesList = this.modelFemMesh.getVerticesFace(face);
				FaceDraw draw = new FaceDraw(verticesList);
				this.facesDraw.add(draw);
			}
		}
	}

	/**
	 * The method compose the faces.
	 */
	private synchronized void facesComposeSelection() {
		facesDraw = new ArrayList<Draw>();
		LinkedList<Face> faces = this.modelFemMesh.getFacesList();
		for (int k = 0; k < faces.size(); k++) {
			Face face = faces.get(k);
			if (((PostpJOGLController) view.getControllerJOGL()).getVisibleFacesList().contains(face)) {
				LinkedList<Vertex> verticesList = this.modelFemMesh.getVerticesFace(face);
				FaceDraw draw = new FaceDraw(verticesList);
				this.facesDraw.add(draw);
			}
		}
	}

	/**{@inheritDoc}*/
	public void display(GLAutoDrawable gl) {
		if (meshVisualizable.isMeshOnOff()) {
			facesDraw(gl);
		}
	}

	/**
	 * The method draws the faces.
	 * @param gl the jogl drawable.
	 */
	private synchronized void facesDraw(GLAutoDrawable gl) {
		//Draw draw;
		// Drawing the faces
		ArrayList<Face> selectedFaces = new ArrayList<Face>();
		ArrayList<Draw> selectedFacesDraw = new ArrayList<Draw>();
		LinkedList<Face> faces = this.modelFemMesh.getFacesList();
		for (int k = 0; k < this.facesDraw.size(); k++) {
			FaceDraw face = ((FaceDraw) this.facesDraw.get(k));
			// get the selected faces to be draw later
			if (face.isSelected()) {
				selectedFaces.add(faces.get(k));
				selectedFacesDraw.add(face);
			} else if (!face.isSelected()) {
				// drawing the unselected faces
				face.setColor(faceVisualizable.getColor());

				// if (faceVisualizable.getFillType().equals("NONE")) {
				// face.setFillType((byte) 1);
				// }
				// if (faceVisualizable.getFillType().equals("TRANSPARENT")) {
				// face.setFillType((byte) 2);
				// face.setIntensity(faceVisualizable.getIntensity());
				// }
				// if (faceVisualizable.getFillType().equals("OPAQUE")) {
				// face.setFillType((byte) 3);
				// }
				face.draw(gl.getGL());
			}
		}

		// // Drawing the selected faces
		// if (this.view.getController().getSelection().size() != 0) {
		// for (int k = 0; k < selectedFaces.size(); k++) {
		// FaceDraw face = ((FaceDraw) selectedFacesDraw.get(k));
		// face.setFillColor(faceVisualizable.getColor());
		// if (faceVisualizable.getFillType().equals("NONE")) {
		// face.setFillType((byte) 1);
		// }
		// if (faceVisualizable.getFillType().equals("TRANSPARENT")) {
		// face.setFillType((byte) 2);
		// face.setIntensity(faceVisualizable.getIntensity());
		// }
		// if (faceVisualizable.getFillType().equals("OPAQUE")) {
		// face.setFillType((byte) 3);
		// }
		// face.draw(g);
		// }
		// }

		// drawing the faces labels
		// if (this.faceVisualizable.isLabelOn()) {
		// for (int k = 0; k < faces.size(); k++) {
		// if (faceVisualizable.isLabelOn()) {
		// Face face = faces.get(k);
		// StringDraw label = new StringDraw();
		// Point locT = this.view.getDrawingAreaJOGL().getViewPoint(center(face)[0],
		// center(face)[1]);
		// label.setString(face.getId());
		// label.setCentre(locT);
		// label.setLocation(locT);
		// label.setFontType(faceVisualizable.getLabelFontType());
		// label.setFontSize(faceVisualizable.getLabelSize());
		// label.setFontStyle(faceVisualizable.getLabelStyle());
		// draw = label;
		// g.setColor(faceVisualizable.getLabelColor());
		// draw.draw(g);
		// }
		// }
		// }
	}

	/**
	 * The method return the center's coordinates of the face passed as parameter.
	 * @param f the face.
	 * @return the coordinates.
	 */
	public double[] center(Face f) {
		LinkedList<Vertex> verticesList = new LinkedList<Vertex>();
		verticesList = this.modelFemMesh.getVerticesFace(f);
		double x = 0;
		double y = 0;
		double z = 0;
		for (int i = 0; i < verticesList.size(); i++) {
			IMatrix m = new IMatrix(4, 4);
			m = this.view.getViewState().getGeoTransform().getMatrix();
			IMatrix pt = new IMatrix(1, 4);
			pt.setElement(0, 0, (verticesList.get(i)).getCoords().getX());
			pt.setElement(0, 1, (verticesList.get(i)).getCoords().getY());
			pt.setElement(0, 2, (verticesList.get(i)).getCoords().getZ());
			pt.setElement(0, 3, 1);
			pt.mul(m);
			x += pt.getElement(0, 0);
			y += pt.getElement(0, 1);
			z += pt.getElement(0, 2);
		}
		double[] d = new double[2];
		d[0] = x / verticesList.size();
		d[1] = y / verticesList.size();
		return d;
	}

	/** {@inheritDoc} */

	public void select(Point p) {
		ArrayList<Object> selections = this.view.getController().getSelection();
		Draw draw;
		int index;
		if (((PostpViewState) view.getViewState()).getFaceVisualizable().isSelectable()) {
			ListIterator<Draw> fcs = facesDraw.listIterator();
			while (fcs.hasNext()) {
				draw = fcs.next();
				if (draw.contains(p)) {
					if (draw.isSelected()) {
						draw.setSelected(false);
						index = selections.indexOf(draw.getRepresents());
						selections.remove(index);
						selectedFaces.remove(index);
						return;
					} else {
						draw.setSelected(true);
						selections.add(draw.getRepresents());
						selectedFaces.add((Face) draw.getRepresents());
						return;
					}
				}
			}
			this.view.getDrawingArea().repaint();
		}
	}

	/** {@inheritDoc} */

	public void selectAll() {
		// TODO Auto-generated method stub
	}

	/** {@inheritDoc} */

	public String getLabel() {
		return FacesComposer.FACES_COMPOSER;
	}

	/** {@inheritDoc} */

	public boolean contains(IPoint3d arg0) {
		// TODO Auto-generated method stub
		return false;
	}

	/** {@inheritDoc} */

	public void deSelectAll() {
		ArrayList<Object> selections = this.view.getController().getSelection();
		ListIterator<Draw> pts = facesDraw.listIterator();
		while (pts.hasNext()) {
			Draw draw = pts.next();
			draw.setSelected(false);
		}
		selections.clear();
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

	/**
	 * The method return the getSelectedFaces.
	 * @return the selectedFaces
	 */
	public LinkedList<Face> getSelectedFaces() {
		return selectedFaces;
	}

	/**
	 * The method sets the LinkedList.
	 * @param selectedFaces the selectedFaces to set
	 */
	public void setSelectedFaces(LinkedList<Face> selectedFaces) {
		this.selectedFaces = selectedFaces;
	}

	/**{@inheritDoc}*/
	public boolean isOn() {
		return false;
	}

	/**{@inheritDoc}*/
	public void setIsOn(boolean arg0) {

	}
	
	/**{@inheritDoc}*/
	public void unSelectAll() {

	}

}
