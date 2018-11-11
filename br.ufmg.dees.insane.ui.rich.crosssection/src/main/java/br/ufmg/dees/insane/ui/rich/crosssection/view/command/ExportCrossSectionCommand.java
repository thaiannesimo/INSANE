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

package br.ufmg.dees.insane.ui.rich.crosssection.view.command;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.ui.rich.crosssection.InternalInterfaceDiscreteCrossSection;

import javax.swing.JInternalFrame;

/**
 * ExportCrossSection Command.
 * @author Débora Cordeiro
 */
public class ExportCrossSectionCommand implements Command {

  private InternalInterfaceDiscreteCrossSection intFrame;

  /**
   * The constructor.   * 
   * @param intFrame the intFrame the InternalInterfaceDiscreteCrossSection
   */
  public ExportCrossSectionCommand(InternalInterfaceDiscreteCrossSection intFrame) {
    this.intFrame = intFrame;
  }

  @Override
  public void execute() {

    intFrame.getModelCrossSection().getDiscreteDataStructure();
    intFrame.getCombinable().addDegeneration(intFrame.getModelName(), "CrossSection",
        intFrame.getModelCrossSection().getTranslatedDataStructure());

    try {
      JInternalFrame auxFrame = ((InsaneInterface) intFrame.getOwner()).getInternalFrame("InternalInterfaceAttributes");
      auxFrame.toFront();
    } catch (Exception e) {
      //does nothing
    }

  }

  @Override
  public void redo() {
    // TODO Auto-generated method stub

  }

  @Override
  public void undo() {
    // TODO Auto-generated method stub

  }

}