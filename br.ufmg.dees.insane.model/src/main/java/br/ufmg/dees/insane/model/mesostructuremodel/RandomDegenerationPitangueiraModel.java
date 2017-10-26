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
import java.util.ListIterator;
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
 * 
 * <p>This model was developed by Pitangueira (1998).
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
  
  /** The mixture proportion of the phases. */
  private ArrayList<String> mixtureProportion;
  
  /** An array which identifies the materials of the phases and mixture
   * [matrix; aggregate; interface; mixture]. */
  private ArrayList<String> materialLabels;
  
  /** An array which identifies the degenerations of the phases and mixture
   * [matrix; aggregate; interface; mixture]. */
  private ArrayList<String> degenerationLabels; 
  
  /** The basic cell size ('a material parameter'; prescribed). */
  private double basicCellSize;
    
  private Material mixtureMaterial;
  
  @Override
  public void setUp(Model numericalModel, ModelDataManager dataManager, 
      String numericalTreatType) {
    
    // Picking degenerations sample sizes
    ArrayList<Degeneration> dgnSampleSpace = computeDegenerationsSampleSpace();
    int[] phasesSampleSizes = computePhasesSampleSizes(dgnSampleSpace);
    
    // Random assignment of phases
    randomAssignPhasesToDegenerations(dgnSampleSpace, phasesSampleSizes);
    
    for (Element element : this.getElementsList()) {
      
      // Changing the degenerations
      changeElementDegenerationsAccordingToPhase(element);
        
//      // Init element again (re-inits the degenerations, among other things)
//      init(element);
      
    } // end for this.getElementsList
    
  }

  /**
   * Changes the degenerations (integ. pts) of an element, according to the phase type
   * of the degeneration. 
   *  
   * @param element An element.
   */
  private void changeElementDegenerationsAccordingToPhase(Element element) {
    // Cloning the degenerations list of the element
    ArrayList<Degeneration> elementDegenerations = 
        new ArrayList<Degeneration>(element.getDegenerations());
    
    for (int i = 0; i < element.getDegenerations().size(); i++) {
              
      // Changing degenerations according to phase type
      Degeneration elmDgn = element.getDegenerations().get(i);
      String phaseDgnLabel = "";
      if (elmDgn.getPhaseOfThisDgn().equals(MesoModelConstants.MATRIX)) {
        // Getting the matrix dgn name from the model; 1st label
        phaseDgnLabel = this.degenerationLabels.get(0);
 
      } else if (elmDgn.getPhaseOfThisDgn().equals(MesoModelConstants.AGGREGATE)) {
        // Getting the aggregate dgn name from the model; 2nd label
        phaseDgnLabel = this.degenerationLabels.get(1);
        
      } else if (elmDgn.getPhaseOfThisDgn().equals(MesoModelConstants.INTERFACE)) {
        // Getting the interface dgn name from the model; 3nd label
        phaseDgnLabel = this.degenerationLabels.get(2);
      } else {
        // Use the mixture dgn; 4th label
        phaseDgnLabel = this.degenerationLabels.get(3);
      }
      
      // Getting the phase degeneration object from this 'numericalModel'
      Degeneration phaseDgn = this.getDegeneration(phaseDgnLabel);
      
      // Applying IH
      double ih = computeHeteroneneityIndex(element);
      combineMaterialProperties(elmDgn, phaseDgn, ih);      

//      // Replacing the inputed and initiated default degeneration by the correct one
//      elementDegenerations.remove(elmDgn);
//      elementDegenerations.add(i, phaseDgn);
      
    } // end for elementDegenerations list
    
//    // Adding degenerations to element (element.addDegeneration())
//    element.getDegenerations().clear();
//    for (Degeneration dgn : elementDegenerations) {
//      element.addDegeneration(dgn);
//    }
  }

  /**
   * Perform a random assignment of phase types (matrix, aggregate or interface) among
   * all the degenerations (integ. pts) of the model, based on a uniform distribution 
   * of probability.
   * 
   * @param dgnSampleSpace An array with all the dgns of the model.
   * @param phasesSampleSizes How many dgn of each phase type should be altered 
   */
  private void randomAssignPhasesToDegenerations(ArrayList<Degeneration> dgnSampleSpace, 
      int[] phasesSampleSizes) {
    
    Random random =  new Random();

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
  }
  
  // Provavelmente, sera necessario fazer um condicional para cada um dos tipos de materiais
  // Pensando em fazer somente para FMBM 
  // Adicionar um material e uma dgn default para nao ter problemas com alteracao de materiais ???
  // 
  /**
   * Combines the material properties of each element degeneration using 
   * a interpolation based on the heterogeneity index (IH) - Pitangueira 1998. 
   * 
   * <p>The material parameters of each degeneration are combined according to:
   * 
   * <p>Pdgn = IH * Pphase + (1 - H) * Pmixture
   * 
   * <p>in which:
   * 
   * <p>Pdgn = resulting material property of the current degeneration;
   * 
   * <p>Pphase = material property of a degeneration that represents the phase type
   *             assigned to the current degeneration (local/constitutive/heterogeneous 
   *             property);
   *             
   * <p>Pmixture = material property related to a homogeneous equivalent mixture 
   *              (global/structural/homogeneous property);
   *              
   * <p>IH = heterogeneity index (basicCellsize/degenerationVolume).
   *             
   * @param elmDgn A degeneration from an element.
   * @param phaseDgn A degeneration which represents the phase type associated to
   *                 the current degeneration (it's a dgn in model.DegenerationsList)
   * @param ih The Heterogeneity Index of the current element.
   */
  public void combineMaterialProperties(Degeneration elmDgn, Degeneration phaseDgn, double ih) {
    Material mixtureMaterial = this.getMaterialsList().get(this.getMaterialsList().size() - 1);

    // LinearElasticIsotropic
    if (elmDgn.getMaterial() instanceof LinearElasticIsotropic) {
      if (elmDgn.getMaterial().getMaterialValues().containsKey(Material.ELASTICITY)) {
        double e = ih * phaseDgn.getMaterial().getMaterialValues(Material.ELASTICITY) 
            + (1 - ih) * mixtureMaterial.getMaterialValues(Material.ELASTICITY);
        elmDgn.getMaterial().setMaterialValues(Material.ELASTICITY, e);
      }
      if (elmDgn.getMaterial().getMaterialValues().containsKey(Material.SHEAR_MODULUS)) {
        double sm = ih * phaseDgn.getMaterial().getMaterialValues(Material.SHEAR_MODULUS) 
            + (1 - ih) * mixtureMaterial.getMaterialValues(Material.SHEAR_MODULUS);
        elmDgn.getMaterial().setMaterialValues(Material.SHEAR_MODULUS, sm);
      }
      if (elmDgn.getMaterial().getMaterialValues().containsKey(Material.THERMAL_COEFF)) {
        double tc = ih * phaseDgn.getMaterial().getMaterialValues(Material.THERMAL_COEFF)
            + (1 - ih) * mixtureMaterial.getMaterialValues(Material.THERMAL_COEFF);
        elmDgn.getMaterial().setMaterialValues(Material.THERMAL_COEFF, tc);
      }
      if (elmDgn.getMaterial().getMaterialValues().containsKey(Material.SHEAR_FACTOR)) {        
        double sf = ih * phaseDgn.getMaterial().getMaterialValues(Material.SHEAR_FACTOR)
            + (1 - ih) * mixtureMaterial.getMaterialValues(Material.SHEAR_FACTOR);
        elmDgn.getMaterial().setMaterialValues(Material.SHEAR_FACTOR, sf);
      }
      if (elmDgn.getMaterial().getMaterialValues().containsKey(Material.DENSITY)) {
        double d = ih * phaseDgn.getMaterial().getMaterialValues(Material.DENSITY)
            + (1 - ih) * mixtureMaterial.getMaterialValues(Material.DENSITY);
        elmDgn.getMaterial().setMaterialValues(Material.DENSITY, d);
      }
   
    } // enf if LinearElasticIsotropic
    
    // FractureMechanicsBasedMaterials
    
    
  }
  
  /**
   * Computes the number of degenerations (integ. pts.) of each phase type
   * within the sample space.
   * 
   * <p>It returns an array of the following format:
   * 
   * <p>[numberOfDgnMatrix; numberDgnAggregate; numberDgnInterface]
   * 
   * @param dgnSampleSpace All the degenerations of the model.
   * @return How many dgn of each phase type there is in the model. 
   */
  public int[] computePhasesSampleSizes(ArrayList<Degeneration> dgnSampleSpace) {
    int[] phasesSampleSizes = new int[3];
    int interf = (int) Math.round(Double.parseDouble(mixtureProportion.get(2)) 
        * dgnSampleSpace.size() / 100);
    int aggreg = (int) Math.round(Double.parseDouble(mixtureProportion.get(1)) 
        * dgnSampleSpace.size() / 100);
    int matrix = dgnSampleSpace.size() - interf - aggreg;
    phasesSampleSizes[0] = matrix;
    phasesSampleSizes[1] = aggreg;
    phasesSampleSizes[2] = interf;
    
    return phasesSampleSizes;
  }
  
  /**
   * Creates a list with all the model degenerations. 
   * 
   * @return A list with all the model degenerations.
   */
  public ArrayList<Degeneration> computeDegenerationsSampleSpace() {
    ArrayList<Degeneration> sampleSpace = new ArrayList<Degeneration>();
    for (Element elm : this.getElementsList()) {
      sampleSpace.addAll(elm.getDegenerations());
    }
    return sampleSpace;
  }
  
  /**
   * Computes the Heterogeneity Index (Indice de Heterogeneidade - IH).
   * 
   * @param element An element.
   */
  public double computeHeteroneneityIndex(Element element) {
    return (basicCellSize / getDegenerationVolume(element));
  }
  
  /**
   * Computes the volume related to each degeneration of an element.
   * 
   * <p>It could be seen as an integration volume surrounding an integration
   * point (dgn), which is ruled by this integ. point.
   * 
   * @param element An element.
   * @return The volume of the degenerations (a numerical parameter).
   */
  public double getDegenerationVolume(Element element) {  
    double elmVolume = element.getVolume();
    double dgnVolume = elmVolume / element.getDegenerations().size();
    
    return dgnVolume;
  }
  
  /**
   * 'Inits' an element. 
   * 
   * <p>This method is equivalent to the init() method of the 
   * superclass Element. The setup process needs the superclass routine, 
   * instead of the specializations.
   *  
   * @see Element
   * 
   * @param element An element
   * 
   * @author Humberto Monteiro
   */
  private void init(Element element) {
    element.initDegenerations();
    ListIterator<Degeneration> dgs = element.getDegenerations().listIterator();
    while (dgs.hasNext()) {
      Degeneration dgn = dgs.next();
      dgn.init();
    }
    element.setDofLabels();
    element.setElementGlobalIndexes();
    element.setProblemDriver();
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
  

}
