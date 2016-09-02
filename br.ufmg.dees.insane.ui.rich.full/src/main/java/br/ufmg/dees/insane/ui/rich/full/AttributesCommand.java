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

package br.ufmg.dees.insane.ui.rich.full;

import br.ufmg.dees.insane.analysismodel.Grid;
import br.ufmg.dees.insane.analysismodel.Plate;
import br.ufmg.dees.insane.commons.InsaneConstants;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InsaneInternalInterface;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.commons.view.jogl.Matrix4f;
import br.ufmg.dees.insane.geometry.geometrictransformations.transformations.RotationInX;
import br.ufmg.dees.insane.geometry.geometrictransformations.transformations.RotationInZ;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.parser.combinations.Combinable;
import br.ufmg.dees.insane.ui.rich.attributes.GeneralInternalInterfaceAttributes;
import br.ufmg.dees.insane.ui.rich.attributes.InternalInterfaceAttributes;
import br.ufmg.dees.insane.ui.rich.attributes.view.dialog.SetsTwoDimensionalElementsDialog;
import br.ufmg.dees.insane.ui.rich.mesh.InternalInterfaceFramedStaticLinearMesh;
import br.ufmg.dees.insane.ui.rich.mesh.InternalInterfacePlaneMesh;
import br.ufmg.dees.insane.ui.rich.mesh.InternalInterfaceUnidimensionalMesh;
import br.ufmg.dees.insane.ui.rich.mesh.view.dialog.NewAnalysisModelDialog;

import java.util.ArrayList;

import javax.swing.JOptionPane;

/**
 * This command makes a new AttributesModel using a copy of Planar Subdivision
 * from the MeshModel (OpenGL).
 * 
 * @author Vilela, Carlos & Pitangueira, Roque & Cordeiro, Debora
 * @since 31 July 2009
 */

public class AttributesCommand implements Command {

  private InternalInterface intFrame;
  private InsaneInterface frame;

  /**
   * This constructor receives frame.
   * 
   * @param owner The owner InsaneInterface
   */
  public AttributesCommand(InsaneInterface owner) {
    this.frame = owner;
  }

  /**
   * Makes the model.
   */
  public void execute() {
    this.intFrame = this.frame.getActiveInternalFrame();

    // ChooseCombinableDialog combDialog = new ChooseCombinableDialog(intFrame,
    // true);
    // combDialog.setVisible(true);

    // if (combDialog.getCombinable() != null) {

    // ChooseAnalysisModelDialog anDIalog = new
    // ChooseAnalysisModelDialog(intFrame, combDialog.getCombinable());
    // anDIalog.setVisible(true);

    if (!(intFrame instanceof InternalInterfaceAttributes)) {
      NewAnalysisModelDialog anDIalog = new NewAnalysisModelDialog(intFrame);
      anDIalog.setVisible(true);
      intFrame.setCombinable(anDIalog.getCombinable());

      if (intFrame instanceof InternalInterfaceUnidimensionalMesh) {
        if (intFrame.getCombinable().getAnalysisModel() != null) {
          this.makeModel();
        } else {
          frame.getStatusBar().setModuleButtons(InsaneConstants.MODULE_MESH);
          JOptionPane.showMessageDialog(intFrame, "You have to select the analysis model first.",
              "Missing Analysis Model", JOptionPane.WARNING_MESSAGE);
        }
      } else if (intFrame instanceof InternalInterfaceFramedStaticLinearMesh) {
        if (intFrame.getCombinable().getAnalysisModel() != null) {
          this.makeModel();
        } else {
          frame.getStatusBar().setModuleButtons(InsaneConstants.MODULE_MESH);
          JOptionPane.showMessageDialog(intFrame, "You have to select the analysis model first.",
              "Missing Analysis Model", JOptionPane.WARNING_MESSAGE);
        }
      } else if (intFrame instanceof InternalInterfacePlaneMesh) {
        if (intFrame.getCombinable().getAnalysisModel() != null) {
          SetsTwoDimensionalElementsDialog dlg = new SetsTwoDimensionalElementsDialog(intFrame,
              true);
          dlg.setVisible(true);
          if (dlg.getNewDataStructure() != null) {
            this.makeModel(dlg.getNewDataStructure(), dlg.getShapesList());
          }
        } else {
          frame.getStatusBar().setModuleButtons(InsaneConstants.MODULE_MESH);
          JOptionPane.showMessageDialog(intFrame, "You have to select the analysis model first.",
              "Missing Analysis Model", JOptionPane.WARNING_MESSAGE);
        }
      } else if (intFrame instanceof GeneralInternalInterfaceAttributes) {
        frame.getStatusBar().setModuleButtons(InsaneConstants.MODULE_ATTRIBUTES);
      }

    }

  }

  /**
   * Makes a model.
   */
  private void makeModel() {
    // Makes the Internal Interface Attributes:
    InternalInterfaceAttributes newIntFrame = new GeneralInternalInterfaceAttributes();

    // Creating newCombinable from combinable and assigning to the newIntFrame:
    Combinable combinable = intFrame.getCombinable();
    Combinable newCombinable = Combinable.getInstance(combinable.getLabel(),
        combinable.getAnalysisModelLabel());
    newIntFrame.setCombinable(newCombinable);

    // Setting location and model name in newIntFrame:
    newIntFrame.setPath(((InsaneInternalInterface) intFrame).getPath());
    newIntFrame.setModelName(((InsaneInternalInterface) intFrame).getModelName());

    // Completion of the creation of the Internal Interface Attributes:
    newIntFrame.validate();
    newIntFrame.setModel(this.intFrame.getView().getController().getModel().clone());
    this.intFrame.getOwner().addInternalFrame(newIntFrame);
    newIntFrame.toFront();

    if (newCombinable.getAnalysisModel() instanceof Grid) {
      RotationInX rotationX = new RotationInX(-90);
      ((IView) newIntFrame.getView()).getViewState().getGeoTransform().addTransformation(rotationX);

      Matrix4f thisRot = new Matrix4f(
          ((IView) newIntFrame.getView()).getViewState().getGeoTransform().getMatrix());
      ((IView) newIntFrame.getView()).getDrawingArea().setThisRot(thisRot);
    }
  }

  /**
   * Makes a model.
   * 
   * @param newDataStructure the HalfEdgeDataStructure
   * @param shapesList the shapesList
   */
  private void makeModel(HalfEdgeDataStructure newDataStructure, ArrayList<Shape> shapesList) {
    // Makes the Internal Interface Attributes:
    InternalInterfaceAttributes newIntFrame = new GeneralInternalInterfaceAttributes();

    // Creating newCombinable from combinable and assigning to the newIntFrame:
    Combinable combinable = intFrame.getCombinable();
    Combinable newCombinable = Combinable.getInstance(combinable.getLabel(),
        combinable.getAnalysisModelLabel());
    newCombinable.setShapeList(shapesList);
    newIntFrame.setCombinable(newCombinable);

    // Setting location and model name in newIntFrame:
    newIntFrame.setPath(((InsaneInternalInterface) intFrame).getPath());
    newIntFrame.setModelName(((InsaneInternalInterface) intFrame).getModelName());

    // Completion of the creation of the Internal Interface Attributes:
    newIntFrame.validate();
    newIntFrame.setModel(newDataStructure);
    this.intFrame.getOwner().addInternalFrame(newIntFrame);
    newIntFrame.toFront();

    if (newCombinable.getAnalysisModel() instanceof Plate) {
      RotationInX rotationX = new RotationInX(70);
      ((IView) newIntFrame.getView()).getViewState().getGeoTransform().addTransformation(rotationX);

      RotationInZ rotationZ = new RotationInZ(30);
      ((IView) newIntFrame.getView()).getViewState().getGeoTransform().addTransformation(rotationZ);

      Matrix4f thisRot = new Matrix4f(
          ((IView) newIntFrame.getView()).getViewState().getGeoTransform().getMatrix());
      ((IView) newIntFrame.getView()).getDrawingArea().setThisRot(thisRot);
    }
  }

  /**
   * Impossible to undo - Not implemented.
   */
  public void undo() {
  }

  /**
   * Impossible to redo - Not implemented.
   */
  public void redo() {
  }

}
