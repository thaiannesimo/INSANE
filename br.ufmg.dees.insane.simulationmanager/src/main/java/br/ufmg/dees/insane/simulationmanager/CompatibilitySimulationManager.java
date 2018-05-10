package br.ufmg.dees.insane.simulationmanager;

import java.util.Iterator;

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.assembler.BemExplicit;
import br.ufmg.dees.insane.assembler.BemImplicit;
import br.ufmg.dees.insane.assembler.FemAssembler;
import br.ufmg.dees.insane.assembler.FemAssemblerFlameMatrix;
import br.ufmg.dees.insane.assembler.FemAssemblerSkyline;
import br.ufmg.dees.insane.assembler.FemAssemblerSparse;
import br.ufmg.dees.insane.assembler.GFemAssembler;
import br.ufmg.dees.insane.assembler.GFemAssemblerFlameMatrix;
import br.ufmg.dees.insane.assembler.GFemAssemblerSkyline;
import br.ufmg.dees.insane.assembler.GFemAssemblerSparse;
import br.ufmg.dees.insane.assembler.HpCloudAssembler;
import br.ufmg.dees.insane.assembler.MfreeAssembler;
import br.ufmg.dees.insane.assembler.MfreeAssemblerFlameMatrix;
import br.ufmg.dees.insane.assembler.MfreeAssemblerSkyline;
import br.ufmg.dees.insane.assembler.MfreeAssemblerSparse;
import br.ufmg.dees.insane.assembler.NonLocalFemAssembler;
import br.ufmg.dees.insane.assembler.NonLocalFemAssemblerSparce;
import br.ufmg.dees.insane.assembler.XFemAssembler;
import br.ufmg.dees.insane.conditions.BoundaryConditionsSet;
import br.ufmg.dees.insane.conditions.CombinationSet;
import br.ufmg.dees.insane.conditions.Conditions;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.model.femmodel.NonLocalFemModel;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.model.hpcloudmodel.model.HpCloudModel;
import br.ufmg.dees.insane.model.mfreemodel.MfreeModel;
import br.ufmg.dees.insane.model.xfemmodel.XFemModel;
import br.ufmg.dees.insane.solution.BemSteadyState;
import br.ufmg.dees.insane.solution.GlobalLocal;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.values.ValueCombination;
import setuper.CompatibilitySetuper;
import setuper.Setuper;

public class CompatibilitySimulationManager extends SimulationManager {

  private boolean autoFilled;
  private TestDataManager dataManager;
  private Solution solution;
  private Assembler assembler;
  private CompatibilitySetuper setuper;
  private Model model;

  public CompatibilitySimulationManager() {
    super();    
  }
  
  public Setuper getSetuper() {
    return setuper;
  }

  public void setSetuper(Setuper setuper) {
    this.setuper = (CompatibilitySetuper)setuper;
    super.addSetuper(setuper);
  }

  public void setDataManager(TestDataManager dataManager) {
    this.dataManager = dataManager;
    super.addDataManager(dataManager);
    this.model = dataManager.getModel();
  }
  
  public boolean isAutoFilled() {
    return autoFilled;
  }

  public void setAutoFilled(boolean autoFilled) {
    this.autoFilled = autoFilled;
  }
  
  public boolean isDefault() {
    return autoFilled;
  }
  
  public String getDualVarBcId() {
    String bcSetId = activeCombSet.getBoundaryConditionSetId();
    BoundaryConditionsSet bcSetAux = conditions.getBoundaryconditionSet(bcSetId);
    return bcSetAux.getDualVarBcId();    
  }
  
  public LoadCombination getDualVarBc(int q) {
    return model.getLoadCombinationsList().get(q);    
  }
  
  public TestDataManager getDataManager() {
    return dataManager;
  }
  
  

  /**
   * Solve the modeled problem for its various combinations.
   */
  public void solve() {    
    init();
    this.loopThroughCombinationsAndSolve();
  }

  /**
   * Auxiliary method for looping through the combinations solving each one.
   */
  protected void loopThroughCombinationsAndSolve() {
    if (conditions != null) {
      Iterator<CombinationSet> combSetsListIterator = conditions
          .getCombinationsSetsList().iterator();
      while (combSetsListIterator.hasNext()) {
        this.activeCombSet = combSetsListIterator.next();
        solveforBcsCombinationsSet(activeCombSet);
        if (combSetsListIterator.hasNext()) {
          setuper.resetValues(this);
        }     
      }
    }  
    Iterator<LoadCombination> it = model.getLoadCombinationsList().iterator();
    while (it.hasNext()) {
      LoadCombination loadCombination = it.next();
      this.getSolution().setLoadCombination(loadCombination);
      // applying penalty method (only in GFemModel)
      if ((model instanceof GFemModel)
          && (!((GFemModel) assembler.getModel()).getRestraintCombinationsList().isEmpty())) {
        Iterator<ValueCombination> ite = ((GFemModel) assembler.getModel()).getRestraintCombinationsList().iterator();
        ValueCombination restraintCombination = ite.next();
        this.getSolution().setRestraintCombination(restraintCombination);
      }
      try {
        this.getSolution().execute();
      } catch (Exception e) {
        e.printStackTrace();
      }
    }
  }

  /**
   * Set the assembler before solving.
   */
  protected void init() {
    setModelOnAssembler();
    setAssemblerOnSolution();
  }

  /**
   * Solves the model for a specific set of boundary conditions 
   * @param bcSet The Boundary conditions set.
   */
  protected void solveforBcsCombinationsSet(CombinationSet combSet) {    
    String bcSetId = combSet.getBoundaryConditionSetId();  
    BoundaryConditionsSet bcSet = conditions.getBoundaryconditionSet(bcSetId);    
    this.setuper.applyBoundaryConditions(this, bcSet.getStateVarBcId(), bcSet.getDualVarBcId());    
    try {
      solution.getAssembler().numberEquations();
      solution.execute();        
    } catch (Exception e) {
      e.printStackTrace();
    }
  }



  /**
   * Auxiliary method for setting the Assembler on the Solution.
   */
  protected void setAssemblerOnSolution() {
    solution.setAssembler(assembler);

  }

  /**
   * Auxiliary method for initializing the Assembler.
   */
  protected void setModelOnAssembler() {
    Model model = this.model;
    this.assembler = null;
    if (model instanceof XFemModel) {
      assembler = new XFemAssembler();
    } else if (model instanceof NonLocalFemModel) {
      if (solution.getSolverType() == 200) {
        assembler = new NonLocalFemAssemblerSparce();
      } else {
        assembler = new NonLocalFemAssembler();
      }
    } else if (model instanceof GFemModel) {
      if (solution instanceof GlobalLocal) {
        if (solution.getGlobalSolverType() == 200 || solution.getGlobalSolverType() == 201
            || solution.getLocalSolverType() == 200 || solution.getLocalSolverType() == 201
            || solution.getGlobalLocalSolverType() == 200
            || solution.getGlobalLocalSolverType() == 201) {
          assembler = new GFemAssemblerSparse();
        } else {
          assembler = new GFemAssembler();
        }
      } else {
        if (solution.getSolverType() == 100) {
          assembler = new GFemAssemblerFlameMatrix();
        } else if (solution.getSolverType() == 9) {
          assembler = new GFemAssemblerSkyline();
        } else if (solution.getSolverType() == 200 || solution.getSolverType() == 201) {
          assembler = new GFemAssemblerSparse();
        } else {
          assembler = new GFemAssembler();
        }
      }
    } else if (model instanceof HpCloudModel) {
      assembler = new HpCloudAssembler();
    } else if (model instanceof MfreeModel) {
      if (solution.getSolverType() == 9) {
        assembler = new MfreeAssemblerSkyline();
      } else if (solution.getSolverType() == 100) {
        assembler = new MfreeAssemblerFlameMatrix();
      } else if (solution.getSolverType() == 200) {
        assembler = new MfreeAssemblerSparse();
      } else {
        assembler = new MfreeAssembler();
      }
    } else if (model instanceof BemModel) {
      if (solution instanceof BemSteadyState) {
        assembler = new BemExplicit();
      } else {
        assembler = new BemImplicit();
      }
    } else if (model instanceof FemModel) {
      if (solution.getSolverType() == 9) {
        assembler = new FemAssemblerSkyline();
      } else if (solution.getSolverType() == 100) {
        assembler = new FemAssemblerFlameMatrix();
      } else if (solution.getSolverType() == 200) {
        assembler = new FemAssemblerSparse();
      } else {
        assembler = new FemAssembler();
      }
    }
    assembler.setModel(model);
  }

  public Model getModel() {
    return dataManager.getModel();
  }

  public void setModel(Model model) {
    dataManager.setModel(model);
  }

  public Solution getSolution() {
    return solution;
  }

  public void setSolution(Solution solution) {
    
    this.solution = solution;
  }

  public Assembler getAssembler() {
    return assembler;
  }

  public void setAssembler(Assembler assembler) {
    this.assembler = assembler;
  }

  public Conditions getConditions() {
    return conditions;
  }

  public void setConditions(Conditions conditions) {
    this.conditions = conditions;
  }



  
}
