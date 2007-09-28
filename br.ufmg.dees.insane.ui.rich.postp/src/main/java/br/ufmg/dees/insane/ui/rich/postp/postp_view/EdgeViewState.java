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

package br.ufmg.dees.insane.ui.rich.postp.postp_view;

import java.awt.Color;
import java.awt.Font;
import java.io.Serializable;

/**
 * A class representing the state of the model.
 * @author Penna, Samuel & Pitangueira, Roque
 * @since april 2005
 */
public class EdgeViewState implements Serializable{

    /**
     * Comment for <code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 1L;

    private Color color = Color.WHITE;
    private Color stateColor = Color.RED;

    private String label = "";
    private Color labelColor = Color.RED;
    private boolean isLabelOn = false;
    private boolean isEdgeOn = true;
    private boolean isEdgeStateOn = true;
    private int labelSize = 10;
    private String labelFont = "Arial";
    private byte labelStyle = Font.PLAIN;
    
    private float width = 1.0f;
    private float stateWidth = 1.0f;

    private double labelXCenter = 2.0;
    private double labelYCenter = 2.0;
    private double labelTextAngle = Math.PI / 4;

    /**
     * The class constructor
     */
    public EdgeViewState(){
   
    }

    public Color getColor() {
        return color;
    }

    public void setColor(Color color) {
        this.color = color;
    }

    public Color getStateColor() {
        return stateColor;
    }

    public void setStateColor(Color stateColor) {
        this.stateColor = stateColor;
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

    public boolean isLabelOn() {
        return isLabelOn;
    }

    public void setLabelOn(boolean isLabelOn) {
        this.isLabelOn = isLabelOn;
    }

    public boolean isEdgeOn() {
        return isEdgeOn;
    }

    public void setEdgeOn(boolean isEdgeOn) {
        this.isEdgeOn = isEdgeOn;
    }

    public boolean isEdgeStateOn() {
        return isEdgeStateOn;
    }

    public void setEdgeStateOn(boolean isEdgeStateOn) {
        this.isEdgeStateOn = isEdgeStateOn;
    }

    public int getLabelSize() {
        return labelSize;
    }

    public void setLabelSize(int labelSize) {
        this.labelSize = labelSize;
    }

    public String getLabelFont() {
        return labelFont;
    }

    public void setLabelFont(String labelFont) {
        this.labelFont = labelFont;
    }

    public byte getLabelStyle() {
        return labelStyle;
    }

    public void setLabelStyle(byte labelStyle) {
        this.labelStyle = labelStyle;
    }

    public float getWidth() {
        return width;
    }

    public void setWidth(float width) {
        this.width = width;
    }

    public float getStateWidth() {
        return stateWidth;
    }

    public void setStateWidth(float stateWidth) {
        this.stateWidth = stateWidth;
    }

    public double getLabelXCenter() {
        return labelXCenter;
    }

    public void setLabelXCenter(double labelXCenter) {
        this.labelXCenter = labelXCenter;
    }

    public double getLabelYCenter() {
        return labelYCenter;
    }

    public void setLabelYCenter(double labelYCenter) {
        this.labelYCenter = labelYCenter;
    }

    public double getLabelTextAngle() {
        return labelTextAngle;
    }

    public void setLabelTextAngle(double labelTextAngle) {
        this.labelTextAngle = labelTextAngle;
    }


}//End Of This Class