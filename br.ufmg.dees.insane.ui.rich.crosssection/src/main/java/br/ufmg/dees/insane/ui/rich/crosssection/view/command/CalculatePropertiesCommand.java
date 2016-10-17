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

package br.ufmg.dees.insane.ui.rich.crosssection.view.command;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInternalInterface;
import br.ufmg.dees.insane.ui.rich.crosssection.model.PhysicalProperties;

import java.text.DecimalFormat;

import javax.swing.JOptionPane;

/**
 * This class returns the physicals properties of a cross section.
 * 
 * @author Silveira, Neimar & Espindola, Saulo
 * @since 13/08/2015
 */

public class CalculatePropertiesCommand implements Command {

  private PhysicalProperties property;
  private InsaneInternalInterface parent;

  /**
   * A constructor for this class.
   * 
   * @param parent The interface
   */
  public CalculatePropertiesCommand(InsaneInternalInterface parent) {
    this.parent = parent;
  }

  /**
   * Presents the physical properties for the cross section.
   */
  public void execute() {

    property = new PhysicalProperties(parent.getModel());
    property.calcule();

    DecimalFormat format = new DecimalFormat("0.000");

    JOptionPane.showMessageDialog(null,
        "Area: " + format.format(property.getArea()) + "\nMoment of Inertia - Centroid X: "
            + format.format(property.getMomentOfInertiaCentroidX()) + "\nMoment of Inertia - Centroid Y: "
            + format.format(property.getMomentOfInertiaCentroidY()) + "\nPolar Moment of Inertia: "
            + format.format(property.getPolarMomentOfInertia()) + "\nMoment of Inertia about the X axis: "
            + format.format(property.getMomentOfInertiaX()) + "\nMoment of Inertia about the Y axis: "
            + format.format(property.getMomentOfInertiaY()) + "\nCoordinates of the centroid: ("
            + format.format(property.getCentroid().getX()) + "," + format.format(property.getCentroid().getY()) + ")");

  }

  /**
   * Impossible to undo - not implemented.
   */
  public void undo() {
    // TODO Auto-generated method stub

  }

  /**
   * Impossible to redo - not implemented.
   */
  public void redo() {
    // TODO Auto-generated method stub

  }

}
