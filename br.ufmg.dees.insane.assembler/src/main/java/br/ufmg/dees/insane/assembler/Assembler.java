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

package br.ufmg.dees.insane.assembler;

import java.util.ArrayList;

import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.model.femmodel.FemModelContinuousDiscontinuousApproach;
import br.ufmg.dees.insane.model.femmodel.FemModelDiscreteCrackBrittle;
import br.ufmg.dees.insane.model.femmodel.FemModelDiscreteCrackCohesive;
import br.ufmg.dees.insane.model.femmodel.FemModelNonLocalBrittle;
import br.ufmg.dees.insane.model.femmodel.NonLocalFemModel;
import br.ufmg.dees.insane.model.femmodel.NonLocalFemModelContinuousDiscontinuousApproach;
import br.ufmg.dees.insane.model.femmodel.NonLocalFemModelContinuousDiscontinuousDiscreteCrack;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.problemdriver.PhaseFieldPhysicallyNonLinear;
import br.ufmg.dees.insane.model.femmodel.problemdriver.PhysicallyNonLinear;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.model.hpcloudmodel.model.HpCloudModel;
import br.ufmg.dees.insane.model.mfreemodel.MfreeModel;
import br.ufmg.dees.insane.model.xfemmodel.XFemModel;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.solver.Solver.SolverType;
import br.ufmg.dees.insane.util.loads.LoadCase;
import br.ufmg.dees.insane.util.loads.LoadCombination;

/**
 * Assembler is the class responsible for assembling the matrix.
 * @author Roque Pitangueira, Flavio Fonseca, Luciana Camara
 * @since July 2005, last modified February 2019
 */
public interface Assembler {

  /**
   * Returns the Model of this Assembler.
   * @return The Model of this Assembler.
   */
  public abstract Model getModel();

  /**
   * Sets the Model of this Assembler.
   * @param a The Model of this Assembler.
   */
  public abstract void setModel(Model a);

  /**
   * Returns the size of the X vector.
   * @return The the size of the X vector.
   */
  public abstract int getSizeOfX();

  /**
   * Sets the size of the X vector.
   * @param a The size of the X vector.
   */
  public abstract void setSizeOfX(int a);

  /**
   * Returns the size of the Xu vector.
   * @return The the size of the Xu vector.
   */
  public abstract int getSizeOfXu();

  /**
   * Sets the size of the Xu vector.
   * @param a The size of the Xu vector.
   */
  public abstract void setSizeOfXu(int a);

  /**
   * Returns the size of the Xu vector.
   * @return The the size of the Xu vector.
   */
  public abstract int getSizeOfXp();

  /**
   * Sets the size of the Xp vector.
   * @param a The size of the Xp vector.
   */
  public abstract void setSizeOfXp(int a);

  /**
   * Sets the value of isSingular variable.
   * @param a The value to be set.
   */
  public abstract void setSingular(boolean a);

  /**
   * Returns the value of isSingular variable.
   * @return The value isSingular variable.
   */
  public abstract boolean isSingular();

  /**
   * Returns the matrix A of this Assembler Model.
   * @return The matrix A of this Assembler Model.
   * @throws Exception An exception can be thrown
   */
  public abstract IMatrix getA() throws Exception;

  /**
   * Returns the submatrix Apu of this Assembler Model.
   * @return The submatrix Apu of this Assembler Model.
   * @throws Exception An exception can be thrown
   */
  public abstract IMatrix getApu() throws Exception;

  /**
   * Returns the submatrix Aup of this Assembler Model.
   * @return The submatrix Aup of this Assembler Model.
   * @throws Exception An exception can be thrown
   */
  public abstract IMatrix getAup() throws Exception;

  /**
   * Returns the submatrix App of this Assembler Model.
   * @return The submatrix App of this Assembler Model.
   * @throws Exception An exception can be thrown
   */
  public abstract IMatrix getApp() throws Exception;

  /**
   * Returns the reduced matrix Auu of this Assembler Model.
   * @return The reduced matrix Auu of this Assembler Model.
   * @throws Exception An exception can be thrown
   */
  public abstract IMatrix getAuu() throws Exception;

  /**
   * Returns the matrix B of this Assembler Model.
   * @return The matrix B of this Assembler Model.
   * @throws Exception An exception can be thrown
   */
  public abstract IMatrix getB() throws Exception;

  /**
   * Returns the submatrix Bpu of this Assembler Model.
   * @return The submatrix Bpu of this Assembler Model.
   * @throws Exception An exception can be thrown
   */
  public abstract IMatrix getBpu() throws Exception;

  /**
   * Returns the submatrix Bup of this Assembler Model.
   * @return The submatrix Bup of this Assembler Model.
   * @throws Exception An exception can be thrown
   */
  public abstract IMatrix getBup() throws Exception;

  /**
   * Returns the submatrix Bpp of this Assembler Model.
   * @return The submatrix Bpp of this Assembler Model.
   * @throws Exception An exception can be thrown
   */
  public abstract IMatrix getBpp() throws Exception;

  /**
   * Returns the reduced matrix Buu of this Assembler Model.
   * @return The reduced matrix Buu of this Assembler Model.
   * @throws Exception An exception can be thrown
   */
  public abstract IMatrix getBuu() throws Exception;

  /**
   * Returns the matrix C of this Assembler Model.
   * @return The matrix C of this Assembler Model.
   * @throws Exception An exception can be thrown
   */
  public abstract IMatrix getC() throws Exception;

  /**
   * Returns the submatrix Cpu of this Assembler Model.
   * @return The submatrix Cpu of this Assembler Model.
   * @throws Exception An exception can be thrown
   */
  public abstract IMatrix getCpu() throws Exception;

  /**
   * Returns the submatrix Cup of this Assembler Model.
   * @return The submatrix Cup of this Assembler Model.
   * @throws Exception An exception can be thrown
   */
  public abstract IMatrix getCup() throws Exception;

  /**
   * Returns the submatrix Cpp of this Assembler Model.
   * @return The submatrix Cpp of this Assembler Model.
   * @throws Exception An exception can be thrown
   */
  public abstract IMatrix getCpp() throws Exception;

  /**
   * Returns the reduced matrix Cuu of this Assembler Model.
   * @return The reduced matrix Cuu of this Assembler Model.
   * @throws Exception An exception can be thrown
   */
  public abstract IMatrix getCuu() throws Exception;

  /**
   * Returns the X of this Assembler Model.
   * 
   * <p>The data is stored in the same order of equations.<br>
   * Ex.: X[0] is related to equation 1.
   * @return The X of this Assembler Model.
   */
  public abstract IVector getX();

  /**
   * Sets the specified State Variables to their Nodes.
   * 
   * <p>The data in input vector must be stored in the same order of equations.<br>
   * Ex.: Xu[0] is related to equation 1.
   * @param xu A IVector containing the state variables.
   */
  public abstract void setXu(IVector xu);

  /**
   * Returns the Xu of this Assembler Model.
   * 
   * <p>The data is stored in the same order of equations.<br>
   * Ex.: Xu[0] is related to equation 1.
   * @return The Xu of this Assembler Model.
   */
  public abstract IVector getXu();

  /**
   * Adds the value of the prescribed X to the calculated ones.
   */
  public abstract void setXp();

  /**
   * Returns the Xp of this Assembler Model.
   * 
   * <p>The data is stored in the same order of equations.<br>
   * Ex.: Xp[0] is related to equation -1.
   * @return the Xp of this Assembler Model.
   */
  public abstract IVector getXp();

  /**
   * Returns the X' of this Assembler Model.
   * 
   * <p>The data is stored in the same order of equations.<br>
   * Ex.: X'[0] is related to equation 1.
   * @return The X' of this Assembler Model.
   */
  public abstract IVector getDerivedX();

  /**
   * Sets the specified State Variables Derivatives to their Nodes.
   * 
   * <p>The data in input vector must be stored in the same order of equations.<br>
   * Ex.: X'u[0] is related to equation 1.
   * @param xu A IVector containing the state variables derivatives.
   */
  public abstract void setDerivedXu(IVector xu);

  /**
   * Returns the X'u of this Assembler Model.
   * 
   * <p>The data is stored in the same order of equations.<br>
   * Ex.: X'u[0] is related to equation 1.
   * @return The X'u of this Assembler Model.
   */
  public abstract IVector getDerivedXu();

  /**
   * Adds the value of the prescribed X' to the calculated ones.
   */
  public abstract void setDerivedXp();

  /**
   * Returns the X'p of this Assembler Model.
   * 
   * <p>The data is stored in the same order of equations.<br>
   * Ex.: X'p[0] is related to equation -1.
   * @return the X'p of this Assembler Model.
   */
  public abstract IVector getDerivedXp();

  /**
   * Returns the X" of this Assembler Model.
   * 
   * <p>The data is stored in the same order of equations.<br>
   * Ex.: X"[0] is related to equation 1.
   * @return The X" of this Assembler Model.
   */
  public abstract IVector getSecondDerivedX();

  /**
   * Sets the specified State Variables Second Derivatives to their Nodes.
   * 
   * <p>The data in input vector must be stored in the same order of equations.<br>
   * Ex.: X"u[0] is related to equation 1.
   * @param xu A IVector containing the state variables second derivatives.
   */
  public abstract void setSecondDerivedXu(IVector xu);

  /**
   * Returns the X"u of this Assembler Model.
   * 
   * <p>The data is stored in the same order of equations.<br>
   * Ex.: X"u[0] is related to equation 1.
   * @return The X"u of this Assembler Model.
   */
  public abstract IVector getSecondDerivedXu();

  /**
   * Adds the value of the prescribed X" to the calculated ones.
   */
  public abstract void setSecondDerivedXp();

  /**
   * Returns the X"p of this Assembler Model.
   * 
   * <p>The data is stored in the same order of equations.<br>
   * Ex.: X"p[0] is related to equation -1.
   * @return the X"p of this Assembler Model.
   */
  public abstract IVector getSecondDerivedXp();

  /**
   * Returns the N of this Assembler Model.
   * 
   * <p>It's a vector that contains all dual variables of the model.<br>
   * @return The N of this Assembler Model.
   */
  public abstract IVector getN();

  /**
   * Returns the Np of this Assembler Model.
   * 
   * <p>The data is stored in the same order of equations.<br>
   * Ex.: Np[0] is related to equation 1.
   * @return The Np of this Assembler Model.
   */
  public abstract IVector getNp();

  /**
   * Sets the specified Dual Variables to their Nodes.
   * 
   * <p>The data in input vector must be stored in the same order of equations.<br>
   * Ex.: Ru[0] is related to equation -1.
   * @param ru A IVector containing the Dual Variables.
   */
  public abstract void setNu(IVector ru);

  /**
   * Returns the Ru of this Assembler Model.
   * 
   * <p>The data is stored in the same order of equations.<br>
   * Ex.: Ru[0] is related to equation -1.
   * @return The Ru of this Assembler Model.
   */
  public abstract IVector getNu();

  /**
   * Returns the E of this Assembler Model.
   * 
   * <p>It's a vector that contains all nodal equivalent dual variables of the
   * model.<br>
   * @return The E of this Assembler Model.
   */
  public abstract IVector getE();

  /**
   * Returns the Ep of this Assembler Model.
   * 
   * <p>The data is stored in the same order of equations.<br>
   * Ex.: Ep[0] is related to equation 1.
   * @return The Ep of this Assembler Model.
   */
  public abstract IVector getEp();

  /**
   * Returns the Eu vector necessary to calculate the Ru.
   * @return The Eu vector necessary to calculate the Ru.
   */
  public abstract IVector getEu();

  /**
   * Returns the Fp of this Assembler Model.
   * 
   * <p>The data is stored in the same order of equations.<br>
   * Ex.: Fp[0] is related to equation 1.
   * @return The Fp of this Assembler Model.
   * @throws Exception An exception can be thrown
   */
  public abstract IVector getFp() throws Exception;

  /**
   * Returns the matrix C of this Assembler Model.
   * @return The matrix C of this Assembler Model.
   * @throws Exception An exception can be thrown
   */
  public abstract IMatrix getIncrementalC() throws Exception;

  /**
   * Returns the submatrix Cpu of this Assembler Model.
   * @return The submatrix Cpu of this Assembler Model.
   * @throws Exception An exception can be thrown
   */
  public abstract IMatrix getIncrementalCpu() throws Exception;

  /**
   * Returns the submatrix Cup of this Assembler Model.
   * @return The submatrix Cup of this Assembler Model.
   * @throws Exception An exception can be thrown
   */
  public abstract IMatrix getIncrementalCup() throws Exception;

  /**
   * Returns the submatrix Cpp of this Assembler Model.
   * @return The submatrix Cpp of this Assembler Model.
   * @throws Exception An exception can be thrown
   */
  public abstract IMatrix getIncrementalCpp() throws Exception;

  /**
   * Returns the reduced matrix Cuu of this Assembler Model.
   * @return The reduced matrix Cuu of this Assembler Model.
   * @throws Exception An exception can be thrown
   */
  public abstract IMatrix getIncrementalCuu() throws Exception;

  /**
   * Returns the submatrix C of this Assembler Model.
   * @return The submatrix C of this Assembler Model.
   * @throws Exception An exception can be thrown
   */
  public abstract IMatrix getTotalC() throws Exception;

  /**
   * Returns the submatrix Cpu of this Assembler Model.
   * @return The submatrix Cpu of this Assembler Model.
   * @throws Exception An exception can be thrown
   */
  public abstract IMatrix getTotalCpu() throws Exception;

  /**
   * Returns the submatrix Cup of this Assembler Model.
   * @return The submatrix Cup of this Assembler Model.
   * @throws Exception An exception can be thrown
   */
  public abstract IMatrix getTotalCup() throws Exception;

  /**
   * Returns the submatrix Cpp of this Assembler Model.
   * @return The submatrix Cpp of this Assembler Model.
   * @throws Exception An exception can be thrown
   */
  public abstract IMatrix getTotalCpp() throws Exception;

  /**
   * Returns the reduced matrix Cuu of this Assembler Model.
   * @return The reduced matrix Cuu of this Assembler Model.
   * @throws Exception An exception can be thrown
   */
  public abstract IMatrix getTotalCuu() throws Exception;

  /**
   * Returns the matrix A of this Assembler Model.
   * @return The matrix A of this Assembler Model.
   * @throws Exception An exception can be thrown
   */
  public abstract IMatrix getIncrementalA() throws Exception;

  /**
   * Returns the submatrix Apu of this Assembler Model.
   * @return The submatrix Apu of this Assembler Model.
   * @throws Exception An exception can be thrown
   */
  public abstract IMatrix getIncrementalApu() throws Exception;

  /**
   * Returns the submatrix Aup of this Assembler Model.
   * @return The submatrix Aup of this Assembler Model.
   * @throws Exception An exception can be thrown
   */
  public abstract IMatrix getIncrementalAup() throws Exception;

  /**
   * Returns the submatrix App of this Assembler Model.
   * @return The submatrix App of this Assembler Model.
   * @throws Exception An exception can be thrown
   */
  public abstract IMatrix getIncrementalApp() throws Exception;

  /**
   * Returns the reduced matrix Auu of this Assembler Model.
   * @return The reduced matrix Auu of this Assembler Model.
   * @throws Exception An exception can be thrown
   */
  public abstract IMatrix getIncrementalAuu() throws Exception;

  /**
   * Returns the submatrix A of this Assembler Model.
   * @return The submatrix A of this Assembler Model.
   * @throws Exception An exception can be thrown
   */
  public abstract IMatrix getTotalA() throws Exception;

  /**
   * Returns the submatrix Apu of this Assembler Model.
   * @return The submatrix Apu of this Assembler Model.
   * @throws Exception An exception can be thrown
   */
  public abstract IMatrix getTotalApu() throws Exception;

  /**
   * Returns the submatrix Aup of this Assembler Model.
   * @return The submatrix Aup of this Assembler Model.
   * @throws Exception An exception can be thrown
   */
  public abstract IMatrix getTotalAup() throws Exception;

  /**
   * Returns the submatrix App of this Assembler Model.
   * @return The submatrix App of this Assembler Model.
   * @throws Exception An exception can be thrown
   */
  public abstract IMatrix getTotalApp() throws Exception;

  /**
   * Returns the reduced matrix Auu of this Assembler Model.
   * @return The reduced matrix Auu of this Assembler Model.
   * @throws Exception An exception can be thrown
   */
  public abstract IMatrix getTotalAuu() throws Exception;

  /**
   * Returns the matrix B of this Assembler Model.
   * @return The matrix B of this Assembler Model.
   * @throws Exception An exception can be thrown
   */
  public abstract IMatrix getIncrementalB() throws Exception;

  /**
   * Returns the submatrix Bpu of this Assembler Model.
   * @return The submatrix Bpu of this Assembler Model.
   * @throws Exception An exception can be thrown
   */
  public abstract IMatrix getIncrementalBpu() throws Exception;

  /**
   * Returns the submatrix Bup of this Assembler Model.
   * @return The submatrix Bup of this Assembler Model.
   * @throws Exception An exception can be thrown
   */
  public abstract IMatrix getIncrementalBup() throws Exception;

  /**
   * Returns the submatrix Bpp of this Assembler Model.
   * @return The submatrix Bpp of this Assembler Model.
   * @throws Exception An exception can be thrown
   */
  public abstract IMatrix getIncrementalBpp() throws Exception;

  /**
   * Returns the reduced matrix Buu of this Assembler Model.
   * @return The reduced matrix Buu of this Assembler Model.
   * @throws Exception An exception can be thrown
   */
  public abstract IMatrix getIncrementalBuu() throws Exception;

  /**
   * Returns the submatrix B of this Assembler Model.
   * @return The submatrix B of this Assembler Model.
   * @throws Exception An exception can be thrown
   */
  public abstract IMatrix getTotalB() throws Exception;

  /**
   * Returns the submatrix Bpu of this Assembler Model.
   * @return The submatrix Bpu of this Assembler Model.
   * @throws Exception An exception can be thrown
   */
  public abstract IMatrix getTotalBpu() throws Exception;

  /**
   * Returns the submatrix Bup of this Assembler Model.
   * @return The submatrix Bup of this Assembler Model.
   * @throws Exception An exception can be thrown
   */
  public abstract IMatrix getTotalBup() throws Exception;

  /**
   * Returns the submatrix Bpp of this Assembler Model.
   * @return The submatrix Bpp of this Assembler Model.
   * @throws Exception An exception can be thrown
   */
  public abstract IMatrix getTotalBpp() throws Exception;

  /**
   * Returns the reduced matrix Buu of this Assembler Model.
   * @return The reduced matrix Buu of this Assembler Model.
   * @throws Exception An exception can be thrown
   */
  public abstract IMatrix getTotalBuu() throws Exception;

  /**
   * Numbers the equations of the system.
   * 
   * <p>Positive numbers are related to possible state variables.<br>
   * Negative numbers are related to restraints to that state variables.<br>
   * Zero is related to invalid state variable to that type of AnalysisModel.
   */
  public abstract void numberEquations();

  /**
   * Numbers the equations of one Nodes.
   * 
   * <p>Positive numbers are related to possible state variables.<br>
   * Negative numbers are related to restraints to that state variables.<br>
   * Zero is related to invalid state variable to that type of AnalysisModel.
   * @param node The node whose equations will be numbered
   */
  public abstract void numberEquations(Node node);

  /**
   * Numbers the equations of the new Nodes List.
   * 
   * <p>Positive numbers are related to possible state variables.<br>
   * Negative numbers are related to restraints to that state variables.<br>
   * Zero is related to invalid state variable to that type of AnalysisModel.
   * @param nodesList An ArrayList containing the nodes whose equations will be numbered
   */
  public abstract void numberEquations(ArrayList<Node> nodesList);

  /**
   * Init the equations of the Nodes as zero.
   */
  public abstract void initEquations();

  /**
   * Init all variables of this Assembler.
   */
  public abstract void init();

  /**
   * Init all variables of this Assembler.
   * @param node The node that will have its equations first numbered.
   */
  public abstract void init(Node node);

  /**
   * Init all variables of this Assembler.
   * @param nodesList The list of nodes to number its equations at the given order.
   */
  public abstract void init(ArrayList<Node> nodesList);

  /**
   * Assigns the initial state.
   */
  public abstract void assignInitialState();

  /**
   * Inits the loading.
   */
  public abstract void initLoading();

  /**
   * Adds the LoadCombination to the loading.
   * @param lc The LoadCombination to be added.
   */
  public abstract void addLoading(LoadCombination lc);

  /**
   * Adds a loading evaluated in the specified time.
   * @param lc The LoadingCombination
   * @param time The time.
   */
  public abstract void addLoading(LoadCombination lc, double time);

  /**
   * Set the LoadCase.
   * @param lcase The LoadCase to be set.
   */
  public abstract void setLoading(LoadCase lcase);

  /**
   * Sets a loading evaluated in the specified time.
   * @param lcase The LoadCase.
   * @param time The time.
   */
  public abstract void setLoading(LoadCase lcase, double time);

  /**
   * Sets the ProportionalLoad.
   * @return The proportional load
   * @throws Exception An Exception can be thrown.
   */
  public abstract IVector setProportionalLoad() throws Exception;

  /**
   * Sets a proportional load evaluated in the specified time.
   * @param time The time
   * @return The proportional load
   * @throws Exception An exception can be thrown
   */
  public abstract IVector setProportionalLoad(double time) throws Exception;

  /**
   * Sets a constant load.
   * @return The constant load.
   * @throws Exception An exception can be thrown
   */
  public abstract IVector setConstantLoad() throws Exception;

  /**
   * Sets a constant load evaluated in the specified time.
   * @param time The time
   * @return The constant load.
   * @throws Exception An exception can be thrown
   */
  public abstract IVector setConstantLoad(double time) throws Exception;

  /**
   * Updates all variables of Model of this Assembler.
   * @throws Exception An exception can be thrown
   */
  public abstract void update() throws Exception;

  /**
   * Cleans all variables of Model of this Assembler.
   */
  public abstract void clean();

  /**
   * Tells that the non-linear analysis iteration has ended. Used in
   * FrameElement non-linear analysis.
   */
  public abstract void setIterationEnd();

  /**
   * Assembler Factory class.
   * @author gabriela
   */
  public static class AssemblerFactory {

    /**
     * The factory method to create a object Assembler.
     * @param m model of this analysis
     * @param solverType integer value for Solver's type
     * @return a new Assembler corresponding to the input parameters
     * @throws Exception exception in case 
     */
    public static Assembler createInstance(Model m, SolverType solverType, String solutionName) {
    	
        if ((m instanceof NonLocalFemModelContinuousDiscontinuousDiscreteCrack) && (m.getProblemDriver() instanceof PhaseFieldPhysicallyNonLinear)) {
            switch (solverType) {
              case SuiteSparse:
                return new NonLocalFemAssemblerContinuousDiscontinuousPfApproachSparse();
              default:
                return new NonLocalFemAssemblerContinuousDiscontinuousPfApproachSparse(); 
            }
                    
          } //test 16/05/2023
        
        if ((m instanceof NonLocalFemModelContinuousDiscontinuousDiscreteCrack) && (m.getProblemDriver() instanceof PhysicallyNonLinear)) {
            switch (solverType) {
              case SuiteSparse:
                return new NonLocalFemAssemblerContinuousDiscontinuousApproachSparse();
              default:
                return new NonLocalFemAssemblerContinuousDiscontinuousApproach(); 
            }
                    
          } //test 12/05/2023
    	
        if ((m instanceof NonLocalFemModelContinuousDiscontinuousApproach) && (m.getProblemDriver() instanceof PhaseFieldPhysicallyNonLinear)) {
            switch (solverType) {
              case SuiteSparse:
                return new NonLocalFemAssemblerContinuousDiscontinuousPfApproachSparse();
              default:
                return new NonLocalFemAssemblerContinuousDiscontinuousPfApproach(); 
            }
                    
          }
        
        if ((m instanceof NonLocalFemModelContinuousDiscontinuousApproach) && (m.getProblemDriver() instanceof PhysicallyNonLinear)) {
            switch (solverType) {
              case SuiteSparse:
                return new NonLocalFemAssemblerContinuousDiscontinuousApproachSparse();
              default:
                return new NonLocalFemAssemblerContinuousDiscontinuousApproach(); 
            }
                    
          }
        
        if ((m instanceof FemModelContinuousDiscontinuousApproach) && (m.getProblemDriver() instanceof PhaseFieldPhysicallyNonLinear)) {
            switch (solverType) {
              case SuiteSparse:
                return new FemAssemblerContinuousDiscontinuousPfApproachSparse();
              default:
                return new FemAssemblerContinuousDiscontinuousPfApproach(); 
            }
                    
          }
        
        if ((m instanceof FemModelContinuousDiscontinuousApproach) && (m.getProblemDriver() instanceof PhysicallyNonLinear)) {
            switch (solverType) {
              case SuiteSparse:
                return new FemAssemblerContinuousDiscontinuousApproachSparse();
              default:
                return new FemAssemblerContinuousDiscontinuousApproach(); 
            }
                    
          }
      
        if ((m instanceof NonLocalFemModel) && (m.getProblemDriver() instanceof PhaseFieldPhysicallyNonLinear)) {
            switch (solverType) {
              case SuiteSparse:
                return new NonLocalPhaseFieldFemAssemblerSparse();
              default:
                return new NonLocalPhaseFieldFemAssembler(); 
            }
                    
          }
        
    	if ((m instanceof FemModel) && (m.getProblemDriver() instanceof PhaseFieldPhysicallyNonLinear)) {
        switch (solverType) {
          case SuiteSparse:
            return new PhaseFieldFemAssemblerSparse();
          default:
            return new PhaseFieldFemAssembler();
        }
                
      }
      
      if (m instanceof XFemModel) {
        return new XFemAssembler();
      } else if (m instanceof NonLocalFemModel) {
        switch (solverType) {
          case SuiteSparse:
            return new NonLocalFemAssemblerSparce();
          default:
            return new NonLocalFemAssembler();
        }

      } else if (m instanceof GFemModel) {

        switch (solverType) {
          case Flame:
            return new GFemAssemblerFlameMatrix();
          case SkylineLdlt:
            return new GFemAssemblerSkyline();
          case SuiteSparse:
            return new GFemAssemblerSparse();
          case BabuskaSuiteSparse:
            return new GFemAssemblerSparse();
          case SuiteSparseGlobalLocal:
            return new GFemAssemblerSparse();
          case BabuskaSuiteSparseGlobalLocal:
            return new GFemAssemblerSparse();
          default:
            return new GFemAssembler();
        }

      } else if (m instanceof HpCloudModel) {
        return new HpCloudAssembler();
      } else if (m instanceof MfreeModel) {
        switch (solverType) {
          case SkylineLdlt:
            return new MfreeAssemblerSkyline();
          case Flame:
            return new MfreeAssemblerFlameMatrix();
          case SuiteSparse:
            return new MfreeAssemblerSparse();
          default:
            return new MfreeAssembler();
        }
      } else if (m instanceof BemModel) {
        if (solutionName.equals("Bem Steady State")) {
          return new BemExplicit();
        } else {
          return new BemImplicit();
        }
      } else if (m instanceof FemModelDiscreteCrackCohesive) {
        switch (solverType) {
          case SuiteSparse:
            return new FemAssemblerSparseDiscreteCrack();
          default:
            return new FemAssemblerDiscreteCrack();
        }
      } else if (m instanceof FemModelNonLocalBrittle) {
        switch (solverType) {
          case SuiteSparse:
            return new NonLocalFemAssemblerSparseDiscreteCrack();
          default:
            return new FemAssemblerDiscreteCrack();
        }
      } else if (m instanceof FemModelDiscreteCrackBrittle) {
        switch (solverType) {
          case SuiteSparse:
            return new FemAssemblerSparseDiscreteCrack();
          default:
            return new FemAssemblerDiscreteCrack();
        }
      }  else if (m instanceof FemModel && !(m instanceof FemModelDiscreteCrackCohesive) && !(m instanceof FemModelDiscreteCrackCohesive) && !(m instanceof FemModelNonLocalBrittle)) {
        switch (solverType) {
          case SkylineLdlt:
            return new FemAssemblerSkyline();
          case Flame:
            return new FemAssemblerFlameMatrix();
          case SuiteSparse:
            return new FemAssemblerSparse();
          case ColtSparseConjugateGradient:
            return new FemAssemblerColtSparse();
          case ColtSparseBiConjugateGradient:
            return new FemAssemblerColtSparse();
          case ColtSparseLuDecomposition:
            return new FemAssemblerColtSparse();
          case ColtSparseCholeskyDecomposition:
            return new FemAssemblerColtSparse();
          case ColtSparseQrDecomposition:
            return new FemAssemblerColtSparse();
          case ColtDenseConjugateGradient:
            return new FemAssemblerColtDense();
          case ColtDenseBiConjugateGradient:
            return new FemAssemblerColtDense();
          case ColtDenseLuDecomposition:
            return new FemAssemblerColtDense();
          case ColtDenseCholeskyDecomposition:
            return new FemAssemblerColtDense();
          case ColtDenseQrDecomposition:
            return new FemAssemblerColtDense();
          default:
            return new FemAssembler();
        }
      }
      return null;
    }
  }
}
