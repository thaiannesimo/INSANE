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

import br.ufmg.dees.insane.draw.MarkDraw;

/**
 * A class representing the state of the model.
 * @author Penna, Samuel & Pitangueira, Roque
 * @since april 2005
 */
public class VertexViewState implements Serializable{

    /**
     * Comment for <code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 1L;

    private Color color = Color.RED;
    private Color stateColor = Color.GRAY;
    private Color labelColor = Color.GREEN;
    private int labelSize = 10;
    private String labelFont = "Arial";
    private byte labelStyle = Font.PLAIN;
    private boolean isLabelOn = false;
    private boolean isCoordsOn = false;
    private boolean isRestraintsOn = true;
    private boolean isRestraintsOnMeshStateOn = false;
    private boolean isNodalLoadOn = false;
    private boolean isNodalLoadOnMeshStateOn = false;
    private boolean isVertexOn = true;
    private boolean isVertexStateOn = true;
    private int markSize = 2;
    private int markStateSize = 2;
    private byte markType = MarkDraw.POINT;
    private double labelXCenter = 2.0;
    private double labelYCenter = 2.0;
    private double labelTextAngle = Math.PI / 4;

    /**
     * The class constructor
     */
    public VertexViewState(){
    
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

    public Color getLabelColor() {
        return labelColor;
    }

    public void setLabelColor(Color labelColor) {
        this.labelColor = labelColor;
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

    public boolean isLabelOn() {
        return isLabelOn;
    }

    public void setLabelOn(boolean isLabelOn) {
        this.isLabelOn = isLabelOn;
    }

    public boolean isCoordsOn() {
        return isCoordsOn;
    }

    public void setCoordsOn(boolean isCoordsOn) {
        this.isCoordsOn = isCoordsOn;
    }

    public boolean isRestraintsOn() {
        return isRestraintsOn;
    }

    public void setRestraintsOn(boolean isRestraintsOn) {
        this.isRestraintsOn = isRestraintsOn;
    }

    public boolean isRestraintsOnMeshStateOn() {
        return isRestraintsOnMeshStateOn;
    }

    public void setRestraintsOnMeshStateOn(boolean isRestraintsOnMeshStateOn) {
        this.isRestraintsOnMeshStateOn = isRestraintsOnMeshStateOn;
    }

    public boolean isNodalLoadOn() {
        return isNodalLoadOn;
    }

    public void setNodalLoadOn(boolean isNodalLoadOn) {
        this.isNodalLoadOn = isNodalLoadOn;
    }

    public boolean isNodalLoadOnMeshStateOn() {
        return isNodalLoadOnMeshStateOn;
    }

    public void setNodalLoadOnMeshStateOn(boolean isNodalLoadOnMeshStateOn) {
        this.isNodalLoadOnMeshStateOn = isNodalLoadOnMeshStateOn;
    }

    public boolean isVertexOn() {
        return isVertexOn;
    }

    public void setVertexOn(boolean isVertexOn) {
        this.isVertexOn = isVertexOn;
    }

    public int getMarkSize() {
        return markSize;
    }

    public void setMarkSize(int markSize) {
        this.markSize = markSize;
    }

    public int getMarkStateSize() {
        return markStateSize;
    }

    public void setMarkStateSize(int markStateSize) {
        this.markStateSize = markStateSize;
    }

    public byte getMarkType() {
        return markType;
    }

    public void setMarkType(byte markType) {
        this.markType = markType;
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

    public boolean isVertexStateOn() {
        return isVertexStateOn;
    }

    public void setVertexStateOn(boolean isVertexStateOn) {
        this.isVertexStateOn = isVertexStateOn;
    }

    

}//End Of This Class