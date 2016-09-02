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
import br.ufmg.dees.insane.commons.draw.Draw;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.commons.visualizable.ElementLoadVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.scalarfunction.IValue;

import com.jogamp.opengl.GLAutoDrawable;

import java.awt.Point;
import java.util.ArrayList;
import java.util.LinkedList;

/**
 * The class compose the element values.
 * 
 * @author Samuel Silva Penna
 * @since October 2007
 */
public class ElementValuesComposer implements Composable {

  private IView view;
  private ArrayList<Draw> elementValuesDraw = new ArrayList<Draw>();
  private HalfEdgeDataStructure modelFemMesh;
  private ElementLoadVisualizable elementLoadVisualizable;
  public static final String ELEMENT_VALUE_COMPOSER = "ELEMENT_VALUE_COMPOSER";

  /**
   * The Constructor method for this class.
   */
  public ElementValuesComposer() {

  }

  /**
   * The Constructor method for this class.
   * 
   * @param view The view.
   * @param model The model
   */
  public ElementValuesComposer(IView view, HalfEdgeDataStructure model) {
    this.view = view;
    this.modelFemMesh = model;
    this.elementLoadVisualizable = view.getViewState().getElementLoadVisualizable();
  }

  /** {@inheritDoc} */
  public void compose() {
    if (this.view.getViewState().getElementLoadVisualizable().isOn()
        && !this.view.getViewState().isInAction()) {
      elementValueCompose();
    }
  }

  /**
   * The method compose the element values.
   */
  @SuppressWarnings("unchecked")
  private void elementValueCompose() {
    elementValuesDraw = new ArrayList<Draw>();
    LinkedList<Face> faces = this.modelFemMesh.getFacesList();

    for (int k = 0; k < faces.size(); k++) {
      Face face = faces.get(k);

      // Run trough the elm dual point variable

      if (face.getValues().containsKey("POINT_DUAL_VARIABLE-Keys")) {
        for (int j = 0; j < ((ArrayList<String>) face.getValue("POINT_DUAL_VARIABLE-Keys"))
            .size(); j++) {
          String lcKey = ((ArrayList<String>) face.getValue("POINT_DUAL_VARIABLE-Keys")).get(j);

          if (face.getKeys().contains(lcKey)) {
            ArrayList<IValue> valueList = (ArrayList<IValue>) face.getValue(lcKey);
            for (int i = 0; i < valueList.size(); i++) {
              // IValue value = valueList.get(i);
              // ElementLoadDraw.PontualLoadDraw draw = new
              // ElementLoadDraw.PontualLoadDraw(value, this.view);
              // draw.setAngles((double[]) face.getValue("Angles"));
              // elementValuesDraw.add(draw);
            }
          }

        }
      }

      if (face.getValues().containsKey("LINE_DUAL_VARIABLE-Keys")) {
        // Run trough the elm dual line variable
        for (int j = 0; j < ((ArrayList<String>) face.getValue("LINE_DUAL_VARIABLE-Keys"))
            .size(); j++) {
          String lcKey = ((ArrayList<String>) face.getValue("LINE_DUAL_VARIABLE-Keys")).get(j);

          if (face.getKeys().contains(lcKey)) {
            ArrayList<IValue> valueList = (ArrayList<IValue>) face.getValue(lcKey);
            for (int i = 0; i < valueList.size(); i++) {
              // IValue value = valueList.get(i);
              // ElementLoadDraw draw = new ElementLoadDraw(value, this.view);
              // draw.setAngles((double[]) face.getValue("Angles"));
              // elementValuesDraw.add(draw);
            }
          }

        }
      }

      if (face.getValues().containsKey("AREA_DUAL_VARIABLE-Keys")) {
        // Run trough the elm dual area variable
        for (int j = 0; j < ((ArrayList<String>) face.getValue("AREA_DUAL_VARIABLE-Keys"))
            .size(); j++) {
          String lcKey = ((ArrayList<String>) face.getValue("AREA_DUAL_VARIABLE-Keys")).get(j);

          if (face.getKeys().contains(lcKey)) {
            ArrayList<IValue> valueList = (ArrayList<IValue>) face.getValue(lcKey);
            for (int i = 0; i < valueList.size(); i++) {
              // IValue value = valueList.get(i);
              // ElementLoadDraw draw = new ElementLoadDraw(value, this.view);
              // draw.setAngles((double[]) face.getValue("Angles"));
              // elementValuesDraw.add(draw);
            }
          }

        }
      }

      if (face.getValues().containsKey("VOLUME_DUAL_VARIABLE-Keys")) {
        // Run trough the elm dual volume variable
        for (int j = 0; j < ((ArrayList<String>) face.getValue("VOLUME_DUAL_VARIABLE-Keys"))
            .size(); j++) {
          String lcKey = ((ArrayList<String>) face.getValue("VOLUME_DUAL_VARIABLE-Keys")).get(j);

          if (face.getKeys().contains(lcKey)) {
            ArrayList<IValue> valueList = (ArrayList<IValue>) face.getValue(lcKey);
            for (int i = 0; i < valueList.size(); i++) {
              // IValue value = valueList.get(i);
              // ElementLoadDraw draw = new ElementLoadDraw(value, this.view);
              // draw.setAngles((double[]) face.getValue("Angles"));
              // elementValuesDraw.add(draw);
            }
          }

        }
      }

    }

    // for (int k = 0; k < faces.size(); k++) {
    // Face face = faces.get(k);
    // if (face.getKeys().contains("POINT_DUAL_VARIABLE")) {
    // ArrayList<IValue> valueList = (ArrayList<IValue>)
    // face.getValue("POINT_DUAL_VARIABLE");
    // for (int i = 0; i < valueList.size(); i++) {
    // IValue value = valueList.get(i);
    // ElementLoadDraw.PontualLoadDraw draw = new
    // ElementLoadDraw.PontualLoadDraw(value,
    // this.view);
    // draw.setAngles((double[]) face.getValue("Angles"));
    // elementValuesDraw.add(draw);
    // }
    // }
    // if (face.getKeys().contains("LINE_DUAL_VARIABLE")) {
    // ArrayList<IValue> valueList = (ArrayList<IValue>)
    // face.getValue("LINE_DUAL_VARIABLE");
    // for (int i = 0; i < valueList.size(); i++) {
    // IValue value = valueList.get(i);
    // ElementLoadDraw draw = new ElementLoadDraw(value, this.view);
    // draw.setAngles((double[]) face.getValue("Angles"));
    // elementValuesDraw.add(draw);
    // }
    // }
    // if (face.getKeys().contains("AREA_DUAL_VARIABLE")) {
    // ArrayList<IValue> valueList = (ArrayList<IValue>)
    // face.getValue("AREA_DUAL_VARIABLE");
    // for (int i = 0; i < valueList.size(); i++) {
    // IValue value = valueList.get(i);
    // ElementLoadDraw draw = new ElementLoadDraw(value, this.view);
    // draw.setAngles((double[]) face.getValue("Angles"));
    // elementValuesDraw.add(draw);
    // }
    // }
    // if (face.getKeys().contains("VOLUME_DUAL_VARIABLE")) {
    // ArrayList<IValue> valueList = (ArrayList<IValue>)
    // face.getValue("VOLUME_DUAL_VARIABLE");
    // for (int i = 0; i < valueList.size(); i++) {
    // IValue value = valueList.get(i);
    // ElementLoadDraw draw = new ElementLoadDraw(value, this.view);
    // draw.setAngles((double[]) face.getValue("Angles"));
    // elementValuesDraw.add(draw);
    // }
    // }
    // }
  }

  /** {@inheritDoc} */
  public void display(GLAutoDrawable drawable) {
    elementValuesDraw(drawable);
  }

  /**
   * The Method draws the element values.
   * 
   * @param drawable The jogl drawable.
   */
  private void elementValuesDraw(GLAutoDrawable drawable) {
    if (this.view.getViewState().getElementLoadVisualizable().isOn()
        && !this.view.getViewState().isInAction()) {
      // Draw draw;
      for (int k = 0; k < this.elementValuesDraw.size(); k++) {
        // draw = (ElementLoadDraw) elementValuesDraw.get(k);
        // draw.draw(g);
      }
    }

  }

  /** {@inheritDoc} */

  public void select(Point p) {

  }

  /** {@inheritDoc} */

  public void selectAll() {
    // TODO Auto-generated method stub
  }

  /** {@inheritDoc} */

  public String getLabel() {
    return ElementValuesComposer.ELEMENT_VALUE_COMPOSER;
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
    return elementLoadVisualizable;
  }

  /** {@inheritDoc} */
  public void setVisualizable(Visualizable visualizable) {
    this.elementLoadVisualizable = (ElementLoadVisualizable) visualizable;

  }

  /** {@inheritDoc} */
  public boolean isOn() {
    return this.elementLoadVisualizable.isOn();
  }

  /** {@inheritDoc} */
  public void setIsOn(boolean isOn) {
    this.elementLoadVisualizable.setIsOn(isOn);
  }

  /** {@inheritDoc} */
  public void unSelectAll() {
    // TODO Auto-generated method stub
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
