/*
 * > /*
>  * INSANE - Interactive Structural Analysis Environment
>  *
>  * Copyright (C) 2003-2004
>  * Universidade Federal de Minas Gerais
>  * Escola de Engenharia
>  * Departamento de Engenharia de Estruturas
>  *
>  * Author's email :     insane@dees.ufmg.br
>  * Author's Website :   http://www.dees.ufmg.br/insane
>  *
>  * This program is free software; you can redistribute it and/or
>  * modify it under the terms of the GNU General Public License
>  * as published by the Free Software Foundation; either version 2
>  * of the License, or any later version.
>  *
>  * This program is distributed in the hope that it will be useful,
>  * but WITHOUT ANY WARRANTY; without even the implied warranty of
>  * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
>  * GNU General Public License for more details.
>  *
>  * You should have received a copy of the GNU General Public License
>  * along with this program; if not, write to the Free Software
>  * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-
> 1307, USA.
 *
 */

package br.ufmg.dees.insane.persistence;

import java.io.Serializable;

import br.ufmg.dees.insane.model.femModel.Model;
import br.ufmg.dees.insane.solution.Solution;

public class StepModel implements Serializable{

    /**
     * 
     */
    private static final long serialVersionUID = 1L;

    private double finalLoadFactor;
    private Solution solution;
    private int StepLabel;
    private Model model;


    public StepModel(Model model, Solution solution, double lf){
	this.model = model;
	this.solution = solution;
	this.finalLoadFactor = lf;
    }


    public double getFinalLoadFactor() {
	return finalLoadFactor;
    }


    public void setFinalLoadFactor(double finalLoadFactor) {
	this.finalLoadFactor = finalLoadFactor;
    }


    public Model getModel() {
	return model;
    }


    public void setModel(Model model) {
	this.model = model;
    }


    public int getStepLabel() {
	return StepLabel;
    }


    public void setStepLabel(int stepLabel) {
	StepLabel = stepLabel;
    }


    public Solution getSolution() {
        return solution;
    }


    public void setSolution(Solution solution) {
        this.solution = solution;
    }





//  ************************************************************	
}//end of this class
