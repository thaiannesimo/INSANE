package br.ufmg.dees.insane.solution.step;

import br.ufmg.dees.insane.assembler.PhaseFieldAssembler;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.PhaseFieldStaggeredConstitutiveModel;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.LinearEquationSystems;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
/**
 * This class overrides the convergePhaseField method in order to use the Bound-constrained solution.
 * @author Rafael Bayao
 * @since May, 2021
 */

public class PhaseFieldBoundConstrainedNewtonRaphsonStaggeredSolver extends PhaseFieldStandardNewtonRaphsonStaggeredSolver {


  private static final long serialVersionUID = 1L;
  
  //=== helpers de CSV ===
  private static final Object CSV_LOCK = new Object();
  private static final Path LOG_DIR = Paths.get(System.getProperty("user.home"), "phasefield-logs");
  private static final Path SUMMARY_CSV = LOG_DIR.resolve("convergence_summary_PhaseFieldBoundConstrained.csv");
  private static final Path ITER_CSV    = LOG_DIR.resolve("convergence_iterations_PhaseFieldBoundConstrained.csv");
  
  //Stock the index of the corresponding set 
  private ArrayList<Integer> activeSetIndex = new ArrayList<>();
  private ArrayList<Integer> inactiveSetIndex = new ArrayList<>();
  
  private IVector inactiveFFi;
  private IMatrix inactiveCuuFi;
  private IVector inactiveDxFi;
  private IVector restrictedFFi;
  private IVector stageXFi;
  
  private static final double ZERO = 1E-15;
    
  
  public PhaseFieldBoundConstrainedNewtonRaphsonStaggeredSolver() {
    super();
    PhaseFieldStaggeredConstitutiveModel.historicSolver = false;
  }  
  
  @Override
  public void execute() throws Exception {
    //Store the GlobalIteration value of Xfi, in order to define the lower bound
    stageXFi = ((PhaseFieldAssembler) assembler).getXufi();
    super.execute();
  }


  @Override
  protected void convergePhaseField() throws Exception {
    
    // cria arquivos com cabeçalho na 1ª vez
    ensureCsvWithHeader(SUMMARY_CSV, "step, inter_proc,timestamp,invocation_id,converged,iterations,total_ms");
    ensureCsvWithHeader(ITER_CSV,    "step, inter_proc,timestamp,invocation_id,iteration,iter_ms");

    final String invocationId = UUID.randomUUID().toString();
    final long tStart = System.nanoTime();
    int itersUsed = 0;
    boolean convergedThisCall = false;

    for (int i = 0; i < numMaxIterations; i++) {
      long iterStart = System.nanoTime();  // <<< INICIALIZA AQUI, ANTES DE QUALQUER TRY
      try {
      //Reset the Active and Inactive index
      this.cleanSetsIndexes();
      
      // iterations phase field
      xFi = ((PhaseFieldAssembler) assembler).getXufi();
      initialXFi = xFi;
      dxFi = new IVector(xFi.getSize());
      fFi = new IVector(xFi.getSize());
      fFi = ((PhaseFieldAssembler) assembler).getPfFp();
      
      //Select the sets' indexes and stores
      this.computeSetsIndexes(stageXFi.getVector());

      //if inactiveSetIndex.isEmpty() there is no values to calculate
      if (inactiveSetIndex.isEmpty()) {
        convResultFi = true;
        this.hasChanged();
        this.setChanged();
        this.notifyObservers();
        this.initialXFi = this.xFi;
        currentIterationFi = 1;
        return;
      }
      
      cuuFi = ((PhaseFieldAssembler) assembler).getPfIncrementalCuu();

      //Remove the values that corresponds to active index

      inactiveFFi = getInactiveVector(fFi);
      //Remove lines and columns that corresponds to active index
      inactiveCuuFi = getInactiveMatrix(cuuFi);
      
      // calculating dxFi for inactive values 
      this.getDxFi();

      IVector dSearch = mergeSets(inactiveDxFi);
      
      //Initiate the live search solver with the value to lower
      BacktrackingArmijoLineSearch lineSearch = new BacktrackingArmijoLineSearch(restrictionOperator(fFi).norm());
      do {
        //Get the next lambda for the line search
        double lambda = lineSearch.getLambda();
        
        //Perform the line search
        this.lineSearchStep(lambda, dSearch);
        
        //Set the line search step value
        lineSearch.setFdx(restrictedFFi.norm());
        
        //Checks convergence
        if (lineSearch.checkConvergence()) {
          dxFi = dSearch.scale2(lambda);
          break;
        }
        
      //Updates lambda
      } while (lineSearch.updateLambda());
      
      //Get values from steepest descent (in case it don't converge)
      if (!lineSearch.isConvergence()) {
        double lambda = lineSearch.getSteepestLambda();
        
        this.lineSearchStep(lambda, dSearch);
        
        dxFi = dSearch.scale2(lambda);
      }
      
      //Check local convergence
      this.setFiConvergence();
      
      this.hasChanged();
      this.setChanged();
      this.notifyObservers();
      
      } catch (Exception e) {
        // registra stacktrace, mas ainda assim mede e loga o tempo da iteração
        e.printStackTrace();
    } finally {
        // mede e grava o tempo da iteração SEMPRE
        long iterMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - iterStart);
        itersUsed = i + 1;
        try {
            String rowIter = String.join(",",
                    Integer.toString(this.stepCount),
                    Integer.toString(this.getCurrentIteration()),
                    Instant.now().toString(),
                    invocationId,
                    Integer.toString(itersUsed),
                    Long.toString(iterMs)
            );
            appendCsvRow(ITER_CSV, rowIter);
        } catch (IOException ioe) {
            ioe.printStackTrace();
        }
    }
      
      if (!convResultFi) {
        currentIterationFi++;
        if (currentIterationFi == 80) {
          System.out.println("deu 80");
        }
      } else {
        this.initialXFi = this.xFi;
        currentIterationFi = 1;
        return;
      }
    }
    System.out.println("estorou iteraçoes");
    // resumo da invocação (total)
    long totalMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - tStart);
    try {
        String rowSum = String.join(",",
              Integer.toString(this.stepCount),
                Integer.toString(this.getCurrentIteration()),
                Instant.now().toString(),
                invocationId,
                Boolean.toString(convergedThisCall),
                Integer.toString(itersUsed),
                Long.toString(totalMs)
        );
        appendCsvRow(SUMMARY_CSV, rowSum);
    } catch (IOException ioe) {
        ioe.printStackTrace();
    }
  }


  /**
   * Perform a line search iteration and updates xFi, fFi and restrictedFFi.
   * @param lambda the scalar of search
   * @param dSearch the direction of search
   * @throws Exception getPfFp
   */
  private void lineSearchStep(double lambda, IVector dSearch) throws Exception {
    //Scales the search direction with the scalar
    IVector dSearchj = dSearch.scale2(lambda);
    
    //Sum with the initial X from local iteration
    xFi = initialXFi.add2(dSearchj);
    
    //Project XFi to between bounds
    this.projectorOperator(stageXFi);
    
    ((PhaseFieldAssembler) assembler).setXufi(xFi);
    fFi = ((PhaseFieldAssembler) assembler).getPfFp();
    
    //Eliminates residue values that don't contribute to convergence
    restrictedFFi = restrictionOperator(fFi);
  }


  /**
   * Eliminates index that don't contribute to residue convergence.
   * @param residue the fFi
   * @return fteta the retricted fFi
   */
  private IVector restrictionOperator(IVector residue) {
    IVector fteta = (IVector) residue.clone();

    for (int i = 0; i < xFi.getSize(); i++) {
      //Elements that are in upper bound and the residue is > 0
      if (isZero(xFi.getElement(i) - 1)) {
        fteta.setElement(i, Math.min(fFi.getElement(i), 0));
      //Elements that are in lower bound and the residue is < 0
      } else if (isZero(xFi.getElement(i) - stageXFi.getElement(i))) {
        fteta.setElement(i, Math.max(fFi.getElement(i), 0));
      //The rest of the elements won't change
      }  else {
        continue;
      }
    }
    
    return fteta;
  }


  /**
   * Project xFi to the bounds.
   * @param stageXFi the lower bound
   */
  private void projectorOperator(IVector stageXFi) {
    for (int i = 0; i < stageXFi.getSize(); i++) {
      if (xFi.getElement(i) > 1) {
        xFi.setElement(i, 1);
      } else if (xFi.getElement(i) < stageXFi.getElement(i)) {
        xFi.setElement(i, stageXFi.getElement(i));
      }
    }
    
  }


  private IVector mergeSets(IVector v) {
    IVector v1 = new IVector(xFi.getSize());
    
    int counter = 0;
    for (Integer i : inactiveSetIndex) {
      v1.setElement(i, inactiveDxFi.getElement(counter));
      counter++;
    }
    return v1;
  }


  private IMatrix getInactiveMatrix(IMatrix m) {
    
    //Transformation from ArrayList to int[]
    int[] activeSetIndexArr = new int[activeSetIndex.size()];
    for (int i = 0; i < activeSetIndex.size(); i++) {
      activeSetIndexArr[i] = activeSetIndex.get(i);
    }
    
    IMatrix inactiveMatrix;
    
    inactiveMatrix = m.delRow(activeSetIndexArr);
    inactiveMatrix = inactiveMatrix.delCol(activeSetIndexArr);
    
    return inactiveMatrix;
  }


  private IVector getInactiveVector(IVector v) {
    IVector inactiveVector = (IVector) v.clone();
    
    //Transformation from ArrayList to int[]
    int[] activeFilter = new int[activeSetIndex.size()];
    for (int i = 0; i < activeFilter.length; i++) {
      activeFilter[i] = activeSetIndex.get(i);
    }
    
    inactiveVector.reduceOrder(activeFilter);
    
    return inactiveVector;
  }


  /**
   * Populate the ArrayLists with corresponding active and inactive indexes.
   * @param stageXFi the lower bound
   */
  private void computeSetsIndexes(double[] stageXFi) {
    double[] doubleXFi = xFi.getVector();
    double[] doubleFFi = fFi.getVector();

    
    for (int i = 0; i < doubleXFi.length; i++) {
      //Upper bound: xFi >= 1 AND fFi >= 0
      if (this.isZero(1 - doubleXFi[i]) || doubleXFi[i] > 1) {
        if (doubleFFi[i] > 0 || this.isZero(doubleFFi[i])) {
          activeSetIndex.add(i);
          continue;
        }
      //Lower bound: xFi <= stageFi AND fFi <= 0
      } else if (this.isZero(doubleXFi[i] - stageXFi[i]) || doubleXFi[i] < stageXFi[i]) {
        if (doubleFFi[i] < 0 || this.isZero(doubleFFi[i])) {
          activeSetIndex.add(i);
          continue;
        }
      }
      inactiveSetIndex.add(i);
    }
  }


  /**
   * Check if a double corresponds to 0.
   * @param value to compare
   * @return boolean is 0
   */
  private boolean isZero(double value) {
    double aux = Math.abs(value);
    return aux <= PhaseFieldBoundConstrainedNewtonRaphsonStaggeredSolver.ZERO;
  }


  /**
   * Clean the Arrays of indexes.
   */
  private void cleanSetsIndexes() {
    this.activeSetIndex.clear();
    this.inactiveSetIndex.clear();
  }


  @Override
  protected void getDxFi() {
    LinearEquationSystems sel = new LinearEquationSystems(this.solverType);
    sel.setSystem(inactiveCuuFi, inactiveFFi);
    sel.solveEquations();
    inactiveDxFi = sel.getXVector();
  }


  @Override
  public void setFiConvergence() {
    convResultFi = restrictedFFi.norm() < tolerance;
    DecimalFormat fmt = new DecimalFormat();
    DecimalFormatSymbols fsym = new DecimalFormatSymbols();
    fsym.setDecimalSeparator('.');
    fmt.setDecimalFormatSymbols(fsym);
    fmt.applyPattern("0.0000E00");
    System.out.println("LF = " + fmt.format(loadFactorTotal) + ", G. Ite. = " + currentGlobalIteration + 
        ", PF Ite.    = " + currentIterationFi + ", PF. Error = " + fmt.format(restrictedFFi.norm()));
  }



  
  private static void ensureCsvWithHeader(Path path, String header) throws IOException {
     if (!Files.exists(path)) {
         Files.createDirectories(path.getParent());
         try (BufferedWriter w = Files.newBufferedWriter(path, StandardCharsets.UTF_8,
                 StandardOpenOption.CREATE, StandardOpenOption.WRITE)) {
             w.write(header);
             w.newLine();
         }
     }
  }
  
  private static void appendCsvRow(Path path, String row) throws IOException {
     synchronized (CSV_LOCK) {
         try (BufferedWriter w = Files.newBufferedWriter(path, StandardCharsets.UTF_8,
                 StandardOpenOption.CREATE, StandardOpenOption.APPEND, StandardOpenOption.WRITE)) {
             w.write(row);
             w.newLine();
         }
     }
  }  
  
    
}
