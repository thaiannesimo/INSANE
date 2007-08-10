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

import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.geom.AffineTransform;
import java.awt.geom.GeneralPath;
import java.util.Vector;

/**
 * @author Fonseca, Flavio & Pitangueira, Roque
 * @since	July 2004
 */
public class DeformDraw extends Draw {
	
	private double factor;
	private double[] x2;
	private double[] dx;
	private double[] dy;
	
//*****************************************************************************
	
    public DeformDraw(int n, double[] x2, double[] dx, double[] dy) {
        this.x2 = new double[n];
		this.dx = new double[n];
		this.dy = new double[n];
		for (int i=0; i<n; i++) {
			this.x2[i] = x2[i];
			this.dx[i] = dx[i];
			this.dy[i] = dy[i];
		}
    }
	
//*****************************************************************************
	
    public DeformDraw() {
    }
	
//*****************************************************************************
	
	public void setFactor(double a) {
		this.factor = a;
	}
	
//*****************************************************************************
	
	public double getFactor() {
		return factor;
	}
	
//*****************************************************************************
	
    @Override
	public boolean equals(Object obj) {
        return false;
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
        
		int x1 = this.getLocation().x;
        int y1 = this.getLocation().y;
		double scale = this.getScale();
		
		int n = this.x2.length;
		
		GeneralPath gp = new GeneralPath();
		
		float x0 = x1 - (float)(this.x2[0]) - (float)(this.dx[0] * scale);
		float y0 = y1 - (float)(this.dy[0] * scale);
		gp.moveTo(x0, y0);
		
		for (int i=1; i<n; i++) {
			
			float x = x1 + (float)(this.x2[i]) - (float)(this.dx[i] * scale);
			float y = y1 - (float)(this.dy[i] * scale);
			gp.lineTo(x, y);
			
		}
		
		AffineTransform rot = new AffineTransform();
		rot.rotate(this.getAngle()*(-1), x1, y1);
		g2.draw(rot.createTransformedShape(gp));
		
    } 
    
//*****************************************************************************
	
    /**
     * Returns the draw bounds in device units.
     *
     * @return the draw bounds
     */
    @Override
	public Rectangle getBounds() {
        
        int x1 = this.getLocation().x;
        int y1 = this.getLocation().y;
        int x2 = this.getSize().width;
        int y2 = this.getSize().height;
        
        Rectangle rect = new Rectangle(x1, y1, x2 - x1, y2 - y1);
        
        return rect;
    }
    
//*****************************************************************************
}
