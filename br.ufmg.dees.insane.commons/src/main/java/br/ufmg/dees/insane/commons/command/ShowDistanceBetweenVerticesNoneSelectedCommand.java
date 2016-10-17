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

import br.ufmg.dees.insane.commons.view.InternalInterface;

import java.util.ResourceBundle;

import javax.swing.JOptionPane;

/**
 * A command to rotate objects.
 * 
 * @author Vilela, Carlos Henrique Belem
 * @since 06 mar 2009
 */
public class ShowDistanceBetweenVerticesNoneSelectedCommand implements Command {

  private InternalInterface intFrame;
  private ResourceBundle bundle;

  /**
   * Default constructor.
   * 
   * @param parent The InternalInterfaceGeo
   */
  public ShowDistanceBetweenVerticesNoneSelectedCommand(InternalInterface parent) {
    this.intFrame = parent;
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.DrawingAreaJOGL",
        intFrame.getOwner().getLocale());
  }

  /**
   * The execute method.
   */
  public void execute() {
    JOptionPane.showMessageDialog(intFrame, bundle.getString("cmdSDMsg1"), "Info", 1);
  }

  /**
   * The execute2 method.
   */
  public void execute2() {
    JOptionPane.showMessageDialog(intFrame, bundle.getString("cmdSDMsg4"), "Info", 1);
  }

  /** The undo method. */
  public void undo() {

  }

  /** The redo method. */
  public void redo() {

  }

}
