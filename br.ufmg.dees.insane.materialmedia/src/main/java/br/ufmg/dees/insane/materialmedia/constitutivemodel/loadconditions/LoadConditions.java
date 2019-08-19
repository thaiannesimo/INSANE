package br.ufmg.dees.insane.materialmedia.constitutivemodel.loadconditions;

import java.util.ArrayList;

/**
 * This class represents the conditions that define the load regime.
 * @author Livia Ramos Santos Pereira
 * @since 02/05/2019
 */
public class LoadConditions {

  /** Constructs the Load Conditions. */
  public LoadConditions() {

  }

  /**
   * List of the model's load functions.
   */
  private ArrayList<LoadFunction> loadFunctionList;

  public ArrayList<LoadFunction> getLoadFunctionList() {
    return loadFunctionList;
  }

  public void setLoadFunctionList(ArrayList<LoadFunction> loadFunctionList) {
    this.loadFunctionList = loadFunctionList;
  }

}
