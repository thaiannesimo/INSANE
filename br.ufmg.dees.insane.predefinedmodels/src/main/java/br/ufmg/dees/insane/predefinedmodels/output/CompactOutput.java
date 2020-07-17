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

package br.ufmg.dees.insane.predefinedmodels.output;

import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.UCMSingleLoadingFunction;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.UnifiedConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.IsotropicConstitutiveModelFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SLFEPCMVonMises;
import br.ufmg.dees.insane.materialmedia.degeneration.BEMDegenerationForCSDA;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.VonMises;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.DamageLawExponentialForCSDA;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.bemmodel.element.BemConstantElement;
import br.ufmg.dees.insane.model.bemmodel.element.BemElement;
import br.ufmg.dees.insane.model.bemmodel.element.BemElementWithEmbeddedDiscont;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryEdge;
import br.ufmg.dees.insane.predefinedmodels.main.Solver;
import br.ufmg.dees.insane.predefinedmodels.main.Solver.MethodSelector;
import br.ufmg.dees.insane.predefinedmodels.main.Solver.SecondBIESelector;
import br.ufmg.dees.insane.predefinedmodels.selectors.AnalysisSelector;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;
import br.ufmg.dees.insane.util.pointvalues.PointValues;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.SimpleDateFormat;
import java.util.ArrayList;

/** */
public class CompactOutput {

  private static ArrayList<String> compactOutputFilesInformation = new ArrayList<String>();

  /**
   * @param model A BemModel.
   * @param solution A Solution.
   * @param subPath A String.
   * @param seconds Execution time.
   */
  public static void writeTestSolution(Model model, Solution solution, String subPath, float seconds) {

    if (Solver.getWrite()) {

      String name = model.getLabel();

      try {

        (new File(Solver.MAIN_FOLDER + "RESULTS\\" + subPath + "\\")).mkdirs();
        File file = new File(Solver.MAIN_FOLDER + "RESULTS\\" + subPath + "\\", name + ".txt");
        if (file.exists()) {
          (file).delete();
        }
        setFileInformation(file, subPath);

        FileWriter fstream;
        fstream = new FileWriter(file);
        BufferedWriter out = new BufferedWriter(fstream);

        out.write(
            "------------------------------------------------------------------------------------------------\n\n");
        out.write(printModelInfo(model, subPath, Solver.getWrite()));
        out.write(printSolutionInfo(solution, Solver.getWrite()));
        out.write(
            "\n\n------------------------------------------------------------------------------------------------");
        out.write(printCoordinates(model, Solver.getWrite()));
        out.write(printNodalLoads(model, Solver.getWrite()));
        out.write(printElementsNodesNumbers(model, Solver.getWrite()));

        if (Solver.getSolve()) {

          out.write(printStateVariables(model, Solver.getWrite()));
          out.write(printPreviousVariable(model, Degeneration.IVAR, Solver.getWrite()));
          out.write(printPreviousVariable(model, Degeneration.DIVAR, Solver.getWrite()));

          if (model.getConstitutiveModelsList().get(0) instanceof UCMSingleLoadingFunction) {
            if (((UCMSingleLoadingFunction) model.getConstitutiveModelsList().get(0))
                .getFilter() instanceof SLFEPCMVonMises) {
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

  /**
   * @param seconds A BemModel.
   * @param print A boolean.
   * @return A string to be printed.
   */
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

  /**
   * @param model A BemModel.
   * @param subPath A String.
   * @param print A boolean.
   * @return A string to be printed.
   */
  public static String printModelInfo(Model model, String subPath, boolean print) {
    String s = "";

    if (print) {

      s += "MODEL OVERVIEW: " + subPath + "\n\n" + model.toString();

      Material m = model.getMaterialsList().get(0);
      s += "\n\nMaterial: " + m.getClass().getSimpleName() + "\n";
      if (m.getMaterialValues().containsKey(Material.CONDUCTIVITY)) {
        s += "C: " + m.getMaterialValues(Material.CONDUCTIVITY) + "\t";
      }
      if (m.getMaterialValues().containsKey(Material.ELASTICITY)) {
        s += "E: " + m.getMaterialValues(Material.ELASTICITY) + "\t";
      }
      if (m.getMaterialValues().containsKey(Material.POISSON)) {
        s += "nu: " + m.getMaterialValues(Material.POISSON) + "\t";
      }
      if (m.getMaterialValues().containsKey(VonMises.YIELDING)) {
        s += "Y: " + m.getMaterialValues(VonMises.YIELDING) + "\t";
      }
      if (m.getMaterialValues().containsKey(VonMises.HARDENING_MODULUS)) {
        s += "H: " + m.getMaterialValues(VonMises.HARDENING_MODULUS) + "\t";
      }

      ConstitutiveModel cm = model.getConstitutiveModelsList().get(0);
      s += "\n\nConstitutive Model: " + cm.getClass().getSimpleName();

    }

    return s;
  }

  /**
   * @param solution A Solution.
   * @param print A boolean.
   * @return A string to be printed.
   */
  public static String printSolutionInfo(Solution solution, boolean print) {
    String s = "";
    if (print) {
      // TODO
    }
    return s;
  }

  /**
   * @param model A BemModel.
   * @param print A boolean.
   * @return A string to be printed.
   */
  public static String printCoordinates(Model model, boolean print) {
    String s = "";
    if (print) {
      s += "\n\nNODE INFORMATION\n";
      for (Node n : model.getNodesList()) {
        s += printCompactNodeInfo(n, print);
      }

      if (((BemModel) model).getGeometricNodesList().size() != 0) {
        s += "\n\nGeometric Nodes:\n";
        for (Node n : ((BemModel) model).getGeometricNodesList()) {
          s += printCompactNodeInfo(n, print);
        }
      }

      s += "\n\n------------------------------------------------------------------------------------------------";
    }
    return s;
  }

  /**
   * @param model A BemModel.
   * @param print A boolean.
   * @return A string to be printed.
   */
  public static String printElementsNodesNumbers(Model model, boolean print) {
    String s = "";
    if (print) {
      s += "\n\nELEMENT INFORMATION";
      for (Element e : model.getElementsList()) {
        s += printCompactElementInfo(e, print);
      }
      s += "\n\n------------------------------------------------------------------------------------------------";
    }
    return s;
  }

  /**
   * @param model A BemModel.
   * @param print A boolean.
   * @return A string to be printed.
   */
  public static String printNodalLoads(Model model, boolean print) {
    String s = "";
    if (Solver.getMethod().equals(MethodSelector.FEM)) {
      if (print) {
        s += "\n\nNODAL LOADS INFORMATION";
        for (Node n : model.getNodesList()) {
          if (model.getLoadingList().get(0).getNodalValues().containsKey(n)) {
            s += "\n" + n.getLabel() + "\t";
            PointValues pv = model.getLoadingList().get(0).getNodalValues().get(n);
            for (int j = 0; j < pv.getSize(); j++) {
              s += pv.getDoublePointValue(j) + "\t";
            }
          }
        }
        s += "\n\n------------------------------------------------------------------------------------------------";
      }
    }
    return s;
  }

  /**
   * @param model A BemModel.
   * @param print A boolean.
   * @return A string to be printed.
   */
  public static String printStateVariables(Model model, boolean print) {
    String s = "";
    if (print) {
      s += "\n\nNODAL STATE VARIABLE\n";
      for (Node n : model.getNodesList()) {
        s += "\n" + n.getLabel() + "\t";
        for (int i = 0; i < n.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue().size(); i++) {
          s += n.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue().get(i) + "\t";
        }
      }

      if (((BemModel) model).getGeometricNodesList().size() != 0) {
        s += "\n\nGeometric Nodes extrapolated values:\n";
        for (Node n : ((BemModel) model).getGeometricNodesList()) {
          s += "\n" + n.getLabel() + "\t";
          for (int i = 0; i < n.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue().size(); i++) {
            s += n.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue().get(i) + "\t";
          }
        }
      }

      s += "\n\n------------------------------------------------------------------------------------------------";
    }
    return s;
  }

  /**
   * @param model A BemModel.
   * @param key A string.
   * @param print A boolean.
   * @return A string to be printed.
   */
  public static String printPreviousVariable(Model model, String key, boolean print) {

    String s = "";

    if (Solver.getMethod().equals(MethodSelector.BEM)) {

      if (print && (Solver.getSecondBie().equals(SecondBIESelector.DIVBIE)
          || Solver.getSecondBie().equals(SecondBIESelector.IVBIE))) {
        s += "\n\n" + key + "\n";
        for (Node n : model.getNodesList()) {
          BemNode bn = (BemNode) n;
          if (bn.getDgn().getRepresentation().getConstitutiveVariables().containsKey(key)) {
            if (bn.getDgn().getRepresentation().getConstitutiveVariables(key) instanceof IVector) {
              IVector v = (IVector) bn.getDgn().getRepresentation().getConstitutiveVariables(key);
              s += "\n" + bn.getLabel() + "\t";
              for (int i = 0; i < v.getSize(); i++) {
                s += v.getElement(i) + "\t";
              }
            }
            if (bn.getDgn().getRepresentation().getConstitutiveVariables(key) instanceof Tensor) {
              IMatrix m = ((Tensor) bn.getDgn().getRepresentation().getConstitutiveVariables(key)).getTensor();
              s += "\n" + bn.getLabel() + "\t";
              for (int i = 0; i < m.getNumRow(); i++) {
                for (int j = 0; j < m.getNumCol(); j++) {
                  s += m.getElement(i, j) + "\t";
                }
              }
            }
          }
        }

        if (((BemModel) model).getGeometricNodesList().size() != 0) {
          s += "\n\nGeometric Nodes extrapolated values:\n";
          for (Node n : ((BemModel) model).getGeometricNodesList()) {
            BemNode bn = (BemNode) n;
            if (bn.getDgn().getRepresentation().getConstitutiveVariables().containsKey(key)) {
              if (bn.getDgn().getRepresentation().getConstitutiveVariables(key) instanceof IVector) {
                IVector v = (IVector) bn.getDgn().getRepresentation().getConstitutiveVariables(key);
                s += "\n" + bn.getLabel() + "\t";
                for (int i = 0; i < v.getSize(); i++) {
                  s += v.getElement(i) + "\t";
                }
              }
              if (bn.getDgn().getRepresentation().getConstitutiveVariables(key) instanceof Tensor) {
                IMatrix m = ((Tensor) bn.getDgn().getRepresentation().getConstitutiveVariables(key)).getTensor();
                s += "\n" + bn.getLabel() + "\t";
                for (int i = 0; i < m.getNumRow(); i++) {
                  for (int j = 0; j < m.getNumCol(); j++) {
                    s += m.getElement(i, j) + "\t";
                  }
                }
              }
            }
          }
        }

      }

    } else if (Solver.getMethod().equals(MethodSelector.FEM)) {

      s += "\n\n" + key + "\n";
      if (key.equals(Degeneration.IVAR)) {

        for (Node n : model.getNodesList()) {

          int k = 0;
          IVector nodeValues = new IVector(model.getGlobalAnalysisModel().getNumberOfInternalVariables());

          for (Element e : model.getElementsList()) {
            for (int i = 0; i < e.getIncidence().size(); i++) {
              if (e.getIncidence().get(i).getLabel().equals(n.getLabel())) {
                IMatrix mIVars = null;
                k++;
                if (Solver.getAnalysis().equals(AnalysisSelector.STEADY_STATE)) {
                  mIVars = e.getNodalPointInternalVariables();
                }
                if (Solver.getAnalysis().equals(AnalysisSelector.STATIC_EQUILIBRIUM_PATH)) {
                  mIVars = e.getExtrapolatedValues(Degeneration.IVAR,
                      e.getAnalysisModel().getNumberOfInternalVariables(), e.getDegenerations().size(), false, 0.0,
                      0.0, null);
                }
                for (int j = 0; j < mIVars.getNumRow(); j++) {
                  nodeValues.addElement(j, mIVars.getElement(j, i));
                }
              }
            }
          }

          nodeValues.scale(1. / k);
          s += "\n" + n.getLabel() + "\t";
          for (int i = 0; i < nodeValues.getSize(); i++) {
            s += nodeValues.getElement(i) + "\t";
          }

        }

      } else if (key.equals(Degeneration.DIVAR)) {

        try {

          for (Node n : model.getNodesList()) {

            int k = 0;
            IVector nodeValues = new IVector(model.getGlobalAnalysisModel().getNumberOfDualInternalVariables());

            for (Element e : model.getElementsList()) {
              for (int i = 0; i < e.getIncidence().size(); i++) {
                if (e.getIncidence().get(i).getLabel().equals(n.getLabel())) {
                  IMatrix mdiVars = null;
                  k++;
                  if (Solver.getAnalysis().equals(AnalysisSelector.STEADY_STATE)) {
                    mdiVars = e.getNodalPointDualInternalVariables();
                  }
                  if (Solver.getAnalysis().equals(AnalysisSelector.STATIC_EQUILIBRIUM_PATH)) {
                    mdiVars = e.getExtrapolatedValues(Degeneration.DIVAR,
                        e.getAnalysisModel().getNumberOfInternalVariables(), e.getDegenerations().size(), false, 0.0,
                        0.0, null);
                  }
                  for (int j = 0; j < mdiVars.getNumRow(); j++) {
                    nodeValues.addElement(j, mdiVars.getElement(j, i));
                  }
                }
              }
            }

            nodeValues.scale(1. / k);
            s += "\n" + n.getLabel() + "\t";
            for (int i = 0; i < nodeValues.getSize(); i++) {
              s += nodeValues.getElement(i) + "\t";
            }

          }
        } catch (Exception e1) {
          e1.printStackTrace();
        }
      }

    }
    s += "\n\n------------------------------------------------------------------------------------------------";
    return s;
  }

  /**
   * @param file A File.
   * @param subPath A String.
   */
  private static void setFileInformation(File file, String subPath) {
    if (!file.exists()) {
      compactOutputFilesInformation
          .add("[CREATED FILE] " + file.getAbsolutePath().replace(Solver.MAIN_FOLDER + "RESULTS\\", "\\"));
    } else {
      compactOutputFilesInformation
          .add("[MODIFIED RESULTS IN] " + file.getAbsolutePath().replace(Solver.MAIN_FOLDER + "RESULTS\\", "\\"));
    }
  }

  /** @param print A boolean. */
  public static void printFileOperationsInformation(boolean print) {
    if (print) {
      System.out.print("\n\n");
      for (int i = 0; i < compactOutputFilesInformation.size(); i++) {
        System.out.print(compactOutputFilesInformation.get(i) + "\n");
      }
      System.out.print(
          "\n------------------------------------------------------------------------------------------------------------------\n\n");
    }
  }

  /**
   * Prints a vector.
   * 
   * @param v A IVector.
   * @param print A boolean.
   * @return A string to be printed.
   */
  public static String printVector(IVector v, boolean print) {
    String s = "\n\n";
    if (print) {
      for (int i = 0; i < v.getSize(); i++) {
        s += v.getElement(i) + "\n";
      }
    }
    return s;
  }

  /**
   * @param node A BemNode.
   * @param print A boolean.
   * @return A string to be printed.
   */
  public static String printCompactNodeInfo(Node node, boolean print) {
    String s = "";
    if (print) {
      s += "\n";
      s += node.getLabel();
      if (Solver.getMethod().equals(MethodSelector.BEM)) {

        BemNode bn = ((BemNode) node);
        if (!bn.isInternal()) {
          if (node.getNodeValues().containsKey(Node.RESTRAINTS)) {
            ArrayList<Boolean> bpv = node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue();
            for (int i = 0; i < bpv.size(); i++) {
              s += "\t" + bpv.get(i);
            }
          }
        } else {
          if (node.getNodeValues().containsKey(Node.DOF_LABELS)) {
            int size = node.getNodeValues(Node.DOF_LABELS).getSize();
            for (int i = 0; i < size; i++) {
              s += "\t" + "(int)";
            }
          }
        }

      } else if (Solver.getMethod().equals(MethodSelector.FEM)) {

        if (node.getNodeValues().containsKey(Node.RESTRAINTS)) {
          ArrayList<Boolean> bpv = node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue();
          for (int i = 0; i < bpv.size(); i++) {
            s += "\t" + bpv.get(i);
          }
        }

      }
      for (int i = 0; i < node.getCoords().length; i++) {
        s += "\t" + node.getCoords()[i];
      }
    }
    if (node.getNodeValues().containsKey(GeometryEdge.ETA)) {
      s += "\t" + node.getNodeValues(GeometryEdge.ETA).getDoublePointValue(0);
    }
    return s;
  }

  /**
   * @param element A BemElement.
   * @param print A boolean.
   * @return A string to be printed.
   */
  public static String printCompactElementInfo(Element element, boolean print) {
    String s = "";
    if (print) {
      s += "\n\n";
      s += element.getLabel();

      if (Solver.getMethod().equals(MethodSelector.BEM)) {

        BemElement be = ((BemElement) element);
        if (be.isActive()) {
          s += " >> Active";
        } else {
          s += " >> Inactive";
        }
        s += " >> " + element.getShape().getClass().getSimpleName();
        if (element.getElementValues().containsKey(Element.LAMBDA)
            && element.getElementValues(Element.LAMBDA) != null) {
          s += " >>";
          double[] lb = (double[]) element.getElementValues(Element.LAMBDA);
          for (int j = 0; j < lb.length; j++) {
            s += " " + lb[j];
          }
        }
        if (be.isInternal()) {
          s += " >> Internal";
        }
        if (be.getFieldLabel() != null) {
          s += " >> Field label: " + be.getFieldLabel();
        }
        if (!be.isInternal()) {
          for (int i = 0; i < element.getIncidence().size(); i++) {
            s += "\n" + element.getIncidence().get(i).getNode().getLabel();
            if (element.getIncidence().get(i).getElementNodeValues().containsKey(ElementNode.TRACTION_PRESCRIBED)) {
              ArrayList<Boolean> bpv = element.getIncidence().get(i)
                  .getElementNodeValues(ElementNode.TRACTION_PRESCRIBED).getBooleanPointValue();
              for (int j = 0; j < bpv.size(); j++) {
                s += "\t" + bpv.get(j);
              }
            }
            if (element.getIncidence().get(i).getElementNodeValues().containsKey(ElementNode.DUAL_VARIABLE)) {
              ArrayList<Double> array = element.getIncidence().get(i).getElementNodeValues(ElementNode.DUAL_VARIABLE)
                  .getDoublePointValue();
              for (int j = 0; j < array.size(); j++) {
                s += "\t" + array.get(j);
              }
            }
          }
        } else {
          s += "\n";
          for (int i = 0; i < element.getIncidence().size(); i++) {
            s += element.getIncidence().get(i).getNode().getLabel() + " ";
          }
          if (element instanceof BemConstantElement) {
            s += "(Collocation Point); ";
            for (int i = 0; i < ((BemConstantElement) element).getGeometricIncidences().size(); i++) {
              s += ((BemConstantElement) element).getGeometricIncidences().get(i).getNode().getLabel() + " ";
            }
            s += "(Geometric Vertices) ";
          }
        }

      } else if (Solver.getMethod().equals(MethodSelector.FEM)) {

        s += " >> " + element.getShape().getClass().getSimpleName() + " >> ";
        for (ElementNode en : element.getIncidence()) {
          s += en.getNode().getLabel() + " ";
        }

      }
    }
    return s;
  }

  /**
   * @param model A Model.
   * @param solution A Solution.
   * @param path A String.
   * @param currentStep A int.
   * @param loadFactorTotal loadFactorTotal.
   */
  public static void writeNodalResults(Model model, Solution solution, String path, int currentStep,
      double loadFactorTotal) {

    writeDiscontElemFile(model, path, currentStep, loadFactorTotal);

    // writeTempFile(model, path, currentStep, loadFactorTotal);

    DecimalFormat fmt = new DecimalFormat("0.0000000000E00");
    DecimalFormatSymbols fsym = new DecimalFormatSymbols();
    fsym.setDecimalSeparator('.');
    fmt.setDecimalFormatSymbols(fsym);

    double[] uMin = new double[model.getGlobalAnalysisModel().getDominion()];
    double[] uMax = new double[model.getGlobalAnalysisModel().getDominion()];
    double[] uMean = new double[model.getGlobalAnalysisModel().getDominion()];
    double[] du = new double[model.getGlobalAnalysisModel().getDominion()];

    double[] eMin = new double[model.getGlobalAnalysisModel().getNumberOfInternalVariables()];
    double[] eMax = new double[model.getGlobalAnalysisModel().getNumberOfInternalVariables()];
    double[] eMean = new double[model.getGlobalAnalysisModel().getNumberOfInternalVariables()];
    double[] de = new double[model.getGlobalAnalysisModel().getNumberOfInternalVariables()];

    double[] sMin = new double[model.getGlobalAnalysisModel().getNumberOfDualInternalVariables()];
    double[] sMax = new double[model.getGlobalAnalysisModel().getNumberOfDualInternalVariables()];
    double[] sMean = new double[model.getGlobalAnalysisModel().getNumberOfDualInternalVariables()];
    double[] ds = new double[model.getGlobalAnalysisModel().getNumberOfDualInternalVariables()];

    String stateVarGrad = "";
    String ivarGrad = "";
    String divarGrad = "";

    for (Node n : model.getNodesList()) {

      int numberOfDoF = n.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue().size();
      int numberOfIntVar = 0;
      int numberOfDualIntVar = 0;

      String stateVar = "";
      String ivar = "";
      String divar = "";
      String discontNormal = "";
      String displJump = "";
      String gradPhi = "";
      // String aux = "";

      for (int i = 0; i < numberOfDoF; i++) {
        double dispComp = n.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue().get(i);
        stateVar += fmt.format(dispComp) + " \t";
        if (n.equals(model.getNodesList().get(0))) {
          uMin[i] = dispComp;
          uMax[i] = dispComp;
        } else if (dispComp < uMin[i]) {
          uMin[i] = dispComp;
        } else if (dispComp > uMax[i]) {
          uMax[i] = dispComp;
        }
        uMean[i] = uMean[i] + dispComp;
      }

      if (Solver.getMethod().equals(MethodSelector.BEM)) {

        BemNode bn = (BemNode) n;

        if (bn.getDgn().getRepresentation().getConstitutiveVariables().containsKey(Degeneration.IVAR)) {

          if (bn.getDgn().getRepresentation().getConstitutiveVariables(Degeneration.IVAR) instanceof IVector) {
            IVector v = (IVector) bn.getDgn().getRepresentation().getConstitutiveVariables(Degeneration.IVAR);
            numberOfIntVar = v.getSize();
            for (int i = 0; i < v.getSize(); i++) {
              ivar += fmt.format(v.getElement(i)) + " \t";
              if (n.equals(model.getNodesList().get(0))) {
                eMin[i] = v.getElement(i);
                eMax[i] = v.getElement(i);
              } else if (v.getElement(i) < eMin[i]) {
                eMin[i] = v.getElement(i);
              } else if (v.getElement(i) > eMax[i]) {
                eMax[i] = v.getElement(i);
              }
              eMean[i] = eMean[i] + v.getElement(i);
            }
          }

          if (bn.getDgn().getRepresentation().getConstitutiveVariables(Degeneration.IVAR) instanceof Tensor) {
            IMatrix m = ((Tensor) bn.getDgn().getRepresentation().getConstitutiveVariables(Degeneration.IVAR))
                .getTensor();
            for (int i = 0; i < m.getNumRow(); i++) {
              for (int j = 0; j < m.getNumCol(); j++) {
                ivar += fmt.format(m.getElement(i, j)) + " \t";
              }
            }
          }

        }

        if (bn.getDgn().getRepresentation().getConstitutiveVariables().containsKey(Degeneration.DIVAR)) {

          if (bn.getDgn().getRepresentation().getConstitutiveVariables(Degeneration.DIVAR) instanceof IVector) {
            IVector v = (IVector) bn.getDgn().getRepresentation().getConstitutiveVariables(Degeneration.DIVAR);
            numberOfDualIntVar = v.getSize();
            for (int i = 0; i < v.getSize(); i++) {
              divar += fmt.format(v.getElement(i)) + " \t";
              if (n.equals(model.getNodesList().get(0))) {
                sMin[i] = v.getElement(i);
                sMax[i] = v.getElement(i);
              } else if (v.getElement(i) < sMin[i]) {
                sMin[i] = v.getElement(i);
              } else if (v.getElement(i) > sMax[i]) {
                sMax[i] = v.getElement(i);
              }
              sMean[i] = sMean[i] + v.getElement(i);
            }
          }

          if (bn.getDgn().getRepresentation().getConstitutiveVariables(Degeneration.DIVAR) instanceof Tensor) {
            IMatrix m = ((Tensor) bn.getDgn().getRepresentation().getConstitutiveVariables(Degeneration.DIVAR))
                .getTensor();
            for (int i = 0; i < m.getNumRow(); i++) {
              for (int j = 0; j < m.getNumCol(); j++) {
                divar += fmt.format(m.getElement(i, j)) + " \t";
              }
            }
          }

        }

        if (bn.getDgn() instanceof BEMDegenerationForCSDA) {
          IVector vNormal = ((BEMDegenerationForCSDA) bn.getDgn()).getDiscontinuityNormalVector();
          IVector vDisplJump = ((BEMDegenerationForCSDA) bn.getDgn()).getDisplacementJumpVector();
          IVector vGradPhi = ((BEMDegenerationForCSDA) bn.getDgn()).getGeometricGradientVector();
          for (int i = 0; i < vNormal.getSize(); i++) {
            discontNormal += fmt.format(vNormal.getElement(i)) + " \t";
          }
          for (int i = 0; i < vDisplJump.getSize(); i++) {
            displJump += fmt.format(vDisplJump.getElement(i)) + " \t";
          }
          for (int i = 0; i < vGradPhi.getSize(); i++) {
            gradPhi += fmt.format(vGradPhi.getElement(i)) + " \t";
          }

          double damageVar = 0.0;
          double kappa = 0.0;
          double elim = 0.0;
          if (((UnifiedConstitutiveModel) bn.getDgn().getRepresentation().getCm())
              .getFilter() instanceof IsotropicConstitutiveModelFilter) {
            damageVar = (Double) bn.getDgn().getRepresentation()
                .getConstitutiveVariables(IsotropicConstitutiveModelFilter.SDAMAGE);
            kappa = (Double) bn.getDgn().getRepresentation()
                .getConstitutiveVariables(IsotropicConstitutiveModelFilter.KAPPA);
            elim = ((DamageLawExponentialForCSDA) bn.getDgn().getMaterial().getDamageLaw()).getKappa();
          }

          try {

            (new File(Solver.MAIN_FOLDER + "RESULTS\\" + path + "\\")).mkdirs();
            File file = new File(Solver.MAIN_FOLDER + "RESULTS\\" + path + "\\",
                "node" + n.getLabel() + "_DiscontParam.txt");

            if (file.exists() && currentStep == 0) {
              file.delete();
            }

            if (currentStep == 0) {

              FileWriter fstream = new FileWriter(file);
              BufferedWriter out = new BufferedWriter(fstream);
              out.write("NODE: " + n.getLabel() + "\n\n");
              out.write("Discontinuity Parameters:" + "\n\n");
              String spaces18 = "                  ";
              String spaces22 = "                      ";
              if (numberOfDoF == 2 && numberOfIntVar == 3 && numberOfDualIntVar == 3) {
                out.write(" " + "Step" + "    " + "LF" + spaces22 + "N1" + spaces22 + "N2" + spaces22 + "[[U1]]"
                    + spaces18 + "[[U2]]" + spaces18 + "d_Phi1" + spaces18 + "d_Phi2" + spaces18 + "Damage variable"
                    + "         " + "Kappa " + spaces18 + "Kappa Lim" + "\n");
              }
              out.close();

            }

            FileWriter fstream = new FileWriter(file, true);
            BufferedWriter out = new BufferedWriter(fstream);

            String s = " " + currentStep + " \t" + fmt.format(loadFactorTotal) + " \t" + discontNormal + displJump
                + gradPhi + fmt.format(damageVar) + " \t" + fmt.format(kappa) + " \t" + fmt.format(elim);

            out.write(s + "\n");

            out.close();

          } catch (IOException e) {
            throw new UnsupportedOperationException("Exception.");
          }

        }

        if (((UnifiedConstitutiveModel) bn.getDgn().getRepresentation().getCm())
            .getFilter() instanceof IsotropicConstitutiveModelFilter) {

          double damageVar = 0.0;
          double kappa = 0.0;
          double elim = 0.0;

          damageVar = (Double) bn.getDgn().getRepresentation()
              .getConstitutiveVariables(IsotropicConstitutiveModelFilter.SDAMAGE);
          kappa = (Double) bn.getDgn().getRepresentation()
              .getConstitutiveVariables(IsotropicConstitutiveModelFilter.KAPPA);
          elim = (bn.getDgn().getMaterial().getDamageLaw()).getKappa0();

          try {

            (new File(Solver.MAIN_FOLDER + "RESULTS\\" + path + "\\")).mkdirs();
            File file = new File(Solver.MAIN_FOLDER + "RESULTS\\" + path + "\\",
                "node" + n.getLabel() + "_DamagetParam.txt");

            if (file.exists() && currentStep == 0) {
              file.delete();
            }

            if (currentStep == 0) {

              FileWriter fstream = new FileWriter(file);
              BufferedWriter out = new BufferedWriter(fstream);
              out.write("NODE: " + n.getLabel() + "\n\n");
              out.write("Damage Parameters:" + "\n\n");
              String spaces18 = "                  ";
              String spaces22 = "                      ";
              if (numberOfDoF == 2 && numberOfIntVar == 3 && numberOfDualIntVar == 3) {
                out.write(" " + "Step" + "    " + "LF" + spaces22 + "Damage variable" + "         " + "Kappa "
                    + spaces18 + "Kappa Lim" + "\n");
              }
              out.close();

            }

            FileWriter fstream = new FileWriter(file, true);
            BufferedWriter out = new BufferedWriter(fstream);

            String s = " " + currentStep + " \t" + fmt.format(loadFactorTotal) + " \t" + discontNormal + displJump
                + gradPhi + fmt.format(damageVar) + " \t" + fmt.format(kappa) + " \t" + fmt.format(elim);

            out.write(s + "\n");

            out.close();

          } catch (IOException e) {
            throw new UnsupportedOperationException("Exception.");
          }

        }

        // if
        // (bn.getDgn().getRepresentation().getConstitutiveVariables().containsKey(SLFEPCMVonMises.INTERNAL_VARIABLES))
        // {
        // aux += ((IVector)
        // bn.getDgn().getRepresentation().getConstitutiveVariables().get(SLFEPCMVonMises.INTERNAL_VARIABLES)).getElement(0)
        // + "\t";
        // }

      } else if (Solver.getMethod().equals(MethodSelector.FEM)) {

        int count1 = 0;
        IVector vIntVar = new IVector(1);
        IVector vIntDualVar = new IVector(1);

        for (Element e : model.getElementsList()) {

          int count2 = 0;

          for (ElementNode en : e.getIncidence()) {

            count2++;

            if (en.getNode().equals(n)) {

              count1++;
              int nRowsE = e.getAnalysisModel().getNumberOfInternalVariables();
              int nRowsS = e.getAnalysisModel().getNumberOfDualInternalVariables();
              int nCols = e.getDegenerations().size();
              IMatrix mIntVar = e.getExtrapolatedValues(Degeneration.IVAR, nRowsE, nCols, false, 0.0, 0.0, null);
              IMatrix mIntDualVar = e.getExtrapolatedValues(Degeneration.DIVAR, nRowsS, nCols, false, 0.0, 0.0, null);
              if (count1 == 1) {
                vIntVar.setSize(nRowsE);
                vIntDualVar.setSize(nRowsS);
                vIntVar.set(mIntVar.getColumn(count2 - 1));
                vIntDualVar.set(mIntDualVar.getColumn(count2 - 1));
              } else {
                vIntVar.add(mIntVar.getColumn(count2 - 1));
                vIntDualVar.add(mIntDualVar.getColumn(count2 - 1));
              }

            }

          }

        }

        if (count1 != 0) {
          vIntVar.scale(1.0 / count1);
          vIntDualVar.scale(1.0 / count1);
        }

        numberOfIntVar = vIntVar.getSize();
        numberOfDualIntVar = vIntDualVar.getSize();
        for (int i = 0; i < vIntVar.getSize(); i++) {
          ivar += fmt.format(vIntVar.getElement(i)) + " \t";
          if (n.equals(model.getNodesList().get(0))) {
            eMin[i] = vIntVar.getElement(i);
            eMax[i] = vIntVar.getElement(i);
          } else if (vIntVar.getElement(i) < eMin[i]) {
            eMin[i] = vIntVar.getElement(i);
          } else if (vIntVar.getElement(i) > eMax[i]) {
            eMax[i] = vIntVar.getElement(i);
          }
          eMean[i] = eMean[i] + vIntVar.getElement(i);
        }
        for (int i = 0; i < vIntDualVar.getSize(); i++) {
          divar += fmt.format(vIntDualVar.getElement(i)) + " \t";
          if (n.equals(model.getNodesList().get(0))) {
            sMin[i] = vIntDualVar.getElement(i);
            sMax[i] = vIntDualVar.getElement(i);
          } else if (vIntDualVar.getElement(i) < sMin[i]) {
            sMin[i] = vIntDualVar.getElement(i);
          } else if (vIntDualVar.getElement(i) > sMax[i]) {
            sMax[i] = vIntDualVar.getElement(i);
          }
          sMean[i] = sMean[i] + vIntDualVar.getElement(i);
        }

      }

      try {

        (new File(Solver.MAIN_FOLDER + "RESULTS\\" + path + "\\")).mkdirs();
        File file = new File(Solver.MAIN_FOLDER + "RESULTS\\" + path + "\\", "node" + n.getLabel() + ".txt");

        if (file.exists() && currentStep == 0) {
          file.delete();
        }

        if (currentStep == 0) {

          FileWriter fstream = new FileWriter(file);
          BufferedWriter out = new BufferedWriter(fstream);
          out.write("NODE: " + n.getLabel() + "\n\n");
          // out.write("Step" + "\t" + "Load Factor" + "\t" + "State Variables"
          // + "\t" + "Internal Variables" + "\t" + "Dual Internal Variables" +
          // "\t" + "aux" + "\n\n");
          out.write("Step, Load Factor, State Variables, Internal Variables and Dual Internal Variables:" + "\n\n");
          String spaces21 = "                     ";
          String spaces22 = "                      ";
          if (numberOfDoF == 2 && numberOfIntVar == 3 && numberOfDualIntVar == 3) {
            out.write(" " + "Step" + "    " + "LF" + spaces22 + "U1" + spaces22 + "U2" + spaces22 + "E11" + spaces21
                + "E22" + spaces21 + "E12" + spaces21 + "S11" + spaces21 + "S22" + spaces21 + "S12" + spaces21 + "\n");
          }
          out.close();

        }

        FileWriter fstream = new FileWriter(file, true);
        BufferedWriter out = new BufferedWriter(fstream);

        // String s = currentStep + "\t" + loadFactorTotal + "\t" + stateVar +
        // ivar + divar + aux;
        String s = " " + currentStep + " \t" + fmt.format(loadFactorTotal) + " \t" + stateVar + ivar + divar;

        out.write(s + "\n");

        out.close();

      } catch (IOException e) {
        throw new UnsupportedOperationException("Exception.");
      }

    }

    for (int i = 0; i < model.getGlobalAnalysisModel().getDominion(); i++) {
      uMean[i] = uMean[i] / model.getNumberOfNodes();
      du[i] = uMax[i] - uMin[i];
      stateVarGrad += " \t" + fmt.format(uMin[i]) + " \t" + fmt.format(uMax[i]) + " \t" + fmt.format(uMean[i]) + " \t"
          + fmt.format(du[i]);
    }

    for (int i = 0; i < model.getGlobalAnalysisModel().getNumberOfInternalVariables(); i++) {
      eMean[i] = eMean[i] / model.getNumberOfNodes();
      de[i] = eMax[i] - eMin[i];
      ivarGrad += " \t" + fmt.format(eMin[i]) + " \t" + fmt.format(eMax[i]) + " \t" + fmt.format(eMean[i]) + " \t"
          + fmt.format(de[i]);
    }

    for (int i = 0; i < model.getGlobalAnalysisModel().getNumberOfDualInternalVariables(); i++) {
      sMean[i] = sMean[i] / model.getNumberOfNodes();
      ds[i] = sMax[i] - sMin[i];
      divarGrad += " \t" + fmt.format(sMin[i]) + " \t" + fmt.format(sMax[i]) + " \t" + fmt.format(sMean[i]) + " \t"
          + fmt.format(ds[i]);
    }

    try {

      (new File(Solver.MAIN_FOLDER + "RESULTS\\" + path + "\\")).mkdirs();
      File file = new File(Solver.MAIN_FOLDER + "RESULTS\\" + path + "\\", "GradValuesStateVar.txt");

      if (file.exists() && currentStep == 0) {
        file.delete();
      }

      if (currentStep == 0) {

        FileWriter fstream = new FileWriter(file);
        BufferedWriter out = new BufferedWriter(fstream);
        out.write("Minimum, maximum, mean and gradient (max - min) displacement values: " + "\n\n");
        out.write("Step, Load Factor, Comp 1 (min, max, mean, grad), Comp 2 (min, max, mean, grad), ..." + "\n\n");
        String spaces17 = "                 ";
        String spaces18 = "                  ";
        String spaces21 = "                     ";
        String spaces22 = "                      ";
        if (model.getGlobalAnalysisModel().getDominion() == 2
            && model.getGlobalAnalysisModel().getNumberOfInternalVariables() == 3
            && model.getGlobalAnalysisModel().getNumberOfDualInternalVariables() == 3) {
          out.write(
              " " + "Step" + "    " + "LF" + spaces22 + "U1-min" + spaces18 + "U1-max" + spaces18 + "U1-mean" + spaces17
                  + "dU1" + spaces21 + "U2-min" + spaces18 + "U2-max" + spaces18 + "U2-mean" + spaces17 + "dU2" + "\n");

        }
        out.close();

      }

      FileWriter fstream = new FileWriter(file, true);
      BufferedWriter out = new BufferedWriter(fstream);

      String s = " " + currentStep + " \t" + fmt.format(loadFactorTotal) + stateVarGrad;

      out.write(s + "\n");

      out.close();

    } catch (IOException e) {
      throw new UnsupportedOperationException("Exception.");
    }

    try {

      (new File(Solver.MAIN_FOLDER + "RESULTS\\" + path + "\\")).mkdirs();
      File file = new File(Solver.MAIN_FOLDER + "RESULTS\\" + path + "\\", "GradValuesIntVar.txt");

      if (file.exists() && currentStep == 0) {
        file.delete();
      }

      if (currentStep == 0) {

        FileWriter fstream = new FileWriter(file);
        BufferedWriter out = new BufferedWriter(fstream);
        out.write("Minimum, maximum, mean and gradient (max - min) strain values: " + "\n\n");
        out.write("Step, Load Factor, Comp 1 (min, max, mean, grad), Comp 2 (min, max, mean, grad), ..." + "\n\n");
        String spaces16 = "                ";
        String spaces17 = "                 ";
        String spaces20 = "                    ";
        String spaces22 = "                      ";
        if (model.getGlobalAnalysisModel().getDominion() == 2
            && model.getGlobalAnalysisModel().getNumberOfInternalVariables() == 3
            && model.getGlobalAnalysisModel().getNumberOfDualInternalVariables() == 3) {
          out.write(" " + "Step" + "    " + "LF" + spaces22 + "E11-min" + spaces17 + "E11-max" + spaces17 + "E11-mean"
              + spaces16 + "dE11" + spaces20 + "E22-min" + spaces17 + "E22-max" + spaces17 + "E22-mean" + spaces16
              + "dE22" + spaces20 + "E12-min" + spaces17 + "E12-max" + spaces17 + "E12-mean" + spaces16 + "dE12"
              + "\n");

        }
        out.close();

      }

      FileWriter fstream = new FileWriter(file, true);
      BufferedWriter out = new BufferedWriter(fstream);

      String s = " " + currentStep + " \t" + fmt.format(loadFactorTotal) + ivarGrad;

      out.write(s + "\n");

      out.close();

    } catch (IOException e) {
      throw new UnsupportedOperationException("Exception.");
    }

    try {

      (new File(Solver.MAIN_FOLDER + "RESULTS\\" + path + "\\")).mkdirs();
      File file = new File(Solver.MAIN_FOLDER + "RESULTS\\" + path + "\\", "GradValuesDualIntVar.txt");

      if (file.exists() && currentStep == 0) {
        file.delete();
      }

      if (currentStep == 0) {

        FileWriter fstream = new FileWriter(file);
        BufferedWriter out = new BufferedWriter(fstream);
        out.write("Minimum, maximum, mean and gradient (max - min) stress values: " + "\n\n");
        out.write("Step, Load Factor, Comp 1 (min, max, mean, grad), Comp 2 (min, max, mean, grad), ..." + "\n\n");
        String spaces16 = "                ";
        String spaces17 = "                 ";
        String spaces20 = "                    ";
        String spaces22 = "                      ";
        if (model.getGlobalAnalysisModel().getDominion() == 2
            && model.getGlobalAnalysisModel().getNumberOfInternalVariables() == 3
            && model.getGlobalAnalysisModel().getNumberOfDualInternalVariables() == 3) {
          out.write(" " + "Step" + "    " + "LF" + spaces22 + "S11-min" + spaces17 + "S11-max" + spaces17 + "S11-mean"
              + spaces16 + "dS11" + spaces20 + "S22-min" + spaces17 + "S22-max" + spaces17 + "S22-mean" + spaces16
              + "dS22" + spaces20 + "S12-min" + spaces17 + "S12-max" + spaces17 + "S12-mean" + spaces16 + "dS12"
              + "\n");

        }
        out.close();

      }

      FileWriter fstream = new FileWriter(file, true);
      BufferedWriter out = new BufferedWriter(fstream);

      String s = " " + currentStep + " \t" + fmt.format(loadFactorTotal) + divarGrad;

      out.write(s + "\n");

      out.close();

    } catch (IOException e) {
      throw new UnsupportedOperationException("Exception.");
    }

  }

  /**
   * A method to write discontinuity tracking parameters.
   * 
   * @param model A BemModel.
   * @param path A string.
   * @param currentStep An integer.
   * @param loadFactorTotal A double.
   */
  private static void writeDiscontElemFile(Model model, String path, int currentStep, double loadFactorTotal) {

    DecimalFormat fmt = new DecimalFormat("0.0000000000E00");
    DecimalFormatSymbols fsym = new DecimalFormatSymbols();
    fsym.setDecimalSeparator('.');
    fmt.setDecimalFormatSymbols(fsym);

    try {

      (new File(Solver.MAIN_FOLDER + "RESULTS\\" + path + "\\")).mkdirs();
      File file = new File(Solver.MAIN_FOLDER + "RESULTS\\" + path + "\\", "Discontinuity_track.txt");

      if (file.exists() && currentStep == 0) {
        file.delete();
      }

      FileWriter fstream = new FileWriter(file, true);
      BufferedWriter out = new BufferedWriter(fstream);

      out.write(" *** Step: " + currentStep + "; LF: " + fmt.format(loadFactorTotal) + " ***"
          + "\n\n Active cells with embedded discontinuity:\n");

      for (int i = 0; i < model.getElementsList().size(); i++) {

        Element elem = model.getElementsList().get(i);

        if (((BemElement) elem).isActive() && elem instanceof BemElementWithEmbeddedDiscont) {

          out.write("\n  *** Element: " + elem.getLabel() + "\n\n  Incidence:\n");

          for (int j = 0; j < elem.getIncidence().size(); j++) {
            out.write("  " + elem.getIncidence().get(j).getLabel() + " (" + elem.getIncidence().get(j).getNode().getX()
                + ", " + elem.getIncidence().get(j).getNode().getY() + ")\n");
          }

          out.write("\n  Geometric Incidences:\n");

          for (int j = 0; j < ((BemConstantElement) elem).getGeometricIncidences().size(); j++) {
            out.write("  " + ((BemConstantElement) elem).getGeometricIncidences().get(j).getLabel() + " ("
                + ((BemConstantElement) elem).getGeometricIncidences().get(j).getNode().getX() + ", "
                + ((BemConstantElement) elem).getGeometricIncidences().get(j).getNode().getY() + ")\n");
          }

          out.write("\n  Discontinuity activated = "
              + ((BEMDegenerationForCSDA) ((BemNode) elem.getIncidence().get(0).getNode()).getDgn())
                  .getDiscontActiveStatus()
              + "\n");

          out.write("\n  Discontinuity bandwidth = "
              + ((BEMDegenerationForCSDA) ((BemNode) elem.getIncidence().get(0).getNode()).getDgn())
                  .getDiscontinuityBandwidth());

          out.write("\n\n  Discontinuity normal dir = "
              + fmt.format(((BEMDegenerationForCSDA) ((BemNode) elem.getIncidence().get(0).getNode()).getDgn())
                  .getDiscontinuityNormalVector().getElement(0))
              + " \t" + fmt.format(((BEMDegenerationForCSDA) ((BemNode) elem.getIncidence().get(0).getNode()).getDgn())
                  .getDiscontinuityNormalVector().getElement(1)));

          out.write("\n\n  Initial discont. edge =");
          for (int j = 0; j < ((BemElementWithEmbeddedDiscont) elem).getGeomIncOfDiscontInitialEdge().size(); j++) {
            out.write(
                "   " + ((BemElementWithEmbeddedDiscont) elem).getGeomIncOfDiscontInitialEdge().get(j).getLabel());
          }
          out.write(
              "\n  Relative Position = " + fmt.format(((BemElementWithEmbeddedDiscont) elem).getInitDiscontPos()));

          out.write("\n\n  Final discont. edge =");
          for (int j = 0; j < ((BemElementWithEmbeddedDiscont) elem).getGeomIncOfDiscontFinalEdge().size(); j++) {
            out.write("   " + ((BemElementWithEmbeddedDiscont) elem).getGeomIncOfDiscontFinalEdge().get(j).getLabel());
          }
          out.write(
              "\n  Relative Position = " + fmt.format(((BemElementWithEmbeddedDiscont) elem).getFinalDiscontPos()));

          out.write("\n\n  Affected incidences =");
          for (int j = 0; j < ((BemElementWithEmbeddedDiscont) elem).getGeomIncAffectedByDispJump().size(); j++) {
            out.write("   " + ((BemElementWithEmbeddedDiscont) elem).getGeomIncAffectedByDispJump().get(j).getLabel());
          }

          out.write("\n\n  Geometric Grad vector = "
              + fmt.format(((BEMDegenerationForCSDA) ((BemNode) elem.getIncidence().get(0).getNode()).getDgn())
                  .getGeometricGradientVector().getElement(0))
              + " \t" + fmt.format(((BEMDegenerationForCSDA) ((BemNode) elem.getIncidence().get(0).getNode()).getDgn())
                  .getGeometricGradientVector().getElement(1)));

          out.write("\n\n  Displacement jump vector = "
              + fmt.format(((BEMDegenerationForCSDA) ((BemNode) elem.getIncidence().get(0).getNode()).getDgn())
                  .getDisplacementJumpVector().getElement(0))
              + " \t" + fmt.format(((BEMDegenerationForCSDA) ((BemNode) elem.getIncidence().get(0).getNode()).getDgn())
                  .getDisplacementJumpVector().getElement(1))
              + "\n");

        }

      }

      out.write("\n----------------------------------------------------------------------------------------------\n\n");

      out.close();

    } catch (IOException e) {
      throw new UnsupportedOperationException("Exception.");
    }

  }

  /**
   * Temporary write file.
   * 
   * @param model A model.
   * @param path A string.
   * @param currentStep An integer.
   * @param loadFactorTotal A double.
   */
  @SuppressWarnings("unused")
  private static void writeTempFile(Model model, String path, int currentStep, double loadFactorTotal) {

    double tol = 0.000001;

    double t = 50.0;

    DecimalFormat fmt = new DecimalFormat("0.0000000000E00");
    DecimalFormat fmt2 = new DecimalFormat("0.0000000000000000E00");
    DecimalFormatSymbols fsym = new DecimalFormatSymbols();
    fsym.setDecimalSeparator('.');
    fmt.setDecimalFormatSymbols(fsym);
    fmt2.setDecimalFormatSymbols(fsym);

    double[] reaction = new double[model.getGlobalAnalysisModel().getDominion()];

    String r = "";
    String disp = "";

    for (int i = 0; i < model.getElementsList().size(); i++) {

      BemElement be = (BemElement) model.getElementsList().get(i);

      if (!be.isInternal() && be.getIncidence().size() == 2) {

        if (be.getIncidence().get(0).getNode().getPoint().getX() < (0.0 + tol)
            && be.getIncidence().get(1).getNode().getPoint().getX() < (0.0 + tol)) {

          double[] elemReaction = new double[model.getGlobalAnalysisModel().getDominion()];
          double elemSize = be.getIncidence().get(0).getNode().getPoint()
              .distance(be.getIncidence().get(1).getNode().getPoint());

          for (int j = 0; j < be.getIncidence().size(); j++) {
            if (be.getIncidence().get(j).getElementNodeValues().containsKey(ElementNode.DUAL_VARIABLE)) {
              elemReaction[0] += -0.5 * elemSize * be.getIncidence().get(j)
                  .getElementNodeValues(ElementNode.DUAL_VARIABLE).getDoublePointValue().get(0) * t / 1000.0;
              elemReaction[1] += -0.5 * elemSize * be.getIncidence().get(j)
                  .getElementNodeValues(ElementNode.DUAL_VARIABLE).getDoublePointValue().get(1) * t / 1000.0;
            }
          }

          reaction[0] += elemReaction[0];
          reaction[1] += elemReaction[1];

        }

      }

    }

    r += fmt.format(reaction[0]);
    r += " \t";
    r += fmt.format(reaction[1]);

    disp += fmt.format(
        loadFactorTotal * model.getNodesList().get(5).getNodeValues(Node.STATE_VARIABLE).getDoublePointValue().get(0));
    disp += " \t";
    disp += fmt.format(
        loadFactorTotal * model.getNodesList().get(5).getNodeValues(Node.STATE_VARIABLE).getDoublePointValue().get(1));
    disp += " \t";

    System.out.println("\n Displacement = " + loadFactorTotal
        * model.getNodesList().get(5).getNodeValues(Node.STATE_VARIABLE).getDoublePointValue().get(0));
    System.out.println(" Reaction = " + reaction[0] + "\n");

    try {

      (new File(Solver.MAIN_FOLDER + "RESULTS\\" + path + "\\")).mkdirs();
      File file = new File(Solver.MAIN_FOLDER + "RESULTS\\" + path + "\\", "reaction_results.txt");

      if (file.exists() && currentStep == 0) {
        file.delete();
      }

      if (currentStep == 0) {

        FileWriter fstream = new FileWriter(file);
        BufferedWriter out = new BufferedWriter(fstream);
        out.write("Reaction results:" + "\n\n");
        String spaces22 = "                      ";
        out.write(" " + "Step" + "    " + "LF" + spaces22 + "U1" + spaces22 + "U2" + spaces22 + "R1" + spaces22 + "R2"
            + "\n");
        out.close();

      }

      FileWriter fstream = new FileWriter(file, true);
      BufferedWriter out = new BufferedWriter(fstream);

      String s = " " + currentStep + " \t" + fmt.format(loadFactorTotal) + " \t" + disp + r;

      out.write(s + "\n");

      out.close();

    } catch (IOException e) {
      throw new UnsupportedOperationException("Exception.");
    }

  }

  /**
   * @param model A Model.
   * @param solution A Solution.
   * @param path A String.
   */
  public static void writeMaxMinMeanResults(Model model, Solution solution, String path) {

    DecimalFormat fmt = new DecimalFormat("0.0000000000E00");
    DecimalFormat fmt2 = new DecimalFormat("0.0000000000000000E00");
    DecimalFormatSymbols fsym = new DecimalFormatSymbols();
    fsym.setDecimalSeparator('.');
    fmt.setDecimalFormatSymbols(fsym);
    fmt2.setDecimalFormatSymbols(fsym);

    double[] uMin = new double[model.getGlobalAnalysisModel().getDominion()];
    double[] uMax = new double[model.getGlobalAnalysisModel().getDominion()];
    double[] uMean = new double[model.getGlobalAnalysisModel().getDominion()];
    double[] du = new double[model.getGlobalAnalysisModel().getDominion()];

    double[] eMin = new double[model.getGlobalAnalysisModel().getNumberOfInternalVariables()];
    double[] eMax = new double[model.getGlobalAnalysisModel().getNumberOfInternalVariables()];
    double[] eMean = new double[model.getGlobalAnalysisModel().getNumberOfInternalVariables()];
    double[] de = new double[model.getGlobalAnalysisModel().getNumberOfInternalVariables()];

    double[] sMin = new double[model.getGlobalAnalysisModel().getNumberOfDualInternalVariables()];
    double[] sMax = new double[model.getGlobalAnalysisModel().getNumberOfDualInternalVariables()];
    double[] sMean = new double[model.getGlobalAnalysisModel().getNumberOfDualInternalVariables()];
    double[] ds = new double[model.getGlobalAnalysisModel().getNumberOfDualInternalVariables()];

    String[] uMinNode = new String[model.getGlobalAnalysisModel().getDominion()];
    String[] uMaxNode = new String[model.getGlobalAnalysisModel().getDominion()];
    String[] eMinNode = new String[model.getGlobalAnalysisModel().getNumberOfInternalVariables()];
    String[] eMaxNode = new String[model.getGlobalAnalysisModel().getNumberOfInternalVariables()];
    String[] sMinNode = new String[model.getGlobalAnalysisModel().getNumberOfDualInternalVariables()];
    String[] sMaxNode = new String[model.getGlobalAnalysisModel().getNumberOfDualInternalVariables()];

    for (Node n : model.getNodesList()) {

      for (int i = 0; i < n.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue().size(); i++) {
        double dispComp = n.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue().get(i);
        if (n.equals(model.getNodesList().get(0))) {
          uMin[i] = dispComp;
          uMinNode[i] = n.getLabel();
          uMax[i] = dispComp;
          uMaxNode[i] = n.getLabel();
        } else if (dispComp < uMin[i]) {
          uMin[i] = dispComp;
          uMinNode[i] = n.getLabel();
        } else if (dispComp > uMax[i]) {
          uMax[i] = dispComp;
          uMaxNode[i] = n.getLabel();
        }
        uMean[i] = uMean[i] + dispComp;
      }

      if (Solver.getMethod().equals(MethodSelector.BEM)) {

        BemNode bn = (BemNode) n;

        if (bn.getDgn().getRepresentation().getConstitutiveVariables().containsKey(Degeneration.IVAR)) {

          if (bn.getDgn().getRepresentation().getConstitutiveVariables(Degeneration.IVAR) instanceof IVector) {
            IVector v = (IVector) bn.getDgn().getRepresentation().getConstitutiveVariables(Degeneration.IVAR);
            for (int i = 0; i < v.getSize(); i++) {
              if (n.equals(model.getNodesList().get(0))) {
                eMin[i] = v.getElement(i);
                eMinNode[i] = bn.getLabel();
                eMax[i] = v.getElement(i);
                eMaxNode[i] = bn.getLabel();
              } else if (v.getElement(i) < eMin[i]) {
                eMin[i] = v.getElement(i);
                eMinNode[i] = bn.getLabel();
              } else if (v.getElement(i) > eMax[i]) {
                eMax[i] = v.getElement(i);
                eMaxNode[i] = bn.getLabel();
              }
              eMean[i] = eMean[i] + v.getElement(i);
            }
          }

        }

        if (bn.getDgn().getRepresentation().getConstitutiveVariables().containsKey(Degeneration.DIVAR)) {

          if (bn.getDgn().getRepresentation().getConstitutiveVariables(Degeneration.DIVAR) instanceof IVector) {
            IVector v = (IVector) bn.getDgn().getRepresentation().getConstitutiveVariables(Degeneration.DIVAR);
            for (int i = 0; i < v.getSize(); i++) {
              if (n.equals(model.getNodesList().get(0))) {
                sMin[i] = v.getElement(i);
                sMinNode[i] = bn.getLabel();
                sMax[i] = v.getElement(i);
                sMaxNode[i] = bn.getLabel();
              } else if (v.getElement(i) < sMin[i]) {
                sMin[i] = v.getElement(i);
                sMinNode[i] = bn.getLabel();
              } else if (v.getElement(i) > sMax[i]) {
                sMax[i] = v.getElement(i);
                sMaxNode[i] = bn.getLabel();
              }
              sMean[i] = sMean[i] + v.getElement(i);
            }
          }

        }

      } else if (Solver.getMethod().equals(MethodSelector.FEM)) {

        try {

          int count1 = 0;
          IVector vIntVar = new IVector(model.getGlobalAnalysisModel().getNumberOfInternalVariables());
          IVector vIntDualVar = new IVector(model.getGlobalAnalysisModel().getNumberOfDualInternalVariables());

          for (Element e : model.getElementsList()) {

            int count2 = 0;

            for (ElementNode en : e.getIncidence()) {

              count2++;

              if (en.getNode().equals(n)) {

                count1++;
                IMatrix mIntVar = e.getNodalPointInternalVariables();
                vIntVar.add(mIntVar.getColumn(count2 - 1));
                IMatrix mIntDualVar = e.getNodalPointDualInternalVariables();
                vIntDualVar.add(mIntDualVar.getColumn(count2 - 1));

              }

            }

          }

          if (count1 != 0) {
            vIntVar.scale(1.0 / count1);
            vIntDualVar.scale(1.0 / count1);
          }

          for (int i = 0; i < vIntVar.getSize(); i++) {
            if (n.equals(model.getNodesList().get(0))) {
              eMin[i] = vIntVar.getElement(i);
              eMinNode[i] = n.getLabel();
              eMax[i] = vIntVar.getElement(i);
              eMaxNode[i] = n.getLabel();
            } else if (vIntVar.getElement(i) < eMin[i]) {
              eMin[i] = vIntVar.getElement(i);
              eMinNode[i] = n.getLabel();
            } else if (vIntVar.getElement(i) > eMax[i]) {
              eMax[i] = vIntVar.getElement(i);
              eMaxNode[i] = n.getLabel();
            }
            eMean[i] = eMean[i] + vIntVar.getElement(i);
          }

          for (int i = 0; i < vIntDualVar.getSize(); i++) {
            if (n.equals(model.getNodesList().get(0))) {
              sMin[i] = vIntDualVar.getElement(i);
              sMinNode[i] = n.getLabel();
              sMax[i] = vIntDualVar.getElement(i);
              sMaxNode[i] = n.getLabel();
            } else if (vIntDualVar.getElement(i) < sMin[i]) {
              sMin[i] = vIntDualVar.getElement(i);
              sMinNode[i] = n.getLabel();
            } else if (vIntDualVar.getElement(i) > sMax[i]) {
              sMax[i] = vIntDualVar.getElement(i);
              sMaxNode[i] = n.getLabel();
            }
            sMean[i] = sMean[i] + vIntDualVar.getElement(i);
          }

        } catch (Exception e1) {
          throw new UnsupportedOperationException();
        }

      }

    }

    for (int i = 0; i < model.getGlobalAnalysisModel().getDominion(); i++) {
      uMean[i] = uMean[i] / model.getNumberOfNodes();
      du[i] = uMax[i] - uMin[i];
    }

    for (int i = 0; i < model.getGlobalAnalysisModel().getNumberOfInternalVariables(); i++) {
      eMean[i] = eMean[i] / model.getNumberOfNodes();
      de[i] = eMax[i] - eMin[i];
    }

    for (int i = 0; i < model.getGlobalAnalysisModel().getNumberOfDualInternalVariables(); i++) {
      sMean[i] = sMean[i] / model.getNumberOfNodes();
      ds[i] = sMax[i] - sMin[i];
    }

    try {

      (new File(Solver.MAIN_FOLDER + "RESULTS\\" + path + "\\")).mkdirs();
      File file = new File(Solver.MAIN_FOLDER + "RESULTS\\" + path + "\\", "ResultsSummary.txt");

      if (file.exists()) {
        file.delete();
      }

      FileWriter fstream = new FileWriter(file);
      BufferedWriter out = new BufferedWriter(fstream);

      out.write("STATE VARIABLES: " + "\n\n");

      for (int i = 0; i < model.getGlobalAnalysisModel().getDominion(); i++) {
        out.write("Min  Displacement U" + (i + 1) + " = " + fmt2.format(uMin[i]) + " (node:" + uMinNode[i] + ")\n");
        out.write("Max  Displacement U" + (i + 1) + " = " + fmt2.format(uMax[i]) + " (node:" + uMaxNode[i] + ")\n");
        out.write("Diff. (Max - Min) U" + (i + 1) + " = " + fmt.format(du[i]) + "\n");
        out.write("Mean Displacement U" + (i + 1) + " = " + fmt.format(uMean[i]) + "\n\n");
      }

      out.write("----------------------------------------------------------\n\n");

      out.write("INTERNAL VARIABLES: " + "\n\n");

      for (int i = 0; i < model.getGlobalAnalysisModel().getNumberOfInternalVariables(); i++) {
        String component = "";
        if (i == 0) {
          component = "11";
        }
        if (i == 1) {
          component = "22";
        }
        if (i == 2 && model.getGlobalAnalysisModel().getNumberOfInternalVariables() == 3) {
          component = "12";
        }
        if (i == 2 && model.getGlobalAnalysisModel().getNumberOfInternalVariables() > 3) {
          component = "33";
        }
        if (i == 3) {
          component = "12";
        }
        if (i == 4) {
          component = "13";
        }
        if (i == 5) {
          component = "23";
        }
        out.write("Min  Strain E" + component + " = " + fmt2.format(eMin[i]) + " (node:" + eMinNode[i] + ")\n");
        out.write("Max  Strain E" + component + " = " + fmt2.format(eMax[i]) + " (node:" + eMaxNode[i] + ")\n");
        out.write("(Max - Min) E" + component + " = " + fmt.format(de[i]) + "\n");
        out.write("Mean Strain E" + component + " = " + fmt.format(eMean[i]) + "\n\n");
      }

      out.write("----------------------------------------------------------\n\n");

      out.write("DUAL INTERNAL VARIABLES: " + "\n\n");

      for (int i = 0; i < model.getGlobalAnalysisModel().getNumberOfDualInternalVariables(); i++) {
        String component = "";
        if (i == 0) {
          component = "11";
        }
        if (i == 1) {
          component = "22";
        }
        if (i == 2 && model.getGlobalAnalysisModel().getNumberOfDualInternalVariables() == 3) {
          component = "12";
        }
        if (i == 2 && model.getGlobalAnalysisModel().getNumberOfDualInternalVariables() > 3) {
          component = "33";
        }
        if (i == 3) {
          component = "12";
        }
        if (i == 4) {
          component = "13";
        }
        if (i == 5) {
          component = "23";
        }
        out.write("Min  Stress S" + component + " = " + fmt2.format(sMin[i]) + " (node:" + sMinNode[i] + ")\n");
        out.write("Max  Stress S" + component + " = " + fmt2.format(sMax[i]) + " (node:" + sMaxNode[i] + ")\n");
        out.write("(Max - Min) S" + component + " = " + fmt.format(ds[i]) + "\n");
        out.write("Mean Stress S" + component + " = " + fmt.format(sMean[i]) + "\n\n");
      }

      out.write("----------------------------------------------------------\n\n");

      out.close();

    } catch (IOException e) {
      throw new UnsupportedOperationException("Exception.");
    }

  }

}
