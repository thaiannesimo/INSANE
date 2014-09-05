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

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Map;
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
import br.ufmg.dees.insane.model.femModel.element.NodalIntegrationCell;
import br.ufmg.dees.insane.model.gfemModel.model.GFemModel;
import br.ufmg.dees.insane.model.mfreeModel.MfreeModel;
import br.ufmg.dees.insane.model.mfreeModel.node.MfreeNode;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.LinearEquationSystems;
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

			if (this.assembler.getModel() instanceof MfreeModel) {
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

			IMatrix cuu = assembler.getCuu();
			sel.setAMatrix(cuu);
			
			// begin debug  -rps
			// get the system environment variables    
			Map<String, String> envMap = System.getenv();
			boolean debug = false;
			if (envMap.get("INSANE_DEBUG") != null && envMap.get("INSANE_DEBUG").toLowerCase().equals("true")) {
				debug = true;
			}

			if (debug) {
				try {
					FileWriter write = new FileWriter("matriz.txt", false);
					PrintWriter line = new PrintWriter(write);

					for (int i = 0; i < cuu.getNumRow(); i++) {
						for (int j = 0; j < cuu.getNumCol(); j++) {
							//line.printf("%4d  %4d  %f%n", i + 1, j + 1, cuu.getElement(i, j));
							if (cuu.getElement(i, j) != 0) {
								if (i == j) {
									line.printf(" D");
								} else {
									line.printf(" X");
								}
							} else {
								line.printf("  ");
							}
						}
						line.printf(" %d%n", (i + 1));
					}
					line.close();
				} catch (IOException e) {
					System.out.println("*** Error exporting matrix to file SteadyState::getCuu() ***");
				}
			}
			// end debug

			// Choice of the solver:
			if (this.getSolverType() == 1) { // Babuska Method with Pre-Conditioned Conjugate Gradients
				sel.babuskaSolverWithPCCGDiag(cuu, sel.getBVector());

			} else if (this.getSolverType() == 2) { // Babuska Method with Crout
				sel.babuskaSolverWithCrout(cuu, sel.getBVector());

			} else if (this.getSolverType() == 3) { // Babuska Method with Cholesky
				sel.babuskaSolverWithCholesky(cuu, sel.getBVector());

			} else if (this.getSolverType() == 4) { // Babuska Method with with Pre-Conditioned Conjugate Gradients and Cholesky
				sel.babuskaSolverWithPCCGCholInc(cuu, sel.getBVector());

			} else if (this.getSolverType() == 5) { // Cholesky Method
				sel.choleskySolver(cuu, sel.getBVector());

			} else if (this.getSolverType() == 6) { // Crout Method
				sel.croutSolver(cuu, sel.getBVector());

			} else if (this.getSolverType() == 7) { // Pre-Conditioned Conjugate Gradients Method
				sel.preconditionedConjugateGradientsSolver(cuu, sel.getBVector());

			} else {
				//sel.babuskaSolverWithPCCGDiag(cuu, sel.getBVector()); // Babuska Method with Pre-Conditioned Conjugate Gradients
				sel.croutSolver(cuu, sel.getBVector()); // Crout Method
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

			if (this.assembler.getModel() instanceof GFemModel || this.assembler.getModel() instanceof MfreeModel) {
				IVector desl = assembler.getX();
				IVector forc = assembler.getE();
				forc.add(assembler.getN());
//				double strainEnergy = (desl.dot(forc)) / 2;

				//double sCNIstrainEnergy = 0.0;
				//double analyticalStrainEnergy = 0.0;
				//double bStrainEnergy = 0.0;
				double sCNIstrainEnergy = 0.0;
				//IVector diffStressesSCNI = new IVector(3);
				//IVector diffStressesB = new IVector(3);
				//double totalArea = 0.0;
				double difU = 0.0;
				double difV = 0.0;
				double normSCNI = 0.0;
				double normB = 0.0;
				double count = 0.0;
				double countErrors = 0.0;
				double nDof = 0.0;
				double uNorm = 0.0;
				double internalNorm = 0.0;
				
				if (this.assembler.getModel().getIntegrationScheme().equals(MfreeModel.SCNI)) {

					ArrayList<MfreeNode> mfNodes = ((MfreeModel) this.assembler.getModel()).getMfreeNodesList();
					nDof = mfNodes.size() * 2.0;
					IVector sCNIstresses = new IVector(3);
					IVector sCNIstrains = new IVector(3);
					IVector analyticalStresses = new IVector(3);
					IVector analyticalStrains = new IVector(3);
					IVector bStresses = new IVector(3);
					IVector bStrains = new IVector(3);
					double e = 20000;
					double ni = 0.3;
					
					for (int i = 0; i < mfNodes.size(); ++i) {
						double[] a = null;

						sCNIstresses = mfNodes.get(i).getNodalIntegrationCell().getPointDualInternalVariables(a);
						sCNIstrains = mfNodes.get(i).getNodalIntegrationCell().getPointInternalVariables(a);

						bStresses = ((NodalIntegrationCell) mfNodes.get(i).getNodalIntegrationCell()).getPointDualInternalVariablesB();
						bStrains = ((NodalIntegrationCell) mfNodes.get(i).getNodalIntegrationCell()).getPointInternalVariablesB();

						double x = mfNodes.get(i).getX();
						double y = mfNodes.get(i).getY();

						//Editar-------------------------------------------------------------------



						//Patch Test
						/**
						analyticalStresses.setElement(0, 5.0);
						analyticalStresses.setElement(1, 0.0);
						analyticalStresses.setElement(2, 1.0);
						double deslU = 5.0 * x / e + 13.0 * y / 5.0 / e;
						double deslV = -3.0 * y / 2.0 / e;
						**/
						
						//Cunha
						/**
						double p = 1.0;
						double alfa = 45 * Math.PI / 180;
						double aa = p / (alfa + 0.5 * Math.sin(2 * alfa));
						double d = 1e-18;
						double teta = -Math.atan(y / x) - Math.PI * 0.5;
						double r = Math.sqrt(x * x + y * y);
						analyticalStresses.setElement(0, -aa * Math.cos(teta) / r * Math.sin(teta) * Math.sin(teta));
						analyticalStresses.setElement(1, -aa * Math.cos(teta) / r * Math.cos(teta) * Math.cos(teta));
						analyticalStresses.setElement(2, -aa * Math.cos(teta) / r * Math.sin(teta) * Math.cos(teta));
						double deslU = -(ni * aa * Math.sin(teta) / e + aa * Math.log10(r) * Math.sin(teta) / e - (1 - ni) * p * teta * Math.cos(teta) / Math.PI / e + (1 - ni) * p * Math.sin(teta) / Math.PI / e -  aa * Math.log10(d) * Math.sin(teta)  / e);
						double deslV = -(-aa * Math.cos(teta) * Math.log10(r) / e - (1 - ni) * p * teta * Math.sin(teta) / Math.PI / e + aa / e * Math.log10(d) * Math.cos(teta));
						if (r == 0) {
							analyticalStresses.setElement(0, sCNIstresses.getElement(0));
							analyticalStresses.setElement(1, sCNIstresses.getElement(1));
							analyticalStresses.setElement(2, sCNIstresses.getElement(2));
							deslU = 0.0;
							deslV = 0.0;
						}
						**/

						//Quadratic
						/**
						analyticalStresses.setElement(0, -1.0 * x * y);
						analyticalStresses.setElement(1, 0.0);
						analyticalStresses.setElement(2, +0.5 * y * y);
						double deslU = -x * x * y / 2.0 / e + 2.3 * y * y * y / 6.0 / e;
						double deslV = 0.3 * x * y * y / 2.0 / e + x * x * x / 6.0 / e;
						**/
						
						//Point Load
						///**
						double p = 1.0;
						double in = 1.0 / 12.0;
						double g = e / 2 / (1 + ni);
						analyticalStresses.setElement(0, 1.5 * 8 *  (2 - x) * y);
						analyticalStresses.setElement(1, 0.0);
						analyticalStresses.setElement(2, -1.5 * (1 - y * y / 0.25));
						double deslU = -(p * (2 - x) * (2 - x) * y / 2 / e / in + ni * p * y * y * y / 6 / e / in - p * y * y * y / 6 / g / in - (2 * p / e / in - 0.25 * p / 2 / g / in) * y);
						double deslV = -(ni * p * (2 - x) * y * y / 2 / e / in + p * (2 - x) * (2 - x) * (2 - x) / 6 / e / in - 2 * p * (2 - x) / e / in + 8 * p / 3 / e / in);
						//**/

						//---------------------------------------------------------------------------

						double tol = 1e-11;
						double dU = desl.getElement(2 * i);
						double dV = desl.getElement(2 * i + 1);

						if (dU <= 0 && deslU <= 0 || dU >= 0 && deslU >= 0) {
							if (Math.abs(dU) - Math.abs(deslU) <= tol) {
								++count;
							}
						} else if (Math.abs(dU - deslU) <= tol) {
							++count;
						} else {
							++countErrors;
						}

						if (dV <= 0 && deslV <= 0 || dV >= 0 && deslV >= 0) {
							if (Math.abs(dV) - Math.abs(deslV) <= tol) {
								++count;
							}
						} else if (Math.abs(dV - deslV) <= tol) {
							++count;
						} else {
							++countErrors;
						}

						difU = difU + Math.pow(desl.getElement(2 * i) - deslU, 2);
						difV = difV + Math.pow(desl.getElement(2 * i + 1) - deslV, 2);

						/**
						deslU = Math.abs(deslU);
						dU = Math.abs(dU);

						if (Math.abs(deslU - dU) < tol) {
							difU = 0.0;
						} else {
							if (deslU > dU) {
								difU = difU + Math.abs((deslU - dU) / deslU);
							} else {
								difU = difU + Math.abs((dU - deslU) / dU);
							}
						}

						deslV = Math.abs(deslV);
						dV = Math.abs(dV);

						if (Math.abs(deslV - dV) < tol) {
							difV = 0.0;
						} else {
							if (deslV > dV) {
								difV = difV + Math.abs((deslV - dV) / deslV);
							} else {
								difV = difV + Math.abs((dV - deslV) / dV);
							}
						}
						 **/

						//EPT
						analyticalStrains.setElement(0, analyticalStresses.getElement(0) - ni * analyticalStresses.getElement(1));
						analyticalStrains.setElement(1, analyticalStresses.getElement(1) - ni * analyticalStresses.getElement(0));
						analyticalStrains.setElement(2, 2.0 * (ni + 1.0) * analyticalStresses.getElement(2));
						analyticalStrains.scale(1.0 / e);

						IVector anStressDifSCNI = analyticalStresses.sub2(sCNIstresses);
						IVector anStrainsDifSCNI = analyticalStrains.sub2(sCNIstrains);

						IVector anStressDifB = analyticalStresses.sub2(bStresses);
						IVector anStrainsDifB = analyticalStrains.sub2(bStrains);

						normSCNI = normSCNI + IVector.mul(anStressDifSCNI, anStressDifSCNI) + IVector.mul(anStrainsDifSCNI, anStrainsDifSCNI);
						normB = normB + IVector.mul(anStressDifB, anStressDifB) + IVector.mul(anStrainsDifB, anStrainsDifB);

						internalNorm = internalNorm + IVector.mul(analyticalStresses, analyticalStresses) + IVector.mul(analyticalStrains, analyticalStrains);
						uNorm = uNorm + deslU * deslU + deslV * deslV;
						
						/**
						for (int j = 0; j < 3; ++j) {
							double dif = 0.0;

							double a1 = Math.abs(analyticalStresses.getElement(j));
							double b1 = Math.abs(sCNIstresses.getElement(j));
							if (Math.abs(a1 - b1) < tol) {
								dif = 0.0;
							} else {
								if (a1 > b1) {
									dif = Math.abs((a1 - b1) / a1);
								} else {
									dif = Math.abs((b1 - a1) / b1);
								}
							}
							normSCNI = normSCNI + dif;

							dif = 0.0;
							a1 = Math.abs(analyticalStrains.getElement(j));
							b1 = Math.abs(sCNIstrains.getElement(j));
							if (Math.abs(a1 - b1) < tol) {
								dif = 0.0;
							} else {
								if (a1 > b1) {
									dif = Math.abs((a1 - b1) / a1);
								} else {
									dif = Math.abs((b1 - a1) / b1);
								}
							}
							normSCNI = normSCNI + dif;

							dif = 0.0;
							a1 = Math.abs(analyticalStresses.getElement(j));
							b1 = Math.abs(bStresses.getElement(j));
							if (Math.abs(a1 - b1) < tol) {
								dif = 0.0;
							} else {
								if (a1 > b1) {
									dif = Math.abs((a1 - b1) / a1);
								} else {
									dif = Math.abs((b1 - a1) / b1);
								}
							}
							normB = normB + dif;

							dif = 0.0;
							a1 = Math.abs(analyticalStrains.getElement(j));
							b1 = Math.abs(bStrains.getElement(j));
							if (Math.abs(a1 - b1) < tol) {
								dif = 0.0;
							} else {
								if (a1 > b1) {
									dif = Math.abs((a1 - b1) / a1);
								} else {
									dif = Math.abs((b1 - a1) / b1);
								}
							}
							normB = normB + dif;
						}
						**/
						
						//diffStressesSCNI.addElement(0, diffStressesSCNI.getElement(0) + Math.pow(sCNIstresses.getElement(0) - analyticalStresses.getElement(0), 2));
						//diffStressesSCNI.addElement(1, diffStressesSCNI.getElement(1) + Math.pow(sCNIstresses.getElement(1) - analyticalStresses.getElement(1), 2));
						//diffStressesSCNI.addElement(2, diffStressesSCNI.getElement(2) + Math.pow(sCNIstresses.getElement(2) - analyticalStresses.getElement(2), 2));

						//diffStressesB.addElement(0, diffStressesB.getElement(0) + Math.pow(bStresses.getElement(0) - analyticalStresses.getElement(0), 2));
						//diffStressesB.addElement(1, diffStressesB.getElement(1) + Math.pow(bStresses.getElement(1) - analyticalStresses.getElement(1), 2));
						//diffStressesB.addElement(2, diffStressesB.getElement(2) + Math.pow(bStresses.getElement(2) - analyticalStresses.getElement(2), 2));

						double area = ((NodalIntegrationCell) mfNodes.get(i).getNodalIntegrationCell()).getArea();
						//double area = 1.0;

						sCNIstrainEnergy = sCNIstrainEnergy + IVector.mul(sCNIstresses, sCNIstrains) * area;
						//analyticalStrainEnergy = analyticalStrainEnergy + IVector.mul(analyticalStresses, analyticalStrains) * area;
						//bStrainEnergy = bStrainEnergy + Math.pow(IVector.mul(bStresses, bStrains) - IVector.mul(analyticalStresses, analyticalStrains), 2);

						//totalArea = totalArea + area;
					}

				}

//				int nNodes = ((MfreeModel) this.assembler.getModel()).getMfreeNodesList().size();

				//System.out.println(" Strain Energy = " + strainEnergy);
				//System.out.println(" Analytical Strain Energy = " + analyticalStrainEnergy / 2.0);
				System.out.println(" SCNI Strain Energy = " + sCNIstrainEnergy / 2.0);
				//System.out.println(" B Stress Strain Error = " + Math.sqrt(bStrainEnergy));
				System.out.println(" Stress Strain Norm % Error SCNI = " + Math.sqrt(normSCNI) /  Math.sqrt(internalNorm));
				System.out.println(" Stress Strain Norm % Error B = " + Math.sqrt(normB) /  Math.sqrt(internalNorm));
				System.out.println(" Displacement Norm % Error = " + Math.sqrt(difU + difV) /  Math.sqrt(uNorm));
				//System.out.println(" Stress Strain Average % Error SCNI = " + normSCNI / (nNodes * 6.0));
				//System.out.println(" Stress Strain Average % Error B = " + normB  / (nNodes * 6.0));
				//System.out.println(" Displacement Average % Error = " + (difU + difV) / (nNodes * 2.0));
				System.out.println(" Negative Error Displacements = " + count / nDof);
				System.out.println(" Error Displacements = " + countErrors / nDof);
				//System.out.println(" Displacements Norm = " + Math.sqrt(uNorm));
				//System.out.println(" Stress Strain Norm SCNI = " + Math.sqrt(internalNorm));
				//System.out.println("-----");
				//System.out.println("Norma SigmaX: " + Math.sqrt(diffStressesSCNI.getElement(0)));
				//System.out.println("Norma SigmaY: " + Math.sqrt(diffStressesSCNI.getElement(1)));
				//System.out.println("Norma TauXY: " + Math.sqrt(diffStressesSCNI.getElement(2)));
				//System.out.println("-----");
				//System.out.println("NormaB SigmaX: " + Math.sqrt(diffStressesB.getElement(0)));
				//System.out.println("NormaB SigmaY: " + Math.sqrt(diffStressesB.getElement(1)));
				//System.out.println("NormaB TauXY: " + Math.sqrt(diffStressesB.getElement(2)));
			}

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
