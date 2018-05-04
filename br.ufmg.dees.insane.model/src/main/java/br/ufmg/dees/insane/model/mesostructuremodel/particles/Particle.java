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

package br.ufmg.dees.insane.model.mesostructuremodel.particles;

import java.util.ArrayList;

import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ArrayList;

/**
 * This class represents a generic particle. Basically, a particle is composed
 * by its position, a characteristic dimension, its shape (format) and some 
 * other properties (related to its constitution).
 * 
 * <p>The particle is particularly useful to generate mesostructures of granular 
 * materials in which two phases are distinguished (heterogeneity and matrix), 
 * like concrete (coarse aggregate + cementitious matrix).
 * 
 * @author Humberto Monteiro
 * 
 */
public abstract class Particle {

  /** The particle label (number). */
  private int label;
  
  /** The characteristic dimension of the particle. Ex: radius. */
  private double characteristicDimension;

  /** The position of the particle center. */
  private IPoint3d position;
  
  /** The particle's material. */
  private Material material; // desnecessario; rever
  
  /** The particle's constitutive model. */
  private ConstitutiveModel constitutiveModel; // desnecessario; rever

  /**
   * Returns the particle label.
   * 
   * @return label The particle label (number)
   */
  public int getLabel() {
    return label;
  }

  /**
   * Sets the particle label.
   * 
   * @param label The particle label (number)
   */
  public void setLabel(int label) {
    this.label = label;
  }

  /**
   * Returns the characteristic dimension of the particle.
   * 
   * @return characteristicDimension The characteristic dimension.
   */
  public double getCharacteristicDimension() {
    return characteristicDimension;
  }

  /**
   * Sets the characteristic dimension of the particle.
   * 
   * @param characteristicDimension The characteristic dimension.
   */
  public void setCharacteristicDimension(double characteristicDimension) {
    this.characteristicDimension = characteristicDimension;
  }

  /**
   * Returns the position of the particle center.
   * 
   * @return position The position of the particle.
   */
  public IPoint3d getPosition() {
    return position;
  }

  /**
   * Sets the position of the particle center.
   * 
   * @param position The position of the particle.
   */
  public void setPosition(IPoint3d position) {
    this.position = position;
  }
  
  /**
   * Returns the shape of this particle (Circle, Polygon, etc.).
   * 
   * @return The shape (format) of the particle.
   */
  public abstract Object getShape();

  /**
   * Returns the volume of the particle center.
   * 
   * @return volume The volume of the particle.
   */
  public abstract double getVolume();

  /**
   * Returns the area of the particle center.
   * 
   * @return area The area of the particle.
   */
  public abstract double getArea();

  /**
   * Returns the material of the particle.
   * 
   * @return material The material of the particle.
   */
  public Material getMaterial() {
    return material;
  }

  /**
   * Sets the material of the particle.
   * 
   * @param material The material of the particle.
   */
  public void setMaterial(Material material) {
    this.material = material;
  }

  /**
   * Returns the constitutive model of the particle.
   * 
   * @return constitutiveModel The constitutive model of the particle.
   */
  public ConstitutiveModel getConstitutiveModel() {
    return constitutiveModel;
  }

  /**
   * Sets the constitutive model of the particle.
   * 
   * @param constitutiveModel The constitutive model of the particle.
   */
  public void setConstitutiveModel(ConstitutiveModel constitutiveModel) {
    this.constitutiveModel = constitutiveModel;
  }
  
<<<<<<< HEAD
  //public abstract ArrayList<IPoint3d> getDiscretizedShape(int numberDiv);
=======
  /**
   * Returns the discretized shape of this particle, i.e., a list containing a set of points
   * on the boundary of the particle, its center, and if needed (and if it applies), 
   * a additional layer of points inside the particle.
   * 
   * @param numberDiv The number of divisions of the boundary.
   * @param needExtraLayer A boolean which indicates whether the particle needs a extra layer o 
   *        discrete points inside the particle or just points on the boundary.
   * @param controlParameter A control parameter calculate the number of extra layers.
   * @return A list with the points described above.
   */
  public abstract ArrayList<IPoint3d> getDiscretizedShape(int numberDiv, boolean needExtraLayer, int controlParameter);
>>>>>>> branch 'Humberto' of https://git.insane.dees.ufmg.br/insane/insane.git

  /**
   * @param div number of points on the boundary of the particle.
   * @author Marcella
   */
  public abstract ArrayList<IPoint3d> getDiscretizedShape(int div);
}
