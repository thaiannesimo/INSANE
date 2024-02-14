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
 * @since October 2020, last modified February 2024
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
  
  /** List of particle (the user enters with the particles to be considered) */
  private ArrayList<ArrayList<Double>> particlesList;
  
  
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
   * @param particleMaterial Particle material
   * @param matrixMaterial Matrix material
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

    this.generateGranularStructure();
  }
  
  /**
   * Constructs a granular biphasic material applying the take-and-place algorithm.
   * 
   * @param rveSize RVE (representative volume element) size
   * @param mappingType Mapping type for the generation of the RVE mesh ("Transfinite" or "Random")
   * @param elementSize Element size for the definition of the RVE mesh
   * @param particlesList List containing the x and y coordinates of the particle's center and its radius.
   * @param particleMaterial Particle material
   * @param matrixMaterial Matrix material
   */
  public GranularMaterial(double rveSize, String mappingType, double elementSize, ArrayList<ArrayList<Double>> particlesList,
      Material particleMaterial, Material matrixMaterial) {

    String label = this.getClass().getSimpleName();
    this.setLabel(label);

    // setting the variables
    this.setRveSize(rveSize);
    this.setMappingType(mappingType);
    this.setElementSize(elementSize);
    this.setParticlesList(particlesList);

    this.setParticleMaterial(particleMaterial);
    this.setMatrixMaterial(matrixMaterial);

    this.generateGranularStructure2();
  }
  
  /**
   * This method constructs the granular half-edge data structure and associates each face with its specific material 
   */
  public void generateGranularStructure() {
    
    // constructing the granular data structure
    this.granularDataStructure = MesostructureFactory.generateMesostructure(rveSize, distributionType, mappingType,
        minSieveSize, maxSieveSize, elementSize, fullerExp, particleFraction, distributionFactor, particleType);

    // setting the materials to the faces
    for (Face face : granularDataStructure.getFacesList()) {
      try {
        if ((boolean) face.getValues().get(MesoModelTags.IS_PARTICLE)) {
          face.setValue(MesoModelTags.AGGREGATE, particleMaterial);
        }
      } catch (Exception e) {
        face.setValue(MesoModelTags.MATRIX, matrixMaterial);
      }
    }
  }
  
  /**
   * This method constructs the granular half-edge data structure and associates each face with its specific material.
   * 
   *  Specially created for the case in which the user enters a list of particles.
   */
  public void generateGranularStructure2() {
    
    // constructing the granular data structure based on a list of particles entered by the user
    this.granularDataStructure = MesostructureFactory.generateMesostructure(rveSize, mappingType, elementSize, particlesList);

    // setting the materials to the faces
    for (Face face : granularDataStructure.getFacesList()) {
      try {
        if ((boolean) face.getValues().get(MesoModelTags.IS_PARTICLE)) {
          face.setValue(MesoModelTags.AGGREGATE, particleMaterial);
        }
      } catch (Exception e) {
        face.setValue(MesoModelTags.MATRIX, matrixMaterial);
      }
    }
  }
  
  /**
   * Return the Half-edge Data Structure that stores the planar division of the mesostructure.
   * 
   * @return the Half-edge Data Structure
   */
  public HalfEdgeDataStructure getGranularDataStructure() {
    return granularDataStructure;
  }

  /**
   * Set the Half-edge Data Structure that stores the planar division of the mesostructure.
   * 
   * @param granularDataStructure the Half-edge Data Structure
   */
  public void setGranularDataStructure(HalfEdgeDataStructure granularDataStructure) {
    this.granularDataStructure = granularDataStructure;
  }

  /**
   * Return the RVE size.
   * 
   * @return the RVE size
   */
  public double getRveSize() {
    return rveSize;
  }

  /**
   * Set the RVE size.
   * 
   * @param rveSize The RVE size
   */
  public void setRveSize(double rveSize) {
    this.rveSize = rveSize;
  }

  /**
   * Return the particles distribution type (e.g. continuous or prescribed).
   * 
   * @return The distribution type
   */
  public String getDistributionType() {
    return distributionType;
  }

  /**
   * Set the particles distribution type (e.g. continuous or prescribed).
   * 
   * @param distributionType The distribution type
   */
  public void setDistributionType(String distributionType) {
    this.distributionType = distributionType;
  }

  /**
   * Return the mapping type for the generation of the RVE mesh ("Transfinite" or "Random").
   * 
   * @return The mapping type
   */
  public String getMappingType() {
    return mappingType;
  }

  /**
   * Set the mapping type for the generation of the RVE mesh ("Transfinite" or "Random").
   * 
   * @param mappingType The mapping type
   */
  public void setMappingType(String mappingType) {
    this.mappingType = mappingType;
  }

  /**
   * Return the minimum sieve size for the distribution of the particles.
   * 
   * @return The minimum sieve size
   */
  public double getMinSieveSize() {
    return minSieveSize;
  }

  /**
   * Set the minimum sieve size for the distribution of the particles.
   * 
   * @param minSieveSize The minimum sieve size
   */
  public void setMinSieveSize(double minSieveSize) {
    this.minSieveSize = minSieveSize;
  }

  /**
   * Return the maximum sieve size for the distribution of the particles.
   * 
   * @return The maximum sieve size
   */
  public double getMaxSieveSize() {
    return maxSieveSize;
  }

  /**
   * Set the maximum sieve size for the distribution of the particles.
   *  
   * @param maxSieveSize The maximum sieve size 
   */
  public void setMaxSieveSize(double maxSieveSize) {
    this.maxSieveSize = maxSieveSize;
  }

  /**
   * Return the element size for the definition of the RVE mesh.
   *  
   * @return The element size
   */
  public double getElementSize() {
    return elementSize;
  }

  /**
   * Set the element size for the definition of the RVE mesh
   * 
   * @param elementSize The element size
   */
  public void setElementSize(double elementSize) {
    this.elementSize = elementSize;
  }

  /**
   * Return the <i>n</i> exponent in Fuller equation of gradation.
   * 
   * @return The Fuller exponent
   */
  public double getFullerExp() {
    return fullerExp;
  }

  /**
   * Set the <i>n</i> exponent in Fuller equation of gradation.
   * 
   * @param fullerExp The Fuller exponent
   */
  public void setFullerExp(double fullerExp) {
    this.fullerExp = fullerExp;
  }

  /**
   * Return the volume fraction of particles.
   * 
   * @return The particle fraction
   */
  public double getParticleFraction() {
    return particleFraction;
  }

  /**
   * Set the volume fraction of particles.
   * 
   * @param particleFraction The particle fraction
   */
  public void setParticleFraction(double particleFraction) {
    this.particleFraction = particleFraction;
  }

  /**
   * Return the distribution factor that defines the minimum thickness of the mortar film between two particles.
   * 
   * @return The distribution factor
   */
  public double getDistributionFactor() {
    return distributionFactor;
  }

  /**
   * Set the distribution factor that defines the minimum thickness of the mortar film between two particles.
   * 
   * @param distributionFactor The distribution factor
   */
  public void setDistributionFactor(double distributionFactor) {
    this.distributionFactor = distributionFactor;
  }

  /**
   * Return the particle type (e.g. spherical or irregular/polygonal).
   * 
   * @return The particle type
   */
  public String getParticleType() {
    return particleType;
  }

  /**
   * Set the particle type (e.g. spherical or irregular/polygonal).
   * 
   * @param particleType The particle type
   */
  public void setParticleType(String particleType) {
    this.particleType = particleType;
  }
  
  /**
   * Return the particle material.
   * 
   * @return The particle material
   */
  public Material getParticleMaterial() {
    return particleMaterial;
  }

  /**
   * Set the particle material.
   * 
   * @param particleMaterial The material particle
   */
  public void setParticleMaterial(Material particleMaterial) {
    this.particleMaterial = particleMaterial;
  }

  /**
   * Return the matrix material.
   * 
   * @return The matrix material
   */
  public Material getMatrixMaterial() {
    return matrixMaterial;
  }

  /**
   * Set the matrix material.
   * 
   * @param matrixMaterial The matrix material
   */
  public void setMatrixMaterial(Material matrixMaterial) {
    this.matrixMaterial = matrixMaterial;
  }
  
  /**
   * Return the list of particles.
   * 
   * @return The list of particles.
   */
  public ArrayList<ArrayList<Double>> getParticlesList() {
    return particlesList;
  }

  /**
   * Set the list of particles.
   * 
   * @param particlesList The list of particles specified by the user (xml)
   */
  public void setParticlesList(ArrayList<ArrayList<Double>> particlesList) {
    this.particlesList = particlesList;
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