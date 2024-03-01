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
import br.ufmg.dees.insane.solution.iterativestrategy.LoadControl;
import br.ufmg.dees.insane.model.femmodel.problemdriver.PhaseFieldPhysicallyNonLinearPressureLoad;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
//CLASSE EM FASE DE TESTES
public class PhaseFieldBoundConstrainedNewtonRaphsonStaggeredSolverVolumeDriven extends PhaseFieldBoundConstrainedNewtonRaphsonStaggeredSolver{
	
	protected IVector initialLoad;
	protected IVector initialLoadConst;
	protected IVector aux;
	double Vfp;
	double pressure;
	double flowRate=1e-4;
	
  protected IVector xFiInit;
  protected IVector xFiFinal;
  protected IVector xInit;
  protected IVector xFinal;
  protected IVector dxGlobalIteration;
  protected double pressureInit;
  protected double pressureFinal;
  protected double checkPConvergence;
  //protected boolean convResultVolDriven;
  protected IVector teste;
	
	public PhaseFieldBoundConstrainedNewtonRaphsonStaggeredSolverVolumeDriven() {
		super();
	}
	
	@Override
	public void init() throws Exception {
	    //x = new IVector(assembler.getSizeOfXu());
		  x = assembler.getXu();
	    initialX = x;
	    dx = new IVector(x.getSize());
	    dxp = new IVector(x.getSize());
	    dxq = new IVector(x.getSize());
	    
	    ProblemDriver probDriver = assembler.getModel().getProblemDriver();
	    ((PhaseFieldPhysicallyNonLinearPressureLoad)probDriver).setPressureLoadValue(1.0);
	       
	    r = new IVector((((PhaseFieldAssembler) assembler).getPressureLoad()));

	    aux = new IVector(x.getSize()); //apply PressureLoad as ProportionalLoad
	    aux.set((((PhaseFieldAssembler) assembler).getPressureLoad())); //apply PressureLoad as ProportionalLoad
	    this.setProportionalLoad(aux); //apply PressureLoad as ProportionalLoad  
	    r.scale(loadFactorTotal);

	    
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
	
//	@Override
//	  public void execute() throws Exception {
//		stageXFi = ((PhaseFieldAssembler) assembler).getXufi();
//		
//	    this.init();
//	    pressure = 1;
//	    this.setPredictorState();
//	    currentGlobalIteration = 1;
//	    
//	    for (int i = 0; i < numMaxIterations; i++) {
//	      
//	      //Converge displacement (displacements for a unit pressure load)
//	      xInit = assembler.getXu();
//	      this.convergeDisplacements();
//	      xFinal = assembler.getXu();
//	      if (!convResultDisp) {
//	        convResult = false;
//	        break;
//	      }
//	      
//	      // Volume of fracture due to unit pressure load
//	      Vfp = (((PhaseFieldFemAssembler) assembler).calculateVfp());
//	      
//	      // Update pressure
//	      pressureInit = pressure;
//	      pressure = (flowRate*loadFactorTotal)/Vfp;
//	      pressureFinal = pressure;
//	      
//	      this.setProportionalLoad(p.scale2(pressure));
//	      ProblemDriver probDriver = assembler.getModel().getProblemDriver();
//	      ((PhaseFieldPhysicallyNonLinearPressureLoad)probDriver).setPressureLoadValue(pressure);
//	      
//	      // Update displacement
//	      dxGlobalIteration = new IVector(xFinal);
//	      dxGlobalIteration.sub(xInit);   
//	      dxGlobalIteration = dxGlobalIteration.scale2(pressure); //ERRADO!
//	      assembler.setXu(xInit.add2(dxGlobalIteration));
//	      
//	      this.displayPressureVolume();
//	      
//	      //Converge phase-field
//	      xFiInit = ((PhaseFieldAssembler) assembler).getXufi();
//	      this.convergePhaseField();
//	      xFiFinal = ((PhaseFieldAssembler) assembler).getXufi();
//	      if (!convResultFi) {
//	        convResult = false;
//	        break;
//	      }
//	      
//	      //Verify the global convergence
//	      this.residue();
//	      this.getXpAndXq();
//	      this.assignStepState(is.getCorrector());
//	      //this.assignStepState(1);
//	      //this.setBothConvergence();
//	      
//	      this.setVolDrivenConvergence();
//	      currentGlobalIteration++;
//	      if (bothConvergence) {
//	        convResult = true;
//	        this.displayPressureVolume();
//	        //currentGlobalIteration = 1;
//	        return;
//	      }
//	      
//	      //this.init();
//	      //this.setPredictorState();
//	      //stepCount--;
//	      
//	    }
//	    if (!bothConvergence) {
//	      convResult = false;
//	    }
//	  }
  /**
   * Sets the global convergence.
   */
  public void setVolDrivenConvergence() {
//    checkPConvergence = Math.abs((pressureFinal-pressureInit)/pressureFinal);
//    if(checkPConvergence < globalTolerance) {
//      bothConvergence = true;
//    }else {
//      bothConvergence = false;
//    }
    
//    Convergence conv = new Convergence(globalTolerance);
//    bothConvergence = conv.checkConvergence(xFiInit, xFiFinal);
    teste = new IVector(xFiFinal);
    teste.sub(xFiInit);
    checkPConvergence = teste.norm();
    if(checkPConvergence < globalTolerance) {
      bothConvergence = true;
    }else {
      bothConvergence = false;
    }
    
    DecimalFormat fmt = new DecimalFormat();
    DecimalFormatSymbols fsym = new DecimalFormatSymbols();
    fsym.setDecimalSeparator('.');
    fmt.setDecimalFormatSymbols(fsym);
    fmt.applyPattern("0.0000E00");
    System.out.println("LF = " + fmt.format(loadFactorTotal) + ", G. Ite. = " + currentGlobalIteration + ", G. Error = " + fmt.format(checkPConvergence));
  }
  
  public void displayPressureVolume() {
    DecimalFormat fmt = new DecimalFormat();
    DecimalFormatSymbols fsym = new DecimalFormatSymbols();
    fsym.setDecimalSeparator('.');
    fmt.setDecimalFormatSymbols(fsym);
    fmt.applyPattern("0.0000E00");
    System.out.println("Pressure = " + fmt.format(pressure));
    System.out.println("PressureI = " + fmt.format(pressureInit));
    System.out.println("PressureF = " + fmt.format(pressureFinal));
    System.out.println("Volume = " + fmt.format(flowRate*loadFactorTotal));
    System.out.println("Vfp = " + fmt.format(Vfp));
  }
  
//  protected void setPredictorState() throws Exception {
//
//    if (equilibriumType == (byte) 1) {
//      this.cuu = assembler.getIncrementalCuu();
//    } else if (equilibriumType == (byte) 2) {
//      this.cuu = assembler.getTotalCuu();
//    } else if (equilibriumType == (byte) 3) {
//      this.cuu = assembler.getCuu();
//    } else {
//      this.cuu = assembler.getIncrementalCuu();
//    }
//
//    this.getXpAndXq();
//    
//    is.setIterationCounter(currentIteration);
//    double lf;
//
//      if (is.getStep().getLabel() == 1) {
//        lf = is.getStep().getLoadFactorMultiplier() * this.getPredictorTest();
//      } else {
//        lf = this.getPredictorTest();
//      }
//    
//    this.assignStepState(lf);
//    
//    //compute Q
//    this.residue();
//  }
//  private Step step;
//  
//  
//  public double getPredictorTest() throws Exception{
//    //double lambda = is.getLambda();
//    double loadFactor = is.getLoadFactor();
//    //eqCtrl = this.getDisplacementControlEquation();
//    IVector xp = this.step.getDxp();
//    Vfp = (((PhaseFieldFemAssembler) assembler).calculateVfp(xp));
//    double lambda = (loadFactor/ Vfp);
//    return lambda;
//  }
//  
//  
//  protected void convergeDisplacements() throws Exception {
//    for (int j = 0; j < numMaxIterations; j++) {
//
//      setDispConvergence();
//      this.hasChanged();
//      this.setChanged();
//      this.notifyObservers();
//      if (convResultDisp) {
//        this.initialLoadFactor = this.loadFactorTotal;
//        this.initialX = this.x;
//        currentIteration = 1;
//        return;
//      } else {
//        currentIteration++;
//
//        if (toleranceControl.isControled()) {
//          tolerance = toleranceControl.getTolerance(tolerance, j);
//        }
//
//        if (equilibriumType == (byte) 1) {
//          this.cuu = assembler.getIncrementalCuu();
//        } else if (equilibriumType == (byte) 2) {
//          this.cuu = assembler.getTotalCuu();
//        } else if (equilibriumType == (byte) 3) {
//          this.cuu = assembler.getCuu();
//        } else {
//          this.cuu = assembler.getIncrementalCuu();
//        }
//
//        this.getXpAndXq();
//
//        is.setIterationCounter(currentIteration);
//        double lf = this.getCorrectorTest();
//
//        this.assignStepState(lf);
//
//        // compute Q
//        this.residue();
//
//      }
//    }
//
//  }
//  
//  public double getCorrectorTest() throws Exception {
//    //eqCtrl = i.getDisplacementControlEquation();
//    double control = is.getLoadFactorControl();
//    
//    IVector xp = this.step.getDxp();
//    Vfp = (((PhaseFieldFemAssembler) assembler).calculateVfp(xp));
//    
//    IVector xq = this.step.getDxq();
//    double Vfq = (((PhaseFieldFemAssembler) assembler).calculateVfp(xq));
//    double lambda = (-Vfq / Vfp);
//    lambda = lambda*control;
//    return lambda;
//  }
//  
}
