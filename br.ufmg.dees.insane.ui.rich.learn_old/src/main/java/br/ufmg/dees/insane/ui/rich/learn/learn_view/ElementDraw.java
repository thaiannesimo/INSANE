/*
* INSANE - Interactive Structural Analysis Environment
*
* Copyright (C) 2003-2005
* Universidade Federal de Minas Gerais
* Escola de Engenharia
* Departamento de Engenharia de Estruturas
* 
* Author's email :    insane@dees.ufmg.br
* Author's website :  http://www.dees.ufmg.br/insane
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
package br.ufmg.dees.insane.ui.rich.learn.learn_view;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.geom.GeneralPath;
import java.util.Vector;

import br.ufmg.dees.insane.draw.Draw;

public class ElementDraw extends Draw {
	
	DrawingArea da;
	int mediumX = 0;
	int mediumY = 0;
	
//*****************************************************************************
	
	public ElementDraw(DrawingArea da, Object represents) {
		this.da = da;
		this.setRepresents(represents);
	}
	
//*****************************************************************************
	
    @Override
	public Vector<Object> getShapes() {
        return null;
    }
	
//*****************************************************************************
	
    /**
     * Draws in a given Graphics.
     *
     * @see   java.awt.Graphics
     */
	@Override
	public void draw(Graphics2D g2) {
		GeneralPath element = getElement();
		g2.fill(element);
		
		Color currentColor = g2.getColor();
		if (isSelected()) {
			g2.setColor( Color.red );
			g2.fill(element);
			g2.setColor( Color.black );
			this.drawLabel(g2);
		}
		g2.setColor(currentColor);
		
	}
	
//*****************************************************************************
	
	public void drawLabel(Graphics2D g2) {}
	
//*****************************************************************************
	
	public void drawBoundary(Graphics2D g2) {
		GeneralPath element = getElement();
		g2.draw(element);
	}
	
//*****************************************************************************
	
	/**
	 * Returns the draw bounds in device units.
	 *
	 * @return the draw bounds
	 */
	@Override
	public Rectangle getBounds() {
		GeneralPath element = getElement();
        return element.getBounds();
    }
    
//*****************************************************************************
	
	@Override
	public boolean contains(Point p) {
		GeneralPath element = getElement();
		return element.contains(p);
	}
	
//*****************************************************************************
	
	public GeneralPath getElement() {
		return null;
	}
	
//*****************************************************************************
}
