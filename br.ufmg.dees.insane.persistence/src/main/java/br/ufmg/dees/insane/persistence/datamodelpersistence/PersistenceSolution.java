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

package br.ufmg.dees.insane.persistence.datamodelpersistence;

import java.util.ArrayList;

import javax.xml.namespace.QName;

import org.apache.axiom.om.OMElement;

import br.ufmg.dees.insane.model.gfemmodel.crackgrowth.sifcalculator.ComputeInteractionIntegral;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.solution.SteadyState;
import br.ufmg.dees.insane.solution.iterativestrategy.IterativeStrategy;
import br.ufmg.dees.insane.solution.step.Step;
import br.ufmg.dees.insane.solution.step.ToleranceControl;

/**
 * A class that persists a solution.
 * @author Lapo Gori
 * @since june 2017
 *
 */
public class PersistenceSolution {
  
  public static Solution fillSolution(OMElement solElement, String ns) throws Exception {
    
    //The solution
    Solution solution;
    
    ///The step of this solution.
    Step step;
    
    //The iterative strategy of this solution
    IterativeStrategy is;
    
    IterativeStrategy[] isVector;
    ArrayList<IterativeStrategy> isList;
    
    //The tolerance control of this solution.
    ToleranceControl toleranceControl;
    
    ComputeInteractionIntegral interacInteg;
    
    //Initialize the solution
    if ((solElement.getAttributeValue(new QName(null, "class"))).trim().equals("SteadyState")) {
      solution = new SteadyState();
    } else {
      throw new Exception("Invalid Solution Class");
    }
    
    return solution;
  }

}
