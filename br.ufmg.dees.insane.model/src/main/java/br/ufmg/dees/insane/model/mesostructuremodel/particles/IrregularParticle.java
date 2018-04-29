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

import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.IPolygon;

import java.util.ArrayList;

/**
 * This class represents an irregular particle.
 * 
 * @author Humberto Monteiro
 *
 */
public class IrregularParticle extends Particle {
  
  /** The particle shape (format). */
  private IPolygon shape;
  
  /** The default constructor. */
  public IrregularParticle() {

  }
  
  /**
   * A constructor method for a irregular particle.
   * 
   * @param meanWidth The characteristic dimension of the particle (a width).
   */
  public IrregularParticle(double meanWidth) {
    this.setCharacteristicDimension(meanWidth);
  }
  
  /**
   * A constructor method for a irregular particle.
   * 
   * @param polygon A polygon representing the shape of the particle.
   */
  public IrregularParticle(IPolygon polygon) {
    this.setShape(polygon);
  }
  
  /**
   * A constructor method for a irregular particle.
   * 
   * @param points A set of polygon points representing the shape of the particle.
   */
  public IrregularParticle(ArrayList<IPoint3d> points) {
    IPolygon polygon = new IPolygon(points);
    this.setShape(polygon);
  }

  /**
   * A constructor method for a irregular particle.
   * 
   * @param position The position of the particle center.
   * @param meanWidth The characteristic dimension of the particle.
   */
  public IrregularParticle(IPoint3d position, double meanWidth) {
    this.setCharacteristicDimension(meanWidth);
    this.setPosition(position);
  }
  
  /**
   * A constructor method for a irregular particle.
   * 
   * @param position The position of the particle center.
   * @param points A set of polygon points representing the shape of the particle.
   * @param meanWidth The characteristic dimension of the particle.
   */
  public IrregularParticle(IPoint3d position, ArrayList<IPoint3d> points, 
      double meanWidth) {
    this.setCharacteristicDimension(meanWidth);
    this.setPosition(position);
    IPolygon polygon = new IPolygon(points);
    this.setShape(polygon);
  }


  /**
   * A constructor method for a spherical particle.
   * 
   * @param position The position of the particle center.
   * @param meanWidth The characteristic dimension of the particle.
   * @param material The particle's material.
   * @param constModel The particle's constitutive model.
   */
  public IrregularParticle(IPoint3d position, double meanWidth, Material material, 
      ConstitutiveModel constModel) {
    this.setCharacteristicDimension(meanWidth);
    this.setPosition(position);
    this.setMaterial(material);
    this.setConstitutiveModel(constModel);
  }

  @Override
  public double getVolume() {
    // TODO Auto-generated method stub
    return 0;
  }

  @Override
  public double getArea() {
    return this.shape.getArea();
  }
  
  @Override
  public Object getShape() {
    return (IPolygon) this.shape;
  }
  
  /**
   * Sets a polygon to the shape of this particle.
   * 
   * @param polygon A polygon representing the particle format.
   */
  public void setShape(IPolygon polygon) {
    this.shape = polygon;
  }
  
 /**
  * Returns the points that discribe the polygon vertex/ corners. 
  * NOTE: This methos isn´t dividing yet.
  * @author Marcella
  */
  @Override
  public ArrayList<IPoint3d> getDiscretizedShape(int div) {
    return ((IPolygon) this.getShape()).getPointsList();
  }

  @Override
  public ArrayList<IPoint3d> getDiscretizedShape(int numberDiv) {
    ArrayList<IPoint3d> discretizedShape = ((IPolygon) this.shape).getPointsList();
    discretizedShape.add(this.getPosition());
    return ((IPolygon) this.shape).getPointsList();
  }

}
