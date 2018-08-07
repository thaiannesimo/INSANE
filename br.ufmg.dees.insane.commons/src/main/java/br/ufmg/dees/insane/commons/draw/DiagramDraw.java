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
import com.jogamp.opengl.util.gl2.GLUT;

import java.awt.Color;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.Shape;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.ArrayList;

/**
 * This class makes a load line draw.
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
  private boolean valuesOnOff = false;
  private GLUT glut = new GLUT();
  private Color valuesColour;

  /**
   * Constructor.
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

  @Override
  public void draw(GL2 gl) {
    if (lineOnOff && !fillOnOff) {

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

    } else if (lineOnOff && fillOnOff) {
      gl.glLineWidth(1.0f);
      gl.glBegin(GL2.GL_POLYGON);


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
    
    if (valuesOnOff) {
      
      //The value at the first node
      IPoint3d p1 = points.get(0);
      IPoint3d p1Global = toGlobal(p1);
      float x = (float) (p1Global.getX());
      float y = (float) (p1Global.getY());
      float z = (float) (p1Global.getZ());

      double delta = ((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit() / 200.0;

      float[] colors = new float[3];
      this.valuesColour.getRGBColorComponents(colors);
      gl.glColor3f(colors[0], colors[1], colors[2]);

      NumberFormat numberFormat = new DecimalFormat("0.######");
      
      gl.glRasterPos3f((float) (x + delta), (float) (y + delta), (float) z);
      glut.glutBitmapString(GLUT.BITMAP_HELVETICA_12, "" + numberFormat.format(p1.getY()));
      
      //The value at the second node
      IPoint3d p2 = points.get(points.size() - 1);
      IPoint3d p2Global = toGlobal(p2);
      x = (float) (p2Global.getX());
      y = (float) (p2Global.getY());
      z = (float) (p2Global.getZ());

      gl.glRasterPos3f((float) (x + delta), (float) (y + delta), (float) z);
      glut.glutBitmapString(GLUT.BITMAP_HELVETICA_12, "" + numberFormat.format(p2.getY()));

    }

  }

  /**
   * Transforms a point from local to global coordinate system.
   * @param point A point in local coordinate system
   * @return The point in global coordinate system.
   */
  public IPoint3d toGlobal(IPoint3d point) {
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

  @Override
  public Rectangle getBounds() {
    return null;
  }

  /**
   * The method return the rotationMatrix.
   * @return the rotationMatrix.
   */
  public IMatrix getRotationMatrix() {
    return rotationMatrix;
  }

  /**
   * Set the rotationMatrix to rotationMatrix.
   * @param rotationMatrix the rotationMatrix to set
   */
  public void setRotationMatrix(IMatrix rotationMatrix) {
    this.rotationMatrix = rotationMatrix;
  }

  /**
   * The method return the factor.
   * @return the factor.
   */
  public double getFactor() {
    return factor;
  }

  /**
   * Set the factor to factor.
   * @param factor the factor to set
   */
  public void setFactor(double factor) {
    this.factor = factor;
  }

  /**
   * The method return the size.
   * @return the size.
   */
  public int getPixelSize() {
    return pixelSize;
  }

  /**
   * Set the size to size.
   * @param size the size to set
   */
  public void setPixelSize(int size) {
    this.pixelSize = size;
  }

  /**
   * The method return the color.
   * @return the color.
   */
  public Color getColor() {
    return color;
  }

  /**
   * Set the color to color.
   * @param color the color to set
   */
  public void setColor(Color color) {
    this.color = color;
  }

  /**
   * The method return the width.
   * @return the width.
   */
  public float getWidth() {
    return width;
  }

  /**
   * Set the width to width.
   * @param width the width to set
   */
  public void setWidth(float width) {
    this.width = width;
  }

  /**
   * The method return the fillOnOff.
   * @return the fillOnOff.
   */
  public boolean isFillOnOff() {
    return fillOnOff;
  }

  /**
   * Set the fillOnOff to fillOnOff.
   * @param fillOnOff the fillOnOff to set
   */
  public void setFillOnOff(boolean fillOnOff) {
    this.fillOnOff = fillOnOff;
  }

  /**
   * The method return the lineOnOff.
   * @return the lineOnOff.
   */
  public boolean isLineOnOff() {
    return lineOnOff;
  }

  /**
   * Set the lineOnOff to lineOnOff.
   * @param lineOnOff the lineOnOff to set
   */
  public void setLineOnOff(boolean lineOnOff) {
    this.lineOnOff = lineOnOff;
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
   * Return the ArrayList.
   * @return the points the ArrayList.
   */
  public ArrayList<IPoint3d> getPoints() {
    return points;
  }

  /**
   * Set the ArrayList to points.
   * @param points the points to set
   */
  public void setPoints(ArrayList<IPoint3d> points) {
    this.points = points;
  }

  /**
   * Return the IPoint3d.
   * @return the vi the IPoint3d.
   */
  public IPoint3d getVi() {
    return vi;
  }

  /**
   * Set the IPoint3d to vi.
   * @param vi the vi to set
   */
  public void setVi(IPoint3d vi) {
    this.vi = vi;
  }

  /**
   * Return the IPoint3d.
   * @return the vf the IPoint3d.
   */
  public IPoint3d getVf() {
    return vf;
  }

  /**
   * Set the IPoint3d to vf.
   * @param vf the vf to set
   */
  public void setVf(IPoint3d vf) {
    this.vf = vf;
  }

  /**
   * Returns values along the diagram.
   * @return values along the diagram
   */
  public ArrayList<IPoint3d> getValues() {
    return values;
  }

  /**
   * Sets values along the diagram.
   * @param values values
   */
  public void setValues(ArrayList<IPoint3d> values) {
    this.values = values;
  }

  /**
   * isValuesOnOff.
   * @return the valuesOnOff
   */
  public boolean isValuesOnOff() {
    return valuesOnOff;
  }

  /**
   * setValuesOnOff.
   * @param valuesOnOff the valuesOnOff to set
   */
  public void setValuesOnOff(boolean valuesOnOff) {
    this.valuesOnOff = valuesOnOff;
  }

  /**
   * Returns the labelColour.
   * @return the labelColour
   */
  public Color getValuesColour() {
    return valuesColour;
  }

  /**
   * Sets the labelColour.
   * @param labelColour the labelColour to set
   */
  public void setValuesColour(Color labelColour) {
    this.valuesColour = labelColour;
  }

}