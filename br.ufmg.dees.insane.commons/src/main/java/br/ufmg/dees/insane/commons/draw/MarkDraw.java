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
import java.awt.geom.GeneralPath;

/**
 * MarkDraw class.
 * @author Samuel Penna, Carlos Belem
 * @since September 2008
 * @version 11/02/2009
 */
public class MarkDraw extends Draw {

  private Polygon shape;
  private IPoint3d point;

  private int tol = 20;
  private boolean isSelected = false;
  private boolean labelOn;
  private String label;
  private byte labelPlace;
  private int fontSize;
  private String font;
  private double size = 1.0;
  private float width = 1.0f;
  private Color labelColor = Color.RED;
  private Color markColor = Color.RED;
  private byte type;

  public static final byte PLUS = 0;
  public static final byte TIMES = 1;
  public static final byte STAR = 2;
  public static final byte CIRC = 3;
  public static final byte SQUARE = 4;
  public static final byte TRIANGLE = 5;
  public static final byte DIAMOND = 6;
  public static final byte VLINE = 7;
  public static final byte HLINE = 8;
  public static final byte POINT = 9;
  public static final byte NONE = 10;

  public static final byte NORTH = 1;
  public static final byte SOUTH = 2;
  public static final byte EAST = 3;
  public static final byte WEST = 4;
  private double scaleX = 1.0;
  private double scaleY = 1.0;

  /**
   * The constructor of this class.
   * @param point the point.
   */
  public MarkDraw(IPoint3d point) {
    this.point = point;
  }

  /**
   * The constructor of this class.
   * @param point the point.
   * @param view the view.
   * @param represents the represents.
   * @param scaleX double
   * @param scaleY double
   * @param type byte
   */
  public MarkDraw(IPoint3d point, double scaleX, double scaleY, byte type, IView view, Object represents) {
    this.point = point;
    this.type = type;
    this.setView(view);
    this.setRepresents(represents);
    super.setLabel("" + label);
    this.scaleX = scaleX;
    this.scaleY = scaleY;
  }

  @Override
  public void draw(GL2 gl) {
    double deltaX = ((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit() * size * scaleX;
    double deltaY = ((IView) this.getView()).getViewState().getGeneralVisualizable().getDrawUnit() * size * scaleY;
    float[] colors = new float[3];
    gl.glLineWidth(this.width);
    // drawing the mark
    switch (this.type) {
      case VLINE:
        gl.glBegin(GL2.GL_LINES);
        this.getColor().getRGBColorComponents(colors);
        gl.glColor3f(colors[0], colors[1], colors[2]);

        gl.glVertex3d(point.getX(), point.getY() - deltaY, point.getZ());
        gl.glVertex3d(point.getX(), point.getY() + deltaY, point.getZ());

        gl.glEnd();
        gl.glFlush();
        break;
      case HLINE:
        gl.glBegin(GL2.GL_LINES);
        this.getColor().getRGBColorComponents(colors);
        gl.glColor3f(colors[0], colors[1], colors[2]);

        gl.glVertex3d(point.getX() - deltaX, point.getY(), point.getZ());
        gl.glVertex3d(point.getX() + deltaX, point.getY(), point.getZ());

        gl.glEnd();
        gl.glFlush();
        break;
      case PLUS:
        this.getColor().getRGBColorComponents(colors);
        gl.glBegin(GL2.GL_LINES);
        gl.glColor3f(colors[0], colors[1], colors[2]);

        gl.glVertex3d(point.getX(), point.getY() - deltaY, point.getZ());
        gl.glVertex3d(point.getX(), point.getY() + deltaY, point.getZ());

        gl.glVertex3d(point.getX() - deltaX, point.getY(), point.getZ());
        gl.glVertex3d(point.getX() + deltaX, point.getY(), point.getZ());

        gl.glEnd();
        gl.glFlush();
        break;
      case TIMES:
        this.getColor().getRGBColorComponents(colors);
        double l = 0.5 * Math.sqrt(deltaX * deltaX + deltaY * deltaY);

        gl.glBegin(GL2.GL_LINES);
        gl.glColor3f(colors[0], colors[1], colors[2]);

        gl.glVertex3d(point.getX() - l, point.getY() - l, point.getZ());
        gl.glVertex3d(point.getX() + l, point.getY() + l, point.getZ());

        gl.glVertex3d(point.getX() + l, point.getY() - l, point.getZ());
        gl.glVertex3d(point.getX() - l, point.getY() + l, point.getZ());

        gl.glEnd();
        gl.glFlush();
        break;
      case STAR:
        this.getColor().getRGBColorComponents(colors);
        double h = 0.5 * Math.sqrt(deltaX * deltaX + deltaY * deltaY);

        gl.glBegin(GL2.GL_LINES);
        gl.glColor3f(colors[0], colors[1], colors[2]);

        gl.glVertex3d(point.getX() - h, point.getY() - h, point.getZ());
        gl.glVertex3d(point.getX() + h, point.getY() + h, point.getZ());

        gl.glVertex3d(point.getX() + h, point.getY() - h, point.getZ());
        gl.glVertex3d(point.getX() - h, point.getY() + h, point.getZ());

        gl.glVertex3d(point.getX(), point.getY() - deltaY, point.getZ());
        gl.glVertex3d(point.getX(), point.getY() + deltaY, point.getZ());

        gl.glVertex3d(point.getX() - deltaX, point.getY(), point.getZ());
        gl.glVertex3d(point.getX() + deltaX, point.getY(), point.getZ());

        gl.glEnd();
        gl.glFlush();

        break;
      case CIRC:
        this.getColor().getRGBColorComponents(colors);
        gl.glBegin(GL2.GL_LINE_LOOP);
        gl.glColor3f(colors[0], colors[1], colors[2]);
        for (int i = 0; i < 360; i += 18) {
          double degInRad = 2.0 * Math.PI * i / 360.0;
          gl.glVertex3d(point.getX() + Math.cos(degInRad) * deltaX, point.getY() + Math.sin(degInRad) * deltaX, point.getZ());
        }
        gl.glEnd();

        break;
      case SQUARE:
        this.getColor().getRGBColorComponents(colors);
        gl.glBegin(GL2.GL_LINES);
        gl.glColor3f(colors[0], colors[1], colors[2]);

        gl.glVertex3d(point.getX() - deltaX, point.getY() - deltaY, point.getZ());
        gl.glVertex3d(point.getX() - deltaX, point.getY() + deltaY, point.getZ());

        gl.glVertex3d(point.getX() - deltaX, point.getY() + deltaY, point.getZ());
        gl.glVertex3d(point.getX() + deltaX, point.getY() + deltaY, point.getZ());

        gl.glVertex3d(point.getX() + deltaX, point.getY() + deltaY, point.getZ());
        gl.glVertex3d(point.getX() + deltaX, point.getY() - deltaY, point.getZ());

        gl.glVertex3d(point.getX() + deltaX, point.getY() - deltaY, point.getZ());
        gl.glVertex3d(point.getX() - deltaX, point.getY() - deltaY, point.getZ());

        gl.glEnd();
        gl.glFlush();

        break;
      case TRIANGLE:
        this.getColor().getRGBColorComponents(colors);
        gl.glBegin(GL2.GL_LINES);
        gl.glColor3f(colors[0], colors[1], colors[2]);

        gl.glVertex3d(point.getX() - deltaX, point.getY() - deltaY, point.getZ());
        gl.glVertex3d(point.getX(), point.getY() + deltaY, point.getZ());

        gl.glVertex3d(point.getX(), point.getY() + deltaY, point.getZ());
        gl.glVertex3d(point.getX() + deltaX, point.getY() - deltaY, point.getZ());

        gl.glVertex3d(point.getX() + deltaX, point.getY() - deltaY, point.getZ());
        gl.glVertex3d(point.getX() - deltaX, point.getY() - deltaY, point.getZ());

        gl.glEnd();
        gl.glFlush();

        break;
      case DIAMOND:
        this.getColor().getRGBColorComponents(colors);
        gl.glBegin(GL2.GL_LINES);
        gl.glColor3f(colors[0], colors[1], colors[2]);

        gl.glVertex3d(point.getX() - deltaX, point.getY(), point.getZ());
        gl.glVertex3d(point.getX(), point.getY() + deltaY, point.getZ());

        gl.glVertex3d(point.getX(), point.getY() + deltaY, point.getZ());
        gl.glVertex3d(point.getX() + deltaX, point.getY(), point.getZ());

        gl.glVertex3d(point.getX() + deltaX, point.getY(), point.getZ());
        gl.glVertex3d(point.getX(), point.getY() - deltaY, point.getZ());

        gl.glVertex3d(point.getX(), point.getY() - deltaY, point.getZ());
        gl.glVertex3d(point.getX() - deltaX, point.getY(), point.getZ());

        gl.glEnd();
        gl.glFlush();

        break;
      case POINT:
        this.getColor().getRGBColorComponents(colors);
        gl.glBegin(GL2.GL_POLYGON);
        gl.glColor3f(colors[0], colors[1], colors[2]);
        for (int i = 0; i < 360; i += 18) {
          double degInRad = 2.0 * Math.PI * i / 360.0;
          gl.glVertex3d(point.getX() + Math.cos(degInRad) * deltaX, point.getY() + Math.sin(degInRad) * deltaX, point.getZ());
        }
        gl.glEnd();
        break;
      case NONE:
        break;
      default:
        break;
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
   * @return the size the int.
   */
  public double getSize() {
    return size;
  }

  /**
   * Set the int to size.
   * @param size the size to set
   */
  public void setSize(double size) {
    this.size = size;
  }

  /**
   * Return the IPoint3d.
   * @return the point the IPoint3d.
   */
  public IPoint3d getPoint() {
    return point;
  }

  /**
   * Set the IPoint3d to point.
   * @param point the point to set
   */
  public void setPoint(IPoint3d point) {
    this.point = point;
  }

  @Override
  public boolean isSelected() {
    return isSelected;
  }

  @Override
  public void setSelected(boolean isSelected) {
    this.isSelected = isSelected;
  }

  @Override
  public String getLabel() {
    return label;
  }

  @Override
  public void setLabel(String label) {
    this.label = label;
  }

  /**
   * Returns labelPlace.
   * @return labelPlace
   */
  public byte getLabelPlace() {
    return labelPlace;
  }

  /**
   * Sets labelPlace.
   * @param labelPlace labelPlace
   */
  public void setLabelPlace(byte labelPlace) {
    this.labelPlace = labelPlace;
  }

  /**
   * Returns fontSize.
   * @return fontSize
   */
  public int getFontSize() {
    return fontSize;
  }

  /**
   * Sets fontSize.
   * @param fontSize fontSize
   */
  public void setFontSize(int fontSize) {
    this.fontSize = fontSize;
  }

  @Override
  public String getFont() {
    return font;
  }

  @Override
  public void setFont(String font) {
    this.font = font;
  }

  @Override
  public Color getLabelColor() {
    return labelColor;
  }

  @Override
  public void setLabelColor(Color labelColor) {
    this.labelColor = labelColor;
  }

  /**
   * Returns MarkColor.
   * @return MarkColor
   */
  public Color getMarkColor() {
    return markColor;
  }

  /**
   * Sets MarkColor.
   * @param markColor MarkColor
   */
  public void setMarkColor(Color markColor) {
    this.markColor = markColor;
  }

  @Override
  public boolean isLabelOn() {
    return labelOn;
  }

  @Override
  public void setLabelOn(boolean labelOn) {
    this.labelOn = labelOn;
  }

  /**
   * Returns line width.
   * @return line width
   */
  public float getWidth() {
    return width;
  }

  /**
   * Sets line width.
   * @param width line width
   */
  public void setWidth(float width) {
    this.width = width;
  }

}