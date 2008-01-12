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
package br.ufmg.dees.insane.xyplot.view;

import java.awt.Color;
import java.awt.Font;
import java.io.Serializable;

/**
 * @author Samuel Silva Penna
 */
public class TextBoxState implements Serializable {
	private static final long serialVersionUID = 1L;

	private String text = " ";
	private Color textColor = Color.BLACK;
	private int textSize = 15;
	private String textFont = "Arial";
	private byte textStyle = Font.PLAIN;
	private double xPosition = 0.0;
	private double yPosition = 0.0;

	/**
	 * Constructor method.
	 */
	public TextBoxState() {

	}

	/**
	 * @return Returns the text.
	 */
	public String getText() {
		return text;
	}

	/**
	 * @param text The text to set.
	 */
	public void setText(String text) {
		this.text = text;
	}

	/**
	 * @return Returns the textColor.
	 */
	public Color getTextColor() {
		return textColor;
	}

	/**
	 * @param textColor The textColor to set.
	 */
	public void setTextColor(Color textColor) {
		this.textColor = textColor;
	}

	/**
	 * @return Returns the textFont.
	 */
	public String getTextFont() {
		return textFont;
	}

	/**
	 * @param textFont The textFont to set.
	 */
	public void setTextFont(String textFont) {
		this.textFont = textFont;
	}

	/**
	 * @return Returns the textSize.
	 */
	public int getTextSize() {
		return textSize;
	}

	/**
	 * @param textSize The textSize to set.
	 */
	public void setTextSize(int textSize) {
		this.textSize = textSize;
	}

	/**
	 * @return Returns the textStyle.
	 */
	public byte getTextStyle() {
		return textStyle;
	}

	/**
	 * @param textStyle The textStyle to set.
	 */
	public void setTextStyle(byte textStyle) {
		this.textStyle = textStyle;
	}

	/**
	 * @return Returns the xPosition.
	 */
	public double getXPosition() {
		return xPosition;
	}

	/**
	 * @param position The xPosition to set.
	 */
	public void setXPosition(double position) {
		xPosition = position;
	}

	/**
	 * @return Returns the yPosition.
	 */
	public double getYPosition() {
		return yPosition;
	}

	/**
	 * @param position The yPosition to set.
	 */
	public void setYPosition(double position) {
		yPosition = position;
	}
	
}
