package br.ufmg.dees.insane.geometry.vtk;

public abstract class VtkTopology {
  
  protected String dataSetType;

  /**
   * Returns the dataSetType.
   * @return the dataSetType
   */
  public String getDataSetType() {
    return this.dataSetType;
  }

  /**
   * Sets the dataSetType.
   * @param dataSetType the dataSetType to set
   */
  public void setDataSetType(String dataSetType) {
    this.dataSetType = dataSetType;
  }

}
