package br.ufmg.dees.insane.materialmedia.constitutivemodel;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.Plane;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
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
    double mi = (Double) mat.getShearModulus();
    
    //Calculating y according to wu2013
    IMatrix stressMatrix = this.makeStressMatrix(compDefMatrix, lambda, mi);
    IEigenvalueDecomposition decomp = new IEigenvalueDecomposition(stressMatrix);
    double[] principalStresses = decomp.getRealEigenvalues();
    double j2 = this.getSecondDeviatoricInvariant(principalStresses);
    double betaC = 9.0;
    double sigma1 = this.rampFunction(this.computeSigma1(principalStresses, am));
    double eqStress = 1.0 / (betaC + 1.0) * (betaC * sigma1 + Math.sqrt(3.0 * j2));
    
    //Computing historical variable
    double ycur = 1.0 / (2.0 * elasticity) * Math.pow(eqStress, 2.0);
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

  private IMatrix makeStressMatrix(IMatrix strainMatrix, double lambda, double mi) {
    IMatrix stressMatrix = new IMatrix(3,3);
    double trace = strainMatrix.getElement(0, 0) + strainMatrix.getElement(1, 1) + strainMatrix.getElement(2, 2);
    for (int i = 0; i < 3; i++) {
      for (int j = 0; j < 3; j++) {
        double stress = 2 * mi * strainMatrix.getElement(i, j);
        if (i == j) {
          stress += lambda * trace;
        }
        stressMatrix.setElement(i, j, stress);
      }
    }
    return stressMatrix;
  }

  private double rampFunction(double computeSigma1) {
    return Math.max(computeSigma1, 0);
  }

  private double computeSigma1(double[] ps, AnalysisModel am) {
    if (am instanceof Plane) {
      return Math.max(ps[0], ps[1]);
    } else {
      return Math.max(ps[0], Math.max(ps[1], ps[2]));
    }
    
  }

  private double getSecondDeviatoricInvariant(double[] ps) {
    return 1.0 / 6.0 * (Math.pow(ps[0] - ps[1], 2) + Math.pow(ps[0] - ps[2], 2) + Math.pow(ps[1] - ps[2], 2));
  }

  

}
