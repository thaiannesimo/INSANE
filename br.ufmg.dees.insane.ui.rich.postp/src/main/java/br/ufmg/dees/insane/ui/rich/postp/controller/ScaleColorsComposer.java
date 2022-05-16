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
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.ui.rich.postp.view.PostpView;
import br.ufmg.dees.insane.ui.rich.postp.view.PostpViewState;
import br.ufmg.dees.insane.ui.rich.postp.view.ScaleColorsVisualizable;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import com.jogamp.opengl.GL2;
import com.jogamp.opengl.GLAutoDrawable;
import com.jogamp.opengl.util.gl2.GLUT;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.text.NumberFormat;
import java.util.LinkedList;
import java.util.Locale;

/**
 * The class compose the faces.
 * 
 * @author Samuel Silva Penna
 * @since September 2007
 */
public class ScaleColorsComposer implements Composable {

  private PostpView view;
  private ScaleColorsVisualizable scaleColorsVisualizable;
  private double deltaY;
  private double deltaX;
  private double width;
  private double heigth;

  private GLUT glut = new GLUT();

  public static final String SCALE_COLORS_COMPOSER = "SCALE_COLORS_COMPOSER";

  /**
   * The Constructor method for this class.
   */
  public ScaleColorsComposer() {

  }

  /**
   * The Constructor method for this class.
   * 
   * @param view The view
   * @param model The model
   */
  public ScaleColorsComposer(PostpView view, HalfEdgeDataStructure model) {
    this.view = view;
    this.scaleColorsVisualizable = ((PostpViewState) ((IView) view).getViewState()).getScaleColorsViewState();
  }

  @Override
  public synchronized void compose() {

  }

  public synchronized void draw(Graphics2D g) {

  }

  @Override
  public void display(GLAutoDrawable dr) {
    GL2 gl = dr.getGL().getGL2();
    if (((PostpViewState) this.view.getViewState()).getNodalsPlotContoursViewState().isContourOnOff()
        || ((PostpViewState) this.view.getViewState()).getNodalsPlotContoursViewState().isContourMeshStateOnOff()
        || ((PostpViewState) this.view.getViewState()).getElementsPlotContoursViewState().isContourOnOff()) {
      if (!this.view.getViewState().isInAction()) {

        gl.glPushMatrix();
        gl.glLoadIdentity();

        IPoint3d aux = new IPoint3d(0.0, 0.0, 0.0);
        Point auxView = this.view.getDrawingArea().getViewUnity(aux);
        Point auxView2 = new Point(auxView.x + 1000000, auxView.y + 1000000);
        IPoint3d aux2 = new IPoint3d(this.view.getDrawingArea().getWorldUnity(auxView2));
        deltaY = 35.0 * aux2.distance(aux) / 100000.0;
        deltaX = 1.2 * deltaY / 35.0;

        // getting delta value
        aux = new IPoint3d(this.view.getDrawingArea().getWidth(), 0.0, 0.0);
        auxView = this.view.getDrawingArea().getViewUnity(aux);
        auxView2 = new Point(0, 0);
        aux2 = new IPoint3d(this.view.getDrawingArea().getWorldUnity(auxView2));
        width = aux2.getX();

        // getting delta value
        aux = new IPoint3d(0.0, this.view.getDrawingArea().getHeight(), 0.0);
        auxView = this.view.getDrawingArea().getViewUnity(aux);
        auxView2 = new Point(0, 0);
        aux2 = new IPoint3d(this.view.getDrawingArea().getWorldUnity(auxView2));
        heigth = aux2.getY();

        gl.glLineWidth(1.0f);
        if (this.scaleColorsVisualizable.getScalePosition().equals("Bottom")) {
          drawScaleBotton(dr);
        } else if (this.scaleColorsVisualizable.getScalePosition().equals("Top")) {
          drawScaleTop(dr);
        } else if (this.scaleColorsVisualizable.getScalePosition().equals("Left")) {
          drawScaleLeft(dr);
        } else if (this.scaleColorsVisualizable.getScalePosition().equals("Right")) {
          drawScaleLeft(dr);
        } else {
          drawScaleLeft(dr);
        }

        drawDescription(dr);

        gl.glPopMatrix();
      }
    }
  }

  /**
   * drawScaleLeft.
   * @param dr GLAutoDrawable.
   */
  private void drawScaleLeft(GLAutoDrawable dr) {
    GL2 gl = dr.getGL().getGL2();
    gl.glDisable(GL2.GL_DEPTH_TEST);

    // drawing the values of contour range scale
    NumberFormat f;
    f = NumberFormat.getNumberInstance(Locale.UK);
    f.setMaximumFractionDigits(((PostpViewState) this.view.getViewState()).getFracDigits());

    double positionX = 0.99 * width;
    double positionY = -0.5 * heigth;
    double positionZ = this.view.getDrawingArea().getLimits()[4];

    LinkedList<Color> palette = this.scaleColorsVisualizable.getColorsPalette();
    LinkedList<Double> resLimits = ((PostpController) this.view.getController()).getResLimits();

    gl.glPushMatrix();
    gl.glLoadIdentity();

    for (int i = 0; i < palette.size(); i++) {
      Color color = palette.get(i);
      float[] colors = new float[3];
      color.getRGBColorComponents(colors);
      gl.glColor3f(colors[0], colors[1], colors[2]);

      double lx = deltaX;
      double ly = (double) (deltaY / ((double) palette.size()));
      double oy = (ly * (double) i);

      double t1x = positionX;
      double t1y = positionY + oy;

      double t2x = positionX;
      double t2y = positionY + oy + ly;

      double t3x = positionX + lx;
      double t3y = positionY + oy + ly;

      double t4x = positionX + lx;
      double t4y = positionY + oy;

      gl.glBegin(GL2.GL_POLYGON);
      gl.glVertex3d(t1x, t1y, positionZ);
      gl.glVertex3d(t2x, t2y, positionZ);
      gl.glVertex3d(t3x, t3y, positionZ);
      gl.glVertex3d(t4x, t4y, positionZ);
      gl.glEnd();
      

      if (palette.size() == 32 || i == (palette.size() - 1)) {
        if (!this.view.getViewState().getBgcolor().equals(Color.BLACK)) {
          gl.glColor3f(0.0f, 0.0f, 0.0f);
        } else {
          gl.glColor3f(1.0f, 1.0f, 1.0f);
        }

        gl.glBegin(GL2.GL_LINES);
        gl.glVertex3d(t3x, t1y, positionZ);
        gl.glVertex3d(t3x + 0.25 * lx, t1y, positionZ);
        gl.glEnd();

        if(i==palette.size()-1) {
        	gl.glBegin(GL2.GL_LINES);
            gl.glVertex3d(t3x, t1y+ly, positionZ);
            gl.glVertex3d(t3x + 0.25 * lx, t1y+ly, positionZ);
            gl.glEnd();
        }
        
        gl.glRasterPos3d(t3x + 0.4 * lx, t1y, positionZ);

        String value = "";
        if (resLimits.get(i) > 0) {
          value = "+" + f.format(resLimits.get(i));
        } else {
          value = f.format(resLimits.get(i));
        }
        if(i%2==0) {
        	glut.glutBitmapString(GLUT.BITMAP_9_BY_15, value);
        }else if(i==palette.size()-1) {
        	gl.glRasterPos3d(t3x + 0.4 * lx, t1y+ly, positionZ);
        	glut.glutBitmapString(GLUT.BITMAP_9_BY_15, resLimits.get(i)+"");
        }
      }
      if (palette.size() == 8) {
        if (!this.view.getViewState().getBgcolor().equals(Color.BLACK)) {
          gl.glColor3f(0.0f, 0.0f, 0.0f);
        } else {
          gl.glColor3f(1.0f, 1.0f, 1.0f);
        }

        gl.glBegin(GL2.GL_LINES);
        gl.glVertex3d(t3x, t1y, positionZ);
        gl.glVertex3d(t3x + 0.25 * lx, t1y, positionZ);
        gl.glEnd();

        if(i==palette.size()-1) {
        	gl.glBegin(GL2.GL_LINES);
            gl.glVertex3d(t3x, t1y+ly, positionZ);
            gl.glVertex3d(t3x + 0.25 * lx, t1y+ly, positionZ);
            gl.glEnd();
        }
        
        gl.glRasterPos3d(t3x + 0.4 * lx, t1y, positionZ);

        String value = "";
        if (resLimits.get(i) > 0) {
          value = "+" + f.format(resLimits.get(i));
        } else {
          value = f.format(resLimits.get(i));
        }
        
        	glut.glutBitmapString(GLUT.BITMAP_9_BY_15, value);
       if(i==palette.size()-1) {
        	gl.glRasterPos3d(t3x + 0.4 * lx, t1y+ly, positionZ);
        	glut.glutBitmapString(GLUT.BITMAP_9_BY_15, resLimits.get(i)+"");
        }
      }

    }

    if (this.view.getViewState().getBgcolor().equals(Color.BLACK)) {
      gl.glColor3f(1.0f, 1.0f, 1.0f);
    } else {
      gl.glColor3f(0.0f, 0.0f, 0.0f);
    }
    gl.glBegin(GL2.GL_LINE_LOOP);
    gl.glVertex3d(positionX, positionY, positionZ);
    gl.glVertex3d(positionX, positionY + deltaY, positionZ);
    gl.glVertex3d(positionX + deltaX, positionY + deltaY, positionZ);
    gl.glVertex3d(positionX + deltaX, positionY, positionZ);
    gl.glEnd();

    gl.glPopMatrix();
    gl.glEnable(GL2.GL_DEPTH_TEST);
  }

  /**
   * Draws ScaleBotton.
   * @param dr de
   */
  public void drawScaleBotton(GLAutoDrawable dr) {
    GL2 gl = dr.getGL().getGL2();
    gl.glDisable(GL2.GL_DEPTH_TEST);

    // drawing the values of contour range scale
    NumberFormat f;
    f = NumberFormat.getNumberInstance(Locale.UK);
    f.setMaximumFractionDigits(((PostpViewState) this.view.getViewState()).getFracDigits());

    double positionX = 0.44 * width;
    double positionY = -0.95 * heigth;
    double positionZ = this.view.getDrawingArea().getLimits()[4];

    LinkedList<Color> palette = this.scaleColorsVisualizable.getColorsPalette();
    LinkedList<Double> resLimits = ((PostpController) this.view.getController()).getResLimits();

    gl.glPushMatrix();
    gl.glLoadIdentity();
    boolean pos = true;
    for (int i = 0; i < palette.size(); i++) {
      Color color = palette.get(i);
      float[] colors = new float[3];
      color.getRGBColorComponents(colors);
      gl.glColor3f(colors[0], colors[1], colors[2]);

      double lx = deltaX;
      double ly = (double) (deltaY / ((double) palette.size()));
      double oy = (ly * (double) i);

      double t1x = positionX + oy;
      double t1y = positionY;

      double t2x = positionX + oy + ly;
      double t2y = positionY;

      double t3x = positionX + oy + ly;
      double t3y = positionY + lx;

      double t4x = positionX + oy;
      double t4y = positionY + lx;

      gl.glBegin(GL2.GL_POLYGON);
      gl.glVertex3d(t1x, t1y, positionZ);
      gl.glVertex3d(t2x, t2y, positionZ);
      gl.glVertex3d(t3x, t3y, positionZ);
      gl.glVertex3d(t4x, t4y, positionZ);
      gl.glEnd();

      if (palette.size() == 32 && (i % 4 == 0 || i == (palette.size() - 1))) {
        if (!this.view.getViewState().getBgcolor().equals(Color.BLACK)) {
          gl.glColor3f(0.0f, 0.0f, 0.0f);
        } else {
          gl.glColor3f(1.0f, 1.0f, 1.0f);
        }

        gl.glBegin(GL2.GL_LINES);
        gl.glVertex3d(t1x, t3y, positionZ);
        gl.glVertex3d(t1x, t3y + 0.25 * lx, positionZ);
        gl.glEnd();
        String value = "";
        if (pos) {
          pos = false;
          gl.glRasterPos3d(t1x, t3y + 0.4 * lx, positionZ);

          if (resLimits.get(i) > 0) {
            value = "+" + f.format(resLimits.get(i));
          } else {
            value = f.format(resLimits.get(i));
          }
        } else {
          pos = true;
          gl.glRasterPos3d(t1x, t3y + 0.4 * lx + 1 * lx, positionZ);
          if (resLimits.get(i) > 0) {
            value = "+" + f.format(resLimits.get(i));
          } else {
            value = f.format(resLimits.get(i));
          }
        }
        glut.glutBitmapString(GLUT.BITMAP_HELVETICA_18, value.replace(",", ""));
      }
      if (palette.size() == 8) {
        if (!this.view.getViewState().getBgcolor().equals(Color.BLACK)) {
          gl.glColor3f(0.0f, 0.0f, 0.0f);
        } else {
          gl.glColor3f(1.0f, 1.0f, 1.0f);
        }

        gl.glBegin(GL2.GL_LINES);
        gl.glVertex3d(t1x, t3y, positionZ);
        gl.glVertex3d(t1x, t3y + 0.25 * lx, positionZ);
        gl.glEnd();
        String value = "";
        if (pos) {
          pos = false;
          gl.glRasterPos3d(t1x, t3y + 0.4 * lx, positionZ);
          if (resLimits.get(i) > 0) {
            value = "+" + f.format(resLimits.get(i));
          } else {
            value = f.format(resLimits.get(i));
          }
        } else {
          pos = true;
          gl.glRasterPos3d(t1x, t3y + 0.4 * lx + 1 * lx, positionZ);
          if (resLimits.get(i) > 0) {
            value = "+" + f.format(resLimits.get(i));
          } else {
            value = f.format(resLimits.get(i));
          }
        }
        glut.glutBitmapString(GLUT.BITMAP_HELVETICA_12, value.replace(",", ""));
      }
    }

    if (this.view.getViewState().getBgcolor().equals(Color.BLACK)) {
      gl.glColor3f(1.0f, 1.0f, 1.0f);
    } else {
      gl.glColor3f(0.0f, 0.0f, 0.0f);
    }
    gl.glBegin(GL2.GL_LINE_LOOP);
    gl.glVertex3d(positionX, positionY, positionZ);
    gl.glVertex3d(positionX + deltaY, positionY, positionZ);
    gl.glVertex3d(positionX + deltaY, positionY + deltaX, positionZ);
    gl.glVertex3d(positionX, positionY + deltaX, positionZ);
    gl.glEnd();

    gl.glPopMatrix();
    gl.glEnable(GL2.GL_DEPTH_TEST);
  }

  /**
   * Draws ScaleTop.
   * @param dr dr
   */
  public void drawScaleTop(GLAutoDrawable dr) {
    GL2 gl = dr.getGL().getGL2();
    gl.glDisable(GL2.GL_DEPTH_TEST);

    // drawing the values of contour range scale
    NumberFormat f;
    f = NumberFormat.getNumberInstance(Locale.UK);
    f.setMaximumFractionDigits(((PostpViewState) this.view.getViewState()).getFracDigits());

    double positionX = 0.44 * width;
    double positionY = 0.95 * heigth;
    double positionZ = this.view.getDrawingArea().getLimits()[4];

    LinkedList<Color> palette = this.scaleColorsVisualizable.getColorsPalette();
    LinkedList<Double> resLimits = ((PostpController) this.view.getController()).getResLimits();

    gl.glPushMatrix();
    gl.glLoadIdentity();
    for (int i = 0; i < palette.size(); i++) {
      Color color = palette.get(i);
      float[] colors = new float[3];
      color.getRGBColorComponents(colors);
      gl.glColor3f(colors[0], colors[1], colors[2]);

      double lx = deltaX;
      double ly = (double) (deltaY / ((double) palette.size()));
      double oy = (ly * (double) i);

      double t1x = positionX + oy;
      double t1y = positionY;

      double t2x = positionX + oy + ly;
      double t2y = positionY;

      double t3x = positionX + oy + ly;
      double t3y = positionY + lx;

      double t4x = positionX + oy;
      double t4y = positionY + lx;

      gl.glBegin(GL2.GL_POLYGON);
      gl.glVertex3d(t1x, t1y, positionZ);
      gl.glVertex3d(t2x, t2y, positionZ);
      gl.glVertex3d(t3x, t3y, positionZ);
      gl.glVertex3d(t4x, t4y, positionZ);
      gl.glEnd();

      if (palette.size() == 32 && (i % 4 == 0 || i == (palette.size() - 1))) {
        if (!this.view.getViewState().getBgcolor().equals(Color.BLACK)) {
          gl.glColor3f(0.0f, 0.0f, 0.0f);
        } else {
          gl.glColor3f(1.0f, 1.0f, 1.0f);
        }

        gl.glBegin(GL2.GL_LINES);
        gl.glVertex3d(t1x, t2y, positionZ);
        gl.glVertex3d(t1x, t2y - 0.35 * lx, positionZ);
        gl.glEnd();

        gl.glRasterPos3d(t1x, t2y - 0.7 * lx, positionZ);

        String value = "";
        if (resLimits.get(i) > 0) {
          value = "+" + f.format(resLimits.get(i));
        } else {
          value = f.format(resLimits.get(i));
        }

        glut.glutBitmapString(GLUT.BITMAP_HELVETICA_12, value.replace(",", ""));

      }
      if (palette.size() == 8) {
        if (!this.view.getViewState().getBgcolor().equals(Color.BLACK)) {
          gl.glColor3f(0.0f, 0.0f, 0.0f);
        } else {
          gl.glColor3f(1.0f, 1.0f, 1.0f);
        }

        gl.glBegin(GL2.GL_LINES);
        gl.glVertex3d(t1x, t2y, positionZ);
        gl.glVertex3d(t1x, t2y - 0.35 * lx, positionZ);
        gl.glEnd();

        gl.glRasterPos3d(t1x, t2y - 0.7 * lx, positionZ);

        String value = "";
        if (resLimits.get(i) > 0) {
          value = "+" + f.format(resLimits.get(i));
        } else {
          value = f.format(resLimits.get(i));
        }

        glut.glutBitmapString(GLUT.BITMAP_HELVETICA_12, value.replace(",", ""));

      }
    }

    if (this.view.getViewState().getBgcolor().equals(Color.BLACK)) {
      gl.glColor3f(1.0f, 1.0f, 1.0f);
    } else {
      gl.glColor3f(0.0f, 0.0f, 0.0f);
    }
    gl.glBegin(GL2.GL_LINE_LOOP);
    gl.glVertex3d(positionX, positionY, positionZ);
    gl.glVertex3d(positionX + deltaY, positionY, positionZ);
    gl.glVertex3d(positionX + deltaY, positionY + deltaX, positionZ);
    gl.glVertex3d(positionX, positionY + deltaX, positionZ);
    gl.glEnd();

    gl.glPopMatrix();
    gl.glEnable(GL2.GL_DEPTH_TEST);
  }

  /**
   * Draws Description.
   * @param dr GLAutoDrawable
   */
  public void drawDescription(GLAutoDrawable dr) {
    GL2 gl = dr.getGL().getGL2();
    
    NumberFormat f;
    f = NumberFormat.getNumberInstance(Locale.UK);
    f.setMaximumFractionDigits(((PostpViewState) this.view.getViewState()).getFracDigits());

    double positionX = 0.99 * width;
    double positionY = -0.5 * heigth;
    double positionZ = this.view.getDrawingArea().getLimits()[4];

    if (this.view.getViewState().getBgcolor().equals(Color.BLACK)) {
      gl.glColor3f(1.0f, 1.0f, 1.0f);
    } else {
      gl.glColor3f(0.0f, 0.0f, 0.0f);
    }

    String max = "";
    String min = "";
    LinkedList<Double> resLimits = ((PostpController) this.view.getController()).getResLimits();
    if (resLimits.get(resLimits.size() - 1) > 0) {
      max = "+" + f.format(resLimits.get(resLimits.size() - 1));
    } else {
      max = f.format(resLimits.get(resLimits.size() - 1));
    }

    if (resLimits.get(0) > 0) {
      min = "+" + f.format(resLimits.get(0));
    } else {
      min = f.format(resLimits.get(0));
    }

    gl.glDisable(GL2.GL_DEPTH_TEST);
    gl.glPushMatrix();
    gl.glLoadIdentity();
    String key = this.view.getViewState().getGeneralVisualizable().getKeyValue();
    if (this.scaleColorsVisualizable.getInfoPosition().equals("TL1")) {
      gl.glRasterPos3d(positionX + 0.1 * deltaX, positionY + 1.085 * deltaY, positionZ);
      glut.glutBitmapString(GLUT.BITMAP_HELVETICA_12, "Value: " + key);
      gl.glRasterPos3d(positionX + 0.1 * deltaX, positionY + 1.055 * deltaY, positionZ);
      glut.glutBitmapString(GLUT.BITMAP_HELVETICA_12, "Min.: " + min.replace(",", ""));
      gl.glRasterPos3d(positionX + 0.1 * deltaX, positionY + 1.025 * +deltaY, positionZ);
      glut.glutBitmapString(GLUT.BITMAP_HELVETICA_12, "Max.: " + max.replace(",", ""));
    }
    if (this.scaleColorsVisualizable.getInfoPosition().equals("BL2")) {
      gl.glRasterPos3d(positionX + 0.1 * deltaX, positionY - 0.030 * deltaY, positionZ);
      glut.glutBitmapString(GLUT.BITMAP_HELVETICA_12, "Value: " + key);
      gl.glRasterPos3d(positionX + 0.1 * deltaX, positionY - 0.060 * deltaY, positionZ);
      glut.glutBitmapString(GLUT.BITMAP_HELVETICA_12, "Min.: " + min.replace(",", ""));
      gl.glRasterPos3d(positionX + 0.1 * deltaX, positionY - 0.090 * +deltaY, positionZ);
      glut.glutBitmapString(GLUT.BITMAP_HELVETICA_12, "Max.: " + max.replace(",", ""));
    }
    if (this.scaleColorsVisualizable.getInfoPosition().equals("TR3")) {
      gl.glRasterPos3d(width - 1.74 * positionX + 0.1 * deltaX, positionY + 1.085 * deltaY, positionZ);
      glut.glutBitmapString(GLUT.BITMAP_HELVETICA_12, "Value: " + key);
      gl.glRasterPos3d(width - 1.74 * positionX + 0.1 * deltaX, positionY + 1.055 * deltaY, positionZ);
      glut.glutBitmapString(GLUT.BITMAP_HELVETICA_12, "Min.: " + min.replace(",", ""));
      gl.glRasterPos3d(width - 1.74 * positionX + 0.1 * deltaX, positionY + 1.025 * +deltaY, positionZ);
      glut.glutBitmapString(GLUT.BITMAP_HELVETICA_12, "Max.: " + max.replace(",", ""));
    }
    if (this.scaleColorsVisualizable.getInfoPosition().equals("BR4")) {
      gl.glRasterPos3d(width - 1.74 * positionX + 0.1 * deltaX, positionY - 0.030 * deltaY, positionZ);
      glut.glutBitmapString(GLUT.BITMAP_HELVETICA_12, "Value: " + key);
      gl.glRasterPos3d(width - 1.74 * positionX + 0.1 * deltaX, positionY - 0.060 * deltaY, positionZ);
      glut.glutBitmapString(GLUT.BITMAP_HELVETICA_12, "Min.: " + min.replace(",", ""));
      gl.glRasterPos3d(width - 1.74 * positionX + 0.1 * deltaX, positionY - 0.090 * +deltaY, positionZ);
      glut.glutBitmapString(GLUT.BITMAP_HELVETICA_12, "Max.: " + max.replace(",", ""));
    }

    gl.glPopMatrix();
    gl.glEnable(GL2.GL_DEPTH_TEST);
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
    return ScaleColorsComposer.SCALE_COLORS_COMPOSER;
  }

  @Override
  public boolean contains(IPoint3d arg0) {
    // TODO Auto-generated method stub
    return false;
  }

  @Override
  public void deSelectAll() {

  }

  @Override
  public Visualizable getVisualizable() {
    return this.scaleColorsVisualizable;
  }

  @Override
  public void setVisualizable(Visualizable visualizable) {
    this.scaleColorsVisualizable = (ScaleColorsVisualizable) visualizable;
  }

  @Override
  public HalfEdgeDataStructure getDataStructure() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public boolean isOn() {
    // TODO Auto-generated method stub
    return false;
  }

  @Override
  public void removeAll() {
    // TODO Auto-generated method stub

  }

  @Override
  public void setDataStructure(HalfEdgeDataStructure dataStructure) {
    // TODO Auto-generated method stub
  }

  @Override
  public void setIsOn(boolean isOn) {
    // TODO Auto-generated method stub
  }

}