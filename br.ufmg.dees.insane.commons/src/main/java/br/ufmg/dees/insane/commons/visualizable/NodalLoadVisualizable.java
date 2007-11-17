/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 *
 * Author's email :     insane@dees.ufmg.br
 * Author's Website :   http://www.insane.dees.ufmg.br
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
 *
 */
package br.ufmg.dees.insane.commons.visualizable;

import java.awt.Color;
import java.awt.Font;
import java.io.Serializable;

/**
 * A class representing the visualization properties
 * @author Penna, Samuel & Pitangueira, Roque & Fern�ndez, Luiz
 * @since October 2007
 */
public class NodalLoadVisualizable implements Visualizable, Serializable{

    /**
     * Comment for <code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 1L;

    private Color color;
    private Color colorRX;
    private Color colorRY;
    private Color colorRZ;
    private Color colorMX;
    private Color colorMY;
    private Color colorMZ;
    private String label;
    private Color labelColor;
    private String labelFontType;
    private int labelSize;
    private byte labelStyle;
    private boolean isLabelOn;
    private boolean isOn;
    private boolean isStateOn;
    private Color stateColor;
    private byte labelPlace;
    
    public byte getLabelPlace() {
		return labelPlace;
	}

	public void setLabelPlace(byte labelPlace) {
		this.labelPlace = labelPlace;
	}

	/**
     * The class constructor
     */
    public NodalLoadVisualizable(){
    	setDefault();
    }
    
    public void setDefault() {
    	color = Color.BLUE;
    	label = "";
    	labelColor = Color.RED;
    	labelFontType = "Arial";
    	labelSize = 10;
    	labelStyle = Font.PLAIN;
    	isLabelOn = false;
    	isOn = false;
    	isStateOn = false;
    	stateColor = Color.GREEN;
        colorRX = Color.BLUE;
        colorRY = Color.RED;
        colorRZ = Color.GREEN;
        colorMX = Color.BLUE;
        colorMY = Color.RED;
        colorMZ = Color.GREEN;
        labelPlace = (byte)1;
    }

    public Color getColor() {
        return color;
    }

    public void setColor(Color color) {
        this.color = color;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public Color getLabelColor() {
        return labelColor;
    }

    public void setLabelColor(Color labelColor) {
        this.labelColor = labelColor;
    }

    public String getLabelFontType() {
        return labelFontType;
    }

    public void setLabelFontType(String labelFontType) {
        this.labelFontType = labelFontType;
    }

    public int getLabelSize() {
        return labelSize;
    }

    public void setLabelSize(int labelSize) {
        this.labelSize = labelSize;
    }

    public byte getLabelStyle() {
        return labelStyle;
    }

    public void setLabelStyle(byte labelStyle) {
        this.labelStyle = labelStyle;
    }

    public boolean isLabelOn() {
        return isLabelOn;
    }

    public void setLabelOn(boolean isLabelOn) {
        this.isLabelOn = isLabelOn;
    }

    public boolean isOn() {
        return isOn;
    }

    public void setIsOn(boolean isOn) {
        this.isOn = isOn;
    }

    public Color getStateColor() {
        return stateColor;
    }

    public void setStateColor(Color stateColor) {
        this.stateColor = stateColor;
    }

    public boolean isStateOn() {
        return isStateOn;
    }

    public void setStateOn(boolean isStateOn) {
        this.isStateOn = isStateOn;
    }

	public Color getColorRX() {
		return colorRX;
	}

	public void setColorRX(Color colorRX) {
		this.colorRX = colorRX;
	}

	public Color getColorRY() {
		return colorRY;
	}

	public void setColorRY(Color colorRY) {
		this.colorRY = colorRY;
	}

	public Color getColorRZ() {
		return colorRZ;
	}

	public void setColorRZ(Color colorRZ) {
		this.colorRZ = colorRZ;
	}

	public Color getColorMX() {
		return colorMX;
	}

	public void setColorMX(Color colorMX) {
		this.colorMX = colorMX;
	}

	public Color getColorMY() {
		return colorMY;
	}

	public void setColorMY(Color colorMY) {
		this.colorMY = colorMY;
	}

	public Color getColorMZ() {
		return colorMZ;
	}

	public void setColorMZ(Color colorMZ) {
		this.colorMZ = colorMZ;
	}

}//End Of This Class