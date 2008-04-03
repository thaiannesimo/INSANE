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
import br.ufmg.dees.insane.model.prep.geo.GeoPrepModel;
import br.ufmg.dees.insane.ui.rich.geo.view.InternalInterfaceGeo;
import br.ufmg.dees.insane.ui.rich.prep.view.ModelStateSaveFile;
import br.ufmg.dees.insane.ui.rich.prep.view.PrepViewState;

/**
 * This class is an implementation of the interface Command. It's unabled to undo or redo. Its "execute" opens a stored model calling a file chooser
 * to get the file.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 13/11/2006
 * @version 23/01/2008
 */
public class OpenCommand implements Command {

	private final InternalInterfaceGeo intFrame;
	private InsaneInterface frame;
	private final JFileChooser fileChooser = new JFileChooser();
	private final ExtensionFileFilter filter = new ExtensionFileFilter("geo", "INSANE-PREP Files");
	private boolean validFile;
	private ResourceBundle bundle;

	// *****************************************************************************

	/**
	 * Creates new OpenCommand and sets the FileFilter do FileChooser.
	 * @param parent The JFrame parent.
	 */
	public OpenCommand(InternalInterfaceGeo parent) {
		this.intFrame = parent;
	}

	// *****************************************************************************

	/**
	 * Calls the file chooser and opens a stored model.
	 * @see gui.command.AAAcommand#execute()
	 */
	public void execute() {
		this.frame = (InsaneInterface) intFrame.getOwner();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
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
					// {"cmdOpen_msg2", "O arquivo"}, {"cmdOpen_msg5", "n�o existe."},
					JOptionPane.showMessageDialog(frame, bundle.getString("cmdOpen_msg2") + " \"" + fileChooser.getSelectedFile().getPath() + "\" " + bundle.getString("cmdOpen_msg5"), bundle.getString("dlgErrorMsg"), JOptionPane.ERROR_MESSAGE);
				}
			} else {
				return;	
			}

		}

		//this.frame.setPath(fileChooser.getSelectedFile().getParent());
		
		Object objAux = new Object();
		try {
			ObjectInputStream stream = new ObjectInputStream(new FileInputStream(fileChooser.getSelectedFile()));
			objAux = stream.readObject();
		} catch (Exception exc) {
			Toolkit.getDefaultToolkit().beep();
			JOptionPane.showMessageDialog(frame, bundle.getString("cmdOpen_msg4"), bundle.getString("dlgErrorMsg"), JOptionPane.ERROR_MESSAGE);
		}

		if (objAux instanceof ModelStateSaveFile) {
			ModelStateSaveFile fileSaved = (ModelStateSaveFile) objAux;
			PrepViewState stateSaved = fileSaved.getState();
			GeoPrepModel modelToOpen = (GeoPrepModel) fileSaved.getModel();
			Boolean modelIsOpen = false;

			ListIterator<GeoPrepModel> it = ModelList.getGeoModelList().listIterator();
			while (it.hasNext()) {
				GeoPrepModel mdlOpened = it.next();
				if (modelToOpen.getName().equals(mdlOpened.getName())) {
					modelIsOpen = true;
				}
			}
			if (!modelIsOpen) {
				modelToOpen.setName(fileChooser.getSelectedFile().getName().replaceAll(".geo", ""));
				InternalInterfaceGeo newIntFrame = new InternalInterfaceGeo();
				newIntFrame.getView().setViewState(stateSaved);
				newIntFrame.getView().getDrawingArea().setBackground(stateSaved.getBgcolor());
				newIntFrame.getView().getDrawingArea().setGridColor(stateSaved.getGridColor());
				((PrepViewState) newIntFrame.getView().getViewState()).setAxisVisible(stateSaved.getAxisVisible());
				newIntFrame.validate();
				newIntFrame.setModel(modelToOpen);
				newIntFrame.setName("v1");
				newIntFrame.setTitle(bundle.getString("gIntFrameGeo") + modelToOpen.getName() + " - " + newIntFrame.getName());

				frame.addInternalFrame(newIntFrame);
				newIntFrame.toFront();

				modelToOpen.addObserver(newIntFrame);
				modelToOpen.setIsModified(false);
				modelToOpen.setHasFile(true);
				modelToOpen.setPath(fileChooser.getSelectedFile().getPath());
				
				frame.setMeshName(modelToOpen.getName());
				frame.setPath(fileChooser.getSelectedFile().getParent());
				
				System.out.println("OpenCommand >> File Name: " + frame.getMeshName());
				System.out.println("OpenCommand >> Path: " + frame.getPath());

				ModelList.getGeoModelList().add(modelToOpen);
				frame.nothingToUndo();
				frame.nothingToRedo();
				intFrame.getView().getViewState().setLimits(intFrame.getView().getViewState().getInitialLimits());
				intFrame.getView().getDrawingArea().setZoom(intFrame.getView().getViewState().getInitialLimits());
				intFrame.getView().getDrawingArea().repaint();
				// {"cmdOpen_msg1", "Arquivo aberto: "},
				frame.getStatusBar().addText(bundle.getString("cmdOpen_msg1") + modelToOpen.getPath());
			} else {
				// {"cmdOpen_msg2", "O arquivo"}, {"cmdOpen_msg3", "ja esta aberto."},
				String message = bundle.getString("cmdOpen_msg2") + "  [  " + modelToOpen.getName() + "  ]  " + bundle.getString("cmdOpen_msg3");
				frame.getStatusBar().addText(message);
				JOptionPane.showMessageDialog(frame, message, bundle.getString("dlgInfoMsg"), JOptionPane.INFORMATION_MESSAGE);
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
}

