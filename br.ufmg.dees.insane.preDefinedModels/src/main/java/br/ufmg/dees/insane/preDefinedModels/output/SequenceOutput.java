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
import java.util.ArrayList;
import java.util.Iterator;
import java.util.ListIterator;

import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.bemModel.BemModel;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.model.bemModel.problemDriver.BemProblemDriver;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.preDefinedModels.geometry.GeometryEdge;
import br.ufmg.dees.insane.preDefinedModels.main.Solver;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**  */
public class SequenceOutput {

    private static ArrayList<String> sequenceOutputFilesInformation = new ArrayList<String>();

    /**@param model A BemModel.
     * @return A ArrayList of Strings. */
    public static ArrayList<String> getSequences(BemModel model) {

        ArrayList<String> sequencesList = new ArrayList<String>();
        for (int i = 0; i < model.getGlobalAnalysisModel().getDOFLabels().getSize(); i++) {
            sequencesList.add(model.getGlobalAnalysisModel().getDOFLabels().getStringPointValue(i));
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

    /**@param model A BemModel.
     * @param subPath A String.*/
    public static void printBoundarySequences(BemModel model, String subPath) {

        if (Solver.WRITE) {

            //sequenceOutputFilesInformation.clear();

            ArrayList<String> sequencesList = getSequences(model);
            for (Iterator<String> sl = sequencesList.iterator(); sl.hasNext();) {
                String s = sl.next();

                try {

                    (new File(Solver.MAIN_FOLDER + "RESULTS\\" + subPath + "\\" + "Sequences" + "\\")).mkdirs();
                    File file = new File(Solver.MAIN_FOLDER + "RESULTS\\" + subPath + "\\" + "Sequences" + "\\", s + ".txts");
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

    /**@param model A BemModel.
     * @return A String. */
    public static String writeBoundarySequencesXvalues(BemModel model) {
        String s = "";
        ListIterator<Node> list = model.getNodesList().listIterator();
        while (list.hasNext()) {
            BemNode n = (BemNode) list.next();
            if (!n.isInternal()) {
                if (n.getNodeValues(GeometryEdge.ETA) != null) {
                    s += n.getNodeValues(GeometryEdge.ETA).getDoublePointValue(0) + "\t";
                } else {
                    s += 0.0  + "\t";
                }
            }
        }
        return s;
    }

    /**@param label A String.
     * @param model A BemModel.
     * @return A String. */
    public static String writeBoundarySequencesYvalues(String label, BemModel model) {
        String s = "";
        for (int i = 0; i < model.getGlobalAnalysisModel().getDOFLabels().getSize(); i++) {
            if (label.equals(model.getGlobalAnalysisModel().getDOFLabels().getStringPointValue(i))) {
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

    /**@param file A File.
     * @param subPath A String. */
    private static void setFileInformation(File file, String subPath) {

        if (!file.exists()) {
            sequenceOutputFilesInformation.add("[CREATED FILE] " + file.getAbsolutePath().replace(Solver.MAIN_FOLDER + "RESULTS\\", "\\"));
        } else {
            sequenceOutputFilesInformation.add("[SEQUENCE ADDED TO] " + file.getAbsolutePath().replace(Solver.MAIN_FOLDER + "RESULTS\\", "\\"));
        }

    }

    /** @param print A boolean. */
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
