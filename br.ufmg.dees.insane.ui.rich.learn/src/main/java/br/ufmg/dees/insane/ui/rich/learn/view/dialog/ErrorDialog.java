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

package br.ufmg.dees.insane.ui.rich.learn.view.dialog;

import java.util.ResourceBundle;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.ui.rich.learn.view.InternalInterfaceLearn;

/**
 * ErrorDialog is a class that displays a dialog.
 * @author Fernandez, Luiz Henrique & Pitangueira, Roque
 * @since January 2008
 */	
public class ErrorDialog {
	
	private InternalInterfaceLearn parent;
	private ResourceBundle bundle;
	
	/**
	 * The Constructor method for this class.
	 * @param parent A Internal Interface Learn.
	 */
	public ErrorDialog(InternalInterfaceLearn parent) {
		this.parent = parent;
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichLearn", parent.getOwner().getLocale());
	}
		
	/**
	 * The method that executes and prepares the dialog to be shown.
	 */
	public void execute() {
		JOptionPane.showMessageDialog(parent.getOwner(),
				bundle.getString("uiMsgError"),
				bundle.getString("uiErrorDialog"), 
				JOptionPane.ERROR_MESSAGE);
    }
}
