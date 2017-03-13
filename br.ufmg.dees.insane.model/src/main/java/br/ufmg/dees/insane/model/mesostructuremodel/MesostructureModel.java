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

package br.ufmg.dees.insane.model.mesostructuremodel;

import java.util.ArrayList;

import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.model.modeldatamanager.MesostructureModelDataManager;

/**
 * Model which encapsulates the information of some particle distribution 
 * that represents the mesostructure of a generic granular material.
 * 
 * @author Humberto Monteiro
 *
 */
public class MesostructureModel extends FemModel {

  /** Serial number. */
  private static final long serialVersionUID = 1L;
  
  /** Superior sieve bound. */
  private double maxSieveSize;
  
  /** Inferior sieve bound. */
  private double minSieveSize;
  
  /** Volume fraction of particles. For coarse aggregates in concrete: ~0.4-0.5. */
  private double volumeFraction;
  
  /** Factor which determines the minimum width of matrix around the particles. */
  private double matrixWidthFactor;
  
  /** The exponent of the Fuller's granulometric curve. */
  private double fullerExp;
  
  /** The type of particles used. Ex: SphericalParticle. */
  private String particleType;
  
  /** List of materials of the particles. */
  private ArrayList<String> materials;
  
  /** The data manager. */
  private MesostructureModelDataManager dataManager;
  
  /** A constructor for this class. */
  public MesostructureModel() {
    super();
  }
  
  /**
   * A constructor for this class.
   * 
   * @param maxSieveSize Superior sieve bound.
   * @param minSieveSize Inferior sieve bound.
   * @param volumeFraction Volume fraction of particles.
   * @param gamma Factor which determines the minimum width of matrix around the particles.
   * @param particleType The type of particles used.
   */
  public MesostructureModel(double maxSieveSize, double minSieveSize, double volumeFraction, 
      double gamma, double n, String particleType) {
    super();
    this.setMaxSieveSize(maxSieveSize);
    this.setMinSieveSize(minSieveSize);
    this.setVolumeFraction(volumeFraction);
    this.setMatrixWidthFactor(gamma);
    this.setFullerExp(n);
    this.setParticleType(particleType);
  }
  
  /**
   * (non-Javadoc).
   * 
   * @see br.ufmg.dees.insane.model.femmodel.FemModel#init()
   */
  public void init() {
    super.init();
    dataManager = new MesostructureModelDataManager(this);
    dataManager.init();    
  }

  public double getMaxSieveSize() {
    return maxSieveSize;
  }

  public void setMaxSieveSize(double maxSieveSize) {
    this.maxSieveSize = maxSieveSize;
  }

  public double getMinSieveSize() {
    return minSieveSize;
  }

  public void setMinSieveSize(double minSieveSize) {
    this.minSieveSize = minSieveSize;
  }

  public double getVolumeFraction() {
    return volumeFraction;
  }

  public void setVolumeFraction(double volumeFraction) {
    this.volumeFraction = volumeFraction;
  }

  public double getMatrixWidthFactor() {
    return matrixWidthFactor;
  }

  public void setMatrixWidthFactor(double matrixWidthFactor) {
    this.matrixWidthFactor = matrixWidthFactor;
  }

  public double getFullerExp() {
    return fullerExp;
  }

  public void setFullerExp(double fullerExp) {
    this.fullerExp = fullerExp;
  }

  public String getParticleType() {
    return particleType;
  }

  public void setParticleType(String particleType) {
    this.particleType = particleType;
  }

  public ArrayList<String> getMaterials() {
    return materials;
  }

  public void setMaterials(ArrayList<String> materials) {
    this.materials = materials;
  }

  public MesostructureModelDataManager getDataManager() {
    return dataManager;
  }

  public void setDataManager(MesostructureModelDataManager dataManager) {
    this.dataManager = dataManager;
  }

}
