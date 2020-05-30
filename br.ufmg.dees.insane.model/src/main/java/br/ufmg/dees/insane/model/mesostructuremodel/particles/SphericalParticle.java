/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007 Universidade Federal de Minas Gerais Escola de
 * Engenharia Departamento de Engenharia de Estruturas
 * 
 * Author's email : insane@dees.ufmg.br Author's website :
 * http://www.insane.dees.ufmg.br
 * 
 * This program is free software; you can redistribute it and/or modify it under
 * the terms of the GNU General Public License as published by the Free Software
 * Foundation; either version 2 of the License, or any later version.
 * 
 * This program is distributed in the hope that it will be useful, but WITHOUT
 * ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS
 * FOR A PARTICULAR PURPOSE. See the GNU General Public License for more
 * details.
 * 
 * You should have received a copy of the GNU General Public License along with
 * this program; if not, write to the Free Software Foundation, Inc., 59 Temple
 * Place - Suite 330, Boston, MA 02111-1307, USA.
 */

package br.ufmg.dees.insane.model.mesostructuremodel.particles;

import java.util.ArrayList;

import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ArrayList;

/**
 * This class represents a spherical particle.
 * 
 * @author Humberto Monteiro
 *
 */
public class SphericalParticle extends Particle {

  /** The default constructor. */
  public SphericalParticle() {

  }

  /**
   * A constructor method for a spherical particle.
   * 
   * @param radius The characteristic dimension of the particle.
   */
  public SphericalParticle(double radius) {
    this.setCharacteristicDimension(radius);
  }

  /**
   * A constructor method for a spherical particle.
   * 
   * @param position The position of the particle center.
   * @param radius The characteristic dimension of the particle.
   */
  public SphericalParticle(IPoint3d position, double radius) {
    this.setCharacteristicDimension(radius);
    this.setPosition(position);
  }

  /**
   * A constructor method for a spherical particle.
   * 
   * @param circle A circle representing the shape of the particle.
   */
  public SphericalParticle(Circle circle) {
    this.setCharacteristicDimension(circle.getRadius());
    this.setPosition(circle.getCenter());
  }

  /**
   * A constructor method for a spherical particle.
   * 
   * @param position The position of the particle center.
   * @param radius The characteristic dimension of the particle.
   * @param material The particle's material.
   * @param constModel The particle's constitutive model.
   */
  public SphericalParticle(IPoint3d position, double radius, Material material, ConstitutiveModel constModel) {
    this.setCharacteristicDimension(radius);
    this.setPosition(position);
    this.setMaterial(material);
    this.setConstitutiveModel(constModel);
  }

  @Override
  public double getVolume() {
    double volume = 4.0 / 3.0 * Math.PI * Math.pow(this.getCharacteristicDimension(), 3);
    return volume;
  }

  @Override
  public double getArea() {
    double area = Math.PI * Math.pow(this.getCharacteristicDimension(), 2);
    return area;
  }

  @Override
  public Circle getShape() {
  Circle circle = new Circle(this.getPosition(), this.getCharacteristicDimension());
    return circle ;
  }


  @Override
  public ArrayList<IPoint3d> getDiscretizedShape(int numberDiv, boolean needExtraLayer, int controlParameter) {
    // Getting 'numberDiv' points on the particle boundary
    ArrayList<IPoint3d> discretizedShape = ((Circle) this.getShape()).divideCircle(numberDiv);
    // Adding the center point
    discretizedShape.add(this.getPosition());
    // If a extra layer of (internal) points is needed
    if (needExtraLayer) {
      double increment = ((double) controlParameter / (double) numberDiv) * this.getCharacteristicDimension();
      int numLayers = (int) Math.round(this.getCharacteristicDimension() / increment);
      double auxRadius = 0.0;
      // Creating extra layers; the number of points is proportional to 4
      // (1st layer = 4 pts; 2nd layer = 8; etc.)
      for (int i = 0; i < numLayers - 1; i++) {
        auxRadius += increment;
        Circle auxCircle = new Circle(this.getPosition(), auxRadius);
        // ArrayList<IPoint3d> additionalLayer = auxCircle.divideCircle(controlParameter * (i + 1));
        ArrayList<IPoint3d> additionalLayer = auxCircle.divideCircle(4 * (i + 1));
        discretizedShape.addAll(additionalLayer);
      }
    }

    // //test
    // String print = "";
    // for (IPoint3d iPoint3d : discretizedShape) {
    // print += iPoint3d.getX() + ", " + iPoint3d.getY() + ";\n";
    // }
    // print += "];";
    // System.out.println(print);

    return discretizedShape;
  }

}
