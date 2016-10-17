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
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ResourceBundle;

import javax.swing.JInternalFrame;

/**
 * This class is a implementation of the interface Command. This command set the
 * first limits initialized as the current one.
 * 
 * @author Samuel Penna, Roque Pitangueira, Debora Cordeiro
 * @see br.ufmg.dees.insane.commons.command.Commad
 */
public class ZoomAllCommand implements Command {

  private InternalInterface intFrame;

  /**
   * Creates new ZoomAllCommand.
   * 
   * @param parent The parent JInternalFrame
   */
  public ZoomAllCommand(JInternalFrame parent) {
    this.intFrame = (InternalInterface) parent;
  }

  /** Creates new ZoomAllCommand. */
  public ZoomAllCommand() {
  }

  /** {@inheritDoc} */
  public void execute() {
    ((IView) intFrame.getView()).getViewState().setTranslationX(0.0);
    ((IView) intFrame.getView()).getViewState().setTranslationY(0.0);
    ((IView) intFrame.getView()).getViewState().setTranslationZ(0.0);

    ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.Commons",
        intFrame.getOwner().getLocale());
    ((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdZoomAll"));

    ((IView) intFrame.getView()).getViewState().setLimits(
        ((IView) intFrame.getView()).getViewState().getFirstLimits()[3],
        ((IView) intFrame.getView()).getViewState().getFirstLimits()[4],
        ((IView) intFrame.getView()).getViewState().getFirstLimits()[5]);
    ((IView) intFrame.getView()).getViewState().setLimitsHasChanged(true);
    ((IView) intFrame.getView()).getViewState()
        .setBasePoint(new Vertex("",
            new IPoint3d(((IView) intFrame.getView()).getViewState().getFirstLimits()[0],
                ((IView) intFrame.getView()).getViewState().getFirstLimits()[1],
                ((IView) intFrame.getView()).getViewState().getFirstLimits()[2])));
    ((IView) intFrame.getView()).getDrawingArea().display();
  }

  /** {@inheritDoc} */
  public void redo() {
  }

  /** {@inheritDoc} */
  public void undo() {
  }

  /**
   * Gets the parent InternalInterface of the command.
   * 
   * @return return the parent InternalInterface of the command
   */
  public InternalInterface getParent() {
    return intFrame;
  }

  /**
   * Sets the parent InternalInterface of the command.
   * 
   * @param parent The parent InternalInterface to be set
   */
  public void setParent(InternalInterface parent) {
    this.intFrame = parent;
  }

}
