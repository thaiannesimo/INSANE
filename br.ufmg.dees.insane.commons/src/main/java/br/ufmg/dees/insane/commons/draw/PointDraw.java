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
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import com.jogamp.opengl.GL2;

import java.awt.Point;
import java.awt.Polygon;
import java.awt.Rectangle;
import java.awt.Shape;
import java.awt.geom.GeneralPath;

/**
 * PointDraw class.
 * 
 * @author Samuel Penna, Carlos Belem
 * @since September 2008
 * @version 11/02/2009
 */
public class PointDraw extends Draw {

  private Polygon shape;
  private IPoint3d point;
  private int size;
  private int tol = 20;
  private String label;
  private boolean isSelected = false;

  /**
   * The constructor of this class.
   * 
   * @param point the point.
   */
  public PointDraw(IPoint3d point) {
    this.point = point;
  }

  /**
   * The constructor of this class.
   * 
   * @param point the point.
   * @param view the view.
   * @param represents the represents.
   */
  public PointDraw(IPoint3d point, IView view, Object represents) {
    this.point = point;
    this.setView(view);
    this.setRepresents(represents);
    this.size = view.getViewState().getVertexVisualizable().getMarkSize();
    this.label = ((Vertex) represents).getId();
    super.setLabel("" + label);
  }

  @Override
  public void draw(GL2 gl) {
    if (!isSelected) {
      gl.glEnable(GL2.GL_DEPTH_TEST);
      gl.glPointSize(size);
      gl.glBegin(GL2.GL_POINTS);
      float[] colors = new float[3];
      this.getColor().getRGBColorComponents(colors);
      gl.glColor3f(colors[0], colors[1], colors[2]);
      double x = point.getX();
      double y = point.getY();
      double z = point.getZ();
      gl.glVertex3d(x, y, z);
      gl.glEnd();
      gl.glDisable(GL2.GL_DEPTH_TEST);
      // gl.glFlush();
    } else {
      // does nothing
    }

  }

  @Override
  public boolean contains(Point p) {
    shape = new Polygon();

    Point pv = ((IView) this.getView()).getDrawingArea().getViewPoint(point);

    shape.addPoint(pv.x + tol, pv.y + tol);
    shape.addPoint(pv.x + tol, pv.y - tol);
    shape.addPoint(pv.x - tol, pv.y - tol);
    shape.addPoint(pv.x - tol, pv.y + tol);

    return shape.contains(p);
  }

  /**
   * Returns if the given point is contained.
   * 
   * @param p the point to be checked
   * @return if the given point is contained
   */
  public boolean contains(IPoint3d p) {
    boolean control = false;

    IPoint3d aux = new IPoint3d(0.0, 0.0, 0.0);
    Point auxView = ((IView) this.getView()).getDrawingArea().getViewUnity(aux);
    Point auxView2 = new Point(auxView.x + 1, auxView.y + tol);
    IPoint3d aux2 = new IPoint3d(((IView) this.getView()).getDrawingArea().getWorldUnity(auxView2));
    double delta = aux.distance(aux2) / 2.0;

    GeneralPath gp = new GeneralPath();

    gp.moveTo(point.getX() + delta, point.getY() + delta);
    gp.lineTo(point.getX() + delta, point.getY() - delta);
    gp.lineTo(point.getX() - delta, point.getY() - delta);
    gp.lineTo(point.getX() - delta, point.getY() + delta);
    gp.closePath();
    if (gp.contains(p.getX(), p.getY())) {
      if ((point.getZ() - delta <= p.getZ()) && (point.getZ() + delta >= p.getZ())) {
        control = true;
      }
    }

    return control;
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

}