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
public class EdgeVisualizable implements Visualizable, Serializable {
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
	private float width;
	private byte labelPlace;
	private boolean isSelectable;
	private ArrayList<Object> invisibleList;

	/**
	 * The Constructor method for this class.
	 */
	public EdgeVisualizable() {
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
		width = 0.75f;
		isSelectable = true;
		invisibleList = new ArrayList<Object>();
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

	/**
	 * Gets the width of the edge.
	 * 
	 * @return The width of the edge
	 */
	public float getWidth() {
		return width;
	}

	/**
	 * Sets the width of the edge.
	 * 
	 * @param width The width of the edge
	 */
	public void setWidth(float width) {
		this.width = width;
	}

	/**
	 * The method return if an edges is select or not.
	 * 
	 * @return true or false
	 */
	public boolean isSelectable() {
		return isSelectable;
	}

	/**
	 * The method sets if this entity is selected or not.
	 * 
	 * @param isSelectable The select variable.
	 */
	public void setSelectable(boolean isSelectable) {
		this.isSelectable = isSelectable;
	}

	/**
	 * The method return the invisible list.
	 * 
	 * @return The invisible list.
	 */
	public ArrayList<Object> getInvisibleList() {
		return invisibleList;
	}

	/**
	 * The method sets the array of the invisible entities.
	 * 
	 * @param visibility the visibility.
	 */
	public void setInvisibleList(ArrayList<Object> visibility) {
		this.invisibleList = visibility;
	}

	/**
	 * The method return the label place.
	 * 
	 * @return the label place.
	 */
	public byte getLabelPlace() {
		return labelPlace;
	}

	/**
	 * The method sets the label place.
	 * 
	 * @param labelPlace The label place.
	 */
	public void setLabelPlace(byte labelPlace) {
		this.labelPlace = labelPlace;
	}

}
