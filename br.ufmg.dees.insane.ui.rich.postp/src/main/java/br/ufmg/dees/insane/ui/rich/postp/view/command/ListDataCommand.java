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
package br.ufmg.dees.insane.ui.rich.postp.view.command;

import java.text.DecimalFormat;

import javax.swing.JInternalFrame;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InternalNotepad;
import br.ufmg.dees.insane.model.postp.oldPostpModel.OldPointModel;
import br.ufmg.dees.insane.model.postp.oldPostpModel.OldPostpModel;
import br.ufmg.dees.insane.model.postp.oldPostpModel.OldStepPostp;
import br.ufmg.dees.insane.ui.rich.postp.InternalInterfacePostp;

/**
 * Command to write the data of the current model in a txt document.
 * @author Samuel Silva Penna, Roque Pitangueira
 * @since December 2006
 */
public class ListDataCommand implements Command {

	private InternalInterfacePostp intFrame;

	/**
	 * The Constructor method for this class.
	 * @param parent The parent interface.
	 */
	public ListDataCommand(JInternalFrame parent) {
		this.intFrame = (InternalInterfacePostp) parent;
	}

	/** {@inheritDoc} */
	public void execute() {
		Thread r = new Thread() {
			@Override
			public void run() {
				intFrame = ((InternalInterfacePostp) (intFrame.getOwner()).getDesktop().getSelectedFrame());
				InternalNotepad window = new InternalNotepad();
				window.setParentModelTitle(intFrame.getPostpModel().getLabel());
				window.setCurrentThread(this);
				window.getTextArea().setText(getData(intFrame.getPostpModel()));
				window.setVisible(true);
				intFrame.getOwner().addInternalFrame(window);
				window.load();
			}
		};
		r.start();
	}
	
	/**
	 * Return the data of the current model.
	 * @param model The current model
	 * @return The data.
	 */
	private String getData(OldPostpModel model) {
		DecimalFormat numberFormat = new DecimalFormat();
		numberFormat.setDecimalSeparatorAlwaysShown(false);
		numberFormat.setGroupingUsed(true);
		numberFormat.setMaximumFractionDigits(15);
		numberFormat.setMinimumFractionDigits(15);

		String data = "";
		data += "-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------\n";
		data += "Model: " + model.getLabel() + "\n";
		data += "No. steps: " + (model.getStepList()).size() + "\n";
		for (int i = 0; i < model.getStepList().size(); i++) {
			data += "-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------\n";
			OldStepPostp step = model.getStepList().get(i);
			data += "Step: " + (i + 1) + "\n";

			data += "-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------\n";
			data += "Node" + "\t" + "coord X           " + "\t\t" + "coord Y           " + "\t\t" + "coord Z           " + "\t\t" + "State Variable X  " + "\t\t" + "State Variable Y  " + "\t\t" + "State Variable Z  " + "\n";
			data += "-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------\n";

			for (int j = 0; j < (step.getGeoPostpModelList().get(0)).getPoints().size(); j++) {

				OldPointModel p = (step.getGeoPostpModelList().get(0)).getPoints().get(j);

				String x = numberFormat.format(p.getX());
				String y = numberFormat.format(p.getY());
				String z = numberFormat.format(p.getZ());

				String stvX;
				String stvY;
				String stvZ;

				if (p.getValues().containsKey("Displacement-Dx")) {
					stvX = numberFormat.format(p.getValue("Displacement-Dx"));
				} else {
					stvX = numberFormat.format(0.0);
				}
				if (p.getValues().containsKey("Displacement-Dy")) {
					stvY = numberFormat.format(p.getValue("Displacement-Dy"));
				} else {
					stvY = numberFormat.format(0.0);
				}

				if (p.getValues().containsKey("Displacement-Dz")) {
					stvZ = numberFormat.format(p.getValue("Displacement-Dz"));
				} else {
					stvZ = numberFormat.format(0.0);
				}

				data += p.getLabel() + "\t" + x + "\t\t" + y + "\t\t" + z + "\t\t" + stvX + "\t\t" + stvY + "\t\t" + stvZ + "\n";
			}
			data += "\n\n";
		}
		return data;
	}

	/** {@inheritDoc} */
	public void undo() {

	}

	/** {@inheritDoc} */
	public void redo() {

	}

	/**The method return the getIntFrame.
	 * @return the intFrame
	 */
	public InternalInterfacePostp getIntFrame() {
		return intFrame;
	}

	/**The method sets the InternalInterfacePostp.
	 * @param intFrame the intFrame to set
	 */
	public void setIntFrame(InternalInterfacePostp intFrame) {
		this.intFrame = intFrame;
	}

}
