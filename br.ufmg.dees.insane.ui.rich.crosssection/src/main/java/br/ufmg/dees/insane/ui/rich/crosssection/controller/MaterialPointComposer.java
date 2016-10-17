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
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.ui.rich.crosssection.model.DiscreteCrossSectionModel;
import br.ufmg.dees.insane.ui.rich.crosssection.view.DiscreteCrossSectionView;
import br.ufmg.dees.insane.ui.rich.crosssection.view.DiscreteCrossSectionViewState;
import br.ufmg.dees.insane.ui.rich.crosssection.view.MaterialPointVisualizable;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import com.jogamp.opengl.GL2;
import com.jogamp.opengl.GLAutoDrawable;
import com.jogamp.opengl.util.gl2.GLUT;

import java.awt.Point;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;

/**
 * This is the material point composer.
 * 
 * @author Débora Cordeiro
 * @since 2008
 */
public class MaterialPointComposer implements Composable {

  private ArrayList<PointDraw> pointDrawList;
  private MaterialPointVisualizable materialPointVisualizable;
  private DiscreteCrossSectionModel model;
  private IView view;
  private GLUT glut = new GLUT();

  /**
   * The Constructor method for this class.
   * 
   * @param view the view
   * @param model the discrete model
   */
  public MaterialPointComposer(DiscreteCrossSectionView view, DiscreteCrossSectionModel model) {
    this.view = view;
    this.materialPointVisualizable = ((DiscreteCrossSectionViewState) view.getViewState())
        .getMaterialPointVisualizable();
    this.model = model;
  }

  /** {@inheritDoc} */
  public void compose() {

    pointDrawList = new ArrayList<PointDraw>();

    int size = model.getDiscreteDataStructure().getFacesList().size();

    for (int i = 0; i < size; i++) {
      IPoint3d p = (IPoint3d) model.getDiscreteDataStructure().getFacesList().get(i).getValue("point");
      PointDraw pD = new PointDraw(p);
      pD.setRepresents(p);
      pointDrawList.add(pD);
    }
  }

  /** {@inheritDoc} */
  public boolean contains(IPoint3d arg0) {
    // TODO Auto-generated method stub
    return false;
  }

  /** {@inheritDoc} */
  public String getLabel() {
    // TODO Auto-generated method stub
    return null;
  }

  /** {@inheritDoc} */
  public void select(Point arg0) {
    // TODO Auto-generated method stub

  }

  /** {@inheritDoc} */
  public void select(IPoint3d arg0) {
    // TODO Auto-generated method stub

  }

  /** {@inheritDoc} */
  public void selectAll() {
    // TODO Auto-generated method stub

  }

  /** {@inheritDoc} */
  public void display(GLAutoDrawable drawable) {
    GL2 gl = drawable.getGL().getGL2();
    double dx = (Double) model.getDiscreteDataStructure().getFacesList().get(0).getValue("dx");
    double dy = (Double) model.getDiscreteDataStructure().getFacesList().get(0).getValue("dy");

    for (int i = 0; i < pointDrawList.size(); i++) {
      PointDraw pD = pointDrawList.get(i);
      pD.setColor(materialPointVisualizable.getColor());
      pD.setSize(1);
      pD.draw(gl);

      if (materialPointVisualizable.isLabelOn()) {
        double x = ((IPoint3d) model.getDiscreteDataStructure().getFacesList().get(i).getValue("point")).getX();
        double y = ((IPoint3d) model.getDiscreteDataStructure().getFacesList().get(i).getValue("point")).getY();
        double z = ((IPoint3d) model.getDiscreteDataStructure().getFacesList().get(i).getValue("point")).getZ();
        gl.glRasterPos3d(x - dx / 3, y - dy / 3, z);
        glut.glutBitmapString(GLUT.BITMAP_HELVETICA_10, "" + (i + 1));
      }

    }

    if (materialPointVisualizable.isCoordsOn()) {
      for (int j = 0; j < pointDrawList.size(); j++) {

        double x = ((IPoint3d) model.getDiscreteDataStructure().getFacesList().get(j).getValue("point")).getX();
        double y = ((IPoint3d) model.getDiscreteDataStructure().getFacesList().get(j).getValue("point")).getY();
        double z = ((IPoint3d) model.getDiscreteDataStructure().getFacesList().get(j).getValue("point")).getZ();

        NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.UK);
        numberFormat.setMaximumFractionDigits(3);

        gl.glRasterPos3f((float) (x - dx / 3), (float) (y + dy / 3), (float) z);
        glut.glutBitmapString(GLUT.BITMAP_HELVETICA_10,
            "" + "(" + numberFormat.format(x) + ", " + numberFormat.format(y) + ", " + numberFormat.format(z) + ")");
      }
    }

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
  public void setVisualizable(Visualizable arg0) {

  }

  /** {@inheritDoc} */
  public Visualizable getVisualizable() {
    return materialPointVisualizable;
  }

  /** {@inheritDoc} */
  public boolean isOn() {
    // TODO Auto-generated method stub
    return false;
  }

  /**
   * @return the model
   */
  public DiscreteCrossSectionModel getModel() {
    return model;
  }

  /**
   * @param model the model to set
   */
  public void setModel(DiscreteCrossSectionModel model) {
    this.model = model;
  }

  /** {@inheritDoc} */
  public void deSelectAll() {
    // TODO Auto-generated method stub

  }

  /** {@inheritDoc} */
  public void removeAll() {
    pointDrawList = new ArrayList<PointDraw>();

  }

  /**
   * Sets the crossSection's data structure.
   * 
   * @param dataStructure the {@link HalfEdgeDataStructure}
   */
  public void setDataStructure(HalfEdgeDataStructure dataStructure) {

  }

  /**
   * Gets the crossSection's data structure.
   * 
   * @return this.crossSection.getDataStructure()
   */
  public HalfEdgeDataStructure getDataStructure() {
    return this.model.getDiscreteDataStructure();
  }

  /**
   * @return the view
   */
  public IView getView() {
    return view;
  }

  /**
   * @param view the view to set
   */
  public void setView(IView view) {
    this.view = view;
  }

}
