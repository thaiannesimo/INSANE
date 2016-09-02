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

import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.ui.rich.postp.view.MeshTriangleVisualizable;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import com.jogamp.opengl.GLAutoDrawable;

import java.awt.Point;
import java.util.ArrayList;
import java.util.LinkedList;

/**
 * The class compose the contours of elements results.
 * 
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
   * 
   * @param view The view.
   * @param modelFemMesh The model mesh.
   * @param modelDegenerationMesh the degeneration mesh.
   */
  public MeshTriangleComposer(IView view, HalfEdgeDataStructure modelFemMesh,
      HalfEdgeDataStructure modelDegenerationMesh) {
    this.view = view;
    // this.meshTriangleVisualizable = ((PostpViewStateJOGL)
    // view.getViewStateJOGL()).getMeshTriangleVisualizable();
  }

  /** {@inheritDoc} */
  public void compose() {

  }

  /** {@inheritDoc} */
  public void display(GLAutoDrawable drawable) {
    if (!this.view.getViewState().isInAction()) {
      drawTriangulation(drawable);
    }
  }

  /**
   * The method draws the triangulation.
   * 
   * @param drawable The java drawable.
   */
  private synchronized void drawTriangulation(GLAutoDrawable drawable) {
    LinkedList<Face> tfaces = new LinkedList<Face>();
    LinkedList<Vertex> verticesList = new LinkedList<Vertex>();
    // Drawing the faces
    ArrayList<IPoint3d> facePoints = new ArrayList<IPoint3d>();
    int cont = 0;
    for (int i = 0; i < trianglesHalfEdgesList.size(); i++) {
      HalfEdgeDataStructure triangulation = trianglesHalfEdgesList.get(i);
      tfaces = triangulation.getFacesList();
      for (int k = 0; k < tfaces.size(); k++) {
        verticesList = new LinkedList<Vertex>();
        verticesList = triangulation.getVertices(tfaces.get(k));
        facePoints = new ArrayList<IPoint3d>();
        for (int j = 0; j < verticesList.size(); j++) {
          facePoints.add(verticesList.get(j).getCoords());
        }
        // FaceDraw face = new FaceDraw(facePoints, this.view, tfaces.get(k));
        // face.setFillType((byte) 1);
        // face.setFillOn(false);
        // face.setBoundaryOn(true);
        // g.setStroke(new BasicStroke((float) 2.0, BasicStroke.CAP_ROUND,
        // BasicStroke.JOIN_ROUND));
        // face.draw(g);
        cont++;
        if (cont == 36) {
          cont = 0;
        }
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

  /**
   * The method return the getTrianglesHalfEdgesList.
   * 
   * @return the trianglesHalfEdgesList
   */
  public LinkedList<HalfEdgeDataStructure> getTrianglesHalfEdgesList() {
    return trianglesHalfEdgesList;
  }

  /**
   * The method sets the LinkedList.
   * 
   * @param trianglesHalfEdgesList the trianglesHalfEdgesList to set
   */
  public void setTrianglesHalfEdgesList(LinkedList<HalfEdgeDataStructure> trianglesHalfEdgesList) {
    this.trianglesHalfEdgesList = trianglesHalfEdgesList;
  }

  /** {@inheritDoc} */
  public boolean isOn() {
    return false;
  }

  /** {@inheritDoc} */
  public void setIsOn(boolean isOn) {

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

  }

}
