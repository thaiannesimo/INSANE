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
 * @author Samuel Penna, Debora Cordeiro
 * @since September 2009
 */
public abstract class SpringDraw extends Draw {

  private IPoint3d vo;

  /**
   * Inner class DX.
   */
  public static class DX extends SpringDraw {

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
      double delta = (3 * (((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit()));

      // computing the points of this draw
      IPoint3d p0 = new IPoint3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ());
      IPoint3d p1 = new IPoint3d(this.getVo().getX() - delta / 3.0, this.getVo().getY(), this.getVo().getZ());
      IPoint3d p2 = new IPoint3d(this.getVo().getX() - 1.5 * delta / 3.0, this.getVo().getY() - delta / 3.0,
          this.getVo().getZ());
      IPoint3d p3 = new IPoint3d(this.getVo().getX() - 2.0 * delta / 3.0, this.getVo().getY() + delta / 3.0,
          this.getVo().getZ());
      IPoint3d p4 = new IPoint3d(this.getVo().getX() - 2.5 * delta / 3.0, this.getVo().getY() - delta / 3.0,
          this.getVo().getZ());
      IPoint3d p5 = new IPoint3d(this.getVo().getX() - 3.0 * delta / 3.0, this.getVo().getY() + delta / 3.0,
          this.getVo().getZ());
      IPoint3d p6 = new IPoint3d(this.getVo().getX() - 3.5 * delta / 3.0, this.getVo().getY() - delta / 3.0,
          this.getVo().getZ());
      IPoint3d p7 = new IPoint3d(this.getVo().getX() - 4.0 * delta / 3.0, this.getVo().getY(), this.getVo().getZ());
      IPoint3d p8 = new IPoint3d(this.getVo().getX() - 4.5 * delta / 3.0, this.getVo().getY(), this.getVo().getZ());

      IPoint3d p9 = new IPoint3d(this.getVo().getX() - 4.5 * delta / 3.0, this.getVo().getY() - delta / 3.0,
          this.getVo().getZ() + delta / 3.0);
      IPoint3d p10 = new IPoint3d(this.getVo().getX() - 4.5 * delta / 3.0, this.getVo().getY() + delta / 3.0,
          this.getVo().getZ() + delta / 3.0);
      IPoint3d p11 = new IPoint3d(this.getVo().getX() - 4.5 * delta / 3.0, this.getVo().getY() + delta / 3.0,
          this.getVo().getZ() - delta / 3.0);
      IPoint3d p12 = new IPoint3d(this.getVo().getX() - 4.5 * delta / 3.0, this.getVo().getY() - delta / 3.0,
          this.getVo().getZ() - delta / 3.0);

      Color color1 = new Color(10, 50, 200);
      float[] colors1 = new float[3];
      color1.getRGBColorComponents(colors1);

      gl.glLineWidth(1.0f);

      gl.glPolygonMode(GL2.GL_FRONT_AND_BACK, GL2.GL_FILL);
      gl.glEnable(GL2.GL_POLYGON_OFFSET_FILL);
      gl.glPolygonOffset(0.5f, 0.5f);

      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor3f(colors1[0], colors1[1], colors1[2]);
      gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
      gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
      gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
      gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
      gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
      gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
      gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());
      gl.glVertex3d(p7.getX(), p7.getY(), p7.getZ());
      gl.glVertex3d(p8.getX(), p8.getY(), p8.getZ());
      gl.glEnd();
      gl.glFlush();

      // bottom
      gl.glBegin(GL2.GL_POLYGON);
      gl.glColor4f(colors1[0], colors1[1], colors1[2], 1.0f);
      gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
      gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
      gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
      gl.glVertex3d(p12.getX(), p12.getY(), p12.getZ());
      gl.glEnd();
      gl.glFlush();

      gl.glBegin(GL2.GL_LINE_LOOP);
      gl.glColor3f(colors1[0], colors1[1], colors1[2]);
      gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
      gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
      gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
      gl.glVertex3d(p12.getX(), p12.getY(), p12.getZ());
      gl.glEnd();
      gl.glFlush();

      gl.glDisable(GL2.GL_POLYGON_OFFSET_FILL);

    }

  }

  /**
   * Inner class DY.
   */
  public static class DY extends SpringDraw {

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
      double delta = (3 * (((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit()));

      // computing the points of this draw
      IPoint3d p0 = new IPoint3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ());
      IPoint3d p1 = new IPoint3d(this.getVo().getX(), this.getVo().getY() - delta / 3.0, this.getVo().getZ());
      IPoint3d p2 = new IPoint3d(this.getVo().getX() - delta / 3.0, this.getVo().getY() - 1.5 * delta / 3.0,
          this.getVo().getZ());
      IPoint3d p3 = new IPoint3d(this.getVo().getX() + delta / 3.0, this.getVo().getY() - 2.0 * delta / 3.0,
          this.getVo().getZ());
      IPoint3d p4 = new IPoint3d(this.getVo().getX() - delta / 3.0, this.getVo().getY() - 2.5 * delta / 3.0,
          this.getVo().getZ());
      IPoint3d p5 = new IPoint3d(this.getVo().getX() + delta / 3.0, this.getVo().getY() - 3.0 * delta / 3.0,
          this.getVo().getZ());
      IPoint3d p6 = new IPoint3d(this.getVo().getX() - delta / 3.0, this.getVo().getY() - 3.5 * delta / 3.0,
          this.getVo().getZ());
      IPoint3d p7 = new IPoint3d(this.getVo().getX(), this.getVo().getY() - 4.0 * delta / 3.0, this.getVo().getZ());
      IPoint3d p8 = new IPoint3d(this.getVo().getX(), this.getVo().getY() - 4.5 * delta / 3.0, this.getVo().getZ());

      IPoint3d p9 = new IPoint3d(this.getVo().getX() - delta / 3.0, this.getVo().getY() - 4.5 * delta / 3.0,
          this.getVo().getZ() + delta / 3.0);
      IPoint3d p10 = new IPoint3d(this.getVo().getX() + delta / 3.0, this.getVo().getY() - 4.5 * delta / 3.0,
          this.getVo().getZ() + delta / 3.0);
      IPoint3d p11 = new IPoint3d(this.getVo().getX() + delta / 3.0, this.getVo().getY() - 4.5 * delta / 3.0,
          this.getVo().getZ() - delta / 3.0);
      IPoint3d p12 = new IPoint3d(this.getVo().getX() - delta / 3.0, this.getVo().getY() - 4.5 * delta / 3.0,
          this.getVo().getZ() - delta / 3.0);

      Color color1 = new Color(180, 15, 15);
      float[] colors1 = new float[3];
      color1.getRGBColorComponents(colors1);

      gl.glLineWidth(1.0f);

      gl.glPolygonMode(GL2.GL_FRONT_AND_BACK, GL2.GL_FILL);
      gl.glEnable(GL2.GL_POLYGON_OFFSET_FILL);
      gl.glPolygonOffset(0.5f, 0.5f);

      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor3f(colors1[0], colors1[1], colors1[2]);
      gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
      gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
      gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
      gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
      gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
      gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
      gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());
      gl.glVertex3d(p7.getX(), p7.getY(), p7.getZ());
      gl.glVertex3d(p8.getX(), p8.getY(), p8.getZ());
      gl.glEnd();
      gl.glFlush();

      // bottom
      gl.glBegin(GL2.GL_POLYGON);
      gl.glColor4f(colors1[0], colors1[1], colors1[2], 1.0f);
      gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
      gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
      gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
      gl.glVertex3d(p12.getX(), p12.getY(), p12.getZ());
      gl.glEnd();
      gl.glFlush();

      gl.glBegin(GL2.GL_LINE_LOOP);
      gl.glColor3f(1.0f, 0.0f, 0.0f);
      gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
      gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
      gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
      gl.glVertex3d(p12.getX(), p12.getY(), p12.getZ());
      gl.glEnd();
      gl.glFlush();

      gl.glDisable(GL2.GL_POLYGON_OFFSET_FILL);
    }

  }

  /**
   * Inner class DZ.
   */
  public static class DZ extends SpringDraw {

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
      double delta = (3 * (((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit()));

      // computing the points of this draw
      IPoint3d p0 = new IPoint3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ());
      IPoint3d p1 = new IPoint3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ() - delta / 3.0);
      IPoint3d p2 = new IPoint3d(this.getVo().getX(), this.getVo().getY() - delta / 3.0,
          this.getVo().getZ() - 1.5 * delta / 3.0);
      IPoint3d p3 = new IPoint3d(this.getVo().getX(), this.getVo().getY() + delta / 3.0,
          this.getVo().getZ() - 2.0 * delta / 3.0);
      IPoint3d p4 = new IPoint3d(this.getVo().getX(), this.getVo().getY() - delta / 3.0,
          this.getVo().getZ() - 2.5 * delta / 3.0);
      IPoint3d p5 = new IPoint3d(this.getVo().getX(), this.getVo().getY() + delta / 3.0,
          this.getVo().getZ() - 3.0 * delta / 3.0);
      IPoint3d p6 = new IPoint3d(this.getVo().getX(), this.getVo().getY() - delta / 3.0,
          this.getVo().getZ() - 3.5 * delta / 3.0);
      IPoint3d p7 = new IPoint3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ() - 4.0 * delta / 3.0);
      IPoint3d p8 = new IPoint3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ() - 4.5 * delta / 3.0);

      IPoint3d p9 = new IPoint3d(this.getVo().getX() + delta / 3.0, this.getVo().getY() - delta / 3.0,
          this.getVo().getZ() - 4.5 * delta / 3.0);
      IPoint3d p10 = new IPoint3d(this.getVo().getX() + delta / 3.0, this.getVo().getY() + delta / 3.0,
          this.getVo().getZ() - 4.5 * delta / 3.0);
      IPoint3d p11 = new IPoint3d(this.getVo().getX() - delta / 3.0, this.getVo().getY() + delta / 3.0,
          this.getVo().getZ() - 4.5 * delta / 3.0);
      IPoint3d p12 = new IPoint3d(this.getVo().getX() - delta / 3.0, this.getVo().getY() - delta / 3.0,
          this.getVo().getZ() - 4.5 * delta / 3.0);

      Color color1 = new Color(15, 180, 15);
      float[] colors1 = new float[3];
      color1.getRGBColorComponents(colors1);

      gl.glLineWidth(1.0f);

      gl.glPolygonMode(GL2.GL_FRONT_AND_BACK, GL2.GL_FILL);
      gl.glEnable(GL2.GL_POLYGON_OFFSET_FILL);
      gl.glPolygonOffset(0.5f, 0.5f);

      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor4f(colors1[0], colors1[1], colors1[2], 1.0f);
      gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
      gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
      gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
      gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
      gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
      gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
      gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());
      gl.glVertex3d(p7.getX(), p7.getY(), p7.getZ());
      gl.glVertex3d(p8.getX(), p8.getY(), p8.getZ());
      gl.glEnd();
      gl.glFlush();

      // bottom
      gl.glBegin(GL2.GL_POLYGON);
      gl.glColor3f(0.0f, 1.0f, 0.0f);
      gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
      gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
      gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
      gl.glVertex3d(p12.getX(), p12.getY(), p12.getZ());
      gl.glEnd();
      gl.glFlush();

      gl.glBegin(GL2.GL_LINE_LOOP);
      gl.glColor3f(colors1[0], colors1[1], colors1[2]);
      gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
      gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
      gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
      gl.glVertex3d(p12.getX(), p12.getY(), p12.getZ());
      gl.glEnd();
      gl.glFlush();

      gl.glDisable(GL2.GL_POLYGON_OFFSET_FILL);
    }

  }

  /**
   * Inner class RX.
   */
  public static class RX extends SpringDraw {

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
      double delta = ((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit();

      // computing the points of this draw

      ArrayList<IPoint3d> plist = new ArrayList<IPoint3d>();
      plist.add(this.getVo());
      for (double i = 10; i < 37.6; i += 0.3) {
        double z = delta * 0.0038 * Math.exp(0.18 * i) * Math.cos(i);
        double y = delta * 0.0038 * Math.exp(0.18 * i) * Math.sin(i);
        IPoint3d p = new IPoint3d(this.getVo().getX(), this.getVo().getY() - y, this.getVo().getZ() + z);
        plist.add(p);

      }

      IPoint3d pLast = plist.get(plist.size() - 1);

      IPoint3d pf = new IPoint3d(pLast.getX(), pLast.getY(), pLast.getZ() + delta / 6.0);
      plist.add(pf);

      IPoint3d p9 = new IPoint3d(pf.getX() + delta / 3.0, pf.getY() - delta / 3.0, pf.getZ());
      IPoint3d p10 = new IPoint3d(pf.getX() + delta / 3.0, pf.getY() + delta / 3.0, pf.getZ());
      IPoint3d p11 = new IPoint3d(pf.getX() - delta / 3.0, pf.getY() + delta / 3.0, pf.getZ());
      IPoint3d p12 = new IPoint3d(pf.getX() - delta / 3.0, pf.getY() - delta / 3.0, pf.getZ());

      Color color = new Color(10, 50, 200);
      float[] colors = new float[3];
      color.getRGBColorComponents(colors);

      gl.glLineWidth(0.5f);

      gl.glPolygonMode(GL2.GL_FRONT_AND_BACK, GL2.GL_FILL);
      gl.glEnable(GL2.GL_POLYGON_OFFSET_FILL);
      gl.glPolygonOffset(0.5f, 0.5f);

      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor3f(colors[0], colors[1], colors[2]);
      for (int i = 0; i < plist.size(); i++) {
        gl.glVertex3d(plist.get(i).getX(), plist.get(i).getY(), plist.get(i).getZ());
      }

      gl.glEnd();
      gl.glFlush();

      // bottom
      gl.glBegin(GL2.GL_POLYGON);
      gl.glColor4f(colors[0], colors[1], colors[2], 1.0f);
      gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
      gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
      gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
      gl.glVertex3d(p12.getX(), p12.getY(), p12.getZ());
      gl.glEnd();
      gl.glFlush();

      gl.glBegin(GL2.GL_LINE_LOOP);
      gl.glColor3f(colors[0], colors[1], colors[2]);
      gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
      gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
      gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
      gl.glVertex3d(p12.getX(), p12.getY(), p12.getZ());
      gl.glEnd();
      gl.glFlush();

      gl.glDisable(GL2.GL_POLYGON_OFFSET_FILL);
    }

  }

  /**
   * Inner class RXPlate.
   */
  public static class RXPlate extends SpringDraw {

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
      double delta = ((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit();

      // computing the points of this draw

      ArrayList<IPoint3d> plist = new ArrayList<IPoint3d>();
      plist.add(this.getVo());
      for (double i = 10; i < 37.6; i += 0.3) {
        double x = delta * 0.0038 * Math.exp(0.18 * i) * Math.cos(i);
        double z = delta * 0.0038 * Math.exp(0.18 * i) * Math.sin(i);
        IPoint3d p = new IPoint3d(this.getVo().getX() + x, this.getVo().getY(), this.getVo().getZ() - z);
        plist.add(p);

      }

      IPoint3d pLast = plist.get(plist.size() - 1);

      IPoint3d pf = new IPoint3d(pLast.getX() + delta / 6.0, pLast.getY(), pLast.getZ());
      plist.add(pf);

      IPoint3d p9 = new IPoint3d(pf.getX(), pf.getY() + delta / 3.0, pf.getZ() - delta / 3.0);
      IPoint3d p10 = new IPoint3d(pf.getX(), pf.getY() + delta / 3.0, pf.getZ() + delta / 3.0);
      IPoint3d p11 = new IPoint3d(pf.getX(), pf.getY() - delta / 3.0, pf.getZ() + delta / 3.0);
      IPoint3d p12 = new IPoint3d(pf.getX(), pf.getY() - delta / 3.0, pf.getZ() - delta / 3.0);

      Color color = new Color(10, 50, 200);
      float[] colors = new float[3];
      color.getRGBColorComponents(colors);

      gl.glLineWidth(0.5f);

      gl.glPolygonMode(GL2.GL_FRONT_AND_BACK, GL2.GL_FILL);
      gl.glEnable(GL2.GL_POLYGON_OFFSET_FILL);
      gl.glPolygonOffset(0.5f, 0.5f);

      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor3f(colors[0], colors[1], colors[2]);
      for (int i = 0; i < plist.size(); i++) {
        gl.glVertex3d(plist.get(i).getX(), plist.get(i).getY(), plist.get(i).getZ());
      }

      gl.glEnd();
      gl.glFlush();

      // bottom
      gl.glBegin(GL2.GL_POLYGON);
      gl.glColor4f(colors[0], colors[1], colors[2], 1.0f);
      gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
      gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
      gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
      gl.glVertex3d(p12.getX(), p12.getY(), p12.getZ());
      gl.glEnd();
      gl.glFlush();

      gl.glBegin(GL2.GL_LINE_LOOP);
      gl.glColor3f(colors[0], colors[1], colors[2]);
      gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
      gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
      gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
      gl.glVertex3d(p12.getX(), p12.getY(), p12.getZ());
      gl.glEnd();
      gl.glFlush();

      gl.glDisable(GL2.GL_POLYGON_OFFSET_FILL);
    }

  }

  /**
   * Inner class RY.
   */
  public static class RY extends SpringDraw {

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
      double delta = ((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit();

      // computing the points of this draw

      ArrayList<IPoint3d> plist = new ArrayList<IPoint3d>();
      plist.add(this.getVo());
      for (double i = 10; i < 37.6; i += 0.3) {
        double x = delta * 0.0038 * Math.exp(0.18 * i) * Math.cos(i);
        double z = delta * 0.0038 * Math.exp(0.18 * i) * Math.sin(i);
        IPoint3d p = new IPoint3d(this.getVo().getX() + x, this.getVo().getY(), this.getVo().getZ() - z);
        plist.add(p);

      }

      IPoint3d pLast = plist.get(plist.size() - 1);

      IPoint3d pf = new IPoint3d(pLast.getX() + delta / 6.0, pLast.getY(), pLast.getZ());
      plist.add(pf);

      IPoint3d p9 = new IPoint3d(pf.getX(), pf.getY() + delta / 3.0, pf.getZ() - delta / 3.0);
      IPoint3d p10 = new IPoint3d(pf.getX(), pf.getY() + delta / 3.0, pf.getZ() + delta / 3.0);
      IPoint3d p11 = new IPoint3d(pf.getX(), pf.getY() - delta / 3.0, pf.getZ() + delta / 3.0);
      IPoint3d p12 = new IPoint3d(pf.getX(), pf.getY() - delta / 3.0, pf.getZ() - delta / 3.0);

      Color color = new Color(180, 15, 15);
      float[] colors = new float[3];
      color.getRGBColorComponents(colors);

      gl.glLineWidth(0.5f);

      gl.glPolygonMode(GL2.GL_FRONT_AND_BACK, GL2.GL_FILL);
      gl.glEnable(GL2.GL_POLYGON_OFFSET_FILL);
      gl.glPolygonOffset(0.5f, 0.5f);

      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor3f(colors[0], colors[1], colors[2]);
      for (int i = 0; i < plist.size(); i++) {
        gl.glVertex3d(plist.get(i).getX(), plist.get(i).getY(), plist.get(i).getZ());
      }

      gl.glEnd();
      gl.glFlush();

      // bottom
      gl.glBegin(GL2.GL_POLYGON);
      gl.glColor4f(colors[0], colors[1], colors[2], 1.0f);
      gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
      gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
      gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
      gl.glVertex3d(p12.getX(), p12.getY(), p12.getZ());
      gl.glEnd();
      gl.glFlush();

      gl.glBegin(GL2.GL_LINE_LOOP);
      gl.glColor3f(colors[0], colors[1], colors[2]);
      gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
      gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
      gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
      gl.glVertex3d(p12.getX(), p12.getY(), p12.getZ());
      gl.glEnd();
      gl.glFlush();

      gl.glDisable(GL2.GL_POLYGON_OFFSET_FILL);
    }

  }

  /**
   * Inner class RYPlate.
   */
  public static class RYPlate extends SpringDraw {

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
      double delta = ((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit();

      // computing the points of this draw

      ArrayList<IPoint3d> plist = new ArrayList<IPoint3d>();
      plist.add(this.getVo());
      for (double i = 10; i < 37.6; i += 0.3) {
        double z = delta * 0.0038 * Math.exp(0.18 * i) * Math.cos(i);
        double y = delta * 0.0038 * Math.exp(0.18 * i) * Math.sin(i);
        IPoint3d p = new IPoint3d(this.getVo().getX(), this.getVo().getY() - y, this.getVo().getZ() + z);
        plist.add(p);

      }

      IPoint3d pLast = plist.get(plist.size() - 1);

      IPoint3d pf = new IPoint3d(pLast.getX(), pLast.getY(), pLast.getZ() + delta / 6.0);
      plist.add(pf);

      IPoint3d p9 = new IPoint3d(pf.getX() + delta / 3.0, pf.getY() - delta / 3.0, pf.getZ());
      IPoint3d p10 = new IPoint3d(pf.getX() + delta / 3.0, pf.getY() + delta / 3.0, pf.getZ());
      IPoint3d p11 = new IPoint3d(pf.getX() - delta / 3.0, pf.getY() + delta / 3.0, pf.getZ());
      IPoint3d p12 = new IPoint3d(pf.getX() - delta / 3.0, pf.getY() - delta / 3.0, pf.getZ());

      Color color = new Color(180, 15, 15);
      float[] colors = new float[3];
      color.getRGBColorComponents(colors);

      gl.glLineWidth(0.5f);

      gl.glPolygonMode(GL2.GL_FRONT_AND_BACK, GL2.GL_FILL);
      gl.glEnable(GL2.GL_POLYGON_OFFSET_FILL);
      gl.glPolygonOffset(0.5f, 0.5f);

      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor3f(colors[0], colors[1], colors[2]);
      for (int i = 0; i < plist.size(); i++) {
        gl.glVertex3d(plist.get(i).getX(), plist.get(i).getY(), plist.get(i).getZ());
      }

      gl.glEnd();
      gl.glFlush();

      // bottom
      gl.glBegin(GL2.GL_POLYGON);
      gl.glColor4f(colors[0], colors[1], colors[2], 1.0f);
      gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
      gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
      gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
      gl.glVertex3d(p12.getX(), p12.getY(), p12.getZ());
      gl.glEnd();
      gl.glFlush();

      gl.glBegin(GL2.GL_LINE_LOOP);
      gl.glColor3f(colors[0], colors[1], colors[2]);
      gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
      gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
      gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
      gl.glVertex3d(p12.getX(), p12.getY(), p12.getZ());
      gl.glEnd();
      gl.glFlush();

      gl.glDisable(GL2.GL_POLYGON_OFFSET_FILL);
    }

  }

  /**
   * Inner class RZ.
   */
  public static class RZ extends SpringDraw {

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
      double delta = ((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit();

      // computing the points of this draw

      ArrayList<IPoint3d> plist = new ArrayList<IPoint3d>();
      plist.add(this.getVo());

      for (double i = 10; i < 37.6; i += 0.3) {
        double x = delta * 0.0038 * Math.exp(0.18 * i) * Math.cos(i);
        double y = delta * 0.0038 * Math.exp(0.18 * i) * Math.sin(i);
        IPoint3d p = new IPoint3d(this.getVo().getX() + x, this.getVo().getY() - y, this.getVo().getZ());
        plist.add(p);
      }

      IPoint3d pLast = plist.get(plist.size() - 1);

      IPoint3d pf = new IPoint3d(pLast.getX() + delta / 6.0, pLast.getY(), pLast.getZ());
      plist.add(pf);

      IPoint3d p9 = new IPoint3d(pf.getX(), pf.getY() - delta / 3.0, pf.getZ() + delta / 3.0);
      IPoint3d p10 = new IPoint3d(pf.getX(), pf.getY() + delta / 3.0, pf.getZ() + delta / 3.0);
      IPoint3d p11 = new IPoint3d(pf.getX(), pf.getY() + delta / 3.0, pf.getZ() - delta / 3.0);
      IPoint3d p12 = new IPoint3d(pf.getX(), pf.getY() - delta / 3.0, pf.getZ() - delta / 3.0);

      Color color = new Color(15, 180, 15);
      float[] colors = new float[3];
      color.getRGBColorComponents(colors);

      gl.glLineWidth(0.5f);

      gl.glPolygonMode(GL2.GL_FRONT_AND_BACK, GL2.GL_FILL);
      gl.glEnable(GL2.GL_POLYGON_OFFSET_FILL);
      gl.glPolygonOffset(0.5f, 0.5f);

      gl.glBegin(GL2.GL_LINE_STRIP);
      gl.glColor3f(colors[0], colors[1], colors[2]);
      for (int i = 0; i < plist.size(); i++) {
        gl.glVertex3d(plist.get(i).getX(), plist.get(i).getY(), plist.get(i).getZ());
      }

      gl.glEnd();
      gl.glFlush();

      // bottom
      gl.glBegin(GL2.GL_POLYGON);
      gl.glColor4f(colors[0], colors[1], colors[2], 1.0f);
      gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
      gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
      gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
      gl.glVertex3d(p12.getX(), p12.getY(), p12.getZ());
      gl.glEnd();
      gl.glFlush();

      gl.glBegin(GL2.GL_LINE_LOOP);
      gl.glColor3f(colors[0], colors[1], colors[2]);
      gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
      gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
      gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
      gl.glVertex3d(p12.getX(), p12.getY(), p12.getZ());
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

    return null;
  }

  /** {@inheritDoc} */
  public int getOrientation() {

    return 0;
  }

  /** {@inheritDoc} */
  public Shape getRotatedBounds() {

    return null;
  }

  /** {@inheritDoc} */
  public void setLocation(Point loc) {

  }

  /** {@inheritDoc} */
  public void setOrientation(int orient) {

  }

}
