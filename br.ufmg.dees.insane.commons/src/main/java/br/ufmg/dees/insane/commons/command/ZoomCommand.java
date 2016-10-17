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

import java.awt.Image;
import java.awt.Point;
import java.awt.Toolkit;
import java.util.ResourceBundle;

import javax.swing.JInternalFrame;

/**
 * This class is a implementation of the interface Command.
 * 
 * @author Samuel Penna, Roque Pitangueira, Debora Cordeiro
 * @see br.ufmg.dees.insane.commons.command.Commad
 */
public class ZoomCommand implements Command {

  private InternalInterface intFrame;

  /**
   * Creates new ZoomCommand.
   * 
   * @param parent The parent JInternalFrame
   */
  public ZoomCommand(JInternalFrame parent) {
    this.intFrame = (InternalInterface) parent;
  }

  /** Constructor method. */
  public ZoomCommand() {

  }

  /** {@inheritDoc} */
  public void execute() {
    ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.Commons",
        intFrame.getOwner().getLocale());
    ((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdZoomWindow_msg1"));

    ((IView) intFrame.getView()).getDrawingArea().setClickedCommand(new SetZoomCommand(intFrame));
    ((IView) intFrame.getView()).getDrawingArea().setRightClickedCommand(new LastZoomCommand(intFrame));
    Image img = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Zoom24.gif"));
    try {
      ((IView) intFrame.getView()).getDrawingArea()
          .setCursor(Toolkit.getDefaultToolkit().createCustomCursor(img, new Point(0, 0), new String()));
    } catch (IndexOutOfBoundsException obe) {
      System.out.println(obe.toString());
    }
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
