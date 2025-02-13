package br.ufmg.dees.insane.solution.step;

import br.ufmg.dees.insane.materialmedia.material.ConcreteCohesiveCrack;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.solution.iterativestrategy.DisplacementControl;
import br.ufmg.dees.insane.solution.iterativestrategy.PivotSignControl;
import br.ufmg.dees.insane.solution.iterativestrategy.StepIncrementSignControl;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.LinearEquationSystems;

import java.util.List;
import java.util.ListIterator;

public class StandardNewtonRaphsonWithZeroSIFCondition extends StandardNewtonRaphson {
  
private static final long serialVersionUID = 1L;
  
  protected IVector s;
  protected IVector f_coh;
  double ft;
  protected IVector r_Zi;
  protected IVector q_Zi;
  protected IVector initial_q_Zi;
  protected IVector dq_Zi;
  double delta_lambda_Zi;
  protected IMatrix A_Zi;
  
  public StandardNewtonRaphsonWithZeroSIFCondition() {
    super();
    ft = 0;
  }

  public StandardNewtonRaphsonWithZeroSIFCondition(int numMaxIterations, double tolerance, byte convType) {
    super(numMaxIterations, tolerance, convType);
    ft = 0;
  }

  

  @SuppressWarnings("deprecation")
  @Override
  public void execute() throws Exception {
    x = assembler.getXu();
    initialX = x;
    dx = new IVector(x.getSize());
    
    ///// TESTE
    q_Zi = assembler.getXu();
    initial_q_Zi = q_Zi;
    dq_Zi = new IVector(q_Zi.getSize());
    ///// TESTE
    
    dxp = new IVector(x.getSize());
    dxq = new IVector(x.getSize());
    s = new IVector(x.getSize());
    this.setFt();

    r = new IVector(getProportionalLoad());
    r.scale(loadFactorTotal);
    r.add(getConstantLoad());
    
    ///// TESTE
    r_Zi = new IVector(x.getSize() + 1);
    for (int i = 0; i < x.getSize(); i++) {
      r_Zi.setElement(i, (1.0 * loadFactorTotal * getProportionalLoad().getElement(i)) + getConstantLoad().getElement(i));
    }
    A_Zi = new IMatrix(r_Zi.getSize(), r_Zi.getSize());
    ///// TESTE

    f = new IVector(r.getSize());
    q = new IVector(r.getSize());

    solverAdapter.setAssembler(assembler);
    solverAdapter.setSolverType(this.solverType);
    solverAdapter.initIterationSolverVariables();

    stepCount++;

    for (int j = 0; j < numMaxIterations; j++) {
      
      if (toleranceControl.isControled()) {
        tolerance = toleranceControl.getTolerance(tolerance, j);
      }
      
      if (equilibriumType == (byte) 1) {
        this.cuu = assembler.getIncrementalCuu();
      } else if (equilibriumType == (byte) 2) {
        this.cuu = assembler.getTotalCuu();
      } else if (equilibriumType == (byte) 3) {
        this.cuu = assembler.getCuu();
      } else {
        this.cuu = assembler.getIncrementalCuu();
      }
      
      this.computeAveragedS();
      ////
      //double sigmaTest = s.dot(x);
      double sigmaTest = s.dot(q_Zi);
      System.out.println("Sigma from S calculus = " + sigmaTest);
      ////
      
      this.getXpAndXq();
      
      is.setIterationCounter(currentIteration);
      double lf;
      if (currentIteration == 1) {
        lf = is.getPredictor();
      } else {
        lf = this.getCorrector();
      }
      
      this.assignStepState(lf);
      
      //compute Q
      this.residue();
      
      setConvergence();
      this.hasChanged();
      this.setChanged();
      this.notifyObservers();
      if (!convResult) {
        currentIteration++;
      } else {
        this.initialLoadFactor = this.loadFactorTotal;
        this.initialX = this.x;
        ///// TESTE
        this.initial_q_Zi = this.q_Zi;
        ///// TESTE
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
   * Evaluates XP and XQ.
   **/
  protected void getXpAndXq() {
    LinearEquationSystems sel = new LinearEquationSystems(this.solverType);
    sel.setSystem(cuu, p);
    sel.solveEquations();
    dxp = sel.getXVector();

    sel.setBVector(q);
    sel.solveEquations();
    dxq = sel.getXVector();
    
    ///// TESTE
    for (int i = 0; i < q_Zi.getSize(); i++) { 
      for (int j = 0; j < q_Zi.getSize(); j++) {
        A_Zi.setElement(i, j, cuu.getElement(i, j));
      }
    }
    for (int i = 0; i < q_Zi.getSize(); i++) {
      A_Zi.setElement(i, q_Zi.getSize(), -1.0 * p.getElement(i));
    }
    for (int i = 0; i < q_Zi.getSize(); i++) {
      A_Zi.setElement(q_Zi.getSize(), i, -1.0 * s.getElement(i));
    }
    sel.setSystem(A_Zi, r_Zi);
    sel.solveEquations();
    IVector dq_Zi_Aux = sel.getXVector();
    for (int i = 0; i < q_Zi.getSize(); i++) {
      dq_Zi.setElement(i, dq_Zi_Aux.getElement(i));
    }
    delta_lambda_Zi = dq_Zi_Aux.getElement(q_Zi.getSize());
    System.out.println("delta_Lambda = " + delta_lambda_Zi);
    ///// TESTE
  }
  
  @Override
  public void assignStepState(double lambda) {
    solverAdapter.assignAndUpdateSolverVariables(lambda);
    dx.add(dxp.scale2(lambda), dxq);
    x.add(dx);
    assembler.setXu(x);
    r.add(p.scale2(lambda));
    
    ///// TESTE
    q_Zi.add(dq_Zi);
    assembler.setXu(q_Zi);
    for (int i = 0; i < q_Zi.getSize(); i++) {
      r_Zi.setElement(i, r_Zi.getElement(i) + lambda * p.getElement(i));
    } 
    ///// TESTE
    
    loadFactorTotal += lambda;
    System.out.println("Lambda = " + loadFactorTotal);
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
    //double lambda = (ft - IVector.mul(s, x.add2(dxq))) / (IVector.mul(s, dxp));
    double lambda = delta_lambda_Zi;
    return lambda;
  }
  
  public void residue() throws Exception {
    this.f = assembler.getFp();
    q.sub(r, this.f);
    
    ///// TESTE
    for (int i = 0; i < q_Zi.getSize(); i++) {
      r_Zi.setElement(i, r_Zi.getElement(i) - (this.f.getElement(i)));
    }
    r_Zi.setElement(q_Zi.getSize(), r_Zi.getElement(q_Zi.getSize()) + ft - s.dot(q_Zi)); 
    ///// TESTE
  }
}

