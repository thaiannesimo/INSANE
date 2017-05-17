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
import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ArrayList;
import java.util.ResourceBundle;

/**
 * This class is a implementation of the interface Command.
 * 
 * @author Debora Cordeiro, Samuel Penna, Roque Pitangueira
 * @see br.ufmg.dees.insane.commons.command.Commad
 */
public class SetZoomCommand implements Command {

  private InternalInterface intFrame;
  private int click = 0;
  private IPoint3d po;

  /**
   * The constructor.
   * 
   * @param parent the InternalInterfaceCrossSection
   */
  public SetZoomCommand(InternalInterface parent) {
    this.intFrame = parent;
  }

  @Override
  public void execute() {
    ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.Commons",
        intFrame.getOwner().getLocale());
    IPoint3d point = new IPoint3d(((IView) intFrame.getView()).getDrawingArea().getZoomCoord());
    click++;

    if (click % 2 != 0) {
      po = point;
      PreviewZoomCommand pz = new PreviewZoomCommand(intFrame);
      pz.setInitialPoint(po);
      ((IView) intFrame.getView()).getDrawingArea().setMovedCommand(pz);
      ((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdZoomWindow_msg2"));
    } else {

      IPoint3d fin = ((IView) intFrame.getView()).getDrawingArea().getZoomCoord();
      ArrayList<Vertex> vList = new ArrayList<Vertex>();

      Vertex p1 = new Vertex("", po);
      Vertex p2 = new Vertex("", new IPoint3d(fin.getX(), po.getY(), 0.0));
      Vertex p3 = new Vertex("", new IPoint3d(fin));
      Vertex p4 = new Vertex("", new IPoint3d(po.getX(), fin.getY(), 0.0));

      vList.add(p1);
      vList.add(p2);
      vList.add(p3);
      vList.add(p4);

      ((IView) intFrame.getView()).getViewState().setBasePoint(ComputationalGeometry.barycentre(vList));

      double width = Math.abs(point.getX() - po.getX());
      double heigth = Math.abs(point.getY() - po.getY());
      
      ((IView) intFrame.getView()).getViewState().setLimits(width, heigth,
          ((IView) intFrame.getView()).getViewState().getLimits()[5]);
      ((IView) intFrame.getView()).getDrawingArea().setLimits(width, heigth,
          ((IView) intFrame.getView()).getViewState().getLimits()[5]);

      ((IView) intFrame.getView()).getViewState().setLimitsHasChanged(true);

      double movX = -(point.getX() - po.getX());
      double movY = -(point.getY() - po.getY());
      double movZ = 0.0;

      ((IView) intFrame.getView()).getViewState().setMovX(movX);
      ((IView) intFrame.getView()).getViewState().setMovY(movY);
      ((IView) intFrame.getView()).getViewState().setMovZ(movZ);

      ((IView) intFrame.getView()).getViewState().setTranslating(true);

      ((IView) intFrame.getView()).getDrawingArea().removeAllCommands();
      ((IView) intFrame.getView()).getDrawingArea().setClickedCommand(new SetZoomCommand(intFrame));
      ((IView) intFrame.getView()).getDrawingArea().setRightClickedCommand(new SelectCommand(intFrame));
      ((IView) intFrame.getView()).getDrawingArea().setCursor();

      ((IView) intFrame.getView()).getDrawingArea().setMovedCommand(null);
      ((IView) intFrame.getView()).getDrawingArea().setShape(null);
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

}
