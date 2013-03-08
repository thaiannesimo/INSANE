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
package br.ufmg.dees.insane.xyzPlotJOGL.view.command;

import java.awt.Toolkit;
import java.io.File;
import java.io.FileInputStream;
import java.io.ObjectInputStream;
import java.util.ArrayList;

import javax.swing.JFileChooser;
import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.ExtensionFileFilter;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.jogl.IViewJOGL;
import br.ufmg.dees.insane.util.plotModel.ISequence;
import br.ufmg.dees.insane.util.plotModel.PlotModel;
import br.ufmg.dees.insane.xyzPlotJOGL.view.FileSave;
import br.ufmg.dees.insane.xyzPlotJOGL.view.InternalInterfaceXYZPlotJOGL;
import br.ufmg.dees.insane.xyzPlotJOGL.view.XYZPlotViewStateJOGL;
import br.ufmg.dees.insane.xyzPlotJOGL.view.dialog.PlotModelCreator;

/**
 * This class is an implementation of the interface Command. It's unabled to undo or redo. Its "execute" opens a stored model calling a file chooser
 * to get the file.
 * @author Samuel Penna, Flavio Fonseca, Roque Pitangueira
 * @since 04/07/2006
 * @see gui.command.Command
 */
public class AddSequencesCommand implements Command {

	private final InternalInterfaceXYZPlotJOGL parent;
	private final JFileChooser fileChooser = new JFileChooser();
	private final ExtensionFileFilter filter = new ExtensionFileFilter("ipp", "INSANE-POSTP Files");
	private boolean validFile;

	/**
	 * Creates new OpenCommand and sets the FileFilter do FileChooser.
	 * @param parent The JFrame parent.
	 */
	public AddSequencesCommand(InternalInterfaceXYZPlotJOGL parent) {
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
			stream.close();
		} catch (Exception exc) {
			Toolkit.getDefaultToolkit().beep();
			JOptionPane.showMessageDialog(parent, "Couldn't open file!", "Error Message", JOptionPane.ERROR_MESSAGE);
		}

		if (parent.getModel() != null) {
			ArrayList<ISequence> currentSeqList = parent.getModel().getSequencesList();

			FileSave file = (FileSave) objAux;
			ArrayList<ISequence> seqList = file.getModel().getSequencesList();
			for (int i = 0; i < seqList.size(); i++) {
				currentSeqList.add(seqList.get(i));
			}
			
			parent.getModel().setSequencesList(currentSeqList);
			
			parent.setModel((parent).getModel());
			
			for (int i = 0; i < seqList.size(); i++) {
				((XYZPlotViewStateJOGL) (parent).getView().getViewStateJOGL()).addSequenceVisualizable(file.getState().getSequencesVisualizable(i));
			}
		} else {
			ArrayList<ISequence> currentSeqList = new ArrayList<ISequence>();

			FileSave file = (FileSave) objAux;
			ArrayList<ISequence> seqList = file.getModel().getSequencesList();
			for (int i = 0; i < seqList.size(); i++) {
				currentSeqList.add(seqList.get(i));
			}
			
			// Creating a XYPLot
			PlotModel model = PlotModelCreator.createPlotModelSequences(currentSeqList);
			
			InternalInterfaceXYZPlotJOGL xyPlotIntFrame = new InternalInterfaceXYZPlotJOGL();
			xyPlotIntFrame.setModel(model);
			xyPlotIntFrame.validate();
			xyPlotIntFrame.show();
			xyPlotIntFrame.setTitle("Values for: " + fileChooser.getSelectedFile().getName());

			parent.getOwner().addInternalFrame(xyPlotIntFrame);
		}

		((IViewJOGL) parent.getView()).getDrawingAreaJOGL().display();
		((IViewJOGL) parent.getView()).getDrawingAreaJOGL().recompose();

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
