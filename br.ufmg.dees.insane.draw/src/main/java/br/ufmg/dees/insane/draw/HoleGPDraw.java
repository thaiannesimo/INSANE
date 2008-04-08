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

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.geom.GeneralPath;
import java.awt.geom.Point2D;
import java.util.Vector;

/**
 * @author Reginaldo Ferreira, Roque Pitangueira
 * @since	16/06/2007
 * @version 09/07/2007
 */
public class HoleGPDraw extends Draw {

	private final GeneralPath faceGenPath;
	private final int loopNumber;

	/**
	 * Constructor.
	 * @param represents represents
	 * @param faceGenPath faceGenPath
	 * @param loopNumber loopNumber
	 */
	public HoleGPDraw(Object represents, GeneralPath faceGenPath, int loopNumber) {
		this.faceGenPath = faceGenPath;
		this.loopNumber = loopNumber;
		this.setRepresents(represents);
	}

	/** {@inheritDoc} */
	@Override
	public Vector<Object> getShapes() {
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public void draw(Graphics2D g2) {
		if (isSelected()) {
			Color color = this.getGeneralVisualizable().getSelectColor();
			float red = (color.getRed() / 255f);
			float green = (color.getGreen() / 255f);
			float blue = (color.getBlue() / 255f);
			Color selectColor = new Color(red, green, blue, 0.5f);
			g2.setPaint(selectColor);
			g2.fill(faceGenPath);
		}
	}

	/** {@inheritDoc} */
	@Override
	public boolean contains(Point p) {
		Point2D p2d = new Point2D.Double(p.getX(), p.getY());
		return this.faceGenPath.contains(p2d);
	}

	/** {@inheritDoc} */
	@Override
	public Rectangle getBounds() {
		return null;
	}

	/**
	 * @return the loopNumber
	 */
	public int getLoopNumber() {
		return loopNumber;
	}
	
}
