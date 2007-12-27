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
package br.ufmg.dees.insane.draw;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.util.Vector;

/**
 * @author Samuel Penna, Roque Pitangueira
 * @since September 2004
 */
public class CaptionDraw extends Draw {

	private boolean captionOn = true;
	private static boolean isLineOn = true;
	private static boolean isMarksOn = true;
	private int captionsNumber;
	private String[] captionLabel;
	private byte captionLabelPlace;
	private int[] captionLabelSize;
	private byte[] captionLabelStyle;
	private String[] captionLabelFont;
	private String title;
	private byte titlePlace;
	private int titleSize;
	private byte titleStyle;
	private String titleFont;
	private byte[] markType;
	private MarkDraw[] mark;
	private int[] markSize;
	private Color titleColor;
	private Color[] lineColor;
	private Color[] markColor;
	private Color[] captionLabelColor;
	private float[] lineWidth;
	private BasicStroke[] gList;

	/**
	 * Constructor.
	 * @param loc location
	 * @param title title
	 * @param capNum capNum
	 * @param lb lb
	 * @param lbSize lbSize
	 */
	public CaptionDraw(Point loc, String title, int capNum, String[] lb, int[] lbSize) {
		this(loc, title, capNum, lb, lbSize, null);
	}

	/**
	 * Constructor.
	 * @param loc location
	 * @param title title
	 * @param capNum capNum
	 * @param lb lb
	 * @param lbSize lbSize
	 * @param represents represents
	 */
	public CaptionDraw(Point loc, String title, int capNum, String[] lb, int[] lbSize, Object represents) {
		this.title = title;
		this.captionsNumber = capNum;
		this.gList = new BasicStroke[this.captionsNumber];
		this.lineWidth = new float[this.captionsNumber];
		this.mark = new MarkDraw[this.captionsNumber];
		this.markSize = new int[this.captionsNumber];
		this.lineColor = new Color[this.captionsNumber];
		this.markColor = new Color[this.captionsNumber];
		this.captionLabelColor = new Color[this.captionsNumber];
		this.captionLabel = new String[captionsNumber];
		this.captionLabelFont = new String[captionsNumber];
		this.captionLabelSize = lbSize;
		this.captionLabelStyle = new byte[captionsNumber];
		this.captionLabel = lb;
		this.captionLabelSize = lbSize;
		this.setLocation(loc);
		// this.setSize(new Dimension(size,size));
		this.setRepresents(represents);
	}

	/**
	 * Constructor.
	 */
	public CaptionDraw() {

	}

	/** {@inheritDoc} */
	@Override
	public void draw(Graphics2D g2) {

		int x = this.getLocation().x;
		int y = this.getLocation().y;

		g2.setColor(titleColor);
		g2.setFont(new Font(this.titleFont, this.titleStyle, this.titleSize));
		FontMetrics metrics = g2.getFontMetrics();
		int txtHeight = metrics.getHeight();
		x += 50;
		y += txtHeight;
		g2.drawString(title, x, y);

		x += 20;
		y += 10;

		for (int i = 0; i < captionsNumber; i++) {

			g2.setFont(new Font(this.getCaptionLabelFont()[i], this.getCaptionLabelStyle()[i], this.getCaptionLabelSize()[i]));
			FontMetrics metrics2 = g2.getFontMetrics();
			float txtLabelHeight = metrics2.getHeight();
			if (isLineOn) {
				g2.setColor(lineColor[i]);
				g2.setStroke(gList[i]);
				g2.drawLine(x - 20, y + (int) txtLabelHeight / 2, x + 20, y + (int) txtLabelHeight / 2);
			}
			if (isMarksOn) {
				mark[i].setSize(new Dimension(this.markSize[i], this.markSize[i]));
				mark[i].setLocation(new Point(x, y + (int) txtLabelHeight / 2));
				g2.setColor(markColor[i]);
				g2.setStroke(new BasicStroke(lineWidth[i], BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
				this.mark[i].setLabelOn(false);
				mark[i].draw(g2);
			}
			g2.setColor(this.getCaptionLabelColor()[i]);
			g2.drawString(this.getCaptionLabel()[i], (x + 35), (y + txtLabelHeight / 1.35f));

			y += metrics2.getHeight() + 5;
		}

	}

	/** {@inheritDoc} */
	@Override
	public Rectangle getBounds() {

		int x1 = this.getLocation().x;
		int y1 = this.getLocation().y;
		int x2 = this.getSize().width;
		int y2 = this.getSize().height;

		Rectangle rect = new Rectangle(x1, y1, x2 - x1, y2 - y1);

		return rect;
	}

	/** {@inheritDoc} */
	@Override
	public Vector<Object> getShapes() {
		return null;
	}

	/**
	 * @return the captionOn
	 */
	public boolean isCaptionOn() {
		return captionOn;
	}

	/**
	 * @param captionOn the captionOn to set
	 */
	public void setCaptionOn(boolean captionOn) {
		this.captionOn = captionOn;
	}

	/**
	 * @return the isLineOn
	 */
	public static boolean isLineOn() {
		return isLineOn;
	}

	/**
	 * @param isLineOn the isLineOn to set
	 */
	public static void setLineOn(boolean isLineOn) {
		CaptionDraw.isLineOn = isLineOn;
	}

	/**
	 * @return the isMarksOn
	 */
	public static boolean isMarksOn() {
		return isMarksOn;
	}

	/**
	 * @param isMarksOn the isMarksOn to set
	 */
	public static void setMarksOn(boolean isMarksOn) {
		CaptionDraw.isMarksOn = isMarksOn;
	}

	/**
	 * @return the captionsNumber
	 */
	public int getCaptionsNumber() {
		return captionsNumber;
	}

	/**
	 * @param captionsNumber the captionsNumber to set
	 */
	public void setCaptionsNumber(int captionsNumber) {
		this.captionsNumber = captionsNumber;
	}

	/**
	 * @return the title
	 */
	public String getTitle() {
		return title;
	}

	/**
	 * @param title the title to set
	 */
	public void setTitle(String title) {
		this.title = title;
	}

	/**
	 * @return the titlePlace
	 */
	public byte getTitlePlace() {
		return titlePlace;
	}

	/**
	 * @param titlePlace the titlePlace to set
	 */
	public void setTitlePlace(byte titlePlace) {
		this.titlePlace = titlePlace;
	}

	/**
	 * @return the titleSize
	 */
	public int getTitleSize() {
		return titleSize;
	}

	/**
	 * @param titleSize the titleSize to set
	 */
	public void setTitleSize(int titleSize) {
		this.titleSize = titleSize;
	}

	/**
	 * @return the titleStyle
	 */
	public byte getTitleStyle() {
		return titleStyle;
	}

	/**
	 * @param titleStyle the titleStyle to set
	 */
	public void setTitleStyle(byte titleStyle) {
		this.titleStyle = titleStyle;
	}

	/**
	 * @return the titleFont
	 */
	public String getTitleFont() {
		return titleFont;
	}

	/**
	 * @param titleFont the titleFont to set
	 */
	public void setTitleFont(String titleFont) {
		this.titleFont = titleFont;
	}

	/**
	 * @return the markType
	 */
	public byte[] getMarkType() {
		return markType;
	}

	/**
	 * @param markType the markType to set
	 */
	public void setMarkType(byte[] markType) {
		this.markType = markType;
	}

	/**
	 * @return the mark
	 */
	public MarkDraw[] getMark() {
		return mark;
	}

	/**
	 * @param mark the mark to set
	 */
	public void setMark(MarkDraw[] mark) {
		this.mark = mark;
	}

	/**
	 * @return the markSize
	 */
	public int[] getMarkSize() {
		return markSize;
	}

	/**
	 * @param markSize the markSize to set
	 */
	public void setMarkSize(int[] markSize) {
		this.markSize = markSize;
	}

	/**
	 * @return the titleColor
	 */
	public Color getTitleColor() {
		return titleColor;
	}

	/**
	 * @param titleColor the titleColor to set
	 */
	public void setTitleColor(Color titleColor) {
		this.titleColor = titleColor;
	}

	/**
	 * @return the lineColor
	 */
	public Color[] getLineColor() {
		return lineColor;
	}

	/**
	 * @param lineColor the lineColor to set
	 */
	public void setLineColor(Color[] lineColor) {
		this.lineColor = lineColor;
	}

	/**
	 * @return the markColor
	 */
	public Color[] getMarkColor() {
		return markColor;
	}

	/**
	 * @param markColor the markColor to set
	 */
	public void setMarkColor(Color[] markColor) {
		this.markColor = markColor;
	}

	/**
	 * @return the lineWidth
	 */
	public float[] getLineWidth() {
		return lineWidth;
	}

	/**
	 * @param lineWidth the lineWidth to set
	 */
	public void setLineWidth(float[] lineWidth) {
		this.lineWidth = lineWidth;
	}

	/**
	 * @return the gList
	 */
	public BasicStroke[] getGList() {
		return gList;
	}

	/**
	 * @param list the gList to set
	 */
	public void setGList(BasicStroke[] list) {
		gList = list;
	}

	/**
	 * @return the captionLabelFont
	 */
	public String[] getCaptionLabelFont() {
		return captionLabelFont;
	}

	/**
	 * @param captionLabelFont the captionLabelFont to set
	 */
	public void setCaptionLabelFont(String[] captionLabelFont) {
		this.captionLabelFont = captionLabelFont;
	}

	/**
	 * @return the captionLabelColor
	 */
	public Color[] getCaptionLabelColor() {
		return captionLabelColor;
	}

	/**
	 * @param captionLabelColor the captionLabelColor to set
	 */
	public void setCaptionLabelColor(Color[] captionLabelColor) {
		this.captionLabelColor = captionLabelColor;
	}

	/**
	 * @return the captionLabel
	 */
	public String[] getCaptionLabel() {
		return captionLabel;
	}

	/**
	 * @param captionLabel the captionLabel to set
	 */
	public void setCaptionLabel(String[] captionLabel) {
		this.captionLabel = captionLabel;
	}

	/**
	 * @return the captionLabelPlace
	 */
	public byte getCaptionLabelPlace() {
		return captionLabelPlace;
	}

	/**
	 * @param captionLabelPlace the captionLabelPlace to set
	 */
	public void setCaptionLabelPlace(byte captionLabelPlace) {
		this.captionLabelPlace = captionLabelPlace;
	}

	/**
	 * @return the captionLabelSize
	 */
	public int[] getCaptionLabelSize() {
		return captionLabelSize;
	}

	/**
	 * @param captionLabelSize the captionLabelSize to set
	 */
	public void setCaptionLabelSize(int[] captionLabelSize) {
		this.captionLabelSize = captionLabelSize;
	}

	/**
	 * @return the captionLabelStyle
	 */
	public byte[] getCaptionLabelStyle() {
		return captionLabelStyle;
	}

	/**
	 * @param captionLabelStyle the captionLabelStyle to set
	 */
	public void setCaptionLabelStyle(byte[] captionLabelStyle) {
		this.captionLabelStyle = captionLabelStyle;
	}
	
}
