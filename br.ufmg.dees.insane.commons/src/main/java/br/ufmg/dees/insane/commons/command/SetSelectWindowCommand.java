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
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.awt.Image;
import java.awt.Point;
import java.awt.Toolkit;
import java.awt.geom.GeneralPath;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.ResourceBundle;

/**
 * This class is a implementation of the interface Command.
 * 
 * @author Debora Cordeiro, Samuel Penna, Carlos Belem
 * @see br.ufmg.dees.insane.commons.command.Commad
 */
public class SetSelectWindowCommand implements Command {

  private InternalInterface parent;
  private int click = 0;
  private IPoint3d po;

  /**
   * The constructor.
   * 
   * @param parent the InternalInterfaceCrossSection
   */
  public SetSelectWindowCommand(InternalInterface parent) {
    this.parent = parent;
  }

  /**
   * 
   */
  public void execute() {
    click++;

    ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.Commons",
        parent.getOwner().getLocale());
    IPoint3d point = ((IView) parent.getView()).getDrawingArea().getWorldPoint();
    IPoint3d[] shp = new IPoint3d[4];
    if (click % 2 != 0) {
      po = point;
      PreviewSelectionBoxCommand pz = new PreviewSelectionBoxCommand(parent);
      pz.setInitialPoint(po);
      ((IView) parent.getView()).getDrawingArea().setMovedCommand(pz);

      ((InsaneInterface) parent.getOwner()).getStatusBar().addText(bundle.getString("cmdZoomWindow_msg2"));
    }

    if (click % 2 == 0) {

      IPoint3d fin = ((IView) parent.getView()).getDrawingArea().getWorldPoint();
      IPoint3d p1 = po;
      IPoint3d p2 = new IPoint3d(fin.getX(), po.getY(), 0.0);
      IPoint3d p3 = new IPoint3d(fin);
      IPoint3d p4 = new IPoint3d(po.getX(), fin.getY(), 0.0);

      shp[0] = p1;
      shp[1] = p2;
      shp[2] = p3;
      shp[3] = p4;

      GeneralPath poly = new GeneralPath();
      poly.moveTo(shp[0].getX(), shp[0].getY());
      poly.lineTo(shp[1].getX(), shp[1].getY());
      poly.lineTo(shp[2].getX(), shp[2].getY());
      poly.lineTo(shp[3].getX(), shp[3].getY());
      poly.closePath();

      HalfEdgeDataStructure ds = ((IView) parent.getView()).getController().getModel();
      System.out.println("SetSelectWindow  VerticesList.size(): " + ds.getVerticesList().size());
      for (int k = 0; k < ds.getVerticesList().size(); k++) {
        IPoint3d p = ds.getVerticesList().get(k).getCoords();
        if (poly.contains(p.getX(), p.getY())) {
          if (!((IView) parent.getView()).getController().getSelectedVerticesList()
              .contains(ds.getVerticesList().get(k))) {
            if (((IView) parent.getView()).getViewState().getVertexVisualizable().isSelectable()) {
              ((IView) parent.getView()).getController().getSelectedVerticesList().add(ds.getVerticesList().get(k));
            }
          }

          LinkedList<Edge> eList = ds.getEdges(ds.getVerticesList().get(k));
          for (int j = 0; j < eList.size(); j++) {
            if ((poly.contains(eList.get(j).getVStart().getCoords().getX(),
                eList.get(j).getVStart().getCoords().getY()))
                && (poly.contains(eList.get(j).getVEnd().getCoords().getX(),
                    eList.get(j).getVEnd().getCoords().getY()))) {
              if (!((IView) parent.getView()).getController().getSelectedEdgesList().contains(eList.get(j))) {
                if (((IView) parent.getView()).getViewState().getEdgeVisualizable().isSelectable()) {
                  ((IView) parent.getView()).getController().getSelectedEdgesList().add(eList.get(j));
                }
              }

              ArrayList<Face> fList = ds.getFacesWithTheEdge(eList.get(j));
              for (int i = 0; i < fList.size(); i++) {
                if (verifyIfInside(poly, fList.get(i))) {
                  if (!((IView) parent.getView()).getController().getSelectedFacesList().contains(fList.get(i))) {
                    if (((IView) parent.getView()).getViewState().getFaceVisualizable().isSelectable()) {
                      ((IView) parent.getView()).getController().getSelectedFacesList().add(fList.get(i));
                    }
                  }

                }
              }

            }
          }
        }
      }

      ((IView) parent.getView()).getDrawingArea().recompose();

      ((IView) parent.getView()).getDrawingArea().removeAllCommands();
      Image img = Toolkit.getDefaultToolkit()
          .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Zoom24.gif"));

      ((IView) parent.getView()).getDrawingArea().setClickedCommand(new SetSelectWindowCommand(parent));
      ((IView) parent.getView()).getDrawingArea().setRightClickedCommand(new CancelCommand(parent));
      // ((IViewJOGL) parent.getView()).getDrawingAreaJOGL().setCursor();
      ((IView) parent.getView()).getDrawingArea()
          .setCursor(Toolkit.getDefaultToolkit().createCustomCursor(img, new Point(0, 0), new String()));

      ((IView) parent.getView()).getDrawingArea().setMovedCommand(null);
      // ((IViewJOGL) parent.getView()).getDrawingAreaJOGL().setBox(shp);

    }

  }

  /**
   * Verify if the selection contains the elements.
   * 
   * @param poly poly
   * @param f face
   * @return true or false
   */
  public boolean verifyIfInside(GeneralPath poly, Face f) {
    boolean control = false;

    int modCount = 0;
    for (int i = 0; i < f.getLoopList().get(0).getHalfEdgeList().size(); i++) {
      if (poly.contains(f.getLoopList().get(0).getHalfEdgeList().get(i).getVertex().getCoords().getX(),
          f.getLoopList().get(0).getHalfEdgeList().get(i).getVertex().getCoords().getY())) {
        modCount++;
      }
    }
    if (modCount == f.getLoopList().get(0).getHalfEdgeList().size()) {
      control = true;
    }

    return control;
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
