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

package br.ufmg.dees.insane.commons.controller.composers;

import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.controller.Controller;
import br.ufmg.dees.insane.commons.draw.PointDraw;
import br.ufmg.dees.insane.commons.view.jogl.DrawingArea;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.commons.view.jogl.ViewState;
import br.ufmg.dees.insane.commons.visualizable.VertexVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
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
 * @author Vilela, Carlos Henrique Belem
 * @since 17 out 2008
 */
public class VertexComposer implements Composable {

  public static final String VERTEX_COMPOSER = "VERTEX_COMPOSER";
  private HalfEdgeDataStructure dataStructure;
  private DrawingArea da;
  private IView view;
  private Controller controller;
  private VertexVisualizable vertexVisualizable;
  private ArrayList<PointDraw> vertexList;
  private LinkedList<Vertex> vList;
  private GLUT glut = new GLUT();

  /**
   * This is the default constructor.
   * 
   * @param view the view
   * @param dataStructure the Data Structure
   */
  public VertexComposer(IView view, HalfEdgeDataStructure dataStructure) {
    this.view = view;
    this.vertexVisualizable = ((ViewState) view.getViewState()).getVertexVisualizable();
    this.da = (DrawingArea) ((IView) this.view).getDrawingArea();
    this.controller = (Controller) ((IView) this.view).getController();
    this.dataStructure = dataStructure;
  }

  @Override
  public void compose() {
    vertexList = new ArrayList<PointDraw>();
    vList = this.dataStructure.getVerticesList();
    for (int i = 0; i < vList.size(); i++) {
      if (!vertexVisualizable.getInvisibleList().contains(vList.get(i))) {
        if (vList.get(i).isCtrlVertex()) {
          if (vertexVisualizable.isCtrlPtsOn()) {
            IPoint3d coords = vList.get(i).getCoords();
            PointDraw pD = new PointDraw(coords, this.view, vList.get(i));
            vertexList.add(pD);
          }
        } else {
          IPoint3d coords = vList.get(i).getCoords();
          PointDraw pD = new PointDraw(coords, this.view, vList.get(i));
          vertexList.add(pD);
        }
      }
    }
  }

  @Override
  public void display(GLAutoDrawable drawable) {
    if (!(this.view.getViewState().isInAction())) {
      IPoint3d aux = new IPoint3d(0.0, 0.0, 0.0);
      Point auxView = da.getViewUnity(aux);
      Point auxView2 = new Point(auxView.x + 10, auxView.y + 10);
      IPoint3d aux2 = new IPoint3d(da.getWorldUnity(auxView2));
      double delta = aux2.distance(aux);

      GL2 gl = drawable.getGL().getGL2();

      for (int i = 0; i < vertexList.size(); i++) {
        PointDraw pD = vertexList.get(i);
        Vertex v = (Vertex) pD.getRepresents();
        if (controller.getSelectedVerticesList().contains(v)) {
          pD.setSelected(true);
          pD.setColor(view.getViewState().getSelectionVisualizable().getVertexSelectedColor());
        } else if (vertexVisualizable.isCtrlPtsOn()) {
          if (v.isCtrlVertex() && dataStructure.getEdges(v).isEmpty()) {
            pD.setSize(1);
            pD.setColor(vertexVisualizable.getCtrlPtsColor());
          } else {
            pD.setColor(vertexVisualizable.getColor());
          }
        } else if (!vertexVisualizable.isCtrlPtsOn()) {
          if (v.isCtrlVertex() && dataStructure.getEdges(v).isEmpty()) {
            vertexList.remove(pD);
          } else {
            pD.setColor(vertexVisualizable.getColor());
          }
        }
        pD.draw(gl);
       
        float x = (float) (v.getCoords().getX());
        float y = (float) (v.getCoords().getY());
        float z = (float) (v.getCoords().getZ());
        
        if (this.getVisualizable().isLabelOn() && !((VertexVisualizable) this.getVisualizable()).isCoordsOn()) {
          gl.glRasterPos3f((float) (x - delta),(float) (y - delta), (float) (z));
          glut.glutBitmapString(vertexVisualizable.getFontOpenGl(),((Vertex) vertexList.get(i).getRepresents()).getId());
        }

        if (!this.getVisualizable().isLabelOn() && ((VertexVisualizable) this.getVisualizable()).isCoordsOn()) {
          NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.UK);
          numberFormat.setMaximumFractionDigits(3);
          gl.glRasterPos3f((float) (x - delta),(float) (y - delta), (float) (z));
          glut.glutBitmapString(vertexVisualizable.getFontOpenGl(),
              "" + "(" + numberFormat.format(x) + ", " + numberFormat.format(y) + ", " + numberFormat.format(z) + ")");
        }
        
        if (this.getVisualizable().isLabelOn() && ((VertexVisualizable) this.getVisualizable()).isCoordsOn()) {
          NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.UK);
          numberFormat.setMaximumFractionDigits(3);
          gl.glRasterPos3f((float) (x - delta),(float) (y - delta), (float) (z));
          glut.glutBitmapString(vertexVisualizable.getFontOpenGl(),((Vertex) vertexList.get(i).getRepresents()).getId() +
              "-" + "(" + numberFormat.format(x) + ", " + numberFormat.format(y) + ", " + numberFormat.format(z) + ")");
        }
        
        
        
      }
    }
  }

  @Override
  public boolean contains(IPoint3d arg0) {
    // TODO Auto-generated method stub
    return false;
  }

  @Override
  public void select(Point p) {
    if (vertexVisualizable.isSelectable()) {
      for (int i = 0; i < vertexList.size(); i++) {
        PointDraw draw = vertexList.get(i);
        if (draw.contains(p) & !controller.getSelectedVerticesList().contains((Vertex) draw.getRepresents())) {
          controller.getSelectedVerticesList().add((Vertex) draw.getRepresents());
        } // end of "if"
      } // end of "for"
    } // end of "if"
  }

  @Override
  public void select(IPoint3d p) {
    if (vertexVisualizable.isSelectable()) {
      for (int i = 0; i < vertexList.size(); i++) {
        PointDraw draw = vertexList.get(i);
        if (draw.contains(p) & !controller.getSelectedVerticesList().contains((Vertex) draw.getRepresents())) {
          controller.getSelectedVerticesList().add((Vertex) draw.getRepresents());
        } else if (draw.contains(p) & controller.getSelectedVerticesList().contains((Vertex) draw.getRepresents())) {
          controller.getSelectedVerticesList().remove((Vertex) draw.getRepresents());
        }
      } // end of "for"
    } // end of "if"
  }

  @Override
  public void selectAll() {
    if (vertexVisualizable.isSelectable()) {
      for (int i = 0; i < vertexList.size(); i++) {
        PointDraw draw = vertexList.get(i);
        if (!controller.getSelectedVerticesList().contains((Vertex) draw.getRepresents())) {
          controller.getSelectedVerticesList().add((Vertex) draw.getRepresents());
        }
      }
    }
  }

  @Override
  public String getLabel() {
    return VERTEX_COMPOSER;
  }

  @Override
  public boolean isOn() {
    return this.view.getViewState().getVertexVisualizable().isOn();
  }

  @Override
  public void setIsOn(boolean isOn) {
    this.view.getViewState().getVertexVisualizable().setIsOn(isOn);

  }

  @Override
  public Visualizable getVisualizable() {
    return vertexVisualizable;
  }

  @Override
  public void setVisualizable(Visualizable arg0) {

  }

  /**
   * Returns the Data Structure.
   * @return the Data Structure
   */
  public HalfEdgeDataStructure getDataStructure() {
    return dataStructure;
  }

  /**
   * Sets the Data Structure.
   * @param dataStructure the Data Structure to set
   */
  public void setDataStructure(HalfEdgeDataStructure dataStructure) {
    this.dataStructure = dataStructure;
  }

  @Override
  public void deSelectAll() {
    controller.setSelectedVerticesList(new ArrayList<Vertex>());
  }

  /**
   * Return the vertexList.
   * 
   * @return the vertexList
   */
  public ArrayList<PointDraw> getVertexList() {
    return vertexList;
  }

  @Override
  public void removeAll() {
    // TODO Auto-generated method stub
  }

}