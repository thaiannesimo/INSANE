package br.ufmg.dees.insane.model.femmodel;

import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.modeldatamanager.DataManagerSetUpEdges;
import br.ufmg.dees.insane.model.modeldatamanager.ErosionDataManager;
import br.ufmg.dees.insane.model.modeldatamanager.HeterogeneityIndirectMethodDataManager;
import br.ufmg.dees.insane.model.modeldatamanager.NonLocalDataManager;
import br.ufmg.dees.insane.model.modeldatamanager.SDMPDataManager;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.statistics.distributionfunction.DistributionFunction;

import java.io.Serializable;
import java.util.ListIterator;

/**
 * A class representing a Heterogeneity Indirect Method FEM model.
 * @author Matheus Moreno Fortes
 * @since September 2023, (17/09/2023)
 * @see FemModel
 **/

public class HeterogeneityIndirectMethodFemModel extends FemModel implements Serializable {

  private static final long serialVersionUID = 1L;
  
  private HeterogeneityIndirectMethodDataManager indirectMethod;
  
  /**
   * (non-Javadoc).
   * @see br.ufmg.dees.insane.model.femmodel.FemModel#init()
   */
  public void init() {
    // initializing the model
    super.init();
    indirectMethod = new HeterogeneityIndirectMethodDataManager(this);       
    indirectMethod.init();
  
  }


}