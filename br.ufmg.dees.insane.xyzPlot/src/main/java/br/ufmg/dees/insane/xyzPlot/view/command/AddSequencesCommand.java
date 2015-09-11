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
package br.ufmg.dees.insane.xyzPlot.view.command;

import java.awt.Toolkit;
import java.io.File;
import java.io.FileInputStream;
import java.io.ObjectInputStream;
import java.util.ArrayList;
import java.util.Properties;

import javax.swing.JFileChooser;
import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.ExtensionFileFilter;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.SetPathLoadingFilesCommand;
import br.ufmg.dees.insane.commons.view.jogl.IViewJOGL;
import br.ufmg.dees.insane.util.plotModel.ISequence;
import br.ufmg.dees.insane.util.plotModel.PlotModel;
import br.ufmg.dees.insane.xyzPlot.view.FileSave;
import br.ufmg.dees.insane.xyzPlot.view.InternalInterfaceXYZPlotJOGL;
import br.ufmg.dees.insane.xyzPlot.view.XYZPlotViewStateJOGL;
import br.ufmg.dees.insane.xyzPlot.view.dialog.PlotModelCreator;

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
	private SetPathLoadingFilesCommand setPath;

	/**
	 * Creates new OpenCommand and sets the FileFilter do FileChooser.
	 * @param parent The JFrame parent.
	 */
	public AddSequencesCommand(InternalInterfaceXYZPlotJOGL parent) {
		this.parent = parent;
		fileChooser.setFileFilter(filter);
		setPath = new SetPathLoadingFilesCommand(this.parent.getOwner());
	}

	/**
	 * Calls the file chooser and opens a stored model.
	 * @see gui.command.Command#execute()
	 */
	public void execute() {
		validFile = false;
		while (!validFile) {
			fileChooser.setCurrentDirectory(new File(getPath()));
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
		String pathFile = fileChooser.getSelectedFile().getPath();
		Object objAux = new Object();
		try {
			ObjectInputStream stream = new ObjectInputStream(new FileInputStream(fileChooser.getSelectedFile()));
			objAux = stream.readObject();
			stream.close();
		} catch (Exception exc) {
			Toolkit.getDefaultToolkit().beep();
			JOptionPane.showMessageDialog(parent, "Couldn't open file!", "Error Message", JOptionPane.ERROR_MESSAGE);
		}

		setPath.setLastFolderPath(pathFile);
		setPath.execute();
		
		if (parent.getPlotModel() != null & parent.isShowing()) {
			ArrayList<ISequence> currentSeqList = parent.getPlotModel().getSequencesList();

			FileSave file = (FileSave) objAux;
			ArrayList<ISequence> seqList = file.getModel().getSequencesList();
			for (int i = 0; i < seqList.size(); i++) {
				currentSeqList.add(seqList.get(i));
			}
			
			parent.getPlotModel().setSequencesList(currentSeqList);
			
			parent.setPlotModel(parent.getPlotModel());
			
			for (int i = 0; i < seqList.size(); i++) {
				((XYZPlotViewStateJOGL) (parent).getView().getViewStateJOGL()).addSequenceVisualizable(file.getState().getSequencesVisualizable(i));
			}
			
//			InternalInterfaceXYZPlotJOGL xyPlotIntFrame = new InternalInterfaceXYZPlotJOGL();
//			xyPlotIntFrame.setPlotModel(model);
//			xyPlotIntFrame.validate();
//			xyPlotIntFrame.show();
//			xyPlotIntFrame.setTitle("Values for: " + fileChooser.getSelectedFile().getName());
			//parent.getOwner().addInternalFrame(parent);

//			parent.getOwner().addInternalFrame(xyPlotIntFrame);
			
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
			xyPlotIntFrame.setPlotModel(model);
			xyPlotIntFrame.validate();
			xyPlotIntFrame.show();
			xyPlotIntFrame.setTitle("Values for: " + fileChooser.getSelectedFile().getName());

			parent.getOwner().addInternalFrame(xyPlotIntFrame);
		}

		((IViewJOGL) parent.getView()).getDrawingAreaJOGL().display();
		((IViewJOGL) parent.getView()).getDrawingAreaJOGL().recompose();

	}

	/**
	 * Reads the Insane.properties file and returns the specified Locale. If there is an error
	 * reading the file, returns the system default Locale.
	 * @return The Locale specified in the properties file.
	 */
	public String getPath() {
		String aux = "";
		try {
			String userPath = System.getProperty("user.home");
			File insanePath = new File(userPath, ".insane");
			if (!insanePath.exists()) {
				insanePath.mkdir();
			}
			FileInputStream in = new FileInputStream(new File(insanePath, "Insane.path"));
			Properties p = new Properties();
			p.load(in);
			aux = p.getProperty("LoadingPath");
			if (aux.equals("default") || aux == null) {
				aux = "user.home";
			} 
			
		} catch (Exception e) {
			aux = "user.home";
		}
		return aux;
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
