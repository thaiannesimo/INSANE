package br.ufmg.dees.insane.solution.step;

import br.ufmg.dees.insane.assembler.PhaseFieldFemAssembler;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * This class overides the init to add the pressure load according to the phase-field model at the beginning of each load step
 * @author Eduarda Ferreira
 * @since July, 2022
 */

public class PhaseFieldBoundConstrainedNewtonRaphsonStaggeredSolverPressureLoad extends PhaseFieldBoundConstrainedNewtonRaphsonStaggeredSolver{
	private static final long serialVersionUID = 1L;
	protected IVector aux;
	protected IVector initialLoad;
	//public ArrayList<Element> eWithPressure;
	
	public PhaseFieldBoundConstrainedNewtonRaphsonStaggeredSolverPressureLoad() {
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
	    	//initialPressure = ((PhaseFieldPhysicallyNonLinearPressureLoad) probDriver).getPressureLoadValue().
	    }
	    
	    r = new IVector(initialLoad);
	    r.add(((PhaseFieldFemAssembler) assembler).getPressureLoad()); //apply PressureLoad as ProportionalLoad
	    aux = new IVector(x.getSize()); //apply PressureLoad as ProportionalLoad
	    aux.add(initialLoad,((PhaseFieldFemAssembler) assembler).getPressureLoad()); //apply PressureLoad as ProportionalLoad
	    this.setProportionalLoad(aux); //apply PressureLoad as ProportionalLoad
	    
	    r.scale(loadFactorTotal);
	    
	    r.add(getConstantLoad());
	    
//	    r.add(getPressureLoad());//apply PressureLoad as ConstantLoad
//	    aux = new IVector(x.getSize()); //apply PressureLoad as ConstantLoad
//	    aux.add(getConstantLoad(),getPressureLoad()); //apply PressureLoad as ConstantLoad
//	    this.setConstantLoad(aux); //apply PressureLoad as ConstantLoad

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
