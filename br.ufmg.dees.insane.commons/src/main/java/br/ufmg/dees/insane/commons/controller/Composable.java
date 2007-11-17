package br.ufmg.dees.insane.commons.controller;

import java.awt.Graphics2D;
import java.awt.Point;

import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.util.IPoint3d;

/**
 * An auxiliar interface for the controller classes of the insane system.
 * @author Fernandez, Luiz Henrrique
 * @since 12/07/07
 */
public interface Composable {
	
    /**
     * 
     */
    public void compose();

    public String getLabel();

    public void draw(Graphics2D g2);

    public void select(Point p);

    public void selectAll();
    
    public void unSelectAll();

    public boolean contains(IPoint3d p3d);

    public void setVisualizable(Visualizable visualizable);
    
    public Visualizable getVisualizable();
}
