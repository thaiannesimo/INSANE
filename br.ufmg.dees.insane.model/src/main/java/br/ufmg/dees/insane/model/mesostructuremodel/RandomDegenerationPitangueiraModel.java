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
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.RandomDegeneration;
import br.ufmg.dees.insane.materialmedia.material.Concrete;
import br.ufmg.dees.insane.materialmedia.material.FractureMechanicsBasedMaterials;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.mesostructuremodel.setuper.Setupable;
import br.ufmg.dees.insane.model.modeldatamanager.ModelDataManager;

import java.util.ArrayList;
import java.util.Random;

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
 * <p><b>OBSERVATION:</b> THIS MODEL JUST WORKS WITH THE FOLLOWING MATERIALS:
 * 
 * <p>LinearMaterial;
 * 
 * <p>Concrete;
 * 
 * <p>FractureMechanicsBasedMaterials;
 * 
 * <p>If you want to use this model with another material type, you need to
 * implement the material parameters combination inside this.combineMaterialProperties()
 * 
 * @author Humberto Monteiro
 *
 */
public class RandomDegenerationPitangueiraModel extends FemModel implements Setupable {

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
  
  @Override
  // For this model we have: dataManager = null and numericalTreatType = null
  public void setUp(Model numericalModel, ModelDataManager dataManager, 
      String numericalTreatType) {
    
    // Picking degenerations sample sizes
    ArrayList<Degeneration> dgnSampleSpace = computeDegenerationsSampleSpace();
    int[] phasesSampleSizes = computePhasesSampleSizes(dgnSampleSpace);
    
    // Random assignment of phases
    randomAssignPhasesToDegenerations(dgnSampleSpace, phasesSampleSizes);
    
    // Modifying materials
    for (Element element : this.getElementsList()) {
      modifyElementDegenerationsAccordingToPhase(element);
    } 
    
  }

  /**
   * Modifies the degenerations (integ. pts) of an element, according to the phase type
   * of the degeneration. It alters the material of a dgn, based on some prerogatives.
   *  
   * @param element An element.
   */
  private void modifyElementDegenerationsAccordingToPhase(Element element) {
    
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
        // Getting the interface dgn name from the model; 3rd label
        phaseDgnLabel = this.degenerationLabels.get(2);
      } else {
        // Use the mixture dgn; 4th label
        phaseDgnLabel = this.degenerationLabels.get(3);
      }
      
      // Getting the phase degeneration object from this 'numericalModel'
      Degeneration phaseDgn = this.getDegeneration(phaseDgnLabel);
      elmDgn.setOriginalLabel(phaseDgnLabel);
      
      // Applying IH
      double ih = computeHeteroneneityIndex(element);
      combineMaterialProperties(elmDgn, phaseDgn, ih);      
      
    } // end for elementDegenerations list
    
  }

  /**
   * Performs a random assignment of phase types (matrix, aggregate or interface) among
   * all the degenerations (integ. pts) of the model, based on a uniform distribution 
   * of probability.
   * 
   * <p>It goes through a list of dgn's and sets an id tag (related to the phase type)
   * inside the object, which will be used later on to change the material of the dgn.
   * 
   * @param dgnSampleSpace An array with all the dgns of the model.
   * @param phasesSampleSizes How many dgn of each phase type should be altered. 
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
    String dgnMaterialLabel = elmDgn.getMaterial().getClass().getSimpleName();
    Material dgnMaterial = Material.createInstance(dgnMaterialLabel);
    double p = 0.0;

    // Set Material parameters
    // Set "<Elasticity ...>"
    if (elmDgn.getMaterial().getMaterialValues().containsKey(Material.ELASTICITY)) {
      p = ih * phaseDgn.getMaterial().getMaterialValues(Material.ELASTICITY)
          + (1 - ih) * mixtureMaterial.getMaterialValues(Material.ELASTICITY);
      dgnMaterial.setMaterialValues(Material.ELASTICITY, p);
    }
    // Set "<Elasticity22 ...>"
    if (elmDgn.getMaterial().getMaterialValues().containsKey(Material.ELASTICITY22)) {
      p = ih * phaseDgn.getMaterial().getMaterialValues(Material.ELASTICITY22)
          + (1 - ih) * mixtureMaterial.getMaterialValues(Material.ELASTICITY22);
      dgnMaterial.setMaterialValues(Material.ELASTICITY22, p);
    }
    // Set "<Elasticity33 ...>"
    if (elmDgn.getMaterial().getMaterialValues().containsKey(Material.ELASTICITY33)) {
      p = ih * phaseDgn.getMaterial().getMaterialValues(Material.ELASTICITY33)
          + (1 - ih) * mixtureMaterial.getMaterialValues(Material.ELASTICITY);
      dgnMaterial.setMaterialValues(Material.ELASTICITY33, p);
    }
    // Set "<Poisson ...>"
    if (elmDgn.getMaterial().getMaterialValues().containsKey(Material.POISSON)) {
      p = ih * phaseDgn.getMaterial().getMaterialValues(Material.POISSON)
          + (1 - ih) * mixtureMaterial.getMaterialValues(Material.POISSON);
      dgnMaterial.setMaterialValues(Material.POISSON, p);
    }
    // Set "<Poisson12 ...>"
    if (elmDgn.getMaterial().getMaterialValues().containsKey(Material.POISSON12)) {
      p = ih * phaseDgn.getMaterial().getMaterialValues(Material.POISSON12)
          + (1 - ih) * mixtureMaterial.getMaterialValues(Material.POISSON12);
      dgnMaterial.setMaterialValues(Material.POISSON12, p);
    }
    // Set "<Poisson13 ...>"
    if (elmDgn.getMaterial().getMaterialValues().containsKey(Material.POISSON13)) {
      p = ih * phaseDgn.getMaterial().getMaterialValues(Material.POISSON13)
          + (1 - ih) * mixtureMaterial.getMaterialValues(Material.POISSON13);
      dgnMaterial.setMaterialValues(Material.POISSON13, p);
    }
    // Set "<Poisson21 ...>"
    if (elmDgn.getMaterial().getMaterialValues().containsKey(Material.POISSON21)) {
      p = ih * phaseDgn.getMaterial().getMaterialValues(Material.POISSON21)
          + (1 - ih) * mixtureMaterial.getMaterialValues(Material.POISSON21);
      dgnMaterial.setMaterialValues(Material.POISSON21, p);
    }
    // Set "<Poisson23 ...>"
    if (elmDgn.getMaterial().getMaterialValues().containsKey(Material.POISSON23)) {
      p = ih * phaseDgn.getMaterial().getMaterialValues(Material.POISSON23)
          + (1 - ih) * mixtureMaterial.getMaterialValues(Material.POISSON23);
      dgnMaterial.setMaterialValues(Material.POISSON23, p);
    }
    // Set "<Poisson31 ...>"
    if (elmDgn.getMaterial().getMaterialValues().containsKey(Material.POISSON31)) {
      p = ih * phaseDgn.getMaterial().getMaterialValues(Material.POISSON31)
          + (1 - ih) * mixtureMaterial.getMaterialValues(Material.POISSON31);
      dgnMaterial.setMaterialValues(Material.POISSON31, p);
    }
    // Set "<Poisson32 ...>"
    if (elmDgn.getMaterial().getMaterialValues().containsKey(Material.POISSON32)) {
      p = ih * phaseDgn.getMaterial().getMaterialValues(Material.POISSON32)
          + (1 - ih) * mixtureMaterial.getMaterialValues(Material.POISSON32);
      dgnMaterial.setMaterialValues(Material.POISSON32, p);
    }
    // Set "<ThermalCoeff ...>"
    if (elmDgn.getMaterial().getMaterialValues().containsKey(Material.THERMAL_COEFF)) {
      p = ih * phaseDgn.getMaterial().getMaterialValues(Material.THERMAL_COEFF)
          + (1 - ih) * mixtureMaterial.getMaterialValues(Material.THERMAL_COEFF);
      dgnMaterial.setMaterialValues(Material.THERMAL_COEFF, p);
    }
    // Set "<Density ...>"
    if (elmDgn.getMaterial().getMaterialValues().containsKey(Material.DENSITY)) {
      p = ih * phaseDgn.getMaterial().getMaterialValues(Material.DENSITY)
          + (1 - ih) * mixtureMaterial.getMaterialValues(Material.DENSITY);
      dgnMaterial.setMaterialValues(Material.DENSITY, p);
    }
    // Set "<DampingFactor ...>"
    if (elmDgn.getMaterial().getMaterialValues().containsKey(Material.DAMPING_FACTOR)) {
      p = ih * phaseDgn.getMaterial().getMaterialValues(Material.DAMPING_FACTOR)
          + (1 - ih) * mixtureMaterial.getMaterialValues(Material.DAMPING_FACTOR);
      dgnMaterial.setMaterialValues(Material.DAMPING_FACTOR, p);
    }
    // Set "<ShearModulus ...>"
    if (elmDgn.getMaterial().getMaterialValues().containsKey(Material.SHEAR_MODULUS)) {
      p = ih * phaseDgn.getMaterial().getMaterialValues(Material.SHEAR_MODULUS)
          + (1 - ih) * mixtureMaterial.getMaterialValues(Material.SHEAR_MODULUS);
      dgnMaterial.setMaterialValues(Material.SHEAR_MODULUS, p);
    }
    // Set "<ShearModulus ...>"
    if (elmDgn.getMaterial().getMaterialValues().containsKey(Material.SHEAR_MODULUS13)) {
      p = ih * phaseDgn.getMaterial().getMaterialValues(Material.SHEAR_MODULUS13)
          + (1 - ih) * mixtureMaterial.getMaterialValues(Material.SHEAR_MODULUS13);
      dgnMaterial.setMaterialValues(Material.SHEAR_MODULUS13, p);
    }
    // Set "<ShearModulus ...>"
    if (elmDgn.getMaterial().getMaterialValues().containsKey(Material.SHEAR_MODULUS23)) {
      p = ih * phaseDgn.getMaterial().getMaterialValues(Material.SHEAR_MODULUS23)
          + (1 - ih) * mixtureMaterial.getMaterialValues(Material.SHEAR_MODULUS23);
      dgnMaterial.setMaterialValues(Material.SHEAR_MODULUS23, p);
    }
    // Set "<ShearFactor ...>"
    if (elmDgn.getMaterial().getMaterialValues().containsKey(Material.SHEAR_FACTOR)) {
      p = ih * phaseDgn.getMaterial().getMaterialValues(Material.SHEAR_FACTOR)
          + (1 - ih) * mixtureMaterial.getMaterialValues(Material.SHEAR_FACTOR);
      dgnMaterial.setMaterialValues(Material.SHEAR_FACTOR, p);
    }
    // Set "<Ec0 ...>"
    if (elmDgn.getMaterial().getMaterialValues().containsKey(Concrete.E_C0)) {
      p = ih * phaseDgn.getMaterial().getMaterialValues(Concrete.E_C0)
          + (1 - ih) * mixtureMaterial.getMaterialValues(Concrete.E_C0);
      dgnMaterial.setMaterialValues(Concrete.E_C0, p);
    }
    // Set "<Ecm ...>"
    if (elmDgn.getMaterial().getMaterialValues().containsKey(Concrete.E_CM)) {
      p = ih * phaseDgn.getMaterial().getMaterialValues(Concrete.E_CM)
          + (1 - ih) * mixtureMaterial.getMaterialValues(Concrete.E_CM);
      dgnMaterial.setMaterialValues(Concrete.E_CM, p);
    }
    // Set "<Fcm ...>"
    if (elmDgn.getMaterial().getMaterialValues().containsKey(Concrete.F_CM)) {
      p = ih * phaseDgn.getMaterial().getMaterialValues(Concrete.F_CM)
          + (1 - ih) * mixtureMaterial.getMaterialValues(Concrete.F_CM);
      dgnMaterial.setMaterialValues(Concrete.F_CM, p);
    }
    // Set "<Dc1 ...>"
    if (elmDgn.getMaterial().getMaterialValues().containsKey(Concrete.D_C1)) {
      p = ih * phaseDgn.getMaterial().getMaterialValues(Concrete.D_C1)
          + (1 - ih) * mixtureMaterial.getMaterialValues(Concrete.D_C1);
      dgnMaterial.setMaterialValues(Concrete.D_C1, p);
    }
    // Set "<Dcu ...>"
    if (elmDgn.getMaterial().getMaterialValues().containsKey(Concrete.D_CU)) {
      p = ih * phaseDgn.getMaterial().getMaterialValues(Concrete.D_CU)
          + (1 - ih) * mixtureMaterial.getMaterialValues(Concrete.D_CU);
      dgnMaterial.setMaterialValues(Concrete.D_CU, p);
    }
    if (elmDgn.getMaterial().getMaterialValues().containsKey(Concrete.F_CK)) {
      p = ih * phaseDgn.getMaterial().getMaterialValues(Concrete.F_CK)
          + (1 - ih) * mixtureMaterial.getMaterialValues(Concrete.F_CK);
      dgnMaterial.setMaterialValues(Concrete.F_CK, p);
    }
    // Set "<Fc ...>"
    if (elmDgn.getMaterial().getMaterialValues().containsKey(Concrete.F_C)) {
      p = ih * phaseDgn.getMaterial().getMaterialValues(Concrete.F_C)
          + (1 - ih) * mixtureMaterial.getMaterialValues(Concrete.F_C);
      dgnMaterial.setMaterialValues(Concrete.F_C, p);
    }
    // Set "<Ft ...>"
    if (elmDgn.getMaterial().getMaterialValues().containsKey(Concrete.F_T)) {
      p = ih * phaseDgn.getMaterial().getMaterialValues(Concrete.F_T)
          + (1 - ih) * mixtureMaterial.getMaterialValues(Concrete.F_T);
      dgnMaterial.setMaterialValues(Concrete.F_T, p);
    }
    // Set "<Ftr1 ...>"
    if (elmDgn.getMaterial().getMaterialValues().containsKey(Concrete.F_T_R1)) {
      p = ih * phaseDgn.getMaterial().getMaterialValues(Concrete.F_T_R1)
          + (1 - ih) * mixtureMaterial.getMaterialValues(Concrete.F_T_R1);
      dgnMaterial.setMaterialValues(Concrete.F_T_R1, p);
    }
    // Set "<Ftr3 ...>"
    if (elmDgn.getMaterial().getMaterialValues().containsKey(Concrete.F_T_R3)) {
      p = ih * phaseDgn.getMaterial().getMaterialValues(Concrete.F_T_R3)
          + (1 - ih) * mixtureMaterial.getMaterialValues(Concrete.F_T_R3);
      dgnMaterial.setMaterialValues(Concrete.F_T_R3, p);
    }
    // Set "<lcs ...>"
    if (elmDgn.getMaterial().getMaterialValues().containsKey(Concrete.L_C_S)) {
      p = ih * phaseDgn.getMaterial().getMaterialValues(Material.ELASTICITY)
          + (1 - ih) * mixtureMaterial.getMaterialValues(Material.ELASTICITY);
      dgnMaterial.setMaterialValues(Concrete.L_C_S, p);
    }
    // Set "<ec ...>"
    if (elmDgn.getMaterial().getMaterialValues().containsKey(Concrete.E_C)) {
      p = ih * phaseDgn.getMaterial().getMaterialValues(Concrete.E_C)
          + (1 - ih) * mixtureMaterial.getMaterialValues(Concrete.E_C);
      dgnMaterial.setMaterialValues(Concrete.E_C, p);
    }
    // Set "<et ...>"
    if (elmDgn.getMaterial().getMaterialValues().containsKey(Concrete.E_T)) {
      p = ih * phaseDgn.getMaterial().getMaterialValues(Concrete.E_T)
          + (1 - ih) * mixtureMaterial.getMaterialValues(Concrete.E_T);
      dgnMaterial.setMaterialValues(Concrete.E_T, p);
    }
    // Set "<E0 ...>"
    if (elmDgn.getMaterial().getMaterialValues().containsKey(Concrete.E0)) {
      p = ih * phaseDgn.getMaterial().getMaterialValues(Concrete.E0)
          + (1 - ih) * mixtureMaterial.getMaterialValues(Concrete.E0);
      dgnMaterial.setMaterialValues(Concrete.E0, p);
    }
    // Set "<Es ...>"
    if (elmDgn.getMaterial().getMaterialValues().containsKey(Concrete.E_S)) {
      p = ih * phaseDgn.getMaterial().getMaterialValues(Concrete.E_S)
          + (1 - ih) * mixtureMaterial.getMaterialValues(Concrete.E_S);
      dgnMaterial.setMaterialValues(Concrete.E_S, p);
    }
    // Set "<gf ...>"
    if (elmDgn.getMaterial().getMaterialValues().containsKey(Concrete.GF)) {
      p = ih * phaseDgn.getMaterial().getMaterialValues(Concrete.GF)
          + (1 - ih) * mixtureMaterial.getMaterialValues(Concrete.GF);
      dgnMaterial.setMaterialValues(Concrete.GF, p);
    }
    // Set "<beta ...>"
    if (elmDgn.getMaterial().getMaterialValues().containsKey(Concrete.BETA)) {
      p = ih * phaseDgn.getMaterial().getMaterialValues(Concrete.BETA)
          + (1 - ih) * mixtureMaterial.getMaterialValues(Concrete.BETA);
      dgnMaterial.setMaterialValues(Concrete.BETA, p);
    }
    // Set "<alpha ...>"
    if (elmDgn.getMaterial().getMaterialValues().containsKey(FractureMechanicsBasedMaterials.ALPHA)) {
      p = ih * phaseDgn.getMaterial().getMaterialValues(FractureMechanicsBasedMaterials.ALPHA)
          + (1 - ih) * mixtureMaterial.getMaterialValues(FractureMechanicsBasedMaterials.ALPHA);
      dgnMaterial.setMaterialValues(FractureMechanicsBasedMaterials.ALPHA, p);
    }
    // Set "<sp1 ...>"
    if (elmDgn.getMaterial().getMaterialValues().containsKey(FractureMechanicsBasedMaterials.SP1)) {
      p = ih * phaseDgn.getMaterial().getMaterialValues(FractureMechanicsBasedMaterials.SP1)
          + (1 - ih) * mixtureMaterial.getMaterialValues(FractureMechanicsBasedMaterials.SP1);
      dgnMaterial.setMaterialValues(FractureMechanicsBasedMaterials.SP1, p);
    }
    // Set "<sp2 ...>"
    if (elmDgn.getMaterial().getMaterialValues().containsKey(FractureMechanicsBasedMaterials.SP2)) {
      p = ih * phaseDgn.getMaterial().getMaterialValues(FractureMechanicsBasedMaterials.SP2)
          + (1 - ih) * mixtureMaterial.getMaterialValues(FractureMechanicsBasedMaterials.SP2);
      dgnMaterial.setMaterialValues(FractureMechanicsBasedMaterials.SP2, p);
    }
    // Set "<LC ...>"
    if (elmDgn.getMaterial().getMaterialValues().containsKey(FractureMechanicsBasedMaterials.H)) {
      p = ih * phaseDgn.getMaterial().getMaterialValues(FractureMechanicsBasedMaterials.H)
          + (1 - ih) * mixtureMaterial.getMaterialValues(FractureMechanicsBasedMaterials.H);
      dgnMaterial.setMaterialValues(FractureMechanicsBasedMaterials.H, p);
    }
    // Set "<Bth ...>"
    if (elmDgn.getMaterial().getMaterialValues().containsKey(FractureMechanicsBasedMaterials.BTH)) {
      p = ih * phaseDgn.getMaterial().getMaterialValues(FractureMechanicsBasedMaterials.BTH)
          + (1 - ih) * mixtureMaterial.getMaterialValues(FractureMechanicsBasedMaterials.BTH);
      dgnMaterial.setMaterialValues(FractureMechanicsBasedMaterials.BTH, p);
    }
    if (elmDgn.getMaterial().getMaterialValues().containsKey(FractureMechanicsBasedMaterials.E2)) {
      p = ih * phaseDgn.getMaterial().getMaterialValues(FractureMechanicsBasedMaterials.E2)
          + (1 - ih) * mixtureMaterial.getMaterialValues(FractureMechanicsBasedMaterials.E2);
      dgnMaterial.setMaterialValues(FractureMechanicsBasedMaterials.E2, p);
    }
    // Set "<Kc ...>" used in materials FMBMCarreira
    if (elmDgn.getMaterial().getMaterialValues().containsKey(FractureMechanicsBasedMaterials.KC)) {
      p = ih * phaseDgn.getMaterial().getMaterialValues(FractureMechanicsBasedMaterials.KC)
          + (1 - ih) * mixtureMaterial.getMaterialValues(FractureMechanicsBasedMaterials.KC);
      dgnMaterial.setMaterialValues(FractureMechanicsBasedMaterials.KC, p);
    }
    // Set "<Kt ...>" used in materials FMBMCarreira
    if (elmDgn.getMaterial().getMaterialValues().containsKey(FractureMechanicsBasedMaterials.KT)) {
      p = ih * phaseDgn.getMaterial().getMaterialValues(FractureMechanicsBasedMaterials.KT)
          + (1 - ih) * mixtureMaterial.getMaterialValues(FractureMechanicsBasedMaterials.KT);
      dgnMaterial.setMaterialValues(FractureMechanicsBasedMaterials.KT, p);
    }
    // Set "<D_0_II ...>" used in materials FMBMShearMaterial
    if (elmDgn.getMaterial().getMaterialValues().containsKey(FractureMechanicsBasedMaterials.D_0_II)) {
      p = ih * phaseDgn.getMaterial().getMaterialValues(FractureMechanicsBasedMaterials.D_0_II)
          + (1 - ih) * mixtureMaterial.getMaterialValues(FractureMechanicsBasedMaterials.D_0_II);
      dgnMaterial.setMaterialValues(FractureMechanicsBasedMaterials.D_0_II, p);
    }
    // Set "<tu ...>" used in materials FMBMShearMaterial
    if (elmDgn.getMaterial().getMaterialValues().containsKey(FractureMechanicsBasedMaterials.T_U)) {
      p = ih * phaseDgn.getMaterial().getMaterialValues(FractureMechanicsBasedMaterials.T_U)
          + (1 - ih) * mixtureMaterial.getMaterialValues(FractureMechanicsBasedMaterials.T_U);
      dgnMaterial.setMaterialValues(FractureMechanicsBasedMaterials.T_U, p);
    }
    // Set "<Gf_s ...>" used in materials FMBMShearMaterial
    if (elmDgn.getMaterial().getMaterialValues().containsKey(FractureMechanicsBasedMaterials.GF_S)) {
      p = ih * phaseDgn.getMaterial().getMaterialValues(FractureMechanicsBasedMaterials.GF_S)
          + (1 - ih) * mixtureMaterial.getMaterialValues(FractureMechanicsBasedMaterials.GF_S);
      dgnMaterial.setMaterialValues(FractureMechanicsBasedMaterials.GF_S, p);
    }
 
    ((PrescribedDegeneration) elmDgn).setMaterial(dgnMaterial); // Mudar para RandomDegeneration
 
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
  private int[] computePhasesSampleSizes(ArrayList<Degeneration> dgnSampleSpace) {
    int[] phasesSampleSizes = new int[3];
    int interf = (int) Math.round(Double.parseDouble(mixtureProportion.get(2)) 
        * dgnSampleSpace.size());
    int aggreg = (int) Math.round(Double.parseDouble(mixtureProportion.get(1)) 
        * dgnSampleSpace.size());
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
  private ArrayList<Degeneration> computeDegenerationsSampleSpace() {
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
  private double computeHeteroneneityIndex(Element element) {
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
  private double getDegenerationVolume(Element element) {  
    double elmVolume = element.getVolume();
    double dgnVolume = elmVolume / element.getDegenerations().size();
    
    return dgnVolume;
  }
  
  /**
   * Short summary.
   * @param element an element.
   */
  private void printDgnShortSummary(Element element) {
    System.out.println("");
    for (Degeneration d : element.getDegenerations()) {
      System.out.println(d.getOriginalLabel() + " " + d.getPhaseOfThisDgn() + " " 
          + d.getMaterial().getMaterialValues(Material.ELASTICITY));
    }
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
