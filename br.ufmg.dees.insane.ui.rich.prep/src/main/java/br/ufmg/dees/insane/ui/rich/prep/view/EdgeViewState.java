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

package br.ufmg.dees.insane.ui.rich.prep.view;

import java.awt.Color;
import java.awt.Font;
import java.io.Serializable;
import java.util.ArrayList;

import br.ufmg.dees.insane.draw.MarkDraw;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;

/**
 * A class representing the state of the model.
 * @author	Ferreira, Reginaldo & Pitangueira, Roque
 * @since   14/03/2007
 */
public class EdgeViewState implements Serializable {

 	/**
	 * Comment for <code>serialVersionUID</code>
	 */
	private static final long serialVersionUID = 1L;
	
	private Color 	lineColor 		= Color.WHITE;
	private Color 	labelColor 		= Color.WHITE;
	private boolean isLabelOn 		= true;
	
	private float 	lineWindth      = 4.0f;
	private float 	lineStateWindth = 1.0f;
	
	private int 	textSize 	= 10;
	private String 	textFont 	= "Arial";
	private byte 	textStyle 	= Font.PLAIN;
	
	private byte 	markType 	= MarkDraw.CIRC;
	
	private double  labelTextAngle 	= Math.PI/4;
	
	private ArrayList<Edge> invisibleList = new ArrayList<Edge>();
		
//  ****************************************************************************	
	
	/**
     * The class constructor 
     */
    public EdgeViewState() {
    }

//  ****************************************************************************    
	/**
	 * The method return the isLabelOn.
	 * @return Returns The isLabelOn.
	 */
	public boolean isLabelOn() {
		return isLabelOn;
	}

//  ****************************************************************************	
	/**
	 * The method set the field isLabelOn from the parameter isLabelOn.
	 * @param isLabelOn The isLabelOn to set.
	 */
	public void setLabelOn(boolean isLabelOn) {
		this.isLabelOn = isLabelOn;
	}

//  ****************************************************************************	
	
	/**
	 * The method return the labelColor.
	 * @return Returns The labelColor.
	 */
	public Color getLabelColor() {
		return labelColor;
	}

//  ****************************************************************************	
	
	/**
	 * The method set the field labelColor from the parameter labelColor.
	 * @param labelColor The labelColor to set.
	 */
	public void setLabelColor(Color labelColor) {
		this.labelColor = labelColor;
	}

//  ****************************************************************************	
	
	/**
	 * The method return the labelTextAngle.
	 * @return Returns The labelTextAngle.
	 */
	public double getLabelTextAngle() {
		return labelTextAngle;
	}

//  ****************************************************************************
	
	/**
	 * The method set the field labelTextAngle from the parameter labelTextAngle.
	 * @param labelTextAngle The labelTextAngle to set.
	 */
	public void setLabelTextAngle(double labelTextAngle) {
		this.labelTextAngle = labelTextAngle;
	}
	
//  ****************************************************************************
	
	/**
	 * The method return the lineColor.
	 * @return Returns The lineColor.
	 */
	public Color getLineColor() {
		return lineColor;
	}
	
//  ****************************************************************************

	/**
	 * The method set the field lineColor from the parameter lineColor.
	 * @param lineColor The lineColor to set.
	 */
	public void setLineColor(Color lineColor) {
		this.lineColor = lineColor;
	}
	
//  ****************************************************************************

	/**
	 * The method return the markType.
	 * @return Returns The markType.
	 */
	public byte getMarkType() {
		return markType;
	}

	
//  ****************************************************************************
	
	/**
	 * The method set the field markType from the parameter markType.
	 * @param markType The markType to set.
	 */
	public void setMarkType(byte markType) {
		this.markType = markType;
	}
	
//  ****************************************************************************

	/**
	 * The method return the textFont.
	 * @return Returns The textFont.
	 */
	public String getTextFont() {
		return textFont;
	}

//  ****************************************************************************
	
	/**
	 * The method set the field textFont from the parameter textFont.
	 * @param textFont The textFont to set.
	 */
	public void setTextFont(String textFont) {
		this.textFont = textFont;
	}
	
//  ****************************************************************************	

	/**
	 * The method return the textSize.
	 * @return Returns The textSize.
	 */
	public int getTextSize() {
		return textSize;
	}
	
//  ****************************************************************************

	/**
	 * The method set the field textSize from the parameter textSize.
	 * @param textSize The textSize to set.
	 */
	public void setTextSize(int textSize) {
		this.textSize = textSize;
	}
	
//  ****************************************************************************

	/**
	 * The method return the textStyle.
	 * @return Returns The textStyle.
	 */
	public byte getTextStyle() {
		return textStyle;
	}
	
//  ****************************************************************************

	/**
	 * The method set the field textStyle from the parameter textStyle.
	 * @param textStyle The textStyle to set.
	 */
	public void setTextStyle(byte textStyle) {
		this.textStyle = textStyle;
	}
	
//  ****************************************************************************	
	
	/**
	 * The method return the lineWindth.
	 * @return Returns The lineWindth.
	 */
	public float getLineWindth() {
		return lineWindth;
	}

//  ****************************************************************************	
	
	/**
	 * The method set the field lineWindth from the parameter lineWindth.
	 * @param lineWindth The lineWindth to set.
	 */
	public void setLineWindth(float lineWindth) {
		this.lineWindth = lineWindth;
	}	
	
//  ****************************************************************************	
	
	public float getLineStateWindth()
	{
		return lineStateWindth;
	}

//  ****************************************************************************	
	
	public void setLineStateWindth(float lineStateWindth)
	{
		this.lineStateWindth = lineStateWindth;
	}

	public ArrayList<Edge> getInvisibleList() {
		return invisibleList;
	}

	public void setInvisibleList(ArrayList<Edge> visibility) {
		this.invisibleList = visibility;
	}	

//  ****************************************************************************  
}