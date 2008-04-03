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
package br.ufmg.dees.insane.ui.rich.geo.view.command;

import java.awt.Toolkit;
import java.io.File;
import java.io.FileOutputStream;
import java.io.ObjectOutputStream;
import java.util.ResourceBundle;

import javax.swing.JFileChooser;
import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.dialogs.LimitsSettingsDialog;
import br.ufmg.dees.insane.commons.view.ExtensionFileFilter;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.prep.ModelList;
import br.ufmg.dees.insane.model.prep.geo.GeoPrepModel;
import br.ufmg.dees.insane.ui.rich.geo.view.InternalInterfaceGeo;
import br.ufmg.dees.insane.ui.rich.geo.view.dialog.GeoModelListDialog;

/**
 * The class creates a new geometric model.
 * 
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since october 2006
 * @version 03/04/2008
 */

public class NewGeoModelCommand implements Command {

	private InsaneInterface frame;
	private JFileChooser fileChooser;

// *****************************************************************************
	
	/**
	 * Default constructor.
	 * @param parent The InternalInterface
	 */
	public NewGeoModelCommand(InsaneInterface parent) {
		this.frame = parent;
	}

// *****************************************************************************

	/**
	 * Makes the model.
	 */
	public void execute() {
		ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", frame.getLocale());

		if (ModelList.getGeoModelList().size() == 0) {
			fileChooser = new JFileChooser();
			fileChooser.setSelectedFile(new File(bundle.getString("dlgModelName_msg1")));
			fileChooser.setFileFilter(new ExtensionFileFilter("geo", "INSANE-PREP Files"));
			fileChooser.setDialogTitle(bundle.getString("dlgModelName_msg0"));
			fileChooser.setApproveButtonText(bundle.getString("btnOk"));
			
			int optionButton = fileChooser.showDialog(frame, null);

			if (optionButton == JFileChooser.APPROVE_OPTION) {
				String modelName = fileChooser.getSelectedFile().getName();
					
				// Creating the model
				GeoPrepModel geoModel = new GeoPrepModel();
				geoModel.setName(modelName);
				ModelList.getGeoModelList().add(geoModel);

				// Making the Internal Frame.
				InternalInterfaceGeo newIntFrame = new InternalInterfaceGeo();
				newIntFrame.setModel(geoModel);
				newIntFrame.setTitle(bundle.getString("gIntFrameGeo") + geoModel.getName() + " - v1");
				newIntFrame.setName("v1");
				geoModel.addObserver(newIntFrame);
				frame.addInternalFrame(newIntFrame);

				// Saving the model.
				this.saveNewModel(geoModel);

				// Opening a dialog to set the limits.
				new LimitsSettingsDialog(newIntFrame);
			} else {
				this.frame.getStatusBar().addText(bundle.getString("cmdNew_msg3"));
			}
		} else {
			GeoModelListDialog dlg = new GeoModelListDialog(frame);
			dlg.setVisible(true);
		}
	}

// ****************************************************************************

	/**
	 * Saves the model.
	 * @param model GeoPrepModel
	 */
	private void saveNewModel(GeoPrepModel model) {
		File modelFile;
		String fileName = model.getName();

		// Getting the file extension
		String ext = new String();
		int i = fileName.lastIndexOf('.');
		if (i > 0 && i < fileName.length() - 1) {
			ext = fileName.substring(i + 1).toLowerCase();
		}

		// Comparing the extension
		if (!ext.equals("geo")) {
			fileName = fileName + ".geo";
			File file = fileChooser.getSelectedFile();
			file.mkdir();

			modelFile = new File(file.getPath() + File.separator + fileName);
			fileChooser.setSelectedFile(modelFile);
		}

		model.setHasFile(true);
		model.setIsModified(false);
		model.setName(fileChooser.getSelectedFile().getName());
		model.setPath(fileChooser.getSelectedFile().getPath());
		model.setFileParent(fileChooser.getSelectedFile().getParent());
		
		frame.setMeshName(fileChooser.getSelectedFile().getName().replace(".geo", ""));
		frame.setPath(fileChooser.getSelectedFile().getParent());
		
		System.out.println("NewGeoModelCommand >> File Name: " + frame.getMeshName());
		System.out.println("NewGeoModelCommand >> Path: " + frame.getPath());

		try {
			FileOutputStream serialStream = new FileOutputStream(fileChooser.getSelectedFile());
			ObjectOutputStream stream = new ObjectOutputStream(serialStream);
			stream.writeObject(model);
			serialStream.flush();
			frame.getStatusBar().addText("The model was saved at:  " + model.getPath());
		} catch (Exception exc) {
			Toolkit.getDefaultToolkit().beep();
			JOptionPane.showMessageDialog(frame, "Couldn't save file!", "Error Message", JOptionPane.ERROR_MESSAGE);
			frame.getStatusBar().addText("Error: the model wasn't save!");
		}
	}

	// ****************************************************************************

	/**
	 * Impossible to undo - Not implemented.
	 */
	public void undo() {
	}

	// ****************************************************************************

	/**
	 * Impossible to redo - Not implemented.
	 */
	public void redo() {
	}

	// ****************************************************************************
	/**
	 * @param frame
	 *            the frame to set
	 */
	public void setFrame(InsaneInterface frame) {
		this.frame = frame;
	}

	// *****************************************************************************
}