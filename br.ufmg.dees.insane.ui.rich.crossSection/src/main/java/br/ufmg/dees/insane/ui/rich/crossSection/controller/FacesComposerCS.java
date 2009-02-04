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

package br.ufmg.dees.insane.ui.rich.crossSection.controller;

import java.awt.Color;
import java.awt.Point;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

import javax.media.opengl.GL;
import javax.media.opengl.GLAutoDrawable;

import br.ufmg.dees.insane.commons.visualizable.FaceVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.drawJOGL.FaceDraw;
import br.ufmg.dees.insane.drawingAreaJOGL.controller.Composable;
import br.ufmg.dees.insane.drawingAreaJOGL.view.DrawingAreaJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Loop;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.ui.rich.crossSection.model.CrossSectionGeometricModel;
import br.ufmg.dees.insane.ui.rich.crossSection.view.CrossSectionView;
import br.ufmg.dees.insane.ui.rich.crossSection.view.CrossSectionViewState;
import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.CubicCurve;
import br.ufmg.dees.insane.util.geometry.Curve;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.QuadraticCurve;

import com.sun.opengl.util.GLUT;

/**
 * This class composes a face.
 * @author Vilela, Carlos Henrique Belém & Cordeiro, Debora Coelho
 * @since 01 Jan 2009
 */
public class FacesComposerCS implements Composable {

	private CrossSectionGeometricModel crossSection;
	private DrawingAreaJOGL 		da;
	private CrossSectionView 		view;
	private CrossSectionController	controller;
	private FaceVisualizable 	visualizable;
	private ArrayList<FaceDraw> 	facesList;
	private LinkedList<Face> 		fList;
	private LinkedList<Vertex> 		vList;
	private GLUT 					glut = new GLUT();
	
	/**
	 * @param view the view
	 * @param crossSection the cross section
	 */
	public FacesComposerCS(CrossSectionView view, CrossSectionGeometricModel crossSection) {
		this.view = view;
		this.visualizable = ((CrossSectionViewState) view.getViewStateJOGL()).getFaceVisualizable();
		this.da = (DrawingAreaJOGL) ((CrossSectionView) this.view).getDrawingAreaJOGL();
		this.controller = (CrossSectionController) ((CrossSectionView) this.view).getControllerJOGL();
		this.crossSection = crossSection;
		
		visualizable.setColor(((CrossSectionViewState) view.getViewStateJOGL()).getPolygonVisualizable().getColorBody());
	}
	
	/** {@inheritDoc} */
	public void compose() {
		if (this.crossSection.getDataStructure().getVerticesList().size() != 1) {
			facesList = new ArrayList<FaceDraw>();
			fList = this.crossSection.getDataStructure().getPlanarSubdivision().getFaceList();
			vList = new LinkedList<Vertex>();
			
			for (int i = 0; i < fList.size(); i++) {
				List<Loop> loopList = fList.get(i).getLoopList();
				for (int ii = 0; ii < loopList.size(); ii++) {
					List<HalfEdge> heList = loopList.get(0).getHalfEdgeList();
					for (int iii = 0; iii < heList.size(); iii++) {
						
						// defines the type of face to be composed, based on the type of edge
						Curve shapeCurve = heList.get(iii).getEdge().getShapeCurve();
												
						// composes a regular face
						if (shapeCurve == null) {
							Vertex vertex = heList.get(iii).getVertex();
							vList.add(vertex);
						
						// composes a circular face
						} else if (shapeCurve instanceof Circle) {
							Circle auxCurve = (Circle) shapeCurve;
							Vertex vertex1 = new Vertex("", auxCurve.getPStart());
							vList.add(vertex1);
							int np = auxCurve.getAuxiliarPoints().length;
							for (int b = 0; b < (np - 1); b++) {
								Vertex vertex = new Vertex("", auxCurve.getAuxiliarPoints()[b]);
								vList.add(vertex);
							}
						
						// composes a face with an arc
						} else if (shapeCurve instanceof Arc) {
							Arc auxCurve = (Arc) shapeCurve;
							Vertex vertex1 = new Vertex("", auxCurve.getStart());
							vList.add(vertex1);
							int np = auxCurve.getAuxiliarPoints().length;
							for (int b = 0; b < (np - 1); b++) {
								Vertex vertex = new Vertex("", auxCurve.getAuxiliarPoints()[b]);
								vList.add(vertex);
							}
							Vertex vertex2 = new Vertex("", auxCurve.getEnd());
							vList.add(vertex2);
						
						// composes a face with a quadratic curve
						} else if (shapeCurve instanceof QuadraticCurve) {
							QuadraticCurve auxCurve = (QuadraticCurve) shapeCurve;
							Vertex vertex1 = new Vertex("", auxCurve.getPIni());
							vList.add(vertex1);
							auxCurve.setNParts(100);
							int np = auxCurve.getDiscrete().length;
							for (int b = 0; b < (np - 1); b++) {
								Vertex vertex = new Vertex("", auxCurve.getDiscrete()[b]);
								vList.add(vertex);
							}
							Vertex vertex2 = new Vertex("", auxCurve.getPEnd());
							vList.add(vertex2);
							
						// composes a face with a cubic curve
						} else if (shapeCurve instanceof CubicCurve) {
							CubicCurve auxCurve = (CubicCurve) shapeCurve;
							Vertex vertex1 = new Vertex("", auxCurve.getPIni());
							vList.add(vertex1);
							auxCurve.setNParts(100);
							int np = auxCurve.getDiscrete().length;
							for (int b = 0; b < (np - 1); b++) {
								Vertex vertex = new Vertex("", auxCurve.getDiscrete()[b]);
								vList.add(vertex);
							}
							Vertex vertex2 = new Vertex("", auxCurve.getPEnd());
							vList.add(vertex2);
							
						} // end of "if / else if"

					} // end of "for iii"
					
				} // end of "for ii"
				
				FaceDraw fD = new FaceDraw(vList, this.view, fList.get(i));
				facesList.add(fD);
				
			} // end of "for i"
			
		} // end of "if"
	}	
	
	/** {@inheritDoc} */
	public boolean contains(IPoint3d arg0) {
		// TODO Auto-generated method stub
		return false;
	}

	/** {@inheritDoc} */
	public String getLabel() {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public void select(Point p) {
		if (visualizable.isSelectable()) {
			
			for (int i = 0; i < facesList.size(); i++) {
			FaceDraw draw = facesList.get(i);
				if (draw.contains(p)) {
					controller.getSelectedFacesList().add((Face) draw.getRepresents());
				} // end of "if"
			} // end of "for"
		da.recompose();
		} //end of "if"
	}

	/** {@inheritDoc} */
	public void selectAll() {
		if (visualizable.isSelectable()) {
			
			for (int i = 0; i < facesList.size(); i++) {
				FaceDraw draw = facesList.get(i);
				controller.getSelectedFacesList().add((Face) draw.getRepresents());
			}
		da.recompose();
		}
	}
	
	/** {@inheritDoc} */
	public void display(GLAutoDrawable drawable) { 
		GL gl = drawable.getGL();
		
		for (int i = 0; i < facesList.size(); i++) {
			FaceDraw fD = facesList.get(i);
			Face f = (Face) fD.getRepresents();
			
			if (((CrossSectionController) this.view.getControllerJOGL()).getSelectedFacesList().contains(f)) {
				fD.setColor(visualizable.getColorBodyList().get("colorSelection"));
				fD.draw(gl);	
			} else {
				if (f.getValue("material") != null) {
					fD.setColor(visualizable.getColorBodyList().get(((Material) f.getValue("material")).getLabel()));
					fD.draw(gl);
				} else {
					fD.setColor(visualizable.getColor());
					fD.draw(gl);
				}		
			}	
		
			
			fD.draw(gl);
			
			
			

			if (this.getVisualizable().isLabelOn()) {
				int size = f.getLoopList().getFirst().getHalfEdgeList().size();
				
				double xMax = 0;
				double xMin = 0;
				double yMax = 0;
				double yMin = 0;
				double zMax = 0;
				double zMin = 0;
				
				for (int j = 0; j < size; j++) {
					IPoint3d p3d = f.getLoopList().getFirst().getHalfEdgeList().get(j).getVertex().getCoords();
					if (p3d.getX() > xMax) {
						xMax = p3d.getX();
					}
					if (p3d.getX() < xMin) {
						xMin = p3d.getX();
					}
					if (p3d.getY() > yMax) {
						yMax = p3d.getY();
					}
					if (p3d.getY() < yMin) {
						yMin = p3d.getY();
					}
					if (p3d.getZ() > zMax) {
						zMax = p3d.getZ();
					}
					if (p3d.getZ() < zMin) {
						zMin = p3d.getZ();
					}
				}
				
				gl.glRasterPos3f((float) ((xMax + xMin) / 2), (float) ((yMax + yMin) / 2), (float) ((zMax + zMin) / 2));
				glut.glutBitmapString(GLUT.BITMAP_HELVETICA_10, ((Face) facesList.get(i).getRepresents()).getId());
			}
		}
	}

	/** {@inheritDoc} */
	public boolean isOn() {
		return true;
	}

	/** {@inheritDoc} */
	public void setIsOn(boolean arg0) {
		// TODO Auto-generated method stub
		
	}

	/** {@inheritDoc} */
	public void unSelectAll() {
		// TODO Auto-generated method stub
		
	}

	/** {@inheritDoc} */
	public Visualizable getVisualizable() {
		return visualizable;
	}

	/** {@inheritDoc} */
	public void setVisualizable(Visualizable arg0) {
		
		
	}

	/**
	 * @return the crossSection
	 */
	public CrossSectionGeometricModel getCrossSection() {
		return crossSection;
	}

	/**
	 * @param crossSection the crossSection to set
	 */
	public void setCrossSection(CrossSectionGeometricModel crossSection) {
		this.crossSection = crossSection;
	}

	/** {@inheritDoc} */
	public void deSelectAll() {
		controller.getSelectedFacesList().clear();
		da.recompose();
	}

	public void removeAll() {
		facesList = new ArrayList<FaceDraw>();
		
	}
	
	/**
	 * Sets the crossSection's data structure.
	 * @param dataStructure the {@link HalfEdgeDataStructure}
	 */
	public void setDataStructure(HalfEdgeDataStructure dataStructure) {
		this.crossSection.setDataStructure(dataStructure);
		
	}
	
	/**
	 * Gets the crossSection's data structure.
	 * @return this.crossSection.getDataStructure()
	 */
	public HalfEdgeDataStructure getDataStructure() {
		return this.crossSection.getDataStructure();
	}

}
