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
import java.awt.Polygon;
import java.awt.Rectangle;
import java.awt.Shape;
import java.util.LinkedList;

/**
 * @author Samuel Penna, Roque Pitangueira, Carlos Belem, Debora Cordeiro
 * @since September 2008
 * @version 29/12/2008
 */
public class LineDraw extends Draw {

  private Polygon shape;
  private IPoint3d pi;
  private IPoint3d pf;
  private float width = 1.0f;
  private float intensity = 1.0f;
  private boolean isBlend = false;
  private boolean isStippled = false;
  private int tol = 10;

  /**
   * The constructor of this class.
   * 
   * @param pi the initial point.
   * @param pf the final point.
   */
  public LineDraw(IPoint3d pi, IPoint3d pf) {
    this.pi = pi;
    this.pf = pf;
    super.setColor(Color.RED);
  }

  /**
   * The constructor of this class.
   * 
   * @param pi the initial point.
   * @param pf the final point.
   * @param view the view.
   * @param represents the represents.
   */
  public LineDraw(IPoint3d pi, IPoint3d pf, IView view, Object represents) {
    this.pi = pi;
    this.pf = pf;
    this.setView(view);
    this.setRepresents(represents);
    super.setColor(Color.RED);
  }

  /** {@inheritDoc} */
  public void draw(GL2 gl) {
    if (isBlend()) {
      gl.glEnable(GL2.GL_BLEND);
      gl.glBlendFunc(GL2.GL_SRC_ALPHA, GL2.GL_ONE_MINUS_SRC_ALPHA);
      gl.glHint(GL2.GL_LINE_SMOOTH_HINT, GL2.GL_DONT_CARE);
    } else {
      gl.glEnable(GL2.GL_DEPTH_TEST);
    }

    if (isStippled) {
      gl.glEnable(GL2.GL_LINE_STIPPLE);
      gl.glLineStipple(2, (short) 0xF0F0);
    } else {
      gl.glDisable(GL2.GL_LINE_STIPPLE);
    }

    gl.glLineWidth(this.width);
    gl.glLineWidth(1.0f);
    gl.glBegin(GL2.GL_LINES);

    if (isBlend()) {
      float[] colors = new float[3];
      this.getColor().getRGBColorComponents(colors);
      gl.glColor4f(colors[0], colors[1], colors[2], this.getIntensity());
    } else {
      float[] colors = new float[3];
      this.getColor().getRGBColorComponents(colors);
      gl.glColor3f(colors[0], colors[1], colors[2]);
    }

    double xi = pi.getX();
    double yi = pi.getY();
    double zi = pi.getZ();
    gl.glVertex3d(xi, yi, zi);

    double xf = pf.getX();
    double yf = pf.getY();
    double zf = pf.getZ();
    gl.glVertex3d(xf, yf, zf);

    gl.glEnd();

    if (isBlend()) {
      gl.glDisable(GL2.GL_BLEND);
    } else {
      gl.glDisable(GL2.GL_DEPTH_TEST);
    }
    gl.glDisable(GL2.GL_LINE_STIPPLE);
  }

  /** {@inheritDoc} */
  @Override
  public boolean contains(Point p) {
    boolean control = false;

    LinkedList<Point> pList = new LinkedList<Point>();

    Point pIni = ((IView) this.getView()).getDrawingArea().getViewPoint(this.pi);
    Point pEnd = ((IView) this.getView()).getDrawingArea().getViewPoint(this.pf);
    Point pCen = new Point((pIni.x + pEnd.x) / 2, (pIni.y + pEnd.y) / 2);
    Point pAux1 = new Point((pIni.x + pCen.x) / 2, (pIni.y + pCen.y) / 2);
    Point pAux2 = new Point((pEnd.x + pCen.x) / 2, (pEnd.y + pCen.y) / 2);
    Point pAux3 = new Point((pIni.x + pAux1.x) / 2, (pIni.y + pAux1.y) / 2);
    Point pAux4 = new Point((pAux1.x + pCen.x) / 2, (pAux1.y + pCen.y) / 2);
    Point pAux5 = new Point((pCen.x + pAux2.x) / 2, (pCen.y + pAux2.y) / 2);
    Point pAux6 = new Point((pAux2.x + pEnd.x) / 2, (pAux2.y + pEnd.y) / 2);
    Point pAux7 = new Point((pIni.x + pAux3.x) / 2, (pIni.y + pAux3.y) / 2);
    Point pAux8 = new Point((pAux3.x + pAux1.x) / 2, (pAux3.y + pAux1.y) / 2);
    Point pAux9 = new Point((pAux1.x + pAux4.x) / 2, (pAux1.y + pAux4.y) / 2);
    Point pAux10 = new Point((pAux4.x + pCen.x) / 2, (pAux4.y + pCen.y) / 2);
    Point pAux11 = new Point((pCen.x + pAux5.x) / 2, (pCen.y + pAux5.y) / 2);
    Point pAux12 = new Point((pAux5.x + pAux2.x) / 2, (pAux5.y + pAux2.y) / 2);
    Point pAux13 = new Point((pAux2.x + pAux6.x) / 2, (pAux2.y + pAux6.y) / 2);
    Point pAux14 = new Point((pAux6.x + pEnd.x) / 2, (pAux6.y + pEnd.y) / 2);

    pList.add(pIni);
    pList.add(pAux7);
    pList.add(pAux3);
    pList.add(pAux8);
    pList.add(pAux1);
    pList.add(pAux9);
    pList.add(pAux4);
    pList.add(pAux10);
    pList.add(pCen);
    pList.add(pAux11);
    pList.add(pAux5);
    pList.add(pAux12);
    pList.add(pAux2);
    pList.add(pAux13);
    pList.add(pAux6);
    pList.add(pAux14);
    pList.add(pEnd);

    for (int i = 0; i < pList.size(); i++) {
      Point pp = pList.get(i);
      shape = new Polygon();
      shape.addPoint(pp.x + tol, pp.y + tol);
      shape.addPoint(pp.x + tol, pp.y - tol);
      shape.addPoint(pp.x - tol, pp.y - tol);
      shape.addPoint(pp.x - tol, pp.y + tol);
      if (shape.contains(p)) {
        control = true;
      }
    }

    return control;
  }

  /** {@inheritDoc} */
  public boolean contains(IPoint3d p) {
    boolean control = false;

    IPoint3d aux = new IPoint3d(0.0, 0.0, 0.0);
    Point auxView = ((IView) this.getView()).getDrawingArea().getViewUnity(aux);
    Point auxView2 = new Point(auxView.x + 10, auxView.y + 10);
    IPoint3d aux2 = new IPoint3d(((IView) this.getView()).getDrawingArea().getWorldUnity(auxView2));
    double delta = aux.distance(aux2); // / 2.0;

    double iFx = pf.getX() - pi.getX();
    double iFy = pf.getY() - pi.getY();
    double iFz = pf.getZ() - pi.getZ();
    double iF = Math.sqrt(iFx * iFx + iFy * iFy + iFz * iFz);

    double iPx = p.getX() - pi.getX();
    double iPy = p.getY() - pi.getY();
    double iPz = p.getZ() - pi.getZ();
    double iP = Math.sqrt(iPx * iPx + iPy * iPy + iPz * iPz);

    double ifx = iFx / iF;
    double ify = iFy / iF;
    double ifz = iFz / iF;

    double iQ = iPx * ifx + iPy * ify + iPz * ifz;
    double pQ = Math.sqrt(iP * iP - iQ * iQ);

    if (iQ > 0.0 && iQ < iF && pQ < delta) {
      control = true;
    } else {
      control = false;
    }

    return control;

    // LinkedList<IPoint3d> pList = new LinkedList<IPoint3d>();
    //
    // IPoint3d pCen = new IPoint3d((pi.getX() + pf.getX()) / 2, (pi.getY()
    // + pf.getY()) / 2, (pi.getZ() + pf.getZ()) / 2);
    // IPoint3d pAux1 = new IPoint3d((pi.getX() + pCen.getX()) / 2,
    // (pi.getY() + pCen.getY()) / 2, (pi.getZ() + pCen.getZ()) / 2);
    // IPoint3d pAux2 = new IPoint3d((pf.getX() + pCen.getX()) / 2,
    // (pf.getY() + pCen.getY()) / 2, (pf.getZ() + pCen.getZ()) / 2);
    // IPoint3d pAux3 = new IPoint3d((pi.getX() + pAux1.getX()) / 2,
    // (pi.getY() + pAux1.getY()) / 2, (pi.getZ() + pAux1.getZ()) / 2);
    // IPoint3d pAux4 = new IPoint3d((pAux1.getX() + pCen.getX()) / 2,
    // (pAux1.getY() + pCen.getY()) / 2, (pAux1.getZ() + pCen.getZ()) / 2);
    // IPoint3d pAux5 = new IPoint3d((pCen.getX() + pAux2.getX()) / 2,
    // (pCen.getY() + pAux2.getY()) / 2, (pCen.getZ() + pAux2.getZ()) / 2);
    // IPoint3d pAux6 = new IPoint3d((pAux2.getX() + pf.getX()) / 2,
    // (pAux2.getY() + pf.getY()) / 2, (pAux2.getZ() + pf.getZ()) / 2);
    // IPoint3d pAux7 = new IPoint3d((pi.getX() + pAux3.getX()) / 2,
    // (pi.getY() + pAux3.getY()) / 2, (pi.getZ() + pAux3.getZ()) / 2);
    // IPoint3d pAux8 = new IPoint3d((pAux3.getX() + pAux1.getX()) / 2,
    // (pAux3.getY() + pAux1.getY()) / 2, (pAux3.getZ() + pAux1.getZ()) /
    // 2);
    // IPoint3d pAux9 = new IPoint3d((pAux1.getX() + pAux4.getX()) / 2,
    // (pAux1.getY() + pAux4.getY()) / 2, (pAux1.getZ() + pAux4.getZ()) /
    // 2);
    // IPoint3d pAux10 = new IPoint3d((pAux4.getX() + pCen.getX()) / 2,
    // (pAux4.getY() + pCen.getY()) / 2, (pAux4.getZ() + pCen.getZ()) / 2);
    // IPoint3d pAux11 = new IPoint3d((pCen.getX() + pAux5.getX()) / 2,
    // (pCen.getY() + pAux5.getY()) / 2, (pCen.getZ() + pAux5.getZ()) / 2);
    // IPoint3d pAux12 = new IPoint3d((pAux5.getX() + pAux2.getX()) / 2,
    // (pAux5.getY() + pAux2.getY()) / 2, (pAux5.getZ() + pAux2.getZ()) /
    // 2);
    // IPoint3d pAux13 = new IPoint3d((pAux2.getX() + pAux6.getX()) / 2,
    // (pAux2.getY() + pAux6.getY()) / 2, (pAux2.getZ() + pAux6.getZ()) /
    // 2);
    // IPoint3d pAux14 = new IPoint3d((pAux6.getX() + pf.getX()) / 2,
    // (pAux6.getY() + pf.getY()) / 2, (pAux6.getZ() + pf.getZ()) / 2);
    //
    // pList.add(pi);
    // pList.add(pAux7);
    // pList.add(pAux3);
    // pList.add(pAux8);
    // pList.add(pAux1);
    // pList.add(pAux9);
    // pList.add(pAux4);
    // pList.add(pAux10);
    // pList.add(pCen);
    // pList.add(pAux11);
    // pList.add(pAux5);
    // pList.add(pAux12);
    // pList.add(pAux2);
    // pList.add(pAux13);
    // pList.add(pAux6);
    // pList.add(pAux14);
    // pList.add(pf);
    //
    // for (int i = 0; i < pList.size(); i++) {
    // IPoint3d pp = pList.get(i);
    // GeneralPath gp = new GeneralPath();
    // gp.moveTo(pp.getX() + delta, pp.getY() + delta);
    // gp.lineTo(pp.getX() + delta, pp.getY() - delta);
    // gp.lineTo(pp.getX() - delta, pp.getY() - delta);
    // gp.lineTo(pp.getX() - delta, pp.getY() + delta);
    // gp.closePath();
    //
    // if (gp.contains(p.getX(), p.getY())) {
    // if ((pp.getZ() - 2 * delta <= p.getZ()) && (pp.getZ() + 2 * delta >=
    // p.getZ())) {
    // control = true;
    // }
    // }
    // }
    //
    // return control;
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
   * Return the IPoint3d.
   * 
   * @return the pi the IPoint3d.
   */
  public IPoint3d getPi() {
    return pi;
  }

  /**
   * Set the IPoint3d to pi.
   * 
   * @param pi the pi to set
   */
  public void setPi(IPoint3d pi) {
    this.pi = pi;
  }

  /**
   * Return the IPoint3d.
   * 
   * @return the pf the IPoint3d.
   */
  public IPoint3d getPf() {
    return pf;
  }

  /**
   * Set the IPoint3d to pf.
   * 
   * @param pf the pf to set
   */
  public void setPf(IPoint3d pf) {
    this.pf = pf;
  }

  /**
   * Return the float.
   * 
   * @return the width the float.
   */
  public float getWidth() {
    return width;
  }

  /**
   * Set the float to width.
   * 
   * @param width the width to set
   */
  public void setWidth(float width) {
    this.width = width;
  }

  /**
   * Return the float.
   * 
   * @return the intensity the float.
   */
  public float getIntensity() {
    return intensity;
  }

  /**
   * Set the float to intensity.
   * 
   * @param intensity the intensity to set
   */
  public void setIntensity(float intensity) {
    this.intensity = intensity;
  }

  /**
   * Return the boolean.
   * 
   * @return the isBlend the boolean.
   */
  public boolean isBlend() {
    return isBlend;
  }

  /**
   * Set the boolean to isBlend.
   * 
   * @param isBlend the isBlend to set
   */
  public void setBlend(boolean isBlend) {
    this.isBlend = isBlend;
  }

  /**
   * @return stipple
   */
  public boolean isStippled() {
    return isStippled;
  }

  /**
   * @param isStippled true or false
   */
  public void setStippled(boolean isStippled) {
    this.isStippled = isStippled;
  }

}
