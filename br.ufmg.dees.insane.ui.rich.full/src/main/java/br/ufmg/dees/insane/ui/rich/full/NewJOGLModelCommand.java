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
import java.io.FileOutputStream;
import java.io.ObjectOutputStream;
import java.util.ResourceBundle;

import javax.swing.JFileChooser;
import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.InsaneProperties;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.ExtensionFileFilter;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.dialog.DrawingAreaSettingsDialog;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.model.prep.ModelList;
import br.ufmg.dees.insane.model.prep.geo.GeoPrepModel;
import br.ufmg.dees.insane.ui.rich.geo.view.dialog.GeoModelListDialog;
import br.ufmg.dees.insane.ui.rich.geoJOGL.InternalInterfaceGeoJOGL;
import br.ufmg.dees.insane.ui.rich.geoJOGL.view.GeoJOGLFile;
import br.ufmg.dees.insane.ui.rich.geoJOGL.view.GeoJOGLViewState;

public class NewJOGLModelCommand implements Command {

	private InsaneInterface frame;
	private JFileChooser fileChooser;

	/**
	 * @param parent The InternalInterface
	 */
	public NewJOGLModelCommand(InsaneInterface parent) {
		this.frame = parent;
	}

	/**
	 * Makes the model.
	 */
	public void execute() {
		ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", frame.getLocale());

		if (ModelList.getGeoModelList().size() == 0) {
			fileChooser = new JFileChooser();
			String s = bundle.getString("dlgModelName_msg1");
			fileChooser.setSelectedFile(new File(s));
			fileChooser.setFileFilter(new ExtensionFileFilter("igeo", "INSANE-PREP Files"));
			fileChooser.setDialogTitle(bundle.getString("dlgModelName_msg0"));
			fileChooser.setApproveButtonText(bundle.getString("btnOk"));
			
			int optionButton = fileChooser.showDialog(frame, null);

			if (optionButton == JFileChooser.APPROVE_OPTION) {
				String modelName = fileChooser.getSelectedFile().getName();
				String path = fileChooser.getSelectedFile().getParent();
				frame.setPath(path);	
				
				InternalInterfaceGeoJOGL intFrame = new InternalInterfaceGeoJOGL();
				intFrame.setTitle(bundle.getString("gIntFrameGeo") + modelName + " - v1");
				intFrame.setName("v1");
				
				frame.addInternalFrame(intFrame);
				((InternalInterfaceGeoJOGL)intFrame).getModel().setId(modelName);
				
				((IViewJOGL) intFrame.getView()).getViewStateJOGL().setName(modelName);
				((IViewJOGL) intFrame.getView()).getViewStateJOGL().setPath(fileChooser.getSelectedFile().getPath());
				
//				// Creating the model
//				GeoPrepModel geoModel = new GeoPrepModel();
//				geoModel.setName(modelName);
//				ModelList.getGeoModelList().add(geoModel);

//				// Making the Internal Frame.
//				InternalInterfaceGeo newIntFrame = new InternalInterfaceGeo();
//				newIntFrame.setModel(geoModel);
//				newIntFrame.setTitle(bundle.getString("gIntFrameGeo") + geoModel.getName() + " - v1");
//				newIntFrame.setName("v1");
//				geoModel.addObserver(newIntFrame);
//				frame.addInternalFrame(newIntFrame);

				// Saving the model.
				save(intFrame);

				// Opening a dialog to set the limits.
				DrawingAreaSettingsDialog  dlg = new DrawingAreaSettingsDialog(intFrame);
				dlg.setVisible(true);
			} else {
				this.frame.getStatusBar().addText(bundle.getString("cmdNew_msg3"));
			}
		} else {
			GeoModelListDialog dlg = new GeoModelListDialog(frame);
			dlg.setVisible(true);
		}
	}

	/**
	 * Writes model on disc using a FileOutputStream and an ObjectOutputStream.
	 */
	private void save(InternalInterfaceGeoJOGL parent) {
		if (parent instanceof InternalInterfaceGeoJOGL) {
			try {
				File file = fileChooser.getSelectedFile();
				file.mkdir();
				
				File modelFile = new File(file.getPath() + File.separator + file.getName()+".igeo");
				fileChooser.setSelectedFile(modelFile);
				
				FileOutputStream serialStream = new FileOutputStream(fileChooser.getSelectedFile());
				ObjectOutputStream stream = new ObjectOutputStream(serialStream);
				
				HalfEdgeDataStructure dataStructure = ((IViewJOGL) parent.getView()).getControllerJOGL().getDataStructure();
				GeoJOGLViewState viewState = (GeoJOGLViewState) ((IViewJOGL) parent.getView()).getViewStateJOGL();
				GeoJOGLFile geofile = new GeoJOGLFile(dataStructure, viewState);
								
				stream.writeObject(geofile);
				serialStream.flush();
				parent.setTitle("INSANE " + InsaneProperties.getVersion() + " - " + ((IViewJOGL) parent.getView()).getViewStateJOGL().getName());
			} catch (Exception exc) {
				Toolkit.getDefaultToolkit().beep();
				JOptionPane.showMessageDialog(parent, "Couldn't save file!", "Error Message", JOptionPane.ERROR_MESSAGE);
			}
		}
	}
	
//	/**
//	 * Saves the model.
//	 * @param model GeoPrepModel
//	 */
//	private void saveNewModel(HalfEdgeDataStructure model) {
//		File modelFile;
//		String fileName = model.getName();
//
//		// Getting the file extension
//		String ext = new String();
//		int i = fileName.lastIndexOf('.');
//		if (i > 0 && i < fileName.length() - 1) {
//			ext = fileName.substring(i + 1).toLowerCase();
//		}
//
//		// Comparing the extension
//		if (!ext.equals("igeo")) {
//			fileName = fileName + ".igeo";
//			File file = fileChooser.getSelectedFile();
//			file.mkdir();
//
//			modelFile = new File(file.getPath() + File.separator + fileName);
//			fileChooser.setSelectedFile(modelFile);
//		}
//
//		model.setHasFile(true);
//		model.setIsModified(false);
//		model.setName(fileChooser.getSelectedFile().getName());
//		model.setPath(fileChooser.getSelectedFile().getPath());
//		model.setFileParent(fileChooser.getSelectedFile().getParent());
//
//		try {
//			FileOutputStream serialStream = new FileOutputStream(fileChooser.getSelectedFile());
//			ObjectOutputStream stream = new ObjectOutputStream(serialStream);
//			stream.writeObject(model);
//			serialStream.flush();
//			frame.getStatusBar().addText("The model was saved at:  " + model.getPath());
//		} catch (Exception exc) {
//			Toolkit.getDefaultToolkit().beep();
//			JOptionPane.showMessageDialog(frame, "Couldn't save file!", "Error Message", JOptionPane.ERROR_MESSAGE);
//			frame.getStatusBar().addText("Error: the model wasn't save!");
//		}
//	}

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

	/**
	 * @param frame
	 *            the frame to set
	 */
	public void setFrame(InsaneInterface frame) {
		this.frame = frame;
	}

}
