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
package br.ufmg.dees.insane.ui.rich.mesh.view.command;

import java.io.File;

import javax.swing.JFileChooser;
import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.ExtensionFileFilter;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.persistence.PersistenceAsXML;
import br.ufmg.dees.insane.persistence.StepModel;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.solution.SteadyState;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;

/**
 * This class is an implementation of the interface Command. Its unabled to undo or redo. Its "execute" method encodes the current fem model as a XML
 * file in a given file.
 * @author Samuel Penna, Flavio Fonseca, Roque Pitangueira
 * @since 05/07/2006
 */
public class ExportXMLCommand implements Command {

	private final InternalInterfaceMesh parent;
	private final JFileChooser fileChooser = new JFileChooser();
	private final ExtensionFileFilter filter = new ExtensionFileFilter(new String[] { "xml" }, "XML Files");
	private boolean validFile;

	/** The Model of this persistence.*/
	private static Model model;

	/** The Solution of this persistence.*/
	private static Solution solution;

	private static String path = "";

	private static String fileName = "model";

	/**
	 * Creates new ExportXMLCommand and sets the FileFilter of FileChooser.
	 * @param parent The JFrame parent.
	 */
	public ExportXMLCommand(InternalInterfaceMesh parent) {
		this.parent = parent;
		fileChooser.setFileFilter(filter);
	}

	/**
	 * Calls the file chooser an encode the fem model as a XML file.
	 * @see gui.command.Command#execute()
	 */
	public void execute() {
		validFile = false;
		while (!validFile) {
			fileChooser.setDialogTitle("Export XML");
			int retVal = fileChooser.showDialog(parent, "Export");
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
				if (!ext.equals("xml")) {
					s = s + ".xml";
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
		try {
			StepModel stepModel = ((InsaneInterface) this.parent.getOwner()).getStepModel();
			if (stepModel == null) {
				model = this.parent.getFemModel();
				solution = new SteadyState();
			} else {

				model = stepModel.getModel();
				solution = stepModel.getSolution();

				if (solution == null) {
					solution = new SteadyState();
				}
			}
			PersistenceAsXML p = new PersistenceAsXML();
			p.init();
			p.setModel(model);
			p.setSolution(solution);
			p.fillFileFromModelInputData();
			p.serializeTreeIntoXMLDocument(fileChooser.getSelectedFile() + "");

		} catch (NullPointerException e) {
			System.out.print("Tilt 1");
		} catch (Exception e) {
			System.out.print("Tilt 2");
		}
		validFile = false;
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

	/**
	 * @return the path
	 */
	public static String getPath() {
		return path;
	}

	/**
	 * @param p the path to set
	 */
	public static void setPath(String p) {
		path = p;
	}

	/**
	 * @return the fileName
	 */
	public static String getFileName() {
		return fileName;
	}

	/**
	 * @param file the fileName to set
	 */
	public static void setFileName(String file) {
		fileName = file;
	}

}
