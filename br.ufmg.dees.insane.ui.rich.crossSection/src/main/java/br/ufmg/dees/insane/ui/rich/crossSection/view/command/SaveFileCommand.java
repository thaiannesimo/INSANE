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
package br.ufmg.dees.insane.ui.rich.crossSection.view.command;

import java.awt.Toolkit;
import java.io.File;
import java.io.FileOutputStream;
import java.io.ObjectOutputStream;

import javax.swing.JFileChooser;
import javax.swing.JInternalFrame;
import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.InsaneProperties;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.ExtensionFileFilter;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.ui.rich.crossSection.InternalInterfaceCrossSection;
import br.ufmg.dees.insane.ui.rich.crossSection.InternalInterfaceDiscreteCrossSection;
import br.ufmg.dees.insane.ui.rich.crossSection.controller.CrossSectionController;

/**
 * This class is a implementation of the interface Command.
 * @author Samuel Penna, Roque Pitangueira, Debora Cordeiro
 * @see br.ufmg.dees.insane.commons.command.Command
 */
public class SaveFileCommand implements Command {

	private final JInternalFrame parent;
	private final JFileChooser fileChooser = new JFileChooser();
	private final ExtensionFileFilter filter = new ExtensionFileFilter("icss", "INSANE-CROSSECTION Files");
	private boolean validFile;

	/**
	 * Creates new SaveFileCommand and sets the FileFilter do FileChooser.
	 * @param parent The JFrame parent.
	 */
	public SaveFileCommand(JInternalFrame parent) {
		this.parent = parent;
		fileChooser.setFileFilter(filter);
	}

	/**
	 * Saves the current model accordding to ModelState name. If ModelState has its initial name it
	 * prompts a dialog to choose another name.
	 * @see gui.command.Command#execute()
	 */
	public void execute() {
		if (this.parent instanceof InternalInterfaceCrossSection) {
			if (((CrossSectionController) ((IViewJOGL) ((InternalInterfaceCrossSection) parent).getView()).getControllerJOGL()).getCrossSection() != null) {
				//if (((IViewJOGL) ((InternalInterfaceCrossSection) this.parent).getView()).getViewStateJOGL().getName() == "untitled.css") {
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
							if (!ext.equals("icss")) {
								s = s + ".icss";
								File file = fileChooser.getSelectedFile();
								// Changing the file in case of no good
								// extensions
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
					((IViewJOGL) ((InternalInterfaceCrossSection) this.parent).getView()).getViewStateJOGL().setName(fileChooser.getSelectedFile().getName());
					((IViewJOGL) ((InternalInterfaceCrossSection) this.parent).getView()).getViewStateJOGL().setPath(fileChooser.getSelectedFile().getPath());
					save();
//				} else {
//					fileChooser.setSelectedFile(new File(""));
//					save();
//				}
				((IViewJOGL) ((InternalInterfaceCrossSection) this.parent).getView()).getDrawingAreaJOGL().display();
			}
		} else if (this.parent instanceof InternalInterfaceDiscreteCrossSection) {
			if (((InternalInterfaceDiscreteCrossSection) this.parent).getModel() != null) {
				if (((InternalInterfaceDiscreteCrossSection) parent).getView().getViewState().getName().equals("untitled.css")) {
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
							if (!ext.equals("icss")) {
								s = s + ".icss";
								File file = fileChooser.getSelectedFile();
								// Changing the file in case of no good
								// extensions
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
					((InternalInterfaceDiscreteCrossSection) this.parent).getView().getViewState().setName(fileChooser.getSelectedFile().getName());
					((InternalInterfaceDiscreteCrossSection) this.parent).getView().getViewState().setPath(fileChooser.getSelectedFile().getPath());
					save();

				} else {
					fileChooser.setSelectedFile(new File(((InternalInterfaceDiscreteCrossSection) this.parent).getView().getViewState().getPath()));
					save();
				}
				((InternalInterfaceDiscreteCrossSection) this.parent).getView().getDrawingArea().repaint();
			}

		}
	}

	/**
	 * Writes model on disc using a FileOutputStream and an ObjectOutputStream.
	 */
	private void save() {
		if (parent instanceof InternalInterfaceCrossSection) {
			try {
				//((IViewJOGL) ((InternalInterfaceCrossSection) this.parent).getView()).getViewStateJOGL().setCurrentZoom(((IViewJOGL) ((InternalInterfaceCrossSection) this.parent).getView()).getDrawingAreaJOGL().getCurrentZoom());
				FileOutputStream serialStream = new FileOutputStream(fileChooser.getSelectedFile());
				ObjectOutputStream stream = new ObjectOutputStream(serialStream);
				stream.writeObject(((CrossSectionController) ((IViewJOGL) ((InternalInterfaceCrossSection) parent).getView()).getControllerJOGL()).getCrossSection());
				serialStream.flush();
				parent.setTitle("INSANE " + InsaneProperties.getVersion() + " - " + ((IViewJOGL) ((InternalInterfaceCrossSection) this.parent).getView()).getViewStateJOGL().getName());
			} catch (Exception exc) {
				Toolkit.getDefaultToolkit().beep();
				JOptionPane.showMessageDialog(parent, "Couldn't save file!", "Error Message", JOptionPane.ERROR_MESSAGE);
			}
		} else if (parent instanceof InternalInterfaceDiscreteCrossSection) {
			try {
				((InternalInterfaceDiscreteCrossSection) this.parent).getView().getViewState().setCurrentZoom(((InternalInterfaceDiscreteCrossSection) this.parent).getView().getDrawingArea().getCurrentZoom());
				FileOutputStream serialStream = new FileOutputStream(fileChooser.getSelectedFile());
				ObjectOutputStream stream = new ObjectOutputStream(serialStream);
				stream.writeObject(((InternalInterfaceDiscreteCrossSection) this.parent).getModel());
				serialStream.flush();
				parent.setTitle("INSANE " + InsaneProperties.getVersion() + " - " + ((InternalInterfaceDiscreteCrossSection) this.parent).getView().getViewState().getName());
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
