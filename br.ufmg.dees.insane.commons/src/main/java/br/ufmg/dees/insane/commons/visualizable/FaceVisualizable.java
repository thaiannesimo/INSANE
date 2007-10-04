/*
 * INSANE - Interactive Structural Analysis Environment
 * 
 * Copyright (C) 2003-2004 Universidade Federal de Minas Gerais Escola de Engenharia Departamento de
 * Engenharia de Estruturas
 * 
 * Author's email : insane@dees.ufmg.br Author's Website : http://www.dees.ufmg.br/insane
 * 
 * This program is free software; you can redistribute it and/or modify it under the terms of the
 * GNU General Public License as published by the Free Software Foundation; either version 2 of the
 * License, or any later version.
 * 
 * This program is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without
 * even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
 * General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License along with this program; if
 * not, write to the Free Software Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA 02111-
 * 1307, USA.
 */

package br.ufmg.dees.insane.commons.visualizable;

import java.awt.Color;
import java.awt.Font;
import java.io.Serializable;
import java.util.ArrayList;

import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Face;

/**
 * A class representing the visualization properties
 * @author Penna, Samuel & Pitangueira, Roque & Fernández, Luiz
 * @since October 2007
 * @version 03/10/2007 (RLF)
 */
public class FaceVisualizable implements Visualizable, Serializable{

    /**
     * Comment for <code>serialVersionUID</code>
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
    private String fillType;
    private float intensity;
    private boolean isStateOn;
    private String fillStateType;
    private Color stateColor;
	private boolean isSelectable;
	private ArrayList<Face> invisibleList = new ArrayList<Face>();
	
    /**
     * The class constructor
     */
    public FaceVisualizable(){
    	setDefault();
    }
    
    public void setDefault() {
    	color = Color.YELLOW;
    	label = "";
    	labelColor = Color.RED;
    	labelFontType = "Arial";
    	labelSize = 10;
    	labelStyle = Font.PLAIN;
    	isLabelOn = false;
    	isOn = true;
    	fillType = "NONE";
    	intensity = 0.5f;
    	isStateOn = true;
    	fillStateType = "NONE";
    	stateColor = Color.GRAY;
    	isSelectable = true;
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

    public void setOn(boolean isOn) {
        this.isOn = isOn;
    }

    public String getFillType() {
        return fillType;
    }

    public void setFillType(String fillType) {
        this.fillType = fillType;
    }

    public float getIntensity() {
        return intensity;
    }

    public void setIntensity(float intensity) {
        this.intensity = intensity;
    }

    public String getFillStateType() {
        return fillStateType;
    }

    public void setFillStateType(String fillStateType) {
        this.fillStateType = fillStateType;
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
    
	public boolean isSelectable() {
		return isSelectable;
	}

	public void setSelectable(boolean isSelectable) {
		this.isSelectable = isSelectable;
	} 
	
	public ArrayList<Face> getInvisibleList() {
		return invisibleList;
	}

	public void setInvisibleList(ArrayList<Face> visibility) {
		this.invisibleList = visibility;
	}


}//End Of This Class