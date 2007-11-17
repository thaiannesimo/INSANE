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
 * @since October 2007
 */
public class MeshVisualizable implements Visualizable, Serializable{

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

    private String xKey = "";

    private String yKey = "";

    private String zKey = "";

    private boolean meshStateOnOff = false;
    private boolean meshOnOff = true;

    private Color colorPoints = Color.BLACK;

    private Color colorEdges = Color.gray;

    private double xScale = 1;

    private double yScale = 1;

    private double zScale = 1;

    /**
     * The class constructor
     */
    public MeshVisualizable(){

    }

    /**
     * The method return the x.
     * @return Returns The x.
     */
    public String getXKey(){
	return xKey;
    }

    /**
     * The method set the field x from the parameter x.
     * @param x The x to set.
     */
    public void setXKey(String x){
	this.xKey = x;
    }

    /**
     * The method return the y.
     * @return Returns The y.
     */
    public String getYKey(){
	return yKey;
    }

    /**
     * The method set the field y from the parameter y.
     * @param y The y to set.
     */
    public void setYKey(String y){
	this.yKey = y;
    }

    /**
     * The method return the isMeshStateOn.
     * @return Returns The isMeshStateOn.
     */
    public boolean isMeshStateOnOff(){
	return meshStateOnOff;
    }

    /**
     * The method set the field isMeshStateOn from the parameter isMeshStateOn.
     * @param isMeshStateOn The isMeshStateOn to set.
     */
    public void setMeshStateOnOff(boolean meshStateOnOff){
	this.meshStateOnOff = meshStateOnOff;
    }

    /**
     * The method return the colorEdges.
     * @return Returns The colorEdges.
     */
    public Color getColorEdges(){
	return colorEdges;
    }

    /**
     * The method set the field colorEdges from the parameter colorEdges.
     * @param colorEdges The colorEdges to set.
     */
    public void setColorEdges(Color colorEdges){
	this.colorEdges = colorEdges;
    }

    /**
     * The method return the colorPoints.
     * @return Returns The colorPoints.
     */
    public Color getColorPoints(){
	return colorPoints;
    }

    /**
     * The method set the field colorPoints from the parameter colorPoints.
     * @param colorPoints The colorPoints to set.
     */
    public void setColorPoints(Color colorPoints){
	this.colorPoints = colorPoints;
    }

    /**
     * The method return the xScale.
     * @return Returns The xScale.
     */
    public double getXScale(){
	return xScale;
    }

    /**
     * The method set the field xScale from the parameter scale.
     * @param scale The xScale to set.
     */
    public void setXScale(double scale){
	xScale = scale;
    }

    /**
     * The method return the yScale.
     * @return Returns The yScale.
     */
    public double getYScale(){
	return yScale;
    }

    /**
     * The method set the field yScale from the parameter scale.
     * @param scale The yScale to set.
     */
    public void setYScale(double scale){
	yScale = scale;
    }

    public String getZKey(){
	return zKey;
    }

    public void setZKey(String key){
	zKey = key;
    }

    public double getZScale(){
	return zScale;
    }

    public void setZScale(double scale){
	zScale = scale;
    }

    public boolean isMeshOnOff(){
	return meshOnOff;
    }

    public void setMeshOnOff(boolean meshOnOff){
	this.meshOnOff = meshOnOff;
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

	@Override
	public void setDefault() {
		// TODO Auto-generated method stub
		
	}

}