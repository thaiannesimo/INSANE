package br.ufmg.dees.insane.solution.step;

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
import br.ufmg.dees.insane.util.loads.LoadCase;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.loads.PointLoad;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;

/**
 * This class overrides the init method to add the pressure load according to the phase-field model at the beginning of each load step
 * @author Eduarda Ferreira
 * @since July, 2022
 */

public class PhaseFieldBoundConstrainedNewtonRaphsonStaggeredSolverPressureLoad extends PhaseFieldBoundConstrainedNewtonRaphsonStaggeredSolver{
	private static final long serialVersionUID = 1L;
	protected IVector aux;
	protected IVector initialLoad;
	protected double initialPressure;
	protected IVector auxPressure;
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
	    
	    ProblemDriver probDriver = assembler.getModel().getProblemDriver();
	    
	    if (stepCount==0) {
	    	initialLoad = getProportionalLoad();
	    	initialPressure = ((PhaseFieldPhysicallyNonLinearPressureLoad)probDriver).getPressureLoadValue();
	    	
	    	((PhaseFieldPhysicallyNonLinearPressureLoad)probDriver).setPressureLoadValue(0.0);
	    	auxPressure = new IVector(((PhaseFieldFemAssembler)assembler).getPressureLoad());
	    	this.convergePhaseField();
	    	((PhaseFieldPhysicallyNonLinearPressureLoad)probDriver).setPressureLoadValue(initialPressure);
	    }
	       
	    r = new IVector(initialLoad);
	    //scalePressureLoad();
	    r.add(((PhaseFieldFemAssembler)assembler).getPressureLoad()); //apply PressureLoad as ProportionalLoad
	    aux = new IVector(x.getSize()); //apply PressureLoad as ProportionalLoad
	    aux.add(initialLoad,((PhaseFieldFemAssembler)assembler).getPressureLoad()); //apply PressureLoad as ProportionalLoad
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
	  
	@Override
	  public void execute() throws Exception {
	    super.execute();
	    ((PhaseFieldFemAssembler)assembler).calculateCrackLength();
	  }

	
	protected boolean checkPfGradients(Element e, ProblemDriver probDriver) throws Exception{
		
		AnalysisModel analysisModel = e.getAnalysisModel();
		ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
		IVector nablaPhiTotal = new IVector(analysisModel.getDominion());
		
		while (gns.hasNext()) {

			Degeneration degeneration = gns.next();
			IVector def = ((PhaseFieldPhysicallyNonLinearPressureLoad) probDriver).calculatesPfGradients(e, degeneration, analysisModel);
			IVector nablaPhi = ((PhaseFieldPhysicallyNonLinearPressureLoad) probDriver).getReducedPhaseFieldGradient(analysisModel, def);
			nablaPhiTotal.add(nablaPhi);
		}
		if(nablaPhiTotal.norm()==0) {
			return false;
		} else {
			return true;
		}
	}
	
}
