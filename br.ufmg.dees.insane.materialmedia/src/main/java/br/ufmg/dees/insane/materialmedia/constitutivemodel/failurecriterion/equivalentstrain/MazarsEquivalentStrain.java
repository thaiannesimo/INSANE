package br.ufmg.dees.insane.materialmedia.constitutivemodel.failurecriterion.equivalentstrain;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.material.BrittleMaterial;
import br.ufmg.dees.insane.materialmedia.material.ExponentialDamage;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

public class MazarsEquivalentStrain extends EquivalentStrainCriteria {

  @Override
  public double computeCriterion() {

    IVector stress = this.getStress();
    AnalysisModel am = this.getAnlModel();
    Material mat = this.getMat();
    IVector strain = this.getStrain();

    double ni = mat.getMaterialValues(Material.POISSON);
    double E0 = mat.getMaterialValues(Material.E0);

    IVector principalStrain = new IVector(3);
    principalStrain.setElement(0,
    (strain.getElement(0) + strain.getElement(1)) / 2 +
    Math.pow((Math.pow((strain.getElement(0) - strain.getElement(1)) / 2, 2)
    + Math.pow(strain.getElement(2), 2)), 0.5));
    principalStrain.setElement(1,
    (strain.getElement(0) + strain.getElement(1)) / 2 -
    Math.pow((Math.pow((strain.getElement(0) - strain.getElement(1)) / 2, 2)
    + Math.pow(strain.getElement(2), 2)), 0.5));
    principalStrain.setElement(2, 0);

    double somatorio = 0;

    for (int i = 0; i < principalStrain.getSize(); i++) {
      if (principalStrain.getElement(i) > 0) {
        somatorio = somatorio + Math.pow(principalStrain.getElement(i), 2);
      }
    }

    double equivalentStrain = Math.pow(somatorio, 0.5);

    return equivalentStrain;
  }

  @Override
  public double materialResistanceCalc() {
    Material mat = this.getMat();
    double kappa_0 = mat.getMaterialValues(BrittleMaterial.KAPPA_0); 
    return kappa_0;
  }



}
