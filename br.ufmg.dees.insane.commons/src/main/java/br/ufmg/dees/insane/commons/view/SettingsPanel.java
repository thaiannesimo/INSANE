	/*
	 * INSANE - Interactive Structural Analysis Environment
	 * 
	 * Copyright (C) 2003-2006 Universidade Federal de Minas Gerais Escola de Engenharia Departamento de
	 * Engenharia de Estruturas
	 * 
	 * Author's email : insane@dees.ufmg.br Author's Website : http://www.dees.ufmg.br/insane
	 * 
	 * This program is free software; you can redistribute it and/or modify it under the terms of the
	 * GNU General Public License as published by the Free Software Foundation; either version 2 of the
	 * License, or any later version.
	 * 
	 * This program is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without
	 * even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
	 * General Public License for more details.
	 * 
	 * You should have received a copy of the GNU General Public License along with this program; if
	 * not, write to the Free Software Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA
	 * 02111-1307, USA.
	 * 
	 */

package br.ufmg.dees.insane.commons.view;

import javax.swing.JPanel;

/**
 * A class representing the settings panel
 * @author Fernandez, Luiz
 * @since September 2007
 */
public abstract class SettingsPanel extends JPanel{

	private String label = "";
	
	public String getLabel(){
		return label;
	};
	
	public void setLabel(String label){
		this.label = label;
	};
	
	public abstract void approvedPerform();

}
