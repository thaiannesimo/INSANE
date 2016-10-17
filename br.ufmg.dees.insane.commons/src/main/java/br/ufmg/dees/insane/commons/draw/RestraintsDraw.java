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
import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import com.jogamp.opengl.GL2;

import java.awt.Color;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.Shape;

/**
 * @author Flavio Fonseca, Roque Pitangueira, Samuel Penna
 * @since April 2004
 */
public abstract class RestraintsDraw extends Draw {

  private IPoint3d vo;
  private double deltaScale = 1.35;

  /**
   * Inner class DX.
   */
  public static class DX extends RestraintsDraw {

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
    }

    /** {@inheritDoc} */
    @Override
    public void draw(GL2 gl) {
      // delta value;
      double delta = this.getDeltaScale()
          * ((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit();

      // computing the points of this draw
      IPoint3d p0 = new IPoint3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ());
      IPoint3d p1 = new IPoint3d(this.getVo().getX() - delta, this.getVo().getY() - ((delta / 2.0)),
          this.getVo().getZ() + (delta / 2.0));
      IPoint3d p2 = new IPoint3d(this.getVo().getX() - delta, this.getVo().getY() + ((delta / 2.0)),
          this.getVo().getZ() + (delta / 2.0));
      IPoint3d p3 = new IPoint3d(this.getVo().getX() - delta, this.getVo().getY() + ((delta / 2.0)),
          this.getVo().getZ() - (delta / 2.0));
      IPoint3d p4 = new IPoint3d(this.getVo().getX() - delta, this.getVo().getY() - ((delta / 2.0)),
          this.getVo().getZ() - (delta / 2.0));

      gl.glLineWidth(1.0f);

      gl.glPolygonMode(GL2.GL_FRONT, GL2.GL_FILL);
      gl.glEnable(GL2.GL_POLYGON_OFFSET_FILL);
      gl.glPolygonOffset(0.5f, 0.5f);

      // side 1
      Color color = new Color(10, 50, 200);
      float[] colors = new float[3];
      color.getRGBColorComponents(colors);
      double[] normal = ComputationalGeometry.crossProductSpaceNormalized(p0, p1, p2);
      gl.glBegin(GL2.GL_POLYGON);
      gl.glNormal3d(normal[0], normal[1], normal[2]);
      gl.glColor4f(colors[0], colors[1], colors[2], 1.0f);
      gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
      gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
      gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
      gl.glEnd();
      gl.glFlush();

      gl.glBegin(GL2.GL_LINE_LOOP);
      gl.glColor3f(0f, 0f, 1.0f);
      gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
      gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
      gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
      gl.glEnd();
      gl.glFlush();

      // side 2
      color = new Color(5, 30, 150);
      colors = new float[3];
      color.getRGBColorComponents(colors);
      normal = ComputationalGeometry.crossProductSpaceNormalized(p0, p2, p3);
      gl.glBegin(GL2.GL_POLYGON);
      gl.glNormal3d(normal[0], normal[1], normal[2]);
      gl.glColor4f(colors[0], colors[1], colors[2], 1.0f);
      gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
      gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
      gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
      gl.glEnd();
      gl.glFlush();

      gl.glBegin(GL2.GL_LINE_LOOP);
      gl.glColor3f(0f, 0f, 1.0f);
      gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
      gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
      gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
      gl.glEnd();
      gl.glFlush();

      // side 3
      color = new Color(10, 50, 200);
      colors = new float[3];
      color.getRGBColorComponents(colors);
      normal = ComputationalGeometry.crossProductSpaceNormalized(p0, p3, p3);
      gl.glBegin(GL2.GL_POLYGON);
      gl.glNormal3d(normal[0], normal[1], normal[2]);
      gl.glColor4f(colors[0], colors[1], colors[2], 1.0f);
      gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
      gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
      gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
      gl.glEnd();
      gl.glFlush();

      gl.glBegin(GL2.GL_LINE_LOOP);
      gl.glColor3f(0f, 0f, 1.0f);
      gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
      gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
      gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
      gl.glEnd();
      gl.glFlush();

      // side 4
      color = new Color(5, 30, 150);
      colors = new float[3];
      color.getRGBColorComponents(colors);
      normal = ComputationalGeometry.crossProductSpaceNormalized(p0, p1, p4);
      gl.glBegin(GL2.GL_POLYGON);
      gl.glNormal3d(normal[0], normal[1], normal[2]);
      gl.glColor4f(colors[0], colors[1], colors[2], 1.0f);
      gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
      gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
      gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
      gl.glEnd();
      gl.glFlush();

      gl.glBegin(GL2.GL_LINE_LOOP);
      gl.glColor3f(0f, 0f, 1.0f);
      gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
      gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
      gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
      gl.glEnd();
      gl.glFlush();

      // botton
      color = new Color(15, 35, 100);
      colors = new float[3];
      color.getRGBColorComponents(colors);
      normal = ComputationalGeometry.crossProductSpaceNormalized(p1, p2, p3);
      gl.glBegin(GL2.GL_POLYGON);
      gl.glNormal3d(normal[0], normal[1], normal[2]);
      gl.glColor4f(colors[0], colors[1], colors[2], 1.0f);
      gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
      gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
      gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
      gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
      gl.glEnd();
      gl.glFlush();

      gl.glDisable(GL2.GL_POLYGON_OFFSET_FILL);

    }

  }

  /**
   * Inner class DY.
   */
  public static class DY extends RestraintsDraw {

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
    }

    /** {@inheritDoc} */
    @Override
    public void draw(GL2 gl) {
      // delta value;
      double delta = this.getDeltaScale()
          * ((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit();
      // delta = 1;
      // computing the points of this draw
      IPoint3d p0 = new IPoint3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ());
      IPoint3d p1 = new IPoint3d(this.getVo().getX() - (delta / 2.0), this.getVo().getY() - delta,
          this.getVo().getZ() + (delta / 2.0));
      IPoint3d p2 = new IPoint3d(this.getVo().getX() + (delta / 2.0), this.getVo().getY() - delta,
          this.getVo().getZ() + (delta / 2.0));
      IPoint3d p3 = new IPoint3d(this.getVo().getX() + (delta / 2.0), this.getVo().getY() - delta,
          this.getVo().getZ() - (delta / 2.0));
      IPoint3d p4 = new IPoint3d(this.getVo().getX() - (delta / 2.0), this.getVo().getY() - delta,
          this.getVo().getZ() - (delta / 2.0));

      gl.glLineWidth(1.0f);

      gl.glPolygonMode(GL2.GL_FRONT_AND_BACK, GL2.GL_FILL);
      gl.glEnable(GL2.GL_POLYGON_OFFSET_FILL);
      gl.glPolygonOffset(0.5f, 0.5f);

      // side 1
      Color color = new Color(180, 15, 15);
      float[] colors = new float[3];
      color.getRGBColorComponents(colors);
      double[] normal = ComputationalGeometry.crossProductSpaceNormalized(p0, p1, p2);
      gl.glBegin(GL2.GL_POLYGON);
      gl.glNormal3d(normal[0], normal[1], normal[2]);
      gl.glColor4f(colors[0], colors[1], colors[2], 1.0f);
      gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
      gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
      gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
      gl.glEnd();
      gl.glFlush();

      gl.glBegin(GL2.GL_LINE_LOOP);
      gl.glColor3f(1.0f, 0.0f, 0.0f);
      gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
      gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
      gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
      gl.glEnd();
      gl.glFlush();

      // side 2
      color = new Color(135, 0, 0);
      colors = new float[3];
      color.getRGBColorComponents(colors);
      normal = ComputationalGeometry.crossProductSpaceNormalized(p0, p2, p3);
      gl.glBegin(GL2.GL_POLYGON);
      gl.glNormal3d(normal[0], normal[1], normal[2]);
      gl.glColor4f(colors[0], colors[1], colors[2], 1.0f);
      gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
      gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
      gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
      gl.glEnd();
      gl.glFlush();

      gl.glBegin(GL2.GL_LINE_LOOP);
      gl.glColor3f(1.0f, 0.0f, 0.0f);
      gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
      gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
      gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
      gl.glEnd();
      gl.glFlush();

      // side 3
      color = new Color(180, 15, 15);
      colors = new float[3];
      color.getRGBColorComponents(colors);
      normal = ComputationalGeometry.crossProductSpaceNormalized(p0, p3, p3);
      gl.glBegin(GL2.GL_POLYGON);
      gl.glNormal3d(normal[0], normal[1], normal[2]);
      gl.glColor4f(colors[0], colors[1], colors[2], 1.0f);
      gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
      gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
      gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
      gl.glEnd();
      gl.glFlush();

      gl.glBegin(GL2.GL_LINE_LOOP);
      gl.glColor3f(1.0f, 0.0f, 0.0f);
      gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
      gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
      gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
      gl.glEnd();
      gl.glFlush();

      // side 4
      color = new Color(135, 0, 0);
      colors = new float[3];
      color.getRGBColorComponents(colors);
      normal = ComputationalGeometry.crossProductSpaceNormalized(p0, p1, p4);
      gl.glBegin(GL2.GL_POLYGON);
      gl.glNormal3d(normal[0], normal[1], normal[2]);
      gl.glColor4f(colors[0], colors[1], colors[2], 1.0f);
      gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
      gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
      gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
      gl.glEnd();
      gl.glFlush();

      gl.glBegin(GL2.GL_LINE_LOOP);
      gl.glColor3f(1.0f, 0.0f, 0.0f);
      gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
      gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
      gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
      gl.glEnd();
      gl.glFlush();

      // botton
      color = new Color(205, 50, 50);
      colors = new float[3];
      color.getRGBColorComponents(colors);
      normal = ComputationalGeometry.crossProductSpaceNormalized(p1, p2, p3);
      gl.glBegin(GL2.GL_POLYGON);
      gl.glNormal3d(normal[0], normal[1], normal[2]);
      gl.glColor4f(colors[0], colors[1], colors[2], 1.0f);
      gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
      gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
      gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
      gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
      gl.glEnd();
      gl.glFlush();

      gl.glDisable(GL2.GL_POLYGON_OFFSET_FILL);
    }

  }

  /**
   * Inner class DZ.
   */
  public static class DZ extends RestraintsDraw {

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
    }

    /** {@inheritDoc} */
    @Override
    public void draw(GL2 gl) {
      // delta value;
      double delta = this.getDeltaScale()
          * ((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit();

      // computing the points of this draw
      IPoint3d p0 = new IPoint3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ());
      IPoint3d p1 = new IPoint3d(this.getVo().getX() - (delta / 2.0), this.getVo().getY() - (delta / 2.0),
          this.getVo().getZ() - delta);
      IPoint3d p2 = new IPoint3d(this.getVo().getX() + (delta / 2.0), this.getVo().getY() - (delta / 2.0),
          this.getVo().getZ() - delta);
      IPoint3d p3 = new IPoint3d(this.getVo().getX() + (delta / 2.0), this.getVo().getY() + (delta / 2.0),
          this.getVo().getZ() - delta);
      IPoint3d p4 = new IPoint3d(this.getVo().getX() - (delta / 2.0), this.getVo().getY() + (delta / 2.0),
          this.getVo().getZ() - delta);

      gl.glLineWidth(1.0f);

      gl.glPolygonMode(GL2.GL_FRONT_AND_BACK, GL2.GL_FILL);
      gl.glEnable(GL2.GL_POLYGON_OFFSET_FILL);
      gl.glPolygonOffset(0.5f, 0.5f);

      // side 1
      Color color = new Color(15, 180, 15);
      float[] colors = new float[3];
      color.getRGBColorComponents(colors);
      double[] normal = ComputationalGeometry.crossProductSpaceNormalized(p0, p1, p2);
      gl.glBegin(GL2.GL_POLYGON);
      gl.glNormal3d(normal[0], normal[1], normal[2]);
      gl.glColor4f(colors[0], colors[1], colors[2], 1.0f);
      gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
      gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
      gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
      gl.glEnd();
      gl.glFlush();

      gl.glBegin(GL2.GL_LINE_LOOP);
      gl.glColor3f(0.0f, 1.0f, 0.0f);
      gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
      gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
      gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
      gl.glEnd();
      gl.glFlush();

      // side 2
      color = new Color(0, 135, 0);
      colors = new float[3];
      color.getRGBColorComponents(colors);
      normal = ComputationalGeometry.crossProductSpaceNormalized(p0, p2, p3);
      gl.glBegin(GL2.GL_POLYGON);
      gl.glNormal3d(normal[0], normal[1], normal[2]);
      gl.glColor4f(colors[0], colors[1], colors[2], 1.0f);
      gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
      gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
      gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
      gl.glEnd();
      gl.glFlush();

      gl.glBegin(GL2.GL_LINE_LOOP);
      gl.glColor3f(0.0f, 1.0f, 0.0f);
      gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
      gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
      gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
      gl.glEnd();
      gl.glFlush();

      // side 3
      color = new Color(15, 180, 15);
      colors = new float[3];
      color.getRGBColorComponents(colors);
      normal = ComputationalGeometry.crossProductSpaceNormalized(p0, p3, p3);
      gl.glBegin(GL2.GL_POLYGON);
      gl.glNormal3d(normal[0], normal[1], normal[2]);
      gl.glColor4f(colors[0], colors[1], colors[2], 1.0f);
      gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
      gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
      gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
      gl.glEnd();
      gl.glFlush();

      gl.glBegin(GL2.GL_LINE_LOOP);
      gl.glColor3f(0.0f, 1.0f, 0.0f);
      gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
      gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
      gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
      gl.glEnd();
      gl.glFlush();

      // side 4
      color = new Color(0, 135, 0);
      colors = new float[3];
      color.getRGBColorComponents(colors);
      normal = ComputationalGeometry.crossProductSpaceNormalized(p0, p1, p4);
      gl.glBegin(GL2.GL_POLYGON);
      gl.glNormal3d(normal[0], normal[1], normal[2]);
      gl.glColor4f(colors[0], colors[1], colors[2], 1.0f);
      gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
      gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
      gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
      gl.glEnd();
      gl.glFlush();

      gl.glBegin(GL2.GL_LINE_LOOP);
      gl.glColor3f(0.0f, 1.0f, 0.0f);
      gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
      gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
      gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
      gl.glEnd();
      gl.glFlush();

      // botton
      color = new Color(50, 205, 50);
      colors = new float[3];
      color.getRGBColorComponents(colors);
      normal = ComputationalGeometry.crossProductSpaceNormalized(p1, p2, p3);
      gl.glBegin(GL2.GL_POLYGON);
      gl.glNormal3d(normal[0], normal[1], normal[2]);
      gl.glColor4f(colors[0], colors[1], colors[2], 1.0f);
      gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
      gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
      gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
      gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
      gl.glEnd();
      gl.glFlush();

      gl.glDisable(GL2.GL_POLYGON_OFFSET_FILL);
    }

  }

  /**
   * Inner class RX.
   */
  public static class RX extends RestraintsDraw {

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
    }

    /** {@inheritDoc} */
    @Override
    public void draw(GL2 gl) {
      // delta value;
      double delta = this.getDeltaScale()
          * ((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit();
      // delta = 1;
      // computing the points of this draw
      IPoint3d p0 = new IPoint3d(this.getVo().getX(), this.getVo().getY() - (delta / 2.0),
          this.getVo().getZ() + (delta / 2.0));
      IPoint3d p1 = new IPoint3d(this.getVo().getX(), this.getVo().getY() + (delta / 2.0),
          this.getVo().getZ() + (delta / 2.0));
      IPoint3d p2 = new IPoint3d(this.getVo().getX(), this.getVo().getY() + (delta / 2.0),
          this.getVo().getZ() - (delta / 2.0));
      IPoint3d p3 = new IPoint3d(this.getVo().getX(), this.getVo().getY() - (delta / 2.0),
          this.getVo().getZ() - (delta / 2.0));

      Color color = new Color(0.25f, 0.25f, 1.0f);
      float[] colors = new float[3];
      color.getRGBColorComponents(colors);

      gl.glLineWidth(1.0f);

      gl.glPolygonMode(GL2.GL_FRONT_AND_BACK, GL2.GL_FILL);
      gl.glEnable(GL2.GL_POLYGON_OFFSET_FILL);
      gl.glPolygonOffset(0.5f, 0.5f);

      // side 1
      double[] normal = ComputationalGeometry.crossProductSpaceNormalized(p0, p1, p2);
      gl.glBegin(GL2.GL_POLYGON);
      gl.glNormal3d(normal[0], normal[1], normal[2]);
      gl.glColor4f(colors[0], colors[1], colors[2], 0.6f);
      gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
      gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
      gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
      gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
      gl.glEnd();
      gl.glFlush();

      gl.glBegin(GL2.GL_LINE_LOOP);
      gl.glColor3f(0.0f, 0.0f, 1.0f);
      gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
      gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
      gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
      gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
      gl.glEnd();
      gl.glFlush();

      gl.glDisable(GL2.GL_POLYGON_OFFSET_FILL);
    }

  }

  /**
   * Inner class RXPlate.
   */
  public static class RXPlate extends RestraintsDraw {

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
    }

    /** {@inheritDoc} */
    @Override
    public void draw(GL2 gl) {
      // delta value;
      double delta = this.getDeltaScale()
          * ((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit();

      // computing the points of this draw
      IPoint3d p0 = new IPoint3d(this.getVo().getX() + (delta / 2.0), this.getVo().getY(),
          this.getVo().getZ() + (delta / 2.0));
      IPoint3d p1 = new IPoint3d(this.getVo().getX() - (delta / 2.0), this.getVo().getY(),
          this.getVo().getZ() + (delta / 2.0));
      IPoint3d p2 = new IPoint3d(this.getVo().getX() - (delta / 2.0), this.getVo().getY(),
          this.getVo().getZ() - (delta / 2.0));
      IPoint3d p3 = new IPoint3d(this.getVo().getX() + (delta / 2.0), this.getVo().getY(),
          this.getVo().getZ() - (delta / 2.0));

      Color color = new Color(0.25f, 0.25f, 1.0f);
      float[] colors = new float[3];
      color.getRGBColorComponents(colors);

      gl.glLineWidth(1.0f);

      gl.glPolygonMode(GL2.GL_FRONT_AND_BACK, GL2.GL_FILL);
      gl.glEnable(GL2.GL_POLYGON_OFFSET_FILL);
      gl.glPolygonOffset(0.5f, 0.5f);

      // side 1
      double[] normal = ComputationalGeometry.crossProductSpaceNormalized(p0, p1, p2);
      gl.glBegin(GL2.GL_POLYGON);
      gl.glNormal3d(normal[0], normal[1], normal[2]);
      gl.glColor4f(colors[0], colors[1], colors[2], 0.6f);
      gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
      gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
      gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
      gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
      gl.glEnd();
      gl.glFlush();

      gl.glBegin(GL2.GL_LINE_LOOP);
      gl.glColor3f(0.0f, 0.0f, 1.0f);
      gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
      gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
      gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
      gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
      gl.glEnd();
      gl.glFlush();

      gl.glDisable(GL2.GL_POLYGON_OFFSET_FILL);
    }

  }

  /**
   * Inner class RY.
   */
  public static class RY extends RestraintsDraw {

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
    }

    /** {@inheritDoc} */
    @Override
    public void draw(GL2 gl) {
      // delta value;
      double delta = this.getDeltaScale()
          * ((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit();

      // computing the points of this draw
      IPoint3d p0 = new IPoint3d(this.getVo().getX() + (delta / 2.0), this.getVo().getY(),
          this.getVo().getZ() + (delta / 2.0));
      IPoint3d p1 = new IPoint3d(this.getVo().getX() - (delta / 2.0), this.getVo().getY(),
          this.getVo().getZ() + (delta / 2.0));
      IPoint3d p2 = new IPoint3d(this.getVo().getX() - (delta / 2.0), this.getVo().getY(),
          this.getVo().getZ() - (delta / 2.0));
      IPoint3d p3 = new IPoint3d(this.getVo().getX() + (delta / 2.0), this.getVo().getY(),
          this.getVo().getZ() - (delta / 2.0));

      Color color = new Color(1.0f, 0.25f, 0.25f);
      float[] colors = new float[3];
      color.getRGBColorComponents(colors);

      gl.glLineWidth(1.0f);

      gl.glPolygonMode(GL2.GL_FRONT_AND_BACK, GL2.GL_FILL);
      gl.glEnable(GL2.GL_POLYGON_OFFSET_FILL);
      gl.glPolygonOffset(0.5f, 0.5f);

      // side 1
      double[] normal = ComputationalGeometry.crossProductSpaceNormalized(p0, p1, p2);
      gl.glBegin(GL2.GL_POLYGON);
      gl.glNormal3d(normal[0], normal[1], normal[2]);
      gl.glColor4f(colors[0], colors[1], colors[2], 0.6f);
      gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
      gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
      gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
      gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
      gl.glEnd();
      gl.glFlush();

      gl.glBegin(GL2.GL_LINE_LOOP);
      gl.glColor3f(1.0f, 0.0f, 0.0f);
      gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
      gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
      gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
      gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
      gl.glEnd();
      gl.glFlush();

      gl.glDisable(GL2.GL_POLYGON_OFFSET_FILL);
    }

  }

  /**
   * Inner class RYPlate.
   */
  public static class RYPlate extends RestraintsDraw {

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
    }

    /** {@inheritDoc} */
    @Override
    public void draw(GL2 gl) {
      // delta value;
      double delta = this.getDeltaScale()
          * ((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit();
      // delta = 1;
      // computing the points of this draw
      IPoint3d p0 = new IPoint3d(this.getVo().getX(), this.getVo().getY() - (delta / 2.0),
          this.getVo().getZ() + (delta / 2.0));
      IPoint3d p1 = new IPoint3d(this.getVo().getX(), this.getVo().getY() + (delta / 2.0),
          this.getVo().getZ() + (delta / 2.0));
      IPoint3d p2 = new IPoint3d(this.getVo().getX(), this.getVo().getY() + (delta / 2.0),
          this.getVo().getZ() - (delta / 2.0));
      IPoint3d p3 = new IPoint3d(this.getVo().getX(), this.getVo().getY() - (delta / 2.0),
          this.getVo().getZ() - (delta / 2.0));

      Color color = new Color(1.0f, 0.25f, 0.25f);
      float[] colors = new float[3];
      color.getRGBColorComponents(colors);

      gl.glLineWidth(1.0f);

      gl.glPolygonMode(GL2.GL_FRONT_AND_BACK, GL2.GL_FILL);
      gl.glEnable(GL2.GL_POLYGON_OFFSET_FILL);
      gl.glPolygonOffset(0.5f, 0.5f);

      // side 1
      double[] normal = ComputationalGeometry.crossProductSpaceNormalized(p0, p1, p2);
      gl.glBegin(GL2.GL_POLYGON);
      gl.glNormal3d(normal[0], normal[1], normal[2]);
      gl.glColor4f(colors[0], colors[1], colors[2], 0.6f);
      gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
      gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
      gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
      gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
      gl.glEnd();
      gl.glFlush();

      gl.glBegin(GL2.GL_LINE_LOOP);
      gl.glColor3f(1.0f, 0.0f, 0.0f);
      gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
      gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
      gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
      gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
      gl.glEnd();
      gl.glFlush();

      gl.glDisable(GL2.GL_POLYGON_OFFSET_FILL);
    }

  }

  /**
   * Inner class RZ.
   */
  public static class RZ extends RestraintsDraw {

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
    }

    /** {@inheritDoc} */
    @Override
    public void draw(GL2 gl) {
      // delta value;
      double delta = this.getDeltaScale()
          * ((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit();

      // computing the points of this draw
      IPoint3d p0 = new IPoint3d(this.getVo().getX() + (delta / 2.0), this.getVo().getY() + (delta / 2.0),
          this.getVo().getZ());
      IPoint3d p1 = new IPoint3d(this.getVo().getX() - (delta / 2.0), this.getVo().getY() + (delta / 2.0),
          this.getVo().getZ());
      IPoint3d p2 = new IPoint3d(this.getVo().getX() - (delta / 2.0), this.getVo().getY() - (delta / 2.0),
          this.getVo().getZ());
      IPoint3d p3 = new IPoint3d(this.getVo().getX() + (delta / 2.0), this.getVo().getY() - (delta / 2.0),
          this.getVo().getZ());

      Color color = new Color(0.25f, 1.0f, 0.25f);
      float[] colors = new float[3];
      color.getRGBColorComponents(colors);

      gl.glLineWidth(1.0f);

      gl.glPolygonMode(GL2.GL_FRONT_AND_BACK, GL2.GL_FILL);
      gl.glEnable(GL2.GL_POLYGON_OFFSET_FILL);
      gl.glPolygonOffset(0.5f, 0.5f);

      // side 1
      double[] normal = ComputationalGeometry.crossProductSpaceNormalized(p0, p1, p2);
      gl.glBegin(GL2.GL_POLYGON);
      gl.glNormal3d(normal[0], normal[1], normal[2]);
      gl.glColor4f(colors[0], colors[1], colors[2], 0.6f);
      gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
      gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
      gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
      gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
      gl.glEnd();
      gl.glFlush();

      gl.glBegin(GL2.GL_LINE_LOOP);
      gl.glColor3f(0.0f, 1.0f, 0.0f);
      gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
      gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
      gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
      gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
      gl.glEnd();
      gl.glFlush();

      gl.glDisable(GL2.GL_POLYGON_OFFSET_FILL);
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

  /**
   * Return the double.
   * 
   * @return the deltaScale the double.
   */
  public double getDeltaScale() {
    return deltaScale;
  }

  /**
   * Set the double to deltaScale.
   * 
   * @param deltaScale the deltaScale to set
   */
  public void setDeltaScale(double deltaScale) {
    this.deltaScale = deltaScale;
  }

}
