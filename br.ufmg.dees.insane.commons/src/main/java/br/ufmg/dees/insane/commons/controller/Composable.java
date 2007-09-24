package br.ufmg.dees.insane.commons.controller;

import java.awt.Graphics2D;
import java.awt.Point;
import java.util.ArrayList;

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

	/**
	 * @param g2
	 */

	public String getLabel();

	public void draw(Graphics2D g2);

	public void select(Point p, ArrayList<Object> selections);

	public void selectAll(ArrayList<Object> selections);

	public boolean contains(IPoint3d p3d);

	public boolean isOn();

	public void setIsOn(boolean isOn);

}
