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
package br.ufmg.dees.insane.model.femModel.shape;

import java.util.ArrayList;

import br.ufmg.dees.insane.model.femModel.node.ElementArea;
import br.ufmg.dees.insane.model.femModel.node.ElementLine;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.ElementVolume;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;


/**
 * A class representing a shape in cartesian coordinates.
 *
 * @author Flavio Fonseca, Roque Pitangueira
 * @since September 2003, last modified August 2007
 */

public interface NaturalCoordsShape extends Shape {

	/** 
	 * Returns the natural coordinates of the points to exact integration of this shape function times itself.
	 * @return The matrix with the natural coordinates per column.
	 */
	public abstract IMatrix getIntegrationPointsNaturalCoords();
	
	/** 
	 * Returns the weights of the points to exact integration of this shape function times itself.
	 * @return The vector with the weights per column.
	 */
	public abstract IVector getIntegrationPointsWeights();
	
	/**
	 * Returns the lines that describes this shape.
	 * @param incidence The element nodes
	 * @return The lines that describes this shape.
	 */
	public abstract ArrayList<ElementLine> getLines(ArrayList<ElementNode> incidence);
	
	/**
	 * Returns the areas that describes this shape.
	 * @param incidence The element nodes
	 * @return The areas that describes this shape.
	 */
	public abstract ArrayList<ElementArea> getAreas(ArrayList<ElementNode> incidence);
	
	/** 
	 * Returns the volumes that describes this shape.
	 * @param incidence The element nodes
	 * @return The volumes that describes this shape.
	 */
	public abstract ArrayList<ElementVolume> getVolumes(ArrayList<ElementNode> incidence);
	
	
	/** 
	 * Returns the shape that describes the volume geometry of this shape.
	 * @return The volume shape of this shape.
	 */
	public abstract NaturalCoordsShape getVolumeShape();
	
	/** 
	 * Returns the shape that describes the area geometry of this shape.
	 * @return The area shape of this shape.
	 */
	public abstract NaturalCoordsShape getAreaShape();
	
	/** 
	 * Returns the shape that describes the line geometry of this shape.
	 * @return The line shape of this shape.
	 */
	public abstract NaturalCoordsShape getLineShape();
}
