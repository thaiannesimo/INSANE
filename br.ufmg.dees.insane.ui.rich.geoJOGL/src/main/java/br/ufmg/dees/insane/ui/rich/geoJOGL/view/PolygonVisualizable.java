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
package br.ufmg.dees.insane.ui.rich.geoJOGL.view;

import java.awt.Color;

import br.ufmg.dees.insane.commons.visualizable.Visualizable;

/**
 * @author Vilela, Carlos Henrique Belém
 */

public class PolygonVisualizable  implements Visualizable {

	private Color colorLine = new Color(255, 255, 0);
	private Color colorBody = new Color(255, 0 , 0);

	/**
	 * The default constructor. 
	 */
	public PolygonVisualizable() {
		
	}
	
	/**
	 * @return the colorLine
	 */
	public Color getColorLine() {
		return colorLine;
	}

	/**
	 * @param colorLine the colorLine to set
	 */
	public void setColorLine(Color colorLine) {
		this.colorLine = colorLine;
	}

	/**
	 * @return the colorBody
	 */
	public Color getColorBody() {
		return colorBody;
	}

	/**
	 * @param colorBody the colorBody to set
	 */
	public void setColorBody(Color colorBody) {
		this.colorBody = colorBody;
	}

	/** {@inheritDoc} */
	public Color getColor() {
		
		return null;
	}

	/** {@inheritDoc} */
	public String getLabel() {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public Color getLabelColor() {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public String getLabelFontType() {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public int getLabelSize() {
		// TODO Auto-generated method stub
		return 0;
	}

	/** {@inheritDoc} */
	public byte getLabelStyle() {
		// TODO Auto-generated method stub
		return 0;
	}

	/** {@inheritDoc} */
	public boolean isLabelOn() {
		return false;
	}

	/** {@inheritDoc} */
	public boolean isOn() {
		return true;
	}

	/** {@inheritDoc} */
	public void setColor(Color color) {
		// TODO Auto-generated method stub
		
	}

	/** {@inheritDoc} */
	public void setDefault() {
		// TODO Auto-generated method stub
		
	}

	/** {@inheritDoc} */
	public void setIsOn(boolean arg0) {
		// TODO Auto-generated method stub
		
	}

	/** {@inheritDoc} */
	public void setLabel(String arg0) {
		// TODO Auto-generated method stub
		
	}

	/** {@inheritDoc} */
	public void setLabelColor(Color arg0) {
		// TODO Auto-generated method stub
		
	}

	/** {@inheritDoc} */
	public void setLabelFontType(String arg0) {
		// TODO Auto-generated method stub
		
	}

	/** {@inheritDoc} */
	public void setLabelOn(boolean arg0) {
		// TODO Auto-generated method stub
		
	}

	/** {@inheritDoc} */
	public void setLabelSize(int arg0) {
		// TODO Auto-generated method stub
		
	}

	/** {@inheritDoc} */
	public void setLabelStyle(byte arg0) {
		// TODO Auto-generated method stub
		
	}



}
