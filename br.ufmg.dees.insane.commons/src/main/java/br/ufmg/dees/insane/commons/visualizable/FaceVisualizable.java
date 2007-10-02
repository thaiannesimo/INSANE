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

/**
 * A class representing the visualization properties
 * @author Penna, Samuel & Pitangueira, Roque
 * @since October 2007
 */
public class FaceVisualizable implements Visualizable, Serializable{

    /**
     * Comment for <code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 1L;

    private Color color = Color.YELLOW;
    private String label = "";
    private Color labelColor = Color.RED;
    private String labelFontType = "Arial";
    private int labelSize = 10;
    private byte labelStyle = Font.PLAIN;
    private boolean isLabelOn = false;
    private boolean isOn = true;
    private String fillType = "NONE";
    private float intensity = 0.5f;
    
    private boolean isStateOn = true;
    private String fillStateType = "NONE";
    private Color stateColor = Color.GRAY;

    /**
     * The class constructor
     */
    public FaceVisualizable(){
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


}//End Of This Class