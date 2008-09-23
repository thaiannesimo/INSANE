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
package br.ufmg.dees.insane.solution.iterativeStrategy;

import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/** 
 * A class defining a Cilindrical Arc Length Control.
 *
 * @author Jamile Fuina, Roque Pitangueira, Samuel Penna
 * @since July 2005
 */
public class CilindricalArcLengthControl extends ArcLengthControl {

	private static final long serialVersionUID = 1L;

	/**
	 * Constructor method.
	 */
	public CilindricalArcLengthControl() {
	}

	/**
	 * @param loadFactor load factor
	 */
	public CilindricalArcLengthControl(double loadFactor) {
		super(loadFactor);
	}

	/** {@inheritDoc} */
	@Override
	public double getCorrector() throws Exception {
		IVector aux = new IVector(this.getStep().getAssembler().getSizeOfXu());
		IVector incX1 = new IVector(this.getStep().getAssembler().getSizeOfXu());
		IVector incX2 = new IVector(this.getStep().getAssembler().getSizeOfXu());
		double a, b, c;
		double delta;
		double r1;
		double r2;
		double theta1, theta2;
		double lr;
		double d1, d2;
		IVector xp = this.getStep().getDxp();
		IVector unbalancedX = this.getStep().getDxq();
		aux.add(this.getIncX(), this.getStep().getDxq());
		a = xp.dot(xp);
		b = 2 * aux.dot(xp);
		c = aux.dot(aux) - this.getArcLength() * this.getArcLength();
		delta = b * b - 4 * a * c;
		if (delta < 0.0) {
			System.out.println("Cilindrical Arc Length Control with negative square root"); 
			throw new Exception("Cilindrical Arc Length Control with negative square root");
		}
		r1 = (-b + Math.sqrt(delta)) / (2 * a);
		r2 = (-b - Math.sqrt(delta)) / (2 * a);        
		incX1.add(this.getIncX(), unbalancedX);
		incX1.scaleAdd(r1, xp, incX1);
		incX2.add(this.getIncX(), unbalancedX);
		incX2.scaleAdd(r2, xp, incX2);
		theta1 = incX1.dot(this.getIncX());
		theta2 = incX2.dot(this.getIncX());
		if (theta1 > 0.0 && theta2 < 0.0) {
			this.setLambda(r1);
		} else if (theta1 < 0.0 && theta2 > 0.0) {
			this.setLambda(r2);
		} else {
			lr = -c / b;
			d1 = Math.abs(r1 - lr);
			d2 = Math.abs(r2 - lr);
			if (d1 > d2) {
				this.setLambda(r2);
			} else {
				this.setLambda(r1);
			}
		}
		IVector aux2 = new IVector(this.getStep().getAssembler().getSizeOfXu());
		IVector aux3 = new IVector(this.getStep().getAssembler().getSizeOfXu());
		aux2.scale(this.getLambda(), xp);
		aux3.add(aux2, unbalancedX);
		this.getIncX().add(this.getIncX(), aux3);
		
		this.getStepIncX().add(this.getStep().getDx());
		
		return this.getLambda();
	}

}
