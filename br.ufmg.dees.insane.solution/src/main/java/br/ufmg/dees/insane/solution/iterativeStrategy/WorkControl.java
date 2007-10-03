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
package br.ufmg.dees.insane.solution.iterativeStrategy;

import br.ufmg.dees.insane.solution.step.Step;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.MismatchedSizeException;

/** 
 * A class defining a
 *
 * @author Fuina, Jamile & Pitangueira, Roque
 * @since July 2005
 */
public class WorkControl implements IterativeStrategy {

	private static final long serialVersionUID = 1L;

	private Step step;

	private double loadFactor;
	private double workValue;
	private double lambda;
	int q = 1;


	public WorkControl() {
	}  

	/**
	 * @param loadFactor the displacement adopted to the Displacement Control Strategy
	 */
	public WorkControl(double loadFactor) {
		this.loadFactor = loadFactor;
	}  

	@Override
	public double getPredictor() throws MismatchedSizeException, Exception{
		if (q == 1){
			this.workValue = this.loadFactor * this.loadFactor * this.step.getXP().dot(this.step.getProportionalLoad());
		}

		lambda = Math.sqrt(Math.abs(this.workValue / this.step.getXP().dot(this.step.getProportionalLoad()))); 
		lambda = this.getPivot(this.step.getAssembler().getIncrementalCuu()) *  lambda;
		q++;
		return lambda;			
	}	

	@Override
	public double getCorrector() throws MismatchedSizeException, Exception{		
		lambda = -(this.step.getUnbalancedX().dot(this.step.getProportionalLoad()) / this.step.getXP().dot(this.step.getProportionalLoad()));
		return lambda;
	}

	@Override
	public double getLoadFactor() {
		return loadFactor;
	}

	@Override
	public void setLoadFactor(double lf){
		this.loadFactor = lf;
	}

	@Override
	public double getLambda() {
		return lambda;
	}

	@Override
	public void setStep(Step sp){
		this.step = sp;
	}

	@Override
	public Step getStep(){
		return step;
	}

	private double getPivot(IMatrix c){
		double min = c.getElement(0,0);
		for (int i=1; i< this.step.getAssembler().getSizeOfXu(); i++) {
			if (c.getElement(i,i) < min)
				min = c.getElement(i,i);
		}
		if (min < 0.0) min = -1.0;
		else min = 1.0;

		return min;
	}

}
