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
package br.ufmg.dees.insane.ui.rich.postp.view;

import java.awt.Color;
import java.awt.Font;
import java.io.Serializable;

import br.ufmg.dees.insane.commons.visualizable.Visualizable;

/**
 * A class representing the state of the model.
 * @author Samuel Penna, Roque Pitangueira
 * @since april 2005
 */
public class DiagramVisualizable implements Visualizable, Serializable {

	private static final long serialVersionUID = 1L;

	private Color color = Color.YELLOW;
	private String label = "";
	private Color labelColor = Color.RED;
	private String labelFontType = "Arial";
	private int labelSize = 10;
	private byte labelStyle = Font.PLAIN;
	private boolean isLabelOn = false;
	private boolean isOn = true;
	private String keyValue = "";
	private boolean isDiagramOnOff = false;

	/**
	 * The class constructor.
	 */
	public DiagramVisualizable() {
		
	}

	/** {@inheritDoc} */
	public void setDefault() {

	}
	
	/**
	 * The method return the color.
	 * @return the color
	 */
	public Color getColor() {
		return color;
	}

	/**
	 * The method sets the color to color.  
	 * @param color the color to set
	 */
	public void setColor(Color color) {
		this.color = color;
	}

	/**
	 * The method return the label.
	 * @return the label
	 */
	public String getLabel() {
		return label;
	}

	/**
	 * The method sets the label to label.  
	 * @param label the label to set
	 */
	public void setLabel(String label) {
		this.label = label;
	}

	/**
	 * The method return the labelColor.
	 * @return the labelColor
	 */
	public Color getLabelColor() {
		return labelColor;
	}

	/**
	 * The method sets the labelColor to labelColor.  
	 * @param labelColor the labelColor to set
	 */
	public void setLabelColor(Color labelColor) {
		this.labelColor = labelColor;
	}

	/**
	 * The method return the labelFontType.
	 * @return the labelFontType
	 */
	public String getLabelFontType() {
		return labelFontType;
	}

	/**
	 * The method sets the labelFontType to labelFontType.  
	 * @param labelFontType the labelFontType to set
	 */
	public void setLabelFontType(String labelFontType) {
		this.labelFontType = labelFontType;
	}

	/**
	 * The method return the labelSize.
	 * @return the labelSize
	 */
	public int getLabelSize() {
		return labelSize;
	}

	/**
	 * The method sets the labelSize to labelSize.  
	 * @param labelSize the labelSize to set
	 */
	public void setLabelSize(int labelSize) {
		this.labelSize = labelSize;
	}

	/**
	 * The method return the labelStyle.
	 * @return the labelStyle
	 */
	public byte getLabelStyle() {
		return labelStyle;
	}

	/**
	 * The method sets the labelStyle to labelStyle.  
	 * @param labelStyle the labelStyle to set
	 */
	public void setLabelStyle(byte labelStyle) {
		this.labelStyle = labelStyle;
	}

	/**
	 * The method return the isLabelOn.
	 * @return the isLabelOn
	 */
	public boolean isLabelOn() {
		return isLabelOn;
	}

	/**
	 * The method sets the isLabelOn to isLabelOn.  
	 * @param isLabelOn the isLabelOn to set
	 */
	public void setLabelOn(boolean isLabelOn) {
		this.isLabelOn = isLabelOn;
	}

	/**
	 * The method return the isOn.
	 * @return the isOn
	 */
	public boolean isOn() {
		return isOn;
	}

	/**
	 * The method sets the isOn to isOn.  
	 * @param isOn the isOn to set
	 */
	public void setOn(boolean isOn) {
		this.isOn = isOn;
	}

	/**
	 * The method return the keyValue.
	 * @return the keyValue
	 */
	public String getKeyValue() {
		return keyValue;
	}

	/**
	 * The method sets the keyValue to keyValue.  
	 * @param keyValue the keyValue to set
	 */
	public void setKeyValue(String keyValue) {
		this.keyValue = keyValue;
	}
	
	/** {@inheritDoc} */
	public void setIsOn(boolean isOn) {
		// TODO Auto-generated method stub

	}

	/**
	 * @return the isDiagramOnOff
	 */
	public boolean isDiagramOnOff() {
		return isDiagramOnOff;
	}

	/**
	 * @param isDiagramOnOff the isDiagramOnOff to set
	 */
	public void setDiagramOnOff(boolean isDiagramOnOff) {
		this.isDiagramOnOff = isDiagramOnOff;
	}

}
