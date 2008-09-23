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

import java.io.Serializable;

import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.solution.step.Step;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;


/** 
 * A class defining a Displacement Control.
 *
 * @author Jamile Fuina, Roque Pitangueira, Samuel Penna
 * @since July 2005
 */
public class DisplacementControl implements IterativeStrategy, Serializable {

	private static final long serialVersionUID = 1L;    
	
	public static final int DIRECTION_X = 1;
	public static final int DIRECTION_Y = 2;
	public static final int DIRECTION_Z = 3;
	
	private Step step;
	private double loadFactor;
	private String nodeControl;		
	private int directionControl;	
	private int eqCtrl;
	private double lambda;

	/**
	 * Constructor method.
	 */
	public DisplacementControl() {
	}
	
	/**
	 * Creates new Displacement Control with given attributes.
	 * @param loadFactor the displacement adopted to the Displacement Control Strategy
	 * @param nodeControl node label
	 * @param directionControl direction
	 */
	public DisplacementControl(double loadFactor, String nodeControl, int directionControl) {
		this.loadFactor = loadFactor;			
		this.nodeControl = nodeControl;
		this.directionControl = directionControl;

	}  

	/** {@inheritDoc} */
	@Override
	public double getPredictor() {
		eqCtrl = this.step.getAssembler().getModel().getNode(nodeControl).getNodeValues(Node.EQUATIONS).getIntPointValue(directionControl - 1);
		IVector xp = this.step.getDxp();
		lambda = loadFactor / xp.getElement(eqCtrl - 1);
		return lambda;			
	}	

	/** {@inheritDoc} */
	@Override
	public double getCorrector() throws Exception {
		eqCtrl = this.step.getAssembler().getModel().getNode(nodeControl).getNodeValues(Node.EQUATIONS).getIntPointValue(directionControl - 1);
		lambda = -this.step.getDxq().getElement(eqCtrl - 1) / this.step.getDxp().getElement(eqCtrl - 1);
		return lambda;
	}

	/** {@inheritDoc} */
	@Override
	public double getLoadFactor() {
		return loadFactor;
	}

	/** {@inheritDoc} */
	@Override
	public void setLoadFactor(double lf) {
		this.loadFactor = lf;
	}

	/** {@inheritDoc} */
	@Override
	public double getLambda() {
		return lambda;
	}

	/**
	 * @return Returns the nodeControl.
	 */
	public String getNodeControl() {
		return nodeControl;
	}

	/**
	 * Sets node control.
	 * @param no node label
	 */
	public void setNodeControl(String no) {
		this.nodeControl = no;
	}

	/**
	 * @return Returns the directionControl.
	 */
	public int getDirectionControl() {
		return directionControl;
	}

	/**
	 * Sets direction control.
	 * @param dir direction
	 */
	public void setDirectionControl(int dir) {
		this.directionControl = dir;
	}

	/** {@inheritDoc} */
	@Override
	public void setStep(Step sp) {
		this.step = sp;
	}

	/** {@inheritDoc} */
	@Override
	public Step getStep() {
		return step;
	}
	
}
