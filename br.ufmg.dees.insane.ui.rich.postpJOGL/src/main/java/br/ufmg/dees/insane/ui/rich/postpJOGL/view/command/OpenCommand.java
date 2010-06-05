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
package br.ufmg.dees.insane.ui.rich.postpJOGL.view.command;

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
import br.ufmg.dees.insane.model.postp.PostpModel;
import br.ufmg.dees.insane.ui.rich.postpJOGL.InternalInterfacePostpJOGL;
import br.ufmg.dees.insane.ui.rich.postpJOGL.view.PostpFile;
import br.ufmg.dees.insane.util.plotModel.PlotModel;
import br.ufmg.dees.insane.xyplot.view.FileSave;
import br.ufmg.dees.insane.xyplot.view.InternalInterfaceXYZPlotJOGL;
import br.ufmg.dees.insane.xyplot.view.XYZPlotViewStateJOGL;

/**
 * This class is an implementation of the interface Command. It's unabled to undo or redo. Its
 * "execute" opens a stored model calling a file chooser to get the file.
 * @author Samuel Penna, Flavio Fonseca, Roque Pitangueira
 * @since 04/07/2006
 * @see gui.command.Command
 */
public class OpenCommand implements Command {

	private InternalInterfacePostpJOGL parent;
	private JFileChooser fileChooser = new JFileChooser();
	private ExtensionFileFilter filter = new ExtensionFileFilter("ipp", "INSANE-POSTP Files");
	private boolean validFile;

	/**
	 * Creates new OpenCommand and sets the FileFilter do FileChooser.
	 * @param parent The JFrame parent.
	 */
	public OpenCommand(InternalInterfacePostpJOGL parent) {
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

		if (objAux instanceof PostpFile) {
			PostpFile file = (PostpFile) objAux;

			PostpModel postpModel = file.getModel();

			postpModel.setLabel(fileChooser.getSelectedFile().getName().replaceAll(".ipp", ""));

			if (ModelList.getModelList().containsKey(postpModel.getLabel())) {
				ModelList.getModelList().remove(postpModel.getLabel());
				ModelList.getModelList().put(postpModel.getLabel(), postpModel);
				InternalInterfacePostpJOGL intFrame = new InternalInterfacePostpJOGL();
				intFrame.validate();
				intFrame.setPostpModel(postpModel);
				intFrame.setModel(postpModel.getStepList().get(0));
				intFrame.setTitle(postpModel.getLabel());
				((IViewJOGL) intFrame.getView()).setViewStateJOGL(file.getViewState());
				parent.getOwner().addInternalFrame(intFrame);
				intFrame.toFront();
				intFrame.getView().getController().fit();

				String message = "A model with same name was found and overrided!";
				JOptionPane.showMessageDialog(intFrame.getOwner(), message, "Warning", JOptionPane.INFORMATION_MESSAGE);

			} else {
				postpModel.setLabel(fileChooser.getSelectedFile().getName().replaceAll(".ipp", ""));
				ModelList.getModelList().put(postpModel.getLabel(), postpModel);
				InternalInterfacePostpJOGL intFrame = new InternalInterfacePostpJOGL();
				intFrame.validate();
				intFrame.setPostpModel(postpModel);
				intFrame.setModel(postpModel.getStepList().get(0));
				intFrame.setTitle(postpModel.getLabel());
				parent.getOwner().addInternalFrame(intFrame);
				intFrame.toFront();
				intFrame.getView().getController().fit();
			}

		} else if (objAux instanceof FileSave) {
			PlotModel xyPlot = ((FileSave) objAux).getModel();
			XYZPlotViewStateJOGL state = ((FileSave) objAux).getState();
			InternalInterfaceXYZPlotJOGL intFrame = new InternalInterfaceXYZPlotJOGL();
			intFrame.validate();
			intFrame.setModel(xyPlot);
			intFrame.getView().setViewStateJOGL(state);
			parent.getOwner().addInternalFrame(intFrame);
			intFrame.toFront();
			intFrame.getView().getController().fit();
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
