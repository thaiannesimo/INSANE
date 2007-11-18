/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2005
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.dees.ufmg.br/insane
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
package br.ufmg.dees.insane.ui.rich.learn.view.command;

import java.io.File;
import java.util.ResourceBundle;

import javax.swing.JFileChooser;
import javax.swing.JOptionPane;

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.assembler.FemAssembler;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.ExtensionFileFilter;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.femModel.FemModel;
import br.ufmg.dees.insane.persistence.PersistenceAsXML;
import br.ufmg.dees.insane.solution.SteadyState;
import br.ufmg.dees.insane.ui.rich.learn.view.InternalInterfaceLearn;

//********************************************************************************************************

/**
 * This class is an implementation of the interface Command.
 * It's unabled to undo or redo.
 * Its "execute" opens a stored model calling
 * a file chooser to get the file.
 *
 * @author Penna, Samuel & Fonseca, Flavio & Pitangueira, Roque
 * @since 04/07/2006
 * @see gui.command.Command
 */
public class ImportLearnCommand implements Command {

	private InsaneInterface owner; 
	private ResourceBundle bundle; 
	private JFileChooser fileChooser = new JFileChooser(); 
	private ExtensionFileFilter filter = new ExtensionFileFilter(new String[]{"xml"}, "INSANE Files"); 


//	********************************************************************************************************

	/**
	 * Creates new ImportXMLCommand
	 * and sets the FileFilter of FileChooser.
	 *
	 * @param parent The JFrame parent.
	 */
	public ImportLearnCommand(InsaneInterface owner) { 
		this.owner = owner; 
		fileChooser.setFileFilter(filter); 
	} 


//	********************************************************************************************************

	/**
	 * Calls the file chooser an encode the fem model as a XML file.
	 * @see gui.command.Command#execute()
	 */
	public void execute() { 
		fileChooser.setDialogTitle("Import XML"); 
		int retVal = fileChooser.showDialog(owner, "Import"); 
		if (retVal == JFileChooser.APPROVE_OPTION) { 
			//Getting the file name 
			String s = fileChooser.getSelectedFile().getName(); 
			//Getting the file extension 
			String ext = new String(); 
			int i = s.lastIndexOf('.'); 
			if (i > 0 && i < s.length() - 1) { 
				ext = s.substring(i+1).toLowerCase(); 
			} 
			//Comparing the extension 
			if (!ext.equals("xml")) { 
				s = s + ".xml"; 
				File file = fileChooser.getSelectedFile(); 
				//Changing the file in case of no good extensions 
				fileChooser.setSelectedFile(new File(file.getParent() + File.separator + s)); 
			} 
			
			InternalInterfaceLearn intFrame = new InternalInterfaceLearn(); 
			intFrame.getView().getViewState().setPath(fileChooser.getSelectedFile().getPath());
			intFrame.getView().getViewState().setName(fileChooser.getSelectedFile().getName());
			PersistenceAsXML persistence = new PersistenceAsXML(); 
			try { 
				persistence.fillInsaneFromFile(fileChooser.getSelectedFile().getPath()); 
			} catch (Exception e) { 
				// TODO Auto-generated catch block 
				e.printStackTrace(); 
			} 

			bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichLearn", owner.getLocale()); 
			int solve = JOptionPane.YES_OPTION; 

			if (!(persistence.getSolution() instanceof SteadyState)) { 
				solve = JOptionPane.showConfirmDialog(owner, 
						bundle.getString("uiMsg1OpenLearn")+"\n" 
						+ bundle.getString("uiMsg2OpenLearn") 
						+persistence.getSolution().getClass().getSimpleName() 
						+bundle.getString("uiMsg3OpenLearn")+"\n" 
						+ bundle.getString("uiMsg4OpenLearn"), 
						bundle.getString("uiMsgOpenLearn"), 
						JOptionPane.YES_NO_OPTION, 
						JOptionPane.WARNING_MESSAGE, 
						null); 
			} 

			if (solve == JOptionPane.YES_OPTION) { 
				FemModel model = (FemModel)persistence.getModel(); 
				Assembler a = new FemAssembler(); 
				a.setModel(model); 
				intFrame.setAssembler(a);
				intFrame.setTitle(fileChooser.getSelectedFile().getName().replaceAll(".learn", ""));
				this.owner.addInternalFrame(intFrame); 
			} 
		} 

	}


//	********************************************************************************************************

	/**
	 * Impossible to undo - not implemented.
	 */
	public void undo() {}

//	********************************************************************************************************

	/**
	 * Impossible to redo - not implemented.
	 */
	public void redo() {}

//	********************************************************************************************************

	public InsaneInterface getOwner() {
		return owner;
	}

//	********************************************************************************************************

	public void setOwner(InsaneInterface owner) {
		this.owner = owner;
	}

//	********************************************************************************************************
}