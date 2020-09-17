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

import java.awt.Toolkit;

import javax.swing.JOptionPane;

/**
 * This class is an implementation of Command interface.
 * 
 * @author Samuel Penna, Roque Pitangueira, Debora Cordeiro
 */
public class PreviewSelectionBoxCommand implements Command {

  private final InternalInterface parent;
  private IPoint3d init;
  private IPoint3d[] shape;

  /**
   * Creates new PreviewZoomCommand and gets the DrawingArea from parent.
   * 
   * @param parent The parent JFrame
   */
  public PreviewSelectionBoxCommand(InternalInterface parent) {
    this.parent = parent;
  }

  @Override
  public void execute() {
    try {
      IPoint3d fin = ((IView) parent.getView()).getDrawingArea().getWorldPoint();

      IPoint3d p1 = init;
      // if Z is locked, get its value;
      if (((IView) parent.getView()).getViewState().isZLocked()) {
        p1.setZ((((IView) parent.getView()).getViewState().getZ()));
      }

      IPoint3d p2 = new IPoint3d(fin.getX(), init.getY(), init.getZ());
      // if Z is locked, get its value;
      if (((IView) parent.getView()).getViewState().isZLocked()) {
        p2.setZ((((IView) parent.getView()).getViewState().getZ()));
      }

      IPoint3d p3 = new IPoint3d(fin);
      // if Z is locked, get its value;
      if (((IView) parent.getView()).getViewState().isZLocked()) {
        p3.setZ((((IView) parent.getView()).getViewState().getZ()));
      }

      IPoint3d p4 = new IPoint3d(init.getX(), fin.getY(), fin.getZ());
      // if Z is locked, get its value;
      if (((IView) parent.getView()).getViewState().isZLocked()) {
        p4.setZ((((IView) parent.getView()).getViewState().getZ()));
      }

      shape = new IPoint3d[4];
      shape[0] = p1;
      shape[1] = p2;
      shape[2] = p3;
      shape[3] = p4;
      ((IView) parent.getView()).getDrawingArea().setBox(shape);
    } catch (NullPointerException e) {
      Toolkit.getDefaultToolkit().beep();
      System.out.print(e.toString());
      JOptionPane.showMessageDialog(parent, e.toString(), "ERROR Message", JOptionPane.ERROR_MESSAGE);
    }
  }

  /**
   * Sets the initial point to the preview line.
   * 
   * @param po The desired point
   * @see java.awt.Point
   */
  public void setInitialPoint(IPoint3d po) {
    init = po;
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
   * Returns the shape.
   * @return the shape
   */
  public IPoint3d[] getShape() {
    return shape;
  }

}