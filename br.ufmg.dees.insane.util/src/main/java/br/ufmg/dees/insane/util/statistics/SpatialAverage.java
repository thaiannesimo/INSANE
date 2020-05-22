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

package br.ufmg.dees.insane.util.statistics;

import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.statistics.distributionfunction.DistributionFunction;

import java.util.ArrayList;

/**
 * A class representing a spatial average.
 * 
 * @author Samuel Silva Penna
 * @since October 2010 (12/10/2010)
 */
public class SpatialAverage {

  private IPoint3d origin;
  private ArrayList<IPoint3d> points;
  private ArrayList<Object> values;
  private ArrayList<Object> weight;
  private DistributionFunction distributionFunction;

  /**
   * The constructor of this class..
   */
  public SpatialAverage() {

  }

  /**
   * Returns the vector containing the average values.
   * @return the vector containing the average values.
   */
  public IVector getSpatialAverageVector() {
    IVector average = new IVector(((IVector) values.get(0)).getSize());
    // double volume = 0.0;
    double volume = this.getVolume();
    // BRUNA BEGIN
    if(volume == 0) {
      System.out.println("\n No points to compute average \n");
    }
    // BRUNA END
    for (int i = 0; i < this.points.size(); i++) {
      IPoint3d s = points.get(i);
      IVector v = new IVector((IVector) values.get(i));
      distributionFunction.setOrigin(this.getOrigin());
      double alpha = distributionFunction.getValue(s);
      double w = (Double) this.getWeight().get(i);
      v.scale(alpha * w / volume);
      average.add(v);
      // volume+=alpha*w;
    }
    // average.scale(1.0/volume);

    return average;
  }

  /**
   * Returns the vector containing the average values.
   * @return the vector containing the average values.
   */
  public IMatrix getSpatialAverageMatrix() {
    IMatrix aux = ((IMatrix) values.get(0));
    IMatrix average = new IMatrix(aux.getNumRow(), aux.getNumCol());
    double volume = 0.0;
    for (int i = 0; i < this.points.size(); i++) {
      IPoint3d s = points.get(i);
      IMatrix v = new IMatrix((IMatrix) values.get(i));
      distributionFunction.setOrigin(this.getOrigin());
      double alpha = distributionFunction.getValue(s);
      double w = (Double) this.getWeight().get(i);
      v.scale(alpha * w);
      average.add(v);
      volume += alpha * w;
    }
    average.scale(1.0 / volume);
    return average;
  }

  /**
   * Returns the volume of the spatial distribution.
   * @return the volume of the spatial distribution.
   */
  public double getVolume() {
    double volume = 0.0;
    for (int i = 0; i < this.points.size(); i++) {
      IPoint3d s = points.get(i);
      distributionFunction.setOrigin(this.getOrigin());
      double alpha = distributionFunction.getValue(s);
      double w = (Double) this.getWeight().get(i);
      volume += alpha * w;
    }
    return volume;
  }

  /**
   * Return the IPoint3d.
   * 
   * @return the origin the IPoint3d.
   */
  public IPoint3d getOrigin() {
    return origin;
  }

  /**
   * Set the IPoint3d to origin.
   * 
   * @param origin
   *          the origin to set
   */
  public void setOrigin(IPoint3d origin) {
    this.origin = origin;
  }

  /**
   * Return the Alpha.
   * 
   * @return the distributionFunction the Alpha.
   */
  public DistributionFunction getDistributionFunction() {
    return distributionFunction;
  }

  /**
   * Set the Alpha to distributionFunction.
   * 
   * @param distributionFunction
   *          the distributionFunction to set
   */
  public void setDistributionFunction(DistributionFunction distributionFunction) {
    this.distributionFunction = distributionFunction;
  }

  /**
   * Return the points.
   * @return the points
   */
  public ArrayList<IPoint3d> getPoints() {
    return points;
  }

  /**
   * Sets the points.
   * @param points the points to set
   */
  public void setPoints(ArrayList<IPoint3d> points) {
    this.points = points;
  }

  /**
   * Returns the values.
   * @return the values
   */
  public ArrayList<Object> getValues() {
    return values;
  }

  /**
   * Sets the values.
   * @param values the values to set
   */
  public void setValues(ArrayList<Object> values) {
    this.values = values;
  }

  /**
   * Returns the weight.
   * @return the weight
   */
  public ArrayList<Object> getWeight() {
    return weight;
  }

  /**
   * Sets the weight.
   * @param weight the weight to set
   */
  public void setWeight(ArrayList<Object> weight) {
    this.weight = weight;
  }

}
