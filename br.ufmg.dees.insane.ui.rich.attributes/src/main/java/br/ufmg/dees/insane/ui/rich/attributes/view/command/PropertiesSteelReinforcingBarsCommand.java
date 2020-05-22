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

package br.ufmg.dees.insane.ui.rich.attributes.view.command;

import java.util.LinkedList;
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.parser.combinations.PlaneStaticAnalysis;
import br.ufmg.dees.insane.ui.rich.attributes.controller.AttributesController;
import br.ufmg.dees.insane.ui.rich.attributes.view.dialog.PropertiesSteelReinforcingBarsDialog;

/**
 * A command to add edges.
 * 
 * @author Pamela Nogueira and Leandro Lopes and Roque Pitangueira
 * @since 21 July 2017
 */
public class PropertiesSteelReinforcingBarsCommand implements Command {

  private InternalInterface intFrame;
  private ResourceBundle bundle;

  // *****************************************************************************

  /** This constructor default. */
  public PropertiesSteelReinforcingBarsCommand() {
  }

  /**
   * 
   * Default constructor.
   * 
   * @param parent The InternalInterfaceGeo
   */
  public PropertiesSteelReinforcingBarsCommand(InternalInterface parent) {
    this.intFrame = parent;
  }

  // ***************************************************************************

  /**
   * The execute method.<br>
   * Prepares the Interface to receive data to add points.
   */
  public void execute() {
    ((IView) intFrame.getView()).getDrawingArea().removeAllCommands();
    
    AttributesController controller = (AttributesController) ((IView) intFrame.getView()).getController();
    LinkedList<Edge> selectedBar = new LinkedList<Edge>();
    
    for (int i = 0; i < controller.getSelectedBarsList().size(); i++) {
      selectedBar.add(controller.getSelectedBarsList().get(i));
    }
    
    for (int i = 0; i < controller.getSelectedBarsList().size(); i++) {
      if (!selectedBar.contains(controller.getSelectedBarsList().get(i))) {
        selectedBar.add(controller.getSelectedBarsList().get(i));
      }
    }

    if (selectedBar.isEmpty()) {
      controller.getSelectedBarsList().addAll(((PlaneStaticAnalysis) intFrame.getCombinable()).getBarsDataStructure().getEdgesList());
      
      for (int i = 0; i < controller.getSelectedBarsList().size(); i++) {
        selectedBar.add(controller.getSelectedBarsList().get(i));
      }

      ((IView) intFrame.getView()).getDrawingArea().recompose();
      ((IView) intFrame.getView()).getDrawingArea().display();
    }
    
    if (!selectedBar.isEmpty()) {
      PropertiesSteelReinforcingBarsDialog dlg = new PropertiesSteelReinforcingBarsDialog(intFrame, selectedBar, false);
      dlg.setVisible(true);
    } else {
      JOptionPane.showMessageDialog(intFrame, bundle.getString("cmdElementAtt"), bundle.getString("warning"), JOptionPane.WARNING_MESSAGE);
    }
    
  }

  // ****************************************************************************

  /** Impossible to undo - not implemented. */
  public void undo() {
  }

  // ****************************************************************************

  /** Impossible to redo - not implemented. */
  public void redo() {
  }

  // ****************************************************************************

} // end of this class
