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

package br.ufmg.dees.insane.commons.view.jogl;

import java.awt.Point;

/**
 * This class represents a spherical domain.
 * 
 * @author Samuel Silva Penna
 * @since October 2008.
 * 
 *        Adapted from: Created by IntelliJ IDEA. User: pepijn Date: Aug 7, 2005
 *        Time: 6:01:31 PM To change this template use File | Settings | File
 *        Templates.
 */
public class ArcBall {

  private static final float EPSILON = 1.0e-5f;

  private Vector3f stVec; // Saved click vector
  private Vector3f enVec; // Saved drag vector
  private float adjustWidth; // Mouse bounds width
  private float adjustHeight; // Mouse bounds height

  /**
   * The constructor of this class.
   * 
   * @param newWidth width.
   * @param newHeight heigth.
   */
  public ArcBall(float newWidth, float newHeight) {
    stVec = new Vector3f();
    enVec = new Vector3f();
    setBounds(newWidth, newHeight);
  }

  /**
   * Map a point in a sphere domain.
   * 
   * @param point the point.
   * @param vector the vector.
   */
  public void mapToSphere(Point point, Vector3f vector) {
    // Copy paramter into temp point
    Point2f tempPoint = new Point2f(point.x, point.y);

    // Adjust point coords and scale down to range of [-1 ... 1]
    tempPoint.setX((tempPoint.getX() * this.adjustWidth) - 1.0f);
    tempPoint.setY(1.0f - (tempPoint.getY() * this.adjustHeight));

    // Compute the square of the length of the vector to the point from the
    // center
    float length = (tempPoint.getX() * tempPoint.getX()) + (tempPoint.getY() * tempPoint.getY());

    // If the point is mapped outside of the sphere... (length > radius squared)
    if (length > 1.0f) {
      // Compute a normalizing factor (radius / sqrt(length))
      float norm = (float) (1.0 / Math.sqrt(length));

      // Return the "normalized" vector, a point on the sphere
      vector.setX(tempPoint.getX() * norm);
      vector.setY(tempPoint.getY() * norm);
      vector.setZ(0.0f);
    } else { // Else it's on the inside
      // Return a vector to a point mapped inside the sphere sqrt(radius squared
      // - length)
      vector.setX(tempPoint.getX());
      vector.setY(tempPoint.getY());
      vector.setZ((float) Math.sqrt(1.0f - length));
    }

  }

  /**
   * setBounds.
   * @param newWidth width.
   * @param newHeight height.
   */
  public void setBounds(float newWidth, float newHeight) {
    assert ((newWidth > 1.0f) && (newHeight > 1.0f));

    // Set adjustment factor for width/height
    adjustWidth = 1.0f / ((newWidth - 1.0f) * 0.5f);
    adjustHeight = 1.0f / ((newHeight - 1.0f) * 0.5f);
  }

  // Mouse down
  /**
   * click.
   * @param newPt new point.
   */
  public void click(Point newPt) {
    mapToSphere(newPt, this.stVec);

  }

  // Mouse drag, calculate rotation
  /**
   * drag.
   * @param newPt new point.
   * @param newRot new rotation.
   */
  public void drag(Point newPt, Quat4f newRot) {
    // Map the point to the sphere
    this.mapToSphere(newPt, enVec);

    // Return the quaternion equivalent to the rotation
    if (newRot != null) {
      Vector3f perp = new Vector3f();

      // Compute the vector perpendicular to the begin and end vectors
      Vector3f.cross(perp, stVec, enVec);

      // Compute the length of the perpendicular vector
      if (perp.length() > EPSILON) { // if its non-zero
        // We're ok, so return the perpendicular vector as the transform after
        // all
        newRot.setX(perp.getX());
        newRot.setY(perp.getY());
        newRot.setZ(perp.getZ());
        // In the quaternion values, w is cosine (theta / 2), where theta is
        // rotation angle
        newRot.setW(Vector3f.dot(stVec, enVec));
      } else { // if its zero
        // The begin and end vectors coincide, so return an identity transform
        newRot.setX(0.0f);
        newRot.setY(0.0f);
        newRot.setZ(0.0f);
        newRot.setW(0.0f);

      }
    }
  }

}
