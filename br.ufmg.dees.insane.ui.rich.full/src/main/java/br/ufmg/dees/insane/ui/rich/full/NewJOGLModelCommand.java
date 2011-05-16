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
import br.ufmg.dees.insane.ui.rich.geo.view.dialog.GeoModelListDialog;
import br.ufmg.dees.insane.ui.rich.geoJOGL.FramedStaticLinearInternalInterfaceGeoJOGL;
//import br.ufmg.dees.insane.ui.rich.geoJOGL.GeneralInternalInterfaceGeoJOGL;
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
				String path = fileChooser.getSelectedFile().getPath();
				frame.setPath(path);	
				
				/*GeneralInternalInterfaceGeoJOGL*/FramedStaticLinearInternalInterfaceGeoJOGL intFrame = new /*GeneralInternalInterfaceGeoJOGL*/FramedStaticLinearInternalInterfaceGeoJOGL();
				intFrame.setPath(path);
				intFrame.setModelName(modelName);
				
				frame.addInternalFrame(intFrame);
				((/*GeneralInternalInterfaceGeoJOGL*/FramedStaticLinearInternalInterfaceGeoJOGL)intFrame).getModel().setId(modelName);

				// Saving the model.
				save(intFrame, path, modelName);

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
	private void save(/*GeneralInternalInterfaceGeoJOGL*/FramedStaticLinearInternalInterfaceGeoJOGL parent, String path, String label) {
		if (parent instanceof /*GeneralInternalInterfaceGeoJOGL*/FramedStaticLinearInternalInterfaceGeoJOGL) {
			try {
				File modelFile = new File(path);
				modelFile.mkdir();
				
				FileOutputStream serialStream = new FileOutputStream(path + File.separator + label+".igeo");
				ObjectOutputStream stream = new ObjectOutputStream(serialStream);
				
				HalfEdgeDataStructure dataStructure = ((IViewJOGL) parent.getView()).getControllerJOGL().getDataStructure();
				GeoJOGLViewState viewState = (GeoJOGLViewState) ((IViewJOGL) parent.getView()).getViewStateJOGL();
				GeoJOGLFile geofile = new GeoJOGLFile(dataStructure, viewState);
								
				stream.writeObject(geofile);
				serialStream.flush();
				parent.setTitle("INSANE " + InsaneProperties.getVersion() + " - " + parent.getModelName());
			} catch (Exception exc) {
				Toolkit.getDefaultToolkit().beep();
				JOptionPane.showMessageDialog(parent, "Couldn't save file!", "Error Message", JOptionPane.ERROR_MESSAGE);
			}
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

	/**
	 * @param frame
	 *            the frame to set
	 */
	public void setFrame(InsaneInterface frame) {
		this.frame = frame;
	}

}
