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

import java.awt.Point;
import java.util.ArrayList;
import java.util.LinkedList;

import com.jogamp.opengl.GL2;
import com.jogamp.opengl.GLAutoDrawable;
import com.jogamp.opengl.util.gl2.GLUT;

import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.draw.LineDraw;
import br.ufmg.dees.insane.commons.view.jogl.DrawingArea;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.commons.visualizable.SteelReinforcingBarsVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * The elements composer for the mesh model (OpenGL).
 * 
 * @author Pamela Nogueira and Leandro Lopes and Roque Pitangueira
 * @since 21 July 2015
 */
public class SteelReinforcingBarsComposer implements Composable {

  private HalfEdgeDataStructure meshModel;
  private DrawingArea da;
  private IView view;
  private AttributesController controller;
  private SteelReinforcingBarsVisualizable barVisualizable;
  private ArrayList<LineDraw> edgesList;
  private GLUT glut = new GLUT();
  private LinkedList<Edge> eList;
  public static final String ELEMENTS_COMPOSER = "STEELREINFORCINGBARS_COMPOSER";

  /**
   * @param view the view
   * @param meshModel the data structure
   */
  public SteelReinforcingBarsComposer(IView view, HalfEdgeDataStructure meshModel) {
    this.view = view;
    this.barVisualizable = (view.getViewState()).getSteelReinforcingBarsVisualizable();
    this.da = (DrawingArea) ((IView) this.view).getDrawingArea();
    this.controller = (AttributesController) ((IView) this.view).getController();
    this.meshModel = meshModel;
  }

  @Override
  public void compose() {
    edgesList = new ArrayList<LineDraw>();
    eList = this.meshModel.getEdgesList();
    for (int i = 0; i < eList.size(); i++) {
      if (!barVisualizable.getInvisibleList().contains(eList.get(i))) {
        // defines the type of edge to be composed
        IPoint3d coord1 = eList.get(i).getVStart().getCoords();
        IPoint3d coord2 = eList.get(i).getVEnd().getCoords();
        LineDraw lD = new LineDraw(coord1, coord2, this.view, eList.get(i));
        edgesList.add(lD);
      } // end of "for i"

    } // end of "if Invisible"

  } // end of "compose"

  @Override
  public boolean contains(IPoint3d arg0) {
    // TODO Auto-generated method stub
    return false;
  }

  @Override
  public String getLabel() {
    return ELEMENTS_COMPOSER;
  }

  @Override
  public void select(Point p) {
    if (barVisualizable.isSelectable()) {

      for (int i = 0; i < edgesList.size(); i++) {
        LineDraw draw = edgesList.get(i);

        if (draw.contains(p) & !controller.getSelectedBarsList().contains((Edge) draw.getRepresents())) {
          controller.getSelectedBarsList().add((Edge) draw.getRepresents());
        } // end of "if"
      } // end of "for"
      da.recompose();
    } // end of "if"
  }

  @Override
  public void select(IPoint3d p) {
    if (barVisualizable.isSelectable()) {

      for (int i = 0; i < edgesList.size(); i++) {
        LineDraw draw = edgesList.get(i);

        if (draw.contains(p) & !controller.getSelectedBarsList().contains((Edge) draw.getRepresents())) {
          controller.getSelectedBarsList().add((Edge) draw.getRepresents());
        } else if (draw.contains(p) & controller.getSelectedBarsList().contains((Edge) draw.getRepresents())) {
          controller.getSelectedBarsList().remove((Edge) draw.getRepresents());
        }
      } // end of "for"
      da.recompose();
    } // end of "if"
  }

  @Override
  public void selectAll() {
    if (barVisualizable.isSelectable()) {

      for (int i = 0; i < edgesList.size(); i++) {
        LineDraw draw = edgesList.get(i);
        if (!controller.getSelectedBarsList().contains((Edge) draw.getRepresents())) {
          controller.getSelectedBarsList().add((Edge) draw.getRepresents());
        }
      } // end of "for"
      da.recompose();
    } // end of "if"
  }

  @Override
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

      if (controller.getSelectedBarsList().contains(edge)) {
        lD.setSelected(true);
        lD.setColor(view.getViewState().getSelectionVisualizable().getEdgeSelectedColor());
        lD.setWidth(barVisualizable.getWidth());
      } else {
        lD.setColor(barVisualizable.getColor());
        lD.setWidth(barVisualizable.getWidth());
      }

      lD.draw(gl);

      if (this.getVisualizable().isLabelOn()) {
        gl.glRasterPos3f((float) (((edgesList.get(i).getPi().getX() + edgesList.get(i).getPf().getX()) / 2) - delta),
            (float) (((edgesList.get(i).getPi().getY() + edgesList.get(i).getPf().getY()) / 2) - delta),
            (float) (((edgesList.get(i).getPi().getZ()) + edgesList.get(i).getPf().getZ()) / 2));
        glut.glutBitmapString(barVisualizable.getFontOpenGL(), ((Edge) edgesList.get(i).getRepresents()).getId());
      }

    }
  }

  @Override
  public boolean isOn() {
    return true;
  }

  @Override
  public void setIsOn(boolean arg0) {
    // TODO Auto-generated method stub

  }

  public void unSelectAll() {
    // TODO Auto-generated method stub

  }

  @Override
  public Visualizable getVisualizable() {
    return barVisualizable;
  }

  @Override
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

  @Override
  public void deSelectAll() {
    controller.getSelectedBarsList().clear();
    da.recompose();
  }

  @Override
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
