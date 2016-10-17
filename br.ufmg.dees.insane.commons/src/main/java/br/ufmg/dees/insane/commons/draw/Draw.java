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

import br.ufmg.dees.insane.commons.view.GeometricTransformation;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.geometry.geometrictransformations.transformations.RotationInX;
import br.ufmg.dees.insane.geometry.geometrictransformations.transformations.RotationInY;
import br.ufmg.dees.insane.geometry.geometrictransformations.transformations.RotationInZ;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

import com.jogamp.opengl.GL2;

import java.awt.Color;
import java.awt.Font;
import java.awt.Point;
import java.awt.Rectangle;

/**
 * A class representing a generic draw.
 * 
 * @author Samuel Penna, Flavio Fonseca, Marco Brugiolo, Roque Pitangueira.
 * @since October 2008
 */
public abstract class Draw implements Drawable, Cloneable, Constants, Selectable {

  private IView view;
  private Object represents;
  private String label = "";
  private String font = "Arial";
  private byte fontStyle = Font.PLAIN;
  private boolean isLabelOn = false;
  private int labelSize = 10;
  private Color labelColor = Color.RED;
  private Color color = new Color(1.0f, 1.0f, 1.0f);
  private Color selectColor = Color.CYAN;
  private double scale = 1;
  private double angle = 0;
  private boolean selectable = true;
  private boolean selected = false;
  private int orientation;

  /**
   * Constructor.
   */
  public Draw() {

  }

  /** {@inheritDoc} */
  public abstract void draw(GL2 gl);

  /** {@inheritDoc} */
  public boolean equals(Object obj) {
    if (this == obj) {
      return true;
    }
    if ((obj == null) || (obj.getClass() != this.getClass())) {
      return false;
    }
    Draw d = (Draw) obj;
    if (d.getAngle() == angle) {
      return true;
    }
    return false;
  }

  /** {@inheritDoc} */
  public int hashCode() {
    int hash = 5;
    hash = 21 * hash + (int) this.getAngle();

    return hash;
  }

  /**
   * Returns the draw bounds in device units.
   * 
   * @return the draw bounds
   */
  public abstract Rectangle getBounds();

  /**
   * Returns true if the point is inside draw bounds.
   * 
   * @param p the point
   * @return true if bounds contains a point
   */
  public boolean contains(Point p) {
    return getRotatedBounds().contains(p);
  }

  /** {@inheritDoc} */
  public boolean isSelected() {
    return selected;
  }

  /** {@inheritDoc} */
  public void setSelected(boolean sel) {
    selected = sel;
  }

  /** {@inheritDoc} */
  public boolean isSelectable() {
    return selectable;
  }

  /** {@inheritDoc} */
  public void setSelectable(boolean sel) {
    selectable = sel;
  }

  /** {@inheritDoc} */
  public Object clone() {
    try {
      Draw d = (Draw) super.clone();
      d.label = label;
      return d;
    } catch (CloneNotSupportedException e) {
      throw new Error("Clonning ERROR - This should never happen!");
    }
  }

  /**
   * Rotates.
   * 
   * @param angles angles
   * @param p3d p3d
   * @return ipoint3d.
   */
  protected IPoint3d rotate(double[] angles, IPoint3d p3d) {
    GeometricTransformation trans = new GeometricTransformation();
    trans.addTransformation(new RotationInX(angles[0] * 180 / Math.PI));
    trans.addTransformation(new RotationInY(angles[1] * 180 / Math.PI));
    trans.addTransformation(new RotationInZ(angles[2] * 180 / Math.PI));

    IMatrix m = trans.getMatrix();
    IMatrix pt = new IMatrix(1, 4);
    pt.setElement(0, 0, p3d.getX());
    pt.setElement(0, 1, p3d.getY());
    pt.setElement(0, 2, p3d.getZ());
    pt.setElement(0, 3, 1);
    pt.mul(m);
    double x = pt.getElement(0, 0);
    double y = pt.getElement(0, 1);
    double z = pt.getElement(0, 2);
    IPoint3d p = new IPoint3d(x, y, z);

    return p;
  }

  /**
   * Return the IView.
   * 
   * @return the view the IView.
   */
  public IView getView() {
    return view;
  }

  /**
   * Set the IView to view.
   * 
   * @param view the view to set
   */
  public void setView(IView view) {
    this.view = view;
  }

  /**
   * Return the Object.
   * 
   * @return the represents the Object.
   */
  public Object getRepresents() {
    return represents;
  }

  /**
   * Set the Object to represents.
   * 
   * @param represents the represents to set
   */
  public void setRepresents(Object represents) {
    this.represents = represents;
  }

  /**
   * Return the String.
   * 
   * @return the label the String.
   */
  public String getLabel() {
    return label;
  }

  /**
   * Set the String to label.
   * 
   * @param label the label to set
   */
  public void setLabel(String label) {
    this.label = label;
  }

  /**
   * Return the String.
   * 
   * @return the font the String.
   */
  public String getFont() {
    return font;
  }

  /**
   * Set the String to font.
   * 
   * @param font the font to set
   */
  public void setFont(String font) {
    this.font = font;
  }

  /**
   * Return the byte.
   * 
   * @return the fontStyle the byte.
   */
  public byte getFontStyle() {
    return fontStyle;
  }

  /**
   * Set the byte to fontStyle.
   * 
   * @param fontStyle the fontStyle to set
   */
  public void setFontStyle(byte fontStyle) {
    this.fontStyle = fontStyle;
  }

  /**
   * Return the boolean.
   * 
   * @return the isLabelOn the boolean.
   */
  public boolean isLabelOn() {
    return isLabelOn;
  }

  /**
   * Set the boolean to isLabelOn.
   * 
   * @param isLabelOn the isLabelOn to set
   */
  public void setLabelOn(boolean isLabelOn) {
    this.isLabelOn = isLabelOn;
  }

  /**
   * Return the int.
   * 
   * @return the labelSize the int.
   */
  public int getLabelSize() {
    return labelSize;
  }

  /**
   * Set the int to labelSize.
   * 
   * @param labelSize the labelSize to set
   */
  public void setLabelSize(int labelSize) {
    this.labelSize = labelSize;
  }

  /**
   * Return the Color.
   * 
   * @return the labelColor the Color.
   */
  public Color getLabelColor() {
    return labelColor;
  }

  /**
   * Set the Color to labelColor.
   * 
   * @param labelColor the labelColor to set
   */
  public void setLabelColor(Color labelColor) {
    this.labelColor = labelColor;
  }

  /**
   * Return the Color.
   * 
   * @return the color the Color.
   */
  public Color getColor() {
    return color;
  }

  /**
   * Set the Color to color.
   * 
   * @param color the color to set
   */
  public void setColor(Color color) {
    this.color = color;
  }

  /**
   * Return the Color.
   * 
   * @return the selectColor the Color.
   */
  public Color getSelectColor() {
    return selectColor;
  }

  /**
   * Set the Color to selectColor.
   * 
   * @param selectColor the selectColor to set
   */
  public void setSelectColor(Color selectColor) {
    this.selectColor = selectColor;
  }

  /**
   * Return the double.
   * 
   * @return the scale the double.
   */
  public double getScale() {
    return scale;
  }

  /**
   * Set the double to scale.
   * 
   * @param scale the scale to set
   */
  public void setScale(double scale) {
    this.scale = scale;
  }

  /**
   * Return the double.
   * 
   * @return the angle the double.
   */
  public double getAngle() {
    return angle;
  }

  /**
   * Set the double to angle.
   * 
   * @param angle the angle to set
   */
  public void setAngle(double angle) {
    this.angle = angle;
  }

  /** {@inheritDoc} */
  public int getOrientation() {
    return orientation;
  }

  /** {@inheritDoc} */
  public void setOrientation(int orient) {
    this.orientation = orient;
  }

}
