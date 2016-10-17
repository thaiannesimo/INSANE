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
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.awt.Point;

/**
 * Command which prepares the Interface to receive data to add lines.
 * 
 * @author Samuel Penna, Roque Pitangueira
 * @since november 2006
 * @version 15/05/2007
 */
public class MoveMouseCommand implements Command {

  private final InternalInterface intFrame;
  private double iniX;
  private double iniY;
  private boolean first = true;

  /**
   * Cancel all commands and sets the cursor to the selection mode.
   * 
   * @param parent The parent InternalInterface
   */
  public MoveMouseCommand(InternalInterface parent) {
    this.intFrame = (InternalInterface) parent;
  }

  /** {@inheritDoc} */
  public void execute() {
    ((IView) this.intFrame.getView()).getViewState().setInAction(true);
    IPoint3d p = new IPoint3d();
    double th = p.getX();
    double tv = p.getY();

    if (first) {

      IPoint3d pIni = new IPoint3d(((IView) intFrame.getView()).getDrawingArea()
          .getWorldUnity(new Point(((IView) intFrame.getView()).getDrawingArea().getPCX(),
              ((IView) intFrame.getView()).getDrawingArea().getPCY())));

      iniX = pIni.getX();
      iniY = pIni.getY();

      p = new IPoint3d(((IView) intFrame.getView()).getDrawingArea()
          .getWorldUnity(new Point(((IView) intFrame.getView()).getDrawingArea().getDCX(),
              ((IView) intFrame.getView()).getDrawingArea().getDCY())));

      th = p.getX();
      tv = p.getY();

      p = new IPoint3d(((IView) intFrame.getView()).getDrawingArea()
          .getWorldUnity(new Point(((IView) intFrame.getView()).getDrawingArea().getDCX(),
              ((IView) intFrame.getView()).getDrawingArea().getDCY())));

      iniX = p.getX();
      iniY = p.getY();

      ((IView) intFrame.getView()).getViewState().setTranslating(true);
      first = false;
    } else {
      p = new IPoint3d(((IView) intFrame.getView()).getDrawingArea()
          .getWorldUnity(new Point(((IView) intFrame.getView()).getDrawingArea().getDCX(),
              ((IView) intFrame.getView()).getDrawingArea().getDCY())));

      th = p.getX();
      tv = p.getY();

      double movX = -iniX + th + ((IView) intFrame.getView()).getViewState().getTranslationX();
      double movY = -iniY + tv + ((IView) intFrame.getView()).getViewState().getTranslationY();
      // Using limits and reseting zoom
      ((IView) intFrame.getView()).getViewState().setTranslationX(movX);
      ((IView) intFrame.getView()).getViewState().setTranslationY(movY);

      p = new IPoint3d(((IView) intFrame.getView()).getDrawingArea()
          .getWorldUnity(new Point(((IView) intFrame.getView()).getDrawingArea().getDCX(),
              ((IView) intFrame.getView()).getDrawingArea().getDCY())));
      iniX = p.getX();
      iniY = p.getY();

      ((IView) intFrame.getView()).getViewState().setTranslating(false);
    }

    ((IView) intFrame.getView()).getDrawingArea().display();
  }

  /**
   * Impossible to redo - Not implemented.
   */
  public void redo() {
  }

  /**
   * Impossible to undo - Not implemented.
   */
  public void undo() {
  }

}
