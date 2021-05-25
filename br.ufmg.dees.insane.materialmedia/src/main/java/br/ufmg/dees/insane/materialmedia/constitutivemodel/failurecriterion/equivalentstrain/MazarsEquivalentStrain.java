package br.ufmg.dees.insane.materialmedia.constitutivemodel.failurecriterion.equivalentstrain;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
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

    // IVector principaisDeform = new IVector(3);
    // principaisDeform.setElement(0,
    // (strain.getElement(0) + strain.getElement(1)) / 2 +
    // Math.pow((Math.pow((strain.getElement(0) - strain.getElement(1)) / 2, 2)
    // + Math.pow(strain.getElement(2), 2)), 0.5));
    // principaisDeform.setElement(1,
    // (strain.getElement(0) + strain.getElement(1)) / 2 -
    // Math.pow((Math.pow((strain.getElement(0) - strain.getElement(1)) / 2, 2)
    // + Math.pow(strain.getElement(2), 2)), 0.5));
    // principaisDeform.setElement(2, 0);

    double aux1 = stress.getElement(0);
    double aux2 = stress.getElement(1);
    double aux3 = stress.getElement(2);

    IVector principalStress = new IVector(3);
    principalStress.setElement(0, (aux1 + aux2) / 2 + Math.pow((Math.pow((aux1 - aux2) / 2, 2) + Math.pow(aux3, 2)), 0.5));
    principalStress.setElement(1, (aux1 + aux2) / 2 - Math.pow((Math.pow((aux1 - aux2) / 2, 2) + Math.pow(aux3, 2)), 0.5));
    principalStress.setElement(2, 0);

    IVector principalStrain = new IVector(3);

    // cálculo das deformações principais
    principalStrain.setElement(0, (principalStress.getElement(0) - ni * (principalStress.getElement(1) + principalStress.getElement(2))) / E0);
    principalStrain.setElement(1, (principalStress.getElement(1) - ni * (principalStress.getElement(0) + principalStress.getElement(2))) / E0);
    principalStrain.setElement(2, (principalStress.getElement(2) - ni * (principalStress.getElement(0) + principalStress.getElement(1))) / E0);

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
    // TODO Auto-generated method stub
    return 0;
  }

  @Override
  public double principalDirection() {
    // TODO Auto-generated method stub
    return 0;
  }

}
