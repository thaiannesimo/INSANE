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
package br.ufmg.dees.insane.xyplot.view;

import java.awt.Color;
import java.awt.Font;
import java.io.Serializable;

/**
 * @author  Samuel Silva Penna  TODO To change the template for this generated type comment go to  Window - Preferences - Java - Code Style - Code Templates
 */
public class TextBoxState implements Serializable{
	/**
	 * Comment for <code>serialVersionUID</code>
	 */
	private static final long serialVersionUID = 1L;
	
	private String  text = " ";
	private Color 	textColor = Color.BLACK;
	private int 	textSize = 15;
	private String 	textFont = "Arial";
	private byte 	textStyle = Font.PLAIN;
	private double  xPosition = 0.0;
	private double  yPosition = 0.0;
	
	public TextBoxState(){
		
	}
	
	/**
	 * @return  Returns the text.
	 * @uml.property  name="text"
	 */
	public String getText() {
		return text;
	}
	/**
	 * @param text  The text to set.
	 * @uml.property  name="text"
	 */
	public void setText(String text) {
		this.text = text;
	}
	/**
	 * @return  Returns the textColor.
	 * @uml.property  name="textColor"
	 */
	public Color getTextColor() {
		return textColor;
	}
	/**
	 * @param textColor  The textColor to set.
	 * @uml.property  name="textColor"
	 */
	public void setTextColor(Color textColor) {
		this.textColor = textColor;
	}
	/**
	 * @return  Returns the textFont.
	 * @uml.property  name="textFont"
	 */
	public String getTextFont() {
		return textFont;
	}
	/**
	 * @param textFont  The textFont to set.
	 * @uml.property  name="textFont"
	 */
	public void setTextFont(String textFont) {
		this.textFont = textFont;
	}
	/**
	 * @return  Returns the textSize.
	 * @uml.property  name="textSize"
	 */
	public int getTextSize() {
		return textSize;
	}
	/**
	 * @param textSize  The textSize to set.
	 * @uml.property  name="textSize"
	 */
	public void setTextSize(int textSize) {
		this.textSize = textSize;
	}
	/**
	 * @return  Returns the textStyle.
	 * @uml.property  name="textStyle"
	 */
	public byte getTextStyle() {
		return textStyle;
	}
	/**
	 * @param textStyle  The textStyle to set.
	 * @uml.property  name="textStyle"
	 */
	public void setTextStyle(byte textStyle) {
		this.textStyle = textStyle;
	}
	/**
	 * @return  Returns the xPosition.
	 * @uml.property  name="xPosition"
	 */
	public double getXPosition() {
		return xPosition;
	}
	/**
	 * @param position  The xPosition to set.
	 * @uml.property  name="xPosition"
	 */
	public void setXPosition(double position) {
		xPosition = position;
	}
	/**
	 * @return  Returns the yPosition.
	 * @uml.property  name="yPosition"
	 */
	public double getYPosition() {
		return yPosition;
	}
	/**
	 * @param position  The yPosition to set.
	 * @uml.property  name="yPosition"
	 */
	public void setYPosition(double position) {
		yPosition = position;
	}
}



