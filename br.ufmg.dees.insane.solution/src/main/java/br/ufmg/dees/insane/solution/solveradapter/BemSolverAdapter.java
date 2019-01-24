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

package br.ufmg.dees.insane.solution.solveradapter;

import br.ufmg.dees.insane.assembler.BemImplicit;
import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.solution.iterativestrategy.DisplacementControl;
import br.ufmg.dees.insane.solution.iterativestrategy.IterativeStrategy;
import br.ufmg.dees.insane.solution.iterativestrategy.LoadControl;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * A class defining a solution form for Newton Raphson Scheme.
 * 
 * @author Samuel Silva Penna
 * @since August 2012
 */

public class BemSolverAdapter extends SolverAdapter {

  private IVector e;
  private IVector de;
  private IVector ep;
  private IVector deq;

  private IVector b;
  private IVector db;
  private IVector bp;
  private IVector dbq;

  private IVector u;
  private IVector du;
  private IVector up;
  private IVector duq;

  /** Temporary. For timing tests. */
  private boolean print = false;

  /**
   * @return The ep vector.
   */
  public IVector getEp() {
    return ep;
  }

  /**
   * @return The deq vector.
   */
  public IVector getdEq() {
    return deq;
  }

  @Override
  public IVector getXP(IMatrix c, IVector p) {

    // if (print) { System.out.print(" - Due to P \n"); }

    // if (print) { System.out.print(" - Evaluating strain {ep}. \n"); }
    // if (print) { System.out.print(" Start evaluation of {ep} ... \n"); }
    ep = ((BemImplicit) getAssembler()).getBemImplicitAdapter()
        .evaluateStrainSolutionVectorDueToQ(((BemImplicit) getAssembler()), c, p);
    if (print) {
      System.out.print("            ... {ep} done! \n");
    }

    // if (print) { System.out.print(" - Evaluating boundary solution {bp}.
    // \n"); }
    // if (print) { System.out.print(" Start evaluation of {bp} ... \n"); }
    bp = ((BemImplicit) getAssembler()).evaluateBoundarySolutionVectorDueToP(c, ep);
    if (print) {
      System.out.print("            ... {bp} done! \n");
    }

    // if (print) { System.out.print(" - Evaluating internal displacements
    // solution {up}. \n"); }
    // if (print) { System.out.print(" Start evaluation of {up} ... \n"); }
    up = ((BemImplicit) getAssembler()).evaluateInternalDisplacementSolutionVectorDueToP(c, ep);
    if (print) {
      System.out.print("            ... {up} done! \n");
    }

    // if (print) { System.out.print(" - Collecting boundary displacement
    // solution {xp}. \n"); }
    // if (print) { System.out.print(" Start assembly of {xp} ... \n"); }
    IVector xp = ((BemImplicit) getAssembler()).collectDisplacementSolutionVector(bp, up);
    if (print) {
      System.out.print("            ... {xp} done! \n");
    }

    return xp;

  }

  @Override
  public IVector getXQ(IMatrix c, IVector q) {

    // if (print) { System.out.print(" - Due to Q \n"); }

    // if (print) { System.out.print(" - Evaluating strain increment {deq}.
    // \n"); }
    // if (print) { System.out.print(" Start evaluation of {deq} ... \n"); }
    deq = ((BemImplicit) getAssembler()).getBemImplicitAdapter()
        .evaluateStrainSolutionVectorDueToQ(((BemImplicit) getAssembler()), c, q);
    if (print) {
      System.out.print("            ... {deq} done! \n");
    }

    // if (print) { System.out.print(" - Evaluating boundary solution increment
    // {dbq}. \n"); }
    // if (print) { System.out.print(" Start evaluation of {dbq} ... \n"); }
    dbq = ((BemImplicit) getAssembler()).evaluateBoundarySolutionVectorDueToQ(deq);
    if (print) {
      System.out.print("            ... {dbq} done! \n");
    }

    // if (print) { System.out.print(" - Evaluating internal displacements
    // solution increment {duq}. \n"); }
    // if (print) { System.out.print(" Start evaluation of {duq} ... \n"); }
    duq = ((BemImplicit) getAssembler()).evaluateInternalDisplacementSolutionVectorDueToQ(deq);
    if (print) {
      System.out.print("            ... {duq} done! \n");
    }

    // if (print) { System.out.print(" - Collecting boundary displacement
    // solution increment {dxq}. \n"); }
    // if (print) { System.out.print(" Start assembly of {dxq} ... \n"); }
    IVector dxq = ((BemImplicit) getAssembler()).collectDisplacementSolutionVector(dbq, duq);
    if (print) {
      System.out.print("            ... {dxq} done! \n");
    }

    return dxq;

  }

  @Override
  public void initIterationSolverVariables() {

    b = ((BemImplicit) getAssembler()).getBoundarySolutionVector();
    db = new IVector(b.getSize());
    bp = new IVector(b.getSize());
    dbq = new IVector(b.getSize());

    u = ((BemImplicit) getAssembler()).getInternalDisplacementSolutionVector();
    du = new IVector(u.getSize());
    up = new IVector(u.getSize());
    duq = new IVector(u.getSize());

    e = ((BemImplicit) getAssembler()).getStrainSolutionVector();
    de = new IVector(e.getSize());
    ep = new IVector(e.getSize());
    deq = new IVector(e.getSize());

  }

  @Override
  public void assignAndUpdateSolverVariables(double lambda) {

    // System.out.print(lambda + " \n");

    // if (print) { System.out.print(" - for the boundary solution increment
    // {db}. \n"); }
    db.add(bp.scale2(lambda), dbq);
    b.add(db);
    ((BemImplicit) getAssembler()).setBoundarySolutionOnNodes(b);

    // if (print) { System.out.print(" - for the internal displacements
    // increment {du}. \n"); }
    du.add(up.scale2(lambda), duq);
    u.add(du);
    ((BemImplicit) getAssembler()).setInternalDisplacementSolutionOnNodes(u);

    // if (print) { System.out.print(" - for the strain increment {de}. \n"); }
    de.add(ep.scale2(lambda), deq);
    e.add(de);
    ((BemImplicit) getAssembler()).setStrainSolutionOnNodes(e);

  }

  @Override
  public boolean updateAssemblerForNewNodes(double factor) {

    BemModel model = (BemModel) ((BemImplicit) getAssembler()).getModel();
    
    //----------------------------------------------------------------------------------------------------- inserted by tiago
    boolean updated = false;
    
    boolean updatedNewNodes = ((BemImplicit) getAssembler()).updateAssemblerForNewInternalCellIncidences(model, factor);
    
    b = ((BemImplicit) getAssembler()).getBoundarySolutionVector();

    if (b.getSize() != db.getSize()) {
      db.setSize(b.getSize());
    }
    if (b.getSize() != bp.getSize()) {
      bp.setSize(b.getSize());
    }
    if (b.getSize() != dbq.getSize()) {
      dbq.setSize(b.getSize());
    }

    u = ((BemImplicit) getAssembler()).getInternalDisplacementSolutionVector();

    if (u.getSize() != du.getSize()) {
      du.setSize(u.getSize());
    }
    if (u.getSize() != up.getSize()) {
      up.setSize(u.getSize());
    }
    if (u.getSize() != duq.getSize()) {
      duq.setSize(u.getSize());
    }

    e = ((BemImplicit) getAssembler()).getStrainSolutionVector();

    if (e.getSize() != de.getSize()) {
      de.setSize(e.getSize());
    }
    if (e.getSize() != ep.getSize()) {
      ep.setSize(e.getSize());
    }
    if (e.getSize() != deq.getSize()) {
      deq.setSize(e.getSize());
    }
    
    boolean updatedNewCell = ((BemImplicit) getAssembler()).updateAssemblerForNewInternalElements(model, factor);
    
    if(updatedNewNodes || updatedNewCell){
      updated = true;
    }
    //----------------------------------------------------------------------------------------------------- inserted by tiago
    
    //boolean updated = ((BemImplicit) getAssembler()).updateAssemblerForNewInternalElements(model, factor); // original

    b = ((BemImplicit) getAssembler()).getBoundarySolutionVector();

    if (b.getSize() != db.getSize()) {
      db.setSize(b.getSize());
    }
    if (b.getSize() != bp.getSize()) {
      bp.setSize(b.getSize());
    }
    if (b.getSize() != dbq.getSize()) {
      dbq.setSize(b.getSize());
    }

    u = ((BemImplicit) getAssembler()).getInternalDisplacementSolutionVector();

    if (u.getSize() != du.getSize()) {
      du.setSize(u.getSize());
    }
    if (u.getSize() != up.getSize()) {
      up.setSize(u.getSize());
    }
    if (u.getSize() != duq.getSize()) {
      duq.setSize(u.getSize());
    }

    e = ((BemImplicit) getAssembler()).getStrainSolutionVector();

    if (e.getSize() != de.getSize()) {
      de.setSize(e.getSize());
    }
    if (e.getSize() != ep.getSize()) {
      ep.setSize(e.getSize());
    }
    if (e.getSize() != deq.getSize()) {
      deq.setSize(e.getSize());
    }

    return updated;

  }
  
  //----------------------------------------------------------------------------------------------------- inserted by tiago
  @Override
  public boolean updateAssemblerForNewNodesInTheCell(double factor) {

    BemModel model = (BemModel) ((BemImplicit) getAssembler()).getModel();
    
    boolean updated = ((BemImplicit) getAssembler()).updateAssemblerForNewInternalCellIncidences(model, factor); 
    
    b = ((BemImplicit) getAssembler()).getBoundarySolutionVector();

    if (b.getSize() != db.getSize()) {
      db.setSize(b.getSize());
    }
    if (b.getSize() != bp.getSize()) {
      bp.setSize(b.getSize());
    }
    if (b.getSize() != dbq.getSize()) {
      dbq.setSize(b.getSize());
    }

    u = ((BemImplicit) getAssembler()).getInternalDisplacementSolutionVector();

    if (u.getSize() != du.getSize()) {
      du.setSize(u.getSize());
    }
    if (u.getSize() != up.getSize()) {
      up.setSize(u.getSize());
    }
    if (u.getSize() != duq.getSize()) {
      duq.setSize(u.getSize());
    }

    e = ((BemImplicit) getAssembler()).getStrainSolutionVector();

    if (e.getSize() != de.getSize()) {
      de.setSize(e.getSize());
    }
    if (e.getSize() != ep.getSize()) {
      ep.setSize(e.getSize());
    }
    if (e.getSize() != deq.getSize()) {
      deq.setSize(e.getSize());
    }

    return updated;

  }
  //----------------------------------------------------------------------------------------------------- inserted by tiago

  // *---------------------------------------------------------------------------------
  // *
  // --------------------------------------------------------------------------------
  // * (* TEMPORARY! TESTS PURPOSES ONLY. *)
  // *
  // --------------------------------------------------------------------------------
  // *
  // --------------------------------------------------------------------------------

  private double elasticFactor = 0.0;
  private double originalFactor = 0.0;
  private double originalTotalFactor = 0.0;
  private boolean jumpElasticPart = false;

  /**
   * @param is An IterativeStrategy.
   * @param stepCount An int.
   */
  public void setInitialFactor(IterativeStrategy is, int stepCount) {

    if (jumpElasticPart) {

      if (is instanceof LoadControl || is instanceof DisplacementControl) {

        if (stepCount == 1) {
          originalFactor = is.getLoadFactor();
          is.setLoadFactor(elasticFactor);
        } else {
          is.setLoadFactor((originalTotalFactor - elasticFactor) / ((originalTotalFactor / originalFactor) - 1.0));
        }
      }

    }
  }

  /** @param elasticFactor A double. */
  public void setElasticFactor(double elasticFactor) {
    this.elasticFactor = elasticFactor;
  }

  /** @param originalTotalFactor A double. */
  public void setOriginalTotalFactor(double originalTotalFactor) {
    this.originalTotalFactor = originalTotalFactor;
  }

  /** @param jumpElasticPart A boolean. */
  public void setJumpElasticPart(boolean jumpElasticPart) {
    this.jumpElasticPart = jumpElasticPart;
  }

  // *
  // --------------------------------------------------------------------------------
  // *
  // --------------------------------------------------------------------------------
  // *
  // --------------------------------------------------------------------------------
  // *
  // --------------------------------------------------------------------------------

}
