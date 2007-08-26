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
package br.ufmg.dees.insane.ui.rich.learn.learn_view.displacements_command;

import java.awt.Cursor;
import java.util.ResourceBundle;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.SelectCommand;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.ui.rich.learn.learn_controller.EquationsComposer;
import br.ufmg.dees.insane.ui.rich.learn.learn_controller.GaussComposer;
import br.ufmg.dees.insane.ui.rich.learn.learn_controller.LearnController;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.InternalInterfaceLearn;

//********************************************************************************************************

/**
*
* @author Moreira, Renata & Pitangueira, Roque
* @since May 2005
*/

public class SetMatricialShapeCommand implements Command, Cloneable{
	
	private InternalInterfaceLearn parent;

//********************************************************************************************************
			
	/** Creates new SetElmAttributesCommand */
	public SetMatricialShapeCommand(InternalInterfaceLearn parent) {
		this.parent = parent;
	}

//********************************************************************************************************
			
	/** Execute method. */
	public void execute() {
		ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichLearn", parent.getOwner().getLocale());
		
		((InsaneInterface)parent.getOwner()).getStatusBar().addText(bundle.getString("uiCmdMatricialShape"));
		
		((LearnController)parent.getView().getController()).removeComposer(EquationsComposer.EQUATIONS_COMPOSER);
		((LearnController)parent.getView().getController()).removeComposer(GaussComposer.GAUSS_COMPOSER);
		GaussComposer gaussComposer = new GaussComposer(parent.getView(),parent.getAssembler());
		((LearnController)parent.getView().getController()).addComposer(gaussComposer);
		parent.getView().getController().compose();
		parent.getView().getDrawingArea().repaint();
    	
		parent.getView().getDrawingArea().setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
		parent.getView().getController().unSelectAll();
		parent.getView().getDrawingArea().setRightClickedCommand(new MatricialShapeCommand(parent));
		parent.getView().getDrawingArea().setClickedCommand(new SelectCommand(parent));
		
	}

//********************************************************************************************************
			
	/** Impossible to undo - not implemented. */
	public void undo() {
	}

//********************************************************************************************************
			
	/** Impossible to redo - not implemented. */
	public void redo() {
	}

//********************************************************************************************************
		
	/** Clone method. */
	@Override
	public Object clone() {
		return null;
	}

//********************************************************************************************************
}

