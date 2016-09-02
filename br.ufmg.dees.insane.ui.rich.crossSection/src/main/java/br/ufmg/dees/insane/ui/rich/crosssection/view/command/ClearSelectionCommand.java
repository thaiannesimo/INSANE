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
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.ui.rich.crosssection.InternalInterfaceCrossSection;
import br.ufmg.dees.insane.ui.rich.crosssection.InternalInterfaceDiscreteCrossSection;
import br.ufmg.dees.insane.ui.rich.crosssection.controller.CrossSectionController;
import br.ufmg.dees.insane.ui.rich.crosssection.controller.DiscreteCrossSectionController;

import java.util.ArrayList;

/**
 * This commands sets emptys ArrayLists of Vertices, Edges and Faces on the
 * selections list.
 * 
 * @author Débora Cordeiro
 * 
 */
public class ClearSelectionCommand implements Command {

  private InternalInterfaceCrossSection parent1;
  private InternalInterfaceDiscreteCrossSection parent2;
  private int controll;

  /**
   * The constructor.
   * 
   * @param parent1 the InternalInterfaceCrossSection
   */
  public ClearSelectionCommand(InternalInterfaceCrossSection parent1) {
    this.parent1 = parent1;
    controll = 1;

  }

  /**
   * The constructor.
   * 
   * @param parent2 the InternalInterfaceDiscreteCrossSection
   */
  public ClearSelectionCommand(InternalInterfaceDiscreteCrossSection parent2) {
    this.parent2 = parent2;
    controll = 2;

  }

  /**
   * Calls the Set Limits dialog.
   */
  public void execute() {

    if (controll == 1) {
      ArrayList<Vertex> newEmptylistV = new ArrayList<Vertex>();
      ArrayList<Edge> newEmptylistE = new ArrayList<Edge>();
      ArrayList<Face> newEmptylistF = new ArrayList<Face>();

      ((CrossSectionController) ((IView) parent1.getView()).getController())
          .setSelectedVerticesList(newEmptylistV);
      ((CrossSectionController) ((IView) parent1.getView()).getController())
          .setSelectedEdgesList(newEmptylistE);
      ((CrossSectionController) ((IView) parent1.getView()).getController())
          .setSelectedFacesList(newEmptylistF);

      ((IView) parent1.getView()).getDrawingArea().setClickedCommand(null);
      ((IView) parent1.getView()).getDrawingArea().recompose();

    } else {
      ArrayList<Face> newEmptylist = new ArrayList<Face>();
      ((DiscreteCrossSectionController) ((IView) parent2.getView()).getController())
          .setSelectedFacesList(newEmptylist);

      ((IView) parent2.getView()).getDrawingArea().setClickedCommand(null);
      ((IView) parent2.getView()).getDrawingArea().recompose();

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
