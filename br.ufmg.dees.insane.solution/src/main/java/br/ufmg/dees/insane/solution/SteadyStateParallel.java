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
import br.ufmg.dees.insane.assembler.ParallelAssembler;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.model.gfemmodel.shape.EnrichedShape;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.LinearEquationSystems;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.values.ValueCombination;

import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Observable;
import java.util.Observer;
import java.util.Scanner;

/**
 * A class representing a Parallel Steady State solution.
 */
public class SteadyStateParallel extends ParallelSolution implements Observer, Serializable {

  private static final long serialVersionUID = 1L;

  private final LinearEquationSystems sel = new LinearEquationSystems();
  private ParallelAssembler assembler;
  private LoadCombination loadCombination;
  private ValueCombination restraintCombination;
  
  @Override
  public Assembler getAssembler() {
    return this.assembler;
  }

  @Override
  public void setAssembler(Assembler asb) {
    long t1, t2, t3;
    
    this.assembler = (ParallelAssembler) asb;
    this.assembler.init();
    int cores = 24;
    //int cores = Runtime.getRuntime().availableProcessors();
    ArrayList<ArrayList<Node>> domainNodeList = new ArrayList<ArrayList<Node>>();
    ArrayList<ArrayList<Element>> domainElementList = new ArrayList<ArrayList<Element>>();
    t1 = System.nanoTime();
    assembler.partitionDomains(cores, domainNodeList, domainElementList);
    t1 = System.nanoTime() - t1;
    
    t2 = System.nanoTime();
    assembler.numberDomainsEquations(domainNodeList);
    t2 = System.nanoTime() - t2;
    
    this.dataManager.setNodeList(domainNodeList);
    this.dataManager.setElementList(domainElementList);
    this.dataManager.setSize(domainNodeList.size());
    
    try {
      t3 = System.nanoTime();
      this.dataManager.serializeDomains(this);
      t3 = System.nanoTime() - t3;
      System.out.println("<SetAssembler: " + t1 + ", " + t2 + ", " + t3);
    } catch (IOException e) {
      e.printStackTrace();
    }
    
    
  }

  public void setAssemblerParallel(ParallelAssembler asb) {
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
  
  /**
   * Solves the discretized equation Ax" + Bx' + Cx = R - F in parallel.
   * @throws Exception excpetion
   */
  public void executeParallel() throws Exception {
    long start, end;
    if (assembler.getSizeOfXuGlobal() != 0) {
      LinearEquationSystems sel = new LinearEquationSystems(this.getSolverType());
      assembler.addLoading(loadCombination);
      
      //Assembling vector of forces
      start = System.nanoTime();
      IVector b = assembler.getNp();
      sel.setBVector(b);
      sel.addToBVector(assembler.getEp());
      sel.addToBVector(this.getCupXp());
      end = System.nanoTime();
      ParallelSolutionApplication.tempos.add(end - start);
      
      //Assembling Cuu
      start = System.nanoTime();
      IMatrix cuu = assembler.getCuu();
      end = System.nanoTime();
      ParallelSolutionApplication.tempos.add(end - start);
      
      sel.setAMatrix(cuu);
     
      start = System.nanoTime();
      sel.solveEquations();
      end = System.nanoTime();
      ParallelSolutionApplication.tempos.add(end - start);
      
      assembler.setXu(sel.getXVector());

      start = System.nanoTime();
      if (assembler.getSizeOfXpLocal() > 0) {
        sel.setAMatrix(assembler.getCpu());
        sel.setXVector(assembler.getXu());
        sel.solverB();
       
        sel.subFromBVector(assembler.getEu());
        sel.addToBVector(this.getCppXp());
        // Subtracting possibles dual variables previously set.
        sel.subFromBVector(assembler.getNu());

   
        assembler.setNu(sel.getBVector());
        assembler.setXp();
        
      }
      ParallelSolutionApplication.tempos.add(System.nanoTime() - start);
    } else {
      
    }
    
  //Serializing Results
    start = System.nanoTime();
    dataManager.serializeResults(this.assembler.getModel());
    end = System.nanoTime();
    ParallelSolutionApplication.tempos.add(end - start);
    
  }
  
  @Override
  public void execute() throws Exception {
    long start;
    long t1, t2, t3, t4;
    start = System.nanoTime();
    this.dataManager.sendSerializedDomains();
    t1 = System.nanoTime() - start;
    
    start = System.nanoTime();
    this.startParallelApplication();
    t2 = System.nanoTime() - start;
    
    start = System.nanoTime();
    dataManager.deserializeResults(this.assembler.getModel());
    t3 = System.nanoTime() - start;
    
    start = System.nanoTime();
    assembler.update();
    t4 = System.nanoTime() - start;
    System.out.println("<ExecuteSteps: " + t1 + ", " + t2 + ", " + t3 + ", " + t4);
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
  
  /**Method to redirect Input/Output from a Process started by ProcessBuilder.
   * @param src source of the stream
   * @param dest type of printstream
   */
  private static void inheritIo(final InputStream src, final PrintStream dest) {
    new Thread(new Runnable() {
      @SuppressWarnings("resource")
      public void run() {
        Scanner sc = new Scanner(src);
        while (sc.hasNextLine()) {
          dest.println(sc.nextLine());
        }
      }
    }).start();
  }

  public void startParallelApplication() {
    int cores = this.dataManager.getSize();
    String javaExec = System.getenv("JAVA_HOME").concat("/bin/java");
    String libjsig = System.getenv("JAVA_HOME").concat("/lib/amd64/libjsig.so");
    //Tags in case of error on jni "-XX:+HeapDumpOnOutOfMemoryError", "-Xcheck:jni"
    try {
      ProcessBuilder pb = new ProcessBuilder();
      //pb.environment().put("LD_PRELOAD", libjsig);
      pb.environment().put("LD_PRELOAD", "/usr/java/jdk1.8.0_201/jre/lib/amd64/libjsig.so");
      /*pb.command("/home/gabriela/Programas/openmpi/bin/mpirun", "-hostfile", "/home/gabriela/hostfile",
          "-np", "1", "" + javaExec, 
          "-agentlib:jdwp=transport=dt_socket,server=y,suspend=y,address=1040",
          "-Djava.library.path=/home/gabriela/git/insane/br.ufmg.dees.insane.util/src/main/resources/br/ufmg/dees/insane/util/libies_linux_x64",
          "-jar", "/home/gabriela/Desktop/solutionapp2.jar", ":",
          "-np", "1", "" + javaExec, 
          "-agentlib:jdwp=transport=dt_socket,server=y,suspend=y,address=1041",          
          "-Djava.library.path=/home/gabriela/git/insane/br.ufmg.dees.insane.util/src/main/resources/br/ufmg/dees/insane/util/libies_linux_x64",
          "-jar", "/home/gabriela/Desktop/solutionapp2.jar", ":",
          "-np", "1", "" + javaExec,
          "-agentlib:jdwp=transport=dt_socket,server=y,suspend=y,address=1042", 
          "-Djava.library.path=/home/gabriela/git/insane/br.ufmg.dees.insane.util/src/main/resources/br/ufmg/dees/insane/util/libies_linux_x64",
          "-jar", "/home/gabriela/Desktop/solutionapp2.jar")
      
      /*pb.command("/home/gabriela/Programas/openmpi/bin/mpirun", "-hostfile", "/home/gabriela/hostfile",
          "-np", "1", "" + javaExec, 
          "-agentlib:jdwp=transport=dt_socket,server=y,suspend=y,address=1040",
          "-Djava.library.path=/home/gabriela/git/insane2/br.ufmg.dees.insane.util/src/resources/br/ufmg/dees/insane/util/libies_linux",
          "-jar", "/home/gabriela/Desktop/solutionapp2.jar", ":",
          "-np", "1", "" + javaExec, 
          "-agentlib:jdwp=transport=dt_socket,server=y,suspend=y,address=1041",          
          "-Djava.library.path=/home/gabriela/git/insane2/br.ufmg.dees.insane.util/src/resources/br/ufmg/dees/insane/util/libies_linux",
          "-jar", "/home/gabriela/Desktop/solutionapp2.jar", ":",
          "-np", "1", "" + javaExec,
          "-agentlib:jdwp=transport=dt_socket,server=y,suspend=y,address=1042", 
          "-Djava.library.path=/home/gabriela/git/insane2/br.ufmg.dees.insane.util/src/resources/br/ufmg/dees/insane/util/libies_linux",
          "-jar", "/home/gabriela/Desktop/solutionapp2.jar", ":",
          "-np", "1", "" + javaExec, 
          "-agentlib:jdwp=transport=dt_socket,server=y,suspend=y,address=1043",
          "-Djava.library.path=/home/gabriela/git/insane2/br.ufmg.dees.insane.util/src/resources/br/ufmg/dees/insane/util/libies_linux",
          "-jar", "/home/gabriela/Desktop/solutionapp2.jar");
      
      
       "btl_tcp_if_exclude","eth0:0","--mca", "oob_tcp_if_exclude", "eth0:0",
      /*pb.command("/home/gabriela/Programas/openmpi/bin/mpirun", "-hostfile", "/home/gabriela/hostfile",
          "-np", "1", "" + javaExec, 
          "-Djava.library.path=/home/gabriela/git/insane2/br.ufmg.dees.insane.util/src/resources/br/ufmg/dees/insane/util/libies_linux",
          "-jar", "/home/gabriela/Desktop/solutionapp.jar", ":",
          "-np", "1", "" + javaExec, 
          "-Djava.library.path=/home/gabriela/git/insane2/br.ufmg.dees.insane.util/src/resources/br/ufmg/dees/insane/util/libies_linux",
          "-jar", "/home/gabriela/Desktop/solutionapp.jar", ":",
          "-np", "1", "" + javaExec, 
          "-Djava.library.path=/home/gabriela/git/insane2/br.ufmg.dees.insane.util/src/resources/br/ufmg/dees/insane/util/libies_linux",
          "-jar", "/home/gabriela/Desktop/solutionapp.jar", ":","-np", "1", "" + javaExec, 
          "-Djava.library.path=/home/gabriela/git/insane2/br.ufmg.dees.insane.util/src/resources/br/ufmg/dees/insane/util/libies_linux",
          "-jar", "/home/gabriela/Desktop/solutionapp.jar")*/
      
      
      pb.command("/home/gabriela/programas/openmpi/bin/mpirun", "--hostfile", "/home/gabriela/hostfile",
          "--mca", "btl", "self,vader,tcp",
          "-np", "" + cores, "" + javaExec, 
          "-Xmx4g",
          "-Djava.library.path=/home/gabriela/git/insane/br.ufmg.dees.insane.util/src/main/resources/br/ufmg/dees/insane/util/libies_linux_xeon",
          "-jar", "/home/gabriela/solutionapp.jar")
          
          
     /*pb.command("/home/gabriela/Programas/openmpi/bin/mpirun", "--hostfile",
              "/home/gabriela/hostfile","-np", "" + cores, "" + javaExec,
              "-Djava.library.path=/home/gabriela/git/insane/br.ufmg.dees.insane.util/src/main/resources/br/ufmg/dees/insane/util/libies_linux_x64",
              "-Dfile.encoding=UTF-8",
              "-classpath", "/usr/lib/jvm/java-8-oracle/jre/lib/resources.jar:/usr/lib/jvm/java-8-oracle/jre/lib/rt.jar:/usr/lib/jvm/java-8-oracle/jre/lib/jsse.jar:/usr/lib/jvm/java-8-oracle/jre/lib/jce.jar:/usr/lib/jvm/java-8-oracle/jre/lib/charsets.jar:/usr/lib/jvm/java-8-oracle/jre/lib/jfr.jar:/usr/lib/jvm/java-8-oracle/jre/lib/ext/cldrdata.jar:/usr/lib/jvm/java-8-oracle/jre/lib/ext/zipfs.jar:/usr/lib/jvm/java-8-oracle/jre/lib/ext/nashorn.jar:/usr/lib/jvm/java-8-oracle/jre/lib/ext/sunjce_provider.jar:/usr/lib/jvm/java-8-oracle/jre/lib/ext/sunpkcs11.jar:/usr/lib/jvm/java-8-oracle/jre/lib/ext/sunec.jar:/usr/lib/jvm/java-8-oracle/jre/lib/ext/jfxrt.jar:/usr/lib/jvm/java-8-oracle/jre/lib/ext/dnsns.jar:/usr/lib/jvm/java-8-oracle/jre/lib/ext/jaccess.jar:/usr/lib/jvm/java-8-oracle/jre/lib/ext/localedata.jar:/home/gabriela/git/insane2/br.ufmg.dees.insane.solution/target/classes:/home/gabriela/git/insane2/br.ufmg.dees.insane.analysismodel/target/test-classes:/home/gabriela/git/insane2/br.ufmg.dees.insane.analysismodel/target/classes:/home/gabriela/git/insane2/br.ufmg.dees.insane.util/target/test-classes:/home/gabriela/git/insane2/br.ufmg.dees.insane.util/target/classes:/home/gabriela/git/insane2/br.ufmg.dees.insane.images/target/classes:/home/gabriela/.m2/repository/junit/junit/4.12/junit-4.12.jar:/home/gabriela/.m2/repository/org/hamcrest/hamcrest-core/1.3/hamcrest-core-1.3.jar:/home/gabriela/.m2/repository/com/googlecode/matrix-toolkits-java/mtj/1.0.4/mtj-1.0.4.jar:/home/gabriela/.m2/repository/net/sourceforge/f2j/arpack_combined_all/0.1/arpack_combined_all-0.1.jar:/home/gabriela/.m2/repository/com/github/fommil/netlib/core/1.1.2/core-1.1.2.jar:/home/gabriela/.m2/repository/com/github/fommil/netlib/netlib-native_ref-osx-x86_64/1.1/netlib-native_ref-osx-x86_64-1.1-natives.jar:/home/gabriela/.m2/repository/com/github/fommil/netlib/native_ref-java/1.1/native_ref-java-1.1.jar:/home/gabriela/.m2/repository/com/github/fommil/jniloader/1.1/jniloader-1.1.jar:/home/gabriela/.m2/repository/com/github/fommil/netlib/netlib-native_ref-linux-x86_64/1.1/netlib-native_ref-linux-x86_64-1.1-natives.jar:/home/gabriela/.m2/repository/com/github/fommil/netlib/netlib-native_ref-linux-i686/1.1/netlib-native_ref-linux-i686-1.1-natives.jar:/home/gabriela/.m2/repository/com/github/fommil/netlib/netlib-native_ref-win-x86_64/1.1/netlib-native_ref-win-x86_64-1.1-natives.jar:/home/gabriela/.m2/repository/com/github/fommil/netlib/netlib-native_ref-win-i686/1.1/netlib-native_ref-win-i686-1.1-natives.jar:/home/gabriela/.m2/repository/com/github/fommil/netlib/netlib-native_ref-linux-armhf/1.1/netlib-native_ref-linux-armhf-1.1-natives.jar:/home/gabriela/.m2/repository/com/github/fommil/netlib/netlib-native_system-osx-x86_64/1.1/netlib-native_system-osx-x86_64-1.1-natives.jar:/home/gabriela/.m2/repository/com/github/fommil/netlib/native_system-java/1.1/native_system-java-1.1.jar:/home/gabriela/.m2/repository/com/github/fommil/netlib/netlib-native_system-linux-x86_64/1.1/netlib-native_system-linux-x86_64-1.1-natives.jar:/home/gabriela/.m2/repository/com/github/fommil/netlib/netlib-native_system-linux-i686/1.1/netlib-native_system-linux-i686-1.1-natives.jar:/home/gabriela/.m2/repository/com/github/fommil/netlib/netlib-native_system-linux-armhf/1.1/netlib-native_system-linux-armhf-1.1-natives.jar:/home/gabriela/.m2/repository/com/github/fommil/netlib/netlib-native_system-win-x86_64/1.1/netlib-native_system-win-x86_64-1.1-natives.jar:/home/gabriela/.m2/repository/com/github/fommil/netlib/netlib-native_system-win-i686/1.1/netlib-native_system-win-i686-1.1-natives.jar:/home/gabriela/.m2/repository/net/sourceforge/parallelcolt/parallelcolt/0.10.0/parallelcolt-0.10.0.jar:/home/gabriela/.m2/repository/net/sourceforge/jplasma/jplasma/1.2.0/jplasma-1.2.0.jar:/home/gabriela/.m2/repository/net/sourceforge/jplasma/core-lapack/0.1/core-lapack-0.1.jar:/home/gabriela/.m2/repository/net/sourceforge/jtransforms/jtransforms/2.4.0/jtransforms-2.4.0.jar:/home/gabriela/.m2/repository/net/sourceforge/csparsej/csparsej/1.1.1/csparsej-1.1.1.jar:/home/gabriela/.m2/repository/net/sourceforge/parallelcolt/optimization/1.0/optimization-1.0.jar:/home/gabriela/.m2/repository/com/googlecode/netlib-java/netlib-java/0.9.3/netlib-java-0.9.3.jar:/home/gabriela/.m2/repository/com/github/rwl/JKLU/1.0.0/JKLU-1.0.0.jar:/home/gabriela/.m2/repository/com/github/rwl/BTFJ/1.0.1/BTFJ-1.0.1.jar:/home/gabriela/.m2/repository/com/github/rwl/AMDJ/1.0.1/AMDJ-1.0.1.jar:/home/gabriela/.m2/repository/com/github/rwl/COLAMDJ/1.0.1/COLAMDJ-1.0.1.jar:/home/gabriela/.m2/repository/insane-jni/flame/1.0/flame-1.0.jar:/home/gabriela/.m2/repository/insane-jni/metis/5.1/metis-5.1.jar:/home/gabriela/.m2/repository/insane-jni/suitesparse/umfpack/5.3.0/umfpack-5.3.0.jar:/home/gabriela/git/insane2/br.ufmg.dees.insane.util/src/jar/petsc.jar:/home/gabriela/git/insane2/br.ufmg.dees.insane.assembler/target/test-classes:/home/gabriela/git/insane2/br.ufmg.dees.insane.assembler/target/classes:/home/gabriela/git/insane2/br.ufmg.dees.insane.materialmedia/target/test-classes:/home/gabriela/git/insane2/br.ufmg.dees.insane.materialmedia/target/classes:/home/gabriela/git/insane2/br.ufmg.dees.insane.continuouspointmodel/target/test-classes:/home/gabriela/git/insane2/br.ufmg.dees.insane.continuouspointmodel/target/classes:/home/gabriela/git/insane2/br.ufmg.dees.insane.model/target/test-classes:/home/gabriela/git/insane2/br.ufmg.dees.insane.model/target/classes:/home/gabriela/git/insane2/br.ufmg.dees.insane.geometry/target/classes:/home/gabriela/Programas/openmpi/lib/mpi.jar", 
              "br.ufmg.dees.insane.solution.ParallelSolutionApplication")*/
          
      /*pb.command("/home/gabriela/programas/openmpi/bin/mpirun", "--hostfile","/home/gabriela/hostfile",
          "--mca", "btl", "self,vader,tcp",
          "-np","1","" + javaExec, 
          "-agentlib:jdwp=transport=dt_socket,server=y,suspend=y,address=1040",
          "-Djava.library.path=/home/gabriela/git/insane/br.ufmg.dees.insane.util/src/main/resources/br/ufmg/dees/insane/util/libies_linux_xeon",
          "-jar", "/home/gabriela/solutionapp.jar", ":",
          "-np","1", "" + javaExec, 
          "-agentlib:jdwp=transport=dt_socket,server=y,suspend=y,address=1041",
          "-Djava.library.path=/home/gabriela/git/insane/br.ufmg.dees.insane.util/src/main/resources/br/ufmg/dees/insane/util/libies_linux_xeon",
          "-jar", "/home/gabriela/solutionapp.jar"
          )*/
      .redirectErrorStream(true);
      Process p = pb.start();
      inheritIo(p.getInputStream(), System.out);
      inheritIo(p.getErrorStream(), System.err);
      //while(p.isAlive()){}
      p.waitFor();
      
    } catch (Exception e) {
      String err = "Erro de Leitura de Dados.\n" + e.getMessage();
      System.out.println(err);
    }
  }
  
}