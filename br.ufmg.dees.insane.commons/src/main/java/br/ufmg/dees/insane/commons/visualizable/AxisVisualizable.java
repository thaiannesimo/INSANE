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
package br.ufmg.dees.insane.commons.visualizable;

import java.awt.Color;
import java.awt.Font;
import java.io.Serializable;

/**
 * A class representing the visualization properties.
 * @author Penna, Samuel & Pitangueira, Roque & Fernandez, Luiz
 * @since October 2007
 */
public class AxisVisualizable implements Visualizable, Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private Color color;
	private String label;
	private Color labelColor;
	private String labelFontType;
	private int labelSize;
	private byte labelStyle;
	private boolean isLabelOn;
	private boolean isOn;
	
	/**
     * The class constructor.
     */
    public AxisVisualizable() {
    	setDefault();
    }
	
    /** {@inheritDoc} */
	@Override
	public void setDefault() {
		color = Color.YELLOW;
    	label = "";
    	labelColor = Color.RED;
    	labelFontType = "Arial";
    	labelSize = 10;
    	labelStyle = Font.PLAIN;
    	isLabelOn = false;
    	isOn = false;
	}
	
	/** {@inheritDoc} */
	@Override
	public Color getColor() {
		return color;
	}

	/** {@inheritDoc} */
	@Override
	public String getLabel() {
		return label;
	}

	/** {@inheritDoc} */
	@Override
	public Color getLabelColor() {
		return labelColor;
	}

	/** {@inheritDoc} */
	@Override
	public String getLabelFontType() {
		return labelFontType;
	}

	/** {@inheritDoc} */
	@Override
	public int getLabelSize() {
		return labelSize;
	}

	/** {@inheritDoc} */
	@Override
	public byte getLabelStyle() {
		return labelStyle;
	}

	/** {@inheritDoc} */
	@Override
	public boolean isLabelOn() {
		return isLabelOn;
	}

	/** {@inheritDoc} */
	@Override
	public boolean isOn() {
		return isOn;
	}

	/** {@inheritDoc} */
	@Override
	public void setColor(Color color) {
		this.color = color;
	}

	/** {@inheritDoc} */
	@Override
	public void setIsOn(boolean isOn) {
		this.isOn = isOn;
	}

	/** {@inheritDoc} */
	@Override
	public void setLabel(String label) {
		this.label = label;
	}

	/** {@inheritDoc} */
	@Override
	public void setLabelColor(Color color) {
		this.labelColor = color;
	}

	/** {@inheritDoc} */
	@Override
	public void setLabelFontType(String font) {
		this.labelFontType = font;
	}

	/** {@inheritDoc} */
	@Override
	public void setLabelOn(boolean isOn) {
		this.isLabelOn = isOn;
	}

	/** {@inheritDoc} */
	@Override
	public void setLabelSize(int size) {
		this.labelSize = size;
	}

	/** {@inheritDoc} */
	@Override
	public void setLabelStyle(byte style) {
		this.labelStyle = style;
	}

}
