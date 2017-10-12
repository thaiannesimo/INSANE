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
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.ui.rich.crosssection.InternalInterfaceCrossSection;
import br.ufmg.dees.insane.ui.rich.crosssection.controller.CrossSectionController;

/**
 * FitLimits Command.
 * @author Débora Cordeiro
 *
 */
public class FitLimitsCommand implements Command {

  private InternalInterfaceCrossSection intFrame;

  /**
   * The constructor.
   * 
   * @param intFrame the intFrame the InternalInterfaceCrossSection
   */
  public FitLimitsCommand(InternalInterfaceCrossSection intFrame) {
    this.intFrame = intFrame;
  }

  /**
   * Calls the constroler's fit method.
   */
  public void execute() {

    ((CrossSectionController) ((IView) intFrame.getView()).getController()).fit();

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
