package br.ufmg.dees.insane.drawJOGL;


import java.awt.Rectangle;

import javax.media.opengl.GL;

import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * @author Fonseca, Flavio & Pitangueira, Roque
 * @since	April 2004
 */
public class PointDraw {
    
	IPoint3d rep;
	//Point p;
//*****************************************************************************
	
    public PointDraw(IPoint3d rep) {
    	this.rep = rep;
    	//this.rep = rep;
    }
    
//*****************************************************************************
	
  
//*****************************************************************************
	
    /**
     * Draws in a given Graphics.
     *
     * @see   java.awt.Graphics
     */
    public void draw(GL gl) {
    	gl.glPushMatrix();
    	gl.glPointSize(5);
        gl.glBegin(GL.GL_POINTS);
        gl.glColor3f(1.0f,0,0);
        gl.glVertex3d(rep.getX(),rep.getY(),rep.getZ());
        gl.glEnd();
        gl.glFlush();
        gl.glPopMatrix();
    } 
    
//*****************************************************************************
	
    /**
     * Returns the draw bounds in device units.
     *
     * @return the draw bounds
     */
    public Rectangle getBounds() {
        
        
        return new Rectangle();
    }
	
//*****************************************************************************
}
