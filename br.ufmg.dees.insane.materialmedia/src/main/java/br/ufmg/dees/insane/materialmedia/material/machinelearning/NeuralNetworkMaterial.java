package br.ufmg.dees.insane.materialmedia.material.machinelearning;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.material.Material;

import java.util.ArrayList;

/**
 * A class representing a material represented by a neural network
 * 
 * @author Álefe Freitas Figueiredo
 * @since Jan/2021
 */

public class NeuralNetworkMaterial extends Material {
  
  public NeuralNetworkMaterial() {
    
  }

  @Override
  public ArrayList<ConstitutiveModel> getConstitutiveModels() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public boolean isCombinable(ConstitutiveModel constModel, AnalysisModel am) {
    // TODO Auto-generated method stub
    return false;
  }

}
