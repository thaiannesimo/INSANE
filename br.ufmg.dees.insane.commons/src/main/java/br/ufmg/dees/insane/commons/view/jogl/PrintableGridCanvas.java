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

package br.ufmg.dees.insane.commons.view.jogl;

import br.ufmg.dees.insane.util.geometry.IPoint3d;

import com.jogamp.opengl.GL;
import com.jogamp.opengl.GL2;
import com.jogamp.opengl.GLCapabilities;
import com.jogamp.opengl.GLEventListener;
import com.jogamp.opengl.awt.GLCanvas;
import com.jogamp.opengl.glu.GLU;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Point;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.awt.event.MouseWheelListener;

/**
 * @author Samuel Penna, Roque Pitangueira.
 * @since October 2008.
 */
public abstract class PrintableGridCanvas extends GLCanvas
    implements MouseListener, MouseMotionListener, MouseWheelListener, GLEventListener {

  private static final long serialVersionUID = 1L;

  // private Point viewPoint = new Point();
  private boolean isGridOn = false;
  private Color gridColor = Color.black;
  private boolean isSnapOn = false;
  private double[] zoom = new double[32];
  private boolean firstZoom = true;
  private boolean drawRect = false;
  private boolean distort = false;
  private IView view;

  // World max and min coords ;
  private double xMin = 0.0;
  private double xMax = 0.0;
  private double yMin = 0.0;
  private double yMax = 0.0;
  private double zMin = 0.0;
  private double zMax = 0.0;
  // World max and min coords ;
  private double xLimMin = 0.0;
  private double xLimMax = 0.0;
  private double yLimMin = 0.0;
  private double yLimMax = 0.0;
  private double zLimMin = 0.0;
  private double zLimMax = 0.0;
  // World dimesions
  private double xDim = 1.0;
  private double yDim = 1.0;
  private double zDim = 1.0;
  // World origin
  private double oX;
  private double oY;
  private double oZ;

  // World max and min grid ;
  private double xGridMin = -10.0;
  private double xGridMax = 10.0;
  private double yGridMin = -10.0;
  private double yGridMax = 10.0;
  private double zGridMin = -10.0;
  private double zGridMax = 10.0;
  private double gridIncX = 5;
  private double gridIncY = 5;
  private double gridIncZ = 5;

  /**
   * The constructor of this class.
   * 
   * @param caps the jogl capabilities.
   * @param view the view.
   */
  public PrintableGridCanvas(GLCapabilities caps, IView view) {
    super(caps);
    this.view = view;
    this.addMouseListener(this);
    this.addMouseWheelListener(this);
    this.addMouseMotionListener(this);
    this.setCursor(new Cursor(Cursor.CROSSHAIR_CURSOR));
    setupJOGL();
  }

  /**
   * Set up the jogl configurations.
   */
  private void setupJOGL() {
    this.addGLEventListener(this);
  }

  /**
   * This method will be executed on any trasform change, it must be implemented
   * by inherited classes in order to adjust its drawing to the new trasform.
   */
  public abstract void recompose();

  /**
   * Snaps point to Grid.
   * 
   * @param po the view point.
   * @return the point.
   */
  protected IPoint3d snap(IPoint3d po) {
    IPoint3d p = new IPoint3d(po);
    IPoint3d inc = new IPoint3d(gridIncX, gridIncY, gridIncZ);

    double x = (p.getX() / inc.getX());
    double y = (p.getY() / inc.getY());
    double z = (p.getZ() / inc.getZ());

    x = Math.round(x);
    y = Math.round(y);
    z = Math.round(z);

    p.setX(x * inc.getX());
    p.setY(y * inc.getY());
    p.setZ(z * inc.getZ());

    return p;
  }

  /**
   * @param gl graphic library.
   */
  protected void drawGrid(GL2 gl) {
    //
    // FloatBuffer lineRange = FloatBuffer.allocate(2);
    // float actualLineWidth;
    //
    // gl.glGetFloatv(GL.GL_LINE_WIDTH_RANGE, lineRange);
    //
    // float minLineWidth = lineRange.get(0);
    // float maxLineWidth = lineRange.get(1);
    //
    // System.out.println(minLineWidth);

    if (isGridOn()) {
      gl.glLineWidth(1f);
      gl.glEnable(GL.GL_BLEND);
      gl.glBlendFunc(GL.GL_SRC_ALPHA, GL.GL_ONE_MINUS_SRC_ALPHA);

      // desenha grid do plano XY com z=0
      float[] colors = new float[3];
      this.view.getViewState().getGridColor().getRGBColorComponents(colors);
      gl.glColor4d(colors[0], colors[1], colors[2], 0.5);
      // gl.glColor4d(0.0, 0.0, 0.3, 0.7);
      int cont = 0;
      for (double i = 0.0; i <= xGridMax; i += gridIncX) {
        gl.glBegin(GL.GL_LINES);
        gl.glVertex3d(0.0 + (gridIncX * cont), yGridMin, 0.0);
        gl.glVertex3d(0.0 + (gridIncX * cont), yGridMax, 0.0);

        gl.glVertex3d(0.0 - (gridIncX * cont), yGridMin, 0.0);
        gl.glVertex3d(0.0 - (gridIncX * cont), yGridMax, 0.0);
        gl.glEnd();
        cont++;
      }

      cont = 0;
      for (double i = 0.0; i <= yGridMax; i += gridIncY) {
        gl.glBegin(GL.GL_LINES);
        gl.glVertex3d(xGridMin, 0.0 + (gridIncY * cont), 0.0);
        gl.glVertex3d(xGridMax, 0.0 + (gridIncY * cont), 0.0);

        gl.glVertex3d(xGridMin, 0.0 - (gridIncY * cont), 0.0);
        gl.glVertex3d(xGridMax, 0.0 - (gridIncY * cont), 0.0);
        gl.glEnd();
        cont++;
      }

      // gl.glColor4d(0.0, 0.0, 1.0, 0.3);
      gl.glBegin(GL.GL_LINES);
      gl.glVertex3d(xGridMin, yGridMin, 0.0);
      gl.glVertex3d(xGridMax, yGridMin, 0.0);

      gl.glVertex3d(xGridMax, yGridMin, 0.0);
      gl.glVertex3d(xGridMax, yGridMax, 0.0);

      gl.glVertex3d(xGridMax, yGridMax, 0.0);
      gl.glVertex3d(xGridMin, yGridMax, 0.0);

      gl.glVertex3d(xGridMin, yGridMax, 0.0);
      gl.glVertex3d(xGridMin, yGridMin, 0.0);
      gl.glEnd();

      // //desenha grid do plano XZ com z=0
      // gl.glColor4d(0.3, 0.3, 0.3, 0.7);
      // //gl.glColor4d(0.0, 1.0, 0.0, 0.3);
      // cont = 0;
      // for (double i = 0.0; i <= xGridMax; i += gridIncX) {
      // gl.glBegin(GL.GL_LINES);
      // gl.glVertex3d(0.0 + (gridIncX * cont), 0.0, zGridMin);
      // gl.glVertex3d(0.0 + (gridIncX * cont), 0.0, zGridMax);
      //
      // gl.glVertex3d(0.0 - (gridIncX * cont), 0.0, zGridMin);
      // gl.glVertex3d(0.0 - (gridIncX * cont), 0.0, zGridMax);
      // gl.glEnd();
      // cont++;
      // }
      //
      // cont = 0;
      // for (double i = 0.0; i <= zGridMax; i += gridIncZ) {
      // gl.glBegin(GL.GL_LINES);
      // gl.glVertex3d(xGridMin , 0.0, 0.0 + (gridIncZ * cont));
      // gl.glVertex3d(xGridMax , 0.0, 0.0 + (gridIncZ * cont));
      //
      // gl.glVertex3d(xGridMin , 0.0, 0.0 - (gridIncZ * cont));
      // gl.glVertex3d(xGridMax , 0.0, 0.0 - (gridIncZ * cont));
      // gl.glEnd();
      // cont++;
      // }
      //
      // gl.glColor4d(0.0, 1.0, 0.0, 0.3);
      // gl.glBegin(GL.GL_LINES);
      // gl.glVertex3d(xGridMin , 0.0, zGridMin);
      // gl.glVertex3d(xGridMax , 0.0, zGridMin);
      //
      // gl.glVertex3d(xGridMax , 0.0, zGridMin);
      // gl.glVertex3d(xGridMax , 0.0, zGridMax);
      //
      // gl.glVertex3d(xGridMax , 0.0, zGridMax);
      // gl.glVertex3d(xGridMin , 0.0, zGridMax);
      //
      // gl.glVertex3d(xGridMin , 0.0, zGridMax);
      // gl.glVertex3d(xGridMin , 0.0, zGridMin);
      // gl.glEnd();
      //
      //
      // //desenha grid do plano YZ com z=0
      // gl.glColor4d(0.3, 0.3, 0.3, 0.7);
      // //gl.glColor4d(0.0, 1.0, 0.0, 0.3);
      // cont = 0;
      // for (double i = 0.0; i <= yGridMax; i += gridIncY) {
      // gl.glBegin(GL.GL_LINES);
      // gl.glVertex3d(0.0, 0.0 + (gridIncY * cont), zGridMin);
      // gl.glVertex3d(0.0, 0.0 + (gridIncY * cont), zGridMax);
      //
      // gl.glVertex3d(0.0, 0.0 - (gridIncY * cont), zGridMin);
      // gl.glVertex3d(0.0, 0.0 - (gridIncY * cont), zGridMax);
      // gl.glEnd();
      // cont++;
      // }
      //
      // cont = 0;
      // for (double i = 0.0; i <= zGridMax; i += gridIncZ) {
      // gl.glBegin(GL.GL_LINES);
      // gl.glVertex3d(0.0, yGridMin , 0.0 + (gridIncZ * cont));
      // gl.glVertex3d(0.0, yGridMax , 0.0 + (gridIncZ * cont));
      //
      // gl.glVertex3d(0.0, yGridMin , 0.0 - (gridIncZ * cont));
      // gl.glVertex3d(0.0, yGridMax , 0.0 - (gridIncZ * cont));
      // gl.glEnd();
      // cont++;
      // }
      //
      // gl.glColor4d(1.0, 0.0, 0.0, 0.3);
      // gl.glBegin(GL.GL_LINES);
      // gl.glVertex3d(0.0, yGridMin , zGridMin);
      // gl.glVertex3d(0.0, yGridMax , zGridMin);
      //
      // gl.glVertex3d(0.0, yGridMax , zGridMin);
      // gl.glVertex3d(0.0, yGridMax , zGridMax);
      //
      // gl.glVertex3d(0.0, yGridMax , zGridMax);
      // gl.glVertex3d(0.0, yGridMin , zGridMax);
      //
      // gl.glVertex3d(0.0, yGridMin , zGridMax);
      // gl.glVertex3d(0.0, yGridMin , zGridMin);
      // gl.glEnd();

      colors = new float[3];
      Color c = new Color(100, 0, 0);
      c.getRGBColorComponents(colors);
      gl.glColor4d(colors[0], colors[1], colors[2], 0.5);
      gl.glBegin(GL.GL_LINES);
      gl.glVertex3d(0.0, yGridMin, 0.0);
      gl.glVertex3d(0.0, yGridMax, 0.0);
      gl.glEnd();

      colors = new float[3];
      c = new Color(0, 0, 100);
      c.getRGBColorComponents(colors);
      gl.glColor4d(colors[0], colors[1], colors[2], 0.5);
      gl.glBegin(GL.GL_LINES);
      gl.glVertex3d(xGridMin, 0.0, 0.0);
      gl.glVertex3d(xGridMax, 0.0, 0.0);
      gl.glEnd();

      gl.glDisable(GL.GL_BLEND);

    }

  }

  /**
   * @param gl graphic library.
   */
  protected void drawGrid3D(GL2 gl) {

    if (isGridOn()) {
      gl.glColor4d(0.3, 0.3, 0.3, 0.7);
      gl.glLineWidth(1f);
      gl.glEnable(GL.GL_BLEND);
      gl.glBlendFunc(GL.GL_SRC_ALPHA, GL.GL_ONE_MINUS_SRC_ALPHA);

      int zCont = 0;
      for (double j = zGridMin; j <= zGridMax; j += gridIncZ) {
        int cont = 0;
        for (double i = yGridMin; i <= xGridMax; i += gridIncX) {
          gl.glBegin(GL.GL_LINES);
          gl.glVertex3d(xGridMin + (gridIncX * cont), yGridMin, zGridMin + (gridIncZ * zCont));
          gl.glVertex3d(xGridMin + (gridIncX * cont), yGridMax, zGridMin + (gridIncZ * zCont));
          gl.glEnd();
          cont++;
        }
        zCont++;
      }

      zCont = 0;
      for (double j = zGridMin; j <= zGridMax; j += gridIncZ) {
        int cont = 0;
        for (double i = xGridMin; i <= yGridMax; i += gridIncY) {
          gl.glBegin(GL.GL_LINES);
          gl.glVertex3d(xGridMin, yGridMin + (gridIncX * cont), zGridMin + (gridIncZ * zCont));
          gl.glVertex3d(xGridMax, yGridMin + (gridIncX * cont), zGridMin + (gridIncZ * zCont));
          gl.glEnd();
          cont++;
        }
        zCont++;
      }

      int xCont = 0;
      for (double j = xGridMin; j <= xGridMax; j += gridIncX) {
        int cont = 0;
        for (double i = xGridMin; i <= yGridMax; i += gridIncY) {
          gl.glBegin(GL.GL_LINES);
          gl.glVertex3d(xGridMin + (gridIncX * xCont), yGridMin + (gridIncX * cont), zGridMin);
          gl.glVertex3d(xGridMin + (gridIncX * xCont), yGridMin + (gridIncX * cont), zGridMax);
          gl.glEnd();
          cont++;
        }
        xCont++;
      }
      gl.glDisable(GL.GL_BLEND);
    }

  }

  /**
   * Compute a standard unity of world in view space.
   * 
   * @param pw world point.
   * @return view point.
   */
  public Point getViewUnity(IPoint3d pw) {
    int xv = 0;
    int yv = 0;

    double xmn = 0.0;
    double xmx = 0.0;
    double ymn = 0.0;
    double ymx = 0.0;

    if (this.getBounds().width <= this.getBounds().height) {
      xmn = this.xMin;
      xmx = this.xMax;
      ymn = this.yMin * this.getBounds().height / this.getBounds().width;
      ymx = this.yMax * this.getBounds().height / this.getBounds().width;
    } else {
      xmn = this.xMin * this.getBounds().width / this.getBounds().height;
      xmx = this.xMax * this.getBounds().width / this.getBounds().height;
      ymn = this.yMin;
      ymx = this.yMax;
    }

    xv = (int) ((pw.getX() - xmn) * ((this.getBounds().getMaxX() - this.getBounds().getMinX()) / (xmx - xmn))
        + (this.getBounds().getMinX()));
    yv = -((int) ((pw.getY() - ymn) * ((this.getBounds().getMaxY() - this.getBounds().getMinY()) / (ymx - ymn))
        + (this.getBounds().getMinY())) - this.getBounds().height);

    return new Point(xv, yv);
  }

  /**
   * Compute a standard unity of view in world space.
   * 
   * @param p view point.
   * @return world point.
   */
  public IPoint3d getWorldUnity(Point p) {
    double xw = 0;
    double yw = 0;
    if (this.getBounds().width <= this.getBounds().height) {
      xw = (p.x - this.getBounds().getMinX())
          * ((this.xMax - this.xMin) / (this.getBounds().getMaxX() - this.getBounds().getMinX())) + (this.xMin);
      yw = -(this.getBounds().getHeight() / this.getBounds().getWidth()) * ((p.y - this.getBounds().getMinY())
          * ((this.yMax - this.yMin) / (this.getBounds().getMaxY() - this.getBounds().getMinY())) + (this.yMin));
    } else {
      xw = (this.getBounds().getWidth() / this.getBounds().getHeight()) * ((p.x - this.getBounds().getMinX())
          * ((this.xMax - this.xMin) / (this.getBounds().getMaxX() - this.getBounds().getMinX())) + (this.xMin));
      yw = -((p.y - this.getBounds().getMinY())
          * ((this.yMax - this.yMin) / (this.getBounds().getMaxY() - this.getBounds().getMinY())) + (this.yMin));
    }
    return new IPoint3d(xw, yw, 0.0);
  }

  /**
   * Setup limits.
   * 
   * @param gl gl
   * @param glu glu.
   */
  public void setUpLimits(GL2 gl, GLU glu) {
    // gl.glScaled(100000, 100000,100000);
    int width = this.getBounds().width;
    int height = this.getBounds().height;
    if (this.view.getViewState().isPerspectiveOn()) {
      width = this.getBounds().width;
      height = this.getBounds().height;
      glu.gluPerspective(60.0f, (float) (width) / (float) (height), 1, 100);
      glu.gluLookAt(0, 0, this.getZDim() / 2.0, 0, 0, 0, 0, 1, 0);
    } else if (!distort) {
      // computing delta value;
      IPoint3d aux = new IPoint3d(0.0, 0.0, 0.0);
      Point auxView = ((IView) this.getView()).getDrawingArea().getViewUnity(aux);
      Point auxView2 = new Point(auxView.x + 1, auxView.y + 1);
      IPoint3d aux2 = new IPoint3d(((IView) this.getView()).getDrawingArea().getWorldUnity(auxView2));
      double delta = aux2.distance(aux);

      // Avoid infinity scale.
      if (this.xMin == 0.0) {
        this.xMin = this.xMin - delta;
      }
      if (this.yMin == 0.0) {
        this.yMin = this.yMin - delta;
      }
      if (this.zMin == 0.0) {
        this.zMin = this.zMin - delta;
      }
      if (this.xMax == 0.0) {
        this.xMax = this.xMax + delta;
      }
      if (this.yMax == 0.0) {
        this.yMax = this.yMin + delta;
      }
      if (this.zMin == 0.0) {
        this.zMin = this.zMin + delta;
      }

      if (this.getBounds().width <= this.getBounds().height) {
        double xmn = this.xMin;
        double xmx = this.xMax;
        double ymn = this.yMin * this.getBounds().height / this.getBounds().width;
        double ymx = this.yMax * this.getBounds().height / this.getBounds().width;
        double zmn = this.zMin;
        double zmx = this.zMax;
        gl.glOrtho(xmn, xmx, ymn, ymx, zmn, zmx);
      } else {
        double xmn = this.xMin * this.getBounds().width / this.getBounds().height;
        double xmx = this.xMax * this.getBounds().width / this.getBounds().height;
        double ymn = this.yMin;
        double ymx = this.yMax;
        double zmn = this.zMin;
        double zmx = this.zMax;
        gl.glOrtho(xmn, xmx, ymn, ymx, zmn, zmx);
      }
    } else {
      gl.glOrtho(xLimMin, xLimMax, yLimMin, yLimMax, zLimMin, zLimMax);
    }
  }

  /**
   * @return the limits.
   */
  public double[] getLimits() {
    double[] limits = new double[6];
    limits[0] = oX;
    limits[1] = oY;
    limits[2] = oZ;
    limits[3] = xDim;
    limits[4] = yDim;
    limits[5] = zDim;
    return limits;
  }

  /**
   * @return the limits.
   */
  public double[] getLimitsDistort() {
    double[] limits = new double[6];
    limits[0] = xLimMin;
    limits[1] = xLimMax;
    limits[2] = yLimMin;
    limits[3] = yLimMax;
    limits[4] = zLimMin;
    limits[5] = zLimMax;
    return limits;
  }

  /**
   * @param oX x origin.
   * @param oY y origin.
   * @param oZ z origin.
   * @param xDim x dimension.
   * @param yDim y dimension.
   * @param zDim z dimension.
   */
  public void setLimits(double oX, double oY, double oZ, double xDim, double yDim, double zDim) {
    this.oX = oX;
    this.oY = oY;
    this.oZ = oZ;
    this.xDim = xDim;
    this.yDim = yDim;
    this.zDim = zDim;

    xMin = oX - xDim / 2.0;
    xMax = oX + xDim / 2.0;
    yMin = oY - yDim / 2.0;
    yMax = oY + yDim / 2.0;
    zMin = oZ - zDim / 2.0;
    zMax = oZ + zDim / 2.0;
  }

  /**
   * @param limits the limits origin and dimensions.
   */
  public void setLimits(double[] limits) {
    this.xLimMin = limits[0];
    this.xLimMax = limits[1];
    this.yLimMin = limits[2];
    this.yLimMax = limits[3];
    this.zLimMin = limits[4];
    this.zLimMax = limits[5];
  }

  /**
   * @param xDim x limits.
   * @param yDim y limits
   * @param zDim z limits
   */
  public void setLimits(double xDim, double yDim, double zDim) {
    this.xDim = xDim;
    this.yDim = yDim;
    this.zDim = zDim;
    if (xDim / 2.0 > yDim / 2.0) {
      xMin = (-xDim / 2.0);
      xMax = (xDim / 2.0);
      yMin = (-xDim / 2.0);
      yMax = (xDim / 2.0);
      zMin = (-zDim / 2.0);
      zMax = (zDim / 2.0);
    } else {
      xMin = (-yDim / 2.0);
      xMax = (yDim / 2.0);
      yMin = (-yDim / 2.0);
      yMax = (yDim / 2.0);
      zMin = (-zDim / 2.0);
      zMax = (zDim / 2.0);
    }
  }

  /**
   * Return the boolean.
   * 
   * @return the isGridOn the boolean.
   */
  public boolean isGridOn() {
    return isGridOn;
  }

  /**
   * Set the boolean to isGridOn.
   * 
   * @param isGridOn the isGridOn to set
   */
  public void setGridOn(boolean isGridOn) {
    this.isGridOn = isGridOn;
  }

  /**
   * Return the Color.
   * 
   * @return the gridColor the Color.
   */
  public Color getGridColor() {
    return gridColor;
  }

  /**
   * Set the Color to gridColor.
   * 
   * @param gridColor the gridColor to set
   */
  public void setGridColor(Color gridColor) {
    this.gridColor = gridColor;
  }

  /**
   * Return the double.
   * 
   * @return the gridIncX the double.
   */
  public double getGridIncX() {
    return gridIncX;
  }

  /**
   * Set the double to gridIncX.
   * 
   * @param gridIncX the gridIncX to set
   */
  public void setGridIncX(double gridIncX) {
    this.gridIncX = gridIncX;
  }

  /**
   * Return the double.
   * 
   * @return the gridIncY the double.
   */
  public double getGridIncY() {
    return gridIncY;
  }

  /**
   * Set the double to gridIncY.
   * 
   * @param gridIncY the gridIncY to set
   */
  public void setGridIncY(double gridIncY) {
    this.gridIncY = gridIncY;
  }

  /**
   * Return the double.
   * 
   * @return the gridIncZ the double.
   */
  public double getGridIncZ() {
    return gridIncZ;
  }

  /**
   * Set the double to gridIncZ.
   * 
   * @param gridIncZ the gridIncZ to set
   */
  public void setGridIncZ(double gridIncZ) {
    this.gridIncZ = gridIncZ;
  }

  /**
   * Return the double.
   * 
   * @return the xGridMax the double.
   */
  public double getXGridMax() {
    return xGridMax;
  }

  /**
   * Set the double to gridIncX.
   * 
   * @param xGridMax the xGridMax to set
   */
  public void setXGridMax(double xGridMax) {
    this.xGridMax = xGridMax;
  }

  /**
   * Return the double.
   * 
   * @return the yGridMax the double.
   */
  public double getYGridMax() {
    return yGridMax;
  }

  /**
   * Set the double to yGridMax.
   * 
   * @param yGridMax the yGridMax to set
   */
  public void setYGridMax(double yGridMax) {
    this.yGridMax = yGridMax;
  }

  /**
   * Return the double.
   * 
   * @return the zGridMax the double.
   */
  public double getZGridMax() {
    return zGridMax;
  }

  /**
   * Set the double to zGridMax.
   * 
   * @param zGridMax the zGridMax to set
   */
  public void setZGridMax(double zGridMax) {
    this.zGridMax = zGridMax;
  }

  /**
   * Return the double.
   * 
   * @return the xGridMin the double.
   */
  public double getXGridMin() {
    return xGridMin;
  }

  /**
   * Set the double to gridIncX.
   * 
   * @param xGridMin the xGridMin to set
   */
  public void setXGridMin(double xGridMin) {
    this.xGridMin = xGridMin;
  }

  /**
   * Return the double.
   * 
   * @return the yGridMin the double.
   */
  public double getYGridMin() {
    return yGridMin;
  }

  /**
   * Set the double to yGridMin.
   * 
   * @param yGridMin the yGridMin to set
   */
  public void setYGridMin(double yGridMin) {
    this.yGridMin = yGridMin;
  }

  /**
   * Return the double.
   * 
   * @return the zGridMin the double.
   */
  public double getZGridMin() {
    return zGridMin;
  }

  /**
   * Set the double to zGridMin.
   * 
   * @param zGridMin the zGridMin to set
   */
  public void setZGridMin(double zGridMin) {
    this.zGridMin = zGridMin;
  }

  /**
   * Return the boolean.
   * 
   * @return the isSnapOn the boolean.
   */
  public boolean isSnapOn() {
    return isSnapOn;
  }

  /**
   * Set the boolean to isSnapOn.
   * 
   * @param isSnapOn the isSnapOn to set
   */
  public void setSnapOn(boolean isSnapOn) {
    this.isSnapOn = isSnapOn;
  }

  /**
   * Return the double[].
   * 
   * @return the zoom the double[].
   */
  public double[] getZoom() {
    return zoom;
  }

  /**
   * Set the double[] to zoom.
   * 
   * @param zoom the zoom to set
   */
  public void setZoom(double[] zoom) {
    this.zoom = zoom;
  }

  /**
   * Return the boolean.
   * 
   * @return the firstZoom the boolean.
   */
  public boolean isFirstZoom() {
    return firstZoom;
  }

  /**
   * Set the boolean to firstZoom.
   * 
   * @param firstZoom the firstZoom to set
   */
  public void setFirstZoom(boolean firstZoom) {
    this.firstZoom = firstZoom;
  }

  /**
   * Return the boolean.
   * 
   * @return the drawRect the boolean.
   */
  public boolean isDrawRect() {
    return drawRect;
  }

  /**
   * Set the boolean to drawRect.
   * 
   * @param drawRect the drawRect to set
   */
  public void setDrawRect(boolean drawRect) {
    this.drawRect = drawRect;
  }

  /**
   * Return the IViewJOGL.
   * 
   * @return the view the IViewJOGL.
   */
  public IView getView() {
    return view;
  }

  /**
   * Set the IViewJOGL to view.
   * 
   * @param view the view to set
   */
  public void setView(IView view) {
    this.view = view;
  }

  /**
   * Return the double.
   * 
   * @return the xMin the double.
   */
  public double getXMin() {
    return xMin;
  }

  /**
   * Set the double to min.
   * 
   * @param min the xMin to set
   */
  public void setXMin(double min) {
    xMin = min;
  }

  /**
   * Return the double.
   * 
   * @return the xMax the double.
   */
  public double getXMax() {
    return xMax;
  }

  /**
   * Set the double to max.
   * 
   * @param max the xMax to set
   */
  public void setXMax(double max) {
    xMax = max;
  }

  /**
   * Return the double.
   * 
   * @return the yMin the double.
   */
  public double getYMin() {
    return yMin;
  }

  /**
   * Set the double to min.
   * 
   * @param min the yMin to set
   */
  public void setYMin(double min) {
    yMin = min;
  }

  /**
   * Return the double.
   * 
   * @return the yMax the double.
   */
  public double getYMax() {
    return yMax;
  }

  /**
   * Set the double to max.
   * 
   * @param max the yMax to set
   */
  public void setYMax(double max) {
    yMax = max;
  }

  /**
   * Return the double.
   * 
   * @return the zMin the double.
   */
  public double getZMin() {
    return zMin;
  }

  /**
   * Set the double to min.
   * 
   * @param min the zMin to set
   */
  public void setZMin(double min) {
    zMin = min;
  }

  /**
   * Return the double.
   * 
   * @return the zMax the double.
   */
  public double getZMax() {
    return zMax;
  }

  /**
   * Set the double to max.
   * 
   * @param max the zMax to set
   */
  public void setZMax(double max) {
    zMax = max;
  }

  /**
   * Return the double.
   * 
   * @return the yDim the double.
   */
  public double getYDim() {
    return yDim;
  }

  /**
   * Set the double to dim.
   * 
   * @param dim the yDim to set
   */
  public void setYDim(double dim) {
    yDim = dim;
  }

  /**
   * Return the double.
   * 
   * @return the zDim the double.
   */
  public double getZDim() {
    return zDim;
  }

  /**
   * Set the double to dim.
   * 
   * @param dim the zDim to set
   */
  public void setZDim(double dim) {
    zDim = dim;
  }

  /**
   * Return the boolean.
   * 
   * @return the distort the boolean.
   */
  public boolean isDistort() {
    return distort;
  }

  /**
   * Set the boolean to distort.
   * 
   * @param distort the distort to set
   */
  public void setDistort(boolean distort) {
    this.distort = distort;
  }

}
