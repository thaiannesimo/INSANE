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

package br.ufmg.dees.insane.util.geometricproperties;

import java.util.ArrayList;
import java.util.ListIterator;

/**
 * A class representing DomainDiscretizedGeometricProperties.
 * 
 * @author Marcos Fonseca, Roque Pitangueira, Jamile Fuina
 * @since 22/11/2006
 */
public class DomainDiscretizedGeometricProperties implements GeometricProperties {

  private ArrayList<IGeometricPoint> geomPoints;

  /**
   * Constructor.
   */
  public DomainDiscretizedGeometricProperties() {

  }

  /**
   * Constructor.
   * 
   * @param a
   *          geometric point list
   */
  public DomainDiscretizedGeometricProperties(ArrayList<IGeometricPoint> a) {
    this.setGeomPoints(a);
  }

  /**
   * @return Returns the geomPoints.
   */
  public ArrayList<IGeometricPoint> getGeomPointsList() {
    return geomPoints;
  }

  /**
   * @param geomPoints
   *          The geomPoints to set.
   */
  public void setGeomPoints(ArrayList<IGeometricPoint> geomPoints) {
    this.geomPoints = geomPoints;
  }

  /**
   * Returns number of geometric points.
   * 
   * @return number of geometric points
   */
  public int getNumberOfGeometricPoints() {
    return (geomPoints.size());
  }

  /**
   * Returns geometric point.
   * 
   * @param y
   *          y coord
   * @param z
   *          z coord
   * @return geometric point
   */
  public IGeometricPoint getGeometricPoint(double y, double z) {
    IGeometricPoint g;
    ListIterator<IGeometricPoint> gs = this.geomPoints.listIterator();
    while (gs.hasNext()) {
      g = gs.next();
      if (g.getPoint().getY() == y && g.getPoint().getZ() == z && g.getPoint().getX() == 0) {
        return (g);
      }
    }
    return (null);
  }

  /**
   * Returns geometric point.
   * 
   * @param x
   *          x coord
   * @param y
   *          y coord
   * @param z
   *          z coord
   * @return geometric point
   */
  public IGeometricPoint getGeometricPoint(double x, double y, double z) {
    IGeometricPoint g;
    ListIterator<IGeometricPoint> gs = this.geomPoints.listIterator();
    while (gs.hasNext()) {
      g = gs.next();
      if (g.getPoint().getX() == x && g.getPoint().getY() == y && g.getPoint().getZ() == z) {
        return (g);
      }
    }
    return (null);
  }

  /**
   * Adds a geometric point.
   * 
   * @param a
   *          a geometric point
   */
  public void add(IGeometricPoint a) {
    geomPoints.add(a);
  }

  /**
   * Removes a geometric point.
   * 
   * @param a
   *          a geometric point
   */
  public void remove(IGeometricPoint a) {
    geomPoints.remove(a);
  }

  /** {@inheritDoc} */

  public double getArea() {
    IGeometricPoint g;
    double volume = 0.0;
    ListIterator<IGeometricPoint> gs = this.geomPoints.listIterator();
    while (gs.hasNext()) {
      g = gs.next();
      volume += g.getVolume().getDy() * g.getVolume().getDz();
    }
    return volume;
  }

  /** {@inheritDoc} */

  public double getInertiaY() {
    IGeometricPoint g;
    double inertiaY = 0.0;
    ListIterator<IGeometricPoint> gs = this.geomPoints.listIterator();
    while (gs.hasNext()) {
      g = gs.next();
      inertiaY += g.getVolume().getDy() * g.getVolume().getDz() * g.getVolume().getDz() * g.getVolume().getDz() / 12.0
          + g.getVolume().volume() * g.getPoint().getZ() * g.getPoint().getZ();
    }
    return (inertiaY);
  }

  /** {@inheritDoc} */

  public double getInertiaZ() {
    IGeometricPoint g;
    double inertiaZ = 0.0;
    ListIterator<IGeometricPoint> gs = this.geomPoints.listIterator();
    while (gs.hasNext()) {
      g = gs.next();
      inertiaZ += g.getVolume().getDz() * g.getVolume().getDy() * g.getVolume().getDy() * g.getVolume().getDy() / 12.0
          + g.getVolume().volume() * g.getPoint().getY() * g.getPoint().getY();
    }
    return (inertiaZ);
  }

  /** {@inheritDoc} */

  public double getInertiaX() {
    double inertiaPolar = 0.0;
    inertiaPolar = this.getInertiaY() + this.getInertiaZ();
    return (inertiaPolar);
  }

  /** {@inheritDoc} */

  public double getThickness() {
    IGeometricPoint g;
    double thickness = 0.0;
    ListIterator<IGeometricPoint> gs = this.geomPoints.listIterator();
    while (gs.hasNext()) {
      g = gs.next();
      thickness += g.getVolume().getDz();
    }
    return thickness;
  }

  /** {@inheritDoc} */

  public double getFormFactorY() {
    // TODO Auto-generated method stub
    return 1;
  }

  /** {@inheritDoc} */

  public double getFormFactorZ() {
    // TODO Auto-generated method stub
    return 1;
  }

}
