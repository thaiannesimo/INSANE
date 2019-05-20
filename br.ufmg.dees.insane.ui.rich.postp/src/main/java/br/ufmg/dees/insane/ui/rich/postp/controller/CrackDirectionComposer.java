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
import br.ufmg.dees.insane.commons.draw.DirectionDraw;
import br.ufmg.dees.insane.commons.draw.Draw;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Solid;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.ui.rich.postp.view.DirectionDiscontinuitySurfaceVisualizable;
import br.ufmg.dees.insane.ui.rich.postp.view.PostpViewState;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import com.jogamp.opengl.GL2;
import com.jogamp.opengl.GLAutoDrawable;

import java.awt.Point;
import java.util.ArrayList;
import java.util.LinkedList;

/**
 * The class compose the degenerations.
 * 
 * @author Samuel Silva Penna
 * @since September 2007
 */
public class CrackDirectionComposer implements Composable {

  private IView view;
  private ArrayList<Draw> crackDirectionDraw = new ArrayList<Draw>();
  public static final String CRACK_DIRECTION_COMPOSER = "CRACK_DIRECTION_COMPOSER";
  private LinkedList<Solid> solidsList;
  private DirectionDiscontinuitySurfaceVisualizable directionVisualizable;

  /**
   * The Default constructor.
   */
  public CrackDirectionComposer() {

  }

  /**
   * The constructor method for the degeneration view.
   * 
   * @param view The view of this controller
   * @param model model..
   */
  public CrackDirectionComposer(IView view, HalfEdgeDataStructure model) {
    this.view = view;
    this.solidsList = model.getSolidsList();
    this.directionVisualizable = ((PostpViewState) view.getViewState()).getDirectionDiscontinuitySurfaceVisualizable();
  }

  @Override
  public void compose() {
    if (directionVisualizable.isOn()) {
      if (((PostpController) ((IView) view).getController()).getVisibleVerticesList().size() == 0) {
        composeDirectionDiscontinuitySurface();
      } else {
        
      }
    }
  }

  /**
   * The method compose the degeneration draw.
   */
  @SuppressWarnings("unchecked")
  private void composeDirectionDiscontinuitySurface() {
    crackDirectionDraw = new ArrayList<Draw>();
    for (int i = 0; i < solidsList.size(); i++) {
      Solid solid = solidsList.get(i);
      LinkedList<Vertex> vList = (LinkedList<Vertex>) solid.getValue("DegenerationsPoints");
      for (int j = 0; j < vList.size(); j++) {
        Vertex v = vList.get(j);
        DirectionDraw point = new DirectionDraw(v.getCoords(), this.view, (IVector) v.getValue("DiscontinuitySurface"));
        crackDirectionDraw.add(point);
      }
    }
  }



  @Override
  public void display(GLAutoDrawable dr) {
    if (this.directionVisualizable.isOn() && !this.view.getViewState().isInAction()) {
      directionDiscontinuitySurfaceDraw(dr);
    }
  }

  /**
   * Auxiliar method.
   * 
   * @param drawable drawable.
   */
  private void directionDiscontinuitySurfaceDraw(GLAutoDrawable drawable) {
    double delta = ((IView) this.view).getViewState().getGeneralVisualizable().getDrawUnit() / 2.0;
    GL2 gl = drawable.getGL().getGL2();
    for (int i = 0; i < crackDirectionDraw.size(); i++) {
      DirectionDraw pD = (DirectionDraw) crackDirectionDraw.get(i);
      pD.setDelta(delta);
      pD.draw(gl);
    }
  }

  @Override
  public void select(IPoint3d p) {

  }

  @Override
  public void select(Point p) {
  
  }

  @Override
  public void selectAll() {
  
  }

  @Override
  public String getLabel() {
    return CrackDirectionComposer.CRACK_DIRECTION_COMPOSER;
  }

  @Override
  public boolean contains(IPoint3d arg0) {
   
    return false;
  }

  @Override
  public void deSelectAll() {
   
  }

  @Override
  public Visualizable getVisualizable() {
    return directionVisualizable;
  }

  @Override
  public void setVisualizable(Visualizable visualizable) {
    this.directionVisualizable = (DirectionDiscontinuitySurfaceVisualizable) visualizable;
  }

  @Override
  public boolean isOn() {
    return directionVisualizable.isOn();
  }

  @Override
  public void setIsOn(boolean isOn) {
    directionVisualizable.setIsOn(isOn);
  }

  @Override
  public void removeAll() {

  }

  @Override
  public HalfEdgeDataStructure getDataStructure() {
    
    return null;
  }

  @Override
  public void setDataStructure(HalfEdgeDataStructure dataStructure) {

  }

}
