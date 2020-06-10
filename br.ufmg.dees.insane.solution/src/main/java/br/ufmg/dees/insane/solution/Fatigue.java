/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.insane.dees.ufmg.br
 * 
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU General Public License
 * as published by the Free Software Foundation; either version 2
 * of the License, or any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program; if not, write to the Free Software
 * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
 */
package br.ufmg.dees.insane.solution;

import java.io.Serializable;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.ListIterator;
import java.util.Observable;
import java.util.Observer;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.Axisymmetric;
import br.ufmg.dees.insane.analysismodel.BfsKirchhoffPlate;
import br.ufmg.dees.insane.analysismodel.Beam;
import br.ufmg.dees.insane.analysismodel.CkzKirchhoffPlate;
import br.ufmg.dees.insane.analysismodel.CowperKirchhoffPlate;
import br.ufmg.dees.insane.analysismodel.EulerSpaceFrame;
import br.ufmg.dees.insane.analysismodel.GFemReissnerMindlinPlate;
import br.ufmg.dees.insane.analysismodel.Grid;
import br.ufmg.dees.insane.analysismodel.Heterosis;
import br.ufmg.dees.insane.analysismodel.Line1D;
import br.ufmg.dees.insane.analysismodel.Line2D;
import br.ufmg.dees.insane.analysismodel.Line3D;
import br.ufmg.dees.insane.analysismodel.MzcKirchhoffPlate;
import br.ufmg.dees.insane.analysismodel.PlaneFrame;
import br.ufmg.dees.insane.analysismodel.PlaneStrain;
import br.ufmg.dees.insane.analysismodel.PlaneStress;
import br.ufmg.dees.insane.analysismodel.PlaneTruss;
import br.ufmg.dees.insane.analysismodel.PolarPlaneStrain;
import br.ufmg.dees.insane.analysismodel.PolarPlaneStress;
import br.ufmg.dees.insane.analysismodel.ReissnerMindlinPlate;
import br.ufmg.dees.insane.analysismodel.Solid;
import br.ufmg.dees.insane.analysismodel.SpaceFrame;
import br.ufmg.dees.insane.analysismodel.SpaceTruss;
import br.ufmg.dees.insane.analysismodel.TimoshenkoSpaceFrame;
import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.assembler.GFemAssembler;
import br.ufmg.dees.insane.assembler.GFemAssemblerSparse;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.gfemmodel.crackgrowth.sifcalculator.NewStressIntensityFactors;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.NewLefmCrackGrowthByGfem;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.GlobalLocalEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.StableGlobalLocalEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.model.gfemmodel.shape.EnrichedShape;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.LinearEquationSystems;
import br.ufmg.dees.insane.util.linearalgebra.SparseMatrix;
import br.ufmg.dees.insane.util.linearalgebra.solver.Solver.SolverType;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.PointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;
import br.ufmg.dees.insane.util.values.ValueCombination;

/**
 * A class representing a Fatigue crack propagation and life prediction using LEFM approach.
 * 
 * @author Mohammad Malekan
 * @since June 2020
 */
public class Fatigue extends Solution implements Observer, Serializable {

  private static final long serialVersionUID = 1L;

  private Assembler globalAssembler;
  // private String localPath;
//  private String globalPath;
  private LoadCombination loadCombination;
  private ArrayList<LoadCombination> loadCombinationList = new ArrayList<LoadCombination>();
  private ValueCombination restraintCombination;
  private ArrayList<ValueCombination> restraintCombinationList = new ArrayList<ValueCombination>();
  private double stepNumber;
  private int numMaxSteps;
  private boolean isWithCrackPropagationLocal = false;
  
  private String fatigueLaw; //fatigue life prediction law type
  private double parisC;
  private double parisM;
  private double loadRatio;
  private ArrayList<Double> maximumKi =  new ArrayList<Double>();
  private ArrayList<Double> minimumKi =  new ArrayList<Double>();
  private ArrayList<Double> maximumKii =  new ArrayList<Double>();
  private ArrayList<Double> minimumKii =  new ArrayList<Double>();
  private ArrayList<Double> deltaK =  new ArrayList<Double>();
  private ArrayList<Double> deltaN =  new ArrayList<Double>();
  private double totalN = 0;

  /** {@inheritDoc} */
  public Assembler getAssembler() {
    return this.globalAssembler;
  }

  /** {@inheritDoc} */
  public void setAssembler(Assembler asb) {
    this.globalAssembler = asb;
    asb.init();
  }

  /**
   * @return keys
   */
  public String[] getKeys() {
    String[] keys = new String[1];
    keys[0] = "Not Supported";
    return keys;
  }

  /** {@inheritDoc} */
  public void update(Observable o, Object arg) {
    this.hasChanged();
    this.setChanged();
    this.notifyObservers(this);
  }

  /** {@inheritDoc} */
  public void execute() throws Exception {

    for (int stpNum = 0; stpNum < this.getNumMaxSteps(); stpNum++) {
      this.stepNumber = stpNum + 1;
      this.setStepNumber((int) this.stepNumber);

      System.out.println("\n---------------------------------------------------------------");
      System.out.println("--------------        Increment number " + String.format("%02d", (int) this.stepNumber) + "        --------------");
      System.out.println("---------------------------------------------------------------");

      // solving problem with maximum load value
      if (globalAssembler.getSizeOfXu() != 0) {
        System.out.println("Solving 1st step");

        // no crack propagation in the first step of global-local analysis
        if (((GFemModel) this.getAssembler().getModel()).isWithCrackPropagation()) {
          ((GFemModel) this.getAssembler().getModel()).setWithCrackPropagation(false);
        }
        //
        
        LinearEquationSystems sel = new LinearEquationSystems(this.getSolverType());
        sel.setBVector(new IVector(globalAssembler.getSizeOfXu()));
        globalAssembler.addLoading(loadCombination);
        if ((globalAssembler instanceof GFemAssembler) && (this.restraintCombination != null)) {
          ((GFemAssembler) globalAssembler).addRestraints(restraintCombination);
        }

        IVector v = globalAssembler.getNp();
        sel.addToBVector(v);
        sel.addToBVector(globalAssembler.getEp());
        sel.addToBVector(this.getCupXp());
        IMatrix cuu = globalAssembler.getCuu();
        sel.setAMatrix(cuu);

        sel.solveEquations();

        globalAssembler.setXu(sel.getXVector());

        sel.setAMatrix(globalAssembler.getCpu());
        sel.setXVector(globalAssembler.getXu());
        sel.solverB();
        sel.subFromBVector(globalAssembler.getEu());
        sel.addToBVector(this.getCppXp());
        // Subtracting possibles dual variables previously set.
        sel.subFromBVector(globalAssembler.getNu());

        globalAssembler.setNu(sel.getBVector());
        globalAssembler.setXp();
        globalAssembler.update();

        //
        DecimalFormat df = new DecimalFormat("#.###");
        df.setRoundingMode(RoundingMode.CEILING);
        
        IVector desl = globalAssembler.getXu();
        IVector forc = globalAssembler.getFp();
        double strainEnergy = (desl.dot(forc)) / 2;
        System.out.println("Strain Energy, 1st step = " + df.format(strainEnergy) + "\n");
        
        // Calculation of SIF by JIntegral
        long startTime = System.currentTimeMillis();
        
        NewLefmCrackGrowthByGfem sif = ((GFemModel) this.globalAssembler.getModel()).getDiscontinuitiesNewLefmCrack().get(0);
        
//        IPoint3d crackTipPoint = new IPoint3d();
//        crackTipPoint.setX(this.globalAssembler.getModel().getCrackTipPoint().getX());
//        crackTipPoint.setY(this.globalAssembler.getModel().getCrackTipPoint().getY());
//        crackTipPoint.setZ(this.globalAssembler.getModel().getCrackTipPoint().getZ());
//        double integRadius = 2.0;
//        double theta0 = this.globalAssembler.getModel().getTheta0();
        int[] fracModes = {1, 2}; //fracture mode 4
        NewStressIntensityFactors interactionIntegral = new NewStressIntensityFactors(sif.getLastPoint(), sif.getLastTheta0(), 
            sif.getIntegralRadiusMultiplier(), fracModes, this.globalAssembler.getModel());
        double kI = interactionIntegral.getInteractionIntegral().get(0);
        double kII = interactionIntegral.getInteractionIntegral().get(1);
        
        System.out.println("Maximum mode I SIF = " + df.format(kI));
        System.out.println("Maximum mode II SIF = " + df.format(kII));
        
        long endTime = System.currentTimeMillis();
        System.out.println("Computation of SIFs took " + (endTime - startTime) + "ms");
        
        this.maximumKi.add(kI);
        this.maximumKii.add(kII);
        //
        
        //------------------------------------------------------------------------------
        //------------------------------------------------------------------------------
        System.out.println("\n------------------------");
        System.out.println("Solving 2nd step");
        
        sel.setBVector(new IVector(globalAssembler.getSizeOfXu()));
        globalAssembler.addLoading(loadCombination);
        if ((globalAssembler instanceof GFemAssembler) && (this.restraintCombination != null)) {
          ((GFemAssembler) globalAssembler).addRestraints(restraintCombination);
        }

        // no crack propagation in the 3rd step of global-local analysis
        if (((GFemModel) this.getAssembler().getModel()).isWithCrackPropagation()) {
          ((GFemModel) this.getAssembler().getModel()).setWithCrackPropagation(false);
        }
        //

        v = globalAssembler.getNp();
        sel.addToBVector(v);
        sel.addToBVector(globalAssembler.getEp());
        //
        sel.getBVector().scale(this.loadRatio);
        //
        sel.addToBVector(this.getCupXp());
        cuu = globalAssembler.getCuu();
        sel.setAMatrix(cuu);

        sel.solveEquations();

        globalAssembler.setXu(sel.getXVector());

        sel.setAMatrix(globalAssembler.getCpu());
        sel.setXVector(globalAssembler.getXu());
        sel.solverB();
        sel.subFromBVector(globalAssembler.getEu());
        sel.addToBVector(this.getCppXp());
        // Subtracting possibles dual variables previously set.
        sel.subFromBVector(globalAssembler.getNu());

        globalAssembler.setNu(sel.getBVector());
        globalAssembler.setXp();
        globalAssembler.update();

        desl = globalAssembler.getX();
        forc = globalAssembler.getE();
        strainEnergy = (desl.dot(forc)) / 2;
        System.out.println("\nStrain Energy, 2nd step = " + df.format(strainEnergy) + "\n");
        

        // Calculation of SIF by JIntegral
        startTime = System.currentTimeMillis();

        interactionIntegral = new NewStressIntensityFactors(sif.getLastPoint(), sif.getLastTheta0(), 
            sif.getIntegralRadiusMultiplier(), fracModes, this.globalAssembler.getModel());
        kI = interactionIntegral.getInteractionIntegral().get(0);
        kII = interactionIntegral.getInteractionIntegral().get(1);
        
        System.out.println("Minimum mode I SIF = " + df.format(kI));
        System.out.println("Minimum mode II SIF = " + df.format(kII));
        
        endTime = System.currentTimeMillis();
        System.out.println("Computation of SIFs took " + (endTime - startTime) + "ms");
        
        this.minimumKi.add(kI);
        this.minimumKii.add(kII);
        //
        
        //------------------------------------------------------------------------------
        //------------------------------------------------------------------------------
        System.out.println("\n------------------------");
        System.out.println("Solving 3rd step");
        
        sel.setBVector(new IVector(globalAssembler.getSizeOfXu()));
        globalAssembler.addLoading(loadCombination);
        if ((globalAssembler instanceof GFemAssembler) && (this.restraintCombination != null)) {
          ((GFemAssembler) globalAssembler).addRestraints(restraintCombination);
        }        

        // crack propagation is active in the last of the Fatigue analysis
        ((GFemModel) globalAssembler.getModel()).setWithCrackPropagation(true);
        //

        v = globalAssembler.getNp();
        sel.addToBVector(v);
        sel.addToBVector(globalAssembler.getEp());
        sel.addToBVector(this.getCupXp());
        cuu = globalAssembler.getCuu();
        sel.setAMatrix(cuu);

        sel.solveEquations();

        globalAssembler.setXu(sel.getXVector());

        sel.setAMatrix(globalAssembler.getCpu());
        sel.setXVector(globalAssembler.getXu());
        sel.solverB();
        sel.subFromBVector(globalAssembler.getEu());
        sel.addToBVector(this.getCppXp());
        // Subtracting possibles dual variables previously set.
        sel.subFromBVector(globalAssembler.getNu());

        globalAssembler.setNu(sel.getBVector());
        globalAssembler.setXp();
        globalAssembler.update();

        desl = globalAssembler.getX();
        forc = globalAssembler.getE();
        strainEnergy = (desl.dot(forc)) / 2;
        System.out.println("\nStrain Energy, 3rd step = " + df.format(strainEnergy) + "\n");
        
        double deltaKi = this.maximumKi.get(stpNum) - this.minimumKi.get(stpNum);
        double deltaKii = this.maximumKii.get(stpNum) - this.minimumKii.get(stpNum);
        double deltaKtmp = Math.max(deltaKi, deltaKii);
        this.deltaK.add(deltaKtmp);
        
        double deltaA = sif.getCrackIncrement();
        this.deltaN.add(deltaA / (this.parisC * Math.pow(this.deltaK.get(stpNum), this.parisM)));
        System.out.println("deltaN for step " + (stpNum + 1) + " is: " + df.format(this.deltaN.get(stpNum)) + " cycles");
        
        this.totalN += this.deltaN.get(stpNum);
        System.out.println("Total life until step " + (stpNum + 1) + " is: " + df.format(this.totalN) + " cycles\n");

      } else {
        Iterator<LoadCombination> it = this.globalAssembler.getModel().getLoadCombinationsList().iterator();
        while (it.hasNext()) {
          globalAssembler.initLoading();
          System.out.println("Solving for Load Combination " + loadCombination.getLabel());
          LinearEquationSystems sel = new LinearEquationSystems(this.getSolverType());
          sel.setBVector(new IVector(globalAssembler.getSizeOfXp()));
          sel.setAMatrix(globalAssembler.getCpu());
          sel.setXVector(globalAssembler.getXu());
          sel.solverB();
          sel.subFromBVector(globalAssembler.getEu());
          sel.addToBVector(this.getCppXp());
          // Subtracting possibles dual variables previously set.
          sel.subFromBVector(globalAssembler.getNu());
          globalAssembler.setNu(sel.getBVector());

          globalAssembler.setXp();
          globalAssembler.update();
        }
      }
      // end solve problem
    }
  }

  /**
   * Returns the Cup*Xp of global Assembler FemModel.
   * <p>
   * The data is stored in the same order of equations.<br>
   * Ex.: CupXp[0] is related to equation -1.
   * 
   * @return The Cup*Xp of this Assembler FemModel.
   * @throws Exception
   *           (Added by Luciana, 08/07/07, in order to not break the execution
   *           when ran by web Service - substitution of system.exit)
   */
  private IVector getCupXp() throws Exception {
    IMatrix cup = globalAssembler.getCup();
    IVector fed = new IVector(cup.getNumRow());
    fed.mul(cup, globalAssembler.getXp());
    fed.negate();
    return (fed);
  }

  /**
   * Returns the Cpp*Xp of this Assembler FemModel.
   * <p>
   * The data is stored in the same order of equations.<br>
   * Ex.: CppXp[0] is related to equation -1.
   * 
   * @return The Cpp*Xp of this Assembler FemModel.
   * @throws Exception
   *           (Added by Luciana, 08/07/07, in order to not break the execution
   *           when ran by web Service - substitution of system.exit)
   */
  private IVector getCppXp() throws Exception {
    IMatrix cpp = globalAssembler.getCpp();
    IVector fed = new IVector(cpp.getNumRow());
    fed.mul(cpp, globalAssembler.getXp());
    return (fed);
  }

  /** {@inheritDoc} */
  public void addObserver(Observer arg0) {
  }

  /** {@inheritDoc} */
  public LoadCombination getLoadCombination() {
    return loadCombination;
  }

  /** {@inheritDoc} */
  public ValueCombination getRestraintCombination() {
    return restraintCombination;
  }

  /** {@inheritDoc} */
  public void setLoadCombination(LoadCombination lc) {
    this.getAssembler().getModel().setCurrentLoadCombination(lc.getLabel());
    this.loadCombination = lc;
  }

  /** {@inheritDoc} */
  public void setRestraintCombination(ValueCombination lc) {
    ((GFemModel) this.getAssembler().getModel()).setCurrentRestraintCombination(lc.getLabel());
    this.restraintCombination = lc;
  }

  /** {@inheritDoc} */
  public boolean isCombinable(AnalysisModel am) {
    if (am instanceof Axisymmetric || am instanceof Beam || am instanceof BfsKirchhoffPlate
        || am instanceof CkzKirchhoffPlate || am instanceof CowperKirchhoffPlate || am instanceof EulerSpaceFrame
        || am instanceof Grid || am instanceof Heterosis || am instanceof Line1D || am instanceof Line2D
        || am instanceof Line3D || am instanceof MzcKirchhoffPlate || am instanceof PlaneFrame
        || am instanceof PlaneStrain || am instanceof PlaneStress || am instanceof PlaneTruss
        || am instanceof PolarPlaneStrain || am instanceof PolarPlaneStress || am instanceof ReissnerMindlinPlate
        || am instanceof Solid || am instanceof SpaceFrame || am instanceof SpaceTruss
        || am instanceof TimoshenkoSpaceFrame) {
      return true;
    }
    return false;
  }

  /**
   * @return numMaxSteps
   */
  public int getNumMaxSteps() {
    if (this.numMaxSteps == 0) {
      this.numMaxSteps = 1;
    }
    return numMaxSteps;
  }

  /**
   * @param numMaxSteps numMaxSteps
   */
  public void setNumMaxSteps(int numMaxSteps) {
    this.numMaxSteps = numMaxSteps;
  }

  /**
   * @return step
   */
  public int getStepNumber() {
    return (int) this.stepNumber;
  }

  /**
   * @param step int
   */
  public void setStepNumber(int step) {
    this.stepNumber = step;
  }

//  public String getGlobalPath() {
//    return globalPath;
//  }
//
//  public void setGlobalPath(String globalPath) {
//    this.globalPath = globalPath;
//  }

  public ArrayList<LoadCombination> getLoadCombinationList() {
    return loadCombinationList;
  }

  public void setLoadCombinationList(ArrayList<LoadCombination> loadCombinationList) {
    this.loadCombinationList = loadCombinationList;
  }

  public void addLoadCombinationList(LoadCombination loadCombination) {
    this.loadCombinationList.add(loadCombination);
  }

  public ArrayList<ValueCombination> getRestraintCombinationList() {
    return restraintCombinationList;
  }

  public void setRestraintCombinationList(ArrayList<ValueCombination> restraintCombinationList) {
    this.restraintCombinationList = restraintCombinationList;
  }

  public void addRestraintCombinationList(ValueCombination restraintCombination) {
    this.restraintCombinationList.add(restraintCombination);
  }
  
  public String getFatigueLaw() {
    return fatigueLaw;
  }

  public void setFatigueLaw(String fatigueLaw) {
    this.fatigueLaw = fatigueLaw;
  }

  public double getParisC() {
    return parisC;
  }

  public void setParisC(double parisC) {
    this.parisC = parisC;
  }

  public double getParisM() {
    return parisM;
  }

  public void setParisM(double parisM) {
    this.parisM = parisM;
  }
  
  public double getLoadRatio() {
    return loadRatio;
  }

  public void setLoadRatio(double loadRatio) {
    this.loadRatio = loadRatio;
  }

  // b is global coordinate and e1 is the element where global coordinate lies
  // on that
  @SuppressWarnings("static-access")
  public IVector giveMeDisplacement(double[] b, GFemElement e1) {
    GFemElement e2 = e1;
    if (((GFemElement) e1).isStep3()) {
      e2 = ((GFemElement) e1.getElementValues("GLOBAL_ELEMENT"));
      e2.setElementValues(e2.STEP_GL, 2);
    }
    double[] g = e1.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
    double[] nodalDisplacementOnDouble = e1.getStateVariables();
    IVector displacement = null;
    IMatrix shapeFunction = ((EnrichedShape) e1.getShape()).getShapeFunction(g, e1);
    IMatrix cN = e1.getLocalCartesianNodalCoordsMatrix();
    IMatrix localDerivates = new IMatrix(IMatrix.identity(3));
    IMatrix shapeFunc = e1.getAnalysisModel().getStateVariablesOperator(localDerivates, shapeFunction, cN);
    int problemDimension = cN.getNumCol();
    //
    if (problemDimension == 2) {
      if (e1.getAnalysisModel() instanceof GFemReissnerMindlinPlate) {
        IVector nodalDisplacementOnDoubleVec = new IVector(nodalDisplacementOnDouble);
        displacement = shapeFunc.mul(nodalDisplacementOnDoubleVec);
        //
      } else {
        IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
        for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
          nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
          nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
        }
        IMatrix shapeF = ((EnrichedShape) e1.getShape()).getShapeFunction(g, e1);
        displacement = shapeF.mulDiagonal(nodalDisplacement);
      }
    } else if (problemDimension == 3) {
      IVector nodalDisplacementOnDoubleVec = new IVector(nodalDisplacementOnDouble);
      displacement = shapeFunc.mul(nodalDisplacementOnDoubleVec);
    }
    if (((GFemElement) e1).isStep3()) {
      e2.setElementValues(e2.STEP_GL, 3);
    }
    return displacement;
  }
}