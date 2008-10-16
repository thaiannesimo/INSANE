package br.ufmg.dees.insane.drawingAreaJOGL.controller;

import java.awt.Point;

import javax.media.opengl.GLAutoDrawable;

import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

public interface Composable {

    /**
     * 
     */
    public void compose();

    public String getLabel();

    public void display(GLAutoDrawable drawable);

    public void select(Point p);

    public void selectAll();
    
    public void unSelectAll();

    public boolean contains(IPoint3d p3d);

    public boolean isOn();

    public void setIsOn(boolean isOn);
    
    /**
	 * Sets the view characteristics of the compose.
	 * @param visualizable A object representing the view characteristic of the compose
	 */
	public void setVisualizable(Visualizable visualizable);

	/**
	 * Gets the view characteristics of the compose.
	 * @return A object representing the view characteristic of the compose
	 */
	public Visualizable getVisualizable();

}
