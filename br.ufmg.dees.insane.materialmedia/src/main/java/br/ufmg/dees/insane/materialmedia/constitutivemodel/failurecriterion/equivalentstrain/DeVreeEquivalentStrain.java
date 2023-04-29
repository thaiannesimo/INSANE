package br.ufmg.dees.insane.materialmedia.constitutivemodel.failurecriterion.equivalentstrain;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.material.BrittleMaterial;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

public class DeVreeEquivalentStrain extends EquivalentStrainCriteria {

  @Override
  public double computeCriterion() {

    IVector stress = this.getStress();
    AnalysisModel am = this.getAnlModel();
    Material mat = this.getMat();
    IVector strain = this.getStrain();

    double ni = mat.getMaterialValues(Material.POISSON);

    Tensor strainTensor = new Tensor(2);
    strainTensor.setElement(0, 0, strain.getElement(0));
    strainTensor.setElement(1, 1, strain.getElement(1));
    strainTensor.setElement(1, 0, strain.getElement(2) / 2);
    strainTensor.setElement(0, 1, strain.getElement(2) / 2);

    double tre = strainTensor.getSecondOrderTrace();

    Tensor id = new Tensor(2);
    id.setElement(0, 0, 1);
    id.setElement(1, 1, 1);
    id.setElement(2, 2, 1);

    Tensor e = new Tensor(2);
    for (int i = 1; i <= 3; i++) {
      for (int j = 1; j <= 3; j++) {
        double value = strainTensor.getValue(i, j) - id.getValue(i, j) * (tre / 3.0);
        e.setValue(i, j, value);
      }
    }

    // recuperar o valor de K
    double k = mat.getMaterialValues(BrittleMaterial.K_R);

    double j2 = 0.5 * e.ijdotij(e).getValue();

    double equivalentStrain = ((k - 1.0) / (2.0 * k * (1.0 - 2.0 * ni))) * tre
        + ((1.0 / (2.0 * k)) * Math.sqrt(((Math.pow(k - 1.0, 2)) / (Math.pow(1.0 - 2.0 * ni, 2))) * Math.pow(tre, 2) + ((12.0 * k) / (Math.pow(1.0 + ni, 2))) * j2));

    return equivalentStrain;

  }

  @Override
  public double materialResistanceCalc() {
    
    Material mat = this.getMat();
    double kappa_0 = mat.getMaterialValues(BrittleMaterial.KAPPA_0);
    return kappa_0;

  }



}
