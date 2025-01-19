package br.ufmg.dees.insane.solution.step;

import br.ufmg.dees.insane.assembler.PhaseFieldFemAssembler;
import br.ufmg.dees.insane.assembler.coupledmeshfreefem.PhaseFieldCoupledSmoothedMeshfreeFemAssemblerSparse;
import br.ufmg.dees.insane.model.femmodel.problemdriver.PhaseFieldPhysicallyNonLinearPressureLoad;
import br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

public class PhaseFieldBoundConstrainedNewtonRaphsonStaggeredSolverCoupledPressureLoad extends PhaseFieldBoundConstrainedNewtonRaphsonStaggeredSolverCoupled {

  private static final long serialVersionUID = 1L;
  protected IVector aux;
  protected IVector initialLoad;
  protected double initialPressure;
  protected IVector auxPressure;
  
  public PhaseFieldBoundConstrainedNewtonRaphsonStaggeredSolverCoupledPressureLoad() {
    super();
  }
  
  @Override
  public void init() throws Exception {
      x = assembler.getXu();
      initialX = x;
      dx = new IVector(x.getSize());
      dxp = new IVector(x.getSize());
      dxq = new IVector(x.getSize());
      
     if (this.stepCount==0) {
        initialLoad = getProportionalLoad();
        r = new IVector(initialLoad);
        aux = new IVector(initialLoad);
      } else {
        IVector newInitialLoad = new IVector(x.getSize());
        newInitialLoad.add2(initialLoad, 0);
        r = new IVector(newInitialLoad);
        aux = new IVector(newInitialLoad);
      }
      
      //r = new IVector(initialLoad);
      r.add(((PhaseFieldCoupledSmoothedMeshfreeFemAssemblerSparse) assembler).getPressureLoad()); //apply PressureLoad as ProportionalLoad
      //aux = new IVector(x.getSize()); 
      aux.add(((PhaseFieldCoupledSmoothedMeshfreeFemAssemblerSparse) assembler).getPressureLoad()); 
      this.setProportionalLoad(aux); 
      
      r.scale(loadFactorTotal);
      
      r.add(getConstantLoad());

      f = new IVector(r.getSize());
      q = new IVector(r.getSize());

      solverAdapter.setAssembler(assembler);
      solverAdapter.setSolverType(this.solverType);
      solverAdapter.initIterationSolverVariables();

      stepCount++;
      
      
      if (globalTolerance == -1) {
        globalTolerance = tolerance;      
      }
  }
  
  
}
