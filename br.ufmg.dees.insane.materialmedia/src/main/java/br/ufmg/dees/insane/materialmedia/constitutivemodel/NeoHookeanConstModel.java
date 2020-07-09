package br.ufmg.dees.insane.materialmedia.constitutivemodel;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfiCmMazars;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;




public class NeoHookeanConstModel extends UnifiedConstitutiveModel implements Serializable {

  private static final long serialVersionUID = 1L;
  
  /** The tolerance used to verify C33. */
  private final double tol1 = 0.00001;
  
  /** The number maximum of iteractions. */
  private final int maxIte = 1000;
  private boolean conv = false;

  public static final String CAUCHY_GREEN = "CAUCHY_GREEN";
  public static final String STRESS_TENSOR = "STRESS_TENSOR";
  public static final String STRAIN_TENSOR = "STRAIN_TENSOR";
  /**
   * Constructs this Constitutive Model.
   */
  public NeoHookeanConstModel() {
  }

  @Override
  public String getLabel() {
    return "NeoHookeanConstModel";
  }

  @Override
  public IMatrix mountC(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    this.check(am, mat);
    return am.getDualInternalVariablesOperator(mat.getPs());
  }

  @Override
  public IMatrix mountCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    Tensor tangentOperator;
    
    Tensor cauchy = new Tensor((Tensor) cv.get(NeoHookeanConstModel.CAUCHY_GREEN));
    Tensor dC33dC = this.getdC33dC(am, mat, cv);
    Tensor dInvCdC = this.getdInvCdC(am, mat, cv);
    double c33 = cauchy.getElement(2, 2);
    double mi = mat.getShearModulus();
    double f = 1 /(cauchy.getElement(0, 0) * cauchy.getElement(1, 1) + cauchy.getElement(0, 1) * cauchy.getElement(1, 0));
    
    Tensor invC = new Tensor(2);
    invC.setElement(0, 0, cauchy.getElement(1, 1) * f);
    invC.setElement(1, 0, - cauchy.getElement(1, 2) * f);
    invC.setElement(0, 1, - cauchy.getElement(2, 1) * f);
    invC.setElement(1, 1, cauchy.getElement(0, 0) * f);
    invC.setElement(2, 2, 1 / c33);
       
    Tensor aux1 = new Tensor(invC.ijveckl(dC33dC)); 
    tangentOperator = (aux1.add2(dInvCdC.scale2(c33)).scale2(mi));

    IMatrix r = am.reduceToMatrix(tangentOperator);
    return r;
  }

  @Override
  public IMatrix mountCs(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    this.check(am, mat);
    return am.getDualInternalVariablesOperator(mat.getPs());
  }
  
  @Override
  public IVector mountDualInternalVariableVector(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    
    this.updateConstitutivesVariables(e, am, mat, cv, previous);
    Tensor stress = new Tensor((Tensor) cv.get(NeoHookeanConstModel.STRESS_TENSOR));

    IVector s = am.getActiveDualInternalVariablesVector(stress.getTensor());
   
    return s;
  }

  public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    Tensor strainTensor = new Tensor(2);
    Tensor I = new Tensor (2);
    IMatrix acv = am.getActiveInternalVariablesTensor(e); 
    strainTensor.setTensor(acv);
    cv.put(NeoHookeanConstModel.STRAIN_TENSOR, strainTensor);
    
    Tensor rightCG = new Tensor(2);
    
    double C33  = this.getC33(am, mat, strainTensor);
    
    rightCG.setElement(0, 0, 2 * strainTensor.getElement(0, 0) + 1);
    rightCG.setElement(0, 1, 2 * strainTensor.getElement(0, 1));
    rightCG.setElement(1, 0, 2 * strainTensor.getElement(0, 1));
    rightCG.setElement(1, 1, 2 * strainTensor.getElement(1, 1) + 1);
    rightCG.setElement(2, 2, C33);
    
    cv.put(NeoHookeanConstModel.CAUCHY_GREEN, rightCG);
    
    
    double mi = mat.getShearModulus();
    double f = 1 / (rightCG.getElement(0, 0) * rightCG.getElement(1, 1) + rightCG.getElement(0, 1) * rightCG.getElement(1, 0));
    
    Tensor invC = new Tensor(2);
    invC.setElement(0, 0, rightCG.getElement(1, 1) * f);
    invC.setElement(1, 0, - rightCG.getElement(1, 0) * f);
    invC.setElement(0, 1, - rightCG.getElement(0, 1) * f);
    invC.setElement(1, 1, rightCG.getElement(0, 0) * f);
    invC.setElement(2, 2, 1 / C33);
    
    IMatrix aux = IMatrix.identity(3);
    I.setTensor(aux);
    Tensor stress = I.add2(invC.scale2(-C33)).scale2(-mi);
    cv.put(NeoHookeanConstModel.STRESS_TENSOR, stress);
 
  }

  public Tensor getRightCauchyGreenTensor(AnalysisModel am, Material mat, Tensor strainTensor, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    
    this.check(am, mat);
    Tensor rightCG = new Tensor(2);
    
    double c33  = this.getC33(am, mat, strainTensor);
    
    IMatrix icg = new IMatrix (3 ,3);
    icg.setElement(0, 0, 2 * strainTensor.getElement(0, 0) + 1);
    icg.setElement(0, 1, 2 * strainTensor.getElement(0, 1));
    icg.setElement(1, 0, 2 * strainTensor.getElement(0, 1));
    icg.setElement(1, 1, 2 * strainTensor.getElement(1, 1) + 1);
    icg.setElement(2, 2, c33);
    cv.put(NeoHookeanConstModel.CAUCHY_GREEN, rightCG);
  
    return rightCG;
  }

  public double getC33(AnalysisModel am, Material mat, Tensor strainTensor) {
    
 // Initializing the variables
    int k = 0;
    double c11  = 2 * strainTensor.getElement(0, 0) + 1;
    double c22  = 2 * strainTensor.getElement(1, 1) + 1;
    double c12  = 2 * strainTensor.getElement(0, 1);
    double mi = mat.getShearModulus();
    double lambda = mat.getBulkModulus(am);
    double aux1 = mi / lambda;
    double c33 = 0.0;
    do {
      double aux2 = Math.exp(aux1 * (1 - c33));
      double r = c33 * (c11*c22 - c12*c12) - Math.pow(aux2, 2);
      double dr = (c11*c22 - c12*c12) + 2 * aux1 * Math.pow(aux2, 2);
      double deltac33 = - r / dr;
      double f = r + dr * deltac33;
      c33 = c33 + deltac33;
      
   // checking the convergence of the process
      if (Math.abs(f) <= tol1) {
        conv = true;
        break;
      } else {
        conv = false;
      }
      if (k > maxIte) {
        conv = false;
      }
    } while (!conv);
     
    return c33;
    
  }
  
  /**
   * Associated plasticity the inelastic gradient n=m.
   * 
   * @param am am
   * @param mat mat
   * @param cv cv
   * @return tensor
   */
  public Tensor getdC33dC(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
   
    Tensor dC33dC = new Tensor (2);
    IMatrix dfdC = new IMatrix(3, 3);
  
    Tensor C = new Tensor((Tensor) cv.get(NeoHookeanConstModel.CAUCHY_GREEN));
  
    double c33 = C.getElement(2, 2);
    double mi = mat.getShearModulus();
    double lambda = mat.getBulkModulus(am);
    double aux1 = mi / lambda;
    double aux2 = Math.exp(aux1 * (1 - c33));
    double dfdC33 = - aux2 / (c33 * c33) - 2 * aux1 * aux2 / c33;
   
    dfdC.setElement(0, 0, C.getElement(1, 1));
    dfdC.setElement(0, 1, - 2 * C.getElement(0, 1));
    dfdC.setElement(1, 0, - 2 * C.getElement(1, 0));
    dfdC.setElement(1, 1, C.getElement(0, 0));
    dfdC.setElement(2, 2, dfdC33);
    
    dfdC.scale(dfdC33);
    
    dC33dC.setTensor(dfdC);
    
    return dC33dC;
  }
    /**
     * Associated plasticity the inelastic gradient n=m.
     * 
     * @param am am
     * @param mat mat
     * @param cv cv
     * @return tensor
     */
  public Tensor getadjC(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
     
    Tensor adjC = new Tensor(2);
          
    Tensor cauchy = new Tensor((Tensor) cv.get(NeoHookeanConstModel.CAUCHY_GREEN));
    
    adjC.setElement(0, 0, cauchy.getElement(1, 1));
    adjC.setElement(0, 1, - cauchy.getElement(0, 1));
    adjC.setElement(1, 0, - cauchy.getElement(1, 0));
    adjC.setElement(1, 1, cauchy.getElement(0, 0));
      

    return adjC;
   } 
  
  /**
   * Associated plasticity the inelastic gradient n=m.
   * 
   * @param am am
   * @param mat mat
   * @param cv cv
   * @return tensor
   */
  public Tensor getdadjCdC(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
   
    Tensor dadjCdC = new Tensor(4);
  
    dadjCdC.setElement(0, 0, 1.0);
    dadjCdC.setElement(1, 1, 1.0);
    dadjCdC.setElement(3, 3, 1.0);
    dadjCdC.setElement(4, 4, 1.0);
    dadjCdC.setElement(0, 4, 1.0);
    dadjCdC.setElement(1, 3, 1.0);
    dadjCdC.setElement(3, 1, 1.0);
    dadjCdC.setElement(4, 0, 1.0);
 
    return dadjCdC;
  } 
    /**
       * Associated plasticity the inelastic gradient n=m.
       * 
       * @param am am
       * @param mat mat
       * @param cv cv
       * @return tensor
       */
  public Tensor getdfdC(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
       
    Tensor dfdC = new Tensor(2);
           
    Tensor cauchy = new Tensor((Tensor) cv.get(NeoHookeanConstModel.CAUCHY_GREEN));
        
    double c33 = cauchy.getElement(2, 2);
    double mi = mat.getShearModulus();
    double lambda = mat.getBulkModulus(am);
    double aux1 = mi / lambda;
    double aux2 = Math.exp(aux1 * (1 - c33));
    double dfdC33 = - aux2 / (c33 * c33) - 2 * aux1 * aux2 / c33;
          
    dfdC.setElement(0, 0, cauchy.getElement(1, 1));
    dfdC.setElement(0, 1, - 2 * cauchy.getElement(0, 1));
    dfdC.setElement(1, 0, - 2 * cauchy.getElement(1, 0));
    dfdC.setElement(1, 1, cauchy.getElement(0, 0));
    dfdC.setElement(2, 2, dfdC33);
    
    return dfdC;
   }
      
      
    
    /**
     * Associated plasticity the inelastic gradient n=m.
     * 
     * @param am am
     * @param mat mat
     * @param cv cv
     * @return tensor
     */
      public Tensor getdInvCdC(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
     
      Tensor dInvCdC = new Tensor(4);
      Tensor adjC = this.getadjC(am, mat, cv);  
      Tensor dadjCdC = this.getdadjCdC(am, mat, cv);
      Tensor dfdC = this.getdfdC(am, mat, cv);  
      
      Tensor cauchy = new Tensor((Tensor) cv.get(NeoHookeanConstModel.CAUCHY_GREEN));
              
      double f = 1 / (cauchy.getElement(0, 0) * cauchy.getElement(1, 1) + cauchy.getElement(0, 1) * cauchy.getElement(1, 0));
      
      Tensor a1 = dfdC.scale2(- f * f);
      Tensor a2 = adjC.ijveckl(a1);
      Tensor a3 = dadjCdC.scale2(f);
      dInvCdC = a2.add2(a3);
      
      return dInvCdC;
    }   
      
      

  @Override
  public void check(AnalysisModel am) throws AnalysisModelNotValid {
    if (!(this.isCombinable(am))) {
      throw new AnalysisModelNotValid(this.getLabel() + " and " + am.getLabel());
    }
  }

  @Override
  public void check(Material mat) throws MaterialNotValid {
    
  }

  /**
   * check.
   * @param am am
   * @param mat mat
   * @throws Exception Exception
   */
  private void check(AnalysisModel am, Material mat) throws Exception {
    try {
      this.check(am);
      this.check(mat);
    } catch (AnalysisModelNotValid e) {
      e.printStackTrace();
      throw new Exception("Error: Analysis Model not valid: " + e.getLocalizedMessage());
    } catch (MaterialNotValid e) {
      e.printStackTrace();
      throw new Exception("Error: Material not valid: " + e.getLocalizedMessage());
    }
  }

  @Override
  public boolean isCombinable(AnalysisModel am) {
    return true;
  }

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(NeoHookeanConstModel.STRAIN_TENSOR, new Tensor((Tensor) cv.get(NeoHookeanConstModel.STRAIN_TENSOR)));
    previous.put(NeoHookeanConstModel.STRESS_TENSOR, new Tensor((Tensor) cv.get(NeoHookeanConstModel.STRESS_TENSOR)));
    previous.put(NeoHookeanConstModel.CAUCHY_GREEN, new Tensor((Tensor) cv.get(NeoHookeanConstModel.CAUCHY_GREEN)));
  }

  @Override
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    Tensor strcv = new Tensor(2);
    previous.put(SlfiCmMazars.STRAIN_TENSOR, strcv);
    previous.put(SlfiCmMazars.STRESS_TENSOR, strcv);
    previous.put(NeoHookeanConstModel.CAUCHY_GREEN, strcv);
    
    
    cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
    cv.put(SlfiCmMazars.STRAIN_TENSOR, strcv);
    cv.put(SlfiCmMazars.STRESS_TENSOR, strcv);
    cv.put(NeoHookeanConstModel.CAUCHY_GREEN, strcv);
  }

  @Override
  public int getNumberOfVariables() {
    return 1;
  }

  @Override
  public int getNumberOfPreviousVariables() {
    return 0;
  }

}