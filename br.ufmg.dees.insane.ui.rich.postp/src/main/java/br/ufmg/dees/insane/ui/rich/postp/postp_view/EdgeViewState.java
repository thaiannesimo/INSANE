/*
 * > /*
>  * INSANE - Interactive Structural Analysis Environment
>  *
>  * Copyright (C) 2003-2004
>  * Universidade Federal de Minas Gerais
>  * Escola de Engenharia
>  * Departamento de Engenharia de Estruturas
>  *
>  * Author's email :     insane@dees.ufmg.br
>  * Author's Website :   http://www.dees.ufmg.br/insane
>  *
>  * This program is free software; you can redistribute it and/or
>  * modify it under the terms of the GNU General Public License
>  * as published by the Free Software Foundation; either version 2
>  * of the License, or any later version.
>  *
>  * This program is distributed in the hope that it will be useful,
>  * but WITHOUT ANY WARRANTY; without even the implied warranty of
>  * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
>  * GNU General Public License for more details.
>  *
>  * You should have received a copy of the GNU General Public License
>  * along with this program; if not, write to the Free Software
>  * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-
> 1307, USA.
 *
 */

package br.ufmg.dees.insane.ui.rich.postp.postp_view;

import java.awt.Color;
import java.awt.Font;
import java.io.Serializable;

/**
 * A class representing the state of the model.
 * @author	Penna, Samuel & Pitangueira, Roque
 * @see     xyplot_view.DesktopPostp
 * @see     xyplot_view.DrawingArea
 * @since   april 2005
 */
public class EdgeViewState implements Serializable {

 	/**
	 * Comment for <code>serialVersionUID</code>
	 */
	private static final long serialVersionUID = 1L;
	
	private Color 	lineColor 		= Color.YELLOW;
	private Color 	lineStateColor 		= Color.RED;
	private Color 	labelColor 		= Color.RED;
	private boolean isLabelOn 		= false;
	
	private float 	lineWindth = 1;
	private float 	lineStateWindth = 1;
	private int 	textSize 	= 10;
	private String 	textFont 	= "Arial";
	private byte 	textStyle 	= Font.PLAIN;
	
	private double  labelXCenter 	= 2.0;
	private double  labelYCenter 	= 2.0;
	private double  labelTextAngle 	= Math.PI/4;
	
	/**
     * The class constructor 
     */
    public EdgeViewState() {
    }

	/**
	 * The method return the labelColor.
	 * @return Returns The labelColor.
	 */
	public Color getLabelColor() {
		return labelColor;
	}

	/**
	 * The method set the field labelColor from the parameter labelColor.
	 * @param labelColor The labelColor to set.
	 */
	public void setLabelColor(Color labelColor) {
		this.labelColor = labelColor;
	}

	/**
	 * The method return the labelTextAngle.
	 * @return Returns The labelTextAngle.
	 */
	public double getLabelTextAngle() {
		return labelTextAngle;
	}

	/**
	 * The method set the field labelTextAngle from the parameter labelTextAngle.
	 * @param labelTextAngle The labelTextAngle to set.
	 */
	public void setLabelTextAngle(double labelTextAngle) {
		this.labelTextAngle = labelTextAngle;
	}

	/**
	 * The method return the labelXCenter.
	 * @return Returns The labelXCenter.
	 */
	public double getLabelXCenter() {
		return labelXCenter;
	}

	/**
	 * The method set the field labelXCenter from the parameter labelXCenter.
	 * @param labelXCenter The labelXCenter to set.
	 */
	public void setLabelXCenter(double labelXCenter) {
		this.labelXCenter = labelXCenter;
	}

	/**
	 * The method return the labelYCenter.
	 * @return Returns The labelYCenter.
	 */
	public double getLabelYCenter() {
		return labelYCenter;
	}

	/**
	 * The method set the field labelYCenter from the parameter labelYCenter.
	 * @param labelYCenter The labelYCenter to set.
	 */
	public void setLabelYCenter(double labelYCenter) {
		this.labelYCenter = labelYCenter;
	}

	/**
	 * The method return the lineColor.
	 * @return Returns The lineColor.
	 */
	public Color getLineColor() {
		return lineColor;
	}

	/**
	 * The method set the field lineColor from the parameter lineColor.
	 * @param lineColor The lineColor to set.
	 */
	public void setLineColor(Color lineColor) {
		this.lineColor = lineColor;
	}

	/**
	 * The method return the lineWindth.
	 * @return Returns The lineWindth.
	 */
	public float getLineWindth() {
		return lineWindth;
	}

	/**
	 * The method set the field lineWindth from the parameter lineWindth.
	 * @param lineWindth The lineWindth to set.
	 */
	public void setLineWindth(float lineWindth) {
		this.lineWindth = lineWindth;
	}

	/**
	 * The method return the markTextStyle.
	 * @return Returns The markTextStyle.
	 */
	public byte getTextStyle() {
		return textStyle;
	}

	/**
	 * The method set the field markTextStyle from the parameter markTextStyle.
	 * @param markTextStyle The markTextStyle to set.
	 */
	public void setTextStyle(byte markTextStyle) {
		this.textStyle = markTextStyle;
	}

	/**
	 * The method return the textFont.
	 * @return Returns The textFont.
	 */
	public String getTextFont() {
		return textFont;
	}

	/**
	 * The method set the field textFont from the parameter textFont.
	 * @param textFont The textFont to set.
	 */
	public void setTextFont(String textFont) {
		this.textFont = textFont;
	}

	/**
	 * The method return the textSize.
	 * @return Returns The textSize.
	 */
	public int getTextSize() {
		return textSize;
	}

	/**
	 * The method set the field textSize from the parameter textSize.
	 * @param textSize The textSize to set.
	 */
	public void setTextSize(int textSize) {
		this.textSize = textSize;
	}

	/**
	 * The method return the islabelOn.
	 * @return Returns The islabelOn.
	 */
	public boolean isLabelOn() {
		return isLabelOn;
	}

	/**
	 * The method set the field islabelOn from the parameter islabelOn.
	 * @param islabelOn The islabelOn to set.
	 */
	public void setIslabelOn(boolean islabelOn) {
		this.isLabelOn = islabelOn;
	}

	public Color getLineStateColor() {
		return lineStateColor;
	}

	public void setLineStateColor(Color lineStateColor) {
		this.lineStateColor = lineStateColor;
	}

	public float getLineStateWindth() {
		return lineStateWindth;
	}

	public void setLineStateWindth(float lineStateWindth) {
		this.lineStateWindth = lineStateWindth;
	}
    
}