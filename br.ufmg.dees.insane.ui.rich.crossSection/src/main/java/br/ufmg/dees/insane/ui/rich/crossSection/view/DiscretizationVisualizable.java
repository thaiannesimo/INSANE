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
package br.ufmg.dees.insane.ui.rich.crossSection.view;

import java.awt.Color;
import java.util.ArrayList;
import java.util.HashMap;

import br.ufmg.dees.insane.commons.visualizable.Visualizable;

/**
 * The discretization visualizable.
 * @author Debora Cordeiro
 *
 */
public class DiscretizationVisualizable implements Visualizable {
	
	private Color colorLine = new Color(255, 255, 0);
	private HashMap<String, Color> colorBodyList = new HashMap<String, Color>();
	private Color colorSelectionL = new Color(153, 153, 81);
	private Color colorSelectionB = new Color(177, 35, 35);
	private ArrayList<Object> invisibleList;
	
	private boolean isOn = true;
	private boolean selectable = true;
	
	/** 
	 * The constructor. 
	 *  
	 **/
	public DiscretizationVisualizable() {

	}

	/** {@inheritDoc} */
	public Color getColor() {
		return null;
	}
	
	/** {@inheritDoc} */
	public String getLabel() {
		// TODO Auto-generated method stub
		return null;
	}
	
	/** {@inheritDoc} */
	public Color getLabelColor() {
		// TODO Auto-generated method stub
		return null;
	}
	
	/** {@inheritDoc} */
	public String getLabelFontType() {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public int getLabelSize() {
		// TODO Auto-generated method stub
		return 0;
	}
	
	/** {@inheritDoc} */
	public byte getLabelStyle() {
		// TODO Auto-generated method stub
		return 0;
	}
	
	/** {@inheritDoc} */
	public boolean isLabelOn() {
		return false;
	}
	
	/** {@inheritDoc} */
	public boolean isOn() {
		return isOn;
	}
	
	/** {@inheritDoc} */
	public void setColor(Color color) {
		

	}
	
	/** {@inheritDoc} */
	public void setDefault() {
		// TODO Auto-generated method stub

	}
	
	/** {@inheritDoc} */
	public void setIsOn(boolean isOn) {
		this.isOn = isOn;

	}
	
	/** {@inheritDoc} */
	public void setLabel(String arg0) {
		// TODO Auto-generated method stub

	}
	/** {@inheritDoc} */
	public void setLabelColor(Color arg0) {
		// TODO Auto-generated method stub

	}
	/** {@inheritDoc} */
	public void setLabelFontType(String arg0) {
		// TODO Auto-generated method stub

	}
	/** {@inheritDoc} */
	public void setLabelOn(boolean arg0) {
		// TODO Auto-generated method stub

	}
	/** {@inheritDoc} */
	public void setLabelSize(int arg0) {
		// TODO Auto-generated method stub

	}
	/** {@inheritDoc} */
	public void setLabelStyle(byte arg0) {
		// TODO Auto-generated method stub

	}

	/**
	 * @return the colorLine
	 */
	public Color getColorLine() {
		return colorLine;
	}

	/**
	 * @param colorLine the colorLine to set
	 */
	public void setColorLine(Color colorLine) {
		this.colorLine = colorLine;
	}
	
	/**
	 * @return the selectable
	 */
	public boolean isSelectable() {
		return selectable;
	}

	/**
	 * @param selectable the selectable to set
	 */
	public void setSelectable(boolean selectable) {
		this.selectable = selectable;
	}

	/**
	 * @return the colorSelectionL
	 */
	public Color getColorSelectionL() {
		return colorSelectionL;
	}

	/**
	 * @param colorSelectionL the colorSelectionL to set
	 */
	public void setColorSelectionL(Color colorSelectionL) {
		this.colorSelectionL = colorSelectionL;
	}

	/**
	 * @return the colorSelectionB
	 */
	public Color getColorSelectionB() {
		return colorSelectionB;
	}

	/**
	 * @param colorSelectionB the colorSelectionB to set
	 */
	public void setColorSelectionB(Color colorSelectionB) {
		this.colorSelectionB = colorSelectionB;
	}

	/**
	 * @return the colorBodyList
	 */
	public HashMap<String, Color> getColorBodyList() {
		return colorBodyList;
	}

	/**
	 * @param colorBodyList the colorBodyList to set
	 */
	public void setColorBodyList(HashMap<String, Color> colorBodyList) {
		this.colorBodyList = colorBodyList;
	}

	/**
	 * @return the invisibleList
	 */
	public ArrayList<Object> getInvisibleList() {
		return invisibleList;
	}

	/**
	 * @param invisibleList the invisibleList to set
	 */
	public void setInvisibleList(ArrayList<Object> invisibleList) {
		this.invisibleList = invisibleList;
	}
}
