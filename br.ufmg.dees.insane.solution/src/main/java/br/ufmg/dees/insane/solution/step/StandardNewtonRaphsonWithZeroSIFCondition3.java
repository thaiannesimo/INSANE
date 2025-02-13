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

public class StandardNewtonRaphsonWithZeroSIFCondition3 extends StandardNewtonRaphson {
private static final long serialVersionUID = 1L;
  
  protected IVector s;
  double ft;
  protected IVector r_ZB;
  protected IVector ref_ZB;
  protected IVector f_ext_ZB;
  protected IVector f_int_ZB;
  protected IVector f_coh_ZB;
  protected IVector q_ZB;
  protected IVector qe_ZB;
  protected IVector initial_q_ZB;
  protected IVector dq_ZB;
  protected IVector dqb_ZB;
  double delta_lambda_ZB;
  protected IMatrix K_ZB;
  protected IMatrix K_coh_ZB;
  protected LinearEquationSystems sel;
  protected SurfaceDiscontinuityByGfem sD;
  
  public StandardNewtonRaphsonWithZeroSIFCondition3() {
    super();
    ft = 0;
    delta_lambda_ZB = 0;
  }

  public StandardNewtonRaphsonWithZeroSIFCondition3(int numMaxIterations, double tolerance, byte convType) {
    super(numMaxIterations, tolerance, convType);
    ft = 0;
    delta_lambda_ZB = 0;
  }

  @SuppressWarnings("deprecation")
  @Override
  public void execute() throws Exception {
    this.sD = (SurfaceDiscontinuityByGfem)((GFemModel) assembler.getModel()).getDiscontinuities2().get(0);
    boolean cohesivePropagationWasStarted = sD.getCohesivePropagationWasStarted();
    x = assembler.getXu();
    q_ZB = assembler.getXu();
    initial_q_ZB = q_ZB;
    initialX = q_ZB;
    dq_ZB = new IVector(q_ZB.getSize());
    dqb_ZB = new IVector(q_ZB.getSize());
    s = new IVector(q_ZB.getSize());
    this.setFt();
    
    r = new IVector(getProportionalLoad());
    r.scale(loadFactorTotal);
    r.add(getConstantLoad());
    q = new IVector(r.getSize());

    r_ZB = new IVector(q_ZB.getSize());
    ref_ZB = new IVector(getProportionalLoad());
    ref_ZB.scale(loadFactorTotal);
    ref_ZB.add(getConstantLoad()); 
    
    f_ext_ZB = this.getProportionalLoad();
    
    f_int_ZB = new IVector(q_ZB.getSize());
    f_coh_ZB = new IVector(q_ZB.getSize());
    K_ZB = new IMatrix(q_ZB.getSize(), q_ZB.getSize());
    K_coh_ZB = new IMatrix(q_ZB.getSize(), q_ZB.getSize());
    q = new IVector(q_ZB.getSize());
    qe_ZB = new IVector(q_ZB.getSize());
    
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
        K_ZB = assembler.getIncrementalCuu();
        K_coh_ZB = assembler.getCohesiveIncrementalCuu();
      } catch (Exception e) {
        // TODO Auto-generated catch block
        e.printStackTrace();
      }
      
      if (cohesivePropagationWasStarted) {
        this.computeAveragedS();
      } 
      
      //double sigmaTest = s.dot(q_ZB);
      //System.out.println("Sigma from S calculus = " + sigmaTest);
      
      this.getDqAndDelta_Lambda();
      
      is.setIterationCounter(currentIteration);
      double lf;
      if (currentIteration == 1 && !cohesivePropagationWasStarted) {
        lf = is.getPredictor();
      } else {
        lf = this.getCorrector();
      }
      
      this.assignStepState(lf);

      this.residue();
      
      setConvergence();
      this.hasChanged();
      this.setChanged();
      this.notifyObservers();
      if (!convResult) {
        currentIteration++;
      } else {
        this.initialLoadFactor = this.loadFactorTotal;
        this.initial_q_ZB = this.q_ZB;
        this.initialX = this.q_ZB;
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
    boolean cohesivePropagationWasStarted = ((SurfaceDiscontinuityByGfem)((GFemModel) assembler.getModel()).getDiscontinuities2().get(0)).getCohesivePropagationWasStarted();
    if (currentIteration == 1 && !cohesivePropagationWasStarted ) {
      double lf = 1.0;
      try {
        lf = is.getPredictor();
      } catch (Exception e) {
        // TODO Auto-generated catch block
        e.printStackTrace();
      }
      sel.setSystem(K_ZB, f_ext_ZB.scaleVector(lf));
      sel.solveEquations();
      dq_ZB = sel.getXVector();
    } else {
      IMatrix KT_ZB = K_ZB.sub2(K_coh_ZB);
      sel.setSystem(KT_ZB.scale2(-1.0), r_ZB);
      sel.solveEquations();
      dqb_ZB = sel.getXVector();
      
      sel.setSystem(KT_ZB, f_ext_ZB);
      sel.solveEquations();
      qe_ZB = sel.getXVector();
      
      double sqe_ZB = s.dot(qe_ZB);
      if (sqe_ZB == 0) {
        delta_lambda_ZB = 0;
      } else {
        delta_lambda_ZB = (ft - s.dot(q_ZB.add2(dqb_ZB))) / (sqe_ZB);
        dq_ZB.set(dqb_ZB.add2(qe_ZB.scale2(delta_lambda_ZB)));
      }
    }
    //System.out.println("delta_Lambda = " + delta_lambda_ZB);
    //System.out.println("delta_q = " + dq_ZB.toString());
  }
  
  @Override
  public void assignStepState(double lambda) {
    solverAdapter.assignAndUpdateSolverVariables(lambda);
    q_ZB.add(dq_ZB);
    assembler.setXu(q_ZB);
    x.set(q_ZB);
    r.add(p.scale2(lambda));
    ref_ZB.add(p.scale2(lambda));
    loadFactorTotal += lambda;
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
    return delta_lambda_ZB;
  }
  
  @Override
  public void residue() throws Exception {
    boolean cohesivePropagationWasStarted = ((SurfaceDiscontinuityByGfem)((GFemModel) assembler.getModel()).getDiscontinuities2().get(0)).getCohesivePropagationWasStarted();
    if (cohesivePropagationWasStarted) {
      f_coh_ZB = assembler.getCohesiveFp();
      f_int_ZB = assembler.getFp();
      //f_int_ZB = K_ZB.mul(q_ZB);
      this.f = f_int_ZB.sub2(f_coh_ZB);
      r_ZB.sub(this.f, ref_ZB);
      //r_ZB.sub(this.f ,f_ext_ZB.scale2(loadFactorTotal));
    } else {
      this.f = assembler.getFp();
      q.sub(r, this.f);
    }
  }
  
  @Override
  public void setConvergence() {
    double aux1 = 0;;
    double aux2 = 0;
    boolean cohesivePropagationWasStarted = ((SurfaceDiscontinuityByGfem)((GFemModel) assembler.getModel()).getDiscontinuities2().get(0)).getCohesivePropagationWasStarted();
    if (cohesivePropagationWasStarted) {
      aux1 = dq_ZB.dot(dq_ZB);
      aux2 = q_ZB.dot(q_ZB);
    } else {
      aux1 = q.dot(q);
      aux2 = r.dot(r);
    }
    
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
