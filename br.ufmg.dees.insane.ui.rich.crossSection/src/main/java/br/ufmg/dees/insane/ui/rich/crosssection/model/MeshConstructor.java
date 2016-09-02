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

package br.ufmg.dees.insane.ui.rich.crosssection.model;

import br.ufmg.dees.insane.commons.controller.Controller;
import br.ufmg.dees.insane.commons.view.InsaneInternalInterface;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.model.mesh.nodegeneration.RandomMesh;
import br.ufmg.dees.insane.persistence.HEDSPersistence;
import br.ufmg.dees.insane.ui.rich.crosssection.view.dialog.GeneratingMeshDialog;

import java.util.Date;

/**
 * A class to organize the random mesh generator.
 * 
 * @author Gabriel Neves Alves Ferreira, Roque Luiz da Silva Pitangueira, Samuel
 *         Silva Penna.
 * @since April, 2015.
 */
public class MeshConstructor implements Runnable {

  private InsaneInternalInterface intFrame;

  private Controller controller;
  private HalfEdgeDataStructure originalDataStructure = null;
  private HalfEdgeDataStructure newDataStructure = null;
  private double elementSize;
  private GeneratingMeshDialog dlg = null;
  private PhysicalProperties property;
  private HEDSPersistence hedsP = null;

  /**
   * The default constructor.
   * 
   * @param originalDataStructure The originalDataStructure to be set.
   * @param controller The controller to be set.
   * @param elementSize The average size of the sides of the triangular
   *          elements.
   */
  public MeshConstructor(Controller controller, HalfEdgeDataStructure originalDataStructure,
      double elementSize) {
    super();
    this.controller = controller;
    this.originalDataStructure = originalDataStructure;
    this.elementSize = elementSize;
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
   * @param hedsP HEDSPersistence.
   */
  public void setHedsP(HEDSPersistence hedsP) {
    this.hedsP = hedsP;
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
      controller.getModel().setValue("elementSize", elementSize);

      controller.deSelectAll();
      controller.getView().getDrawingArea().recompose();
      controller.getView().getDrawingArea().display();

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

    double tStart = new Date().getTime();

    controller.getModel().getValues().put("originalDataStructure", originalDataStructure);

    RandomMesh rm = new RandomMesh(originalDataStructure, elementSize);
    rm.generateMesh();
    newDataStructure = rm.getNewDataStructure();

    double tEnd = new Date().getTime();
    double executionTime = (tEnd - tStart) / 1000.0;

    tStart = new Date().getTime();

    property = new PhysicalProperties(newDataStructure);
    property.calcule();

    tEnd = new Date().getTime();
    executionTime = (tEnd - tStart) / 1000.0;

    // try {
    // hedsP.setOriginalHeds(originalDataStructure);
    // } catch (Exception e) {
    // // TODO: handle exception
    // }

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