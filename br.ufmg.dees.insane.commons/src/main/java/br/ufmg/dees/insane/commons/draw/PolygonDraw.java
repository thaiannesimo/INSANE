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
import java.util.ArrayList;
import java.util.LinkedList;

/**
 * @author Debora Cordeiro
 * @since 2008
 */
public class PolygonDraw extends CrossSectionDraw {

  private Polygon shape;

  /**
   * The constructor of this class.
   * 
   * @param pointsList the list of points.
   */
  public PolygonDraw(ArrayList<IPoint3d> pointsList) {
    this.setPointsList(pointsList);

  }

  /**
   * The constructor of this class.
   * 
   * @param pointsList the list of points.
   * @param rep the representation.
   */
  public PolygonDraw(ArrayList<IPoint3d> pointsList, Object rep) {
    this.setPointsList(pointsList);
    this.setRepresents(rep);

  }

  /**
   * The constructor of this class.
   * 
   * @param pointsList the list of points.
   * @param view the view.
   */
  public PolygonDraw(ArrayList<IPoint3d> pointsList, IView view) {
    this.setPointsList(pointsList);
    this.setView(view);
  }

  /**
   * The constructor of this class.
   * 
   * @param verticesList the list of vertices.
   * @param rep the representation.
   */
  public PolygonDraw(LinkedList<Vertex> verticesList, Object rep) {
    this.setPointsList(composePointsList(verticesList));
    this.setRepresents(rep);
  }

  /** {@inheritDoc} */
  public void draw(GL2 gl) {

    if (!isSelected()) {
      gl.glPushMatrix();
      gl.glPointSize(5);

      gl.glBegin(GL2.GL_POLYGON);
      float[] colorsB = new float[3];
      this.getColorB().getRGBColorComponents(colorsB);
      gl.glColor3f(colorsB[0], colorsB[1], colorsB[2]);
      for (int i = 0; i < this.getPointsList().size(); i++) {
        gl.glVertex3d(this.getPointsList().get(i).getX(), this.getPointsList().get(i).getY(),
            this.getPointsList().get(i).getZ());
      }
      gl.glEnd();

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
    } else {
      gl.glPushMatrix();
      gl.glPointSize(5);

      gl.glBegin(GL2.GL_POLYGON);
      float[] colorsB = new float[3];
      this.getColorSelected().getRGBColorComponents(colorsB);
      gl.glColor3f(colorsB[0], colorsB[1], colorsB[2]);
      for (int i = 0; i < this.getPointsList().size(); i++) {
        gl.glVertex3d(this.getPointsList().get(i).getX(), this.getPointsList().get(i).getY(),
            this.getPointsList().get(i).getZ());
      }
      gl.glEnd();

      gl.glBegin(GL2.GL_LINE_LOOP);
      // gl.glLineStipple(3, );
      // gl.glLineWidth(33f);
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

  }

  /** {@inheritDoc} */
  @Override
  public boolean contains(Point p) {
    shape = new Polygon();

    for (int i = 0; i < this.getPointsList().size(); i++) {
      Point pv = ((IView) this.getView()).getDrawingArea().getViewPoint(this.getPointsList().get(i));
      shape.addPoint(pv.x, pv.y);
    }

    return shape.contains(p);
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

  /**
   * @return the shape
   */
  public Polygon getShape() {
    return shape;
  }

  /**
   * @param shape the shape to set
   */
  public void setShape(Polygon shape) {
    this.shape = shape;
  }

}
