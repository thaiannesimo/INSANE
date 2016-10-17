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

import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import com.jogamp.opengl.GL2;

import java.awt.Point;
import java.awt.Rectangle;
import java.awt.Shape;
import java.util.ArrayList;

/**
 * @author Debora Cordeiro
 * @since 2010
 */
public class ConeDraw extends Draw {

  private double ray;
  private double height;
  private int precision;
  private IPoint3d vo;
  private IMatrix m;

  /**
   * The constructor of this class. The constructor of this class.
   * 
   * @param ray r
   * @param height h
   * @param precision p
   * @param vo v
   * @param rep r
   */
  public ConeDraw(double ray, double height, int precision, IPoint3d vo, Object rep) {
    this.setRepresents(rep);
    this.ray = ray;
    this.height = height;
    this.precision = precision;
    this.vo = vo;
  }

  /** {@inheritDoc} */
  public void draw(GL2 gl) {
    ArrayList<IPoint3d> list = new ArrayList<IPoint3d>();

    if (this.getOrientation() > 0.0) {
      this.height = -height;
    }

    for (double i = 0; i < 2 * Math.PI; i += (double) 2 * Math.PI / precision) {
      IPoint3d p = new IPoint3d(vo.getX() + Math.cos(i) * ray, vo.getY() + height, vo.getZ() + Math.sin(i) * ray);
      p = this.translate(p);
      p = this.rotate(p);
      p = this.translateBack(p);

      list.add(p);

      // System.out.println("p:" + " x: " + list.get(list.size() - 1).getX() + "
      // y : " +
      // list.get(list.size() - 1).getY() + " z : " + list.get(list.size() -
      // 1).getZ());
    }

    gl.glEnable(GL2.GL_LIGHT0); // Enable Default Light
    gl.glEnable(GL2.GL_LIGHTING); // Enable Lighting
    gl.glEnable(GL2.GL_COLOR_MATERIAL);

    gl.glPushMatrix();
    gl.glPointSize(5);
    float[] colorsB = new float[3];
    this.getColor().getRGBColorComponents(colorsB);
    gl.glColor3f(colorsB[0], colorsB[1], colorsB[2]);

    for (int i = 0; i < (list.size() - 1); i++) {
      gl.glBegin(GL2.GL_POLYGON);

      Vertex v3 = new Vertex("", vo);
      Vertex v2 = new Vertex("", new IPoint3d(list.get(i).getX(), list.get(i).getY(), list.get(i).getZ()));
      Vertex v1 = new Vertex("", new IPoint3d(list.get(i + 1).getX(), list.get(i + 1).getY(), list.get(i + 1).getZ()));

      double[] normal = ComputationalGeometry.crossProductSpaceNormalized(v1, v2, v3);
      gl.glNormal3d(normal[0], normal[1], normal[2]);

      gl.glVertex3d(vo.getX(), vo.getY(), vo.getZ());
      gl.glVertex3d(list.get(i).getX(), list.get(i).getY(), list.get(i).getZ());
      gl.glVertex3d(list.get(i + 1).getX(), list.get(i + 1).getY(), list.get(i + 1).getZ());
      gl.glEnd();

      gl.glFlush();
    }

    gl.glBegin(GL2.GL_POLYGON);
    gl.glVertex3d(vo.getX(), vo.getY(), vo.getZ());
    gl.glVertex3d(list.get(list.size() - 1).getX(), list.get(list.size() - 1).getY(), list.get(list.size() - 1).getZ());
    gl.glVertex3d(list.get(0).getX(), list.get(0).getY(), list.get(0).getZ());
    gl.glEnd();

    gl.glPopMatrix();

    gl.glDisable(GL2.GL_LIGHT0); // Enable Default Light
    gl.glDisable(GL2.GL_LIGHTING); // Enable Lighting
    gl.glDisable(GL2.GL_COLOR_MATERIAL);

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
  public Shape getRotatedBounds() {
    // TODO Auto-generated method stub
    return null;
  }

  /** {@inheritDoc} */
  public void setLocation(Point loc) {
    // TODO Auto-generated method stub
  }

  /**
   * @return the ray
   */
  public double getRay() {
    return ray;
  }

  /**
   * @param ray the ray to set
   */
  public void setRay(double ray) {
    this.ray = ray;
  }

  /**
   * @return the height
   */
  public double getHeight() {
    return height;
  }

  /**
   * @param height the height to set
   */
  public void setHeight(double height) {
    this.height = height;
  }

  /**
   * @return the precision
   */
  public int getPrecision() {
    return precision;
  }

  /**
   * @param precision the precision to set
   */
  public void setPrecision(int precision) {
    this.precision = precision;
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

  /**
   * Transforms a point from global to local coordinate system.
   * 
   * @param point A point in global coordinate system
   * @return The point in global coordinate system.
   */
  public IPoint3d rotate(IPoint3d point) {

    // System.out.println("p:" + " x: " + point.getX() + " y : " + point.getY()
    // + " z : " +
    // point.getZ());

    IPoint3d p = new IPoint3d(point.getX(), point.getY(), point.getZ());
    IVector pVector = p.toVector();

    IMatrix rot = new IMatrix(this.getM());

    IVector temp = rot.mul(pVector);

    return (new IPoint3d(temp.getElement(0), temp.getElement(1), temp.getElement(2)));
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

}
