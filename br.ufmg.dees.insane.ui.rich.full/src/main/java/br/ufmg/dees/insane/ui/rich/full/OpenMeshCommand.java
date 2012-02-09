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

import br.ufmg.dees.insane.commons.ExtensionFileFilter;
import br.ufmg.dees.insane.commons.InsaneProperties;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.ModelList;
import br.ufmg.dees.insane.commons.view.jogl.IViewJOGL;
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
 * "execute" opens a mesh model calling a file chooser to get the file.
 * @author Jale Nassrrlh
 * @since 20/11/2011
 * @see gui.command.Command
 */
public class OpenMeshCommand implements Command {

	private InsaneInterface parent;
	private JFileChooser fileChooser = new JFileChooser();
	private final ExtensionFileFilter filter = new ExtensionFileFilter("imesh", "INSANE-MESH Files");
	private boolean validFile;

	/**
	 * Creates new OpenCommand and sets the FileFilter do FileChooser.
	 * @param parent The JFrame parent.
	 */
	public OpenMeshCommand(InsaneInterface parent) {
		this.parent = parent;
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

		if (objAux instanceof MeshJOGLFile) {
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
				parent.addInternalFrame(intFrame);
				parent.getItemSave().setVisible(true);
				parent.getItemSaveAs().setVisible(true);
				intFrame.toFront();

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
				parent.addInternalFrame(intFrame);
				parent.getItemSave().setVisible(true);
				parent.getItemSaveAs().setVisible(true);
				intFrame.toFront();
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