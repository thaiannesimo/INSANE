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

import br.ufmg.dees.insane.assembler.BemAssembler;
import br.ufmg.dees.insane.assembler.BemImplicit;
import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.util.linearalgebra.FlameMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * A class defining a solution form for Newton Raphson Scheme.
 * @author Samuel Silva Penna
 * @since August 2012
 */

public class BemSolverAdapterFlame extends BemSolverAdapter {

  @Override
  public IVector getXpXq(IMatrix c, IVector p, IVector q) {
    //System.out.println("BemSolverAdapterFlame::getXpXq()");
    //System.out.println("c(" + c.getNumRow() + "x" + c.getNumCol() + ") and q(size) = " + q.getSize());
    //System.out.flush();
    int n = c.getNumCol();
    //IMatrix aux = new FlameMatrix(c);
    IVector x; // = new IVector(2 * n);
    IVector pq = new IVector(2 * n);
    for (int i = 0; i < n; i++) {
      pq.setElement(i, p.getElement(i));
      pq.setElement(i + n, q.getElement(i));
    }
    
    //x = ((BemImplicit) getAssembler()).getBemImplicitAdapter().evaluateStrainSolutionVectorDueToQ(((BemImplicit) getAssembler()), aux, pq);
    x = ((BemImplicit) getAssembler()).getBemImplicitAdapter().evaluateStrainSolutionVectorDueToQ(((BemImplicit) getAssembler()), c, pq);
    ep = x.getVector(0, n);
    
    if (print) {
      System.out.print("            ... {ep} done! \n");
    }
    
    IVector vecXp = ((BemImplicit) getAssembler()).getXp();

    bp = ((BemImplicit) getAssembler()).evaluateBoundarySolutionVectorDueToP(c, ep, vecXp);
    if (print) {
      System.out.print("            ... {bp} done! \n");
    }

    up = ((BemImplicit) getAssembler()).evaluateInternalDisplacementSolutionVectorDueToP(c, ep, vecXp);
    if (print) {
      System.out.print("            ... {up} done! \n");
    }

    IVector xp = ((BemImplicit) getAssembler()).collectDisplacementSolutionVector(bp, up);
    if (print) {
      System.out.print("            ... {xp} done! \n");
    }

    //
    
    deq = x.getVector(n, n);
    if (print) {
      System.out.print("            ... {deq} done! \n");
    }

    dbq = ((BemImplicit) getAssembler()).evaluateBoundarySolutionVectorDueToQ(deq);
    if (print) {
      System.out.print("            ... {dbq} done! \n");
    }

    duq = ((BemImplicit) getAssembler()).evaluateInternalDisplacementSolutionVectorDueToQ(deq);
    if (print) {
      System.out.print("            ... {duq} done! \n");
    }

    IVector dxq = ((BemImplicit) getAssembler()).collectDisplacementSolutionVector(dbq, duq);
    if (print) {
      System.out.print("            ... {dxq} done! \n");
    }

//--------------------------    
   
//    x = ((BemImplicit) getAssembler()).getBemImplicitAdapter().evaluateStrainSolutionVectorDueToQ(((BemImplicit) getAssembler()), aux, pq);
//    ep = x.getVector(0, n);
//    deq = x.getVector(n, n);
//    
//    Thread[] threads = new Thread[4];
//
//    threads[0] = new Thread() {
//      @Override
//      public void run() {
//        bp = ((BemImplicit) getAssembler()).evaluateBoundarySolutionVectorDueToP(c, ep);
//      }
//    };
//    threads[1] = new Thread() {
//     @Override
//      public void run() {
//       up = ((BemImplicit) getAssembler()).evaluateInternalDisplacementSolutionVectorDueToP(c, ep);
//      }
//    };
//    threads[2] = new Thread() {
//      @Override
//       public void run() {
//        dbq = ((BemImplicit) getAssembler()).evaluateBoundarySolutionVectorDueToQ(deq);
//       }
//     };
//     threads[3] = new Thread() {
//       @Override
//        public void run() {
//         duq = ((BemImplicit) getAssembler()).evaluateInternalDisplacementSolutionVectorDueToQ(deq);
//        }
//      };
//    try {
//      for (int i = 0; i < 4; i++) {threads[i].start();}
//      for (int i = 0; i < 4; i++) {threads[i].join();}
//    } catch (Exception e) {
//      e.printStackTrace();
//    }
//        
//    IVector xp = ((BemImplicit) getAssembler()).collectDisplacementSolutionVector(bp, up);
//    IVector dxq = ((BemImplicit) getAssembler()).collectDisplacementSolutionVector(dbq, duq);
//    
//---------------------------    
    
    n = xp.getSize();
    x = new IVector(2 * n);
    for (int i = 0; i < n; i++) {
      x.setElement(i, xp.getElement(i));
      x.setElement(i + n, dxq.getElement(i));
    }
    
    return x;

  }

}