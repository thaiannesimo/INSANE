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

import java.awt.Point;
import java.awt.Rectangle;
import java.awt.Shape;
import java.awt.geom.GeneralPath;

/**
 * VertexDraw class.
 * 
 * @author Samuel Silva Penna
 * @since April 2009
 * @version 12/04/2009
 */
public class DirectionDraw extends Draw {

  private IPoint3d point;
  private IVector vector;
  private int size;
  private double delta;

  /**
   * The constructor of this class.
   * 
   * @param point the point.
   */
  public DirectionDraw(IPoint3d point) {
    this.point = point;
  }

  /**
   * The constructor of this class.
   * 
   * @param point the point.
   * @param view the view.
   * @param represents the represents.
   */
  public DirectionDraw(IPoint3d point, IView view, Object represents) {
    this.point = point;
    this.setView(view);
    this.setRepresents(represents);
    this.vector = (IVector) represents;
    this.size = view.getViewState().getVertexVisualizable().getMarkSize();
    // this.setLabel(((Vertex) represents).getId());
    this.setDelta(3 * (((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit()));
  }

  @Override
  public void draw(GL2 gl) {
    double delta = 5 * this.getDelta();

    gl.glEnable(GL2.GL_DEPTH_TEST);
    // gl.glPointSize(size);

    double norm = this.vector.norm();

    if (norm > 0.0001) {
      gl.glBegin(GL2.GL_POINTS);
      float[] colors = new float[3];
      this.getColor().getRGBColorComponents(colors);
      gl.glColor3f(colors[0], colors[1], colors[2]);
      double x = point.getX();
      double y = point.getY();
      double z = point.getZ();
      gl.glVertex3d(x, y, z);
      gl.glEnd();

      IPoint3d p1 = new IPoint3d(this.point.getX(), this.point.getY(), this.point.getZ());
      IPoint3d p2 = new IPoint3d(point.getX() + this.vector.getElement(0) * delta, point.getY() + this.vector.getElement(1) * delta, point.getZ() + this.vector.getElement(2) * delta);

      IPoint3d p3 = new IPoint3d(point.getX() + this.vector.getElement(0) * delta - 0.25 * delta, point.getY() + this.vector.getElement(1) * delta + 0.15 * delta, point.getZ() + this.vector.getElement(2) * delta + 0.25 * delta);
      p3 = translate(p2, p3);
      p3 = rotate(p3);
      p3 = translateBack(p2, p3);

      IPoint3d p4 = new IPoint3d(point.getX() + this.vector.getElement(0) * delta - 0.25 * delta, point.getY() + this.vector.getElement(1) * delta - 0.15 * delta, point.getZ() + this.vector.getElement(2) * delta + 0.25 * delta);
      p4 = translate(p2, p4);
      p4 = rotate(p4);
      p4 = translateBack(p2, p4);

      gl.glLineWidth(1.0f);
      gl.glBegin(GL2.GL_LINES);
      colors = new float[3];
      this.getColor().getRGBColorComponents(colors);
      gl.glColor3f(255, 0, 0);

																						  
      gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
      gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
      gl.glEnd();

      gl.glLineWidth(1.0f);
      gl.glBegin(GL2.GL_LINES);
      colors = new float[3];
      this.getColor().getRGBColorComponents(colors);
      gl.glColor3f(255, 0, 0);
      gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
      gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
      gl.glEnd();

      gl.glLineWidth(1.0f);
      gl.glBegin(GL2.GL_LINES);
      colors = new float[3];
      this.getColor().getRGBColorComponents(colors);
      gl.glColor3f(255, 0, 0);
      gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
      gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
      gl.glEnd();

      IPoint3d p5 = new IPoint3d(this.point.getX(), this.point.getY() + 0.5 * delta, this.point.getZ());
      p5 = translate(this.point, p5);
      p5 = rotate(p5);
      p5 = translateBack(this.point, p5);

      IPoint3d p7 = new IPoint3d(this.point.getX() - 0.015625 * delta, this.point.getY() + 0.375 * delta, this.point.getZ());
      p7 = translate(this.point, p7);
      p7 = rotate(p7);
      p7 = translateBack(this.point, p7);

      IPoint3d p8 = new IPoint3d(this.point.getX() + 0.015625 * delta, this.point.getY() + 0.250 * delta, this.point.getZ());
      p8 = translate(this.point, p8);
      p8 = rotate(p8);
      p8 = translateBack(this.point, p8);

      IPoint3d p9 = new IPoint3d(this.point.getX() - 0.015625 * delta, this.point.getY() + 0.125 * delta, this.point.getZ());
      p9 = translate(this.point, p9);
      p9 = rotate(p9);
      p9 = translateBack(this.point, p9);

      IPoint3d p10 = new IPoint3d(this.point.getX() + 0.015625 * delta, this.point.getY() + 0.0 * delta, this.point.getZ());
      p10 = translate(this.point, p10);
      p10 = rotate(p10);
      p10 = translateBack(this.point, p10);

      IPoint3d p11 = new IPoint3d(this.point.getX() - 0.015625 * delta, this.point.getY() - 0.375 * delta, this.point.getZ());
      p11 = translate(this.point, p11);
      p11 = rotate(p11);
      p11 = translateBack(this.point, p11);

      IPoint3d p12 = new IPoint3d(this.point.getX() + 0.015625 * delta, this.point.getY() - 0.250 * delta, this.point.getZ());
      p12 = translate(this.point, p12);
      p12 = rotate(p12);
      p12 = translateBack(this.point, p12);

      IPoint3d p13 = new IPoint3d(this.point.getX() - 0.015625 * delta, this.point.getY() - 0.125 * delta, this.point.getZ());
      p13 = translate(this.point, p13);
      p13 = rotate(p13);
      p13 = translateBack(this.point, p13);

      IPoint3d p14 = new IPoint3d(this.point.getX() + 0.015625 * delta, this.point.getY() - 0.0 * delta, this.point.getZ());
      p14 = translate(this.point, p14);
      p14 = rotate(p14);
      p14 = translateBack(this.point, p14);

      IPoint3d p6 = new IPoint3d(point.getX(), point.getY() - 0.5 * delta, point.getZ() + this.vector.getElement(2) * delta);
      p6 = translate(this.point, p6);
      p6 = rotate(p6);
      p6 = translateBack(this.point, p6);

      gl.glLineWidth(2.0f);
      gl.glBegin(GL2.GL_LINE_STRIP);
      colors = new float[3];
      this.getColor().getRGBColorComponents(colors);
      gl.glColor3f(0, 255, 0);
      gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
      gl.glVertex3d(p7.getX(), p7.getY(), p7.getZ());
      gl.glVertex3d(p8.getX(), p8.getY(), p8.getZ());
      gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
      gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());

      gl.glVertex3d(p14.getX(), p14.getY(), p14.getZ());
      gl.glVertex3d(p13.getX(), p13.getY(), p13.getZ());
      gl.glVertex3d(p12.getX(), p12.getY(), p12.getZ());
      gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());

      gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());
      gl.glEnd();

      // gl.glLineWidth(2.0f);
      // gl.glBegin(GL2.GL_LINES);
      // colors = new float[3];
      // this.getColor().getRGBColorComponents(colors);
      // gl.glColor3f(0, 255, 0);
      // gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
      // gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());
      // gl.glEnd();

    }

    gl.glDisable(GL2.GL_DEPTH_TEST);
  }

  /**
   * Translates.
   * 
   * @param p p
   * @return translated point
   */
  protected IPoint3d translate(IPoint3d po, IPoint3d p) {
    IPoint3d pt = new IPoint3d(p.getX() - po.getX(), p.getY() - po.getY(), p.getZ() - po.getZ());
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
    IMatrix rot = new IMatrix(3, 3);
    rot.setElement(0, 0, this.vector.getElement(0));
    rot.setElement(1, 1, this.vector.getElement(0));
    rot.setElement(1, 0, -this.vector.getElement(1));
    rot.setElement(0, 1, this.vector.getElement(1));
    rot.setElement(2, 2, 1.0);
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
  protected IPoint3d translateBack(IPoint3d po, IPoint3d p) {
    IPoint3d pt = new IPoint3d(p.getX() + po.getX(), p.getY() + po.getY(), p.getZ() + po.getZ());
    return pt;
  }

  @Override
  public boolean contains(Point p) {

    return false;
  }

  /**
   * Returns if the given point is contained.
   * 
   * @param p the point to be checked
   * @return if the given point is contained
   */
  public boolean contains(IPoint3d p) {
    IPoint3d aux = new IPoint3d(0.0, 0.0, 0.0);
    Point auxView = ((IView) this.getView()).getDrawingArea().getViewUnity(aux);
    Point auxView2 = new Point(auxView.x + 10, auxView.y + 10);
    IPoint3d aux2 = new IPoint3d(((IView) this.getView()).getDrawingArea().getWorldUnity(auxView2));
    double delta = aux.distance(aux2) / 2.0;

    GeneralPath gp = new GeneralPath();
    gp.moveTo(point.getX() + delta, point.getY() + delta);
    gp.lineTo(point.getX() + delta, point.getY() - delta);
    gp.lineTo(point.getX() - delta, point.getY() - delta);
    gp.lineTo(point.getX() - delta, point.getY() + delta);
    gp.closePath();

    return gp.contains(p.getX(), p.getY());
  }

  @Override
  public Rectangle getBounds() {
    // TODO Auto-generated method stub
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
   * Return the int.
   * 
   * @return the size the int.
   */
  public int getSize() {
    return size;
  }

  /**
   * Set the int to size.
   * 
   * @param size the size to set
   */
  public void setSize(int size) {
    this.size = size;
  }

  /**
   * Return the IPoint3d.
   * 
   * @return the point the IPoint3d.
   */
  public IPoint3d getPoint() {
    return point;
  }

  /**
   * Set the IPoint3d to point.
   * 
   * @param point the point to set
   */
  public void setPoint(IPoint3d point) {
    this.point = point;
  }

  public IVector getVector() {
    return vector;
  }

  public void setVector(IVector vector) {
    this.vector = vector;
  }

  public double getDelta() {
    return delta;
  }

  public void setDelta(double delta) {
    this.delta = delta;
  }

}