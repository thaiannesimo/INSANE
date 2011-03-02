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
import java.io.Serializable;

//import com.sun.opengl.util.GLUT;

/**
 * A class representing the visualization properties.
 * 
 * @author Samuel Penna, Roque Pitangueira & Fern�ndez, Luiz
 * @since October 2007
 */
public class CrackPathVisualizable implements Visualizable, Serializable {

	private static final long serialVersionUID = 1L;

	private Color color;
	private String label;
	private Color labelColor;
	private boolean isOn;
	private boolean isCrackOn;

	/**
	 * The constructor of this class..
	 */
	public CrackPathVisualizable() {
		setDefault();
	}

	/** {@inheritDoc} */

	public void setDefault() {
		color = Color.WHITE;
		label = "";
		labelColor = Color.RED;
		isOn = true;
		isCrackOn = true;
	}

	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.commons.visualizable.Visualizable#getColor()
	 * @return color.
	 */
	public Color getColor() {
		return color;
	}

	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.commons.visualizable.Visualizable#getLabel()
	 * @return label.
	 */
	public String getLabel() {
		return label;
	}

	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.commons.visualizable.Visualizable#getLabelColor()
	 * @return color.
	 */
	public Color getLabelColor() {
		// TODO Auto-generated method stub
		return labelColor;
	}

	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.commons.visualizable.Visualizable#getLabelFontType()
	 * @return font
	 */
	public String getLabelFontType() {
		// TODO Auto-generated method stub
		return null;
	}

	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.commons.visualizable.Visualizable#getLabelSize()
	 * @return int.
	 */
	public int getLabelSize() {
		// TODO Auto-generated method stub
		return 0;
	}

	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.commons.visualizable.Visualizable#getLabelStyle()
	 * @return byte.
	 */
	public byte getLabelStyle() {
		// TODO Auto-generated method stub
		return 0;
	}

	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.commons.visualizable.Visualizable#isLabelOn()
	 * @return true or false
	 */
	public boolean isLabelOn() {
		// TODO Auto-generated method stub
		return false;
	}

	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.commons.visualizable.Visualizable#isOn()
	 * @return true or false
	 */
	public boolean isOn() {
		return isOn;
	}

	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.commons.visualizable.Visualizable#setColor(java.awt.Color)
	 * @param color color.
	 */
	public void setColor(Color color) {
		this.color = color;
	}

	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.commons.visualizable.Visualizable#setIsOn(boolean)
	 * @param isOn true or false.
	 */
	public void setIsOn(boolean isOn) {

	}

	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.commons.visualizable.Visualizable#setLabel(java.lang.String)
	 * @param label label.
	 */
	public void setLabel(String label) {

	}

	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.commons.visualizable.Visualizable#setLabelColor(java.awt.Color)
	 * @param color color
	 */
	public void setLabelColor(Color color) {

	}

	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.commons.visualizable.Visualizable#setLabelFontType(java.lang.String)
	 * @param font font.
	 */
	public void setLabelFontType(String font) {

	}

	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.commons.visualizable.Visualizable#setLabelOn(boolean)
	 * @param isOn true or false.
	 */
	public void setLabelOn(boolean isOn) {

	}

	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.commons.visualizable.Visualizable#setLabelSize(int)
	 * @param size int
	 */
	public void setLabelSize(int size) {

	}

	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.commons.visualizable.Visualizable#setLabelStyle(byte)
	 * @param style byte.
	 */
	public void setLabelStyle(byte style) {

	}

	/**
	 * @return true or false.
	 */
	public boolean isCrackOn() {
		return isCrackOn;
	}

	/**
	 * @param isCrackOn true or false.
	 */
	public void setCrackOn(boolean isCrackOn) {
		this.isCrackOn = isCrackOn;
	}

} // End Of This Class
