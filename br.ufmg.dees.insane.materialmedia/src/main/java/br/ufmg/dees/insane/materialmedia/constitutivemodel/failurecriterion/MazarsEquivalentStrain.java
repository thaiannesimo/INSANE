package br.ufmg.dees.insane.materiamedia.constitutivemodel.equivalentstraincriteria;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

public class MazarsEquivalentStrain extends EquivalentStrainCriteria {

  @Override
  public double computeCriterion() {

    IVector stress = this.getStress();
    AnalysisModel am = this.getAnlModel();
    //acrescentar material

    double aux1 = stress.getElement(0);
    double aux2 = stress.getElement(1);
    double aux3 = stress.getElement(2);

    IVector principais = new IVector(3);
    principais.setElement(0, (aux1 + aux2) / 2 + Math.pow((Math.pow((aux1 - aux2) / 2, 2) + Math.pow(aux3, 2)), 0.5));
    principais.setElement(1, (aux1 + aux2) / 2 - Math.pow((Math.pow((aux1 - aux2) / 2, 2) + Math.pow(aux3, 2)), 0.5));
    principais.setElement(2, 0);

    IVector principalStrains = new IVector(3);
    //resgatar os valores de ni e E0
    double ni = 0.2;
    double E = 20000;
    
    //cálculo das deformações principais
    principalStrains.setElement(0, (principais.getElement(0) - ni * (principais.getElement(1) + principais.getElement(2))) / E);
    principalStrains.setElement(0, (principais.getElement(1) - ni * (principais.getElement(0) + principais.getElement(2))) / E);
    principalStrains.setElement(0, (principais.getElement(2) - ni * (principais.getElement(0) + principais.getElement(1))) / E);

    double somatorio = 0;

    for (int i = 0; i < principalStrains.getSize(); i++) {
      if (principalStrains.getElement(i) > 0) {
        somatorio = somatorio + Math.pow(principalStrains.getElement(i), 2);
      }
    }
    
    double equivalentStrain = Math.pow(somatorio, 0.5);

    return equivalentStrain;
  }

}
