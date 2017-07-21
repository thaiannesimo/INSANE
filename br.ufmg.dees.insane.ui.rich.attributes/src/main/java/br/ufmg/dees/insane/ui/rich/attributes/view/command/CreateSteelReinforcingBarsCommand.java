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

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.CancelCommand;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.DoesNothingCommand;
import br.ufmg.dees.insane.commons.controller.Controller;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.jogl.DrawingArea;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructEdge;
import br.ufmg.dees.insane.parser.combinations.PlaneStaticAnalysis;
import br.ufmg.dees.insane.ui.rich.attributes.view.dialog.CreateSteelReinforcingBarsDialog;

/**
 * A command to add edges.
 * 
 * @author Pamela Nogueira and Leandro Lopes and Roque Pitangueira
 * @since 21 July 2017
 */
public class CreateSteelReinforcingBarsCommand implements Command {

  private InternalInterface intFrame;
  private Controller controller;
  private HalfEdgeDataStructure dataStructure;
  private DrawingArea da;

  // *****************************************************************************

  /** This constructor default. */
  public CreateSteelReinforcingBarsCommand() {
  }

  /**
   * Default constructor.
   * 
   * @param parent The InternalInterfaceGeo
   */
  public CreateSteelReinforcingBarsCommand(InternalInterface parent) {
    this.intFrame = parent;
    this.controller = (Controller) ((IView) intFrame.getView()).getController();
    this.da = ((IView) intFrame.getView()).getDrawingArea();
  }

  // ***************************************************************************

  /**
   * The execute method.<br>
   * Prepares the Interface to receive data to add points.
   */
  public void execute() {
    ((IView) intFrame.getView()).getDrawingArea().removeAllCommands();

    if (intFrame.isKeyboardOn()) {
      
      CreateSteelReinforcingBarsDialog deg = new CreateSteelReinforcingBarsDialog(intFrame, false);
      deg.setVisible(true);
      
    } else {
      
      if (controller.getSelectedVerticesList().size() == 2) {
     
        dataStructure = ((PlaneStaticAnalysis) intFrame.getCombinable()).getBarsDataStructure();

        Vertex v1 = controller.getSelectedVerticesList().get(0);
        Vertex v2 = controller.getSelectedVerticesList().get(1);
        ConstructEdge opME = new ConstructEdge(dataStructure);
        opME.addEdge(v1, v2);

        da.recompose();
        da.display();
        
        controller.deSelectAll();
        
      } else {
        JOptionPane.showMessageDialog(intFrame, "Please select two vertex.", "", 0);
      }    
      
    }

    ((IView) intFrame.getView()).getDrawingArea().setRightClickedCommand(new CancelCommand(intFrame));
    ((IView) intFrame.getView()).getDrawingArea().setCursor();
    ((IView) intFrame.getView()).getDrawingArea().setShape(null);
    ((IView) intFrame.getView()).getDrawingArea().setMovedCommand(new DoesNothingCommand());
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
