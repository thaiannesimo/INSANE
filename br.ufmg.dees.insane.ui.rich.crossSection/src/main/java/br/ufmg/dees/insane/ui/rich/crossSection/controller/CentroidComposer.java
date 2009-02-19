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
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;

import javax.media.opengl.GL;
import javax.media.opengl.GLAutoDrawable;

import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.drawJOGL.PointDraw;
import br.ufmg.dees.insane.drawingAreaJOGL.controller.Composable;
import br.ufmg.dees.insane.drawingAreaJOGL.controller.ControllerJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.DrawingAreaJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.ui.rich.crossSection.model.CrossSectionGeometricModel;
import br.ufmg.dees.insane.ui.rich.crossSection.model.DiscreteCrossSectionModel;
import br.ufmg.dees.insane.ui.rich.crossSection.view.CentroidVisualizable;
import br.ufmg.dees.insane.ui.rich.crossSection.view.CrossSectionViewState;
import br.ufmg.dees.insane.ui.rich.crossSection.view.DiscreteCrossSectionViewState;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import com.sun.opengl.util.GLUT;

/**
 * This class composes a centroid.
 * @author Cordeiro, Debora
 * @since 17 out 2008
 */
public class CentroidComposer implements Composable {
	private int control;
	private CrossSectionGeometricModel crossSection;
	private DiscreteCrossSectionModel discreteCrossSection;
	private DrawingAreaJOGL 		da;
	private IViewJOGL 			    view;
	private ControllerJOGL	        controller;
	private CentroidVisualizable 	visualizable;
	private ArrayList<PointDraw> 	vertexList;
	private GLUT 					glut = new GLUT();
	public static final String		CENTROID_COMPOSER	= "CENTROID_COMPOSER";
	
	// ****************************************************************************
	
	/**
	 * This is the default constructor.
	 * @param view the view
	 * @param crossSection the crossSection
	 */
	public CentroidComposer(IViewJOGL view, CrossSectionGeometricModel crossSection) {
		this.view = view;
		this.visualizable = ((CrossSectionViewState) view.getViewStateJOGL()).getCentroidVisualizable();
		this.da = (DrawingAreaJOGL) ((IViewJOGL) this.view).getDrawingAreaJOGL();
		this.controller = ((IViewJOGL) this.view).getControllerJOGL();
		this.crossSection = crossSection;
		this.control = 1;
		visualizable.setSelectable(false);
	}
	
	/**
	 * This is the default constructor.
	 * @param view the view
	 * @param discreteCrossSection the discreteCrossSection
	 */
	public CentroidComposer(IViewJOGL view, DiscreteCrossSectionModel discreteCrossSection) {
		this.view = view;
		this.visualizable = ((DiscreteCrossSectionViewState) view.getViewStateJOGL()).getCentroidVisualizable();
		this.da = (DrawingAreaJOGL) ((IViewJOGL) this.view).getDrawingAreaJOGL();
		this.controller = ((IViewJOGL) this.view).getControllerJOGL();
		this.discreteCrossSection = discreteCrossSection;
		this.control = 2;
		visualizable.setSelectable(false);
	}
	
	
	// ****************************************************************************
	
	/** {@inheritDoc} */
	public void compose() {
		
	}

	// ****************************************************************************
	
	/** {@inheritDoc} */
	public boolean contains(IPoint3d arg0) {
		// TODO Auto-generated method stub
		return false;
	}

	// ****************************************************************************
	
	/** {@inheritDoc} */
	public String getLabel() {
		
		return CENTROID_COMPOSER;
	}

	// ****************************************************************************
	
	/** {@inheritDoc} */
	public void select(Point p) {
		
	}

	// ****************************************************************************
	
	/** {@inheritDoc} */
	public void selectAll() {
		
	}

	// ****************************************************************************
	
	/** {@inheritDoc} */
	public void display(GLAutoDrawable drawable) {
		GL gl = drawable.getGL();
		
		//getting delta value
		IPoint3d aux = new IPoint3d(0.0, 0.0, 0.0);
		Point auxView = this.view.getDrawingAreaJOGL().getViewPoint(aux);
		Point auxView2 = new Point(auxView.x + 10, auxView.y + 10);
		IPoint3d aux2 = new IPoint3d(this.view.getDrawingAreaJOGL().getWorldPoint(auxView2));
		double delta = aux2.distance(aux);
		NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.UK);
		numberFormat.setMaximumFractionDigits(3);
		
		if (control == 1) {
			if (crossSection.getCentroid() != null) {
						
					gl.glBegin(GL.GL_POINTS);
					gl.glColor3d(18, 240, 230);
					gl.glVertex3d(crossSection.getCentroid().getX(), crossSection.getCentroid().getY(), crossSection.getCentroid().getZ());
					gl.glEnd();
				    gl.glFlush();
				    
				    gl.glRasterPos3f((float) (crossSection.getCentroid().getX() + delta), (float) (crossSection.getCentroid().getY() + delta), (float) crossSection.getCentroid().getZ());
					glut.glutBitmapString(GLUT.BITMAP_HELVETICA_10, "" + "(" + numberFormat.format(crossSection.getCentroid().getY()) + ", " + numberFormat.format(crossSection.getCentroid().getX()) + ", " + numberFormat.format(crossSection.getCentroid().getZ()) + ")");
			}
		}
		
		if (control == 2) {
			if (discreteCrossSection.getCentroid() != null) {
					gl.glColor3d(18, 240, 230);	
					gl.glBegin(GL.GL_POINTS);
					gl.glVertex3d(discreteCrossSection.getCentroid().getX(), discreteCrossSection.getCentroid().getY(), discreteCrossSection.getCentroid().getZ());
					gl.glEnd();
				    gl.glFlush();
				    
				    gl.glRasterPos3f((float) (discreteCrossSection.getCentroid().getX() + delta), (float) (discreteCrossSection.getCentroid().getY() + delta), (float) discreteCrossSection.getCentroid().getZ());
					glut.glutBitmapString(GLUT.BITMAP_HELVETICA_10, "" + "(" + numberFormat.format(discreteCrossSection.getCentroid().getX()) + ", " + numberFormat.format(discreteCrossSection.getCentroid().getY()) + ", " + numberFormat.format(discreteCrossSection.getCentroid().getZ()) + ")");
			}
		}
		
	}

	// ****************************************************************************
	
	/** {@inheritDoc} */
	public boolean isOn() {
		return true;
	}

	// ****************************************************************************
	
	/** {@inheritDoc} */
	public void setIsOn(boolean arg0) {
		// TODO Auto-generated method stub
		
	}

	// ****************************************************************************
	
	/** {@inheritDoc} */
	public void unSelectAll() {
		// TODO Auto-generated method stub
		
	}

	// ****************************************************************************
	
	/** {@inheritDoc} */
	public Visualizable getVisualizable() {
		return visualizable;
	}

	// ****************************************************************************
	
	/** {@inheritDoc} */
	public void setVisualizable(Visualizable arg0) {
		
		
	}

	
	
	

	// ****************************************************************************
	
	/** {@inheritDoc} */
	public void deSelectAll() {
		controller.getSelectedVerticesList().clear();
		da.recompose();
	}

	// ****************************************************************************
	
	/**
	 * Return the vertexList.
	 * @return the vertexList
	 */
	public ArrayList<PointDraw> getVertexList() {
		return vertexList;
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

	public void removeAll() {
		vertexList = new ArrayList<PointDraw>();
		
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

	/**
	 * @return the discreteCrossSectionModel
	 */
	public DiscreteCrossSectionModel getDiscreteCrossSection() {
		return discreteCrossSection;
	}

	/**
	 * @param discreteCrossSection the discreteCrossSectionModel to set
	 */
	public void setDiscreteCrossSectionModel(DiscreteCrossSectionModel discreteCrossSection) {
		this.discreteCrossSection = discreteCrossSection;
	}
	

}
