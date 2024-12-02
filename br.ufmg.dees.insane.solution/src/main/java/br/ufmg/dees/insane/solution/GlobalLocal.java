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
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.ListIterator;
import java.util.Observable;
import java.util.Observer;
import java.util.Vector;

//import no.uib.cipr.matrix.Matrix;
//import no.uib.cipr.matrix.Vector;
import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.Axisymmetric;
import br.ufmg.dees.insane.analysismodel.BfsKirchhoffPlate;
import br.ufmg.dees.insane.analysismodel.Beam;
import br.ufmg.dees.insane.analysismodel.CkzKirchhoffPlate;
import br.ufmg.dees.insane.analysismodel.CowperKirchhoffPlate;
import br.ufmg.dees.insane.analysismodel.EulerSpaceFrame;
import br.ufmg.dees.insane.analysismodel.GFemAnalysisModel;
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
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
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
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.PointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;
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

  //Karla Doutorado
  
  private String approach;
  
  
  //Karla Doutorado
  
  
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
    
 //   double theta = 4.71238898038;
 //   double KI = 0;
 //   double KII = 0;
 //   double integralRadiusMultiplier = 2.0;
 //   int[] fracModes = {1, 2};
   // this.crackTipPoint = new IPoint3d(4.5, 5.0, 0.0);//karla
 //   this.crackTipPoint = new IPoint3d(152.5, 24.0, 0.0);
    
    // solving global problem
    if (globalAssembler.getSizeOfXu() != 0) {
      System.out.println("\nSolving Global, 1st step");
      
      //Karla Inicio
      globalAssembler.numberEquations(globalAssembler.getModel().getNodesList());
      //Karla Fim

      // begin - init global elements in GFemElement
      // Karla Fala nesse momento que Elemento Global � Local dele mesmo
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
      sel.addToBVector(globalAssembler.getEp());
      sel.addToBVector(this.getCupXp());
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

     // sel.setAMatrix(globalAssembler.getCpu());
      sel.setXVector(globalAssembler.getXu());
     // sel.solverB();
     // sel.subFromBVector(globalAssembler.getEu());
     // sel.addToBVector(this.getCppXp());
      // Subtracting possibles dual variables previously set.
     // sel.subFromBVector(globalAssembler.getNu());

   //   globalAssembler.setNu(sel.getBVector());
    //  globalAssembler.setXp();
      //globalAssembler.update();

      IVector desl = globalAssembler.getXu();
      IVector forc = globalAssembler.getFp();
      double strainEnergy = (desl.dot(forc)) / 2;
      System.out.println("Strain Energy, 1st step = " + strainEnergy + "\n");
      
      double strainEnergy2 = this.calculateStrainEnergy();
      System.out.println("\nStress Strain Energy, 3rd step = " + strainEnergy2 + "\n");
      
      this.calculateDisplacementGL();
      this.stressVector();
      this.stressVector2();
      
/*      System.out.println("Deslocamentos:");
      for (int i=0;i<desl.getSize();i++)
      {
        System.out.println("Grau de liberdade " + (i+1) +": "+desl.getElement(i));
      }*/
      
//      interacIntegral = new StressIntensityFactors(crackTipPoint, theta, 2.5 * integralRadiusMultiplier, fracModes, this.getAssembler().getModel());
//      KI = interacIntegral.getInteractionIntegral().get(0);
//      KII = interacIntegral.getInteractionIntegral().get(1);
//      System.out.println("mode-I SIF is " + KI);
//      System.out.println("mode-II SIF is " + KII);
//      
//      ArrayList<Element> elem = new ArrayList<Element>();
////      elem.add(this.getAssembler().getModel().getElement("F312"));
////      elem.add(this.getAssembler().getModel().getElement("F313"));
////      elem.add(this.getAssembler().getModel().getElement("E22"));
////      elem.add(this.getAssembler().getModel().getElement("E27"));
//      elem.add(this.getAssembler().getModel().getElement("E93"));
//      elem.add(this.getAssembler().getModel().getElement("E103"));
//      stressMeth = new StressMethod(crackTipPoint, theta, elem, this.getAssembler().getModel(), 0.5, 0.3);
//      double KI_SM = stressMeth.getKI();
//      double KII_SM = stressMeth.getKII();
//      System.out.println("\nmode-I SIF is, stress method: " + KI_SM);
//      System.out.println("mode-II SIF is, stress method: " + KII_SM);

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
        
        // LOCAL PROBLEM
        
       /* //Karla inicio
        localAssembler.numberEquations(localAssembler.getModel().getNodesList());
        //Karla Fim
*/        
        if (localAssembler.getSizeOfXu() != 0) {
          // begin - init local elements in GFemElement
          for (int i = 0; i < localAssembler.getModel().getNumberOfElements(); i++) {
            ArrayList<Element> localElements = new ArrayList<Element>();
            localElements.add(localAssembler.getModel().getElementsList().get(i));
            ((GFemElement) localAssembler.getModel().getElementsList().get(i)).setElementValues("LOCAL_ELEMENTS", localElements);
          }
          // end - creating ArrayList with labels

          localAssembler.addLoading(this.loadCombinationList.get(j));
          if ((localAssembler instanceof GFemAssembler) && (this.restraintCombinationList.get(j) != null)) {
            ((GFemAssembler) localAssembler).addRestraints(restraintCombinationList.get(j));
          }

          // setting information from global elements to local elements
          ArrayList<Element> localElements = localAssembler.getModel().getElementsList();
          for (int i = 0; i < localElements.size(); i++) {
            String s = ((String) localElements.get(i).getElementValues("GLOBAL_ELEMENT_LABEL"));
            // String s = ((String)
            // localElements.get(i).getElementValues("GLOBAL_ELEMENT"));
            // getting element with label e
            Element e = globalAssembler.getModel().getElement(s);
            // putting information inside the local element
            localElements.get(i).setElementValues("GLOBAL_ELEMENT", e);
            localElements.get(i).setElementValues("GLOBAL_ELEMENT_LABEL", e.getLabel());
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

          sel.setBVector(new IVector(localAssembler.getSizeOfXu()));
          IVector v = localAssembler.getNp();
          sel.addToBVector(v);
          sel.addToBVector(localAssembler.getEp());
          sel.addToBVector(this.getLocalCupXp());
          IMatrix cuu = localAssembler.getCuu();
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

         // sel.setAMatrix(localAssembler.getCpu());
          sel.setXVector(localAssembler.getXu());
        //  sel.solverB();
       //   sel.subFromBVector(localAssembler.getEu());
      //    sel.addToBVector(this.getLocalCppXp());
          // Subtracting possibles dual variables previously set.
        //  sel.subFromBVector(localAssembler.getNu());

       //   localAssembler.setNu(sel.getBVector());
        //  localAssembler.setXp();
          //localAssembler.update();

          IVector desl = localAssembler.getXu();
          // Internal forces
          IVector forc = localAssembler.getFp();
          double strainEnergy = (desl.dot(forc)) / 2;
          System.out.println("\nStrain Energy, 2nd step = " + strainEnergy);
          
/*          System.out.println("Deslocamentos:");
          for (int i=0;i<desl.getSize();i++)
          {
            System.out.println("Grau de liberdade " + (i+1) +": "+desl.getElement(i));
          }*/
          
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
        if ((globalAssembler instanceof GFemAssembler) && (this.restraintCombination != null)) {
          ((GFemAssembler) globalAssembler).addRestraints(restraintCombination);
        }
        IVector v = globalAssembler.getNp();
        sel.addToBVector(v);
        sel.addToBVector(globalAssembler.getEp());
        sel.addToBVector(this.getCupXp());
        IMatrix cuu = globalAssembler.getCuu();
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

       // sel.setAMatrix(globalAssembler.getCpu());
        sel.setXVector(globalAssembler.getXu());
       // sel.solverB();
       // sel.subFromBVector(globalAssembler.getEu());
       // sel.addToBVector(this.getCppXp());
        // Subtracting possibles dual variables previously set.
       // sel.subFromBVector(globalAssembler.getNu());

       // globalAssembler.setNu(sel.getBVector());
       // globalAssembler.setXp();
        //globalAssembler.update();

        IVector desl = globalAssembler.getX();
        //IVector desl = globalAssembler.getXu();
        
/*        for (int k=0; k<desl.getSize();k++) {
          System.out.println((k+1) + ":  " +desl.getElement(k));
          }*/
        
        
        IVector forc = globalAssembler.getE();
        //IVector forc = globalAssembler.getFp();
        double strainEnergy = (desl.dot(forc)) / 2;
        System.out.println("\nStrain Energy, 3rd step = " + strainEnergy + "\n");
        
        double strainEnergy2 = this.calculateStrainEnergy();
        System.out.println("\nStress Strain Energy, 3rd step = " + strainEnergy2 + "\n");

        this.calculateDisplacementGL();
        this.stressVector();
        this.stressVector2();
        
   /*     System.out.println("Deslocamentos:");
        for (int i=0;i<desl.getSize();i++)
        {
          System.out.println("Grau de liberdade " + (i+1) +": "+desl.getElement(i));
        }*/
        
     /*   System.out.println("Tens�o:");
        
        ArrayList <double[]> a = new ArrayList <double[]>();
        
        
        
        
        double[] a6 = {3.55,5,5};
        double[] a7 = {3.05,5,5};
        double[] a8 = {0.05,5,5};
        
        
       
        a.add(a6);
        a.add(a7);
        a.add(a8);
        
        String variavelThiago = "a6";
        
        for(int loop = 0; loop < 3; loop++)
        {
        	switch (variavelThiago)
            {
            	case "a6":
            		for(int iteracao = 0; iteracao < 2; iteracao++)
                    {
                    	GFemElement father = new GFemElement();
                    	GFemElement aux1 = new GFemElement();
                    	
                    	if(iteracao == 0)
                    	{
                    		father = (GFemElement) globalAssembler.getModel().getElementsList().get(226);
                    		ListIterator<Element> le = ((ArrayList<Element>) father.getElementValues("LOCAL_ELEMENTS")).listIterator();
                        	while (le.hasNext()) {
                    			Element aux = le.next();
                    			
                    			if (aux.getIncidence().get(0).getX() >= 3.5 && aux.getIncidence().get(1).getX() <= 3.625)
                    			{
                    				if(aux.getIncidence().get(0).getY() >= 4.875 && aux.getIncidence().get(3).getY() <= 5)
                    				{
                    					if(aux.getIncidence().get(0).getZ() >= 4.75 && aux.getIncidence().get(4).getZ() <= 5)
                    					{
                    						aux1 = (GFemElement) aux;
                    					}
                    				}
                    			}
                        	}
                    	}
                    	else 
                    	{
                    		father = (GFemElement) globalAssembler.getModel().getElementsList().get(221);
                    		ListIterator<Element> le = ((ArrayList<Element>) father.getElementValues("LOCAL_ELEMENTS")).listIterator();
                        	while (le.hasNext()) {
                    			Element aux = le.next();
                    			
                    			if (aux.getIncidence().get(0).getX() >= 3.5 && aux.getIncidence().get(1).getX() <= 3.625)
                    			{
                    				if(aux.getIncidence().get(0).getY() >= 5 && aux.getIncidence().get(3).getY() <= 5.125)
                    				{
                    					if(aux.getIncidence().get(0).getZ() >= 4.75 && aux.getIncidence().get(4).getZ() <= 5)
                    					{
                    						aux1 = (GFemElement) aux;
                    					}
                    				}
                    			}
                        	}
                    	}
                    	
                    	double[] natCoordInGlobalElement1 = aux1.getNaturalCoords(new IPoint3d(a.get(0)[0], a.get(0)[1], a.get(0)[2])).getCoords();
                    	
                    	IMatrix matrixFinalB = new IMatrix(6,father.getNumberOfDegreesOfFreedom());
                    	IMatrix t = new IMatrix(father.getNumberOfDegreesOfFreedom(), father.getNumberOfDegreesOfFreedom());
                        t.setIdentity();
                        IMatrix c = father.getCartesianNodalCoordsMatrix();
                    	IVector displ = new IVector(father.getStateVariables());

                        IMatrix matrixB;
                        IMatrix dG = ((EnrichedShape) aux1.getShape()).getDerivedShapeFunction(natCoordInGlobalElement1, aux1);
                        IMatrix d2 = aux1.getShape().getSecondDerivedShapeFunction(natCoordInGlobalElement1, c);
                        IMatrix n2 = ((EnrichedShape) aux1.getShape()).getShapeFunction(natCoordInGlobalElement1, aux1);
                        matrixB = ((GFemAnalysisModel) aux1.getAnalysisModel()).getInternalVariablesOperator(dG, d2, n2, c);
                        matrixB = father.getDegenerations().get(0).internalVariableOperatorModifier(matrixB);
                        
                        matrixFinalB.add(matrixB);
                    	
                        IMatrix matrixC = father.getDegenerations().get(0).mountC();

                        matrixFinalB = matrixC.mul2(matrixFinalB);
                        
                        IVector strain = matrixFinalB.mul(t.mul(displ));
                        
                        System.out.println((1) +": "+strain);
                    } 
            		break;
            		
            	case "a7":
            		for(int iteracao = 0; iteracao < 2; iteracao++)
                    {
                    	GFemElement father = new GFemElement();
                    	GFemElement aux1 = new GFemElement();
                    	
                    	if(iteracao == 0)
                    	{
                    		father = (GFemElement) globalAssembler.getModel().getElementsList().get(226);
                    		ListIterator<Element> le = ((ArrayList<Element>) father.getElementValues("LOCAL_ELEMENTS")).listIterator();
                        	while (le.hasNext()) {
                    			Element aux = le.next();
                    			
                    			if (aux.getIncidence().get(0).getX() >= 3.0 && aux.getIncidence().get(1).getX() <= 3.125)
                    			{
                    				if(aux.getIncidence().get(0).getY() >= 4.875 && aux.getIncidence().get(3).getY() <= 5)
                    				{
                    					if(aux.getIncidence().get(0).getZ() >= 4.75 && aux.getIncidence().get(4).getZ() <= 5)
                    					{
                    						aux1 = (GFemElement) aux;
                    					}
                    				}
                    			}
                        	}
                    	}
                    	else 
                    	{
                    		father = (GFemElement) globalAssembler.getModel().getElementsList().get(221);
                    		ListIterator<Element> le = ((ArrayList<Element>) father.getElementValues("LOCAL_ELEMENTS")).listIterator();
                        	while (le.hasNext()) {
                    			Element aux = le.next();
                    			
                    			if (aux.getIncidence().get(0).getX() >= 3.0 && aux.getIncidence().get(1).getX() <= 3.125)
                    			{
                    				if(aux.getIncidence().get(0).getY() >= 5 && aux.getIncidence().get(3).getY() <= 5.125)
                    				{
                    					if(aux.getIncidence().get(0).getZ() >= 4.75 && aux.getIncidence().get(4).getZ() <= 5)
                    					{
                    						aux1 = (GFemElement) aux;
                    					}
                    				}
                    			}
                        	}
                    	}
                    	
                    	double[] natCoordInGlobalElement1 = aux1.getNaturalCoords(new IPoint3d(a.get(1)[0], a.get(1)[1], a.get(1)[2])).getCoords();
                    	
                    	IMatrix matrixFinalB = new IMatrix(6,father.getNumberOfDegreesOfFreedom());
                    	IMatrix t = new IMatrix(father.getNumberOfDegreesOfFreedom(), father.getNumberOfDegreesOfFreedom());
                        t.setIdentity();
                        IMatrix c = father.getCartesianNodalCoordsMatrix();
                    	IVector displ = new IVector(father.getStateVariables());

                        IMatrix matrixB;
                        IMatrix dG = ((EnrichedShape) aux1.getShape()).getDerivedShapeFunction(natCoordInGlobalElement1, aux1);
                        IMatrix d2 = aux1.getShape().getSecondDerivedShapeFunction(natCoordInGlobalElement1, c);
                        IMatrix n2 = ((EnrichedShape) aux1.getShape()).getShapeFunction(natCoordInGlobalElement1, aux1);
                        matrixB = ((GFemAnalysisModel) aux1.getAnalysisModel()).getInternalVariablesOperator(dG, d2, n2, c);
                        matrixB = father.getDegenerations().get(0).internalVariableOperatorModifier(matrixB);
                        
                        matrixFinalB.add(matrixB);
                    	
                        IMatrix matrixC = father.getDegenerations().get(0).mountC();

                        matrixFinalB = matrixC.mul2(matrixFinalB);
                        
                        IVector strain = matrixFinalB.mul(t.mul(displ));
                        
                        System.out.println((2) +": "+strain);
                    } 
            		break;
            		
            	case "a8":
            		for(int iteracao = 0; iteracao < 2; iteracao++)
                    {
                    	GFemElement father = new GFemElement();
                    	GFemElement aux1 = new GFemElement();
                    	
                    	if(iteracao == 0)
                    	{
                    		father = (GFemElement) globalAssembler.getModel().getElementsList().get(229);
                    		ListIterator<Element> le = ((ArrayList<Element>) father.getElementValues("LOCAL_ELEMENTS")).listIterator();
                        	while (le.hasNext()) {
                    			Element aux = le.next();
                    			
                    			if (aux.getIncidence().get(0).getX() >= 0 && aux.getIncidence().get(1).getX() <= 1)
                    			{
                    				if(aux.getIncidence().get(0).getY() >= 4 && aux.getIncidence().get(3).getY() <= 5)
                    				{
                    					if(aux.getIncidence().get(0).getZ() >= 4 && aux.getIncidence().get(4).getZ() <= 5)
                    					{
                    						aux1 = (GFemElement) aux;
                    					}
                    				}
                    			}
                        	}
                    	}
                    	else 
                    	{
                    		father = (GFemElement) globalAssembler.getModel().getElementsList().get(224);
                    		ListIterator<Element> le = ((ArrayList<Element>) father.getElementValues("LOCAL_ELEMENTS")).listIterator();
                        	while (le.hasNext()) {
                    			Element aux = le.next();
                    			
                    			if (aux.getIncidence().get(0).getX() >= 0 && aux.getIncidence().get(1).getX() <= 1)
                    			{
                    				if(aux.getIncidence().get(0).getY() >= 5 && aux.getIncidence().get(3).getY() <= 6)
                    				{
                    					if(aux.getIncidence().get(0).getZ() >= 4 && aux.getIncidence().get(4).getZ() <= 5)
                    					{
                    						aux1 = (GFemElement) aux;
                    					}
                    				}
                    			}
                        	}
                    	}
                    	
                    	double[] natCoordInGlobalElement1 = aux1.getNaturalCoords(new IPoint3d(a.get(2)[0], a.get(2)[1], a.get(2)[2])).getCoords();
                    	
                    	IMatrix matrixFinalB = new IMatrix(6,father.getNumberOfDegreesOfFreedom());
                    	IMatrix t = new IMatrix(father.getNumberOfDegreesOfFreedom(), father.getNumberOfDegreesOfFreedom());
                        t.setIdentity();
                        IMatrix c = father.getCartesianNodalCoordsMatrix();
                    	IVector displ = new IVector(father.getStateVariables());

                        IMatrix matrixB;
                        IMatrix dG = ((EnrichedShape) aux1.getShape()).getDerivedShapeFunction(natCoordInGlobalElement1, aux1);
                        IMatrix d2 = aux1.getShape().getSecondDerivedShapeFunction(natCoordInGlobalElement1, c);
                        IMatrix n2 = ((EnrichedShape) aux1.getShape()).getShapeFunction(natCoordInGlobalElement1, aux1);
                        matrixB = ((GFemAnalysisModel) aux1.getAnalysisModel()).getInternalVariablesOperator(dG, d2, n2, c);
                        matrixB = father.getDegenerations().get(0).internalVariableOperatorModifier(matrixB);
                        
                        matrixFinalB.add(matrixB);
                    	
                        IMatrix matrixC = father.getDegenerations().get(0).mountC();

                        matrixFinalB = matrixC.mul2(matrixFinalB);
                        
                        IVector strain = matrixFinalB.mul(t.mul(displ));
                        
                        System.out.println((3) +": "+strain);
                    } 
            		break;
            		
            	default:
            		break;
            }
        	
        	if(variavelThiago == "a6")
        		variavelThiago = "a7";
        	else if (variavelThiago == "a7")
        		variavelThiago = "a8";
        }*/
        
        
        
      //Calculo Tensao e deslocamento:  
   /*     
        System.out.println("Tensao:");
        
        ArrayList <double[]> a = new ArrayList <double[]>();
        
        
        
        double[] a1 = {3.9995,5,5};
        double[] a2 = {3.999,5,5};
        double[] a3 = {3.995,5,5};
        double[] a4 = {3.99,5,5};
        double[] a5 = {3.95,5,5};
        
        
        a.add(a1);
        a.add(a2);
        a.add(a3);
        a.add(a4);
        a.add(a5);
        
        
        for(int iteracao = 0; iteracao < 2; iteracao++)
        {
        	GFemElement father = new GFemElement();
        	GFemElement aux1 = new GFemElement();
        	
        	if(iteracao == 0)
        	{
        		father = (GFemElement) globalAssembler.getModel().getElementsList().get(245);
        		ListIterator<Element> le = ((ArrayList<Element>) father.getElementValues("LOCAL_ELEMENTS")).listIterator();
            	while (le.hasNext()) {
        			Element aux = le.next();
        			
        			if (aux.getIncidence().get(0).getX() >= 3.75 && aux.getIncidence().get(1).getX() <= 4)
        			{
        				if(aux.getIncidence().get(0).getY() >= 4.75 && aux.getIncidence().get(3).getY() <= 5)
        				{
        					if(aux.getIncidence().get(0).getZ() >= 4.75 && aux.getIncidence().get(4).getZ() <= 5)
        					{
        						aux1 = (GFemElement) aux;
        					}
        				}
        			}
            	}
        	}
        	else 
        	{
        		father = (GFemElement) globalAssembler.getModel().getElementsList().get(245);
        		ListIterator<Element> le = ((ArrayList<Element>) father.getElementValues("LOCAL_ELEMENTS")).listIterator();
            	while (le.hasNext()) {
        			Element aux = le.next();
        			
        			if (aux.getIncidence().get(0).getX() >= 3.75 && aux.getIncidence().get(1).getX() <= 4)
        			{
        				if(aux.getIncidence().get(0).getY() >= 5 && aux.getIncidence().get(3).getY() <= 5.25)
        				{
        					if(aux.getIncidence().get(0).getZ() >= 4.75 && aux.getIncidence().get(4).getZ() <= 5)
        					{
        						aux1 = (GFemElement) aux;
        					}
        				}
        			}
            	}
        	}
        	
        	for(int i = 0; i < a.size(); i++)
            {

            	double[] natCoordInGlobalElement1 = aux1.getNaturalCoords(new IPoint3d(a.get(i)[0], a.get(i)[1], a.get(i)[2])).getCoords();
            	
            	IMatrix matrixFinalB = new IMatrix(6,father.getNumberOfDegreesOfFreedom());
            	IMatrix t = new IMatrix(father.getNumberOfDegreesOfFreedom(), father.getNumberOfDegreesOfFreedom());
                t.setIdentity();
                IMatrix c = father.getCartesianNodalCoordsMatrix();
            	IVector displ = new IVector(father.getStateVariables());

                IMatrix matrixB;
                IMatrix dG = ((EnrichedShape) aux1.getShape()).getDerivedShapeFunction(natCoordInGlobalElement1, aux1);
                IMatrix d2 = aux1.getShape().getSecondDerivedShapeFunction(natCoordInGlobalElement1, c);
                IMatrix n2 = ((EnrichedShape) aux1.getShape()).getShapeFunction(natCoordInGlobalElement1, aux1);
                matrixB = ((GFemAnalysisModel) aux1.getAnalysisModel()).getInternalVariablesOperator(dG, d2, n2, c);
                matrixB = father.getDegenerations().get(0).internalVariableOperatorModifier(matrixB);
                
                matrixFinalB.add(matrixB);
            	
                IMatrix matrixC = father.getDegenerations().get(0).mountC();

                matrixFinalB = matrixC.mul2(matrixFinalB);
                
                IVector strain = matrixFinalB.mul(t.mul(displ));             
                
                System.out.println((i +1) +": "+ strain);
            }
        } 
	    
	    System.out.println("Deslocamentos");
	    
	    for(int i = 0; i < 2; i++)
	    {
	    	double[] b = {0,0,0};
	    	
	    	if(i == 0)
	    	{
	    		b[0] = 5;
	    		b[1] = 5.001;
	    		b[2] = 5;
	    	}
	    	else
	    	{
	    		b[0] = 5;
	    		b[1] = 4.999;
	    		b[2] = 5;
	    	}
		    
		    GFemElement father2 = new GFemElement(); 
		    GFemElement aux = new GFemElement();
		    
		    if(i == 0)
		    {
		    	father2 = (GFemElement) globalAssembler.getModel().getElementsList().get(245); 
		    	
			    ListIterator<Element> novoLe = ((ArrayList<Element>) father2.getElementValues("LOCAL_ELEMENTS")).listIterator();
		    	while (novoLe.hasNext()) {
					Element aux3 = novoLe.next();
					
					if (aux3.getIncidence().get(0).getX() >= 4.75 && aux3.getIncidence().get(1).getX() <= 5)
					{
						if(aux3.getIncidence().get(0).getY() >= 5.0 && aux3.getIncidence().get(3).getY() <= 5.25)
						{
							if(aux3.getIncidence().get(0).getZ() >= 4.75 && aux3.getIncidence().get(4).getZ() <= 5)
							{
								aux = (GFemElement) aux3;
							}
						}
					}
		    	}
		    }
		    else
		    {
		    	father2 = (GFemElement) globalAssembler.getModel().getElementsList().get(245); 
		    	
		        ListIterator<Element> novoLe = ((ArrayList<Element>) father2.getElementValues("LOCAL_ELEMENTS")).listIterator();
		    	while (novoLe.hasNext()) {
					Element aux3 = novoLe.next();
					
					if (aux3.getIncidence().get(0).getX() >= 4.75 && aux3.getIncidence().get(1).getX() <= 5)
					{
						if(aux3.getIncidence().get(0).getY() >= 4.75 && aux3.getIncidence().get(3).getY() <= 5.0)
						{
							if(aux3.getIncidence().get(0).getZ() >= 4.75 && aux3.getIncidence().get(4).getZ() <= 5)
							{
								aux = (GFemElement) aux3;
							}
						}
					}
		    	}
		    }
		    	    
		    IMatrix nFinal = new IMatrix(3,father2.getNumberOfDegreesOfFreedom()/3);

		    double[] natCoordInGlobalElement = aux.getNaturalCoords(new IPoint3d(b[0], b[1], b[2])).getCoords();
		    
		    nFinal = ((EnrichedShape) father2.getShape()).getShapeFunction(natCoordInGlobalElement, aux);
		    
		    IVector dis = new IVector(father2.getStateVariables());
		    
		    int tamanho = dis.getSize()/3;
		    
		    IMatrix dis2 = new IMatrix(3,tamanho);
		    for(int k =0; k< tamanho; k++)
		    {

		    			dis2.setElement(0, k, dis.getElement(3*k));
		    			dis2.setElement(1, k, dis.getElement(3*k+1));
		    			dis2.setElement(2, k, dis.getElement(3*k+2));

		    }
		    
		    IVector nEmX = nFinal.getRowInVectorForm(0);
		    IVector deslocU = dis2.getRowInVectorForm(0);
		    double nXdU = nEmX.dot(deslocU);
		    
		    IVector nEmY = nFinal.getRowInVectorForm(1);
		    IVector deslocV = dis2.getRowInVectorForm(1);
		    double nYdV = nEmY.dot(deslocV);
		    
		    IVector nEmZ = nFinal.getRowInVectorForm(2);
		    IVector deslocW = dis2.getRowInVectorForm(2);
		    double nZdW = nEmZ.dot(deslocW);

		    IVector result = new IVector(3);
		    
		    result.setElement(0, nXdU);
		    result.setElement(1, nYdV);
		    result.setElement(2, nZdW);
		    
		    System.out.println((i +1) +": "+result);
	    }*/
	    
	    
        
        
//        interacIntegral = new StressIntensityFactors(crackTipPoint, theta, integralRadiusMultiplier, fracModes, this.getAssembler().getModel());
//        KI = interacIntegral.getInteractionIntegral().get(0);
//        KII = interacIntegral.getInteractionIntegral().get(1);
//        System.out.println("mode-I SIF is " + KI);
//        System.out.println("mode-II SIF is " + KII);
//        
//        ArrayList<Element> elem = new ArrayList<Element>();
////      elem.add(this.getAssembler().getModel().getElement("F312"));
////      elem.add(this.getAssembler().getModel().getElement("F313"));
////        elem.add(this.getAssembler().getModel().getElement("E22"));
////        elem.add(this.getAssembler().getModel().getElement("E27"));
//        elem.add(this.getAssembler().getModel().getElement("E93"));
//        elem.add(this.getAssembler().getModel().getElement("E103"));
//        stressMeth = new StressMethod(crackTipPoint, theta, elem, this.getAssembler().getModel(), 0.5, 0.3);
//        double KI_SM = stressMeth.getKI();
//        double KII_SM = stressMeth.getKII();
//        System.out.println("\nmode-I SIF is, stress method: " + KI_SM);
//        System.out.println("mode-II SIF is, stress method: " + KII_SM);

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

  /**
   * Returns the Cup*Xp of global Assembler FemModel.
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
   * @param iM IMatrix
   * @param m Matrix
   */
  /*  public void iMatrixToMatrix(IMatrix iM, Matrix m) {
    for (int i = 0; i < m.numRows(); i++) {
      for (int j = 0; j < m.numColumns(); j++) {
        if (iM.getElement(i, j) != 0) {
          m.set(i, j, iM.getElement(i, j));
        }
      }
    }
  }*/

  /**
   * @param iV IVector
   * @param v vector
   */
  public void iVectorToVector(IVector iV, Vector v) {
    for (int i = 0; i < v.size(); i++) {
      if (iV.getElement(i) != 0) {
        v.set(i, iV.getElement(i));
      }
    }
  }

  /**
   * @return path of the global file.
   */
  public ArrayList<String> getLocalPath() {
    return localPath;
  }

  /**
   * @param localPath path of global file.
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
   * @param globalEnrichedNodes globalEnrichedNodes.
   */
  public void setGlobalEnrichedNodes(ArrayList<String> globalEnrichedNodes) {
    this.globalEnrichedNodes = globalEnrichedNodes;
  }

  /**
   * @param localEnricherList localEnricherList.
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

      for (int j = 0; j < localAssembler.getModel().getNumberOfElements(); j++) {

        // setting the local model name from the current element
        String localName = localAssembler.getModel().getLabel();
        ((GFemElement) localAssembler.getModel().getElementsList().get(j)).setElementValues("LOCAL_NAME", localName);

        // getting the global element from the current element
        Element fatherElement = ((GFemElement) ((GFemElement) localAssembler.getModel().getElementsList().get(j)).getElementValues("GLOBAL_ELEMENT"));
        String fatherElementLabel = ((GFemElement) ((GFemElement) localAssembler.getModel().getElementsList().get(j)).getElementValues("GLOBAL_ELEMENT")).getLabel();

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
                    ((ArrayList<Element>) mainElementTwin.getElementValues("LOCAL_TWINS")).add(localAssembler.getModel().getElementsList().get(j));
                    contElm++;
                  }
                  if (contElm == numDiv) {
                    contElm = 0;
                  }
                }
              }

              // se nao for um dos elementos locked
              if (locked == false) {
                fatherInfo.get(k).add(localAssembler.getModel().getElementsList().get(j).getLabel());
                fatherInfoElm.get(k).add(localAssembler.getModel().getElementsList().get(j));

                // Element mainElementTwin = fatherInfoElm.get(k).get(contElm);
                Element mainElementTwin = localAssembler.getModel().getElementsList().get(j);
                if (((ArrayList<Element>) mainElementTwin.getElementValues("LOCAL_TWINS")) != null) {
                  ((ArrayList<Element>) mainElementTwin.getElementValues("LOCAL_TWINS")).add(localAssembler.getModel().getElementsList().get(j));
                } else {
                  ArrayList<Element> createMainTwin = new ArrayList<Element>();
                  createMainTwin.add(localAssembler.getModel().getElementsList().get(j));
                  localAssembler.getModel().getElementsList().get(j).setElementValues("LOCAL_TWINS", createMainTwin);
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

            newLine.add(localAssembler.getModel().getElementsList().get(j).getLabel());
            newLineElm.add(localAssembler.getModel().getElementsList().get(j));

            ArrayList<Element> createMainTwin = new ArrayList<Element>();
            createMainTwin.add(localAssembler.getModel().getElementsList().get(j));
            localAssembler.getModel().getElementsList().get(j).setElementValues("LOCAL_TWINS", createMainTwin);

            fatherInfo.add(newLine);
            fatherInfoElm.add(newLineElm);
          }
        }
        if (fatherInfo.size() == 0) {
          ArrayList<String> newLine = new ArrayList<String>();
          ArrayList<Element> newLineElm = new ArrayList<Element>();

          newLine.add(fatherElementLabel);
          newLineElm.add(fatherElement);

          newLine.add(localAssembler.getModel().getElementsList().get(j).getLabel());
          newLineElm.add(localAssembler.getModel().getElementsList().get(j));

          ArrayList<Element> createMainTwin = new ArrayList<Element>();
          createMainTwin.add(localAssembler.getModel().getElementsList().get(j));
          localAssembler.getModel().getElementsList().get(j).setElementValues("LOCAL_TWINS", createMainTwin);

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
          
          
          //Karla Doutorado

          StringPointValues approach = ((StringPointValues) currentNode.getNodeValues("APPROACH"));
          approach.addPointValue(this.getApproach());
          
          //Karla Doutorado
          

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

          ListIterator<GFemElement> le = ((ArrayList<GFemElement>) auxElemGlobal.getElementValues("LOCAL_ELEMENTS")).listIterator();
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
                stateVariable.addDoublePointValue(0, finalNodalDisp);

                // 2nd dof
                stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(1);
                glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(numberOfNodalDofLabels - 1);
                finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(1);
                stateVariable.addDoublePointValue(1, finalNodalDisp);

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
      // percorre o fatherInfo pra ver se o elemento enriquecido
      for (int j = 0; j < fatherInfo.size(); j++) {
        // se o elemento deve ser enriquecido eu descubro qual sao os filhos
        if (fatherInfo.get(j).get(0) == fatherElement.getLabel()) {
          // removendo o primeiro elemento da lista - sobra so os elementos filhos
          fatherInfo.get(j).remove(0);
          if (this.iterNumber == 1) {
            ((ArrayList<Element>) fatherElement.getElementValues("LOCAL_ELEMENTS")).remove(0);
          
            // depois de descobrir o label dos filhos eu busco os filhos atraves dos varios modelos locais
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
      // percorre o fatherInfo pra ver se o elemento enriquecido
      for (int j = 0; j < fatherInfo.size(); j++) {
        // se o elemento deve ser enriquecido eu descubro qual sao os filhos
        if (fatherInfo.get(j).get(0) == fatherElement.getLabel()) {
          // removendo o primeiro elemento da lista - sobra so os elementos filhos
          fatherInfo.get(j).remove(0);
          ((ArrayList<Element>) fatherElement.getElementValues("LOCAL_ELEMENTS")).remove(0);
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
      // percorre o fatherInfo pra ver se o elemento enriquecido
      for (int j = 0; j < fatherInfo.size(); j++) {
        // se o elemento deve ser enriquecido eu descubro qual sao os filhos
        if (fatherInfo.get(j).get(0) == fatherElement.getLabel()) {
          // removendo o primeiro elemento da lista - sobra so os elementos
          // filhos
          fatherInfo.get(j).remove(0);
          //
          // depois de descobrir o label dos filhos eu busco os filhos atraves dos varios modelos locais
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
        for (int k = 0; k < this.localAssemblerList.get(j).getModel().getElementsList().size(); k++) {
          if (sonListString.get(i) == this.localAssemblerList.get(j).getModel().getElementsList().get(k).getLabel()) {
            sonListElement.add(this.localAssemblerList.get(j).getModel().getElementsList().get(k));
          }
        }
      }
    }
    return sonListElement;
  }

  // b is global coordinate and e1 is the element where global coordinate lies on that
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
  
  public void calculateDisplacementGL() {
	    System.out.println("Deslocamentos");

	    for (int i = 0; i < 2; i++) {
	      double[] b = { 0, 0, 0 };

	      if (i == 0) {
	        b[0] = 152.4999;
	        b[1] = 40;
	        b[2] = 0;
	      } else {
	        b[0] = 152.5001;
	        b[1] = 40;
	        b[2] = 0;
	      }

	      if (globalAssembler instanceof GFemAssembler) {

	        GFemElement aux = new GFemElement();
	        GFemElement father = new GFemElement();
	        
	        /*if (i == 0) {
	          father = (GFemElement) globalAssembler.getModel().getElementsList().get(478);
	          ListIterator<Element> novoLe = ((ArrayList<Element>) father.getElementValues("LOCAL_ELEMENTS"))
	              .listIterator();

	          while (novoLe.hasNext()) {

	            Element aux3 = novoLe.next();

	            if (aux3.getLabel().equals("1156")) {
	              aux = (GFemElement) aux3;
	            }
	          }
	        } else {
	          father = (GFemElement) globalAssembler.getModel().getElementsList().get(478);
	          ListIterator<Element> novoLe = ((ArrayList<Element>) father.getElementValues("LOCAL_ELEMENTS"))
	              .listIterator();
	          while (novoLe.hasNext()) {
	            Element aux3 = novoLe.next();

	            if (aux3.getLabel().equals("1156")) {

	              aux = (GFemElement) aux3;

	            }
	          }
	        }*/
	        
	        father = (GFemElement) globalAssembler.getModel().getElementsList().get(478);
	        int sizeLocalElem = ((ArrayList<Element>) father.getElementValues("LOCAL_ELEMENTS")).size();
	        ListIterator<Element> novoLe = ((ArrayList<Element>) father.getElementValues("LOCAL_ELEMENTS"))
	              .listIterator();
	        
	        if (sizeLocalElem == 1) {
	        	
	        	aux = (GFemElement) novoLe.next();
	        	
	        } else {
	        	while (novoLe.hasNext()) {
		            Element aux3 = novoLe.next();

		            if (aux3.getLabel().equals("1156")) {

		              aux = (GFemElement) aux3;

		            }
	        	}
	        }
	        
	        IMatrix nFinal = new IMatrix(3, father.getNumberOfDegreesOfFreedom() / 3);

	        double[] natCoordInGlobalElement = aux.getNaturalCoords(new IPoint3d(b[0], b[1], b[2])).getCoords();

	        nFinal = ((EnrichedShape) father.getShape()).getShapeFunction(natCoordInGlobalElement, aux);

	        IVector dis = new IVector(father.getStateVariables());

	        int tamanho = dis.getSize() / 3;

	        IMatrix dis2 = new IMatrix(3, tamanho);
	        for (int k = 0; k < tamanho; k++) {

	          dis2.setElement(0, k, dis.getElement(2 * k));
	          dis2.setElement(1, k, dis.getElement(2 * k + 1));
	          dis2.setElement(2, k, dis.getElement(3*k+2));

	        }

	        IVector nEmX = nFinal.getRowInVectorForm(0);
	        IVector deslocU = dis2.getRowInVectorForm(0);
	        double nXdU = nEmX.dot(deslocU);

	        IVector nEmY = nFinal.getRowInVectorForm(1);
	        IVector deslocV = dis2.getRowInVectorForm(1);
	        double nYdV = nEmY.dot(deslocV);

	        IVector nEmZ = nFinal.getRowInVectorForm(2);
	        IVector deslocW = dis2.getRowInVectorForm(2);
	        double nZdW = nEmZ.dot(deslocW);

	        IVector result = new IVector(3);

	        result.setElement(0, nXdU);
	        result.setElement(1, nYdV);
	        result.setElement(2, nZdW);

	        //System.out.println((i + 1) + ": " + result);
	        //System.out.printf((i + 1) + ": %.4E\n", result);
	        System.out.println("\n");
	        
	        for (int j = 0; j < result.getSize(); j++) {
	            System.out.printf((i + 1) + ": %.4E" + "  ", result.getElement(j));
	        }
	        
	      }

	    }

	  }
  //calcula tensao em um ponto
  
  public void stressVector() throws Exception {
	  
	  //String[] dLabels = { "Stress_Sxx", "Stress_Syy", "Stress_Szz", "Stress_Sxy", "Stress_Sxz", "Stress_Syz" };
	  System.out.println("\n");
	  System.out.println("Tensao:");
	  
	  //lista de nós com a lista de elementos
	  ArrayList<double[]> a = new ArrayList <double[]>();
	  
	  ArrayList<Element> globalElements = new ArrayList<Element>();
	  
	  ArrayList<String> localElements = new ArrayList<String>();
	  
	  double[] a1 = {152.5,0.05,0};
      double[] a2 = {152.5,5.05,0};
      double[] a3 = {152.5,10.05,0};
      double[] a4 = {152.5,15.05,0}; //local 1030
      double[] a5 = {152.5,20.05,0}; //local 1057
      double[] a6 = {152.5,21.00,0}; //local 1057
      double[] a7 = {152.5,22.00,0}; //local 1066
      double[] a8 = {152.5,23.00,0}; //local 1066
      double[] a9 = {152.5,23.90,0}; //local 1075
      double[] a10 = {152.5,23.95,0}; //local 1075
      double[] a11 = {152.5,23.99,0}; //local 1075
      double[] a12 = {152.5,23.995,0}; //local 1075
      double[] a13 = {152.5,23.999,0}; //local 1075
      double[] a14 = {152.5,23.9995,0}; //local 1075
      
      a.add(a1);
      a.add(a2);
      a.add(a3);
      a.add(a4);
      a.add(a5);
      a.add(a6);
      a.add(a7);
      a.add(a8);
      a.add(a9);
      a.add(a10);
      a.add(a11);
      a.add(a12);
      a.add(a13);
      a.add(a14);
      
      globalElements.add((GFemElement) globalAssembler.getModel().getElementsList().get(30));
      globalElements.add((GFemElement) globalAssembler.getModel().getElementsList().get(94));
      globalElements.add((GFemElement) globalAssembler.getModel().getElementsList().get(158));
      globalElements.add((GFemElement) globalAssembler.getModel().getElementsList().get(222));
      globalElements.add((GFemElement) globalAssembler.getModel().getElementsList().get(286));
      globalElements.add((GFemElement) globalAssembler.getModel().getElementsList().get(286));
      globalElements.add((GFemElement) globalAssembler.getModel().getElementsList().get(286));
      globalElements.add((GFemElement) globalAssembler.getModel().getElementsList().get(286));
      globalElements.add((GFemElement) globalAssembler.getModel().getElementsList().get(286));
      globalElements.add((GFemElement) globalAssembler.getModel().getElementsList().get(286));
      globalElements.add((GFemElement) globalAssembler.getModel().getElementsList().get(286));
      globalElements.add((GFemElement) globalAssembler.getModel().getElementsList().get(286));
      globalElements.add((GFemElement) globalAssembler.getModel().getElementsList().get(286));
      globalElements.add((GFemElement) globalAssembler.getModel().getElementsList().get(286));
      
      localElements.add("1030");
      localElements.add("1057");
      localElements.add("1057");
      localElements.add("1066");
      localElements.add("1066");
      localElements.add("1075");
      localElements.add("1075");
      localElements.add("1075");
      localElements.add("1075");
      localElements.add("1075");
      localElements.add("1075");
      
      int b = 0;
      
      for (int i = 0; i < a.size(); i++) {
    	  
    	  GFemElement aux = new GFemElement();
	      GFemElement father = new GFemElement();
	      
	     // int b = 0;
	      
	      father = (GFemElement) globalElements.get(i);
	      int sizeLocalElem = ((ArrayList<Element>) father.getElementValues("LOCAL_ELEMENTS")).size();
	      ListIterator<Element> novoLe = ((ArrayList<Element>) father.getElementValues("LOCAL_ELEMENTS"))
	              .listIterator();
	        
	      if (sizeLocalElem == 1) {
	        	
	        aux = (GFemElement) novoLe.next();
	        b++;
	        	
	      } else {
	           
	    	  while (novoLe.hasNext()) {
	    		  
	    		  Element aux1 = novoLe.next();

		          if (aux1.getLabel().equals(localElements.get(i-b))) {

		              aux = (GFemElement) aux1;
		              break;

		            }
	        	}
	        }
    	  
    	  IVector stresses = aux.getPointDualInternalVariables(a.get(i));
    	  
    	  System.out.println("\n");
    	  System.out.println("Global Element: " + globalElements.get(i).getLabel());
    	  System.out.println("Local Element: " + aux.getLabel());
	        
	        for (int j = 0; j < stresses.getSize(); j++) {
	            System.out.printf((i + 1) + ": %.4E" + "  ", stresses.getElement(j));
	        }
    	  
      }
	  
  }
  
  //calcula tensao em um ponto
  
  public void stressVector2() throws Exception {
	  
	  //String[] dLabels = { "Stress_Sxx", "Stress_Syy", "Stress_Szz", "Stress_Sxy", "Stress_Sxz", "Stress_Syz" };
	  System.out.println("\n");
	  System.out.println("Tensao calculo karla:");
	  
	  //lista de nós com a lista de elementos
	  ArrayList<double[]> a = new ArrayList <double[]>();
	  
	  ArrayList<Element> globalElements = new ArrayList<Element>();
	  
	  ArrayList<String> localElements = new ArrayList<String>();
	  
	  double[] a1 = {152.5,0.05,0};
      double[] a2 = {152.5,5.05,0};
      double[] a3 = {152.5,10.05,0};
      double[] a4 = {152.5,15.05,0}; //local 1030
      double[] a5 = {152.5,20.05,0}; //local 1057
      double[] a6 = {152.5,21.00,0}; //local 1057
      double[] a7 = {152.5,22.00,0}; //local 1066
      double[] a8 = {152.5,23.00,0}; //local 1066
      double[] a9 = {152.5,23.90,0}; //local 1075
      double[] a10 = {152.5,23.95,0}; //local 1075
      double[] a11 = {152.5,23.99,0}; //local 1075
      double[] a12 = {152.5,23.995,0}; //local 1075
      double[] a13 = {152.5,23.999,0}; //local 1075
      double[] a14 = {152.5,23.9995,0}; //local 1075
      
      a.add(a1);
      a.add(a2);
      a.add(a3);
      a.add(a4);
      a.add(a5);
      a.add(a6);
      a.add(a7);
      a.add(a8);
      a.add(a9);
      a.add(a10);
      a.add(a11);
      a.add(a12);
      a.add(a13);
      a.add(a14);
      
      globalElements.add((GFemElement) globalAssembler.getModel().getElementsList().get(30));
      globalElements.add((GFemElement) globalAssembler.getModel().getElementsList().get(94));
      globalElements.add((GFemElement) globalAssembler.getModel().getElementsList().get(158));
      globalElements.add((GFemElement) globalAssembler.getModel().getElementsList().get(222));
      globalElements.add((GFemElement) globalAssembler.getModel().getElementsList().get(286));
      globalElements.add((GFemElement) globalAssembler.getModel().getElementsList().get(286));
      globalElements.add((GFemElement) globalAssembler.getModel().getElementsList().get(286));
      globalElements.add((GFemElement) globalAssembler.getModel().getElementsList().get(286));
      globalElements.add((GFemElement) globalAssembler.getModel().getElementsList().get(286));
      globalElements.add((GFemElement) globalAssembler.getModel().getElementsList().get(286));
      globalElements.add((GFemElement) globalAssembler.getModel().getElementsList().get(286));
      globalElements.add((GFemElement) globalAssembler.getModel().getElementsList().get(286));
      globalElements.add((GFemElement) globalAssembler.getModel().getElementsList().get(286));
      globalElements.add((GFemElement) globalAssembler.getModel().getElementsList().get(286));
      
      localElements.add("1030");
      localElements.add("1057");
      localElements.add("1057");
      localElements.add("1066");
      localElements.add("1066");
      localElements.add("1075");
      localElements.add("1075");
      localElements.add("1075");
      localElements.add("1075");
      localElements.add("1075");
      localElements.add("1075");
      
      int b = 0;
      
      for (int i = 0; i < a.size(); i++) {
    	  
    	  GFemElement aux = new GFemElement();
	      GFemElement father = new GFemElement();
	      
	     // int b = 0;
	      
	      father = (GFemElement) globalElements.get(i);
	      int sizeLocalElem = ((ArrayList<Element>) father.getElementValues("LOCAL_ELEMENTS")).size();
	      ListIterator<Element> novoLe = ((ArrayList<Element>) father.getElementValues("LOCAL_ELEMENTS"))
	              .listIterator();
	        
	      if (sizeLocalElem == 1) {
	        	
	        aux = (GFemElement) novoLe.next();
	        b++;
	        	
	      } else {
	           
	    	  while (novoLe.hasNext()) {
	    		  
	    		  Element aux1 = novoLe.next();

		          if (aux1.getLabel().equals(localElements.get(i-b))) {

		              aux = (GFemElement) aux1;
		              break;

		            }
	        	}
	        }
    	  
    	  //IVector stresses = aux.getPointDualInternalVariables(a.get(i));
    	  
    	  double[] natCoordInGlobalElement1 = aux.getNaturalCoords(new IPoint3d(a.get(i)[0], a.get(i)[1], a.get(i)[2])).getCoords();
      	
      	  IMatrix matrixFinalB = new IMatrix(6,father.getNumberOfDegreesOfFreedom());
      	  IMatrix t = new IMatrix(father.getNumberOfDegreesOfFreedom(), father.getNumberOfDegreesOfFreedom());
          t.setIdentity();
          IMatrix c = father.getCartesianNodalCoordsMatrix();
      	  IVector displ = new IVector(father.getStateVariables());

          IMatrix matrixB;
          IMatrix dG = ((EnrichedShape) aux.getShape()).getDerivedShapeFunction(natCoordInGlobalElement1, aux);
          IMatrix d2 = aux.getShape().getSecondDerivedShapeFunction(natCoordInGlobalElement1, c);
          IMatrix n2 = ((EnrichedShape) aux.getShape()).getShapeFunction(natCoordInGlobalElement1, aux);
          matrixB = ((GFemAnalysisModel) aux.getAnalysisModel()).getInternalVariablesOperator(dG, d2, n2, c);
          matrixB = father.getDegenerations().get(0).internalVariableOperatorModifier(matrixB);
          
          matrixFinalB.add(matrixB);
      	
          IMatrix matrixC = father.getDegenerations().get(0).mountC();

          matrixFinalB = matrixC.mul2(matrixFinalB);
          
          IVector stresses = matrixFinalB.mul(t.mul(displ));
    	  
    	  System.out.println("\n");
    	  System.out.println("Global Element: " + globalElements.get(i).getLabel());
    	  System.out.println("Local Element: " + aux.getLabel());
	        
	        for (int j = 0; j < stresses.getSize(); j++) {
	            System.out.printf((i + 1) + ": %.4E" + "  ", stresses.getElement(j));
	        }
    	  
      }
	  
  }
  
  public double calculateStrainEnergy() throws Exception {

	  double strainEnergy2 = 0;
	 
	  IMatrix originalDerivedShapeFunction = new IMatrix();
      
	  //for (int i = 0; i < this.getAssembler().getModel().getElementsList().size(); i++) {
	  for (int i = 0; i < globalAssembler.getModel().getElementsList().size(); i++) {
        //Element aux = this.getAssembler().getModel().getElementsList().get(i);
		  Element aux = globalAssembler.getModel().getElementsList().get(i);
        ListIterator<Element> le = ((ArrayList<Element>) aux.getElementValues("LOCAL_ELEMENTS")).listIterator();

        /*
         * if (aux.getLabel().equals("E36")) { System.out.println("E36"); }
         */

        while (le.hasNext()) {
          aux = le.next();

          ListIterator<Degeneration> gns = aux.getDegenerations().listIterator();
          GFemAnalysisModel analysisModel = (GFemAnalysisModel) aux.getAnalysisModel();
          IMatrix cartesianNodalCoordsMatrix = aux.getLocalCartesianNodalCoordsMatrix();
          Shape shape = (Shape) aux.getShape();
          double strainEnergyElement = 0;
          while (gns.hasNext()) {
            Degeneration degeneration = gns.next();
            double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
            IVector globalCoordsTeste = aux.getCartesianPointCoords(naturalCoords);
            originalDerivedShapeFunction = shape.getOriginalShape().getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
            double integrationFactor = analysisModel.getIntegrationFactor(null, cartesianNodalCoordsMatrix,
                degeneration.getGeometricProperties());
            double weight = degeneration.getRepresentation().getWeight();
            double jac = analysisModel.getJacobianTransformation(originalDerivedShapeFunction,
                cartesianNodalCoordsMatrix);
            double coeff = aux.getElmCoefficient();

            IVector stresses = aux.getPointDualInternalVariables(naturalCoords);

            IVector strains = aux.getPointInternalVariables(naturalCoords);
            
        //    double u = stresses.getElement(0) * strains.getElement(0) + stresses.getElement(1) * strains.getElement(1)
        //        + stresses.getElement(2) * strains.getElement(2);
            
            double u = stresses.getElement(0) * strains.getElement(0) + stresses.getElement(1) * strains.getElement(1)
                    + stresses.getElement(2) * strains.getElement(2)+stresses.getElement(3) * strains.getElement(3)
                    +stresses.getElement(4) * strains.getElement(4)+stresses.getElement(5) * strains.getElement(5);
           
            u = u * 0.5 * jac * weight * coeff * integrationFactor;

            // System.out.println("u: " + u);
            strainEnergy2 += u;
            strainEnergyElement += u;
          } // System.out.println( strainEnergyElement);
        }
      }

	    System.out.println("Strain Energy new = " + strainEnergy2);

	    return strainEnergy2;
  }


  public double calculateStrainEnergy2() throws Exception {

	    double strainEnergy2 = 0;

	      IMatrix originalDerivedShapeFunction = new IMatrix();
	      for (int i = 0; i < this.getAssembler().getModel().getElementsList().size(); i++) {
	        Element aux = this.getAssembler().getModel().getElementsList().get(i);

	        if (aux.getLabel().equals("E222")) {
	          System.out.println("E222");
	        }

	        System.out.println(aux.getLabel());
	        
	        ListIterator<Degeneration> gns = aux.getDegenerations().listIterator();
			
	        Solid analysisModel = (Solid) aux.getAnalysisModel();
	        //GFemAnalysisModel analysisModel = (GFemAnalysisModel) aux.getAnalysisModel();
	       // PlaneStress analysisModel = (PlaneStress) aux.getAnalysisModel();
	        IMatrix cartesianNodalCoordsMatrix = aux.getLocalCartesianNodalCoordsMatrix();
	        Shape shape = (Shape) aux.getShape();
	        double strainEnergyElement = 0;
	        while (gns.hasNext()) {
	          Degeneration degeneration = gns.next();
	          double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
	          IVector globalCoordsTeste = aux.getCartesianPointCoords(naturalCoords);
	         // originalDerivedShapeFunction = shape.getOriginalShape().getDerivedShapeFunction(naturalCoords,
	           //   cartesianNodalCoordsMatrix, aux.getParametricElm().getcE(), aux.getParametricElm().getWeightElement());
	          originalDerivedShapeFunction = shape.getOriginalShape().getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
	          double integrationFactor = analysisModel.getIntegrationFactor(null, cartesianNodalCoordsMatrix,
	              degeneration.getGeometricProperties());
	          double weight = degeneration.getRepresentation().getWeight();
	          double jac = analysisModel.getJacobianTransformation(originalDerivedShapeFunction,
	              cartesianNodalCoordsMatrix);
	          double coeff = aux.getElmCoefficient();

	          IVector stresses = aux.getPointDualInternalVariables(naturalCoords);

	          IVector strains = aux.getPointInternalVariables(naturalCoords);
	          double u = stresses.getElement(0) * strains.getElement(0) + stresses.getElement(1) * strains.getElement(1)
	              + stresses.getElement(2) * strains.getElement(2);
	          u = u * 0.5 * jac * weight * coeff * integrationFactor;

	          // System.out.println("u: " + u);
	          strainEnergy2 += u;
	          strainEnergyElement += u;
	        } // System.out.println( strainEnergyElement);
	      
	    }

	    System.out.println("Strain Energy new = " + strainEnergy2);

	    return strainEnergy2;

	  }

  public String getApproach() {
    return approach;
  }

  public void setApproach(String approach) {
    this.approach = approach;
  }
  
  
  
  
}
