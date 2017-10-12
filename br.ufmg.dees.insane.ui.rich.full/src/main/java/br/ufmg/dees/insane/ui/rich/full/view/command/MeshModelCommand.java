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

package br.ufmg.dees.insane.ui.rich.full.view.command;

import br.ufmg.dees.insane.commons.InsaneConstants;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InsaneInternalInterface;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.commons.view.jogl.ViewState;
import br.ufmg.dees.insane.ui.rich.crosssection.InternalInterfaceDegeneration;
import br.ufmg.dees.insane.ui.rich.geo.FramedStaticLinearInternalInterfaceGeoJogl;
import br.ufmg.dees.insane.ui.rich.geo.GeneralInternalInterfaceGeoJogl;
import br.ufmg.dees.insane.ui.rich.geo.PlaneInternalInterfaceGeo;
import br.ufmg.dees.insane.ui.rich.mesh.InternalInterfaceMesh;

/**
 * This command makes a new MeshModel using a copy of Planar Subdivision from
 * the Geometric Model (OpenGL).
 * 
 * @author Vilela, Carlos & Roque & Cordeiro, Debora
 * @since 28 July 2009
 */

public class MeshModelCommand implements Command {

  private InternalInterface intFrame;
  private InsaneInterface frame;

  /**
   * This constructor receives frame.
   * 
   * @param owner The owner InsaneInterface
   */
  public MeshModelCommand(InsaneInterface owner) {
    this.frame = owner;
  }

  /**
   * Makes the model.
   */
  public void execute() {
    this.intFrame = this.frame.getActiveInternalFrame();

    if (intFrame instanceof GeneralInternalInterfaceGeoJogl) {
      this.makeMeshModel();
    } else if (intFrame instanceof FramedStaticLinearInternalInterfaceGeoJogl) {
      this.makeMeshModel();
    } else if (intFrame instanceof InternalInterfaceMesh) {
      frame.getStatusBar().setModuleButtons(InsaneConstants.MODULE_MESH);
    } else if (intFrame instanceof PlaneInternalInterfaceGeo && !(intFrame instanceof InternalInterfaceDegeneration)) {
      this.makeMeshModel();
    }
  }

  /**
   * Makes a mesh model.
   */
  private void makeMeshModel() {

    // Opening a dialog to choose the combinable.

    /*
     * ChooseCombinableDialog combDialog = new ChooseCombinableDialog(intFrame,
     * false); combDialog.setVisible(true);
     */

    InternalInterfaceMesh newIntFrame = InternalInterfaceMesh.createInstance(intFrame);

    ((IView) newIntFrame.getView()).getViewState().setLimits(((IView) intFrame.getView()).getViewState().getLimits());
    ((IView) newIntFrame.getView()).getViewState().setLimitsHasChanged(true);

    String path = ((InsaneInternalInterface) intFrame).getPath();
    String modelName = ((InsaneInternalInterface) intFrame).getModelName();
    newIntFrame.setPath(path);
    newIntFrame.setModelName(modelName);

    // Getting the geoViewState and setting the mesh visualizables
    IView geoView = ((IView) intFrame.getView());
    IView meshView = ((IView) newIntFrame.getView());

    ViewState geoViewState = geoView.getViewState();
    ViewState meshViewState = meshView.getViewState();

    meshViewState.setBgcolor(geoViewState.getBgcolor());
    meshViewState.setGridColor(geoViewState.getGridColor());

    ((IView) newIntFrame.getView()).getDrawingArea().setBackground(geoView.getDrawingArea().getBackground());
    ((IView) newIntFrame.getView()).getDrawingArea().setGridColor(geoView.getDrawingArea().getGridColor());

    // Copying the GeoDataStructure
    // ParserGeoJOGLToMeshJOGL parser = new ParserGeoJOGLToMeshJOGL();
    // meshModel = parser.copyDataStructure(geoModel);

    // Setting the copy of GeoDataStructure to the MeshModel
    // meshModel.setDataStructure(copyDataStructure);

    // Setting another attributes
    // meshModel.setIsModified(false);
    // meshModel.setHasAttributes(false);
    // int nMdl = ModelList.getMeshModelList().size() + 1; //

    // meshModel.setName(geoModel.getName().replace(".geo", "") + "@M" + nMdl);
    // meshModel.setPath(geoModel.getPath());
    // meshModel.setFileParent(geoModel.getFileParent());
    // meshModel.setId(geoModel.getId().replace(".igeo", "") + "@M");

    // Setting the mesh name and path to the frame
    // ((InsaneInterface) intFrame.getOwner()).setMeshName(meshModel.getId());
    // frame.setPath(geoModel.getFileParent());

    newIntFrame.getView().getController().setModel(intFrame.getView().getController().getModel().clone());
    newIntFrame.getView().getController().compose();
    newIntFrame.setDefault();
    // newIntFrame.setTitle(bundle2.getString("gIntFrameMesh") +
    // meshModel.getId() +
    // " - v1");
    newIntFrame.setName("v1");

    // setting the IViewJOGL and the ViewStateJOGL
    newIntFrame.setView(meshView);
    ((IView) newIntFrame.getView()).setViewState(meshViewState);

    ((InsaneInterface) intFrame.getOwner()).getStatusBar().setModuleButtons(InsaneConstants.MODULE_MESH);
    // ((InsaneInterface)
    // intFrame.getOwner()).getStatusBar().addText(bundle2.getString("cmdNew_msg1")
    // + meshModel.getId() + bundle2.getString("cmdNew_msg2"));

    // Clear the undo list.
    ((InsaneInterface) intFrame.getOwner()).getUndoCmd().getUndoList().clear();
    ((IView) newIntFrame.getView()).getDrawingArea().display();

    intFrame.getOwner().addInternalFrame(newIntFrame);

    // DefineMeshTypeDialog dlg = new DefineMeshTypeDialog(this.intFrame, true);
    // dlg.setVisible(true);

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
