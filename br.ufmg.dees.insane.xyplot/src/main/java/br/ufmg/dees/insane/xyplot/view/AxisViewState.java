/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.insane.dees.ufmg.br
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
 */
package br.ufmg.dees.insane.xyplot.view;

import java.awt.Color;
import java.awt.Font;
import java.io.Serializable;

import br.ufmg.dees.insane.draw.MarkDraw;

/**
 * A class representing the state of the model.
 * @author Sameul Penna, Roque Pitangueira
 * @see xyplot_view.InternalInterfaceXYPlot
 * @see xyplot_view.DrawingArea
 * @since April 2005
 */
public class AxisViewState implements Serializable {

	private static final long serialVersionUID = 1L;

	private String label;
	private Color axisColor = Color.YELLOW;
	private Color titleColor = Color.YELLOW;
	private boolean isAxisOn = true;
	private boolean isTitleOn = true;
	private boolean isMarksOn = true;
	private boolean isMarksTextOn = true;

	private int markSize = 10;
	private int markTextSize = 10;
	private byte markTextPlace = MarkDraw.SOUTH;
	private String markTextFont = "Arial";
	private byte markTextStyle = Font.ITALIC;

	private double titleXCenter = 2.0;
	private double titleYCenter = 2.0;
	private double titleTextAngle = Math.PI / 4;
	private int titleTextSize = 12;
	private String titleTextFont = "Arial";
	private byte titleTextStyle = Font.HANGING_BASELINE;

	/**
	 * The class constructor.
	 */
	public AxisViewState() {
	}

	/**
	 * @return the axisColor.
	 */
	public Color getAxisColor() {
		return axisColor;
	}

	/**
	 * @return the axis title color
	 */
	public Color getAxisTitleColor() {
		return titleColor;
	}

	/**
	 * @return if axis is on
	 */
	public boolean isAxisOn() {
		return isAxisOn;
	}

	/**
	 * @return if marks is on
	 */
	public boolean isMarksOn() {
		return isMarksOn;
	}

	/**
	 * @return if marks text is on
	 */
	public boolean isMarksTextOn() {
		return isMarksTextOn;
	}

	/**
	 * @return if title is on
	 */
	public boolean isTitleOn() {
		return isTitleOn;
	}

	/**
	 * @return the markSize.
	 */
	public int getMarkSize() {
		return markSize;
	}

	/**
	 * @return the markTextPlace.
	 */
	public byte getMarkTextPlace() {
		return markTextPlace;
	}

	/**
	 * @return the markTextSize.
	 */
	public int getMarkTextSize() {
		return markTextSize;
	}

	/**
	 * @return the markTextFont.
	 */
	public String getMarkTextFont() {
		return markTextFont;
	}

	/**
	 * @return the markTextStyle.
	 */
	public byte getMarkTextStyle() {
		return markTextStyle;
	}

	/**
	 * @return the titleXCenter.
	 */
	public double getTitleXCenter() {
		return titleXCenter;
	}

	/**
	 * @return the titleYCenter.
	 */
	public double getTitleYCenter() {
		return titleYCenter;
	}

	/**
	 * @return the titleTextAngle.
	 */
	public double getTitleTextAngle() {
		return titleTextAngle;
	}

	/**
	 * @return the titleTextSize.
	 */
	public int getTitleTextSize() {
		return titleTextSize;
	}

	/**
	 * @return the titleTextFont.
	 */
	public String getTitleTextFont() {
		return titleTextFont;
	}

	/**
	 * @return the titleTextStyle.
	 */
	public byte getTitleTextStyle() {
		return titleTextStyle;
	}

	/**
	 * @param c The axisColor to set.
	 */
	public void setAxisColor(Color c) {
		this.axisColor = c;
	}

	/**
	 * @param c The axisTitleColor to set.
	 */
	public void setAxisTitleColor(Color c) {
		this.titleColor = c;
	}

	/**
	 * @param m The isAxisOn to set.
	 */
	public void setAxisOn(boolean m) {
		this.isAxisOn = m;
	}

	/**
	 * @param m The isTitleOn to set.
	 */
	public void setTitleOn(boolean m) {
		this.isTitleOn = m;
	}

	/**
	 * @param m The isMarksOn to set.
	 */
	public void setMarksOn(boolean m) {
		this.isMarksOn = m;
	}

	/**
	 * @param m The isMarksTextOn to set.
	 */
	public void setMarksTextOn(boolean m) {
		this.isMarksTextOn = m;
	}

	/**
	 * @param ms The markSize to set.
	 */
	public void setMarkSize(int ms) {
		this.markSize = ms;
	}

	/**
	 * @param mtp The markTextPlace to set.
	 */
	public void setMarkTextPlace(byte mtp) {
		this.markTextPlace = mtp;
	}

	/**
	 * @param mts The markTextSize to set.
	 */
	public void setMarkTextSize(int mts) {
		this.markTextSize = mts;
	}

	/**
	 * @param mtf The markTextFont to set.
	 */
	public void setMarkTextFont(String mtf) {
		this.markTextFont = mtf;
	}

	/**
	 * @param t The titleTextFont to set.
	 */
	public void setTitleTextFont(String t) {
		this.titleTextFont = t;
	}

	/**
	 * @param mts The markTextStyle to set.
	 */
	public void setMarkTextStyle(byte mts) {
		this.markTextStyle = mts;
	}

	/**
	 * @param xc The titleXCenter to set.
	 */
	public void setTitleXCenter(double xc) {
		this.titleXCenter = xc;
	}

	/**
	 * @param yc The titleYCenter to set.
	 */
	public void setTitleYCenter(double yc) {
		this.titleYCenter = yc;
	}

	/**
	 * @param a The titleTextAngle to set.
	 */
	public void setTitleTextAngle(double a) {
		this.titleTextAngle = a;
	}

	/**
	 * @param titleTextSize  The titleTextSize to set.
	 */
	public void setTitleTextSize(int titleTextSize) {
		this.titleTextSize = titleTextSize;
	}

	/**
	 * @param titleTextStyle  The titleTextStyle to set.
	 */
	public void setTitleTextStyle(byte titleTextStyle) {
		this.titleTextStyle = titleTextStyle;
	}

	/**
	 * @return  Returns the label.
	 */
	public String getLabel() {
		return label;
	}

	/**
	 * @param label  The label to set.
	 */
	public void setLabel(String label) {
		this.label = label;
	}
	
}
