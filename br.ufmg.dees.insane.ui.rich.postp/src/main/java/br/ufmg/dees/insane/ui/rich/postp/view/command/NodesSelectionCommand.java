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

package br.ufmg.dees.insane.ui.rich.postp.view.command;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.SelectClearCommand;
import br.ufmg.dees.insane.commons.command.SelectCommand;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.ui.rich.postp.GeneralInternalInterfacePostp;
import br.ufmg.dees.insane.ui.rich.postp.view.PostpViewState;

import java.awt.Color;
import java.awt.Cursor;

/**
 * Command to select a node.
 * 
 * @author Samuel Penna, Roque Pitangueira
 * @since January 2004
 */
public class NodesSelectionCommand implements Command {

  private GeneralInternalInterfacePostp parent;
  private PostpViewState state;

  /**
   * The Constructor method for this class.
   * 
   * @param parent The parent interface.
   */
  public NodesSelectionCommand(GeneralInternalInterfacePostp parent) {
    this.parent = parent;
  }

  /**
   * The Constructor method for this class.
   */
  public NodesSelectionCommand() {

  }

  /** {@inheritDoc} */
  public void execute() {
    this.state = (PostpViewState) (((IView) this.parent.getView()).getViewState());
    this.state.getFaceVisualizable().setSelectable(false);
    this.state.getEdgeVisualizable().setSelectable(false);
    this.state.getVertexVisualizable().setSelectable(true);
    this.state.getDegenerationVisualizable().setSelectable(false);

    GeneralInternalInterfacePostp.getNodeSelectButton().setBackground(Color.CYAN);
    GeneralInternalInterfacePostp.getDegenerationSelectButton().setBackground(Color.LIGHT_GRAY);
    GeneralInternalInterfacePostp.getElementSelectButton().setBackground(Color.LIGHT_GRAY);
    ((IView) parent.getView()).getDrawingArea().setClickedCommand(new SelectCommand(parent));
    ((IView) parent.getView()).getDrawingArea().setRightClickedCommand(new SelectClearCommand(parent));
    ((IView) parent.getView()).getDrawingArea().setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
  }

  /** {@inheritDoc} */
  public void undo() {

  }

  /** {@inheritDoc} */
  public void redo() {

  }

  /**
   * The method return the getParent.
   * 
   * @return the parent
   */
  public GeneralInternalInterfacePostp getParent() {
    return parent;
  }

  /**
   * The method sets the InternalInterfacePostp.
   * 
   * @param parent the parent to set
   */
  public void setParent(GeneralInternalInterfacePostp parent) {
    this.parent = parent;
  }

  /**
   * The method return the getState.
   * 
   * @return the state
   */
  public PostpViewState getState() {
    return state;
  }

  /**
   * The method sets the PostpViewStateJOGL.
   * 
   * @param state the state to set
   */
  public void setState(PostpViewState state) {
    this.state = state;
  }

}
