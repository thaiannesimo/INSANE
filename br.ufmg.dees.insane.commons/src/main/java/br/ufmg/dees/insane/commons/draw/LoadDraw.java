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
 * @author Debora Cordeiro, Fernanda Mello, Tulio Antunes
 * @since March 2010 Last Update: December 2012.
 */
public abstract class LoadDraw extends Draw {

  private IPoint3d vo;
  private float width = 4.0f;
  private IMatrix m;
  private double delta;

  /**
   * Inner class DX.
   */
  public static class DX extends LoadDraw {

    /**
     * Constructor.
     * 
     * @param vo vo
     * @param view view
     * @param represents represents
     * @param m the matrix
     */
    public DX(IPoint3d vo, IView view, Object represents, IMatrix m) {
      this.setVo(vo);
      this.setView(view);
      this.setRepresents(represents);
      this.setColor(Color.BLUE);
      this.setM(m);
      this.setDelta(3 * (((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit()));

    }

    /** {@inheritDoc} */
    @Override
    public void draw(GL2 gl) {
      double delta = this.getDelta();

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

      // Draw Arrows
      if (this.getOrientation() > 0.0) {
        IPoint3d p1 = new IPoint3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ());
        p1 = translate(p1);
        p1 = rotate(p1);
        p1 = translateBack(p1);

        IPoint3d p2 = new IPoint3d(this.getVo().getX() - delta, this.getVo().getY(), this.getVo().getZ());
        p2 = translate(p2);
        p2 = rotate(p2);
        p2 = translateBack(p2);

        IPoint3d p3 = new IPoint3d(this.getVo().getX() - delta / 3, this.getVo().getY() - delta / 10,
            this.getVo().getZ());
        p3 = translate(p3);
        p3 = rotate(p3);
        p3 = translateBack(p3);

        IPoint3d p4 = new IPoint3d(this.getVo().getX() - delta / 3, this.getVo().getY() + delta / 10,
            this.getVo().getZ());
        p4 = translate(p4);
        p4 = rotate(p4);
        p4 = translateBack(p4);

        gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
        gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
        gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
        gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
        gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
        gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());

        gl.glEnd();

      } else {

        IPoint3d p1 = new IPoint3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ());
        p1 = translate(p1);
        p1 = rotate(p1);
        p1 = translateBack(p1);

        IPoint3d p2 = new IPoint3d(this.getVo().getX() + delta, this.getVo().getY(), this.getVo().getZ());
        p2 = translate(p2);
        p2 = rotate(p2);
        p2 = translateBack(p2);

        IPoint3d p3 = new IPoint3d(this.getVo().getX() + delta / 3, this.getVo().getY() - delta / 10,
            this.getVo().getZ());
        p3 = translate(p3);
        p3 = rotate(p3);
        p3 = translateBack(p3);

        IPoint3d p4 = new IPoint3d(this.getVo().getX() + delta / 3, this.getVo().getY() + delta / 10,
            this.getVo().getZ());
        p4 = translate(p4);
        p4 = rotate(p4);
        p4 = translateBack(p4);

        gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
        gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
        gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
        gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
        gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
        gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());

        gl.glEnd();

      }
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
   * Inner class DY.
   */
  public static class DY extends LoadDraw {

    /**
     * Constructor.
     * 
     * @param vo vo
     * @param view view
     * @param m the Matrix m
     * @param represents represents
     */
    public DY(IPoint3d vo, IView view, Object represents, IMatrix m) {
      this.setVo(vo);
      this.setView(view);
      this.setRepresents(represents);
      this.setColor(Color.RED);
      this.setM(m);
      this.setDelta(3 * (((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit()));
    }

    /** {@inheritDoc} */
    @Override
    public void draw(GL2 gl) {
      double delta = this.getDelta();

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

      // Draw Arrows
      if (this.getOrientation() > 0.0) {

        IPoint3d p1 = new IPoint3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ());
        p1 = translate(p1);
        p1 = rotate(p1);
        p1 = translateBack(p1);

        IPoint3d p2 = new IPoint3d(this.getVo().getX(), this.getVo().getY() - delta, this.getVo().getZ());
        p2 = translate(p2);
        p2 = rotate(p2);
        p2 = translateBack(p2);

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
        gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
        gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
        gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
        gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
        gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());

        gl.glEnd();

      } else {

        IPoint3d p1 = new IPoint3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ());
        p1 = translate(p1);
        p1 = rotate(p1);
        p1 = translateBack(p1);

        IPoint3d p2 = new IPoint3d(this.getVo().getX(), this.getVo().getY() + delta, this.getVo().getZ());
        p2 = translate(p2);
        p2 = rotate(p2);
        p2 = translateBack(p2);

        IPoint3d p3 = new IPoint3d(this.getVo().getX() + delta / 10, this.getVo().getY() + delta / 3,
            this.getVo().getZ());
        p3 = translate(p3);
        p3 = rotate(p3);
        p3 = translateBack(p3);

        IPoint3d p4 = new IPoint3d(this.getVo().getX() - delta / 10, this.getVo().getY() + delta / 3,
            this.getVo().getZ());
        p4 = translate(p4);
        p4 = rotate(p4);
        p4 = translateBack(p4);

        gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
        gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
        gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
        gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
        gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
        gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());

        gl.glEnd();
      }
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
   * Inner class DZ.
   */
  public static class DZ extends LoadDraw {

    /**
     * Constructor.
     * 
     * @param vo vo
     * @param view view
     * @param m the Matrix m
     * @param represents represents
     */
    public DZ(IPoint3d vo, IView view, Object represents, IMatrix m) {
      this.setVo(vo);
      this.setView(view);
      this.setRepresents(represents);
      this.setColor(Color.GREEN);
      this.setM(m);
      this.setDelta(3 * (((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit()));
    }

    /** {@inheritDoc} */
    @Override
    public void draw(GL2 gl) {
      double delta = this.getDelta();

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

      // Draw Arrows
      if (this.getOrientation() > 0.0) {

        IPoint3d p1 = new IPoint3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ());
        p1 = translate(p1);
        p1 = rotate(p1);
        p1 = translateBack(p1);

        IPoint3d p2 = new IPoint3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ() - delta);
        p2 = translate(p2);
        p2 = rotate(p2);
        p2 = translateBack(p2);

        IPoint3d p3 = new IPoint3d(this.getVo().getX() + delta / 10, this.getVo().getY(),
            this.getVo().getZ() - delta / 3);
        p3 = translate(p3);
        p3 = rotate(p3);
        p3 = translateBack(p3);

        IPoint3d p4 = new IPoint3d(this.getVo().getX() - delta / 10, this.getVo().getY(),
            this.getVo().getZ() - delta / 3);
        p4 = translate(p4);
        p4 = rotate(p4);
        p4 = translateBack(p4);

        gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
        gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
        gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
        gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
        gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
        gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());

        gl.glEnd();

      } else {
        IPoint3d p1 = new IPoint3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ());
        p1 = translate(p1);
        p1 = rotate(p1);
        p1 = translateBack(p1);

        IPoint3d p2 = new IPoint3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ() + delta);
        p2 = translate(p2);
        p2 = rotate(p2);
        p2 = translateBack(p2);

        IPoint3d p3 = new IPoint3d(this.getVo().getX() + delta / 10, this.getVo().getY(),
            this.getVo().getZ() + delta / 3);
        p3 = translate(p3);
        p3 = rotate(p3);
        p3 = translateBack(p3);

        IPoint3d p4 = new IPoint3d(this.getVo().getX() - delta / 10, this.getVo().getY(),
            this.getVo().getZ() + delta / 3);
        p4 = translate(p4);
        p4 = rotate(p4);
        p4 = translateBack(p4);

        gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
        gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
        gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
        gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
        gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
        gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());

        gl.glEnd();

      }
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
   * Inner class RX.
   */
  public static class RX extends LoadDraw {

    /**
     * Constructor.
     * 
     * @param vo vo
     * @param view view
     * @param m the Matrix m
     * @param represents represents
     */
    public RX(IPoint3d vo, IView view, Object represents, IMatrix m) {
      this.setVo(vo);
      this.setView(view);
      this.setRepresents(represents);
      this.setColor(Color.BLUE);
      this.setM(m);
      this.setDelta(3 * (((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit()));
    }

    /** {@inheritDoc} */
    @Override
    public void draw(GL2 gl) {
      double delta = this.getDelta();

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

      // Draw Arrows
      if (this.getOrientation() > 0.0) {
        IPoint3d p1 = new IPoint3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ());
        p1 = translate(p1);
        p1 = rotate(p1);
        p1 = translateBack(p1);

        IPoint3d p2 = new IPoint3d(this.getVo().getX() + 2 * delta, this.getVo().getY(), this.getVo().getZ());
        p2 = translate(p2);
        p2 = rotate(p2);
        p2 = translateBack(p2);

        IPoint3d p3 = new IPoint3d(this.getVo().getX() + 5 * delta / 3, this.getVo().getY() - delta / 10,
            this.getVo().getZ());
        p3 = translate(p3);
        p3 = rotate(p3);
        p3 = translateBack(p3);

        IPoint3d p4 = new IPoint3d(this.getVo().getX() + 5 * delta / 3, this.getVo().getY() + delta / 10,
            this.getVo().getZ());
        p4 = translate(p4);
        p4 = rotate(p4);
        p4 = translateBack(p4);

        IPoint3d p5 = new IPoint3d(this.getVo().getX() + 5 * delta / 3, this.getVo().getY(), this.getVo().getZ());
        p5 = translate(p5);
        p5 = rotate(p5);
        p5 = translateBack(p5);

        IPoint3d p6 = new IPoint3d(this.getVo().getX() + 4 * delta / 3, this.getVo().getY() - delta / 10,
            this.getVo().getZ());
        p6 = translate(p6);
        p6 = rotate(p6);
        p6 = translateBack(p6);

        IPoint3d p7 = new IPoint3d(this.getVo().getX() + 4 * delta / 3, this.getVo().getY() + delta / 10,
            this.getVo().getZ());
        p7 = translate(p7);
        p7 = rotate(p7);
        p7 = translateBack(p7);

        gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
        gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
        gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
        gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
        gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
        gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
        gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
        gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());
        gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
        gl.glVertex3d(p7.getX(), p7.getY(), p7.getZ());

        gl.glEnd();

      } else {
        IPoint3d p1 = new IPoint3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ());
        p1 = translate(p1);
        p1 = rotate(p1);
        p1 = translateBack(p1);

        IPoint3d p2 = new IPoint3d(this.getVo().getX() - 2 * delta, this.getVo().getY(), this.getVo().getZ());
        p2 = translate(p2);
        p2 = rotate(p2);
        p2 = translateBack(p2);

        IPoint3d p3 = new IPoint3d(this.getVo().getX() - 5 * delta / 3, this.getVo().getY() - delta / 10,
            this.getVo().getZ());
        p3 = translate(p3);
        p3 = rotate(p3);
        p3 = translateBack(p3);

        IPoint3d p4 = new IPoint3d(this.getVo().getX() - 5 * delta / 3, this.getVo().getY() + delta / 10,
            this.getVo().getZ());
        p4 = translate(p4);
        p4 = rotate(p4);
        p4 = translateBack(p4);

        IPoint3d p5 = new IPoint3d(this.getVo().getX() - 5 * delta / 3, this.getVo().getY(), this.getVo().getZ());
        p5 = translate(p5);
        p5 = rotate(p5);
        p5 = translateBack(p5);

        IPoint3d p6 = new IPoint3d(this.getVo().getX() - 4 * delta / 3, this.getVo().getY() - delta / 10,
            this.getVo().getZ());
        p6 = translate(p6);
        p6 = rotate(p6);
        p6 = translateBack(p6);

        IPoint3d p7 = new IPoint3d(this.getVo().getX() - 4 * delta / 3, this.getVo().getY() + delta / 10,
            this.getVo().getZ());
        p7 = translate(p7);
        p7 = rotate(p7);
        p7 = translateBack(p7);

        gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
        gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
        gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
        gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
        gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
        gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
        gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
        gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());
        gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
        gl.glVertex3d(p7.getX(), p7.getY(), p7.getZ());

        gl.glEnd();

      }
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
   * Inner class RXPlate.
   */
  public static class RXPlate extends LoadDraw {

    /**
     * Constructor.
     * 
     * @param vo vo
     * @param view view
     * @param m the Matrix m
     * @param represents represents
     */
    public RXPlate(IPoint3d vo, IView view, Object represents, IMatrix m) {
      this.setVo(vo);
      this.setView(view);
      this.setRepresents(represents);
      this.setColor(Color.BLUE);
      this.setM(m);
      this.setDelta(3 * (((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit()));
    }

    /** {@inheritDoc} */
    @Override
    public void draw(GL2 gl) {
      double delta = this.getDelta();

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

      // Draw Arrows
      if (this.getOrientation() < 0.0) {
        IPoint3d p1 = new IPoint3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ());
        p1 = translate(p1);
        p1 = rotate(p1);
        p1 = translateBack(p1);

        IPoint3d p2 = new IPoint3d(this.getVo().getX(), this.getVo().getY() + 2 * delta, this.getVo().getZ());
        p2 = translate(p2);
        p2 = rotate(p2);
        p2 = translateBack(p2);

        IPoint3d p3 = new IPoint3d(this.getVo().getX() - delta / 10, this.getVo().getY() + 5 * delta / 3,
            this.getVo().getZ());
        p3 = translate(p3);
        p3 = rotate(p3);
        p3 = translateBack(p3);

        IPoint3d p4 = new IPoint3d(this.getVo().getX() + delta / 10, this.getVo().getY() + 5 * delta / 3,
            this.getVo().getZ());
        p4 = translate(p4);
        p4 = rotate(p4);
        p4 = translateBack(p4);

        IPoint3d p5 = new IPoint3d(this.getVo().getX(), this.getVo().getY() + 5 * delta / 3, this.getVo().getZ());
        p5 = translate(p5);
        p5 = rotate(p5);
        p5 = translateBack(p5);

        IPoint3d p6 = new IPoint3d(this.getVo().getX() - delta / 10, this.getVo().getY() + 4 * delta / 3,
            this.getVo().getZ());
        p6 = translate(p6);
        p6 = rotate(p6);
        p6 = translateBack(p6);

        IPoint3d p7 = new IPoint3d(this.getVo().getX() + delta / 10, this.getVo().getY() + 4 * delta / 3,
            this.getVo().getZ());
        p7 = translate(p7);
        p7 = rotate(p7);
        p7 = translateBack(p7);

        gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
        gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
        gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
        gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
        gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
        gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
        gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
        gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());
        gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
        gl.glVertex3d(p7.getX(), p7.getY(), p7.getZ());

        gl.glEnd();

      } else {

        IPoint3d p1 = new IPoint3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ());
        p1 = translate(p1);
        p1 = rotate(p1);
        p1 = translateBack(p1);

        IPoint3d p2 = new IPoint3d(this.getVo().getX(), this.getVo().getY() - 2 * delta, this.getVo().getZ());
        p2 = translate(p2);
        p2 = rotate(p2);
        p2 = translateBack(p2);

        IPoint3d p3 = new IPoint3d(this.getVo().getX() - delta / 10, this.getVo().getY() - 5 * delta / 3,
            this.getVo().getZ());
        p3 = translate(p3);
        p3 = rotate(p3);
        p3 = translateBack(p3);

        IPoint3d p4 = new IPoint3d(this.getVo().getX() + delta / 10, this.getVo().getY() - 5 * delta / 3,
            this.getVo().getZ());
        p4 = translate(p4);
        p4 = rotate(p4);
        p4 = translateBack(p4);

        IPoint3d p5 = new IPoint3d(this.getVo().getX(), this.getVo().getY() - 5 * delta / 3, this.getVo().getZ());
        p5 = translate(p5);
        p5 = rotate(p5);
        p5 = translateBack(p5);

        IPoint3d p6 = new IPoint3d(this.getVo().getX() - delta / 10, this.getVo().getY() - 4 * delta / 3,
            this.getVo().getZ());
        p6 = translate(p6);
        p6 = rotate(p6);
        p6 = translateBack(p6);

        IPoint3d p7 = new IPoint3d(this.getVo().getX() + delta / 10, this.getVo().getY() - 4 * delta / 3,
            this.getVo().getZ());
        p7 = translate(p7);
        p7 = rotate(p7);
        p7 = translateBack(p7);

        gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
        gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
        gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
        gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
        gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
        gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
        gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
        gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());
        gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
        gl.glVertex3d(p7.getX(), p7.getY(), p7.getZ());

        gl.glEnd();

      }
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
   * Inner class RY.
   */
  public static class RY extends LoadDraw {

    /**
     * Constructor.
     * 
     * @param vo vo
     * @param view view
     * @param m the Matrix m
     * @param represents represents
     */
    public RY(IPoint3d vo, IView view, Object represents, IMatrix m) {
      this.setVo(vo);
      this.setView(view);
      this.setRepresents(represents);
      this.setColor(Color.RED);
      this.setM(m);
      this.setDelta(3 * (((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit()));
    }

    /** {@inheritDoc} */
    @Override
    public void draw(GL2 gl) {
      double delta = this.getDelta();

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

      // Draw Arrows
      if (this.getOrientation() > 0.0) {
        IPoint3d p1 = new IPoint3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ());
        p1 = translate(p1);
        p1 = rotate(p1);
        p1 = translateBack(p1);

        IPoint3d p2 = new IPoint3d(this.getVo().getX(), this.getVo().getY() + 2 * delta, this.getVo().getZ());
        p2 = translate(p2);
        p2 = rotate(p2);
        p2 = translateBack(p2);

        IPoint3d p3 = new IPoint3d(this.getVo().getX() - delta / 10, this.getVo().getY() + 5 * delta / 3,
            this.getVo().getZ());
        p3 = translate(p3);
        p3 = rotate(p3);
        p3 = translateBack(p3);

        IPoint3d p4 = new IPoint3d(this.getVo().getX() + delta / 10, this.getVo().getY() + 5 * delta / 3,
            this.getVo().getZ());
        p4 = translate(p4);
        p4 = rotate(p4);
        p4 = translateBack(p4);

        IPoint3d p5 = new IPoint3d(this.getVo().getX(), this.getVo().getY() + 5 * delta / 3, this.getVo().getZ());
        p5 = translate(p5);
        p5 = rotate(p5);
        p5 = translateBack(p5);

        IPoint3d p6 = new IPoint3d(this.getVo().getX() - delta / 10, this.getVo().getY() + 4 * delta / 3,
            this.getVo().getZ());
        p6 = translate(p6);
        p6 = rotate(p6);
        p6 = translateBack(p6);

        IPoint3d p7 = new IPoint3d(this.getVo().getX() + delta / 10, this.getVo().getY() + 4 * delta / 3,
            this.getVo().getZ());
        p7 = translate(p7);
        p7 = rotate(p7);
        p7 = translateBack(p7);

        gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
        gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
        gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
        gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
        gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
        gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
        gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
        gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());
        gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
        gl.glVertex3d(p7.getX(), p7.getY(), p7.getZ());

        gl.glEnd();

      } else {

        IPoint3d p1 = new IPoint3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ());
        p1 = translate(p1);
        p1 = rotate(p1);
        p1 = translateBack(p1);

        IPoint3d p2 = new IPoint3d(this.getVo().getX(), this.getVo().getY() - 2 * delta, this.getVo().getZ());
        p2 = translate(p2);
        p2 = rotate(p2);
        p2 = translateBack(p2);

        IPoint3d p3 = new IPoint3d(this.getVo().getX() - delta / 10, this.getVo().getY() - 5 * delta / 3,
            this.getVo().getZ());
        p3 = translate(p3);
        p3 = rotate(p3);
        p3 = translateBack(p3);

        IPoint3d p4 = new IPoint3d(this.getVo().getX() + delta / 10, this.getVo().getY() - 5 * delta / 3,
            this.getVo().getZ());
        p4 = translate(p4);
        p4 = rotate(p4);
        p4 = translateBack(p4);

        IPoint3d p5 = new IPoint3d(this.getVo().getX(), this.getVo().getY() - 5 * delta / 3, this.getVo().getZ());
        p5 = translate(p5);
        p5 = rotate(p5);
        p5 = translateBack(p5);

        IPoint3d p6 = new IPoint3d(this.getVo().getX() - delta / 10, this.getVo().getY() - 4 * delta / 3,
            this.getVo().getZ());
        p6 = translate(p6);
        p6 = rotate(p6);
        p6 = translateBack(p6);

        IPoint3d p7 = new IPoint3d(this.getVo().getX() + delta / 10, this.getVo().getY() - 4 * delta / 3,
            this.getVo().getZ());
        p7 = translate(p7);
        p7 = rotate(p7);
        p7 = translateBack(p7);

        gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
        gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
        gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
        gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
        gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
        gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
        gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
        gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());
        gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
        gl.glVertex3d(p7.getX(), p7.getY(), p7.getZ());

        gl.glEnd();

      }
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
   * Inner class RYPlate.
   */
  public static class RYPlate extends LoadDraw {

    /**
     * Constructor.
     * 
     * @param vo vo
     * @param view view
     * @param m the Matrix m
     * @param represents represents
     */
    public RYPlate(IPoint3d vo, IView view, Object represents, IMatrix m) {
      this.setVo(vo);
      this.setView(view);
      this.setRepresents(represents);
      this.setColor(Color.RED);
      this.setM(m);
      this.setDelta(3 * (((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit()));
    }

    /** {@inheritDoc} */
    @Override
    public void draw(GL2 gl) {
      double delta = this.getDelta();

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

      // Draw Arrows
      if (this.getOrientation() > 0.0) {
        IPoint3d p1 = new IPoint3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ());
        p1 = translate(p1);
        p1 = rotate(p1);
        p1 = translateBack(p1);

        IPoint3d p2 = new IPoint3d(this.getVo().getX() + 2 * delta, this.getVo().getY(), this.getVo().getZ());
        p2 = translate(p2);
        p2 = rotate(p2);
        p2 = translateBack(p2);

        IPoint3d p3 = new IPoint3d(this.getVo().getX() + 5 * delta / 3, this.getVo().getY() - delta / 10,
            this.getVo().getZ());
        p3 = translate(p3);
        p3 = rotate(p3);
        p3 = translateBack(p3);

        IPoint3d p4 = new IPoint3d(this.getVo().getX() + 5 * delta / 3, this.getVo().getY() + delta / 10,
            this.getVo().getZ());
        p4 = translate(p4);
        p4 = rotate(p4);
        p4 = translateBack(p4);

        IPoint3d p5 = new IPoint3d(this.getVo().getX() + 5 * delta / 3, this.getVo().getY(), this.getVo().getZ());
        p5 = translate(p5);
        p5 = rotate(p5);
        p5 = translateBack(p5);

        IPoint3d p6 = new IPoint3d(this.getVo().getX() + 4 * delta / 3, this.getVo().getY() - delta / 10,
            this.getVo().getZ());
        p6 = translate(p6);
        p6 = rotate(p6);
        p6 = translateBack(p6);

        IPoint3d p7 = new IPoint3d(this.getVo().getX() + 4 * delta / 3, this.getVo().getY() + delta / 10,
            this.getVo().getZ());
        p7 = translate(p7);
        p7 = rotate(p7);
        p7 = translateBack(p7);

        gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
        gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
        gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
        gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
        gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
        gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
        gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
        gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());
        gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
        gl.glVertex3d(p7.getX(), p7.getY(), p7.getZ());

        gl.glEnd();

      } else {
        IPoint3d p1 = new IPoint3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ());
        p1 = translate(p1);
        p1 = rotate(p1);
        p1 = translateBack(p1);

        IPoint3d p2 = new IPoint3d(this.getVo().getX() - 2 * delta, this.getVo().getY(), this.getVo().getZ());
        p2 = translate(p2);
        p2 = rotate(p2);
        p2 = translateBack(p2);

        IPoint3d p3 = new IPoint3d(this.getVo().getX() - 5 * delta / 3, this.getVo().getY() - delta / 10,
            this.getVo().getZ());
        p3 = translate(p3);
        p3 = rotate(p3);
        p3 = translateBack(p3);

        IPoint3d p4 = new IPoint3d(this.getVo().getX() - 5 * delta / 3, this.getVo().getY() + delta / 10,
            this.getVo().getZ());
        p4 = translate(p4);
        p4 = rotate(p4);
        p4 = translateBack(p4);

        IPoint3d p5 = new IPoint3d(this.getVo().getX() - 5 * delta / 3, this.getVo().getY(), this.getVo().getZ());
        p5 = translate(p5);
        p5 = rotate(p5);
        p5 = translateBack(p5);

        IPoint3d p6 = new IPoint3d(this.getVo().getX() - 4 * delta / 3, this.getVo().getY() - delta / 10,
            this.getVo().getZ());
        p6 = translate(p6);
        p6 = rotate(p6);
        p6 = translateBack(p6);

        IPoint3d p7 = new IPoint3d(this.getVo().getX() - 4 * delta / 3, this.getVo().getY() + delta / 10,
            this.getVo().getZ());
        p7 = translate(p7);
        p7 = rotate(p7);
        p7 = translateBack(p7);

        gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
        gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
        gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
        gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
        gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
        gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
        gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
        gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());
        gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
        gl.glVertex3d(p7.getX(), p7.getY(), p7.getZ());

        gl.glEnd();

      }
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
   * Inner class RZ.
   */
  public static class RZ extends LoadDraw {

    /**
     * Constructor.
     * 
     * @param vo vo
     * @param view view
     * @param m the Matrix m
     * @param represents represents
     */
    public RZ(IPoint3d vo, IView view, Object represents, IMatrix m) {
      this.setVo(vo);
      this.setView(view);
      this.setRepresents(represents);
      this.setColor(Color.GREEN);
      this.setM(m);
      this.setDelta(3 * (((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit()));
    }

    /** {@inheritDoc} */
    @Override
    public void draw(GL2 gl) {
      double delta = this.getDelta();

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

      // Draw Arrows
      if (this.getOrientation() > 0.0) {
        IPoint3d p1 = new IPoint3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ());
        p1 = translate(p1);
        p1 = rotate(p1);
        p1 = translateBack(p1);

        IPoint3d p2 = new IPoint3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ() + 2 * delta);
        p2 = translate(p2);
        p2 = rotate(p2);
        p2 = translateBack(p2);

        IPoint3d p3 = new IPoint3d(this.getVo().getX() - delta / 10, this.getVo().getY(),
            this.getVo().getZ() + 5 * delta / 3);
        p3 = translate(p3);
        p3 = rotate(p3);
        p3 = translateBack(p3);

        IPoint3d p4 = new IPoint3d(this.getVo().getX() + delta / 10, this.getVo().getY(),
            this.getVo().getZ() + 5 * delta / 3);
        p4 = translate(p4);
        p4 = rotate(p4);
        p4 = translateBack(p4);

        IPoint3d p5 = new IPoint3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ() + 5 * delta / 3);
        p5 = translate(p5);
        p5 = rotate(p5);
        p5 = translateBack(p5);

        IPoint3d p6 = new IPoint3d(this.getVo().getX() - delta / 10, this.getVo().getY(),
            this.getVo().getZ() + 4 * delta / 3);
        p6 = translate(p6);
        p6 = rotate(p6);
        p6 = translateBack(p6);

        IPoint3d p7 = new IPoint3d(this.getVo().getX() + delta / 10, this.getVo().getY(),
            this.getVo().getZ() + 4 * delta / 3);
        p7 = translate(p7);
        p7 = rotate(p7);
        p7 = translateBack(p7);

        gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
        gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
        gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
        gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
        gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
        gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
        gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
        gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());
        gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
        gl.glVertex3d(p7.getX(), p7.getY(), p7.getZ());

        gl.glEnd();

      } else {
        IPoint3d p1 = new IPoint3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ());
        p1 = translate(p1);
        p1 = rotate(p1);
        p1 = translateBack(p1);

        IPoint3d p2 = new IPoint3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ() - 2 * delta);
        p2 = translate(p2);
        p2 = rotate(p2);
        p2 = translateBack(p2);

        IPoint3d p3 = new IPoint3d(this.getVo().getX() - delta / 10, this.getVo().getY(),
            this.getVo().getZ() - 5 * delta / 3);
        p3 = translate(p3);
        p3 = rotate(p3);
        p3 = translateBack(p3);

        IPoint3d p4 = new IPoint3d(this.getVo().getX() + delta / 10, this.getVo().getY(),
            this.getVo().getZ() - 5 * delta / 3);
        p4 = translate(p4);
        p4 = rotate(p4);
        p4 = translateBack(p4);

        IPoint3d p5 = new IPoint3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ() - 5 * delta / 3);
        p5 = translate(p5);
        p5 = rotate(p5);
        p5 = translateBack(p5);

        IPoint3d p6 = new IPoint3d(this.getVo().getX() - delta / 10, this.getVo().getY(),
            this.getVo().getZ() - 4 * delta / 3);
        p6 = translate(p6);
        p6 = rotate(p6);
        p6 = translateBack(p6);

        IPoint3d p7 = new IPoint3d(this.getVo().getX() + delta / 10, this.getVo().getY(),
            this.getVo().getZ() - 4 * delta / 3);
        p7 = translate(p7);
        p7 = rotate(p7);
        p7 = translateBack(p7);

        gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
        gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
        gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
        gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
        gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
        gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
        gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
        gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());
        gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
        gl.glVertex3d(p7.getX(), p7.getY(), p7.getZ());

        gl.glEnd();

      }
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
   * Inner class DXA.
   */
  public static class DXA extends LoadDraw {

    /**
     * Constructor.
     * 
     * @param vo vo
     * @param view view
     * @param represents represents
     * @param m the matrix
     */
    public DXA(IPoint3d vo, IView view, Object represents, IMatrix m) {
      this.setVo(vo);
      this.setView(view);
      this.setRepresents(represents);
      this.setColor(Color.BLUE);
      this.setM(m);
      this.setDelta(3 * (((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit()));

    }

    /** {@inheritDoc} */
    @Override
    public void draw(GL2 gl) {
      double delta = this.getDelta();

      if (isBlend()) {
        gl.glEnable(GL2.GL_BLEND);
        gl.glBlendFunc(GL2.GL_SRC_ALPHA, GL2.GL_ONE_MINUS_SRC_ALPHA);
        gl.glHint(GL2.GL_LINE_SMOOTH_HINT, GL2.GL_DONT_CARE);
      } else {
        gl.glEnable(GL2.GL_DEPTH_TEST);
      }

      gl.glLineWidth(this.getWidth());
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

      // Draw Arrows

      IPoint3d p1 = new IPoint3d(this.getVo().getX() + delta, this.getVo().getY(), this.getVo().getZ());
      p1 = translate(p1);
      p1 = rotate(p1);
      p1 = translateBack(p1);

      IPoint3d p2 = new IPoint3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ());
      p2 = translate(p2);
      p2 = rotate(p2);
      p2 = translateBack(p2);

      IPoint3d p3 = new IPoint3d(this.getVo().getX() + 2 * delta / 3, this.getVo().getY() + delta / 10,
          this.getVo().getZ());
      p3 = translate(p3);
      p3 = rotate(p3);
      p3 = translateBack(p3);

      IPoint3d p4 = new IPoint3d(this.getVo().getX() + 2 * delta / 3, this.getVo().getY() - delta / 10,
          this.getVo().getZ());
      p4 = translate(p4);
      p4 = rotate(p4);
      p4 = translateBack(p4);

      gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
      gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
      gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
      gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
      gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
      gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());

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
   * Inner class DYA.
   */
  public static class DYA extends LoadDraw {

    /**
     * Constructor.
     * 
     * @param vo vo
     * @param view view
     * @param m the Matrix m
     * @param represents represents
     */
    public DYA(IPoint3d vo, IView view, Object represents, IMatrix m) {
      this.setVo(vo);
      this.setView(view);
      this.setRepresents(represents);
      this.setColor(Color.RED);
      this.setM(m);
      this.setDelta(3 * (((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit()));
    }

    /** {@inheritDoc} */
    @Override
    public void draw(GL2 gl) {
      double delta = this.getDelta();

      if (isBlend()) {
        gl.glEnable(GL2.GL_BLEND);
        gl.glBlendFunc(GL2.GL_SRC_ALPHA, GL2.GL_ONE_MINUS_SRC_ALPHA);
        gl.glHint(GL2.GL_LINE_SMOOTH_HINT, GL2.GL_DONT_CARE);
      } else {
        gl.glEnable(GL2.GL_DEPTH_TEST);
      }

      gl.glLineWidth(this.getWidth());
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

      // Draw Arrows

      IPoint3d p1 = new IPoint3d(this.getVo().getX(), this.getVo().getY() + delta, this.getVo().getZ());
      p1 = translate(p1);
      p1 = rotate(p1);
      p1 = translateBack(p1);

      IPoint3d p2 = new IPoint3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ());
      p2 = translate(p2);
      p2 = rotate(p2);
      p2 = translateBack(p2);

      IPoint3d p3 = new IPoint3d(this.getVo().getX() + delta / 10, this.getVo().getY() + 2 * delta / 3,
          this.getVo().getZ());
      p3 = translate(p3);
      p3 = rotate(p3);
      p3 = translateBack(p3);

      IPoint3d p4 = new IPoint3d(this.getVo().getX() - delta / 10, this.getVo().getY() + 2 * delta / 3,
          this.getVo().getZ());
      p4 = translate(p4);
      p4 = rotate(p4);
      p4 = translateBack(p4);

      gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
      gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
      gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
      gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
      gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
      gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());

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
   * Inner class DZA.
   */
  public static class DZA extends LoadDraw {

    /**
     * Constructor.
     * 
     * @param vo vo
     * @param view view
     * @param m the Matrix m
     * @param represents represents
     */
    public DZA(IPoint3d vo, IView view, Object represents, IMatrix m) {
      this.setVo(vo);
      this.setView(view);
      this.setRepresents(represents);
      this.setColor(Color.GREEN);
      this.setM(m);
      this.setDelta(3 * (((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit()));
    }

    /** {@inheritDoc} */
    @Override
    public void draw(GL2 gl) {
      double delta = this.getDelta();

      if (isBlend()) {
        gl.glEnable(GL2.GL_BLEND);
        gl.glBlendFunc(GL2.GL_SRC_ALPHA, GL2.GL_ONE_MINUS_SRC_ALPHA);
        gl.glHint(GL2.GL_LINE_SMOOTH_HINT, GL2.GL_DONT_CARE);
      } else {
        gl.glEnable(GL2.GL_DEPTH_TEST);
      }

      gl.glLineWidth(this.getWidth());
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

      // Draw Arrows

      IPoint3d p1 = new IPoint3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ() + delta);
      p1 = translate(p1);
      p1 = rotate(p1);
      p1 = translateBack(p1);

      IPoint3d p2 = new IPoint3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ());
      p2 = translate(p2);
      p2 = rotate(p2);
      p2 = translateBack(p2);

      IPoint3d p3 = new IPoint3d(this.getVo().getX() + delta / 10, this.getVo().getY(),
          this.getVo().getZ() + 2 * delta / 3);
      p3 = translate(p3);
      p3 = rotate(p3);
      p3 = translateBack(p3);

      IPoint3d p4 = new IPoint3d(this.getVo().getX() - delta / 10, this.getVo().getY(),
          this.getVo().getZ() + 2 * delta / 3);
      p4 = translate(p4);
      p4 = rotate(p4);
      p4 = translateBack(p4);

      gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
      gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
      gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
      gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
      gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
      gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());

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
   * @return 0
   */
  protected float getIntensity() {

    return 0;
  }

  /**
   * @return false
   */
  private static boolean isBlend() {

    return false;
  }

  /**
   * @return the vo
   */
  public IPoint3d getVo() {
    return vo;
  }

  /**
   * @param vo the vo to set
   */
  public void setVo(IPoint3d vo) {
    this.vo = vo;
  }

  /** {@inheritDoc} */
  public Rectangle getBounds() {
    return null;
  }

  /** {@inheritDoc} */
  public Point getLocation() {

    return null;
  }

  /** {@inheritDoc} */
  public Shape getRotatedBounds() {

    return null;
  }

  /** {@inheritDoc} */
  public void setLocation(Point loc) {

  }

  /**
   * @return width
   */
  public float getWidth() {
    return width;
  }

  /**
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
   * @return the m
   */
  public IMatrix getM() {
    return m;
  }

  /**
   * @param m the m to set
   */
  public void setM(IMatrix m) {
    this.m = m;
  }

  /**
   * @return the delta
   */
  public double getDelta() {
    return delta;
  }

  /**
   * @param delta the delta to set
   */
  public void setDelta(double delta) {
    this.delta = delta;
  }
}
