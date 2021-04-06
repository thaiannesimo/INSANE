package br.ufmg.dees.insane.materialmedia.constitutivemodel.stregthcriteria;

import br.ufmg.dees.insane.util.linearalgebra.IVector;

public class VonMisesCriterion extends StrengthCriteria{
  
  public VonMisesCriterion() {
    
  }
  
  @Override
  public double computeCriterion() {
   
    IVector stress = this.getStress();
    
    return 0;
  }

}
