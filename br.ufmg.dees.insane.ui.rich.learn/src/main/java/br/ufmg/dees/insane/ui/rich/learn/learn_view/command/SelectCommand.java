/*
 * > /*
>  * INSANE - Interactive Structural Analysis Environment
>  *
>  * Copyright (C) 2003-2004
>  * Universidade Federal de Minas Gerais
>  * Escola de Engenharia
>  * Departamento de Engenharia de Estruturas
>  *
>  * Author's email :     insane@dees.ufmg.br
>  * Author's Website :   http://www.dees.ufmg.br/insane
>  *
>  * This program is free software; you can redistribute it and/or
>  * modify it under the terms of the GNU General Public License
>  * as published by the Free Software Foundation; either version 2
>  * of the License, or any later version.
>  *
>  * This program is distributed in the hope that it will be useful,
>  * but WITHOUT ANY WARRANTY; without even the implied warranty of
>  * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
>  * GNU General Public License for more details.
>  *
>  * You should have received a copy of the GNU General Public License
>  * along with this program; if not, write to the Free Software
>  * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-
> 1307, USA.
 *
 */

package br.ufmg.dees.insane.ui.rich.learn.learn_view.command;

import java.awt.Cursor;
import java.awt.Point;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.InternalInterfaceLearn;

//********************************************************************************************************
	
/**
 * This class is a implementation of the interface Command.
 * @author Penna, Samuel & Pitangueira, Roque
 * @see br.ufmg.dees.insane.commons.command.Commad
 */
public class SelectCommand implements Command {

	private InternalInterfaceLearn parent;

//********************************************************************************************************
		
	public SelectCommand(InternalInterfaceLearn parent) {
		this.parent = (InternalInterfaceLearn)parent;
		parent.getView().getDrawingArea().setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
	}

//********************************************************************************************************
		
	public void execute() {
		try{
			Point p = parent.getView().getDrawingArea().getViewPoint();
			parent.getView().getController().select(p);
			parent.getView().getDrawingArea().repaint();
		}catch (Exception e) {
		}
	}

//********************************************************************************************************
		
	public void undo(){

	}

//********************************************************************************************************
		
	public void redo(){

	}

//********************************************************************************************************
}