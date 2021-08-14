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
import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.bemmodel.problemdriver.BemProblemDriver;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryEdge;
import br.ufmg.dees.insane.predefinedmodels.main.SolverPreDefinedModel;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.ListIterator;

/**
 * SequenceOutput class.
 **/
public class SequenceOutput {

  private static ArrayList<String> sequenceOutputFilesInformation = new ArrayList<String>();

  /**
   * getSequences.
   * @param model A BemModel.
   * @return A ArrayList of Strings.
   */
  public static ArrayList<String> getSequences(BemModel model) {

    ArrayList<String> sequencesList = new ArrayList<String>();
    for (int i = 0; i < model.getGlobalAnalysisModel().getDofLabels().getSize(); i++) {
      sequencesList.add(model.getGlobalAnalysisModel().getDofLabels().getStringPointValue(i));
    }
    BemProblemDriver pd = (BemProblemDriver) model.getProblemDriver();
    if (pd.getSecondBieKey() != BemProblemDriver.NONE) {
      for (int i = 0; i < model.getGlobalAnalysisModel().getDualInternalVariablesLabels().length; i++) {
        sequencesList.add(model.getGlobalAnalysisModel().getDualInternalVariablesLabels()[i]);
      }
      for (int i = 0; i < model.getGlobalAnalysisModel().getInternalVariablesLabels().length; i++) {
        sequencesList.add(model.getGlobalAnalysisModel().getInternalVariablesLabels()[i]);
      }
    }
    return sequencesList;
  }

  /**
   * printBoundarySequences.
   * @param model A BemModel.
   * @param subPath A String.
   */
  public static void printBoundarySequences(BemModel model, String subPath) {

    String fsep = System.getProperty("file.separator");
    fsep = fsep.concat(fsep);
    
    if (SolverPreDefinedModel.getWrite()) {

      // sequenceOutputFilesInformation.clear();

      ArrayList<String> sequencesList = getSequences(model);
      for (Iterator<String> sl = sequencesList.iterator(); sl.hasNext();) {
        String s = sl.next();

        try {

          (new File(SolverPreDefinedModel.MAIN_FOLDER + "RESULTS" + fsep + subPath + fsep + "Sequences" + fsep)).mkdirs();
          File file = new File(SolverPreDefinedModel.MAIN_FOLDER + "RESULTS" + fsep + subPath + fsep + "Sequences" + fsep, s + ".txts");
          setFileInformation(file, subPath);

          FileWriter fstream;
          fstream = new FileWriter(file, true);
          BufferedWriter out = new BufferedWriter(fstream);

          out.write(model.getLabel() + "\n");
          out.write(writeBoundarySequencesXvalues(model) + "\n");
          out.write(writeBoundarySequencesYvalues(s, model) + "\n\n");

          out.close();

        } catch (IOException e) {
          throw new UnsupportedOperationException("Exception.");
        }
      }
    }
  }

  /**
   * writeBoundarySequencesXvalues.
   * @param model A BemModel.
   * @return A String.
   */
  public static String writeBoundarySequencesXvalues(BemModel model) {
    String s = "";
    ListIterator<Node> list = model.getNodesList().listIterator();
    while (list.hasNext()) {
      BemNode n = (BemNode) list.next();
      if (!n.isInternal()) {
        if (n.getNodeValues(GeometryEdge.ETA) != null) {
          s += n.getNodeValues(GeometryEdge.ETA).getDoublePointValue(0) + "\t";
        } else {
          s += 0.0 + "\t";
        }
      }
    }
    return s;
  }

  /**
   * writeBoundarySequencesYvalues.
   * @param label A String.
   * @param model A BemModel.
   * @return A String.
   */
  public static String writeBoundarySequencesYvalues(String label, BemModel model) {
    String s = "";
    for (int i = 0; i < model.getGlobalAnalysisModel().getDofLabels().getSize(); i++) {
      if (label.equals(model.getGlobalAnalysisModel().getDofLabels().getStringPointValue(i))) {
        ListIterator<Node> list = model.getNodesList().listIterator();
        while (list.hasNext()) {
          BemNode n = (BemNode) list.next();
          if (n.isActive() && !n.isInternal()) {
            s += n.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue().get(i) + "\t";
          }
        }
      }
    }
    BemProblemDriver pd = (BemProblemDriver) model.getProblemDriver();
    if (pd.getSecondBieKey() != BemProblemDriver.NONE) {

      for (int i = 0; i < model.getGlobalAnalysisModel().getDualInternalVariablesLabels().length; i++) {
        if (label.equals(model.getGlobalAnalysisModel().getDualInternalVariablesLabels()[i])) {
          ListIterator<Node> list = model.getNodesList().listIterator();
          while (list.hasNext()) {
            BemNode n = (BemNode) list.next();
            if (n.isActive() && !n.isInternal()) {
              s += ((IVector) n.getDgn().getRepresentation().getConstitutiveVariables(Degeneration.DIVAR)).getElement(i) + "\t";
            }
          }
        }
      }
      for (int i = 0; i < model.getGlobalAnalysisModel().getInternalVariablesLabels().length; i++) {
        if (label.equals(model.getGlobalAnalysisModel().getInternalVariablesLabels()[i])) {
          ListIterator<Node> list = model.getNodesList().listIterator();
          while (list.hasNext()) {
            BemNode n = (BemNode) list.next();
            if (n.isActive() && !n.isInternal()) {
              s += ((IVector) n.getDgn().getRepresentation().getConstitutiveVariables(Degeneration.IVAR)).getElement(i) + "\t";
            }
          }
        }
      }
    }
    return s;
  }

  /**
   * setFileInformation.
   * @param file A File.
   * @param subPath A String.
   */
  private static void setFileInformation(File file, String subPath) {

    String fsep = System.getProperty("file.separator");
    fsep = fsep.concat(fsep);
    
    if (!file.exists()) {
      sequenceOutputFilesInformation.add("[CREATED FILE] " + file.getAbsolutePath().replace(SolverPreDefinedModel.MAIN_FOLDER + "RESULTS" + fsep, fsep));
    } else {
      sequenceOutputFilesInformation.add("[SEQUENCE ADDED TO] " + file.getAbsolutePath().replace(SolverPreDefinedModel.MAIN_FOLDER + "RESULTS" + fsep, fsep));
    }

  }

  /**
   * printFileOperationsInformation.
   * @param print A boolean
   **/
  public static void printFileOperationsInformation(boolean print) {
    if (print) {
      System.out.print("\n\n");
      for (int i = 0; i < sequenceOutputFilesInformation.size(); i++) {
        System.out.print(sequenceOutputFilesInformation.get(i) + "\n");
      }
      System.out.print("\n------------------------------------------------------------------------------------------------------------------");
    }
  }

}