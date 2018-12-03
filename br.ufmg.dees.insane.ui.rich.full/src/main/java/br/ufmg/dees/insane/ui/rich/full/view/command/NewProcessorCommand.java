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

import br.ufmg.dees.insane.assembler.FemAssembler;
import br.ufmg.dees.insane.commons.InsaneConstants;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.persistence.PersistenceAsXml;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.ui.rich.attributes.InternalInterfaceAttributes;
import br.ufmg.dees.insane.ui.rich.attributes.view.command.BuildFemModelCommand;
import br.ufmg.dees.insane.ui.rich.full.InnerSolver;
import br.ufmg.dees.insane.ui.rich.full.view.dialog.NewProcessorDialog;
import br.ufmg.dees.insane.ui.rich.solution.view.ShowConsoleWriter;

import java.io.File;
import java.text.DecimalFormat;
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

/**
 * This command calls a dialog to set processor parameters.
 * 
 * @author Samuel Penna, Pitangueira, Roque & Cordeiro, Debora
 * @since 29/07/2010
 */
public class NewProcessorCommand implements Command {

  private InternalInterfaceAttributes intFrame;
  private final InsaneInterface frame;
  private ResourceBundle bundle;
  private static int q = 0;
  private DecimalFormat fmt = new DecimalFormat();
  private File newdirPath;

  /**
   * This constructor receives frame.
   * 
   * @param owner The owner InsaneInterface
   */
  public NewProcessorCommand(InsaneInterface owner) {
    this.frame = owner;
    fmt.applyPattern("00");
  }

  @Override
  public void execute() {
    this.intFrame = (InternalInterfaceAttributes) this.frame.getActiveInternalFrame();
    this.bundle = ResourceBundle.getBundle("UiRichPrep", frame.getLocale());

    String msg = intFrame.getCombinable()
        .verifyDataConsistency(((IView) intFrame.getView()).getController().getModel());

    if (msg.equals("")) {
      BuildFemModelCommand cmd = new BuildFemModelCommand(intFrame);
      cmd.execute();

      NewProcessorDialog dlg = new NewProcessorDialog(intFrame);

      if (dlg.isOk()) {
        q++;
        this.intFrame.setCurrentProcessing(q);
        newdirPath = new File(this.intFrame.getPath() + File.separator + "Processing-" + fmt.format(q));
        if (newdirPath.mkdir()) {
          //does nothing
        }

        frame.getStatusBar().setModuleButtons(InsaneConstants.MODULE_PROCESSOR);

        Model femModel = intFrame.getFemModel();
        Solution solution = intFrame.getSolution();

        PersistenceAsXml persistence = new PersistenceAsXml();
        persistence.setModel(femModel);
        persistence.setSolution(solution);
        persistence.init();
        String path = newdirPath.getAbsolutePath();
        String modelName = this.intFrame.getModelName() + "-Processing-" + String.valueOf(fmt.format(q));
        persistence.setPath(path);
        path += File.separator + modelName + ".xml";
        persistence.fillFileFromModelInputData();
        persistence.serializeTreeIntoXmlDocument(path);

        this.solver((FemModel) femModel, solution, (FemAssembler) solution.getAssembler());
      }
    } else {
      JOptionPane.showMessageDialog(intFrame, bundle.getString("cmdVerifyDataProblem") + "\n\n" + msg,
          bundle.getString("warning"), JOptionPane.ERROR_MESSAGE);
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

    PersistenceAsXml pXml = new PersistenceAsXml();
    pXml.setModel(femModel);
    pXml.setSolution(solution);
    String path = newdirPath.getAbsolutePath();
    String modelName = this.intFrame.getModelName();
    pXml.setPath(path);
    String m = "";
    if (modelName.contains(".")) {
      m = modelName.substring(0, modelName.indexOf("."));
    } else {
      m = modelName;
    }

    m += "-Processing-" + String.valueOf(fmt.format(q));

    pXml.setFileName(m);

    final ShowConsoleWriter console = new ShowConsoleWriter(frame, pXml);
    final Thread t1 = new Thread(console);
    final InnerSolver s = new InnerSolver(pXml, intFrame);
    console.setCurrentThread(s);
    t1.start();
    s.start();
    Thread n = new Thread() {

      @Override
      public void run() {
        long startTime = System.currentTimeMillis();
        String str = "Start solve.";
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
        console.getConsole().getTextArea().append("\nEnd solve.");
        console.getConsole().getTextAreaScrollPane().getVerticalScrollBar()
            .setValue(console.getConsole().getTextAreaScrollPane().getVerticalScrollBar().getMaximum());
      }
    };
    n.start();

    int nError = 0;
    if (nError == 0) {
      frame.getStatusBar().getPostBtn().setEnabled(true);

      String msg = bundle.getString("dlgProcessor_msg9");
      frame.getStatusBar().addText(msg);
      frame.setSolved(true);
      intFrame.setFemModel(null);
    }
  }

  @Override
  public void undo() {
  }

  @Override
  public void redo() {
  }

}