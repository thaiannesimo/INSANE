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
import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import com.jogamp.opengl.GL2;

import java.awt.Color;
import java.awt.Point;
import java.awt.Polygon;
import java.awt.Rectangle;
import java.awt.Shape;
import java.awt.geom.GeneralPath;
import java.util.LinkedList;

/**
 * The class represents a face draw.
 * 
 * @author Samuel Penna, Carlos Belém.
 * @since December 2008
 * @version 29/12/2008
 */
public class ExtrudedFaceDraw extends Draw {

  private Polygon shape;
  private LinkedList<Vertex> verticesList;
  private Face face;
  private double[] normal = new double[3];

  /**
   * The constructor of this class.
   * 
   * @param verticesList the face vertices.
   * @param view the view.
   * @param represents the represents.
   */
  public ExtrudedFaceDraw(LinkedList<Vertex> verticesList, IView view, Object represents) {
    this.face = (Face) represents;
    this.verticesList = verticesList;
    this.setView(view);
    this.setRepresents(represents);
  }

  @Override
  public void draw(GL2 gl) {
    
    double t = (Double) face.getValue("Thickness") * 20;
    IPoint3d aux = verticesList.get(0).getCoords();
    final IPoint3d p1 = new IPoint3d(aux.getX(), aux.getY(), aux.getZ() + t / 2.0);
    aux = verticesList.get(1).getCoords();
    final IPoint3d p2 = new IPoint3d(aux.getX(), aux.getY(), aux.getZ() + t / 2.0);
    aux = verticesList.get(2).getCoords();
    final IPoint3d p3 = new IPoint3d(aux.getX(), aux.getY(), aux.getZ() + t / 2.0);
    aux = verticesList.get(3).getCoords();
    final IPoint3d p4 = new IPoint3d(aux.getX(), aux.getY(), aux.getZ() + t / 2.0);

    aux = verticesList.get(0).getCoords();
    final IPoint3d p11 = new IPoint3d(aux.getX(), aux.getY(), aux.getZ() - t / 2.0);
    aux = verticesList.get(1).getCoords();
    final IPoint3d p12 = new IPoint3d(aux.getX(), aux.getY(), aux.getZ() - t / 2.0);
    aux = verticesList.get(2).getCoords();
    final IPoint3d p13 = new IPoint3d(aux.getX(), aux.getY(), aux.getZ() - t / 2.0);
    aux = verticesList.get(3).getCoords();
    final IPoint3d p14 = new IPoint3d(aux.getX(), aux.getY(), aux.getZ() - t / 2.0);

    gl.glEnable(GL2.GL_LIGHT0); // Enable Default Light
    gl.glEnable(GL2.GL_LIGHTING); // Enable Lighting
    gl.glEnable(GL2.GL_COLOR_MATERIAL);

    float[] colors = new float[3];
    this.getColor().getRGBColorComponents(colors);
    gl.glBegin(GL2.GL_POLYGON);
    gl.glColor3f(colors[0], colors[1], colors[2]);

    double[] normal = new double[3];
    // Front
    normal = ComputationalGeometry.crossProductSpaceNormalized(p4, p1, p2);
    gl.glNormal3d(normal[0], normal[1], normal[2]);
    gl.glTexCoord2f(0.0f, 0.0f);
    gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
    gl.glTexCoord2f(1.0f, 0.0f);
    gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
    gl.glTexCoord2f(1.0f, 1.0f);
    gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
    gl.glTexCoord2f(0.0f, 1.0f);
    gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());

    // Back
    normal = ComputationalGeometry.crossProductSpaceNormalized(p14, p11, p12);
    gl.glNormal3d(normal[0], normal[1], normal[2]);
    gl.glTexCoord2f(0.0f, 0.0f);
    gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
    gl.glTexCoord2f(1.0f, 0.0f);
    gl.glVertex3d(p12.getX(), p12.getY(), p12.getZ());
    gl.glTexCoord2f(1.0f, 1.0f);
    gl.glVertex3d(p13.getX(), p13.getY(), p13.getZ());
    gl.glTexCoord2f(0.0f, 1.0f);
    gl.glVertex3d(p14.getX(), p14.getY(), p14.getZ());

    // Below
    normal = ComputationalGeometry.crossProductSpaceNormalized(p11, p1, p2);
    gl.glNormal3d(normal[0], normal[1], normal[2]);
    gl.glTexCoord2f(0.0f, 0.0f);
    gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
    gl.glTexCoord2f(1.0f, 0.0f);
    gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
    gl.glTexCoord2f(1.0f, 1.0f);
    gl.glVertex3d(p12.getX(), p12.getY(), p12.getZ());
    gl.glTexCoord2f(0.0f, 1.0f);
    gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());

    // Top
    normal = ComputationalGeometry.crossProductSpaceNormalized(p14, p4, p3);
    gl.glNormal3d(normal[0], normal[1], normal[2]);
    gl.glTexCoord2f(0.0f, 0.0f);
    gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
    gl.glTexCoord2f(1.0f, 0.0f);
    gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
    gl.glTexCoord2f(1.0f, 1.0f);
    gl.glVertex3d(p13.getX(), p13.getY(), p13.getZ());
    gl.glTexCoord2f(0.0f, 1.0f);
    gl.glVertex3d(p14.getX(), p14.getY(), p14.getZ());

    // L+
    normal = ComputationalGeometry.crossProductSpaceNormalized(p3, p2, p12);
    gl.glNormal3d(normal[0], normal[1], normal[2]);
    gl.glTexCoord2f(0.0f, 0.0f);
    gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
    gl.glTexCoord2f(1.0f, 0.0f);
    gl.glVertex3d(p12.getX(), p12.getY(), p12.getZ());
    gl.glTexCoord2f(1.0f, 1.0f);
    gl.glVertex3d(p13.getX(), p13.getY(), p13.getZ());
    gl.glTexCoord2f(0.0f, 1.0f);
    gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());

    // L-
    normal = ComputationalGeometry.crossProductSpaceNormalized(p4, p1, p11);
    gl.glNormal3d(normal[0], normal[1], normal[2]);
    gl.glTexCoord2f(0.0f, 0.0f);
    gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
    gl.glTexCoord2f(1.0f, 0.0f);
    gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
    gl.glTexCoord2f(1.0f, 1.0f);
    gl.glVertex3d(p14.getX(), p14.getY(), p14.getZ());
    gl.glTexCoord2f(0.0f, 1.0f);
    gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());

    gl.glEnd();

    gl.glDisable(GL2.GL_LIGHT0); // Enable Default Light
    gl.glDisable(GL2.GL_LIGHTING); // Enable Lighting
    gl.glDisable(GL2.GL_COLOR_MATERIAL);

    colors = new float[3];
    Color.white.getRGBColorComponents(colors);
    gl.glColor3f(colors[0], colors[1], colors[2]);
    gl.glBegin(GL2.GL_LINES);

    gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
    gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());

    gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
    gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());

    gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
    gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());

    gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
    gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());

    gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
    gl.glVertex3d(p12.getX(), p12.getY(), p12.getZ());

    gl.glVertex3d(p12.getX(), p12.getY(), p12.getZ());
    gl.glVertex3d(p13.getX(), p13.getY(), p13.getZ());

    gl.glVertex3d(p13.getX(), p13.getY(), p13.getZ());
    gl.glVertex3d(p14.getX(), p14.getY(), p14.getZ());

    gl.glVertex3d(p14.getX(), p14.getY(), p14.getZ());
    gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());

    gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
    gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());

    gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
    gl.glVertex3d(p12.getX(), p12.getY(), p12.getZ());

    gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
    gl.glVertex3d(p14.getX(), p14.getY(), p14.getZ());

    gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
    gl.glVertex3d(p13.getX(), p13.getY(), p13.getZ());

    gl.glEnd();
    // }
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
   * 
   * @return the verticesList the LinkedList.
   */
  public LinkedList<Vertex> getVerticesList() {
    return verticesList;
  }

  /**
   * Set the LinkedList to verticesList.
   * 
   * @param verticesList the verticesList to set
   */
  public void setVerticesList(LinkedList<Vertex> verticesList) {
    this.verticesList = verticesList;
  }

  /**
   * Return the double[].
   * 
   * @return the normal the double[].
   */
  public double[] getNormal() {
    return normal;
  }

  /**
   * Set the double[] to normal.
   * 
   * @param normal the normal to set
   */
  public void setNormal(double[] normal) {
    this.normal = normal;
  }
  
}