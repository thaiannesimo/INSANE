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

package br.ufmg.dees.insane.materialmedia.materialdescription;

import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;

import java.util.ArrayList;
import java.util.Random;

/**
 * A class representing distributed phase data
 * 
 * @author Matheus Moreno Fortes
 * @since October 2023 (22/10/2023)
 */
public abstract class ShapePhase {
	
	private double randomNumber;
	
	public ShapePhase() {
	}
	
	public static ShapePhase createInstance(String st) {
		ShapePhase shapePhase = null;
	    if (st.equals("Circle")){
	        return new ShapePhaseCircle();
	     } 
	    if (st.equals("HorizontalElipse")){
	        return new ShapePhaseHorizontalElipse();
	     } 
	    if (st.equals("RotatedHexagon")){
	        return new ShapePhaseRotatedHexagon();
	     } 
	    if (st.equals("RotatedElipse")){
	        return new ShapePhaseRotatedElipse();
	     } 
	    if (st.equals("Sphere")){
	        return new ShapePhaseSphere();
	     } 
	    if (st.equals(null)){
	        return new ShapePhaseCircle();
	     } 
		return shapePhase;
	}

	public double getRandomNumber() {
		return randomNumber;
	}

	public void setRandomNumber(double randomNumber) {
		this.randomNumber = randomNumber;
	}

	public abstract boolean inShapePhase(Degeneration center, Degeneration comparative, double side);
	
}
