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

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.Axisymmetric;
import br.ufmg.dees.insane.analysismodel.Beam;
import br.ufmg.dees.insane.analysismodel.BfsKirchhoffPlate;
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
import br.ufmg.dees.insane.util.linearalgebra.solver.Solver.SolverType;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.PointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;
import br.ufmg.dees.insane.util.values.ValueCombination;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.ListIterator;
import java.util.Observable;
import java.util.Observer;

/**
 * A class representing a Linear Solver using a Global-Local strategy.
 * 
 * @author Felicio Bruzzi, Phillipe Alves, Roque Pitangueira, Mohammad Malekan
 * @since June 2011, last modified: June 2015
 */
public class GlobalLocal extends Solution implements Observer, Serializable {

  private static final long serialVersionUID = 1L;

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
  private SolverType GlobalSolverType;
  private SolverType LocalSolverType;
  private SolverType GlobalLocalSolverType;
  private int GlobalLocalIterations;
  // private ArrayList<Integer> localElements;
  private ArrayList<String> globalEnrichedNodes;
  // if information "0" local comes from global element
  private ArrayList<String> localEnricherList;

  private String approach;
  // private final LinearEquationSystems sel = new LinearEquationSystems();
  private int iterNumber;
  private String enrichmentType;

  @Override
  public Assembler getAssembler() {
    return this.globalAssembler;
  }

  public Assembler getLocalAssembler() {
    return this.localAssembler;
  }

  @Override
  public void setAssembler(Assembler asb) {
    this.globalAssembler = asb;
    asb.init();
  }

  public void setLocalAssembler(Assembler asb) {
    this.localAssembler = asb;
    asb.init();
  }

  /**
   * Returns keys.
   * 
   * @return keys
   */
  public String[] getKeys() {
    String[] keys = new String[1];
    keys[0] = "Not Supported";
    return keys;
  }

  @Override

  public void update(Observable o, Object arg) {
    this.hasChanged();
    this.setChanged();
    this.notifyObservers(this);
  }

  @Override
  public void execute() throws Exception {
    // solving global problem
    if (globalAssembler.getSizeOfXu() != 0) {

      System.out.println("\nSolving Global, 1st step");

      globalAssembler.numberEquations(globalAssembler.getModel().getNodesList());

      // begin - init global elements in GFemElement
      for (int i = 0; i < globalAssembler.getModel().getNumberOfElements(); i++) {
        ArrayList<Element> localElements = new ArrayList<Element>();
        localElements.add(globalAssembler.getModel().getElementsList().get(i));
        ((GFemElement) globalAssembler.getModel().getElementsList().get(i)).setElementValues("LOCAL_ELEMENTS", localElements);
      }
      // end - creating ArrayList with labels

      LinearEquationSystems sel = new LinearEquationSystems(this.GlobalSolverType);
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
      // System.out.println(" Displacement, 1st step: \n" + sel.getXVector());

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

      // if (solverType == 4) {
      // IVector desl = globalAssembler.getX();
      // IVector forc = globalAssembler.getE();
      // double strainEnergy = (desl.dot(forc)) / 2;
      // System.out.print(strainEnergy);
      // }

      IVector desl = globalAssembler.getX();
      IVector forc = globalAssembler.getE();
      double strainEnergy = (desl.dot(forc)) / 2;
      System.out.println("Strain Energy, 1st step = " + strainEnergy);

    } else {
      Iterator<LoadCombination> it = this.globalAssembler.getModel().getLoadCombinationsList().iterator();
      while (it.hasNext()) {
        globalAssembler.initLoading();
        System.out.println("Solving for Load Combination " + loadCombination.getLabel());
        LinearEquationSystems sel = new LinearEquationSystems(this.GlobalSolverType);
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
      System.out.println("----   Global-Local iteration number " + iterNumber + "   ----");
      System.out.println("---------------------------------------------");

      if (this.iterNumber > 1) {
        /*
         * ArrayList<ArrayList<String>> fatherInfo = new
         * ArrayList<ArrayList<String>>(); fatherInfo = this.getFatherInfo();
         * this.removeLocalInGlobal(fatherInfo);
         */

        this.eraseGFemGlobalDofs();
      }

      for (int j = 0; j < localAssemblerList.size(); j++) {
        int locNum = j + 1;
        System.out.println("\nSolving Local, 2nd step\nLocal problem number " + locNum);

        this.setLocalAssembler(localAssemblerList.get(j));

        // LOCAL PROBLEM
        if (localAssembler.getSizeOfXu() != 0) {
          // System.out.println("Solving for Load Combination " +
          // loadCombination.getLabel());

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

          if (this.iterNumber > 1) {
            for (int i = 0; i < localAssembler.getModel().getElementsList().size(); i++) {
              GFemElement fatherElem = (GFemElement) localAssembler.getModel().getElementsList().get(i).getElementValues("GLOBAL_ELEMENT");
              fatherElem.setElementValues(fatherElem.STEP_GL, 2);
            }
          }

          LinearEquationSystems sel = new LinearEquationSystems(this.LocalSolverType);
          sel.setBVector(new IVector(localAssembler.getSizeOfXu()));

          IVector v = localAssembler.getNp();
          sel.addToBVector(v);
          sel.addToBVector(localAssembler.getEp());

          sel.addToBVector(this.getLocalCupXp());

          IMatrix cuu = localAssembler.getCuu();
          sel.setAMatrix(cuu);
          sel.solveEquations();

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
          // localAssembler.update();

          IVector desl = localAssembler.getXu();
          // Internal forces
          IVector forc = localAssembler.getFp();
          double strainEnergy = (desl.dot(forc)) / 2;
          System.out.println("Strain Energy, 2nd step = " + strainEnergy);

          // --------------------------------------------------------------------------------------
          // double[] b = {0.5, 0, 0};
          // GFemElement e1 = ((GFemElement)
          // localAssembler.getModel().getElement("E1"));
          // double[] a = e1.getNaturalCoords(new IPoint3d(b[0],
          // b[1])).getCoords();
          // IVector abc = e1.getPointDualInternalVariables(a);
          // System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
          // b[0] = 0.75;
          // e1 = ((GFemElement) localAssembler.getModel().getElement("E2"));
          // a = e1.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
          // abc = e1.getPointDualInternalVariables(a);
          // System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
          // b[0] = 1.0;
          // e1 = ((GFemElement) localAssembler.getModel().getElement("E2"));
          // a = e1.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
          // abc = e1.getPointDualInternalVariables(a);
          // System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
          // b[0] = 0.5;
          // b[1] = 0.5;
          // e1 = ((GFemElement) localAssembler.getModel().getElement("E3"));
          // a = e1.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
          // abc = e1.getPointDualInternalVariables(a);
          // System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
          // b[0] = 0.75;
          // b[1] = 0.5;
          // e1 = ((GFemElement) localAssembler.getModel().getElement("E4"));
          // a = e1.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
          // abc = e1.getPointDualInternalVariables(a);
          // System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
          // b[0] = 1.0;
          // b[1] = 0.5;
          // e1 = ((GFemElement) localAssembler.getModel().getElement("E4"));
          // a = e1.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
          // abc = e1.getPointDualInternalVariables(a);
          // System.out.println("Stress, x = " + b[0] + " is:---> " + abc);

        } else {
          Iterator<LoadCombination> it = this.localAssembler.getModel().getLoadCombinationsList().iterator();
          while (it.hasNext()) {
            localAssembler.initLoading();
            System.out.println("Solving for Load Combination " + loadCombination.getLabel());
            LinearEquationSystems sel = new LinearEquationSystems(this.LocalSolverType);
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

      // /!!!!!!!!! retirando graus de liberdade do problema global inicial
      // --> somente para teste!!!
      // this.eraseGFemGlobalDofs();
      // /!!!!!!!!!

      this.createGlDofs();

      globalAssembler.numberEquations();
      // rps
      if (globalAssembler instanceof GFemAssemblerSparse) { // createGLDofs()
                                                            // changes the
                                                            // sparse pattern.
                                                            // Thus, rebuild it.
        ((GFemAssemblerSparse) globalAssembler).setSparseDs();
      }
      // rps

      // end - setting elements from fatherInfo labels and informing the node
      // about the GlobalLocal enrichment

      // ends enterlude

      // BACK to global solution
      if (globalAssembler.getSizeOfXu() != 0) {
        System.out.println("\n\nSolving Global-Local, 3rd step");
        LinearEquationSystems sel = new LinearEquationSystems(this.GlobalSolverType);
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
        // System.out.println("Condition Number is = " + cuu.norm1() *
        // cuu.inverse().norm1());

        globalAssembler.setXu(sel.getXVector());
        // System.out.println("Displacement, 3rd step: \n" + sel.getXVector());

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

        IVector desl = globalAssembler.getX();
        IVector forc = globalAssembler.getE();
        double strainEnergy = (desl.dot(forc)) / 2;
        System.out.println("Strain Energy, 3rd step = " + strainEnergy);

        // --------------------------------------------------------------------------------------
        // double[] b = {0.5, 0, 0};
        // GFemElement e1 = ((GFemElement)
        // localAssembler.getModel().getElement("E1"));
        // double[] a = eGlobal.getNaturalCoords(new IPoint3d(b[0],
        // b[1])).getCoords();
        // IVector abc = eGlobal.getPointDualInternalVariables(a, e1);
        // System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
        // b[0] = 1.0;
        // e1 = ((GFemElement) localAssembler.getModel().getElement("E2"));
        // a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
        // abc = eGlobal.getPointDualInternalVariables(a, e1);
        // System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
        // b[0] = 0.5;
        // b[1] = 0.5;
        // e1 = ((GFemElement) localAssembler.getModel().getElement("E3"));
        // a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
        // abc = eGlobal.getPointDualInternalVariables(a, e1);
        // System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
        // b[0] = 1.0;
        // b[1] = 0.5;
        // e1 = ((GFemElement) localAssembler.getModel().getElement("E4"));
        // a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
        // abc = eGlobal.getPointDualInternalVariables(a, e1);
        // System.out.println("Stress, x = " + b[0] + " is:---> " + abc);

      } else {
        Iterator<LoadCombination> it = this.globalAssembler.getModel().getLoadCombinationsList().iterator();
        while (it.hasNext()) {
          globalAssembler.initLoading();
          System.out.println("Solving for Load Combination " + loadCombination.getLabel());
          LinearEquationSystems sel = new LinearEquationSystems(this.GlobalSolverType);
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
   * <p>
   * The data is stored in the same order of equations.<br>
   * Ex.: CupXp[0] is related to equation -1.
   * 
   * @return The Cup*Xp of this Assembler FemModel.
   * @throws Exception (Added by Luciana, 08/07/07, in order to not break the
   *           execution when runned by web Service - substitution of
   *           system.exit)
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
   * <p>
   * The data is stored in the same order of equations.<br>
   * Ex.: CupXp[0] is related to equation -1.
   * 
   * @return The Cup*Xp of this Assembler FemModel.
   * @throws Exception (Added by Luciana, 08/07/07, in order to not break the
   *           execution when runned by web Service - substitution of
   *           system.exit)
   */
  /*
   * private IVector getLocalCupXp() throws Exception { IMatrix cup =
   * localAssembler.getCup(); IVector fed = new IVector(cup.getNumRow());
   * fed.mul(cup, localAssembler.getXp()); fed.negate(); return (fed); }
   */

  /**
   * Returns the Cpp*Xp of this Assembler FemModel.
   * <p>
   * The data is stored in the same order of equations.<br>
   * Ex.: CppXp[0] is related to equation -1.
   * 
   * @return The Cpp*Xp of this Assembler FemModel.
   * @throws Exception (Added by Luciana, 08/07/07, in order to not break the
   *           execution when runned by web Service - substitution of
   *           system.exit)
   */
  private IVector getCppXp() throws Exception {
    IMatrix cpp = globalAssembler.getCpp();
    IVector fed = new IVector(cpp.getNumRow());
    fed.mul(cpp, globalAssembler.getXp());
    return (fed);
  }

  /**
   * Returns the Cpp*Xp of localAssembler FemModel.
   * <p>
   * The data is stored in the same order of equations.<br>
   * Ex.: CppXp[0] is related to equation -1.
   * 
   * @return The Cpp*Xp of this Assembler FemModel.
   * @throws Exception (Added by Luciana, 08/07/07, in order to not break the
   *           execution when runned by web Service - substitution of
   *           system.exit)
   */
  private IVector getLocalCppXp() throws Exception {
    IMatrix cpp = localAssembler.getCpp();
    IVector fed = new IVector(cpp.getNumRow());
    fed.mul(cpp, localAssembler.getXp());
    return (fed);
  }

  @Override
  public void addObserver(Observer arg0) {
  }

  @Override
  public LoadCombination getLoadCombination() {
    return loadCombination;
  }

  @Override
  public ValueCombination getRestraintCombination() {
    return restraintCombination;
  }

  @Override
  public void setLoadCombination(LoadCombination lc) {
    this.getAssembler().getModel().setCurrentLoadCombination(lc.getLabel());
    this.loadCombination = lc;
  }

  @Override
  public void setRestraintCombination(ValueCombination lc) {
    ((GFemModel) this.getAssembler().getModel()).setCurrentRestraintCombination(lc.getLabel());
    this.restraintCombination = lc;
  }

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
   * 
   * @return GlobalSolvertupe
   */
  public SolverType getGlobalSolverType() {
    return GlobalSolverType;
  }

  /**
   * Sets GlobalSolvertupe.
   * 
   * @param globalSolverType GlobalSolverType
   */
  public void setGlobalSolverType(SolverType globalSolverType) {
    this.GlobalSolverType = globalSolverType;
  }

  /**
   * Returns LocalSolvertupe.
   * 
   * @return LocalSolvertupe
   */
  public SolverType getLocalSolverType() {
    return LocalSolverType;
  }

  /**
   * Sets LocalSolvertupe.
   * 
   * @param localSolverType LocalSolverType
   */
  public void setLocalSolverType(SolverType localSolverType) {
    this.LocalSolverType = localSolverType;
  }

  /**
   * Returns GlobalLocalSolvertype.
   * 
   * @return GlobalLocalSolvertype
   */
  public SolverType getGlobalLocalSolverType() {
    return GlobalLocalSolverType;
  }

  /**
   * Sets GlobalLocalSolvertype.
   * 
   * @param globalLocalSolverType globalLocalSolverType
   */
  public void setGlobalLocalSolverType(SolverType globalLocalSolverType) {
    this.GlobalLocalSolverType = globalLocalSolverType;
  }

  /**
   * Returns GlobalLocalIterations.
   * 
   * @return GlobalLocalIterations
   */
  public int getGlobalLocalIterations() {
    return GlobalLocalIterations;
  }

  /**
   * Sets GlobalLocalIterations.
   * 
   * @param globalLocalIterations globalLocalIterations
   */
  public void setGlobalLocalIterations(int globalLocalIterations) {
    GlobalLocalIterations = globalLocalIterations;
  }

  /**
   * getLocalPath.
   * 
   * @return path of the global file.
   */
  public ArrayList<String> getLocalPath() {
    return localPath;
  }

  /**
   * setLocalPath.
   * 
   * @param localPath path of global file.
   */
  public void setLocalPath(ArrayList<String> localPath) {
    this.localPath = localPath;
  }

  /**
   * getGlobalEnrichedNodes.
   * 
   * @return globalEnrichedNodes.
   */
  public ArrayList<String> getGlobalEnrichedNodes() {
    return globalEnrichedNodes;
  }

  /**
   * setGlobalEnrichedNodes.
   * 
   * @param globalEnrichedNodes globalEnrichedNodes.
   */
  public void setGlobalEnrichedNodes(ArrayList<String> globalEnrichedNodes) {
    this.globalEnrichedNodes = globalEnrichedNodes;
  }

  /**
   * setLocalEnricher.
   * 
   * @param localEnricherList localEnricherList.
   */
  public void setLocalEnricher(ArrayList<String> localEnricherList) {
    this.localEnricherList = localEnricherList;
  }

  /**
   * Returns enrichment.
   * 
   * @return enrichment
   */
  public ArrayList<String> getLocalEnricher() {
    return localEnricherList;
  }

  /**
   * Returns local assembler.
   * 
   * @return local assembler
   */
  public ArrayList<Assembler> getLocalAssemblerList() {
    return localAssemblerList;
  }

  /**
   * Sets LocalAssemblerList.
   * 
   * @param localAssemblerList assembler
   */
  public void setLocalAssemblerList(ArrayList<Assembler> localAssemblerList) {
    this.localAssemblerList = localAssemblerList;
  }

  /**
   * Returns global path.
   * 
   * @return the global path
   */
  public String getGlobalPath() {
    return globalPath;
  }

  /**
   * Sets the global path.
   * 
   * @param globalPath path
   */
  public void setGlobalPath(String globalPath) {
    this.globalPath = globalPath;
  }

  /**
   * getLoadCombinationList.
   * 
   * @return list.
   */
  public ArrayList<LoadCombination> getLoadCombinationList() {
    return loadCombinationList;
  }

  /**
   * setLoadCombinationList.
   * 
   * @param loadCombinationList loading.
   */
  public void setLoadCombinationList(ArrayList<LoadCombination> loadCombinationList) {
    this.loadCombinationList = loadCombinationList;
  }

  /**
   * addLoadCombinationList.
   * 
   * @param loadCombination loading.
   */
  public void addLoadCombinationList(LoadCombination loadCombination) {
    this.loadCombinationList.add(loadCombination);
  }

  /**
   * getRestraintCombinationList.
   * 
   * @return values list.
   */
  public ArrayList<ValueCombination> getRestraintCombinationList() {
    return restraintCombinationList;
  }

  /**
   * setRestraintCombinationList.
   * 
   * @param restraintCombinationList list.
   */
  public void setRestraintCombinationList(ArrayList<ValueCombination> restraintCombinationList) {
    this.restraintCombinationList = restraintCombinationList;
  }

  /**
   * addRestraintCombinationList.
   * 
   * @param restraintCombination restraints.
   */
  public void addRestraintCombinationList(ValueCombination restraintCombination) {
    this.restraintCombinationList.add(restraintCombination);
  }

  /**
   * getFatherInfo.
   * 
   * @param localAssembler assembler.
   * @param fatherInfo info.
   * @return list.
   */
  public ArrayList<ArrayList<String>> getFatherInfo(Assembler localAssembler, ArrayList<ArrayList<String>> fatherInfo) {

    /*
     * ArrayList<String> elementsLocked = new ArrayList<String>(); for (int i =
     * 0; i < fatherInfo.size(); i++) {
     * elementsLocked.add(fatherInfo.get(i).get(0)); } //
     * ArrayList<ArrayList<String>> fatherInfo = new //
     * ArrayList<ArrayList<String>>(); for (int i = 0; i <
     * localAssembler.getModel().getNumberOfElements(); i++) { // setting the
     * local model name in a certain local element String localName =
     * localAssembler.getModel().getLabel(); ((GFemElement)
     * localAssembler.getModel().getElementsList().get(i)).setElementValues(
     * "LOCAL_NAME", localName); // getting the global element for a certain
     * local element String fatherElementLabel = ((GFemElement) ((GFemElement)
     * localAssembler.getModel().getElementsList().get(i)).getElementValues(
     * "GLOBAL_ELEMENT")).getLabel(); boolean createLine = true; if
     * (fatherInfo.size() != 0) { createLine = true; for (int j = 0; j <
     * fatherInfo.size(); j++) { // ! if (fatherInfo.get(j).get(0) ==
     * fatherElementLabel) { // verifica se � um dos elementos locked boolean
     * locked = false; for (int k = 0; k < elementsLocked.size(); k++) { if
     * (fatherElementLabel == elementsLocked.get(k)) { locked = true; } } // se
     * n�o for um dos elementos locked if (locked) {
     * fatherInfo.get(j).add(localAssembler.getModel().getElementsList().get(i).
     * getLabel()); } createLine = false; } } if (createLine) {
     * ArrayList<String> newLine = new ArrayList<String>();
     * newLine.add(fatherElementLabel);
     * newLine.add(localAssembler.getModel().getElementsList().get(i).getLabel()
     * ); fatherInfo.add(newLine); } } if (fatherInfo.size() == 0) {
     * ArrayList<String> newLine = new ArrayList<String>();
     * newLine.add(fatherElementLabel);
     * newLine.add(localAssembler.getModel().getElementsList().get(i).getLabel()
     * ); fatherInfo.add(newLine); } } return fatherInfo;
     */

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

  /**
   * getFatherInfo.
   * 
   * @return info.
   */
  @SuppressWarnings("unchecked")
  public ArrayList<ArrayList<String>> getFatherInfo() {

    /*
     * ArrayList<ArrayList<String>> fatherInfo = new
     * ArrayList<ArrayList<String>>(); ArrayList<ArrayList<Element>>
     * fatherInfoElm = new ArrayList<ArrayList<Element>>(); for (int i = 0; i <
     * this.localAssemblerList.size(); i++) { Assembler localAssembler =
     * this.localAssemblerList.get(i); ArrayList<String> elementsLocked = new
     * ArrayList<String>(); ArrayList<Integer> elementsLockedDiv = new
     * ArrayList<Integer>(); int contElm = 0; // after each local model the
     * elements locked are actualized for (int j = 0; j < fatherInfo.size();
     * j++) { elementsLocked.add(fatherInfo.get(j).get(0)); } for (int j =
     * elementsLockedDiv.size(); j < fatherInfo.size(); j++) {
     * elementsLockedDiv.add(fatherInfo.get(j).size() - 1); } for (int j = 0; j
     * < localAssembler.getModel().getNumberOfElements(); j++) { // setting the
     * local model name from the current element String localName =
     * localAssembler.getModel().getLabel(); ((GFemElement)
     * localAssembler.getModel().getElementsList().get(j)).setElementValues(
     * "LOCAL_NAME", localName); // getting the global element from the current
     * element Element fatherElement = ((GFemElement) ((GFemElement)
     * localAssembler.getModel().getElementsList().get(j)).getElementValues(
     * "GLOBAL_ELEMENT")); String fatherElementLabel = ((GFemElement)
     * ((GFemElement)
     * localAssembler.getModel().getElementsList().get(j)).getElementValues(
     * "GLOBAL_ELEMENT")).getLabel(); boolean createLine = true; if
     * (fatherInfo.size() != 0) { createLine = true; for (int k = 0; k <
     * fatherInfo.size(); k++) { // ! if (fatherInfo.get(k).get(0) ==
     * fatherElementLabel) { // verifica se � um dos elementos locked boolean
     * locked = false; for (int m = 0; m < elementsLocked.size(); m++) { if
     * (fatherElementLabel == elementsLocked.get(m)) { locked = true; int numDiv
     * = elementsLockedDiv.get(m); while (contElm < numDiv) { Element
     * mainElementTwin = fatherInfoElm.get(k).get(contElm + 1);
     * ((ArrayList<Element>)
     * mainElementTwin.getElementValues("LOCAL_TWINS")).add(localAssembler.
     * getModel().getElementsList().get(j)); contElm++; } if (contElm == numDiv)
     * { contElm = 0; } } } // se n�o for um dos elementos locked if (locked) {
     * fatherInfo.get(k).add(localAssembler.getModel().getElementsList().get(j).
     * getLabel());
     * fatherInfoElm.get(k).add(localAssembler.getModel().getElementsList().get(
     * j)); // Element mainElementTwin = // fatherInfoElm.get(k).get(contElm);
     * Element mainElementTwin =
     * localAssembler.getModel().getElementsList().get(j); if
     * (((ArrayList<Element>) mainElementTwin.getElementValues("LOCAL_TWINS"))
     * != null) { ((ArrayList<Element>)
     * mainElementTwin.getElementValues("LOCAL_TWINS")).add(localAssembler.
     * getModel().getElementsList().get(j)); } else { ArrayList<Element>
     * createMainTwin = new ArrayList<Element>();
     * createMainTwin.add(localAssembler.getModel().getElementsList().get(j));
     * localAssembler.getModel().getElementsList().get(j).setElementValues(
     * "LOCAL_TWINS", createMainTwin); } } createLine = false; } } if
     * (createLine) { ArrayList<String> newLine = new ArrayList<String>();
     * ArrayList<Element> newLineElm = new ArrayList<Element>();
     * newLine.add(fatherElementLabel); newLineElm.add(fatherElement);
     * newLine.add(localAssembler.getModel().getElementsList().get(j).getLabel()
     * ); newLineElm.add(localAssembler.getModel().getElementsList().get(j));
     * ArrayList<Element> createMainTwin = new ArrayList<Element>();
     * createMainTwin.add(localAssembler.getModel().getElementsList().get(j));
     * localAssembler.getModel().getElementsList().get(j).setElementValues(
     * "LOCAL_TWINS", createMainTwin); fatherInfo.add(newLine);
     * fatherInfoElm.add(newLineElm); } } if (fatherInfo.size() == 0) {
     * ArrayList<String> newLine = new ArrayList<String>(); ArrayList<Element>
     * newLineElm = new ArrayList<Element>(); newLine.add(fatherElementLabel);
     * newLineElm.add(fatherElement);
     * newLine.add(localAssembler.getModel().getElementsList().get(j).getLabel()
     * ); newLineElm.add(localAssembler.getModel().getElementsList().get(j));
     * ArrayList<Element> createMainTwin = new ArrayList<Element>();
     * createMainTwin.add(localAssembler.getModel().getElementsList().get(j));
     * localAssembler.getModel().getElementsList().get(j).setElementValues(
     * "LOCAL_TWINS", createMainTwin); fatherInfo.add(newLine);
     * fatherInfoElm.add(newLineElm); } } } return fatherInfo;
     */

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
    /*
     * // creating a GlobalLocalEnrichment object and setting on GlobalModel
     * EnrichmentType enrichGl = new GlobalLocalEnrichment();
     * enrichGl.setLabel("GlobalLocalEnrichment"); // EnrichmentType enrichGL =
     * new StableGlobalLocalEnrichment(); //
     * enrichGL.setLabel("StableGlobalLocalEnrichment"); //
     * ((StableGlobalLocalEnrichment)enrichGL).setModel((GFemModel) //
     * this.localAssembler.getModel()); ((GFemModel)
     * this.globalAssembler.getModel()).add(enrichGl); GFemElement e =
     * (GFemElement) globalAssembler.getModel().getElementsList().get(0);
     * IMatrix cN = e.getLocalCartesianNodalCoordsMatrix(); int problemDimension
     * = cN.getNumCol(); for (int k = 0; k <
     * this.globalAssembler.getModel().getNumberOfNodes(); k++) { for (int m =
     * 0; m < this.globalEnrichedNodes.size(); m++) { if
     * (this.globalAssembler.getModel().getNodesList().get(k).getLabel().equals(
     * this.globalEnrichedNodes.get(m))) { // add gl enrichment
     * ArrayList<EnrichmentType> enrichmentArray = ((ArrayList<EnrichmentType>)
     * this.globalAssembler.getModel().getNode(this.globalEnrichedNodes.get(m)).
     * getArrayNodeValues("ENRICHMENT_TYPE")); enrichmentArray.add(enrichGl);
     * Node currentNode =
     * this.getAssembler().getModel().getNode(this.globalEnrichedNodes.get(m));
     * // int problemDimension = //
     * this.globalAssembler.getModel().getNodesList().get(k).
     * getNumberOfDegreesOfFreedom(); if (problemDimension == 2) { if
     * (this.globalAssembler.getModel().getGlobalAnalysisModel() instanceof
     * GFemReissnerMindlinPlate) { ((PointValues)
     * currentNode.getNodeValues("DOF_LABELS")).addPointValue("gl1");
     * ((PointValues)
     * currentNode.getNodeValues("RESTRAINTS")).addPointValue(false);
     * ((PointValues)
     * currentNode.getNodeValues(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0
     * ); ((PointValues)
     * currentNode.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE)).
     * addPointValue(0.0); ((PointValues)
     * currentNode.getNodeValues("DOF_LABELS")).addPointValue("gl2");
     * ((PointValues)
     * currentNode.getNodeValues("RESTRAINTS")).addPointValue(false);
     * ((PointValues)
     * currentNode.getNodeValues(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0
     * ); ((PointValues)
     * currentNode.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE)).
     * addPointValue(0.0); ((PointValues)
     * currentNode.getNodeValues("DOF_LABELS")).addPointValue("gl3");
     * ((PointValues)
     * currentNode.getNodeValues("RESTRAINTS")).addPointValue(false);
     * ((PointValues)
     * currentNode.getNodeValues(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0
     * ); ((PointValues)
     * currentNode.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE)).
     * addPointValue(0.0); } else { // add new dofs // int numberOfFEMDofs = //
     * fatherElement.getIncidence().get(k).getNumberOfDegreesOfFreedom() // - //
     * fatherElement.getIncidence().get(k).getNumberOfEnrichedDOF();
     * ((PointValues)
     * currentNode.getNodeValues("DOF_LABELS")).addPointValue("gl1");
     * ((PointValues)
     * currentNode.getNodeValues("RESTRAINTS")).addPointValue(false);
     * ((PointValues)
     * currentNode.getNodeValues(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0
     * ); ((PointValues)
     * currentNode.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE)).
     * addPointValue(0.0); ((PointValues)
     * currentNode.getNodeValues("DOF_LABELS")).addPointValue("gl2");
     * ((PointValues)
     * currentNode.getNodeValues("RESTRAINTS")).addPointValue(false);
     * ((PointValues)
     * currentNode.getNodeValues(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0
     * ); ((PointValues)
     * currentNode.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE)).
     * addPointValue(0.0); } } else if (problemDimension == 3) { // add new dofs
     * // int numberOfFEMDofs = //
     * fatherElement.getIncidence().get(k).getNumberOfDegreesOfFreedom() // - //
     * fatherElement.getIncidence().get(k).getNumberOfEnrichedDOF();
     * ((PointValues)
     * currentNode.getNodeValues("DOF_LABELS")).addPointValue("gl1");
     * ((PointValues)
     * currentNode.getNodeValues("RESTRAINTS")).addPointValue(false);
     * ((PointValues)
     * currentNode.getNodeValues(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0
     * ); ((PointValues)
     * currentNode.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE)).
     * addPointValue(0.0); ((PointValues)
     * currentNode.getNodeValues("DOF_LABELS")).addPointValue("gl2");
     * ((PointValues)
     * currentNode.getNodeValues("RESTRAINTS")).addPointValue(false);
     * ((PointValues)
     * currentNode.getNodeValues(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0
     * ); ((PointValues)
     * currentNode.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE)).
     * addPointValue(0.0); ((PointValues)
     * currentNode.getNodeValues("DOF_LABELS")).addPointValue("gl3");
     * ((PointValues)
     * currentNode.getNodeValues("RESTRAINTS")).addPointValue(false);
     * ((PointValues)
     * currentNode.getNodeValues(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0
     * ); ((PointValues)
     * currentNode.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE)).
     * addPointValue(0.0); } // this.setNodeValues(DOF_LABELS, dofLabels); //
     * informing LocalEnricher // StringPointValues localEnricher = new //
     * StringPointValues(); //
     * localEnricher.addPointValue(this.localEnricherList.get(m)); //
     * currentNode.setNodeValues(currentNode.LOCAL_ENRICHER, // localEnricher);
     * StringPointValues localEnricher = ((StringPointValues)
     * currentNode.getNodeValues("LOCAL_ENRICHER"));
     * localEnricher.addPointValue(this.localEnricherList.get(m));
     * StringPointValues approach = ((StringPointValues)
     * currentNode.getNodeValues("APPROACH"));
     * approach.addPointValue(this.getApproach()); enrichmentArray =
     * ((ArrayList<EnrichmentType>)
     * this.globalAssembler.getModel().getNode(this.globalEnrichedNodes.get(m)).
     * getArrayNodeValues("ENRICHMENT_TYPE")); } } }
     */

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

          // Karla Doutorado

          StringPointValues approach = ((StringPointValues) currentNode.getNodeValues("APPROACH"));
          approach.addPointValue(this.getApproach());

          // Karla Doutorado

          enrichmentArray = ((ArrayList<EnrichmentType>) this.globalAssembler.getModel().getNode(this.globalEnrichedNodes.get(m)).getArrayNodeValues("ENRICHMENT_TYPE"));
        }
      }
    }
  }

  /**
   * Erase GFEM.
   */
  public void eraseGFemGlobalDofs() {
    /*
     * StringPointValues newDofLabel = new StringPointValues();
     * newDofLabel.addPointValue("dx"); newDofLabel.addPointValue("dy");
     * this.getAssembler().getModel().getNodesList().get(0).setNodeValues(Node.
     * DOF_LABELS, newDofLabel); BooleanPointValues newRestraints = new
     * BooleanPointValues(); newRestraints.addPointValue(false);
     * newRestraints.addPointValue(false);
     * this.getAssembler().getModel().getNodesList().get(0).setNodeValues(Node.
     * RESTRAINTS, newRestraints); ArrayList<EnrichmentType> newEnrichmentArray
     * = new ArrayList<EnrichmentType>();
     * this.getAssembler().getModel().getNodesList().get(0).setNodeValues(Node.
     * ENRICHMENT_TYPE, newEnrichmentArray); StringPointValues newDofLabel1 =
     * new StringPointValues(); newDofLabel1.addPointValue("dx");
     * newDofLabel1.addPointValue("dy");
     * this.getAssembler().getModel().getNodesList().get(1).setNodeValues(Node.
     * DOF_LABELS, newDofLabel1); BooleanPointValues newRestraints1 = new
     * BooleanPointValues(); newRestraints1.addPointValue(false);
     * newRestraints1.addPointValue(false);
     * this.getAssembler().getModel().getNodesList().get(1).setNodeValues(Node.
     * RESTRAINTS, newRestraints1); ArrayList<EnrichmentType>
     * newEnrichmentArray1 = new ArrayList<EnrichmentType>();
     * this.getAssembler().getModel().getNodesList().get(1).setNodeValues(Node.
     * ENRICHMENT_TYPE, newEnrichmentArray1); StringPointValues newDofLabel2 =
     * new StringPointValues(); newDofLabel2.addPointValue("dx");
     * newDofLabel2.addPointValue("dy");
     * this.getAssembler().getModel().getNodesList().get(2).setNodeValues(Node.
     * DOF_LABELS, newDofLabel2); BooleanPointValues newRestraints2 = new
     * BooleanPointValues(); newRestraints2.addPointValue(false);
     * newRestraints2.addPointValue(false);
     * this.getAssembler().getModel().getNodesList().get(2).setNodeValues(Node.
     * RESTRAINTS, newRestraints2); ArrayList<EnrichmentType>
     * newEnrichmentArray2 = new ArrayList<EnrichmentType>();
     * this.getAssembler().getModel().getNodesList().get(2).setNodeValues(Node.
     * ENRICHMENT_TYPE, newEnrichmentArray2); StringPointValues newDofLabel3 =
     * new StringPointValues(); newDofLabel3.addPointValue("dx");
     * newDofLabel3.addPointValue("dy");
     * this.getAssembler().getModel().getNodesList().get(3).setNodeValues(Node.
     * DOF_LABELS, newDofLabel3); BooleanPointValues newRestraints3 = new
     * BooleanPointValues(); newRestraints3.addPointValue(false);
     * newRestraints3.addPointValue(false);
     * this.getAssembler().getModel().getNodesList().get(3).setNodeValues(Node.
     * RESTRAINTS, newRestraints3); ArrayList<EnrichmentType>
     * newEnrichmentArray3 = new ArrayList<EnrichmentType>();
     * this.getAssembler().getModel().getNodesList().get(3).setNodeValues(Node.
     * ENRICHMENT_TYPE, newEnrichmentArray3); StringPointValues newDofLabel4 =
     * new StringPointValues(); newDofLabel4.addPointValue("dx");
     * newDofLabel4.addPointValue("dy");
     * this.getAssembler().getModel().getNodesList().get(4).setNodeValues(Node.
     * DOF_LABELS, newDofLabel4); BooleanPointValues newRestraints4 = new
     * BooleanPointValues(); newRestraints4.addPointValue(false);
     * newRestraints4.addPointValue(false);
     * this.getAssembler().getModel().getNodesList().get(4).setNodeValues(Node.
     * RESTRAINTS, newRestraints4); ArrayList<EnrichmentType>
     * newEnrichmentArray4 = new ArrayList<EnrichmentType>();
     * this.getAssembler().getModel().getNodesList().get(4).setNodeValues(Node.
     * ENRICHMENT_TYPE, newEnrichmentArray4); StringPointValues newDofLabel5 =
     * new StringPointValues(); newDofLabel5.addPointValue("dx");
     * newDofLabel5.addPointValue("dy");
     * this.getAssembler().getModel().getNodesList().get(5).setNodeValues(Node.
     * DOF_LABELS, newDofLabel5); BooleanPointValues newRestraints5 = new
     * BooleanPointValues(); newRestraints5.addPointValue(false);
     * newRestraints5.addPointValue(false);
     * this.getAssembler().getModel().getNodesList().get(5).setNodeValues(Node.
     * RESTRAINTS, newRestraints5); ArrayList<EnrichmentType>
     * newEnrichmentArray5 = new ArrayList<EnrichmentType>();
     * this.getAssembler().getModel().getNodesList().get(5).setNodeValues(Node.
     * ENRICHMENT_TYPE, newEnrichmentArray5); StringPointValues newDofLabel6 =
     * new StringPointValues(); newDofLabel6.addPointValue("dx");
     * newDofLabel6.addPointValue("dy");
     * this.getAssembler().getModel().getNodesList().get(6).setNodeValues(Node.
     * DOF_LABELS, newDofLabel6); BooleanPointValues newRestraints6 = new
     * BooleanPointValues(); newRestraints6.addPointValue(false);
     * newRestraints6.addPointValue(false);
     * this.getAssembler().getModel().getNodesList().get(6).setNodeValues(Node.
     * RESTRAINTS, newRestraints6); ArrayList<EnrichmentType>
     * newEnrichmentArray6 = new ArrayList<EnrichmentType>();
     * this.getAssembler().getModel().getNodesList().get(6).setNodeValues(Node.
     * ENRICHMENT_TYPE, newEnrichmentArray6); StringPointValues newDofLabel7 =
     * new StringPointValues(); newDofLabel7.addPointValue("dx");
     * newDofLabel7.addPointValue("dy");
     * this.getAssembler().getModel().getNodesList().get(7).setNodeValues(Node.
     * DOF_LABELS, newDofLabel7); BooleanPointValues newRestraints7 = new
     * BooleanPointValues(); newRestraints7.addPointValue(false);
     * newRestraints7.addPointValue(false);
     * this.getAssembler().getModel().getNodesList().get(7).setNodeValues(Node.
     * RESTRAINTS, newRestraints7); ArrayList<EnrichmentType>
     * newEnrichmentArray7 = new ArrayList<EnrichmentType>();
     * this.getAssembler().getModel().getNodesList().get(7).setNodeValues(Node.
     * ENRICHMENT_TYPE, newEnrichmentArray7); StringPointValues newDofLabel8 =
     * new StringPointValues(); newDofLabel8.addPointValue("dx");
     * newDofLabel8.addPointValue("dy");
     * this.getAssembler().getModel().getNodesList().get(8).setNodeValues(Node.
     * DOF_LABELS, newDofLabel8); BooleanPointValues newRestraints8 = new
     * BooleanPointValues(); newRestraints8.addPointValue(false);
     * newRestraints8.addPointValue(false);
     * this.getAssembler().getModel().getNodesList().get(8).setNodeValues(Node.
     * RESTRAINTS, newRestraints8); ArrayList<EnrichmentType>
     * newEnrichmentArray8 = new ArrayList<EnrichmentType>();
     * this.getAssembler().getModel().getNodesList().get(8).setNodeValues(Node.
     * ENRICHMENT_TYPE, newEnrichmentArray8); StringPointValues newDofLabel9 =
     * new StringPointValues(); newDofLabel9.addPointValue("dx");
     * newDofLabel9.addPointValue("dy");
     * this.getAssembler().getModel().getNodesList().get(9).setNodeValues(Node.
     * DOF_LABELS, newDofLabel9); BooleanPointValues newRestraints9 = new
     * BooleanPointValues(); newRestraints9.addPointValue(false);
     * newRestraints9.addPointValue(false);
     * this.getAssembler().getModel().getNodesList().get(9).setNodeValues(Node.
     * RESTRAINTS, newRestraints9); ArrayList<EnrichmentType>
     * newEnrichmentArray9 = new ArrayList<EnrichmentType>();
     * this.getAssembler().getModel().getNodesList().get(9).setNodeValues(Node.
     * ENRICHMENT_TYPE, newEnrichmentArray9); StringPointValues newDofLabel10 =
     * new StringPointValues(); newDofLabel10.addPointValue("dx");
     * newDofLabel10.addPointValue("dy");
     * this.getAssembler().getModel().getNodesList().get(10).setNodeValues(Node.
     * DOF_LABELS, newDofLabel10); BooleanPointValues newRestraints10 = new
     * BooleanPointValues(); newRestraints10.addPointValue(false);
     * newRestraints10.addPointValue(false);
     * this.getAssembler().getModel().getNodesList().get(10).setNodeValues(Node.
     * RESTRAINTS, newRestraints10); ArrayList<EnrichmentType>
     * newEnrichmentArray10 = new ArrayList<EnrichmentType>();
     * this.getAssembler().getModel().getNodesList().get(10).setNodeValues(Node.
     * ENRICHMENT_TYPE, newEnrichmentArray10); StringPointValues newDofLabel11 =
     * new StringPointValues(); newDofLabel11.addPointValue("dx");
     * newDofLabel11.addPointValue("dy");
     * this.getAssembler().getModel().getNodesList().get(11).setNodeValues(Node.
     * DOF_LABELS, newDofLabel8); BooleanPointValues newRestraints11 = new
     * BooleanPointValues(); newRestraints11.addPointValue(false);
     * newRestraints11.addPointValue(false);
     * this.getAssembler().getModel().getNodesList().get(11).setNodeValues(Node.
     * RESTRAINTS, newRestraints11); ArrayList<EnrichmentType>
     * newEnrichmentArray11 = new ArrayList<EnrichmentType>();
     * this.getAssembler().getModel().getNodesList().get(11).setNodeValues(Node.
     * ENRICHMENT_TYPE, newEnrichmentArray11); StringPointValues newDofLabel12 =
     * new StringPointValues(); newDofLabel12.addPointValue("dx");
     * newDofLabel12.addPointValue("dy");
     * this.getAssembler().getModel().getNodesList().get(12).setNodeValues(Node.
     * DOF_LABELS, newDofLabel12); BooleanPointValues newRestraints12 = new
     * BooleanPointValues(); newRestraints12.addPointValue(false);
     * newRestraints12.addPointValue(false);
     * this.getAssembler().getModel().getNodesList().get(12).setNodeValues(Node.
     * RESTRAINTS, newRestraints12); ArrayList<EnrichmentType>
     * newEnrichmentArray12 = new ArrayList<EnrichmentType>();
     * this.getAssembler().getModel().getNodesList().get(12).setNodeValues(Node.
     * ENRICHMENT_TYPE, newEnrichmentArray12); StringPointValues newDofLabel13 =
     * new StringPointValues(); newDofLabel13.addPointValue("dx");
     * newDofLabel13.addPointValue("dy");
     * this.getAssembler().getModel().getNodesList().get(13).setNodeValues(Node.
     * DOF_LABELS, newDofLabel13); BooleanPointValues newRestraints13 = new
     * BooleanPointValues(); newRestraints13.addPointValue(false);
     * newRestraints13.addPointValue(false);
     * this.getAssembler().getModel().getNodesList().get(13).setNodeValues(Node.
     * RESTRAINTS, newRestraints13); ArrayList<EnrichmentType>
     * newEnrichmentArray13 = new ArrayList<EnrichmentType>();
     * this.getAssembler().getModel().getNodesList().get(13).setNodeValues(Node.
     * ENRICHMENT_TYPE, newEnrichmentArray13); StringPointValues newDofLabel14 =
     * new StringPointValues(); newDofLabel14.addPointValue("dx");
     * newDofLabel14.addPointValue("dy");
     * this.getAssembler().getModel().getNodesList().get(14).setNodeValues(Node.
     * DOF_LABELS, newDofLabel14); BooleanPointValues newRestraints14 = new
     * BooleanPointValues(); newRestraints14.addPointValue(false);
     * newRestraints14.addPointValue(false);
     * this.getAssembler().getModel().getNodesList().get(14).setNodeValues(Node.
     * RESTRAINTS, newRestraints14); ArrayList<EnrichmentType>
     * newEnrichmentArray14 = new ArrayList<EnrichmentType>();
     * this.getAssembler().getModel().getNodesList().get(14).setNodeValues(Node.
     * ENRICHMENT_TYPE, newEnrichmentArray14); StringPointValues newDofLabel15 =
     * new StringPointValues(); newDofLabel15.addPointValue("dx");
     * newDofLabel15.addPointValue("dy");
     * this.getAssembler().getModel().getNodesList().get(15).setNodeValues(Node.
     * DOF_LABELS, newDofLabel15); BooleanPointValues newRestraints15 = new
     * BooleanPointValues(); newRestraints15.addPointValue(false);
     * newRestraints15.addPointValue(false);
     * this.getAssembler().getModel().getNodesList().get(15).setNodeValues(Node.
     * RESTRAINTS, newRestraints15); ArrayList<EnrichmentType>
     * newEnrichmentArray15 = new ArrayList<EnrichmentType>();
     * this.getAssembler().getModel().getNodesList().get(15).setNodeValues(Node.
     * ENRICHMENT_TYPE, newEnrichmentArray15); StringPointValues newDofLabel16 =
     * new StringPointValues(); newDofLabel16.addPointValue("dx");
     * newDofLabel16.addPointValue("dy");
     * this.getAssembler().getModel().getNodesList().get(16).setNodeValues(Node.
     * DOF_LABELS, newDofLabel16); BooleanPointValues newRestraints16 = new
     * BooleanPointValues(); newRestraints16.addPointValue(false);
     * newRestraints16.addPointValue(false);
     * this.getAssembler().getModel().getNodesList().get(16).setNodeValues(Node.
     * RESTRAINTS, newRestraints16); ArrayList<EnrichmentType>
     * newEnrichmentArray16 = new ArrayList<EnrichmentType>();
     * this.getAssembler().getModel().getNodesList().get(16).setNodeValues(Node.
     * ENRICHMENT_TYPE, newEnrichmentArray16); StringPointValues newDofLabel17 =
     * new StringPointValues(); newDofLabel17.addPointValue("dx");
     * newDofLabel17.addPointValue("dy");
     * this.getAssembler().getModel().getNodesList().get(17).setNodeValues(Node.
     * DOF_LABELS, newDofLabel17); BooleanPointValues newRestraints17 = new
     * BooleanPointValues(); newRestraints17.addPointValue(false);
     * newRestraints17.addPointValue(false);
     * this.getAssembler().getModel().getNodesList().get(17).setNodeValues(Node.
     * RESTRAINTS, newRestraints17); ArrayList<EnrichmentType>
     * newEnrichmentArray17 = new ArrayList<EnrichmentType>();
     * this.getAssembler().getModel().getNodesList().get(17).setNodeValues(Node.
     * ENRICHMENT_TYPE, newEnrichmentArray17); StringPointValues newDofLabel18 =
     * new StringPointValues(); newDofLabel18.addPointValue("dx");
     * newDofLabel18.addPointValue("dy");
     * this.getAssembler().getModel().getNodesList().get(18).setNodeValues(Node.
     * DOF_LABELS, newDofLabel18); BooleanPointValues newRestraints18 = new
     * BooleanPointValues(); newRestraints18.addPointValue(false);
     * newRestraints18.addPointValue(false);
     * this.getAssembler().getModel().getNodesList().get(18).setNodeValues(Node.
     * RESTRAINTS, newRestraints18); ArrayList<EnrichmentType>
     * newEnrichmentArray18 = new ArrayList<EnrichmentType>();
     * this.getAssembler().getModel().getNodesList().get(18).setNodeValues(Node.
     * ENRICHMENT_TYPE, newEnrichmentArray18); StringPointValues newDofLabel19 =
     * new StringPointValues(); newDofLabel19.addPointValue("dx");
     * newDofLabel19.addPointValue("dy");
     * this.getAssembler().getModel().getNodesList().get(19).setNodeValues(Node.
     * DOF_LABELS, newDofLabel19); BooleanPointValues newRestraints19 = new
     * BooleanPointValues(); newRestraints19.addPointValue(false);
     * newRestraints19.addPointValue(false);
     * this.getAssembler().getModel().getNodesList().get(19).setNodeValues(Node.
     * RESTRAINTS, newRestraints19); ArrayList<EnrichmentType>
     * newEnrichmentArray19 = new ArrayList<EnrichmentType>();
     * this.getAssembler().getModel().getNodesList().get(19).setNodeValues(Node.
     * ENRICHMENT_TYPE, newEnrichmentArray19); StringPointValues newDofLabel20 =
     * new StringPointValues(); newDofLabel20.addPointValue("dx");
     * newDofLabel20.addPointValue("dy");
     * this.getAssembler().getModel().getNodesList().get(20).setNodeValues(Node.
     * DOF_LABELS, newDofLabel20); BooleanPointValues newRestraints20 = new
     * BooleanPointValues(); newRestraints20.addPointValue(false);
     * newRestraints20.addPointValue(false);
     * this.getAssembler().getModel().getNodesList().get(20).setNodeValues(Node.
     * RESTRAINTS, newRestraints20); ArrayList<EnrichmentType>
     * newEnrichmentArray20 = new ArrayList<EnrichmentType>();
     * this.getAssembler().getModel().getNodesList().get(20).setNodeValues(Node.
     * ENRICHMENT_TYPE, newEnrichmentArray20); StringPointValues newDofLabel21 =
     * new StringPointValues(); newDofLabel21.addPointValue("dx");
     * newDofLabel21.addPointValue("dy");
     * this.getAssembler().getModel().getNodesList().get(21).setNodeValues(Node.
     * DOF_LABELS, newDofLabel21); BooleanPointValues newRestraints21 = new
     * BooleanPointValues(); newRestraints21.addPointValue(false);
     * newRestraints21.addPointValue(false);
     * this.getAssembler().getModel().getNodesList().get(21).setNodeValues(Node.
     * RESTRAINTS, newRestraints21); ArrayList<EnrichmentType>
     * newEnrichmentArray21 = new ArrayList<EnrichmentType>();
     * this.getAssembler().getModel().getNodesList().get(21).setNodeValues(Node.
     * ENRICHMENT_TYPE, newEnrichmentArray21); StringPointValues newDofLabel22 =
     * new StringPointValues(); newDofLabel22.addPointValue("dx");
     * newDofLabel22.addPointValue("dy");
     * this.getAssembler().getModel().getNodesList().get(22).setNodeValues(Node.
     * DOF_LABELS, newDofLabel22); BooleanPointValues newRestraints22 = new
     * BooleanPointValues(); newRestraints22.addPointValue(false);
     * newRestraints22.addPointValue(false);
     * this.getAssembler().getModel().getNodesList().get(22).setNodeValues(Node.
     * RESTRAINTS, newRestraints22); ArrayList<EnrichmentType>
     * newEnrichmentArray22 = new ArrayList<EnrichmentType>();
     * this.getAssembler().getModel().getNodesList().get(22).setNodeValues(Node.
     * ENRICHMENT_TYPE, newEnrichmentArray22); StringPointValues newDofLabel23 =
     * new StringPointValues(); newDofLabel23.addPointValue("dx");
     * newDofLabel23.addPointValue("dy");
     * this.getAssembler().getModel().getNodesList().get(23).setNodeValues(Node.
     * DOF_LABELS, newDofLabel23); BooleanPointValues newRestraints23 = new
     * BooleanPointValues(); newRestraints23.addPointValue(false);
     * newRestraints23.addPointValue(false);
     * this.getAssembler().getModel().getNodesList().get(23).setNodeValues(Node.
     * RESTRAINTS, newRestraints23); ArrayList<EnrichmentType>
     * newEnrichmentArray23 = new ArrayList<EnrichmentType>();
     * this.getAssembler().getModel().getNodesList().get(23).setNodeValues(Node.
     * ENRICHMENT_TYPE, newEnrichmentArray23); StringPointValues newDofLabel24 =
     * new StringPointValues(); newDofLabel24.addPointValue("dx");
     * newDofLabel24.addPointValue("dy");
     * this.getAssembler().getModel().getNodesList().get(24).setNodeValues(Node.
     * DOF_LABELS, newDofLabel24); BooleanPointValues newRestraints24 = new
     * BooleanPointValues(); newRestraints24.addPointValue(false);
     * newRestraints24.addPointValue(false);
     * this.getAssembler().getModel().getNodesList().get(24).setNodeValues(Node.
     * RESTRAINTS, newRestraints24); ArrayList<EnrichmentType>
     * newEnrichmentArray24 = new ArrayList<EnrichmentType>();
     * this.getAssembler().getModel().getNodesList().get(24).setNodeValues(Node.
     * ENRICHMENT_TYPE, newEnrichmentArray24); StringPointValues newDofLabel25 =
     * new StringPointValues(); newDofLabel25.addPointValue("dx");
     * newDofLabel25.addPointValue("dy");
     * this.getAssembler().getModel().getNodesList().get(25).setNodeValues(Node.
     * DOF_LABELS, newDofLabel25); BooleanPointValues newRestraints25 = new
     * BooleanPointValues(); newRestraints25.addPointValue(false);
     * newRestraints25.addPointValue(false);
     * this.getAssembler().getModel().getNodesList().get(25).setNodeValues(Node.
     * RESTRAINTS, newRestraints25); ArrayList<EnrichmentType>
     * newEnrichmentArray25 = new ArrayList<EnrichmentType>();
     * this.getAssembler().getModel().getNodesList().get(25).setNodeValues(Node.
     * ENRICHMENT_TYPE, newEnrichmentArray25); StringPointValues newDofLabel26 =
     * new StringPointValues(); newDofLabel26.addPointValue("dx");
     * newDofLabel26.addPointValue("dy");
     * this.getAssembler().getModel().getNodesList().get(26).setNodeValues(Node.
     * DOF_LABELS, newDofLabel26); BooleanPointValues newRestraints26 = new
     * BooleanPointValues(); newRestraints26.addPointValue(false);
     * newRestraints26.addPointValue(false);
     * this.getAssembler().getModel().getNodesList().get(26).setNodeValues(Node.
     * RESTRAINTS, newRestraints26); ArrayList<EnrichmentType>
     * newEnrichmentArray26 = new ArrayList<EnrichmentType>();
     * this.getAssembler().getModel().getNodesList().get(26).setNodeValues(Node.
     * ENRICHMENT_TYPE, newEnrichmentArray26); StringPointValues newDofLabel27 =
     * new StringPointValues(); newDofLabel27.addPointValue("dx");
     * newDofLabel27.addPointValue("dy");
     * this.getAssembler().getModel().getNodesList().get(27).setNodeValues(Node.
     * DOF_LABELS, newDofLabel27); BooleanPointValues newRestraints27 = new
     * BooleanPointValues(); newRestraints27.addPointValue(false);
     * newRestraints27.addPointValue(false);
     * this.getAssembler().getModel().getNodesList().get(27).setNodeValues(Node.
     * RESTRAINTS, newRestraints27); ArrayList<EnrichmentType>
     * newEnrichmentArray27 = new ArrayList<EnrichmentType>();
     * this.getAssembler().getModel().getNodesList().get(27).setNodeValues(Node.
     * ENRICHMENT_TYPE, newEnrichmentArray27); StringPointValues newDofLabel28 =
     * new StringPointValues(); newDofLabel28.addPointValue("dx");
     * newDofLabel28.addPointValue("dy");
     * this.getAssembler().getModel().getNodesList().get(28).setNodeValues(Node.
     * DOF_LABELS, newDofLabel28); BooleanPointValues newRestraints28 = new
     * BooleanPointValues(); newRestraints28.addPointValue(false);
     * newRestraints28.addPointValue(false);
     * this.getAssembler().getModel().getNodesList().get(28).setNodeValues(Node.
     * RESTRAINTS, newRestraints28); ArrayList<EnrichmentType>
     * newEnrichmentArray28 = new ArrayList<EnrichmentType>();
     * this.getAssembler().getModel().getNodesList().get(28).setNodeValues(Node.
     * ENRICHMENT_TYPE, newEnrichmentArray28); StringPointValues newDofLabel29 =
     * new StringPointValues(); newDofLabel29.addPointValue("dx");
     * newDofLabel29.addPointValue("dy");
     * this.getAssembler().getModel().getNodesList().get(29).setNodeValues(Node.
     * DOF_LABELS, newDofLabel29); BooleanPointValues newRestraints29 = new
     * BooleanPointValues(); newRestraints29.addPointValue(false);
     * newRestraints29.addPointValue(false);
     * this.getAssembler().getModel().getNodesList().get(29).setNodeValues(Node.
     * RESTRAINTS, newRestraints29); ArrayList<EnrichmentType>
     * newEnrichmentArray29 = new ArrayList<EnrichmentType>();
     * this.getAssembler().getModel().getNodesList().get(29).setNodeValues(Node.
     * ENRICHMENT_TYPE, newEnrichmentArray29); StringPointValues newDofLabel30 =
     * new StringPointValues(); newDofLabel30.addPointValue("dx");
     * newDofLabel30.addPointValue("dy");
     * this.getAssembler().getModel().getNodesList().get(30).setNodeValues(Node.
     * DOF_LABELS, newDofLabel30); BooleanPointValues newRestraints30 = new
     * BooleanPointValues(); newRestraints30.addPointValue(false);
     * newRestraints30.addPointValue(false);
     * this.getAssembler().getModel().getNodesList().get(30).setNodeValues(Node.
     * RESTRAINTS, newRestraints30); ArrayList<EnrichmentType>
     * newEnrichmentArray30 = new ArrayList<EnrichmentType>();
     * this.getAssembler().getModel().getNodesList().get(30).setNodeValues(Node.
     * ENRICHMENT_TYPE, newEnrichmentArray30); StringPointValues newDofLabel31 =
     * new StringPointValues(); newDofLabel31.addPointValue("dx");
     * newDofLabel31.addPointValue("dy");
     * this.getAssembler().getModel().getNodesList().get(31).setNodeValues(Node.
     * DOF_LABELS, newDofLabel31); BooleanPointValues newRestraints31 = new
     * BooleanPointValues(); newRestraints31.addPointValue(false);
     * newRestraints31.addPointValue(false);
     * this.getAssembler().getModel().getNodesList().get(31).setNodeValues(Node.
     * RESTRAINTS, newRestraints31); ArrayList<EnrichmentType>
     * newEnrichmentArray31 = new ArrayList<EnrichmentType>();
     * this.getAssembler().getModel().getNodesList().get(31).setNodeValues(Node.
     * ENRICHMENT_TYPE, newEnrichmentArray31); StringPointValues newDofLabel32 =
     * new StringPointValues(); newDofLabel32.addPointValue("dx");
     * newDofLabel32.addPointValue("dy");
     * this.getAssembler().getModel().getNodesList().get(32).setNodeValues(Node.
     * DOF_LABELS, newDofLabel32); BooleanPointValues newRestraints32 = new
     * BooleanPointValues(); newRestraints32.addPointValue(false);
     * newRestraints32.addPointValue(false);
     * this.getAssembler().getModel().getNodesList().get(32).setNodeValues(Node.
     * RESTRAINTS, newRestraints32); ArrayList<EnrichmentType>
     * newEnrichmentArray32 = new ArrayList<EnrichmentType>();
     * this.getAssembler().getModel().getNodesList().get(32).setNodeValues(Node.
     * ENRICHMENT_TYPE, newEnrichmentArray32); StringPointValues newDofLabel33 =
     * new StringPointValues(); newDofLabel33.addPointValue("dx");
     * newDofLabel33.addPointValue("dy");
     * this.getAssembler().getModel().getNodesList().get(33).setNodeValues(Node.
     * DOF_LABELS, newDofLabel33); BooleanPointValues newRestraints33 = new
     * BooleanPointValues(); newRestraints33.addPointValue(false);
     * newRestraints33.addPointValue(false);
     * this.getAssembler().getModel().getNodesList().get(33).setNodeValues(Node.
     * RESTRAINTS, newRestraints33); ArrayList<EnrichmentType>
     * newEnrichmentArray33 = new ArrayList<EnrichmentType>();
     * this.getAssembler().getModel().getNodesList().get(33).setNodeValues(Node.
     * ENRICHMENT_TYPE, newEnrichmentArray33); StringPointValues newDofLabel34 =
     * new StringPointValues(); newDofLabel34.addPointValue("dx");
     * newDofLabel34.addPointValue("dy");
     * this.getAssembler().getModel().getNodesList().get(34).setNodeValues(Node.
     * DOF_LABELS, newDofLabel34); BooleanPointValues newRestraints34 = new
     * BooleanPointValues(); newRestraints34.addPointValue(false);
     * newRestraints34.addPointValue(false);
     * this.getAssembler().getModel().getNodesList().get(34).setNodeValues(Node.
     * RESTRAINTS, newRestraints34); ArrayList<EnrichmentType>
     * newEnrichmentArray34 = new ArrayList<EnrichmentType>();
     * this.getAssembler().getModel().getNodesList().get(34).setNodeValues(Node.
     * ENRICHMENT_TYPE, newEnrichmentArray34); StringPointValues newDofLabel35 =
     * new StringPointValues(); newDofLabel35.addPointValue("dx");
     * newDofLabel35.addPointValue("dy");
     * this.getAssembler().getModel().getNodesList().get(35).setNodeValues(Node.
     * DOF_LABELS, newDofLabel35); BooleanPointValues newRestraints35 = new
     * BooleanPointValues(); newRestraints35.addPointValue(false);
     * newRestraints35.addPointValue(false);
     * this.getAssembler().getModel().getNodesList().get(35).setNodeValues(Node.
     * RESTRAINTS, newRestraints35); ArrayList<EnrichmentType>
     * newEnrichmentArray35 = new ArrayList<EnrichmentType>();
     * this.getAssembler().getModel().getNodesList().get(35).setNodeValues(Node.
     * ENRICHMENT_TYPE, newEnrichmentArray35); StringPointValues newDofLabel36 =
     * new StringPointValues(); newDofLabel36.addPointValue("dx");
     * newDofLabel36.addPointValue("dy");
     * this.getAssembler().getModel().getNodesList().get(36).setNodeValues(Node.
     * DOF_LABELS, newDofLabel36); BooleanPointValues newRestraints36 = new
     * BooleanPointValues(); newRestraints36.addPointValue(false);
     * newRestraints36.addPointValue(false);
     * this.getAssembler().getModel().getNodesList().get(36).setNodeValues(Node.
     * RESTRAINTS, newRestraints36); ArrayList<EnrichmentType>
     * newEnrichmentArray36 = new ArrayList<EnrichmentType>();
     * this.getAssembler().getModel().getNodesList().get(36).setNodeValues(Node.
     * ENRICHMENT_TYPE, newEnrichmentArray36); StringPointValues newDofLabel37 =
     * new StringPointValues(); newDofLabel37.addPointValue("dx");
     * newDofLabel37.addPointValue("dy");
     * this.getAssembler().getModel().getNodesList().get(37).setNodeValues(Node.
     * DOF_LABELS, newDofLabel37); BooleanPointValues newRestraints37 = new
     * BooleanPointValues(); newRestraints37.addPointValue(false);
     * newRestraints37.addPointValue(false);
     * this.getAssembler().getModel().getNodesList().get(37).setNodeValues(Node.
     * RESTRAINTS, newRestraints37); ArrayList<EnrichmentType>
     * newEnrichmentArray37 = new ArrayList<EnrichmentType>();
     * this.getAssembler().getModel().getNodesList().get(37).setNodeValues(Node.
     * ENRICHMENT_TYPE, newEnrichmentArray37); StringPointValues newDofLabel38 =
     * new StringPointValues(); newDofLabel38.addPointValue("dx");
     * newDofLabel38.addPointValue("dy");
     * this.getAssembler().getModel().getNodesList().get(38).setNodeValues(Node.
     * DOF_LABELS, newDofLabel38); BooleanPointValues newRestraints38 = new
     * BooleanPointValues(); newRestraints38.addPointValue(false);
     * newRestraints38.addPointValue(false);
     * this.getAssembler().getModel().getNodesList().get(38).setNodeValues(Node.
     * RESTRAINTS, newRestraints38); ArrayList<EnrichmentType>
     * newEnrichmentArray38 = new ArrayList<EnrichmentType>();
     * this.getAssembler().getModel().getNodesList().get(38).setNodeValues(Node.
     * ENRICHMENT_TYPE, newEnrichmentArray38); StringPointValues newDofLabel39 =
     * new StringPointValues(); newDofLabel39.addPointValue("dx");
     * newDofLabel39.addPointValue("dy");
     * this.getAssembler().getModel().getNodesList().get(39).setNodeValues(Node.
     * DOF_LABELS, newDofLabel39); BooleanPointValues newRestraints39 = new
     * BooleanPointValues(); newRestraints39.addPointValue(false);
     * newRestraints39.addPointValue(false);
     * this.getAssembler().getModel().getNodesList().get(39).setNodeValues(Node.
     * RESTRAINTS, newRestraints39); ArrayList<EnrichmentType>
     * newEnrichmentArray39 = new ArrayList<EnrichmentType>();
     * this.getAssembler().getModel().getNodesList().get(39).setNodeValues(Node.
     * ENRICHMENT_TYPE, newEnrichmentArray39); StringPointValues newDofLabel40 =
     * new StringPointValues(); newDofLabel40.addPointValue("dx");
     * newDofLabel40.addPointValue("dy");
     * this.getAssembler().getModel().getNodesList().get(40).setNodeValues(Node.
     * DOF_LABELS, newDofLabel40); BooleanPointValues newRestraints40 = new
     * BooleanPointValues(); newRestraints40.addPointValue(false);
     * newRestraints40.addPointValue(false);
     * this.getAssembler().getModel().getNodesList().get(40).setNodeValues(Node.
     * RESTRAINTS, newRestraints40); ArrayList<EnrichmentType>
     * newEnrichmentArray40 = new ArrayList<EnrichmentType>();
     * this.getAssembler().getModel().getNodesList().get(40).setNodeValues(Node.
     * ENRICHMENT_TYPE, newEnrichmentArray40); StringPointValues newDofLabel41 =
     * new StringPointValues(); newDofLabel41.addPointValue("dx");
     * newDofLabel41.addPointValue("dy");
     * this.getAssembler().getModel().getNodesList().get(41).setNodeValues(Node.
     * DOF_LABELS, newDofLabel41); BooleanPointValues newRestraints41 = new
     * BooleanPointValues(); newRestraints41.addPointValue(false);
     * newRestraints41.addPointValue(false);
     * this.getAssembler().getModel().getNodesList().get(41).setNodeValues(Node.
     * RESTRAINTS, newRestraints41); ArrayList<EnrichmentType>
     * newEnrichmentArray41 = new ArrayList<EnrichmentType>();
     * this.getAssembler().getModel().getNodesList().get(41).setNodeValues(Node.
     * ENRICHMENT_TYPE, newEnrichmentArray41); StringPointValues newDofLabel42 =
     * new StringPointValues(); newDofLabel42.addPointValue("dx");
     * newDofLabel42.addPointValue("dy");
     * this.getAssembler().getModel().getNodesList().get(42).setNodeValues(Node.
     * DOF_LABELS, newDofLabel42); BooleanPointValues newRestraints42 = new
     * BooleanPointValues(); newRestraints42.addPointValue(false);
     * newRestraints42.addPointValue(false);
     * this.getAssembler().getModel().getNodesList().get(42).setNodeValues(Node.
     * RESTRAINTS, newRestraints42); ArrayList<EnrichmentType>
     * newEnrichmentArray42 = new ArrayList<EnrichmentType>();
     * this.getAssembler().getModel().getNodesList().get(42).setNodeValues(Node.
     * ENRICHMENT_TYPE, newEnrichmentArray42); StringPointValues newDofLabel43 =
     * new StringPointValues(); newDofLabel43.addPointValue("dx");
     * newDofLabel43.addPointValue("dy");
     * this.getAssembler().getModel().getNodesList().get(43).setNodeValues(Node.
     * DOF_LABELS, newDofLabel43); BooleanPointValues newRestraints43 = new
     * BooleanPointValues(); newRestraints43.addPointValue(false);
     * newRestraints43.addPointValue(false);
     * this.getAssembler().getModel().getNodesList().get(43).setNodeValues(Node.
     * RESTRAINTS, newRestraints43); ArrayList<EnrichmentType>
     * newEnrichmentArray43 = new ArrayList<EnrichmentType>();
     * this.getAssembler().getModel().getNodesList().get(43).setNodeValues(Node.
     * ENRICHMENT_TYPE, newEnrichmentArray43); StringPointValues newDofLabel44 =
     * new StringPointValues(); newDofLabel44.addPointValue("dx");
     * newDofLabel44.addPointValue("dy");
     * this.getAssembler().getModel().getNodesList().get(44).setNodeValues(Node.
     * DOF_LABELS, newDofLabel44); BooleanPointValues newRestraints44 = new
     * BooleanPointValues(); newRestraints44.addPointValue(false);
     * newRestraints44.addPointValue(false);
     * this.getAssembler().getModel().getNodesList().get(44).setNodeValues(Node.
     * RESTRAINTS, newRestraints44); ArrayList<EnrichmentType>
     * newEnrichmentArray44 = new ArrayList<EnrichmentType>();
     * this.getAssembler().getModel().getNodesList().get(44).setNodeValues(Node.
     * ENRICHMENT_TYPE, newEnrichmentArray44); StringPointValues newDofLabel45 =
     * new StringPointValues(); newDofLabel45.addPointValue("dx");
     * newDofLabel45.addPointValue("dy");
     * this.getAssembler().getModel().getNodesList().get(45).setNodeValues(Node.
     * DOF_LABELS, newDofLabel45); BooleanPointValues newRestraints45 = new
     * BooleanPointValues(); newRestraints45.addPointValue(false);
     * newRestraints45.addPointValue(false);
     * this.getAssembler().getModel().getNodesList().get(45).setNodeValues(Node.
     * RESTRAINTS, newRestraints45); ArrayList<EnrichmentType>
     * newEnrichmentArray45 = new ArrayList<EnrichmentType>();
     * this.getAssembler().getModel().getNodesList().get(45).setNodeValues(Node.
     * ENRICHMENT_TYPE, newEnrichmentArray45); StringPointValues newDofLabel46 =
     * new StringPointValues(); newDofLabel46.addPointValue("dx");
     * newDofLabel46.addPointValue("dy");
     * this.getAssembler().getModel().getNodesList().get(46).setNodeValues(Node.
     * DOF_LABELS, newDofLabel46); BooleanPointValues newRestraints46 = new
     * BooleanPointValues(); newRestraints46.addPointValue(false);
     * newRestraints46.addPointValue(false);
     * this.getAssembler().getModel().getNodesList().get(46).setNodeValues(Node.
     * RESTRAINTS, newRestraints46); ArrayList<EnrichmentType>
     * newEnrichmentArray46 = new ArrayList<EnrichmentType>();
     * this.getAssembler().getModel().getNodesList().get(46).setNodeValues(Node.
     * ENRICHMENT_TYPE, newEnrichmentArray46); StringPointValues newDofLabel47 =
     * new StringPointValues(); newDofLabel47.addPointValue("dx");
     * newDofLabel47.addPointValue("dy");
     * this.getAssembler().getModel().getNodesList().get(47).setNodeValues(Node.
     * DOF_LABELS, newDofLabel47); BooleanPointValues newRestraints47 = new
     * BooleanPointValues(); newRestraints47.addPointValue(false);
     * newRestraints47.addPointValue(false);
     * this.getAssembler().getModel().getNodesList().get(47).setNodeValues(Node.
     * RESTRAINTS, newRestraints47); ArrayList<EnrichmentType>
     * newEnrichmentArray47 = new ArrayList<EnrichmentType>();
     * this.getAssembler().getModel().getNodesList().get(47).setNodeValues(Node.
     * ENRICHMENT_TYPE, newEnrichmentArray47); StringPointValues newDofLabel48 =
     * new StringPointValues(); newDofLabel48.addPointValue("dx");
     * newDofLabel48.addPointValue("dy");
     * this.getAssembler().getModel().getNodesList().get(48).setNodeValues(Node.
     * DOF_LABELS, newDofLabel48); BooleanPointValues newRestraints48 = new
     * BooleanPointValues(); newRestraints48.addPointValue(false);
     * newRestraints48.addPointValue(false);
     * this.getAssembler().getModel().getNodesList().get(48).setNodeValues(Node.
     * RESTRAINTS, newRestraints48); ArrayList<EnrichmentType>
     * newEnrichmentArray48 = new ArrayList<EnrichmentType>();
     * this.getAssembler().getModel().getNodesList().get(48).setNodeValues(Node.
     * ENRICHMENT_TYPE, newEnrichmentArray48); StringPointValues newDofLabel49 =
     * new StringPointValues(); newDofLabel49.addPointValue("dx");
     * newDofLabel49.addPointValue("dy");
     * this.getAssembler().getModel().getNodesList().get(49).setNodeValues(Node.
     * DOF_LABELS, newDofLabel49); BooleanPointValues newRestraints49 = new
     * BooleanPointValues(); newRestraints49.addPointValue(false);
     * newRestraints49.addPointValue(false);
     * this.getAssembler().getModel().getNodesList().get(49).setNodeValues(Node.
     * RESTRAINTS, newRestraints49); ArrayList<EnrichmentType>
     * newEnrichmentArray49 = new ArrayList<EnrichmentType>();
     * this.getAssembler().getModel().getNodesList().get(49).setNodeValues(Node.
     * ENRICHMENT_TYPE, newEnrichmentArray49);
     */

    GFemElement e = (GFemElement) globalAssembler.getModel().getElementsList().get(0);
    IMatrix cN = e.getLocalCartesianNodalCoordsMatrix();
    int problemDimension = cN.getNumCol();

    // GL cycle number
    String glCycle = "-" + String.format("%02d", this.iterNumber - 1);

    for (int i = 0; i < this.globalAssembler.getModel().getNumberOfNodes(); i++) {
      for (int j = 0; j < this.globalEnrichedNodes.size(); j++) {
        if (this.globalAssembler.getModel().getNodesList().get(i).getLabel().equals(this.globalEnrichedNodes.get(j))) {
          Node currentNode = this.getAssembler().getModel().getNode(this.globalEnrichedNodes.get(j));

          ArrayList<EnrichmentType> enrichmentArray = currentNode.getArrayNodeValues("ENRICHMENT_TYPE"); // storing
                                                                                                         // the
                                                                                                         // enrichment
                                                                                                         // matrix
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

                // add restraints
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

                // add restraints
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

                // for (int k = 2; k < numberOfNodalDofLabels - 2; k++) {
                // currentNode.setNodeValues(Node.STATE_VARIABLE,
                // currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(k));
                // }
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

              // add restraints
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

                // add restraints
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

                // add restraints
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

              // add restraints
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

  /**
   * setLocalInGlobal.
   * 
   * @param fatherInfo info.
   */
  @SuppressWarnings("unchecked")
  public void setLocalInGlobal(ArrayList<ArrayList<String>> fatherInfo) {
    /*
     * // percorre elementos do modelo global for (int i = 0; i <
     * this.globalAssembler.getModel().getNumberOfElements(); i++) { GFemElement
     * fatherElement = ((GFemElement)
     * this.globalAssembler.getModel().getElementsList().get(i)); // Informing
     * that now we are in step 3 analysis
     * fatherElement.setElementValues(GFemElement.STEP_GL, 3); // Informing who
     * are the sonElement to the fatherElements // percorre o fatherInfo pra ver
     * se o elemento � enriquecido for (int j = 0; j < fatherInfo.size(); j++) {
     * // se o elemento deve ser enriquecido eu descubro qual s�o os filhos if
     * (fatherInfo.get(j).get(0) == fatherElement.getLabel()) { // removendo o
     * primeiro elemento da lista - sobra s� os elementos // filhos
     * fatherInfo.get(j).remove(0); ((ArrayList<Element>)
     * fatherElement.getElementValues("LOCAL_ELEMENTS")).remove(0); // // depois
     * de descobrir o label dos filhos eu busco os filhos atrav�s // dos v�rios
     * modelos locais ArrayList<String> sonListString = fatherInfo.get(j);
     * ArrayList<Element> sonListElement = this.stringToElement(sonListString);
     * for (int m = 0; m < sonListElement.size(); m++) { ((ArrayList<Element>)
     * fatherElement.getElementValues("LOCAL_ELEMENTS")).add(sonListElement.get(
     * m)); } } } }
     */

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
          // removendo o primeiro elemento da lista - sobra so os elementos
          // filhos
          fatherInfo.get(j).remove(0);
          if (this.iterNumber == 1) {
            ((ArrayList<Element>) fatherElement.getElementValues("LOCAL_ELEMENTS")).remove(0);

            // depois de descobrir o label dos filhos eu busco os filhos atraves
            // dos varios modelos locais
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
   * 
   * @param fatherInfo info
   */
  @SuppressWarnings("unchecked")
  public void removeLocalInGlobal(ArrayList<ArrayList<String>> fatherInfo) {
    /*
     * // percorre elementos do modelo global for (int i = 0; i <
     * this.globalAssembler.getModel().getNumberOfElements(); i++) { GFemElement
     * fatherElement = ((GFemElement)
     * this.globalAssembler.getModel().getElementsList().get(i)); // Informing
     * that now we are in step 3 analysis
     * fatherElement.setElementValues(GFemElement.STEP_GL, 2); // Informing who
     * are the sonElement to the fatherElements // percorre o fatherInfo pra ver
     * se o elemento � enriquecido for (int j = 0; j < fatherInfo.size(); j++) {
     * // se o elemento deve ser enriquecido eu descubro qual s�o os // filhos
     * if (fatherInfo.get(j).get(0) == fatherElement.getLabel()) { // removendo
     * o primeiro elemento da lista - sobra s� os // elementos filhos
     * fatherInfo.get(j).remove(0); ((ArrayList<Element>)
     * fatherElement.getElementValues("LOCAL_ELEMENTS")).remove(0); // // depois
     * de descobrir o label dos filhos eu busco os filhos // atrav�s dos v�rios
     * modelos locais // ArrayList<String> sonListString = fatherInfo.get(j); //
     * ArrayList<Element> sonListElement = //
     * this.stringToElement(sonListString); // for (int m = 0; m <
     * sonListElement.size(); m++) { // ((ArrayList<Element>) //
     * fatherElement.getElementValues("LOCAL_ELEMENTS")).remove(0); // } } } }
     */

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
          // removendo o primeiro elemento da lista - sobra so os elementos
          // filhos
          fatherInfo.get(j).remove(0);
          ((ArrayList<Element>) fatherElement.getElementValues("LOCAL_ELEMENTS")).remove(0);
        }
      }
    }
  }

  /**
   * stringToElement.
   * 
   * @param sonListString list.
   * @return elements.
   */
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

  // b is global coordinate and e1 is the element that b lies on it.
  /**
   * giveMeDisplacement.
   * 
   * @param b global coordinate
   * @param e1 is the element that b lies on it
   * @return Ivector.
   */
  public IVector giveMeDisplacement(double[] b, GFemElement e1) {
    /*
     * double[] g = e1.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
     * double[] nodalDisplacementOnDouble = e1.getStateVariables(); IMatrix
     * nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
     * for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
     * nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
     * nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
     * } IMatrix shapeF = ((EnrichedShape) e1.getShape()).getShapeFunction(g,
     * e1); IVector desloca = shapeF.mulDiagonal(nodalDisplacement); return
     * desloca;
     */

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

  public String getApproach() {
    return approach;
  }

  public void setApproach(String approach) {
    this.approach = approach;
  }

  /*
   * public LinearEquationSystems getSel() { return sel; }
   */

  public int getIterNumber() {
    return iterNumber;
  }

  public void setIterNumber(int iterNumber) {
    this.iterNumber = iterNumber;
  }

  /**
   * Returns the Cup*Xp of local Assembler FemModel.
   * <p>
   * The data is stored in the same order of equations.<br>
   * Ex.: CupXp[0] is related to equation -1.
   * 
   * @return The Cup*Xp of this Assembler FemModel.
   * @throws Exception (Added by Luciana, 08/07/07, in order to not break the
   *           execution when runned by web Service - substitution of
   *           system.exit)
   */

  private IVector getLocalCupXp() throws Exception {
    IMatrix cup = localAssembler.getCup();
    IVector fed = new IVector(cup.getNumRow());
    fed.mul(cup, localAssembler.getXp());
    fed.negate();
    return (fed);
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
                  currentNode.setNodeValues(Node.STATE_VARIABLE, currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(k));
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

}
