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
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.ui.rich.prep.view.InternalInterfacePrep;
import br.ufmg.dees.insane.ui.rich.prep.view.dialog.WorkPlaneDialog;

/**
 * This command sets the work plane at the drawing area.
 * @author  Ferreira, Reginaldo &  Pitangueira, Roque,
 * @since 08/08/2007
 * @version 08/08/2007
 */
public class SetWorkPlaneCommand implements Command {
	
	private InternalInterfacePrep intFrame;
	
//*****************************************************************************
	
	/** Creates new QuadCommand */
	public SetWorkPlaneCommand(InternalInterfacePrep parent) {
		this.intFrame = parent;
	}
	
//*****************************************************************************
	
	/** Execute method.*/
	public void execute() 
	{
		ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
		
		WorkPlaneDialog dlg = new WorkPlaneDialog(intFrame.getOwner());
		dlg.setVisible(true);
		
		if (dlg.getOptionButton() == 0 )
		{
			String msg1 = bundle.getString("cmdSetWorkPlane_msg1");
			String msg2 = "";
			String msg3 = "";

			DrawingArea da = intFrame.getView().getDrawingArea();

			switch (da.getWorkPlane())
			{
				case 1: // work plane = XY / Z = constant
					{ msg2 = " XY - Z= "; break; }
				case 2: // work plane = XZ / Y = constant
					{ msg2 = " XZ - Y=  "; break; }
				case 3: // work plane = YZ / X = constant
					{ msg2 = " YZ - X=  "; break; }
			}
			msg3 = "" + da.getFixedCoord();
			InternalInterfacePrep.getBtnWorkPlane().setText(msg1 + msg2 + msg3);
		}
	}
	
//*****************************************************************************
	
	/**
	 * Impossible to undo - not implemented.
	 */
	public void undo() {}
	
//*****************************************************************************
	
	/**
	 * Impossible to redo - not implemented.
	 */
	public void redo() {}
	
//*****************************************************************************
}
