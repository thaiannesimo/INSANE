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

package br.ufmg.dees.insane.commons.command;

import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InsaneInternalInterface;
import br.ufmg.dees.insane.commons.view.Interface;
import br.ufmg.dees.insane.commons.view.InternalInterface;

import java.beans.PropertyVetoException;

import javax.swing.JInternalFrame;

/**
 * @author Vilela, Carlos Henrique Belem & Fonseca, Flavio & Pitangueira, Roque
 *         & Penna, Samuel.
 * @since 2009
 */

public class TileViewCommand implements Command {

  private final JInternalFrame intFrame;

  /**
   * Creates new TileViewCommand.
   * 
   * @param parent The parent JInternalFrame
   */
  public TileViewCommand(JInternalFrame parent) {
    this.intFrame = parent;
  }

  /**
   * Closes the model and exits the system.
   */

  public void execute() {

    if (intFrame != null) {

      Interface frame = ((InsaneInternalInterface) intFrame).getOwner();
      InternalInterface[] intFrames = frame.getVisibleInternalInterfaces();

      for (int i = 0; i < intFrames.length; i++) {
        try {
          intFrames[i].setIcon(false);
        } catch (PropertyVetoException e) {
          e.printStackTrace();
        }
      }

      int w, h;

      w = frame.getWidth() - (frame.getToolPaneW().getWidth() + frame.getToolPaneE().getWidth() + 5);
      h = (frame.getHeight() - (frame.getJMenuBar().getHeight() + frame.getToolPaneN().getHeight() + 95)) / 2;

      if (intFrames.length == 2) {
        intFrames[0].reshape(0, 0, w / 2, 2 * h);
        intFrames[1].reshape(0 + w / 2, 0, w / 2, 2 * h);
      } else if (intFrames.length == 3) {
        intFrames[0].reshape(0, 0, w / 2, h);
        intFrames[1].reshape(0 + w / 2, 0, w / 2, 2 * h);
        intFrames[2].reshape(0, 0 + h, w / 2, h);
      } else if (intFrames.length == 4) {
        intFrames[0].reshape(0, 0, w / 2, h);
        intFrames[1].reshape(0 + w / 2, 0, w / 2, h);
        intFrames[2].reshape(0, 0 + h, w / 2, h);
        intFrames[3].reshape(0 + w / 2, 0 + h, w / 2, h);
      } else if (intFrames.length == 5) {
        intFrames[0].reshape(0, 0, w / 3, 2 * h);
        intFrames[1].reshape(0 + w / 3, 0, w / 3, h);
        intFrames[2].reshape(0 + 2 * w / 3, 0, w / 3, h);
        intFrames[3].reshape(0 + w / 3, 0 + h, w / 3, h);
        intFrames[4].reshape(0 + 2 * w / 3, 0 + h, w / 3, h);
      } else if (intFrames.length == 6) {
        intFrames[0].reshape(0, 0, w / 3, h);
        intFrames[1].reshape(0 + w / 3, 0, w / 3, h);
        intFrames[2].reshape(0 + 2 * w / 3, 0, w / 3, h);
        intFrames[3].reshape(0, 0 + h, w / 3, h);
        intFrames[4].reshape(0 + w / 3, 0 + h, w / 3, h);
        intFrames[5].reshape(0 + 2 * w / 3, 0 + h, w / 3, h);
      }
      ((InsaneInterface) ((InsaneInternalInterface) intFrame).getOwner()).repaint();
    }

  }

  /**
   * Impossible to undo - Not implemented.
   */
  public void undo() {
  }

  /**
   * Impossible to redo - Not implemented.
   */
  public void redo() {
  }

}
