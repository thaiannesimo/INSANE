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

import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.draw.LineDraw;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.postp.view.MeshTriangleVisualizable;
import br.ufmg.dees.insane.ui.rich.postp.view.PostpViewState;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * The class compose the contours of elements results.
 * @author Samuel Silva Penna
 * @since September 2007
 */
public class MeshTriangleComposer implements Composable {

	private IView view;
	public static final String CONTOURS_ELMENTS_RESULTS = "CONTOURS_ELMENTS_RESULTS";
	private LinkedList<HalfEdgeDataStructure> trianglesHalfEdgesList = new LinkedList<HalfEdgeDataStructure>();
	private MeshTriangleVisualizable meshTriangleVisualizable;

	/**
	 * The Constructor method for this class.
	 */
	public MeshTriangleComposer() {

	}

	/**
	 * The Constructor method for this class.
	 * @param view The view.
	 * @param modelFemMesh The model mesh.
	 * @param modelDegenerationMesh the degeneration mesh.
	 */
	public MeshTriangleComposer(IView view, HalfEdgeDataStructure modelFemMesh, HalfEdgeDataStructure modelDegenerationMesh) {
		this.view = view;
		this.meshTriangleVisualizable = ((PostpViewState) view.getViewState()).getMeshTriangleVisualizable();
	}

	/** {@inheritDoc} */
	
	public void compose() {

	}
	

	/** {@inheritDoc} */
	
	public void draw(Graphics2D g) {
		if (!this.view.getViewState().isInAction()) {
			drawTriangulation(g);
		}
	}



	/**
	 * The method draws the triangulation.
	 * @param g The java graphics 2D.
	 */
	private synchronized void drawTriangulation(Graphics2D g) {
		long st2  = System.currentTimeMillis();
		LinkedList<Face> tfaces = new LinkedList<Face>();
		LinkedList<Edge> edges = new LinkedList<Edge>();
		LinkedList<Vertex> verticesList = new LinkedList<Vertex>();
		// Drawing the faces
		ArrayList<IPoint3d> facePoints = new ArrayList<IPoint3d>();
		int cont = 0;
		for (int i = 0; i < trianglesHalfEdgesList.size(); i++) {
			HalfEdgeDataStructure triangulation = trianglesHalfEdgesList.get(i);
			edges = triangulation.getEdgesList();
			for (int k = 0; k < edges.size(); k++) {
				Edge ed = edges.get(k);
				LineDraw line = new LineDraw(ed.getVStart().getCoords(), ed.getVEnd().getCoords(), this.view, ed);
				line.setColor(Color.red);
				g.setStroke(new BasicStroke((float) 2.0, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
				line.draw(g);
			}
			
			
			
			//			tfaces = triangulation.getFacesList();
//			for (int k = 0; k < tfaces.size(); k++) {
//				verticesList = new LinkedList<Vertex>();
//				verticesList = triangulation.getVerticesFace(tfaces.get(k));
//				facePoints = new ArrayList<IPoint3d>();
//				for (int j = 0; j < verticesList.size(); j++) {
//					facePoints.add(verticesList.get(j).getCoords());
//				}
//				FaceDraw face = new FaceDraw(facePoints, this.view, tfaces.get(k));
//				face.setFillType((byte) 1);
//				face.setFillOn(false);
//				face.setBoundaryOn(true);
//				g.setStroke(new BasicStroke((float) 2.0, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
//				face.draw(g);
//				cont++;
//				if (cont == 36) {
//					cont = 0;
//				}
//			}
		}
		
		long et2  = System.currentTimeMillis();
		long t2 = et2-st2;
		
		System.out.println(t2);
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
		return MeshTriangleComposer.CONTOURS_ELMENTS_RESULTS;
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
		return meshTriangleVisualizable;
	}

	/** {@inheritDoc} */
	
	public void setVisualizable(Visualizable visualizable) {
		this.meshTriangleVisualizable = (MeshTriangleVisualizable) visualizable;
	}

	/**The method return the getTrianglesHalfEdgesList.
	 * @return the trianglesHalfEdgesList
	 */
	public LinkedList<HalfEdgeDataStructure> getTrianglesHalfEdgesList() {
		return trianglesHalfEdgesList;
	}

	/**The method sets the LinkedList.
	 * @param trianglesHalfEdgesList the trianglesHalfEdgesList to set
	 */
	public void setTrianglesHalfEdgesList(LinkedList<HalfEdgeDataStructure> trianglesHalfEdgesList) {
		this.trianglesHalfEdgesList = trianglesHalfEdgesList;
	}

}
