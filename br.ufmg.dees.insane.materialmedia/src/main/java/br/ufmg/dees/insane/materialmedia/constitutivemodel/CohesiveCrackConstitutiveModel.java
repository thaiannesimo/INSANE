package br.ufmg.dees.insane.materialmedia.constitutivemodel;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.material.Material;

import java.util.HashMap;

public class CohesiveCrackConstitutiveModel extends ConstitutiveModel{
  
  private String label = this.getClass().getSimpleName();

  @Override
  public void check(Material mat) throws MaterialNotValid {
    // TODO Auto-generated method stub
    
  }

  @Override
  public String getLabel() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    // TODO Auto-generated method stub
    
  }

  @Override
  public int getNumberOfVariables() {
    // TODO Auto-generated method stub
    return 0;
  }

  @Override
  public int getNumberOfPreviousVariables() {
    // TODO Auto-generated method stub
    return 0;
  }

  @Override
  public boolean isCombinable(AnalysisModel a) {
    // TODO Auto-generated method stub
    return false;
  }

  public void setLabel(String string) {
    // TODO Auto-generated method stub
    
  }

}
