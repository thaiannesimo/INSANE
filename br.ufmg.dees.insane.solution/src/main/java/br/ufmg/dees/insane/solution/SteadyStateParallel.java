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
import br.ufmg.dees.insane.assembler.FemAssemblerParallel;
import br.ufmg.dees.insane.assembler.GFemAssembler;
import br.ufmg.dees.insane.assembler.datamanager.DataManager;
import br.ufmg.dees.insane.assembler.datamanager.RemoteDataManager;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.model.gfemmodel.shape.EnrichedShape;
import br.ufmg.dees.insane.model.hpcloudmodel.model.HpCloudModel;
import br.ufmg.dees.insane.model.mfreemodel.MfreeModel;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.io.IConsole;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.LinearEquationSystems;
import br.ufmg.dees.insane.util.linearalgebra.SparsePetscMatrix;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.values.ValueCombination;

import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.io.Serializable;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Observable;
import java.util.Observer;
import java.util.Scanner;

import mpi.MPI;
import mpi.Status;


/**
 * A class representing a Linear Solver.
 * @author Jamile Fuina, Roque Pitangueira, Flavio Fonseca, Felipe Felix, Alexandre Lopes
 * @since July 2005, last modified August 2010
 */
public class SteadyStateParallel extends Solution implements Observer, Serializable {

  private static final long serialVersionUID = 1L;

  private final LinearEquationSystems sel = new LinearEquationSystems();
  private Assembler assembler;
  private LoadCombination loadCombination;
  private ValueCombination restraintCombination;
  
  private static Registry registry;
  
//  public static void main(String[] args) throws Exception {
//    MPI.Init(args);
//    int rank = MPI.COMM_WORLD.Rank();
//    int size = MPI.COMM_WORLD.Size();
//    SteadyStateParallel solution = new SteadyStateParallel();
//    FemAssemblerParallel asb = new FemAssemblerParallel();
//    if (rank == 0) {
//      asb.getDataManager().setData(solution.getRemoteAssembler());
//      solution.scatterDataManager(asb, rank, size);
//    } else {
//      solution.scatterDataManager(asb, rank, size);  
//    }
//    solution.setAssemblerParallel(asb);
//    solution.executeParallel(rank);
//    
//  }
  
  @Override
  public Assembler getAssembler() {
    return this.assembler;
  }

  @Override
  public void setAssembler(Assembler asb) {
    this.assembler = asb;
    asb.init();
  }

  public void setAssemblerParallel(Assembler asb) {
    this.assembler = asb;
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

  @Override

  public void update(Observable o, Object arg) {
    this.hasChanged();
    this.setChanged();
    this.notifyObservers(this);
  }
  
  private static void inheritIO(final InputStream src, final PrintStream dest) {
    new Thread(new Runnable() {
      public void run() {
        @SuppressWarnings("resource")
        Scanner sc = new Scanner(src);
        while (sc.hasNextLine()) {
          dest.println(sc.nextLine());
        }
      }
    }).start();
  }

  /**
   * @param rank
   * @param comm
   * @throws Exception
   */
  public void executeParallel() throws Exception {
    if (((FemAssemblerParallel) assembler).getDataManager().sizeOfXuGlobal != 0) {
      LinearEquationSystems sel = new LinearEquationSystems(this.getSolverType());
      
      //Assembling vector of forces
      IVector b = assembler.getNp();
      sel.setBVector(b);
      sel.addToBVector(assembler.getEp());
      sel.addToBVector(this.getCupXp());
      
      //Assembling Cuu
      IMatrix cuu = assembler.getCuu();
      sel.setAMatrix(cuu);
     
      
      sel.solveEquations();
      
      IVector x = sel.getXVector();
      System.out.println(Arrays.toString(x.getVector()));
      
    } else {
      
    }
    
  }
  
  
  @Override
  public void execute() throws Exception {
    int cores = ((FemAssemblerParallel) assembler).getDataManager().getNumProcesses();
    
    (((FemAssemblerParallel) assembler).getDataManager()).sendRemoteDataManager();
    //Tags in case of error on jni "-XX:+HeapDumpOnOutOfMemoryError", "-Xcheck:jni"
    try {
      ProcessBuilder pb = new ProcessBuilder();
      pb.environment().put("LD_PRELOAD", "/usr/lib/jvm/java-8-oracle/jre/lib/amd64/libjsig.so");
      pb.command("/home/gabriela/Programas/openmpi/bin/mpirun", "--hostfile",
              "/home/gabriela/hostfile","-np", "4", "/usr/lib/jvm/java-8-oracle/bin/java",
              "-Djava.library.path=/home/gabriela/git/insane/br.ufmg.dees.insane.solution/src/main/resources/br/ufmg/dees/insane/solution/libies_linux_x64:/home/gabriela/git/insane/br.ufmg.dees.insane.util/src/resources/br/ufmg/dees/insane/util/libies_linux_x64:/home/gabriela/git/insane/br.ufmg.dees.insane.util/src/resources/br/ufmg/dees/insane/util/libies_linux:/home/gabriela/Programas/openmpi/lib",
              "-Dfile.encoding=UTF-8",
              "-classpath", "/usr/lib/jvm/java-8-oracle/jre/lib/resources.jar:/usr/lib/jvm/java-8-oracle/jre/lib/rt.jar:/usr/lib/jvm/java-8-oracle/jre/lib/jsse.jar:/usr/lib/jvm/java-8-oracle/jre/lib/jce.jar:/usr/lib/jvm/java-8-oracle/jre/lib/charsets.jar:/usr/lib/jvm/java-8-oracle/jre/lib/jfr.jar:/usr/lib/jvm/java-8-oracle/jre/lib/ext/cldrdata.jar:/usr/lib/jvm/java-8-oracle/jre/lib/ext/zipfs.jar:/usr/lib/jvm/java-8-oracle/jre/lib/ext/nashorn.jar:/usr/lib/jvm/java-8-oracle/jre/lib/ext/sunjce_provider.jar:/usr/lib/jvm/java-8-oracle/jre/lib/ext/sunpkcs11.jar:/usr/lib/jvm/java-8-oracle/jre/lib/ext/sunec.jar:/usr/lib/jvm/java-8-oracle/jre/lib/ext/jfxrt.jar:/usr/lib/jvm/java-8-oracle/jre/lib/ext/dnsns.jar:/usr/lib/jvm/java-8-oracle/jre/lib/ext/jaccess.jar:/usr/lib/jvm/java-8-oracle/jre/lib/ext/localedata.jar:/home/gabriela/git/insane/br.ufmg.dees.insane.solution/target/classes:/home/gabriela/git/insane/br.ufmg.dees.insane.analysismodel/target/test-classes:/home/gabriela/git/insane/br.ufmg.dees.insane.analysismodel/target/classes:/home/gabriela/git/insane/br.ufmg.dees.insane.util/target/test-classes:/home/gabriela/git/insane/br.ufmg.dees.insane.util/target/classes:/home/gabriela/git/insane/br.ufmg.dees.insane.images/target/classes:/home/gabriela/.m2/repository/junit/junit/4.12/junit-4.12.jar:/home/gabriela/.m2/repository/org/hamcrest/hamcrest-core/1.3/hamcrest-core-1.3.jar:/home/gabriela/.m2/repository/com/googlecode/matrix-toolkits-java/mtj/1.0.4/mtj-1.0.4.jar:/home/gabriela/.m2/repository/net/sourceforge/f2j/arpack_combined_all/0.1/arpack_combined_all-0.1.jar:/home/gabriela/.m2/repository/com/github/fommil/netlib/core/1.1.2/core-1.1.2.jar:/home/gabriela/.m2/repository/com/github/fommil/netlib/netlib-native_ref-osx-x86_64/1.1/netlib-native_ref-osx-x86_64-1.1-natives.jar:/home/gabriela/.m2/repository/com/github/fommil/netlib/native_ref-java/1.1/native_ref-java-1.1.jar:/home/gabriela/.m2/repository/com/github/fommil/jniloader/1.1/jniloader-1.1.jar:/home/gabriela/.m2/repository/com/github/fommil/netlib/netlib-native_ref-linux-x86_64/1.1/netlib-native_ref-linux-x86_64-1.1-natives.jar:/home/gabriela/.m2/repository/com/github/fommil/netlib/netlib-native_ref-linux-i686/1.1/netlib-native_ref-linux-i686-1.1-natives.jar:/home/gabriela/.m2/repository/com/github/fommil/netlib/netlib-native_ref-win-x86_64/1.1/netlib-native_ref-win-x86_64-1.1-natives.jar:/home/gabriela/.m2/repository/com/github/fommil/netlib/netlib-native_ref-win-i686/1.1/netlib-native_ref-win-i686-1.1-natives.jar:/home/gabriela/.m2/repository/com/github/fommil/netlib/netlib-native_ref-linux-armhf/1.1/netlib-native_ref-linux-armhf-1.1-natives.jar:/home/gabriela/.m2/repository/com/github/fommil/netlib/netlib-native_system-osx-x86_64/1.1/netlib-native_system-osx-x86_64-1.1-natives.jar:/home/gabriela/.m2/repository/com/github/fommil/netlib/native_system-java/1.1/native_system-java-1.1.jar:/home/gabriela/.m2/repository/com/github/fommil/netlib/netlib-native_system-linux-x86_64/1.1/netlib-native_system-linux-x86_64-1.1-natives.jar:/home/gabriela/.m2/repository/com/github/fommil/netlib/netlib-native_system-linux-i686/1.1/netlib-native_system-linux-i686-1.1-natives.jar:/home/gabriela/.m2/repository/com/github/fommil/netlib/netlib-native_system-linux-armhf/1.1/netlib-native_system-linux-armhf-1.1-natives.jar:/home/gabriela/.m2/repository/com/github/fommil/netlib/netlib-native_system-win-x86_64/1.1/netlib-native_system-win-x86_64-1.1-natives.jar:/home/gabriela/.m2/repository/com/github/fommil/netlib/netlib-native_system-win-i686/1.1/netlib-native_system-win-i686-1.1-natives.jar:/home/gabriela/.m2/repository/net/sourceforge/parallelcolt/parallelcolt/0.10.0/parallelcolt-0.10.0.jar:/home/gabriela/.m2/repository/net/sourceforge/jplasma/jplasma/1.2.0/jplasma-1.2.0.jar:/home/gabriela/.m2/repository/net/sourceforge/jplasma/core-lapack/0.1/core-lapack-0.1.jar:/home/gabriela/.m2/repository/net/sourceforge/jtransforms/jtransforms/2.4.0/jtransforms-2.4.0.jar:/home/gabriela/.m2/repository/net/sourceforge/csparsej/csparsej/1.1.1/csparsej-1.1.1.jar:/home/gabriela/.m2/repository/net/sourceforge/parallelcolt/optimization/1.0/optimization-1.0.jar:/home/gabriela/.m2/repository/com/googlecode/netlib-java/netlib-java/0.9.3/netlib-java-0.9.3.jar:/home/gabriela/.m2/repository/com/github/rwl/JKLU/1.0.0/JKLU-1.0.0.jar:/home/gabriela/.m2/repository/com/github/rwl/BTFJ/1.0.1/BTFJ-1.0.1.jar:/home/gabriela/.m2/repository/com/github/rwl/AMDJ/1.0.1/AMDJ-1.0.1.jar:/home/gabriela/.m2/repository/com/github/rwl/COLAMDJ/1.0.1/COLAMDJ-1.0.1.jar:/home/gabriela/.m2/repository/net/java/dev/jna/jna/5.0.0/jna-5.0.0.jar:/home/gabriela/git/insane/br.ufmg.dees.insane.util/src/jar/petsc.jar:/home/gabriela/git/insane/br.ufmg.dees.insane.assembler/target/test-classes:/home/gabriela/git/insane/br.ufmg.dees.insane.assembler/target/classes:/home/gabriela/git/insane/br.ufmg.dees.insane.materialmedia/target/test-classes:/home/gabriela/git/insane/br.ufmg.dees.insane.materialmedia/target/classes:/home/gabriela/git/insane/br.ufmg.dees.insane.continuouspointmodel/target/test-classes:/home/gabriela/git/insane/br.ufmg.dees.insane.continuouspointmodel/target/classes:/home/gabriela/git/insane/br.ufmg.dees.insane.model/target/test-classes:/home/gabriela/git/insane/br.ufmg.dees.insane.model/target/classes:/home/gabriela/git/insane/br.ufmg.dees.insane.geometry/target/classes:/home/gabriela/git/insane/br.ufmg.dees.insane.util/src/jar/metis.jar:/home/gabriela/Programas/openmpi/lib/mpi.jar",
              "br.ufmg.dees.insane.solution.ParallelSolutionApplication")
          .redirectErrorStream(true);
      Process p = pb.start();
      inheritIO(p.getInputStream(), System.out);
      inheritIO(p.getErrorStream(), System.err);
      p.waitFor();
    } catch (Exception e) {
      String err = "Erro de Leitura de Dados.\n" + e.getMessage();
      System.out.println(err);
    }   
    
    
    if (assembler.getSizeOfXu() != 0) {
      sel.setBVector(new IVector(assembler.getSizeOfXu()));
      assembler.addLoading(loadCombination);
      if ((assembler instanceof GFemAssembler) && (this.restraintCombination != null)) {
        ((GFemAssembler) assembler).addRestraints(restraintCombination);
      }
//      IVector v = assembler.getNp();
//      sel.addToBVector(v);
//      sel.addToBVector(assembler.getEp());
//      sel.addToBVector(this.getCupXp());
//
//      if (this.assembler.getModel() instanceof MfreeModel || this.assembler.getModel() instanceof HpCloudModel) {
//        if (!this.assembler.getModel().getConstraintImpositionMethod().equalsIgnoreCase("")) {
//          IVector f = null;
//          if (this.assembler.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.LAGRANGE_MULTIPLIERS)) {
//            f = ((MfreeAssembler) this.assembler).getQlm();
//          } else if (this.assembler.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.PENALTY_METHOD)) {
//            f = ((MfreeAssembler) this.assembler).getRpm();
//          } else if (this.assembler.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.NITSCHE_METHOD)) {
//            f = ((MfreeAssembler) this.assembler).getRNm();
//            f.add(((MfreeAssembler) this.assembler).getRNmComplementary());
//          }
//          sel.addToBVector(f);
//        }
//      }

      long startTime = System.currentTimeMillis();
      IMatrix cuu = assembler.getCuu();
      long endTime = System.currentTimeMillis();
      System.out.printf("\nAssembling CUU(%6d x %6d) took %d ms\n", cuu.getNumRow(), cuu.getNumRow(), (endTime - startTime));
      sel.setAMatrix(cuu);

//      // Choice of the solver:
//      String solverName = new String();
//      if (this.getSolverType() == 1) { // Babuska Method with Pre-Conditioned Conjugate Gradients
//        sel.babuskaSolverWithPccgDiag(cuu, sel.getBVector());
//        solverName = "babuskaSolverWithPCCGDiag";
//      } else if (this.getSolverType() == 2) { // Babuska Method with Crout
//        sel.babuskaSolverWithCrout(cuu, sel.getBVector());
//        solverName = "babuskaSolverWithCrout";
//
//      } else if (this.getSolverType() == 3) { // Babuska Method with Cholesky
//        sel.babuskaSolverWithCholesky(cuu, sel.getBVector());
//        solverName = "babuskaSolverWithCholesky";
//
//      } else if (this.getSolverType() == 4) { // Babuska Method with with Pre-Conditioned Conjugate Gradients and Cholesky
//        sel.babuskaSolverWithPccgCholInc(cuu, sel.getBVector());
//        solverName = "babuskaSolverWithPCCGCholInc";
//
//      } else if (this.getSolverType() == 5) { // Cholesky Method
//        sel.choleskySolver(cuu, sel.getBVector());
//        solverName = "Cholesky";
//
//      } else if (this.getSolverType() == 6) { // Crout Method
//        sel.croutSolver(cuu, sel.getBVector());
//        solverName = "Crout";
//
//      } else if (this.getSolverType() == 7) { // Pre-Conditioned Conjugate Gradients Method
//        sel.preconditionedConjugateGradientsSolver(cuu, sel.getBVector());
//        solverName = "preconditionedConjugateGradientsSolver";
//
//      } else if (this.getSolverType() == 9) { // LDL^T Skyline
//        sel.setXVector(((SkylineMatrix) cuu).ldltSolver(sel.getBVector(), 3));
//        solverName = "LDL^T Skyline";
//
//      } else if (this.getSolverType() == 100) { // Flame
//        double[] w = new double[sel.getBVector().getSize()];
//        w = ((FlameMatrix) cuu).flameSolve(sel.getBVector().getVector(), w, sel.getBVector().getSize(), 1);
//        sel.setXVector(new IVector(w));
//        solverName = "Flame";
//
//      } else if (this.getSolverType() == 200) { // SuiteSparse
//        double[] w = new double[sel.getBVector().getSize()];
//        w = ((SparseMatrix) cuu).sparseSolver2(sel.getBVector().getVector(), w);
//        sel.setXVector(new IVector(w));
//        solverName = "SuiteSparse/umfpack";
//
//      } else if (this.getSolverType() == 201) { // SuiteSparse + Babuska
//        double[] w = new double[sel.getBVector().getSize()];
//        w = ((SparseMatrix) cuu).babuskaSparseSolver(sel.getBVector().getVector(), w);
//        sel.setXVector(new IVector(w));
//        solverName = "SuiteSparse/umfpack (Babuska)";
//
//      } else {
//        sel.croutSolver(cuu, sel.getBVector());
//        solverName = "Default (Crout)";
//      }
//      System.out.printf("\nSolver type: ", solverName);
      sel.setAMatrix(cuu);
      
      IVector xuEn = sel.getXVector();
      assembler.setXu(sel.getXVector());

      sel.setAMatrix(assembler.getCpu());
      sel.setXVector(assembler.getXu());
      sel.solverB();
      sel.subFromBVector(assembler.getEu());
      sel.addToBVector(this.getCppXp());
      // Subtracting possibles dual variables previously set.
      sel.subFromBVector(assembler.getNu());

      assembler.setNu(sel.getBVector());
      assembler.setXp();
      assembler.update();

      if (this.assembler.getModel() instanceof GFemModel || this.assembler.getModel() instanceof MfreeModel) {
        IVector desl = null;
        IVector desl1 = null;
        if (this.assembler.getModel() instanceof HpCloudModel) {
          desl = xuEn;
          IConsole.println("Displacement parameter = [" + xuEn + "]");
          desl1 = assembler.getX();
          IConsole.println("Displacement = [" + desl1 + "]");
        } else {
          desl = assembler.getX();
        }
        IVector forc = assembler.getE();
        IConsole.println("Force = [" + forc + "]");

        forc.add(assembler.getN());
        double strainEnergy = (desl.dot(forc)) / 2;
        int ngl = forc.getSize();
        System.out.println("Strain Energy = " + strainEnergy);
        System.out.println("Degrees of freedom = " + ngl);
      }

    } else {

      assembler.addLoading(loadCombination);

      sel.setBVector(new IVector(assembler.getSizeOfXp()));

      sel.subFromBVector(assembler.getEu());
      sel.addToBVector(this.getCppXp());
      // Subtracting possibles dual variables previously set.
      sel.subFromBVector(assembler.getNu());

      assembler.setNu(sel.getBVector());
      assembler.setXp();
      assembler.update();
    }
  }

  /**
   * Returns the Cup*Xp of this Assembler FemModel.
   * 
   * <p>The data is stored in the same order of equations.<br>
   * Ex.: CupXp[0] is related to equation -1.
   * @return The Cup*Xp of this Assembler FemModel.
   * @throws Exception (Added by Luciana, 08/07/07, in order to not break the execution when runned by web Service -
   *           substitution of system.exit)
   */
  private IVector getCupXp() throws Exception {
    IMatrix cup = assembler.getCup();
    IVector fed = new IVector(cup.getNumRow());
    fed.mul(cup, assembler.getXp());
    fed.negate();
    return (fed);
  }

  /**
   * Returns the Cpp*Xp of this Assembler FemModel.
   * 
   * <p>The data is stored in the same order of equations.<br>
   * Ex.: CppXp[0] is related to equation -1.
   * @return The Cpp*Xp of this Assembler FemModel.
   * @throws Exception (Added by Luciana, 08/07/07, in order to not break the execution when runned by web Service -
   *           substitution of system.exit)
   */
  private IVector getCppXp() throws Exception {
    IMatrix cpp = assembler.getCpp();
    IVector fed = new IVector(cpp.getNumRow());
    fed.mul(cpp, assembler.getXp());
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
   * Returns the sel.
   * @return the sel
   */
  public LinearEquationSystems getSel() {
    return sel;
  }

  /**
   * giveMeDisplacement.
   * @param b global coordinate
   * @param e1 is the element that b lies on it
   * @return Ivector.
   */
  public IVector giveMeDisplacement(double[] b, GFemElement e1) {
    double[] g = e1.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
    double[] nodalDisplacementOnDouble = e1.getStateVariables();
    IVector despilacement = null;
    IMatrix shapeFunction = ((EnrichedShape) e1.getShape()).getShapeFunction(g, e1);
    IMatrix cN = e1.getLocalCartesianNodalCoordsMatrix();
    IMatrix localDerivates = new IMatrix(IMatrix.identity(3));
    IMatrix shapeFunc = e1.getAnalysisModel().getStateVariablesOperator(localDerivates, shapeFunction, cN);
    int problemDimension = cN.getNumCol();
    //
    if (problemDimension == 2) {
      if (e1.getAnalysisModel() instanceof GFemReissnerMindlinPlate) {
        IVector nodalDisplacementOnDoubleVec = new IVector(nodalDisplacementOnDouble);
        despilacement = shapeFunc.mul(nodalDisplacementOnDoubleVec);
        //
      } else {
        IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
        for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
          nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
          nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
        }
        IMatrix shapeF = ((EnrichedShape) e1.getShape()).getShapeFunction(g, e1);
        despilacement = shapeF.mulDiagonal(nodalDisplacement);
      }
    } else if (problemDimension == 3) {
      IVector nodalDisplacementOnDoubleVec = new IVector(nodalDisplacementOnDouble);
      despilacement = shapeFunc.mul(nodalDisplacementOnDoubleVec);
    }
    return despilacement;
  }
  
  /**
   * @param dataManager
   */
  public void sendRemoteAssembler(DataManager dataManager) {
    try {
      registry = LocateRegistry.createRegistry(5099);
      RemoteDataManager stub = (RemoteDataManager) UnicastRemoteObject.exportObject(dataManager, 5099);
      registry.bind("solution", stub);
    } catch (Exception err) {
      System.out.println(err);
    }
  }
  
  /**
   * @return
   */
  public ArrayList<byte[]> getRemoteAssembler() {
    try {
      registry = LocateRegistry.getRegistry("localhost", 5099);
    } catch (RemoteException e) {
      e.printStackTrace();
    }
    try {
      for (String bindingName : registry.list()) {
        if (bindingName.equals("solution")) {
          RemoteDataManager stub = (RemoteDataManager) registry.lookup(bindingName);
          ArrayList<byte[]> rcv = stub.sendRemoteByte();
          return rcv;
        }
      }
    } catch (RemoteException | NotBoundException e) {
      e.printStackTrace();
    }
    return null;
  }
  
//  public void scatterDataManager(FemAssemblerParallel asb, int rank, int size) throws IOException {
//    
//    if (rank == 0) {
//      for (int i = 1; i < size; i++) {
//        byte[] send = asb.getDataManager().getData().get(i);
//        MPI.COMM_WORLD.Send(send, 0, send.length, MPI.BYTE, i, 1000);
//      }
//      asb.getDataManager().readData(asb.getDataManager().getData().get(0));
//      
//    } else {
//      Status status = MPI.COMM_WORLD.Probe(0, 1000);
//      int length = status.Get_count(MPI.BYTE);
//      byte[] data = new byte[length];
//      MPI.COMM_WORLD.Recv(data, 0, data.length, MPI.BYTE, 0, 1000);
//      asb.getDataManager().readData(data);
//    }
//    
//    
//   
//    
//  }
  
}