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
package br.ufmg.dees.insane.ui.rich.prep.view.command;

import java.util.ResourceBundle;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.prep.GeoPrepModel;
import br.ufmg.dees.insane.model.prep.ModelList;
import br.ufmg.dees.insane.ui.rich.prep.view.InternalInterfacePrep;
import br.ufmg.dees.insane.ui.rich.prep.view.dialog.GeoModelListDialog;
import br.ufmg.dees.insane.ui.rich.prep.view.dialog.ModelNameDialog;

/**
 * The class creates a new geometric model.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since october 2006
 * @version 04/08/2007
 */

public class NewGeoModelCommand implements Command {

	private InsaneInterface frame;

//	*****************************************************************************
	/**
	 * This constructor receives frame.
	 */
	public NewGeoModelCommand(InsaneInterface parent)
	{
		this.frame = parent;
	}
				
//	*****************************************************************************

	/**
	 * Makes the model
	 */
	public void execute()
	{		
		ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", frame.getLocale());
		
		if (ModelList.geoModelList.size() == 0)
		{
			// Input the model and view name;
			ModelNameDialog dlg = new ModelNameDialog(frame);

			if (dlg.getOptionButton() == 0)
			{
				GeoPrepModel mdl = new GeoPrepModel();
				mdl.setName(dlg.getModelName());

				// makes the Intenal Frame
				InternalInterfacePrep newIntFrame = new InternalInterfacePrep();
				newIntFrame.setModel(mdl);
				newIntFrame.setTitle(bundle.getString("gIntFrameGeo") + dlg.getModelName() + " - v1");
				newIntFrame.setName("v1");

				mdl.addObserver(newIntFrame);
				frame.addInternalFrame(newIntFrame);
				ModelList.geoModelList.add(mdl);
				ModelList.geoModelList.add(mdl);
				frame.getStatusBar().addText(bundle.getString("cmdNew_msg1") + dlg.getModelName() + bundle.getString("cmdNew_msg2"));
			}
			else
			{
				this.frame.getStatusBar().addText(bundle.getString("cmdNew_msg3"));
			}
		}
		else
		{
			GeoModelListDialog dlg = new GeoModelListDialog(frame);
			dlg.setVisible(true);
		}

	}

//	****************************************************************************

	/**
	 * Impossible to undo - Not implemented.
	 */
	public void undo() {
	}

//	****************************************************************************

	/**
	 * Impossible to redo - Not implemented.
	 */
	public void redo() {
	}

//	****************************************************************************	
	/**
	 * @param frame the frame to set
	 */
	public void setFrame(InsaneInterface frame)
	{
		this.frame = frame;
	}

//	*****************************************************************************
}