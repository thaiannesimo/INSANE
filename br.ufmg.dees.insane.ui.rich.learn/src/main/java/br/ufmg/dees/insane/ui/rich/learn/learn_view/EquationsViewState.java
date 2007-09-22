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

package br.ufmg.dees.insane.ui.rich.learn.learn_view;

import java.awt.Color;
import java.awt.Font;
import java.io.Serializable;

/**
 * A class representing the state of the face's model.
 * @author	Ferreira, Reginaldo & Pitangueira, Roque
 * @since   11/04/2007
 */
public class EquationsViewState implements Serializable {

	private static final long serialVersionUID = 1L;
	
	//referring to draw 
	private Color	loadXColor;
	private Color	loadYColor;
	private Color	loadZColor;
	
	//referring to label 
	private boolean labelOn;
	private byte 	labelPlace;
	private int 	labelSize;
	private byte  	labelStyle;
	private String 	labelFont;
	private Color 	labelColor;
	
	/**
     * The class constructor 
     */
    public EquationsViewState() {
    	setDefault();
    }
    
    public void setDefault() {
    	//referring to draw 
    	loadXColor = Color.BLUE;
    	loadYColor = Color.RED;
    	loadZColor = Color.GREEN;
    	
    	//referring to label 
    	labelOn = true;
    	labelPlace = (byte)1;
    	labelSize = 13;
    	labelStyle = Font.PLAIN;
    	labelFont = "Arial";
    	labelColor = Color.RED;
    }

	public boolean isLabelOn() {
		return labelOn;
	}

	public void setLabelOn(boolean labelOn) {
		this.labelOn = labelOn;
	}

	public byte getLabelPlace() {
		return labelPlace;
	}

	public void setLabelPlace(byte labelPlace) {
		this.labelPlace = labelPlace;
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

	public String getLabelFont() {
		return labelFont;
	}

	public void setLabelFont(String labelFont) {
		this.labelFont = labelFont;
	}

	public Color getLabelColor() {
		return labelColor;
	}

	public void setLabelColor(Color labelColor) {
		this.labelColor = labelColor;
	}

	public Color getLoadXColor() {
		return loadXColor;
	}

	public void setLoadXColor(Color loadXColor) {
		this.loadXColor = loadXColor;
	}

	public Color getLoadYColor() {
		return loadYColor;
	}

	public void setLoadYColor(Color loadYColor) {
		this.loadYColor = loadYColor;
	}

	public Color getLoadZColor() {
		return loadZColor;
	}

	public void setLoadZColor(Color loadZColor) {
		this.loadZColor = loadZColor;
	}

}