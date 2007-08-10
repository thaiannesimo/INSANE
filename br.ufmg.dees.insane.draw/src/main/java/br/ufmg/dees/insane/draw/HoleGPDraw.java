/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2006
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 *
 * Author's email :     insane@dees.ufmg.br
 * Author's Website :   http://www.dees.ufmg.br/insane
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
 
package br.ufmg.dees.insane.draw;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.geom.GeneralPath;
import java.awt.geom.Point2D;
import java.util.Vector;

/**
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since	16/06/2007
 * @version 09/07/2007
 */
public class HoleGPDraw extends Draw{
	
	private GeneralPath faceGenPath;
	private int loopNumber;
    
//  ****************************************************************************	
	
	public HoleGPDraw(Object represents, GeneralPath faceGenPath, int loopNumber) 
	{
		this.faceGenPath = faceGenPath;
		this.loopNumber = loopNumber;
		this.setRepresents(represents);
	}
	

//  *****************************************************************************
	
    @Override
	public Vector<Object> getShapes() 
    {
        return null;
    }
    
//  *****************************************************************************
	
    /**
     * Draws in a given Graphics.
     *
     * @see   java.awt.Graphics
     */
    @Override
	public void draw(Graphics2D g2)
    {
		if (isSelected())
		{ 
			GeneralPath shape = this.faceGenPath;
			Color trans = new Color(0.0f,1.0f,1.0f,0.5f);
			g2.setPaint(trans);
			g2.fill(shape);
		}
    } 
    
//	****************************************************************************
	
	/** Verify if the area contains a point. */
	@Override
	public boolean contains(Point p) 
	{
		Point2D p2d = new Point2D.Double(p.getX(), p.getY());
		return this.faceGenPath.contains(p2d);
	}	
    
//  ****************************************************************************
	
    /** Returns the draw bounds in device units. */
    @Override
	public Rectangle getBounds()
    {
        return null;
    }
	
//  ****************************************************************************
	/**
	 * @return the loopNumber
	 */
	public int getLoopNumber() {
		return loopNumber;
	}

//*****************************************************************************
}
