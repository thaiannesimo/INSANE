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

package br.ufmg.dees.insane.xyzplot.controller;

import br.ufmg.dees.insane.commons.controller.Controller;
import br.ufmg.dees.insane.commons.draw.MarkDraw;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.plotmodel.ISequence;
import br.ufmg.dees.insane.util.plotmodel.PlotModel;
import br.ufmg.dees.insane.xyzplot.view.ColorSelection;
import br.ufmg.dees.insane.xyzplot.view.XyzPlotViewState;

import com.jogamp.opengl.GL2;
import com.jogamp.opengl.GLAutoDrawable;
import com.jogamp.opengl.util.gl2.GLUT;

import java.awt.Color;
import java.awt.Point;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;

/**
 * The geometric controller for this application.
 * @author Samuel Penna, Roque Pitangueira, Flavio Fonseca
 * @since April 2005, last modified October 2007
 */
public class XyzPlotController extends Controller {

  private PlotModel xyzPlotModel;
  private IView view;

  private GLUT glut = new GLUT();

  // World max and min coords ;
  private double xmin = -100.0;
  private double xmax = 100.0;
  private double ymin = -100.0;
  private double ymax = 100.0;
  private double zmin = -100.0;
  private double zmax = 100.0;
  // World max and min coords ;
  private double xlimMin = -100.0;
  private double xlimMax = 100.0;
  private double ylimMin = -100.0;
  private double ylimMax = 100.0;
  private double zlimMin = -100.0;
  private double zlimMax = 100.0;

  private double scaleX = 1.0;
  private double scaleY = 1.0;

  // Index to navigate in sequence Steps
  private int index = 0;

  // Controladores das CallLists
  private boolean first = true;
  private boolean sequencesFirst = true;
  private boolean pointsFirst = true;

  /**
   * The constructor of this class.
   * @param view view.
   */
  public XyzPlotController(IView view) {
    this.view = view;
  }

  /**
   * Creates all drawings necessary to display the model.
   */
  public synchronized void compose() {

  }

  /**
   * Draw the composed model - The draws list.
   * @param dr The JOGL Graphics.
   */
  public synchronized void display(GLAutoDrawable dr) {
    GL2 gl = dr.getGL().getGL2();

    gl.glNewList(1, GL2.GL_COMPILE);
    drawBackground(dr);
    gl.glEndList();

    gl.glNewList(2, GL2.GL_COMPILE);
    drawSecondaryGrid(dr);
    gl.glEndList();

    gl.glNewList(3, GL2.GL_COMPILE);
    drawPrimaryGrid(dr);
    gl.glEndList();

    if (sequencesFirst) {
      gl.glNewList(4, GL2.GL_COMPILE);
      drawSequences(dr);
      gl.glEndList();
      sequencesFirst = false;
    }

    if (pointsFirst) {
      gl.glNewList(5, GL2.GL_COMPILE);
      drawPoints(dr);
      gl.glEndList();
      pointsFirst = false;
    }

    gl.glNewList(6, GL2.GL_COMPILE);
    drawMainMarks(dr);
    gl.glEndList();

    gl.glNewList(7, GL2.GL_COMPILE);
    drawSeondaryMarks(dr);
    gl.glEndList();

    gl.glNewList(8, GL2.GL_COMPILE);
    drawAxis(dr);
    gl.glEndList();

    gl.glNewList(9, GL2.GL_COMPILE);
    drawData(dr);
    gl.glEndList();

    gl.glCallList(1);
    gl.glCallList(2);
    gl.glCallList(3);
    gl.glCallList(4);
    gl.glCallList(5);
    gl.glCallList(6);
    gl.glCallList(7);
    gl.glCallList(8);
    gl.glCallList(9);

    // first = false;
    // }

  }

  @Override
  public Rectangle2D.Double findMinMax() {
    PlotModel model = xyzPlotModel;
    double xmn = ((ISequence) model.getSequencesList().get(0)).getPoint(0).getX();
    double xmx = ((ISequence) model.getSequencesList().get(0)).getPoint(0).getX();
    double ymn = ((ISequence) model.getSequencesList().get(0)).getPoint(0).getY();
    double ymx = ((ISequence) model.getSequencesList().get(0)).getPoint(0).getY();
    double zmn = ((ISequence) model.getSequencesList().get(0)).getPoint(0).getZ();
    double zmx = ((ISequence) model.getSequencesList().get(0)).getPoint(0).getZ();

    ArrayList<ISequence> sequences = model.getSequencesList();
    for (int i = 0; i < sequences.size(); i++) {
      ISequence seq = sequences.get(i);
      List<IPoint3d> points = seq.getPointsList();

      int count = index;
      if ((points.size() + index) > points.size()) {
        count = 0;
        index -= 1;
        if (index < 0) {
          index = 0;
        }
      }

      if ((points.size() + index) < 0) {
        count = -(points.size());
        index = 0;
      }

      for (int j = 0; j < points.size() + count; j++) {
        IPoint3d point = points.get(j);
        if (point.getX() >= xmx) {
          xmx = point.getX();
        }
        if (point.getY() >= ymx) {
          ymx = point.getY();
        }
        if (point.getZ() >= zmx) {
          zmx = point.getZ();
        }
        if (point.getX() <= xmn) {
          xmn = point.getX();
        }
        if (point.getY() <= ymn) {
          ymn = point.getY();
        }
        if (point.getZ() <= zmn) {
          zmn = point.getZ();
        }
      }
    }

    this.xmin = xmn;
    this.xmax = xmx;
    this.ymin = ymn;
    this.ymax = ymx;
    this.zmin = zmn;
    this.zmax = zmx;

    double dx = Math.abs(xmx - xmn) / 8.0;
    double dy = Math.abs(ymx - ymn) / 8.0;
    double dz = Math.abs(zmx - zmn) / 8.0;

    if (dx == 0) {
      dx = 0.0001;
    }
    if (dy == 0) {
      dy = 0.0001;
    }
    if (dz == 0) {
      dz = 0.0001;
    }

    this.xlimMin = xmn - dx;
    this.xlimMax = xmx + dx;
    this.ylimMin = ymn - dy;
    this.ylimMax = ymx + dy;
    this.zlimMin = zmn - dz;
    this.zlimMax = zmx + dz;

    IPoint3d pmin = toView(new IPoint3d(this.xlimMin, this.ylimMin, this.zlimMin));
    IPoint3d pmax = toView(new IPoint3d(this.xlimMax, this.ylimMax, this.zlimMax));

    double[] limits = new double[6];
    limits[0] = pmin.getX();
    limits[1] = pmax.getX();
    limits[2] = pmin.getY();
    limits[3] = pmax.getY();
    limits[4] = -1.0;
    limits[5] = 1.0;

    this.getView().getDrawingArea().setLimits(limits);

    return new Rectangle2D.Double(limits[0], limits[2], limits[1], limits[3]);
  }

  /**
   * to view.
   * @param wp wp
   * @return vp
   */
  public IPoint3d toView(IPoint3d wp) {
    double width = (double) this.getView().getDrawingArea().getWidth();
    double heigth = (double) this.getView().getDrawingArea().getHeight();
    if (width > heigth) {
      scaleX = heigth / width;
      scaleY = 1.0;
    } else {
      scaleX = 1.0;
      scaleY = width / heigth;
    }
    double xcoord = (wp.getX() - this.xlimMin) * ((1.0 - (-1.0)) / (this.xlimMax - this.xlimMin)) + this.xlimMin;
    double ycoord = (wp.getY() - this.ylimMin) * ((1.0 - (-1.0)) / (this.ylimMax - this.ylimMin)) + this.ylimMin;
    double zcoord = (wp.getZ() - this.zlimMin) * ((1.0 - (-1.0)) / (this.zlimMax - this.zlimMin)) + this.zlimMin;
    return new IPoint3d(xcoord, ycoord, zcoord);
  }

  /**
   * Background.
   * @param dr dr gl
   */
  public void drawBackground(GLAutoDrawable dr) {
    GL2 gl = dr.getGL().getGL2();

    gl.glPolygonMode(GL2.GL_FRONT_AND_BACK, GL2.GL_FILL);
    gl.glEnable(GL2.GL_POLYGON_OFFSET_FILL);
    gl.glPolygonOffset(1f, 1f);

    Color color = new Color(31, 31, 31);
    float[] colors = new float[3];
    color.getRGBColorComponents(colors);
    gl.glBegin(GL2.GL_POLYGON);
    gl.glColor4f(colors[0], colors[1], colors[2], 0.25f);

    IPoint3d pmin = toView(new IPoint3d(xmin, ymin, zmin));
    IPoint3d pmax = toView(new IPoint3d(xmax, ymax, zmax));
    gl.glVertex3d(pmin.getX(), pmin.getY(), pmin.getZ());
    gl.glVertex3d(pmax.getX(), pmin.getY(), pmin.getZ());
    gl.glVertex3d(pmax.getX(), pmax.getY(), pmin.getZ());
    gl.glVertex3d(pmin.getX(), pmax.getY(), pmin.getZ());
    gl.glEnd();

    gl.glDisable(GL2.GL_POLYGON_OFFSET_FILL);

  }

  /**
   * drawPrimaryGrid.
   * @param dr gl.
   */
  public void drawPrimaryGrid(GLAutoDrawable dr) {
    GL2 gl = dr.getGL().getGL2();

    gl.glEnable(GL2.GL_BLEND);
    gl.glBlendFunc(GL2.GL_SRC_ALPHA, GL2.GL_ONE_MINUS_SRC_ALPHA);
    gl.glHint(GL2.GL_LINE_SMOOTH_HINT, GL2.GL_DONT_CARE);
    gl.glLineWidth(0.1f);

    Color color = new Color(200, 200, 200);

    // Desenhando o grid X
    gl.glBegin(GL2.GL_LINES);
    float[] colors = new float[3];
    color.getRGBColorComponents(colors);
    gl.glColor4f(colors[0], colors[1], colors[2], 0.25f);

    double xgridInc = Math.abs(xmax - xmin) / 20.0;
    int cont = 0;
    for (double xmn = this.xmin; (xmn + xgridInc * cont) < this.xmax; xmn = xmn + xgridInc) {
      double xi = xmn + xgridInc * cont;
      double yi = this.ymin;
      double zi = 0.0;
      IPoint3d pi = toView(new IPoint3d(xi, yi, zi));
      gl.glVertex3d(pi.getX(), pi.getY(), pi.getZ());

      double xf = xmn + xgridInc * cont;
      double yf = this.ymax;
      double zf = 0.0;
      IPoint3d pf = toView(new IPoint3d(xf, yf, zf));
      gl.glVertex3d(pf.getX(), pf.getY(), pf.getZ());

      cont++;
    }
    // fechando gridX
    IPoint3d p1 = toView(new IPoint3d(this.xmax, this.ymin, 0.0));
    IPoint3d p2 = toView(new IPoint3d(this.xmax, this.ymax, 0.0));
    gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
    gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
    gl.glEnd();

    // Desenhando o grid Y
    gl.glBegin(GL2.GL_LINES);
    colors = new float[3];
    color.getRGBColorComponents(colors);
    gl.glColor4f(colors[0], colors[1], colors[2], 0.25f);

    double ygridInc = Math.abs(ymax - ymin) / 20.0;
    cont = 0;
    for (double ymn = this.ymin; (ymn + ygridInc * cont) < this.ymax; ymn = ymn + ygridInc) {
      double xi = this.xmin;
      double yi = ymn + ygridInc * cont;
      double zi = 0.0;
      IPoint3d pi = toView(new IPoint3d(xi, yi, zi));
      gl.glVertex3d(pi.getX(), pi.getY(), pi.getZ());

      double xf = this.xmax;
      double yf = ymn + ygridInc * cont;
      double zf = 0.0;
      IPoint3d pf = toView(new IPoint3d(xf, yf, zf));
      gl.glVertex3d(pf.getX(), pf.getY(), pf.getZ());

      cont++;
    }
    // fechando gridY
    p1 = toView(new IPoint3d(this.xmin, this.ymax, 0.0));
    p2 = toView(new IPoint3d(this.xmax, this.ymax, 0.0));
    gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
    gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
    gl.glEnd();
    gl.glDisable(GL2.GL_BLEND);

  }

  /**
   * drawSecondaryGrid.
   * @param dr gl operator.
   */
  public void drawSecondaryGrid(GLAutoDrawable dr) {
    GL2 gl = dr.getGL().getGL2();

    gl.glEnable(GL2.GL_BLEND);
    gl.glBlendFunc(GL2.GL_SRC_ALPHA, GL2.GL_ONE_MINUS_SRC_ALPHA);
    gl.glHint(GL2.GL_LINE_SMOOTH_HINT, GL2.GL_DONT_CARE);
    gl.glLineWidth(0.1f);

    Color color = new Color(175, 0, 0);

    // Desenhando o grid X
    gl.glBegin(GL2.GL_LINES);
    float[] colors = new float[3];
    color.getRGBColorComponents(colors);
    gl.glColor4f(colors[0], colors[1], colors[2], 0.25f);

    double xgridInc = Math.abs(xmax - xmin) / 20.0;
    int cont = 0;
    for (double xmn = this.xmin + xgridInc; (xmn + xgridInc * cont) < this.xmax; xmn = xmn + xgridInc) {
      double xi = xmn + xgridInc * cont;
      double yi = this.ymin;
      double zi = 0.0;
      IPoint3d pi = toView(new IPoint3d(xi, yi, zi));
      gl.glVertex3d(pi.getX(), pi.getY(), pi.getZ());

      double xf = xmn + xgridInc * cont;
      double yf = this.ymax;
      double zf = 0.0;
      IPoint3d pf = toView(new IPoint3d(xf, yf, zf));
      gl.glVertex3d(pf.getX(), pf.getY(), pf.getZ());

      cont++;
    }
    // //fechando gridX
    // IPoint3d p1 = toView(new IPoint3d(this.xmax, this.ymin,0.0));
    // IPoint3d p2 = toView(new IPoint3d(this.xmax, this.ymax,0.0));
    // gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
    // gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
    gl.glEnd();

    // Desenhando o grid Y
    gl.glBegin(GL2.GL_LINES);
    colors = new float[3];
    color.getRGBColorComponents(colors);
    gl.glColor4f(colors[0], colors[1], colors[2], 0.25f);

    double ygridInc = Math.abs(ymax - ymin) / 20.0;
    cont = 0;
    for (double ymn = this.ymin + ygridInc; (ymn + ygridInc * cont) < this.ymax; ymn = ymn + ygridInc) {
      double xi = this.xmin;
      double yi = ymn + ygridInc * cont;
      double zi = 0.0;
      IPoint3d pi = toView(new IPoint3d(xi, yi, zi));
      gl.glVertex3d(pi.getX(), pi.getY(), pi.getZ());

      double xf = this.xmax;
      double yf = ymn + ygridInc * cont;
      double zf = 0.0;
      IPoint3d pf = toView(new IPoint3d(xf, yf, zf));
      gl.glVertex3d(pf.getX(), pf.getY(), pf.getZ());

      cont++;
    }
    // //fechando gridY
    // p1 = toView(new IPoint3d(this.xmin, this.ymax,0.0));
    // p2 = toView(new IPoint3d(this.xmax, this.ymax,0.0));
    // gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
    // gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
    gl.glEnd();
    gl.glDisable(GL2.GL_BLEND);

  }

  /**
   * drawMainMarks.
   * @param dr gl.
   */
  public void drawMainMarks(GLAutoDrawable dr) {
    GL2 gl = dr.getGL().getGL2();

    gl.glEnable(GL2.GL_BLEND);
    gl.glBlendFunc(GL2.GL_SRC_ALPHA, GL2.GL_ONE_MINUS_SRC_ALPHA);
    gl.glHint(GL2.GL_LINE_SMOOTH_HINT, GL2.GL_DONT_CARE);
    gl.glLineWidth(1.0f);

    Color color = new Color(30, 30, 30);
    color = Color.lightGray;

    double dx = Math.abs(xmax - xmin) / 200.0;
    double dy = Math.abs(ymax - ymin) / 200.0;

    // Desenhando o grid X
    gl.glBegin(GL2.GL_LINES);
    float[] colors = new float[3];
    color.getRGBColorComponents(colors);
    gl.glColor4f(colors[0], colors[1], colors[2], 1.0f);

    double xgridInc = Math.abs(xmax - xmin) / 20.0;
    int cont = 1;
    for (double xmn = this.xmin + xgridInc; (xmn + xgridInc * cont) < this.xmax; xmn = xmn + xgridInc) {
      double xi = xmn + xgridInc * cont;
      double yi = this.ymin - dy;
      double zi = 0.0;
      IPoint3d pi = toView(new IPoint3d(xi, yi, zi));
      gl.glVertex3d(pi.getX(), pi.getY(), pi.getZ());

      double xf = xmn + xgridInc * cont;
      double yf = this.ymin + dy;
      double zf = 0.0;
      IPoint3d pf = toView(new IPoint3d(xf, yf, zf));
      gl.glVertex3d(pf.getX(), pf.getY(), pf.getZ());
      cont++;
    }
    // fechando gridX
    IPoint3d p1 = toView(new IPoint3d(this.xmax, this.ymin - dy, 0.0));
    IPoint3d p2 = toView(new IPoint3d(this.xmax, this.ymin + dy, 0.0));
    gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
    gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
    gl.glEnd();

    // Desenhando o grid Y
    gl.glBegin(GL2.GL_LINES);
    colors = new float[3];
    (Color.lightGray).getRGBColorComponents(colors);
    gl.glColor4f(colors[0], colors[1], colors[2], 1.0f);

    double ygridInc = Math.abs(ymax - ymin) / 20.0;
    cont = 1;
    for (double ymn = this.ymin + ygridInc; (ymn + ygridInc * cont) < this.ymax; ymn = ymn + ygridInc) {
      double xi = this.xmin - dx;
      double yi = ymn + ygridInc * cont;
      double zi = 0.0;
      IPoint3d pi = toView(new IPoint3d(xi, yi, zi));
      gl.glVertex3d(pi.getX(), pi.getY(), pi.getZ());

      double xf = this.xmin + dx;
      double yf = ymn + ygridInc * cont;
      double zf = 0.0;
      IPoint3d pf = toView(new IPoint3d(xf, yf, zf));
      gl.glVertex3d(pf.getX(), pf.getY(), pf.getZ());
      cont++;
    }
    // fechando gridY
    p1 = toView(new IPoint3d(this.xmin - dx, this.ymax, 0.0));
    p2 = toView(new IPoint3d(this.xmin + dx, this.ymax, 0.0));
    gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
    gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
    gl.glEnd();
    gl.glDisable(GL2.GL_BLEND);

  }

  /**
   * drawSeondaryMarks.
   * @param dr gl.
   */
  public void drawSeondaryMarks(GLAutoDrawable dr) {
    GL2 gl = dr.getGL().getGL2();

    gl.glEnable(GL2.GL_BLEND);
    gl.glBlendFunc(GL2.GL_SRC_ALPHA, GL2.GL_ONE_MINUS_SRC_ALPHA);
    gl.glHint(GL2.GL_LINE_SMOOTH_HINT, GL2.GL_DONT_CARE);
    gl.glLineWidth(0.1f);

    Color color = new Color(205, 0, 0);
    color = Color.lightGray;

    double dx = Math.abs(xmax - xmin) / 150.0;
    double dy = Math.abs(ymax - ymin) / 150.0;
    // double dz = Math.abs(zmax - zmin) / 150.0;

    // Desenhando o grid X
    gl.glBegin(GL2.GL_LINES);
    float[] colors = new float[3];
    color.getRGBColorComponents(colors);
    gl.glColor4f(colors[0], colors[1], colors[2], 1.0f);

    double xgridInc = Math.abs(xmax - xmin) / 20.0;
    int cont = 0;
    for (double xmn = this.xmin + xgridInc; (xmn + xgridInc * cont) < this.xmax; xmn = xmn + xgridInc) {
      double xi = xmn + xgridInc * cont;
      double yi = this.ymin;
      double zi = 0.0;
      IPoint3d pi = toView(new IPoint3d(xi, yi, zi));
      gl.glVertex3d(pi.getX(), pi.getY(), pi.getZ());

      double xf = xmn + xgridInc * cont;
      double yf = this.ymin + dy;
      double zf = 0.0;
      IPoint3d pf = toView(new IPoint3d(xf, yf, zf));
      gl.glVertex3d(pf.getX(), pf.getY(), pf.getZ());

      cont++;
    }
    gl.glEnd();

    // Desenhando o grid Y
    gl.glBegin(GL2.GL_LINES);
    colors = new float[3];
    color.getRGBColorComponents(colors);
    gl.glColor4f(colors[0], colors[1], colors[2], 1.0f);

    double ygridInc = Math.abs(ymax - ymin) / 20.0;
    cont = 0;
    for (double ymn = this.ymin + ygridInc; (ymn + ygridInc * cont) < this.ymax; ymn = ymn + ygridInc) {
      double xi = this.xmin;
      double yi = ymn + ygridInc * cont;
      double zi = 0.0;
      IPoint3d pi = toView(new IPoint3d(xi, yi, zi));
      gl.glVertex3d(pi.getX(), pi.getY(), pi.getZ());

      double xf = this.xmin + dx;
      double yf = ymn + ygridInc * cont;
      double zf = 0.0;
      IPoint3d pf = toView(new IPoint3d(xf, yf, zf));
      gl.glVertex3d(pf.getX(), pf.getY(), pf.getZ());

      cont++;
    }
    gl.glEnd();
    gl.glDisable(GL2.GL_BLEND);

  }

  /**
   * drawSequences.
   * @param dr gl.
   */
  public void drawSequences(GLAutoDrawable dr) {
    PlotModel model = xyzPlotModel;
    GL2 gl = dr.getGL().getGL2();
    int cont = 0;
    gl.glLineWidth(1.5f);
    for (int i = 0; i < model.getSequencesList().size(); i++) {

      gl.glBegin(GL2.GL_LINES);

      float[] colors = new float[3];
      if (cont > (ColorSelection.colorList().length - 1)) {
        cont = 0;
      }
      (ColorSelection.colorList(cont)).getRGBColorComponents(colors);
      gl.glColor4f(colors[0], colors[1], colors[2], 1.0f);

      ISequence seq = model.getSequencesList().get(i);
      List<IPoint3d> points = seq.getPointsList();

      int count = index;
      if ((points.size() + index) > points.size()) {
        count = 0;
        index -= 1;
        if (index < 0) {
          index = 0;
        }
      }

      if ((points.size() + index) < 0) {
        count = -(points.size() + 1);
        index = 0;
      }

      for (int j = 0; j < ((points.size() + count) - 1); j++) {
        // for (int j = 0; j < points.size() - 1; j++) {
        IPoint3d pi = toView(points.get(j));
        IPoint3d pf = toView(points.get(j + 1));

        double xi = pi.getX();
        double yi = pi.getY();
        double zi = pi.getZ();
        gl.glVertex3d(xi, yi, zi);

        double xf = pf.getX();
        double yf = pf.getY();
        double zf = pf.getZ();
        gl.glVertex3d(xf, yf, zf);
      }
      gl.glEnd();
      cont++;
    }
  }

  /**
   * drawPoints.
   * @param dr gl.
   */
  public void drawPoints(GLAutoDrawable dr) {
    PlotModel model = xyzPlotModel;
    GL2 gl = dr.getGL().getGL2();
    int cont = 0;
    int mark = 0;
    gl.glLineWidth(1.5f);
    for (int i = 0; i < model.getSequencesList().size(); i++) {
      float[] colors = new float[3];
      if (cont > (ColorSelection.colorList().length - 1)) {
        cont = 0;
      }
      if (mark > 10) {
        mark = 0;
      }
      (ColorSelection.colorList()[cont]).getRGBColorComponents(colors);
      gl.glColor4f(colors[0], colors[1], colors[2], 1.0f);

      ISequence seq = model.getSequencesList().get(i);
      List<IPoint3d> points = seq.getPointsList();

      int count = index;
      if ((points.size() + index) > points.size()) {
        count = 0;
        index -= 1;
        if (index < 0) {
          index = 0;
        }
      }

      if ((points.size() + index) < 0) {
        count = -(points.size());
        index = 0;
      }

      for (int j = 0; j < points.size() + count; j++) {
        IPoint3d pi = toView(points.get(j));
        MarkDraw draw = new MarkDraw(pi, scaleX, scaleY, (byte) mark, view, pi);
        draw.setSize(5.0);
        draw.setColor(ColorSelection.colorList()[cont]);
        draw.draw(gl);
      }
      cont++;
      mark++;
    }
  }

  /**
   * drawAxis.
   * @param dr gl.
   */
  public void drawAxis(GLAutoDrawable dr) {
    GL2 gl = dr.getGL().getGL2();

    // gl.glEnable(GL2.GL_BLEND);
    // gl.glBlendFunc(GL2.GL_SRC_ALPHA, GL2.GL_ONE_MINUS_SRC_ALPHA);
    gl.glHint(GL2.GL_LINE_SMOOTH_HINT, GL2.GL_DONT_CARE);
    gl.glLineWidth(1.0f);

    Color color = new Color(255, 255, 255);
    float[] colors = new float[3];
    color.getRGBColorComponents(colors);

    // Drawing x-axis
    gl.glBegin(GL2.GL_LINES);

    gl.glColor4f(colors[0], colors[1], colors[2], 0.25f);

    IPoint3d pix = new IPoint3d(this.xmin, 0.0, 0.0);
    IPoint3d pfx = new IPoint3d(this.xmax, 0.0, 0.0);

    IPoint3d paux = toView(pix);
    gl.glVertex3d(paux.getX(), paux.getY(), paux.getZ());
    paux = toView(pfx);
    gl.glVertex3d(paux.getX(), paux.getY(), paux.getZ());

    gl.glEnd();

    // Drawing y-axis
    gl.glBegin(GL2.GL_LINES);

    gl.glColor4f(colors[0], colors[1], colors[2], 0.25f);

    IPoint3d piy = new IPoint3d(0.0, this.ymin, 0.0);
    IPoint3d pfy = new IPoint3d(0.0, this.ymax, 0.0);

    paux = toView(piy);
    gl.glVertex3d(paux.getX(), paux.getY(), paux.getZ());
    paux = toView(pfy);
    gl.glVertex3d(paux.getX(), paux.getY(), paux.getZ());

    gl.glEnd();
    // gl.glDisable(GL2.GL_BLEND);
  }

  /**
   * drawData.
   * @param dr gl.
   */
  public void drawData(GLAutoDrawable dr) {
    GL2 gl = dr.getGL().getGL2();

    Color color = new Color(0, 0, 0);
    color = Color.lightGray;
    float[] colors = new float[3];
    color.getRGBColorComponents(colors);
    gl.glColor4f(colors[0], colors[1], colors[2], 1.0f);

    DecimalFormat fmt = new DecimalFormat();
    DecimalFormatSymbols fsym = new DecimalFormatSymbols();
    fsym.setDecimalSeparator('.');
    fmt.setDecimalFormatSymbols(fsym);
    fmt.applyPattern("0.00000E00");

    double xgridInc = Math.abs(xmax - xmin) / 20.0;
    double ygridInc = Math.abs(ymax - ymin) / 20.0;

    double dx = Math.abs(xmax - xmin) / 200.0;
    double dy = Math.abs(ymax - ymin) / 200.0;

    int cont = 0;
    for (double xmn = this.xmin; (xmn + xgridInc * cont) < (this.xmax + dx / 2.0); xmn = xmn + xgridInc) {
      double xi = xmn + xgridInc * cont;
      double yi = this.ymin - 5.0 * dy;
      IPoint3d position = toView(new IPoint3d(xi - 3.0 * dx, yi, 0.0));

      // gl.glLoadIdentity();
      gl.glRasterPos3d(position.getX(), position.getY(), position.getZ());
      String marksLabel = fmt.format((xmn + xgridInc * cont));
      glut.glutBitmapString(GLUT.BITMAP_HELVETICA_10, marksLabel);
      cont++;
    }

    cont = 0;
    for (double ymn = this.ymin; (ymn + ygridInc * cont) < (this.ymax + dy / 2.0); ymn = ymn + ygridInc) {
      double xi = this.xmin - 12.5 * dx;
      double yi = ymn + ygridInc * cont;
      IPoint3d position = toView(new IPoint3d(xi - 2 * dx, yi - dy / 1.5, 0.0));

      gl.glRasterPos3d(position.getX(), position.getY(), position.getZ());
      String marksLabel = fmt.format((ymn + ygridInc * cont));
      glut.glutBitmapString(GLUT.BITMAP_HELVETICA_10, marksLabel);
      cont++;
    }

  }

  @Override
  public void add(Object obj) {
    // TODO Auto-generated method stub
  }

  @Override
  public Object get(Point2D po) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public void init() {
    // TODO Auto-generated method stub

  }

  @Override
  public boolean isSelected() {
    // TODO Auto-generated method stub
    return false;
  }

  @Override
  public Point pick(Point point) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public void remove(Object obj) {
    // TODO Auto-generated method stub

  }

  @Override
  public void removeAll() {
    // TODO Auto-generated method stub

  }

  @Override
  public List<ArrayList<Object>> removeSelection() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public Vertex computeBarycenter() {
    // TODO Auto-generated method stub
    return null;
  }

  public int getIndex() {
    return index;
  }

  public void setIndex(int index) {
    this.index = index;
  }

  /**
   * Plot Model.
   * @return the xyPlotModel
   */
  public PlotModel getXyPlotModel() {
    return xyzPlotModel;
  }

  /**
   * setPlotModel.
   * @param xyzPlotModel the xyPlotModel to set.
   */
  public void setPlotModel(PlotModel xyzPlotModel) {
    this.xyzPlotModel = xyzPlotModel;
  }

  /**
   * View.
   * @return the view
   */
  public IView getView() {
    return view;
  }

  /**
   * Set view.
   * @param view the view to set
   */
  public void setView(IView view) {
    this.view = view;
  }

  public boolean isSequencesFirst() {
    return sequencesFirst;
  }

  public void setSequencesFirst(boolean sequencesFirst) {
    this.sequencesFirst = sequencesFirst;
  }

  public boolean isPointsFirst() {
    return pointsFirst;
  }

  public void setPointsFirst(boolean pointsFirst) {
    this.pointsFirst = pointsFirst;
  }

}
