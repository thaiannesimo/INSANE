package br.ufmg.dees.insane.solution.step;

import br.ufmg.dees.insane.materialmedia.material.ConcreteCohesiveCrack;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.SurfaceDiscontinuityByGfem;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.LinearEquationSystems;

import java.util.List;
import java.util.ListIterator;

public class StandardNewtonRaphsonWithZeroSIFCondition2B extends StandardNewtonRaphson {
private static final long serialVersionUID = 1L;
  
  protected IVector s;
  double ft;
  protected IVector r_Zi;
  protected IVector ref_Zi;
  protected IVector f_ext_Zi;
  protected IVector f_int_Zi;
  protected IVector f_coh_Zi;
  protected IVector q_Zi;
  protected IVector initial_q_Zi;
  protected IVector dq_Zi;
  double delta_lambda_Zi;
  protected IMatrix A_Zi;
  protected IMatrix K_Zi;
  protected IMatrix K_coh_Zi;
  protected LinearEquationSystems sel;
  
  public StandardNewtonRaphsonWithZeroSIFCondition2B() {
    super();
    ft = 0;
    delta_lambda_Zi = 0;
  }

  public StandardNewtonRaphsonWithZeroSIFCondition2B(int numMaxIterations, double tolerance, byte convType) {
    super(numMaxIterations, tolerance, convType);
    ft = 0;
    delta_lambda_Zi = 0;
  }

  

  @SuppressWarnings("deprecation")
  @Override
  public void execute() throws Exception {
    x = assembler.getXu();
    q_Zi = assembler.getXu();
    initial_q_Zi = q_Zi;
    initialX = q_Zi;
    dq_Zi = new IVector(q_Zi.getSize());
    s = new IVector(q_Zi.getSize());
    this.setFt();
    
    if (this.label == 1) {
      loadFactorTotal = 2.0;
    }

    r_Zi = new IVector(q_Zi.getSize() + 1);
    ref_Zi = new IVector(getProportionalLoad());
    ref_Zi.scale(loadFactorTotal);
    ref_Zi.add(getConstantLoad());
    
    //f_ext_Zi = new IVector(q_Zi.getSize());
    f_ext_Zi = this.getProportionalLoad();
    
    f_int_Zi = new IVector(q_Zi.getSize());
    f_coh_Zi = new IVector(q_Zi.getSize());
    A_Zi = new IMatrix(r_Zi.getSize(), r_Zi.getSize());
    K_Zi = new IMatrix(q_Zi.getSize(), q_Zi.getSize());
    K_coh_Zi = new IMatrix(q_Zi.getSize(), q_Zi.getSize());
    
    sel = new LinearEquationSystems(this.solverType);
    
    solverAdapter.setAssembler(assembler);
    solverAdapter.setSolverType(this.solverType);
    solverAdapter.initIterationSolverVariables();

    stepCount++;

    for (int j = 0; j < numMaxIterations; j++) {
      
      if (toleranceControl.isControled()) {
        tolerance = toleranceControl.getTolerance(tolerance, j);
      }
      
      try {
        //f_int_Zi = K_Zi.mul(q_Zi);
        f_int_Zi = assembler.getFp();
        f_coh_Zi = assembler.getCohesiveFp();
        K_Zi = assembler.getIncrementalCuu();
        K_coh_Zi = assembler.getCohesiveIncrementalCuu();
      } catch (Exception e) {
        // TODO Auto-generated catch block
        e.printStackTrace();
      }
      
      this.computeAveragedS();

      double sigmaTest = s.dot(q_Zi);
      System.out.println("Sigma from S calculus = " + sigmaTest);
      
      this.getDqAndDelta_Lambda();
      
      is.setIterationCounter(currentIteration);
     
      double lf = this.getCorrector();
      
      this.assignStepState(lf);

      //this.residue();
      
      setConvergence();
      this.hasChanged();
      this.setChanged();
      this.notifyObservers();
      if (!convResult) {
        currentIteration++;
      } else {
        this.initialLoadFactor = this.loadFactorTotal;
        this.initial_q_Zi = this.q_Zi;
        this.initialX = this.q_Zi;
        currentIteration = 1;
        return;
      }
    }
    
  }
  
  private void computeAveragedS() {
    s.zero();
    List<IVector> sList = assembler.getS();
    ListIterator<IVector> it = sList.listIterator();
    int n = 0;
    while (it.hasNext()) {
      IVector sVector = it.next();
      s.add(sVector);
      n++;
    }
    s.scale(1.0 / n);
  }
  
  /**
   * Evaluates dq and delta_lambda.
   **/
  protected void getDqAndDelta_Lambda() {
    IMatrix KT_Zi;
    if ( this.label == 1) {
      KT_Zi = K_Zi;
      this.f = f_int_Zi;
    } else {
      KT_Zi = K_Zi.sub2(K_coh_Zi);
      this.f = f_int_Zi.sub2(f_coh_Zi);
    }
    for (int i = 0; i < q_Zi.getSize(); i++) { 
      for (int j = 0; j < q_Zi.getSize(); j++) {
        A_Zi.setElement(i, j, KT_Zi.getElement(i, j));
      }
    }
    for (int i = 0; i < q_Zi.getSize(); i++) {
      A_Zi.setElement(i, q_Zi.getSize(), -1.0 * f_ext_Zi.getElement(i));
    }
    for (int i = 0; i < q_Zi.getSize(); i++) {
      A_Zi.setElement(q_Zi.getSize(), i, -1.0 * s.getElement(i));
    }
    for (int i = 0; i < q_Zi.getSize(); i++) {
      r_Zi.setElement(i, this.f.getElement(i) - ref_Zi.getElement(i));
    }
    r_Zi.setElement(q_Zi.getSize(), ft - s.dot(q_Zi));
    sel.setSystem(A_Zi, r_Zi);
    sel.solveEquations();
    IVector dq_Zi_Aux = sel.getXVector();
    for (int i = 0; i < q_Zi.getSize(); i++) {
      dq_Zi.setElement(i, -1.0 * dq_Zi_Aux.getElement(i));
    }
    delta_lambda_Zi = -1.0 * dq_Zi_Aux.getElement(q_Zi.getSize());
    //System.out.println("delta_Lambda = " + delta_lambda_Zi);
    //System.out.println("delta_q = " + dq_Zi.toString());
  }
  
  @Override
  public void assignStepState(double lambda) {
    solverAdapter.assignAndUpdateSolverVariables(lambda);
    q_Zi.add(dq_Zi);
    assembler.setXu(q_Zi);
    x.set(q_Zi);
    ref_Zi.add(f_ext_Zi.scale2(lambda));
    loadFactorTotal += lambda;
    //System.out.println("Delta Lambda = " + lambda);
    //System.out.println("Lambda = " + loadFactorTotal);
  }
  
  private void setFt() {
    ListIterator<Material> materials = assembler.getModel().getMaterialsList().listIterator();
    while (materials.hasNext()) {
      Material material = materials.next();
      if (material instanceof ConcreteCohesiveCrack) {
        ft = material.getMaterialValues(ConcreteCohesiveCrack.TENSILE_STRENGTH);
      }
    }
  }
  
  private double getCorrector() throws Exception {
    return delta_lambda_Zi;
  }
  
  @Override
  public void residue() throws Exception {
    boolean cohesivePropagationWasStarted = ((SurfaceDiscontinuityByGfem)((GFemModel) assembler.getModel()).getDiscontinuities2().get(0)).getCohesivePropagationWasStarted();
    if (cohesivePropagationWasStarted) {
      //f_int_Zi = K_Zi.mul(q_Zi);
      f_int_Zi = assembler.getFp();
      f_coh_Zi = assembler.getCohesiveFp();
      this.f = f_int_Zi.sub2(f_coh_Zi);
      for (int i = 0; i < q_Zi.getSize(); i++) {
        r_Zi.setElement(i, this.f.getElement(i) - ref_Zi.getElement(i));
      }
      //r_Zi.setElement(q_Zi.getSize(), ft - s.dot(q_Zi));
    } else {
      this.f = assembler.getFp();
      q.sub(r, this.f);
    } 
  }
  
  @Override
  public void setConvergence() {
    double aux1 = dq_Zi.dot(dq_Zi);
    double aux2 = q_Zi.dot(q_Zi);
    aux1 = Math.sqrt(aux1);
    aux2 = Math.sqrt(aux2);
    boolean result = false;
    if (aux1 < (aux2 * tolerance)) {
      result = true;
    }
    convResult = result;
    this.currentError = aux1 / aux2;
  }
}
