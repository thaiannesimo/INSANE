package br.ufmg.dees.insane.materialmedia.constitutivemodel;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.util.HashMap;

public class StgPfWu2013IsotropicConstModel extends StgPfIsotropicConstModel {

  @Override
  public IVector mountDualInternalVariableVector(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    cv.put(PhaseFieldStaggeredConstitutiveModel.STRAINS, e);
    
    //Calculating psi0 = ycur
    double elasticity = (Double) mat.getMaterialValues(Material.ELASTICITY);
    double v = (Double) mat.getMaterialValues(Material.POISSON);
    double lambda = elasticity * v / ((1 + v) * (1 - 2 * v));
    IMatrix compDefMatrix = am.getInternalVariablesTensor(e, mat.getPs());
    Tensor defTensor = new Tensor(2);
    defTensor.setTensor(compDefMatrix);
    double tr = defTensor.trace();
    defTensor.setValue(3, 3, 0);
    double actTr = defTensor.trace();
    double mi = (Double) mat.getShearModulus();
    double psi0 = mi * defTensor.ijdotij(defTensor).getValue();
    psi0 = psi0 + 0.5 * lambda * tr * actTr;
    cv.put(StgPfIsotropicConstModel.PSI_0, psi0);
    
    //Calculating y according to wu2013
    Tensor strainTensor = new Tensor(2);
    strainTensor.setTensor(compDefMatrix);
    Tensor stressTensor = this.makeStressTensor(strainTensor, lambda, mi);
    Tensor devStressTensor = this.makeDeviatoricStressTensor(stressTensor);
    double j2 = this.getSecondDeviatoricInvariant(devStressTensor);
    double betaC = 9;
    double sigma1 = this.rampFunction(this.computeSigma1(stressTensor));
    double eqStress = 1 / (betaC + 1) * (betaC * sigma1 + Math.sqrt(3 * j2));
    
    //Computing historical variable
    double ycur = 1 / (2 * elasticity) * Math.pow(eqStress, 2);
    double ymax = (Double)previous.get(PhaseFieldStaggeredConstitutiveModel.Y_MAX);
    if (ycur > ymax) {
      cv.put(PhaseFieldStaggeredConstitutiveModel.Y_MAX, ycur);
      ymax = ycur;
    } else {
      cv.put(PhaseFieldStaggeredConstitutiveModel.Y_MAX, ymax);
    }
    
    //For a historical based solver
    cv.put(PhaseFieldStaggeredConstitutiveModel.Y, ycur);
    
    IMatrix cs = this.mountCs(am, mat, cv);
    IVector s = cs.mul(e);
    return s;
  }

  private double rampFunction(double computeSigma1) {
    return Math.max(computeSigma1, 0);
  }

  private double computeSigma1(Tensor stressTensor) {
    double c = (stressTensor.getElement(0, 0) + stressTensor.getElement(1, 1)) / 2;
    double r = Math.sqrt(Math.pow(stressTensor.getElement(0, 0) - c, 2) + Math.pow(stressTensor.getElement(0, 1), 2));
    return c + r;
  }

  private double getSecondDeviatoricInvariant(Tensor s) {
    double j2 = 0;
    for (int i = 0; i < 3; i++) {
      for (int j = 0; j < 3; j++) { 
        j2 += s.getElement(i, j) * s.getElement(j, i);
      }
    }
    return j2 * 0.5;
  }

  private Tensor makeDeviatoricStressTensor(Tensor stressTensor) {
    Tensor devStressTensor = new Tensor(2);
    double volumetricPart = stressTensor.trace() / 3;
    for (int i = 0; i < 3; i++) {
      for (int j = 0; j < 3; j++) { 
        if (i == j) {
          devStressTensor.setElement(i, j, stressTensor.getElement(i, j) - volumetricPart);
        } else {
          devStressTensor.setElement(i, j, stressTensor.getElement(i, j));
        }
      }
    }
    return devStressTensor;
  }
      

  private Tensor makeStressTensor(Tensor strainTensor, double lambda, double mi) {
    Tensor stressTensor = new Tensor(2);
    double trace = strainTensor.trace();
    for (int i = 0; i < 3; i++) {
      for (int j = 0; j < 3; j++) {
        double stress = 2 * mi * strainTensor.getElement(i, j);
        if (i == j) {
          stress += lambda * trace;
        }
        stressTensor.setElement(i, j, stress);
      }
    }
    return stressTensor;
    
  }
  
  

}
