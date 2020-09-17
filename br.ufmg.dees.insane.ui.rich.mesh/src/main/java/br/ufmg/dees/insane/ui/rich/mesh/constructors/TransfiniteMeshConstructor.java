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
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.model.mesh.transfinitemapping.mesh.TransfiniteMapping;
import br.ufmg.dees.insane.ui.rich.mesh.view.dialog.GeneratingMeshDialog;

import java.util.LinkedList;

/**
 * A class to organize the transfinite mapping mesh generator.
 * 
 * @author Gabriel Neves Alves Ferreira, Roque Luiz da Silva Pitangueira, Samuel Silva Penna
 * @since September, 2014.
 */
public class TransfiniteMeshConstructor implements Runnable {

  private Controller controller;
  private HalfEdgeDataStructure newDataStructure = null;
  private HalfEdgeDataStructure originalDataStructure = null;
  private LinkedList<Edge> outerEdges = null;
  private GeneratingMeshDialog dlg = null;

  /**
   * A constructor for this class.
   * 
   * @param originalDataStructure The originalDataStructure to be set.
   * @param controller The controller to be set.
   */
  public TransfiniteMeshConstructor(Controller controller, HalfEdgeDataStructure originalDataStructure) {
    super();
    this.controller = controller;
    this.newDataStructure = new HalfEdgeDataStructure();
    this.originalDataStructure = originalDataStructure;
    this.outerEdges = new LinkedList<Edge>();
  }

  /**
   * A constructor for this class.
   * 
   * @param originalDataStructure The originalDataStructure to be set.
   */
  public TransfiniteMeshConstructor(HalfEdgeDataStructure originalDataStructure) {
    super();
    this.newDataStructure = new HalfEdgeDataStructure();
    this.originalDataStructure = originalDataStructure;
    this.outerEdges = new LinkedList<Edge>();
  }

  /**
   * setDlg.
   * @param dlg The associated dialog to be set.
   */
  public void setDlg(GeneratingMeshDialog dlg) {
    this.dlg = dlg;
  }

  /**
   * Returns originalDataStructure.
   * @return originalDataStructure
   */
  public HalfEdgeDataStructure getOriginalDataStructure() {
    return originalDataStructure;
  }

  /**
   * Returns newDataStructure.
   * @return newDataStructure
   */
  public HalfEdgeDataStructure getNewDataStructure() {
    return newDataStructure;
  }

  /**
   * Returns outerEdges.
   * @return outerEdges
   */
  public LinkedList<Edge> getOuterEdges() {
    return outerEdges;
  }

  /**
   * Sets outerEdges.
   * @param outerEdges outerEdges to set
   */
  public void setOuterEdges(LinkedList<Edge> outerEdges) {
    this.outerEdges = outerEdges;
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

    TransfiniteMapping tm = new TransfiniteMapping(originalDataStructure);
    tm.generateMesh();
    newDataStructure = tm.getNewDataStructure();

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
