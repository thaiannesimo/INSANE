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
import java.io.FileInputStream;
import java.io.ObjectInputStream;

import javax.swing.JFileChooser;
import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.ExtensionFileFilter;
import br.ufmg.dees.insane.commons.view.ModelList;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.ui.rich.crossSection.InternalInterfaceCrossSection;
import br.ufmg.dees.insane.ui.rich.crossSection.controller.CrossSectionController;
import br.ufmg.dees.insane.ui.rich.crossSection.controller.DiscreteCrossSectionController;
import br.ufmg.dees.insane.ui.rich.crossSection.model.CrossSectionGeometricModel;

/**
 * This class is an implementation of the interface Command. It's unabled to undo or redo. Its
 * "execute" opens a stored model calling a file chooser to get the file.
 * @author Samuel Penna, Flavio Fonseca, Roque Pitangueira, Debora Cordeiro
 * @since 20/07/2009
 * @see gui.command.Command
 */
public class OpenCommand implements Command {

	private InternalInterfaceCrossSection parent;
	private JFileChooser fileChooser = new JFileChooser();
	private final ExtensionFileFilter filter = new ExtensionFileFilter("icss", "INSANE-CROSSECTION Files");
	private boolean validFile;

	/**
	 * Creates new OpenCommand and sets the FileFilter do FileChooser.
	 * @param parent The JFrame parent.
	 */
	public OpenCommand(InternalInterfaceCrossSection parent) {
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
		Object objAux = new Object();
		try {
			ObjectInputStream stream = new ObjectInputStream(new FileInputStream(fileChooser.getSelectedFile()));
			objAux = stream.readObject();
		} catch (Exception exc) {
			Toolkit.getDefaultToolkit().beep();
			JOptionPane.showMessageDialog(parent, "Couldn't open file!", "Error Message", JOptionPane.ERROR_MESSAGE);
		}

		if (objAux instanceof CrossSectionGeometricModel) {
			CrossSectionGeometricModel model = (CrossSectionGeometricModel) objAux;

			model.setLabel(fileChooser.getSelectedFile().getName().replaceAll(".icss", ""));

			if (ModelList.getModelList().containsKey(model.getLabel())) {
				ModelList.getModelList().remove(model.getLabel());
				ModelList.getModelList().put(model.getLabel(), model);
				InternalInterfaceCrossSection intFrame = new InternalInterfaceCrossSection();
				intFrame.validate();
				((CrossSectionController) ((IViewJOGL) ((InternalInterfaceCrossSection) parent).getView()).getControllerJOGL()).setCrossSection(model);
				((CrossSectionController) ((IViewJOGL) ((InternalInterfaceCrossSection) parent).getView()).getControllerJOGL()).init();
				intFrame.setTitle(model.getLabel());
				parent.getOwner().addInternalFrame(intFrame);
				intFrame.toFront();
				((IViewJOGL) intFrame.getView()).getControllerJOGL().fit();
				
				String message = "A model with same name was found and overrided!";
				JOptionPane.showMessageDialog(intFrame.getOwner(), message, "Warning", JOptionPane.INFORMATION_MESSAGE);

			} else {
				model.setLabel(fileChooser.getSelectedFile().getName().replaceAll(".icss", ""));
				ModelList.getModelList().put(model.getLabel(), model);
				InternalInterfaceCrossSection intFrame = new InternalInterfaceCrossSection();
				intFrame.validate();
				((CrossSectionController) ((IViewJOGL) ((InternalInterfaceCrossSection) intFrame).getView()).getControllerJOGL()).setCrossSection(model);
				((CrossSectionController) ((IViewJOGL) ((InternalInterfaceCrossSection) intFrame).getView()).getControllerJOGL()).init();
				intFrame.setTitle(model.getLabel());
				parent.getOwner().addInternalFrame(intFrame);
				
				((IViewJOGL) intFrame.getView()).getControllerJOGL().fit();
			}

//		} else if (objAux instanceof FileSave) {
//			PlotModel xyPlot = ((FileSave) objAux).getModel();
//			XYPlotViewState state = ((FileSave) objAux).getState();
//			InternalInterfaceXYPlot intFrame = new InternalInterfaceXYPlot();
//			intFrame.validate();
//			intFrame.setModel(xyPlot);
//			intFrame.getView().setViewState(state);
//			parent.getOwner().addInternalFrame(intFrame);
//			intFrame.toFront();
//			intFrame.getView().getController().fit();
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
