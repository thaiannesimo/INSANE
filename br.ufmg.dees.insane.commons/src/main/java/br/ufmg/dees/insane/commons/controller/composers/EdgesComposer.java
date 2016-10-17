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
import br.ufmg.dees.insane.commons.draw.LineDraw;
import br.ufmg.dees.insane.commons.draw.XMarkDraw;
import br.ufmg.dees.insane.commons.view.jogl.DrawingArea;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.commons.view.jogl.ViewState;
import br.ufmg.dees.insane.commons.visualizable.EdgeVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Group;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.CubicCurve;
import br.ufmg.dees.insane.util.geometry.Curve;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.L3Curve;
import br.ufmg.dees.insane.util.geometry.L4Curve;
import br.ufmg.dees.insane.util.geometry.LinearCurve;
import br.ufmg.dees.insane.util.geometry.QuadraticCurve;

import com.jogamp.opengl.GL2;
import com.jogamp.opengl.GLAutoDrawable;
import com.jogamp.opengl.util.gl2.GLUT;

import java.awt.Point;
import java.util.ArrayList;
import java.util.LinkedList;

/**
 * This class composes an edge.
 * 
 * @author Vilela, Carlos Henrique Belem
 * @since 17 out 2008
 */
public class EdgesComposer implements Composable {

  public static final String EDGES_COMPOSER = "EDGES_COMPOSER";
  private HalfEdgeDataStructure dataStructure;
  private DrawingArea da;
  private IView view;
  private Controller controller;
  private EdgeVisualizable edgeVisualizable;
  private ArrayList<LineDraw> edgesList;
  private ArrayList<XMarkDraw> verticesList;
  private LinkedList<Edge> eList;
  private GLUT glut = new GLUT();

  /**
   * @param view the view
   * @param dataStructure the data structure
   */
  public EdgesComposer(IView view, HalfEdgeDataStructure dataStructure) {
    this.view = view;
    this.edgeVisualizable = ((ViewState) view.getViewState()).getEdgeVisualizable();
    this.da = (DrawingArea) ((IView) this.view).getDrawingArea();
    this.controller = (Controller) ((IView) this.view).getController();
    this.dataStructure = dataStructure;
  }

  /** {@inheritDoc} */
  public void compose() {

    edgesList = new ArrayList<LineDraw>();
    verticesList = new ArrayList<XMarkDraw>();
    eList = this.dataStructure.getEdgesList();

    double size = 0;
    if (((EdgeVisualizable) this.getVisualizable()).isMarkOn()) {
      double w = ((IView) this.view).getViewState().getWidth();
      double h = ((IView) this.view).getViewState().getHeight();
      double d;
      if (w > h) {
        d = w;
      } else {
        d = h;
      }
      size = d / 200.0;
    }

    for (int i = 0; i < eList.size(); i++) {
      if (!edgeVisualizable.getInvisibleList().contains(eList.get(i))) {
        // defines the type of edge to be composed
        Curve shapeCurve = eList.get(i).getShapeCurve();

        // composes a straight line
        if (shapeCurve == null) {
          IPoint3d coord1 = eList.get(i).getVStart().getCoords();
          IPoint3d coord2 = eList.get(i).getVEnd().getCoords();
          LineDraw lD = new LineDraw(coord1, coord2, this.view, eList.get(i));
          edgesList.add(lD);
          shapeCurve = new LinearCurve(coord1, coord2);

          // composes a circle
        } else if (shapeCurve instanceof Circle) {
          Circle auxCurve = (Circle) shapeCurve;
          int np = auxCurve.getAuxiliarPoints().length;
          for (int a = 0; a < (np - 1); a++) {
            IPoint3d coord1 = auxCurve.getAuxiliarPoints()[a];
            IPoint3d coord2 = auxCurve.getAuxiliarPoints()[a + 1];
            LineDraw lD = new LineDraw(coord1, coord2, this.view, eList.get(i));
            edgesList.add(lD);
          }
          IPoint3d coord1 = auxCurve.getAuxiliarPoints()[0];
          IPoint3d coord2 = auxCurve.getAuxiliarPoints()[np - 1];
          LineDraw lD = new LineDraw(coord1, coord2, this.view, eList.get(i));
          edgesList.add(lD);
          shapeCurve = auxCurve;

          // composes an arc
        } else if (shapeCurve instanceof Arc) {
          Arc auxCurve = (Arc) shapeCurve;
          int np = auxCurve.getAuxiliarPoints().length;
          IPoint3d coordS = auxCurve.getStart();
          IPoint3d coord0 = auxCurve.getAuxiliarPoints()[0];
          LineDraw lDs = new LineDraw(coordS, coord0, this.view, eList.get(i));
          edgesList.add(lDs);
          for (int a = 0; a < (np - 1); a++) {
            IPoint3d coord1 = auxCurve.getAuxiliarPoints()[a];
            IPoint3d coord2 = auxCurve.getAuxiliarPoints()[a + 1];
            LineDraw lD = new LineDraw(coord1, coord2, this.view, eList.get(i));
            edgesList.add(lD);
          }
          IPoint3d coordN = auxCurve.getAuxiliarPoints()[np - 1];
          IPoint3d coordE = auxCurve.getEnd();
          LineDraw lDe = new LineDraw(coordN, coordE, this.view, eList.get(i));
          edgesList.add(lDe);
          shapeCurve = auxCurve;

          // composes a quadratic curve
        } else if (shapeCurve instanceof QuadraticCurve) {
          QuadraticCurve auxCurve = (QuadraticCurve) shapeCurve;
          auxCurve.setNParts(100);
          int np = auxCurve.getDiscrete().length;

          for (int a = 0; a < (np - 1); a++) {
            IPoint3d coord1 = auxCurve.getDiscrete()[a];
            IPoint3d coord2 = auxCurve.getDiscrete()[a + 1];
            LineDraw lD = new LineDraw(coord1, coord2, this.view, eList.get(i));
            edgesList.add(lD);
          }
          shapeCurve = auxCurve;

          // composes a cubic curve
        } else if (shapeCurve instanceof CubicCurve) {
          CubicCurve auxCurve = (CubicCurve) shapeCurve;
          auxCurve.setNParts(100);
          int np = auxCurve.getDiscrete().length;

          for (int a = 0; a < (np - 1); a++) {
            IPoint3d coord1 = auxCurve.getDiscrete()[a];
            IPoint3d coord2 = auxCurve.getDiscrete()[a + 1];
            LineDraw lD = new LineDraw(coord1, coord2, this.view, eList.get(i));
            edgesList.add(lD);
          }
          shapeCurve = auxCurve;

          // composes a l3 curve
        } else if (shapeCurve instanceof L3Curve) {
          L3Curve auxCurve = (L3Curve) shapeCurve;
          auxCurve.setNParts(100);
          int np = auxCurve.getDiscrete().length;

          for (int a = 0; a < (np - 1); a++) {
            IPoint3d coord1 = auxCurve.getDiscrete()[a];
            IPoint3d coord2 = auxCurve.getDiscrete()[a + 1];
            LineDraw lD = new LineDraw(coord1, coord2, this.view, eList.get(i));
            edgesList.add(lD);
          }
          shapeCurve = auxCurve;

          // composes a l4 curve
        } else if (shapeCurve instanceof L4Curve) {
          L4Curve auxCurve = (L4Curve) shapeCurve;
          auxCurve.setNParts(100);
          int np = auxCurve.getDiscrete().length;

          for (int a = 0; a < (np - 1); a++) {
            IPoint3d coord1 = auxCurve.getDiscrete()[a];
            IPoint3d coord2 = auxCurve.getDiscrete()[a + 1];
            LineDraw lD = new LineDraw(coord1, coord2, this.view, eList.get(i));
            edgesList.add(lD);
          }
          shapeCurve = auxCurve;

        } else if (shapeCurve instanceof Group) {
          Group auxCurve = (Group) shapeCurve;
          auxCurve.setNParts(100);
          int np = auxCurve.getDiscrete().length;

          for (int a = 0; a < (np - 1); a++) {
            IPoint3d coord1 = auxCurve.getDiscrete()[a];
            IPoint3d coord2 = auxCurve.getDiscrete()[a + 1];
            LineDraw lD = new LineDraw(coord1, coord2, this.view, eList.get(i));
            edgesList.add(lD);
          }
          shapeCurve = auxCurve;

        } // end of "if/else"

        if (((EdgeVisualizable) this.getVisualizable()).isMarkOn()) {
          int divisions;
          try {
            divisions = (Integer) eList.get(i).getValue("nDivisions");
          } catch (Exception e) {
            // TODO: handle exception
            divisions = 1;
          }
          shapeCurve.setNParts(divisions);
          for (int j = 0; j < shapeCurve.getDiscrete().length; j++) {
            IPoint3d pf = new IPoint3d(shapeCurve.getDiscrete()[j].getX(), shapeCurve.getDiscrete()[j].getY());
            XMarkDraw pD = new XMarkDraw(pf, size);
            verticesList.add(pD);
          }
        }

      } // end of "for i"

    } // end of "if Invisible"

  } // end of "compose"

  /** {@inheritDoc} */
  public void display(GLAutoDrawable drawable) {
    GL2 gl = drawable.getGL().getGL2();
    IPoint3d aux = new IPoint3d(0.0, 0.0, 0.0);
    Point auxView = da.getViewUnity(aux);
    Point auxView2 = new Point(auxView.x + 10, auxView.y + 10);
    IPoint3d aux2 = new IPoint3d(da.getWorldUnity(auxView2));
    double delta = aux2.distance(aux);

    for (int i = 0; i < edgesList.size(); i++) {
      LineDraw lD = edgesList.get(i);
      Edge edge = (Edge) lD.getRepresents();

      if (controller.getSelectedEdgesList().contains(edge)) {
        lD.setSelected(true);
        lD.setColor(view.getViewState().getSelectionVisualizable().getEdgeSelectedColor());
        lD.setWidth(edgeVisualizable.getWidth());
      } else {
        lD.setColor(edgeVisualizable.getColor());
        lD.setWidth(edgeVisualizable.getWidth());
      }

      lD.draw(gl);

      if (this.getVisualizable().isLabelOn()) {
        Curve curve = edge.getShapeCurve();

        if (curve == null) {
          gl.glRasterPos3f((float) (((edgesList.get(i).getPi().getX() + edgesList.get(i).getPf().getX()) / 2) - delta), // REVIS�O:
              // +
              // 0.5
              // -->
              // -
              // delta
              (float) (((edgesList.get(i).getPi().getY() + edgesList.get(i).getPf().getY()) / 2) - delta), // REVIS�O:
              // +
              // 0.5
              // -->
              // -
              // delta
              (float) (((edgesList.get(i).getPi().getZ()) + edgesList.get(i).getPf().getZ()) / 2)); // REVIS�O:
          // +
          // 0.5
          // -->
          try {
            glut.glutBitmapString(edgeVisualizable.getFontOpenGL(), ((Edge) edgesList.get(i).getRepresents()).getId());
          } catch (Exception e) {
            glut.glutBitmapString(GLUT.BITMAP_HELVETICA_12, ((Edge) edgesList.get(i).getRepresents()).getId());
          }
        } else if (curve instanceof Circle) {
          int pos = Math.abs(((Circle) curve).getAuxiliarPoints().length / 2);
          gl.glRasterPos3f((float) (((Circle) curve).getAuxiliarPoints()[pos]).getX(),
              (float) (((Circle) curve).getAuxiliarPoints()[pos]).getY(),
              (float) (((Circle) curve).getAuxiliarPoints()[pos]).getZ());
          try {
            glut.glutBitmapString(edgeVisualizable.getFontOpenGL(), ((Edge) edgesList.get(i).getRepresents()).getId());
          } catch (Exception e) {
            glut.glutBitmapString(GLUT.BITMAP_HELVETICA_12, edge.getId());
          }
        } else if (curve instanceof Arc) {
          int pos = Math.abs(((Arc) curve).getAuxiliarPoints().length / 2);
          gl.glRasterPos3f((float) (((Arc) curve).getAuxiliarPoints()[pos]).getX(),
              (float) (((Arc) curve).getAuxiliarPoints()[pos]).getY(),
              (float) (((Arc) curve).getAuxiliarPoints()[pos]).getZ());
          try {
            glut.glutBitmapString(edgeVisualizable.getFontOpenGL(), ((Edge) edgesList.get(i).getRepresents()).getId());
          } catch (Exception e) {
            glut.glutBitmapString(GLUT.BITMAP_HELVETICA_12, edge.getId());
          }
        } else if (curve instanceof QuadraticCurve) {
          curve.setNParts(100);
          int pos = Math.abs(((QuadraticCurve) curve).getDiscrete().length / 2);
          gl.glRasterPos3f((float) (((QuadraticCurve) curve).getDiscrete()[pos]).getX(),
              (float) (((QuadraticCurve) curve).getDiscrete()[pos]).getY(),
              (float) (((QuadraticCurve) curve).getDiscrete()[pos]).getZ());
          try {
            glut.glutBitmapString(edgeVisualizable.getFontOpenGL(), ((Edge) edgesList.get(i).getRepresents()).getId());
          } catch (Exception e) {
            glut.glutBitmapString(GLUT.BITMAP_HELVETICA_12, edge.getId());
          }
        } else if (curve instanceof CubicCurve) {
          curve.setNParts(100);
          int pos = Math.abs(((CubicCurve) curve).getDiscrete().length / 2);
          gl.glRasterPos3f((float) (((CubicCurve) curve).getDiscrete()[pos]).getX(),
              (float) (((CubicCurve) curve).getDiscrete()[pos]).getY(),
              (float) (((CubicCurve) curve).getDiscrete()[pos]).getZ());
          try {
            glut.glutBitmapString(edgeVisualizable.getFontOpenGL(), ((Edge) edgesList.get(i).getRepresents()).getId());
          } catch (Exception e) {
            glut.glutBitmapString(GLUT.BITMAP_HELVETICA_12, edge.getId());
          }
        } else if (curve instanceof L3Curve) {
          curve.setNParts(100);
          int pos = Math.abs(((L3Curve) curve).getDiscrete().length / 2);
          gl.glRasterPos3f((float) (((L3Curve) curve).getDiscrete()[pos]).getX(),
              (float) (((L3Curve) curve).getDiscrete()[pos]).getY(),
              (float) (((L3Curve) curve).getDiscrete()[pos]).getZ());
          try {
            glut.glutBitmapString(edgeVisualizable.getFontOpenGL(), ((Edge) edgesList.get(i).getRepresents()).getId());
          } catch (Exception e) {
            glut.glutBitmapString(GLUT.BITMAP_HELVETICA_12, edge.getId());
          }
        } else if (curve instanceof L4Curve) {
          curve.setNParts(100);
          int pos = Math.abs(((L4Curve) curve).getDiscrete().length / 2);
          gl.glRasterPos3f((float) (((L4Curve) curve).getDiscrete()[pos]).getX(),
              (float) (((L4Curve) curve).getDiscrete()[pos]).getY(),
              (float) (((L4Curve) curve).getDiscrete()[pos]).getZ());
          try {
            glut.glutBitmapString(edgeVisualizable.getFontOpenGL(), ((Edge) edgesList.get(i).getRepresents()).getId());
          } catch (Exception e) {
            glut.glutBitmapString(GLUT.BITMAP_HELVETICA_12, edge.getId());
          }
        } else if (curve instanceof Group) {
          curve.setNParts(100);
          int pos = Math.abs(((Group) curve).getDiscrete().length / 2);
          gl.glRasterPos3f((float) (((Group) curve).getDiscrete()[pos]).getX(),
              (float) (((Group) curve).getDiscrete()[pos]).getY(), (float) (((Group) curve).getDiscrete()[pos]).getZ());
          try {
            glut.glutBitmapString(edgeVisualizable.getFontOpenGL(), ((Edge) edgesList.get(i).getRepresents()).getId());
          } catch (Exception e) {
            glut.glutBitmapString(GLUT.BITMAP_HELVETICA_12, edge.getId());
          }
        } else {
          gl.glRasterPos3f(
              (float) (((edge.getVStart().getCoords().getX() + edge.getVEnd().getCoords().getX()) / 2) + 0.5),
              (float) (((edge.getVStart().getCoords().getY() + edge.getVEnd().getCoords().getY()) / 2) + 0.5),
              (float) (((edge.getVStart().getCoords().getZ() + edge.getVEnd().getCoords().getZ()) / 2) + 0.5));
          try {
            glut.glutBitmapString(edgeVisualizable.getFontOpenGL(), ((Edge) edgesList.get(i).getRepresents()).getId());
          } catch (Exception e) {
            glut.glutBitmapString(GLUT.BITMAP_HELVETICA_12, edge.getId());
          }
        }
      }

    }

    if (((EdgeVisualizable) this.getVisualizable()).isMarkOn()) {
      for (int i = 0; i < verticesList.size(); i++) {
        XMarkDraw pD = verticesList.get(i);
        pD.draw(gl);
      }
    }

  }

  /** {@inheritDoc} */
  public boolean contains(IPoint3d arg0) {
    // TODO Auto-generated method stub
    return false;
  }

  /** {@inheritDoc} */
  public void select(Point p) {
    if (edgeVisualizable.isSelectable()) {
      for (int i = 0; i < edgesList.size(); i++) {
        LineDraw draw = edgesList.get(i);
        if (draw.contains(p) & !controller.getSelectedEdgesList().contains((Edge) draw.getRepresents())) {
          Edge edge = (Edge) draw.getRepresents();
          controller.getSelectedEdgesList().add(edge);
          if (edge.getValues().containsKey("group")) {
            Group group = (Group) edge.getValue("group");
            for (int j = 0; j < group.getEdgeList().size(); j++) {
              if (!controller.getSelectedEdgesList().contains(group.getEdgeList().get(j))) {
                controller.getSelectedEdgesList().add(group.getEdgeList().get(j));
              }
            }
          }
        } // end of "if"
      } // end of "for"
    } // end of "if"
  }

  /** {@inheritDoc} */
  public void select(IPoint3d p) {
    if (edgeVisualizable.isSelectable()) {
      for (int i = 0; i < edgesList.size(); i++) {
        LineDraw draw = edgesList.get(i);
        if (draw.contains(p) & !controller.getSelectedEdgesList().contains((Edge) draw.getRepresents())) {
          Edge edge = (Edge) draw.getRepresents();
          controller.getSelectedEdgesList().add(edge);
          if (edge.getValues().containsKey("group")) {
            Group group = (Group) edge.getValue("group");
            for (int j = 0; j < group.getEdgeList().size(); j++) {
              if (!controller.getSelectedEdgesList().contains(group.getEdgeList().get(j))) {
                controller.getSelectedEdgesList().add(group.getEdgeList().get(j));
              }
            }
          }
        } else if (draw.contains(p) & controller.getSelectedEdgesList().contains((Edge) draw.getRepresents())) {
          Edge edge = (Edge) draw.getRepresents();
          controller.getSelectedEdgesList().remove(edge);
          if (edge.getValues().containsKey("group")) {
            Group group = (Group) edge.getValue("group");
            for (int j = 0; j < group.getEdgeList().size(); j++) {
              if (controller.getSelectedEdgesList().contains(group.getEdgeList().get(j))) {
                controller.getSelectedEdgesList().remove(group.getEdgeList().get(j));
              }
            }
          }
        }
      } // end of "for"
    } // end of "if"
  }

  /** {@inheritDoc} */
  public void selectAll() {
    if (edgeVisualizable.isSelectable()) {
      for (int i = 0; i < edgesList.size(); i++) {
        LineDraw draw = edgesList.get(i);
        if (!controller.getSelectedEdgesList().contains((Edge) draw.getRepresents())) {
          controller.getSelectedEdgesList().add((Edge) draw.getRepresents());
        }
      } // end of "for"
    } // end of "if"
  }

  /** {@inheritDoc} */
  public String getLabel() {
    return EDGES_COMPOSER;
  }

  /** {@inheritDoc} */
  public boolean isOn() {
    return this.view.getViewState().getEdgeVisualizable().isOn();
  }

  /** {@inheritDoc} */
  public void setIsOn(boolean isOn) {
    this.view.getViewState().getEdgeVisualizable().setIsOn(isOn);
  }

  /** {@inheritDoc} */
  public Visualizable getVisualizable() {
    return edgeVisualizable;
  }

  /** {@inheritDoc} */
  public void setVisualizable(Visualizable arg0) {

  }

  /**
   * @return the data structure
   */
  public HalfEdgeDataStructure getDataStructure() {
    return dataStructure;
  }

  /**
   * @param dataStructure the data structure to set
   */
  public void setDataStructure(HalfEdgeDataStructure dataStructure) {
    this.dataStructure = dataStructure;
  }

  /** {@inheritDoc} */
  public void deSelectAll() {
    controller.setSelectedEdgesList(new ArrayList<Edge>());
  }

  /** {@inheritDoc} */
  public void removeAll() {
    // TODO Auto-generated method stub

  }

  /**
   * Return the edgesList.
   * 
   * @return the edgesList
   */
  public ArrayList<LineDraw> getEdgeList() {
    return edgesList;
  }

}
