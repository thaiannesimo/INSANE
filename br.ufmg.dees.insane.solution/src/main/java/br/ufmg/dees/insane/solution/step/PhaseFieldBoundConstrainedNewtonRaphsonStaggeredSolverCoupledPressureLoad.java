package br.ufmg.dees.insane.solution.step;

import br.ufmg.dees.insane.assembler.coupledmeshfreefem.PhaseFieldCoupledSmoothedMeshfreeFemAssemblerSparse;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

public class PhaseFieldBoundConstrainedNewtonRaphsonStaggeredSolverCoupledPressureLoad extends PhaseFieldBoundConstrainedNewtonRaphsonStaggeredSolverCoupled {

  private static final long serialVersionUID = 1L;
  protected IVector aux;
  protected IVector initialLoad;
  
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
      } else {
        r = new IVector(x.getSize());
      }
      
      //r = new IVector(initialLoad);
      r.add(((PhaseFieldCoupledSmoothedMeshfreeFemAssemblerSparse) assembler).getPressureLoad()); //apply PressureLoad as ProportionalLoad
      aux = new IVector(x.getSize()); //apply PressureLoad as ProportionalLoad
      //aux.add(initialLoad,((PhaseFieldCoupledSmoothedMeshfreeFemAssemblerSparse) assembler).getPressureLoad()); //apply PressureLoad as ProportionalLoad
      aux.add(((PhaseFieldCoupledSmoothedMeshfreeFemAssemblerSparse) assembler).getPressureLoad()); //apply PressureLoad as ProportionalLoad
      this.setProportionalLoad(aux); //apply PressureLoad as ProportionalLoad
      
      r.scale(loadFactorTotal);
      
      //r.add(getConstantLoad());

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
