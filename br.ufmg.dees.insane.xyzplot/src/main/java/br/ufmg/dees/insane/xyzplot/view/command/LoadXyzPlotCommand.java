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

package br.ufmg.dees.insane.xyzplot.view.command;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.xyzplot.view.InternalInterfaceXyzPlot;

/**
 * This class is an implementation of the interface Command.
 * 
 * @author Samuel Penna, Filipe Emanuel.
 * @since October 2012.
 * @see gui.command.Command.
 */
public class LoadXyzPlotCommand implements Command {

  private InsaneInterface parent;

  /**
   * Creates new LoadXYZPlotCommand.
   * 
   * @param parent The JFrame parent.
   */
  public LoadXyzPlotCommand(InsaneInterface parent) {
    this.parent = parent;
  }

  /**
   * Opens a new InternalInterfaceXYZPlotJOGL and close the previous active
   * frame.
   */
  public void execute() {

    InternalInterfaceXyzPlot xyPlotIntFrame = new InternalInterfaceXyzPlot();
    parent.addInternalFrame(xyPlotIntFrame);
    parent.getActiveInternalFrame().dispose();

  }

  /**
   * . {@inheritDoc}
   */
  public void undo() {
  }

  /**
   * . {@inheritDoc}
   */
  public void redo() {
  }

  /**
   * The method return the getParent.
   * 
   * @return the parent
   */
  public InsaneInterface getParent() {
    return parent;
  }

  /**
   * The method sets the InsaneInterface.
   * 
   * @param parent the parent to set
   */
  public void setParent(InsaneInterface parent) {
    this.parent = parent;
  }

}
