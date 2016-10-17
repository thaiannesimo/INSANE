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

package br.ufmg.dees.insane.materialmedia.constitutivemodel;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.Axisymmetric;
import br.ufmg.dees.insane.analysismodel.Line_1D;
import br.ufmg.dees.insane.analysismodel.Line_2D;
import br.ufmg.dees.insane.analysismodel.Line_3D;
import br.ufmg.dees.insane.analysismodel.PlaneStrain;
import br.ufmg.dees.insane.analysismodel.PlaneStress;
import br.ufmg.dees.insane.analysismodel.Solid;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.VonMises;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.io.Serializable;
import java.util.HashMap;

/**
 * A class representing ElastoPlasticConstModel.
 * 
 * @author Jamile Fuina
 * @since 22/05/2005
 */
public abstract class ElastoPlasticConstModel extends ConstitutiveModel implements Serializable {

  private static final long serialVersionUID = 1L;

  /** The tolerance used to verify plastification. */
  private final double epTol = 1.0e-8;

  /** The number maximum of iteractions. */
  private final int epMaxIte = 30;

  /** The plastic multiplier used in associative plasticity. */
  public static final String PLASTIC_MULTIPLIER = "PLASTIC_MULTIPLIER";

  /** The algorithmic moduli used in associative plasticity. */
  public static final String ALGORIT_MOD = "ALGORIT_MOD";

  /**
   * The derivative of yield surface w.r.t. stress used in associative
   * plasticity.
   */
  public static final String DFDSIG = "dFdSIG";

  /**
   * The derivative of yield surface w.r.t. internal variables used in
   * associative plasticity.
   */
  public static final String DFDQ = "dFdq";

  /**
   * The number {dF/dSIG dF/dQ}*[A]*{dF/dSIG dF/dQ} used in associative
   * plasticity.
   */
  public static final String DENOM = "DENOM";

  /** The plastic deformation used in associative plasticity. */
  public static final String PLASTIC_DEFORM = "PLASTIC_DEFORM";

  /** The iteractive plastic deformation used in associative plasticity. */
  public static final String ITE_PLASTIC_DEFORM = "ITE_PLASTIC_DEFORM";

  /** The dimension of Hessian of Lagrangian function. */
  public static final String DIMA = "DIMA";

  /**
   * Constructs this Constitutive Model.
   */
  public ElastoPlasticConstModel() {
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix mountCt(AnalysisModel am, Material mat, HashMap<Object, Object> hm) throws Exception {
    this.check(am, mat);
    if (Math.abs(((Double) hm.get(ElastoPlasticConstModel.PLASTIC_MULTIPLIER)).doubleValue()) <= epTol) {
      return (am.getDualInternalVariablesOperator(mat.getPt()));
    }
    IMatrix ct = new IMatrix(am.getNumberOfDualInternalVariables(), am.getNumberOfDualInternalVariables());
    IVector aux = new IVector(am.getNumberOfDualInternalVariables());
    IMatrix algor = (IMatrix) hm.get(ElastoPlasticConstModel.ALGORIT_MOD);
    IVector dfds = (IVector) hm.get(ElastoPlasticConstModel.DFDSIG);
    aux.mul(algor, dfds);
    for (int i = 0; i < am.getNumberOfDualInternalVariables(); i++) {
      for (int j = 0; j < am.getNumberOfDualInternalVariables(); j++) {
        IMatrix algor2 = (IMatrix) hm.get(ElastoPlasticConstModel.ALGORIT_MOD);
        double value = algor2.getElement(i, j)
            - aux.getElement(i) * aux.getElement(j) / ((Double) hm.get(ElastoPlasticConstModel.DENOM)).doubleValue();
        ct.setElement(i, j, value);
      }
    }
    return ct;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix mountCs(AnalysisModel am, Material mat, HashMap<Object, Object> hm) throws Exception {
    this.check(am, mat);
    return (am.getDualInternalVariablesOperator(mat.getPs()));
  }

  /** {@inheritDoc} */
  @Override
  public IVector mountDualInternalVariableVector(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> mp,
      HashMap<Object, Object> previous) throws Exception {
    this.check(am, mat);
    IMatrix c = am.getDualInternalVariablesOperator(mat.getPs());
    IMatrix c1 = c.inverse();
    IVector stress = new IVector(am.getNumberOfDualInternalVariables());
    try {
      this.closestPoint(e, c, c1, am, mat, mp, previous, stress);
    } catch (ReturnNotAchieved exc) {
      System.out.println(exc.getMessage() + "to try with cutting-plane");
      try {
        this.cuttingPlane(e, c, am, mat, mp, previous, stress);
      } catch (ReturnNotAchieved ex) {
        System.out.println(ex.getMessage() + "the system exit");
        // System.exit(1);
        throw new Exception("Error at MaterialMedia: " + ex.getMessage());
      }
    }
    return stress;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix mountC(AnalysisModel am, Material mat, HashMap<Object, Object> mp) throws Exception {
    this.check(am, mat);
    return (am.getDualInternalVariablesOperator(mat.getPs()));
  }

  /** {@inheritDoc} */
  @Override
  public void check(AnalysisModel am) throws AnalysisModelNotValid {
    if (!(this.isCombinable(am))) {
      throw new AnalysisModelNotValid(this.getLabel() + " and " + am.getLabel());
    }
  }

  /** {@inheritDoc} */
  @Override
  public boolean isCombinable(AnalysisModel am) {
    if (am instanceof PlaneStrain || am instanceof PlaneStress || am instanceof Axisymmetric || am instanceof Line_1D
        || am instanceof Line_2D || am instanceof Line_3D || am instanceof Solid) {
      return true;
    }
    return false;
  }

  /** {@inheritDoc} */
  @Override
  public void check(Material mat) throws MaterialNotValid {
    if (!(mat instanceof VonMises)) {
      throw new MaterialNotValid(this.getLabel() + " and " + mat.getClass());
    }
  }

  /**
   * Checks the AnalysisModel and Material of the constitutiveModel owner, and
   * throws the exception, if necessary.
   * 
   * @param am The AnalysisModel to check.
   * @param mat The Material to check.
   * @throws Exception An Exception can be thrown
   */
  private void check(AnalysisModel am, Material mat) throws Exception {
    try {
      this.check(am);
      this.check(mat);
    } catch (AnalysisModelNotValid e) {
      e.printStackTrace();
      // System.exit(0);
      throw new Exception("Error AnalysisModelNotValid: " + e.getLocalizedMessage());
    } catch (MaterialNotValid e) {
      e.printStackTrace();
      // System.exit(0);
      throw new Exception("Error AnalysisModelNotValid: " + e.getLocalizedMessage());
    }
  }

  /**
   * Returns the state of stress from a given state of strain using the
   * Closest-Point Projection Algorithm. Evaluates the plastic strains and the
   * internal variables.
   * 
   * @param et The total strain.
   * @param c The elastic constitutive matrix.
   * @param c1 The inverse of elastic constitutive matrix.
   * @param am The analysis model
   * @param mat The current material
   * @param hm The map of contitutive variables
   * @param previous The map of converged variables
   * @param stress The calculate stress
   * @return Returns true if the stress state to return the yield surface
   * @throws ReturnNotAchieved ReturnNotAchieved
   */
  private boolean closestPoint(IVector et, IMatrix c, IMatrix c1, AnalysisModel am, Material mat,
      HashMap<Object, Object> hm, HashMap<Object, Object> previous, IVector stress) throws ReturnNotAchieved {
    boolean conv = true;
    double f, err;
    double ddg, dep, dalpha;
    IVector ee = new IVector(am.getNumberOfDualInternalVariables());
    IVector ep = new IVector(am.getNumberOfDualInternalVariables());
    IVector alpha = new IVector(((Integer) hm.get(ElastoPlasticConstModel.DIMA)));
    IVector r = new IVector(((Integer) hm.get(ElastoPlasticConstModel.DIMA)));
    IVector v = new IVector(((Integer) hm.get(ElastoPlasticConstModel.DIMA)));
    IVector aux1 = new IVector(((Integer) hm.get(ElastoPlasticConstModel.DIMA)));
    IVector aux2 = new IVector(((Integer) hm.get(ElastoPlasticConstModel.DIMA)));
    IVector q = new IVector(((Integer) hm.get(ElastoPlasticConstModel.DIMA)));
    IMatrix d = new IMatrix(((Integer) hm.get(ElastoPlasticConstModel.DIMA)),
        ((Integer) hm.get(ElastoPlasticConstModel.DIMA)));
    IMatrix d1 = new IMatrix(((Integer) hm.get(ElastoPlasticConstModel.DIMA)),
        ((Integer) hm.get(ElastoPlasticConstModel.DIMA)));
    IMatrix invA = new IMatrix(((Integer) hm.get(ElastoPlasticConstModel.DIMA)),
        ((Integer) hm.get(ElastoPlasticConstModel.DIMA)));
    ep = ((IVector) ((IVector) previous.get(ElastoPlasticConstModel.PLASTIC_DEFORM)).clone());
    alpha = ((IVector) this.getInternalVar(mat, previous, hm).clone());

    int k = 0;
    do {
      ee.sub(et, ep);
      stress.mul(c, ee);
      q = internalVarStress(alpha, mat, hm);
      f = this.yieldFunction(stress, q, am, mat);
      if (k == 0 && f <= epTol) {
        break;
      }

      this.yieldGradStress(stress, q, am, hm);
      this.yieldGradIntVar(stress, q, mat, hm);
      for (int i = 0; i < am.getNumberOfDualInternalVariables(); i++) {
        r.setElement(i,
            -ep.getElement(i) + ((IVector) previous.get(ElastoPlasticConstModel.PLASTIC_DEFORM)).getElement(i)
                + ((Double) hm.get(ElastoPlasticConstModel.PLASTIC_MULTIPLIER)).doubleValue()
                    * ((IVector) hm.get(ElastoPlasticConstModel.DFDSIG)).getElement(i));
      }
      for (int i = 0; i < this.getNumInternalVar(mat); i++) {
        r.setElement(i + am.getNumberOfDualInternalVariables(),
            -alpha.getElement(i) + this.getInternalVar(mat, previous, hm).getElement(i)
                + ((Double) hm.get(ElastoPlasticConstModel.PLASTIC_MULTIPLIER)).doubleValue()
                    * ((IVector) hm.get(ElastoPlasticConstModel.DFDQ)).getElement(i));
      }
      err = r.norm();
      if ((Math.abs(f) <= epTol) && (err <= epTol)) {
        break;
      }
      if (k > epMaxIte) {
        conv = false;
        throw new ReturnNotAchieved(" closest point ");
      }

      d = plasticModuli(alpha, mat, hm);
      d1 = d.inverse();
      invA = yieldHessian(stress, q, am, hm, mat);
      invA.scale(((Double) hm.get(ElastoPlasticConstModel.PLASTIC_MULTIPLIER)).doubleValue());
      for (int i = 0; i < am.getNumberOfDualInternalVariables(); i++) {
        for (int j = 0; j < am.getNumberOfDualInternalVariables(); j++) {
          invA.setElement(i, j, invA.getElement(i, j) + c1.getElement(i, j));
          ((IMatrix) hm.get(ElastoPlasticConstModel.ALGORIT_MOD)).setElement(i, j, invA.getElement(i, j));
        }
      }
      for (int i = 0; i < this.getNumInternalVar(mat); i++) {
        for (int j = 0; j < this.getNumInternalVar(mat); j++) {
          invA.setElement(i + am.getNumberOfDualInternalVariables(), j + am.getNumberOfDualInternalVariables(),
              invA.getElement(i + am.getNumberOfDualInternalVariables(), j + am.getNumberOfDualInternalVariables())
                  + d1.getElement(i, j));
        }
      }
      for (int i = 0; i < am.getNumberOfDualInternalVariables(); i++) {
        IVector aux = ((IVector) hm.get(ElastoPlasticConstModel.DFDSIG));
        v.setElement(i, aux.getElement(i));
      }
      for (int i = 0; i < this.getNumInternalVar(mat); i++) {
        IVector aux = ((IVector) hm.get(ElastoPlasticConstModel.DFDQ));
        v.setElement(i + am.getNumberOfDualInternalVariables(), aux.getElement(i));
      }

      // aux1 = sel.croutSolver(a, v);
      IMatrix a = invA.inverse();
      aux1 = a.mul(v);
      double aa = v.dot(aux1);
      hm.put(ElastoPlasticConstModel.DENOM, aa);
      // aux2 = sel.croutSolver(a, r);
      aux2 = a.mul(r);
      double aux3 = v.dot(aux2);
      double aux4 = (f - aux3);
      ddg = aux4 / ((Double) hm.get(ElastoPlasticConstModel.DENOM)).doubleValue();
      for (int i = 0; i < am.getNumberOfDualInternalVariables(); i++) {
        v.setElement(i, r.getElement(i) + ddg * ((IVector) hm.get(ElastoPlasticConstModel.DFDSIG)).getElement(i));
      }
      for (int i = 0; i < this.getNumInternalVar(mat); i++) {
        v.setElement(i + am.getNumberOfDualInternalVariables(), r.getElement(i + am.getNumberOfDualInternalVariables())
            + ddg * ((IVector) hm.get(ElastoPlasticConstModel.DFDQ)).getElement(i));
      }
      // v = sel.croutSolver(a, v);
      v = a.mul(v);
      IVector vdep = new IVector(ep.getSize());
      for (int i = 0; i < am.getNumberOfDualInternalVariables(); i++) {
        dep = 0.0;
        for (int j = 0; j < am.getNumberOfDualInternalVariables(); j++) {
          dep += c1.getElement(i, j) * v.getElement(j);
        }
        vdep.setElement(i, dep);
      }
      ep.add(vdep);
      IVector valpha = new IVector(alpha.getSize());
      for (int i = 0; i < this.getNumInternalVar(mat); i++) {
        dalpha = 0.0;
        for (int j = 0; j < this.getNumInternalVar(mat); j++) {
          dalpha += d1.getElement(i, j) * v.getElement(j + am.getNumberOfDualInternalVariables());
        }
        valpha.setElement(i, dalpha);
      }
      alpha.add(valpha);
      hm.put(ElastoPlasticConstModel.PLASTIC_MULTIPLIER,
          ((Double) hm.get(ElastoPlasticConstModel.PLASTIC_MULTIPLIER)).doubleValue() + ddg);
      k++;
    } while (true);
    if (conv && ((Double) hm.get(ElastoPlasticConstModel.PLASTIC_MULTIPLIER)).doubleValue() > 0.0) {
      IMatrix aux = ((IMatrix) hm.get(ElastoPlasticConstModel.ALGORIT_MOD));
      IMatrix inv = aux.inverse();
      hm.put(ElastoPlasticConstModel.ALGORIT_MOD, inv);
      this.setPlasticVar(ep, alpha, mat, hm);
    } else {
      hm.put(ElastoPlasticConstModel.ALGORIT_MOD, c);
      hm.put(ElastoPlasticConstModel.PLASTIC_MULTIPLIER, 0.0);
    }
    return conv;
  }

  /**
   * Returns the state of stress from a given state of strain using the
   * CuttingPlane Plane Algorithm. Evaluates the plastic strains and the
   * internal variables.
   * 
   * @param et The total strain.
   * @param c The elastic constitutive matrix.
   * @param am am
   * @param mat mat
   * @param hm hm
   * @param previous previous
   * @param stress stress
   * @return Returns the stress vector.
   * @throws ReturnNotAchieved ReturnNotAchieved
   */
  private boolean cuttingPlane(IVector et, IMatrix c, AnalysisModel am, Material mat, HashMap<Object, Object> hm,
      HashMap<Object, Object> previous, IVector stress) throws ReturnNotAchieved {
    boolean conv = true;
    double f, ddg;
    IMatrix d = new IMatrix(((Integer) hm.get(ElastoPlasticConstModel.DIMA)),
        ((Integer) hm.get(ElastoPlasticConstModel.DIMA)));
    IVector ee = new IVector(am.getNumberOfDualInternalVariables());
    IVector dep = new IVector(am.getNumberOfDualInternalVariables());
    IVector dalpha = new IVector(((Integer) hm.get(ElastoPlasticConstModel.DIMA)));
    IVector q = new IVector(((Integer) hm.get(ElastoPlasticConstModel.DIMA)));
    IVector ep = new IVector(am.getNumberOfDualInternalVariables());
    IVector alpha = new IVector(((Integer) hm.get(ElastoPlasticConstModel.DIMA)));
    IVector w = new IVector(((Integer) hm.get(ElastoPlasticConstModel.DIMA)));
    IVector v = new IVector(am.getNumberOfDualInternalVariables());
    ep = ((IVector) ((IVector) previous.get(ElastoPlasticConstModel.PLASTIC_DEFORM)).clone());
    alpha = ((IVector) this.getInternalVar(mat, previous, hm).clone());
    int k = 0;
    do {
      ee.sub(et, ep);
      stress.mul(c, ee);
      q = internalVarStress(alpha, mat, hm);
      f = this.yieldFunction(stress, q, am, mat);
      if (k == 0 && f <= epTol) {
        break;
      }
      if (k > 0 && Math.abs(f) <= epTol) {
        break;
      }
      if (k > epMaxIte) {
        conv = false;
        throw new ReturnNotAchieved("cutting-plane");
      }

      d = plasticModuli(alpha, mat, hm);
      this.yieldGradStress(stress, q, am, hm);
      this.yieldGradIntVar(stress, q, mat, hm);
      v.mul(c, (IVector) hm.get(ElastoPlasticConstModel.DFDSIG));
      w.mul(d, (IVector) hm.get(ElastoPlasticConstModel.DFDQ));
      hm.put(ElastoPlasticConstModel.DENOM, v.dot((IVector) hm.get(ElastoPlasticConstModel.DFDSIG))
          + w.dot((IVector) hm.get(ElastoPlasticConstModel.DFDQ)));
      ddg = f / ((Double) hm.get(ElastoPlasticConstModel.DENOM)).doubleValue();
      dep.scale(ddg, (IVector) hm.get(ElastoPlasticConstModel.DFDSIG));
      ep.add(ep, dep);
      dalpha.scale(ddg, (IVector) hm.get(ElastoPlasticConstModel.DFDQ));
      alpha.add(alpha, dalpha);
      hm.put(ElastoPlasticConstModel.PLASTIC_MULTIPLIER,
          ((Double) hm.get(ElastoPlasticConstModel.PLASTIC_MULTIPLIER)).doubleValue() + ddg);
      k++;
    } while (true);
    if (conv) {
      hm.put(ElastoPlasticConstModel.ALGORIT_MOD, c);
      this.setPlasticVar(ep, alpha, mat, hm);
    }
    return conv;
  }

  /**
   * Stores the plastic strains and the internal variables in the interactive
   * variables.
   * 
   * @param ep ep
   * @param alpha alpha
   * @param mat mat
   * @param hm hm
   */
  protected abstract void setPlasticVar(IVector ep, IVector alpha, Material mat, HashMap<Object, Object> hm);

  /**
   * Returns the matrix of generalized plastic moduli.
   * 
   * @param alpha alpha
   * @param mat mat
   * @param hm hm
   * @return The matrix of generalized plastic moduli.
   */
  public abstract IMatrix plasticModuli(IVector alpha, Material mat, HashMap<Object, Object> hm);

  /**
   * Returns the number of internal variables this constitutive model.
   * 
   * @param mat mat
   * @return The number of internal variables.
   */
  public abstract int getNumInternalVar(Material mat);

  /**
   * Returns the yield function value from a given state of stress and internal
   * variable.
   * 
   * @param s s
   * @param q q
   * @param am am
   * @param mat mat
   * @return The yield function value.
   */
  public abstract double yieldFunction(IVector s, IVector q, AnalysisModel am, Material mat);

  /**
   * Returns the internal variables in stress space from a given set of
   * variables in strain space.
   * 
   * @param alpha alpha
   * @param mat mat
   * @param hm hm
   * @return The internal variables in stress space.
   */
  public abstract IVector internalVarStress(IVector alpha, Material mat, HashMap<Object, Object> hm);

  /**
   * Returns the internal variables in strain space this constitutive model.
   * 
   * @param mat mat
   * @param previous previous
   * @param hm hm
   * @return The internal variables in strain space.
   */
  public abstract IVector getInternalVar(Material mat, HashMap<Object, Object> previous, HashMap<Object, Object> hm);

  /**
   * Returns the Hessian of yield surface w.r.t. the stress components and
   * internal variables in stress space.
   * 
   * @param s The stress vector.
   * @param q The internal variables in stress space.
   * @param am am
   * @param hm hm
   * @param mat mat
   * @return Returns the Hessian of yield surface.
   */
  public abstract IMatrix yieldHessian(IVector s, IVector q, AnalysisModel am, HashMap<Object, Object> hm,
      Material mat);

  /**
   * Returns the gradient of yield surface w.r.t. internal variables in stress
   * space.
   * 
   * @param s s
   * @param q q
   * @param mat mat
   * @param hm hm
   */
  public abstract void yieldGradIntVar(IVector s, IVector q, Material mat, HashMap<Object, Object> hm);

  /**
   * Returns the gradient of yield surface w.r.t. the stress components.
   * 
   * @param s s
   * @param q q
   * @param am am
   * @param hm hm
   */
  public abstract void yieldGradStress(IVector s, IVector q, AnalysisModel am, HashMap<Object, Object> hm);

}

/**
 * 
 * @author kelson
 */
final class ReturnNotAchieved extends Exception {

  private static final long serialVersionUID = 1L;

  /**
   * Constructor.
   * 
   * @param message message
   */
  ReturnNotAchieved(String message) {
    super("Return not achieved with the" + message + "algorithm");
  }

}
