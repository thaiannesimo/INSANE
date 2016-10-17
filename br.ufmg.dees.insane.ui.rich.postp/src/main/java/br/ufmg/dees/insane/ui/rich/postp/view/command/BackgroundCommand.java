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
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.ui.rich.postp.GeneralInternalInterfacePostp;
import br.ufmg.dees.insane.ui.rich.postp.view.PostpViewState;

import java.awt.Color;

/**
 * Show the global axis of the current model.
 * 
 * @author Samuel Penna, Roque Pitangueira
 * @see br.ufmg.dees.insane.commons.command.Command
 * @since December 2006.
 */
public class BackgroundCommand implements Command {

  private GeneralInternalInterfacePostp intFrame;

  /**
   * @see gui.command.Command#execute()
   * @param parent The JFrame parent.
   */
  public BackgroundCommand(GeneralInternalInterfacePostp parent) {
    this.intFrame = parent;
  }

  /** {@inheritDoc} */

  public void execute() {
    PostpViewState state = ((PostpViewState) ((IView) this.intFrame.getView()).getViewState());
    if (!state.isBackgroundDefault()) {
      state.setBackgroundDefault(true);
      GeneralInternalInterfacePostp.getItemBackgroundDefault().setSelected(true);
      GeneralInternalInterfacePostp.getItemBackground().setSelected(false);

      for (int i = 0; i < this.intFrame.getOwner().getDesktop().getAllFrames().length; i++) {
        if (this.intFrame.getOwner().getDesktop().getAllFrames()[i] instanceof GeneralInternalInterfacePostp) {
          PostpViewState currentState = ((PostpViewState) ((IView) ((GeneralInternalInterfacePostp) this.intFrame
              .getOwner().getDesktop().getAllFrames()[i]).getView()).getViewState());

          currentState.getEdgeVisualizable().setColor(Color.WHITE);
          currentState.getEdgeVisualizable().setLabelColor(Color.WHITE);

          currentState.getVertexVisualizable().setColor(Color.WHITE);
          currentState.getVertexVisualizable().setLabelColor(Color.WHITE);

          currentState.getCrackPathVisualizable().setColor(Color.BLACK);
          currentState.getCrackPathVisualizable().setLabelColor(Color.BLACK);

          currentState.setBgcolor(Color.BLACK);
        }
        ((IView) ((GeneralInternalInterfacePostp) this.intFrame.getOwner().getDesktop().getAllFrames()[i]).getView())
            .getViewState().setLimitsHasChanged(true);
        ((IView) ((GeneralInternalInterfacePostp) this.intFrame.getOwner().getDesktop().getAllFrames()[i]).getView())
            .getDrawingArea().recompose();
        ((IView) ((GeneralInternalInterfacePostp) this.intFrame.getOwner().getDesktop().getAllFrames()[i]).getView())
            .getDrawingArea().display();
      }

    } else {
      state.setBackgroundDefault(false);
      GeneralInternalInterfacePostp.getItemBackgroundDefault().setSelected(false);
      GeneralInternalInterfacePostp.getItemBackground().setSelected(true);

      for (int i = 0; i < this.intFrame.getOwner().getDesktop().getAllFrames().length; i++) {
        if (this.intFrame.getOwner().getDesktop().getAllFrames()[i] instanceof GeneralInternalInterfacePostp) {
          PostpViewState currentState = ((PostpViewState) ((IView) ((GeneralInternalInterfacePostp) this.intFrame
              .getOwner().getDesktop().getAllFrames()[i]).getView()).getViewState());

          currentState.getEdgeVisualizable().setColor(Color.BLACK);
          currentState.getEdgeVisualizable().setLabelColor(Color.BLACK);

          currentState.getVertexVisualizable().setColor(Color.BLACK);
          currentState.getVertexVisualizable().setLabelColor(Color.BLACK);

          currentState.getCrackPathVisualizable().setColor(Color.WHITE);
          currentState.getCrackPathVisualizable().setLabelColor(Color.WHITE);

          currentState.setBgcolor(Color.WHITE);
        }
        ((IView) ((GeneralInternalInterfacePostp) this.intFrame.getOwner().getDesktop().getAllFrames()[i]).getView())
            .getViewState().setLimitsHasChanged(true);
        ((IView) ((GeneralInternalInterfacePostp) this.intFrame.getOwner().getDesktop().getAllFrames()[i]).getView())
            .getDrawingArea().recompose();
        ((IView) ((GeneralInternalInterfacePostp) this.intFrame.getOwner().getDesktop().getAllFrames()[i]).getView())
            .getDrawingArea().display();
      }
    }
  }

  /** {@inheritDoc} */

  public void undo() {

  }

  /** {@inheritDoc} */

  public void redo() {

  }

  /**
   * The method return the getIntFrame.
   * 
   * @return the intFrame
   */
  public GeneralInternalInterfacePostp getIntFrame() {
    return intFrame;
  }

  /**
   * The method sets the InternalInterfacePostp.
   * 
   * @param intFrame the intFrame to set
   */
  public void setIntFrame(GeneralInternalInterfacePostp intFrame) {
    this.intFrame = intFrame;
  }

}
