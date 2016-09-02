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
import br.ufmg.dees.insane.commons.draw.DiagramDraw;
import br.ufmg.dees.insane.commons.draw.Draw;
import br.ufmg.dees.insane.commons.draw.LineDraw;
import br.ufmg.dees.insane.commons.draw.TessellatorCallBackFunction;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.commons.visualizable.EdgeVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Solid;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.model.postp.PostpModel;
import br.ufmg.dees.insane.model.postp.StepPostp;
import br.ufmg.dees.insane.ui.rich.postp.view.InfluenceLineVisualizable;
import br.ufmg.dees.insane.ui.rich.postp.view.PostpViewState;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.plotmodel.ISequence;

import com.jogamp.opengl.GL2;
import com.jogamp.opengl.GLAutoDrawable;
import com.jogamp.opengl.glu.GLU;
import com.jogamp.opengl.glu.GLUtessellator;

import java.awt.Color;
import java.awt.Point;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.ListIterator;

/**
 * The class compose the element values.
 * 
 * @author Samuel Silva Penna
 * @since October 2007
 */
public class InfluenceLineComposer implements Composable {

  private IView view;
  private ArrayList<Draw> diagramDraw = new ArrayList<Draw>();
  private ArrayList<Draw> lineDraw = new ArrayList<Draw>();
  private InfluenceLineVisualizable influenceLineVisualizable;
  private PostpModel postpModel;
  public static final String DIAGRAM_COMPOSER = "DIAGRAM_COMPOSER";

  /* Jogl Variables */
  private int startList;

  /**
   * The Constructor method for this class.
   */
  public InfluenceLineComposer() {

  }

  /**
   * The Constructor method for this class.
   * 
   * @param view iview
   * @param postpModel heds
   */
  public InfluenceLineComposer(IView view, PostpModel postpModel) {
    this.view = view;
    this.postpModel = postpModel;
    this.influenceLineVisualizable = ((PostpViewState) view.getViewState())
        .getInfluenceLineViewState();
  }

  /** {@inheritDoc} */
  public void compose() {
    if (influenceLineVisualizable.isDiagramOnOff() && !this.view.getViewState().isInAction()) {
      influenceLineCompose();
    }
  }

  /**
   * The method compose the diagrams.
   */
  private void influenceLineCompose() {
    diagramDraw = new ArrayList<Draw>();

    String element = influenceLineVisualizable.getElementLabel();
    double xs = influenceLineVisualizable.getSectionCoord();

    ISequence[] influenceLine = null;
    StepPostp stepAux = (StepPostp) postpModel.getModelList().get(0);

    String[] loadingPath = (String[]) stepAux.getModel().getValue("LoadingPath");

    influenceLine = new ISequence[loadingPath.length
        * influenceLineVisualizable.getKeyValues().size()];

    for (int k = 0; k < influenceLineVisualizable.getKeyValues().size(); k++) {
      String key = influenceLineVisualizable.getKeyValues().get(k);

      // ISequence[] influenceLine = null;
      // StepPostp stepAux = (StepPostp) postpModel.getModelList().get(0);
      //
      // String[] loadingPath = (String[])
      // stepAux.getModel().getValue("LoadingPath");
      //
      // influenceLine = new ISequence[loadingPath.length *
      // influenceLineVisualizable.getKeyValues().size()];
      for (int i = 0; i < influenceLine.length; i++) {
        influenceLine[i] = new ISequence();
      }

      for (int i = 0; i < postpModel.getModelList().size(); i++) {
        StepPostp step = (StepPostp) postpModel.getModelList().get(i);

        String elm = (String) step.getModel().getValue("CurrentPath-Element");
        double x = (Double) step.getModel().getValue("CurrentPath-LoadingCoord");

        LinkedList<Solid> solids = step.getModel().getSolidsList();

        Solid currentSolid = this.getSolid(solids, element);
        ISequence diagram = ((ISequence) currentSolid.getValue(key));

        Solid solidAux = this.getSolid(solids, elm);
        int index = this.getIndexOf(loadingPath, solidAux.getId());

        IPoint3d[] points = this.getEffort(diagram.getPointsList(), xs);

        //
        // IPoint3d newPi = new IPoint3d(x, points.get(0).getY(), 0.0);
        // influenceLine[index].add(newPi);

        IPoint3d newP = new IPoint3d(x, points[1].getY(), 0.0);
        influenceLine[index].add(newP);

        // IPoint3d newPf = new IPoint3d(x, points.get(2).getY(), 0.0);
        // influenceLine[index].add(newPf);

        // for (int j = 0; j < diagram.getPointsList().size(); j++) {
        //
        //
        //
        // //IPoint3d p = diagram.getPointsList().get(j);
        //// if (Math.abs(p.getX() - xs) < 0.0001) {
        //// ys = p.getY();
        //// IPoint3d newP = new IPoint3d(x, ys, 0.0);
        //// influenceLine[index].add(newP);
        //// }
        //// else {
        //// IPoint3d pi = null;
        //// IPoint3d pf = null;
        //// if (xs > p.getX()) {
        //// pi = new IPoint3d(p.getCoords());
        ////
        //// pf = new IPoint3d(diagram.getPointsList().get(j + 1));
        ////
        //// } else if (xs < p.getX()) {
        ////
        //// pi = new IPoint3d(diagram.getPointsList().get(j - 1));
        ////
        //// pf = new IPoint3d(p.getCoords());
        //// }
        ////
        ////
        //// ys = xs * pi.getY() / pi.getX();
        ////
        ////
        //// IPoint3d newP = new IPoint3d(x, ys, 0.0);
        //// influenceLine[index].add(newP);
        //// }
        //
        //
        //
        // }

      }

      for (int i = 0; i < loadingPath.length; i++) {
        String solidLabel = loadingPath[i];
        Solid solid = stepAux.getModel().getSolid(solidLabel);
        Vertex vi = solid.getVerticesList().getFirst();
        Vertex vf = solid.getVerticesList().getLast();

        LineDraw line = new LineDraw(vi.getCoords(), vf.getCoords(), this.view, solid);
        lineDraw.add(line);

        Color color = influenceLineVisualizable.getColorsMap().get(key);
        DiagramDraw draw = new DiagramDraw((ArrayList<IPoint3d>) influenceLine[i].getPointsList(),
            vi.getCoords(), vf.getCoords(), this.view);

        IPoint3d pmax = influenceLine[i].computeMaxY();
        draw.getValues().add(pmax);
        IPoint3d pmin = influenceLine[i].computeMinY();
        draw.getValues().add(pmin);

        draw.setWidth(influenceLineVisualizable.getWidth());
        draw.setColor(color);
        draw.setLineOnOff(influenceLineVisualizable.isLineOn());
        draw.setFillOnOff(influenceLineVisualizable.isFillOn());
        draw.setPixelSize(influenceLineVisualizable.getDiagramSize());
        draw.setRepresents(influenceLine);
        double maxAbsValue = 0.0;
        if (!key.equals("DeformedShape")) {
          maxAbsValue = findMaxAbsValue(influenceLine);
        }
        draw.setFactor(maxAbsValue);
        draw.setRotationMatrix((IMatrix) solid.getValue("RotationMatrix"));
        diagramDraw.add(draw);
      }

    }

  }

  /**
   * @param list pointsList
   * @param xs xs
   * @return dist
   */
  private IPoint3d[] getEffort(List<IPoint3d> list, double xs) {
    IPoint3d[] points = new IPoint3d[3];
    double dist = Math.abs(list.get(0).getX() - xs);
    for (int i = 0; i < list.size(); i++) {
      double x = list.get(i).getX();
      double aux = Math.abs(x - xs);
      if (aux < dist) {
        dist = aux;
        points[1] = list.get(i);
      }
    }
    return points;
  }

  /**
   * Returns an specified solid from a list passed as parameter.
   * 
   * @param solids passed list
   * @param label id of the specified solid
   * @return the specified solid
   */
  private Solid getSolid(LinkedList<Solid> solids, String label) {
    Solid aux = null;
    for (int i = 0; i < solids.size(); i++) {
      Solid s = solids.get(i);
      if (s.getId().equals(label)) {
        aux = s;
        break;
      }
    }
    return aux;
  }

  /**
   * Returns an specified solid from a list passed as parameter.
   * 
   * @param list passed
   * @param label id of the specified solid
   * @return the specified solid
   */
  private int getIndexOf(String[] list, String label) {
    int index = 0;
    for (int i = 0; i < list.length; i++) {
      String s = list[i];
      if (s.equals(label)) {
        index = i;
        break;
      }
    }
    return index;
  }

  /**
   * Find max value of a specified diagram.
   * 
   * @param seqList The label of the value of the diagram.
   * @return the max values.
   */
  private double findMaxAbsValue(ISequence[] seqList) {
    double maxAbsValue = 0.0;
    double max = Math.abs(((ISequence) seqList[0]).getMax());
    double min = Math.abs(((ISequence) seqList[0]).getMin());

    for (int i = 0; i < seqList.length; i++) {
      ISequence aux = seqList[i];
      ArrayList<IPoint3d> pointsList = (ArrayList<IPoint3d>) aux.getPointsList();
      for (int j = 0; j < pointsList.size(); j++) {
        IPoint3d p = pointsList.get(j);
        double fmax = Math.abs(p.getY());
        double fmin = Math.abs(p.getY());
        if (fmax > max) {
          max = fmax;
        }
        if (fmin < min) {
          min = fmin;
        }

      }
    }

    if (max >= min) {
      maxAbsValue = max;
    }
    if (min >= max) {
      maxAbsValue = min;
    }

    return maxAbsValue;
  }

  /** {@inheritDoc} */
  public void display(GLAutoDrawable dr) {
    if (influenceLineVisualizable.isDiagramOnOff() && !this.view.getViewState().isInAction()) {
      diagramDraw(dr);
    }
  }

  /**
   * The Method draws the element values.
   * 
   * @param dr The jogl drawable.
   */
  private void diagramDraw(GLAutoDrawable dr) {
    GL2 gl = dr.getGL().getGL2();
    if (influenceLineVisualizable.isDiagramOnOff() && !this.view.getViewState().isInAction()) {
      Iterator<Draw> it = diagramDraw.iterator();
      while (it.hasNext()) {
        Draw draw = it.next();
        draw.draw(gl);
      }
    }

    LineDraw draw;
    ListIterator<Draw> sts = lineDraw.listIterator();
    while (sts.hasNext()) {
      draw = (LineDraw) sts.next();
      EdgeVisualizable edgeVisualizable = this.view.getViewState().getEdgeVisualizable();
      draw.setColor(edgeVisualizable.getColor());
      ((LineDraw) draw).setWidth(edgeVisualizable.getWidth());
      ((LineDraw) draw).setIntensity(edgeVisualizable.getIntensity());
      ((LineDraw) draw).setBlend(edgeVisualizable.isBlend());
      draw.draw(gl);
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

    TessellatorCallBackFunction tessCallback = new TessellatorCallBackFunction(gl);
    gl.glClearColor(0.0f, 0.0f, 0.0f, 0.0f);
    startList = gl.glGenLists(diagramDraw.size());
    GLUtessellator tobj;

    for (int i = 0; i < diagramDraw.size(); i++) {
      tobj = GLU.gluNewTess();
      DiagramDraw fD = (DiagramDraw) diagramDraw.get(i);
      // Face f = (Face) fD.getRepresents();

      ArrayList<IPoint3d> pointsList = fD.getPoints();
      LinkedList<double[]> coordsList = new LinkedList<double[]>();
      double[] temp = new double[3];
      temp[0] = fD.getVi().getX();
      temp[1] = fD.getVi().getY();
      temp[2] = fD.getVi().getZ();
      coordsList.add(temp);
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

  /** {@inheritDoc} */
  public void select(Point p) {

  }

  /** {@inheritDoc} */
  public void select(IPoint3d p) {
    // TODO Auto-generated method stub
  }

  /** {@inheritDoc} */
  public void selectAll() {
    // TODO Auto-generated method stub
  }

  /** {@inheritDoc} */
  public String getLabel() {
    return InfluenceLineComposer.DIAGRAM_COMPOSER;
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
    return influenceLineVisualizable;
  }

  /** {@inheritDoc} */
  public void setVisualizable(Visualizable visualizable) {
    this.influenceLineVisualizable = (InfluenceLineVisualizable) visualizable;

  }

  /** {@inheritDoc} */
  public boolean isOn() {
    return this.influenceLineVisualizable.isOn();
  }

  /** {@inheritDoc} */
  public void setIsOn(boolean isOn) {
    this.influenceLineVisualizable.setIsOn(isOn);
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

}
