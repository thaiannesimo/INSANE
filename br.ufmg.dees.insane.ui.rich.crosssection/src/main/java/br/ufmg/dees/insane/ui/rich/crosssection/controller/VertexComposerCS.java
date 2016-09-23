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

package br.ufmg.dees.insane.ui.rich.crosssection.controller;

import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.draw.PointDraw;
import br.ufmg.dees.insane.commons.view.jogl.DrawingArea;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.commons.visualizable.VertexVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.ui.rich.crosssection.model.CrossSectionGeometricModel;
import br.ufmg.dees.insane.ui.rich.crosssection.view.CrossSectionViewState;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import com.jogamp.opengl.GL2;
import com.jogamp.opengl.GLAutoDrawable;
import com.jogamp.opengl.util.gl2.GLUT;

import java.awt.Point;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Locale;

/**
 * This class composes a vertex.
 * 
 * @author Vilela, Carlos & Cordeiro, Debora
 * @since 17 out 2008
 */
public class VertexComposerCS implements Composable {

  private CrossSectionGeometricModel crossSection;
  private DrawingArea da;
  private IView view;
  private CrossSectionController controller;
  private VertexVisualizable vertexVisualizable;
  private ArrayList<PointDraw> vertexList;
  private LinkedList<Vertex> vList;
  private GLUT glut = new GLUT();
  public static final String VERTEX_COMPOSER = "VERTEX_COMPOSER";

  // ****************************************************************************

  /**
   * This is the default constructor.
   * 
   * @param view the view
   * @param crossSection the crossSection
   */
  public VertexComposerCS(IView view, CrossSectionGeometricModel crossSection) {
    this.view = view;
    this.vertexVisualizable = ((CrossSectionViewState) view.getViewState()).getVertexVisualizable();
    this.da = (DrawingArea) ((IView) this.view).getDrawingArea();
    this.controller = (CrossSectionController) ((IView) this.view).getController();
    this.crossSection = crossSection;
    vertexVisualizable.setSelectable(true);
  }

  // ****************************************************************************

  /** {@inheritDoc} */
  public void compose() {
    controller.setCrossSection(crossSection);
    vertexList = new ArrayList<PointDraw>();
    vList = this.crossSection.getDataStructure().getVerticesList();

    for (int i = 0; i < vList.size(); i++) {
      if (!vertexVisualizable.getInvisibleList().contains(vList.get(i))) {
        IPoint3d coords = vList.get(i).getCoords();
        PointDraw pD = new PointDraw(coords, this.view, vList.get(i));
        vertexList.add(pD);
      }
    }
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

    return VERTEX_COMPOSER;
  }

  // ****************************************************************************

  /** {@inheritDoc} */
  public void select(Point p) {
    if (vertexVisualizable.isSelectable()) {

      for (int i = 0; i < vertexList.size(); i++) {
        PointDraw draw = vertexList.get(i);
        if (draw.contains(p)
            & !controller.getSelectedVerticesList().contains((Vertex) draw.getRepresents())) {
          controller.getSelectedVerticesList().add((Vertex) draw.getRepresents());
        } // end of "if"
      } // end of "for"
      da.recompose();
    } // end of "if"
  }

  /** {@inheritDoc} */
  public void select(IPoint3d p) {
    if (vertexVisualizable.isSelectable()) {

      for (int i = 0; i < vertexList.size(); i++) {
        PointDraw draw = vertexList.get(i);
        if (draw.contains(p)
            & !controller.getSelectedVerticesList().contains((Vertex) draw.getRepresents())) {
          controller.getSelectedVerticesList().add((Vertex) draw.getRepresents());
        } // end of "if"
      } // end of "for"
      da.recompose();
    } // end of "if"

  }

  /** {@inheritDoc} */
  public void selectAll() {

    for (int i = 0; i < vertexList.size(); i++) {
      PointDraw draw = vertexList.get(i);
      if (!controller.getSelectedVerticesList().contains((Vertex) draw.getRepresents())) {
        controller.getSelectedVerticesList().add((Vertex) draw.getRepresents());
      }
    }
    da.recompose();

  }

  // ****************************************************************************

  /** {@inheritDoc} */
  public void display(GLAutoDrawable drawable) {
    GL2 gl = drawable.getGL().getGL2();

    // getting delta value
    IPoint3d aux = new IPoint3d(0.0, 0.0, 0.0);
    Point auxView = da.getViewUnity(aux);
    Point auxView2 = new Point(auxView.x + 10, auxView.y + 10);
    IPoint3d aux2 = new IPoint3d(da.getWorldUnity(auxView2));
    double delta = aux.distance(aux2);

    for (int i = 0; i < vertexList.size(); i++) {
      PointDraw pD = vertexList.get(i);
      Vertex v = (Vertex) pD.getRepresents();

      if (controller.getSelectedVerticesList().contains(v)) {
        pD.setSelected(true);
        pD.setColor(view.getViewState().getSelectionVisualizable().getVertexSelectedColor());
      } else if (vertexVisualizable.isCtrlPtsOn()) {
        if (v.isCtrlVertex() && this.crossSection.getDataStructure().getEdges(v).isEmpty()) {
          pD.setSize(1);
          pD.setColor(vertexVisualizable.getCtrlPtsColor());
        } else {
          pD.setColor(vertexVisualizable.getColor());
        }
      } else if (!vertexVisualizable.isCtrlPtsOn()) {
        if (v.isCtrlVertex() && this.crossSection.getDataStructure().getEdges(v).isEmpty()) {
          vertexList.remove(pD);
        } else {
          pD.setColor(vertexVisualizable.getColor());
        }
      }

      pD.draw(gl);

      if (this.getVisualizable().isLabelOn()) {

        gl.glRasterPos3f((float) (vertexList.get(i).getPoint().getX() - delta),
            (float) (vertexList.get(i).getPoint().getY() - delta),
            (float) (vertexList.get(i).getPoint().getZ()));
        glut.glutBitmapString(GLUT.BITMAP_HELVETICA_10,
            ((Vertex) vertexList.get(i).getRepresents()).getId());
      }

      if (((VertexVisualizable) this.getVisualizable()).isCoordsOn()) {
        float x = (float) (v.getCoords().getX());
        float y = (float) (v.getCoords().getY());
        float z = (float) (v.getCoords().getZ());

        NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.UK);
        numberFormat.setMaximumFractionDigits(3);

        gl.glRasterPos3f((float) (x + delta), (float) (y + delta), (float) z);
        glut.glutBitmapString(GLUT.BITMAP_HELVETICA_10, "" + "(" + numberFormat.format(x) + ", "
            + numberFormat.format(y) + ", " + numberFormat.format(z) + ")");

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
    return vertexVisualizable;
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
   * 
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

  /** {@inheritDoc} */
  public void removeAll() {
    vertexList = new ArrayList<PointDraw>();

  }

  /**
   * Sets the crossSection's data structure.
   * 
   * @param dataStructure the {@link HalfEdgeDataStructure}
   */
  public void setDataStructure(HalfEdgeDataStructure dataStructure) {
    this.crossSection.setDataStructure(dataStructure);

  }

  /**
   * Gets the crossSection's data structure.
   * 
   * @return this.crossSection.getDataStructure()
   */
  public HalfEdgeDataStructure getDataStructure() {
    return this.crossSection.getDataStructure();
  }

  /**
   * @param vertexList the vertexList to set
   */
  public void setVertexList(ArrayList<PointDraw> vertexList) {
    this.vertexList = vertexList;
  }

}
