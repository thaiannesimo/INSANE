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
public class DeformedShapeDraw extends Draw {

  private Color color = Color.red;
  private ArrayList<IPoint3d> points = new ArrayList<IPoint3d>();
  private ArrayList<IPoint3d> deltaList = new ArrayList<IPoint3d>();
  private IPoint3d vi;
  private IPoint3d vf;
  private IMatrix rotationMatrix;
  private double[] deformedScale = { 1.0, 1.0, 1.0 };
  private float width = 1.0f;

  /**
   * @param points points
   * @param deltaList deltaList
   * @param vi point i
   * @param vf point f
   * @param view view
   */
  public DeformedShapeDraw(ArrayList<IPoint3d> points, ArrayList<IPoint3d> deltaList, IPoint3d vi, IPoint3d vf,
      IView view) {
    this.setView(view);
    this.setRepresents(points);
    this.points = points;
    this.deltaList = deltaList;
    this.vi = vi;
    this.vf = vf;
  }

  /** {@inheritDoc} */
  @Override
  public void draw(GL2 gl) {
    // ArrayList<Point> pointsView = this.toView(computeDeformedDraw());
    //
    // g.setStroke(new BasicStroke(width, BasicStroke.CAP_ROUND,
    // BasicStroke.JOIN_ROUND));
    // g.setColor(this.color);
    //
    // for (int i = 0; i < pointsView.size() - 1; i++) {
    // Point p1 = pointsView.get(i);
    // Point p2 = pointsView.get(i + 1);
    // g.drawLine(p1.x, p1.y, p2.x, p2.y);
    // }

    gl.glLineWidth(1.0f);
    gl.glBegin(GL2.GL_LINE_STRIP);
    float[] colors = new float[3];
    this.getColor().getRGBColorComponents(colors);
    gl.glColor3f(colors[0], colors[1], colors[2]);
    ArrayList<IPoint3d> points = computeDeformedDraw();

    // gl.glVertex3d(vi.getX(), vi.getY(), vi.getZ());

    for (int i = 0; i < points.size(); i++) {
      IPoint3d p = points.get(i);
      gl.glVertex3d(p.getX(), p.getY(), p.getZ());
    }

    // gl.glVertex3d(vf.getX(), vf.getY(), vf.getZ());

    gl.glEnd();
    gl.glFlush();
  }

  /**
   * Transforms a point from local to global coordinate system.
   * 
   * @return The point in global coordinate system.
   */
  public ArrayList<IPoint3d> computeDeformedDraw() {
    ArrayList<IPoint3d> deformed = new ArrayList<IPoint3d>();
    for (int i = 0; i < points.size(); i++) {
      IPoint3d po = new IPoint3d(points.get(i).getX(), points.get(i).getY(), points.get(i).getZ());
      IPoint3d pd = new IPoint3d(deltaList.get(i).getX() * deformedScale[0], deltaList.get(i).getY() * deformedScale[1],
          deltaList.get(i).getZ() * deformedScale[2]);
      IVector poVector = po.toVector();
      IVector pdVector = pd.toVector();
      poVector.add(pdVector);
      IPoint3d initialNode = new IPoint3d(vi);
      IMatrix rot = new IMatrix(this.getRotationMatrix());
      rot.transpose();
      IVector vo = new IVector(poVector.getSize());
      vo.mul(rot, poVector);
      IVector ini = initialNode.toVector();
      vo.add(ini);
      deformed.add(new IPoint3d(vo.getElement(0), vo.getElement(1), vo.getElement(2)));
    }
    return deformed;
  }

  // /**
  // * To view.
  // * @param points points.
  // * @return to local points
  // */
  // protected ArrayList<Point> toView(ArrayList<IPoint3d> points) {
  // ArrayList<Point> pointsView = new ArrayList<Point>();
  // for (int i = 0; i < points.size(); i++) {
  // pointsView.add(this.transform(points.get(i)));
  // }
  // return pointsView;
  // }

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
   * The method return the vi.
   * 
   * @return the vi.
   */
  public IPoint3d getVi() {
    return vi;
  }

  /**
   * Set the vi to vi.
   * 
   * @param vi the vi to set
   */
  public void setVi(IPoint3d vi) {
    this.vi = vi;
  }

  /**
   * The method return the vf.
   * 
   * @return the vf.
   */
  public IPoint3d getVf() {
    return vf;
  }

  /**
   * Set the vf to vf.
   * 
   * @param vf the vf to set
   */
  public void setVf(IPoint3d vf) {
    this.vf = vf;
  }

  /**
   * The method return the deformedScale.
   * 
   * @return the deformedScale.
   */
  public double[] getDeformedScale() {
    return deformedScale;
  }

  /**
   * Set the deformedScale to deformedScale.
   * 
   * @param deformedScale the deformedScale to set
   */
  public void setDeformedScale(double[] deformedScale) {
    this.deformedScale = deformedScale;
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
