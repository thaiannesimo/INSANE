package br.ufmg.dees.insane.solution.step;

import br.ufmg.dees.insane.assembler.PhaseFieldFemAssembler;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.ListIterator;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.assembler.PhaseFieldAssembler;
import br.ufmg.dees.insane.assembler.PhaseFieldFemAssembler;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.PhaseFieldStaggeredConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.GeometricCrackFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldmaterial.PhaseFieldGeneralMaterial;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.load.ElementAreaLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementLoad;
import br.ufmg.dees.insane.model.femmodel.load.FemLoading;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.solution.iterativestrategy.IterativeStrategy;
import br.ufmg.dees.insane.model.femmodel.problemdriver.PhaseFieldPhysicallyNonLinearPressureLoad;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

public class PhaseFieldBoundConstrainedNewtonRaphsonStaggeredSolverVolumeDriven extends PhaseFieldBoundConstrainedNewtonRaphsonStaggeredSolver{
	
	protected IVector initialLoad;
	protected IVector initialLoadConst;
	protected IVector aux;
	double Vfp;
	double Pressure;
	double FlowRate=1e-3;
	
	public PhaseFieldBoundConstrainedNewtonRaphsonStaggeredSolverVolumeDriven() {
		super();
	}
	
	@Override
	public void init() throws Exception {
	    x = new IVector(assembler.getSizeOfXu());
		  //x = assembler.getXu();
	    initialX = x;
	    dx = new IVector(x.getSize());
	    dxp = new IVector(x.getSize());
	    dxq = new IVector(x.getSize());
	    
	    ProblemDriver probDriver = assembler.getModel().getProblemDriver();
	    ((PhaseFieldPhysicallyNonLinearPressureLoad)probDriver).setPressureLoadValue(1.0);
	    if (stepCount==0) {
	    	
	    	initialLoad = getProportionalLoad();
	    	initialLoadConst = getConstantLoad();

	    }
	       
	    r = new IVector(initialLoad);

	    r.add(((PhaseFieldAssembler) assembler).getPressureLoad()); //apply PressureLoad as ProportionalLoad

	    aux = new IVector(x.getSize()); //apply PressureLoad as ProportionalLoad
	    aux.add(initialLoad,((PhaseFieldAssembler) assembler).getPressureLoad()); //apply PressureLoad as ProportionalLoad
	    this.setProportionalLoad(aux); //apply PressureLoad as ProportionalLoad 
	    //r.scale(loadFactorTotal);
	    
	    r.add(initialLoadConst);
	    
//	    r.add(((PhaseFieldFemAssembler) assembler).getPressureLoad());//apply PressureLoad as ConstantLoad
//	    aux = new IVector(x.getSize()); //apply PressureLoad as ConstantLoad
//	    aux.add(initialLoadConst,((PhaseFieldFemAssembler) assembler).getPressureLoad()); //apply PressureLoad as ConstantLoad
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
	
	@Override
	  public void execute() throws Exception {
		stageXFi = ((PhaseFieldAssembler) assembler).getXufi();
		
	    this.init();
	    this.setPredictorState();
	    currentGlobalIteration = 1;
	    
	    for (int i = 0; i < numMaxIterations; i++) {
	      //Converge displacement (displacements for a unit pressure load)
	      this.convergeDisplacements();
	      if (!convResultDisp) {
	        convResult = false;
	        break;
	      }
	      
	      // Volume of fracture due to unit pressure load
	      Vfp = (((PhaseFieldFemAssembler) assembler).calculateVfp());
	      
	      // Update pressure
	      Pressure = (FlowRate*loadFactorTotal)/Vfp;
	      ProblemDriver probDriver = assembler.getModel().getProblemDriver();
	      ((PhaseFieldPhysicallyNonLinearPressureLoad)probDriver).setPressureLoadValue(Pressure);
	      
	      // Update displacement
	      x = x.scale2(Pressure); //ERRADO!
	      assembler.setXu(x);
	      
	      //Converge phase-field
	      this.convergePhaseField();
	      if (!convResultFi) {
	        convResult = false;
	        break;
	      }
	      
	      //Verify the global convergence
	      this.residue();
	      this.getXpAndXq();
	      this.assignStepState(is.getCorrector());
	      this.setBothConvergence();
	      currentGlobalIteration++;
	      if (bothConvergence) {
	        convResult = true;
	        currentGlobalIteration = 1;
	        return;
	      }
	    }
	    if (!bothConvergence) {
	      convResult = false;
	    }
	  }
	
}
