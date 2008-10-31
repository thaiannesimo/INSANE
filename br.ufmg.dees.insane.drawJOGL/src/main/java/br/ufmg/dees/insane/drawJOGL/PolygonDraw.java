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
package br.ufmg.dees.insane.drawJOGL;

import java.awt.Color;
import java.awt.Rectangle;
import java.util.ArrayList;

import javax.media.opengl.GL;

import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * @author Débora Cordeiro
 * @since  2008
 */
public class PolygonDraw extends Draw{
	
    
	ArrayList<IPoint3d> pointsList;
	
	Color colorL = new Color(255, 255, 0);
	Color colorB = new Color(255, 0, 0);
	
    public PolygonDraw(ArrayList<IPoint3d> pointsList) {
    	this.pointsList = pointsList;
    	
    }
 
    public void draw(GL gl) {
    	gl.glPushMatrix();
    	gl.glPointSize(5);
    	
    	
        gl.glBegin(GL.GL_POLYGON);
    	
         
    
        float[] colorsB = new float[3];
        colorB.getRGBColorComponents(colorsB);
        gl.glColor3f(colorsB[0], colorsB[1], colorsB[2]);
         
        for (int i = 0; i < pointsList.size(); i++) {
         	gl.glVertex3d(pointsList.get(i).getX(),pointsList.get(i).getY(),pointsList.get(i).getZ());	
 		}
                
        gl.glEnd();
        
        gl.glBegin(GL.GL_LINE_LOOP);
        
        
        float[] colorsL = new float[3];
        colorL.getRGBColorComponents(colorsL);
        gl.glColor3f(colorsL[0], colorsL[1], colorsL[2]);
        
        for (int i = 0; i < pointsList.size(); i++) {
        	gl.glVertex3d(pointsList.get(i).getX(),pointsList.get(i).getY(),pointsList.get(i).getZ());	
		}
               
        gl.glEnd();
        
    	    
        
        gl.glFlush();
        gl.glPopMatrix();
    } 
    
	
    /**
     * Returns the draw bounds in device units.
     *
     * @return the draw bounds
     */
    public Rectangle getBounds() {
                
        return new Rectangle();
    }

	/**
	 * @return the colorL
	 */
	public Color getColorL() {
		return colorL;
	}

	/**
	 * @param colorL the colorL to set
	 */
	public void setColorL(Color colorL) {
		this.colorL = colorL;
	}

	/**
	 * @return the colorB
	 */
	public Color getColorB() {
		return colorB;
	}

	/**
	 * @param colorB the colorB to set
	 */
	public void setColorB(Color colorB) {
		this.colorB = colorB;
	}
}
