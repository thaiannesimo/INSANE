package br.ufmg.dees.insane.solution.step;

import java.util.ArrayList;
import java.util.ListIterator;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.PhaseFieldStaggeredConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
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
	    
	    IterativeStrategy iterativeStrategy=this.getIterativeStrategy();
	    if (iterativeStrategy.getStep().getLabel()==1) {
	    	initialLoad = getProportionalLoad();
	    }
	    
	    r = new IVector(initialLoad);
	    r.add(getPressureLoad()); //apply PressureLoad as ProportionalLoad
	    aux = new IVector(x.getSize()); //apply PressureLoad as ProportionalLoad
	    aux.add(initialLoad,getPressureLoad()); //apply PressureLoad as ProportionalLoad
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
	
	public IVector getPressureLoad() throws Exception {
		
		Model model = assembler.getModel();
		ProblemDriver probDriver = model.getProblemDriver();
		IVector PressureLoad = new IVector(assembler.getSizeOfXu());
		ListIterator<Element> elements = model.getElementsList().listIterator();
		
		//ArrayList <Element> eWithPressure = new ArrayList<Element>();
		while (elements.hasNext()){
			Element e = elements.next();
			
			IVector ePressureLoad = this.getElementPressureLoad(e, probDriver);
			
			e.setElementValues("PressureLoad", ePressureLoad);
			
			int[] redEquations=this.getElementEquations(e, model);
		    for (int i = 0; i < e.getNumberOfDegreesOfFreedom(); i++) {
		    	int a = redEquations[i];
		    	if (a > 0) {
		        	PressureLoad.setElement(a - 1, PressureLoad.getElement(a - 1) + ePressureLoad.getElement(i));
		      	}
		    }
		}
		
		return PressureLoad;
		
	}
	
	public IVector getElementPressureLoad(Element e,ProblemDriver probDriver) throws Exception {
		
		AnalysisModel analysisModel = e.getAnalysisModel();
		IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
		Shape shape = e.getShape();
		ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
		IVector ePressureLoad = new IVector(e.getNumberOfDegreesOfFreedom());
		
		while (gns.hasNext()) {

			Degeneration degeneration = gns.next();
			double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
			IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
			IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
			IVector def = ((PhaseFieldPhysicallyNonLinearPressureLoad) probDriver).calculatesPfGradients(e, degeneration, analysisModel);
			IVector nablaPhi = ((PhaseFieldPhysicallyNonLinearPressureLoad) probDriver).getReducedPhaseFieldGradient(analysisModel, def);
			
			double norm = nablaPhi.norm();
			if (!(norm==0)) {
				nablaPhi.scale(1/norm);
			}
			
			IVector dirX = shapeFunction.scale2(nablaPhi.getElement(0));
			IVector dirY = shapeFunction.scale2(nablaPhi.getElement(1));
			IVector dirXY = new IVector(dirX.getSize() + dirY.getSize());
			
			for (int i = 0; i < shapeFunction.getSize(); i++) {
				 dirXY.setElement(2*i, dirX.getElement(i));
				 dirXY.setElement(2*i+1, dirY.getElement(i));
			}
			
			double intFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
		    double weight = degeneration.getRepresentation().getWeight();
		    double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
		    double coeff = e.getElmCoefficient();
		    dirXY.scale(intFactor * weight * jac * coeff);
			ePressureLoad.add(dirXY);
		}
		
		ePressureLoad.scale(((PhaseFieldPhysicallyNonLinearPressureLoad)probDriver).getPressureLoadValue());//Pressure
		ePressureLoad.scale(-1.0);
		return ePressureLoad;
	}

	
	protected int[] getElementEquations(Element e, Model model) {
		    int[] equations = new int[e.getNumberOfDegreesOfFreedom()];
		    ElementNode node;
		    ListIterator<ElementNode> nodes = e.getIncidence().listIterator();
		    int i = 0;
		    while (nodes.hasNext()) {
		      node = nodes.next();
		      int nDof = node.getDofLables().getSize();
		      for (int j = 0; j < nDof; j++) {
		        if (nDof == model.getGlobalAnalysisModel().getNumberOfDof(1)) {
		          equations[j + i] = node.getNodeValues(Node.EQUATIONS).getIntPointValue(node.getGlobalDofIndexes().getIntPointValue(j));
		        } else {
		          equations[j + i] = node.getNodeValues(Node.EQUATIONS).getIntPointValue(j);
		        }
		      }
		      i += nDof;
		    }
		    return equations;
	}
	
}
