package br.ufmg.dees.insane.materialmedia.degeneration;

/**
 * This class represents the degeneration of the RandomDegenerationModel,
 * developed by Pitangueira (1998).
 * 
 * @author Humberto Monteiro
 *
 */
public class RandomDegeneration extends PrescribedDegeneration {

  private static final long serialVersionUID = 1L;
  
  private double degenerationVolume;
  
  private String type;

  public double getDegenerationVolume() {   
    return degenerationVolume;
  }

  public void setDegenerationVolume(double degenerationVolume) {
    this.degenerationVolume = degenerationVolume;
  }

  public String getType() {
    return type;
  }

  public void setType(String type) {
    this.type = type;
  }

}
