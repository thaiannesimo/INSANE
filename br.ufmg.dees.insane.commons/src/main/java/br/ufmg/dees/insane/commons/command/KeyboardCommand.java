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
import br.ufmg.dees.insane.commons.view.InternalInterface;

import java.util.ResourceBundle;

/**
 * @author Vilela, Carlos Henrique Belem, Penna, Samuel & Pitangueira, Roque &
 *         Fonseca, Flavio
 * @since november 2008
 */
public class KeyboardCommand implements Command {

  private InternalInterface intFrame;
  private InsaneInterface parent;

  /**
   * Creates new KeyboardCommand.
   * 
   * @param parent The parent InternalInterface
   */
  public KeyboardCommand(InsaneInterface parent) {
    this.parent = parent;
  }

  /** {@inheritDoc} */
  public void execute() {

    ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.ui.rich.full.langpack.UiRichFull",
        parent.getLocale());
    intFrame = parent.getActiveInternalFrame();

    if (intFrame != null) {
      if (intFrame.isKeyboardOn()) {
        intFrame.setKeyboardState(false);
        parent.addOutputText(bundle.getString("cmKeyboard1"));
      } else {
        intFrame.setKeyboardState(true);
        parent.addOutputText(bundle.getString("cmKeyboard2"));
      }
      parent.getStatusBar().setStateButtons();
    }
  }

  /** {@inheritDoc} */
  public void undo() {
  }

  /** {@inheritDoc} */
  public void redo() {
  }

}
