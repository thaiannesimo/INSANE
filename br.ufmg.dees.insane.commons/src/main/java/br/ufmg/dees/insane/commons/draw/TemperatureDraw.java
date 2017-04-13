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

package br.ufmg.dees.insane.commons.draw;

import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import com.jogamp.opengl.GL2;

import java.awt.Color;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.Shape;

/**
 * TemperatureDraw class.
 * @author Debora Cordeiro, Tulio Antunes
 * @since March 2013
 */
public abstract class TemperatureDraw extends Draw {

  private IPoint3d vo;
  private float width = 4.0f;
  private IMatrix m;
  private double delta;

  /**
   * Inner class DY.
   */
  public static class Dxp extends TemperatureDraw {

    /**
     * Constructor.
     * 
     * @param vo vo
     * @param view view
     * @param m the Matrix m
     * @param represents represents
     */
    public Dxp(IPoint3d vo, IView view, Object represents, IMatrix m) {
      this.setVo(vo);
      this.setView(view);
      this.setRepresents(represents);
      this.setColor(Color.YELLOW);
      this.setM(m);
      this.setDelta(2 * (((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit()));
    }

    @Override
    public void draw(GL2 gl) {

      if (isBlend()) {
        gl.glEnable(GL2.GL_BLEND);
        gl.glBlendFunc(GL2.GL_SRC_ALPHA, GL2.GL_ONE_MINUS_SRC_ALPHA);
        gl.glHint(GL2.GL_LINE_SMOOTH_HINT, GL2.GL_DONT_CARE);
      } else {
        gl.glEnable(GL2.GL_DEPTH_TEST);
      }

      gl.glLineWidth(0.5f);
      gl.glBegin(GL2.GL_LINES);

      if (isBlend()) {
        float[] colors = new float[3];
        this.getColor().getRGBColorComponents(colors);
        gl.glColor4f(colors[0], colors[1], colors[2], this.getIntensity());
      } else {
        float[] colors = new float[3];
        this.getColor().getRGBColorComponents(colors);
        gl.glColor3f(colors[0], colors[1], colors[2]);
      }

      // Center Arrows
      IPoint3d p1 = new IPoint3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ());
      p1 = translate(p1);
      p1 = rotate(p1);
      p1 = translateBack(p1);

      double delta = this.getDelta();
      IPoint3d p20 = new IPoint3d(this.getVo().getX(), this.getVo().getY() - delta / 3, this.getVo().getZ());
      p20 = translate(p20);
      p20 = rotate(p20);
      p20 = translateBack(p20);

      gl.glEnd();
      gl.glBegin(GL2.GL_LINE_STRIP);

      for (int i = 0; i < 360; i += 18) {

        double degInRad = 2.0 * Math.PI * i / 360.0;
        IPoint3d p2 = new IPoint3d(this.getVo().getX() + Math.sin(degInRad) / 50,
            this.getVo().getY() - delta / 3 - degInRad / 30, this.getVo().getZ());

        p2 = translate(p2);
        p2 = rotate(p2);
        p2 = translateBack(p2);

        gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());

      }

      gl.glEnd();
      gl.glBegin(GL2.GL_LINES);

      IPoint3d p3 = new IPoint3d(this.getVo().getX() + delta / 10, this.getVo().getY() - delta / 3,
          this.getVo().getZ());
      p3 = translate(p3);
      p3 = rotate(p3);
      p3 = translateBack(p3);

      IPoint3d p4 = new IPoint3d(this.getVo().getX() - delta / 10, this.getVo().getY() - delta / 3,
          this.getVo().getZ());
      p4 = translate(p4);
      p4 = rotate(p4);
      p4 = translateBack(p4);

      gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
      gl.glVertex3d(p20.getX(), p20.getY(), p20.getZ());
      gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
      gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
      gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
      gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());

      // Right Arrow

      IPoint3d p5 = new IPoint3d(this.getVo().getX() + delta, this.getVo().getY(), this.getVo().getZ());
      p5 = translate(p5);
      p5 = rotate(p5);
      p5 = translateBack(p5);

      IPoint3d p21 = new IPoint3d(this.getVo().getX() + delta, this.getVo().getY() - delta / 3, this.getVo().getZ());
      p21 = translate(p21);
      p21 = rotate(p21);
      p21 = translateBack(p21);

      gl.glEnd();
      gl.glBegin(GL2.GL_LINE_STRIP);

      for (int i = 0; i < 360; i += 18) {
        double degInRad = 2.0 * Math.PI * i / 360.0;
        IPoint3d p6 = new IPoint3d(this.getVo().getX() + delta + Math.sin(degInRad) / 50,
            this.getVo().getY() - delta / 3 - degInRad / 30, this.getVo().getZ());

        p6 = translate(p6);
        p6 = rotate(p6);
        p6 = translateBack(p6);

        gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());

      }

      gl.glEnd();
      gl.glBegin(GL2.GL_LINES);

      IPoint3d p7 = new IPoint3d(this.getVo().getX() + (delta / 10) + delta, this.getVo().getY() - delta / 3,
          this.getVo().getZ());
      p7 = translate(p7);
      p7 = rotate(p7);
      p7 = translateBack(p7);

      IPoint3d p8 = new IPoint3d(this.getVo().getX() - (delta / 10) + delta, this.getVo().getY() - delta / 3,
          this.getVo().getZ());
      p8 = translate(p8);
      p8 = rotate(p8);
      p8 = translateBack(p8);

      gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
      gl.glVertex3d(p21.getX(), p21.getY(), p21.getZ());
      gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
      gl.glVertex3d(p7.getX(), p7.getY(), p7.getZ());
      gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
      gl.glVertex3d(p8.getX(), p8.getY(), p8.getZ());

      // Left Arrow

      IPoint3d p9 = new IPoint3d(this.getVo().getX() - delta, this.getVo().getY(), this.getVo().getZ());
      p9 = translate(p9);
      p9 = rotate(p9);
      p9 = translateBack(p9);

      IPoint3d p22 = new IPoint3d(this.getVo().getX() - delta, this.getVo().getY() - delta / 3, this.getVo().getZ());
      p22 = translate(p22);
      p22 = rotate(p22);
      p22 = translateBack(p22);

      gl.glEnd();
      gl.glBegin(GL2.GL_LINE_STRIP);

      for (int i = 0; i < 360; i += 18) {
        double degInRad = 2.0 * Math.PI * i / 360.0;
        IPoint3d p10 = new IPoint3d(this.getVo().getX() - delta + Math.sin(degInRad) / 50,
            this.getVo().getY() - delta / 3 - degInRad / 30, this.getVo().getZ());

        p10 = translate(p10);
        p10 = rotate(p10);
        p10 = translateBack(p10);

        gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());

      }

      gl.glEnd();
      gl.glBegin(GL2.GL_LINES);

      IPoint3d p11 = new IPoint3d(this.getVo().getX() + (delta / 10) - delta, this.getVo().getY() - delta / 3,
          this.getVo().getZ());
      p11 = translate(p11);
      p11 = rotate(p11);
      p11 = translateBack(p11);

      IPoint3d p12 = new IPoint3d(this.getVo().getX() - (delta / 10) - delta, this.getVo().getY() - delta / 3,
          this.getVo().getZ());
      p12 = translate(p12);
      p12 = rotate(p12);
      p12 = translateBack(p12);

      gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
      gl.glVertex3d(p22.getX(), p22.getY(), p22.getZ());
      gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
      gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
      gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
      gl.glVertex3d(p12.getX(), p12.getY(), p12.getZ());

      gl.glEnd();

      gl.glLineWidth(1.0f);

      if (isBlend()) {
        gl.glDisable(GL2.GL_BLEND);
      } else {
        gl.glDisable(GL2.GL_DEPTH_TEST);

        gl.glDisable(GL2.GL_LINE_STIPPLE);
      }
    }
  }

  /**
   * Returns Intensity = 0.
   * @return 0
   */
  protected float getIntensity() {
    return 0;
  }

  /**
   * Returns Blend = false.
   * @return false
   */
  private static boolean isBlend() {
    return false;
  }

  /**
   * Returns the vo.
   * @return the vo
   */
  public IPoint3d getVo() {
    return vo;
  }

  /**
   * Sets the vo.
   * @param vo the vo to set
   */
  public void setVo(IPoint3d vo) {
    this.vo = vo;
  }

  @Override
  public Rectangle getBounds() {
    return null;
  }

  @Override
  public Point getLocation() {

    return null;
  }

  @Override
  public Shape getRotatedBounds() {

    return null;
  }

  @Override
  public void setLocation(Point loc) {

  }

  /**
   * Returns width.
   * @return width
   */
  public float getWidth() {
    return width;
  }

  /**
   * Sets width.
   * @param width the width
   */
  public void setWidth(float width) {
    this.width = width;
  }

  /**
   * Translates.
   * 
   * @param p p
   * @return translated point
   */
  protected IPoint3d translate(IPoint3d p) {
    IPoint3d pt = new IPoint3d(p.getX() - this.vo.getX(), p.getY() - this.vo.getY(), p.getZ() - this.vo.getZ());
    return pt;
  }

  /**
   * Transforms a point from global to local coordinate system.
   * 
   * @param point A point in global coordinate system
   * @return The point in global coordinate system.
   */
  public IPoint3d rotate(IPoint3d point) {

    IPoint3d p = new IPoint3d(point.getX(), point.getY(), point.getZ());
    IVector pVector = p.toVector();
    IMatrix rot = new IMatrix(this.getM());
    rot.transpose();
    IVector temp = rot.mul(pVector);

    return (new IPoint3d(temp.getElement(0), temp.getElement(1), temp.getElement(2)));
  }

  /**
   * Translates back.
   * 
   * @param p p
   * @return back translated point
   */
  protected IPoint3d translateBack(IPoint3d p) {
    IPoint3d pt = new IPoint3d(p.getX() + this.vo.getX(), p.getY() + this.vo.getY(), p.getZ() + this.vo.getZ());
    return pt;
  }

  /**
   * Returns the m.
   * @return the m
   */
  public IMatrix getM() {
    return m;
  }

  /**
   * Sets the m.
   * @param m the m to set
   */
  public void setM(IMatrix m) {
    this.m = m;
  }

  /**
   * Returns the delta.
   * @return the delta
   */
  public double getDelta() {
    return delta;
  }

  /**
   * Sets the delta.
   * @param delta the delta to set
   */
  public void setDelta(double delta) {
    this.delta = delta;
  }

}