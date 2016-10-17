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

import com.jogamp.opengl.GL2;

import java.awt.Color;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.Shape;

/**
 * @author Fernanda Mello, Flavio Fonseca, Roque Pitangueira, Samuel Penna,
 *         Tulio Antunes
 * @since April 2004 Last Update: December 2012
 */
public abstract class NodalLoadDraw extends Draw {

  private IPoint3d vo;
  private float width = 4.0f;

  /**
   * Inner class DX.
   */
  public static class DX extends NodalLoadDraw {

    /**
     * Constructor.
     * 
     * @param vo vo
     * @param view view
     * @param represents represents
     */
    public DX(IPoint3d vo, IView view, Object represents) {
      this.setVo(vo);
      this.setView(view);
      this.setRepresents(represents);
      this.setColor(Color.BLUE);

    }

    /** {@inheritDoc} */
    @Override
    public void draw(GL2 gl) {

      double delta = 3 * ((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit();

      if (isBlend()) {
        gl.glEnable(GL2.GL_BLEND);
        gl.glBlendFunc(GL2.GL_SRC_ALPHA, GL2.GL_ONE_MINUS_SRC_ALPHA);
        gl.glHint(GL2.GL_LINE_SMOOTH_HINT, GL2.GL_DONT_CARE);
      } else {
        gl.glEnable(GL2.GL_DEPTH_TEST);
      }

      gl.glLineWidth(2.5f);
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

      // Draw Arrow
      if (this.getOrientation() > 0.0) {
        double x1 = this.getVo().getX() - delta;
        double y1 = this.getVo().getY();
        double z1 = this.getVo().getZ();
        gl.glVertex3d(x1, y1, z1);

        double x2 = this.getVo().getX();
        double y2 = this.getVo().getY();
        double z2 = this.getVo().getZ();
        gl.glVertex3d(x2, y2, z2);

        double x3 = this.getVo().getX() - delta / 3;
        double y3 = this.getVo().getY() + delta / 10;
        double z3 = this.getVo().getZ();
        gl.glVertex3d(x3, y3, z3);

        double x4 = this.getVo().getX();
        double y4 = this.getVo().getY();
        double z4 = this.getVo().getZ();
        gl.glVertex3d(x4, y4, z4);

        double x5 = this.getVo().getX() - delta / 3;
        double y5 = this.getVo().getY() - delta / 10;
        double z5 = this.getVo().getZ();
        gl.glVertex3d(x5, y5, z5);

        double x6 = this.getVo().getX();
        double y6 = this.getVo().getY();
        double z6 = this.getVo().getZ();
        gl.glVertex3d(x6, y6, z6);

        gl.glEnd();

      } else {

        double x1 = this.getVo().getX() + delta;
        double y1 = this.getVo().getY();
        double z1 = this.getVo().getZ();
        gl.glVertex3d(x1, y1, z1);

        double x2 = this.getVo().getX();
        double y2 = this.getVo().getY();
        double z2 = this.getVo().getZ();
        gl.glVertex3d(x2, y2, z2);

        double x3 = this.getVo().getX() + delta / 3;
        double y3 = this.getVo().getY() + delta / 10;
        double z3 = this.getVo().getZ();
        gl.glVertex3d(x3, y3, z3);

        double x4 = this.getVo().getX();
        double y4 = this.getVo().getY();
        double z4 = this.getVo().getZ();
        gl.glVertex3d(x4, y4, z4);

        double x5 = this.getVo().getX() + delta / 3;
        double y5 = this.getVo().getY() - delta / 10;
        double z5 = this.getVo().getZ();
        gl.glVertex3d(x5, y5, z5);

        double x6 = this.getVo().getX();
        double y6 = this.getVo().getY();
        double z6 = this.getVo().getZ();
        gl.glVertex3d(x6, y6, z6);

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
  public static class DY extends NodalLoadDraw {

    /**
     * Constructor.
     * 
     * @param vo vo
     * @param view view
     * @param represents represents
     */
    public DY(IPoint3d vo, IView view, Object represents) {
      this.setVo(vo);
      this.setView(view);
      this.setRepresents(represents);
      this.setColor(Color.RED);
    }

    /** {@inheritDoc} */
    @Override
    public void draw(GL2 gl) {

      double delta = 3 * ((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit();

      if (isBlend()) {
        gl.glEnable(GL2.GL_BLEND);
        gl.glBlendFunc(GL2.GL_SRC_ALPHA, GL2.GL_ONE_MINUS_SRC_ALPHA);
        gl.glHint(GL2.GL_LINE_SMOOTH_HINT, GL2.GL_DONT_CARE);
      } else {
        gl.glEnable(GL2.GL_DEPTH_TEST);
      }

      gl.glLineWidth(2.5f);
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

      // Draw Arrow
      if (this.getOrientation() > 0.0) {
        double x1 = this.getVo().getX();
        double y1 = this.getVo().getY() - delta;
        double z1 = this.getVo().getZ();
        gl.glVertex3d(x1, y1, z1);

        double x2 = this.getVo().getX();
        double y2 = this.getVo().getY();
        double z2 = this.getVo().getZ();
        gl.glVertex3d(x2, y2, z2);

        double x3 = this.getVo().getX() - delta / 10;
        double y3 = this.getVo().getY() - delta / 3;
        double z3 = this.getVo().getZ();
        gl.glVertex3d(x3, y3, z3);

        double x4 = this.getVo().getX();
        double y4 = this.getVo().getY();
        double z4 = this.getVo().getZ();
        gl.glVertex3d(x4, y4, z4);

        double x5 = this.getVo().getX() + delta / 10;
        double y5 = this.getVo().getY() - delta / 3;
        double z5 = this.getVo().getZ();
        gl.glVertex3d(x5, y5, z5);

        double x6 = this.getVo().getX();
        double y6 = this.getVo().getY();
        double z6 = this.getVo().getZ();
        gl.glVertex3d(x6, y6, z6);

        gl.glEnd();

      } else {

        double x1 = this.getVo().getX();
        double y1 = this.getVo().getY() + delta;
        double z1 = this.getVo().getZ();
        gl.glVertex3d(x1, y1, z1);

        double x2 = this.getVo().getX();
        double y2 = this.getVo().getY();
        double z2 = this.getVo().getZ();
        gl.glVertex3d(x2, y2, z2);

        double x3 = this.getVo().getX() - delta / 10;
        double y3 = this.getVo().getY() + delta / 3;
        double z3 = this.getVo().getZ();
        gl.glVertex3d(x3, y3, z3);

        double x4 = this.getVo().getX();
        double y4 = this.getVo().getY();
        double z4 = this.getVo().getZ();
        gl.glVertex3d(x4, y4, z4);

        double x5 = this.getVo().getX() + delta / 10;
        double y5 = this.getVo().getY() + delta / 3;
        double z5 = this.getVo().getZ();
        gl.glVertex3d(x5, y5, z5);

        double x6 = this.getVo().getX();
        double y6 = this.getVo().getY();
        double z6 = this.getVo().getZ();
        gl.glVertex3d(x6, y6, z6);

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
  public static class DZ extends NodalLoadDraw {

    /**
     * Constructor.
     * 
     * @param vo vo
     * @param view view
     * @param represents represents
     */
    public DZ(IPoint3d vo, IView view, Object represents) {
      this.setVo(vo);
      this.setView(view);
      this.setRepresents(represents);
      this.setColor(Color.GREEN);
    }

    /** {@inheritDoc} */
    @Override
    public void draw(GL2 gl) {

      double delta = 3 * ((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit();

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

      // Draw Arrow
      if (this.getOrientation() > 0.0) {
        double x1 = this.getVo().getX();
        double y1 = this.getVo().getY();
        double z1 = this.getVo().getZ() - delta;
        gl.glVertex3d(x1, y1, z1);

        double x2 = this.getVo().getX();
        double y2 = this.getVo().getY();
        double z2 = this.getVo().getZ();
        gl.glVertex3d(x2, y2, z2);

        double x3 = this.getVo().getX() - delta / 10;
        double y3 = this.getVo().getY();
        double z3 = this.getVo().getZ() - delta / 3;
        gl.glVertex3d(x3, y3, z3);

        double x4 = this.getVo().getX();
        double y4 = this.getVo().getY();
        double z4 = this.getVo().getZ();
        gl.glVertex3d(x4, y4, z4);

        double x5 = this.getVo().getX() + delta / 10;
        double y5 = this.getVo().getY();
        double z5 = this.getVo().getZ() - delta / 3;
        gl.glVertex3d(x5, y5, z5);

        double x6 = this.getVo().getX();
        double y6 = this.getVo().getY();
        double z6 = this.getVo().getZ();
        gl.glVertex3d(x6, y6, z6);

        gl.glEnd();

      } else {

        double x1 = this.getVo().getX();
        double y1 = this.getVo().getY();
        double z1 = this.getVo().getZ() + delta;
        gl.glVertex3d(x1, y1, z1);

        double x2 = this.getVo().getX();
        double y2 = this.getVo().getY();
        double z2 = this.getVo().getZ();
        gl.glVertex3d(x2, y2, z2);

        double x3 = this.getVo().getX() - delta / 10;
        double y3 = this.getVo().getY();
        double z3 = this.getVo().getZ() + delta / 3;
        gl.glVertex3d(x3, y3, z3);

        double x4 = this.getVo().getX();
        double y4 = this.getVo().getY();
        double z4 = this.getVo().getZ();
        gl.glVertex3d(x4, y4, z4);

        double x5 = this.getVo().getX() + delta / 10;
        double y5 = this.getVo().getY();
        double z5 = this.getVo().getZ() + delta / 3;
        gl.glVertex3d(x5, y5, z5);

        double x6 = this.getVo().getX();
        double y6 = this.getVo().getY();
        double z6 = this.getVo().getZ();
        gl.glVertex3d(x6, y6, z6);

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
  public static class RX extends NodalLoadDraw {

    /**
     * Constructor.
     * 
     * @param vo vo
     * @param view view
     * @param represents represents
     */
    public RX(IPoint3d vo, IView view, Object represents) {
      this.setVo(vo);
      this.setView(view);
      this.setRepresents(represents);
      this.setColor(Color.BLUE);
    }

    /** {@inheritDoc} */
    @Override
    public void draw(GL2 gl) {

      double delta = 3 * ((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit();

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

      if (this.getOrientation() > 0.0) {

        // Draw Arrow
        double x1 = this.getVo().getX();
        double y1 = this.getVo().getY();
        double z1 = this.getVo().getZ();
        gl.glVertex3d(x1, y1, z1);

        double x2 = this.getVo().getX() + 2 * delta;
        double y2 = this.getVo().getY();
        double z2 = this.getVo().getZ();
        gl.glVertex3d(x2, y2, z2);

        double x3 = this.getVo().getX() + 5 * delta / 3;
        double y3 = this.getVo().getY() + delta / 10;
        double z3 = this.getVo().getZ();
        gl.glVertex3d(x3, y3, z3);

        double x4 = this.getVo().getX() + 2 * delta;
        double y4 = this.getVo().getY();
        double z4 = this.getVo().getZ();
        gl.glVertex3d(x4, y4, z4);

        double x5 = this.getVo().getX() + 5 * delta / 3;
        double y5 = this.getVo().getY() - delta / 10;
        double z5 = this.getVo().getZ();
        gl.glVertex3d(x5, y5, z5);

        double x6 = this.getVo().getX() + 2 * delta;
        double y6 = this.getVo().getY();
        double z6 = this.getVo().getZ();
        gl.glVertex3d(x6, y6, z6);

        double x7 = this.getVo().getX() + 4 * delta / 3;
        double y7 = this.getVo().getY() + delta / 10;
        double z7 = this.getVo().getZ();
        gl.glVertex3d(x7, y7, z7);

        double x8 = this.getVo().getX() + 5 * delta / 3;
        double y8 = this.getVo().getY();
        double z8 = this.getVo().getZ();
        gl.glVertex3d(x8, y8, z8);

        double x9 = this.getVo().getX() + 4 * delta / 3;
        double y9 = this.getVo().getY() - delta / 10;
        double z9 = this.getVo().getZ();
        gl.glVertex3d(x9, y9, z9);

        double x10 = this.getVo().getX() + 5 * delta / 3;
        double y10 = this.getVo().getY();
        double z10 = this.getVo().getZ();
        gl.glVertex3d(x10, y10, z10);

        gl.glEnd();

      } else {

        double x1 = this.getVo().getX();
        double y1 = this.getVo().getY();
        double z1 = this.getVo().getZ();
        gl.glVertex3d(x1, y1, z1);

        double x2 = this.getVo().getX() - 2 * delta;
        double y2 = this.getVo().getY();
        double z2 = this.getVo().getZ();
        gl.glVertex3d(x2, y2, z2);

        double x3 = this.getVo().getX() - 5 * delta / 3;
        double y3 = this.getVo().getY() + delta / 10;
        double z3 = this.getVo().getZ();
        gl.glVertex3d(x3, y3, z3);

        double x4 = this.getVo().getX() - 2 * delta;
        double y4 = this.getVo().getY();
        double z4 = this.getVo().getZ();
        gl.glVertex3d(x4, y4, z4);

        double x5 = this.getVo().getX() - 5 * delta / 3;
        double y5 = this.getVo().getY() - delta / 10;
        double z5 = this.getVo().getZ();
        gl.glVertex3d(x5, y5, z5);

        double x6 = this.getVo().getX() - 2 * delta;
        double y6 = this.getVo().getY();
        double z6 = this.getVo().getZ();
        gl.glVertex3d(x6, y6, z6);

        double x7 = this.getVo().getX() - 4 * delta / 3;
        double y7 = this.getVo().getY() + delta / 10;
        double z7 = this.getVo().getZ();
        gl.glVertex3d(x7, y7, z7);

        double x8 = this.getVo().getX() - 5 * delta / 3;
        double y8 = this.getVo().getY();
        double z8 = this.getVo().getZ();
        gl.glVertex3d(x8, y8, z8);

        double x9 = this.getVo().getX() - 4 * delta / 3;
        double y9 = this.getVo().getY() - delta / 10;
        double z9 = this.getVo().getZ();
        gl.glVertex3d(x9, y9, z9);

        double x10 = this.getVo().getX() - 5 * delta / 3;
        double y10 = this.getVo().getY();
        double z10 = this.getVo().getZ();
        gl.glVertex3d(x10, y10, z10);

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
  public static class RXPlate extends NodalLoadDraw {

    /**
     * Constructor.
     * 
     * @param vo vo
     * @param view view
     * @param represents represents
     */
    public RXPlate(IPoint3d vo, IView view, Object represents) {
      this.setVo(vo);
      this.setView(view);
      this.setRepresents(represents);
      this.setColor(Color.BLUE);
    }

    /** {@inheritDoc} */
    @Override
    public void draw(GL2 gl) {

      double delta = 3 * ((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit();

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

      // Draw Arrow
      if (this.getOrientation() < 0.0) {

        double x1 = this.getVo().getX();
        double y1 = this.getVo().getY();
        double z1 = this.getVo().getZ();
        gl.glVertex3d(x1, y1, z1);

        double x2 = this.getVo().getX();
        double y2 = this.getVo().getY() + 2 * delta;
        double z2 = this.getVo().getZ();
        gl.glVertex3d(x2, y2, z2);

        double x3 = this.getVo().getX() - delta / 10;
        double y3 = this.getVo().getY() + 5 * delta / 3;
        double z3 = this.getVo().getZ();
        gl.glVertex3d(x3, y3, z3);

        double x4 = this.getVo().getX();
        double y4 = this.getVo().getY() + 2 * delta;
        double z4 = this.getVo().getZ();
        gl.glVertex3d(x4, y4, z4);

        double x5 = this.getVo().getX() + delta / 10;
        double y5 = this.getVo().getY() + 5 * delta / 3;
        double z5 = this.getVo().getZ();
        gl.glVertex3d(x5, y5, z5);

        double x6 = this.getVo().getX();
        double y6 = this.getVo().getY() + 2 * delta;
        double z6 = this.getVo().getZ();
        gl.glVertex3d(x6, y6, z6);

        double x7 = this.getVo().getX() - delta / 10;
        double y7 = this.getVo().getY() + 4 * delta / 3;
        double z7 = this.getVo().getZ();
        gl.glVertex3d(x7, y7, z7);

        double x8 = this.getVo().getX();
        double y8 = this.getVo().getY() + 5 * delta / 3;
        double z8 = this.getVo().getZ();
        gl.glVertex3d(x8, y8, z8);

        double x9 = this.getVo().getX() + delta / 10;
        double y9 = this.getVo().getY() + 4 * delta / 3;
        double z9 = this.getVo().getZ();
        gl.glVertex3d(x9, y9, z9);

        double x10 = this.getVo().getX();
        double y10 = this.getVo().getY() + 5 * delta / 3;
        double z10 = this.getVo().getZ();
        gl.glVertex3d(x10, y10, z10);

        gl.glEnd();

      } else {

        double x1 = this.getVo().getX();
        double y1 = this.getVo().getY();
        double z1 = this.getVo().getZ();
        gl.glVertex3d(x1, y1, z1);

        double x2 = this.getVo().getX();
        double y2 = this.getVo().getY() - 2 * delta;
        double z2 = this.getVo().getZ();
        gl.glVertex3d(x2, y2, z2);

        double x3 = this.getVo().getX() - delta / 10;
        double y3 = this.getVo().getY() - 5 * delta / 3;
        double z3 = this.getVo().getZ();
        gl.glVertex3d(x3, y3, z3);

        double x4 = this.getVo().getX();
        double y4 = this.getVo().getY() - 2 * delta;
        double z4 = this.getVo().getZ();
        gl.glVertex3d(x4, y4, z4);

        double x5 = this.getVo().getX() + delta / 10;
        double y5 = this.getVo().getY() - 5 * delta / 3;
        double z5 = this.getVo().getZ();
        gl.glVertex3d(x5, y5, z5);

        double x6 = this.getVo().getX();
        double y6 = this.getVo().getY() - 2 * delta;
        double z6 = this.getVo().getZ();
        gl.glVertex3d(x6, y6, z6);

        double x7 = this.getVo().getX() - delta / 10;
        double y7 = this.getVo().getY() - 4 * delta / 3;
        double z7 = this.getVo().getZ();
        gl.glVertex3d(x7, y7, z7);

        double x8 = this.getVo().getX();
        double y8 = this.getVo().getY() - 5 * delta / 3;
        double z8 = this.getVo().getZ();
        gl.glVertex3d(x8, y8, z8);

        double x9 = this.getVo().getX() + delta / 10;
        double y9 = this.getVo().getY() - 4 * delta / 3;
        double z9 = this.getVo().getZ();
        gl.glVertex3d(x9, y9, z9);

        double x10 = this.getVo().getX();
        double y10 = this.getVo().getY() - 5 * delta / 3;
        double z10 = this.getVo().getZ();
        gl.glVertex3d(x10, y10, z10);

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
  public static class RY extends NodalLoadDraw {

    /**
     * Constructor.
     * 
     * @param vo vo
     * @param view view
     * @param represents represents
     */
    public RY(IPoint3d vo, IView view, Object represents) {
      this.setVo(vo);
      this.setView(view);
      this.setRepresents(represents);
      this.setColor(Color.RED);
    }

    /** {@inheritDoc} */
    @Override
    public void draw(GL2 gl) {

      double delta = 3 * ((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit();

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

      // Draw Arrow
      if (this.getOrientation() > 0.0) {

        double x1 = this.getVo().getX();
        double y1 = this.getVo().getY();
        double z1 = this.getVo().getZ();
        gl.glVertex3d(x1, y1, z1);

        double x2 = this.getVo().getX();
        double y2 = this.getVo().getY() + 2 * delta;
        double z2 = this.getVo().getZ();
        gl.glVertex3d(x2, y2, z2);

        double x3 = this.getVo().getX() - delta / 10;
        double y3 = this.getVo().getY() + 5 * delta / 3;
        double z3 = this.getVo().getZ();
        gl.glVertex3d(x3, y3, z3);

        double x4 = this.getVo().getX();
        double y4 = this.getVo().getY() + 2 * delta;
        double z4 = this.getVo().getZ();
        gl.glVertex3d(x4, y4, z4);

        double x5 = this.getVo().getX() + delta / 10;
        double y5 = this.getVo().getY() + 5 * delta / 3;
        double z5 = this.getVo().getZ();
        gl.glVertex3d(x5, y5, z5);

        double x6 = this.getVo().getX();
        double y6 = this.getVo().getY() + 2 * delta;
        double z6 = this.getVo().getZ();
        gl.glVertex3d(x6, y6, z6);

        double x7 = this.getVo().getX() - delta / 10;
        double y7 = this.getVo().getY() + 4 * delta / 3;
        double z7 = this.getVo().getZ();
        gl.glVertex3d(x7, y7, z7);

        double x8 = this.getVo().getX();
        double y8 = this.getVo().getY() + 5 * delta / 3;
        double z8 = this.getVo().getZ();
        gl.glVertex3d(x8, y8, z8);

        double x9 = this.getVo().getX() + delta / 10;
        double y9 = this.getVo().getY() + 4 * delta / 3;
        double z9 = this.getVo().getZ();
        gl.glVertex3d(x9, y9, z9);

        double x10 = this.getVo().getX();
        double y10 = this.getVo().getY() + 5 * delta / 3;
        double z10 = this.getVo().getZ();
        gl.glVertex3d(x10, y10, z10);

        gl.glEnd();

      } else {

        double x1 = this.getVo().getX();
        double y1 = this.getVo().getY();
        double z1 = this.getVo().getZ();
        gl.glVertex3d(x1, y1, z1);

        double x2 = this.getVo().getX();
        double y2 = this.getVo().getY() - 2 * delta;
        double z2 = this.getVo().getZ();
        gl.glVertex3d(x2, y2, z2);

        double x3 = this.getVo().getX() - delta / 10;
        double y3 = this.getVo().getY() - 5 * delta / 3;
        double z3 = this.getVo().getZ();
        gl.glVertex3d(x3, y3, z3);

        double x4 = this.getVo().getX();
        double y4 = this.getVo().getY() - 2 * delta;
        double z4 = this.getVo().getZ();
        gl.glVertex3d(x4, y4, z4);

        double x5 = this.getVo().getX() + delta / 10;
        double y5 = this.getVo().getY() - 5 * delta / 3;
        double z5 = this.getVo().getZ();
        gl.glVertex3d(x5, y5, z5);

        double x6 = this.getVo().getX();
        double y6 = this.getVo().getY() - 2 * delta;
        double z6 = this.getVo().getZ();
        gl.glVertex3d(x6, y6, z6);

        double x7 = this.getVo().getX() - delta / 10;
        double y7 = this.getVo().getY() - 4 * delta / 3;
        double z7 = this.getVo().getZ();
        gl.glVertex3d(x7, y7, z7);

        double x8 = this.getVo().getX();
        double y8 = this.getVo().getY() - 5 * delta / 3;
        double z8 = this.getVo().getZ();
        gl.glVertex3d(x8, y8, z8);

        double x9 = this.getVo().getX() + delta / 10;
        double y9 = this.getVo().getY() - 4 * delta / 3;
        double z9 = this.getVo().getZ();
        gl.glVertex3d(x9, y9, z9);

        double x10 = this.getVo().getX();
        double y10 = this.getVo().getY() - 5 * delta / 3;
        double z10 = this.getVo().getZ();
        gl.glVertex3d(x10, y10, z10);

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
  public static class RYPlate extends NodalLoadDraw {

    /**
     * Constructor.
     * 
     * @param vo vo
     * @param view view
     * @param represents represents
     */
    public RYPlate(IPoint3d vo, IView view, Object represents) {
      this.setVo(vo);
      this.setView(view);
      this.setRepresents(represents);
      this.setColor(Color.RED);
    }

    /** {@inheritDoc} */
    @Override
    public void draw(GL2 gl) {

      double delta = 3 * ((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit();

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

      if (this.getOrientation() > 0.0) {

        // Draw Arrow
        double x1 = this.getVo().getX();
        double y1 = this.getVo().getY();
        double z1 = this.getVo().getZ();
        gl.glVertex3d(x1, y1, z1);

        double x2 = this.getVo().getX() + 2 * delta;
        double y2 = this.getVo().getY();
        double z2 = this.getVo().getZ();
        gl.glVertex3d(x2, y2, z2);

        double x3 = this.getVo().getX() + 5 * delta / 3;
        double y3 = this.getVo().getY() + delta / 10;
        double z3 = this.getVo().getZ();
        gl.glVertex3d(x3, y3, z3);

        double x4 = this.getVo().getX() + 2 * delta;
        double y4 = this.getVo().getY();
        double z4 = this.getVo().getZ();
        gl.glVertex3d(x4, y4, z4);

        double x5 = this.getVo().getX() + 5 * delta / 3;
        double y5 = this.getVo().getY() - delta / 10;
        double z5 = this.getVo().getZ();
        gl.glVertex3d(x5, y5, z5);

        double x6 = this.getVo().getX() + 2 * delta;
        double y6 = this.getVo().getY();
        double z6 = this.getVo().getZ();
        gl.glVertex3d(x6, y6, z6);

        double x7 = this.getVo().getX() + 4 * delta / 3;
        double y7 = this.getVo().getY() + delta / 10;
        double z7 = this.getVo().getZ();
        gl.glVertex3d(x7, y7, z7);

        double x8 = this.getVo().getX() + 5 * delta / 3;
        double y8 = this.getVo().getY();
        double z8 = this.getVo().getZ();
        gl.glVertex3d(x8, y8, z8);

        double x9 = this.getVo().getX() + 4 * delta / 3;
        double y9 = this.getVo().getY() - delta / 10;
        double z9 = this.getVo().getZ();
        gl.glVertex3d(x9, y9, z9);

        double x10 = this.getVo().getX() + 5 * delta / 3;
        double y10 = this.getVo().getY();
        double z10 = this.getVo().getZ();
        gl.glVertex3d(x10, y10, z10);

        gl.glEnd();

      } else {

        double x1 = this.getVo().getX();
        double y1 = this.getVo().getY();
        double z1 = this.getVo().getZ();
        gl.glVertex3d(x1, y1, z1);

        double x2 = this.getVo().getX() - 2 * delta;
        double y2 = this.getVo().getY();
        double z2 = this.getVo().getZ();
        gl.glVertex3d(x2, y2, z2);

        double x3 = this.getVo().getX() - 5 * delta / 3;
        double y3 = this.getVo().getY() + delta / 10;
        double z3 = this.getVo().getZ();
        gl.glVertex3d(x3, y3, z3);

        double x4 = this.getVo().getX() - 2 * delta;
        double y4 = this.getVo().getY();
        double z4 = this.getVo().getZ();
        gl.glVertex3d(x4, y4, z4);

        double x5 = this.getVo().getX() - 5 * delta / 3;
        double y5 = this.getVo().getY() - delta / 10;
        double z5 = this.getVo().getZ();
        gl.glVertex3d(x5, y5, z5);

        double x6 = this.getVo().getX() - 2 * delta;
        double y6 = this.getVo().getY();
        double z6 = this.getVo().getZ();
        gl.glVertex3d(x6, y6, z6);

        double x7 = this.getVo().getX() - 4 * delta / 3;
        double y7 = this.getVo().getY() + delta / 10;
        double z7 = this.getVo().getZ();
        gl.glVertex3d(x7, y7, z7);

        double x8 = this.getVo().getX() - 5 * delta / 3;
        double y8 = this.getVo().getY();
        double z8 = this.getVo().getZ();
        gl.glVertex3d(x8, y8, z8);

        double x9 = this.getVo().getX() - 4 * delta / 3;
        double y9 = this.getVo().getY() - delta / 10;
        double z9 = this.getVo().getZ();
        gl.glVertex3d(x9, y9, z9);

        double x10 = this.getVo().getX() - 5 * delta / 3;
        double y10 = this.getVo().getY();
        double z10 = this.getVo().getZ();
        gl.glVertex3d(x10, y10, z10);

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
  public static class RZ extends NodalLoadDraw {

    /**
     * Constructor.
     * 
     * @param vo vo
     * @param view view
     * @param represents represents
     */
    public RZ(IPoint3d vo, IView view, Object represents) {
      this.setVo(vo);
      this.setView(view);
      this.setRepresents(represents);
      this.setColor(Color.GREEN);
    }

    /** {@inheritDoc} */
    @Override
    public void draw(GL2 gl) {

      double delta = 3 * ((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit();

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

      // Draw Arrow
      if (this.getOrientation() > 0.0) {

        double x1 = this.getVo().getX();
        double y1 = this.getVo().getY();
        double z1 = this.getVo().getZ();
        gl.glVertex3d(x1, y1, z1);

        double x2 = this.getVo().getX();
        double y2 = this.getVo().getY();
        double z2 = this.getVo().getZ() + 2 * delta;
        gl.glVertex3d(x2, y2, z2);

        double x3 = this.getVo().getX() - delta / 10;
        double y3 = this.getVo().getY();
        double z3 = this.getVo().getZ() + 5 * delta / 3;
        gl.glVertex3d(x3, y3, z3);

        double x4 = this.getVo().getX();
        double y4 = this.getVo().getY();
        double z4 = this.getVo().getZ() + 2 * delta;
        gl.glVertex3d(x4, y4, z4);

        double x5 = this.getVo().getX() + delta / 10;
        double y5 = this.getVo().getY();
        double z5 = this.getVo().getZ() + 5 * delta / 3;
        gl.glVertex3d(x5, y5, z5);

        double x6 = this.getVo().getX();
        double y6 = this.getVo().getY();
        double z6 = this.getVo().getZ() + 2 * delta;
        gl.glVertex3d(x6, y6, z6);

        double x7 = this.getVo().getX() - delta / 10;
        double y7 = this.getVo().getY();
        double z7 = this.getVo().getZ() + 4 * delta / 3;
        gl.glVertex3d(x7, y7, z7);

        double x8 = this.getVo().getX();
        double y8 = this.getVo().getY();
        double z8 = this.getVo().getZ() + 5 * delta / 3;
        gl.glVertex3d(x8, y8, z8);

        double x9 = this.getVo().getX() + delta / 10;
        double y9 = this.getVo().getY();
        double z9 = this.getVo().getZ() + 4 * delta / 3;
        gl.glVertex3d(x9, y9, z9);

        double x10 = this.getVo().getX();
        double y10 = this.getVo().getY();
        double z10 = this.getVo().getZ() + 5 * delta / 3;
        gl.glVertex3d(x10, y10, z10);

        gl.glEnd();

      } else {

        double x1 = this.getVo().getX();
        double y1 = this.getVo().getY();
        double z1 = this.getVo().getZ();
        gl.glVertex3d(x1, y1, z1);

        double x2 = this.getVo().getX();
        double y2 = this.getVo().getY();
        double z2 = this.getVo().getZ() - 2 * delta;
        gl.glVertex3d(x2, y2, z2);

        double x3 = this.getVo().getX() - delta / 10;
        double y3 = this.getVo().getY();
        double z3 = this.getVo().getZ() - 5 * delta / 3;
        gl.glVertex3d(x3, y3, z3);

        double x4 = this.getVo().getX();
        double y4 = this.getVo().getY();
        double z4 = this.getVo().getZ() - 2 * delta;
        gl.glVertex3d(x4, y4, z4);

        double x5 = this.getVo().getX() + delta / 10;
        double y5 = this.getVo().getY();
        double z5 = this.getVo().getZ() - 5 * delta / 3;
        gl.glVertex3d(x5, y5, z5);

        double x6 = this.getVo().getX();
        double y6 = this.getVo().getY();
        double z6 = this.getVo().getZ() - 2 * delta;
        gl.glVertex3d(x6, y6, z6);

        double x7 = this.getVo().getX() - delta / 10;
        double y7 = this.getVo().getY();
        double z7 = this.getVo().getZ() - 4 * delta / 3;
        gl.glVertex3d(x7, y7, z7);

        double x8 = this.getVo().getX();
        double y8 = this.getVo().getY();
        double z8 = this.getVo().getZ() - 5 * delta / 3;
        gl.glVertex3d(x8, y8, z8);

        double x9 = this.getVo().getX() + delta / 10;
        double y9 = this.getVo().getY();
        double z9 = this.getVo().getZ() - 4 * delta / 3;
        gl.glVertex3d(x9, y9, z9);

        double x10 = this.getVo().getX();
        double y10 = this.getVo().getY();
        double z10 = this.getVo().getZ() - 5 * delta / 3;
        gl.glVertex3d(x10, y10, z10);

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

}
