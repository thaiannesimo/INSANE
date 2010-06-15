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
package br.ufmg.dees.insane.xyzPlotJOGL.view;

import java.awt.Color;
import java.awt.Font;
import java.io.Serializable;

/**
 * A class representing the state of the model.
 * @author Samuel Penna, Roque Pitangueira
 * @see xyplot_view.InternalInterfaceXYPlot
 * @see xyplot_view.DrawingArea
 * @since April 2005
 */
public class TitleVisualizable implements Serializable {

	private static final long serialVersionUID = 1L;
	private Color color = Color.RED;
	private boolean isTitleOn = true;
	private int titleSize = 12;
	private String titleFont = "Arial";
	private byte titleStyle = Font.PLAIN;
	private double xCenterPosition = 0.0;
	private double yCenterPosition = 0.0;
	private final double titleAngle = 0.0;

	/**
	 * @return  Returns the color.
	 */
	public Color getColor() {
		return color;
	}

	/**
	 * @return if title is on
	 */
	public boolean isTitleOn() {
		return isTitleOn;
	}

	/**
	 * @return  Returns the titleSize.
	 */
	public int getTitleSize() {
		return titleSize;
	}

	/**
	 * @return  Returns the titleFont.
	 */
	public String getTitleFont() {
		return titleFont;
	}

	/**
	 * @return  Returns the titleStyle.
	 */
	public byte getTitleStyle() {
		return titleStyle;
	}

	/**
	 * @return  Returns the xCenterPosition.
	 */
	public double getXCenterPosition() {
		return xCenterPosition;
	}

	/**
	 * @return  Returns the yCenterPosition.
	 */
	public double getYCenterPosition() {
		return this.yCenterPosition;
	}

	/**
	 * @return title angle
	 */
	public double getAngle() {
		return titleAngle;
	}

	/**
	 * @param c The color to set.
	 */
	public void setColor(Color c) {
		this.color = c;
	}

	/**
	 * @param m The isTitleOn to set.
	 */
	public void setTitleOn(boolean m) {
		this.isTitleOn = m;
	}

	/**
	 * @param ts The titleSize to set.
	 */
	public void setTitleSize(int ts) {
		this.titleSize = ts;
	}

	/**
	 * @param tf The titleFont to set.
	 */
	public void setTitleFont(String tf) {
		this.titleFont = tf;
	}

	/**
	 * @param ts The titleStyle to set.
	 */
	public void setTitleStyle(byte ts) {
		this.titleStyle = ts;
	}

	/**
	 * @param x The xCenterPosition to set.
	 */
	public void setXCenterPosition(double x) {
		this.xCenterPosition = x;
	}

	/**
	 * @param y The yCenterPosition to set.
	 */
	public void setYCenterPosition(double y) {
		this.yCenterPosition = y;
	}
	
}
