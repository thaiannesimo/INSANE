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
package br.ufmg.dees.insane.ui.rich.mesh.view.command;

import java.awt.Toolkit;
import java.io.File;
import java.io.FileInputStream;
import java.io.ObjectInputStream;
import java.util.ListIterator;
import java.util.ResourceBundle;

import javax.swing.JFileChooser;
import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.ExtensionFileFilter;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.prep.ModelList;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;
import br.ufmg.dees.insane.ui.rich.prep.view.ModelStateSaveFile;
import br.ufmg.dees.insane.ui.rich.prep.view.PrepViewState;

/**
 * This class is an implementation of the interface Command. It's unabled to
 * undo or redo. Its "execute" opens a stored model calling a file chooser to
 * get the file.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 13/11/2006
 * @version 19/05/2007
 */
public class OpenMeshModuleCommand implements Command {

	private final InsaneInterface		frame;
	private final JFileChooser			fileChooser	= new JFileChooser();
	private final ExtensionFileFilter	filter		= new ExtensionFileFilter("msh", "INSANE-PREP Files");
	private boolean						validFile;
	private final ResourceBundle		bundle;

	// *****************************************************************************

	/**
	 * Creates new OpenCommand and sets the FileFilter do FileChooser.
	 * @param parent The JFrame parent.
	 */
	public OpenMeshModuleCommand(InsaneInterface parent) {
		this.frame = parent;
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", frame.getLocale());
	}

	// *****************************************************************************

	/** Calls the file chooser and opens a stored model. */
	public void execute() {
		fileChooser.setFileFilter(filter);
		validFile = false;
		while (!validFile) {
			int retVal = fileChooser.showOpenDialog(frame);

			if (retVal == JFileChooser.APPROVE_OPTION) {
				// Checks if the file exists and is readable
				File file = fileChooser.getSelectedFile();
				if (file.exists() && file.isFile() && file.canRead()) {
					validFile = true;
				} else {
					JOptionPane.showMessageDialog(frame, "File \"" + fileChooser.getSelectedFile().getPath() + "\" doesn't exist.", "Error Message", JOptionPane.ERROR_MESSAGE);
				}
			} else {
				return;	
			}

		}
		
		Object objAux = new Object();
		try {
			ObjectInputStream stream = new ObjectInputStream(new FileInputStream(fileChooser.getSelectedFile()));
			objAux = stream.readObject();
		} catch (Exception exc) {
			Toolkit.getDefaultToolkit().beep();
			JOptionPane.showMessageDialog(frame, "Couldn't open file!", "Error Message", JOptionPane.ERROR_MESSAGE);
		}

		if (objAux instanceof ModelStateSaveFile) {
			ModelStateSaveFile fileSaved = (ModelStateSaveFile) objAux;
			PrepViewState stateSaved = fileSaved.getState();
			MeshPrepModel modelToOpen = (MeshPrepModel) fileSaved.getModel();
			Boolean modelIsOpen = false;

			ListIterator<MeshPrepModel> it = ModelList.getMeshModelList().listIterator();
			while (it.hasNext()) {
				MeshPrepModel mdlOpened = it.next();
				if (modelToOpen.getName().equals(mdlOpened.getName())) {
					modelIsOpen = true;
				}
			}
			if (!modelIsOpen) {
				modelToOpen.setName(fileChooser.getSelectedFile().getName().replaceAll(".msh", ""));
				InternalInterfaceMesh newIntFrame = new InternalInterfaceMesh();
				newIntFrame.getView().setViewState(stateSaved);
				newIntFrame.getView().getDrawingArea().setBackground(stateSaved.getBgcolor());
				newIntFrame.getView().getDrawingArea().setGridColor(stateSaved.getGridColor());
				newIntFrame.validate();
				newIntFrame.setMeshModel(modelToOpen);
				newIntFrame.setName("v1");
				newIntFrame.setTitle(bundle.getString("gIntFrameMesh") + modelToOpen.getName() + " - " + newIntFrame.getName());

//				String modelName = modelToOpen.getName();
//				int pos = modelName.indexOf("@");
//				String shortName = modelName.substring(0, pos);
//				System.out.println("Mesh Model short name: " + shortName);
//				frame.setMeshName(shortName);
				
				frame.setMeshName(modelToOpen.getName().replaceAll(".msh", ""));
				frame.setPath(modelToOpen.getFileParent());
				
				System.out.println("OpenMeshModuleCommand >> File Name: " + frame.getMeshName());
				System.out.println("OpenMeshModuleCommand >> Path: " + frame.getPath());
				
				frame.addInternalFrame(newIntFrame);
				newIntFrame.toFront();

				modelToOpen.addObserver(newIntFrame);
				modelToOpen.setIsModified(false);
				modelToOpen.setHasFile(true);
				modelToOpen.setPath(fileChooser.getSelectedFile().getPath());

				ModelList.getMeshModelList().add(modelToOpen);
				frame.nothingToUndo();
				frame.nothingToRedo();
				newIntFrame.getView().getViewState().setLimits(newIntFrame.getView().getViewState().getInitialLimits());
				newIntFrame.getView().getDrawingArea().setZoom(newIntFrame.getView().getViewState().getInitialLimits());
				newIntFrame.getView().getDrawingArea().repaint();
				frame.getStatusBar().addText(bundle.getString("cmdOpen_msg1") + modelToOpen.getPath());
			} else {
				String message = "The file  [  " + modelToOpen.getName() + "  ]  already is open.";
				frame.getStatusBar().addText(message);
				JOptionPane.showMessageDialog(frame, message, "Information Message", JOptionPane.INFORMATION_MESSAGE);
			}
		}
	}

	// ****************************************************************************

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

	// ****************************************************************************
} // end of this class

