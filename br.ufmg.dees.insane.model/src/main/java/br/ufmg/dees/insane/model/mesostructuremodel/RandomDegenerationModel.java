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

import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.model.mesostructuremodel.setuper.RandomDegenerationTreatTypeSetuper;
import br.ufmg.dees.insane.model.mesostructuremodel.setuper.Setuper;
import br.ufmg.dees.insane.model.modeldatamanager.ModelDataManager;

/**
 * This model comprises a FemModel containing degenerations (integration points) with 
 * material properties randomly chose from a list of materials. It seeks to represent 
 * mesoscale material heterogeneity through a random assignment of material properties
 * within the set of integration points of the mesh, respecting a prescribed mixture 
 * proportion. It was design to work with three phases (matrix, aggregate and interface).
 * Besides that, it is possible to combine local (constitutive) and global 
 * (structural/mixture) properties by using a interpolation function based on the so-called 
 * Heterogeneity Index (Indice de Heterogeneidade - IH) (PITANGUEIRA, 1998).
 * 
 * <p>This model is based on Pitangueira (1998).
 *  
 * <p>Reference:
 * 
 * <p>Pitangueira, R. L. S. Mecanica computacional do concreto com inclusao dos
 * efeitos de tamanho e heterogeneidade. PUC-RJ. 1998. 
 * 
 * <p><b>OBSERVATION - THE MATERIAL COMBINATION JUST WORKS WITH THE FOLLOWING MATERIALS:</b>
 * 
 * <p>LinearMaterial;
 * 
 * <p>Concrete;
 * 
 * <p>FractureMechanicsBasedMaterials;
 * 
 * <p><b>If you want to use this model with another material type, you need to
 * implement the material parameters combination inside 
 * {@link RandomDegenerationModel#combineMaterialProperties()}</b>
 * 
 * @author Humberto Monteiro
 *
 */
public class RandomDegenerationModel extends FemModel {

  private static final long serialVersionUID = 1L;
  
  /** The mixture proportion of the phases (between 0 ... 1):
   * [matrix; aggregate; interface] */
  private ArrayList<String> mixtureProportion;
  
  /** An array which identifies the materials of the phases and mixture:
   * [matrix; aggregate; interface; mixture]. */
  private ArrayList<String> materialLabels;
  
  /** An array which identifies the degenerations of the phases and mixture:
   * [matrix; aggregate; interface; mixture]. */
  private ArrayList<String> degenerationLabels; 
  
  /** The basic cell size ('a material parameter'; prescribed). */
  private double basicCellSize;
  
  /** The equivalent homogeneous material of a mixture. */
  private Material mixtureMaterial;
  
  /** <code>true</code>: the material combination (through IH) is activated.  
   *  <code>false</code>: just random assignment of degeneration properties. */
  private boolean isWithMaterialCombination;
  
  /** The numerical treatment type of this model. */
  private RandomDegenerationTreatTypeSetuper rdtt = new RandomDegenerationTreatTypeSetuper();
  
  // For this model we have: dataManager = null and numericalTreatType = null
  public void setUp() {
    
    rdtt.setUp(this, null); // (this, null)
   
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

  public Material getMixtureMaterial() {
    return mixtureMaterial;
  }

  public void setMixtureMaterial(Material mixtureMaterial) {
    this.mixtureMaterial = mixtureMaterial;
  }

  public boolean isWithMaterialCombination() {
    return isWithMaterialCombination;
  }

  public void setWithMaterialCombination(boolean isWithMaterialCombination) {
    this.isWithMaterialCombination = isWithMaterialCombination;
  }
  

}
