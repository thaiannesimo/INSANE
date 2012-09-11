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
package br.ufmg.dees.insane.ui.rich.geoJOGL.view.command;

import java.awt.Toolkit;
import java.io.File;
import java.io.FileOutputStream;
import java.io.ObjectOutputStream;
import java.util.ResourceBundle;

import javax.swing.JFileChooser;
import javax.swing.JInternalFrame;
import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.ExtensionFileFilter;
import br.ufmg.dees.insane.commons.InsaneProperties;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInternalInterface;
import br.ufmg.dees.insane.commons.view.ModelList;
import br.ufmg.dees.insane.commons.view.jogl.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.ui.rich.geoJOGL.FramedStaticLinearInternalInterfaceGeoJOGL;
import br.ufmg.dees.insane.ui.rich.geoJOGL.GeneralInternalInterfaceGeoJOGL;
import br.ufmg.dees.insane.ui.rich.geoJOGL.view.GeoJOGLFile;
import br.ufmg.dees.insane.ui.rich.geoJOGL.view.GeoJOGLViewState;

/**
 * This class is a implementation of the interface Command.
 * @author Samuel Penna, Roque Pitangueira, Carlos Belem
 * @see br.ufmg.dees.insane.commons.command.Command
 */
public class SaveFileGeoCommand implements Command {

	private final InsaneInternalInterface parent;
	private final JFileChooser fileChooser = new JFileChooser();
	private final ExtensionFileFilter filter = new ExtensionFileFilter("igeo", "INSANE-GEO Files");
	private ResourceBundle bundle;
	private boolean validFile;

	/**
	 * Creates new SaveFileCommand and sets the FileFilter do FileChooser.
	 * @param parent The JFrame parent.
	 */
	public SaveFileGeoCommand(JInternalFrame parent) {
		this.parent = (InsaneInternalInterface) parent;
		fileChooser.setFileFilter(filter);
	}

	/**
	 * Saves the current model accordding to ModelState name. If ModelState has its initial name it
	 * prompts a dialog to choose another name.
	 * @see gui.command.Command#execute()
	 */
	public void execute() {
		bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", parent.getLocale());
		if (this.parent instanceof GeneralInternalInterfaceGeoJOGL) {
			if (((IViewJOGL) ((GeneralInternalInterfaceGeoJOGL) this.parent).getView()).getControllerJOGL().getDataStructure() != null) {
				if (((GeneralInternalInterfaceGeoJOGL) this.parent).getPath().equals("")) {
					validFile = false;
					while (!validFile) {
						int retVal = fileChooser.showSaveDialog(parent);
						if (retVal == JFileChooser.APPROVE_OPTION) {
							// Getting the file name
							String s = fileChooser.getSelectedFile().getName();
							// Getting the file extension
							String ext = new String();
							int i = s.lastIndexOf('.');
							if (i > 0 && i < s.length() - 1) {
								ext = s.substring(i + 1).toLowerCase();
							}
							// Comparing the extension
							if (!ext.equals("igeo")) {
								s = s + ".igeo";
								File file = fileChooser.getSelectedFile();
								// Changing the file in case of no good extensions
								fileChooser.setSelectedFile(new File(file.getParent() + File.separator + s));
							}
							// Checks if the file exists
							if (fileChooser.getSelectedFile().exists()) {
								int value = 10;
								value = JOptionPane.showConfirmDialog(parent, "File \"" + fileChooser.getSelectedFile().getPath() + "\" exists.\nDo you want to replace it?", "Warning", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
								if (value == JOptionPane.YES_OPTION) {
									validFile = true;
								}
							} else {
								validFile = true;
							}
						} else {
							return;
						}
					}
					String modelName = fileChooser.getSelectedFile().getName();
					String path = fileChooser.getSelectedFile().getPath();
					this.parent.setModelName(modelName);
					this.parent.setPath(path);
					save();
				} else {
					String path = this.parent.getPath() + File.separator + this.parent.getModelName() + ".igeo";
					fileChooser.setSelectedFile(new File(path));
					save();
				}
				((IViewJOGL) ((GeneralInternalInterfaceGeoJOGL) this.parent).getView()).getDrawingAreaJOGL().display();
			}
		} else if (this.parent instanceof FramedStaticLinearInternalInterfaceGeoJOGL) {
			if (((IViewJOGL) ((FramedStaticLinearInternalInterfaceGeoJOGL) this.parent).getView()).getControllerJOGL().getDataStructure() != null) {
				if (((FramedStaticLinearInternalInterfaceGeoJOGL) this.parent).getPath().equals("")) {
					validFile = false;
					while (!validFile) {
						int retVal = fileChooser.showSaveDialog(parent);
						if (retVal == JFileChooser.APPROVE_OPTION) {
							// Getting the file name
							String s = fileChooser.getSelectedFile().getName();
							// Getting the file extension
							String ext = new String();
							int i = s.lastIndexOf('.');
							if (i > 0 && i < s.length() - 1) {
								ext = s.substring(i + 1).toLowerCase();
							}
							// Comparing the extension
							if (!ext.equals("igeo")) {
								s = s + ".igeo";
								File file = fileChooser.getSelectedFile();
								// Changing the file in case of no good extensions
								fileChooser.setSelectedFile(new File(file.getParent() + File.separator + s));
							}
							// Checks if the file exists
							if (fileChooser.getSelectedFile().exists()) {
								int value = 10;
								value = JOptionPane.showConfirmDialog(parent, "File \"" + fileChooser.getSelectedFile().getPath() + "\" exists.\nDo you want to replace it?", "Warning", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
								if (value == JOptionPane.YES_OPTION) {
									validFile = true;
								}
							} else {
								validFile = true;
							}
						} else {
							return;
						}
					}
					String modelName = fileChooser.getSelectedFile().getName();
					String path = fileChooser.getSelectedFile().getPath();
					this.parent.setModelName(modelName);
					this.parent.setPath(path);
					save();
				} else {
					if (ModelList.getModelList().containsKey(this.parent.getView().getControllerJOGL().getDataStructure().getId())) {
						String path = this.parent.getPath();
						fileChooser.setSelectedFile(new File(path));
						save();
					}
				}
				((IViewJOGL) ((FramedStaticLinearInternalInterfaceGeoJOGL) this.parent).getView()).getDrawingAreaJOGL().display();
			}
		}
	}

	/**
	 * Writes model on disc using a FileOutputStream and an ObjectOutputStream.
	 */
	private void save() {
		if (parent instanceof GeneralInternalInterfaceGeoJOGL) {
			try {
				FileOutputStream serialStream = new FileOutputStream(fileChooser.getSelectedFile());
				ObjectOutputStream stream = new ObjectOutputStream(serialStream);

				HalfEdgeDataStructure dataStructure = ((IViewJOGL) ((GeneralInternalInterfaceGeoJOGL) this.parent).getView()).getControllerJOGL().getDataStructure();
				GeoJOGLViewState viewState = (GeoJOGLViewState) ((IViewJOGL) ((GeneralInternalInterfaceGeoJOGL) this.parent).getView()).getViewStateJOGL();
				GeoJOGLFile file = new GeoJOGLFile(dataStructure, viewState);

				stream.writeObject(file);
				serialStream.flush();
				parent.setTitle("INSANE " + InsaneProperties.getVersion() + " - " + dataStructure.getId());
				JOptionPane.showMessageDialog(parent, bundle.getString("cmdSaveSavedFile"), "Info", 2);
				stream.close();
			} catch (Exception exc) {
				Toolkit.getDefaultToolkit().beep();
				JOptionPane.showMessageDialog(parent, "Couldn't save file!", "Error Message", JOptionPane.ERROR_MESSAGE);
			}
		} else if (parent instanceof FramedStaticLinearInternalInterfaceGeoJOGL) {
			try {
				FileOutputStream serialStream = new FileOutputStream(fileChooser.getSelectedFile());
				ObjectOutputStream stream = new ObjectOutputStream(serialStream);

				HalfEdgeDataStructure dataStructure = ((IViewJOGL) ((FramedStaticLinearInternalInterfaceGeoJOGL) this.parent).getView()).getControllerJOGL().getDataStructure();
				GeoJOGLViewState viewState = (GeoJOGLViewState) ((IViewJOGL) ((FramedStaticLinearInternalInterfaceGeoJOGL) this.parent).getView()).getViewStateJOGL();
				GeoJOGLFile file = new GeoJOGLFile(dataStructure, viewState);

				stream.writeObject(file);
				serialStream.flush();
				parent.setTitle("INSANE " + InsaneProperties.getVersion() + " - " + dataStructure.getId());
				JOptionPane.showMessageDialog(parent, bundle.getString("cmdSaveSavedFile"), "Info", 2);
				stream.close();
			} catch (Exception exc) {
				Toolkit.getDefaultToolkit().beep();
				JOptionPane.showMessageDialog(parent, "Couldn't save file!", "Error Message", JOptionPane.ERROR_MESSAGE);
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
