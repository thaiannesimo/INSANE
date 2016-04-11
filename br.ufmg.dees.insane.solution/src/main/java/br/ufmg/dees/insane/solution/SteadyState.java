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

import java.io.Serializable;
import java.util.Observable;
import java.util.Observer;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.Axisymmetric;
import br.ufmg.dees.insane.analysisModel.BFSKirchhoffPlate;
import br.ufmg.dees.insane.analysisModel.Beam;
import br.ufmg.dees.insane.analysisModel.CKZKirchhoffPlate;
import br.ufmg.dees.insane.analysisModel.CowperKirchhoffPlate;
import br.ufmg.dees.insane.analysisModel.EulerSpaceFrame;
import br.ufmg.dees.insane.analysisModel.GFemReissnerMindlinPlate;
import br.ufmg.dees.insane.analysisModel.Grid;
import br.ufmg.dees.insane.analysisModel.Heterosis;
import br.ufmg.dees.insane.analysisModel.Line_1D;
import br.ufmg.dees.insane.analysisModel.Line_2D;
import br.ufmg.dees.insane.analysisModel.Line_3D;
import br.ufmg.dees.insane.analysisModel.MZCKirchhoffPlate;
import br.ufmg.dees.insane.analysisModel.PlaneFrame;
import br.ufmg.dees.insane.analysisModel.PlaneStrain;
import br.ufmg.dees.insane.analysisModel.PlaneStress;
import br.ufmg.dees.insane.analysisModel.PlaneTruss;
import br.ufmg.dees.insane.analysisModel.PolarPlaneStrain;
import br.ufmg.dees.insane.analysisModel.PolarPlaneStress;
import br.ufmg.dees.insane.analysisModel.ReissnerMindlinPlate;
import br.ufmg.dees.insane.analysisModel.Solid;
import br.ufmg.dees.insane.analysisModel.SpaceFrame;
import br.ufmg.dees.insane.analysisModel.SpaceTruss;
import br.ufmg.dees.insane.analysisModel.TimoshenkoSpaceFrame;
import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.assembler.GFemAssembler;
import br.ufmg.dees.insane.assembler.MfreeAssembler;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.gfemModel.gfemElement.GFemElement;
import br.ufmg.dees.insane.model.gfemModel.model.GFemModel;
import br.ufmg.dees.insane.model.gfemModel.shape.EnrichedShape;
import br.ufmg.dees.insane.model.hpCloudModel.model.HpCloudModel;
import br.ufmg.dees.insane.model.mfreeModel.MfreeModel;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.io.IConsole;
import br.ufmg.dees.insane.util.linearAlgebra.FlameMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.LinearEquationSystems;
import br.ufmg.dees.insane.util.linearAlgebra.MatrizSkyline;
import br.ufmg.dees.insane.util.linearAlgebra.SkylineMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.SparseMatrix;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.values.ValueCombination;

/**
 * A class representing a Linear Solver.
 * @author Jamile Fuina, Roque Pitangueira, Flavio Fonseca, Felipe Felix, Alexandre Lopes
 * @since July 2005, last modified August 2010
 */
public class SteadyState extends Solution implements Observer, Serializable {

	private static final long serialVersionUID = 1L;

	private final LinearEquationSystems sel = new LinearEquationSystems();
	private Assembler assembler;
	private LoadCombination loadCombination;
	private ValueCombination restraintCombination;

	/** {@inheritDoc} */
	@Override
	public Assembler getAssembler() {
		return this.assembler;
	}

	/** {@inheritDoc} */
	@Override
	public void setAssembler(Assembler asb) {
		this.assembler = asb;
		asb.init();
	}

	/**
	 * @return keys
	 */
	public String[] getKeys() {
		String[] keys = new String[1];
		keys[0] = "Not Supported";
		return keys;
	}

	/** {@inheritDoc} */

	public void update(Observable o, Object arg) {
		this.hasChanged();
		this.setChanged();
		this.notifyObservers(this);
	}

	/** {@inheritDoc} */
	@Override
	public void execute() throws Exception {
		if (assembler.getSizeOfXu() != 0) {
			sel.setBVector(new IVector(assembler.getSizeOfXu()));
			assembler.addLoading(loadCombination);
			if ((assembler instanceof GFemAssembler) && (this.restraintCombination != null))  {
				((GFemAssembler) assembler).addRestraints(restraintCombination);
			}
			IVector v = assembler.getNp();
			sel.addToBVector(v);
			sel.addToBVector(assembler.getEp());		
			sel.addToBVector(this.getCupXp());

			if (this.assembler.getModel() instanceof MfreeModel || this.assembler.getModel() instanceof HpCloudModel) {
				if (!this.assembler.getModel().getConstraintImpositionMethod().equalsIgnoreCase("")) {
					IVector f = null;
					if (this.assembler.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.LAGRANGE_MULTIPLIERS)) {
						f = ((MfreeAssembler) this.assembler).getQlm();
					} else if (this.assembler.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.PENALTY_METHOD)) {
						f = ((MfreeAssembler) this.assembler).getRpm();
					} else if (this.assembler.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.NITSCHE_METHOD)) {
						f = ((MfreeAssembler) this.assembler).getRNm();
						IVector g = ((MfreeAssembler) this.assembler).getRpm();
						g.sub(f);
						System.out.println("Norma da diferenca f (RNm) Nitsche e Breno (Rpm) = " + g.norm());
						f.add(((MfreeAssembler) this.assembler).getRNmComplementary());
					}
					sel.addToBVector(f);
				}
			}

			long startTime = System.currentTimeMillis();
			IMatrix cuu = assembler.getCuu();
			long endTime = System.currentTimeMillis();
			//System.out.printf("\nAssembling CUU(%6d x %6d) took %d ms\n", cuu.getNumRow(), cuu.getNumRow(), (endTime - startTime));
			sel.setAMatrix(cuu);
			
//			cuu.dumpf("spy.txt");
//			System.exit(0);
//			cuu.dump("*** testing Babuska ***");
//			cuu.dumps("NNZ = " + ((SparseMatrix) cuu).getNumberOfNonzeros());
			
			// Choice of the solver:
			startTime = System.currentTimeMillis();
			String solverName = new String();
			if (this.getSolverType() == 1) { // Babuska Method with Pre-Conditioned Conjugate Gradients
				sel.babuskaSolverWithPCCGDiag(cuu, sel.getBVector());
				solverName = "babuskaSolverWithPCCGDiag";
			} else if (this.getSolverType() == 2) { // Babuska Method with Crout
				sel.babuskaSolverWithCrout(cuu, sel.getBVector());
				solverName = "babuskaSolverWithCrout";

			} else if (this.getSolverType() == 3) { // Babuska Method with Cholesky
				sel.babuskaSolverWithCholesky(cuu, sel.getBVector());
				solverName = "babuskaSolverWithCholesky";

			} else if (this.getSolverType() == 4) { // Babuska Method with with Pre-Conditioned Conjugate Gradients and Cholesky
				sel.babuskaSolverWithPCCGCholInc(cuu, sel.getBVector());
				solverName = "babuskaSolverWithPCCGCholInc";

			} else if (this.getSolverType() == 5) { // Cholesky Method
				sel.choleskySolver(cuu, sel.getBVector());
				solverName = "Cholesky";

			} else if (this.getSolverType() == 6) { // Crout Method
				sel.croutSolver(cuu, sel.getBVector());
				solverName = "Crout";

			} else if (this.getSolverType() == 7) { // Pre-Conditioned Conjugate Gradients Method
				sel.preconditionedConjugateGradientsSolver(cuu, sel.getBVector());
				solverName = "preconditionedConjugateGradientsSolver";

			} else if (this.getSolverType() == 8) { // Cholesky Skyline
				IVector y = new IVector(sel.getBVector().getSize());
				((MatrizSkyline) cuu).choleskyD((MatrizSkyline) cuu);
				y.choleskyDBackSolve(cuu, sel.getBVector());
				sel.setXVector(y);
				solverName = "Cholesky Skyline";

			} else if (this.getSolverType() == 9) { // LDL^T Skyline
				sel.setXVector(((SkylineMatrix) cuu).ldltSolver(sel.getBVector(), 3));
				solverName = "LDL^T Skyline";

			} else if (this.getSolverType() == 100) { // Flame 
				double[] w = new double[sel.getBVector().getSize()];
				w = ((FlameMatrix) cuu).flameSolve(sel.getBVector().getVector(), w, sel.getBVector().getSize(), 1);
				sel.setXVector(new IVector(w));
				solverName = "Flame";

			} else if (this.getSolverType() == 200) { // SuiteSparse
				double[] w = new double[sel.getBVector().getSize()];
				w = ((SparseMatrix) cuu).sparseSolver2(sel.getBVector().getVector(), w);
				sel.setXVector(new IVector(w));
				solverName = "SuiteSparse/umfpack";

			} else if (this.getSolverType() == 201) { // SuiteSparse
				double[] w = new double[sel.getBVector().getSize()];
				w = ((SparseMatrix) cuu).babuskaSparseSolver(sel.getBVector().getVector(), w);
				sel.setXVector(new IVector(w));
				solverName = "SuiteSparse/umfpack (Babuska)";

			} else {
				sel.croutSolver(cuu, sel.getBVector());
				solverName = "Default (Crout)";
			}

			endTime = System.currentTimeMillis();			
			System.out.println("Solver type: " + solverName + " took " + (endTime - startTime) + "ms");
			System.out.println("Condition number is: " + cuu.cond2norm());
			if (!(cuu instanceof SparseMatrix) && !(cuu instanceof SkylineMatrix) && !(cuu instanceof FlameMatrix)) {
				IConsole.println("\nCondition number is: " + cuu.normInf() * cuu.inverse().normInf());
			}
			if (cuu instanceof SparseMatrix) { 
				IConsole.println("Umfpack condition number estimate is: " + ((SparseMatrix) cuu).getConditionNumber());
			}
			IVector xuEn = sel.getXVector();
			assembler.setXu(sel.getXVector());
			
//			System.out.println("Displacement is:\n" + sel.getXVector());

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
			
//			IVector desl = assembler.getX();
//			IVector forc = assembler.getE();
//			double strainEnergy = (desl.dot(forc)) / 2;
//			System.out.println("Strain Energy = " + strainEnergy);
			
//			--------------------------------------------------------------------------------------
//			System.out.println("\nStresses\n=============");
//			***For geometric mesh with 10% and N4 (geo10N4.xml) with 50 elements
//			GFemElement eGlobal = ((GFemElement) assembler.getModel().getElement("E22"));
//			
//			***For geometric mesh with 10% and N4 (geo10N4.xml) 200 elements
//			GFemElement eGlobal = ((GFemElement) assembler.getModel().getElement("E93"));
//			
//			***For geometric mesh with 10% and N4 (geo10N4.xml) 800 elements
//			GFemElement eGlobal = ((GFemElement) assembler.getModel().getElement("E481"));
			
//			double[] b = {7.95552, 0, 0};
//			double[] a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//			IVector abc = eGlobal.getPointDualInternalVariables(a);
//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//			b[0] = 7.986;
//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//			abc = eGlobal.getPointDualInternalVariables(a);
//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//			b[0] = 7.992;
//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//			abc = eGlobal.getPointDualInternalVariables(a);
//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//			b[0] = 7.994;
//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//			abc = eGlobal.getPointDualInternalVariables(a);
//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//			b[0] = 7.995;
//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//			abc = eGlobal.getPointDualInternalVariables(a);
//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//			b[0] = 7.996;
//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//			abc = eGlobal.getPointDualInternalVariables(a);
//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//			b[0] = 7.997;
//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//			abc = eGlobal.getPointDualInternalVariables(a);
//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//			b[0] = 7.9984;
//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//			abc = eGlobal.getPointDualInternalVariables(a);
//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//			b[0] = 7.99896;
//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//			abc = eGlobal.getPointDualInternalVariables(a);
//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//			b[0] = 7.99944;
//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//			abc = eGlobal.getPointDualInternalVariables(a);
//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
			
		
//			***For plate with 16 elements
//			GFemElement eGlobal = ((GFemElement) assembler.getModel().getElement("F16"));
//			
//			double[] b = {3.75, 5, 0};
//			double[] a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//			IVector abc = eGlobal.getPointDualInternalVariables(a);
//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//			b[0] = 4.0;
//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//			abc = eGlobal.getPointDualInternalVariables(a);
//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//			b[0] = 4.5;
//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//			abc = eGlobal.getPointDualInternalVariables(a);
//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//			b[0] = 4.75;
//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//			abc = eGlobal.getPointDualInternalVariables(a);
//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//			b[0] = 4.85;
//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//			abc = eGlobal.getPointDualInternalVariables(a);
//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//			b[0] = 4.90;
//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//			abc = eGlobal.getPointDualInternalVariables(a);
//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//			b[0] = 4.95;
//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//			abc = eGlobal.getPointDualInternalVariables(a);
//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//			b[0] = 4.97;
//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//			abc = eGlobal.getPointDualInternalVariables(a);
//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//			b[0] = 4.98;
//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//			abc = eGlobal.getPointDualInternalVariables(a);
//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//			b[0] = 4.99;
//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//			abc = eGlobal.getPointDualInternalVariables(a);
//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//			b[0] = 5.0;
//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//			abc = eGlobal.getPointDualInternalVariables(a);
//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
			
////			***For plate with 625 elements
//			System.out.println("\nDisplacements\n================");
//			GFemElement e1 = ((GFemElement) assembler.getModel().getElement("E619"));
//			
//			double[] bDisp = {3.75, 5, 0};
//			System.out.println("Displacement at, (x, y) = (" + bDisp[0] + ", " + bDisp[1] + ") is:---> " + this.giveMeDisplacement(bDisp, e1));
//			bDisp[0] = 4.0;
//			e1 = ((GFemElement) assembler.getModel().getElement("E621"));
//			System.out.println("Displacement at, (x, y) = (" + bDisp[0] + ", " + bDisp[1] + ") is:---> " + this.giveMeDisplacement(bDisp, e1));
//			bDisp[0] = 4.5;
//			e1 = ((GFemElement) assembler.getModel().getElement("E623"));
//			System.out.println("Displacement at, (x, y) = (" + bDisp[0] + ", " + bDisp[1] + ") is:---> " + this.giveMeDisplacement(bDisp, e1));
//			bDisp[0] = 4.75;
//			e1 = ((GFemElement) assembler.getModel().getElement("E624"));
//			System.out.println("Displacement at, (x, y) = (" + bDisp[0] + ", " + bDisp[1] + ") is:---> " + this.giveMeDisplacement(bDisp, e1));
//			bDisp[0] = 4.85;
//			e1 = ((GFemElement) assembler.getModel().getElement("E625"));
//			System.out.println("Displacement at, (x, y) = (" + bDisp[0] + ", " + bDisp[1] + ") is:---> " + this.giveMeDisplacement(bDisp, e1));
//			bDisp[0] = 4.90;
//			System.out.println("Displacement at, (x, y) = (" + bDisp[0] + ", " + bDisp[1] + ") is:---> " + this.giveMeDisplacement(bDisp, e1));
//			bDisp[0] = 4.95;
//			System.out.println("Displacement at, (x, y) = (" + bDisp[0] + ", " + bDisp[1] + ") is:---> " + this.giveMeDisplacement(bDisp, e1));
//			bDisp[0] = 4.97;
//			System.out.println("Displacement at, (x, y) = (" + bDisp[0] + ", " + bDisp[1] + ") is:---> " + this.giveMeDisplacement(bDisp, e1));
//			bDisp[0] = 4.98;
//			System.out.println("Displacement at, (x, y) = (" + bDisp[0] + ", " + bDisp[1] + ") is:---> " + this.giveMeDisplacement(bDisp, e1));
//			bDisp[0] = 4.99;
//			System.out.println("Displacement at, (x, y) = (" + bDisp[0] + ", " + bDisp[1] + ") is:---> " + this.giveMeDisplacement(bDisp, e1));
//			bDisp[0] = 5.0;
//			System.out.println("Displacement at, (x, y) = (" + bDisp[0] + ", " + bDisp[1] + ") is:---> " + this.giveMeDisplacement(bDisp, e1));
//			
//			
//			System.out.println("\nStresses\n=============");
//			GFemElement eGlobal = ((GFemElement) assembler.getModel().getElement("E619"));
//			
//			double[] b = {3.75, 5, 0};
//			double[] a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//			IVector abc = eGlobal.getPointDualInternalVariables(a);
//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//			b[0] = 4.0;
//			eGlobal = ((GFemElement) assembler.getModel().getElement("E621"));
//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//			abc = eGlobal.getPointDualInternalVariables(a);
//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//			b[0] = 4.5;
//			eGlobal = ((GFemElement) assembler.getModel().getElement("E623"));
//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//			abc = eGlobal.getPointDualInternalVariables(a);
//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//			b[0] = 4.75;
//			eGlobal = ((GFemElement) assembler.getModel().getElement("E624"));
//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//			abc = eGlobal.getPointDualInternalVariables(a);
//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//			b[0] = 4.85;
//			eGlobal = ((GFemElement) assembler.getModel().getElement("E625"));
//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//			abc = eGlobal.getPointDualInternalVariables(a);
//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//			b[0] = 4.90;
//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//			abc = eGlobal.getPointDualInternalVariables(a);
//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//			b[0] = 4.95;
//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//			abc = eGlobal.getPointDualInternalVariables(a);
//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//			b[0] = 4.97;
//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//			abc = eGlobal.getPointDualInternalVariables(a);
//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//			b[0] = 4.98;
//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//			abc = eGlobal.getPointDualInternalVariables(a);
//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//			b[0] = 4.99;
//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//			abc = eGlobal.getPointDualInternalVariables(a);
//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//			b[0] = 5.0;
//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//			abc = eGlobal.getPointDualInternalVariables(a);
//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//			
			
//			***For plate with 2500 elements
//			System.out.println("\nDisplacements\n================");
//			GFemElement e1 = ((GFemElement) assembler.getModel().getElement("E1851"));
//			
//			double[] bDisp = {3.75, 5, 0};
//			System.out.println("Displacement at, (x, y) = (" + bDisp[0] + ", " + bDisp[1] + ") is:---> " + this.giveMeDisplacement(bDisp, e1));
//			bDisp[0] = 4.0;
//			e1 = ((GFemElement) assembler.getModel().getElement("E2001"));
//			System.out.println("Displacement at, (x, y) = (" + bDisp[0] + ", " + bDisp[1] + ") is:---> " + this.giveMeDisplacement(bDisp, e1));
//			bDisp[0] = 4.5;
//			e1 = ((GFemElement) assembler.getModel().getElement("E2251"));
//			System.out.println("Displacement at, (x, y) = (" + bDisp[0] + ", " + bDisp[1] + ") is:---> " + this.giveMeDisplacement(bDisp, e1));
//			bDisp[0] = 4.75;
//			e1 = ((GFemElement) assembler.getModel().getElement("E2351"));
//			System.out.println("Displacement at, (x, y) = (" + bDisp[0] + ", " + bDisp[1] + ") is:---> " + this.giveMeDisplacement(bDisp, e1));
//			bDisp[0] = 4.85;
//			e1 = ((GFemElement) assembler.getModel().getElement("E2401"));
//			System.out.println("Displacement at, (x, y) = (" + bDisp[0] + ", " + bDisp[1] + ") is:---> " + this.giveMeDisplacement(bDisp, e1));
//			bDisp[0] = 4.90;
//			e1 = ((GFemElement) assembler.getModel().getElement("E2451"));
//			System.out.println("Displacement at, (x, y) = (" + bDisp[0] + ", " + bDisp[1] + ") is:---> " + this.giveMeDisplacement(bDisp, e1));
//			bDisp[0] = 4.95;
//			System.out.println("Displacement at, (x, y) = (" + bDisp[0] + ", " + bDisp[1] + ") is:---> " + this.giveMeDisplacement(bDisp, e1));
//			bDisp[0] = 4.97;
//			System.out.println("Displacement at, (x, y) = (" + bDisp[0] + ", " + bDisp[1] + ") is:---> " + this.giveMeDisplacement(bDisp, e1));
//			bDisp[0] = 4.98;
//			System.out.println("Displacement at, (x, y) = (" + bDisp[0] + ", " + bDisp[1] + ") is:---> " + this.giveMeDisplacement(bDisp, e1));
//			bDisp[0] = 4.99;
//			System.out.println("Displacement at, (x, y) = (" + bDisp[0] + ", " + bDisp[1] + ") is:---> " + this.giveMeDisplacement(bDisp, e1));
//			bDisp[0] = 5.0;
//			System.out.println("Displacement at, (x, y) = (" + bDisp[0] + ", " + bDisp[1] + ") is:---> " + this.giveMeDisplacement(bDisp, e1));
//			
//			
//			System.out.println("\nStresses\n=============");
//			GFemElement eGlobal = ((GFemElement) assembler.getModel().getElement("E1851"));
//			
//			double[] b = {3.75, 5, 0};
//			double[] a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//			IVector abc = eGlobal.getPointDualInternalVariables(a);
//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//			b[0] = 4.0;
//			eGlobal = ((GFemElement) assembler.getModel().getElement("E2001"));
//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//			abc = eGlobal.getPointDualInternalVariables(a);
//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//			b[0] = 4.5;
//			eGlobal = ((GFemElement) assembler.getModel().getElement("E2251"));
//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//			abc = eGlobal.getPointDualInternalVariables(a);
//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//			b[0] = 4.75;
//			eGlobal = ((GFemElement) assembler.getModel().getElement("E2351"));
//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//			abc = eGlobal.getPointDualInternalVariables(a);
//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//			b[0] = 4.85;
//			eGlobal = ((GFemElement) assembler.getModel().getElement("E2401"));
//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//			abc = eGlobal.getPointDualInternalVariables(a);
//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//			b[0] = 4.90;
//			eGlobal = ((GFemElement) assembler.getModel().getElement("E2451"));
//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//			abc = eGlobal.getPointDualInternalVariables(a);
//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//			b[0] = 4.95;
//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//			abc = eGlobal.getPointDualInternalVariables(a);
//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//			b[0] = 4.97;
//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//			abc = eGlobal.getPointDualInternalVariables(a);
//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//			b[0] = 4.98;
//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//			abc = eGlobal.getPointDualInternalVariables(a);
//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//			b[0] = 4.99;
//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//			abc = eGlobal.getPointDualInternalVariables(a);
//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//			b[0] = 5.0;
//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//			abc = eGlobal.getPointDualInternalVariables(a);
//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
			
//			***For L-shape plate
//			System.out.println("\nDisplacements\n================");
//			GFemElement e1 = ((GFemElement) assembler.getModel().getElement("F56"));
//			GFemElement e1 = ((GFemElement) assembler.getModel().getElement("F630"));
//			GFemElement e1 = ((GFemElement) assembler.getModel().getElement("F1608"));
////			GFemElement e1 = ((GFemElement) assembler.getModel().getElement("E945"));
//			
//			double[] bDisp = {0.375, 0.5, 0};
//			System.out.println("Displacement at, (x, y) = (" + bDisp[0] + ", " + bDisp[1] + ") is:---> " + this.giveMeDisplacement(bDisp, e1));
////			bDisp[0] = 0.395;
////			e1 = ((GFemElement) assembler.getModel().getElement("E980"));
////			System.out.println("Displacement at, (x, y) = (" + bDisp[0] + ", " + bDisp[1] + ") is:---> " + this.giveMeDisplacement(bDisp, e1));
//			bDisp[0] = 0.415;
//			e1 = ((GFemElement) assembler.getModel().getElement("F1632"));
////			e1 = ((GFemElement) assembler.getModel().getElement("E1050"));
//			System.out.println("Displacement at, (x, y) = (" + bDisp[0] + ", " + bDisp[1] + ") is:---> " + this.giveMeDisplacement(bDisp, e1));
//			bDisp[0] = 0.44;
////			e1 = ((GFemElement) assembler.getModel().getElement("F64"));
//			e1 = ((GFemElement) assembler.getModel().getElement("F1680"));
////			e1 = ((GFemElement) assembler.getModel().getElement("E1085"));
//			System.out.println("Displacement at, (x, y) = (" + bDisp[0] + ", " + bDisp[1] + ") is:---> " + this.giveMeDisplacement(bDisp, e1));
//			bDisp[0] = 0.47;
//			e1 = ((GFemElement) assembler.getModel().getElement("F1704"));
//			System.out.println("Displacement at, (x, y) = (" + bDisp[0] + ", " + bDisp[1] + ") is:---> " + this.giveMeDisplacement(bDisp, e1));
//			bDisp[0] = 0.485;
//			e1 = ((GFemElement) assembler.getModel().getElement("F1728"));
//			System.out.println("Displacement at, (x, y) = (" + bDisp[0] + ", " + bDisp[1] + ") is:---> " + this.giveMeDisplacement(bDisp, e1));
//			bDisp[0] = 0.495;
////			e1 = ((GFemElement) assembler.getModel().getElement("E1225"));
//			System.out.println("Displacement at, (x, y) = (" + bDisp[0] + ", " + bDisp[1] + ") is:---> " + this.giveMeDisplacement(bDisp, e1));
//			bDisp[0] = 0.498;
//			System.out.println("Displacement at, (x, y) = (" + bDisp[0] + ", " + bDisp[1] + ") is:---> " + this.giveMeDisplacement(bDisp, e1));
//			bDisp[0] = 0.50;
//			System.out.println("Displacement at, (x, y) = (" + bDisp[0] + ", " + bDisp[1] + ") is:---> " + this.giveMeDisplacement(bDisp, e1));
//			
//			
//			System.out.println("\nStresses\n=============");
////			GFemElement eGlobal = ((GFemElement) assembler.getModel().getElement("F56"));
////			GFemElement eGlobal = ((GFemElement) assembler.getModel().getElement("F630"));
//			GFemElement eGlobal = ((GFemElement) assembler.getModel().getElement("F1608"));
////			GFemElement eGlobal = ((GFemElement) assembler.getModel().getElement("E945"));
//			
//			double[] b = {0.375, 0.5, 0};
//			double[] a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//			IVector abc = eGlobal.getPointDualInternalVariables(a);
//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//			b[0] = 0.415;
//			eGlobal = ((GFemElement) assembler.getModel().getElement("F1632"));
//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//			abc = eGlobal.getPointDualInternalVariables(a);
//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//			b[0] = 0.44;
////			eGlobal = ((GFemElement) assembler.getModel().getElement("F64"));
//			eGlobal = ((GFemElement) assembler.getModel().getElement("F1680"));
////			eGlobal = ((GFemElement) assembler.getModel().getElement("E1085"));
//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//			abc = eGlobal.getPointDualInternalVariables(a);
//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//			b[0] = 0.47;
//			eGlobal = ((GFemElement) assembler.getModel().getElement("F1704"));
//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//			abc = eGlobal.getPointDualInternalVariables(a);
//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//			b[0] = 0.485;
//			eGlobal = ((GFemElement) assembler.getModel().getElement("F1728"));
//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//			abc = eGlobal.getPointDualInternalVariables(a);
//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//			b[0] = 0.495;
////			eGlobal = ((GFemElement) assembler.getModel().getElement("E1225"));
//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//			abc = eGlobal.getPointDualInternalVariables(a);
//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//			b[0] = 0.498;
//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//			abc = eGlobal.getPointDualInternalVariables(a);
//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//			b[0] = 0.50;
//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//			abc = eGlobal.getPointDualInternalVariables(a);
//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
			
			if (this.assembler.getModel() instanceof GFemModel || this.assembler.getModel() instanceof MfreeModel) {
				IVector desl = null;
				IVector desl1 = null;
				if (this.assembler.getModel() instanceof HpCloudModel) {
					desl = xuEn;
					IConsole.println("Displacement parameter = [" + xuEn + "]");
					//System.out.println("Displacement parameter = [" + xuEn + "]");
					desl1 = assembler.getX();
					IConsole.println("Displacement = [" + desl1 + "]");
					//System.out.println("Displacement = [" + desl1 + "]");
				} else {
					desl = assembler.getX();
//					IConsole.println("Displacement = [" + desl + "]");
					//System.out.println("Displacement = [" + desl + "]");
				}
				IVector forc = assembler.getE();
				IConsole.println("Force = [" + forc + "]");
				//System.out.println("Force = [" + forc + "]");
				forc.add(assembler.getN());
				double strainEnergy = (desl.dot(forc)) / 2;
				int nGL = forc.getSize();
				System.out.println("Strain Energy = " + strainEnergy);
				System.out.println("Degrees of freedom = " + nGL);
				//System.out.println(" Strain Energy = " + strainEnergy);
				//System.out.println("Degrees of freedom = " + nGL);
			}
			
//			 GFemElement e1 = ((GFemElement) assembler.getModel().getElement("E46"));
//			 double[] b = {8, 0, 0};
//			 System.out.println("Displacement at, (x, y) = (" + b[0] + ", " + b[1] + ") is:---> " + this.giveMeDisplacement(b, e1));
//			 b[0] = 9.0;
//			 System.out.println("Displacement at, (x, y) = (" + b[0] + ", " + b[1] + ") is:---> " + this.giveMeDisplacement(b, e1));
//			 b[0] = 10.0;
//			 System.out.println("Displacement at, (x, y) = (" + b[0] + ", " + b[1] + ") is:---> " + this.giveMeDisplacement(b, e1));
//			 
//			 e1 = ((GFemElement) assembler.getModel().getElement("E21"));
//			 b[0] = 9.0;
//			 System.out.println("Displacement at, (x, y) = (" + b[0] + ", " + b[1] + ") is:---> " + this.giveMeDisplacement(b, e1));
//			 b[0] = 10.0;
//			 System.out.println("Displacement at, (x, y) = (" + b[0] + ", " + b[1] + ") is:---> " + this.giveMeDisplacement(b, e1));

		} else {
//			Iterator<LoadCombination> it = this.assembler.getModel().getLoadCombinationsList().iterator();
//			while (it.hasNext()) {
//				assembler.initLoading();
//				System.out.println("Solving for Load Combination " + loadCombination.getLabel());
			
				assembler.addLoading(loadCombination);
				
				sel.setBVector(new IVector(assembler.getSizeOfXp()));
				
//				sel.setAMatrix(assembler.getCpu());
//				sel.setXVector(assembler.getXu());
//				sel.solverB();
				sel.subFromBVector(assembler.getEu());
				sel.addToBVector(this.getCppXp());
				// Subtracting possibles dual variables previously set.
				sel.subFromBVector(assembler.getNu());
				
				assembler.setNu(sel.getBVector());
				assembler.setXp();
				assembler.update();
//			}
		}
	}

	/**
	 * Returns the Cup*Xp of this Assembler FemModel.
	 * <p>
	 * The data is stored in the same order of equations.<br>
	 * Ex.: CupXp[0] is related to equation -1.
	 * @return The Cup*Xp of this Assembler FemModel.
	 * @throws Exception (Added by Luciana, 08/07/07, in order to not break the execution when
	 *         runned by web Service - substitution of system.exit)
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
	 * <p>
	 * The data is stored in the same order of equations.<br>
	 * Ex.: CppXp[0] is related to equation -1.
	 * @return The Cpp*Xp of this Assembler FemModel.
	 * @throws Exception (Added by Luciana, 08/07/07, in order to not break the execution when
	 *         runned by web Service - substitution of system.exit)
	 */
	private IVector getCppXp() throws Exception {
		IMatrix cpp = assembler.getCpp();
		IVector fed = new IVector(cpp.getNumRow());
		fed.mul(cpp, assembler.getXp());
		return (fed);
	}

	/** {@inheritDoc} */
	@Override
	public void addObserver(Observer arg0) {
	}

	/** {@inheritDoc} */
	@Override
	public LoadCombination getLoadCombination() {
		return loadCombination;
	}

	/** {@inheritDoc} */
	@Override
	public ValueCombination getRestraintCombination() {
		return restraintCombination;
	}

	/** {@inheritDoc} */
	@Override
	public void setLoadCombination(LoadCombination lc) {
		this.getAssembler().getModel().setCurrentLoadCombination(lc.getLabel());
		this.loadCombination = lc;
	}

	/** {@inheritDoc} */
	@Override
	public void setRestraintCombination(ValueCombination lc) {
		((GFemModel) this.getAssembler().getModel()).setCurrentRestraintCombination(lc.getLabel());
		this.restraintCombination = lc;
	}

	/** {@inheritDoc} */
	@Override
	public boolean isCombinable(AnalysisModel am) {
		if (am instanceof Axisymmetric || am instanceof Beam || am instanceof BFSKirchhoffPlate || am instanceof CKZKirchhoffPlate || am instanceof CowperKirchhoffPlate || am instanceof EulerSpaceFrame || am instanceof Grid || am instanceof Heterosis || am instanceof Line_1D || am instanceof Line_2D || am instanceof Line_3D || am instanceof MZCKirchhoffPlate || am instanceof PlaneFrame || am instanceof PlaneStrain || am instanceof PlaneStress || am instanceof PlaneTruss
				|| am instanceof PolarPlaneStrain || am instanceof PolarPlaneStress || am instanceof ReissnerMindlinPlate || am instanceof Solid || am instanceof SpaceFrame || am instanceof SpaceTruss || am instanceof TimoshenkoSpaceFrame) {
			return true;
		}
		return false;
	}

	/**
	 * @return the sel
	 */
	public LinearEquationSystems getSel() {
		return sel;
	}

	// b is global coordinate and e1 is the element that b lies on it.
	/**
	 * @param b global coordinate
	 * @param e1 is the element that b lies on it
	 * @return Ivector.
	 */
	public IVector giveMeDisplacement(double[] b, GFemElement e1) {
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
			if (e1.getAnalysisModel() instanceof GFemReissnerMindlinPlate){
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
		return displacement;
	}
	
}
