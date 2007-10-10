package br.ufmg.dees.insane.parser;

import java.util.Observable;
import java.util.Observer;

import br.ufmg.dees.insane.model.femModel.FemModel;
import br.ufmg.dees.insane.model.postp.StepPostp;
import br.ufmg.dees.insane.solution.DynamicEquilibriumPath;
import br.ufmg.dees.insane.solution.ModalSuperposition;
import br.ufmg.dees.insane.solution.ModalVibration;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.solution.SteadyState;

/**
 * This class fill a PostpModel from a FemModel.
 * @author Samuel Silva Penna
 * @since 16/06/2006
 */
public class FemModelToPostpModel extends Observable implements Observer {

    private FemModel fem;
    private Solution solution;
    private StepPostp step;
    private int stepLabel;

    public FemModelToPostpModel(FemModel fem){
        this.fem = fem;
        this.step = new StepPostp();
    }

    public FemModelToPostpModel(FemModel fem,Solution solution){
        this.fem = fem;
        this.solution = solution;
        this.step = new StepPostp();
    }

    public StepPostp getStepPostp() throws Exception{
        NodalFemToGeoPostpModel parserN = new NodalFemToGeoPostpModel(fem);
        step.addGeoPostpModel(parserN.getGeoPostpModel());
        GaussFemlToGeoPostpModel parserG = new GaussFemlToGeoPostpModel(fem);
        step.addGeoPostpModel(parserG.getGeoPostpModel());
        setStepValues();
        return step;
    }

    public void setStepValues(){
        if(this.solution instanceof StaticEquilibriumPath){
            StaticEquilibriumPath s = (StaticEquilibriumPath)this.solution;
            this.step.setLabel(""+stepLabel);
            this.step.putStepValue(StepPostp.SOLUTION_TYPE,s.getClass().getSimpleName());
            this.step.putStepValue("NumMaxIterations",new Double(s.getChangeNumMaxIterations()));
            this.step.putStepValue("NumMaxSteps",new Double(s.getNumMaxSteps()));
            this.step.putStepValue("ChangeLoadFactor",new Double(s.getChangeLoadFactor()));
            this.step.putStepValue("FinalLoadFactor",new Double(s.getStep().getLoadFactorTotal()));
            this.step.putStepValue("FinalLoadFactor",new Double(s.getStep().getLoadFactorTotal()));
        } else if(this.solution instanceof SteadyState){
            SteadyState s = (SteadyState)this.solution;
            this.step.putStepValue("SolutionType",s.getClass().getSimpleName());
            this.step.setLabel(""+stepLabel);
        } else if(this.solution instanceof ModalVibration){
            ModalVibration s = (ModalVibration)this.solution;	    
            this.step.setLabel(""+stepLabel);
            this.step.putStepValue(StepPostp.SOLUTION_TYPE,s.getClass().getSimpleName());
            for(int i=0;i<s.getNaturalFrequencies().getSize();i++){
                this.step.putStepValue("NaturalFrequency-"+(i+1),s.getNaturalFrequencies().getElement(i));
            }
            this.step.putStepValue("NumModes",new Double(s.getNumberOfModes()));
        } else if(this.solution instanceof DynamicEquilibriumPath){
        	DynamicEquilibriumPath s = (DynamicEquilibriumPath)this.solution;       
        	this.step.setLabel(""+stepLabel);
            this.step.putStepValue(StepPostp.SOLUTION_TYPE,s.getClass().getSimpleName());
            this.step.putStepValue("Time",new Double(s.getCurrentStep()*s.getTimeStepLength()));
        }
        if (this.solution instanceof ModalSuperposition) {
        	ModalSuperposition s = (ModalSuperposition)this.solution;
        	this.step.putStepValue("Normalized Time",new Double(s.getNaturalFrequencies().getElement(0) * s.getCurrentStep()*s.getTimeStepLength() / (2*Math.PI)));
        }

    }

    public Solution getSolution() {
        return solution;
    }

    public void setSolution(Solution solution) {
        this.solution = solution;
    }

    //This class observe the femModel and is Observerd by parserHalfEdge 
    public void update(Observable o, Object arg)  {
        fem = (FemModel)o; 
        step = new StepPostp();
        try {
            getStepPostp();
        } catch (Exception e) {
            // can't add throws exception at the update, because of java.util.oObservable
            e.printStackTrace();
        }
        setChanged();
        hasChanged();
        notifyObservers();
    }

    @Override
    public synchronized void addObserver(Observer arg0) {
        super.addObserver(arg0);
    }

    @Override
    public synchronized void deleteObserver(Observer arg0) {
        super.deleteObserver(arg0);
    }

    @Override
    public synchronized void deleteObservers() {
        super.deleteObservers();
    }

    @Override
    public synchronized boolean hasChanged() {
        return super.hasChanged();
    }

    @Override
    public void notifyObservers() {
        super.notifyObservers();
    }

    public int getStepLabel() {
        return stepLabel;
    }

    public void setStepLabel(int stepLabel) {
        this.stepLabel = stepLabel;
    }

}