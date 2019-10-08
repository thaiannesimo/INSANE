package br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.nonlocal;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfUnidimensionalElastoplasticConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfiCmSimoJu;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.io.IConsole;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;
import br.ufmg.dees.insane.util.statistics.SpatialAverage;
import br.ufmg.dees.insane.util.statistics.distributionfunction.DistributionFunction;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

public class SlfNonLocalUnidimensionalElastoplasticConstitutiveModel extends SlfUnidimensionalElastoplasticConstitutiveModel implements NonLocalApproach, Serializable {
  
  private static final long serialVersionUID = 1L;

  private boolean isReforcement = true;
  
  
  public SlfNonLocalUnidimensionalElastoplasticConstitutiveModel() {

  }
  
  @Override
  public void updateLocalVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    double ex = e.getElement(0);
    cv.put(SlfUnidimensionalElastoplasticConstitutiveModel.STRAIN, ex);
    cv.put(SlfNonLocalUnidimensionalElastoplasticConstitutiveModel.EQUIVALENT_STRAIN, ex);
  }
  
  @Override
  public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    this.updateNonLocalVariables(e, am, mat, cv, previous);
    
    double ex = (Double) cv.get(SlfNonLocalUnidimensionalElastoplasticConstitutiveModel.STRAIN);
    double preMaxStrain = (Double) previous.get(SlfUnidimensionalElastoplasticConstitutiveModel.KAPPA);
    double elasticity =  mat.getMaterialValues().get(Material.ELASTICITY);
    double sy0 =  mat.getMaterialValues(YIELDING);
    double ey0 = sy0 / elasticity;
   
    if (preMaxStrain < ey0) {
      cv.put(SlfUnidimensionalElastoplasticConstitutiveModel.KAPPA, ey0);
    } else if (preMaxStrain <= ex) {
      cv.put(SlfUnidimensionalElastoplasticConstitutiveModel.KAPPA, ex);
    } else {
      cv.put(SlfUnidimensionalElastoplasticConstitutiveModel.KAPPA, preMaxStrain);
    }
    
    this.unLoadLaw(e, am, mat, cv, previous);
  }

  @Override
  public void updateNonLocalVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    ArrayList<IPoint3d> points = new ArrayList<IPoint3d>();
    ArrayList<Object> values = new ArrayList<Object>();
    ArrayList<Object> weights = new ArrayList<Object>();
    ArrayList<Degeneration> degenerations = (ArrayList<Degeneration>) cv.get(Degeneration.DOMAIN);
//    if( ((boolean)cv.get("IsReinforcement"))) {
      for (int i = 0; i < degenerations.size(); i++) {
        Degeneration dg = degenerations.get(i);
        points.add(i, dg.getRepresentation().getCartesianCoords());

        double strain = (Double) dg.getRepresentation().getConstitutiveVariables(SlfNonLocalUnidimensionalElastoplasticConstitutiveModel.EQUIVALENT_STRAIN);

        double[] vec = new double[1];
        vec[0] = strain;

        IVector localValues = new IVector(vec);
        values.add(i, localValues);

        double w = (Double) dg.getRepresentation().getConstitutiveVariables(Degeneration.W);
        double j = (Double) dg.getRepresentation().getConstitutiveVariables(Degeneration.J);
        weights.add(i, w * j);
      }
//    }
    

    SpatialAverage nlocal = new SpatialAverage();
    nlocal.setPoints(points);
    nlocal.setValues(values);
    nlocal.setWeight(weights);
    nlocal.setOrigin((IPoint3d) cv.get(Degeneration.ORIGIN));
    nlocal.setDistributionFunction((DistributionFunction) cv.get(Degeneration.ALPHA));
    IVector nonLocalValues = nlocal.getSpatialAverageVector();
    cv.put(SlfNonLocalUnidimensionalElastoplasticConstitutiveModel.EQUIVALENT_STRAIN, nonLocalValues.getElement(0));
  }
  
}
