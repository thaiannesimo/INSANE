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

import java.io.File;

import javax.swing.JFileChooser;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.dialogs.DrawBuiltUpFrameDialog;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.parser.combinations.Combinable;
import br.ufmg.dees.insane.ui.rich.attributes.GeneralInternalInterfaceAttributes;

/**
 * PlaneFrameCommand class.
 * @author Samuel Silva Penna
 */
public class PlaneFrameCommand implements Command {

  private InsaneInterface frame;

  /**
   * Constructor.
   * @param parent the parent insane interface
   */
  public PlaneFrameCommand(InsaneInterface parent) {
    this.frame = parent;
  }

  @Override
  public void execute() {
    JFileChooser fileChooser = new JFileChooser();
    fileChooser.setSelectedFile(new File("Model"));
    fileChooser.showDialog(frame, null);

    String modelName = fileChooser.getSelectedFile().getName();
    String path = fileChooser.getSelectedFile().getParent();

    GeneralInternalInterfaceAttributes intFrame = new GeneralInternalInterfaceAttributes();
    intFrame.setPath(path);
    intFrame.setModelName(modelName);
    intFrame.setOwner(frame);
    Combinable comb = Combinable.getInstance("Framed Static Linear Analysis");
    comb.setAnalysisModel("PlaneFrame");
    intFrame.setCombinable(comb);
    DrawBuiltUpFrameDialog dlg = new DrawBuiltUpFrameDialog(intFrame, false);
    dlg.setVisible(true);
  }

  /**
   * Impossible to undo - not implemented.
   */
  public void undo() {

  }

  /**
   * Impossible to redo - not implemented.
   */
  public void redo() {
  }

}