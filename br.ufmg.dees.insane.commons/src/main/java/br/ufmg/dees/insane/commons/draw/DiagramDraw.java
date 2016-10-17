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

import java.awt.Color;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.Shape;
import java.util.ArrayList;

/**
 * This class makes a load line draw.
 * 
 * @author Penna, Samuel
 * @since May 2008
 */
public class DiagramDraw extends Draw {

  private Color color = Color.red;
  private ArrayList<IPoint3d> points = new ArrayList<IPoint3d>();
  private ArrayList<IPoint3d> values = new ArrayList<IPoint3d>();
  private IPoint3d vi;
  private IPoint3d vf;
  /** Factor used to compute the scale of this draw. */
  private double factor;
  private IMatrix rotationMatrix;
  private int pixelSize;
  private float width = 1.0f;
  private boolean fillOnOff = false;
  private boolean lineOnOff = true;
  // private GLUT glut = new GLUT();

  /**
   * @param points points
   * @param vi initial point
   * @param vf final point
   * @param view view
   */
  public DiagramDraw(ArrayList<IPoint3d> points, IPoint3d vi, IPoint3d vf, IView view) {
    this.setView(view);
    this.setRepresents(points);
    this.points = points;
    this.vi = vi;
    this.vf = vf;
  }

  /** {@inheritDoc} */
  public void draw(GL2 gl) {
    if (lineOnOff) {

      gl.glLineWidth(1.0f);
      gl.glBegin(GL2.GL_LINE_STRIP);

      float[] colors = new float[3];
      this.getColor().getRGBColorComponents(colors);
      gl.glColor3f(colors[0], colors[1], colors[2]);

      gl.glVertex3d(vi.getX(), vi.getY(), vi.getZ());

      for (int i = 0; i < points.size(); i++) {
        IPoint3d p = toGlobal(points.get(i));
        gl.glVertex3d(p.getX(), p.getY(), p.getZ());
      }

      gl.glVertex3d(vf.getX(), vf.getY(), vf.getZ());

      gl.glEnd();
      gl.glFlush();

    }

    // for (int i = 0; i < values.size(); i++) {
    // IPoint3d v = toGlobal(values.get(i));
    //
    // float x = (float) (v.getX());
    // float y = (float) (v.getY());
    // float z = (float) (v.getZ());
    //
    // NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.UK);
    // numberFormat.setMaximumFractionDigits(3);
    //
    //
    // gl.glRasterPos3f((float) x, (float) y, (float) z);
    // glut.glutBitmapString(GLUT.BITMAP_HELVETICA_12, "" + "(" +
    // numberFormat.format(values.get(i).getX()) + ", " +
    // numberFormat.format(values.get(i).getY()) + ")");
    //
    // }

    // for (int i = 0; i < points.size(); i++) {
    // IPoint3d v = toGlobal(points.get(i));
    //
    // float x = (float) (v.getX());
    // float y = (float) (v.getY());
    // float z = (float) (v.getZ());
    //
    // NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.UK);
    // numberFormat.setMaximumFractionDigits(3);
    //
    //
    // gl.glRasterPos3f((float) x, (float) y, (float) z);
    // glut.glutBitmapString(GLUT.BITMAP_HELVETICA_12, "" + "(" +
    // numberFormat.format(points.get(i).getX()) + ", " +
    // numberFormat.format(points.get(i).getY()) + ")");
    //
    // }

    // if (fillOnOff) {
    // gl.glEnable(GL2.GL_BLEND);
    // gl.glBlendFunc(GL2.GL_SRC_ALPHA, GL2.GL_ONE);
    //
    // gl.glBegin(GL2.GL_POLYGON);
    // float[] colors = new float[3];
    // this.getColor().getRGBColorComponents(colors);
    // gl.glColor4f(colors[0], colors[1], colors[2], 0.4f);
    //
    // gl.glVertex3d(vi.getX(), vi.getY(), vi.getZ());
    // for (int i = 0; i < points.size(); i++) {
    // IPoint3d p = toGlobal(points.get(i));
    // gl.glVertex3d(p.getX(), p.getY(), p.getZ());
    // }
    // gl.glVertex3d(vf.getX(), vf.getY(), vf.getZ());
    // gl.glEnd();
    //
    // gl.glEnable(GL2.GL_DEPTH_TEST);
    // gl.glDisable(GL2.GL_BLEND);
    // gl.glFlush();
    // }
  }

  /**
   * Transforms a point from local to global coordinate system.
   * 
   * @param point A point in local coordinate system
   * @return The point in global coordinate system.
   */
  public IPoint3d toGlobal(IPoint3d point) {
    // delta value;
    double delta = ((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit() * pixelSize;

    double scale = 1.0;
    if (Math.abs(factor) > 0.00000000001) {
      scale = delta / Math.abs(factor);
    }
    IPoint3d p = new IPoint3d(point.getX(), point.getY() * scale, point.getZ());
    IVector pVector = p.toVector();
    IPoint3d initialNode = new IPoint3d(vi);
    IMatrix rot = new IMatrix(this.getRotationMatrix());
    rot.transpose();
    IVector temp = new IVector(pVector.getSize());
    temp.mul(rot, pVector);
    IVector ini = initialNode.toVector();
    temp.add(ini);

    return (new IPoint3d(temp.getElement(0), temp.getElement(1), temp.getElement(2)));
  }

  /** {@inheritDoc} */
  @Override
  public Rectangle getBounds() {
    return null;
  }

  /**
   * The method return the rotationMatrix.
   * 
   * @return the rotationMatrix.
   */
  public IMatrix getRotationMatrix() {
    return rotationMatrix;
  }

  /**
   * Set the rotationMatrix to rotationMatrix.
   * 
   * @param rotationMatrix the rotationMatrix to set
   */
  public void setRotationMatrix(IMatrix rotationMatrix) {
    this.rotationMatrix = rotationMatrix;
  }

  /**
   * The method return the factor.
   * 
   * @return the factor.
   */
  public double getFactor() {
    return factor;
  }

  /**
   * Set the factor to factor.
   * 
   * @param factor the factor to set
   */
  public void setFactor(double factor) {
    this.factor = factor;
  }

  /**
   * The method return the size.
   * 
   * @return the size.
   */
  public int getPixelSize() {
    return pixelSize;
  }

  /**
   * Set the size to size.
   * 
   * @param size the size to set
   */
  public void setPixelSize(int size) {
    this.pixelSize = size;
  }

  /**
   * The method return the color.
   * 
   * @return the color.
   */
  public Color getColor() {
    return color;
  }

  /**
   * Set the color to color.
   * 
   * @param color the color to set
   */
  public void setColor(Color color) {
    this.color = color;
  }

  /**
   * The method return the width.
   * 
   * @return the width.
   */
  public float getWidth() {
    return width;
  }

  /**
   * Set the width to width.
   * 
   * @param width the width to set
   */
  public void setWidth(float width) {
    this.width = width;
  }

  /**
   * The method return the fillOnOff.
   * 
   * @return the fillOnOff.
   */
  public boolean isFillOnOff() {
    return fillOnOff;
  }

  /**
   * Set the fillOnOff to fillOnOff.
   * 
   * @param fillOnOff the fillOnOff to set
   */
  public void setFillOnOff(boolean fillOnOff) {
    this.fillOnOff = fillOnOff;
  }

  /**
   * The method return the lineOnOff.
   * 
   * @return the lineOnOff.
   */
  public boolean isLineOnOff() {
    return lineOnOff;
  }

  /**
   * Set the lineOnOff to lineOnOff.
   * 
   * @param lineOnOff the lineOnOff to set
   */
  public void setLineOnOff(boolean lineOnOff) {
    this.lineOnOff = lineOnOff;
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
   * Return the ArrayList.
   * 
   * @return the points the ArrayList.
   */
  public ArrayList<IPoint3d> getPoints() {
    return points;
  }

  /**
   * Set the ArrayList to points.
   * 
   * @param points the points to set
   */
  public void setPoints(ArrayList<IPoint3d> points) {
    this.points = points;
  }

  /**
   * Return the IPoint3d.
   * 
   * @return the vi the IPoint3d.
   */
  public IPoint3d getVi() {
    return vi;
  }

  /**
   * Set the IPoint3d to vi.
   * 
   * @param vi the vi to set
   */
  public void setVi(IPoint3d vi) {
    this.vi = vi;
  }

  /**
   * Return the IPoint3d.
   * 
   * @return the vf the IPoint3d.
   */
  public IPoint3d getVf() {
    return vf;
  }

  /**
   * Set the IPoint3d to vf.
   * 
   * @param vf the vf to set
   */
  public void setVf(IPoint3d vf) {
    this.vf = vf;
  }

  /**
   * @return values along the diagram
   */
  public ArrayList<IPoint3d> getValues() {
    return values;
  }

  /**
   * @param values values
   */
  public void setValues(ArrayList<IPoint3d> values) {
    this.values = values;
  }

}
