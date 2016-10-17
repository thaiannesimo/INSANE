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
import java.util.ArrayList;

/**
 * @author Debora Cordeiro
 * @since September 2009
 */
public abstract class PreDisplacementDraw extends Draw {

  private IPoint3d vo;

  /**
   * Inner class DXP.
   */
  public static class DXP extends PreDisplacementDraw {

    /**
     * Constructor.
     * 
     * @param vo vo
     * @param view view
     * @param represents represents
     */
    public DXP(IPoint3d vo, IView view, Object represents) {
      this.setVo(vo);
      this.setView(view);
      this.setRepresents(represents);
    }

    /** {@inheritDoc} */
    @Override
    public void draw(GL2 gl) {
      // delta value;
      double delta = (3 * (((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit()));
      // delta = 1;
      // computing the points of this draw
      IPoint3d p0 = new IPoint3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ());
      IPoint3d p1 = new IPoint3d(this.getVo().getX(), this.getVo().getY() - delta / 3.0, this.getVo().getZ());
      IPoint3d p2 = new IPoint3d(this.getVo().getX(), this.getVo().getY() - 2 * delta / 3.0, this.getVo().getZ());

      IPoint3d p3 = new IPoint3d(this.getVo().getX() + delta, this.getVo().getY() - delta / 15.0, this.getVo().getZ());
      IPoint3d p4 = new IPoint3d(this.getVo().getX() + delta, this.getVo().getY() - delta / 3.0, this.getVo().getZ());
      IPoint3d p5 = new IPoint3d(this.getVo().getX() + delta, this.getVo().getY() - 2 * delta / 3.0,
          this.getVo().getZ());

      IPoint3d p6 = new IPoint3d(this.getVo().getX() + delta - delta / 15.0, this.getVo().getY() - delta / 15.0,
          this.getVo().getZ());
      IPoint3d p7 = new IPoint3d(this.getVo().getX() + delta - delta / 15.0, this.getVo().getY() + delta / 15.0,
          this.getVo().getZ());
      IPoint3d p8 = new IPoint3d(this.getVo().getX() + delta + delta / 15.0, this.getVo().getY() + delta / 15.0,
          this.getVo().getZ());
      IPoint3d p9 = new IPoint3d(this.getVo().getX() + delta + delta / 15.0, this.getVo().getY() - delta / 15.0,
          this.getVo().getZ());

      IPoint3d p10 = new IPoint3d(this.getVo().getX() + delta - delta / 8.0,
          this.getVo().getY() - delta / 3.0 + delta / 10.0, this.getVo().getZ());
      IPoint3d p11 = new IPoint3d(this.getVo().getX() + delta - delta / 8.0,
          this.getVo().getY() - delta / 3.0 - delta / 10.0, this.getVo().getZ());

      Color color1 = new Color(0.25f, 0.25f, 1.0f);
      float[] colors1 = new float[3];
      color1.getRGBColorComponents(colors1);

      gl.glLineWidth(2.0f);

      gl.glPolygonMode(GL2.GL_FRONT_AND_BACK, GL2.GL_FILL);
      gl.glEnable(GL2.GL_POLYGON_OFFSET_FILL);
      gl.glPolygonOffset(0.5f, 0.5f);

      // line 1
      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
      gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
      // gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
      gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
      gl.glEnd();
      gl.glFlush();

      // line 2
      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
      gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
      // gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
      gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
      gl.glEnd();
      gl.glFlush();

      // square
      gl.glBegin(GL2.GL_LINE_LOOP);
      gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
      gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());
      gl.glVertex3d(p7.getX(), p7.getY(), p7.getZ());
      gl.glVertex3d(p8.getX(), p8.getY(), p8.getZ());
      gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
      gl.glEnd();
      gl.glFlush();

      // arrow
      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
      gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
      gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
      gl.glEnd();
      gl.glFlush();

      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
      gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
      gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
      gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
      gl.glEnd();
      gl.glFlush();

      gl.glDisable(GL2.GL_POLYGON_OFFSET_FILL);
      gl.glLineWidth(1.0f);
    }

  }

  /**
   * Inner class DX.
   */
  public static class DXN extends PreDisplacementDraw {

    /**
     * Constructor.
     * 
     * @param vo vo
     * @param view view
     * @param represents represents
     */
    public DXN(IPoint3d vo, IView view, Object represents) {
      this.setVo(vo);
      this.setView(view);
      this.setRepresents(represents);
    }

    /** {@inheritDoc} */
    @Override
    public void draw(GL2 gl) {
      // delta value;
      double delta = (3 * (((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit()));
      // delta = 1;
      // computing the points of this draw
      IPoint3d p0 = new IPoint3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ());
      IPoint3d p1 = new IPoint3d(this.getVo().getX(), this.getVo().getY() - delta / 3.0, this.getVo().getZ());
      IPoint3d p2 = new IPoint3d(this.getVo().getX(), this.getVo().getY() - 2 * delta / 3.0, this.getVo().getZ());

      IPoint3d p3 = new IPoint3d(this.getVo().getX() - delta, this.getVo().getY() - delta / 15.0, this.getVo().getZ());
      IPoint3d p4 = new IPoint3d(this.getVo().getX() - delta, this.getVo().getY() - delta / 3.0, this.getVo().getZ());
      IPoint3d p5 = new IPoint3d(this.getVo().getX() - delta, this.getVo().getY() - 2 * delta / 3.0,
          this.getVo().getZ());

      IPoint3d p6 = new IPoint3d(this.getVo().getX() - delta - delta / 15.0, this.getVo().getY() - delta / 15.0,
          this.getVo().getZ());
      IPoint3d p7 = new IPoint3d(this.getVo().getX() - delta - delta / 15.0, this.getVo().getY() + delta / 15.0,
          this.getVo().getZ());
      IPoint3d p8 = new IPoint3d(this.getVo().getX() - delta + delta / 15.0, this.getVo().getY() + delta / 15.0,
          this.getVo().getZ());
      IPoint3d p9 = new IPoint3d(this.getVo().getX() - delta + delta / 15.0, this.getVo().getY() - delta / 15.0,
          this.getVo().getZ());

      IPoint3d p10 = new IPoint3d(this.getVo().getX() - delta + delta / 8.0,
          this.getVo().getY() - delta / 3.0 + delta / 10.0, this.getVo().getZ());
      IPoint3d p11 = new IPoint3d(this.getVo().getX() - delta + delta / 8.0,
          this.getVo().getY() - delta / 3.0 - delta / 10.0, this.getVo().getZ());

      Color color1 = new Color(0.25f, 0.25f, 1.0f);
      float[] colors1 = new float[3];
      color1.getRGBColorComponents(colors1);

      gl.glLineWidth(2.0f);

      gl.glPolygonMode(GL2.GL_FRONT_AND_BACK, GL2.GL_FILL);
      gl.glEnable(GL2.GL_POLYGON_OFFSET_FILL);
      gl.glPolygonOffset(0.5f, 0.5f);

      // line 1
      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
      gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
      // gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
      gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
      gl.glEnd();
      gl.glFlush();

      // line 2
      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
      gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
      // gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
      gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
      gl.glEnd();
      gl.glFlush();

      // square
      gl.glBegin(GL2.GL_LINE_LOOP);
      gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
      gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());
      gl.glVertex3d(p7.getX(), p7.getY(), p7.getZ());
      gl.glVertex3d(p8.getX(), p8.getY(), p8.getZ());
      gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
      gl.glEnd();
      gl.glFlush();

      // arrow
      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
      gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
      gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
      gl.glEnd();
      gl.glFlush();

      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
      gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
      gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
      gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
      gl.glEnd();
      gl.glFlush();

      gl.glDisable(GL2.GL_POLYGON_OFFSET_FILL);
      gl.glLineWidth(1.0f);
    }

  }

  /**
   * Inner class DY.
   */
  public static class DYP extends PreDisplacementDraw {

    /**
     * Constructor.
     * 
     * @param vo vo
     * @param view view
     * @param represents represents
     */
    public DYP(IPoint3d vo, IView view, Object represents) {
      this.setVo(vo);
      this.setView(view);
      this.setRepresents(represents);
    }

    /** {@inheritDoc} */
    @Override
    public void draw(GL2 gl) {
      // delta value;
      double delta = (3 * (((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit()));
      // delta = 1;
      // computing the points of this draw
      IPoint3d p0 = new IPoint3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ());
      IPoint3d p1 = new IPoint3d(this.getVo().getX() - delta / 3.0, this.getVo().getY(), this.getVo().getZ());
      IPoint3d p2 = new IPoint3d(this.getVo().getX() - 2 * delta / 3.0, this.getVo().getY(), this.getVo().getZ());

      IPoint3d p3 = new IPoint3d(this.getVo().getX() - delta / 15.0, this.getVo().getY() + delta, this.getVo().getZ());
      IPoint3d p4 = new IPoint3d(this.getVo().getX() - delta / 3.0, this.getVo().getY() + delta, this.getVo().getZ());
      IPoint3d p5 = new IPoint3d(this.getVo().getX() - 2 * delta / 3.0, this.getVo().getY() + delta,
          this.getVo().getZ());

      IPoint3d p6 = new IPoint3d(this.getVo().getX() - delta / 15.0, this.getVo().getY() + delta - delta / 15.0,
          this.getVo().getZ());
      IPoint3d p7 = new IPoint3d(this.getVo().getX() + delta / 15.0, this.getVo().getY() + delta - delta / 15.0,
          this.getVo().getZ());
      IPoint3d p8 = new IPoint3d(this.getVo().getX() + delta / 15.0, this.getVo().getY() + delta + delta / 15.0,
          this.getVo().getZ());
      IPoint3d p9 = new IPoint3d(this.getVo().getX() - delta / 15.0, this.getVo().getY() + delta + delta / 15.0,
          this.getVo().getZ());

      IPoint3d p10 = new IPoint3d(this.getVo().getX() - delta / 3.0 + delta / 10.0,
          this.getVo().getY() + delta - delta / 8.0, this.getVo().getZ());
      IPoint3d p11 = new IPoint3d(this.getVo().getX() - delta / 3.0 - delta / 10.0,
          this.getVo().getY() + delta - delta / 8.0, this.getVo().getZ());

      Color color1 = new Color(1.0f, 0.25f, 0.25f);
      float[] colors1 = new float[3];
      color1.getRGBColorComponents(colors1);

      gl.glLineWidth(2.0f);

      gl.glPolygonMode(GL2.GL_FRONT_AND_BACK, GL2.GL_FILL);
      gl.glEnable(GL2.GL_POLYGON_OFFSET_FILL);
      gl.glPolygonOffset(0.5f, 0.5f);

      // line 1
      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
      gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
      // gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
      gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
      gl.glEnd();
      gl.glFlush();

      // line 2
      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
      gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
      // gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
      gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
      gl.glEnd();
      gl.glFlush();

      // square
      gl.glBegin(GL2.GL_LINE_LOOP);
      gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
      gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());
      gl.glVertex3d(p7.getX(), p7.getY(), p7.getZ());
      gl.glVertex3d(p8.getX(), p8.getY(), p8.getZ());
      gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
      gl.glEnd();
      gl.glFlush();

      // arrow
      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
      gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
      gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
      gl.glEnd();
      gl.glFlush();

      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
      gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
      gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
      gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
      gl.glEnd();
      gl.glFlush();

      gl.glDisable(GL2.GL_POLYGON_OFFSET_FILL);
      gl.glLineWidth(1.0f);
    }

  }

  /**
   * Inner class DY.
   */
  public static class DYN extends PreDisplacementDraw {

    /**
     * Constructor.
     * 
     * @param vo vo
     * @param view view
     * @param represents represents
     */
    public DYN(IPoint3d vo, IView view, Object represents) {
      this.setVo(vo);
      this.setView(view);
      this.setRepresents(represents);
    }

    /** {@inheritDoc} */
    @Override
    public void draw(GL2 gl) {
      // delta value;
      double delta = (3 * (((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit()));
      // delta = 1;
      // computing the points of this draw
      IPoint3d p0 = new IPoint3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ());
      IPoint3d p1 = new IPoint3d(this.getVo().getX() - delta / 3.0, this.getVo().getY(), this.getVo().getZ());
      IPoint3d p2 = new IPoint3d(this.getVo().getX() - 2 * delta / 3.0, this.getVo().getY(), this.getVo().getZ());

      IPoint3d p3 = new IPoint3d(this.getVo().getX() - delta / 15.0, this.getVo().getY() - delta, this.getVo().getZ());
      IPoint3d p4 = new IPoint3d(this.getVo().getX() - delta / 3.0, this.getVo().getY() - delta, this.getVo().getZ());
      IPoint3d p5 = new IPoint3d(this.getVo().getX() - 2 * delta / 3.0, this.getVo().getY() - delta,
          this.getVo().getZ());

      IPoint3d p6 = new IPoint3d(this.getVo().getX() - delta / 15.0, this.getVo().getY() - delta + delta / 15.0,
          this.getVo().getZ());
      IPoint3d p7 = new IPoint3d(this.getVo().getX() + delta / 15.0, this.getVo().getY() - delta + delta / 15.0,
          this.getVo().getZ());
      IPoint3d p8 = new IPoint3d(this.getVo().getX() + delta / 15.0, this.getVo().getY() - delta - delta / 15.0,
          this.getVo().getZ());
      IPoint3d p9 = new IPoint3d(this.getVo().getX() - delta / 15.0, this.getVo().getY() - delta - delta / 15.0,
          this.getVo().getZ());

      IPoint3d p10 = new IPoint3d(this.getVo().getX() - delta / 3.0 + delta / 10.0,
          this.getVo().getY() - delta + delta / 8.0, this.getVo().getZ());
      IPoint3d p11 = new IPoint3d(this.getVo().getX() - delta / 3.0 - delta / 10.0,
          this.getVo().getY() - delta + delta / 8.0, this.getVo().getZ());

      Color color1 = new Color(1.0f, 0.25f, 0.25f);
      float[] colors1 = new float[3];
      color1.getRGBColorComponents(colors1);

      gl.glLineWidth(2.0f);

      gl.glPolygonMode(GL2.GL_FRONT_AND_BACK, GL2.GL_FILL);
      gl.glEnable(GL2.GL_POLYGON_OFFSET_FILL);
      gl.glPolygonOffset(0.5f, 0.5f);

      // line 1
      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
      gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
      // gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
      gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
      gl.glEnd();
      gl.glFlush();

      // line 2
      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
      gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
      // gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
      gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
      gl.glEnd();
      gl.glFlush();

      // square
      gl.glBegin(GL2.GL_LINE_LOOP);
      gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
      gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());
      gl.glVertex3d(p7.getX(), p7.getY(), p7.getZ());
      gl.glVertex3d(p8.getX(), p8.getY(), p8.getZ());
      gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
      gl.glEnd();
      gl.glFlush();

      // arrow
      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
      gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
      gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
      gl.glEnd();
      gl.glFlush();

      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
      gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
      gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
      gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
      gl.glEnd();
      gl.glFlush();

      gl.glDisable(GL2.GL_POLYGON_OFFSET_FILL);
      gl.glLineWidth(1.0f);
    }

  }

  /**
   * Inner class DZ.
   */
  public static class DZP extends PreDisplacementDraw {

    /**
     * Constructor.
     * 
     * @param vo vo
     * @param view view
     * @param represents represents
     */
    public DZP(IPoint3d vo, IView view, Object represents) {
      this.setVo(vo);
      this.setView(view);
      this.setRepresents(represents);
    }

    /** {@inheritDoc} */
    @Override
    public void draw(GL2 gl) {
      // delta value;
      double delta = (3 * (((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit()));
      // delta = 1;
      // computing the points of this draw
      IPoint3d p0 = new IPoint3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ());
      IPoint3d p1 = new IPoint3d(this.getVo().getX(), this.getVo().getY() - delta / 3.0, this.getVo().getZ());
      IPoint3d p2 = new IPoint3d(this.getVo().getX(), this.getVo().getY() - 2 * delta / 3.0, this.getVo().getZ());

      IPoint3d p3 = new IPoint3d(this.getVo().getX(), this.getVo().getY() - delta / 15.0, this.getVo().getZ() + delta);
      IPoint3d p4 = new IPoint3d(this.getVo().getX(), this.getVo().getY() - delta / 3.0, this.getVo().getZ() + delta);
      IPoint3d p5 = new IPoint3d(this.getVo().getX(), this.getVo().getY() - 2 * delta / 3.0,
          this.getVo().getZ() + delta);

      IPoint3d p6 = new IPoint3d(this.getVo().getX(), this.getVo().getY() - delta / 15.0,
          this.getVo().getZ() + delta + delta / 15.0);
      IPoint3d p7 = new IPoint3d(this.getVo().getX(), this.getVo().getY() + delta / 15.0,
          this.getVo().getZ() + delta + delta / 15.0);
      IPoint3d p8 = new IPoint3d(this.getVo().getX(), this.getVo().getY() + delta / 15.0,
          this.getVo().getZ() + delta - delta / 15.0);
      IPoint3d p9 = new IPoint3d(this.getVo().getX(), this.getVo().getY() - delta / 15.0,
          this.getVo().getZ() + delta - delta / 15.0);

      IPoint3d p10 = new IPoint3d(this.getVo().getX(), this.getVo().getY() - delta / 3.0 + delta / 10.0,
          this.getVo().getZ() + delta - delta / 8.0);
      IPoint3d p11 = new IPoint3d(this.getVo().getX(), this.getVo().getY() - delta / 3.0 - delta / 10.0,
          this.getVo().getZ() + delta - delta / 8.0);

      Color color1 = new Color(0.25f, 1.0f, 0.25f);
      float[] colors1 = new float[3];
      color1.getRGBColorComponents(colors1);

      gl.glLineWidth(2.0f);

      gl.glPolygonMode(GL2.GL_FRONT_AND_BACK, GL2.GL_FILL);
      gl.glEnable(GL2.GL_POLYGON_OFFSET_FILL);
      gl.glPolygonOffset(0.5f, 0.5f);

      // line 1
      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
      gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
      // gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
      gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
      gl.glEnd();
      gl.glFlush();

      // line 2
      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
      gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
      // gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
      gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
      gl.glEnd();
      gl.glFlush();

      // square
      gl.glBegin(GL2.GL_LINE_LOOP);
      gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
      gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());
      gl.glVertex3d(p7.getX(), p7.getY(), p7.getZ());
      gl.glVertex3d(p8.getX(), p8.getY(), p8.getZ());
      gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
      gl.glEnd();
      gl.glFlush();

      // arrow
      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
      gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
      gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
      gl.glEnd();
      gl.glFlush();

      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
      gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
      gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
      gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
      gl.glEnd();
      gl.glFlush();

      gl.glDisable(GL2.GL_POLYGON_OFFSET_FILL);
      gl.glLineWidth(1.0f);
    }

  }

  /**
   * Inner class DZ.
   */
  public static class DZN extends PreDisplacementDraw {

    /**
     * Constructor.
     * 
     * @param vo vo
     * @param view view
     * @param represents represents
     */
    public DZN(IPoint3d vo, IView view, Object represents) {
      this.setVo(vo);
      this.setView(view);
      this.setRepresents(represents);
    }

    /** {@inheritDoc} */
    @Override
    public void draw(GL2 gl) {
      // delta value;
      double delta = (3 * (((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit()));
      // delta = 1;
      // computing the points of this draw
      IPoint3d p0 = new IPoint3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ());
      IPoint3d p1 = new IPoint3d(this.getVo().getX(), this.getVo().getY() - delta / 3.0, this.getVo().getZ());
      IPoint3d p2 = new IPoint3d(this.getVo().getX(), this.getVo().getY() - 2 * delta / 3.0, this.getVo().getZ());

      IPoint3d p3 = new IPoint3d(this.getVo().getX(), this.getVo().getY() - delta / 15.0, this.getVo().getZ() - delta);
      IPoint3d p4 = new IPoint3d(this.getVo().getX(), this.getVo().getY() - delta / 3.0, this.getVo().getZ() - delta);
      IPoint3d p5 = new IPoint3d(this.getVo().getX(), this.getVo().getY() - 2 * delta / 3.0,
          this.getVo().getZ() - delta);

      IPoint3d p6 = new IPoint3d(this.getVo().getX(), this.getVo().getY() - delta / 15.0,
          this.getVo().getZ() - delta - delta / 15.0);
      IPoint3d p7 = new IPoint3d(this.getVo().getX(), this.getVo().getY() + delta / 15.0,
          this.getVo().getZ() - delta - delta / 15.0);
      IPoint3d p8 = new IPoint3d(this.getVo().getX(), this.getVo().getY() + delta / 15.0,
          this.getVo().getZ() - delta + delta / 15.0);
      IPoint3d p9 = new IPoint3d(this.getVo().getX(), this.getVo().getY() - delta / 15.0,
          this.getVo().getZ() - delta + delta / 15.0);

      IPoint3d p10 = new IPoint3d(this.getVo().getX(), this.getVo().getY() - delta / 3.0 + delta / 10.0,
          this.getVo().getZ() - delta + delta / 8.0);
      IPoint3d p11 = new IPoint3d(this.getVo().getX(), this.getVo().getY() - delta / 3.0 - delta / 10.0,
          this.getVo().getZ() - delta + delta / 8.0);

      Color color1 = new Color(0.25f, 1.0f, 0.25f);
      float[] colors1 = new float[3];
      color1.getRGBColorComponents(colors1);

      gl.glLineWidth(2.0f);

      gl.glPolygonMode(GL2.GL_FRONT_AND_BACK, GL2.GL_FILL);
      gl.glEnable(GL2.GL_POLYGON_OFFSET_FILL);
      gl.glPolygonOffset(0.5f, 0.5f);

      // line 1
      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
      gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
      // gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
      gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
      gl.glEnd();
      gl.glFlush();

      // line 2
      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
      gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
      // gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
      gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
      gl.glEnd();
      gl.glFlush();

      // square
      gl.glBegin(GL2.GL_LINE_LOOP);
      gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
      gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());
      gl.glVertex3d(p7.getX(), p7.getY(), p7.getZ());
      gl.glVertex3d(p8.getX(), p8.getY(), p8.getZ());
      gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
      gl.glEnd();
      gl.glFlush();

      // arrow
      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
      gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
      gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
      gl.glEnd();
      gl.glFlush();

      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
      gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
      gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
      gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
      gl.glEnd();
      gl.glFlush();

      gl.glDisable(GL2.GL_POLYGON_OFFSET_FILL);
      gl.glLineWidth(1.0f);
    }

  }

  /**
   * Inner class RX.
   */
  public static class RXP extends PreDisplacementDraw {

    /**
     * Constructor.
     * 
     * @param vo vo
     * @param view view
     * @param represents represents
     */
    public RXP(IPoint3d vo, IView view, Object represents) {
      this.setVo(vo);
      this.setView(view);
      this.setRepresents(represents);
    }

    /** {@inheritDoc} */
    @Override
    public void draw(GL2 gl) {
      double delta = (3 * (((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit()));
      ArrayList<IPoint3d> plist = new ArrayList<IPoint3d>();

      for (double i = 0.0; i < Math.PI / 4.0; i += delta / 50) {
        double z = -1.0 * delta * Math.cos(i);
        double y = 1.0 * delta * Math.sin(i);
        IPoint3d p = new IPoint3d(this.getVo().getX(), this.getVo().getY() + y, this.getVo().getZ() + z);
        plist.add(p);
      }

      IPoint3d p0 = new IPoint3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ());
      IPoint3d p1 = new IPoint3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ() - 1.5 * delta);
      IPoint3d p2 = new IPoint3d(this.getVo().getX(), this.getVo().getY() + 1.5 * delta * Math.sin(Math.PI / 4.0),
          this.getVo().getZ() - 1.5 * delta * Math.cos(Math.PI / 4.0));

      IPoint3d p3 = plist.get(plist.size() - 1);
      IPoint3d p4 = new IPoint3d(p3.getX(), p3.getY() - delta / 5.0, p3.getZ() - delta / 10.0);
      IPoint3d p5 = new IPoint3d(p3.getX(), p3.getY() - delta / 10.0, p3.getZ() - delta / 5.0);

      Color color = new Color(0.25f, 0.25f, 1.0f);
      float[] colors = new float[3];
      color.getRGBColorComponents(colors);

      gl.glLineWidth(2.0f);

      gl.glPolygonMode(GL2.GL_FRONT_AND_BACK, GL2.GL_FILL);
      gl.glEnable(GL2.GL_POLYGON_OFFSET_FILL);
      gl.glPolygonOffset(0.5f, 0.5f);

      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor4f(colors[0], colors[1], colors[2], 0.6f);
      gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
      gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
      gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
      gl.glEnd();
      gl.glFlush();

      // angular arrow
      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor3f(colors[0], colors[1], colors[2]);
      for (int i = 0; i < plist.size(); i++) {
        gl.glVertex3d(plist.get(i).getX(), plist.get(i).getY(), plist.get(i).getZ());
      }

      gl.glEnd();
      gl.glFlush();

      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor4f(colors[0], colors[1], colors[2], 0.6f);
      gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
      gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
      gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
      gl.glEnd();
      gl.glFlush();
      gl.glLineWidth(1.0f);

    }

  }

  /**
   * Inner class RX.
   */
  public static class RXN extends PreDisplacementDraw {

    /**
     * Constructor.
     * 
     * @param vo vo
     * @param view view
     * @param represents represents
     */
    public RXN(IPoint3d vo, IView view, Object represents) {
      this.setVo(vo);
      this.setView(view);
      this.setRepresents(represents);
    }

    /** {@inheritDoc} */
    @Override
    public void draw(GL2 gl) {
      double delta = (3 * (((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit()));
      ArrayList<IPoint3d> plist = new ArrayList<IPoint3d>();

      for (double i = 0.0; i < Math.PI / 4.0; i += delta / 50) {
        double z = 1.0 * delta * Math.cos(i);
        double y = 1.0 * delta * Math.sin(i);
        IPoint3d p = new IPoint3d(this.getVo().getX(), this.getVo().getY() + y, this.getVo().getZ() + z);
        plist.add(p);
      }

      IPoint3d p0 = new IPoint3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ());
      IPoint3d p1 = new IPoint3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ() + 1.5 * delta);
      IPoint3d p2 = new IPoint3d(this.getVo().getX(), this.getVo().getY() + 1.5 * delta * Math.sin(Math.PI / 4.0),
          this.getVo().getZ() + 1.5 * delta * Math.cos(Math.PI / 4.0));

      IPoint3d p3 = plist.get(plist.size() - 1);
      IPoint3d p4 = new IPoint3d(p3.getX(), p3.getY() - delta / 5.0, p3.getZ() + delta / 10.0);
      IPoint3d p5 = new IPoint3d(p3.getX(), p3.getY() - delta / 10.0, p3.getZ() + delta / 5.0);

      Color color = new Color(0.25f, 0.25f, 1.0f);
      float[] colors = new float[3];
      color.getRGBColorComponents(colors);

      gl.glLineWidth(2.0f);

      gl.glPolygonMode(GL2.GL_FRONT_AND_BACK, GL2.GL_FILL);
      gl.glEnable(GL2.GL_POLYGON_OFFSET_FILL);
      gl.glPolygonOffset(0.5f, 0.5f);

      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor4f(colors[0], colors[1], colors[2], 0.6f);
      gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
      gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
      gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
      gl.glEnd();
      gl.glFlush();

      // angular arrow
      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor3f(colors[0], colors[1], colors[2]);
      for (int i = 0; i < plist.size(); i++) {
        gl.glVertex3d(plist.get(i).getX(), plist.get(i).getY(), plist.get(i).getZ());
      }

      gl.glEnd();
      gl.glFlush();

      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor4f(colors[0], colors[1], colors[2], 0.6f);
      gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
      gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
      gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
      gl.glEnd();
      gl.glFlush();
      gl.glLineWidth(1.0f);
    }

  }

  /**
   * Inner class RXPlate.
   */
  public static class RXPlateP extends PreDisplacementDraw {

    /**
     * Constructor.
     * 
     * @param vo vo
     * @param view view
     * @param represents represents
     */
    public RXPlateP(IPoint3d vo, IView view, Object represents) {
      this.setVo(vo);
      this.setView(view);
      this.setRepresents(represents);
    }

    /** {@inheritDoc} */
    @Override
    public void draw(GL2 gl) {
      double delta = (3 * (((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit()));
      ArrayList<IPoint3d> plist = new ArrayList<IPoint3d>();

      for (double i = 0.0; i < Math.PI / 4.0; i += delta / 50) {
        double x = 1.0 * delta * Math.cos(i);
        double z = 1.0 * delta * Math.sin(i);
        IPoint3d p = new IPoint3d(this.getVo().getX() - x, this.getVo().getY(), this.getVo().getZ() - z);
        plist.add(p);
      }

      IPoint3d p0 = new IPoint3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ());
      IPoint3d p1 = new IPoint3d(this.getVo().getX() - 1.5 * delta, this.getVo().getY(), this.getVo().getZ());
      IPoint3d p2 = new IPoint3d(this.getVo().getX() - 1.5 * delta * Math.cos(Math.PI / 4.0), this.getVo().getY(),
          this.getVo().getZ() - 1.5 * delta * Math.sin(Math.PI / 4.0));

      IPoint3d p3 = plist.get(plist.size() - 1);
      IPoint3d p4 = new IPoint3d(p3.getX() - delta / 10.0, p3.getY(), p3.getZ() + delta / 5.0);
      IPoint3d p5 = new IPoint3d(p3.getX() - delta / 5.0, p3.getY(), p3.getZ() + delta / 10.0);

      Color color = new Color(0.25f, 0.25f, 1.0f);
      float[] colors = new float[3];
      color.getRGBColorComponents(colors);

      gl.glLineWidth(2.0f);

      gl.glPolygonMode(GL2.GL_FRONT_AND_BACK, GL2.GL_FILL);
      gl.glEnable(GL2.GL_POLYGON_OFFSET_FILL);
      gl.glPolygonOffset(0.5f, 0.5f);

      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor4f(colors[0], colors[1], colors[2], 0.6f);
      gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
      gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
      gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
      gl.glEnd();
      gl.glFlush();

      // angular arrow
      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor3f(colors[0], colors[1], colors[2]);
      for (int i = 0; i < plist.size(); i++) {
        gl.glVertex3d(plist.get(i).getX(), plist.get(i).getY(), plist.get(i).getZ());
      }

      gl.glEnd();
      gl.glFlush();

      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor4f(colors[0], colors[1], colors[2], 0.6f);
      gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
      gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
      gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
      gl.glEnd();
      gl.glFlush();
      gl.glLineWidth(1.0f);
    }

  }

  /**
   * Inner class RXPlate.
   */
  public static class RXPlateN extends PreDisplacementDraw {

    /**
     * Constructor.
     * 
     * @param vo vo
     * @param view view
     * @param represents represents
     */
    public RXPlateN(IPoint3d vo, IView view, Object represents) {
      this.setVo(vo);
      this.setView(view);
      this.setRepresents(represents);
    }

    /** {@inheritDoc} */
    @Override
    public void draw(GL2 gl) {
      double delta = (3 * (((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit()));
      ArrayList<IPoint3d> plist = new ArrayList<IPoint3d>();

      for (double i = 0.0; i < Math.PI / 4.0; i += delta / 50) {
        double x = 1.0 * delta * Math.cos(i);
        double z = 1.0 * delta * Math.sin(i);
        IPoint3d p = new IPoint3d(this.getVo().getX() + x, this.getVo().getY(), this.getVo().getZ() - z);
        plist.add(p);
      }

      IPoint3d p0 = new IPoint3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ());
      IPoint3d p1 = new IPoint3d(this.getVo().getX() + 1.5 * delta, this.getVo().getY(), this.getVo().getZ());
      IPoint3d p2 = new IPoint3d(this.getVo().getX() + 1.5 * delta * Math.cos(Math.PI / 4.0), this.getVo().getY(),
          this.getVo().getZ() - 1.5 * delta * Math.sin(Math.PI / 4.0));

      IPoint3d p3 = plist.get(plist.size() - 1);
      IPoint3d p4 = new IPoint3d(p3.getX() + delta / 10.0, p3.getY(), p3.getZ() + delta / 5.0);
      IPoint3d p5 = new IPoint3d(p3.getX() + delta / 5.0, p3.getY(), p3.getZ() + delta / 10.0);

      Color color = new Color(0.25f, 0.25f, 1.0f);
      float[] colors = new float[3];
      color.getRGBColorComponents(colors);

      gl.glLineWidth(2.0f);

      gl.glPolygonMode(GL2.GL_FRONT_AND_BACK, GL2.GL_FILL);
      gl.glEnable(GL2.GL_POLYGON_OFFSET_FILL);
      gl.glPolygonOffset(0.5f, 0.5f);

      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor4f(colors[0], colors[1], colors[2], 0.6f);
      gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
      gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
      gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
      gl.glEnd();
      gl.glFlush();

      // angular arrow
      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor3f(colors[0], colors[1], colors[2]);
      for (int i = 0; i < plist.size(); i++) {
        gl.glVertex3d(plist.get(i).getX(), plist.get(i).getY(), plist.get(i).getZ());
      }

      gl.glEnd();
      gl.glFlush();

      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor4f(colors[0], colors[1], colors[2], 0.6f);
      gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
      gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
      gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
      gl.glEnd();
      gl.glFlush();
      gl.glLineWidth(1.0f);

    }

  }

  /**
   * Inner class RY.
   */
  public static class RYP extends PreDisplacementDraw {

    /**
     * Constructor.
     * 
     * @param vo vo
     * @param view view
     * @param represents represents
     */
    public RYP(IPoint3d vo, IView view, Object represents) {
      this.setVo(vo);
      this.setView(view);
      this.setRepresents(represents);
    }

    /** {@inheritDoc} */
    @Override
    public void draw(GL2 gl) {
      double delta = (3 * (((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit()));
      ArrayList<IPoint3d> plist = new ArrayList<IPoint3d>();

      for (double i = 0.0; i < Math.PI / 4.0; i += delta / 50) {
        double x = 1.0 * delta * Math.cos(i);
        double z = 1.0 * delta * Math.sin(i);
        IPoint3d p = new IPoint3d(this.getVo().getX() + x, this.getVo().getY(), this.getVo().getZ() - z);
        plist.add(p);
      }

      IPoint3d p0 = new IPoint3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ());
      IPoint3d p1 = new IPoint3d(this.getVo().getX() + 1.5 * delta, this.getVo().getY(), this.getVo().getZ());
      IPoint3d p2 = new IPoint3d(this.getVo().getX() + 1.5 * delta * Math.cos(Math.PI / 4.0), this.getVo().getY(),
          this.getVo().getZ() - 1.5 * delta * Math.sin(Math.PI / 4.0));

      IPoint3d p3 = plist.get(plist.size() - 1);
      IPoint3d p4 = new IPoint3d(p3.getX() + delta / 10.0, p3.getY(), p3.getZ() + delta / 5.0);
      IPoint3d p5 = new IPoint3d(p3.getX() + delta / 5.0, p3.getY(), p3.getZ() + delta / 10.0);

      Color color = new Color(1.0f, 0.25f, 0.25f);
      float[] colors = new float[3];
      color.getRGBColorComponents(colors);

      gl.glLineWidth(2.0f);

      gl.glPolygonMode(GL2.GL_FRONT_AND_BACK, GL2.GL_FILL);
      gl.glEnable(GL2.GL_POLYGON_OFFSET_FILL);
      gl.glPolygonOffset(0.5f, 0.5f);

      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor4f(colors[0], colors[1], colors[2], 0.6f);
      gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
      gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
      gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
      gl.glEnd();
      gl.glFlush();

      // angular arrow
      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor3f(colors[0], colors[1], colors[2]);
      for (int i = 0; i < plist.size(); i++) {
        gl.glVertex3d(plist.get(i).getX(), plist.get(i).getY(), plist.get(i).getZ());
      }

      gl.glEnd();
      gl.glFlush();

      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor4f(colors[0], colors[1], colors[2], 0.6f);
      gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
      gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
      gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
      gl.glEnd();
      gl.glFlush();
      gl.glLineWidth(1.0f);

    }

  }

  /**
   * Inner class RY.
   */
  public static class RYN extends PreDisplacementDraw {

    /**
     * Constructor.
     * 
     * @param vo vo
     * @param view view
     * @param represents represents
     */
    public RYN(IPoint3d vo, IView view, Object represents) {
      this.setVo(vo);
      this.setView(view);
      this.setRepresents(represents);
    }

    /** {@inheritDoc} */
    @Override
    public void draw(GL2 gl) {
      double delta = (3 * (((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit()));
      ArrayList<IPoint3d> plist = new ArrayList<IPoint3d>();

      for (double i = 0.0; i < Math.PI / 4.0; i += delta / 50) {
        double x = 1.0 * delta * Math.cos(i);
        double z = 1.0 * delta * Math.sin(i);
        IPoint3d p = new IPoint3d(this.getVo().getX() - x, this.getVo().getY(), this.getVo().getZ() - z);
        plist.add(p);
      }

      IPoint3d p0 = new IPoint3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ());
      IPoint3d p1 = new IPoint3d(this.getVo().getX() - 1.5 * delta, this.getVo().getY(), this.getVo().getZ());
      IPoint3d p2 = new IPoint3d(this.getVo().getX() - 1.5 * delta * Math.cos(Math.PI / 4.0), this.getVo().getY(),
          this.getVo().getZ() - 1.5 * delta * Math.sin(Math.PI / 4.0));

      IPoint3d p3 = plist.get(plist.size() - 1);
      IPoint3d p4 = new IPoint3d(p3.getX() - delta / 10.0, p3.getY(), p3.getZ() + delta / 5.0);
      IPoint3d p5 = new IPoint3d(p3.getX() - delta / 5.0, p3.getY(), p3.getZ() + delta / 10.0);

      Color color = new Color(1.0f, 0.25f, 0.25f);
      float[] colors = new float[3];
      color.getRGBColorComponents(colors);

      gl.glLineWidth(2.0f);

      gl.glPolygonMode(GL2.GL_FRONT_AND_BACK, GL2.GL_FILL);
      gl.glEnable(GL2.GL_POLYGON_OFFSET_FILL);
      gl.glPolygonOffset(0.5f, 0.5f);

      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor4f(colors[0], colors[1], colors[2], 0.6f);
      gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
      gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
      gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
      gl.glEnd();
      gl.glFlush();

      // angular arrow
      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor3f(colors[0], colors[1], colors[2]);
      for (int i = 0; i < plist.size(); i++) {
        gl.glVertex3d(plist.get(i).getX(), plist.get(i).getY(), plist.get(i).getZ());
      }

      gl.glEnd();
      gl.glFlush();

      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor4f(colors[0], colors[1], colors[2], 0.6f);
      gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
      gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
      gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
      gl.glEnd();
      gl.glFlush();
      gl.glLineWidth(1.0f);
    }

  }

  /**
   * Inner class RX.
   */
  public static class RYPlateP extends PreDisplacementDraw {

    /**
     * Constructor.
     * 
     * @param vo vo
     * @param view view
     * @param represents represents
     */
    public RYPlateP(IPoint3d vo, IView view, Object represents) {
      this.setVo(vo);
      this.setView(view);
      this.setRepresents(represents);
    }

    /** {@inheritDoc} */
    @Override
    public void draw(GL2 gl) {
      double delta = (3 * (((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit()));
      ArrayList<IPoint3d> plist = new ArrayList<IPoint3d>();

      for (double i = 0.0; i < Math.PI / 4.0; i += delta / 50) {
        double z = -1.0 * delta * Math.cos(i);
        double y = 1.0 * delta * Math.sin(i);
        IPoint3d p = new IPoint3d(this.getVo().getX(), this.getVo().getY() + y, this.getVo().getZ() + z);
        plist.add(p);
      }

      IPoint3d p0 = new IPoint3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ());
      IPoint3d p1 = new IPoint3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ() - 1.5 * delta);
      IPoint3d p2 = new IPoint3d(this.getVo().getX(), this.getVo().getY() + 1.5 * delta * Math.sin(Math.PI / 4.0),
          this.getVo().getZ() - 1.5 * delta * Math.cos(Math.PI / 4.0));

      IPoint3d p3 = plist.get(plist.size() - 1);
      IPoint3d p4 = new IPoint3d(p3.getX(), p3.getY() - delta / 5.0, p3.getZ() - delta / 10.0);
      IPoint3d p5 = new IPoint3d(p3.getX(), p3.getY() - delta / 10.0, p3.getZ() - delta / 5.0);

      Color color = new Color(1.0f, 0.25f, 0.25f);
      float[] colors = new float[3];
      color.getRGBColorComponents(colors);

      gl.glLineWidth(2.0f);

      gl.glPolygonMode(GL2.GL_FRONT_AND_BACK, GL2.GL_FILL);
      gl.glEnable(GL2.GL_POLYGON_OFFSET_FILL);
      gl.glPolygonOffset(0.5f, 0.5f);

      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor4f(colors[0], colors[1], colors[2], 0.6f);
      gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
      gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
      gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
      gl.glEnd();
      gl.glFlush();

      // angular arrow
      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor3f(colors[0], colors[1], colors[2]);
      for (int i = 0; i < plist.size(); i++) {
        gl.glVertex3d(plist.get(i).getX(), plist.get(i).getY(), plist.get(i).getZ());
      }

      gl.glEnd();
      gl.glFlush();

      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor4f(colors[0], colors[1], colors[2], 0.6f);
      gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
      gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
      gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
      gl.glEnd();
      gl.glFlush();
      gl.glLineWidth(1.0f);

    }

  }

  /**
   * Inner class RX.
   */
  public static class RYPlateN extends PreDisplacementDraw {

    /**
     * Constructor.
     * 
     * @param vo vo
     * @param view view
     * @param represents represents
     */
    public RYPlateN(IPoint3d vo, IView view, Object represents) {
      this.setVo(vo);
      this.setView(view);
      this.setRepresents(represents);
    }

    /** {@inheritDoc} */
    @Override
    public void draw(GL2 gl) {
      double delta = (3 * (((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit()));
      ArrayList<IPoint3d> plist = new ArrayList<IPoint3d>();

      for (double i = 0.0; i < Math.PI / 4.0; i += delta / 50) {
        double z = 1.0 * delta * Math.cos(i);
        double y = 1.0 * delta * Math.sin(i);
        IPoint3d p = new IPoint3d(this.getVo().getX(), this.getVo().getY() + y, this.getVo().getZ() + z);
        plist.add(p);
      }

      IPoint3d p0 = new IPoint3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ());
      IPoint3d p1 = new IPoint3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ() + 1.5 * delta);
      IPoint3d p2 = new IPoint3d(this.getVo().getX(), this.getVo().getY() + 1.5 * delta * Math.sin(Math.PI / 4.0),
          this.getVo().getZ() + 1.5 * delta * Math.cos(Math.PI / 4.0));

      IPoint3d p3 = plist.get(plist.size() - 1);
      IPoint3d p4 = new IPoint3d(p3.getX(), p3.getY() - delta / 5.0, p3.getZ() + delta / 10.0);
      IPoint3d p5 = new IPoint3d(p3.getX(), p3.getY() - delta / 10.0, p3.getZ() + delta / 5.0);

      Color color = new Color(1.0f, 0.25f, 0.25f);
      float[] colors = new float[3];
      color.getRGBColorComponents(colors);

      gl.glLineWidth(2.0f);

      gl.glPolygonMode(GL2.GL_FRONT_AND_BACK, GL2.GL_FILL);
      gl.glEnable(GL2.GL_POLYGON_OFFSET_FILL);
      gl.glPolygonOffset(0.5f, 0.5f);

      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor4f(colors[0], colors[1], colors[2], 0.6f);
      gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
      gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
      gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
      gl.glEnd();
      gl.glFlush();

      // angular arrow
      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor3f(colors[0], colors[1], colors[2]);
      for (int i = 0; i < plist.size(); i++) {
        gl.glVertex3d(plist.get(i).getX(), plist.get(i).getY(), plist.get(i).getZ());
      }

      gl.glEnd();
      gl.glFlush();

      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor4f(colors[0], colors[1], colors[2], 0.6f);
      gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
      gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
      gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
      gl.glEnd();
      gl.glFlush();
      gl.glLineWidth(1.0f);
    }

  }

  /**
   * Inner class RZ.
   */
  public static class RZP extends PreDisplacementDraw {

    /**
     * Constructor.
     * 
     * @param vo vo
     * @param view view
     * @param represents represents
     */
    public RZP(IPoint3d vo, IView view, Object represents) {
      this.setVo(vo);
      this.setView(view);
      this.setRepresents(represents);
    }

    /** {@inheritDoc} */
    @Override
    public void draw(GL2 gl) {
      double delta = (3 * (((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit()));
      ArrayList<IPoint3d> plist = new ArrayList<IPoint3d>();

      for (double i = 0.0; i < Math.PI / 4.0; i += delta / 50) {
        double x = 1.0 * delta * Math.cos(i);
        double y = 1.0 * delta * Math.sin(i);
        IPoint3d p = new IPoint3d(this.getVo().getX() + x, this.getVo().getY() + y, this.getVo().getZ());
        plist.add(p);
      }

      IPoint3d p0 = new IPoint3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ());
      IPoint3d p1 = new IPoint3d(this.getVo().getX() + 1.5 * delta, this.getVo().getY(), this.getVo().getZ());
      IPoint3d p2 = new IPoint3d(this.getVo().getX() + 1.5 * delta * Math.cos(Math.PI / 4.0),
          this.getVo().getY() + 1.5 * delta * Math.sin(Math.PI / 4.0), this.getVo().getZ());

      IPoint3d p3 = plist.get(plist.size() - 1);
      IPoint3d p4 = new IPoint3d(p3.getX() + delta / 10.0, p3.getY() - delta / 5.0, this.getVo().getZ());
      IPoint3d p5 = new IPoint3d(p3.getX() + delta / 5.0, p3.getY() - delta / 10.0, this.getVo().getZ());

      Color color = new Color(0.25f, 1.0f, 0.25f);
      float[] colors = new float[3];
      color.getRGBColorComponents(colors);

      gl.glLineWidth(2.0f);

      gl.glPolygonMode(GL2.GL_FRONT_AND_BACK, GL2.GL_FILL);
      gl.glEnable(GL2.GL_POLYGON_OFFSET_FILL);
      gl.glPolygonOffset(0.5f, 0.5f);

      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor4f(colors[0], colors[1], colors[2], 0.6f);
      gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
      gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
      gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
      gl.glEnd();
      gl.glFlush();

      // angular arrow
      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor3f(colors[0], colors[1], colors[2]);
      for (int i = 0; i < plist.size(); i++) {
        gl.glVertex3d(plist.get(i).getX(), plist.get(i).getY(), plist.get(i).getZ());
      }

      gl.glEnd();
      gl.glFlush();

      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor4f(colors[0], colors[1], colors[2], 0.6f);
      gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
      gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
      gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
      gl.glEnd();
      gl.glFlush();
      gl.glLineWidth(1.0f);

    }

  }

  /**
   * Inner class RZ.
   */
  public static class RZN extends PreDisplacementDraw {

    /**
     * Constructor.
     * 
     * @param vo vo
     * @param view view
     * @param represents represents
     */
    public RZN(IPoint3d vo, IView view, Object represents) {
      this.setVo(vo);
      this.setView(view);
      this.setRepresents(represents);
    }

    /** {@inheritDoc} */
    @Override
    public void draw(GL2 gl) {
      double delta = (3 * (((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit()));
      ArrayList<IPoint3d> plist = new ArrayList<IPoint3d>();

      for (double i = 0.0; i < Math.PI / 4.0; i += delta / 50) {
        double x = 1.0 * delta * Math.cos(i);
        double y = 1.0 * delta * Math.sin(i);
        IPoint3d p = new IPoint3d(this.getVo().getX() - x, this.getVo().getY() + y, this.getVo().getZ());
        plist.add(p);
      }

      IPoint3d p0 = new IPoint3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ());
      IPoint3d p1 = new IPoint3d(this.getVo().getX() - 1.5 * delta, this.getVo().getY(), this.getVo().getZ());
      IPoint3d p2 = new IPoint3d(this.getVo().getX() - 1.5 * delta * Math.cos(Math.PI / 4.0),
          this.getVo().getY() + 1.5 * delta * Math.sin(Math.PI / 4.0), this.getVo().getZ());

      IPoint3d p3 = plist.get(plist.size() - 1);
      IPoint3d p4 = new IPoint3d(p3.getX() - delta / 10.0, p3.getY() - delta / 5.0, this.getVo().getZ());
      IPoint3d p5 = new IPoint3d(p3.getX() - delta / 5.0, p3.getY() - delta / 10.0, this.getVo().getZ());

      Color color = new Color(0.25f, 1.0f, 0.25f);
      float[] colors = new float[3];
      color.getRGBColorComponents(colors);

      gl.glLineWidth(2.0f);

      gl.glPolygonMode(GL2.GL_FRONT_AND_BACK, GL2.GL_FILL);
      gl.glEnable(GL2.GL_POLYGON_OFFSET_FILL);
      gl.glPolygonOffset(0.5f, 0.5f);

      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor4f(colors[0], colors[1], colors[2], 0.6f);
      gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
      gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
      gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
      gl.glEnd();
      gl.glFlush();

      // angular arrow
      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor3f(colors[0], colors[1], colors[2]);
      for (int i = 0; i < plist.size(); i++) {
        gl.glVertex3d(plist.get(i).getX(), plist.get(i).getY(), plist.get(i).getZ());
      }

      gl.glEnd();
      gl.glFlush();

      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor4f(colors[0], colors[1], colors[2], 0.6f);
      gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
      gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
      gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
      gl.glEnd();
      gl.glFlush();

      gl.glLineWidth(1.0f);
    }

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
    // TODO Auto-generated method stub
    return null;
  }

  /** {@inheritDoc} */
  public int getOrientation() {
    // TODO Auto-generated method stub
    return 0;
  }

  /** {@inheritDoc} */
  public Shape getRotatedBounds() {
    // TODO Auto-generated method stub
    return null;
  }

  /** {@inheritDoc} */
  public void setLocation(Point loc) {
    // TODO Auto-generated method stub

  }

  /** {@inheritDoc} */
  public void setOrientation(int orient) {
    // TODO Auto-generated method stub

  }

}
