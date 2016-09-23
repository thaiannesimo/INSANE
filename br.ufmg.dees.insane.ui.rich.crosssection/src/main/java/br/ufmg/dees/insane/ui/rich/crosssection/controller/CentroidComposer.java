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
import br.ufmg.dees.insane.commons.controller.Controller;
import br.ufmg.dees.insane.commons.draw.PointDraw;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.ui.rich.crosssection.model.CrossSectionGeometricModel;
import br.ufmg.dees.insane.ui.rich.crosssection.model.DiscreteCrossSectionModel;
import br.ufmg.dees.insane.ui.rich.crosssection.view.CentroidVisualizable;
import br.ufmg.dees.insane.ui.rich.crosssection.view.CrossSectionViewState;
import br.ufmg.dees.insane.ui.rich.crosssection.view.DiscreteCrossSectionViewState;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import com.jogamp.opengl.GL2;
import com.jogamp.opengl.GLAutoDrawable;
import com.jogamp.opengl.util.gl2.GLUT;

import java.awt.Point;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;

/**
 * This class composes a centroid.
 * 
 * @author Cordeiro, Debora
 * @since 17 out 2008
 */
public class CentroidComposer implements Composable {
  private int control;
  private CrossSectionGeometricModel crossSection;
  private DiscreteCrossSectionModel discreteCrossSection;
  private IView view;
  private Controller controller;
  private CentroidVisualizable visualizable;
  private ArrayList<PointDraw> pList;
  private GLUT glut = new GLUT();
  public static final String CENTROID_COMPOSER = "CENTROID_COMPOSER";

  // ****************************************************************************

  /**
   * This is the default constructor.
   * 
   * @param view the view
   * @param crossSection the crossSection
   */
  public CentroidComposer(IView view, CrossSectionGeometricModel crossSection) {
    this.view = view;
    this.visualizable = ((CrossSectionViewState) view.getViewState()).getCentroidVisualizable();
    this.controller = ((IView) this.view).getController();
    this.crossSection = crossSection;
    this.control = 1;

  }

  /**
   * This is the default constructor.
   * 
   * @param view the view
   * @param discreteCrossSection the discreteCrossSection
   */
  public CentroidComposer(IView view, DiscreteCrossSectionModel discreteCrossSection) {
    this.view = view;
    this.visualizable = ((DiscreteCrossSectionViewState) view.getViewState())
        .getCentroidVisualizable();
    this.controller = ((IView) this.view).getController();
    this.discreteCrossSection = discreteCrossSection;
    this.control = 2;

  }

  /** {@inheritDoc} */
  public void compose() {
    pList = new ArrayList<PointDraw>();

    if (control == 1) {
      if (crossSection.getCentroid() != null) {
        PointDraw pD = new PointDraw(new IPoint3d(crossSection.getCentroid().getX(),
            crossSection.getCentroid().getY(), crossSection.getCentroid().getZ()));
        pList.add(pD);
      }
    }

    if (control == 2) {
      if (discreteCrossSection.getCentroid() != null) {
        PointDraw pD = new PointDraw(new IPoint3d(discreteCrossSection.getCentroid().getX(),
            discreteCrossSection.getCentroid().getY(), discreteCrossSection.getCentroid().getZ()));
        pList.add(pD);
      }
    }
  }

  /** {@inheritDoc} */
  public boolean contains(IPoint3d arg0) {
    // TODO Auto-generated method stub
    return false;
  }

  /** {@inheritDoc} */
  public String getLabel() {

    return CENTROID_COMPOSER;
  }

  /** {@inheritDoc} */
  public void select(Point p) {

  }

  /** {@inheritDoc} */
  public void selectAll() {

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

    NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.UK);
    numberFormat.setMaximumFractionDigits(3);

    for (int i = 0; i < pList.size(); i++) {
      PointDraw pD = pList.get(i);
      pD.setColor(visualizable.getColor());
      pD.setSize(5);
      pD.draw(gl);
      gl.glRasterPos3f((float) (pD.getPoint().getX() + delta),
          (float) (pD.getPoint().getY() + delta), (float) pD.getPoint().getZ());
      glut.glutBitmapString(GLUT.BITMAP_HELVETICA_10,
          "" + "(" + numberFormat.format(pD.getPoint().getX()) + ", "
              + numberFormat.format(pD.getPoint().getY()) + ", "
              + numberFormat.format(pD.getPoint().getZ()) + ")");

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

  /**
   * Erases the draw list.
   */
  public void removeAll() {
    pList = new ArrayList<PointDraw>();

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

  /**
   * @return the controller
   */
  public Controller getController() {
    return controller;
  }

  /**
   * @param controller the controller to set
   */
  public void setController(Controller controller) {
    this.controller = controller;
  }

  /**
   * @param p the point
   */
  public void select(IPoint3d p) {
    // TODO Auto-generated method stub

  }

}
