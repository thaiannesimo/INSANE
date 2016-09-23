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
import br.ufmg.dees.insane.commons.draw.LineDraw;
import br.ufmg.dees.insane.commons.view.jogl.DrawingArea;
import br.ufmg.dees.insane.commons.visualizable.EdgeVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.ui.rich.crosssection.model.CrossSectionGeometricModel;
import br.ufmg.dees.insane.ui.rich.crosssection.view.CrossSectionView;
import br.ufmg.dees.insane.ui.rich.crosssection.view.CrossSectionViewState;
import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.CubicCurve;
import br.ufmg.dees.insane.util.geometry.Curve;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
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
 * @author Vilela, Carlos Henrique Belem & Cordeiro, Debora Coelho
 * @since 10 Jan 2009
 */
public class EdgesComposerCS implements Composable {

  private CrossSectionGeometricModel crossSection;
  private DrawingArea da;
  private CrossSectionView view;
  private CrossSectionController controller;
  private EdgeVisualizable visualizable;
  private ArrayList<LineDraw> edgesList;
  private LinkedList<Edge> eList;
  public static final String EDGES_COMPOSER = "EDGES_COMPOSER";
  private GLUT glut = new GLUT();

  /**
   * @param view the view
   * @param crossSection the model
   */
  public EdgesComposerCS(CrossSectionView view, CrossSectionGeometricModel crossSection) {
    this.view = view;
    this.visualizable = ((CrossSectionViewState) view.getViewState()).getEdgeVisualizable();
    this.da = (DrawingArea) ((CrossSectionView) this.view).getDrawingArea();
    this.controller = (CrossSectionController) ((CrossSectionView) this.view).getController();
    this.crossSection = crossSection;

    visualizable.setSelectable(true);
    visualizable.setLabelOn(false);

  }

  /** {@inheritDoc} */
  public void compose() {
    controller.setCrossSection(crossSection);
    edgesList = new ArrayList<LineDraw>();
    eList = this.crossSection.getDataStructure().getEdgesList();
    for (int i = 0; i < eList.size(); i++) {
      if (!visualizable.getInvisibleList().contains(eList.get(i))) {
        // defines the type of edge to be composed
        Curve shapeCurve = eList.get(i).getShapeCurve();

        // composes a straight line
        if (shapeCurve == null) {
          IPoint3d coord1 = eList.get(i).getVStart().getCoords();
          IPoint3d coord2 = eList.get(i).getVEnd().getCoords();
          LineDraw lD = new LineDraw(coord1, coord2, this.view, eList.get(i));
          edgesList.add(lD);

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

        } // end of "if/else"
      }
    } // end of "for i"

  } // end of "compose"

  /** {@inheritDoc} */
  public boolean contains(IPoint3d arg0) {
    // TODO Auto-generated method stub
    return false;
  }

  /** {@inheritDoc} */
  public String getLabel() {

    return EDGES_COMPOSER;
  }

  /** {@inheritDoc} */
  public void select(Point p) {
    if (visualizable.isSelectable()) {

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
    if (visualizable.isSelectable()) {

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
  public void selectAll() {

    for (int i = 0; i < edgesList.size(); i++) {
      LineDraw draw = edgesList.get(i);
      if (!controller.getSelectedEdgesList().contains((Edge) draw.getRepresents())) {
        controller.getSelectedEdgesList().add((Edge) draw.getRepresents());
      }
    } // end of "for"
    da.recompose();

  }

  /** {@inheritDoc} */
  public void display(GLAutoDrawable drawable) {
    GL2 gl = drawable.getGL().getGL2();

    // getting delta value
    IPoint3d aux = new IPoint3d(0.0, 0.0, 0.0);
    Point auxView = this.view.getDrawingArea().getViewUnity(aux);
    Point auxView2 = new Point(auxView.x + 10, auxView.y + 10);
    IPoint3d aux2 = new IPoint3d(this.view.getDrawingArea().getWorldUnity(auxView2));
    double delta = aux.distance(aux2);

    for (int i = 0; i < edgesList.size(); i++) {
      LineDraw lD = edgesList.get(i);
      Edge edge = (Edge) lD.getRepresents();

      if (controller.getSelectedEdgesList().contains(edge)) {
        lD.setSelected(true);
        lD.setColor(view.getViewState().getSelectionVisualizable().getEdgeSelectedColor());
      } else {
        lD.setColor(this.controller.getEdgesComposer().getVisualizable().getColor());
      }

      lD.draw(gl);

      if (this.getVisualizable().isLabelOn()) {
        Curve curve = edge.getShapeCurve();

        if (curve == null) {
          gl.glRasterPos3f(
              (float) (((edgesList.get(i).getPi().getX() + edgesList.get(i).getPf().getX()) / 2)
                  + delta),
              (float) (((edgesList.get(i).getPi().getY() + edgesList.get(i).getPf().getY()) / 2)
                  + delta),
              (float) (((edgesList.get(i).getPi().getZ() + edgesList.get(i).getPf().getZ()) / 2)));
          glut.glutBitmapString(GLUT.BITMAP_HELVETICA_10,
              ((Edge) edgesList.get(i).getRepresents()).getId());
        } else if (curve instanceof Circle) {
          int pos = Math.abs(((Circle) curve).getAuxiliarPoints().length / 2);
          gl.glRasterPos3f((float) ((((Circle) curve).getAuxiliarPoints()[pos]).getX() + delta),
              (float) ((((Circle) curve).getAuxiliarPoints()[pos]).getY() + delta),
              (float) (((Circle) curve).getAuxiliarPoints()[pos]).getZ());
          glut.glutBitmapString(GLUT.BITMAP_HELVETICA_10, edge.getId());
        } else if (curve instanceof Arc) {
          int pos = Math.abs(((Arc) curve).getAuxiliarPoints().length / 2);
          gl.glRasterPos3f((float) ((((Arc) curve).getAuxiliarPoints()[pos]).getX() + delta),
              (float) ((((Arc) curve).getAuxiliarPoints()[pos]).getY() + delta),
              (float) (((Arc) curve).getAuxiliarPoints()[pos]).getZ());
          glut.glutBitmapString(GLUT.BITMAP_HELVETICA_10, edge.getId());
        } else if (curve instanceof QuadraticCurve) {
          curve.setNParts(100);
          int pos = Math.abs(((QuadraticCurve) curve).getDiscrete().length / 2);
          gl.glRasterPos3f((float) ((((QuadraticCurve) curve).getDiscrete()[pos]).getX() + delta),
              (float) ((((QuadraticCurve) curve).getDiscrete()[pos]).getY() + delta),
              (float) (((QuadraticCurve) curve).getDiscrete()[pos]).getZ());
          glut.glutBitmapString(GLUT.BITMAP_HELVETICA_10, edge.getId());
        } else if (curve instanceof CubicCurve) {
          curve.setNParts(100);
          int pos = Math.abs(((CubicCurve) curve).getDiscrete().length / 2);
          gl.glRasterPos3f((float) ((((CubicCurve) curve).getDiscrete()[pos]).getX() + delta),
              (float) ((((CubicCurve) curve).getDiscrete()[pos]).getY() + delta),
              (float) (((CubicCurve) curve).getDiscrete()[pos]).getZ());
          glut.glutBitmapString(GLUT.BITMAP_HELVETICA_10, edge.getId());
        } else {
          gl.glRasterPos3f(
              (float) ((((edge.getVStart().getCoords().getX() + edge.getVEnd().getCoords().getX())
                  / 2) + delta)),
              (float) ((((edge.getVStart().getCoords().getY() + edge.getVEnd().getCoords().getY())
                  / 2) + delta)),
              (float) (((edge.getVStart().getCoords().getZ() + edge.getVEnd().getCoords().getZ())
                  / 2)));
          glut.glutBitmapString(GLUT.BITMAP_HELVETICA_10, edge.getId());
        }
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

  /** {@inheritDoc} */
  public void deSelectAll() {
    controller.getSelectedEdgesList().clear();
    da.repaint();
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
    this.controller.setCrossSection(crossSection);
  }

  /** {@inheritDoc} */
  public void removeAll() {
    edgesList = new ArrayList<LineDraw>();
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

}
