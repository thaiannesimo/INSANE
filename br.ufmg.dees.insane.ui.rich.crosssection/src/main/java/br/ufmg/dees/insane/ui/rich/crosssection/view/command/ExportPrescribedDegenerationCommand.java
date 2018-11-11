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
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.ui.rich.crosssection.InternalInterfaceCrossSection;
import br.ufmg.dees.insane.ui.rich.crosssection.controller.CrossSectionController;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.HashMap;

import javax.swing.JInternalFrame;

/**
 * ExportPrescribedDegeneration Command.
 * @author Débora Cordeiro
 *
 */
public class ExportPrescribedDegenerationCommand implements Command {

  private InternalInterfaceCrossSection intFrame;

  /**
   * The constructor. 
   * @param intFrame the intFrame the InternalInterfaceDiscreteCrossSection
   */
  public ExportPrescribedDegenerationCommand(InternalInterfaceCrossSection intFrame) {
    this.intFrame = intFrame;
  }

  @Override
  @SuppressWarnings("unchecked")
  public void execute() {

    HashMap<String, Object> map = (HashMap<String, Object>) intFrame.getCombinable()
        .getValidDegenerationMap("PrescribedDegeneration");

    HashMap<String, Double> degValues = ((CrossSectionController) ((IView) intFrame.getView()).getController())
        .getCrossSection().calculateProperties();

    map.put("AREA", degValues.get("AREA"));
    map.put("INERTIA_X", degValues.get("Icz"));
    map.put("INERTIA_y", degValues.get("Icy"));
    map.put("INERTIA_Z", degValues.get("Icx"));
    map.put("HEIGHT", 0.0);
    map.put("THICKNESS", 0.0);
    map.put("FORM_FACTOR_Y", degValues.get("FormFactorY"));
    map.put("FORM_FACTOR_Z", 0.0);
    map.put("PRODUCT_OF_INERTIA_YZ", degValues.get("Icxy"));
    map.put("MATERIAL", ((CrossSectionController) ((IView) intFrame.getView()).getController()).getCrossSection()
        .getDataStructure().getFacesList().getFirst().getValue("materialLabel"));
    map.put("DiscreteDataStructure",
        ((CrossSectionController) ((IView) intFrame.getView()).getController()).getCrossSection().discretize(30, 30));
    map.put("Centroid", new IPoint3d(degValues.get("xc"), degValues.get("yc"), 0.0));
    intFrame.getCombinable().addDegeneration(intFrame.getModelName(), "PrescribedDegenerationWithEditor", map);

    intFrame.getCombinable().setMaterialAtDegeneration(intFrame.getModelName(), "PrescribedDegeneration",
        (String) ((CrossSectionController) ((IView) intFrame.getView()).getController()).getCrossSection()
            .getDataStructure().getFacesList().getFirst().getValue("materialLabel"));

    try {
      JInternalFrame auxFrame = ((InsaneInterface) intFrame.getOwner()).getInternalFrame("InternalInterfaceAttributes");
      auxFrame.toFront();
    } catch (Exception e) {
      //does nothing
    }

  }

  @Override
  public void redo() {
    // TODO Auto-generated method stub

  }

  @Override
  public void undo() {
    // TODO Auto-generated method stub

  }

}