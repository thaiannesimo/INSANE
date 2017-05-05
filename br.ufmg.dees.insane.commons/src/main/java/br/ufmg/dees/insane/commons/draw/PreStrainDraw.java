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
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import com.jogamp.opengl.GL2;

import java.awt.Color;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.Shape;
import java.util.ArrayList;

/**
 * PreStrainDraw class.
 * @author Debora Cordeiro, Tulio Antunes
 * @since March 2013
 */
public abstract class PreStrainDraw extends Draw {

  private Edge e;
  private IMatrix m;
  private double[] angles;

  /**
   * Inner class DXP.
   */
  public static class DxP extends PreStrainDraw {

    /**
     * Constructor.
     * @param e e
     * @param view view
     * @param represents represents
     */
    public DxP(Edge e, IView view, Object represents) {
      this.setE(e);
      this.setView(view);
      this.setRepresents(represents);
    }

    @Override
    public void draw(GL2 gl) {

      Color color1 = new Color(0.25f, 0.25f, 0.70f);
      float[] colors1 = new float[3];
      color1.getRGBColorComponents(colors1);

      gl.glLineWidth(2.0f);

      gl.glPolygonMode(GL2.GL_FRONT_AND_BACK, GL2.GL_FILL);
      gl.glEnable(GL2.GL_POLYGON_OFFSET_FILL);
      gl.glPolygonOffset(0.5f, 0.5f);

      // line 1
      IPoint3d vo = this.getE().getVStart().getCoords();
      double delta = ((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit();
      IPoint3d p0 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY(), vo.getZ()), false);
      IPoint3d p1 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() - delta / 6.0, vo.getZ()), false);
      IPoint3d p2 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() - delta / 3.0, vo.getZ()), false);

      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
      gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
      gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
      gl.glEnd();
      gl.glFlush();

      // line 2
      IPoint3d p3 = this.toGlobalI(new IPoint3d(vo.getX() + delta / 2, vo.getY() - delta / 30.0, vo.getZ()), false);
      IPoint3d p4 = this.toGlobalI(new IPoint3d(vo.getX() + delta / 2, vo.getY() - delta / 6.0, vo.getZ()), false);
      IPoint3d p5 = this.toGlobalI(new IPoint3d(vo.getX() + delta / 2, vo.getY() - delta / 3.0, vo.getZ()), false);

      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
      gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
      gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
      gl.glEnd();
      gl.glFlush();

      // square
      IPoint3d p6 = this.toGlobalI(new IPoint3d(vo.getX() + delta / 2 - delta / 30.0, vo.getY() - delta / 30.0, vo.getZ()), false);
      IPoint3d p7 = this.toGlobalI(new IPoint3d(vo.getX() + delta / 2 - delta / 30.0, vo.getY() + delta / 30.0, vo.getZ()), false);
      IPoint3d p8 = this.toGlobalI(new IPoint3d(vo.getX() + delta / 2 + delta / 30.0, vo.getY() + delta / 30.0, vo.getZ()), false);
      IPoint3d p9 = this.toGlobalI(new IPoint3d(vo.getX() + delta / 2 + delta / 30.0, vo.getY() - delta / 30.0, vo.getZ()), false);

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

      IPoint3d p10 = this.toGlobalI(new IPoint3d(vo.getX() + delta / 2 - delta / 16.0, vo.getY() - delta / 6.0 + delta / 20.0, vo.getZ()), false);
      IPoint3d p11 = this.toGlobalI(new IPoint3d(vo.getX() + delta / 2 - delta / 16.0, vo.getY() - delta / 6.0 - delta / 20.0, vo.getZ()), false);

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
  public static class DxN extends PreStrainDraw {

    /**
     * Constructor.
     * @param e e
     * @param view view
     * @param represents represents
     */
    public DxN(Edge e, IView view, Object represents) {
      this.setE(e);
      this.setView(view);
      this.setRepresents(represents);
    }

    @Override
    public void draw(GL2 gl) {

      Color color1 = new Color(0.25f, 0.25f, 0.70f);
      float[] colors1 = new float[3];
      color1.getRGBColorComponents(colors1);

      gl.glLineWidth(2.0f);

      gl.glPolygonMode(GL2.GL_FRONT_AND_BACK, GL2.GL_FILL);
      gl.glEnable(GL2.GL_POLYGON_OFFSET_FILL);
      gl.glPolygonOffset(0.5f, 0.5f);

      // line 1
      IPoint3d vo = this.getE().getVStart().getCoords();
      double delta = ((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit();
      IPoint3d p0 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY(), vo.getZ()), false);
      IPoint3d p1 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() - delta / 6.0, vo.getZ()), false);
      IPoint3d p2 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() - delta / 3.0, vo.getZ()), false);

      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
      gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
      gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
      gl.glEnd();
      gl.glFlush();

      // line 2
      IPoint3d p3 = this.toGlobalI(new IPoint3d(vo.getX() - delta / 2, vo.getY() - delta / 30.0, vo.getZ()), false);
      IPoint3d p4 = this.toGlobalI(new IPoint3d(vo.getX() - delta / 2, vo.getY() - delta / 6.0, vo.getZ()), false);
      IPoint3d p5 = this.toGlobalI(new IPoint3d(vo.getX() - delta / 2, vo.getY() - delta / 3.0, vo.getZ()), false);

      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
      gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
      gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
      gl.glEnd();
      gl.glFlush();

      // square
      IPoint3d p6 = this.toGlobalI(new IPoint3d(vo.getX() - delta / 2 - delta / 30.0, vo.getY() - delta / 30.0, vo.getZ()), false);
      IPoint3d p7 = this.toGlobalI(new IPoint3d(vo.getX() - delta / 2 - delta / 30.0, vo.getY() + delta / 30.0, vo.getZ()), false);
      IPoint3d p8 = this.toGlobalI(new IPoint3d(vo.getX() - delta / 2 + delta / 30.0, vo.getY() + delta / 30.0, vo.getZ()), false);
      IPoint3d p9 = this.toGlobalI(new IPoint3d(vo.getX() - delta / 2 + delta / 30.0, vo.getY() - delta / 30.0, vo.getZ()), false);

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

      IPoint3d p10 = this.toGlobalI(new IPoint3d(vo.getX() - delta / 2 + delta / 16.0, vo.getY() - delta / 6.0 + delta / 20.0, vo.getZ()), false);
      IPoint3d p11 = this.toGlobalI(new IPoint3d(vo.getX() - delta / 2 + delta / 16.0, vo.getY() - delta / 6.0 - delta / 20.0, vo.getZ()), false);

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
  public static class DyP extends PreStrainDraw {

    /**
     * Constructor.
     * @param e e
     * @param view view
     * @param represents represents
     */
    public DyP(Edge e, IView view, Object represents) {
      this.setE(e);
      this.setView(view);
      this.setRepresents(represents);
    }

    @Override
    public void draw(GL2 gl) {

      Color color1 = new Color(0.70f, 0.25f, 0.25f);
      float[] colors1 = new float[3];
      color1.getRGBColorComponents(colors1);

      gl.glLineWidth(2.0f);

      gl.glPolygonMode(GL2.GL_FRONT_AND_BACK, GL2.GL_FILL);
      gl.glEnable(GL2.GL_POLYGON_OFFSET_FILL);
      gl.glPolygonOffset(0.5f, 0.5f);

      // line 1
      IPoint3d vo = this.getE().getVStart().getCoords();
      double delta = ((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit();
      IPoint3d p0 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY(), vo.getZ()), false);
      IPoint3d p1 = this.toGlobalI(new IPoint3d(vo.getX() - delta / 6.0, vo.getY(), vo.getZ()), false);
      IPoint3d p2 = this.toGlobalI(new IPoint3d(vo.getX() - delta / 3.0, vo.getY(), vo.getZ()), false);

      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
      gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
      gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
      gl.glEnd();
      gl.glFlush();

      // line 2
      IPoint3d p3 = this.toGlobalI(new IPoint3d(vo.getX() - delta / 30.0, vo.getY() + delta / 2, vo.getZ()), false);
      IPoint3d p4 = this.toGlobalI(new IPoint3d(vo.getX() - delta / 6.0, vo.getY() + delta / 2, vo.getZ()), false);
      IPoint3d p5 = this.toGlobalI(new IPoint3d(vo.getX() - delta / 3.0, vo.getY() + delta / 2, vo.getZ()), false);

      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
      gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
      gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
      gl.glEnd();
      gl.glFlush();

      // square
      IPoint3d p6 = this.toGlobalI(new IPoint3d(vo.getX() - delta / 30.0, vo.getY() + delta / 2 - delta / 30.0, vo.getZ()), false);
      IPoint3d p7 = this.toGlobalI(new IPoint3d(vo.getX() + delta / 30.0, vo.getY() + delta / 2 - delta / 30.0, vo.getZ()), false);
      IPoint3d p8 = this.toGlobalI(new IPoint3d(vo.getX() + delta / 30.0, vo.getY() + delta / 2 + delta / 30.0, vo.getZ()), false);
      IPoint3d p9 = this.toGlobalI(new IPoint3d(vo.getX() - delta / 30.0, vo.getY() + delta / 2 + delta / 30.0, vo.getZ()), false);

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

      IPoint3d p10 = this.toGlobalI(new IPoint3d(vo.getX() - delta / 6.0 + delta / 20.0, vo.getY() + delta / 2 - delta / 16.0, vo.getZ()), false);
      IPoint3d p11 = this.toGlobalI(new IPoint3d(vo.getX() - delta / 6.0 - delta / 20.0, vo.getY() + delta / 2 - delta / 16.0, vo.getZ()), false);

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
  public static class DyN extends PreStrainDraw {

    /**
     * Constructor.
     * @param e e
     * @param view view
     * @param represents represents
     */
    public DyN(Edge e, IView view, Object represents) {
      this.setE(e);
      this.setView(view);
      this.setRepresents(represents);
    }

    @Override
    public void draw(GL2 gl) {

      Color color1 = new Color(0.70f, 0.25f, 0.25f);
      float[] colors1 = new float[3];
      color1.getRGBColorComponents(colors1);

      gl.glLineWidth(2.0f);

      gl.glPolygonMode(GL2.GL_FRONT_AND_BACK, GL2.GL_FILL);
      gl.glEnable(GL2.GL_POLYGON_OFFSET_FILL);
      gl.glPolygonOffset(0.5f, 0.5f);

      // line 1
      IPoint3d vo = this.getE().getVStart().getCoords();
      double delta = ((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit();
      IPoint3d p0 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY(), vo.getZ()), false);
      IPoint3d p1 = this.toGlobalI(new IPoint3d(vo.getX() - delta / 6.0, vo.getY(), vo.getZ()), false);
      IPoint3d p2 = this.toGlobalI(new IPoint3d(vo.getX() - delta / 3.0, vo.getY(), vo.getZ()), false);

      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
      gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
      gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
      gl.glEnd();
      gl.glFlush();

      // line 2
      IPoint3d p3 = this.toGlobalI(new IPoint3d(vo.getX() - delta / 30.0, vo.getY() - delta / 2, vo.getZ()), false);
      IPoint3d p4 = this.toGlobalI(new IPoint3d(vo.getX() - delta / 6.0, vo.getY() - delta / 2, vo.getZ()), false);
      IPoint3d p5 = this.toGlobalI(new IPoint3d(vo.getX() - delta / 3.0, vo.getY() - delta / 2, vo.getZ()), false);

      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
      gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
      gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
      gl.glEnd();
      gl.glFlush();

      // square
      IPoint3d p6 = this.toGlobalI(new IPoint3d(vo.getX() - delta / 30.0, vo.getY() - delta / 2 + delta / 30.0, vo.getZ()), false);
      IPoint3d p7 = this.toGlobalI(new IPoint3d(vo.getX() + delta / 30.0, vo.getY() - delta / 2 + delta / 30.0, vo.getZ()), false);
      IPoint3d p8 = this.toGlobalI(new IPoint3d(vo.getX() + delta / 30.0, vo.getY() - delta / 2 - delta / 30.0, vo.getZ()), false);
      IPoint3d p9 = this.toGlobalI(new IPoint3d(vo.getX() - delta / 30.0, vo.getY() - delta / 2 - delta / 30.0, vo.getZ()), false);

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

      IPoint3d p10 = this.toGlobalI(new IPoint3d(vo.getX() - delta / 6.0 + delta / 20.0, vo.getY() - delta / 2 + delta / 16.0, vo.getZ()), false);
      IPoint3d p11 = this.toGlobalI(new IPoint3d(vo.getX() - delta / 6.0 - delta / 20.0, vo.getY() - delta / 2 + delta / 16.0, vo.getZ()), false);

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
  public static class DzP extends PreStrainDraw {

    /**
     * Constructor.
     * @param e e
     * @param view view
     * @param represents represents
     */
    public DzP(Edge e, IView view, Object represents) {
      this.setE(e);
      this.setView(view);
      this.setRepresents(represents);
    }

    @Override
    public void draw(GL2 gl) {

      Color color1 = new Color(0.25f, 0.70f, 0.25f);
      float[] colors1 = new float[3];
      color1.getRGBColorComponents(colors1);

      gl.glLineWidth(2.0f);

      gl.glPolygonMode(GL2.GL_FRONT_AND_BACK, GL2.GL_FILL);
      gl.glEnable(GL2.GL_POLYGON_OFFSET_FILL);
      gl.glPolygonOffset(0.5f, 0.5f);

      // line 1
      IPoint3d vo = this.getE().getVStart().getCoords();
      double delta = ((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit();
      IPoint3d p0 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY(), vo.getZ()), false);
      IPoint3d p1 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() - delta / 6.0, vo.getZ()), false);
      IPoint3d p2 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() - delta / 3.0, vo.getZ()), false);

      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
      gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
      gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
      gl.glEnd();
      gl.glFlush();

      // line 2
      IPoint3d p3 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() - delta / 30.0, vo.getZ() + delta / 2), false);
      IPoint3d p4 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() - delta / 6.0, vo.getZ() + delta / 2), false);
      IPoint3d p5 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() - delta / 3.0, vo.getZ() + delta / 2), false);

      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
      gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
      gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
      gl.glEnd();
      gl.glFlush();

      // square
      IPoint3d p6 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() - delta / 30.0, vo.getZ() + delta / 2 + delta / 30.0), false);
      IPoint3d p7 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() + delta / 30.0, vo.getZ() + delta / 2 + delta / 30.0), false);
      IPoint3d p8 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() + delta / 30.0, vo.getZ() + delta / 2 - delta / 30.0), false);
      IPoint3d p9 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() - delta / 30.0, vo.getZ() + delta / 2 - delta / 30.0), false);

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

      IPoint3d p10 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() - delta / 6.0 + delta / 20.0, vo.getZ() + delta / 2 - delta / 16.0), false);
      IPoint3d p11 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() - delta / 6.0 - delta / 20.0, vo.getZ() + delta / 2 - delta / 16.0), false);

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
  public static class DzN extends PreStrainDraw {

    /**
     * Constructor.
     * @param e e
     * @param view view
     * @param represents represents
     */
    public DzN(Edge e, IView view, Object represents) {
      this.setE(e);
      this.setView(view);
      this.setRepresents(represents);
    }

    @Override
    public void draw(GL2 gl) {

      Color color1 = new Color(0.25f, 0.70f, 0.25f);
      float[] colors1 = new float[3];
      color1.getRGBColorComponents(colors1);

      gl.glLineWidth(2.0f);

      gl.glPolygonMode(GL2.GL_FRONT_AND_BACK, GL2.GL_FILL);
      gl.glEnable(GL2.GL_POLYGON_OFFSET_FILL);
      gl.glPolygonOffset(0.5f, 0.5f);

      // line 1
      IPoint3d vo = this.getE().getVStart().getCoords();
      double delta = ((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit();
      IPoint3d p0 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY(), vo.getZ()), false);
      IPoint3d p1 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() - delta / 6.0, vo.getZ()), false);
      IPoint3d p2 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() - delta / 3.0, vo.getZ()), false);

      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
      gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
      gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
      gl.glEnd();
      gl.glFlush();

      // line 2
      IPoint3d p3 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() - delta / 30.0, vo.getZ() - delta / 2), false);
      IPoint3d p4 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() - delta / 6.0, vo.getZ() - delta / 2), false);
      IPoint3d p5 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() - delta / 3.0, vo.getZ() - delta / 2), false);

      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
      gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
      gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
      gl.glEnd();
      gl.glFlush();

      // square
      IPoint3d p6 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() - delta / 30.0, vo.getZ() - delta / 2 - delta / 30.0), false);
      IPoint3d p7 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() + delta / 30.0, vo.getZ() - delta / 2 - delta / 30.0), false);
      IPoint3d p8 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() + delta / 30.0, vo.getZ() - delta / 2 + delta / 30.0), false);
      IPoint3d p9 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() - delta / 30.0, vo.getZ() - delta / 2 + delta / 30.0), false);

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

      IPoint3d p10 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() - delta / 6.0 + delta / 20.0, vo.getZ() - delta / 2 + delta / 16.0), false);
      IPoint3d p11 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() - delta / 6.0 - delta / 20.0, vo.getZ() - delta / 2 + delta / 16.0), false);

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
  public static class RxP extends PreStrainDraw {

    /**
     * Constructor.
     * @param e e
     * @param view view
     * @param represents represents
     */
    public RxP(Edge e, IView view, Object represents) {
      this.setE(e);
      this.setView(view);
      this.setRepresents(represents);
    }

    @Override
    public void draw(GL2 gl) {

      // origin point
      IPoint3d vo = this.getE().getVStart().getCoords();

      double delta = ((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit();
      ArrayList<IPoint3d> plist = new ArrayList<IPoint3d>();

      for (double i = 0.0; i < Math.PI / 8.0; i += delta / 50) {
        double z = -1.0 * delta / 2 * Math.cos(i);
        double y = 1.0 * delta / 2 * Math.sin(i);
        IPoint3d p = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() + y, vo.getZ() + z), false);
        plist.add(p);
      }

      Color color = new Color(0.25f, 0.25f, 0.70f);
      float[] colors = new float[3];
      color.getRGBColorComponents(colors);

      gl.glLineWidth(2.0f);

      gl.glPolygonMode(GL2.GL_FRONT_AND_BACK, GL2.GL_FILL);
      gl.glEnable(GL2.GL_POLYGON_OFFSET_FILL);
      gl.glPolygonOffset(0.5f, 0.5f);

      IPoint3d p0 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY(), vo.getZ()), false);
      IPoint3d p1 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY(), vo.getZ() - 1.5 * delta / 2), false);
      IPoint3d p2 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() + 1.5 * delta / 2 * Math.sin(Math.PI / 8.0), vo.getZ() - 1.5 * delta / 2 * Math.cos(Math.PI / 8.0)), false);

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
      gl.glLineWidth(1.0f);

    }

  }

  /**
   * Inner class RX.
   */
  public static class RxN extends PreStrainDraw {

    /**
     * Constructor.
     * @param e e
     * @param view view
     * @param represents represents
     */
    public RxN(Edge e, IView view, Object represents) {
      this.setE(e);
      this.setView(view);
      this.setRepresents(represents);
    }

    @Override
    public void draw(GL2 gl) {

      // origin point
      IPoint3d vo = this.getE().getVStart().getCoords();

      double delta = ((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit();
      ArrayList<IPoint3d> plist = new ArrayList<IPoint3d>();

      for (double i = 0.0; i < Math.PI / 8.0; i += delta / 50) {
        double z = 1.0 * delta / 2 * Math.cos(i);
        double y = 1.0 * delta / 2 * Math.sin(i);
        IPoint3d p = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() + y, vo.getZ() + z), false);
        plist.add(p);
      }

      Color color = new Color(0.25f, 0.25f, 0.70f);
      float[] colors = new float[3];
      color.getRGBColorComponents(colors);

      gl.glLineWidth(2.0f);

      gl.glPolygonMode(GL2.GL_FRONT_AND_BACK, GL2.GL_FILL);
      gl.glEnable(GL2.GL_POLYGON_OFFSET_FILL);
      gl.glPolygonOffset(0.5f, 0.5f);

      IPoint3d p0 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY(), vo.getZ()), false);
      IPoint3d p1 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY(), vo.getZ() + 1.5 * delta / 2), false);
      IPoint3d p2 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() + 1.5 * delta / 2 * Math.sin(Math.PI / 8.0), vo.getZ() + 1.5 * delta / 2 * Math.cos(Math.PI / 8.0)), false);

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
      gl.glLineWidth(1.0f);
    }

  }

  /**
   * Inner class RY.
   */
  public static class RyN extends PreStrainDraw {

    /**
     * Constructor.
     * @param e e
     * @param view view
     * @param represents represents
     */
    public RyN(Edge e, IView view, Object represents) {
      this.setE(e);
      this.setView(view);
      this.setRepresents(represents);
    }

    @Override
    public void draw(GL2 gl) {

      // origin point
      IPoint3d vo = this.getE().getVStart().getCoords();

      double delta = ((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit();
      ArrayList<IPoint3d> plist = new ArrayList<IPoint3d>();

      for (double i = 0.0; i < Math.PI / 8.0; i += delta / 50) {
        double x = 1.0 * delta / 2 * Math.cos(i);
        double z = 1.0 * delta / 2 * Math.sin(i);
        IPoint3d p = this.toGlobalI(new IPoint3d(vo.getX() - x, vo.getY(), vo.getZ() - z), false);
        plist.add(p);
      }

      Color color = new Color(0.70f, 0.25f, 0.25f);
      float[] colors = new float[3];
      color.getRGBColorComponents(colors);

      gl.glLineWidth(2.0f);

      gl.glPolygonMode(GL2.GL_FRONT_AND_BACK, GL2.GL_FILL);
      gl.glEnable(GL2.GL_POLYGON_OFFSET_FILL);
      gl.glPolygonOffset(0.5f, 0.5f);

      IPoint3d p0 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY(), vo.getZ()), false);
      IPoint3d p1 = this.toGlobalI(new IPoint3d(vo.getX() - 1.5 * delta / 2, vo.getY(), vo.getZ()), false);
      IPoint3d p2 = this.toGlobalI(new IPoint3d(vo.getX() - 1.5 * delta / 2 * Math.cos(Math.PI / 8.0), vo.getY(), vo.getZ() - 1.5 * delta / 2 * Math.sin(Math.PI / 8.0)), false);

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
      gl.glLineWidth(1.0f);
    }

  }

  /**
   * Inner class RY.
   */
  public static class RyP extends PreStrainDraw {

    /**
     * Constructor.
     * @param e e
     * @param view view
     * @param represents represents
     */
    public RyP(Edge e, IView view, Object represents) {
      this.setE(e);
      this.setView(view);
      this.setRepresents(represents);
    }

    @Override
    public void draw(GL2 gl) {

      // origin point
      IPoint3d vo = this.getE().getVStart().getCoords();

      double delta = ((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit();
      ArrayList<IPoint3d> plist = new ArrayList<IPoint3d>();

      for (double i = 0.0; i < Math.PI / 8.0; i += delta / 50) {
        double x = 1.0 * delta / 2 * Math.cos(i);
        double z = 1.0 * delta / 2 * Math.sin(i);
        IPoint3d p = this.toGlobalI(new IPoint3d(vo.getX() + x, vo.getY(), vo.getZ() - z), false);
        plist.add(p);
      }

      Color color = new Color(0.70f, 0.25f, 0.25f);
      float[] colors = new float[3];
      color.getRGBColorComponents(colors);

      gl.glLineWidth(2.0f);

      gl.glPolygonMode(GL2.GL_FRONT_AND_BACK, GL2.GL_FILL);
      gl.glEnable(GL2.GL_POLYGON_OFFSET_FILL);
      gl.glPolygonOffset(0.5f, 0.5f);

      IPoint3d p0 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY(), vo.getZ()), false);
      IPoint3d p1 = this.toGlobalI(new IPoint3d(vo.getX() + 1.5 * delta / 2, vo.getY(), vo.getZ()), false);
      IPoint3d p2 = this.toGlobalI(new IPoint3d(vo.getX() + 1.5 * delta / 2 * Math.cos(Math.PI / 8.0), vo.getY(), vo.getZ() - 1.5 * delta / 2 * Math.sin(Math.PI / 8.0)), false);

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
      gl.glLineWidth(1.0f);

    }

  }

  /**
   * Inner class RZ.
   */
  public static class RzP extends PreStrainDraw {

    /**
     * Constructor.
     * @param e e
     * @param view view
     * @param represents represents
     */
    public RzP(Edge e, IView view, Object represents) {
      this.setE(e);
      this.setView(view);
      this.setRepresents(represents);
    }

    @Override
    public void draw(GL2 gl) {

      // origin point
      IPoint3d vo = this.getE().getVStart().getCoords();

      double delta = ((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit();
      ArrayList<IPoint3d> plist = new ArrayList<IPoint3d>();

      for (double i = 0.0; i < Math.PI / 8.0; i += delta / 50) {
        double x = 1.0 * delta / 2 * Math.cos(i);
        double y = 1.0 * delta / 2 * Math.sin(i);
        IPoint3d p = this.toGlobalI(new IPoint3d(vo.getX() + x, vo.getY() + y, vo.getZ()), false);
        plist.add(p);
      }

      Color color = new Color(0.25f, 0.70f, 0.25f);
      float[] colors = new float[3];
      color.getRGBColorComponents(colors);

      gl.glLineWidth(2.0f);

      gl.glPolygonMode(GL2.GL_FRONT_AND_BACK, GL2.GL_FILL);
      gl.glEnable(GL2.GL_POLYGON_OFFSET_FILL);
      gl.glPolygonOffset(0.5f, 0.5f);

      IPoint3d p0 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY(), vo.getZ()), false);
      IPoint3d p1 = this.toGlobalI(new IPoint3d(vo.getX() + 1.5 * delta / 2, vo.getY(), vo.getZ()), false);
      IPoint3d p2 = this.toGlobalI(new IPoint3d(vo.getX() + 1.5 * delta / 2 * Math.cos(Math.PI / 8.0), vo.getY() + 1.5 * delta / 2 * Math.sin(Math.PI / 8.0), vo.getZ()), false);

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
      gl.glLineWidth(1.0f);

    }

  }

  /**
   * Inner class RZ.
   */
  public static class RzN extends PreStrainDraw {

    /**
     * Constructor.
     * @param e e
     * @param view view
     * @param represents represents
     */
    public RzN(Edge e, IView view, Object represents) {
      this.setE(e);
      this.setView(view);
      this.setRepresents(represents);
    }

    @Override
    public void draw(GL2 gl) {

      // origin point
      IPoint3d vo = this.getE().getVStart().getCoords();

      double delta = ((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit();
      ArrayList<IPoint3d> plist = new ArrayList<IPoint3d>();

      for (double i = 0.0; i < Math.PI / 8.0; i += delta / 50) {
        double x = 1.0 * delta / 2 * Math.cos(i);
        double y = 1.0 * delta / 2 * Math.sin(i);
        IPoint3d p = this.toGlobalI(new IPoint3d(vo.getX() - x, vo.getY() + y, vo.getZ()), false);
        plist.add(p);
      }

      Color color = new Color(0.25f, 0.70f, 0.25f);
      float[] colors = new float[3];
      color.getRGBColorComponents(colors);

      gl.glLineWidth(2.0f);

      gl.glPolygonMode(GL2.GL_FRONT_AND_BACK, GL2.GL_FILL);
      gl.glEnable(GL2.GL_POLYGON_OFFSET_FILL);
      gl.glPolygonOffset(0.5f, 0.5f);

      IPoint3d p0 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY(), vo.getZ()), false);
      IPoint3d p1 = this.toGlobalI(new IPoint3d(vo.getX() - 1.5 * delta / 2, vo.getY(), vo.getZ()), false);
      IPoint3d p2 = this.toGlobalI(new IPoint3d(vo.getX() - 1.5 * delta / 2 * Math.cos(Math.PI / 8.0), vo.getY() + 1.5 * delta / 2 * Math.sin(Math.PI / 8.0), vo.getZ()), false);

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
      gl.glLineWidth(1.0f);
    }
  }

  /**
   * Inner class DXP.
   */
  public static class DxPf extends PreStrainDraw {

    /**
     * Constructor.
     * @param e e
     * @param view view
     * @param represents represents
     */
    public DxPf(Edge e, IView view, Object represents) {
      this.setE(e);
      this.setView(view);
      this.setRepresents(represents);
    }

    @Override
    public void draw(GL2 gl) {

      Color color1 = new Color(0.25f, 0.25f, 0.70f);
      float[] colors1 = new float[3];
      color1.getRGBColorComponents(colors1);

      gl.glLineWidth(2.0f);

      gl.glPolygonMode(GL2.GL_FRONT_AND_BACK, GL2.GL_FILL);
      gl.glEnable(GL2.GL_POLYGON_OFFSET_FILL);
      gl.glPolygonOffset(0.5f, 0.5f);

      // line 1
      IPoint3d vo = this.getE().getVEnd().getCoords();
      double delta = ((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit();
      IPoint3d p0 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY(), vo.getZ()), false);
      IPoint3d p1 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() - delta / 6.0, vo.getZ()), false);
      IPoint3d p2 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() - delta / 3.0, vo.getZ()), false);

      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
      gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
      gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
      gl.glEnd();
      gl.glFlush();

      // line 2
      IPoint3d p3 = this.toGlobalF(new IPoint3d(vo.getX() + delta / 2, vo.getY() - delta / 30.0, vo.getZ()), false);
      IPoint3d p4 = this.toGlobalF(new IPoint3d(vo.getX() + delta / 2, vo.getY() - delta / 6.0, vo.getZ()), false);
      IPoint3d p5 = this.toGlobalF(new IPoint3d(vo.getX() + delta / 2, vo.getY() - delta / 3.0, vo.getZ()), false);

      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
      gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
      gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
      gl.glEnd();
      gl.glFlush();

      // square
      IPoint3d p6 = this.toGlobalF(new IPoint3d(vo.getX() + delta / 2 - delta / 30.0, vo.getY() - delta / 30.0, vo.getZ()), false);
      IPoint3d p7 = this.toGlobalF(new IPoint3d(vo.getX() + delta / 2 - delta / 30.0, vo.getY() + delta / 30.0, vo.getZ()), false);
      IPoint3d p8 = this.toGlobalF(new IPoint3d(vo.getX() + delta / 2 + delta / 30.0, vo.getY() + delta / 30.0, vo.getZ()), false);
      IPoint3d p9 = this.toGlobalF(new IPoint3d(vo.getX() + delta / 2 + delta / 30.0, vo.getY() - delta / 30.0, vo.getZ()), false);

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

      IPoint3d p10 = this.toGlobalF(new IPoint3d(vo.getX() + delta / 2 - delta / 16.0, vo.getY() - delta / 6.0 + delta / 20.0, vo.getZ()), false);
      IPoint3d p11 = this.toGlobalF(new IPoint3d(vo.getX() + delta / 2 - delta / 16.0, vo.getY() - delta / 6.0 - delta / 20.0, vo.getZ()), false);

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
  public static class DxNf extends PreStrainDraw {

    /**
     * Constructor.
     * @param e e
     * @param view view
     * @param represents represents
     */
    public DxNf(Edge e, IView view, Object represents) {
      this.setE(e);
      this.setView(view);
      this.setRepresents(represents);
    }

    @Override
    public void draw(GL2 gl) {

      Color color1 = new Color(0.25f, 0.25f, 0.70f);
      float[] colors1 = new float[3];
      color1.getRGBColorComponents(colors1);

      gl.glLineWidth(2.0f);

      gl.glPolygonMode(GL2.GL_FRONT_AND_BACK, GL2.GL_FILL);
      gl.glEnable(GL2.GL_POLYGON_OFFSET_FILL);
      gl.glPolygonOffset(0.5f, 0.5f);

      // line 1
      IPoint3d vo = this.getE().getVEnd().getCoords();
      double delta = ((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit();
      IPoint3d p0 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY(), vo.getZ()), false);
      IPoint3d p1 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() - delta / 6.0, vo.getZ()), false);
      IPoint3d p2 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() - delta / 3.0, vo.getZ()), false);

      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
      gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
      gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
      gl.glEnd();
      gl.glFlush();

      // line 2
      IPoint3d p3 = this.toGlobalF(new IPoint3d(vo.getX() - delta / 2, vo.getY() - delta / 30.0, vo.getZ()), false);
      IPoint3d p4 = this.toGlobalF(new IPoint3d(vo.getX() - delta / 2, vo.getY() - delta / 6.0, vo.getZ()), false);
      IPoint3d p5 = this.toGlobalF(new IPoint3d(vo.getX() - delta / 2, vo.getY() - delta / 3.0, vo.getZ()), false);

      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
      gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
      gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
      gl.glEnd();
      gl.glFlush();

      // square
      IPoint3d p6 = this.toGlobalF(new IPoint3d(vo.getX() - delta / 2 - delta / 30.0, vo.getY() - delta / 30.0, vo.getZ()), false);
      IPoint3d p7 = this.toGlobalF(new IPoint3d(vo.getX() - delta / 2 - delta / 30.0, vo.getY() + delta / 30.0, vo.getZ()), false);
      IPoint3d p8 = this.toGlobalF(new IPoint3d(vo.getX() - delta / 2 + delta / 30.0, vo.getY() + delta / 30.0, vo.getZ()), false);
      IPoint3d p9 = this.toGlobalF(new IPoint3d(vo.getX() - delta / 2 + delta / 30.0, vo.getY() - delta / 30.0, vo.getZ()), false);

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

      IPoint3d p10 = this.toGlobalF(new IPoint3d(vo.getX() - delta / 2 + delta / 16.0, vo.getY() - delta / 6.0 + delta / 20.0, vo.getZ()), false);
      IPoint3d p11 = this.toGlobalF(new IPoint3d(vo.getX() - delta / 2 + delta / 16.0, vo.getY() - delta / 6.0 - delta / 20.0, vo.getZ()), false);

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
  public static class DyPf extends PreStrainDraw {

    /**
     * Constructor.
     * @param e e
     * @param view view
     * @param represents represents
     */
    public DyPf(Edge e, IView view, Object represents) {
      this.setE(e);
      this.setView(view);
      this.setRepresents(represents);
    }

    @Override
    public void draw(GL2 gl) {

      Color color1 = new Color(0.70f, 0.25f, 0.25f);
      float[] colors1 = new float[3];
      color1.getRGBColorComponents(colors1);

      gl.glLineWidth(2.0f);

      gl.glPolygonMode(GL2.GL_FRONT_AND_BACK, GL2.GL_FILL);
      gl.glEnable(GL2.GL_POLYGON_OFFSET_FILL);
      gl.glPolygonOffset(0.5f, 0.5f);

      // line 1
      IPoint3d vo = this.getE().getVEnd().getCoords();
      double delta = ((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit();
      IPoint3d p0 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY(), vo.getZ()), false);
      IPoint3d p1 = this.toGlobalF(new IPoint3d(vo.getX() - delta / 6.0, vo.getY(), vo.getZ()), false);
      IPoint3d p2 = this.toGlobalF(new IPoint3d(vo.getX() - delta / 3.0, vo.getY(), vo.getZ()), false);

      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
      gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
      gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
      gl.glEnd();
      gl.glFlush();

      // line 2
      IPoint3d p3 = this.toGlobalF(new IPoint3d(vo.getX() - delta / 30.0, vo.getY() + delta / 2, vo.getZ()), false);
      IPoint3d p4 = this.toGlobalF(new IPoint3d(vo.getX() - delta / 6.0, vo.getY() + delta / 2, vo.getZ()), false);
      IPoint3d p5 = this.toGlobalF(new IPoint3d(vo.getX() - delta / 3.0, vo.getY() + delta / 2, vo.getZ()), false);

      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
      gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
      gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
      gl.glEnd();
      gl.glFlush();

      // square
      IPoint3d p6 = this.toGlobalF(new IPoint3d(vo.getX() - delta / 30.0, vo.getY() + delta / 2 - delta / 30.0, vo.getZ()), false);
      IPoint3d p7 = this.toGlobalF(new IPoint3d(vo.getX() + delta / 30.0, vo.getY() + delta / 2 - delta / 30.0, vo.getZ()), false);
      IPoint3d p8 = this.toGlobalF(new IPoint3d(vo.getX() + delta / 30.0, vo.getY() + delta / 2 + delta / 30.0, vo.getZ()), false);
      IPoint3d p9 = this.toGlobalF(new IPoint3d(vo.getX() - delta / 30.0, vo.getY() + delta / 2 + delta / 30.0, vo.getZ()), false);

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

      IPoint3d p10 = this.toGlobalF(new IPoint3d(vo.getX() - delta / 6.0 + delta / 20.0, vo.getY() + delta / 2 - delta / 16.0, vo.getZ()), false);
      IPoint3d p11 = this.toGlobalF(new IPoint3d(vo.getX() - delta / 6.0 - delta / 20.0, vo.getY() + delta / 2 - delta / 16.0, vo.getZ()), false);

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
  public static class DyNf extends PreStrainDraw {

    /**
     * Constructor.
     * @param e e
     * @param view view
     * @param represents represents
     */
    public DyNf(Edge e, IView view, Object represents) {
      this.setE(e);
      this.setView(view);
      this.setRepresents(represents);
    }

    @Override
    public void draw(GL2 gl) {

      Color color1 = new Color(0.70f, 0.25f, 0.25f);
      float[] colors1 = new float[3];
      color1.getRGBColorComponents(colors1);

      gl.glLineWidth(2.0f);

      gl.glPolygonMode(GL2.GL_FRONT_AND_BACK, GL2.GL_FILL);
      gl.glEnable(GL2.GL_POLYGON_OFFSET_FILL);
      gl.glPolygonOffset(0.5f, 0.5f);

      // line 1
      IPoint3d vo = this.getE().getVEnd().getCoords();
      double delta = ((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit();
      IPoint3d p0 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY(), vo.getZ()), false);
      IPoint3d p1 = this.toGlobalF(new IPoint3d(vo.getX() - delta / 6.0, vo.getY(), vo.getZ()), false);
      IPoint3d p2 = this.toGlobalF(new IPoint3d(vo.getX() - delta / 3.0, vo.getY(), vo.getZ()), false);

      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
      gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
      gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
      gl.glEnd();
      gl.glFlush();

      // line 2
      IPoint3d p3 = this.toGlobalF(new IPoint3d(vo.getX() - delta / 30.0, vo.getY() - delta / 2, vo.getZ()), false);
      IPoint3d p4 = this.toGlobalF(new IPoint3d(vo.getX() - delta / 6.0, vo.getY() - delta / 2, vo.getZ()), false);
      IPoint3d p5 = this.toGlobalF(new IPoint3d(vo.getX() - delta / 3.0, vo.getY() - delta / 2, vo.getZ()), false);

      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
      gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
      gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
      gl.glEnd();
      gl.glFlush();

      // square
      IPoint3d p6 = this.toGlobalF(new IPoint3d(vo.getX() - delta / 30.0, vo.getY() - delta / 2 + delta / 30.0, vo.getZ()), false);
      IPoint3d p7 = this.toGlobalF(new IPoint3d(vo.getX() + delta / 30.0, vo.getY() - delta / 2 + delta / 30.0, vo.getZ()), false);
      IPoint3d p8 = this.toGlobalF(new IPoint3d(vo.getX() + delta / 30.0, vo.getY() - delta / 2 - delta / 30.0, vo.getZ()), false);
      IPoint3d p9 = this.toGlobalF(new IPoint3d(vo.getX() - delta / 30.0, vo.getY() - delta / 2 - delta / 30.0, vo.getZ()), false);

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

      IPoint3d p10 = this.toGlobalF(new IPoint3d(vo.getX() - delta / 6.0 + delta / 20.0, vo.getY() - delta / 2 + delta / 16.0, vo.getZ()), false);
      IPoint3d p11 = this.toGlobalF(new IPoint3d(vo.getX() - delta / 6.0 - delta / 20.0, vo.getY() - delta / 2 + delta / 16.0, vo.getZ()), false);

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
  public static class DzPf extends PreStrainDraw {

    /**
     * Constructor.
     * @param e e
     * @param view view
     * @param represents represents
     */
    public DzPf(Edge e, IView view, Object represents) {
      this.setE(e);
      this.setView(view);
      this.setRepresents(represents);
    }

    @Override
    public void draw(GL2 gl) {

      Color color1 = new Color(0.25f, 0.70f, 0.25f);
      float[] colors1 = new float[3];
      color1.getRGBColorComponents(colors1);

      gl.glLineWidth(2.0f);

      gl.glPolygonMode(GL2.GL_FRONT_AND_BACK, GL2.GL_FILL);
      gl.glEnable(GL2.GL_POLYGON_OFFSET_FILL);
      gl.glPolygonOffset(0.5f, 0.5f);

      // line 1
      IPoint3d vo = this.getE().getVEnd().getCoords();
      double delta = ((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit();
      IPoint3d p0 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY(), vo.getZ()), false);
      IPoint3d p1 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() - delta / 6.0, vo.getZ()), false);
      IPoint3d p2 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() - delta / 3.0, vo.getZ()), false);

      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
      gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
      gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
      gl.glEnd();
      gl.glFlush();

      // line 2
      IPoint3d p3 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() - delta / 30.0, vo.getZ() + delta / 2), false);
      IPoint3d p4 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() - delta / 6.0, vo.getZ() + delta / 2), false);
      IPoint3d p5 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() - delta / 3.0, vo.getZ() + delta / 2), false);

      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
      gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
      gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
      gl.glEnd();
      gl.glFlush();

      // square
      IPoint3d p6 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() - delta / 30.0, vo.getZ() + delta / 2 + delta / 30.0), false);
      IPoint3d p7 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() + delta / 30.0, vo.getZ() + delta / 2 + delta / 30.0), false);
      IPoint3d p8 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() + delta / 30.0, vo.getZ() + delta / 2 - delta / 30.0), false);
      IPoint3d p9 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() - delta / 30.0, vo.getZ() + delta / 2 - delta / 30.0), false);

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

      IPoint3d p10 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() - delta / 6.0 + delta / 20.0, vo.getZ() + delta / 2 - delta / 16.0), false);
      IPoint3d p11 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() - delta / 6.0 - delta / 20.0, vo.getZ() + delta / 2 - delta / 16.0), false);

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
  public static class DzNf extends PreStrainDraw {

    /**
     * Constructor.
     * @param e e
     * @param view view
     * @param represents represents
     */
    public DzNf(Edge e, IView view, Object represents) {
      this.setE(e);
      this.setView(view);
      this.setRepresents(represents);
    }

    @Override
    public void draw(GL2 gl) {

      Color color1 = new Color(0.25f, 0.70f, 0.25f);
      float[] colors1 = new float[3];
      color1.getRGBColorComponents(colors1);

      gl.glLineWidth(2.0f);

      gl.glPolygonMode(GL2.GL_FRONT_AND_BACK, GL2.GL_FILL);
      gl.glEnable(GL2.GL_POLYGON_OFFSET_FILL);
      gl.glPolygonOffset(0.5f, 0.5f);

      // line 1
      IPoint3d vo = this.getE().getVEnd().getCoords();
      double delta = ((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit();
      IPoint3d p0 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY(), vo.getZ()), false);
      IPoint3d p1 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() - delta / 6.0, vo.getZ()), false);
      IPoint3d p2 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() - delta / 3.0, vo.getZ()), false);

      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
      gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
      gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
      gl.glEnd();
      gl.glFlush();

      // line 2
      IPoint3d p3 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() - delta / 30.0, vo.getZ() - delta / 2), false);
      IPoint3d p4 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() - delta / 6.0, vo.getZ() - delta / 2), false);
      IPoint3d p5 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() - delta / 3.0, vo.getZ() - delta / 2), false);

      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
      gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
      gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
      gl.glEnd();
      gl.glFlush();

      // square
      IPoint3d p6 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() - delta / 30.0, vo.getZ() - delta / 2 - delta / 30.0), false);
      IPoint3d p7 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() + delta / 30.0, vo.getZ() - delta / 2 - delta / 30.0), false);
      IPoint3d p8 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() + delta / 30.0, vo.getZ() - delta / 2 + delta / 30.0), false);
      IPoint3d p9 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() - delta / 30.0, vo.getZ() - delta / 2 + delta / 30.0), false);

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

      IPoint3d p10 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() - delta / 6.0 + delta / 20.0, vo.getZ() - delta / 2 + delta / 16.0), false);
      IPoint3d p11 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() - delta / 6.0 - delta / 20.0, vo.getZ() - delta / 2 + delta / 16.0), false);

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
  public static class RxPf extends PreStrainDraw {

    /**
     * Constructor.
     * @param e e
     * @param view view
     * @param represents represents
     */
    public RxPf(Edge e, IView view, Object represents) {
      this.setE(e);
      this.setView(view);
      this.setRepresents(represents);
    }

    @Override
    public void draw(GL2 gl) {

      // origin point
      IPoint3d vo = this.getE().getVEnd().getCoords();

      double delta = ((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit();
      ArrayList<IPoint3d> plist = new ArrayList<IPoint3d>();

      for (double i = 0.0; i < Math.PI / 8.0; i += delta / 50) {
        double z = -1.0 * delta / 2 * Math.cos(i);
        double y = 1.0 * delta / 2 * Math.sin(i);
        IPoint3d p = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() + y, vo.getZ() + z), false);
        plist.add(p);
      }

      Color color = new Color(0.25f, 0.25f, 0.70f);
      float[] colors = new float[3];
      color.getRGBColorComponents(colors);

      gl.glLineWidth(2.0f);

      gl.glPolygonMode(GL2.GL_FRONT_AND_BACK, GL2.GL_FILL);
      gl.glEnable(GL2.GL_POLYGON_OFFSET_FILL);
      gl.glPolygonOffset(0.5f, 0.5f);

      IPoint3d p0 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY(), vo.getZ()), false);
      IPoint3d p1 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY(), vo.getZ() - 1.5 * delta / 2), false);
      IPoint3d p2 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() + 1.5 * delta / 2 * Math.sin(Math.PI / 8.0), vo.getZ() - 1.5 * delta / 2 * Math.cos(Math.PI / 8.0)), false);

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
      gl.glLineWidth(1.0f);

    }

  }

  /**
   * Inner class RX.
   */
  public static class RxNf extends PreStrainDraw {

    /**
     * Constructor.
     * @param e e
     * @param view view
     * @param represents represents
     */
    public RxNf(Edge e, IView view, Object represents) {
      this.setE(e);
      this.setView(view);
      this.setRepresents(represents);
    }

    @Override
    public void draw(GL2 gl) {

      // origin point
      IPoint3d vo = this.getE().getVEnd().getCoords();

      double delta = ((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit();
      ArrayList<IPoint3d> plist = new ArrayList<IPoint3d>();

      for (double i = 0.0; i < Math.PI / 8.0; i += delta / 50) {
        double z = 1.0 * delta / 2 * Math.cos(i);
        double y = 1.0 * delta / 2 * Math.sin(i);
        IPoint3d p = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() + y, vo.getZ() + z), false);
        plist.add(p);
      }

      Color color = new Color(0.25f, 0.25f, 0.70f);
      float[] colors = new float[3];
      color.getRGBColorComponents(colors);

      gl.glLineWidth(2.0f);

      gl.glPolygonMode(GL2.GL_FRONT_AND_BACK, GL2.GL_FILL);
      gl.glEnable(GL2.GL_POLYGON_OFFSET_FILL);
      gl.glPolygonOffset(0.5f, 0.5f);

      IPoint3d p0 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY(), vo.getZ()), false);
      IPoint3d p1 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY(), vo.getZ() + 1.5 * delta / 2), false);
      IPoint3d p2 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() + 1.5 * delta / 2 * Math.sin(Math.PI / 8.0), vo.getZ() + 1.5 * delta / 2 * Math.cos(Math.PI / 8.0)), false);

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
      gl.glLineWidth(1.0f);
    }

  }

  /**
   * Inner class RY.
   */
  public static class RyNf extends PreStrainDraw {

    /**
     * Constructor.
     * @param e e
     * @param view view
     * @param represents represents
     */
    public RyNf(Edge e, IView view, Object represents) {
      this.setE(e);
      this.setView(view);
      this.setRepresents(represents);
    }

    @Override
    public void draw(GL2 gl) {

      // origin point
      IPoint3d vo = this.getE().getVEnd().getCoords();

      double delta = ((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit();
      ArrayList<IPoint3d> plist = new ArrayList<IPoint3d>();

      for (double i = 0.0; i < Math.PI / 8.0; i += delta / 50) {
        double x = 1.0 * delta / 2 * Math.cos(i);
        double z = 1.0 * delta / 2 * Math.sin(i);
        IPoint3d p = this.toGlobalF(new IPoint3d(vo.getX() - x, vo.getY(), vo.getZ() - z), false);
        plist.add(p);
      }

      Color color = new Color(0.70f, 0.25f, 0.25f);
      float[] colors = new float[3];
      color.getRGBColorComponents(colors);

      gl.glLineWidth(2.0f);

      gl.glPolygonMode(GL2.GL_FRONT_AND_BACK, GL2.GL_FILL);
      gl.glEnable(GL2.GL_POLYGON_OFFSET_FILL);
      gl.glPolygonOffset(0.5f, 0.5f);

      IPoint3d p0 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY(), vo.getZ()), false);
      IPoint3d p1 = this.toGlobalF(new IPoint3d(vo.getX() - 1.5 * delta / 2, vo.getY(), vo.getZ()), false);
      IPoint3d p2 = this.toGlobalF(new IPoint3d(vo.getX() - 1.5 * delta / 2 * Math.cos(Math.PI / 8.0), vo.getY(), vo.getZ() - 1.5 * delta / 2 * Math.sin(Math.PI / 8.0)), false);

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
      gl.glLineWidth(1.0f);
    }

  }

  /**
   * Inner class RY.
   */
  public static class RyPf extends PreStrainDraw {

    /**
     * Constructor.
     * @param e e
     * @param view view
     * @param represents represents
     */
    public RyPf(Edge e, IView view, Object represents) {
      this.setE(e);
      this.setView(view);
      this.setRepresents(represents);
    }

    @Override
    public void draw(GL2 gl) {

      // origin point
      IPoint3d vo = this.getE().getVEnd().getCoords();

      double delta = ((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit();
      ArrayList<IPoint3d> plist = new ArrayList<IPoint3d>();

      for (double i = 0.0; i < Math.PI / 8.0; i += delta / 50) {
        double x = 1.0 * delta / 2 * Math.cos(i);
        double z = 1.0 * delta / 2 * Math.sin(i);
        IPoint3d p = this.toGlobalF(new IPoint3d(vo.getX() + x, vo.getY(), vo.getZ() - z), false);
        plist.add(p);
      }

      Color color = new Color(0.70f, 0.25f, 0.25f);
      float[] colors = new float[3];
      color.getRGBColorComponents(colors);

      gl.glLineWidth(2.0f);

      gl.glPolygonMode(GL2.GL_FRONT_AND_BACK, GL2.GL_FILL);
      gl.glEnable(GL2.GL_POLYGON_OFFSET_FILL);
      gl.glPolygonOffset(0.5f, 0.5f);

      IPoint3d p0 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY(), vo.getZ()), false);
      IPoint3d p1 = this.toGlobalF(new IPoint3d(vo.getX() + 1.5 * delta / 2, vo.getY(), vo.getZ()), false);
      IPoint3d p2 = this.toGlobalF(new IPoint3d(vo.getX() + 1.5 * delta / 2 * Math.cos(Math.PI / 8.0), vo.getY(), vo.getZ() - 1.5 * delta / 2 * Math.sin(Math.PI / 8.0)), false);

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
      gl.glLineWidth(1.0f);

    }

  }

  /**
   * Inner class RZ.
   */
  public static class RzPf extends PreStrainDraw {

    /**
     * Constructor.
     * @param e e
     * @param view view
     * @param represents represents
     */
    public RzPf(Edge e, IView view, Object represents) {
      this.setE(e);
      this.setView(view);
      this.setRepresents(represents);
    }

    @Override
    public void draw(GL2 gl) {

      // origin point
      IPoint3d vo = this.getE().getVEnd().getCoords();

      double delta = ((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit();
      ArrayList<IPoint3d> plist = new ArrayList<IPoint3d>();

      for (double i = 0.0; i < Math.PI / 8.0; i += delta / 50) {
        double x = 1.0 * delta / 2 * Math.cos(i);
        double y = 1.0 * delta / 2 * Math.sin(i);
        IPoint3d p = this.toGlobalF(new IPoint3d(vo.getX() + x, vo.getY() + y, vo.getZ()), false);
        plist.add(p);
      }

      Color color = new Color(0.25f, 0.70f, 0.25f);
      float[] colors = new float[3];
      color.getRGBColorComponents(colors);

      gl.glLineWidth(2.0f);

      gl.glPolygonMode(GL2.GL_FRONT_AND_BACK, GL2.GL_FILL);
      gl.glEnable(GL2.GL_POLYGON_OFFSET_FILL);
      gl.glPolygonOffset(0.5f, 0.5f);

      IPoint3d p0 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY(), vo.getZ()), false);
      IPoint3d p1 = this.toGlobalF(new IPoint3d(vo.getX() + 1.5 * delta / 2, vo.getY(), vo.getZ()), false);
      IPoint3d p2 = this.toGlobalF(new IPoint3d(vo.getX() + 1.5 * delta / 2 * Math.cos(Math.PI / 8.0), vo.getY() + 1.5 * delta / 2 * Math.sin(Math.PI / 8.0), vo.getZ()), false);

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
      gl.glLineWidth(1.0f);

    }

  }

  /**
   * Inner class RZ.
   */
  public static class RzNf extends PreStrainDraw {

    /**
     * Constructor.
     * @param e e
     * @param view view
     * @param represents represents
     */
    public RzNf(Edge e, IView view, Object represents) {
      this.setE(e);
      this.setView(view);
      this.setRepresents(represents);
    }

    @Override
    public void draw(GL2 gl) {

      // origin point
      IPoint3d vo = this.getE().getVEnd().getCoords();

      double delta = ((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit();
      ArrayList<IPoint3d> plist = new ArrayList<IPoint3d>();

      for (double i = 0.0; i < Math.PI / 8.0; i += delta / 50) {
        double x = 1.0 * delta / 2 * Math.cos(i);
        double y = 1.0 * delta / 2 * Math.sin(i);
        IPoint3d p = new IPoint3d(vo.getX() - x, vo.getY() + y, vo.getZ());
        plist.add(p);
      }

      Color color = new Color(0.25f, 0.70f, 0.25f);
      float[] colors = new float[3];
      color.getRGBColorComponents(colors);

      gl.glLineWidth(2.0f);

      gl.glPolygonMode(GL2.GL_FRONT_AND_BACK, GL2.GL_FILL);
      gl.glEnable(GL2.GL_POLYGON_OFFSET_FILL);
      gl.glPolygonOffset(0.5f, 0.5f);

      IPoint3d p0 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY(), vo.getZ()), false);
      IPoint3d p1 = this.toGlobalF(new IPoint3d(vo.getX() - 1.5 * delta / 2, vo.getY(), vo.getZ()), false);
      IPoint3d p2 = this.toGlobalF(new IPoint3d(vo.getX() - 1.5 * delta / 2 * Math.cos(Math.PI / 8.0), vo.getY() + 1.5 * delta / 2 * Math.sin(Math.PI / 8.0), vo.getZ()), false);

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
      gl.glLineWidth(1.0f);
    }

  }

  /**
   * Returns the angles.
   * @return the angles
   */
  public double[] getAngles() {
    return angles;
  }

  /**
   * Sets the angles.
   * @param angles the angles to set
   */
  public void setAngles(double[] angles) {
    this.angles = angles;
  }

  /**
   * Returns the e.
   * @return the e
   */
  public Edge getE() {
    return e;
  }

  /**
   * Returns the m matrix.
   * @return the m
   */
  public IMatrix getM() {
    return m;
  }

  /**
   * Sets the m matrix.
   * @param m the m to set
   */
  public void setM(IMatrix m) {
    this.m = m;
  }

  /**
   * Sets the e.
   * @param e the e to set
   */
  public void setE(Edge e) {
    this.e = e;
  }

  @Override
  public Rectangle getBounds() {
    return null;
  }

  @Override
  public Point getLocation() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public int getOrientation() {
    // TODO Auto-generated method stub
    return 0;
  }

  @Override
  public Shape getRotatedBounds() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public void setLocation(Point loc) {
    // TODO Auto-generated method stub
  }

  @Override
  public void setOrientation(int orient) {
    // TODO Auto-generated method stub
  }

  /**
   * Transforms a point from local to global coordinate system.
   * @param point A point in local coordinate system
   * @param r A boolean to an extra rotation
   * @return The point in global coordinate system.
   */
  public IPoint3d toGlobalI(IPoint3d point, boolean r) {

    IPoint3d p = new IPoint3d(point.getX(), point.getY(), point.getZ());
    IVector pVector = p.toVector();

    IPoint3d ini = new IPoint3d(e.getVStart().getCoords());
    IVector iniVector = ini.toVector();

    pVector.add(iniVector.scaleVector(-1));

    IMatrix rot = new IMatrix(this.getM());
    if (r) {
      if (this.getE().getVEnd().getCoords().getX() <= this.getE().getVStart().getCoords().getX()) {
        rot.scale(-1);
      }
    }

    rot.transpose();

    IVector temp = new IVector(pVector.getSize());
    temp.mul(rot, pVector);

    temp.add(e.getVStart().getCoords().toVector());

    return (new IPoint3d(temp.getElement(0), temp.getElement(1), temp.getElement(2)));
  }

  /**
   * Transforms a point from local to global coordinate system.
   * @param point A point in local coordinate system
   * @param r A boolean to an extra rotation
   * @return The point in global coordinate system.
   */
  public IPoint3d toGlobalF(IPoint3d point, boolean r) {

    IPoint3d p = new IPoint3d(point.getX(), point.getY(), point.getZ());
    IVector pVector = p.toVector();

    IPoint3d fin = new IPoint3d(e.getVEnd().getCoords());
    IVector finVector = fin.toVector();

    pVector.add(finVector.scaleVector(-1));

    IMatrix rot = new IMatrix(this.getM());
    if (r) {
      if (this.getE().getVEnd().getCoords().getX() < this.getE().getVStart().getCoords().getX()) {
        rot.scale(-1);
      }
    }

    rot.transpose();

    IVector temp = new IVector(pVector.getSize());
    temp.mul(rot, pVector);

    temp.add(e.getVEnd().getCoords().toVector());

    return (new IPoint3d(temp.getElement(0), temp.getElement(1), temp.getElement(2)));
  }

  /**
   * Transforms a point from local to global coordinate system.
   * @param p A point in local coordinate system
   * @param rot local rotation matrix
   * @param edge edge
   * @return The point in global coordinate system.
   */
  public IPoint3d toGlobal(IPoint3d p, IMatrix rot, Edge edge) {
    IVector pVector = p.toVector();
    IPoint3d initialNode = edge.getVStart().getCoords();
    IMatrix rotation = new IMatrix(rot.getMatrix());
    rotation.transpose();
    IVector temp = new IVector(pVector.getSize());
    temp.mul(rotation, pVector);
    temp.add(initialNode.toVector());
    return (new IPoint3d(temp.getElement(0), temp.getElement(1), temp.getElement(2)));
  }

}