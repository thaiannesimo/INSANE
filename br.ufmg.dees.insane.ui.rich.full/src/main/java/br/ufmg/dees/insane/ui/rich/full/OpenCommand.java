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

import java.awt.Toolkit;
import java.io.File;
import java.io.FileInputStream;
import java.io.ObjectInputStream;

import javax.swing.JFileChooser;
import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.InsaneProperties;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.ExtensionFileFilter;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.ModelList;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.ui.rich.crossSection.InternalInterfaceCrossSection;
import br.ufmg.dees.insane.ui.rich.crossSection.InternalInterfaceDiscreteCrossSection;
import br.ufmg.dees.insane.ui.rich.crossSection.controller.CrossSectionController;
import br.ufmg.dees.insane.ui.rich.crossSection.model.CrossSectionFile;
import br.ufmg.dees.insane.ui.rich.crossSection.model.CrossSectionGeometricModel;
import br.ufmg.dees.insane.ui.rich.crossSection.model.DiscreteCrossSectionFile;
import br.ufmg.dees.insane.ui.rich.crossSection.model.DiscreteCrossSectionModel;
import br.ufmg.dees.insane.ui.rich.crossSection.view.CrossSectionView;
import br.ufmg.dees.insane.ui.rich.crossSection.view.DiscreteCrossSectionView;
import br.ufmg.dees.insane.ui.rich.geoJOGL.GeneralInternalInterfaceGeoJOGL;
import br.ufmg.dees.insane.ui.rich.geoJOGL.view.GeoJOGLFile;
import br.ufmg.dees.insane.ui.rich.meshJOGL.GeneralInternalInterfaceAttributes;
import br.ufmg.dees.insane.ui.rich.meshJOGL.InternalInterfaceUnidimensionalMesh;
import br.ufmg.dees.insane.ui.rich.meshJOGL.view.AttributesJOGLFile;
import br.ufmg.dees.insane.ui.rich.meshJOGL.view.MeshJOGLFile;

/**
 * This class is an implementation of the interface Command. It's unabled to undo or redo. Its
 * "execute" opens a stored model calling a file chooser to get the file.
 * @author Samuel Penna, Flavio Fonseca, Roque Pitangueira, Debora Cordeiro, Carlos Belem
 * @since 20/07/2009
 * @see gui.command.Command
 */
public class OpenCommand implements Command {

	private InsaneInterface parent;
	private JFileChooser fileChooser = new JFileChooser();
	private final ExtensionFileFilter filter = new ExtensionFileFilter("imesh", "INSANE-MESH Files");
	private final ExtensionFileFilter filter2 = new ExtensionFileFilter("igeo", "INSANE-GEOMETRY Files");
	private final ExtensionFileFilter filter3 = new ExtensionFileFilter("idcs", "INSANE-DISCRETECROSSECTION Files");
	private final ExtensionFileFilter filter4 = new ExtensionFileFilter("icss", "INSANE-CROSSECTION Files");
	private final ExtensionFileFilter filter5 = new ExtensionFileFilter("iatt", "INSANE-ATTRIBUTES Files");
	private boolean validFile;

	/**
	 * Creates new OpenCommand and sets the FileFilter do FileChooser.
	 * @param parent The JFrame parent.
	 */
	public OpenCommand(InsaneInterface parent) {
		this.parent = parent;
		fileChooser.setFileFilter(filter5);
		fileChooser.setFileFilter(filter4);
		fileChooser.setFileFilter(filter3);
		fileChooser.setFileFilter(filter2);
		fileChooser.setFileFilter(filter);
	}

	/**
	 * Calls the file chooser and opens a stored model.
	 * @see gui.command.Command#execute()
	 */
	public void execute() {
		validFile = false;
		while (!validFile) {
			int retVal = fileChooser.showOpenDialog(parent);
			if (retVal == JFileChooser.APPROVE_OPTION) {
				// Checks if the file exists and is readable
				File file = fileChooser.getSelectedFile();
				if (file.exists() && file.isFile() && file.canRead()) {
					validFile = true;
				} else {
					JOptionPane.showMessageDialog(parent, "File \"" + fileChooser.getSelectedFile().getPath() + "\" doesn't exist.", "Error Message", JOptionPane.ERROR_MESSAGE);
				}
			} else {
				return;
			}
		}
		String modelName = fileChooser.getSelectedFile().getName();
		String path = fileChooser.getSelectedFile().getParent();
		Object objAux = new Object();
		try {
			ObjectInputStream stream = new ObjectInputStream(new FileInputStream(fileChooser.getSelectedFile()));
			objAux = stream.readObject();
		} catch (Exception exc) {
			Toolkit.getDefaultToolkit().beep();
			JOptionPane.showMessageDialog(parent, "Couldn't open file!", "Error Message", JOptionPane.ERROR_MESSAGE);
		}

		if (objAux instanceof CrossSectionFile) {
			CrossSectionGeometricModel model = ((CrossSectionFile) objAux).getModel();

			model.setLabel(fileChooser.getSelectedFile().getName().replaceAll(".icss", ""));

			if (ModelList.getModelList().containsKey(model.getLabel())) {
				ModelList.getModelList().remove(model.getLabel());
				ModelList.getModelList().put(model.getLabel(), model);
				InternalInterfaceCrossSection intFrame = new InternalInterfaceCrossSection();
				intFrame.setPath(path);
				intFrame.setModelName(modelName);
				intFrame.validate();
				((CrossSectionView) intFrame.getView()).setViewStateJOGL(((CrossSectionFile) objAux).getViewState());
				((CrossSectionController) ((IViewJOGL) ((InternalInterfaceCrossSection) intFrame).getView()).getControllerJOGL()).setCrossSection(model);
				((CrossSectionController) ((IViewJOGL) ((InternalInterfaceCrossSection) intFrame).getView()).getControllerJOGL()).init();
				intFrame.setTitle(model.getLabel());
				//((InsaneInterface) parent.getOwner()).addInternalFrame(intFrame);
				parent.addInternalFrame(intFrame);
				intFrame.toFront();
				intFrame.setTitle("INSANE " + InsaneProperties.getVersion() + " - " + ((InternalInterfaceCrossSection) intFrame).getModelName());
			//	((IViewJOGL) intFrame.getView()).getControllerJOGL().fit();
				
				String message = "A model with same name was found and overrided!";
				JOptionPane.showMessageDialog(intFrame.getOwner(), message, "Warning", JOptionPane.INFORMATION_MESSAGE);

			} else {
				model.setLabel(fileChooser.getSelectedFile().getName().replaceAll(".icss", ""));
				ModelList.getModelList().put(model.getLabel(), model);
				InternalInterfaceCrossSection intFrame = new InternalInterfaceCrossSection();
				intFrame.setPath(path);
				intFrame.setModelName(modelName);
				intFrame.validate();
				((CrossSectionView) intFrame.getView()).setViewStateJOGL(((CrossSectionFile) objAux).getViewState());
				((CrossSectionController) ((IViewJOGL) ((InternalInterfaceCrossSection) intFrame).getView()).getControllerJOGL()).setCrossSection(model);
				((CrossSectionController) ((IViewJOGL) ((InternalInterfaceCrossSection) intFrame).getView()).getControllerJOGL()).init();
				intFrame.setTitle(model.getLabel());
				//((InsaneInterface) parent.getOwner()).addInternalFrame(intFrame);
				parent.addInternalFrame(intFrame);
				intFrame.toFront();
				intFrame.setTitle("INSANE " + InsaneProperties.getVersion() + " - " + ((InternalInterfaceCrossSection) intFrame).getModelName());
				// ((IViewJOGL) intFrame.getView()).getControllerJOGL().fit();
			}

		} else if (objAux instanceof DiscreteCrossSectionFile) {
			DiscreteCrossSectionModel model = ((DiscreteCrossSectionFile) objAux).getModel();

			model.setLabel(fileChooser.getSelectedFile().getName().replaceAll(".idcs", ""));

			if (ModelList.getModelList().containsKey(model.getLabel())) {
				ModelList.getModelList().remove(model.getLabel());
				ModelList.getModelList().put(model.getLabel(), model);
				InternalInterfaceDiscreteCrossSection intFrame = new InternalInterfaceDiscreteCrossSection();
				intFrame.setPath(path);
				intFrame.setModelName(modelName);
				intFrame.validate();
				
				((DiscreteCrossSectionView) intFrame.getView()).setViewStateJOGL(((DiscreteCrossSectionFile) objAux).getViewState());
				intFrame.setModel(model);
				//((DiscreteCrossSectionController) ((IViewJOGL) ((InternalInterfaceDiscreteCrossSection) intFrame).getView()).getControllerJOGL()).setModel(model);
				//((DiscreteCrossSectionController) ((IViewJOGL) ((InternalInterfaceDiscreteCrossSection) intFrame).getView()).getControllerJOGL()).init();
				intFrame.setTitle(model.getLabel());
				//((InsaneInterface) parent.getOwner()).addInternalFrame(intFrame);
				parent.addInternalFrame(intFrame);
				intFrame.toFront();
				intFrame.setTitle("INSANE " + InsaneProperties.getVersion() + " - " + ((InternalInterfaceDiscreteCrossSection) intFrame).getModelName());
			//	((IViewJOGL) intFrame.getView()).getControllerJOGL().fit();
				
				String message = "A model with same name was found and overrided!";
				JOptionPane.showMessageDialog(intFrame.getOwner(), message, "Warning", JOptionPane.INFORMATION_MESSAGE);

			} else {
				model.setLabel(fileChooser.getSelectedFile().getName().replaceAll(".idcs", ""));
				ModelList.getModelList().put(model.getLabel(), model);
				InternalInterfaceDiscreteCrossSection intFrame = new InternalInterfaceDiscreteCrossSection();
				intFrame.setPath(path);
				intFrame.setModelName(modelName);
				intFrame.validate();
				
				((DiscreteCrossSectionView) intFrame.getView()).setViewStateJOGL(((DiscreteCrossSectionFile) objAux).getViewState());
				intFrame.setModel(model);
				//((DiscreteCrossSectionController) ((IViewJOGL) ((InternalInterfaceDiscreteCrossSection) intFrame).getView()).getControllerJOGL()).setModel(model);
				//((DiscreteCrossSectionController) ((IViewJOGL) ((InternalInterfaceDiscreteCrossSection) intFrame).getView()).getControllerJOGL()).init();
				intFrame.setTitle(model.getLabel());
				
				//((InsaneInterface) parent.getOwner()).addInternalFrame(intFrame);
				parent.addInternalFrame(intFrame);
				intFrame.toFront();
				intFrame.setTitle("INSANE " + InsaneProperties.getVersion() + " - " + ((InternalInterfaceDiscreteCrossSection) intFrame).getModelName());
			 //	((IViewJOGL) intFrame.getView()).getControllerJOGL().fit();
			}

		} else if (objAux instanceof GeoJOGLFile) {
			GeoJOGLFile file = (GeoJOGLFile) objAux;

			HalfEdgeDataStructure dataStructure = file.getDataStructure();
			
			dataStructure.setId(fileChooser.getSelectedFile().getName().replaceAll(".igeo", ""));
			
			if (ModelList.getModelList().containsKey(dataStructure.getId())) {
				ModelList.getModelList().remove(dataStructure.getId());
				ModelList.getModelList().put(dataStructure.getId(), dataStructure);
				GeneralInternalInterfaceGeoJOGL intFrame = new GeneralInternalInterfaceGeoJOGL();
				intFrame.setPath(path);
				intFrame.setModelName(modelName);
				intFrame.validate();
				((IViewJOGL) intFrame.getView()).getControllerJOGL().setDataStructure(dataStructure);
				((IViewJOGL) intFrame.getView()).setViewStateJOGL(file.getViewState());
				//((InsaneInterface) parent.getOwner()).addInternalFrame(intFrame);
				parent.addInternalFrame(intFrame);
				intFrame.toFront();
				//intFrame.getView().getController().fit();

				String message = "A model with same name was found and overrided!";
				JOptionPane.showMessageDialog(intFrame.getOwner(), message, "Warning", JOptionPane.INFORMATION_MESSAGE);

			} else {
				dataStructure.setId(fileChooser.getSelectedFile().getName().replaceAll(".igeo", ""));
				ModelList.getModelList().put(dataStructure.getId(), dataStructure);
				GeneralInternalInterfaceGeoJOGL intFrame = new GeneralInternalInterfaceGeoJOGL();
				intFrame.setPath(path);
				intFrame.setModelName(modelName);
				intFrame.validate();
				((IViewJOGL) intFrame.getView()).getControllerJOGL().setDataStructure(dataStructure);
				((IViewJOGL) intFrame.getView()).setViewStateJOGL(file.getViewState());
				intFrame.setTitle(dataStructure.getId());
				//((InsaneInterface) parent.getOwner()).addInternalFrame(intFrame);
				parent.addInternalFrame(intFrame);
				intFrame.toFront();
				//((IViewJOGL) intFrame.getView()).getControllerJOGL().fit();
			}
		} else if (objAux instanceof MeshJOGLFile) {
			MeshJOGLFile file = (MeshJOGLFile) objAux;

			HalfEdgeDataStructure dataStructure = file.getDataStructure();
			
			dataStructure.setId(fileChooser.getSelectedFile().getName().replaceAll(".imesh", ""));
			
			if (ModelList.getModelList().containsKey(dataStructure.getId())) {
				ModelList.getModelList().remove(dataStructure.getId());
				ModelList.getModelList().put(dataStructure.getId(), dataStructure);
				InternalInterfaceUnidimensionalMesh intFrame = new InternalInterfaceUnidimensionalMesh();
				intFrame.setPath(path);
				intFrame.setModelName(modelName);
				intFrame.validate();
				((IViewJOGL) intFrame.getView()).getControllerJOGL().setDataStructure(dataStructure);
				((IViewJOGL) intFrame.getView()).setViewStateJOGL(file.getViewState());
				intFrame.setCombinable(file.getCombinable());
				//((InsaneInterface) parent.getOwner()).addInternalFrame(intFrame);
				parent.addInternalFrame(intFrame);
				intFrame.toFront();
				//((IViewJOGL) intFrame.getView()).getControllerJOGL().fit();

				String message = "A model with same name was found and overrided!";
				JOptionPane.showMessageDialog(intFrame.getOwner(), message, "Warning", JOptionPane.INFORMATION_MESSAGE);

			} else {
				dataStructure.setId(fileChooser.getSelectedFile().getName().replaceAll(".imesh", ""));
				ModelList.getModelList().put(dataStructure.getId(), dataStructure);
				InternalInterfaceUnidimensionalMesh intFrame = new InternalInterfaceUnidimensionalMesh();
				intFrame.setPath(path);
				intFrame.setModelName(modelName);
				intFrame.validate();
				((IViewJOGL) intFrame.getView()).getControllerJOGL().setDataStructure(dataStructure);
				((IViewJOGL) intFrame.getView()).setViewStateJOGL(file.getViewState());
				intFrame.setCombinable(file.getCombinable());
				intFrame.setTitle(dataStructure.getId());
				//((InsaneInterface) parent.getOwner()).addInternalFrame(intFrame);
				parent.addInternalFrame(intFrame);
				intFrame.toFront();
				//intFrame.getView().getController().fit();
			}
		} else if (objAux instanceof AttributesJOGLFile) {
			AttributesJOGLFile file = (AttributesJOGLFile) objAux;

			HalfEdgeDataStructure dataStructure = file.getDataStructure();
			
			dataStructure.setId(fileChooser.getSelectedFile().getName().replaceAll(".iatt", ""));
			
			if (ModelList.getModelList().containsKey(dataStructure.getId())) {
				ModelList.getModelList().remove(dataStructure.getId());
				ModelList.getModelList().put(dataStructure.getId(), dataStructure);
				GeneralInternalInterfaceAttributes intFrame = new GeneralInternalInterfaceAttributes();
				intFrame.setPath(path);
				intFrame.setModelName(modelName);
				intFrame.validate();
				intFrame.setCombinable(file.getCombinable());
				((IViewJOGL) intFrame.getView()).setViewStateJOGL(file.getViewState());
				((IViewJOGL) intFrame.getView()).getControllerJOGL().setDataStructure(dataStructure);
				(((IViewJOGL) ((GeneralInternalInterfaceAttributes) intFrame).getView()).getControllerJOGL()).init();
				//((InsaneInterface) parent.getOwner()).addInternalFrame(intFrame);
				parent.addInternalFrame(intFrame);
				intFrame.toFront();
				//((IViewJOGL) intFrame.getView()).getControllerJOGL().fit();

				String message = "A model with same name was found and overrided!";
				JOptionPane.showMessageDialog(intFrame.getOwner(), message, "Warning", JOptionPane.INFORMATION_MESSAGE);

			} else {
				dataStructure.setId(fileChooser.getSelectedFile().getName().replaceAll(".iatt", ""));
				ModelList.getModelList().put(dataStructure.getId(), dataStructure);
				GeneralInternalInterfaceAttributes intFrame = new GeneralInternalInterfaceAttributes();
				intFrame.setPath(path);
				intFrame.setModelName(modelName);
				intFrame.validate();
				intFrame.setCombinable(file.getCombinable());
				((IViewJOGL) intFrame.getView()).setViewStateJOGL(file.getViewState());
				((IViewJOGL) intFrame.getView()).getControllerJOGL().setDataStructure(dataStructure);
				(((IViewJOGL) ((GeneralInternalInterfaceAttributes) intFrame).getView()).getControllerJOGL()).init();
				
				intFrame.setTitle(dataStructure.getId());
				//((InsaneInterface) parent.getOwner()).addInternalFrame(intFrame);
				parent.addInternalFrame(intFrame);
				intFrame.toFront();
				//intFrame.getView().getController().fit();
			}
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
