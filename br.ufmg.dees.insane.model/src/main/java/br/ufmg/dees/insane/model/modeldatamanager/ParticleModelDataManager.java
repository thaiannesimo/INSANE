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

package br.ufmg.dees.insane.model.modeldatamanager;

import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.particlemodel.Particle;
import br.ufmg.dees.insane.model.particlemodel.ParticleModel;
import br.ufmg.dees.insane.model.particlemodel.Sieves;
import br.ufmg.dees.insane.model.particlemodel.SphericalParticle;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * This class represents a data manager for random particle distributions. The
 * class uses a stochastic heuristic algorithm (take-and-place algorithm) to
 * create and position particles inside a domain, one-by-one.
 * 
 * @author Humberto Monteiro
 *
 */
public class ParticleModelDataManager extends ModelDataManager {

  /** A list of placed particles. */
  private ArrayList<Particle> particleList;
  
  /** The default constructor. */
  public ParticleModelDataManager() {
    
  }
  
  /** A constructor for the particle data manager. */
  public ParticleModelDataManager(ParticleModel model) {
    this.setModel(model);
  }

  @Override
  public void init() {
    // TODO Auto-generated method stub

  }
  
  //public void takeAndPlace(double )
  


  /**
   * Returns the passing percentage of particles through a sieve size. The
   * computation is based on a Fuller's type granulometric curve.
   * 
   * @param currentSieveSize The size of the current sieve.
   * @param maxSieveSize The maximum sieve size of the particle distribution.
   * @param minSieveSize The minimum sieve size of the particle distribution.
   * @param n The exponent of the granulometric formula. (0.45 < n < 0.70 see
   *          Wriggers e Moftah (2006)).
   */
  public double getPassingPercentage(double currentSieveSize, double maxSieveSize, 
      double minSieveSize, double n) {
    double p;
//    List<Sieves> list = Arrays.asList(Sieves.values());
    p = 100 * Math.pow((currentSieveSize - minSieveSize) / (maxSieveSize - minSieveSize), n);
    return p;
  }
  
  /**
   * Creates a particle with some prescribed properties.
   * 
   * @param type The particle's type (geometry).
   * @param characteristicDimension The characteristic dimension of the particle.
   * @param position The position of the particle center.
   * @param material The material of the particle.
   * @param constModel The constitutive model of the particle.
   */
  public Particle createParticle(String type, IPoint3d position, double characteristicDimension, 
      Material material, ConstitutiveModel constModel) {
    Particle particle = null;
    if (type.equals(SphericalParticle.class.getSimpleName())) {
      particle = new SphericalParticle(position, characteristicDimension, material, constModel);      
    }
    return particle;
  }

}
