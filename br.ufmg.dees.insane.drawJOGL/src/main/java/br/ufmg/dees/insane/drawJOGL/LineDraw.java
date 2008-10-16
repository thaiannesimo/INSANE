package br.ufmg.dees.insane.drawJOGL;


import java.awt.Rectangle;

import javax.media.opengl.GL;

import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * @author Fonseca, Flavio & Pitangueira, Roque
 * @since	April 2004
 */
public class LineDraw {
    
	
	IPoint3d pi;
	IPoint3d pf;
//*****************************************************************************
	
    public LineDraw(IPoint3d pi,IPoint3d pf) {
    	this.pi = pi;
    	this.pf = pf;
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
        gl.glBegin(GL.GL_LINES);
        gl.glColor3f(1.0f,1.0f,0);
        gl.glVertex3d(pi.getX(),pi.getY(),pi.getZ());
        gl.glVertex3d(pf.getX(),pf.getY(),pf.getZ());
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
