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
package br.ufmg.dees.insane.solution.solverAdapter;

import br.ufmg.dees.insane.assembler.BemImplicit;
import br.ufmg.dees.insane.model.bemModel.problemDriver.BemProblemDriver;
import br.ufmg.dees.insane.solution.iterativeStrategy.DisplacementControl;
import br.ufmg.dees.insane.solution.iterativeStrategy.IterativeStrategy;
import br.ufmg.dees.insane.solution.iterativeStrategy.LoadControl;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.LinearEquationSystems;

/**
 * A class defining a solution form for Newton Raphson Scheme.
 * 
 * @author Samuel Silva Penna
 * @since August 2012
 */

public class BEMSolverAdapter extends SolverAdapter {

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

	/** Temporary. For timing tests.*/
	private boolean print = false;

	/**
	 * @return The ep vector. */
	public IVector getEp() {
		return ep;
	}

	/**
	 * @return The deq vector. */
	public IVector getdEq() {
		return deq;
	}


	@Override
	public IVector getXP(IMatrix c, IVector p) {

		//System.out.print("  - Due to P \n");

		//print("     - Evaluating strain {ep}. \n");
		if (print) { System.out.print("      Start evaluation of {ep} ... \n"); }
		int[] eqNumE = ((BemImplicit) getAssembler()).getElasticDIVEqNum();
		int[] eqNumI = ((BemImplicit) getAssembler()).getInelasticDIVEqNum();
		if (eqNumE.length == 0 || eqNumI.length == 0) {
			ep = (new LinearEquationSystems()).croutSolver(c, p);
		} else {
			IMatrix mDii = ((BemImplicit) getAssembler()).getD(c, eqNumI);
			IMatrix mDei = ((BemImplicit) getAssembler()).getDei(c, eqNumE, eqNumI);
			IVector[] decomposedP = ((BemImplicit) getAssembler()).getInelasticAndElasticVectorsOfDIV(p, eqNumE, eqNumI);
			IVector epi = (new LinearEquationSystems()).croutSolver(mDii, decomposedP[0]);
			IVector vDeiEpi = mDei.mul(epi);
			IVector epe = decomposedP[1].sub2(vDeiEpi);
			if (((BemProblemDriver) getAssembler().getModel().getProblemDriver()).getSecondBieKey().equals(BemProblemDriver.DUAL_INTERNAL_VARIABLE)) {
				IMatrix mDee = ((BemImplicit) getAssembler()).getD(c, eqNumE);
				IVector aux = (new LinearEquationSystems()).croutSolver(mDee, epe);
				epe.set(aux);
			}
			ep = ((BemImplicit) getAssembler()).getDIVFromElasticAndInelasticParts(epi, epe, eqNumE, eqNumI);
		}
		if (print) { System.out.print("            ... {ep} done! \n"); }

		//print("     - Evaluating boundary solution {bp}. \n");
		//		if (print) {System.out.print("      Start evaluation of {bp} ... \n");}
		bp = ((BemImplicit) getAssembler()).evaluateBoundarySolutionVectorDueToP(c, ep);
		if (print) { System.out.print("            ... {bp} done! \n"); }

		//print("     - Evaluating internal displacements solution {up}. \n");
		//		if (print) {System.out.print("      Start evaluation of {up} ... \n");}
		up = ((BemImplicit) getAssembler()).evaluateInternalDisplacementSolutionVectorDueToP(c, ep);
		if (print) { System.out.print("            ... {up} done! \n"); }

		//print("     - Collecting boundary displacement solution {xp}. \n");
		//		if (print) {System.out.print("      Start construction of {xp} ... \n");}
		IVector xp = ((BemImplicit) getAssembler()).collectBoundaryDisplacementSolutionVector(bp);
		if (print) { System.out.print("            ... {xp} done! \n"); }

		return xp;

	}

	@Override
	public IVector getXQ(IMatrix c, IVector q) {

		//System.out.print("  - Due to Q \n");

		//print("     - Evaluating strain increment {deq}. \n");
		if (print) { System.out.print("      Start evaluation of {deq} ... \n"); }
		int[] eqNumE = ((BemImplicit) getAssembler()).getElasticDIVEqNum();
		int[] eqNumI = ((BemImplicit) getAssembler()).getInelasticDIVEqNum();
		if (eqNumE.length == 0 || eqNumI.length == 0) {
			deq = (new LinearEquationSystems()).croutSolver(c, q);
		} else {
			IMatrix mDii = ((BemImplicit) getAssembler()).getD(c, eqNumI);
			IMatrix mDei = ((BemImplicit) getAssembler()).getDei(c, eqNumE, eqNumI);
			IVector[] decomposedQ = ((BemImplicit) getAssembler()).getInelasticAndElasticVectorsOfDIV(q, eqNumE, eqNumI);
			IVector deqi = (new LinearEquationSystems()).croutSolver(mDii, decomposedQ[0]);
			IVector vDeidEqi = mDei.mul(deqi);
			IVector deqe = decomposedQ[1].sub2(vDeidEqi);
			if (((BemProblemDriver) getAssembler().getModel().getProblemDriver()).getSecondBieKey().equals(BemProblemDriver.DUAL_INTERNAL_VARIABLE)) {
				IMatrix mDee = ((BemImplicit) getAssembler()).getD(c, eqNumE);
				IVector aux = (new LinearEquationSystems()).croutSolver(mDee, deqe);
				deqe.set(aux);
			}
			deq = ((BemImplicit) getAssembler()).getDIVFromElasticAndInelasticParts(deqi, deqe, eqNumE, eqNumI);
		}
		if (print) { System.out.print("            ... {deq} done! \n"); }

		//print("     - Evaluating boundary solution increment {dbq}. \n");
		//		if (print) {System.out.print("      Start evaluation of {dbq} ... \n");}
		dbq = ((BemImplicit) getAssembler()).evaluateBoundarySolutionVectorDueToQ(deq);
		if (print) { System.out.print("            ... {dbq} done! \n"); }

		//print("     - Evaluating internal displacements solution increment {duq}. \n");
		//		if (print) {System.out.print("      Start evaluation of {duq} ... \n");}
		duq = ((BemImplicit) getAssembler()).evaluateInternalDisplacementSolutionVectorDueToQ(deq);
		if (print) { System.out.print("            ... {duq} done! \n"); }

		//print("     - Collecting boundary displacement solution increment {dxq}. \n");
		//		if (print) {System.out.print("      Start construction of {dxq} ... \n");}
		IVector dxq = ((BemImplicit) getAssembler()).collectBoundaryDisplacementSolutionVector(dbq);
		if (print) { System.out.print("            ... {dxq} done! \n"); }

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

		//System.out.print(lambda + " \n");

		// print("     - for the boundary solution increment {db}. \n");
		db.add(bp.scale2(lambda), dbq);
		b.add(db);
		((BemImplicit) getAssembler()).setBoundarySolutionOnNodes(b);

		// print("     - for the internal displacements increment {du}. \n");
		du.add(up.scale2(lambda), duq);
		u.add(du);
		((BemImplicit) getAssembler()).setInternalDisplacementSolutionOnNodes(u);

		// print("     - for the strain increment {de}. \n");
		de.add(ep.scale2(lambda), deq);
		e.add(de);
		((BemImplicit) getAssembler()).setStrainSolutionOnNodes(e);

	}




	// *---------------------------------------------------------------------------------
	// * --------------------------------------------------------------------------------
	// * (* TEMPORARY! TESTS PURPOSES ONLY. *)
	// * --------------------------------------------------------------------------------
	// * --------------------------------------------------------------------------------

	private double elasticFactor = 0.0;
	private double originalFactor = 0.0;
	private double originalTotalFactor = 0.0;
	private boolean jumpElasticPart = false;

	/** @param is An IterativeStrategy.
	 * @param stepCount An int. */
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
	public void setElasticFactor(double elasticFactor) { this.elasticFactor = elasticFactor; }

	/** @param originalTotalFactor A double. */
	public void setOriginalTotalFactor(double originalTotalFactor) { this.originalTotalFactor = originalTotalFactor; }

	/** @param jumpElasticPart A boolean. */
	public void setJumpElasticPart(boolean jumpElasticPart) { this.jumpElasticPart = jumpElasticPart; }



	// * --------------------------------------------------------------------------------
	// * --------------------------------------------------------------------------------
	// * --------------------------------------------------------------------------------
	// * --------------------------------------------------------------------------------

}
