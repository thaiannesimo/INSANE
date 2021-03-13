package br.ufmg.dees.insane.solution.step;

import br.ufmg.dees.insane.materialmedia.material.ConcreteCohesiveCrack;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.SurfaceDiscontinuityByGfem;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.solution.iterativestrategy.PivotSignControl;
import br.ufmg.dees.insane.solution.iterativestrategy.SignControl;
import br.ufmg.dees.insane.solution.solveradapter.GfemSolverAdapter;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.LinearEquationSystems;

import java.util.ListIterator;

public class StandardNewtonRaphsonForCohesiveCracks2 extends StandardNewtonRaphson {
  
  private static final long serialVersionUID = 1L;

  protected IVector u;
  protected IVector del_u;
  protected IVector u_old;
  protected IVector f_ext_f;
  protected IVector f_int_P;
  protected IVector f_coh;
  protected IVector s;
  protected IMatrix k;
  protected IMatrix kt;
  protected IMatrix ktcoh;
  protected int nCrackTipElms;
  protected SignControl signControl;

  public StandardNewtonRaphsonForCohesiveCracks2() {
    this.loadFactorTotal = 0.0;
    this.convResult = false;
    this.loadFactorMultiplier = 1.0;
    if (this.solverAdapter == null) {
      this.solverAdapter = new GfemSolverAdapter();
    }
  }

  public StandardNewtonRaphsonForCohesiveCracks2(int numMaxIterations, double tolerance, byte convType) {
    this.numMaxIterations = numMaxIterations;
    this.tolerance = tolerance;
    this.convType = convType;
    this.loadFactorTotal = 0.0;
    this.convResult = false;
    loadFactorMultiplier = 1.0;
    if (this.solverAdapter == null) {
      this.solverAdapter = new GfemSolverAdapter();
    }
  }

  @Override
  public void execute() throws Exception {
    double ft = 0;
    ListIterator<Material> materials = assembler.getModel().getMaterialsList().listIterator();
    while (materials.hasNext()) {
      Material material = materials.next();
      if (material instanceof ConcreteCohesiveCrack) {
        ft = material.getMaterialValues(ConcreteCohesiveCrack.TENSILE_STRENGTH);
      }
    }
    
    nCrackTipElms = 0;
    ListIterator<Element> elements = assembler.getModel().getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      if (element.getElementValues().containsKey("CRACK_TIP_POINTS")) {
        nCrackTipElms++;
      }
    }
    
    SurfaceDiscontinuityByGfem surfaceDiscontinuity = ((GFemModel) assembler.getModel()).getDiscontinuities2().get(0);
    boolean isMultiplePointsComputation = surfaceDiscontinuity.isComputeCohesiveCrackTipNodalStressesInMultiplePoints();
    
    x = assembler.getXu();
    u = new IVector(x);
    del_u = new IVector(x.getSize());
    u_old = new IVector(u);
    f_ext_f = p; //external force
    q = new IVector(x.getSize());
    r = new IVector(x.getSize() + 1); // residual force
    
    Convergence conv = new Convergence(tolerance);
    double deltaLambda = this.getLoadFactorMultiplier();
    double su; 

    solverAdapter.setAssembler(assembler);
    solverAdapter.setSolverType(this.solverType);
    solverAdapter.initIterationSolverVariables();
    LinearEquationSystems sel = new LinearEquationSystems(this.solverType);

    stepCount++;
    currentIteration = 1;
    for (int j = 0; j < numMaxIterations; j++ ) {
      if (toleranceControl.isControled()) {
        tolerance = toleranceControl.getTolerance(tolerance, j);
      }
      
      this.k = assembler.getIncrementalCuu();
      this.ktcoh = assembler.getCohesiveIncrementalCuu();
      this.kt = new IMatrix(k.getNumRow(), k.getNumCol());
      kt.add(k, ktcoh);
      //kt.sub(k, ktcoh);
      
      if (currentIteration == 1) {
        
        /*signControl = new PivotSignControl(kt);
        double sign = signControl.getSign();
        deltaLambda = deltaLambda * sign;*/
        
        sel.setSystem(kt, f_ext_f); 
        sel.solveEquations();
        IVector deltaU = sel.getXVector();
        del_u.set(deltaU.scale2(deltaLambda));
      } else {
        IMatrix jac = new IMatrix(k.getNumRow() + 1, k.getNumCol() + 1);
        for (int lin = 0; lin < k.getNumRow(); lin++) {
          for (int col = 0; col < k.getNumCol(); col++) {
            jac.setElement(lin, col, kt.getElement(lin, col));
          }
        }

        for (int lin = 0; lin < k.getNumRow(); lin++) {
          jac.setElement(lin, k.getNumCol(), -1.0 * f_ext_f.getElement(lin)); 
        }

        s = assembler.getS().get(0);
        if (nCrackTipElms > 0 && isMultiplePointsComputation) {
          s.scale((1.0 / (double) nCrackTipElms));
        }

        for (int col = 0; col < s.getSize(); col++) {
          jac.setElement(s.getSize(), col, -1.0 * s.getElement(col));
        }

        sel.setSystem(jac, r); 
        sel.solveEquations();
        IVector deltaUeDeltaLambda = sel.getXVector();
        deltaUeDeltaLambda.negate();

        for (int lin = 0; lin < del_u.getSize(); lin++) {
          del_u.setElement(lin, deltaUeDeltaLambda.getElement(lin));
        }

        deltaLambda = deltaUeDeltaLambda.getElement(deltaUeDeltaLambda.getSize() - 1);
      }
      
      u.add(u_old, del_u); 
      x.set(u);
      assembler.setXu(x);
      loadFactorTotal = loadFactorTotal + deltaLambda;
      
      f_int_P = assembler.getFp(); //internal force
      f_coh = assembler.getCohesiveFp(); //cohesive force
      IVector f_total = new IVector(f_int_P.getSize());
      f_total.add(f_int_P, f_coh);
      //f_total.sub(f_int_P, f_coh);
      
      s = assembler.getS().get(0);
      if (nCrackTipElms > 0 && isMultiplePointsComputation) {
        s.scale((1.0 / (double) nCrackTipElms));
      }
      su = s.dot(u);
      
      for (int lin = 0; lin < x.getSize(); lin++) {
        //r.setElement(lin, f_int_P.getElement(lin) - (loadFactorTotal * (f_ext_f.getElement(lin))) + f_coh.getElement(lin));
        r.setElement(lin, f_total.getElement(lin) - (loadFactorTotal * (f_ext_f.getElement(lin))));
      }
      if (nCrackTipElms > 0) {
        r.setElement(r.getSize() - 1, ft - su);
      }
      
      u_old.set(u);
      
      for (int lin = 0; lin < x.getSize(); lin++) {
        //q.setElement(lin, f_int_P.getElement(lin) - (loadFactorTotal * (f_ext_f.getElement(lin))) + f_coh.getElement(lin));
        q.setElement(lin, f_total.getElement(lin) - (loadFactorTotal * (f_ext_f.getElement(lin))));
      }
      
      
      
      //convResult = conv.checkConvergence(q, f_int_P);
      convResult = conv.checkConvergence(q, f_total);
      this.currentError = conv.getError();
      
      this.hasChanged();
      this.setChanged();
      this.notifyObservers();
      
      if (!convResult) {
        currentIteration++;
      } else {
        return;
      }
    } 
  }

}
