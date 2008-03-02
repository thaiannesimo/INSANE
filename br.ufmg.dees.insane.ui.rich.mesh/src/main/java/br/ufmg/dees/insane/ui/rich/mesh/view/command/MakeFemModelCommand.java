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

import java.util.ResourceBundle;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.femModel.FemModel;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;
import br.ufmg.dees.insane.parser.ParserMeshToFem;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;

/**
 * This class is a command to makes a FemModel.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 02/02/2008
 * @version 02/02/2008
 */
public class MakeFemModelCommand implements Command {

	private InternalInterfaceMesh	intFrame;
	private InsaneInterface			frame;
	private ResourceBundle			bundle;

// ****************************************************************************

	/**
	 * Default constructor.
	 * @param parent The InternalInterfaceMesh
	 */
	public MakeFemModelCommand(InternalInterfaceMesh parent) {
		this.intFrame = parent;
	}

// ****************************************************************************


	/** {@inheritDoc} */
	public void execute() {
		this.frame = (InsaneInterface) this.intFrame.getOwner();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());

		ModelDataCheck check = new ModelDataCheck(intFrame);

		if (check.getTotalError() != 0) {
			frame.getStatusBar().addText("\nVerifying the model data:");
			frame.getStatusBar().addText(check.getErrorReport());
			
			String msg = "Model's data:  errors found = [ " + check.getTotalError() + " ]." 
			+ " \nVerify the error report through the history.";
			frame.getStatusBar().addText(msg);
			JOptionPane.showMessageDialog(frame, msg, bundle.getString("dlgAlertMsg1"), JOptionPane.WARNING_MESSAGE);
		} else {
			String msg = "MeshModel ok.  Generating the FemModel...";
			frame.getStatusBar().addText(msg);
			
			MeshPrepModel meshModel = this.intFrame.getModel();

			// Verifying the Global Analysis Model
			String gAnModelId = meshModel.getGlobalAnalysisModel();
			
			if (!gAnModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg9"))) {
				ParserMeshToFem parser = new ParserMeshToFem(bundle, meshModel);
				
				if (parser.getParserErrorCont() == 0) {
					FemModel femModel = parser.getFemModel();
					intFrame.setFemModel(femModel);
					
					intFrame.updateMenuAndToolBarModel();
					
					msg = bundle.getString("cmdMakeFEM_msg1");
					frame.getStatusBar().addText(msg);
					JOptionPane.showMessageDialog(frame, msg, bundle.getString("dlgInfoMsg"), JOptionPane.INFORMATION_MESSAGE);
				} else {
					msg = "Parser error count = " + parser.getParserErrorCont();
					frame.getStatusBar().addText(msg);
					JOptionPane.showMessageDialog(frame, msg, bundle.getString("dlgAlertMsg1"), JOptionPane.WARNING_MESSAGE);
				}
			} else {
				msg = bundle.getString("cmdMakeFEM_msg2");
				frame.getStatusBar().addText(msg);
				JOptionPane.showMessageDialog(frame, msg, bundle.getString("dlgInfoMsg"), JOptionPane.INFORMATION_MESSAGE);
			}
		}
	}
	
// ****************************************************************************

	/**
	 * Impossible to undo - Not implemented.
	 */
	public void undo() {
	}

// ****************************************************************************

	/**
	 * Impossible to redo - Not implemented.
	 */
	public void redo() {
	}

// ****************************************************************************
}
