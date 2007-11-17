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
package br.ufmg.dees.insane.commons.visualizable;

import java.awt.Color;
import java.awt.Font;
import java.io.Serializable;
import java.util.ArrayList;

/**
 * A class representing the visualization properties
 * @author Penna, Samuel & Pitangueira, Roque & Fern�ndez, Luiz
 * @since October 2007
 * @version 03/10/2007 (RLF)
 */
public class VertexVisualizable implements Visualizable, Serializable{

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
    private boolean isStateOn;
    private boolean isCoordsOn;
    private byte markType;
    private int markSize;
    private byte labelPlace;
    private Color stateColor;
    private boolean isSelectable;
    private ArrayList<Object> invisibleList;
    private Color ctrlPtsColor;
    private byte ctrlPtsType;
    private boolean isCtrlPtsOn;

    /**
     * The class constructor
     */
    public VertexVisualizable(){
        setDefault();
    }

    public void setDefault() {
        color = Color.RED;
        label = "";
        labelColor = Color.RED;
        labelFontType = "Arial";
        labelSize = 10;
        labelStyle = Font.PLAIN;
        isLabelOn = false;
        isOn = true;
        isStateOn = true;
        isCoordsOn = false;
        markType = (byte)9;
        markSize = 2;
        stateColor = Color.GRAY;
        isSelectable = true;
        invisibleList = new ArrayList<Object>();
        ctrlPtsColor = Color.MAGENTA;
        ctrlPtsType = (byte)4;
        isCtrlPtsOn = true;
        labelPlace = (byte)1;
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

    public void setIsOn(boolean isOn) {
        this.isOn = isOn;
    }

    public boolean isCoordsOn() {
        return isCoordsOn;
    }

    public void setCoordsOn(boolean isCoordsOn) {
        this.isCoordsOn = isCoordsOn;
    }

    public byte getMarkType() {
        return markType;
    }

    public void setMarkType(byte markType) {
        this.markType = markType;
    }

    public int getMarkSize() {
        return markSize;
    }

    public void setMarkSize(int markSize) {
        this.markSize = markSize;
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


    public ArrayList<Object> getInvisibleList() {
        return invisibleList;
    }


    public void setInvisibleList(ArrayList<Object> visibility) {
        this.invisibleList = visibility;
    }


    public Color getCtrlPointsColor() {
        return ctrlPtsColor;
    }

    public void setCtrlPointsColor(Color ctrlColor) {
        this.ctrlPtsColor = ctrlColor;
    }	

    public boolean isCtrlPtsOn() {
        return isCtrlPtsOn;
    }

    public void setCtrlPtsOn(boolean isCtrlPtsOn) {
        this.isCtrlPtsOn = isCtrlPtsOn;
    }

    public byte getCtrlPtsType() {
        return ctrlPtsType;
    }

    public void setCtrlPtsType(byte ctrlPtsType) {
        this.ctrlPtsType = ctrlPtsType;
    }

    public byte getLabelPlace() {
        return labelPlace;
    }

    public void setLabelPlace(byte labelPlace) {
        this.labelPlace = labelPlace;
    }



}//End Of This Class