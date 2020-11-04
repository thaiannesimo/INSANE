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

package br.ufmg.dees.insane.materialmedia.material;

import java.util.ArrayList;
import java.util.HashMap;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.model.mesh.mesostructure.MesoModelTags;
import br.ufmg.dees.insane.model.mesh.mesostructure.MesostructureFactory;

/**
 * A class representing a heterogeneous biphasic material.
 * @author Pamela Nogueira
 * @since October, 2020
 */
public class GranularMaterial extends Material {

  private static final long serialVersionUID = 1L;
  
  /**Halfedge data structure that stores the RVE's discretization for a granular material. */
  private HalfEdgeDataStructure granularDataStructure;
  
  /** RVE (representative volume element) size. */
  private double rveSize;
  
  /** Particles distribution type (e.g. continuous or prescribed). */
  private String distributionType;
  
  /** Mapping type for the generation of the RVE mesh ("Transfinite" or "Random"). */
  private String mappingType;
  
  /** Minimum sieve size for the distribution of the particles. */
  private double minSieveSize;
  
  /** Maximum sieve size for the distribution of the particles. */
  private double maxSieveSize;
  
  /** Element size for the definition of the RVE mesh. */
  private double elementSize;
  
  /** <i>n</i> exponent in Fuller equation of gradation. */
  private double fullerExp;
  
  /**  Volume fraction of particles. */
  private double particleFraction;
  
  /** Defines the minimum thickness of the mortar film between two particles. */
  private double distributionFactor;
  
  /** Particle type (e.g. spherical or irregular/polygonal). */
  private String particleType;
  
  /** Particle material. */
  private Material particleMaterial;
  
  /** Matrix material. */
  private Material matrixMaterial;
  
  
  /**
   * Constructs a granular biphasic material.
   */
  public GranularMaterial() {
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(1));
  }
  
  /**
   * Constructs a granular biphasic material applying the take-and-place algorithm.
   * 
   * @param rveSize RVE (representative volume element) size
   * @param distributionType Particles distribution type (e.g. continuous or prescribed)
   * @param mappingType Mapping type for the generation of the RVE mesh ("Transfinite" or "Random")
   * @param minSieveSize Minimum sieve size for the distribution of the particles
   * @param maxSieveSize Maximum sieve size for the distribution of the particles
   * @param elementSize Element size for the definition of the RVE mesh
   * @param fullerExp <i>n</i> exponent in Fuller equation of gradation
   * @param particleFraction Volume fraction of particles
   * @param distributionFactor Defines the minimum thickness of the mortar film between two particles
   * @param particleType Particle type (e.g. spherical or irregular/polygonal)
   */
  public GranularMaterial(double rveSize, String distributionType, String mappingType, double minSieveSize,
      double maxSieveSize, double elementSize, double fullerExp, double particleFraction, double distributionFactor,
      String particleType, Material particleMaterial, Material matrixMaterial) {

    String label = this.getClass().getSimpleName();
    this.setLabel(label);

    // setting the variables
    this.setRveSize(rveSize);
    this.setDistributionType(distributionType);
    this.setMappingType(mappingType);
    this.setMinSieveSize(minSieveSize);
    this.setMaxSieveSize(maxSieveSize);
    this.setElementSize(elementSize);
    this.setFullerExp(fullerExp);
    this.setParticleFraction(particleFraction);
    this.setDistributionFactor(distributionFactor);
    this.setParticleType(particleType);

    this.setParticleMaterial(particleMaterial);
    this.setMatrixMaterial(matrixMaterial);

    // constructing the granular data structure
    this.granularDataStructure = MesostructureFactory.generateMesostructure(rveSize, distributionType, mappingType,
        minSieveSize, maxSieveSize, elementSize, fullerExp, particleFraction, distributionFactor, particleType);
    
    // setting the materials to the faces
    for (Face face : granularDataStructure.getFacesList()) {
      if ((boolean) face.getValues().get(MesoModelTags.IS_PARTICLE)) {
        face.setValue(MesoModelTags.AGGREGATE, particleMaterial);
      } else {
        face.setValue(MesoModelTags.MATRIX, matrixMaterial);
      }
    }
  }

  public HalfEdgeDataStructure getGranularDataStructure() {
    return granularDataStructure;
  }

  public void setGranularDataStructure(HalfEdgeDataStructure granularDataStructure) {
    this.granularDataStructure = granularDataStructure;
  }

  public double getRveSize() {
    return rveSize;
  }

  public void setRveSize(double rveSize) {
    this.rveSize = rveSize;
  }

  public String getDistributionType() {
    return distributionType;
  }

  public void setDistributionType(String distributionType) {
    this.distributionType = distributionType;
  }

  public String getMappingType() {
    return mappingType;
  }

  public void setMappingType(String mappingType) {
    this.mappingType = mappingType;
  }

  public double getMinSieveSize() {
    return minSieveSize;
  }

  public void setMinSieveSize(double minSieveSize) {
    this.minSieveSize = minSieveSize;
  }

  public double getMaxSieveSize() {
    return maxSieveSize;
  }

  public void setMaxSieveSize(double maxSieveSize) {
    this.maxSieveSize = maxSieveSize;
  }

  public double getElementSize() {
    return elementSize;
  }

  public void setElementSize(double elementSize) {
    this.elementSize = elementSize;
  }

  public double getFullerExp() {
    return fullerExp;
  }

  public void setFullerExp(double fullerExp) {
    this.fullerExp = fullerExp;
  }

  public double getParticleFraction() {
    return particleFraction;
  }

  public void setParticleFraction(double particleFraction) {
    this.particleFraction = particleFraction;
  }

  public double getDistributionFactor() {
    return distributionFactor;
  }

  public void setDistributionFactor(double distributionFactor) {
    this.distributionFactor = distributionFactor;
  }

  public String getParticleType() {
    return particleType;
  }

  public void setParticleType(String particleType) {
    this.particleType = particleType;
  }
  
  public Material getParticleMaterial() {
    return particleMaterial;
  }

  public void setParticleMaterial(Material particleMaterial) {
    this.particleMaterial = particleMaterial;
  }

  public Material getMatrixMaterial() {
    return matrixMaterial;
  }

  public void setMatrixMaterial(Material matrixMaterial) {
    this.matrixMaterial = matrixMaterial;
  }

  @Override
  public ArrayList<ConstitutiveModel> getConstitutiveModels() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public boolean isCombinable(ConstitutiveModel constModel, AnalysisModel am) {
    // TODO Auto-generated method stub
    return false;
  }

  



}