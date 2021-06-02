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

import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.bemmodel.problemdriver.BemProblemDriver;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.problemdriver.Parametric;
import br.ufmg.dees.insane.predefinedmodels.main.SolverPreDefinedModel;
import br.ufmg.dees.insane.predefinedmodels.main.SolverPreDefinedModel.MethodSelector;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.ListIterator;

/**
 * MaxValuesOutput class.
 **/
public class MaxValuesOutput {

  private static ArrayList<String> outputFilesFilesInformation = new ArrayList<String>();

  public static final String BY_NUMBER_OF_NODES = "byNumNodes";
  public static final String BY_NUMBER_OF_NONLINEAR_STEPS = "byNumSteps";
  public static final String BY_SIZE_FACTOR = "bySizeFactor";

  /**
   * getSequences.
   * @param model A BemModel.
   * @return A ArrayList of Strings.
   */
  public static ArrayList<String> getSequences(Model model) {

    ArrayList<String> sequencesList = new ArrayList<String>();

    for (int i = 0; i < model.getGlobalAnalysisModel().getDofLabels().getSize(); i++) {
      sequencesList.add("Max." + model.getGlobalAnalysisModel().getDofLabels().getStringPointValue(i));
      sequencesList.add("Min." + model.getGlobalAnalysisModel().getDofLabels().getStringPointValue(i));
    }

    if ((model.getProblemDriver() instanceof BemProblemDriver && ((BemProblemDriver) model.getProblemDriver()).getSecondBieKey() != BemProblemDriver.NONE)
        || model.getProblemDriver() instanceof Parametric) {

      for (int i = 0; i < model.getGlobalAnalysisModel().getDualInternalVariablesLabels().length; i++) {
        sequencesList.add("Max." + model.getGlobalAnalysisModel().getDualInternalVariablesLabels()[i]);
        sequencesList.add("Min." + model.getGlobalAnalysisModel().getDualInternalVariablesLabels()[i]);
      }
      for (int i = 0; i < model.getGlobalAnalysisModel().getInternalVariablesLabels().length; i++) {
        sequencesList.add("Max." + model.getGlobalAnalysisModel().getInternalVariablesLabels()[i]);
        sequencesList.add("Min." + model.getGlobalAnalysisModel().getInternalVariablesLabels()[i]);
      }

    }

    return sequencesList;
  }

  /**
   * printMaxValues.
   * @param model A BemModel.
   * @param subPath A String.
   * @param iAbs A int.
   * @param abs A String.
   */
  public static void printMaxValues(Model model, String subPath, int iAbs, String abs) {

    String fsep = System.getProperty("file.separator");
    fsep = fsep.concat(fsep);
    
    if (SolverPreDefinedModel.getWrite()) {

      // outputFilesStatus.clear();
      // outputCompletePath.clear();

      ArrayList<String> sequencesList = getSequences(model);
      for (Iterator<String> sl = sequencesList.iterator(); sl.hasNext();) {
        String s = sl.next();
        String delims = "[.]+";
        String[] sTokens = s.split(delims);

        try {

          (new File(SolverPreDefinedModel.MAIN_FOLDER + "RESULTS" + fsep + subPath + fsep + "MaxValues" + abs + fsep)).mkdirs();
          File file = new File(SolverPreDefinedModel.MAIN_FOLDER + "RESULTS" + fsep + subPath + fsep + "MaxValues" + abs + fsep, s + ".txtm");

          boolean preExistingModelSequence = false;
          boolean fileFound = file.exists();
          boolean pointAdded = false;
          boolean pointChanged = false;

          // ------------------------------------------------------

          if (!fileFound) {

            FileWriter fstreamWriter;
            fstreamWriter = new FileWriter(file, true);
            BufferedWriter out = new BufferedWriter(fstreamWriter);

            out.write("\n" + model.getLabel() + "\n");
            out.write(iAbs + "\t");
            out.write(writeValues(sTokens[0], sTokens[1], model));
            out.write("\n");

            out.close();

          } else {

            FileInputStream fstream = new FileInputStream(file);
            DataInputStream in = new DataInputStream(fstream);
            @SuppressWarnings("resource")
            BufferedReader br = new BufferedReader(new InputStreamReader(in));
            String strLine;
            StringBuffer fileContent = new StringBuffer();

            while ((strLine = br.readLine()) != null) {

              String[] tokens = strLine.split("\t");

              if (tokens[0].equals(model.getLabel())) {

                fileContent.append(strLine);
                fileContent.append("\n");

                preExistingModelSequence = true;

                boolean notEnd = true;
                while (notEnd) {

                  strLine = br.readLine();

                  if (strLine == null || strLine.isEmpty()) {
                    if (!pointAdded && !pointChanged) {
                      String newLine = iAbs + "\t" + writeValues(sTokens[0], sTokens[1], model);
                      fileContent.append(newLine);
                      fileContent.append("\n");
                      pointAdded = true;
                    }
                    if (strLine != null) {
                      fileContent.append("\n");
                    }
                    notEnd = false;
                    break;
                  }

                  String[] lineTokens = strLine.split("\t");

                  Integer perNodes = Integer.parseInt(lineTokens[0]);

                  if ((perNodes.equals(iAbs))) {

                    String newLine = iAbs + "\t" + writeValues(sTokens[0], sTokens[1], model);
                    fileContent.append(newLine);
                    fileContent.append("\n");
                    pointChanged = true;

                  } else if (perNodes > iAbs && !pointAdded && !pointChanged) {

                    String newLine = iAbs + "\t" + writeValues(sTokens[0], sTokens[1], model);
                    fileContent.append(newLine);
                    fileContent.append("\n");
                    fileContent.append(strLine);
                    fileContent.append("\n");
                    pointAdded = true;

                  } else {

                    fileContent.append(strLine);
                    fileContent.append("\n");

                  }

                }

              } else {

                fileContent.append(strLine);
                fileContent.append("\n");

              }
            }

            FileWriter fstreamWriter = new FileWriter(file);
            BufferedWriter out = new BufferedWriter(fstreamWriter);
            out.write(fileContent.toString());

            if (!preExistingModelSequence) {

              out.write("\n" + model.getLabel() + "\n");
              out.write(iAbs + "\t");
              out.write(writeValues(sTokens[0], sTokens[1], model));
              out.write("\n");
              pointAdded = true;

            }

            out.close();

          }

          setFileStatus(file, subPath, fileFound, pointAdded, pointChanged);

        } catch (IOException e) {
          throw new UnsupportedOperationException("Exception.");
        }
      }
    }
  }

  /**
   * writeValues.
   * @param s0 A String.
   * @param s1 A String.
   * @param model A BemModel.
   * @return A String.
   */
  public static String writeValues(String s0, String s1, Model model) {

    String s = "";

    double v = 0.0;
    String vL = "";
    boolean first = true;

    for (int i = 0; i < model.getGlobalAnalysisModel().getDofLabels().getSize(); i++) {

      if (s1.equals(model.getGlobalAnalysisModel().getDofLabels().getStringPointValue(i))) {
        ListIterator<Node> list = model.getNodesList().listIterator();
        while (list.hasNext()) {
          Node n = list.next();
          if ((n instanceof BemNode && ((BemNode) n).isActive()) || !(n instanceof BemNode)) {
            double du = n.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue().get(i);
            if (s0.equals("Max")) {
              if (v <= du || first) {
                v = du;
                vL = n.getLabel();
              }
            }
            if (s0.equals("Min")) {
              if (v >= du || first) {
                v = du;
                vL = n.getLabel();
              }
            }
            first = false;
          }
        }
      }

    }

    if (SolverPreDefinedModel.getMethod().equals(MethodSelector.BEM)) {

      if ((model.getProblemDriver() instanceof BemProblemDriver && ((BemProblemDriver) model.getProblemDriver()).getSecondBieKey() != BemProblemDriver.NONE)) {

        for (int i = 0; i < model.getGlobalAnalysisModel().getDualInternalVariablesLabels().length; i++) {

          String var = "";
          if (s1.equals(model.getGlobalAnalysisModel().getDualInternalVariablesLabels()[i])) {
            var = Degeneration.DIVAR;
          }
          if (s1.equals(model.getGlobalAnalysisModel().getInternalVariablesLabels()[i])) {
            var = Degeneration.IVAR;
          }

          if (!var.equals("")) {
            ListIterator<Node> list = model.getNodesList().listIterator();
            while (list.hasNext()) {
              BemNode n = (BemNode) list.next();
              if (n.isActive()) {
                double ds = ((IVector) n.getDgn().getRepresentation().getConstitutiveVariables(var)).getElement(i);
                if (s0.equals("Max")) {
                  if (v <= ds || first) {
                    v = ds;
                    vL = n.getLabel();
                  }
                }
                if (s0.equals("Min")) {
                  if (v >= ds || first) {
                    v = ds;
                    vL = n.getLabel();
                  }
                }
                first = false;
              }
            }
          }
        }
      }

    } else if (SolverPreDefinedModel.getMethod().equals(MethodSelector.FEM)) {

      for (int i = 0; i < model.getGlobalAnalysisModel().getInternalVariablesLabels().length; i++) {
        if (s1.equals(model.getGlobalAnalysisModel().getInternalVariablesLabels()[i])) {
          for (Element e : model.getElementsList()) {
            try {
              IMatrix mIVars = e.getNodalPointInternalVariables();
              for (int j = 0; j < mIVars.getNumCol(); j++) {
                double ds = mIVars.getElement(i, j);
                if (s0.equals("Max")) {
                  if (v <= ds || first) {
                    v = ds;
                    vL = e.getIncidence().get(j).getNode().getLabel();
                  }
                }
                if (s0.equals("Min")) {
                  if (v >= ds || first) {
                    v = ds;
                    vL = e.getIncidence().get(j).getNode().getLabel();
                  }
                }
                first = false;
              }
            } catch (Exception e1) {
              throw new UnsupportedOperationException();
            }
          }
        }
      }
      for (int i = 0; i < model.getGlobalAnalysisModel().getDualInternalVariablesLabels().length; i++) {
        if (s1.equals(model.getGlobalAnalysisModel().getDualInternalVariablesLabels()[i])) {
          for (Element e : model.getElementsList()) {
            try {
              IMatrix mDiVars = e.getNodalPointDualInternalVariables();
              for (int j = 0; j < mDiVars.getNumCol(); j++) {
                double ds = mDiVars.getElement(i, j);
                if (s0.equals("Max")) {
                  if (v <= ds || first) {
                    v = ds;
                    vL = e.getIncidence().get(j).getNode().getLabel();
                  }
                }
                if (s0.equals("Min")) {
                  if (v >= ds || first) {
                    v = ds;
                    vL = e.getIncidence().get(j).getNode().getLabel();
                  }
                }
                first = false;
              }
            } catch (Exception e1) {
              throw new UnsupportedOperationException();
            }
          }
        }
      }

    }

    s += v + "\t" + vL;
    return s;
  }

  /**
   * setFileStatus.
   * @param file A File.
   * @param subPath A String.
   * @param fileFound A boolean.
   * @param valueAdded A boolean.
   * @param valueChanged A boolean.
   */
  private static void setFileStatus(File file, String subPath, boolean fileFound, boolean valueAdded, boolean valueChanged) {

    String fsep = System.getProperty("file.separator");
    fsep = fsep.concat(fsep);
    
    if (!fileFound) {
      outputFilesFilesInformation.add("[CREATED FILE] " + file.getAbsolutePath().replace(SolverPreDefinedModel.MAIN_FOLDER + "RESULTS" + fsep, fsep));
    } else if (valueChanged) {
      outputFilesFilesInformation.add("[RESULTS MODIFIED IN] " + file.getAbsolutePath().replace(SolverPreDefinedModel.MAIN_FOLDER + "RESULTS" + fsep, fsep));
    } else if (valueAdded) {
      outputFilesFilesInformation.add("[RESULTS ADDED TO] " + file.getAbsolutePath().replace(SolverPreDefinedModel.MAIN_FOLDER + "RESULTS" + fsep, fsep));
    }

  }

  /**
   * printFileOperationsInformation.
   * @param print A boolean
   **/
  public static void printFileOperationsInformation(boolean print) {
    if (print) {
      System.out.print("\n-------- AUXILIARY FILES OPERATIONS LOG --------------------------------------------------------------------------\n\n");
      for (int i = 0; i < outputFilesFilesInformation.size(); i++) {
        System.out.print(outputFilesFilesInformation.get(i) + "\n");
      }
      System.out.print("\n------------------------------------------------------------------------------------------------------------------");
    }
  }

}