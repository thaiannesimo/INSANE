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

package br.ufmg.dees.insane.preDefinedModels.output;


import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.ListIterator;

import br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.UCMSingleLoadingFunction;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.SLFEPCMVonMises;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.material.VonMises;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.bemModel.BemModel;
import br.ufmg.dees.insane.model.bemModel.element.BemElement;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.preDefinedModels.geometry.GeometryEdge;
import br.ufmg.dees.insane.preDefinedModels.main.Solver;
import br.ufmg.dees.insane.preDefinedModels.main.Solver.SecondBIESelector;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;

/** */
public class CompactOutput {

	private static ArrayList<String> compactOutputFilesInformation = new ArrayList<String>();

	/**@param model A BemModel.
	 * @param solution A Solution.
	 * @param subPath A String.
	 * @param seconds Execution time. */
	public static void writeTestSolution(BemModel model, Solution solution, String subPath, float seconds) {

		if (Solver.getWrite()) {

			String name = model.getLabel();

			try {

				(new File(Solver.MAIN_FOLDER + "RESULTS\\" + subPath + "\\")).mkdirs();
				File file = new File(Solver.MAIN_FOLDER + "RESULTS\\" + subPath + "\\", name + ".txt");
				if (file.exists()) { (file).delete(); }
				setFileInformation(file, subPath);

				FileWriter fstream;
				fstream = new FileWriter(file);
				BufferedWriter out = new BufferedWriter(fstream);

				out.write("------------------------------------------------------------------------------------------------\n\n");
				out.write(printModelInfo(model, subPath, Solver.getWrite()));
				out.write(printSolutionInfo(solution, Solver.getWrite()));
				out.write("\n\n------------------------------------------------------------------------------------------------");
				out.write(printCoordinates(model, Solver.getWrite()));
				out.write(printElementsNodesNumbers(model, Solver.getWrite()));

				if (Solver.getSolve()) {

					out.write(printStateVariables(model, Solver.getWrite()));
					out.write(printPreviousVariable(model, Degeneration.IVAR, Solver.getWrite()));
					out.write(printPreviousVariable(model, Degeneration.DIVAR, Solver.getWrite()));

					if (model.getConstitutiveModelsList().get(0) instanceof UCMSingleLoadingFunction) {
						if (((UCMSingleLoadingFunction) model.getConstitutiveModelsList().get(0)).getFilter() instanceof SLFEPCMVonMises) {
							out.write(printPreviousVariable(model, SLFEPCMVonMises.PLASTIC_STRAIN, Solver.getWrite()));
						}
					}

				}

				out.write(printDateAndExectutionTime(seconds, Solver.getWrite()));

				out.close();

			} catch (IOException e) {
				throw new UnsupportedOperationException("Exception.");
			}
		}
	}

	/**@param seconds A BemModel.
	 * @param print A boolean.
	 * @return A string to be printed. */
	public static String printDateAndExectutionTime(float seconds, boolean print) {
		String s = "";
		if (print) {
			DecimalFormat exp = new DecimalFormat("0.000");
			DateFormat dateFormat = new SimpleDateFormat("yyyy MMMMM");
			s += "\n\nDate: " + dateFormat.format(System.currentTimeMillis());
			s += "\nExecution time: ";
			s += Integer.toString((int) (seconds / 3600.0)) + " hours ";
			s += Integer.toString((int) (seconds % 3600) / 60) + " minutes ";
			s += exp.format(seconds % 60) + " seconds";
		}
		return s;
	}

	/**@param model A BemModel.
	 * @param subPath A String.
	 * @param print A boolean.
	 * @return A string to be printed. */
	public static String printModelInfo(BemModel model, String subPath, boolean print) {
		String s = "";

		if (print) {

			s += "MODEL OVERVIEW: " + subPath + "\n\n" + model.toString();

			Material m = model.getMaterialsList().get(0);
			s += "\n\nMaterial: " + m.getClass().getSimpleName() + "\n";
			if (m.getMaterialValues().containsKey(Material.CONDUCTIVITY)) { s += "C: " + m.getMaterialValues(Material.CONDUCTIVITY) + "\t"; }
			if (m.getMaterialValues().containsKey(Material.ELASTICITY)) { s += "E: " + m.getMaterialValues(Material.ELASTICITY) + "\t"; }
			if (m.getMaterialValues().containsKey(Material.POISSON)) { s += "nu: " + m.getMaterialValues(Material.POISSON) + "\t"; }
			if (m.getMaterialValues().containsKey(VonMises.YIELDING)) { s += "Y: " + m.getMaterialValues(VonMises.YIELDING) + "\t"; }
			if (m.getMaterialValues().containsKey(VonMises.HARDENING_MODULUS)) { s += "H: " + m.getMaterialValues(VonMises.HARDENING_MODULUS) + "\t"; }

			ConstitutiveModel cm = model.getConstitutiveModelsList().get(0);
			s += "\n\nConstitutive Model: " + cm.getClass().getSimpleName();

		}

		return s;
	}

	/**@param solution A Solution.
	 * @param print A boolean.
	 * @return A string to be printed. */
	public static String printSolutionInfo(Solution solution, boolean print) {
		String s = "";
		if (print) {
			//TODO
		}
		return s;
	}

	/**@param model A BemModel.
	 * @param print A boolean.
	 * @return A string to be printed. */
	public static String printCoordinates(BemModel model, boolean print) {
		String s = "";
		if (print) {
			s += "\n\nNODE INFORMATION\n";
			ListIterator<Node> list = model.getNodesList().listIterator();
			while (list.hasNext()) {
				BemNode n = (BemNode) list.next();
				s += printCompactNodeInfo(n, print);
				if (n.getNodeValues().containsKey(GeometryEdge.ETA)) {
					s += "\t" + n.getNodeValues(GeometryEdge.ETA).getDoublePointValue(0);
				}
			}
			s += "\n\n------------------------------------------------------------------------------------------------";
		}
		return s;
	}

	/**@param model A BemModel.
	 * @param print A boolean.
	 * @return A string to be printed. */
	public static String printElementsNodesNumbers(BemModel model, boolean print) {
		String s = "";
		if (print) {
			s += "\n\nELEMENT INFORMATION";
			ListIterator<Element> list = model.getElementsList().listIterator();
			while (list.hasNext()) {
				BemElement e = (BemElement) list.next();
				s += printCompactElementInfo(e, print);
			}
			s += "\n\n------------------------------------------------------------------------------------------------";
		}
		return s;
	}

	/**@param model A BemModel.
	 * @param print A boolean.
	 * @return A string to be printed. */
	public static String printStateVariables(BemModel model, boolean print) {
		String s = "";
		if (print) {
			s += "\n\nNODAL STATE VARIABLE\n";
			ListIterator<Node> list = model.getNodesList().listIterator();
			while (list.hasNext()) {
				BemNode n = (BemNode) list.next();
				s += "\n" + n.getLabel() + "\t";
				for (int i = 0; i < n.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue().size(); i++) {
					s += n.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue().get(i) + "\t";
				}
			}
			s += "\n\n------------------------------------------------------------------------------------------------";
		}
		return s;
	}

	/**@param model A BemModel.
	 * @param key A string.
	 * @param print A boolean.
	 * @return A string to be printed. */
	public static String printPreviousVariable(BemModel model, String key, boolean print) {

		String s = "";

		if (print && (Solver.getSecondBie().equals(SecondBIESelector.DIVBIE) || Solver.getSecondBie().equals(SecondBIESelector.IVBIE))) {

			s += "\n\n" + key + "\n";
			ListIterator<Node> list = model.getNodesList().listIterator();
			while (list.hasNext()) {

				BemNode n = (BemNode) list.next();

				if (n.getDgn().getRepresentation().getConstitutiveVariables().containsKey(key)) {

					if (n.getDgn().getRepresentation().getConstitutiveVariables(key) instanceof IVector) {

						IVector v = (IVector) n.getDgn().getRepresentation().getConstitutiveVariables(key);
						s += "\n" + n.getLabel() + "\t"; for (int i = 0; i < v.getSize(); i++) { s += v.getElement(i) + "\t"; }

					}

					if (n.getDgn().getRepresentation().getConstitutiveVariables(key) instanceof Tensor) {

						IMatrix m = ((Tensor) n.getDgn().getRepresentation().getConstitutiveVariables(key)).getTensor();
						s += "\n" + n.getLabel() + "\t";
						for (int i = 0; i < m.getNumRow(); i++) {
							for (int j = 0; j < m.getNumCol(); j++) {
								s += m.getElement(i, j) + "\t";
							}
						}

					}


				}
			}
			s += "\n\n------------------------------------------------------------------------------------------------";

		}
		return s;
	}

	/**@param file A File.
	 * @param subPath A String. */
	private static void setFileInformation(File file, String subPath) {
		if (!file.exists()) {
			compactOutputFilesInformation.add("[CREATED FILE] " + file.getAbsolutePath().replace(Solver.MAIN_FOLDER + "RESULTS\\", "\\"));
		} else {
			compactOutputFilesInformation.add("[MODIFIED RESULTS IN] " + file.getAbsolutePath().replace(Solver.MAIN_FOLDER + "RESULTS\\", "\\"));
		}
	}

	/** @param print A boolean. */
	public static void printFileOperationsInformation(boolean print) {
		if (print) {
			System.out.print("\n\n");
			for (int i = 0; i < compactOutputFilesInformation.size(); i++) {
				System.out.print(compactOutputFilesInformation.get(i) + "\n");
			}
			System.out.print("\n------------------------------------------------------------------------------------------------------------------\n\n");
		}
	}

	/** Prints a vector.
	 * @param v A IVector.
	 * @param print A boolean.
	 * @return A string to be printed. */
	public static String printVector(IVector v, boolean print) {
		String s = "\n\n";
		if (print) { for (int i = 0; i < v.getSize(); i++) { s += v.getElement(i) + "\n"; } }
		return s;
	}

	/**@param node A BemNode.
	 * @param print A boolean.
	 * @return A string to be printed. */
	public static String printCompactNodeInfo(BemNode node, boolean print) {
		String s = "";
		if (print) {
			s += "\n";
			s += node.getLabel();
			if (!node.isInternal()) {
				if (node.getNodeValues().containsKey(Node.RESTRAINTS)) {
					ArrayList<Boolean> bpv = node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue();
					for (int i = 0; i < bpv.size(); i++) {
						s += "\t" + bpv.get(i);
					}
				}
			}
			if (node.isInternal()) {
				if (node.getNodeValues().containsKey(Node.DOF_LABELS)) {
					int size = node.getNodeValues(Node.DOF_LABELS).getSize();
					for (int i = 0; i < size; i++) {
						s += "\t" + "(int)";
					}
				}
			}
			for (int i = 0; i < node.getCoords().length; i++) {
				s += "\t" + node.getCoords()[i];
			}
		}
		return s;
	}

	/**@param element A BemElement.
	 * @param print A boolean.
	 * @return A string to be printed. */
	public static String printCompactElementInfo(BemElement element, boolean print) {
		String s = "";
		if (print) {
			s += "\n\n";
			s += element.getLabel();
			if (element.isActive()) { s += " >> Active"; } else { s += " >> Inactive"; }
			s += " >> " + element.getShape().getClass().getSimpleName();
			if (element.getElementValues().containsKey(Element.LAMBDA) && element.getElementValues(Element.LAMBDA) != null) {
				s += " >>";
				double[] lb = (double[]) element.getElementValues(Element.LAMBDA);
				for (int j = 0; j < lb.length; j++) {
					s += " " + lb[j];
				}
			}
			if (element.isInternal()) { s += " >> Internal"; }
			if (element.getFieldLabel() != null) { s += " >> Field label: " + element.getFieldLabel(); }
			if (!element.isInternal()) {
				for (int i = 0; i < element.getIncidence().size(); i++) {
					s += "\n" + element.getIncidence().get(i).getNode().getLabel();
					if (element.getIncidence().get(i).getElementNodeValues().containsKey(ElementNode.TRACTION_PRESCRIBED)) {
						ArrayList<Boolean> bpv = element.getIncidence().get(i).getElementNodeValues(ElementNode.TRACTION_PRESCRIBED).getBooleanPointValue();
						for (int j = 0; j < bpv.size(); j++) {
							s += "\t" + bpv.get(j);
						}
					}
					if (element.getIncidence().get(i).getElementNodeValues().containsKey(ElementNode.DUAL_VARIABLE)) {
						ArrayList<Double> array = element.getIncidence().get(i).getElementNodeValues(ElementNode.DUAL_VARIABLE).getDoublePointValue();
						for (int j = 0; j < array.size(); j++) {
							s +=  "\t" + array.get(j);
						}
					}
				}
			} else {
				s += "\n"; for (int i = 0; i < element.getIncidence().size(); i++) {	s += element.getIncidence().get(i).getNode().getLabel() + " "; }
			}
		}
		return s;
	}

	/**@param model A BemModel.
	 * @param solution A Solution.
	 * @param path A String.
	 * @param currentStep A int.*/
	public static void writeNodalResults(BemModel model, Solution solution, String path, int currentStep, double loadFactorTotal) {

		ListIterator<Node> list = model.getNodesList().listIterator();
		while (list.hasNext()) {

			BemNode n = (BemNode) list.next();

			String stateVar = "";
			String ivar = "";
			String divar = "";
			String aux = "";

			for (int i = 0; i < n.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue().size(); i++) {
				stateVar += n.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue().get(i) + "\t";
			}

			if (n.getDgn().getRepresentation().getConstitutiveVariables().containsKey(Degeneration.IVAR)) {

				if (n.getDgn().getRepresentation().getConstitutiveVariables(Degeneration.IVAR) instanceof IVector) {
					IVector v = (IVector) n.getDgn().getRepresentation().getConstitutiveVariables(Degeneration.IVAR);
					for (int i = 0; i < v.getSize(); i++) { ivar += v.getElement(i) + "\t"; }
				}

				if (n.getDgn().getRepresentation().getConstitutiveVariables(Degeneration.IVAR) instanceof Tensor) {
					IMatrix m = ((Tensor) n.getDgn().getRepresentation().getConstitutiveVariables(Degeneration.IVAR)).getTensor();
					for (int i = 0; i < m.getNumRow(); i++) {
						for (int j = 0; j < m.getNumCol(); j++) {
							ivar += m.getElement(i, j) + "\t";
						}
					}
				}

			}
			
			if (n.getDgn().getRepresentation().getConstitutiveVariables().containsKey(Degeneration.DIVAR)) {

				if (n.getDgn().getRepresentation().getConstitutiveVariables(Degeneration.DIVAR) instanceof IVector) {
					IVector v = (IVector) n.getDgn().getRepresentation().getConstitutiveVariables(Degeneration.DIVAR);
					for (int i = 0; i < v.getSize(); i++) { divar += v.getElement(i) + "\t"; }
				}

				if (n.getDgn().getRepresentation().getConstitutiveVariables(Degeneration.DIVAR) instanceof Tensor) {
					IMatrix m = ((Tensor) n.getDgn().getRepresentation().getConstitutiveVariables(Degeneration.DIVAR)).getTensor();
					for (int i = 0; i < m.getNumRow(); i++) {
						for (int j = 0; j < m.getNumCol(); j++) {
							divar += m.getElement(i, j) + "\t";
						}
					}
				}

			}
			

			
			if(n.getDgn().getRepresentation().getConstitutiveVariables().containsKey(SLFEPCMVonMises.INTERNAL_VARIABLES)) {				
				aux += ((IVector) n.getDgn().getRepresentation().getConstitutiveVariables().get(SLFEPCMVonMises.INTERNAL_VARIABLES)).getElement(0) + "\t";
			}

			try {

				(new File(Solver.MAIN_FOLDER + "RESULTS\\" + path + "\\" + "NODAL_RESULTS\\")).mkdirs();
				File file = new File(Solver.MAIN_FOLDER + "RESULTS\\" + path + "\\" + "NODAL_RESULTS\\", n.getLabel() + ".txt");

				if (file.exists() && currentStep == 0) { file.delete(); }

				if (currentStep == 0) {

					FileWriter fstream = new FileWriter(file);
					BufferedWriter out = new BufferedWriter(fstream);
					out.write("NODE: " + n.getLabel() + "\n\n");
					out.write("Step" + "\t" + "Load Factor" + "\t" + "State Variables" + "\t" + "Internal Variables" + "\t" + "Dual Internal Variables" + "\t" + "aux" + "\n\n");
					out.close();

				}

				FileWriter fstream = new FileWriter(file, true);
				BufferedWriter out = new BufferedWriter(fstream);

				String s = currentStep + "\t" + loadFactorTotal + "\t" + stateVar + ivar + divar + aux;

				out.write(s + "\n");

				out.close();

			} catch (IOException e) {
				throw new UnsupportedOperationException("Exception.");
			}

		}

	}

}
