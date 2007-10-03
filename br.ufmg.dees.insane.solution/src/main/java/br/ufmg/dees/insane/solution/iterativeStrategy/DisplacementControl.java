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

import java.io.Serializable;

import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.solution.step.Step;
import br.ufmg.dees.insane.util.IVector;
import br.ufmg.dees.insane.util.MismatchedSizeException;


/** 
 * A class defining a
 *
 * @author Fuina, Jamile & Pitangueira, Roque
 * @since July 2005
 */
public class DisplacementControl implements IterativeStrategy, Serializable{
    
	private static final long serialVersionUID = 1L;    
	
    private Step step;
    private double loadFactor;
    private String nodeControl;		
    private int directionControl;	
    private int eqCtrl;
    private double lambda;
    
    public DisplacementControl() {
    }

    /**
     * @param loadFactor the displacement adopted to the Displacement Control Strategy
     */
    public DisplacementControl(double loadFactor, String nodeControl, int directionControl) {
		this.loadFactor = loadFactor;			
		this.nodeControl = nodeControl;
		this.directionControl = directionControl;
		
	}  
    
    @Override
    public double getPredictor(){
        eqCtrl = this.step.getAssembler().getModel().getNode(nodeControl).getNodeValues(Node.EQUATIONS).getIntPointValue(directionControl-1);
        IVector xp = this.step.getXP();
    	lambda = loadFactor / xp.getElement(eqCtrl-1);
    	return lambda;			
    }	

    @Override
    public double getCorrector() throws MismatchedSizeException, Exception{
        eqCtrl = this.step.getAssembler().getModel().getNode(nodeControl).getNodeValues(Node.EQUATIONS).getIntPointValue(directionControl-1);
    	lambda = - this.step.getUnbalancedX().getElement(eqCtrl-1) / this.step.getXP().getElement(eqCtrl-1);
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
    
    /**
	 * @return Returns the nodeControl.
	 */
	public String getNodeControl() {
		return nodeControl;
	}
    
	public void setNodeControl(String no){
    	this.nodeControl = no;
    }
    
	/**
	 * @return Returns the directionControl.
	 */
	public int getDirectionControl() {
		return directionControl;
	}
    
    public void setDirectionControl(int dir){
    	this.directionControl = dir;
    }
    
    
    @Override
    public void setStep(Step sp){
    	this.step = sp;
    }
    
    @Override
    public Step getStep(){
    	return step;
    }
}
