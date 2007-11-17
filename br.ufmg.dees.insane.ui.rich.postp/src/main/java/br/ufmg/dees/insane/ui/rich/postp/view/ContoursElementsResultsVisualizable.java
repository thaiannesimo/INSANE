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
package br.ufmg.dees.insane.ui.rich.postp.view;

import java.awt.Color;
import java.awt.Font;
import java.io.Serializable;

import br.ufmg.dees.insane.commons.visualizable.Visualizable;

/**
 * A class representing the state of the model.
 * @author Penna, Samuel & Pitangueira, Roque
 * @since april 2005
 */
public class ContoursElementsResultsVisualizable implements Visualizable, Serializable{

    /**   */
    private static final long serialVersionUID = 1L;

    private Color color = Color.YELLOW;
    private String label = "";
    private Color labelColor = Color.RED;
    private String labelFontType = "Arial";
    private int labelSize = 10;
    private byte labelStyle = Font.PLAIN;
    private boolean isLabelOn = false;
    private boolean isOn = true;

    private String keyValue = "";

    private boolean isContourOnOff = false;

    private boolean isDiscontinuosContourOnOff = false;

    private boolean isTriangulateWithNodesOnOff = false;

    private boolean onMesh = false;

    private boolean isContourMeshStateOnOff = false;

    private boolean isElementsContoursComputed = false;

    private boolean isElementsDiscontinuosContoursComputed = false;

    /**
     * The class constructor
     */
    public ContoursElementsResultsVisualizable(){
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

    public String getKeyValue() {
        return keyValue;
    }

    public void setKeyValue(String keyValue) {
        this.keyValue = keyValue;
    }

    public boolean isContourOnOff() {
        return isContourOnOff;
    }

    public void setContourOnOff(boolean isContourOnOff) {
        this.isContourOnOff = isContourOnOff;
    }

    public boolean isDiscontinuosContourOnOff() {
        return isDiscontinuosContourOnOff;
    }

    public void setDiscontinuosContourOnOff(boolean isDiscontinuosContourOnOff) {
        this.isDiscontinuosContourOnOff = isDiscontinuosContourOnOff;
    }

    public boolean isTriangulateWithNodesOnOff() {
        return isTriangulateWithNodesOnOff;
    }

    public void setTriangulateWithNodesOnOff(boolean isTriangulateWithNodesOnOff) {
        this.isTriangulateWithNodesOnOff = isTriangulateWithNodesOnOff;
    }

    public boolean isOnMesh() {
        return onMesh;
    }

    public void setOnMesh(boolean onMesh) {
        this.onMesh = onMesh;
    }

    public boolean isContourMeshStateOnOff() {
        return isContourMeshStateOnOff;
    }

    public void setContourMeshStateOnOff(boolean isContourMeshStateOnOff) {
        this.isContourMeshStateOnOff = isContourMeshStateOnOff;
    }

    public boolean isElementsContoursComputed() {
        return isElementsContoursComputed;
    }

    public void setElementsContoursComputed(boolean isElementsContoursComputed) {
        this.isElementsContoursComputed = isElementsContoursComputed;
    }

    public boolean isElementsDiscontinuosContoursComputed() {
        return isElementsDiscontinuosContoursComputed;
    }

    public void setElementsDiscontinuosContoursComputed(
    	boolean isElementsDiscontinuosContoursComputed) {
        this.isElementsDiscontinuosContoursComputed = isElementsDiscontinuosContoursComputed;
    }

	@Override
	public void setDefault() {
		// TODO Auto-generated method stub
		
	}

}// end of this class
