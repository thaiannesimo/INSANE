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

import java.io.DataOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.io.Serializable;
import java.util.Iterator;
import java.util.Observable;
import java.util.Observer;

import no.uib.cipr.matrix.Matrix;
import no.uib.cipr.matrix.Vector;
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
import br.ufmg.dees.insane.analysisModel.TimoSpaceFrame;
import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.assembler.GFemAssembler;
import br.ufmg.dees.insane.model.gfemModel.gfemElement.GFemElement;
import br.ufmg.dees.insane.model.gfemModel.model.GFemModel;
import br.ufmg.dees.insane.model.mfreeModel.MfreeModel;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.LinearEquationSystems;
import br.ufmg.dees.insane.util.linearAlgebra.TestedeDesempenho;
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
	private int solverType;
	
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
			// System.out.println("Solving for Load Combination " +
			// loadCombination.getLabel());

			sel.setBVector(new IVector(assembler.getSizeOfXu()));
			assembler.addLoading(loadCombination);
			if ((assembler instanceof GFemAssembler) && (this.restraintCombination != null))  {
				((GFemAssembler) assembler).addRestraints(restraintCombination);
			}
			IVector v = assembler.getNp();
			sel.addToBVector(v);
			sel.addToBVector(assembler.getEp());		
			sel.addToBVector(this.getCupXp());
			IMatrix cuu = assembler.getCuu();
			sel.setAMatrix(cuu);
			
			
			// Choice of the solver:
			if (solverType == 1) { // Cholesky method
				sel.choleskySolver(cuu, sel.getBVector());

			} else if (solverType == 2) { // Crout method
				sel.croutSolver(cuu, sel.getBVector());

			} else if (solverType == 3) { // Pre-Conditioned Conjugate Gradients method
				sel.preconditionedConjugateGradientsSolver(cuu, sel.getBVector());

			} else if (solverType == 4) { // Babuska Method
				
				sel.babuskaSolverWithPCCGDiag(cuu, sel.getBVector());

			} else if (solverType == 5) { // Teste de Desemepenho
				TestedeDesempenho teste = new TestedeDesempenho(sel);
				teste.testeCholeskyXCrout();
				teste.testeCholeskyXGradientesPC();
				teste.testeGradientesPCXGradientesMTJ();
				teste.testeGradientesPCXGradientesMTJPCJacobi();
				teste.testeGradientesMTJPCJacobiXGradientesMTJPCICP();

				sel.choleskySolver(cuu, sel.getBVector());

			} else {
				sel.croutSolver();
			}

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
			
//			if (solverType == 4 || this.assembler.getModel() instanceof MfreeModel) {  // by rps
				IVector desl = assembler.getX();
				IVector forc = assembler.getE();
				forc.add(assembler.getN());
				double strainEnergy = (desl.dot(forc)) / 2;
				for (int i = 0; i < desl.getSize(); i++) {
					System.out.format("%4d  %20.10E  %20.10f%n", i, desl.getElement(i), forc.getElement(i));
				}
				System.out.println(" Strain Energy = " + strainEnergy);
//			}
			
		} else {
			Iterator<LoadCombination> it = this.assembler.getModel().getLoadCombinationsList().iterator();
			while (it.hasNext()) {
				assembler.initLoading();
				System.out.println("Solving for Load Combination " + loadCombination.getLabel());
				sel.setBVector(new IVector(assembler.getSizeOfXp()));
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
			}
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
				|| am instanceof PolarPlaneStrain || am instanceof PolarPlaneStress || am instanceof ReissnerMindlinPlate || am instanceof Solid || am instanceof SpaceFrame || am instanceof SpaceTruss || am instanceof TimoSpaceFrame) {
			return true;
		}
		return false;
	}

	/**
	 * @return int.
	 */
	public int getSolverType() {
		return solverType;
	}

	/**
	 * @param solverType int
	 */
	public void setSolverType(int solverType) {
		this.solverType = solverType;
	}

	/**
	 * @return the sel
	 */
	public LinearEquationSystems getSel() {
		return sel;
	}

	/**
	 * @param iM IMatrix
	 * @param m Matrix
	 */
	public void iMatrixToMatrix(IMatrix iM, Matrix m) {
		for (int i = 0; i < m.numRows(); i++) {
			for (int j = 0; j < m.numColumns(); j++) {
				if (iM.getElement(i, j) != 0) {
					m.set(i, j, iM.getElement(i, j));
				}
			}
		}
	}

	/**
	 * @param iV IVector
	 * @param v vector
	 */
	public void iVectorToVector(IVector iV, Vector v) {
		for (int i = 0; i < v.size(); i++) {
			if (iV.getElement(i) != 0) {
				v.set(i, iV.getElement(i));
			}
		}
	}

}
