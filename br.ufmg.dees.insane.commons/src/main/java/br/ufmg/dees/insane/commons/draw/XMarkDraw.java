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

import br.ufmg.dees.insane.util.geometry.IPoint3d;

import com.jogamp.opengl.GL2;

import java.awt.Point;
import java.awt.Rectangle;
import java.awt.Shape;

/**
 * XMarkDraw class.
 * @author gabriel
 */
public class XMarkDraw extends Draw {

  private IPoint3d center;
  private double size;
  private LineDraw l1;
  private LineDraw l2;
  private LineDraw l3;
  private LineDraw l4;
  private LineDraw l5;
  private LineDraw l6;

  /**
   * Constructor.
   * @param p point
   * @param s size
   */
  public XMarkDraw(IPoint3d p, double s) {
    this.center = p;
    this.size = s;

    IPoint3d p1 = new IPoint3d(center.getX() + size * 0.707, center.getY() + size * 0.707, center.getZ());
    l1 = new LineDraw(center, p1);
    IPoint3d p2 = new IPoint3d(center.getX() + size * 0.707, center.getY() - size * 0.707, center.getZ());
    l2 = new LineDraw(center, p2);
    IPoint3d p3 = new IPoint3d(center.getX() - size * 0.707, center.getY() + size * 0.707, center.getZ());
    l3 = new LineDraw(center, p3);
    IPoint3d p4 = new IPoint3d(center.getX() - size * 0.707, center.getY() - size * 0.707, center.getZ());
    l4 = new LineDraw(center, p4);
    IPoint3d p5 = new IPoint3d(center.getX(), center.getY(), center.getZ() + size);
    l5 = new LineDraw(center, p5);
    IPoint3d p6 = new IPoint3d(center.getX(), center.getY(), center.getZ() - size);
    l6 = new LineDraw(center, p6);

  }

  @Override
  public void draw(GL2 gl) {

    l1.draw(gl);
    l2.draw(gl);
    l3.draw(gl);
    l4.draw(gl);
    l5.draw(gl);
    l6.draw(gl);

  }

  /**
   * Sets location.
   * @param loc location
   */
  public void setLocation(Point loc) {

  }

  @Override
  public Point getLocation() {
    return null;
  }

  @Override
  public Shape getRotatedBounds() {
    return null;
  }

  @Override
  public Rectangle getBounds() {
    return null;
  }

  /**
   * @param args
   */
  public static void main(String[] args) {

  }

}