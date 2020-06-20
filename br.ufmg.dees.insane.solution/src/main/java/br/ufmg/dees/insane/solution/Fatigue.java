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
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.gfemmodel.crackgrowth.sifcalculator.NewStressIntensityFactors;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.NewLefmCrackGrowthByGfem;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.model.gfemmodel.shape.EnrichedShape;
import br.ufmg.dees.insane.solution.fatiguelaw.ErdoganLaw;
import br.ufmg.dees.insane.solution.fatiguelaw.FatigueLaw;
import br.ufmg.dees.insane.solution.fatiguelaw.FormanLaw;
import br.ufmg.dees.insane.solution.fatiguelaw.NasgroLaw;
import br.ufmg.dees.insane.solution.fatiguelaw.ParisLaw;
import br.ufmg.dees.insane.solution.fatiguelaw.WalkerLaw;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.LinearEquationSystems;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.values.ValueCombination;

/**
 * A class representing a Fatigue crack propagation and life estimation using LEFM approach.
 * 
 * @author Mohammad Malekan
 * @since June 2020
 */
public class Fatigue extends Solution implements Observer, Serializable {

  private static final long serialVersionUID = 1L;

  private Assembler globalAssembler;
  private LoadCombination loadCombination;
  private ArrayList<LoadCombination> loadCombinationList = new ArrayList<LoadCombination>();
  private ValueCombination restraintCombination;
  private ArrayList<ValueCombination> restraintCombinationList = new ArrayList<ValueCombination>();
  private double stepNumber;
  private int numMaxSteps;
  
  private FatigueLaw fatigueLaw;
  private String DeltaSifType;
  private double loadRatio;
//  private ArrayList<Double> maximumKi =  new ArrayList<Double>();
//  private ArrayList<Double> minimumKi =  new ArrayList<Double>();
//  private ArrayList<Double> maximumKii =  new ArrayList<Double>();
//  private ArrayList<Double> minimumKii =  new ArrayList<Double>();
//  private ArrayList<Double> deltaK =  new ArrayList<Double>();
//  private ArrayList<Integer> deltaN =  new ArrayList<Integer>();
  private int totalN = 0;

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
    //
    DecimalFormat df = new DecimalFormat("#.####");
    df.setRoundingMode(RoundingMode.CEILING);
    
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
        
        IVector desl = globalAssembler.getXu();
        IVector forc = globalAssembler.getFp();
        double strainEnergy = (desl.dot(forc)) / 2;
        System.out.println("Strain Energy, 1st step (R = 1) = " + df.format(strainEnergy) + "\n");
        
        // Calculation of SIF by JIntegral
//        long startTime = System.currentTimeMillis();
        
        NewLefmCrackGrowthByGfem sif = ((GFemModel) this.globalAssembler.getModel()).getDiscontinuitiesNewLefmCrack().get(0);
        int[] fracModes = {1, 2}; //fracture mode 4
        NewStressIntensityFactors interactionIntegral = new NewStressIntensityFactors(sif.getLastPoint(), sif.getLastTheta0(), 
            sif.getIntegralRadiusMultiplier(), fracModes, this.globalAssembler.getModel());
        double maxkI = interactionIntegral.getInteractionIntegral().get(0);
        double maxkII = interactionIntegral.getInteractionIntegral().get(1);
        
        System.out.println("Maximum mode I SIF = " + df.format(maxkI));
        System.out.println("Maximum mode II SIF = " + df.format(maxkII));
        
//        long endTime = System.currentTimeMillis();
//        System.out.println("Computation of SIFs took " + (endTime - startTime) + "ms");
        
//        this.maximumKi.add(kI);
//        this.maximumKii.add(kII);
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
        System.out.println("\nStrain Energy, 2nd step (R = " + this.loadRatio + ") = " + df.format(strainEnergy) + "\n");
        

        // Calculation of SIF by JIntegral
//        startTime = System.currentTimeMillis();

        interactionIntegral = new NewStressIntensityFactors(sif.getLastPoint(), sif.getLastTheta0(), 
            sif.getIntegralRadiusMultiplier(), fracModes, this.globalAssembler.getModel());
        double minkI = interactionIntegral.getInteractionIntegral().get(0);
        double minkII = interactionIntegral.getInteractionIntegral().get(1);
        
        System.out.println("Minimum mode I SIF = " + df.format(minkI));
        System.out.println("Minimum mode II SIF = " + df.format(minkII));
        
//        endTime = System.currentTimeMillis();
//        System.out.println("Computation of SIFs took " + (endTime - startTime) + "ms");
        
//        this.minimumKi.add(kI);
//        this.minimumKii.add(kII);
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
        
        // Calculation of the Fatigue Life Cycle for each Increment
        //----------------------------------------------------------------------------------
//        double deltaKi = this.maximumKi.get(stpNum) - this.minimumKi.get(stpNum);
        double deltaKi = maxkI - maxkII;
        double deltaKii = minkI - minkII;
        double deltaK = this.calculateDeltaK(deltaKi, deltaKii, this.DeltaSifType);
//        this.deltaK.add(deltaKtmp);
        
        double deltaA = sif.getCrackIncrement();       
        int deltaNtmp = 0;
        double R = this.loadRatio;
        
        if (this.fatigueLaw.getFatigueLawType().equals(ParisLaw.class.getSimpleName())) {
          double parisC = this.fatigueLaw.getParameterC();
          double parisM = this.fatigueLaw.getParameterM();
          double deltaKth = this.fatigueLaw.getDeltaKthreshold();
          
          deltaNtmp = (int) (deltaA / (parisC * Math.pow(deltaK - deltaKth, parisM)));     
//          this.deltaN.add(deltaNtmp);
          
        } else if (this.fatigueLaw.getFatigueLawType().equals(FormanLaw.class.getSimpleName())) {
          
          double paramC = this.fatigueLaw.getParameterC();
          double paramM = this.fatigueLaw.getParameterM();
          double kIC = this.globalAssembler.getModel().getMaterialsList().get(0).getMaterialValues(Material.FRACTURE_TOUGHNESS);
          
          deltaNtmp = (int) (deltaA * (1 - R) * kIC * deltaK / (paramC * Math.pow(deltaK, paramM)));    
        
        } else if (this.fatigueLaw.getFatigueLawType().equals(WalkerLaw.class.getSimpleName())) {
          
          double paramC = this.fatigueLaw.getParameterC();
          double paramM = this.fatigueLaw.getParameterM();
          double paramGamma = ((WalkerLaw) this.fatigueLaw).getParameterGamma();
          
          deltaNtmp = (int) (deltaA * Math.pow(1 - R, paramM * (1-paramGamma)) / (paramC * Math.pow(deltaK, paramM)));    
        
        } else if (this.fatigueLaw.getFatigueLawType().equals(ErdoganLaw.class.getSimpleName())) {
          
          double paramC = this.fatigueLaw.getParameterC();
          double paramM = this.fatigueLaw.getParameterM();
          double paramQ = ((ErdoganLaw) this.fatigueLaw).getParameterQ();
          double deltaKth = this.fatigueLaw.getDeltaKthreshold();
          double beta = ((ErdoganLaw) this.fatigueLaw).getParameterBeta();
          double kIC = this.globalAssembler.getModel().getMaterialsList().get(0).getMaterialValues(Material.FRACTURE_TOUGHNESS);
          
          deltaNtmp = (int) (deltaA * (1 + beta) * kIC * deltaK / (paramC * Math.pow(1+beta, paramQ) * Math.pow(deltaK - deltaKth, paramM)));    
        
        } else if (this.fatigueLaw.getFatigueLawType().equals(NasgroLaw.class.getSimpleName())) {
          
          double paramC = this.fatigueLaw.getParameterC();
          double paramM = this.fatigueLaw.getParameterM();
          double paramAk = ((NasgroLaw) this.fatigueLaw).getParameterAk();
          double paramBk = ((NasgroLaw) this.fatigueLaw).getParameterBk();
          double paramPn = ((NasgroLaw) this.fatigueLaw).getParameterPn();
          double paramQn = ((NasgroLaw) this.fatigueLaw).getParameterQn();
          double deltaKth = this.fatigueLaw.getDeltaKthreshold();
          double paramSigmaY = ((NasgroLaw) this.fatigueLaw).getParameterSigmaY();
          
          double kIC = this.globalAssembler.getModel().getMaterialsList().get(0).getMaterialValues(Material.FRACTURE_TOUGHNESS);
          double thickness = this.globalAssembler.getModel().getDegenerationsList().get(0).getGeometricProperties().getThickness();
          
          // calculation of the f parameter
          double paramF = ((NasgroLaw) this.fatigueLaw).getParameterF();
          if (paramF == 0) {
            double paramAlpha = ((NasgroLaw) this.fatigueLaw).getParameterAlpha();
            double paramSmaxSigma0 = ((NasgroLaw) this.fatigueLaw).getParameterSmaxSigmaZero();
            
            if (R >= 0) {
              double A0 = (0.825 - 0.34*paramAlpha + 0.05*Math.pow(paramAlpha, 2) * Math.pow(Math.acos(paramSmaxSigma0*Math.PI/2), paramAlpha));
              double A1 = (0.415 - 0.071 * paramAlpha) * paramSmaxSigma0;
              double A2 = 2 * A0 + A1 - 1;
              double A3 = 1 - A0 - A1 - A2;
              
              paramF = Math.max(R, A0 + A1*R + A2*Math.pow(R, 3) + A3*Math.pow(R, 2));
              
            } else if (R < 0 && R >= -2) {
              double A0 = (0.825 - 0.34*paramAlpha + 0.05*Math.pow(paramAlpha, 2) * Math.pow(Math.acos(paramSmaxSigma0*Math.PI/2), paramAlpha));
              double A1 = (0.415 - 0.071 * paramAlpha) * paramSmaxSigma0;
              
              paramF = A0 + A1 * R;
            }
          }
          
          double t0 = 2.5 * Math.pow(kIC/paramSigmaY, 2);
          double kCritical = kIC * (1 + paramBk * Math.exp(-(Math.pow(paramAk * thickness/t0, 2))));
          double kMax = Math.max(maxkI, maxkII);
          
          deltaNtmp = (int) (deltaA / (paramC * Math.pow((1 - paramF) * deltaK / (1 - R), paramM) * 
              Math.pow(1 - deltaKth/deltaK, paramPn) / Math.pow(1 - kMax/kCritical, paramQn)));    
        }
        
        if (deltaNtmp < 1) {
          deltaNtmp = 1;
        }
        System.out.println("deltaN for step " + (stpNum + 1) + " is: " + deltaNtmp + " cycles");
        
//        this.totalN += this.deltaN.get(stpNum);
        this.totalN += deltaNtmp;
        System.out.println("Total life until step " + (stpNum + 1) + " is: " + this.totalN + " cycles");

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
  
  public double getLoadRatio() {
    return loadRatio;
  }

  public void setLoadRatio(double loadRatio) {
    this.loadRatio = loadRatio;
  }
  
  /**
   * Returns the FatigueLaw.
   * 
   * @return the fatigueLaw
   */
  public FatigueLaw getFatigueLaw() {
    return fatigueLaw;
  }

  /**
   * Sets the FatigueLaw.
   * 
   * @param fatLaw the FatigueLaw to set
   */
  public void setFatigueLaw(FatigueLaw fatLaw) {
    this.fatigueLaw = fatLaw;
  }

  public String getDeltaSifType() {
    return DeltaSifType;
  }

  public void setDeltaSifType(String deltaSifType) {
    DeltaSifType = deltaSifType;
  }
  
  /**
   * Calculates DeltaK based on different approach, defined by the user.
   * @param deltaK1
   * @param deltaK2
   * @param deltaKType
   * @return deltaK
   */
  public double calculateDeltaK(double deltaK1, double deltaK2, String deltaKType) {
    double deltaK = 0;
    if (deltaKType.equals("SimpleDeltaK")) {
      deltaK = Math.max(deltaK1, deltaK2);
      
    } else if (deltaKType.equals("ErrDeltaK")) {
      deltaK = Math.sqrt(Math.pow(deltaK1, 2) + Math.pow(deltaK2, 2));
      
    } else if (deltaKType.equals("TanakaDeltaK")) {
      deltaK = Math.pow(Math.pow(deltaK1, 4) + 8 * Math.pow(deltaK2, 4), 0.25);
      
    } else if (deltaKType.equals("MtsDeltaK")) {
      double thetaCrack = 0;
      if (deltaK2 > 0) {
        thetaCrack = 2 * Math.atan(0.25 * (deltaK1/deltaK2 - Math.sqrt(Math.pow(deltaK1/deltaK2, 2) + 8)));
        
      } else if (deltaK2 > 0) {
        thetaCrack = 2 * Math.atan(0.25 * (deltaK1/deltaK2 + Math.sqrt(Math.pow(deltaK1/deltaK2, 2) + 8)));
      }
      
      deltaK = deltaK1 * Math.pow(Math.cos(thetaCrack/2), 3) - 3 * deltaK2 * Math.pow(Math.cos(thetaCrack/2), 2) * Math.sin(thetaCrack/2);
      
    } 
    return deltaK;
  }

  /**
   * A method returning the displacement of a point.
   * @param b global coordinate 
   * @param e1 the element where global coordinate lies on that
   * @return displacement of the point b
   */
  public IVector giveMeDisplacement(double[] b, GFemElement e1) {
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
    
    return displacement;
  }
}