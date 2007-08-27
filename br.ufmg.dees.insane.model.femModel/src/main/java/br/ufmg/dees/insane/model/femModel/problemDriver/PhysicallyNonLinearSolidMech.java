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
package br.ufmg.dees.insane.model.femModel.problemDriver;

import java.io.Serializable;

import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;
import br.ufmg.dees.insane.util.MismatchedSizeException;

/**
 * Class representing PhysicallyNonLinearSolidMech
 * @author Roque Pitangueira
 * @since Jul 25, 2005
 */
public abstract class PhysicallyNonLinearSolidMech implements ProblemDriver, Serializable {

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.model.femModel.problemDriver.ProblemDriver#getA(br.ufmg.dees.insane.model.femModel.element.Element)
     */
    public IMatrix getA(Element e) {
        return null;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.model.femModel.problemDriver.ProblemDriver#getB(br.ufmg.dees.insane.model.femModel.element.Element)
     */
    public IMatrix getB(Element e) {
        return null;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.model.femModel.problemDriver.ProblemDriver#getC(br.ufmg.dees.insane.model.femModel.element.Element)
     */
    public abstract IMatrix getC(Element e) throws Exception;       

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.model.femModel.problemDriver.ProblemDriver#getR(br.ufmg.dees.insane.model.femModel.element.Element)
     */
    public abstract IVector getE(Element e);

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.model.femModel.problemDriver.ProblemDriver#getF(br.ufmg.dees.insane.model.femModel.element.Element)
     */
    public abstract IVector getF(Element e) throws MismatchedSizeException, Exception;

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.model.femModel.problemDriver.ProblemDriver#getIncrementalA(br.ufmg.dees.insane.model.femModel.element.Element)
     */
    public IMatrix getIncrementalA(Element e) {
        return null;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.model.femModel.problemDriver.ProblemDriver#getIncrementalB(br.ufmg.dees.insane.model.femModel.element.Element)
     */
    public IMatrix getIncrementalB(Element e) {
        return null;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.model.femModel.problemDriver.ProblemDriver#getIncrementalC(br.ufmg.dees.insane.model.femModel.element.Element)
     */
    public abstract IMatrix getIncrementalC(Element e) throws Exception;

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.model.femModel.problemDriver.ProblemDriver#getTotalA(br.ufmg.dees.insane.model.femModel.element.Element)
     */
    public IMatrix getTotalA(Element e) {
        return null;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.model.femModel.problemDriver.ProblemDriver#getTotalB(br.ufmg.dees.insane.model.femModel.element.Element)
     */
    public IMatrix getTotalB(Element e) {
        return null;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.model.femModel.problemDriver.ProblemDriver#getTotalC(br.ufmg.dees.insane.model.femModel.element.Element)
     */
    public abstract IMatrix getTotalC(Element e) throws Exception; 

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.model.femModel.problemDriver.ProblemDriver#getStateVariable()
     */
    public String getStateVariableLabel() {
      return "Displacement";
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.model.femModel.problemDriver.ProblemDriver#getDualVariable()
     */
    public String getDualVariableLabel() {
      return "Load";
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.model.femModel.problemDriver.ProblemDriver#getUnknownDualVariableLabel()
     */
    public String getUnknownDualVariableLabel() {
      return "Reaction";
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.model.femModel.problemDriver.ProblemDriver#getInternalVariable()
     */
    public String getInternalVariableLabel() {
      return "GeneralizedStrain";
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.model.femModel.problemDriver.ProblemDriver#getInternalDualVariable()
     */
    public String getInternalDualVariableLabel() {
      return "GeneralizedStress";
    }

	public String getMPInternalVariableLabel() {
		return "Strain";
	}

	public String getMPInternalDualVariableLabel() {
		return "Stress";
	}
    
    
}
