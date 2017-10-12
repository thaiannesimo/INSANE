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

package br.ufmg.dees.insane.draw;

import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import com.jogamp.opengl.GL2;

import java.awt.Point;
import java.awt.Polygon;
import java.awt.Rectangle;
import java.awt.Shape;
import java.awt.geom.GeneralPath;
import java.util.LinkedList;

/**
 * The class represents a face draw.
 * 
 * @author Samuel Penna, Carlos Belem.
 * @since December 2008
 * @version 29/12/2008
 */
public class FaceDraw extends Draw {

  private Polygon shape;
  private LinkedList<Vertex> verticesList;
  private double[] normal = new double[3];
  private float intensity = 1.0f;
  private boolean isBlend = false;

  // Attributes
  private boolean texture = false;

  /**
   * The constructor of this class.
   * 
   * @param verticesList the face vertices.
   * @param view the view.
   * @param represents the represents.
   */
  public FaceDraw(LinkedList<Vertex> verticesList, IView view, Object represents) {
    this.verticesList = verticesList;
    this.setView(view);
    this.setRepresents(represents);
  }

  @Override
  public void draw(GL2 gl) {
    if (texture) {
      // texture(gl);
    } else {
      gl.glFrontFace(GL2.GL_CCW);

      gl.glEnable(GL2.GL_LIGHTING);
      gl.glEnable(GL2.GL_LIGHT0);
      gl.glEnable(GL2.GL_AUTO_NORMAL);
      gl.glEnable(GL2.GL_NORMALIZE);

      gl.glEnable(GL2.GL_COLOR_MATERIAL);

      if (isBlend()) {
        gl.glEnable(GL2.GL_BLEND);
        gl.glBlendFunc(GL2.GL_SRC_ALPHA, GL2.GL_ONE_MINUS_SRC_ALPHA);
        gl.glHint(GL2.GL_LINE_SMOOTH_HINT, GL2.GL_DONT_CARE);
      } else {
        gl.glEnable(GL2.GL_DEPTH_TEST);
      }

      gl.glBegin(GL2.GL_POLYGON);
      if (isBlend()) {
        float[] colors = new float[3];
        this.getColor().getRGBColorComponents(colors);
        gl.glColor4f(colors[0], colors[1], colors[2], this.getIntensity());
      } else {
        float[] colors = new float[3];
        this.getColor().getRGBColorComponents(colors);
        gl.glColor3f(colors[0], colors[1], colors[2]);
      }
      gl.glNormal3d(normal[0], normal[1], normal[2]);
      for (int i = 0; i < verticesList.size(); i++) {
        IPoint3d p = ((Vertex) verticesList.get(i)).getCoords();
        double x = p.getX();
        double y = p.getY();
        double z = p.getZ();
        gl.glVertex3d(x, y, z);
      }
      gl.glEnd();

      if (isBlend()) {
        gl.glDisable(GL2.GL_BLEND);
      } else {
        gl.glDisable(GL2.GL_DEPTH_TEST);
      }

      gl.glDisable(GL2.GL_LIGHT0); // Enable Default Light
      gl.glDisable(GL2.GL_LIGHTING); // Enable Lighting
      gl.glDisable(GL2.GL_COLOR_MATERIAL);
    }
  }

  @Override
  public boolean contains(Point p) {
    shape = new Polygon();
    double[] xcoords = new double[verticesList.size()];
    double[] ycoords = new double[verticesList.size()];

    for (int i = 0; i < verticesList.size(); i++) {
      IPoint3d p3d = verticesList.get(i).getCoords();
      xcoords[i] = p3d.getX();
      ycoords[i] = p3d.getY();
    }

    return ComputationalGeometry.pointInPolygon(p, shape);
  }
  
  /**
   * Returns if the given point is contained.
   * @param p the point to be checked
   * @return if the given point is contained
   */
  public boolean contains(IPoint3d p) {
    GeneralPath gp = new GeneralPath();
    gp.moveTo(verticesList.get(0).getCoords().getX(), verticesList.get(0).getCoords().getY());
    for (int i = 1; i < verticesList.size(); i++) {
      IPoint3d pp = verticesList.get(i).getCoords();
      gp.lineTo(pp.getX(), pp.getY());
    }
    gp.closePath();

    return gp.contains(p.getX(), p.getY());
  }

  /**
   * Returns the draw bounds in device units.
   * 
   * @return the draw bounds
   */
  public Rectangle getBounds() {
    return new Rectangle();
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
   * Return the LinkedList.
   * @return the verticesList the LinkedList.
   */
  public LinkedList<Vertex> getVerticesList() {
    return verticesList;
  }

  /**
   * Set the LinkedList to verticesList.
   * @param verticesList the verticesList to set
   */
  public void setVerticesList(LinkedList<Vertex> verticesList) {
    this.verticesList = verticesList;
  }

  /**
   * Return the double[].
   * @return the normal the double[].
   */
  public double[] getNormal() {
    return normal;
  }

  /**
   * Set the double[] to normal.
   * @param normal the normal to set
   */
  public void setNormal(double[] normal) {
    this.normal = normal;
  }

  /**
   * Return the float.
   * @return the intensity the float.
   */
  public float getIntensity() {
    return intensity;
  }

  /**
   * Set the float to intensity.
   * @param intensity the intensity to set
   */
  public void setIntensity(float intensity) {
    this.intensity = intensity;
  }

  /**
   * Return the boolean.
   * @return the isBlend the boolean.
   */
  public boolean isBlend() {
    return isBlend;
  }

  /**
   * Set the boolean to isBlend.
   * @param isBlend the isBlend to set
   */
  public void setBlend(boolean isBlend) {
    this.isBlend = isBlend;
  }
  
}