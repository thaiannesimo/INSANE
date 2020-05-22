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
import br.ufmg.dees.insane.model.mesh.nodegeneration.LineBasedMesh;
import br.ufmg.dees.insane.ui.rich.mesh.view.dialog.GeneratingMeshDialog;
import br.ufmg.dees.insane.util.geometry.Curve;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.LinearCurve;

import java.util.ArrayList;

/**
 * The constructor of line based mesh refinement.
 * 
 * @author Gabriel Neves Alves Ferreira, Roque Luiz da Silva Pitangueira, Samuel Silva Penna
 * @since March, 2016.
 */
public class LineBasedMeshConstructor implements Runnable {
  private Controller controller;
  private HalfEdgeDataStructure originalDataStructure = null;
  private HalfEdgeDataStructure originalMesh = null;
  private HalfEdgeDataStructure newDataStructure = null;
  private ArrayList<IPoint3d> list;
  private double range;
  private double size;
  private double rate;
  private double smoothLevel;
  private GeneratingMeshDialog dlg = null;

  /**
   * The default constructor.
   * 
   * @param controller The controller to be set.
   * @param originalMesh The originalMesh to be set.
   * @param list The list to be set.
   * @param range The range of the refinement.
   * @param size The size of the mesh.
   * @param rate The rate of the refinement.
   * @param smoothLevel The smoothLevel to be set.
   */
  public LineBasedMeshConstructor(Controller controller, HalfEdgeDataStructure originalMesh, ArrayList<IPoint3d> list,
      double range, double size, double rate, double smoothLevel) {
    super();
    this.controller = controller;
    this.originalMesh = originalMesh;
    if (originalMesh.getValues().containsKey("originalDataStructure")) {
      originalDataStructure = (HalfEdgeDataStructure) originalMesh.getValue("originalDataStructure");
    } else {
      originalDataStructure = originalMesh;
    }
    this.list = list;
    this.range = range;
    this.size = size;
    this.rate = rate;
    this.smoothLevel = smoothLevel;

  }

  /**
   * Another constructor.
   * 
   * @param controller The controller to be set.
   * @param originalMesh The originalMesh to be set.
   * @param edge The edge to be set.
   * @param range The range of the refinement.
   * @param size The size of the mesh.
   * @param rate The rate of the refinement.
   * @param smoothLevel The smoothLevel to be set.
   */
  public LineBasedMeshConstructor(Controller controller, HalfEdgeDataStructure originalMesh, Edge edge, double range,
      double size, double rate, double smoothLevel) {
    super();
    this.controller = controller;
    this.originalMesh = originalMesh;
    if (originalMesh.getValues().containsKey("originalDataStructure")) {
      originalDataStructure = (HalfEdgeDataStructure) originalMesh.getValue("originalDataStructure");
    } else {
      originalDataStructure = originalMesh;
    }
    Curve curve;
    try {
      curve = edge.getShapeCurve();
      curve.setNParts(100);
    } catch (Exception e) {
      curve = new LinearCurve(edge.getVStart().getCoords(), edge.getVEnd().getCoords());
      curve.setNParts(100);
    }
    double aux = 0.0;
    for (int i = 1; i < curve.getDiscrete().length; i++) {
      aux += curve.getDiscrete()[i].distance(curve.getDiscrete()[i - 1]);
    }
    aux = aux / (size * rate);
    int np = (int) aux;
    curve.setNParts(np);
    this.list = new ArrayList<IPoint3d>();
    for (int i = 0; i < curve.getDiscrete().length; i++) {
      this.list.add(curve.getDiscrete()[i]);
    }
    this.range = range;
    this.size = size;
    this.rate = rate;
    this.smoothLevel = smoothLevel;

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
      controller.getModel().setValue("originalmesh", originalMesh);
      controller.getModel().setValue("smooth", smoothLevel);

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
   * A method to refine the mesh.
   */
  public void generateMesh() {

    LineBasedMesh lbm = new LineBasedMesh(originalMesh, list, range, size, rate, smoothLevel);
    lbm.generateMesh();
    newDataStructure = lbm.getNewDataStructure();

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