/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2006
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 *
 * Author's email :     insane@dees.ufmg.br
 * Author's Website :   http://www.dees.ufmg.br/insane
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

package br.ufmg.dees.insane.draw.drawProperties;

import java.awt.Color;
import java.awt.Dimension;


/**
 * @author Penna, Samuel & Pitangueira, Roque
 * @since	April 2004
 */
public abstract class DrawProperties {

	//referring to draw 
	protected Color color;
	protected Dimension size;
	
	//referring to label 
	protected boolean labelOn;
	protected byte labelPlace;
	protected int labelSize;
	protected byte labelStyle;
	protected String labelFont;
	protected Color labelColor;
	
	public Color getColor() {
		return color;
	}
	public void setColor(Color color) {
		this.color = color;
	}
	public Dimension getSize() {
		return size;
	}
	public void setSize(Dimension size) {
		this.size = size;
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
	
}// End Of this class
