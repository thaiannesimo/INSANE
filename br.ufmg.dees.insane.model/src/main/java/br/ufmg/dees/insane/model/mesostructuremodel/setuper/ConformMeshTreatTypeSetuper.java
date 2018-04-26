package br.ufmg.dees.insane.model.mesostructuremodel.setuper;

import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.modeldatamanager.ModelDataManager;

/**
 * This class represents the following numerical treatment type of random particles
 * distribution geometries:
 * 
 * <p>(1) CONFORM MESH: After a specific routine had generated the particles,
 * another routine re-meshes the inputed model and establish a conform
 * triangular (and random) mesh within the domain.
 * 
 * @author Humberto Monteiro
 *
 */
public class ConformMeshTreatTypeSetuper implements Setuper {
  
  @Override
  public void setUp(Model model, ModelDataManager dataManager) {
    // TODO Auto-generated method stub
    
  }

}
