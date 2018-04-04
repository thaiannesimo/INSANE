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

import br.ufmg.dees.insane.commons.controller.Controller;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;

import java.awt.Dimension;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;
import java.util.ResourceBundle;

import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

/**
 * A command to show the info of the selected vertices and/or edges and/or
 * faces.
 * 
 * @author Vilela, Carlos Henrique Belem
 * @since 11 fev 2009
 */
public class ObjectsInfoSelectedCommand implements Command {

  private InternalInterface intFrame;
  private Controller controller;
  private HalfEdgeDataStructure dataStructure;
  private ResourceBundle bundle;
  private ArrayList<Vertex> vList;
  private ArrayList<Edge> eList;
  private ArrayList<Face> fList;
  private ArrayList<Edge> bList; 
  private String info;
  private boolean hasFaces;

  /**
   * Default constructor.
   * 
   * @param parent The InternalInterfaceGeo
   * @param hasFaces a boolean indicating whether the model has faces or not
   */
  public ObjectsInfoSelectedCommand(InternalInterface parent, boolean hasFaces) {
    this.intFrame = parent;
    this.controller = (Controller) ((IView) intFrame.getView()).getController();
    this.dataStructure = ((Controller) ((IView) parent.getView()).getController()).getModel();
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.DrawingAreaJogl",
        intFrame.getOwner().getLocale());
    this.hasFaces = hasFaces;
    this.execute();
  }

  /**
   * The execute method.<br>
   */
  public void execute() {
    fList = controller.getSelectedFacesList();
    eList = controller.getSelectedEdgesList();
    vList = controller.getSelectedVerticesList();
    bList = controller.getSelectedBarsList();

    NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.UK);
    numberFormat.setMaximumFractionDigits(3);
    numberFormat.setMinimumFractionDigits(3);

    int size = fList.size() + eList.size() + vList.size() + bList.size();

    info = "";
    info += bundle.getString("cmdOIS1");

    if (size == 1) {
      info += size + bundle.getString("cmdOIS2");
    } else {
      info += size + bundle.getString("cmdOIS3");
    }

    if (vList.size() == 1) {
      info += bundle.getString("cmdOIS4");
    } else {
      info += vList.size() + bundle.getString("cmdOIS5");
    }
    if (eList.size() == 1) {
      info += bundle.getString("cmdOIS6");
    } else {
      info += eList.size() + bundle.getString("cmdOIS7");
    }
    if (bList.size() == 1) {
        info += ", 1 selected bar";
      } else {
        info += ", selected bars";
      }
    if (hasFaces) {
      if (fList.size() == 1) {
        info += bundle.getString("cmdOIS8");
      } else {
        info += fList.size() + bundle.getString("cmdOIS9");
      }
    }

    if (!hasFaces) {
      info += "\n\n";
    }

    if (vList.size() != 0) {
      for (int v = 0; v < vList.size(); v++) {
        info += bundle.getString("cmdOIS10") + vList.get(v).getId() + bundle.getString("cmdOIS11")
            + numberFormat.format(vList.get(v).getCoords().getX()) + " , "
            + numberFormat.format(vList.get(v).getCoords().getY()) + " , "
            + numberFormat.format(vList.get(v).getCoords().getZ()) + " ).\n";
      }
      info += "\n";
    }

    if (eList.size() != 0) {
      for (int e = 0; e < eList.size(); e++) {
        info += bundle.getString("cmdOIS12") + eList.get(e).getId() + bundle.getString("cmdOIS13")
            + eList.get(e).getVStart().getId() + bundle.getString("cmdOIS14") + eList.get(e).getVEnd().getId() + ").\n";
      }
      info += "\n";
    }
    
    if (bList.size() != 0) {
        for (int e = 0; e < bList.size(); e++) {
          info += "Bar" + bList.get(e).getId() + bundle.getString("cmdOIS13")
              + bList.get(e).getVStart().getId() + bundle.getString("cmdOIS14") + bList.get(e).getVEnd().getId() + ").\n";
        }
        info += "\n";
      }

    if (hasFaces) {
      if (fList.size() != 0) {
        for (int f = 0; f < fList.size(); f++) {
          String vID = "";
          for (int a = 0; a < dataStructure.getVertices(fList.get(f)).size(); a++) {
            String temp = dataStructure.getVertices(fList.get(f)).get(a).getId();
            if (temp != null) {
              vID = vID + temp + ", ";
            }
          }
          String eID = "";
          for (int b = 0; b < dataStructure.getEdges(fList.get(f)).size(); b++) {
            eID = eID + dataStructure.getEdges(fList.get(f)).get(b).getId() + ", ";
          }
          info += "Face " + fList.get(f).getId() + bundle.getString("cmdOIS15") + eID + bundle.getString("cmdOIS16")
              + vID + ".\n";
        }
      }
    }

    info += bundle.getString("cmdOIS17");

    JTextArea textArea;
    textArea = new JTextArea(info);
    textArea.setEditable(false);
    JScrollPane scrollPane;
    scrollPane = new JScrollPane(textArea);
    scrollPane.setPreferredSize(new Dimension(600, 400));
    JOptionPane.showMessageDialog(intFrame, scrollPane, "INFO", 1, null);
  }

  /** The undo method. */
  public void undo() {

  }

  /** The redo method. */
  public void redo() {

  }

}
