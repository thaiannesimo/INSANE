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

import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;

/** 
 * A class defining a geometric non linear solid mech problem driver
 *
 * @author Camara, Luciana & Pitangueira, Roque
 * @since May 2005
 */
public class GeometricallyNonLinearSolidMech implements ProblemDriver{

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.model.femModel.problemDriver.ProblemDriver#getA(br.ufmg.dees.insane.model.femModel.element.Element)
     */
    public IMatrix getA(Element e) {
        // TODO Auto-generated method stub
        return null;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.model.femModel.problemDriver.ProblemDriver#getB(br.ufmg.dees.insane.model.femModel.element.Element)
     */
    public IMatrix getB(Element e) {
        // TODO Auto-generated method stub
        return null;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.model.femModel.problemDriver.ProblemDriver#getC(br.ufmg.dees.insane.model.femModel.element.Element)
     */
    public IMatrix getC(Element e) {
        // TODO Auto-generated method stub
        return null;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.model.femModel.problemDriver.ProblemDriver#getR(br.ufmg.dees.insane.model.femModel.element.Element)
     */
    public IVector getE(Element e) {
        // TODO Auto-generated method stub
        return null;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.model.femModel.problemDriver.ProblemDriver#getF(br.ufmg.dees.insane.model.femModel.element.Element)
     */
    public IVector getF(Element e) {
        // TODO Auto-generated method stub
        return null;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.model.femModel.problemDriver.ProblemDriver#getIncrementalA(br.ufmg.dees.insane.model.femModel.element.Element)
     */
    public IMatrix getIncrementalA(Element e) {
        // TODO Auto-generated method stub
        return null;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.model.femModel.problemDriver.ProblemDriver#getIncrementalB(br.ufmg.dees.insane.model.femModel.element.Element)
     */
    public IMatrix getIncrementalB(Element e) {
        // TODO Auto-generated method stub
        return null;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.model.femModel.problemDriver.ProblemDriver#getIncrementalC(br.ufmg.dees.insane.model.femModel.element.Element)
     */
    public IMatrix getIncrementalC(Element e) {
        // TODO Auto-generated method stub
        return null;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.model.femModel.problemDriver.ProblemDriver#getIncrementalR(br.ufmg.dees.insane.model.femModel.element.Element)
     */
    public IMatrix getIncrementalR(Element e) {
        // TODO Auto-generated method stub
        return null;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.model.femModel.problemDriver.ProblemDriver#getIncrementalF(br.ufmg.dees.insane.model.femModel.element.Element)
     */
    public IVector getIncrementalF(Element e) {
        // TODO Auto-generated method stub
        return null;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.model.femModel.problemDriver.ProblemDriver#getTotalA(br.ufmg.dees.insane.model.femModel.element.Element)
     */
    public IMatrix getTotalA(Element e) {
        // TODO Auto-generated method stub
        return null;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.model.femModel.problemDriver.ProblemDriver#getTotalB(br.ufmg.dees.insane.model.femModel.element.Element)
     */
    public IMatrix getTotalB(Element e) {
        // TODO Auto-generated method stub
        return null;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.model.femModel.problemDriver.ProblemDriver#getTotalC(br.ufmg.dees.insane.model.femModel.element.Element)
     */
    public IMatrix getTotalC(Element e) {
        // TODO Auto-generated method stub
        return null;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.model.femModel.problemDriver.ProblemDriver#getTotalR(br.ufmg.dees.insane.model.femModel.element.Element)
     */
    public IMatrix getTotalR(Element e) {
        // TODO Auto-generated method stub
        return null;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.model.femModel.problemDriver.ProblemDriver#getTotalF(br.ufmg.dees.insane.model.femModel.element.Element)
     */
    public IVector getTotalF(Element e) {
        // TODO Auto-generated method stub
        return null;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.model.femModel.problemDriver.ProblemDriver#getStateVariable()
     */
    public String getStateVariableLabel() {
        // TODO Auto-generated method stub
        return null;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.model.femModel.problemDriver.ProblemDriver#getDualVariable()
     */
    public String getDualVariableLabel() {
        // TODO Auto-generated method stub
        return null;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.model.femModel.problemDriver.ProblemDriver#getInternalVariable()
     */
    public String getInternalVariableLabel() {
        // TODO Auto-generated method stub
        return null;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.model.femModel.problemDriver.ProblemDriver#getInternalDualVariable()
     */
    public String getInternalDualVariableLabel() {
        // TODO Auto-generated method stub
        return null;
    }

	public String getMPInternalVariableLabel() {
		// TODO Auto-generated method stub
		return null;
	}

	public String getMPInternalDualVariableLabel() {
		// TODO Auto-generated method stub
		return null;
	}

	public String getUnknownDualVariableLabel() {
		// TODO Auto-generated method stub
		return null;
	}

}
