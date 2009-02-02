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

import java.awt.Point;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

import javax.media.opengl.GL;
import javax.media.opengl.GLAutoDrawable;

import br.ufmg.dees.insane.drawingAreaJOGL.controller.Composable;
import br.ufmg.dees.insane.drawingAreaJOGL.controller.ControllerJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.crossSection.model.CrossSectionGeometricModel;
import br.ufmg.dees.insane.ui.rich.crossSection.model.GenericPolygonCrossSectionGeometricModel;
import br.ufmg.dees.insane.ui.rich.crossSection.view.CrossSectionView;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * The controller for this application.
 * @author Penna, Samuel & Pitangueira, Roque
 * @since April 2008
 */

public class CrossSectionController extends ControllerJOGL {

	private CrossSectionView view;

	private CrossSectionGeometricModel model;
	
	private CrossSectionComposer crossSectionComposer;
	
	private EdgesComposerCS edgesComposer;
	
	private FacesComposerCS facesComposer;
	
	private VertexComposerCS verticesComposer;

	private GLAutoDrawable drawable;

	private NumberFormat numberFormat;
	
	private ArrayList<CrossSectionGeometricModel> selectedCrossSectionList = new ArrayList<CrossSectionGeometricModel>();
	
	private ArrayList<Edge> selectedEdgesList = new ArrayList<Edge>();
	
	private ArrayList<Face> selectedFacesList = new ArrayList<Face>();
	
	private ArrayList<Vertex> selectedVerticesList = new ArrayList<Vertex>();
	
	private boolean showAxis = true;
	
	private boolean alreadyHasCS = false;

	/**
	 * The constructor of this class.
	 * 
	 */
	public CrossSectionController() {
		setUpFormat();
	}
	
	/**
	 * The constructor of this class.
	 * @param vs the view.
	 */
	public CrossSectionController(CrossSectionView vs) {
		this.view = vs;
		setUpFormat();

	}

	/** {@inheritDoc} */
	@Override
	public synchronized void init() {
		this.clearComposers();

		crossSectionComposer = new CrossSectionComposer(view, model);
		this.getComposers().add(crossSectionComposer);
		
		facesComposer = new FacesComposerCS(view, model);
		this.getComposers().add(facesComposer);
		
		edgesComposer = new EdgesComposerCS(view, model);
		this.getComposers().add(edgesComposer);
		
		verticesComposer = new VertexComposerCS(view, model);
		this.getComposers().add(verticesComposer);
		
	}

	public void setModel() {

	}
	
	public void clearCS() {
		//Setting an empty model in all composers
		CrossSectionGeometricModel clearCS = new GenericPolygonCrossSectionGeometricModel();
		this.setCrossSection(clearCS);
		this.getCrossSectionComposer().setCrossSection(clearCS);
		this.getEdgesComposer().setCrossSection(clearCS);
		this.getVertexComposer().setCrossSection(clearCS);
		this.getFacesComposer().setCrossSection(clearCS);
		
		//Clearing the draw lists
		removeAll();
	}
	
	/** {@inheritDoc} */
	@Override
	public IViewJOGL getView() {
		return this.view;
	}

	/**
	 * The method get LearnView .
	 * @param newView a new LearnView 
	 */
	public void setView(CrossSectionView newView) {
		this.view = newView;
	}

	/** {@inheritDoc} */
	@Override
	public void add(Object arg0) {
		// TODO Auto-generated method stub

	}
	
	/**
	 * The method setUpFormat.
	 */
	private void setUpFormat() {
		numberFormat = NumberFormat.getNumberInstance(Locale.UK);
		numberFormat.setMaximumFractionDigits(10);
	}

	/** {@inheritDoc} */
	@Override
	public void compose() {

		Iterator<Composable> it = this.getComposers().iterator();
		while (it.hasNext()) {
			Composable composable = it.next();
			if (composable.getVisualizable().isOn()) {
				composable.compose();
			}
		}

	} //end of compose

	/** {@inheritDoc} */
	@Override
	public boolean contains(IPoint3d arg0) {
		// TODO Auto-generated method stub
		return false;
	}

	/** {@inheritDoc} */
	@Override
	public void display(GLAutoDrawable drawable) {
		this.drawable = drawable;
		
		GL gl = drawable.getGL();
		
		/* clear all pixels  */
		gl.glClear(GL.GL_COLOR_BUFFER_BIT);
		gl.glClear(GL.GL_COLOR_BUFFER_BIT | GL.GL_DEPTH_BUFFER_BIT);
		gl.glDepthFunc(GL.GL_LEQUAL);
		gl.glEnable(GL.GL_DEPTH_TEST);

		if (this.view.getViewStateJOGL().isLimitsHasChanged()) {
			this.view.getViewStateJOGL().setLimitsHasChanged(false);
			double dimX = this.view.getViewStateJOGL().getLimits()[3];
			double dimY = this.view.getViewStateJOGL().getLimits()[4];
			double dimZ = this.view.getViewStateJOGL().getLimits()[5];
			//double[] limits = this.view.getViewStateJOGL().getLimits();
			//this.view.getDrawingAreaJOGL().setLimits(limits[0], limits[1], limits[2], limits[3], limits[4], limits[5]);
			this.view.getDrawingAreaJOGL().setLimits(dimX, dimY, dimZ);
			//this.setlimits(dimX,dimY, dimZ);
			this.view.getDrawingAreaJOGL().init(drawable);
		}
		
		Iterator<Composable> it = this.getComposers().iterator();
		while (it.hasNext()) {
			Composable composable = it.next();
			if (composable.getVisualizable().isOn()) {
				composable.display(drawable);
			}
		}
		if (showAxis) {
			
		double dim;
		if (this.view.getViewStateJOGL().getLimits()[3] > this.view.getViewStateJOGL().getLimits()[4]) {
			dim = this.view.getViewStateJOGL().getLimits()[3] * 2.0;
		} else {
			dim = this.view.getViewStateJOGL().getLimits()[4] * 2.0;
		}
		
		 //	gl.glLineWidth(0.1f);
		 	//gl.glEnable(GL.GL_LINE_STIPPLE_PATTERN);
		 	
			gl.glBegin(GL.GL_LINES);
			gl.glLineStipple(3, (short) 0xAAAA);
			gl.glColor3f(1.0f, 1.0f, 1.0f);
			gl.glVertex3d(0.0, -dim / 2.0 , 0.0);
			gl.glVertex3d(0.0, dim / 2.0 , 0.0);
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINES);
			gl.glColor3f(1.0f, 1.0f, 1.0f);
			gl.glVertex3d(-dim / 2.0, 0.0, 0.0);
			gl.glVertex3d(dim / 2.0, 0.0, 0.0);
			gl.glEnd();
			gl.glFlush();
								
		}
		//gl.glLineStipple(3, );
		//gl.glLineWidth(33f); 
		
//		gl.glBegin(GL.GL_POINTS);
//		gl.glColor3f(1.0f, 1.0f, 1.0f);
//		gl.glVertex3d(0.0, 0.0, 0.0);
//		gl.glEnd();
//	    gl.glFlush();
//    
	}

	/** {@inheritDoc} */
	@Override
	public void fit() {
		 ArrayList<IPoint3d> pointsList = model.getPointsList();
		
		double maxX = calculeMaxX(pointsList);
		double minX = calculeMinX(pointsList);
		double maxY = calculeMaxY(pointsList);
		double minY = calculeMinY(pointsList);
		
		//sets the appropriate scale
		double limX = 1.05 * Math.abs(maxX - minX);
		double limY = 1.05 * Math.abs(maxY - minY);
		double limZ = 50;
		double oX = 1.05 * maxX - limX / 2;
		double oY = 1.05 * maxX - limY / 2;
		double oZ = 0.0;
		
		System.out.println("limX: " + limX + " limY: " + limY);
		System.out.println("maxX: " + maxX + " maxY: " + maxY);
		System.out.println("minX: " + minX + " minY:" + minY);
		System.out.println("ox: " + oX + " oy: " + oY);
		
		this.view.getViewStateJOGL().setLimits(oX, oY, oZ, limX, limY, limZ);
		this.view.getViewStateJOGL().setLimitsHasChanged(true);
		
		
	}
	
	/**
	 * Calculates the maxX. 
	 * @param pointList the points list.
	 * @return maxX the maximum x.
	 */
	public double calculeMaxX(ArrayList<IPoint3d> pointList) {
		double maxX = pointList.get(0).getX();
		for (int i = 0; i < pointList.size(); i++) {

			if (pointList.get(i).getX() >= maxX) {

				maxX = pointList.get(i).getX();

			} //end of if
		} // end of for
		System.out.println("maxX:" + maxX);
		return maxX;
	} // end of cauculeMaxX
	
	/**
	 * Calculates the maxY. 
	 * @param pointList the points list.
	 * @return maxY the maximum y.
	 */
	public double calculeMaxY(ArrayList<IPoint3d> pointList) {
		double maxY = pointList.get(0).getY();
		for (int i = 0; i < pointList.size(); i++) {

			if (pointList.get(i).getY() >= maxY) {

				maxY = pointList.get(i).getY();

			} //end of if
		} // end of for
		System.out.println("maxY:" + maxY);
		return maxY;
	} // end of cauculeMaxY
	
	/**
	 * Calculates the minX. 
	 * @param pointList the points list.
	 * @return minX the minimum x.
	 */
	public double calculeMinX(ArrayList<IPoint3d> pointList) {
		double minX = pointList.get(0).getX();
		for (int i = 0; i < pointList.size(); i++) {

			if (pointList.get(i).getX() <= minX) {

				minX = pointList.get(i).getX();

			} //end of if
		} // end of for
		System.out.println("minX:" + minX);
		return minX;
	} // end of cauculeMinX
	
	/**
	 * Calculates the minY. 
	 * @param pointList the points list.
	 * @return minY the minimum y.
	 */
	public double calculeMinY(ArrayList<IPoint3d> pointList) {
		double minY = pointList.get(0).getY();
		for (int i = 0; i < pointList.size(); i++) {

			if (pointList.get(i).getY() <= minY) {

				minY = pointList.get(i).getY();

			} //end of if
		} // end of for
		System.out.println("minY:" + minY);
		return minY;
	} // end of cauculeMinY

	public synchronized Rectangle2D.Double findMinMax() {

		return null;
	}

	/** {@inheritDoc} */
	@Override
	public Object get(Point2D arg0) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public ArrayList getSelection() {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public boolean isSelected() {
		// TODO Auto-generated method stub
		return false;
	}

	/** {@inheritDoc} */
	@Override
	public Point pick(Point arg0) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public void remove(Object arg0) {
		// TODO Auto-generated method stub

	}

	/** {@inheritDoc} */
	@Override
	public void removeAll() {
		Iterator<Composable> it = this.getComposers().iterator();
		while (it.hasNext()) {
			Composable composable = it.next();
			composable.removeAll();
		}

	}

	/** {@inheritDoc} */
	@Override
	public List removeSelection() {
		// TODO Auto-generated method stub
		return null;
	}

	public void select(Point2D p) {

	}

	/** {@inheritDoc} */
	@Override
	public void selectAll() {
		// TODO Auto-generated method stub

	}

	/** {@inheritDoc} */
	@Override
	public void setView(IViewJOGL view) {
		this.view = (CrossSectionView) view;
	}

	/**
	 * @return the crossSection
	 */
	public CrossSectionGeometricModel getCrossSection() {
		return model;
	}

	/**
	 * @param model the crossSection to set
	 */
	public void setCrossSection(CrossSectionGeometricModel model) {
		this.model = model;
	}

	/**
	 * @return the drawable
	 */
	public GLAutoDrawable getDrawable() {
		return drawable;
	}

	/**
	 * @param drawable the drawable to set
	 */
	public void setDrawable(GLAutoDrawable drawable) {
		this.drawable = drawable;
	}

	@Override
	public Vertex computeBarycenter() {
		// TODO Auto-generated method stub
		return null;
	}



	/**
	 * @return the crossSectionComposer
	 */
	public CrossSectionComposer getCrossSectionComposer() {
		return crossSectionComposer;
	}

	/**
	 * @param crossSectionComposer the crossSectionComposer to set
	 */
	public void setCrossSectionComposer(CrossSectionComposer crossSectionComposer) {
		this.crossSectionComposer = crossSectionComposer;
	}

	/**
	 * @return the selectedCrossSectionList
	 */
	public ArrayList<CrossSectionGeometricModel> getSelectedCrossSectionList() {
		return selectedCrossSectionList;
	}

	/**
	 * @param selectedCrossSectionList the selectedCrossSectionList to set
	 */
	public void setSelectedCrossSectionList(ArrayList<CrossSectionGeometricModel> selectedCrossSectionList) {
		this.selectedCrossSectionList = selectedCrossSectionList;
	}

	/**
	 * @return the edgesComposer
	 */
	public EdgesComposerCS getEdgesComposer() {
		return edgesComposer;
	}

	/**
	 * @param edgesComposer the edgesComposer to set
	 */
	public void setEdgesComposer(EdgesComposerCS edgesComposer) {
		this.edgesComposer = edgesComposer;
	}

	/**
	 * @return the selectedEdgesList
	 */
	public ArrayList<Edge> getSelectedEdgesList() {
		return selectedEdgesList;
	}

	/**
	 * @param selectedEdgesList the selectedEdgesList to set
	 */
	public void setSelectedEdgesList(ArrayList<Edge> selectedEdgesList) {
		this.selectedEdgesList = selectedEdgesList;
	}

	/**
	 * @return the selectedFacesList
	 */
	public ArrayList<Face> getSelectedFacesList() {
		return selectedFacesList;
	}

	/**
	 * @param selectedFacesList the selectedFacesList to set
	 */
	public void setSelectedFacesList(ArrayList<Face> selectedFacesList) {
		this.selectedFacesList = selectedFacesList;
	}

	/**
	 * @return the selectedVerticesList
	 */
	public ArrayList<Vertex> getSelectedVerticesList() {
		return selectedVerticesList;
	}

	/**
	 * @param selectedVerticesList the selectedVerticesList to set
	 */
	public void setSelectedVerticesList(ArrayList<Vertex> selectedVerticesList) {
		this.selectedVerticesList = selectedVerticesList;
	}

	/**
	 * @return the facesComposer
	 */
	public FacesComposerCS getFacesComposer() {
		return facesComposer;
	}

	/**
	 * @param facesComposer the facesComposer to set
	 */
	public void setFacesComposer(FacesComposerCS facesComposer) {
		this.facesComposer = facesComposer;
	}

	/**
	 * @return the verticesComposer
	 */
	public VertexComposerCS getVertexComposer() {
		return verticesComposer;
	}

	/**
	 * @param verticesComposer the verticesComposer to set
	 */
	public void setVertexComposer(VertexComposerCS verticesComposer) {
		this.verticesComposer = verticesComposer;
	}

	/**
	 * @return the showAxis
	 */
	public boolean isShowAxis() {
		return showAxis;
	}

	/**
	 * @param showAxis the showAxis to set
	 */
	public void setShowAxis(boolean showAxis) {
		this.showAxis = showAxis;
	}

	/**
	 * @return the alreadyHasCS
	 */
	public boolean isAlreadyHasCS() {
		return alreadyHasCS;
	}

	/**
	 * @param alreadyHasCS the alreadyHasCS to set
	 */
	public void setAlreadyHasCS(boolean alreadyHasCS) {
		this.alreadyHasCS = alreadyHasCS;
	}
	

}
