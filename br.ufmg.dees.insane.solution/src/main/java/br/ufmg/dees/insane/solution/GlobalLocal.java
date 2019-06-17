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
import br.ufmg.dees.insane.assembler.FemAssembler;
import br.ufmg.dees.insane.assembler.GFemAssembler;
import br.ufmg.dees.insane.assembler.GFemAssemblerSparse;
import br.ufmg.dees.insane.assembler.HpCloudAssembler;
import br.ufmg.dees.insane.assembler.MfreeAssembler;
import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.generalvalue.ElementLineValue;
import br.ufmg.dees.insane.model.femmodel.generalvalue.FemValues;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.gfemmodel.crackgrowth.sifcalculator.StressIntensityFactors;
import br.ufmg.dees.insane.model.gfemmodel.crackgrowth.sifcalculator.StressMethod;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.GlobalLocalEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.StableGlobalLocalEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.model.gfemmodel.shape.EnrichedShape;
import br.ufmg.dees.insane.model.hpcloudmodel.model.HpCloudModel;
import br.ufmg.dees.insane.model.mfreemodel.MfreeModel;
import br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.LinearEquationSystems;
import br.ufmg.dees.insane.util.linearalgebra.SparseMatrix;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.PointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;
import br.ufmg.dees.insane.util.values.PointValue;
import br.ufmg.dees.insane.util.values.ValueCombination;

/**
 * A class representing a Linear Solver using a Global-Local strategy.
 * @author Felicio Bruzzi, Phillipe Alves, Roque Pitangueira, Mohammad Malekan
 * @since June 2011, last modified November 2016
 */
public class GlobalLocal extends Solution implements Observer, Serializable {

  private static final long serialVersionUID = 1L;

  private final LinearEquationSystems sel = new LinearEquationSystems();
  private Assembler globalAssembler;
  // private Assembler localAssembler;
  private Assembler localAssembler;
  private ArrayList<Assembler> localAssemblerList;
  // private String localPath;
  private String globalPath;
  private ArrayList<String> localPath;
  private LoadCombination loadCombination;
  private ArrayList<LoadCombination> loadCombinationList = new ArrayList<LoadCombination>();
  private ValueCombination restraintCombination;
  private ArrayList<ValueCombination> restraintCombinationList = new ArrayList<ValueCombination>();
  private int GlobalSolverType;
  private int LocalSolverType;
  private int GlobalLocalSolverType;
  private int GlobalLocalIterations;
  private int iterNumber;
  // private ArrayList<Integer> localElements;
  private ArrayList<String> globalEnrichedNodes;
  // if information "0" local comes from global element
  private ArrayList<String> localEnricherList;
  private String enrichmentType;
  //If your model contains any crack, please fill this variable with the coordinate of the crack-tip point.
  private IPoint3d crackTipPoint;

  /** {@inheritDoc} */
  public Assembler getAssembler() {
    return this.globalAssembler;
  }

  /** {@inheritDoc} */
  public Assembler getLocalAssembler() {
    return this.localAssembler;
  }

  /** {@inheritDoc} */
  public void setAssembler(Assembler asb) {
    this.globalAssembler = asb;
    asb.init();
  }

  /** {@inheritDoc} */
  public void setLocalAssembler(Assembler asb) {
    this.localAssembler = asb;
    if (this.iterNumber == 1) {
      asb.init();
    }
  }

  /**
   * Returns keys.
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
  @Override
  public void execute() throws Exception {
    
    double theta = 3.14159265358;
    StressIntensityFactors interacIntegral;
    StressMethod stressMeth;
    double KI = 0;
    double KII = 0;
    double integralRadiusMultiplier = 2.0;
    int[] fracModes = {1, 2};
    this.crackTipPoint = new IPoint3d(4.5, 5.0, 0.0);
    
    ArrayList<Element> realLocalElements; 
    
     
    // solving global problem
    if (globalAssembler.getSizeOfXu() != 0) {
      System.out.println("\nSolving Global, 1st step");

      // begin - init global elements in GFemElement
      for (int i = 0; i < globalAssembler.getModel().getNumberOfElements(); i++) {
        ArrayList<Element> localElements = new ArrayList<Element>();
        localElements.add(globalAssembler.getModel().getElementsList().get(i));
        ((GFemElement) globalAssembler.getModel().getElementsList().get(i)).setElementValues("LOCAL_ELEMENTS", localElements);
      }
      // end - creating ArrayList with labels

      sel.setBVector(new IVector(globalAssembler.getSizeOfXu()));
      globalAssembler.addLoading(loadCombination);
      if ((globalAssembler instanceof GFemAssembler) && (this.restraintCombination != null)) {
        ((GFemAssembler) globalAssembler).addRestraints(restraintCombination);
      }
      IVector v = globalAssembler.getNp();
      sel.addToBVector(v);
      IVector ep = globalAssembler.getEp();
      sel.addToBVector(ep);
      sel.addToBVector(this.getCupXp());
      
      if (this.globalAssembler.getModel() instanceof MfreeModel || this.globalAssembler.getModel() instanceof HpCloudModel) {
        if (!this.globalAssembler.getModel().getConstraintImpositionMethod().equalsIgnoreCase("")) {
          IVector f = null;
          if (this.globalAssembler.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.LAGRANGE_MULTIPLIERS)) {
            f = ((MfreeAssembler) this.globalAssembler).getQlm();
          } else if (this.globalAssembler.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.PENALTY_METHOD)) {
            f = ((MfreeAssembler) this.globalAssembler).getRpm();
          } else if (this.globalAssembler.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.NITSCHE_METHOD)) {
            f = ((MfreeAssembler) this.globalAssembler).getRNm();
            f.add(((MfreeAssembler) this.globalAssembler).getRNmComplementary());
          }
          sel.addToBVector(f);
        }
      }
      
      IMatrix cuu = globalAssembler.getCuu();
      sel.setAMatrix(cuu);

      // Choice of the solver:
      long startTime = System.currentTimeMillis();
      if (this.GlobalSolverType == 1) { // Cholesky method
        sel.choleskySolver(cuu, sel.getBVector());

      } else if (this.GlobalSolverType == 2) { // Crout method
        sel.croutSolver(cuu, sel.getBVector());

      } else if (this.GlobalSolverType == 3) { // Pre-Conditioned Conjugate Gradients method
        sel.preconditionedConjugateGradientsSolver(cuu, sel.getBVector());
        
      } else if (this.getGlobalSolverType() == 4) { // Babuska Method with PCCG
        sel.babuskaSolverWithPccgDiag(cuu, sel.getBVector());

      } else if (this.GlobalSolverType == 200) { // SuiteSparse
        double[] w = new double[sel.getBVector().getSize()];
        w = ((SparseMatrix) cuu).sparseSolver(sel.getBVector().getVector(), w);
        sel.setXVector(new IVector(w));

      } else if (this.GlobalSolverType == 201) { // SuiteSparse
        double[] w = new double[sel.getBVector().getSize()];
        w = ((SparseMatrix) cuu).babuskaSparseSolver(sel.getBVector().getVector(), w);
        sel.setXVector(new IVector(w));
      } else {
        sel.croutSolver();
      }
      long endTime = System.currentTimeMillis();
      System.out.println("\nSolver took:  " + (endTime - startTime) + "ms");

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

//      IVector desl = globalAssembler.getXu();
//      IVector forc = globalAssembler.getFp();
//      double strainEnergy = (desl.dot(forc)) / 2;
//      System.out.println("Strain Energy, 1st step = " + strainEnergy + "\n");
      

      
      
      IVector desl = globalAssembler.getX();
      IVector forc = globalAssembler.getE();
      double strainEnergy = (desl.dot(forc)) / 2;
      System.out.println("\nStrain Energy, 1st step X*E= " + strainEnergy + "\n");
      
      int ngl = forc.getSize();
      System.out.println("Degrees of freedom = " + ngl);
      
       desl = globalAssembler.getXu();
       forc = globalAssembler.getFp();
       strainEnergy = (desl.dot(forc)) / 2;
      System.out.println("\nStrain Energy, 1st step Xu*Fp= " + strainEnergy + "\n");
   
      desl = globalAssembler.getX();
      forc = globalAssembler.getE();
      forc.add(globalAssembler.getN());
      strainEnergy = (desl.dot(forc)) / 2;
     System.out.println("\nStrain Energy, 1st step X*(E+N)= " + strainEnergy + "\n");
     

    } else {
      Iterator<LoadCombination> it = this.globalAssembler.getModel().getLoadCombinationsList().iterator();
      while (it.hasNext()) {
        globalAssembler.initLoading();
        System.out.println("Solving for Load Combination " + loadCombination.getLabel());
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
    // end solve global problem
    
    for (int glIter = 0; glIter < this.getGlobalLocalIterations(); glIter++) {
      this.iterNumber = glIter + 1;
      System.out.println("\n---------------------------------------------");
      System.out.println("----  Global-Local iteration number " + String.format("%02d", this.iterNumber) + "   ----");
      System.out.println("---------------------------------------------");
      
      if (this.iterNumber > 1) {
         this.eraseGFemGlobalDofs();
      }

      for (int j = 0; j < localAssemblerList.size(); j++) {
        int locNum = j + 1;
        System.out.println("\nSolving Local, 2nd step\nLocal problem number " + locNum);

        this.setLocalAssembler(localAssemblerList.get(j));
        
        //Débora 27/03/2017
        //This is necessary because mfreemodels have mfreelementslist and gfemmodels have elementslist 
        if(localAssembler instanceof MfreeAssembler){
          realLocalElements = ((MfreeModel) localAssembler.getModel()).getMfreeElementsList();
        } else {
          realLocalElements = localAssembler.getModel().getElementsList();
        }
        
 //       System.out.println("GlobalLocal: #Elements " + realLocalElements.size()); 
 //       System.out.println("GlobalLocal: #Nós " + ((MfreeModel) localAssembler.getModel()).getMfreeNodesList().size()); 
        
        // LOCAL PROBLEM
        if (localAssembler.getSizeOfXu() != 0) {
          // begin - init local elements in GFemElement
          //Débora 27/03/2017 - adapted to allow hpcloudmodels 
          for (int i = 0; i < realLocalElements.size(); i++) {
            ArrayList<Element> localElements = new ArrayList<Element>();

            localElements.add(realLocalElements.get(i));
            realLocalElements.get(i).setElementValues("LOCAL_ELEMENTS", localElements);

          }
          // end - creating ArrayList with labels

          localAssembler.addLoading(this.loadCombinationList.get(j));
          if ((this.restraintCombinationList.get(j) != null)) {
            ((FemAssembler) localAssembler).addRestraints(restraintCombinationList.get(j));
          }

          // setting information from global elements to local elements
               
          for (int i = 0; i < realLocalElements.size(); i++) {
            String s = ((String) realLocalElements.get(i).getElementValues("GLOBAL_ELEMENT_LABEL"));
            // String s = ((String)
            // localElements.get(i).getElementValues("GLOBAL_ELEMENT"));
            // getting element with label e
            Element e = globalAssembler.getModel().getElement(s);
            // putting information inside the local element
            realLocalElements.get(i).setElementValues("GLOBAL_ELEMENT", e);
            realLocalElements.get(i).setElementValues("GLOBAL_ELEMENT_LABEL", e.getLabel());
          }
          // }
          
          //
          if (this.iterNumber > 1) {
            for (int i = 0; i < localAssembler.getModel().getElementsList().size(); i++) {
              GFemElement fatherElem = (GFemElement)
              localAssembler.getModel().getElementsList().get(i).getElementValues("GLOBAL_ELEMENT");
              fatherElem.setElementValues(fatherElem.STEP_GL, 2);
            }
          }
          //

            if (localAssembler instanceof MfreeAssembler){
             
                this.loadGlobalResultsIntoLocalModel();
                
         }

          
          sel.setBVector(new IVector(localAssembler.getSizeOfXu()));
          IVector v = localAssembler.getNp();
          System.out.println("globalocal: Np" + v);
          sel.addToBVector(v);
          System.out.println("globalocal: Ep" + localAssembler.getEp());
          sel.addToBVector(localAssembler.getEp());
          sel.addToBVector(this.getLocalCupXp());
        
          if (this.localAssembler.getModel() instanceof MfreeModel || this.localAssembler.getModel() instanceof HpCloudModel) {
            if (!this.localAssembler.getModel().getConstraintImpositionMethod().equalsIgnoreCase("")) {
              IVector f = null;
              if (this.localAssembler.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.LAGRANGE_MULTIPLIERS)) {
                f = ((MfreeAssembler) this.localAssembler).getQlm();
              } else if (this.localAssembler.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.PENALTY_METHOD)) {
                f = ((MfreeAssembler) this.localAssembler).getRpm();
                System.out.println("globalocal: getRpm: " + f);
              } else if (this.localAssembler.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.NITSCHE_METHOD)) {
                f = ((MfreeAssembler) this.localAssembler).getRNm();
                f.add(((MfreeAssembler) this.localAssembler).getRNmComplementary());
              }
              sel.addToBVector(f);
            }
          }

           IMatrix cuu = localAssembler.getCuu();
        //   System.out.println("globalocal: cuu: " + cuu);
          sel.setAMatrix(cuu);

          // Choice of the solver:
          if (this.LocalSolverType == 1) { // Cholesky method
            sel.choleskySolver(cuu, sel.getBVector());

          } else if (this.LocalSolverType == 2) { // Crout method
            sel.croutSolver(cuu, sel.getBVector());

          } else if (this.LocalSolverType == 3) { // Pre-Conditioned Conjugate Gradients method
            sel.preconditionedConjugateGradientsSolver(cuu, sel.getBVector());

          } else if (this.LocalSolverType == 4) { // Babuska Method with PCCG
            sel.babuskaSolverWithPccgDiag(cuu, sel.getBVector());

          } else if (this.LocalSolverType == 200) { // SuiteSparse
            double[] w = new double[sel.getBVector().getSize()];
            w = ((SparseMatrix) cuu).sparseSolver(sel.getBVector().getVector(), w);
            sel.setXVector(new IVector(w));

          } else if (this.LocalSolverType == 201) { // SuiteSparse
            double[] w = new double[sel.getBVector().getSize()];
            w = ((SparseMatrix) cuu).babuskaSparseSolver(sel.getBVector().getVector(), w);
            sel.setXVector(new IVector(w));
          } else {
            sel.croutSolver();
          }

          localAssembler.setXu(sel.getXVector());

          sel.setAMatrix(localAssembler.getCpu());
          sel.setXVector(localAssembler.getXu());
          sel.solverB();
          sel.subFromBVector(localAssembler.getEu());
          sel.addToBVector(this.getLocalCppXp());
          // Subtracting possibles dual variables previously set.
          sel.subFromBVector(localAssembler.getNu());

          localAssembler.setNu(sel.getBVector());
          localAssembler.setXp();
          localAssembler.update();

          IVector desl = localAssembler.getXu();
          System.out.println("globalocal: desl: " + desl);
          
          
          // Internal forces
          IVector forc = localAssembler.getFp();
          System.out.println("globalocal: forc: " + forc);
          double strainEnergy = (desl.dot(forc)) / 2;
          System.out.println("\n Strain Energy, 2nd step Xu*Fp= " + strainEnergy);
          
          
          IVector desl2 = localAssembler.getX();
          System.out.println("globalocal: desl: " + desl2);
          // Internal forces
          IVector forc2 = localAssembler.getE();
          forc2.add(localAssembler.getN());
          
          System.out.println("globalocal: forc: " + forc2);
          double strainEnergy2 = (desl2.dot(forc2)) / 2;
          System.out.println("\n Strain Energy, 2nd step X*(E*N)= " + strainEnergy2);
               
//          interacIntegral = new StressIntensityFactors(crackTipPoint, theta, 2 * integralRadiusMultiplier, fracModes, localAssembler.getModel());
//          KI = interacIntegral.getInteractionIntegral().get(0);
//          KII = interacIntegral.getInteractionIntegral().get(1);
//          System.out.println("mode-I SIF is " + KI);
//          System.out.println("mode-II SIF is " + KII);
          
//          ArrayList<Element> elem = new ArrayList<Element>();
//          elem.add(this.getLocalAssembler().getModel().getElement("E121"));
//          elem.add(this.getLocalAssembler().getModel().getElement("E193"));
//          elem.add(this.getLocalAssembler().getModel().getElement("E315"));
//          elem.add(this.getLocalAssembler().getModel().getElement("E335"));
//          elem.add(this.getLocalAssembler().getModel().getElement("E1"));
//          elem.add(this.getLocalAssembler().getModel().getElement("E3"));
//          stressMeth = new StressMethod(crackTipPoint, theta, elem, localAssembler.getModel(), 0.65, 0.5);
//          double KI_SM = stressMeth.getKI();
//          double KII_SM = stressMeth.getKII();
//          System.out.println("\nmode-I SIF is, stress method: " + KI_SM);
//          System.out.println("mode-II SIF is, stress method: " + KII_SM);
//          interacIntegral = new StressIntensityFactors(crackTipPoint, theta, 2.5 * integralRadiusMultiplier, fracModes, localAssembler.getModel());
//          KI = interacIntegral.getInteractionIntegralPlate().get(0);
//          KII = interacIntegral.getInteractionIntegralPlate().get(1);
//          System.out.println("\nmode-I SIF is " + KI);
//          System.out.println("mode-II SIF is " + KII);
//          
//          ArrayList<Element> elem = new ArrayList<Element>();
////          elem.add(this.getLocalAssembler().getModel().getElement("E121"));
////          elem.add(this.getLocalAssembler().getModel().getElement("E193"));
////          elem.add(this.getLocalAssembler().getModel().getElement("E315"));
////          elem.add(this.getLocalAssembler().getModel().getElement("E335"));
////          elem.add(this.getLocalAssembler().getModel().getElement("E1"));
//          elem.add(this.getLocalAssembler().getModel().getElement("E143"));
//          stressMeth = new StressMethod(crackTipPoint, theta, elem, localAssembler.getModel(), 0.25, 0.75);
//          double KI_SM = stressMeth.getKiPlate();
//          double KII_SM = stressMeth.getKiiPlate();
//          System.out.println("\nmode-I SIF is, stress method: " + KI_SM);
//          System.out.println("mode-II SIF is, stress method: " + KII_SM);

        } else {
          Iterator<LoadCombination> it = this.localAssembler.getModel().getLoadCombinationsList().iterator();
          while (it.hasNext()) {
            localAssembler.initLoading();
            System.out.println("Solving for Load Combination " + loadCombination.getLabel());
            sel.setBVector(new IVector(localAssembler.getSizeOfXp()));
            sel.setAMatrix(localAssembler.getCpu());
            sel.setXVector(localAssembler.getXu());
            sel.solverB();
            sel.subFromBVector(localAssembler.getEu());
            sel.addToBVector(this.getCppXp());
            // Subtracting possibles dual variables previously set.
            sel.subFromBVector(localAssembler.getNu());
            localAssembler.setNu(sel.getBVector());

            localAssembler.setXp();
            localAssembler.update();
          }
        }
        // end solve local problem

      }

      // begin enterlude

      ArrayList<ArrayList<String>> fatherInfo = new ArrayList<ArrayList<String>>();
      fatherInfo = this.getFatherInfo();
      this.setLocalInGlobal(fatherInfo);
      this.createGlDofs();
      
      globalAssembler.numberEquations();
      // rps
      if (globalAssembler instanceof GFemAssemblerSparse) { // createGLDofs() changes the
                                                            // sparse pattern. Thus, rebuild it.
        ((GFemAssemblerSparse) globalAssembler).setSparseDs();
      }
      // rps
      // end - setting elements from fatherInfo labels and informing the node
      // about the GlobalLocal enrichment

      // ends enterlude

      // BACK to global solution
      if (globalAssembler.getSizeOfXu() != 0) {
        System.out.println("\n\nSolving Global-Local, 3rd step");

        sel.setBVector(new IVector(globalAssembler.getSizeOfXu()));
        globalAssembler.addLoading(loadCombination);
        if (this.restraintCombination != null) {
          ((FemAssembler) globalAssembler).addRestraints(restraintCombination);
        }
        IVector v = globalAssembler.getNp();
        System.out.println("globalocal: Np" + v);
        
        sel.addToBVector(v);
        IVector ep = globalAssembler.getEp();
        System.out.println("globalocal: Ep" + ep);
        sel.addToBVector(ep);
        sel.addToBVector(this.getCupXp());
        IMatrix cuu = globalAssembler.getCuu();
      //  System.out.println("globallocal - getCuu - cuu matrix " + cuu);
        sel.setAMatrix(cuu);

        // Choice of the solver:
        long startTime = System.currentTimeMillis();
        if (this.GlobalLocalSolverType == 1) { // Cholesky method
          sel.choleskySolver(cuu, sel.getBVector());

        } else if (this.GlobalLocalSolverType == 2) { // Crout method
          sel.croutSolver(cuu, sel.getBVector());

        } else if (this.GlobalLocalSolverType == 3) { // PCCG method
          sel.preconditionedConjugateGradientsSolver(cuu, sel.getBVector());

        } else if (this.getGlobalLocalSolverType() == 4) { // Babuska Method with PCCG
          sel.babuskaSolverWithPccgDiag(cuu, sel.getBVector());

        } else if (this.GlobalLocalSolverType == 200) { // SuiteSparse
          double[] w = new double[sel.getBVector().getSize()];
          w = ((SparseMatrix) cuu).sparseSolver(sel.getBVector().getVector(), w);
          sel.setXVector(new IVector(w));

        } else if (this.GlobalLocalSolverType == 201) { // SuiteSparse
          double[] w = new double[sel.getBVector().getSize()];
          w = ((SparseMatrix) cuu).babuskaSparseSolver(sel.getBVector().getVector(), w);
          sel.setXVector(new IVector(w));
        } else {
          sel.croutSolver();
        }
        long endTime = System.currentTimeMillis();
        System.out.println("\nSolver took:  " + (endTime - startTime) + "ms");
        // System.out.println("Norm 2 Condition Number is = " + cuu.cond());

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

//        IVector desl = globalAssembler.getXu();
//        IVector forc = globalAssembler.getFp();
//        double strainEnergy = (desl.dot(forc)) / 2;
//        System.out.println("\nStrain Energy, 3rd step = " + strainEnergy + "\n");
        
        IVector desl = globalAssembler.getX();
        IVector forc = globalAssembler.getE();
        double strainEnergy = (desl.dot(forc)) / 2;
        System.out.println("\nStrain Energy, 3rd step X*E= " + strainEnergy + "\n");
        
        int ngl = forc.getSize();
        System.out.println("Degrees of freedom = " + ngl);
        
         desl = globalAssembler.getXu();
         forc = globalAssembler.getFp();
         strainEnergy = (desl.dot(forc)) / 2;
        System.out.println("\nStrain Energy, 3rd step Xu*Fp= " + strainEnergy + "\n");
     
        desl = globalAssembler.getX();
        forc = globalAssembler.getE();
        forc.add(globalAssembler.getN());
        strainEnergy = (desl.dot(forc)) / 2;
       System.out.println("\nStrain Energy, 3rd step X*(E+N)= " + strainEnergy + "\n");
       
       
//       //Do branch da Karla
//       
//        System.out.println("Tensão:");
//       
//       ArrayList <double[]> a = new ArrayList <double[]>();
//       
//       
//       
//       
//       double[] a6 = {3.55,5,5};
//       double[] a7 = {3.05,5,5};
//       double[] a8 = {0.05,5,5};
//       
//       
//      
//       a.add(a6);
//       a.add(a7);
//       a.add(a8);
//       
//       String variavelThiago = "a6";
//       
//       for(int loop = 0; loop < 3; loop++)
//       {
//         switch (variavelThiago)
//           {
//             case "a6":
//               for(int iteracao = 0; iteracao < 2; iteracao++)
//                   {
//                     GFemElement father = new GFemElement();
//                     GFemElement aux1 = new GFemElement();
//                     
//                     if(iteracao == 0)
//                     {
//                       father = (GFemElement) globalAssembler.getModel().getElementsList().get(226);
//                       ListIterator<Element> le = ((ArrayList<Element>) father.getElementValues("LOCAL_ELEMENTS")).listIterator();
//                         while (le.hasNext()) {
//                         Element aux = le.next();
//                         
//                         if (aux.getIncidence().get(0).getX() >= 3.5 && aux.getIncidence().get(1).getX() <= 3.625)
//                         {
//                           if(aux.getIncidence().get(0).getY() >= 4.875 && aux.getIncidence().get(3).getY() <= 5)
//                           {
//                             if(aux.getIncidence().get(0).getZ() >= 4.75 && aux.getIncidence().get(4).getZ() <= 5)
//                             {
//                               aux1 = (GFemElement) aux;
//                             }
//                           }
//                         }
//                         }
//                     }
//                     else 
//                     {
//                       father = (GFemElement) globalAssembler.getModel().getElementsList().get(221);
//                       ListIterator<Element> le = ((ArrayList<Element>) father.getElementValues("LOCAL_ELEMENTS")).listIterator();
//                         while (le.hasNext()) {
//                         Element aux = le.next();
//                         
//                         if (aux.getIncidence().get(0).getX() >= 3.5 && aux.getIncidence().get(1).getX() <= 3.625)
//                         {
//                           if(aux.getIncidence().get(0).getY() >= 5 && aux.getIncidence().get(3).getY() <= 5.125)
//                           {
//                             if(aux.getIncidence().get(0).getZ() >= 4.75 && aux.getIncidence().get(4).getZ() <= 5)
//                             {
//                               aux1 = (GFemElement) aux;
//                             }
//                           }
//                         }
//                         }
//                     }
//                     
//                     double[] natCoordInGlobalElement1 = aux1.getNaturalCoords(new IPoint3d(a.get(0)[0], a.get(0)[1], a.get(0)[2])).getCoords();
//                     
//                     IMatrix matrixFinalB = new IMatrix(6,father.getNumberOfDegreesOfFreedom());
//                     IMatrix t = new IMatrix(father.getNumberOfDegreesOfFreedom(), father.getNumberOfDegreesOfFreedom());
//                       t.setIdentity();
//                       IMatrix c = father.getCartesianNodalCoordsMatrix();
//                     IVector displ = new IVector(father.getStateVariables());
//
//                       IMatrix matrixB;
//                       IMatrix dG = ((EnrichedShape) aux1.getShape()).getDerivedShapeFunction(natCoordInGlobalElement1, aux1);
//                       IMatrix d2 = aux1.getShape().getSecondDerivedShapeFunction(natCoordInGlobalElement1, c);
//                       IMatrix n2 = ((EnrichedShape) aux1.getShape()).getShapeFunction(natCoordInGlobalElement1, aux1);
//                       matrixB = ((GFemAnalysisModel) aux1.getAnalysisModel()).getInternalVariablesOperator(dG, d2, n2, c);
//                       matrixB = father.getDegenerations().get(0).internalVariableOperatorModifier(matrixB);
//                       
//                       matrixFinalB.add(matrixB);
//                     
//                       IMatrix matrixC = father.getDegenerations().get(0).mountC();
//
//                       matrixFinalB = matrixC.mul2(matrixFinalB);
//                       
//                       IVector strain = matrixFinalB.mul(t.mul(displ));
//                       
//                       System.out.println((1) +": "+strain);
//                   } 
//               break;
//               
//             case "a7":
//               for(int iteracao = 0; iteracao < 2; iteracao++)
//                   {
//                     GFemElement father = new GFemElement();
//                     GFemElement aux1 = new GFemElement();
//                     
//                     if(iteracao == 0)
//                     {
//                       father = (GFemElement) globalAssembler.getModel().getElementsList().get(226);
//                       ListIterator<Element> le = ((ArrayList<Element>) father.getElementValues("LOCAL_ELEMENTS")).listIterator();
//                         while (le.hasNext()) {
//                         Element aux = le.next();
//                         
//                         if (aux.getIncidence().get(0).getX() >= 3.0 && aux.getIncidence().get(1).getX() <= 3.125)
//                         {
//                           if(aux.getIncidence().get(0).getY() >= 4.875 && aux.getIncidence().get(3).getY() <= 5)
//                           {
//                             if(aux.getIncidence().get(0).getZ() >= 4.75 && aux.getIncidence().get(4).getZ() <= 5)
//                             {
//                               aux1 = (GFemElement) aux;
//                             }
//                           }
//                         }
//                         }
//                     }
//                     else 
//                     {
//                       father = (GFemElement) globalAssembler.getModel().getElementsList().get(221);
//                       ListIterator<Element> le = ((ArrayList<Element>) father.getElementValues("LOCAL_ELEMENTS")).listIterator();
//                         while (le.hasNext()) {
//                         Element aux = le.next();
//                         
//                         if (aux.getIncidence().get(0).getX() >= 3.0 && aux.getIncidence().get(1).getX() <= 3.125)
//                         {
//                           if(aux.getIncidence().get(0).getY() >= 5 && aux.getIncidence().get(3).getY() <= 5.125)
//                           {
//                             if(aux.getIncidence().get(0).getZ() >= 4.75 && aux.getIncidence().get(4).getZ() <= 5)
//                             {
//                               aux1 = (GFemElement) aux;
//                             }
//                           }
//                         }
//                         }
//                     }
//                     
//                     double[] natCoordInGlobalElement1 = aux1.getNaturalCoords(new IPoint3d(a.get(1)[0], a.get(1)[1], a.get(1)[2])).getCoords();
//                     
//                     IMatrix matrixFinalB = new IMatrix(6,father.getNumberOfDegreesOfFreedom());
//                     IMatrix t = new IMatrix(father.getNumberOfDegreesOfFreedom(), father.getNumberOfDegreesOfFreedom());
//                       t.setIdentity();
//                       IMatrix c = father.getCartesianNodalCoordsMatrix();
//                     IVector displ = new IVector(father.getStateVariables());
//
//                       IMatrix matrixB;
//                       IMatrix dG = ((EnrichedShape) aux1.getShape()).getDerivedShapeFunction(natCoordInGlobalElement1, aux1);
//                       IMatrix d2 = aux1.getShape().getSecondDerivedShapeFunction(natCoordInGlobalElement1, c);
//                       IMatrix n2 = ((EnrichedShape) aux1.getShape()).getShapeFunction(natCoordInGlobalElement1, aux1);
//                       matrixB = ((GFemAnalysisModel) aux1.getAnalysisModel()).getInternalVariablesOperator(dG, d2, n2, c);
//                       matrixB = father.getDegenerations().get(0).internalVariableOperatorModifier(matrixB);
//                       
//                       matrixFinalB.add(matrixB);
//                     
//                       IMatrix matrixC = father.getDegenerations().get(0).mountC();
//
//                       matrixFinalB = matrixC.mul2(matrixFinalB);
//                       
//                       IVector strain = matrixFinalB.mul(t.mul(displ));
//                       
//                       System.out.println((2) +": "+strain);
//                   } 
//               break;
//               
//             case "a8":
//               for(int iteracao = 0; iteracao < 2; iteracao++)
//                   {
//                     GFemElement father = new GFemElement();
//                     GFemElement aux1 = new GFemElement();
//                     
//                     if(iteracao == 0)
//                     {
//                       father = (GFemElement) globalAssembler.getModel().getElementsList().get(229);
//                       ListIterator<Element> le = ((ArrayList<Element>) father.getElementValues("LOCAL_ELEMENTS")).listIterator();
//                         while (le.hasNext()) {
//                         Element aux = le.next();
//                         
//                         if (aux.getIncidence().get(0).getX() >= 0 && aux.getIncidence().get(1).getX() <= 1)
//                         {
//                           if(aux.getIncidence().get(0).getY() >= 4 && aux.getIncidence().get(3).getY() <= 5)
//                           {
//                             if(aux.getIncidence().get(0).getZ() >= 4 && aux.getIncidence().get(4).getZ() <= 5)
//                             {
//                               aux1 = (GFemElement) aux;
//                             }
//                           }
//                         }
//                         }
//                     }
//                     else 
//                     {
//                       father = (GFemElement) globalAssembler.getModel().getElementsList().get(224);
//                       ListIterator<Element> le = ((ArrayList<Element>) father.getElementValues("LOCAL_ELEMENTS")).listIterator();
//                         while (le.hasNext()) {
//                         Element aux = le.next();
//                         
//                         if (aux.getIncidence().get(0).getX() >= 0 && aux.getIncidence().get(1).getX() <= 1)
//                         {
//                           if(aux.getIncidence().get(0).getY() >= 5 && aux.getIncidence().get(3).getY() <= 6)
//                           {
//                             if(aux.getIncidence().get(0).getZ() >= 4 && aux.getIncidence().get(4).getZ() <= 5)
//                             {
//                               aux1 = (GFemElement) aux;
//                             }
//                           }
//                         }
//                         }
//                     }
//                     
//                     double[] natCoordInGlobalElement1 = aux1.getNaturalCoords(new IPoint3d(a.get(2)[0], a.get(2)[1], a.get(2)[2])).getCoords();
//                     
//                     IMatrix matrixFinalB = new IMatrix(6,father.getNumberOfDegreesOfFreedom());
//                     IMatrix t = new IMatrix(father.getNumberOfDegreesOfFreedom(), father.getNumberOfDegreesOfFreedom());
//                       t.setIdentity();
//                       IMatrix c = father.getCartesianNodalCoordsMatrix();
//                     IVector displ = new IVector(father.getStateVariables());
//
//                       IMatrix matrixB;
//                       IMatrix dG = ((EnrichedShape) aux1.getShape()).getDerivedShapeFunction(natCoordInGlobalElement1, aux1);
//                       IMatrix d2 = aux1.getShape().getSecondDerivedShapeFunction(natCoordInGlobalElement1, c);
//                       IMatrix n2 = ((EnrichedShape) aux1.getShape()).getShapeFunction(natCoordInGlobalElement1, aux1);
//                       matrixB = ((GFemAnalysisModel) aux1.getAnalysisModel()).getInternalVariablesOperator(dG, d2, n2, c);
//                       matrixB = father.getDegenerations().get(0).internalVariableOperatorModifier(matrixB);
//                       
//                       matrixFinalB.add(matrixB);
//                     
//                       IMatrix matrixC = father.getDegenerations().get(0).mountC();
//
//                       matrixFinalB = matrixC.mul2(matrixFinalB);
//                       
//                       IVector strain = matrixFinalB.mul(t.mul(displ));
//                       
//                       System.out.println((3) +": "+strain);
//                   } 
//               break;
//               
//             default:
//               break;
//           }
//         
//         if(variavelThiago == "a6")
//           variavelThiago = "a7";
//         else if (variavelThiago == "a7")
//           variavelThiago = "a8";
//       }
       
      } else {
        Iterator<LoadCombination> it = this.globalAssembler.getModel().getLoadCombinationsList().iterator();
        while (it.hasNext()) {
          globalAssembler.initLoading();
          System.out.println("Solving for Load Combination " + loadCombination.getLabel());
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
    }
  }

  private void loadGlobalResultsIntoLocalModel(){
    
    ArrayList<Element> bcElements = ((MfreeModel) localAssembler.getModel()).getMfreeBoundaryElementsList("ESSENTIAL_BOUNDARIES");  
   
    Iterator<Element> bcElementsIterator = bcElements.listIterator();
    
    while(bcElementsIterator.hasNext()){
      Element bcElem = bcElementsIterator.next();
      
      //For now, the bcElem has the same name as the element that contains it as a border. 
      //It will not work if a element has 2 bcElem or if the local element is not the same as the global element
      //(ex. 1 global element with four local elements). 
      //this is not used 
      //globalAssembler.getModel().getElement(bcElem.getLabel());
        
        for(int i=0;i<bcElem.getIncidence().size();i++){
    
          //Debora - 18-12-17 - this will work only for the  example I'm currently working with, 
          //where the global and local models share the same coordinate system. 
          //It is necessary to transform coordinates.
          
          Node n = globalAssembler.getModel().getNode(bcElem.getIncidence().get(i).getX(), bcElem.getIncidence().get(i).getY());
         // System.out.println("bcElem node: " + bcElem.getIncidence().get(i).getX() + " " + bcElem.getIncidence().get(i).getY() + "**************************************");
          
          //if the local node is not also a global node
          if (n == (null)){
            //Existe um método que checa se um elemento contém um dado nó? 
            //Acho que tenho que usar o método isPointInsinePolygon 
                        
            //Finding a global element that contains the Local Boundary Node 
            ParametricElement globalElem;
            
            for(int j = 0; j < globalAssembler.getModel().getElementsList().size(); j++){ 
              
             ArrayList<IPoint3d> vertices = new   ArrayList<IPoint3d>();
             ParametricElement currentElem = (ParametricElement) globalAssembler.getModel().getElementsList().get(j);
              
          //   System.out.println("Element label: " + currentElem.getLabel());
             
             for(int k = 0; k < currentElem.getIncidence().size(); k++){
               
                vertices.add( currentElem.getIncidence().get(k).getPoint());
        //      System.out.println("Incidence: " + currentElem.getIncidence().get(k).getLabel());
                
             }
          
              if (ComputationalGeometry.isPointInOrOnPolygon(bcElem.getIncidence().get(i), vertices)) {
               
                //Global Element that contains the current point
                globalElem = currentElem; 
            //    System.out.println("Global Element label: " + globalElem.getLabel());
                
                //Shape 
                EnrichedShape shape = (EnrichedShape) globalElem.getShape();
                
                //I have a local real coordinate, I need a global natural coordinate 
                
                double[] natCoordFromMasterElem = globalElem.getNaturalCoords(bcElem.getIncidence().get(i)).getCoords();
                IMatrix cartesianNodalCoordsMatrix = globalElem.getLocalCartesianNodalCoordsMatrix();
                
          
                //Shape Functions
                IMatrix shapeFunction = shape.getShapeFunction(natCoordFromMasterElem, globalElem);
                
                IMatrix shapeFunc = globalElem.getAnalysisModel().getStateVariablesOperator(shapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
                               
                //Displacements 
                double[] nodalDisplacementOnDouble = globalElem.getStateVariables();
                IVector nodalDisplacementOnDoubleVec = new IVector(nodalDisplacementOnDouble);
                IVector functionDisplacement = shapeFunc.mul(nodalDisplacementOnDoubleVec);
                
                //Node displacements 
                DoublePointValues displacement = new DoublePointValues();
                for (int m = 0; m < functionDisplacement.getSize(); m++){
                  displacement.addDoublePointValue(m,functionDisplacement.getElement(m));
                }
                
                bcElem.getIncidence().get(i).setNodeValues(Node.PRE_STATE_VARIABLE, displacement);
             //   System.out.println("displ: " + functionDisplacement.toString()); 
       //         System.out.println("displ: " + functionDisplacement.toString()); 
              } 
                        
            }
            
          } else {
            
            DoublePointValues displacement = (DoublePointValues) n.getNodeValues(Node.STATE_VARIABLE);
            bcElem.getIncidence().get(i).setNodeValues(Node.PRE_STATE_VARIABLE, displacement);
       //     System.out.println("Global Node displ: " + displacement.getDoublePointValue(0) + " " + displacement.getDoublePointValue(1)); 
          }
          
        }
      
   }

  }
  
  private void createMfreeBoundaryElementFromBoundaryInfo(){
    
    //Débora - não sei se este método está sendo usado. 
    ArrayList<Element> mfreeElementsList = ((MfreeModel)localAssembler.getModel()).getMfreeElementsList();
    Iterator<Element> mfreeElementsListIterator = mfreeElementsList.listIterator();
        
    while (mfreeElementsListIterator.hasNext()){
        Element mfreeElement = mfreeElementsListIterator.next();
        ArrayList<Integer> boundaryInformation = (ArrayList<Integer>) mfreeElement.getElementValues("BOUNDARY_INFORMATION");
        
        for (int i = 0; i <boundaryInformation.size(); i++){
        
          if (boundaryInformation.get(i) == 3){
            String label = mfreeElement.getLabel();
            int intOrder = 2;
            
            ElementLineValue elmRestraint = new ElementLineValue();
            
            for (int j=0;j<2;j++){
              PointValue ptRestraint = new PointValue();
              //Coords                
              double x = 0;
              double y = 0;
              double z = 0;
              ptRestraint.setCoord(new IPoint3d(x, y, z));
            
              //Displacement 
              DoublePointValues dpv1 = new DoublePointValues();
             
              dpv1.addPointValue(0);
              dpv1.addPointValue(0);           
              
              ptRestraint.setValue(dpv1);
            
              //Nature           
              BooleanPointValues bpv1 = new BooleanPointValues();
              bpv1.addPointValue(true);
              bpv1.addPointValue(true);
            
              ptRestraint.setNature(bpv1);
            
              elmRestraint.add(ptRestraint);
            }
            
            elmRestraint.initShape();     
          
          if (localAssembler.getModel() instanceof HpCloudModel) {
            Element elm = ((HpCloudModel) localAssembler.getModel()).addMfreeBoundaryElement(elmRestraint, label, true, intOrder);
            Element odlElm = elm;
            elm.setParametricElm(odlElm);
          } else if (localAssembler.getModel() instanceof MfreeModel) {
            ((MfreeModel) localAssembler.getModel()).addMfreeBoundaryElement(elmRestraint, label, true, intOrder, mfreeElement);
          }
         }
        }
        
        ArrayList<MfreeNode> mfNodes = ((MfreeModel) localAssembler.getModel()).getMfreeNodesList();
        
        Iterator<MfreeNode> kr =  ((MfreeModel) localAssembler.getModel()).getMfreeBoundaryNodesList("ESSENTIAL_BOUNDARIES").iterator();
        while (kr.hasNext()) {
          MfreeNode boundaryNode = (kr.next());
          boundaryNode.setSupportDomain(boundaryNode.findNodeSupportDomain(mfNodes, ((MfreeModel) localAssembler.getModel()).getListOfSegments()));
        }
    }
  }
  
  
  /**
   * Returns the Cup*Xp of global Assembler FemModel.
   * 
   * <p>The data is stored in the same order of equations.<br>
   * Ex.: CupXp[0] is related to equation -1.
   * @return The Cup*Xp of this Assembler FemModel.
   * @throws Exception
   *           (Added by Luciana, 08/07/07, in order to not break the execution
   *           when runned by web Service - substitution of system.exit)
   */
  private IVector getCupXp() throws Exception {
    IMatrix cup = globalAssembler.getCup();
    IVector fed = new IVector(cup.getNumRow());
    fed.mul(cup, globalAssembler.getXp());
    fed.negate();
    return (fed);
  }

  /**
   * Returns the Cup*Xp of local Assembler FemModel.
   * <p>The data is stored in the same order of equations.<br>
   * Ex.: CupXp[0] is related to equation -1.
   * @return The Cup*Xp of this Assembler FemModel.
   * @throws Exception
   *           (Added by Luciana, 08/07/07, in order to not break the execution
   *           when runned by web Service - substitution of system.exit)
   */
  
  private IVector getLocalCupXp() throws Exception {
    IMatrix cup = localAssembler.getCup();
    IVector fed = new IVector(cup.getNumRow());
    fed.mul(cup, localAssembler.getXp());
    fed.negate();
    return (fed);
  }

  /**
   * Returns the Cpp*Xp of this Assembler FemModel.
   * <p>The data is stored in the same order of equations.<br>
   * Ex.: CppXp[0] is related to equation -1.
   * @return The Cpp*Xp of this Assembler FemModel.
   * @throws Exception
   *           (Added by Luciana, 08/07/07, in order to not break the execution
   *           when runned by web Service - substitution of system.exit)
   */
  private IVector getCppXp() throws Exception {
    IMatrix cpp = globalAssembler.getCpp();
    IVector fed = new IVector(cpp.getNumRow());
    fed.mul(cpp, globalAssembler.getXp());
    return (fed);
  }

  /**
   * Returns the Cpp*Xp of localAssembler FemModel.
   * <p>The data is stored in the same order of equations.<br>
   * Ex.: CppXp[0] is related to equation -1.
   * @return The Cpp*Xp of this Assembler FemModel.
   * @throws Exception
   *           (Added by Luciana, 08/07/07, in order to not break the execution
   *           when runned by web Service - substitution of system.exit)
   */
  private IVector getLocalCppXp() throws Exception {
    IMatrix cpp = localAssembler.getCpp();
    IVector fed = new IVector(cpp.getNumRow());
    fed.mul(cpp, localAssembler.getXp());
    return (fed);
  }

  /** {@inheritDoc} */
  @Override
  public void addObserver(Observer arg0) {
  }

  /** {@inheritDoc} */
  @Override
  public LoadCombination getLoadCombination() {
    return loadCombination;
  }

  /** {@inheritDoc} */
  @Override
  public ValueCombination getRestraintCombination() {
    return restraintCombination;
  }

  /** {@inheritDoc} */
  @Override
  public void setLoadCombination(LoadCombination lc) {
    this.getAssembler().getModel().setCurrentLoadCombination(lc.getLabel());
    this.loadCombination = lc;
  }

  /** {@inheritDoc} */
  @Override
  public void setRestraintCombination(ValueCombination lc) {
    ((GFemModel) this.getAssembler().getModel()).setCurrentRestraintCombination(lc.getLabel());
    this.restraintCombination = lc;
  }

  /** {@inheritDoc} */
  @Override
  public boolean isCombinable(AnalysisModel am) {
    if (am instanceof Axisymmetric || am instanceof Beam || am instanceof BfsKirchhoffPlate || am instanceof CkzKirchhoffPlate || am instanceof CowperKirchhoffPlate || am instanceof EulerSpaceFrame
        || am instanceof Grid || am instanceof Heterosis || am instanceof Line1D || am instanceof Line2D || am instanceof Line3D || am instanceof MzcKirchhoffPlate || am instanceof PlaneFrame
        || am instanceof PlaneStrain || am instanceof PlaneStress || am instanceof PlaneTruss || am instanceof PolarPlaneStrain || am instanceof PolarPlaneStress || am instanceof ReissnerMindlinPlate
        || am instanceof Solid || am instanceof SpaceFrame || am instanceof SpaceTruss || am instanceof TimoshenkoSpaceFrame) {
      return true;
    }
    return false;
  }

  /**
   * Returns GlobalSolvertupe.
   * @return GlobalSolvertupe
   */
  public int getGlobalSolverType() {
    return GlobalSolverType;
  }

  /**
   * Sets GlobalSolvertupe.
   * @param globalSolverType GlobalSolverType
   */
  public void setGlobalSolverType(int globalSolverType) {
    this.GlobalSolverType = globalSolverType;
  }

  /**
   * Returns LocalSolvertupe.
   * @return LocalSolvertupe
   */
  public int getLocalSolverType() {
    return LocalSolverType;
  }

  /**
   * Sets LocalSolvertupe.
   * @param localSolverType LocalSolverType
   */
  public void setLocalSolverType(int localSolverType) {
    this.LocalSolverType = localSolverType;
  }

  /**
   * Returns GlobalLocalSolvertype.
   * @return GlobalLocalSolvertype
   */
  public int getGlobalLocalSolverType() {
    return GlobalLocalSolverType;
  }

  /**
   * Sets GlobalLocalSolvertype.
   * @param globalLocalSolverType globalLocalSolverType
   */
  public void setGlobalLocalSolverType(int globalLocalSolverType) {
    this.GlobalLocalSolverType = globalLocalSolverType;
  }

  /**
   * Returns GlobalLocalIterations.
   * @return GlobalLocalIterations
   */
  public int getGlobalLocalIterations() {
    if (this.GlobalLocalIterations == 0) {
      this.GlobalLocalIterations = 1;
    }
    return GlobalLocalIterations;
  }
  
  /**
   * Sets GlobalLocalIterations.
   * @param globalLocalIterations globalLocalIterations
   */
  public void setGlobalLocalIterations(int globalLocalIterations) {
    this.GlobalLocalIterations = globalLocalIterations;
  }  

  public String getEnrichmentType() {
    return enrichmentType;
  }

  public void setEnrichmentType(String enrichmentType) {
    this.enrichmentType = enrichmentType;
  }

  public IPoint3d getCrackTipPoint() {
    return crackTipPoint;
  }

  public void setCrackTipPoint(IPoint3d crackTipPoint) {
    this.crackTipPoint = crackTipPoint;
  }

  /**
   * Returns the sel.
   * @return the sel
   */
  public LinearEquationSystems getSel() {
    return sel;
  }


  /**
   * @return path of the global file.
   */
  public ArrayList<String> getLocalPath() {
    return localPath;
  }

  /**
   * @param localPath
   *          path of global file.
   */
  public void setLocalPath(ArrayList<String> localPath) {
    this.localPath = localPath;
  }

  /**
   * @return globalEnrichedNodes.
   */
  public ArrayList<String> getGlobalEnrichedNodes() {
    return globalEnrichedNodes;
  }

  /**
   * @param globalEnrichedNodes
   *          globalEnrichedNodes.
   */
  public void setGlobalEnrichedNodes(ArrayList<String> globalEnrichedNodes) {
    this.globalEnrichedNodes = globalEnrichedNodes;
  }

  /**
   * @param localEnricherList
   *          localEnricherList.
   */
  public void setLocalEnricher(ArrayList<String> localEnricherList) {
    this.localEnricherList = localEnricherList;
  }

  /**
   * Returns localEnricherList.
   * @return localEnricherList
   */
  public ArrayList<String> getLocalEnricher() {
    return localEnricherList;
  }

  /**
   * Returns local assembler.
   * @return local assembler
   */
  public ArrayList<Assembler> getLocalAssemblerList() {
    return localAssemblerList;
  }

  /**
   * Sets LocalAssemblerList.
   * @param localAssemblerList assembler
   */
  public void setLocalAssemblerList(ArrayList<Assembler> localAssemblerList) {
    this.localAssemblerList = localAssemblerList;
  }

  /**
   * Returns global path.
   * @return the global path
   */
  public String getGlobalPath() {
    return globalPath;
  }

  /**
   * Sets the global path.
   * @param globalPath path
   */
  public void setGlobalPath(String globalPath) {
    this.globalPath = globalPath;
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

  public ArrayList<ArrayList<String>> getFatherInfo(Assembler localAssembler, ArrayList<ArrayList<String>> fatherInfo) {

    ArrayList<String> elementsLocked = new ArrayList<String>();

    for (int i = 0; i < fatherInfo.size(); i++) {
      elementsLocked.add(fatherInfo.get(i).get(0));
    }

    // ArrayList<ArrayList<String>> fatherInfo = new
    // ArrayList<ArrayList<String>>();

    for (int i = 0; i < localAssembler.getModel().getNumberOfElements(); i++) {
      // setting the local model name in a certain local element
      String localName = localAssembler.getModel().getLabel();
      ((GFemElement) localAssembler.getModel().getElementsList().get(i)).setElementValues("LOCAL_NAME", localName);

      // getting the global element for a certain local element
      String fatherElementLabel = ((GFemElement) ((GFemElement) localAssembler.getModel().getElementsList().get(i)).getElementValues("GLOBAL_ELEMENT")).getLabel();

      boolean createLine = true;
      if (fatherInfo.size() != 0) {
        createLine = true;
        for (int j = 0; j < fatherInfo.size(); j++) { // !

          if (fatherInfo.get(j).get(0) == fatherElementLabel) {

            // verifica se um dos elementos locked
            boolean locked = false;
            for (int k = 0; k < elementsLocked.size(); k++) {
              if (fatherElementLabel == elementsLocked.get(k)) {
                locked = true;
              }
            }

            // se nao for um dos elementos locked
            if (locked == false) {
              fatherInfo.get(j).add(localAssembler.getModel().getElementsList().get(i).getLabel());
            }
            createLine = false;
          }
        }
        if (createLine) {
          ArrayList<String> newLine = new ArrayList<String>();
          newLine.add(fatherElementLabel);
          newLine.add(localAssembler.getModel().getElementsList().get(i).getLabel());
          fatherInfo.add(newLine);
        }
      }
      if (fatherInfo.size() == 0) {
        ArrayList<String> newLine = new ArrayList<String>();
        newLine.add(fatherElementLabel);
        newLine.add(localAssembler.getModel().getElementsList().get(i).getLabel());
        fatherInfo.add(newLine);
      }
    }

    return fatherInfo;
  }

  @SuppressWarnings("unchecked")
  public ArrayList<ArrayList<String>> getFatherInfo() {

    ArrayList<ArrayList<String>> fatherInfo = new ArrayList<ArrayList<String>>();
    ArrayList<ArrayList<Element>> fatherInfoElm = new ArrayList<ArrayList<Element>>();

    for (int i = 0; i < this.localAssemblerList.size(); i++) {

      Assembler localAssembler = this.localAssemblerList.get(i);
      ArrayList<String> elementsLocked = new ArrayList<String>();
      ArrayList<Integer> elementsLockedDiv = new ArrayList<Integer>();
      int contElm = 0;

      // after each local model the elements locked are actualized
      for (int j = 0; j < fatherInfo.size(); j++) {
        elementsLocked.add(fatherInfo.get(j).get(0));
      }

      for (int j = elementsLockedDiv.size(); j < fatherInfo.size(); j++) {
        elementsLockedDiv.add(fatherInfo.get(j).size() - 1);
      }
      
      //Débora 27-03-17 - alterações para funcionar com modelo local sem malha
      ArrayList<Element> elemList;
      
      if(localAssembler instanceof MfreeAssembler){
        elemList = ((MfreeModel) localAssembler.getModel()).getMfreeElementsList();
      } else {
        elemList= localAssembler.getModel().getElementsList();
      }
      
    
      for (int j = 0; j < elemList.size(); j++) {
        // setting the local model name from the current element
        String localName = localAssembler.getModel().getLabel();
      
        Element fatherElement;
        String fatherElementLabel;    
       
        
          elemList.get(j).setElementValues("LOCAL_NAME", localName);


         // getting the global element from the current element
         fatherElement = (Element) elemList.get(j).getElementValues("GLOBAL_ELEMENT");
         fatherElementLabel = fatherElement.getLabel();
          
       
        boolean createLine = true;
        if (fatherInfo.size() != 0) {
          createLine = true;
          for (int k = 0; k < fatherInfo.size(); k++) { // !

            if (fatherInfo.get(k).get(0) == fatherElementLabel) {

              // verifica se um dos elementos locked
              boolean locked = false;
              for (int m = 0; m < elementsLocked.size(); m++) {
                if (fatherElementLabel == elementsLocked.get(m)) {
                  locked = true;
                  int numDiv = elementsLockedDiv.get(m);
                  while (contElm < numDiv) {
                    Element mainElementTwin = fatherInfoElm.get(k).get(contElm + 1);
                    ((ArrayList<Element>) mainElementTwin.getElementValues("LOCAL_TWINS")).add(elemList.get(j));
                    contElm++;
                  }
                  if (contElm == numDiv) {
                    contElm = 0;
                  }
                }
              }

              // se n�o for um dos elementos locked
              if (locked == false) {
                fatherInfo.get(k).add(elemList.get(j).getLabel());
                fatherInfoElm.get(k).add(elemList.get(j));

                // Element mainElementTwin = fatherInfoElm.get(k).get(contElm);
                Element mainElementTwin = elemList.get(j);
                if (((ArrayList<Element>) mainElementTwin.getElementValues("LOCAL_TWINS")) != null) {

                  ((ArrayList<Element>) mainElementTwin.getElementValues("LOCAL_TWINS"))
                      .add(elemList.get(j));

                } else {
                  ArrayList<Element> createMainTwin = new ArrayList<Element>();
                  createMainTwin.add(elemList.get(j));
                  elemList.get(j).setElementValues("LOCAL_TWINS", createMainTwin);
                }

              }

              createLine = false;

            }
          }

          if (createLine) {
            ArrayList<String> newLine = new ArrayList<String>();
            ArrayList<Element> newLineElm = new ArrayList<Element>();

            newLine.add(fatherElementLabel);
            newLineElm.add(fatherElement);

            newLine.add(elemList.get(j).getLabel());
            newLineElm.add(elemList.get(j));

            ArrayList<Element> createMainTwin = new ArrayList<Element>();
            createMainTwin.add(elemList.get(j));
            
            elemList.get(j).setElementValues("LOCAL_TWINS", createMainTwin);
            
            fatherInfo.add(newLine);
            fatherInfoElm.add(newLineElm);
          }
        }
        if (fatherInfo.size() == 0) {
          ArrayList<String> newLine = new ArrayList<String>();
          ArrayList<Element> newLineElm = new ArrayList<Element>();

          newLine.add(fatherElementLabel);
          newLineElm.add(fatherElement);
          
          newLine.add(elemList.get(j).getLabel());
          newLineElm.add(elemList.get(j));
          
          ArrayList<Element> createMainTwin = new ArrayList<Element>();
          createMainTwin.add(elemList.get(j));
          
         // localAssembler.getModel().getElementsList().get(j).setElementValues("LOCAL_TWINS", createMainTwin);
          elemList.get(j).setElementValues("LOCAL_TWINS", createMainTwin);
         
          fatherInfo.add(newLine);
          fatherInfoElm.add(newLineElm);

        }
      }
    }

    return fatherInfo;
  }

  /**
   * Creating GL.
   */
  public void createGlDofs() {
    // creating a GlobalLocalEnrichment object and setting on GlobalModel
    EnrichmentType enrichGl = null;
    if (this.enrichmentType == null) {
      // default one
      enrichGl = new GlobalLocalEnrichment();
      enrichGl.setLabel("GlobalLocalEnrichment");
    } else if (this.enrichmentType.equals("SGFEMgl")) {
      enrichGl = new StableGlobalLocalEnrichment();
      enrichGl.setLabel("StableGlobalLocalEnrichment");
      ((StableGlobalLocalEnrichment) enrichGl).setModel((GFemModel) this.localAssembler.getModel());
    } else if (this.enrichmentType.equals("GFEMgl")) {
      enrichGl = new GlobalLocalEnrichment();
      enrichGl.setLabel("GlobalLocalEnrichment");
    }

    ((GFemModel) this.globalAssembler.getModel()).add(enrichGl);

    GFemElement e = (GFemElement) globalAssembler.getModel().getElementsList().get(0);
    IMatrix cN = e.getLocalCartesianNodalCoordsMatrix();
    int problemDimension = cN.getNumCol();
    
    // GL cycle number
    String glCycle = "-" + String.format("%02d", this.iterNumber);

    for (int k = 0; k < this.globalAssembler.getModel().getNumberOfNodes(); k++) {
      for (int m = 0; m < this.globalEnrichedNodes.size(); m++) {
        if (this.globalAssembler.getModel().getNodesList().get(k).getLabel().equals(this.globalEnrichedNodes.get(m))) {
          // add gl enrichment
          ArrayList<EnrichmentType> enrichmentArray = ((ArrayList<EnrichmentType>) this.globalAssembler.getModel().getNode(this.globalEnrichedNodes.get(m)).getArrayNodeValues("ENRICHMENT_TYPE"));
          enrichmentArray.add(enrichGl);

          Node currentNode = this.getAssembler().getModel().getNode(this.globalEnrichedNodes.get(m));

          if (problemDimension == 2) {
            if (this.globalAssembler.getModel().getGlobalAnalysisModel() instanceof GFemReissnerMindlinPlate) {
              ((PointValues) currentNode.getNodeValues("DOF_LABELS")).addPointValue("gl1" + glCycle);
              ((PointValues) currentNode.getNodeValues("RESTRAINTS")).addPointValue(false);
              ((PointValues) currentNode.getNodeValues(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0);
              ((PointValues) currentNode.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);

              ((PointValues) currentNode.getNodeValues("DOF_LABELS")).addPointValue("gl2" + glCycle);
              ((PointValues) currentNode.getNodeValues("RESTRAINTS")).addPointValue(false);
              ((PointValues) currentNode.getNodeValues(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0);
              ((PointValues) currentNode.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);

              ((PointValues) currentNode.getNodeValues("DOF_LABELS")).addPointValue("gl3" + glCycle);
              ((PointValues) currentNode.getNodeValues("RESTRAINTS")).addPointValue(false);
              ((PointValues) currentNode.getNodeValues(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0);
              ((PointValues) currentNode.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);
            } else {
              // add new dofs
              // int numberOfFEMDofs =
              // fatherElement.getIncidence().get(k).getNumberOfDegreesOfFreedom()
              // -
              // fatherElement.getIncidence().get(k).getNumberOfEnrichedDOF();
              ((PointValues) currentNode.getNodeValues("DOF_LABELS")).addPointValue("gl1" + glCycle);
              ((PointValues) currentNode.getNodeValues("RESTRAINTS")).addPointValue(false);
              ((PointValues) currentNode.getNodeValues(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0);
              ((PointValues) currentNode.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);

              ((PointValues) currentNode.getNodeValues("DOF_LABELS")).addPointValue("gl2" + glCycle);
              ((PointValues) currentNode.getNodeValues("RESTRAINTS")).addPointValue(false);
              ((PointValues) currentNode.getNodeValues(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0);
              ((PointValues) currentNode.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);
            }

          } else if (problemDimension == 3) {
            // add new dofs
            // int numberOfFEMDofs =
            // fatherElement.getIncidence().get(k).getNumberOfDegreesOfFreedom()
            // -
            // fatherElement.getIncidence().get(k).getNumberOfEnrichedDOF();
            ((PointValues) currentNode.getNodeValues("DOF_LABELS")).addPointValue("gl1" + glCycle);
            ((PointValues) currentNode.getNodeValues("RESTRAINTS")).addPointValue(false);
            ((PointValues) currentNode.getNodeValues(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0);
            ((PointValues) currentNode.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);

            ((PointValues) currentNode.getNodeValues("DOF_LABELS")).addPointValue("gl2" + glCycle);
            ((PointValues) currentNode.getNodeValues("RESTRAINTS")).addPointValue(false);
            ((PointValues) currentNode.getNodeValues(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0);
            ((PointValues) currentNode.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);

            ((PointValues) currentNode.getNodeValues("DOF_LABELS")).addPointValue("gl3" + glCycle);
            ((PointValues) currentNode.getNodeValues("RESTRAINTS")).addPointValue(false);
            ((PointValues) currentNode.getNodeValues(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0);
            ((PointValues) currentNode.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);
          }

          StringPointValues localEnricher = ((StringPointValues) currentNode.getNodeValues("LOCAL_ENRICHER"));
          localEnricher.addPointValue(this.localEnricherList.get(m));

          enrichmentArray = ((ArrayList<EnrichmentType>) this.globalAssembler.getModel().getNode(this.globalEnrichedNodes.get(m)).getArrayNodeValues("ENRICHMENT_TYPE"));
        }
      }
    }
  }

 @SuppressWarnings("unchecked")
  public void eraseGFemGlobalDofs() {

    GFemElement e = (GFemElement) globalAssembler.getModel().getElementsList().get(0);
    IMatrix cN = e.getLocalCartesianNodalCoordsMatrix();
    int problemDimension = cN.getNumCol();
    
    // GL cycle number
    String glCycle = "-" + String.format("%02d", this.iterNumber - 1);

    for (int i = 0; i < this.globalAssembler.getModel().getNumberOfNodes(); i++) {
      for (int j = 0; j < this.globalEnrichedNodes.size(); j++) {
        if (this.globalAssembler.getModel().getNodesList().get(i).getLabel().equals(this.globalEnrichedNodes.get(j))) {
          Node currentNode = this.getAssembler().getModel().getNode(this.globalEnrichedNodes.get(j));

          ArrayList<EnrichmentType> enrichmentArray = currentNode.getArrayNodeValues("ENRICHMENT_TYPE"); // storing the enrichment matrix
          int numberOfEnrichTypes = enrichmentArray.size();

          GFemElement auxElemGlobal = null;
          boolean stop = false;
          for (int k = 0; k < this.globalAssembler.getModel().getElementsList().size(); k++) {
            for (int l = 0; l < this.globalAssembler.getModel().getElementsList().get(k).getIncidence().size(); l++) {
              if (this.globalAssembler.getModel().getElementsList().get(k).getIncidence().get(l).getNode().equals(currentNode)) {
                auxElemGlobal = (GFemElement) this.globalAssembler.getModel().getElementsList().get(k);
                stop = true;
                break;
              }
            }
            if (stop) {
              break;
            }
          }

          //ListIterator<GFemElement> le = ((ArrayList<GFemElement>) auxElemGlobal.getElementValues("LOCAL_ELEMENTS")).listIterator();
          ListIterator<ParametricElement> le = ((ArrayList<ParametricElement>) auxElemGlobal.getElementValues("LOCAL_ELEMENTS")).listIterator();
          stop = false;
          ParametricElement auxElement = null;
          do {
            auxElement = le.next();
            for (int k = 0; k < auxElement.getIncidence().size(); k++) {
              double x = currentNode.getCoords()[0];
              double y = currentNode.getCoords()[1];
              double z = currentNode.getCoords()[2];
              if (auxElement.getIncidence().get(k).getNode().getCoords()[0] == x && auxElement.getIncidence().get(k).getNode().getCoords()[1] == y
                  && auxElement.getIncidence().get(k).getNode().getCoords()[2] == z) {
                stop = true;
                break;
              }
            }
          } while (le.hasNext() && !stop);

          
          IVector nodalDispFromLocalElement = this.giveMeDisplacement(currentNode.getCoords(), auxElement);
          int numberOfNodalDofLabels = currentNode.getNumberOfDegreesOfFreedom();
          DoublePointValues stateVariable = new DoublePointValues();

          if (numberOfEnrichTypes == 1) {
            // this node has only globalLocal enrichment function
            if (problemDimension == 2) {
              if (this.globalAssembler.getModel().getGlobalAnalysisModel() instanceof GFemReissnerMindlinPlate) {
                StringPointValues newDofLabel = new StringPointValues();
                String dof1 = currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(0);
                String dof2 = currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(1);
                String dof3 = currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(2);
                newDofLabel.addPointValue(dof1);
                newDofLabel.addPointValue(dof2);
                newDofLabel.addPointValue(dof3);
                currentNode.setNodeValues(Node.DOF_LABELS, newDofLabel);
                
                double stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(0);
                // nodal enriched displacement
                double glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(numberOfNodalDofLabels - 3);
                double finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(0);
                stateVariable.addDoublePointValue(0, finalNodalDisp);

                // 2nd dof
                stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(1);
                glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(numberOfNodalDofLabels - 2);
                finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(1);
                stateVariable.addDoublePointValue(1, finalNodalDisp);

                // 3rd dof
                stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(2);
                glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(numberOfNodalDofLabels - 1);
                finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(2);
                stateVariable.addDoublePointValue(2, finalNodalDisp);
                
                currentNode.setNodeValues(Node.STATE_VARIABLE, stateVariable);

                //add restraints
                BooleanPointValues newRestraints = new BooleanPointValues();
                for (int k = 0; k < numberOfNodalDofLabels - 3; k++) {
                  newRestraints.addPointValue(currentNode.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(k));
                }
                currentNode.setNodeValues(Node.RESTRAINTS, newRestraints);
                
                ArrayList<EnrichmentType> newEnrichmentArray = new ArrayList<EnrichmentType>();
                currentNode.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray);
                
              } else {
                StringPointValues newDofLabel = new StringPointValues();
                String dof1 = currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(0);
                String dof2 = currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(1);
                newDofLabel.addPointValue(dof1);
                newDofLabel.addPointValue(dof2);
                currentNode.setNodeValues(Node.DOF_LABELS, newDofLabel);

                //add restraints
                BooleanPointValues newRestraints = new BooleanPointValues();
                for (int k = 0; k < numberOfNodalDofLabels - 2; k++) {
                  newRestraints.addPointValue(currentNode.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(k));
                }
                
                currentNode.setNodeValues(Node.RESTRAINTS, newRestraints);
                
                ArrayList<EnrichmentType> newEnrichmentArray = new ArrayList<EnrichmentType>();
                currentNode.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray);

                double stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(0);
                // nodal enriched displacement
                double glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(numberOfNodalDofLabels - 2);
                double finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(0);
              
            //    System.out.println("GlobalLocal currentNode: " + currentNode.getLabel()); 
            //    System.out.println("GlobalLocal stateVar x: " + stateVar); 
            //    System.out.println("GlobalLocal glStateVariable x: " + glStateVariable); 
            //    System.out.println("GlobalLocal finalNodalDisp x: " + finalNodalDisp); 
                
                stateVariable.addDoublePointValue(0, finalNodalDisp);

                // 2nd dof
                stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(1);
                glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(numberOfNodalDofLabels - 1);
                finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(1);
                stateVariable.addDoublePointValue(1, finalNodalDisp);
                
             //   System.out.println("GlobalLocal currentNode: " + currentNode.getLabel()); 
             //   System.out.println("GlobalLocal stateVar y: " + stateVar); 
             //   System.out.println("GlobalLocal glStateVariable y: " + glStateVariable); 
             //   System.out.println("GlobalLocal finalNodalDisp y: " + finalNodalDisp); 
                
                currentNode.setNodeValues(Node.STATE_VARIABLE, stateVariable);

//                for (int k = 2; k < numberOfNodalDofLabels - 2; k++) {
//                  currentNode.setNodeValues(Node.STATE_VARIABLE, currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(k));
//                }
              }
            }
            if (problemDimension == 3) {
              StringPointValues newDofLabel = new StringPointValues();
              String dof1 = currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(0);
              String dof2 = currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(1);
              String dof3 = currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(2);
              newDofLabel.addPointValue(dof1);
              newDofLabel.addPointValue(dof2);
              newDofLabel.addPointValue(dof3);
              currentNode.setNodeValues(Node.DOF_LABELS, newDofLabel);

              double stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(0);
              // nodal enriched displacement
              double glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(numberOfNodalDofLabels - 3);
              double finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(0);
              stateVariable.addDoublePointValue(0, finalNodalDisp);

              // 2nd dof
              stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(1);
              glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(numberOfNodalDofLabels - 2);
              finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(1);
              stateVariable.addDoublePointValue(1, finalNodalDisp);

              // 3rd dof
              stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(2);
              glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(numberOfNodalDofLabels - 1);
              finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(2);
              stateVariable.addDoublePointValue(2, finalNodalDisp);
              
              currentNode.setNodeValues(Node.STATE_VARIABLE, stateVariable);
              
              //add restraints
              BooleanPointValues newRestraints = new BooleanPointValues();
              for (int k = 0; k < numberOfNodalDofLabels - 3; k++) {
                newRestraints.addPointValue(currentNode.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(k));
              }
              currentNode.setNodeValues(Node.RESTRAINTS, newRestraints);
              
              ArrayList<EnrichmentType> newEnrichmentArray = new ArrayList<EnrichmentType>();
              currentNode.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray);
            }
          } else {
            StringPointValues newDofLabel = new StringPointValues();
            // there are other enrichment types along with globalLocal
            // enrichment for this node
            if (problemDimension == 2) {
              if (this.globalAssembler.getModel().getGlobalAnalysisModel() instanceof GFemReissnerMindlinPlate) {
                String dof1 = currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(0);
                String dof2 = currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(1);
                String dof3 = currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(2);
                newDofLabel.addPointValue(dof1);
                newDofLabel.addPointValue(dof2);
                newDofLabel.addPointValue(dof3);
                for (int k = 3; k < numberOfNodalDofLabels; k++) {
                  if (!currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k).equals("gl1" + glCycle)
                      && !currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k).equals("gl2" + glCycle)
                      && !currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k).equals("gl3" + glCycle)) {
                    newDofLabel.addPointValue(currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k));
                  }
                }
                currentNode.setNodeValues(Node.DOF_LABELS, newDofLabel);

                double stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(0);
                // nodal enriched displacement
                double glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(numberOfNodalDofLabels - 3);
                double finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(0);
                stateVariable.addDoublePointValue(0, finalNodalDisp);

                // 2nd dof
                stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(1);
                glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(numberOfNodalDofLabels - 2);
                finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(1);
                stateVariable.addDoublePointValue(1, finalNodalDisp);

                // 3rd dof
                stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(2);
                glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(numberOfNodalDofLabels - 1);
                finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(2);
                stateVariable.addDoublePointValue(2, finalNodalDisp);

                for (int k = 3; k < numberOfNodalDofLabels - 3; k++) {
                  stateVariable.addDoublePointValue(k, currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(k));
                }
                
                currentNode.setNodeValues(Node.STATE_VARIABLE, stateVariable);

                //add restraints
                BooleanPointValues newRestraints = new BooleanPointValues();
                for (int k = 0; k < numberOfNodalDofLabels - 3; k++) {
                  newRestraints.addPointValue(currentNode.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(k));
                }
                currentNode.setNodeValues(Node.RESTRAINTS, newRestraints);

              } else {
                String dof1 = currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(0);
                String dof2 = currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(1);
                newDofLabel.addPointValue(dof1);
                newDofLabel.addPointValue(dof2);
                for (int k = 2; k < numberOfNodalDofLabels; k++) {
                  if (!currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k).equals("gl1" + glCycle)
                      && !currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k).equals("gl2" + glCycle)) {
                    newDofLabel.addPointValue(currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k));
                  }
                }
                currentNode.setNodeValues(Node.DOF_LABELS, newDofLabel);
                
                double stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(0);
                // nodal enriched displacement
                double glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(numberOfNodalDofLabels - 2);
                double finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(0);
                stateVariable.addDoublePointValue(0, finalNodalDisp);

                // 2nd dof
                stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(1);
                glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(numberOfNodalDofLabels - 1);
                finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(1);
                stateVariable.addDoublePointValue(1, finalNodalDisp);

                for (int k = 2; k < numberOfNodalDofLabels - 2; k++) {
                  stateVariable.addDoublePointValue(k, currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(k));
                }
                
                currentNode.setNodeValues(Node.STATE_VARIABLE, stateVariable);
                
                //add restraints
                BooleanPointValues newRestraints = new BooleanPointValues();
                for (int k = 0; k < numberOfNodalDofLabels - 2; k++) {
                  newRestraints.addPointValue(currentNode.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(k));
                }
                currentNode.setNodeValues(Node.RESTRAINTS, newRestraints);

              }
            }
            if (problemDimension == 3) {
              String dof1 = currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(0);
              String dof2 = currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(1);
              String dof3 = currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(2);
              newDofLabel.addPointValue(dof1);
              newDofLabel.addPointValue(dof2);
              newDofLabel.addPointValue(dof3);
              for (int k = 3; k < numberOfNodalDofLabels; k++) {
                if (!currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k).equals("gl1" + glCycle)
                    && !currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k).equals("gl2" + glCycle)
                    && !currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k).equals("gl3" + glCycle)) {
                  newDofLabel.addPointValue(currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k));
                }
              }
              currentNode.setNodeValues(Node.DOF_LABELS, newDofLabel);

              double stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(0);
              // nodal enriched displacement
              double glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(numberOfNodalDofLabels - 3);
              double finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(0);
              stateVariable.addDoublePointValue(0, finalNodalDisp);

              // 2nd dof
              stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(1);
              glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(numberOfNodalDofLabels - 2);
              finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(1);
              stateVariable.addDoublePointValue(1, finalNodalDisp);

              // 3rd dof
              stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(2);
              glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(numberOfNodalDofLabels - 1);
              finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(2);
              stateVariable.addDoublePointValue(2, finalNodalDisp);

              for (int k = 3; k < numberOfNodalDofLabels - 3; k++) {
                stateVariable.addDoublePointValue(k, currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(k));
              }
              
              currentNode.setNodeValues(Node.STATE_VARIABLE, stateVariable);

              //add restraints
              BooleanPointValues newRestraints = new BooleanPointValues();
              for (int k = 0; k < numberOfNodalDofLabels - 3; k++) {
                newRestraints.addPointValue(currentNode.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(k));
              }
              currentNode.setNodeValues(Node.RESTRAINTS, newRestraints);
            }
            
            ArrayList<EnrichmentType> newEnrichmentArray = new ArrayList<EnrichmentType>();
            for (int k = 0; k < numberOfEnrichTypes; k++) {
              if (!enrichmentArray.get(k).getLabel().equals("GlobalLocalEnrichment") && !enrichmentArray.get(k).getLabel().equals("StableGlobalLocalEnrichment")) {
                newEnrichmentArray.add(enrichmentArray.get(k));
              }
            }
            currentNode.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray);
          }
        }
      }
    }
  }

  @SuppressWarnings("unchecked")
  public void updateGLNodalDisplacement() {
    GFemElement e = (GFemElement) globalAssembler.getModel().getElementsList().get(0);
    IMatrix cN = e.getLocalCartesianNodalCoordsMatrix();
    int problemDimension = cN.getNumCol();

    for (int i = 0; i < this.globalAssembler.getModel().getNumberOfNodes(); i++) {
      for (int j = 0; j < this.globalEnrichedNodes.size(); j++) {
        if (this.globalAssembler.getModel().getNodesList().get(i).getLabel().equals(this.globalEnrichedNodes.get(j))) {
          Node currentNode = this.getAssembler().getModel().getNode(this.globalEnrichedNodes.get(j));

          GFemElement auxElemGlobal = null;
          boolean stop = false;
          for (int k = 0; k < this.globalAssembler.getModel().getElementsList().size(); k++) {
            for (int l = 0; l < this.globalAssembler.getModel().getElementsList().get(k).getIncidence().size(); l++) {
              if (this.globalAssembler.getModel().getElementsList().get(k).getIncidence().get(l).getNode()
                  .equals(currentNode)) {
                auxElemGlobal = (GFemElement) this.globalAssembler.getModel().getElementsList().get(k);
                stop = true;
                break;
              }
            }
            if (stop) {
              break;
            }
          }

          ListIterator<GFemElement> le = ((ArrayList<GFemElement>) auxElemGlobal.getElementValues("LOCAL_ELEMENTS"))
              .listIterator();
          stop = false;
          GFemElement auxElement = null;
          do {
            auxElement = le.next();
            for (int k = 0; k < auxElement.getIncidence().size(); k++) {
              double x = currentNode.getCoords()[0];
              double y = currentNode.getCoords()[1];
              double z = currentNode.getCoords()[2];
              if (auxElement.getIncidence().get(k).getNode().getCoords()[0] == x && auxElement.getIncidence().get(k).getNode().getCoords()[1] == y
                  && auxElement.getIncidence().get(k).getNode().getCoords()[2] == z) {
                stop = true;
                break;
              }
            }
          } while (le.hasNext() && !stop);

          IVector nodalDispFromLocalElement = this.giveMeDisplacement(currentNode.getCoords(), auxElement);

          int numberOfNodalDofLabels = currentNode.getNumberOfDegreesOfFreedom();
          DoublePointValues stateVariable = new DoublePointValues();
          if (problemDimension == 2) {
            if (this.globalAssembler.getModel().getGlobalAnalysisModel() instanceof GFemReissnerMindlinPlate) {
              if (currentNode.nodeValuesContainsKey(Node.STATE_VARIABLE)) {
                // 1st dof
                // nodal displacement
                double stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(0);
                // nodal enriched displacement
                double glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(numberOfNodalDofLabels - 3);
                double finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(0);
                stateVariable.addDoublePointValue(0, finalNodalDisp);

                // 2nd dof
                stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(1);
                glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(numberOfNodalDofLabels - 2);
                finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(1);
                stateVariable.addDoublePointValue(1, finalNodalDisp);

                // 3rd dof
                stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(2);
                // nodal enriched displacement
                glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(numberOfNodalDofLabels - 1);
                finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(2);
                stateVariable.addDoublePointValue(2, finalNodalDisp);

                currentNode.setNodeValues(Node.STATE_VARIABLE, stateVariable);

                for (int k = 3; k < numberOfNodalDofLabels - 3; k++) {
                  currentNode.setNodeValues(Node.STATE_VARIABLE,
                      currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(k));
                }
              }
            } else {
              if (currentNode.nodeValuesContainsKey(Node.STATE_VARIABLE)) {
                // 1st dof
                // nodal displacement
                double stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(0);
                // nodal enriched displacement
                double glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(numberOfNodalDofLabels - 2);
                double finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(0);
                stateVariable.addDoublePointValue(0, finalNodalDisp);

                // 2nd dof
                stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(1);
                glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(numberOfNodalDofLabels - 1);
                finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(1);
                stateVariable.addDoublePointValue(1, finalNodalDisp);

                currentNode.setNodeValues(Node.STATE_VARIABLE, stateVariable);

                for (int k = 2; k < numberOfNodalDofLabels - 2; k++) {
                  currentNode.setNodeValues(Node.STATE_VARIABLE, currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(k));
                }
              }
            }
          }
          if (problemDimension == 3) {
            if (currentNode.nodeValuesContainsKey(Node.STATE_VARIABLE)) {
              // 1st dof
              // nodal displacement
              double stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(0);
              // nodal enriched displacement
              double glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(numberOfNodalDofLabels - 3);
              double finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(0);
              stateVariable.addDoublePointValue(0, finalNodalDisp);

              // 2nd dof
              stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(1);
              glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(numberOfNodalDofLabels - 2);
              finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(1);
              stateVariable.addDoublePointValue(1, finalNodalDisp);

              // 3rd dof
              stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(2);
              // nodal enriched displacement
              glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(numberOfNodalDofLabels - 1);
              finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(2);
              stateVariable.addDoublePointValue(2, finalNodalDisp);

              currentNode.setNodeValues(Node.STATE_VARIABLE, stateVariable);

              for (int k = 3; k < numberOfNodalDofLabels - 3; k++) {
                currentNode.setNodeValues(Node.STATE_VARIABLE, currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(k));
              }
            }
          }
        }
      }
    }
  }

  @SuppressWarnings({ "unchecked", "static-access" })
  public void setLocalInGlobal(ArrayList<ArrayList<String>> fatherInfo) {
    // percorre elementos do modelo global
    for (int i = 0; i < this.globalAssembler.getModel().getNumberOfElements(); i++) {
      GFemElement fatherElement = ((GFemElement) this.globalAssembler.getModel().getElementsList().get(i));
      // Informing that now we are in step 3 analysis
      fatherElement.setElementValues(GFemElement.STEP_GL, 3);

      // Informing who are the sonElement to the fatherElements

      // percorre o fatherInfo pra ver se o elemento  é  enriquecido
      for (int j = 0; j < fatherInfo.size(); j++) {
        // se o elemento deve ser enriquecido eu descubro qual são os filhos
        if (fatherInfo.get(j).get(0) == fatherElement.getLabel()) {
          // removendo o primeiro elemento da lista - sobra  somente os elementos filhos
          fatherInfo.get(j).remove(0);
          if (this.iterNumber == 1) {
            ((ArrayList<Element>) fatherElement.getElementValues("LOCAL_ELEMENTS")).remove(0);
     
            // depois de descobrir o label dos filhos eu busco os filhos através dos varios modelos locais
            ArrayList<String> sonListString = fatherInfo.get(j);
            ArrayList<Element> sonListElement = this.stringToElement(sonListString);
  
            for (int m = 0; m < sonListElement.size(); m++) {
              ((ArrayList<Element>) fatherElement.getElementValues("LOCAL_ELEMENTS")).add(sonListElement.get(m));
            }
          }
        }
      }
    }
  }

  /**
   * removeLocalInGlobal method.
   * @param fatherInfo info
   */
  @SuppressWarnings({ "unchecked", "static-access" })
  public void removeLocalInGlobal(ArrayList<ArrayList<String>> fatherInfo) {
    // percorre elementos do modelo global
    for (int i = 0; i < this.globalAssembler.getModel().getNumberOfElements(); i++) {
      GFemElement fatherElement = ((GFemElement) this.globalAssembler.getModel().getElementsList().get(i));
      // Informing that now we are in step 3 analysis
      fatherElement.setElementValues(fatherElement.STEP_GL, 2);

      // Informing who are the sonElement to the fatherElements

      // percorre o fatherInfo pra ver se o elemento � enriquecido
      for (int j = 0; j < fatherInfo.size(); j++) {
        // se o elemento deve ser enriquecido eu descubro qual s�o os
        // filhos
        if (fatherInfo.get(j).get(0) == fatherElement.getLabel()) {
          // removendo o primeiro elemento da lista - sobra s� os
          // elementos filhos
          fatherInfo.get(j).remove(0);
          ((ArrayList<Element>) fatherElement.getElementValues("LOCAL_ELEMENTS")).remove(0);
          //
          // depois de descobrir o label dos filhos eu busco os filhos
          // atrav�s dos v�rios modelos locais
          // ArrayList<String> sonListString = fatherInfo.get(j);
          // ArrayList<Element> sonListElement =
          // this.stringToElement(sonListString);

          // for (int m = 0; m < sonListElement.size(); m++) {
          // ((ArrayList<Element>)
          // fatherElement.getElementValues("LOCAL_ELEMENTS")).remove(0);
          // }
        }
      }
    }
  }

  @SuppressWarnings("unchecked")
  public void setStepGLForFather(ArrayList<ArrayList<String>> fatherInfo) {
    // percorre elementos do modelo global
    for (int i = 0; i < this.globalAssembler.getModel().getNumberOfElements(); i++) {
      GFemElement fatherElement = ((GFemElement) this.globalAssembler.getModel().getElementsList().get(i));
      // Informing that now we are in step 2 analysis
      fatherElement.setElementValues(fatherElement.STEP_GL, 2);

      // Informing who are the sonElement to the fatherElements

      // percorre o fatherInfo pra ver se o elemento � enriquecido
      for (int j = 0; j < fatherInfo.size(); j++) {
        // se o elemento deve ser enriquecido eu descubro qual s�o os filhos
        if (fatherInfo.get(j).get(0) == fatherElement.getLabel()) {
          // removendo o primeiro elemento da lista - sobra s� os elementos
          // filhos
          fatherInfo.get(j).remove(0);
          //
          // depois de descobrir o label dos filhos eu busco os filhos atrav�s
          // dos v�rios modelos locais
          ArrayList<String> sonListString = fatherInfo.get(j);
          ArrayList<Element> sonListElement = this.stringToElement(sonListString);

          for (int m = 0; m < sonListElement.size(); m++) {
            ((ArrayList<Element>) fatherElement.getElementValues("LOCAL_ELEMENTS")).add(sonListElement.get(m));
          }
        }
      }
    }
  }

  public ArrayList<Element> stringToElement(ArrayList<String> sonListString) {
    ArrayList<Element> sonListElement = new ArrayList<Element>();
    for (int i = 0; i < sonListString.size(); i++) {
      for (int j = 0; j < this.localAssemblerList.size(); j++) {
        
        if (this.localAssemblerList.get(j).getModel() instanceof MfreeModel){ 
        for (int k = 0; k < ((MfreeModel) this.localAssemblerList.get(j).getModel()).getMfreeElementsList().size(); k++) {
        
         if (sonListString.get(i) == ((MfreeModel) this.localAssemblerList.get(j).getModel()).getMfreeElementsList().get(k).getLabel()) {
           //   Element e = ((HpCloudModel) this.localAssemblerList.get(j).getModel()).getMfreeElementsList().get(k);
          //    System.out.println("GlobalLocal StringToElement: incidence " + e.getIncidence());
          //    System.out.println("GlobalLocal StringToElement: globalanalysismodel " + e.getGlobalAnalysisModel());
              
              sonListElement.add(((MfreeModel) this.localAssemblerList.get(j).getModel()).getMfreeElementsList().get(k));
            
          }
        }
        
        }else{
        for (int k = 0; k < this.localAssemblerList.get(j).getModel().getElementsList().size(); k++) {
         if (sonListString.get(i) == this.localAssemblerList.get(j).getModel().getElementsList().get(k).getLabel()) {
              sonListElement.add(this.localAssemblerList.get(j).getModel().getElementsList().get(k));
          //    System.out.println("GlobalLocal StringToElement:" + this.localAssemblerList.get(j).getModel().getElementsList().get(k).getGlobalAnalysisModel());
          }
        }
        } 
      }
    }
    return sonListElement;
  }

  // b is global coordinate and e1 is the element where global coordinate lies on that
  @SuppressWarnings("static-access")
  public IVector giveMeDisplacement(double[] b, ParametricElement e1) {
    ParametricElement e2 = e1;
    if (((ParametricElement) e1).isStep3()) {
      e2 = ((ParametricElement) e1.getElementValues("GLOBAL_ELEMENT"));
      e2.setElementValues(e2.STEP_GL, 2);
    }
     
    
    double[] g = e1.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
    double[] nodalDisplacementOnDouble = e1.getStateVariables();
    IVector displacement = null;
    IMatrix shapeFunc = new IMatrix();
    int problemDimension = 0;
    AnalysisModel analysisModel;
    
    if(e1 instanceof GFemElement){
          
      EnrichedShape shape = (EnrichedShape) e1.getShape();
      analysisModel = e1.getAnalysisModel(); 
      
      IMatrix  shapeFunction = shape.getShapeFunction(g, e1);
      IMatrix cN = e1.getLocalCartesianNodalCoordsMatrix();
      IMatrix localDerivates = new IMatrix(IMatrix.identity(3));
      shapeFunc = analysisModel.getStateVariablesOperator(localDerivates, shapeFunction, cN);
      problemDimension = cN.getNumCol();
    
      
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
      
    } else {
      
      double tol = 0.0001;
      
      ArrayList<ElementNode> localIncidence = e1.getIncidence();
      System.out.println("coords b " + b[0] + " " + b[1]);      
      
      for(int i = 0; i< localIncidence.size();i++){
      
        IPoint3d nodeCoords = localIncidence.get(i).getPoint();
      
        System.out.println("nodeCoords: " + nodeCoords.getX() + " " + nodeCoords.getY()); 
        
        
        //Débora - 20-11-2018 - To void NaN
        if (b[0]==0.0){
           b[0]=0.000000001;
         }
       
       if (b[1]==0.0){
         b[1]=0.000000001;
       }
       
        if (Math.abs(nodeCoords.getX() - b[0]) < tol &&
            (nodeCoords.getX()/b[0]) >= 0.0 && 
           (Math.abs(nodeCoords.getY() - b[1]) < tol &&
            (nodeCoords.getY()/b[1]) >= 0.0)) {

         //   System.out.println("In " + naturalCoordsInGlobalCoords.toString()); 
          
            MfreeNode n = (MfreeNode) localIncidence.get(i).getNode();
            
          // the support domain (a mfreenode arraylist) => get node's dual
          // variables and add to a vector

          ArrayList<MfreeNode> sd = (ArrayList<MfreeNode>) n.getSupportDomain();
          IVector nodesDisplacements = new IVector(sd.size() * sd.get(0).getNodeValues("STATE_VARIABLE").getSize());
          

          int count = 0;
          for (int j = 0; j < sd.size(); j++) {

            PointValues pv = sd.get(j).getNodeValues("STATE_VARIABLE");

            for (int k = 0; k < pv.getSize(); k++) {
              nodesDisplacements.setElement(count, pv.getDoublePointValue(k));
              count++;
            }

          }

          IMatrix shapeFunctionAux = (IMatrix) n.getShapeFunctions();

          //10-09-2018 - mudei 1 para 2 para funcionar com hp-cloud
          IMatrix shapeFunction = shapeFunctionAux.getMatrix(0, 0, 2, shapeFunctionAux.getNumCol());

          shapeFunc = e1.getAnalysisModel().getStateVariablesOperator(shapeFunction, shapeFunction,
              shapeFunction);

          displacement = shapeFunc.mul(nodesDisplacements);
         

        }
        
      }
    
    }
    
 
    if (((ParametricElement) e1).isStep3()) {
      e2.setElementValues(e2.STEP_GL, 3);
    }
    return displacement;
  }
}