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

import br.ufmg.dees.insane.commons.view.jogl.DrawingArea;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import com.jogamp.opengl.GL2;

import java.awt.Point;
import java.awt.Polygon;
import java.awt.Rectangle;
import java.awt.Shape;
import java.util.ArrayList;
import java.util.LinkedList;

/**
 * @author Debora Cordeiro
 * @since 2008
 */
public class IDraw extends CrossSectionDraw {

  private Polygon[] shape = new Polygon[3];

  /**
   * The constructor of this class.
   * 
   * @param pointsList the list of points.
   * @param rep the object represented.
   */
  public IDraw(ArrayList<IPoint3d> pointsList, Object rep) {
    super.setPointsList(pointsList);
    this.setRepresents(rep);
    shape = new Polygon[3];
  }

  /**
   * The constructor of this class. this constructor receives an vertices
   * linkedList instead of a this.getPointsList().
   * 
   * @param verticesList the vertices list.
   * @param rep the representation.
   */
  public IDraw(LinkedList<Vertex> verticesList, Object rep) {
    this.setRepresents(rep);
    shape = new Polygon[3];
    this.setPointsList(composePointsList(verticesList));
  }

  /** {@inheritDoc} */
  public void draw(GL2 gl) {

    gl.glPushMatrix();
    gl.glPointSize(5);
    float[] colorsB = new float[3];
    this.getColorB().getRGBColorComponents(colorsB);
    gl.glColor3f(colorsB[0], colorsB[1], colorsB[2]);

    gl.glBegin(GL2.GL_POLYGON);
    gl.glVertex3d(this.getPointsList().get(1).getX(), this.getPointsList().get(1).getY(),
        this.getPointsList().get(1).getZ());
    gl.glVertex3d(this.getPointsList().get(2).getX(), this.getPointsList().get(2).getY(),
        this.getPointsList().get(2).getZ());
    gl.glVertex3d(this.getPointsList().get(3).getX(), this.getPointsList().get(3).getY(),
        this.getPointsList().get(3).getZ());
    gl.glVertex3d(this.getPointsList().get(4).getX(), this.getPointsList().get(4).getY(),
        this.getPointsList().get(4).getZ());
    gl.glEnd();

    gl.glBegin(GL2.GL_POLYGON);
    gl.glVertex3d(this.getPointsList().get(5).getX(), this.getPointsList().get(5).getY(),
        this.getPointsList().get(5).getZ());
    gl.glVertex3d(this.getPointsList().get(6).getX(), this.getPointsList().get(6).getY(),
        this.getPointsList().get(6).getZ());
    gl.glVertex3d(this.getPointsList().get(11).getX(), this.getPointsList().get(11).getY(),
        this.getPointsList().get(11).getZ());
    gl.glVertex3d(this.getPointsList().get(0).getX(), this.getPointsList().get(0).getY(),
        this.getPointsList().get(0).getZ());
    gl.glEnd();

    gl.glBegin(GL2.GL_POLYGON);
    gl.glVertex3d(this.getPointsList().get(9).getX(), this.getPointsList().get(9).getY(),
        this.getPointsList().get(9).getZ());
    gl.glVertex3d(this.getPointsList().get(10).getX(), this.getPointsList().get(10).getY(),
        this.getPointsList().get(10).getZ());
    gl.glVertex3d(this.getPointsList().get(7).getX(), this.getPointsList().get(7).getY(),
        this.getPointsList().get(7).getZ());
    gl.glVertex3d(this.getPointsList().get(8).getX(), this.getPointsList().get(8).getY(),
        this.getPointsList().get(8).getZ());
    gl.glEnd();

    gl.glFlush();

    gl.glBegin(GL2.GL_LINE_LOOP);
    float[] colorsL = new float[3];
    this.getColorL().getRGBColorComponents(colorsL);
    gl.glColor3f(colorsL[0], colorsL[1], colorsL[2]);

    for (int i = 0; i < this.getPointsList().size(); i++) {
      gl.glVertex3d(this.getPointsList().get(i).getX(), this.getPointsList().get(i).getY(),
          this.getPointsList().get(i).getZ());
    }
    gl.glEnd();

    gl.glFlush();
    gl.glPopMatrix();

  }

  /** {@inheritDoc} */
  @Override
  public boolean contains(Point p) {
    DrawingArea da = ((IView) this.getView()).getDrawingArea();
    boolean isPointInPolygon = false;

    Point pv1 = da.getViewPoint(this.getPointsList().get(1));
    shape[0].addPoint(pv1.x, pv1.y);
    Point pv2 = da.getViewPoint(this.getPointsList().get(2));
    shape[0].addPoint(pv2.x, pv2.y);
    Point pv3 = da.getViewPoint(this.getPointsList().get(3));
    shape[0].addPoint(pv3.x, pv3.y);
    Point pv4 = da.getViewPoint(this.getPointsList().get(4));
    shape[0].addPoint(pv4.x, pv4.y);
    // isPointInPolygon = ComputationalGeometry.pointInPolygon(p, shape[0]);
    isPointInPolygon = shape[0].contains(p);

    if (!isPointInPolygon) {

      Point pv5 = da.getViewPoint(this.getPointsList().get(5));
      shape[1].addPoint(pv5.x, pv5.y);
      Point pv6 = da.getViewPoint(this.getPointsList().get(6));
      shape[1].addPoint(pv6.x, pv6.y);
      Point pv11 = da.getViewPoint(this.getPointsList().get(11));
      shape[1].addPoint(pv11.x, pv11.y);
      Point pv0 = da.getViewPoint(this.getPointsList().get(4));
      shape[1].addPoint(pv0.x, pv0.y);
      // isPointInPolygon = ComputationalGeometry.pointInPolygon(p, shape[1]);
      isPointInPolygon = shape[1].contains(p);
    }

    if (!isPointInPolygon) {

      Point pv9 = da.getViewPoint(this.getPointsList().get(5));
      shape[2].addPoint(pv9.x, pv9.y);
      Point pv10 = da.getViewPoint(this.getPointsList().get(6));
      shape[2].addPoint(pv10.x, pv10.y);
      Point pv7 = da.getViewPoint(this.getPointsList().get(11));
      shape[2].addPoint(pv7.x, pv7.y);
      Point pv8 = da.getViewPoint(this.getPointsList().get(4));
      shape[2].addPoint(pv8.x, pv8.y);
      // isPointInPolygon = ComputationalGeometry.pointInPolygon(p, shape[0]);
      isPointInPolygon = shape[2].contains(p);

    }

    return isPointInPolygon;
  }

  /** {@inheritDoc} */
  public Rectangle getBounds() {
    // TODO Auto-generated method stub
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
