package br.ufmg.dees.insane.commons.visualizable;

import java.awt.Color;
import java.awt.Font;
import java.io.Serializable;

/**
 * A class representing the visualization properties
 * @author Penna, Samuel & Pitangueira, Roque & Fern�ndez, Luiz
 * @since October 2007
 */

public class AxisVisualizable implements Visualizable, Serializable {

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
	
	/**
     * The class constructor
     */
    public AxisVisualizable(){
    	setDefault();
    }
	
	@Override
	public void setDefault() {
		color = Color.YELLOW;
    	label = "";
    	labelColor = Color.RED;
    	labelFontType = "Arial";
    	labelSize = 10;
    	labelStyle = Font.PLAIN;
    	isLabelOn = false;
    	isOn = false;
	}

	@Override
	public Color getColor() {
		return color;
	}

	@Override
	public String getLabel() {
		return label;
	}

	@Override
	public Color getLabelColor() {
		return labelColor;
	}

	@Override
	public String getLabelFontType() {
		return labelFontType;
	}

	@Override
	public int getLabelSize() {
		return labelSize;
	}

	@Override
	public byte getLabelStyle() {
		return labelStyle;
	}

	@Override
	public boolean isLabelOn() {
		return isLabelOn;
	}

	@Override
	public boolean isOn() {
		return isOn;
	}

	@Override
	public void setColor(Color color) {
		this.color = color;
	}

	@Override
	public void setIsOn(boolean isOn) {
		this.isOn = isOn;
	}

	@Override
	public void setLabel(String label) {
		this.label = label;
	}

	@Override
	public void setLabelColor(Color color) {
		this.labelColor = color;
	}

	@Override
	public void setLabelFontType(String font) {
		this.labelFontType = font;
	}

	@Override
	public void setLabelOn(boolean isOn) {
		this.isLabelOn = isOn;
	}

	@Override
	public void setLabelSize(int size) {
		this.labelSize = size;
	}

	@Override
	public void setLabelStyle(byte style) {
		this.labelStyle = style;
	}

}
