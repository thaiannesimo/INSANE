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

package br.ufmg.dees.insane.ui.rich.attributes.controller;

import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.draw.LineDraw;
import br.ufmg.dees.insane.commons.view.jogl.DrawingArea;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.commons.visualizable.EdgeVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import com.jogamp.opengl.GL2;
import com.jogamp.opengl.GLAutoDrawable;
import com.jogamp.opengl.util.gl2.GLUT;

import java.awt.Point;
import java.util.ArrayList;
import java.util.LinkedList;

/**
 * The elements composer for the mesh model (OpenGL).
 * 
 * @author Vilela, Carlos Henrique Belem
 * @since 28 July 2009
 */
public class EdegesComposer implements Composable {

  private HalfEdgeDataStructure meshModel;
  private DrawingArea da;
  private IView view;
  private AttributesController controller;
  private EdgeVisualizable edgeVisualizable;
  private ArrayList<LineDraw> edgesList;
  private GLUT glut = new GLUT();
  private LinkedList<Edge> eList;
  public static final String ELEMENTS_COMPOSER = "EDGES_COMPOSER";

  /**
   * @param view the view
   * @param meshModel the data structure
   */
  public EdegesComposer(IView view, HalfEdgeDataStructure meshModel) {
    this.view = view;
    this.edgeVisualizable = (view.getViewState()).getEdgeVisualizable();
    this.da = (DrawingArea) ((IView) this.view).getDrawingArea();
    this.controller = (AttributesController) ((IView) this.view).getController();
    this.meshModel = meshModel;
  }

  /** {@inheritDoc} */
  public void compose() {
    edgesList = new ArrayList<LineDraw>();
    eList = this.meshModel.getEdgesList();
    for (int i = 0; i < eList.size(); i++) {
      if (!edgeVisualizable.getInvisibleList().contains(eList.get(i))) {
        // defines the type of edge to be composed
        IPoint3d coord1 = eList.get(i).getVStart().getCoords();
        IPoint3d coord2 = eList.get(i).getVEnd().getCoords();
        LineDraw lD = new LineDraw(coord1, coord2, this.view, eList.get(i));
        edgesList.add(lD);
      } // end of "for i"

    } // end of "if Invisible"

  } // end of "compose"

  /** {@inheritDoc} */
  public boolean contains(IPoint3d arg0) {
    // TODO Auto-generated method stub
    return false;
  }

  /** {@inheritDoc} */
  public String getLabel() {
    return ELEMENTS_COMPOSER;
  }

  /** {@inheritDoc} */
  public void select(Point p) {
    if (edgeVisualizable.isSelectable()) {

      for (int i = 0; i < edgesList.size(); i++) {
        LineDraw draw = edgesList.get(i);

        if (draw.contains(p)
            & !controller.getSelectedEdgesList().contains((Edge) draw.getRepresents())) {
          controller.getSelectedEdgesList().add((Edge) draw.getRepresents());
        } // end of "if"
      } // end of "for"
      da.recompose();
    } // end of "if"
  }

  /** {@inheritDoc} */
  public void select(IPoint3d p) {
    if (edgeVisualizable.isSelectable()) {

      for (int i = 0; i < edgesList.size(); i++) {
        LineDraw draw = edgesList.get(i);

        if (draw.contains(p)
            & !controller.getSelectedEdgesList().contains((Edge) draw.getRepresents())) {
          controller.getSelectedEdgesList().add((Edge) draw.getRepresents());
        } else if (draw.contains(p)
            & controller.getSelectedEdgesList().contains((Edge) draw.getRepresents())) {
          controller.getSelectedEdgesList().remove((Edge) draw.getRepresents());
        }
      } // end of "for"
      da.recompose();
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
      da.recompose();
    } // end of "if"
  }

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
        gl.glRasterPos3f(
            (float) (((edgesList.get(i).getPi().getX() + edgesList.get(i).getPf().getX()) / 2)
                - delta),
            (float) (((edgesList.get(i).getPi().getY() + edgesList.get(i).getPf().getY()) / 2)
                - delta),
            (float) (((edgesList.get(i).getPi().getZ()) + edgesList.get(i).getPf().getZ()) / 2));
        glut.glutBitmapString(edgeVisualizable.getFontOpenGL(),
            ((Edge) edgesList.get(i).getRepresents()).getId());
      }

      // if (((EdgeVisualizable) this.getVisualizable()).isTemperatureOn()) {
      // DoublePointValues values = null;
      // for (int j = 0; j < combinable.getLoadings().size(); j++) {
      // if
      // (combinable.getLoadings().get(j).getTemperature().containsKey(edge.getId()))
      // {
      // values =
      // combinable.getLoadings().get(j).getTemperature().get(edge.getId());
      // }
      // }
      //
      // if (values != null && values.getDoublePointValue() != null &&
      // !values.getDoublePointValue().isEmpty()) {
      // if (curve == null) {
      // if (values.getDoublePointValue().get(0) != 0.0) {
      // gl.glColor3f(1.0f, 1.0f, 0.0f);
      // gl.glRasterPos3f(
      // (float) (((edgesList.get(i).getPi().getX() +
      // edgesList.get(i).getPf().getX()) / 2) -
      // 0.25f),
      // (float) (((edgesList.get(i).getPi().getY() +
      // edgesList.get(i).getPf().getY()) / 2) +
      // 0.15f),
      // (float) (((edgesList.get(i).getPi().getZ() +
      // edgesList.get(i).getPf().getZ()) / 2)));
      // glut.glutBitmapString(edgeVisualizable.getFontOpenGL(), "TS = " +
      // values.getDoublePointValue().get(0) + "°C");
      // }
      //
      // if (values.getDoublePointValue().get(1) != 0.0) {
      // gl.glColor3f(1.0f, 1.0f, 0.0f);
      // gl.glRasterPos3f(
      // (float) (((edgesList.get(i).getPi().getX() +
      // edgesList.get(i).getPf().getX()) / 2) -
      // 0.25f),
      // (float) (((edgesList.get(i).getPi().getY() +
      // edgesList.get(i).getPf().getY()) / 2) -
      // 0.05f),
      // (float) (((edgesList.get(i).getPi().getZ() +
      // edgesList.get(i).getPf().getZ()) / 2)));
      // glut.glutBitmapString(edgeVisualizable.getFontOpenGL(), "TM = " +
      // values.getDoublePointValue().get(1) + "°C");
      // }
      //
      // if (values.getDoublePointValue().get(2) != 0.0) {
      // gl.glColor3f(1.0f, 1.0f, 0.0f);
      // gl.glRasterPos3f(
      // (float) (((edgesList.get(i).getPi().getX() +
      // edgesList.get(i).getPf().getX()) / 2) -
      // 0.25f),
      // (float) (((edgesList.get(i).getPi().getY() +
      // edgesList.get(i).getPf().getY()) / 2) -
      // 0.25f),
      // (float) (((edgesList.get(i).getPi().getZ() +
      // edgesList.get(i).getPf().getZ()) / 2)));
      // glut.glutBitmapString(edgeVisualizable.getFontOpenGL(), "TI = " +
      // values.getDoublePointValue().get(2) + "°C");
      // }
      // } else if (curve instanceof Circle) {
      // int pos = Math.abs(((Circle) curve).getAuxiliarPoints().length / 2);
      //
      // if (values.getDoublePointValue().get(0) != 0.0) {
      // gl.glColor3f(1.0f, 1.0f, 0.0f);
      // gl.glRasterPos3f(
      // (float) (((Circle) curve).getAuxiliarPoints()[pos]).getX() - 0.25f,
      // (float) (((Circle) curve).getAuxiliarPoints()[pos]).getY() + 0.15f,
      // (float) (((Circle) curve).getAuxiliarPoints()[pos]).getZ());
      // glut.glutBitmapString(edgeVisualizable.getFontOpenGL(), "TS = " +
      // values.getDoublePointValue().get(0) + "°C");
      // }
      //
      // if (values.getDoublePointValue().get(1) != 0.0) {
      // gl.glColor3f(1.0f, 1.0f, 0.0f);
      // gl.glRasterPos3f(
      // (float) (((Circle) curve).getAuxiliarPoints()[pos]).getX() - 0.25f,
      // (float) (((Circle) curve).getAuxiliarPoints()[pos]).getY() - 0.05f,
      // (float) (((Circle) curve).getAuxiliarPoints()[pos]).getZ());
      // glut.glutBitmapString(edgeVisualizable.getFontOpenGL(), "TM = " +
      // values.getDoublePointValue().get(1) + "°C");
      // }
      //
      // if (values.getDoublePointValue().get(2) != 0.0) {
      // gl.glColor3f(1.0f, 1.0f, 0.0f);
      // gl.glRasterPos3f(
      // (float) (((Circle) curve).getAuxiliarPoints()[pos]).getX() - 0.25f,
      // (float) (((Circle) curve).getAuxiliarPoints()[pos]).getY() - 0.25f,
      // (float) (((Circle) curve).getAuxiliarPoints()[pos]).getZ());
      // glut.glutBitmapString(edgeVisualizable.getFontOpenGL(), "TI = " +
      // values.getDoublePointValue().get(2) + "°C");
      // }
      // } else if (curve instanceof Arc) {
      // int pos = Math.abs(((Arc) curve).getAuxiliarPoints().length / 2);
      //
      // if (values.getDoublePointValue().get(0) != 0.0) {
      // gl.glColor3f(1.0f, 1.0f, 0.0f);
      // gl.glRasterPos3f(
      // (float) (((Arc) curve).getAuxiliarPoints()[pos]).getX() - 0.25f,
      // (float) (((Arc) curve).getAuxiliarPoints()[pos]).getY() + 0.15f,
      // (float) (((Arc) curve).getAuxiliarPoints()[pos]).getZ());
      // glut.glutBitmapString(edgeVisualizable.getFontOpenGL(), "TS = " +
      // values.getDoublePointValue().get(0) + "°C");
      // }
      //
      // if (values.getDoublePointValue().get(1) != 0.0) {
      // gl.glColor3f(1.0f, 1.0f, 0.0f);
      // gl.glRasterPos3f(
      // (float) (((Arc) curve).getAuxiliarPoints()[pos]).getX() - 0.25f,
      // (float) (((Arc) curve).getAuxiliarPoints()[pos]).getY() - 0.05f,
      // (float) (((Arc) curve).getAuxiliarPoints()[pos]).getZ());
      // glut.glutBitmapString(edgeVisualizable.getFontOpenGL(), "TM = " +
      // values.getDoublePointValue().get(1) + "°C");
      // }
      //
      // if (values.getDoublePointValue().get(2) != 0.0) {
      // gl.glColor3f(1.0f, 1.0f, 0.0f);
      // gl.glRasterPos3f(
      // (float) (((Arc) curve).getAuxiliarPoints()[pos]).getX() - 0.25f,
      // (float) (((Arc) curve).getAuxiliarPoints()[pos]).getY() - 0.25f,
      // (float) (((Arc) curve).getAuxiliarPoints()[pos]).getZ());
      // glut.glutBitmapString(edgeVisualizable.getFontOpenGL(), "TI = " +
      // values.getDoublePointValue().get(2) + "°C");
      // }
      // } else if (curve instanceof QuadraticCurve) {
      // curve.setNParts(100);
      // int pos = Math.abs(((QuadraticCurve) curve).getDiscrete().length / 2);
      //
      // if (values.getDoublePointValue().get(0) != 0.0) {
      // gl.glColor3f(1.0f, 1.0f, 0.0f);
      // gl.glRasterPos3f(
      // (float) (((QuadraticCurve) curve).getDiscrete()[pos]).getX() - 0.25f,
      // (float) (((QuadraticCurve) curve).getDiscrete()[pos]).getY() + 0.15f,
      // (float) (((QuadraticCurve) curve).getDiscrete()[pos]).getZ());
      // glut.glutBitmapString(edgeVisualizable.getFontOpenGL(), "TS = " +
      // values.getDoublePointValue().get(0) + "°C");
      // }
      //
      // if (values.getDoublePointValue().get(1) != 0.0) {
      // gl.glColor3f(1.0f, 1.0f, 0.0f);
      // gl.glRasterPos3f(
      // (float) (((QuadraticCurve) curve).getDiscrete()[pos]).getX() - 0.25f,
      // (float) (((QuadraticCurve) curve).getDiscrete()[pos]).getY() - 0.05f,
      // (float) (((QuadraticCurve) curve).getDiscrete()[pos]).getZ());
      // glut.glutBitmapString(edgeVisualizable.getFontOpenGL(), "TM = " +
      // values.getDoublePointValue().get(1) + "°C");
      // }
      //
      // if (values.getDoublePointValue().get(2) != 0.0) {
      // gl.glColor3f(1.0f, 1.0f, 0.0f);
      // gl.glRasterPos3f(
      // (float) (((QuadraticCurve) curve).getDiscrete()[pos]).getX() - 0.25f,
      // (float) (((QuadraticCurve) curve).getDiscrete()[pos]).getY() - 0.25f,
      // (float) (((QuadraticCurve) curve).getDiscrete()[pos]).getZ());
      // glut.glutBitmapString(edgeVisualizable.getFontOpenGL(), "TI = " +
      // values.getDoublePointValue().get(2) + "°C");
      // }
      // } else if (curve instanceof CubicCurve) {
      // curve.setNParts(100);
      // int pos = Math.abs(((CubicCurve) curve).getDiscrete().length / 2);
      //
      // if (values.getDoublePointValue().get(0) != 0.0) {
      // gl.glColor3f(1.0f, 1.0f, 0.0f);
      // gl.glRasterPos3f(
      // (float) (((CubicCurve) curve).getDiscrete()[pos]).getX() - 0.25f,
      // (float) (((CubicCurve) curve).getDiscrete()[pos]).getY() + 0.15f,
      // (float) (((CubicCurve) curve).getDiscrete()[pos]).getZ());
      // glut.glutBitmapString(edgeVisualizable.getFontOpenGL(), "TS = " +
      // values.getDoublePointValue().get(0) + "°C");
      // }
      //
      // if (values.getDoublePointValue().get(1) != 0.0) {
      // gl.glColor3f(1.0f, 1.0f, 0.0f);
      // gl.glRasterPos3f(
      // (float) (((CubicCurve) curve).getDiscrete()[pos]).getX() - 0.25f,
      // (float) (((CubicCurve) curve).getDiscrete()[pos]).getY() - 0.05f,
      // (float) (((CubicCurve) curve).getDiscrete()[pos]).getZ());
      // glut.glutBitmapString(edgeVisualizable.getFontOpenGL(), "TM = " +
      // values.getDoublePointValue().get(1) + "°C");
      // }
      //
      // if (values.getDoublePointValue().get(2) != 0.0) {
      // gl.glColor3f(1.0f, 1.0f, 0.0f);
      // gl.glRasterPos3f(
      // (float) (((CubicCurve) curve).getDiscrete()[pos]).getX() - 0.25f,
      // (float) (((CubicCurve) curve).getDiscrete()[pos]).getY() - 0.25f,
      // (float) (((CubicCurve) curve).getDiscrete()[pos]).getZ());
      // glut.glutBitmapString(edgeVisualizable.getFontOpenGL(), "TI = " +
      // values.getDoublePointValue().get(2) + "°C");
      // }
      // } else {
      // if (values.getDoublePointValue().get(0) != 0.0) {
      // gl.glColor3f(1.0f, 1.0f, 0.0f);
      // gl.glRasterPos3f(
      // (float) (((edgesList.get(i).getPi().getX() +
      // edgesList.get(i).getPf().getX()) / 2) -
      // 0.25f),
      // (float) (((edgesList.get(i).getPi().getY() +
      // edgesList.get(i).getPf().getY()) / 2) +
      // 0.15f),
      // (float) (((edgesList.get(i).getPi().getZ() +
      // edgesList.get(i).getPf().getZ()) / 2)));
      // glut.glutBitmapString(edgeVisualizable.getFontOpenGL(), "TS = " +
      // values.getDoublePointValue().get(0) + "°C");
      // }
      //
      // if (values.getDoublePointValue().get(1) != 0.0) {
      // gl.glColor3f(1.0f, 1.0f, 0.0f);
      // gl.glRasterPos3f(
      // (float) (((edgesList.get(i).getPi().getX() +
      // edgesList.get(i).getPf().getX()) / 2) -
      // 0.25f),
      // (float) (((edgesList.get(i).getPi().getY() +
      // edgesList.get(i).getPf().getY()) / 2) -
      // 0.05f),
      // (float) (((edgesList.get(i).getPi().getZ() +
      // edgesList.get(i).getPf().getZ()) / 2)));
      // glut.glutBitmapString(edgeVisualizable.getFontOpenGL(), "TM = " +
      // values.getDoublePointValue().get(1) + "°C");
      // }
      //
      // if (values.getDoublePointValue().get(2) != 0.0) {
      // gl.glColor3f(1.0f, 1.0f, 0.0f);
      // gl.glRasterPos3f(
      // (float) (((edgesList.get(i).getPi().getX() +
      // edgesList.get(i).getPf().getX()) / 2) -
      // 0.25f),
      // (float) (((edgesList.get(i).getPi().getY() +
      // edgesList.get(i).getPf().getY()) / 2) -
      // 0.25f),
      // (float) (((edgesList.get(i).getPi().getZ() +
      // edgesList.get(i).getPf().getZ()) / 2)));
      // glut.glutBitmapString(edgeVisualizable.getFontOpenGL(), "TI = " +
      // values.getDoublePointValue().get(2) + "°C");
      // }
      // } // end of "else/if" block
      // } // end of "if(map != null)"
      //
      // } // end of "if(isTemperatureOn)"

      // if (((EdgeVisualizable) this.getVisualizable()).isCrossSectionOn()) {
      // if (edge.getValues().keySet().toArray().length != 0) {
      //
      // String s = "";
      //
      // for (int j = edge.getValues().keySet().toArray().length - 1; j > -1;
      // j--) {
      // if (((String)
      // edge.getValues().keySet().toArray()[j]).startsWith("DEGENERATION")) {
      // s = (String) edge.getValues().keySet().toArray()[j];
      // }
      // }
      //
      // String crossSectionID = (String) edge.getValue(s);
      //
      // if (crossSectionID != null && !crossSectionID.equals("")) {
      // if (curve == null) {
      // gl.glColor3f(1.0f, 1.0f, 0.0f);
      // gl.glRasterPos3f(
      // (float) (((edgesList.get(i).getPi().getX() +
      // edgesList.get(i).getPf().getX()) / 2) -
      // 0.50f),
      // (float) (((edgesList.get(i).getPi().getY() +
      // edgesList.get(i).getPf().getY()) / 2) -
      // 0.05f),
      // (float) (((edgesList.get(i).getPi().getZ() +
      // edgesList.get(i).getPf().getZ()) / 2) +
      // 0.15f));
      // //glut.glutBitmapString(edgeVisualizable.getFontOpenGL(),
      // crossSectionID);
      // } else if (curve instanceof Circle) {
      // int pos = Math.abs(((Circle) curve).getAuxiliarPoints().length / 2);
      // gl.glColor3f(1.0f, 1.0f, 0.0f);
      // gl.glRasterPos3f(
      // (float) (((Circle) curve).getAuxiliarPoints()[pos]).getX() - 0.50f,
      // (float) (((Circle) curve).getAuxiliarPoints()[pos]).getY() - 0.05f,
      // (float) (((Circle) curve).getAuxiliarPoints()[pos]).getZ() + 0.15f);
      // glut.glutBitmapString(edgeVisualizable.getFontOpenGL(),
      // crossSectionID);
      // } else if (curve instanceof Arc) {
      // int pos = Math.abs(((Arc) curve).getAuxiliarPoints().length / 2);
      // gl.glColor3f(1.0f, 1.0f, 0.0f);
      // gl.glRasterPos3f(
      // (float) (((Arc) curve).getAuxiliarPoints()[pos]).getX() - 0.50f,
      // (float) (((Arc) curve).getAuxiliarPoints()[pos]).getY() - 0.05f,
      // (float) (((Arc) curve).getAuxiliarPoints()[pos]).getZ() + 0.15f);
      // glut.glutBitmapString(edgeVisualizable.getFontOpenGL(),
      // crossSectionID);
      // } else if (curve instanceof QuadraticCurve) {
      // curve.setNParts(100);
      // int pos = Math.abs(((QuadraticCurve) curve).getDiscrete().length / 2);
      // gl.glColor3f(1.0f, 1.0f, 0.0f);
      // gl.glRasterPos3f(
      // (float) (((QuadraticCurve) curve).getDiscrete()[pos]).getX() - 0.50f,
      // (float) (((QuadraticCurve) curve).getDiscrete()[pos]).getY() - 0.05f,
      // (float) (((QuadraticCurve) curve).getDiscrete()[pos]).getZ() + 0.15f);
      // glut.glutBitmapString(edgeVisualizable.getFontOpenGL(),
      // crossSectionID);
      // } else if (curve instanceof CubicCurve) {
      // curve.setNParts(100);
      // int pos = Math.abs(((CubicCurve) curve).getDiscrete().length / 2);
      // gl.glColor3f(1.0f, 1.0f, 0.0f);
      // gl.glRasterPos3f(
      // (float) (((CubicCurve) curve).getDiscrete()[pos]).getX() - 0.50f,
      // (float) (((CubicCurve) curve).getDiscrete()[pos]).getY() - 0.05f,
      // (float) (((CubicCurve) curve).getDiscrete()[pos]).getZ() + 0.15f);
      // glut.glutBitmapString(edgeVisualizable.getFontOpenGL(),
      // crossSectionID);
      // } else {
      // gl.glColor3f(1.0f, 1.0f, 0.0f);
      // gl.glRasterPos3f(
      // (float) (((edge.getVStart().getCoords().getX() +
      // edge.getVEnd().getCoords().getX()) /
      // 2) - 0.50f),
      // (float) (((edge.getVStart().getCoords().getY() +
      // edge.getVEnd().getCoords().getY()) /
      // 2) - 0.05f),
      // (float) (((edge.getVStart().getCoords().getZ() +
      // edge.getVEnd().getCoords().getZ()) /
      // 2) + 0.15f));
      // glut.glutBitmapString(edgeVisualizable.getFontOpenGL(),
      // crossSectionID);
      // } // end of "else/if" block
      // } // end of "if(map != null)"
      // } // end of "if(array.length != 0)"
      // } // end of "if(isCrossSectionOn)"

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
    return edgeVisualizable;
  }

  /** {@inheritDoc} */
  public void setVisualizable(Visualizable arg0) {

  }

  /**
   * @return the data structure
   */
  public HalfEdgeDataStructure getDataStructure() {
    return meshModel;
  }

  /**
   * @param meshModel the data structure to set
   */
  public void setDataStructure(HalfEdgeDataStructure meshModel) {
    this.meshModel = meshModel;
  }

  /** {@inheritDoc} */
  public void deSelectAll() {
    controller.getSelectedEdgesList().clear();
    da.recompose();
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
  public ArrayList<LineDraw> getLineDrawList() {
    return edgesList;
  }

}
