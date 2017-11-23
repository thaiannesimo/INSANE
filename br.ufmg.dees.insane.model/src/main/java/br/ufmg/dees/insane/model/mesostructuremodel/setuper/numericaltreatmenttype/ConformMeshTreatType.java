package br.ufmg.dees.insane.model.mesostructuremodel.setuper.numericaltreatmenttype;

import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.modeldatamanager.ModelDataManager;

/**
 * This class represents the following numerical treatment type of random particles
 * distribution geometries:
 * 
 * (1) CONFORM MESH: After a specific routine had generated the particles,
 * another routine re-meshes the inputed model and establish a conform
 * triangular (and random) mesh within the domain.
 * 
 * @author Humberto Monteiro
 *
 */
public class ConformMeshTreatType implements NumericalTreatmentType {
  
  @Override
  public void setUpNumericalTreatmentType(Model model, ModelDataManager dataManager) {
    // TODO Auto-generated method stub
    
  }

}
