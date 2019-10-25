package br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.nonlocal;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.continuouspointmodel.ContinuousPointModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfoCmSpaceFrameFilter;
import br.ufmg.dees.insane.materialmedia.degeneration.CrossSection;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.materialpoint.MaterialPoint;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;
import br.ufmg.dees.insane.util.statistics.SpatialAverage;
import br.ufmg.dees.insane.util.statistics.distributionfunction.DistributionFunction;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.ListIterator;

public class SlfoCmNonLocalOnePoint extends SlfoCmSpaceFrameFilter implements NonLocalApproach, Serializable {
  
  private static final long serialVersionUID = 1L;

  public SlfoCmNonLocalOnePoint() {
 
  }
  
  public void updateLocalVariables(IVector e, ContinuousPointModel cm, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    cv.put(SlfoCmSpaceFrameFilter.STRAINS, e);
  }
  
  public void updateConstitutivesVariables(IVector e, ContinuousPointModel cm, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    this.updateNonLocalVariables(e, cm, mat, cv, previous);

    IVector strains = e;
    Tensor strainTensor = getActiveInternalVariablesTensor(strains);
    double eqvs = strainTensor.getElement(0, 0);
    cv.put(SlfoCmSpaceFrameFilter.STRAIN_TENSOR, strainTensor);
    cv.put(SlfoCmSpaceFrameFilter.EQUIVALENT_STRAIN, eqvs);
    this.unLoadLaw(e, null, mat, cv, previous);
  }

  public void updateNonLocalVariables(IVector e, ContinuousPointModel cm, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    ArrayList<IPoint3d> points = new ArrayList<IPoint3d>();
    ArrayList<Object> values = new ArrayList<Object>();
    ArrayList<Object> weights = new ArrayList<Object>();
    ArrayList<Degeneration> degenerations = (ArrayList<Degeneration>) cv.get(Degeneration.DOMAIN);
    for (int i = 0; i < degenerations.size(); i++) {
      Degeneration dg = degenerations.get(i);
      ListIterator<MaterialPoint> mps = dg.getMaterialPoints().listIterator();
      while (mps.hasNext()) {
        MaterialPoint mpt = mps.next();
        points.add(i, mpt.getPoint());
      }
      
     
      IVector v = (IVector) dg.getRepresentation().getConstitutiveVariables().get(CrossSection.GENERALIZED_STRAINS);
      values.add(i, v);
      

      double w = (Double) dg.getRepresentation().getConstitutiveVariables(Degeneration.W);
      double j = (Double) dg.getRepresentation().getConstitutiveVariables(Degeneration.J);
      weights.add(i, w * j);
    }

    SpatialAverage nlocal = new SpatialAverage();
    nlocal.setPoints(points);
    nlocal.setValues(values);
    nlocal.setWeight(weights);
    nlocal.setOrigin((IPoint3d) cv.get(Degeneration.ORIGIN));
    nlocal.setDistributionFunction((DistributionFunction) cv.get(Degeneration.ALPHA));
    IVector nonLocalValues = nlocal.getSpatialAverageVector();
    cv.put(CrossSection.GENERALIZED_STRAINS, nonLocalValues);
  }

  private Tensor getActiveInternalVariablesTensor(IVector e) {
    Tensor strains = new Tensor(2);
    strains.setElement(0, 0, e.getElement(0));
    strains.setElement(0, 1, e.getElement(1));
    strains.setElement(0, 2, e.getElement(2));
    strains.setElement(1, 0, e.getElement(1));
    strains.setElement(2, 0, e.getElement(2));
    return strains;
  }
  
  @Override
  public void updateNonLocalVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    // TODO Auto-generated method stub
    
  }

  @Override
  public void updateLocalVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    // TODO Auto-generated method stub
    
  }

}
