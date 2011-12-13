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

package br.ufmg.dees.insane.ui.rich.attributes.view.command;

import java.io.File;

import javax.swing.JFileChooser;
import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.ExtensionFileFilter;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.persistence.PersistenceHalfEdgeAsXML;
import br.ufmg.dees.insane.ui.rich.attributes.GFEMInternalInterfaceAttributes;

/**
 * This class is an implementation of the interface Command. It's unabled to undo or redo. Its
 * "execute" method fills the current fem model with the data from a XML file in a given file.
 * 
 * @author Samuel Penna, Roque Pitangueira
 * @since 19/10/2008
 */

public class ImportGfemXMLCommand implements Command {

	private InsaneInterface owner;
	private JFileChooser fileChooser = new JFileChooser();
	private ExtensionFileFilter filter = new ExtensionFileFilter(new String[] { "xml" }, "INSANE Files");
	// private PostpModel postpModelMesh;
	private boolean validFile;

	/**
	 * Creates new ImportXMLCommand and sets the FileFilter of FileChooser.
	 * 
	 * @param parent The JFrame parent.
	 */
	public ImportGfemXMLCommand(InsaneInterface parent) {
		this.owner = parent;
		fileChooser.setFileFilter(filter);
	}

	/**
	 * The constructor of this class.
	 * @param parent prent
	 * @param path path
	 * @param modelName model label.
	 */
	public ImportGfemXMLCommand(InsaneInterface parent, String path, String modelName) {
		this.owner = parent;
		this.fileChooser.setFileFilter(filter);
	}

	/**
	 * Calls the file chooser an encode the fem model as a XML file.
	 * 
	 * @throws Exception
	 */
	
	public void execute() {
		validFile = false;
		while (!validFile) {
			int retVal = fileChooser.showOpenDialog(owner);
			if (retVal == JFileChooser.APPROVE_OPTION) {
				// Checks if the file exists and is readable
				File file = fileChooser.getSelectedFile();
				System.out.println(file.getAbsolutePath());
				System.out.println(file.getName());
				
				
				File file2 = fileChooser.getCurrentDirectory();
				System.out.println(file2.getParent());
				System.out.println(file2.getPath());
				System.out.println(file2.getParentFile());
				System.out.println(file2.getAbsolutePath());
				System.out.println(file2.getName());
				
				if (file.exists() && file.isFile() && file.canRead()) {
					validFile = true;
				} else {
					JOptionPane.showMessageDialog(owner, "File \"" + fileChooser.getSelectedFile().getPath() + "\" doesn't exist.", "Error Message", JOptionPane.ERROR_MESSAGE);
				}
			} else {
				return;
			}
		}

		PersistenceHalfEdgeAsXML p = new PersistenceHalfEdgeAsXML();
		HalfEdgeDataStructure hemodel = new HalfEdgeDataStructure();
		try {
			String pathFile = "";
			pathFile = fileChooser.getSelectedFile().getAbsolutePath();

			p.fillInsaneFromFile(pathFile);
			hemodel = p.getHeModel();
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		GFEMInternalInterfaceAttributes intFrame = new GFEMInternalInterfaceAttributes();
		intFrame.setPath(fileChooser.getSelectedFile().getPath());
		intFrame.setModelName(fileChooser.getSelectedFile().getName());
		intFrame.validate();
		
//		PostpModel postpModel = new PostpModel();
//		StepPostp step = new StepPostp();
//		step.setLabel(fileChooser.getSelectedFile().getName());
//		step.setModel(hemodel);
//		postpModel.getModelList().add(step);
//		intFrame.setPostpModel(postpModel);
		
		intFrame.setModel(hemodel);
		intFrame.setInitialInterface();
		intFrame.setTitle(intFrame.getLabel()+"-"+hemodel.getId());
		this.owner.addInternalFrame(intFrame);
		intFrame.toFront();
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
