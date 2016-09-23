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
import br.ufmg.dees.insane.commons.draw.FaceDraw;
import br.ufmg.dees.insane.commons.draw.LineDraw;
import br.ufmg.dees.insane.commons.view.jogl.DrawingArea;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.ui.rich.crosssection.model.DiscreteCrossSectionModel;
import br.ufmg.dees.insane.ui.rich.crosssection.view.DiscreteCrossSectionViewState;
import br.ufmg.dees.insane.ui.rich.crosssection.view.DiscretizationVisualizable;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import com.jogamp.opengl.GL2;
import com.jogamp.opengl.GLAutoDrawable;
import com.jogamp.opengl.util.gl2.GLUT;

import java.awt.Point;
import java.util.ArrayList;
import java.util.LinkedList;

/**
 * This is the discretization composer.
 * 
 * @author deboracordeiro
 * @since 2008
 */
public class DiscretizationComposer implements Composable {

  private ArrayList<FaceDraw> faceList;
  private ArrayList<LineDraw> lineList;
  private DiscretizationVisualizable discretizationVisualizable;
  private DiscreteCrossSectionModel discreteCrossSection;
  private DrawingArea da;
  private IView view;
  private GLUT glut = new GLUT();

  /**
   * The Constructor method for this class.
   * 
   * @param view the view
   * @param discreteCrossSection the discrete cross section model
   */
  public DiscretizationComposer(IView view, DiscreteCrossSectionModel discreteCrossSection) {
    this.discretizationVisualizable = ((DiscreteCrossSectionViewState) view.getViewState())
        .getDiscretizationVisualizable();
    this.discreteCrossSection = discreteCrossSection;
    this.view = view;
    this.da = view.getDrawingArea();
  }

  /** {@inheritDoc} */
  public void compose() {
    HalfEdgeDataStructure dataStructure = discreteCrossSection.getDiscreteDataStructure();
    faceList = new ArrayList<FaceDraw>();

    for (int i = 0; i < dataStructure.getFacesList().size(); i++) {
      LinkedList<Vertex> verticesList = dataStructure
          .getVertices(dataStructure.getFacesList().get(i));
      FaceDraw fD = new FaceDraw(verticesList, view, dataStructure.getFacesList().get(i));
      faceList.add(fD);
      Vertex v1 = verticesList.get(0);
      Vertex v2 = verticesList.get(1);
      Vertex v3 = verticesList.get(verticesList.size() - 1);
      double[] normal = ComputationalGeometry.crossProductSpaceNormalized(v1, v2, v3);
      fD.setNormal(normal);
    }

    lineList = new ArrayList<LineDraw>();

    for (int j = 0; j < dataStructure.getEdgesList().size(); j++) {
      LineDraw lD = new LineDraw(dataStructure.getEdgesList().get(j).getVStart().getCoords(),
          dataStructure.getEdgesList().get(j).getVEnd().getCoords());
      lineList.add(lD);
    }

    // pList = new ArrayList<PointDraw>();

    // for (int j = 0; j < dataStructure.getVerticesList().size(); j++) {
    // PointDraw pD = new
    // PointDraw(dataStructure.getVerticesList().get(j).getCoords(), view,
    // dataStructure.getVerticesList().get(j));
    // pList.add(pD);
    // }

  }

  /** {@inheritDoc} */
  public boolean contains(IPoint3d p3d) {
    // TODO Auto-generated method stub
    return false;
  }

  /** {@inheritDoc} */
  public void display(GLAutoDrawable drawable) {
    GL2 gl = drawable.getGL().getGL2();

    gl.glEnable(GL2.GL_POLYGON_OFFSET_FILL);
    gl.glPolygonOffset(1f, 1f);

    for (int l = 0; l < faceList.size(); l++) {
      FaceDraw fD = faceList.get(l);
      Face face = (Face) fD.getRepresents();
      if (((DiscreteCrossSectionController) this.view.getController()).getSelectedFacesList()
          .contains(face)) {
        fD.setColor(view.getViewState().getSelectionVisualizable().getFaceSelectedColor());
        fD.draw(gl);
      } else {
        if (face.getValue("materialLabel") != null) {
          fD.setColor(
              discretizationVisualizable.getColorBodyList().get(face.getValue("materialLabel")));
          fD.draw(gl);
        } else {
          fD.setColor(discretizationVisualizable.getColorBodyList().get("colorCrossSection"));
          fD.draw(gl);
        }
      }

      double dx = (Double) discreteCrossSection.getDiscreteDataStructure().getFacesList().get(l)
          .getValue("dx");
      double dy = (Double) discreteCrossSection.getDiscreteDataStructure().getFacesList().get(l)
          .getValue("dy");

      IPoint3d p = da.getWorldPoint();
      if (fD.contains(p)) {
        gl.glColor3f(0.0f, 0.0f, 0.0f);
        double x = ((IPoint3d) discreteCrossSection.getDiscreteDataStructure().getFacesList().get(l)
            .getValue("point")).getX();
        double y = ((IPoint3d) discreteCrossSection.getDiscreteDataStructure().getFacesList().get(l)
            .getValue("point")).getY();
        double z = ((IPoint3d) discreteCrossSection.getDiscreteDataStructure().getFacesList().get(l)
            .getValue("point")).getZ();
        gl.glRasterPos3d(x - dx / 3, y - dy / 3, z);
        glut.glutBitmapString(GLUT.BITMAP_HELVETICA_10, "" + (l + 1));
      }

    }

    gl.glDisable(GL2.GL_POLYGON_OFFSET_FILL);

    for (int i = 0; i < lineList.size(); i++) {
      LineDraw lD = lineList.get(i);
      lD.setColor(discretizationVisualizable.getColorLine());
      lD.draw(gl);
    }

    // LinkedList<Vertex> vl =
    // discreteCrossSection.getDiscreteDataStructure().getVerticesList();
    // for (int i = 0; i < vl.size(); i++) {
    // PointDraw lD = pList.get(i);
    // lD.setColor(discretizationVisualizable.getColorLine());
    // lD.draw(gl);
    // // gl.glColor3f(1.0f, 0.0f, 0.0f);
    // // gl.glRasterPos3d(((Vertex) lD.getRepresents()).getCoords().getX(),
    // ((Vertex)
    // lD.getRepresents()).getCoords().getY(), ((Vertex)
    // lD.getRepresents()).getCoords().getZ());
    // // glut.glutBitmapString(GLUT.BITMAP_HELVETICA_10, "" +
    // vl.get(i).getId());
    //
    // }

  }

  /** {@inheritDoc} */
  public String getLabel() {
    // TODO Auto-generated method stub
    return null;
  }

  /** {@inheritDoc} */
  public Visualizable getVisualizable() {
    return discretizationVisualizable;
  }

  /** {@inheritDoc} */
  public boolean isOn() {
    return true;
  }

  /** {@inheritDoc} */
  public void select(Point p) {
    if (discretizationVisualizable.isSelectable()) {

      for (int i = 0; i < faceList.size(); i++) {
        FaceDraw draw = faceList.get(i);
        if (draw.contains(p)) {
          ((DiscreteCrossSectionController) this.view.getController()).getSelectedFacesList()
              .add((Face) draw.getRepresents());
        }
      }
      da.display();
    }

  }

  /** {@inheritDoc} */
  public void select(IPoint3d p) {
    if (discretizationVisualizable.isSelectable()) {

      for (int i = 0; i < faceList.size(); i++) {
        FaceDraw draw = faceList.get(i);
        if (draw.contains(p)) {
          ((DiscreteCrossSectionController) this.view.getController()).getSelectedFacesList()
              .add((Face) draw.getRepresents());
        }
      }
      da.display();
    }
  }

  /** {@inheritDoc} */
  public void selectAll() {
    // TODO Auto-generated method stub

  }

  /** {@inheritDoc} */
  public void setIsOn(boolean isOn) {
    // TODO Auto-generated method stub

  }

  /** {@inheritDoc} */
  public void setVisualizable(Visualizable visualizable) {
    // TODO Auto-generated method stub

  }

  /** {@inheritDoc} */
  public void unSelectAll() {
    // TODO Auto-generated method stub

  }

  /**
   * @return the faceList
   */
  public ArrayList<FaceDraw> getFaceList() {
    return faceList;
  }

  /**
   * @param faceList the faceList to set
   */
  public void setFaceList(ArrayList<FaceDraw> faceList) {
    this.faceList = faceList;
  }

  /**
   * @return the discreteCrossSection
   */
  public DiscreteCrossSectionModel getDiscreteCrossSection() {
    return discreteCrossSection;
  }

  /**
   * @param discreteCrossSection the discreteCrossSection to set
   */
  public void setDiscreteCrossSection(DiscreteCrossSectionModel discreteCrossSection) {
    this.discreteCrossSection = discreteCrossSection;
  }

  /** {@inheritDoc} */
  public void deSelectAll() {

  }

  /** {@inheritDoc} */
  public void removeAll() {
    lineList = new ArrayList<LineDraw>();
    faceList = new ArrayList<FaceDraw>();
  }

  /** {@inheritDoc} */
  public void setDataStructure(HalfEdgeDataStructure dataStructure) {
    // TODO Auto-generated method stub

  }

  /**
   * Gets the crossSection's data structure.
   * 
   * @return this.crossSection.getDataStructure()
   */
  public HalfEdgeDataStructure getDataStructure() {
    return this.discreteCrossSection.getDiscreteDataStructure();
  }

}
