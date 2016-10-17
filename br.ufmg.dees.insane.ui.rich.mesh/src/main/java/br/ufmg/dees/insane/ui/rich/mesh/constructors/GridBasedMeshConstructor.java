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

package br.ufmg.dees.insane.ui.rich.mesh.constructors;

import br.ufmg.dees.insane.commons.controller.Controller;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.model.mesh.nodegeneration.GridBasedMesh;
import br.ufmg.dees.insane.ui.rich.mesh.view.dialog.GeneratingMeshDialog;

/**
 * A class to organize the random mesh generator.
 * 
 * @author Gabriel Neves Alves Ferreira, Roque Luiz da Silva Pitangueira, Samuel
 *         Silva Penna.
 * @since April, 2015.
 */
public class GridBasedMeshConstructor implements Runnable {

  private Controller controller;
  private HalfEdgeDataStructure originalDataStructure = null;
  private HalfEdgeDataStructure newDataStructure = null;
  // private Face initial;
  private double elementSize;
  private boolean hex;
  private GeneratingMeshDialog dlg = null;

  /**
   * The default constructor.
   * 
   * @param originalDataStructure The originalDataStructure to be set.
   * @param controller The controller to be set.
   * @param initial The initial face where the mesh will be generated.
   * @param elementSize The average size of the sides of the triangular
   *          elements.
   * @param hex The boolean that defines the grid type.
   */
  public GridBasedMeshConstructor(Controller controller, HalfEdgeDataStructure originalDataStructure, Face initial,
      double elementSize, boolean hex) {
    super();
    this.controller = controller;
    this.originalDataStructure = originalDataStructure;
    // this.initial = initial;
    this.elementSize = elementSize;
    this.hex = hex;
  }

  /**
   * @param dlg The associated dialog to be set.
   */
  public void setDlg(GeneratingMeshDialog dlg) {
    this.dlg = dlg;
  }

  /**
   * @return originalDataStructure
   */
  public HalfEdgeDataStructure getOriginalDataStructure() {
    return originalDataStructure;
  }

  /**
   * @return newDataStructure
   */
  public HalfEdgeDataStructure getNewDataStructure() {
    return newDataStructure;
  }

  /**
   * A method to call the mesh generator and the dialog.
   */
  @SuppressWarnings("deprecation")
  public void generateMeshWithDialog() {

    Thread threadDlg = new Thread(dlg);

    try {

      dlg.run();

    } catch (Exception e) {
      // TODO: handle exception

      generateMesh();
      controller.setModel(newDataStructure);
      controller.getModel().setValue("originalDataStructure", originalDataStructure);

      controller.deSelectAll();
      controller.getView().getDrawingArea().recompose();
      controller.getView().getDrawingArea().display();

      controller.getView().getViewState().getFaceVisualizable().setRequiredTesselator(false);

      try {
        dlg.dispose();
        threadDlg.stop();
      } catch (Exception e2) {
        // TODO: handle exception
      }

    }
  }

  /**
   * A method to generate the mesh.
   */
  public void generateMesh() {

    GridBasedMesh gm = new GridBasedMesh(originalDataStructure, elementSize, hex);
    gm.generateMesh();
    newDataStructure = gm.getNewDataStructure();

  }

  /**
   * The run method.
   */
  public void run() {
    if (dlg == null) {
      generateMesh();
    } else {
      generateMeshWithDialog();

    }
  }

}