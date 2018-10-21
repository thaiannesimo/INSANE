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

package br.ufmg.dees.insane.solution.step;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.assembler.GFemAssembler;
import br.ufmg.dees.insane.continuouspointmodel.ContinuousPointModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.UcmMultipleLoadingFunction;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.UnifiedConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.ElastoPlasticConstitutiveModelFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.UnifiedConstitutiveModelFilter;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.localizationanalysis.CartesianParametrization;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.materialpoint.MaterialPoint;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.solution.iterativestrategy.IterativeStrategy;
import br.ufmg.dees.insane.solution.iterativestrategy.LoadControl;
import br.ufmg.dees.insane.solution.solveradapter.SolverAdapter;
import br.ufmg.dees.insane.util.linearalgebra.FlameMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.LinearEquationSystems;
import br.ufmg.dees.insane.util.linearalgebra.SkylineMatrix;
import br.ufmg.dees.insane.util.linearalgebra.SparseMatrix;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;
import java.util.ListIterator;
import java.util.Observable;

/**
 * A class defining a Standard Newton-Raphson.
 * @author Jamile Fuina, Roque Pitangueira, Samuel Penna
 * @since March 2005, last modified August 2012
 */
public class StandardNewtonRaphson extends Observable implements Step, Cloneable, Serializable {

  private static final long serialVersionUID = 1L;

  public static final byte FORCE = 1;
  public static final byte DISPLACEMENT = 2;
  public static final byte BOTH = 3;

  protected Assembler assembler;
  protected int numMaxIterations;
  protected int currentIteration;
  protected double currentError;
  protected IVector dx;
  protected IVector x;
  protected IVector initialX;
  protected IVector dxp;
  protected IVector dxq;
  protected IVector p;
  protected IVector r;
  protected IVector constantLoad;
  protected IMatrix cuu;
  protected IVector f;
  protected IVector q;
  protected double loadFactorTotal;
  protected double initialLoadFactor;
  protected int numEq;
  protected double tolerance;
  protected IterativeStrategy is;
  protected boolean convResult;
  protected byte convType;
  protected byte equilibriumType = 1;
  protected int label;

  protected ToleranceControl toleranceControl = new ToleranceControl();
  protected SolverAdapter solverAdapter;
  protected double loadFactorMultiplier;

  protected int stepCount = 0;

  /**
   * Constructor method.
   */
  public StandardNewtonRaphson() {
    this.loadFactorTotal = 0.0;
    this.convResult = false;
    this.loadFactorMultiplier = 1.0;
  }

  /**
   * Constructor method.
   * @param numMaxIterations numMaxIterations
   * @param tolerance tolerance
   * @param convType convType
   */
  public StandardNewtonRaphson(int numMaxIterations, double tolerance, byte convType) {
    this.numMaxIterations = numMaxIterations;
    this.tolerance = tolerance;
    this.convType = convType;
    this.loadFactorTotal = 0.0;
    this.convResult = false;
    loadFactorMultiplier = 1.0;
  }

  @Override
  public void execute() throws Exception {
    int tempCount = 1;

    x = assembler.getXu();
    initialX = x;
    dx = new IVector(x.getSize());
    dxp = new IVector(x.getSize());
    dxq = new IVector(x.getSize());

    r = new IVector(getProportionalLoad());
    r.scale(loadFactorTotal);
    r.add(getConstantLoad());

    f = new IVector(r.getSize());
    q = new IVector(r.getSize());

    solverAdapter.setAssembler(assembler);
    solverAdapter.initIterationSolverVariables();

    stepCount++;

    currentIteration = 1;
    for (int j = 0; j < numMaxIterations; j++) {
      System.out.print(".");

      if (toleranceControl.isControled()) {
        tolerance = toleranceControl.getTolerance(tolerance, j);
      }

      if (equilibriumType == (byte) 1) {
        this.cuu = assembler.getIncrementalCuu();
      } else if (equilibriumType == (byte) 2) {
        this.cuu = assembler.getTotalCuu();
      } else if (equilibriumType == (byte) 3) {
        this.cuu = assembler.getCuu();
      } else {
        this.cuu = assembler.getIncrementalCuu();
      }

      // this.getXPXQ();
      this.getXpAndXq();

      double lf;
      if (currentIteration == 1) {
        if (!(is instanceof LoadControl) && is.getStep().getLabel() == 1) {
          lf = is.getStep().getLoadFactorMultiplier() * is.getPredictor();
        } else {
          lf = is.getPredictor();
        }
      } else {
        lf = is.getCorrector();
      }
      this.assignStepState(lf);

      this.f = assembler.getFp();

      q.sub(r, this.f);
      setConvergence();
      this.hasChanged();
      this.setChanged();
      this.notifyObservers();

      if (!convResult) {
        if (tempCount == 50) {
          tempCount = 0;
          System.out.println("\nStep = " + stepCount + "; Iter. = " + currentIteration + "; Error = " + currentError);
        }
        currentIteration++;
        tempCount++;
      } else {
        System.out.println("\nStep " + stepCount + " converged after " + currentIteration + " iter." + "\nLoad factor incr = " + (this.loadFactorTotal - this.initialLoadFactor)
            + "\nTotal load factor = " + this.loadFactorTotal + "\n");
        this.initialLoadFactor = this.loadFactorTotal;
        this.initialX = this.x;
       
        //checking strain localization
        ListIterator<Element> it_elem = this.getAssembler().getModel().getElementsList().listIterator();
        while(it_elem.hasNext()) {
          Element elm = it_elem.next();
          ListIterator<Degeneration> it_degen = elm.getDegenerations().listIterator();
          while(it_degen.hasNext()) {
            Degeneration degen = it_degen.next();
            Material mat = degen.getMaterial();
            AnalysisModel am = degen.getRepresentation().getAnalysisModel();
            HashMap<Object, Object> cv = degen.getRepresentation().getConstitutiveVariables();
            UnifiedConstitutiveModel cm = (UnifiedConstitutiveModel) degen.getRepresentation().getCm();
            UnifiedConstitutiveModelFilter cm_filter = ((UnifiedConstitutiveModel) degen.getRepresentation().getCm()).getFilter();
            
            Tensor secantOperator = cm_filter.getSecantTensor(am, mat, cv);
            
            //ajustes para fissuração distribuída em modelos planos
            double g12 = secantOperator.getValue(1, 2, 1, 2);
            secantOperator.setValue(1, 2, 1, 2, g12);
            secantOperator.setValue(1, 2, 2, 1, g12);
            secantOperator.setValue(2, 1, 1, 2, g12);
            secantOperator.setValue(2, 1, 2, 1, g12);
            
            //termos energeticamente inativos para dano isotrópico em modelos planos
            double a = secantOperator.getValue(1, 1, 1, 1);
            double b = secantOperator.getValue(1, 1, 2, 2);
            double c = secantOperator.getValue(1, 2, 1, 2);
            secantOperator.setValue(3, 3, 3, 3, a);
            secantOperator.setValue(1, 1, 3, 3, b);
            secantOperator.setValue(2, 2, 3, 3, b);
            secantOperator.setValue(3, 3, 1, 1, b);
            secantOperator.setValue(3, 3, 2, 2, b);
            secantOperator.setValue(1, 3, 1, 3, c);
            secantOperator.setValue(1, 3, 3, 1, c);
            secantOperator.setValue(2, 3, 2, 3, c);
            secantOperator.setValue(2, 3, 3, 2, c);
            secantOperator.setValue(3, 1, 1, 3, c);
            secantOperator.setValue(3, 1, 3, 1, c);
            secantOperator.setValue(3, 2, 2, 3, c);
            secantOperator.setValue(3, 2, 3, 2, c);
            
            /*IMatrix ct = degen.mountCt();
            boolean incipientWeakDiscontinuity2 = am.checksStrainLocalization(ct);*/
            
            Tensor tangentOperator;
            
            if(cm instanceof UcmMultipleLoadingFunction) {
              Tensor loadingGrad = new Tensor(cm_filter.getLoadingFunctionPotential(am, mat, cv));
              Tensor damageGrad = new Tensor(cm_filter.getInelasticPotential(am, mat, cv));
              Tensor hardSoft = cm_filter.getHardeningSofteningPotential(am, mat, cv);
              Tensor delta = new Tensor(damageGrad.mijvecnkl(loadingGrad));
              Tensor deltaL = new Tensor(hardSoft.nmdotnmijkl(delta));
              tangentOperator = new Tensor(secantOperator.add2(deltaL));
            } else {
              Tensor loadingGrad = new Tensor(cm_filter.getLoadingFunctionPotential(am, mat, cv));
              Tensor damageGrad = new Tensor(cm_filter.getInelasticPotential(am, mat, cv));
              double hardSoft = cm_filter.getHardeningSofteningPotential(am, mat, cv).getElement(0, 0);
              Tensor delta = new Tensor(damageGrad.ijveckl(loadingGrad));
              if (cm_filter instanceof ElastoPlasticConstitutiveModelFilter) {
                if (((Double) cv.get(ElastoPlasticConstitutiveModelFilter.PLASTIC_MULTIPLIER)) == 0.0) {
                  tangentOperator = new Tensor(secantOperator);
                } else {
                  Tensor aux = delta.scale2(hardSoft);
                  Tensor aux1 = secantOperator.add2(aux);
                  tangentOperator = new Tensor(aux1);
                }
              } else {
                tangentOperator = new Tensor(secantOperator.add2(delta.scale2(hardSoft)));
              }
            }
            
            CartesianParametrization cp = new CartesianParametrization();
                        
//            boolean incipientWeakDiscontinuity = cp.checkStrainLocalization(tangentOperator);
            boolean incipientWeakDiscontinuity = cp.checkPlaneElementMicroPolar(tangentOperator);
            
            //boolean incipientWeakDiscontinuity = cp.checkPlaneElementOrtiz1987(tangentOperator);
            
            //boolean incipientWeakDiscontinuity = cp.checkPlaneElement(tangentOperator);
            //boolean incipientWeakDiscontinuity2 = cp.checkPlaneElementAdapted(tangentOperator);
            
            degen.setDiscontinuitySurface("DISCONTINUITY_SURFACE", new IVector(3));
            if(incipientWeakDiscontinuity) {
              System.out.println("Localização detectada!!");
              System.out.println("Passo: "+stepCount);
              System.out.println("Elemento: "+elm.getLabel());
              System.out.println("Ponto de integração: "+degen.getLabel());
              System.out.println("Direção normal à superfície de descontinuidade: "+cp.getSurfaceDirection());
              degen.setDiscontinuitySurface("DISCONTINUITY_SURFACE", cp.getSurfaceDirection());
              //System.out.println("Direção normal à superfície de descontinuidade: "+cp.getAuxDirection());
            }
            /*if(incipientWeakDiscontinuity2) {
              System.out.println("=====Método Leandro======");
              System.out.println("Localização detectada!!");
              System.out.println("Passo: "+stepCount);
              System.out.println("Elemento: "+elm.getLabel());
              System.out.println("Ponto de integração: "+degen.getLabel());
            }*/
          }
            
            //======BEGIN_MICROPLANES=========
            
          /*ListIterator<MaterialPoint> it_mp = degen.getMaterialPoints().listIterator();
          while(it_mp.hasNext()) {
            MaterialPoint mp = it_mp.next();
            UnifiedConstitutiveModel cm = (UnifiedConstitutiveModel) mp.getCm();
            Material mat = mp.getMaterial();
            HashMap<Object, Object> cv = mp.getConstitutiveVariables();
            ContinuousPointModel cpm = mp.getContinuousPointModel();
            Tensor tangentOperator = cm.mountCtTensor(cpm, mat, cv);
            CartesianParametrization cp = new CartesianParametrization();
            boolean incipientWeakDiscontinuity = cp.checkStrainLocalization(tangentOperator);*/
             
             //========END_MICROPLANES=======
            
          //======BEGIN_PLANE_FORMULATION======
          
            /*if(incipientWeakDiscontinuity) {
              System.out.println("=====Método Tradicional======");
              System.out.println("Localização detectada!!");
              System.out.println("Passo: "+stepCount);
              System.out.println("Elemento: "+elm.getLabel());
              System.out.println("Ponto de integração: "+degen.getLabel());
              //System.out.println("Direção normal à superfície de descontinuidade: "+cp.getSurfaceDirection());
              System.out.println("Direção normal à superfície de descontinuidade: "+cp.getAuxDirection());
            }*/
            
           /* if(incipientWeakDiscontinuity2) {
              System.out.println("=====Método Leandro======");
              System.out.println("Localização detectada!!");
              System.out.println("Passo: "+stepCount);
              System.out.println("Elemento: "+elm.getLabel());
              System.out.println("Ponto de integração: "+degen.getLabel());
              //System.out.println("Direção normal à superfície de descontinuidade: "+cp.getSurfaceDirection());
              double norm = cp.getAuxDirection().norm();
              IVector n = cp.getAuxDirection().scale2(1/norm);
              System.out.println("Direção normal à superfície de descontinuidade: "+n);
              double x = Math.acos(n.getElement(0));
              double y = Math.asin(n.getElement(1));   
              System.out.println("Direção normal à superfície de descontinuidade: "+x+" "+y);
            }*/
          
          //========END_PLANE_FORMULATION=====*/
        }
        return;
      }
    }
  }
  
  /**
   * Evaluates XP and XQ.
   **/
  protected void getXpXq() {
    Thread[] threads = new Thread[2];
    threads[0] = new Thread() {
      @Override
      public void run() {
        dxp = solverAdapter.getXp(cuu, p);
      }
    };

    threads[1] = new Thread() {
      @Override
      public void run() {
        dxq = solverAdapter.getXq(cuu, q);
      }
    };

    try {
      for (int i = 0; i < 2; i++) {
        threads[i].start();
      }
      for (int i = 0; i < 2; i++) {
        threads[i].join();
      }
    } catch (Exception e) {
      e.printStackTrace();
    }

  }

  /**
   * Evaluates XP and XQ.
   **/
  protected void getXpAndXq() {
    if (cuu instanceof SkylineMatrix) { // LDL^T with skyline storage
      IVector x = new IVector(p);
      dxp = ((SkylineMatrix) this.cuu).ldltSolver(x, 3);
      x = new IVector(q);
      dxq = ((SkylineMatrix) this.cuu).ldltSolver(x, 2);
    } else if (cuu instanceof FlameMatrix) { // libFlame
      int n = p.getSize();
      double[] x = new double[n * 2];
      double[] b = new double[n * 2];
      // libFlame works with matrices stored as a contiguous vector of doubles.
      // Thus, copy p then q to the right hand side "matrix" b.
      // More, libFlame solves for multiple right hand sides.
      for (int i = 0; i < n; i++) {
        b[i] = p.getElement(i);
        b[n + i] = q.getElement(i);
      }
      x = ((FlameMatrix) cuu).flameSolve(b, x, n, 2);
      // The solution should now be placed in its right place.
      dxp = new IVector(n);
      dxq = new IVector(n);
      for (int i = 0; i < n; i++) {
        dxp.setElement(i, x[i]);
        dxq.setElement(i, x[n + i]);
      }
    } else if (cuu instanceof SparseMatrix) { // Sparse solver
      double[] w = new double[p.getSize()];
      if (assembler instanceof GFemAssembler) {
        w = ((SparseMatrix) cuu).babuskaSparseSolver(p.getVector(), w);
      } else {
        w = ((SparseMatrix) cuu).sparseSolver(p.getVector(), w);
      }
      dxp = new IVector(w);
      if (assembler instanceof GFemAssembler) {
        w = ((SparseMatrix) cuu).babuskaSparseSolver(q.getVector(), w);
      } else {
        w = ((SparseMatrix) cuu).sparseSolver(q.getVector(), w);
      }
      dxq = new IVector(w);
    } else { // LU with pivoting : the LU decomposition overwrites cuu
      IVector permutation = new IVector(this.cuu.getNumRow());
      this.cuu.ludOwr(permutation);
      dxp = new IVector(this.cuu.getNumRow());
      dxq = new IVector(this.cuu.getNumRow());
      dxp.ludBackSolve(this.cuu, p, permutation);
      dxq.ludBackSolve(this.cuu, q, permutation);
    }
  }

  @Override
  public IVector getXp() {
    dxp = this.solverAdapter.getXp(this.cuu, this.p);
    return dxp;
  }

  @Override
  public IVector getXq() throws Exception {
    dxq = this.solverAdapter.getXq(this.cuu, this.q);
    return dxq;
  }

  @Override
  public void assignStepState(double lambda) {
    solverAdapter.assignAndUpdateSolverVariables(lambda);
    dx.add(dxp.scale2(lambda), dxq);
    x.add(dx);
    assembler.setXu(x);
    r.add(p.scale2(lambda));
    loadFactorTotal += lambda;
  }

  @Override
  public boolean getConvergence() {
    return convResult;
  }

  @Override
  public void setConvergence() {
    Convergence conv = new Convergence(tolerance);
    if (convType == FORCE) {
      convResult = conv.checkConvergence(q, r);
    } else if (convType == DISPLACEMENT) {
      convResult = conv.checkConvergence(dx, x);
    } else if (convType == BOTH) {
      convResult = conv.checkConvergence(q, r) && conv.checkConvergence(dx, x);
    }
    this.currentError = conv.getError();
  }

  @Override
  public int getCurrentIteration() {
    return currentIteration;
  }

  @Override
  public int getNumMaxIterations() {
    return numMaxIterations;
  }

  @Override
  public void setNumMaxIterations(int numMi) {
    numMaxIterations = numMi;
  }

  /**
   * Returns the initialX.
   * @return the initialX
   */
  public IVector getInitialX() {
    return initialX;
  }

  /**
   * Sets the initialX.
   * @param initialX the initialX to set
   */
  public void setInitialX(IVector initialX) {
    this.initialX = initialX;
  }

  @Override
  public IVector getX() {
    return x;
  }

  /**
   * Sets the x.
   * @param x the x to set
   */
  public void setX(IVector x) {
    this.x = x;
  }

  @Override
  public IVector getDx() {
    return dx;
  }

  /**
   * Sets dx.
   * @param dx the dx to set
   */
  public void setDx(IVector dx) {
    this.dx = dx;
  }

  @Override
  public IVector getDxp() {
    return dxp;
  }

  /**
   * Sets dxp.
   * @param dxp the dxp to set
   */
  public void setDxp(IVector dxp) {
    this.dxp = dxp;
  }

  @Override
  public IVector getDxq() {
    return dxq;
  }

  /**
   * Sets dxq.
   * @param dxq the dxq to set
   */
  public void setDxq(IVector dxq) {
    this.dxq = dxq;
  }

  /**
   * Returns the p.
   * @return the p
   */
  public IVector getP() {
    return p;
  }

  /**
   * Sets the p.
   * @param p the p to set
   */
  public void setP(IVector p) {
    this.p = p;
  }

  /**
   * Returns the r.
   * @return the r
   */
  public IVector getR() {
    return r;
  }

  /**
   * Sets the r.
   * @param r the r to set
   */
  public void setR(IVector r) {
    this.r = r;
  }

  /**
   * Returns the cuu.
   * @return the cuu
   */
  public IMatrix getCuu() {
    return cuu;
  }

  /**
   * Sets the cuu.
   * @param cuu the cuu to set
   */
  public void setCuu(IMatrix cuu) {
    this.cuu = cuu;
  }

  /**
   * Returns the f.
   * @return the f
   */
  public IVector getF() {
    return f;
  }

  /**
   * Sets the f.
   * @param f the f to set
   */
  public void setF(IVector f) {
    this.f = f;
  }

  /**
   * Returns the unbalancedForce.
   * @return the unbalancedForce
   */
  public IVector getQ() {
    return q;
  }

  /**
   * Sets the unbalancedForce.
   * @param unbalancedForce the unbalancedForce to set
   */
  public void setQ(IVector unbalancedForce) {
    this.q = unbalancedForce;
  }

  /**
   * Returns the numEq.
   * @return the numEq
   */
  public int getNumEq() {
    return numEq;
  }

  /**
   * Sets the numEq.
   * @param numEq the numEq to set
   */
  public void setNumEq(int numEq) {
    this.numEq = numEq;
  }

  /**
   * Returns the is.
   * @return the is
   */
  public IterativeStrategy getIs() {
    return is;
  }

  /**
   * Sets the is.
   * @param is the is to set
   */
  public void setIs(IterativeStrategy is) {
    this.is = is;
  }

  /**
   * Returns the convResult.
   * @return the convResult
   */
  public boolean isConvResult() {
    return convResult;
  }

  /**
   * Sets the convResult.
   * @param convResult the convResult to set
   */
  public void setConvResult(boolean convResult) {
    this.convResult = convResult;
  }

  /**
   * Sets CurrentIteration.
   * @param currentIteration the currentIteration to set
   */
  public void setCurrentIteration(int currentIteration) {
    this.currentIteration = currentIteration;
  }

  /**
   * Sets CurrentError.
   * @param currentError the currentError to set
   */
  public void setCurrentError(double currentError) {
    this.currentError = currentError;
  }

  @Override
  public void setAssembler(Assembler assembler) {
    assembler.init();
    this.assembler = assembler;
  }

  @Override
  public Assembler getAssembler() {
    return this.assembler;
  }

  @Override
  public LinearEquationSystems getLes() {
    return new LinearEquationSystems();
  }

  @Override
  public double getTolerance() {
    return tolerance;
  }

  @Override
  public void setTolerance(double tol) {
    tolerance = tol;
  }

  @Override
  public void setIterativeStrategy(IterativeStrategy itestr) {
    is = itestr;
  }

  @Override
  public IterativeStrategy getIterativeStrategy() {
    return this.is;
  }

  @Override
  public int getLabel() {
    return this.label;
  }

  @Override
  public void setLabel(int lb) {
    this.label = lb;
  }

  @Override
  public double getLoadFactorTotal() {
    return loadFactorTotal;
  }

  @Override
  public byte getConvType() {
    return convType;
  }

  @Override
  public void setConvType(byte convType) {
    this.convType = convType;
  }

  @Override
  public double getCurrentError() {
    return currentError;
  }

  @Override

  public double getInitialLoadFactor() {
    return initialLoadFactor;
  }

  @Override
  public void setInitialLoadFactor(double initialLoadFactor) {
    this.initialLoadFactor = initialLoadFactor;
  }

  @Override
  public void setLoadFactorTotal(double loadFactorTotal) {
    this.loadFactorTotal = loadFactorTotal;
  }

  @Override
  public IVector getProportionalLoad() {
    return p;
  }

  @Override
  public void setProportionalLoad(IVector proportionalLoad) {
    this.p = proportionalLoad;
  }

  @Override
  public IVector getConstantLoad() {
    return constantLoad;
  }

  @Override
  public void setConstantLoad(IVector constantLoad) {
    this.constantLoad = constantLoad;
  }

  @Override
  public void update() {
    this.hasChanged();
    this.setChanged();
    this.notifyObservers();
  }

  @Override
  public ToleranceControl getToleranceControl() {
    return toleranceControl;
  }

  @Override
  public void setToleranceControl(ToleranceControl toleranceControl) {
    this.toleranceControl = toleranceControl;
  }

  @Override
  public byte getEquilibriumType() {
    return equilibriumType;
  }

  @Override
  public void setEquilibriumType(byte eqlType) {
    this.equilibriumType = eqlType;
  }

  @Override
  public SolverAdapter getSolverAdapter() {
    return solverAdapter;
  }

  @Override
  public void setSolverAdapter(SolverAdapter solverAdapter) {
    this.solverAdapter = solverAdapter;
  }

  @Override
  public double getLoadFactorMultiplier() {
    return loadFactorMultiplier;
  }

  @Override
  public void setLoadFactorMultiplier(double loadFactorMultiplier) {
    this.loadFactorMultiplier = loadFactorMultiplier;
  }

}