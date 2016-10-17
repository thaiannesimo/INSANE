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

package br.ufmg.dees.insane.ui.rich.full;

import br.ufmg.dees.insane.commons.InsaneConstants;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InsaneInternalInterface;
import br.ufmg.dees.insane.solution.BemSteadyState;
import br.ufmg.dees.insane.solution.DynamicEquilibriumPath;
import br.ufmg.dees.insane.solution.GlobalLocal;
import br.ufmg.dees.insane.solution.ModalVibration;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.solution.SteadyState;
import br.ufmg.dees.insane.ui.rich.attributes.InternalInterfaceAttributes;
import br.ufmg.dees.insane.ui.rich.postp.view.dialog.LoadXMLFileDialog;

import java.io.File;
import java.text.DecimalFormat;

/**
 * This command load the post-processor module.
 * 
 * @author Samuel Penna & Pitangueira, Roque
 * @since 08/02/2008
 */

public class PostProcessorCommand implements Command {

  private InsaneInterface frame;
  private DecimalFormat fmt = new DecimalFormat();

  /**
   * This constructor receives frame.
   * 
   * @param owner The owner InsaneInterface
   */
  public PostProcessorCommand(InsaneInterface owner) {
    this.frame = owner;
    fmt.applyPattern("00");
  }

  /**
   * Makes the model.
   */
  public void execute() {
    frame.getStatusBar().setModuleButtons(InsaneConstants.MODULE_POSTPROCESSOR);

    Solution solution = ((InternalInterfaceAttributes) frame.getActiveInternalFrame()).getSolution();

    String path = ((InsaneInternalInterface) frame.getActiveInternalFrame()).getPath();
    String modelName = ((InsaneInternalInterface) frame.getActiveInternalFrame()).getModelName();
    int q = ((InternalInterfaceAttributes) frame.getActiveFrame()).getCurrentProcessing();

    String m = "";
    if (modelName.contains(".")) {
      m = modelName.substring(0, modelName.indexOf("."));
    } else {
      m = modelName;
    }

    m += "-Processing-" + String.valueOf(fmt.format(q));

    path += File.separator + "Processing-" + fmt.format(q) + File.separator + "RESULTS";

    if (solution instanceof StaticEquilibriumPath) {
      m = m + "-STEP-000";
    }
    if (solution instanceof DynamicEquilibriumPath) {
      m = m + "-STEP-000";
    }
    if (solution instanceof SteadyState || solution instanceof BemSteadyState) {
      m = m + "-LOAD_COMBINATION-001";
    }
    if (solution instanceof ModalVibration) {
      m = m + "-MODE-001";
    }
    if (solution instanceof GlobalLocal) {
      m = m + "-LOAD_COMBINATION-001";
    }

    LoadXMLFileDialog dlg = new LoadXMLFileDialog(this.frame, path, m);

    if (solution instanceof StaticEquilibriumPath) {
      dlg.stepsApprovedPerform();
    }
    if (solution instanceof DynamicEquilibriumPath) {
      dlg.stepsApprovedPerform();
    }
    if (solution instanceof SteadyState || solution instanceof BemSteadyState) {
      dlg.loadCombinationApprovedPerform();
    }
    if (solution instanceof ModalVibration) {
      dlg.modesApprovedPerform();
    }
    if (solution instanceof GlobalLocal) {
      dlg.loadCombinationApprovedPerform();
    }

  }

  /** {@inheritDoc} */
  public void undo() {
  }

  /** {@inheritDoc} */
  public void redo() {
  }

}
