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

package br.ufmg.dees.insane.ui.rich.full.view.command;

import java.util.ResourceBundle;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.assembler.FemAssembler;
import br.ufmg.dees.insane.commons.InsaneConstants;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.persistence.PersistenceAsXml;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.ui.rich.attributes.GeneralInternalInterfaceAttributes;
import br.ufmg.dees.insane.ui.rich.full.InnerSolver;
import br.ufmg.dees.insane.ui.rich.full.view.dialog.ProcessorFullDialog;
import br.ufmg.dees.insane.ui.rich.solution.view.ShowConsoleWriter;

/**
 * This command calls a dialog to set processor parameters.
 * 
 * @author Samuel Penna, Pitangueira, Roque & Cordeiro, Debora & Belem, Carlos
 * @since 13/01/2010
 */
public class ProcessorCommand implements Command {

  private GeneralInternalInterfaceAttributes intFrame;
  private final InsaneInterface frame;
  private ResourceBundle bundle;

  /**
   * This constructor receives frame.
   * 
   * @param owner The owner InsaneInterface
   */
  public ProcessorCommand(InsaneInterface owner) {
    this.frame = owner;
  }

  @Override
  public void execute() {
    this.intFrame = (GeneralInternalInterfaceAttributes) this.frame.getActiveInternalFrame();
    this.bundle = ResourceBundle.getBundle("UiRichPrep", frame.getLocale());

    FemModel femModel = intFrame.getFemModel();

    if (femModel != null) {
      frame.getStatusBar().setModuleButtons(InsaneConstants.MODULE_PROCESSOR);

      ProcessorFullDialog dlg = new ProcessorFullDialog(intFrame);

      if (dlg.getOptionButton() == 0) {

        FemAssembler femAssembler = new FemAssembler();
        femAssembler.setModel(femModel);

        Solution solution = dlg.getSolution();
        solution.setAssembler(femAssembler);

        if (dlg.getProcessorType() == 1) { // AUTOMATIC_PROCESSOR
          this.solver(femModel, solution, femAssembler);

        } else if (dlg.getProcessorType() == 2) { // INTERACTIVE_PROCESSOR
          // LearnModel learnModel = new LearnModel(femModel);
          // InternalInterfaceLearn learnIntFrame = new
          // InternalInterfaceLearn(learnModel,
          // solution);
          // learnIntFrame.setTitle((intFrame.getController()).getMeshModel().getName());
          // intFrame.getOwner().addInternalFrame(learnIntFrame);
        }

      }
    } else {
      // {"dlgProcessor_msg6", "The Finite Elements Model wasn't generated
      // yet."},
      frame.getStatusBar().setModuleButtons(InsaneConstants.MODULE_MESH);
      String msg = bundle.getString("dlgProcessor_msg6");
      frame.getStatusBar().addText(msg);
      JOptionPane.showMessageDialog(frame, msg, bundle.getString("dlgAlertMsg1"), JOptionPane.WARNING_MESSAGE);
    }
  }

  /**
   * Solve the model.
   * 
   * @param femModel The FemModel
   * @param solution The Solution
   * @param femAssembler assembler
   */
  private void solver(FemModel femModel, Solution solution, FemAssembler femAssembler) {
    // String aux = frame.getMeshName();

    PersistenceAsXml pXml = new PersistenceAsXml();
    pXml.setModel(femModel);
    pXml.setSolution(solution);
    pXml.init();
    pXml.getModel().addObserver(pXml);
    pXml.setPath("Area de Trabalho");
    pXml.setFileName("model");
    // PersistenceAsXML.setPath(frame.getPath());
    // PersistenceAsXML.setFileName(aux);

    // PersistenceAsInsane.setPath(frame.getPath());
    // PersistenceAsInsane.setFileName(aux);
    // PersistenceAsInsane.setSimpleName(aux);

    final ShowConsoleWriter console = new ShowConsoleWriter(frame, pXml);
    // final SolverClassJOGL solver = new SolverClassJOGL(intFrame.getOwner(),
    // pXML, pInsane,
    // femModel);
    // final SolverClass solver = new SolverClass(intFrame.getOwner(), pXML,
    // pInsane);
    // final Solver solver = new Solver(pXML);
    final Thread t1 = new Thread(console);
    final InnerSolver s = new InnerSolver(pXml, intFrame);
    console.setCurrentThread(s);
    t1.start();
    s.start();
    Thread n = new Thread() {

      @Override
      public void run() {
        long startTime = System.currentTimeMillis();
        String str = "Start solve";
        console.getConsole().getTextArea().append(str + "\n\n");
        while (s.isAlive()) {
          try {
            sleep(100);
          } catch (InterruptedException e) {
            e.printStackTrace();
          }
        }
        long endTime = System.currentTimeMillis();
        double dif = (endTime - startTime) / 1000.0;
        console.getConsole().getTextArea().append("\nSolved in " + dif + " seconds.");
        console.getConsole().getTextArea().append("\nEnd solve");
        console.getConsole().getTextAreaScrollPane().getVerticalScrollBar()
            .setValue(console.getConsole().getTextAreaScrollPane().getVerticalScrollBar().getMaximum());
      }
    };
    n.start();

    int nError = 0;
    if (nError == 0) {
      // double loadFactor = 0;
      // int stepLabel = 0;
      // if (solution instanceof StaticEquilibriumPath) {
      // loadFactor = ((StaticEquilibriumPath)
      // solution).getStep().getLoadFactorTotal();
      // stepLabel = ((StaticEquilibriumPath) solution).getStep().getLabel();
      // } else {
      // loadFactor = 0;
      // stepLabel = 0;
      // }

      frame.getStatusBar().getPostBtn().setEnabled(true);

      String msg = bundle.getString("dlgProcessor_msg9");
      frame.getStatusBar().addText(msg);
      frame.setSolved(true);
      intFrame.setFemModel(null);
      // intFrame.updateMenuAndToolBarModel();
    }
  }

  @Override
  public void undo() {
  }

  @Override
  public void redo() {
  }

}