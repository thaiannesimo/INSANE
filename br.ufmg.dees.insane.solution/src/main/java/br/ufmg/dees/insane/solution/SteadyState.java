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
import br.ufmg.dees.insane.model.gfemModel.model.GFemModel;
import br.ufmg.dees.insane.model.hpCloudModel.model.HpCloudModel;
import br.ufmg.dees.insane.model.mfreeModel.MfreeModel;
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
					}
					sel.addToBVector(f);
				}
			}

			IMatrix cuu = null;;
			SparseMatrix sm = null;
//			FlameMatrix fm = null;

			if (this.getSolverType() == 9) {
				cuu = (SkylineMatrix) assembler.getCuu();
			} else if (this.getSolverType() == 8) {
				cuu = (MatrizSkyline) assembler.getCuu();
			} else if (this.getSolverType() == 100) {
				cuu = (FlameMatrix) assembler.getCuu();
			} else {
				cuu = assembler.getCuu();
			}
			sel.setAMatrix(cuu);
			
			if (this.getSolverType() == 100) {
//				long startTime = System.currentTimeMillis();
//				fm = new FlameMatrix(cuu);
//				long endTime = System.currentTimeMillis();
//				System.out.println("\nConstructing Flame Matrix from IMatrix took " + (endTime - startTime) + "ms\n");
//				System.out.println("NEQ = " + fm.getNumRow());
			} else if (this.getSolverType() == 200) {
				long startTime = System.currentTimeMillis();
				sm = new SparseMatrix(cuu);
				long endTime = System.currentTimeMillis();
				System.out.println("\nConstructing Sparse Matrix from IMatrix took " + (endTime - startTime) + "ms\n");
				System.out.println("NEQ = " + sm.getSysOrder() + " e NNZ = " + sm.getNumberOfNonzeros());
			}
			
//			// begin debug  -rps  (I will need this for a while. (10/03/2015)
//			// get the system environment variables    
//			Map<String, String> envMap = System.getenv();
//			boolean debug = false;
//			if (envMap.get("INSANE_DEBUG") != null && envMap.get("INSANE_DEBUG").toLowerCase().equals("true")) {
//				debug = true;
//			}
//
//			if (debug) {
//				try {
//					FileWriter write = new FileWriter("matriz.txt", false);
//					PrintWriter line = new PrintWriter(write);
//					double x;
//					for (int i = 0; i < cuu.getNumRow(); i++) {
//						for (int j = 0; j < cuu.getNumCol(); j++) {
//							x = cuu.getElement(i, j);
//							if (x != 0) {
//								line.printf("%5d %5d %1d%n", i + 1, j + 1, 1);
//							} else {
//								line.printf("%5d %5d %1d%n", i + 1, j + 1, 0);
//							}
////							line.printf("%4d  %4d  %20.12f%n", i + 1, j + 1, cuu.getElement(i, j));
////							if (cuu.getElement(i, j) != 0) {
////								if (i == j) {
////									line.printf(" D");
////								} else {
////									line.printf(" X");
////								}
////							} else {
////								line.printf("  ");
////							}
//						}
////						line.printf(" %d%n", (i + 1));
//					}
//					line.close();
//				} catch (IOException e) {
//					System.out.println("*** Error exporting matrix to file SteadyState::getCuu() ***");
//				}
////			}
////			// end debug

			// Choice of the solver:
			long startTime = System.currentTimeMillis();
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
							MatrizSkyline m = new MatrizSkyline(((MatrizSkyline) cuu).getN(), ((MatrizSkyline) cuu).getCh());
//							MatrizSkyline m = new MatrizSkyline((MatrizSkyline) cuu);
//							((MatrizSkyline) cuu).choleskyD((MatrizSkyline) cuu);
							((MatrizSkyline) cuu).choleskyD(m);
							y.choleskyDBackSolve(m, sel.getBVector());
							sel.setXVector(y);
							solverName = "Cholesky Skyline";

						} else if (this.getSolverType() == 9) { // LDL^T Skyline
							sel.setXVector(((SkylineMatrix) cuu).ldltSolver(sel.getBVector(), 3));
							solverName = "LDL^T Skyline";

						} else if (this.getSolverType() == 100) { // Flame 
							double[] w = new double[sel.getBVector().getSize()];
							w = ((FlameMatrix) cuu).flameSolve(sel.getBVector().getVector(), w);
//							w = fm.flameSolve(sel.getBVector().getVector(), w);
							sel.setXVector(new IVector(w));
							solverName = "Flame";
							
						} else if (this.getSolverType() == 200) { // SuiteSparse
							double[] w = new double[sel.getBVector().getSize()];
							w = sm.sparseSolver(sel.getBVector().getVector(), w);
							sel.setXVector(new IVector(w));
							solverName = "SuiteSparse/umfpack";
							
						} else {
							sel.croutSolver(cuu, sel.getBVector());
							solverName = "Default (Crout)";
						}
						
			long endTime = System.currentTimeMillis();
			System.out.println("\nSolver type: " + solverName + " took " + (endTime - startTime) + "ms");
			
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
					System.out.println("Displacement parameter = [" + xuEn + "]");
					desl1 = assembler.getX();
					System.out.println("Displacement = [" + desl1 + "]");
				} else {
					desl = assembler.getX();
					System.out.println("Displacement = [" + desl + "]");
				}
				IVector forc = assembler.getE();
				System.out.println("Force = [" + forc + "]");
				forc.add(assembler.getN());
				double strainEnergy = (desl.dot(forc)) / 2;
				int nGL = forc.getSize();
				System.out.println(" Strain Energy = " + strainEnergy);
				System.out.println("Degrees of freedom = " + nGL);
			}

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

}
