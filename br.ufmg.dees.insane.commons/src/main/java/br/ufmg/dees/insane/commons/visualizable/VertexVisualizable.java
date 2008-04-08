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
import java.util.ArrayList;

/**
 * A class representing the visualization properties.
 * 
 * @author Penna, Samuel & Pitangueira, Roque & Fernandez, Luiz
 * @since October 2007
 * @version 03/10/2007 (RLF)
 */
public class VertexVisualizable implements Visualizable, Serializable {

	private static final long serialVersionUID = 1L;

	private Color color;
	private String label;
	private Color labelColor;
	private String labelFontType;
	private int labelSize;
	private byte labelStyle;
	private boolean isLabelOn;
	private boolean isOn;
	private boolean isCoordsOn;
	private byte markType;
	private int markSize;
	private byte labelPlace;
	private boolean isSelectable;
	private ArrayList<Object> invisibleList;
	private Color ctrlPtsColor;
	private byte ctrlPtsType;
	private boolean isCtrlPtsOn;

	
	/**
	 * The Constructor method for this class.
	 */
	public VertexVisualizable() {
		setDefault();
	}

	/** {@inheritDoc} */
	@Override
	public void setDefault() {
		color = Color.WHITE;
		label = "";
		labelColor = Color.WHITE;
		labelFontType = "Arial";
		labelSize = 10;
		labelStyle = Font.PLAIN;
		isLabelOn = false;
		isOn = true;
		isCoordsOn = false;
		markType = (byte) 9;
		markSize = 6;
		isSelectable = true;
		invisibleList = new ArrayList<Object>();
		ctrlPtsColor = Color.MAGENTA;
		ctrlPtsType = (byte) 4;
		isCtrlPtsOn = true;
		labelPlace = (byte) 1;
	}
	
	/** {@inheritDoc} */
	@Override
	public Color getColor() {
		return color;
	}

	/** {@inheritDoc} */
	@Override
	public void setColor(Color color) {
		this.color = color;
	}

	/** {@inheritDoc} */
	@Override
	public String getLabel() {
		return label;
	}

	/** {@inheritDoc} */
	@Override
	public void setLabel(String label) {
		this.label = label;
	}

	/** {@inheritDoc} */
	@Override
	public Color getLabelColor() {
		return labelColor;
	}

	/** {@inheritDoc} */
	@Override
	public void setLabelColor(Color labelColor) {
		this.labelColor = labelColor;
	}

	/** {@inheritDoc} */
	@Override
	public String getLabelFontType() {
		return labelFontType;
	}

	/** {@inheritDoc} */
	@Override
	public void setLabelFontType(String labelFontType) {
		this.labelFontType = labelFontType;
	}

	/** {@inheritDoc} */
	@Override
	public int getLabelSize() {
		return labelSize;
	}

	/** {@inheritDoc} */
	@Override
	public void setLabelSize(int labelSize) {
		this.labelSize = labelSize;
	}

	/** {@inheritDoc} */
	@Override
	public byte getLabelStyle() {
		return labelStyle;
	}

	/** {@inheritDoc} */
	@Override
	public void setLabelStyle(byte labelStyle) {
		this.labelStyle = labelStyle;
	}

	/** {@inheritDoc} */
	@Override
	public boolean isLabelOn() {
		return isLabelOn;
	}

	/** {@inheritDoc} */
	@Override
	public void setLabelOn(boolean isLabelOn) {
		this.isLabelOn = isLabelOn;
	}

	/** {@inheritDoc} */
	@Override
	public boolean isOn() {
		return isOn;
	}

	/** {@inheritDoc} */
	@Override
	public void setIsOn(boolean isOn) {
		this.isOn = isOn;
	}

	/**The method return the isCoordsOn.
	 * @return the isCoordsOn
	 */
	public boolean isCoordsOn() {
		return isCoordsOn;
	}

	/**The method sets the boolean.
	 * @param isCoordsOn the isCoordsOn to set
	 */
	public void setCoordsOn(boolean isCoordsOn) {
		this.isCoordsOn = isCoordsOn;
	}

	/**The method return the getMarkType.
	 * @return the markType
	 */
	public byte getMarkType() {
		return markType;
	}

	/**The method sets the byte.
	 * @param markType the markType to set
	 */
	public void setMarkType(byte markType) {
		this.markType = markType;
	}

	/**The method return the getMarkSize.
	 * @return the markSize
	 */
	public int getMarkSize() {
		return markSize;
	}

	/**The method sets the int.
	 * @param markSize the markSize to set
	 */
	public void setMarkSize(int markSize) {
		this.markSize = markSize;
	}

	/**The method return the getLabelPlace.
	 * @return the labelPlace
	 */
	public byte getLabelPlace() {
		return labelPlace;
	}

	/**The method sets the byte.
	 * @param labelPlace the labelPlace to set
	 */
	public void setLabelPlace(byte labelPlace) {
		this.labelPlace = labelPlace;
	}

	/**The method return the isSelectable.
	 * @return the isSelectable
	 */
	public boolean isSelectable() {
		return isSelectable;
	}

	/**The method sets the boolean.
	 * @param isSelectable the isSelectable to set
	 */
	public void setSelectable(boolean isSelectable) {
		this.isSelectable = isSelectable;
	}

	/**The method return the getInvisibleList.
	 * @return the invisibleList
	 */
	public ArrayList<Object> getInvisibleList() {
		return invisibleList;
	}

	/**The method sets the ArrayList.
	 * @param invisibleList the invisibleList to set
	 */
	public void setInvisibleList(ArrayList<Object> invisibleList) {
		this.invisibleList = invisibleList;
	}

	/**The method return the getCtrlPtsColor.
	 * @return the ctrlPtsColor
	 */
	public Color getCtrlPtsColor() {
		return ctrlPtsColor;
	}

	/**The method sets the Color.
	 * @param ctrlPtsColor the ctrlPtsColor to set
	 */
	public void setCtrlPtsColor(Color ctrlPtsColor) {
		this.ctrlPtsColor = ctrlPtsColor;
	}

	/**The method return the getCtrlPtsType.
	 * @return the ctrlPtsType
	 */
	public byte getCtrlPtsType() {
		return ctrlPtsType;
	}

	/**The method sets the byte.
	 * @param ctrlPtsType the ctrlPtsType to set
	 */
	public void setCtrlPtsType(byte ctrlPtsType) {
		this.ctrlPtsType = ctrlPtsType;
	}

	/**The method return the isCtrlPtsOn.
	 * @return the isCtrlPtsOn
	 */
	public boolean isCtrlPtsOn() {
		return isCtrlPtsOn;
	}

	/**The method sets the boolean.
	 * @param isCtrlPtsOn the isCtrlPtsOn to set
	 */
	public void setCtrlPtsOn(boolean isCtrlPtsOn) {
		this.isCtrlPtsOn = isCtrlPtsOn;
	}

} // End Of This Class
