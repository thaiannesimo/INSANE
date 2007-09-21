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
import java.io.Serializable;

/**
 * A class representing the state of the face's model.
 * @author	Ferreira, Reginaldo & Pitangueira, Roque
 * @since   11/04/2007
 */
public class ElementsViewState implements Serializable {

	private static final long serialVersionUID = 1L;
	
	//referring to draw 
	private boolean isBoundaryOn;
	private boolean isFillOn;
	private byte fillType;
	private float intensity;
	private Float lineWidth;
	private Color faceColor;
	private Color fillColor;
	
	/**
     * The class constructor 
     */
    public ElementsViewState() {
    	setDefault();
    }
    
    public void setDefault() {
    	//referring to draw 
    	isBoundaryOn = true;
    	isFillOn = false;
    	fillType = 2;
    	intensity = 0.5f;
    	lineWidth = 1.5f;
    	faceColor = Color.YELLOW;
    	fillColor = Color.RED;
    }

	public boolean isBoundaryOn() {
		return isBoundaryOn;
	}

	public void setBoundaryOn(boolean isBoundaryOn) {
		this.isBoundaryOn = isBoundaryOn;
	}

	public boolean isFillOn() {
		return isFillOn;
	}

	public void setFillOn(boolean isFillOn) {
		this.isFillOn = isFillOn;
	}

	public byte getFillType() {
		return fillType;
	}

	public void setFillType(byte fillType) {
		this.fillType = fillType;
	}

	public float getIntensity() {
		return intensity;
	}

	public void setIntensity(float intensity) {
		this.intensity = intensity;
	}

	public Float getLineWidth() {
		return lineWidth;
	}

	public void setLineWidth(Float lineWidth) {
		this.lineWidth = lineWidth;
	}

	public Color getFaceColor() {
		return faceColor;
	}

	public void setFaceColor(Color faceColor) {
		this.faceColor = faceColor;
	}

	public Color getFillColor() {
		return fillColor;
	}

	public void setFillColor(Color fillColor) {
		this.fillColor = fillColor;
	}

}