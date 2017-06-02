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

import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.modeldatamanager.ParticleDataManager;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ArrayList;
import java.util.ListIterator;

/**
 * Model which encapsulates the information of some particle distribution 
 * that represents the mesostructure of a generic granular material and 
 * the numerical method model to handle the particles and solve the problem. 
 * 
 * <p>For this class, the FEM is used to treat the random particle distribution.
 * Three cases are possible:
 * 
 * <p>(1) CONFORM MESH: After a specific routine had generated the particles,
 * another routine re-meshes the inputed model and establish a conform triangular
 * (and random) mesh within the domain. // TODO
 * 
 * <p>(2) NON-CONFORM MESH 1 (MULTI-PHASE ELEMENT APPROACH): On the initial 
 * inputed mesh, the particles geometries are superimposed and to each 
 * integration point a specific material is appointed, depending on where this 
 * point lies (whether it is inside a particle or whether it lies outside the 
 * particles).
 * 
 * <p>(3) NON-CONFORM MESH 2 (PIXEL/VOXEL APPROACH): On the initial inputed 
 * mesh, the particles geometries are superimposed and to each element cut by
 * the particle boundary and inside of it, a routine assigns the properties of
 * the particle.
 * 
 * @author Humberto Monteiro
 * 
 */
public class MesostructureModel extends FemModel {

  /** Serial number. */
  private static final long serialVersionUID = 1L;
  
  /** Distribution type ('Continuous' or 'Prescribed'). */
  private String distributionType;
   
  // Continuous curve parameters
  /** Superior sieve bound. */
  private double maxSieveSize;
  
  /** Inferior sieve bound. */
  private double minSieveSize;
    
  /** The exponent of the Fuller's granulometric curve. */
  private double fullerExp;
 
  // Prescribed curve parameters
  /** Sieves from a granulometric test. */
  private ArrayList<Double> sieves;
  
  /** Passing percentage through each sieve. */
  private ArrayList<Double> passingPercentage;
  
  // Common parameters
  /** Particle's fraction (area or volume fraction of particles).
   * For coarse aggregates in concrete: ~0.4-0.5. 
   */
  private double particleFraction;
  
  /** Factor which determines the minimum width of matrix around the particles. */
  private double distributionFactor;
  
  /** The type of particles used. Ex: SphericalParticle. */
  private String particleType;
  
  /** List of materials of the particles. */
  private ArrayList<String> materials;
  
  /** List of angular and radial deviation parameters for irregular particles. */
  private ArrayList<String> irregularityParameters;
  
  /** The data manager. */
  private ParticleDataManager dataManager;
  
  /** A constructor for this class. */
  public MesostructureModel() {
    super();
  }
  
  /** A constructor for this class. 'Prescribed' granulometric curve.
   * 
   * @param sieves Array of sieve sizes of some granulometric test.
   * @param passPerc Array of passing percentages through each sieve size.
   * @param distFact Factor which determines the minimum width of matrix around the particles.
   * @param partFrac Volume or area fraction of particles.
   * @param particleType The type of particles used.
   * */
  public MesostructureModel(ArrayList<Double> sieves, ArrayList<Double> passPerc, 
      double distFact, double partFrac, String particleType) {
    super();
    this.setSieves(sieves);
    this.setPassingPercentage(passPerc);
    this.setDistributionFactor(distFact);  
    this.setParticleType(particleType);
    this.setParticleFraction(partFrac);
  }
  
  /**
   * A constructor for this class. 'Continuous' granulometric curve. 
   * 
   * @param maxSieveSize Superior sieve bound.
   * @param minSieveSize Inferior sieve bound.
   * @param partFrac Volume or area fraction of particles.
   * @param distFact Factor which determines the minimum width of matrix around the particles.
   * @param n Fuller exponent (optimum: 0.45-0.5)
   * @param particleType The type of particles used.
   */
  public MesostructureModel(double maxSieveSize, double minSieveSize, double partFrac, 
      double distFact, double n, String particleType) {
    super();
    this.setMaxSieveSize(maxSieveSize);
    this.setMinSieveSize(minSieveSize);
    this.setParticleFraction(partFrac);
    this.setDistributionFactor(distFact);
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
    dataManager = new ParticleDataManager(this);
    dataManager.init();
    ArrayList<Particle> particles = dataManager.getParticleList();
    
    // (1) CONFORM MESH: TODO
    
    // (2) NON-CONFORM MESH 1 (MULTI-PHASE ELEMENT APPROACH):
    
    // (3) NON-CONFORM MESH 2 (PIXEL/VOXEL APPROACH): TODO
    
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

  public double getParticleFraction() {
    return particleFraction;
  }

  public void setParticleFraction(double volumeFraction) {
    this.particleFraction = volumeFraction;
  }

  public double getDistributionFactor() {
    return distributionFactor;
  }

  public void setDistributionFactor(double matrixWidthFactor) {
    this.distributionFactor = matrixWidthFactor;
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

  public ParticleDataManager getDataManager() {
    return dataManager;
  }

  public void setDataManager(ParticleDataManager dataManager) {
    this.dataManager = dataManager;
  }

  public ArrayList<Double> getPassingPercentage() {
    return passingPercentage;
  }

  public void setPassingPercentage(ArrayList<Double> passingPercentage) {
    this.passingPercentage = passingPercentage;
  }

  public ArrayList<Double> getSieves() {
    return sieves;
  }

  public void setSieves(ArrayList<Double> sieves) {
    this.sieves = sieves;
  }

  public String getDistributionType() {
    return distributionType;
  }

  public void setDistributionType(String distributionType) {
    this.distributionType = distributionType;
  }

  public ArrayList<String> getIrregularityParameters() {
    return irregularityParameters;
  }

  public void setIrregularityParameters(ArrayList<String> irregularityParameters) {
    this.irregularityParameters = irregularityParameters;
  }

}
