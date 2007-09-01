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
package br.ufmg.dees.insane.ui.rich.learn.learn_view.dialog;

import java.io.Serializable;

/**Indicates that an operation cannot be completed properly because of a mismatch in the sizes of object attributes.
*@author Fonseca, Flavio & Pitangueira, Roque
*@since May 2004
*/
public class DialogException extends RuntimeException implements Serializable {
	
	private static final long serialVersionUID = 1L;

//*****************************************************************************
	
	/**Create the exception object with default values.*/
	public DialogException() {
		ErrorDialog errorDlg = new ErrorDialog();
		errorDlg.execute();
	}
	
//*****************************************************************************
	
	/**Create the exception object that outputs a message.
	*@param str the message string to be output.
	*/
	public DialogException(String str) {
		super(str);
	}
	
//*****************************************************************************
}
