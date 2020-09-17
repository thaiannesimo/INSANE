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
import br.ufmg.dees.insane.commons.draw.DeformedShapeDraw;
import br.ufmg.dees.insane.commons.draw.DiagramDraw;
import br.ufmg.dees.insane.commons.draw.Draw;
import br.ufmg.dees.insane.commons.draw.TessellatorCallBackFunction;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Solid;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.ui.rich.postp.view.DiagramVisualizable;
import br.ufmg.dees.insane.ui.rich.postp.view.PostpViewState;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.plotmodel.ISequence;
import br.ufmg.dees.insane.util.scalarfunction.Increment;

import com.jogamp.opengl.GL2;
import com.jogamp.opengl.GLAutoDrawable;
import com.jogamp.opengl.glu.GLU;
import com.jogamp.opengl.glu.GLUtessellator;

import java.awt.Color;
import java.awt.Point;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;

/**
 * The class compose the element values.
 * 
 * @author Samuel Silva Penna
 * @since October 2007
 */
public class DiagramsComposer implements Composable {

  private IView view;
  private ArrayList<Draw> diagramDraw = new ArrayList<Draw>();
  private HalfEdgeDataStructure modelFemMesh;
  private DiagramVisualizable diagramVisualizable;
  public static final String DIAGRAM_COMPOSER = "DIAGRAM_COMPOSER";

  /* Jogl Variables */
  private int startList;
  // private GLU glu;

  /**
   * The Constructor method for this class.
   */
  public DiagramsComposer() {

  }

  /**
   * The Constructor method for this class.
   * 
   * @param view The view.
   * @param model The model
   */
  public DiagramsComposer(IView view, HalfEdgeDataStructure model) {
    this.view = view;
    this.modelFemMesh = model;
    this.diagramVisualizable = ((PostpViewState) view.getViewState()).getDiagramViewState();
  }

  @Override
  public void compose() {
    if (diagramVisualizable.isDiagramOnOff() && !this.view.getViewState().isInAction()) {
      diagramCompose();
    }
  }

  /**
   * The method compose the diagrams.
   */
  private void diagramCompose() {
    diagramDraw = new ArrayList<Draw>();
    LinkedList<Solid> solids = this.modelFemMesh.getSolidsList();

    for (int i = 0; i < diagramVisualizable.getKeyValues().size(); i++) {
      Iterator<Solid> it = solids.iterator();
      String key = diagramVisualizable.getKeyValues().get(i);

      Color color = diagramVisualizable.getColorsMap().get(key);

      double maxAbsValue = 0.0;
      if (!key.equals("DeformedShape")) {
        maxAbsValue = findMaxAbsValue(key);
      }
      if (!key.equals("DeformedShape")) {
        while (it.hasNext()) {
          Solid solid = it.next();
          Vertex vi = solid.getVerticesList().getFirst();
          Vertex vf = solid.getVerticesList().getLast();
          ISequence diagram = ((ISequence) solid.getValue(key));
          DiagramDraw draw = new DiagramDraw((ArrayList<IPoint3d>) diagram.getPointsList(), vi.getCoords(),
              vf.getCoords(), this.view);

          IPoint3d pmax = diagram.computeMaxY();
          draw.getValues().add(pmax);
          IPoint3d pmin = diagram.computeMinY();
          draw.getValues().add(pmin);

          draw.setWidth(diagramVisualizable.getWidth());
          draw.setColor(color);
          draw.setLabelColor(diagramVisualizable.getLabelColor());
          draw.setLineOnOff(diagramVisualizable.isLineOn());
          draw.setFillOnOff(diagramVisualizable.isFillOn());
          draw.setValuesOnOff(diagramVisualizable.isValuesOn());
          draw.setValuesColour(diagramVisualizable.getValuesColor());
          draw.setPixelSize(diagramVisualizable.getDiagramSize());
          draw.setRepresents(diagram);
          draw.setFactor(maxAbsValue);
          draw.setRotationMatrix((IMatrix) solid.getValue("RotationMatrix"));
          diagramDraw.add(draw);
        }
      } else {
        while (it.hasNext()) {
          Solid solid = it.next();
          Vertex vi = solid.getVerticesList().getFirst();
          Vertex vf = solid.getVerticesList().getLast();
          Increment deformedShape = ((Increment) solid.getValue(key));
          DeformedShapeDraw draw = new DeformedShapeDraw(deformedShape.getPointsList(), deformedShape.getDeltaList(),
              vi.getCoords(), vf.getCoords(), this.view);
          draw.setWidth(diagramVisualizable.getWidth());
          draw.setColor(color);
          draw.setDeformedScale(diagramVisualizable.getDeformedScale());
          draw.setRepresents(deformedShape);
          draw.setRotationMatrix((IMatrix) solid.getValue("RotationMatrix"));
          diagramDraw.add(draw);
        }
      }
    }
  }

  /**
   * Find min and max of a specified diagram.
   * 
   * @param key The label of the value of the diagram.
   * @return the max and min values.
   */
  private double findMaxAbsValue(String key) {
    double maxAbsValue = 0.0;
    double max = Math.abs(((ISequence) this.modelFemMesh.getSolidsList().get(0).getValue(key)).getMax());

    Iterator<Solid> it = this.modelFemMesh.getSolidsList().iterator();
    while (it.hasNext()) {
      Solid solid = it.next();
      ISequence seq = ((ISequence) solid.getValue(key));
      for (int j = 0; j < seq.getPointsList().size(); j++) {
        double y = Math.abs(seq.getPointsList().get(j).getY());
        if (y > max) {
          max = y;
        }
      }

    }

    maxAbsValue = max;
    return maxAbsValue;
  }

  @Override
  public void display(GLAutoDrawable dr) {
    if (diagramVisualizable.isDiagramOnOff() && !this.view.getViewState().isInAction()) {
      diagramDraw(dr);
      // diagramDrawT(dr);
    }
  }

  /**
   * The Method draws the element values.
   * 
   * @param dr The jogl drawable.
   */
  private void diagramDraw(GLAutoDrawable dr) {
    GL2 gl = dr.getGL().getGL2();
    if (diagramVisualizable.isDiagramOnOff() && !this.view.getViewState().isInAction()) {
      Iterator<Draw> it = diagramDraw.iterator();
      while (it.hasNext()) {
        Draw draw = it.next();
        draw.draw(gl);
      }
    }
  }

  /**
   * The method draws the faces.
   * 
   * @param dr the jogl drawable.
   */
  public void diagramDrawT(GLAutoDrawable dr) {
    GL2 gl = dr.getGL().getGL2();
    float[] colorsB = new float[3];

    // glu = new GLU();
    TessellatorCallBackFunction tessCallback = new TessellatorCallBackFunction(gl);
    gl.glClearColor(0.0f, 0.0f, 0.0f, 0.0f);
    startList = gl.glGenLists(diagramDraw.size());
    GLUtessellator tobj;

    for (int i = 0; i < diagramDraw.size(); i++) {
      tobj = GLU.gluNewTess();
      DiagramDraw fD = (DiagramDraw) diagramDraw.get(i);
      // Face f = (Face) fD.getRepresents();

      double[] temp = new double[3];
      temp[0] = fD.getVi().getX();
      temp[1] = fD.getVi().getY();
      temp[2] = fD.getVi().getZ();
      
      LinkedList<double[]> coordsList = new LinkedList<double[]>();
      coordsList.add(temp);
      
      ArrayList<IPoint3d> pointsList = fD.getPoints();
      for (int j = 0; j < pointsList.size(); j++) {
        IPoint3d p = fD.toGlobal(pointsList.get(j));
        temp = new double[3];
        temp[0] = p.getX();
        temp[1] = p.getY();
        temp[2] = p.getZ();

        coordsList.add(temp);
      }
      temp = new double[3];
      temp[0] = fD.getVf().getX();
      temp[1] = fD.getVf().getY();
      temp[2] = fD.getVf().getZ();
      coordsList.add(temp);

      GLU.gluTessCallback(tobj, GLU.GLU_TESS_VERTEX, tessCallback); // glVertex3dv);
      GLU.gluTessCallback(tobj, GLU.GLU_TESS_BEGIN, tessCallback); // beginCallback);
      GLU.gluTessCallback(tobj, GLU.GLU_TESS_END, tessCallback); // endCallback);
      GLU.gluTessCallback(tobj, GLU.GLU_TESS_ERROR, tessCallback); // errorCallback);
      GLU.gluTessCallback(tobj, GLU.GLU_TESS_COMBINE, tessCallback); // combineCallback);

      GLU.gluTessProperty(tobj, GLU.GLU_TESS_WINDING_ABS_GEQ_TWO, GLU.GLU_TESS_WINDING_ODD);

      gl.glNewList(startList + i, GL2.GL_COMPILE);
      gl.glShadeModel(GL2.GL_FLAT);

      // start the face
      GLU.gluTessBeginPolygon(tobj, null);

      // draw the outer contour
      GLU.gluTessBeginContour(tobj);
      for (int a = 0; a < coordsList.size(); a++) {
        GLU.gluTessVertex(tobj, coordsList.get(a), 0, coordsList.get(a));
      }
      GLU.gluTessEndContour(tobj);

      // finish the face
      GLU.gluTessEndPolygon(tobj);
      gl.glEndList();
      GLU.gluDeleteTess(tobj);

      fD.getColor().getRGBColorComponents(colorsB);

      gl.glColor3f(colorsB[0], colorsB[1], colorsB[2]);
      gl.glCallList(startList + i);
      gl.glFlush();

    }
  }

  @Override
  public void select(Point p) {

  }

  @Override
  public void select(IPoint3d p) {
    // TODO Auto-generated method stub
  }

  @Override
  public void selectAll() {
    // TODO Auto-generated method stub
  }

  @Override
  public String getLabel() {
    return DiagramsComposer.DIAGRAM_COMPOSER;
  }

  @Override
  public boolean contains(IPoint3d arg0) {
    // TODO Auto-generated method stub
    return false;
  }

  @Override
  public void deSelectAll() {
    // TODO Auto-generated method stub

  }

  @Override
  public Visualizable getVisualizable() {
    // TODO Auto-generated method stub
    return diagramVisualizable;
  }

  @Override
  public void setVisualizable(Visualizable visualizable) {
    this.diagramVisualizable = (DiagramVisualizable) visualizable;

  }

  @Override
  public boolean isOn() {
    return this.diagramVisualizable.isOn();
  }

  @Override
  public void setIsOn(boolean isOn) {
    this.diagramVisualizable.setIsOn(isOn);
  }

  @Override
  public void removeAll() {
    // TODO Auto-generated method stub
  }

  @Override
  public HalfEdgeDataStructure getDataStructure() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public void setDataStructure(HalfEdgeDataStructure dataStructure) {
    // TODO Auto-generated method stub
  }

}
