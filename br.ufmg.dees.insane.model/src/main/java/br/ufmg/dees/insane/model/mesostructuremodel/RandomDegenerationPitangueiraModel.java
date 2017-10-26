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

import java.sql.Array;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Random;

import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.RandomDegeneration;
import br.ufmg.dees.insane.materialmedia.material.LinearElasticIsotropic;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.mesostructuremodel.setuper.Setupable;
import br.ufmg.dees.insane.model.modeldatamanager.ModelDataManager;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * This model comprises a FemModel containing degenerations (integration points) with 
 * material properties randomly chose from a list of materials. It seeks to represent 
 * mesoscale material heterogeneity through a random assignment of material properties
 * within the set of integration points of the mesh,respecting a prescribed mixture 
 * proportion. Besides that, it combines local (constitutive) and global (structural/mixture) 
 * properties by using a interpolation function based on the so-called 
 * Heterogeneity Index (Indice de Heterogeneidade - IH).
 * This model was developed by Pitangueira (1998).
 *  
 * <p>Reference:
 * 
 * <p>Pitangueira, R. L. S. Mecanica computacional do concreto com inclusao dos
 * efeitos de tamanho e heterogeneidade. PUC-RJ. 1998. 
 * 
 * @author Humberto Monteiro
 *
 */
public class RandomDegenerationPitangueiraModel extends FemModel implements Setupable {

  private static final long serialVersionUID = 1L;
  
  /** The mixture proportion of the phases */
  private ArrayList<String> mixtureProportion;
  
  /** An array which identifies the materials of the phases and mixture
   * [matrix aggregate interface mixture]  */
  private ArrayList<String> materialLabels;
  
  private ArrayList<String> degenerationLabels;
  
  /** The basic cell size (prescribed parameter) */
  private double basicCellSize;
  
  /** The heterogeneity index */
  private double ih; 
  
  /** Global variable to performe the combination of material properties */
  private Material mixtureMaterial;

  @Override
  public void setUp(Model numericalModel, ModelDataManager dataManager, 
      String numericalTreatType) {
    
    ArrayList<Degeneration> dgnSampleSpace = computeDegenerationsSampleSpace();
    int[] phasesSampleSizes = computePhasesSampleSizes(dgnSampleSpace);
    Random random =  new Random();
   
//    Collections.shuffle(dgnSampleSpace);
//    
//    ArrayList<Degeneration> matrixDgns = (ArrayList<Degeneration>) dgnSampleSpace
//        .subList(0, phasesSampleSizes[0]);
//    ArrayList<Degeneration> aggregDgns = (ArrayList<Degeneration>) dgnSampleSpace
//        .subList(matrixDgns.size(), matrixDgns.size() + phasesSampleSizes[1]);
//    ArrayList<Degeneration> interfDgns = (ArrayList<Degeneration>) dgnSampleSpace
//        .subList(aggregDgns.size(), aggregDgns.size() + phasesSampleSizes[2]);
        

    for (int i = 0; i < phasesSampleSizes[0]; i++) {
      Degeneration dgn = dgnSampleSpace.get(random.nextInt(dgnSampleSpace.size()));
      dgn.setPhaseOfThisDgn(MesoModelConstants.MATRIX);
      dgnSampleSpace.remove(dgn);
    }
    
    for (int i = 0; i < phasesSampleSizes[1]; i++) {
      Degeneration dgn = dgnSampleSpace.get(random.nextInt(dgnSampleSpace.size()));
      dgn.setPhaseOfThisDgn(MesoModelConstants.AGGREGATE);
      dgnSampleSpace.remove(dgn);
    }
    
    for (int i = 0; i < phasesSampleSizes[2]; i++) {
      Degeneration dgn = dgnSampleSpace.get(random.nextInt(dgnSampleSpace.size()));
      dgn.setPhaseOfThisDgn(MesoModelConstants.INTERFACE);
      dgnSampleSpace.remove(dgn);
    }
 
    
    for (Element element : this.getElementsList()) {
      for (Degeneration dgn : element.getDegenerations()) {
        
     
        
      }


      
    }
    
  }
  
  // Provavelmente, sera necessario fazer um condicional para cada um dos tipos de materiais
  public void combineMaterialProperties(Degeneration dgn) {
    
    /* Checking the material nature and then performing the combination using IH
     * Edgn = IH * EmatPhaseI + (1 - IH) * EmatMixture
     */
    if (dgn.getMaterial() instanceof LinearElasticIsotropic) {
      dgn.getMaterial().setMaterialValues(Material.ELASTICITY, 
          (ih * dgn.getMaterial().getMaterialValues(Material.ELASTICITY)
              + (1 - ih) * mixtureMaterial.getMaterialValues(Material.ELASTICITY)));
      
      dgn.getMaterial().setMaterialValues(Material.SHEAR_MODULUS, 
          (ih * dgn.getMaterial().getMaterialValues(Material.SHEAR_MODULUS)
              + (1 - ih) * mixtureMaterial.getMaterialValues(Material.SHEAR_MODULUS)));
      
      dgn.getMaterial().setMaterialValues(Material.THERMAL_COEFF, 
          (ih * dgn.getMaterial().getMaterialValues(Material.THERMAL_COEFF)
              + (1 - ih) * mixtureMaterial.getMaterialValues(Material.THERMAL_COEFF)));
      
      dgn.getMaterial().setMaterialValues(Material.SHEAR_FACTOR, 
          (ih * dgn.getMaterial().getMaterialValues(Material.SHEAR_FACTOR)
              + (1 - ih) * mixtureMaterial.getMaterialValues(Material.SHEAR_FACTOR)));
      
      dgn.getMaterial().setMaterialValues(Material.DENSITY, 
          (ih * dgn.getMaterial().getMaterialValues(Material.DENSITY)
              + (1 - ih) * mixtureMaterial.getMaterialValues(Material.DENSITY)));   
    }
  
    
  }
  
  public int[] computePhasesSampleSizes(ArrayList<Degeneration> dgnSampleSpace) {
    int[] phasesSampleSizes = new int[3];
    int inter = (int) Math.round(Double.parseDouble(mixtureProportion.get(2)) 
        * dgnSampleSpace.size() / 100);
    int aggreg = (int) Math.round(Double.parseDouble(mixtureProportion.get(1)) 
        * dgnSampleSpace.size() / 100);
    int matrix = dgnSampleSpace.size() - inter - aggreg;
    phasesSampleSizes[0] = matrix;
    phasesSampleSizes[1] = aggreg;
    phasesSampleSizes[2] = inter;
    
    return phasesSampleSizes;
  }
    
  public ArrayList<Degeneration> computeDegenerationsSampleSpace() {
    ArrayList<Degeneration> sampleSpace = new ArrayList<Degeneration>();
    for (Element elm : this.getElementsList()) {
      sampleSpace.addAll(elm.getDegenerations());
//      for (Degeneration dgn : elm.getDegenerations()) {
//        sampleSpace.add(dgn);
//      }
    }
    return sampleSpace;
  }
  
  public void computeHeteroneneityIndex(Element element) {
    this.setIh(basicCellSize / getDegenerationVolume(element));
  }
  
  public double getDegenerationVolume(Element element) {  
    double elmVolume = element.getVolume();
    double dgnVolume = elmVolume / element.getDegenerations().size();
    
    return dgnVolume;
  }
  
  public void setMixtureMaterial() {
    this.mixtureMaterial = this.getMaterialsList().get(this.getMaterialsList().size() - 1);
  }

  public ArrayList<String> getMixtureProportion() {
    return mixtureProportion;
  }

  public void setMixtureProportion(ArrayList<String> mixtureProportion) {
    this.mixtureProportion = mixtureProportion;
  }

  public ArrayList<String> getMaterialLabels() {
    return materialLabels;
  }

  public void setMaterialLabels(ArrayList<String> materialLabels) {
    this.materialLabels = materialLabels;
  }

  public ArrayList<String> getDegenerationLabels() {
    return degenerationLabels;
  }

  public void setDegenerationLabels(ArrayList<String> degenerationLabels) {
    this.degenerationLabels = degenerationLabels;
  }

  public double getBasicCellSize() {
    return basicCellSize;
  }

  public void setBasicCellSize(double basicCellSize) {
    this.basicCellSize = basicCellSize;
  }

  public double getIh() {
    return ih;
  }

  public void setIh(double ih) {
    this.ih = ih;
  }
  

}
