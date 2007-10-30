/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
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
import br.ufmg.dees.insane.util.MismatchedSizeException;

/**  
 * A class defining a problem driver
 * AX" + BX' + CX = R - F
 *
 * @author Luciana Camara, Roque Pitangueira, Flavio Fonseca
 * @since May 2005
 */
public interface ProblemDriver {

	/** 
	 * Mounts the problem equation's matrix A
	 * @param e The element for which the matrix will be mounted
	 * @return a matrix with the A values
	 */
	public IMatrix getA(Element e);

	/** 
	 * Mounts the problem equation's matrix B
	 * @param e The element for which the matrix will be mounted
	 * @return a matrix with the B values
	 */
	public IMatrix getB(Element e);

	/** 
	 * Mounts the problem equation's matrix C
	 * @param e The element for which the matrix will be mounted
	 * @return a matrix with the C values
	 * @throws Exception (Added by Luciana, 08/07/07, in order to not break the execution when runned
	 * by web Service - substitution of system.exit)
	 */
	public IMatrix getC(Element e) throws Exception;

	/** 
	 * Mounts the problem equation's matrix R
	 * @param e The element for which the matrix will be mounted
	 * @return a matrix with the R values
	 */
	public IVector getE(Element e);

	/** 
	 * Mounts the problem equation's matrix F
	 * @return a matrix with the F values
	 * @param e The element for which the matrix will be mounted
	 * @throws Exception (Added by Luciana, 08/07/07, in order to not break the execution when runned
	 * by web Service - substitution of system.exit)
	 * @throws MismatchedSizeException 
	 */
	public IVector getF(Element e) throws MismatchedSizeException, Exception;

	/** 
	 * Mounts the problem equation's incremental matrix A
	 * @param e The element for which the matrix will be mounted
	 * @return a matrix with the A values
	 */
	public IMatrix getIncrementalA(Element e);

	/** 
	 * Mounts the problem equation's incremental matrix B
	 * @param e The element for which the matrix will be mounted
	 * @return a matrix with the B values
	 */
	public IMatrix getIncrementalB(Element e);

	/** 
	 * Mounts the problem equation's incremental matrix C
	 * @param e The element for which the matrix will be mounted
	 * @return a matrix with the C values
	 * @throws Exception (Added by Luciana, 08/07/07, in order to not break the execution when runned
	 * by web Service - substitution of system.exit)
	 */  
	public IMatrix getIncrementalC(Element e) throws Exception;

	/** 
	 * Mounts the problem equation's total matrix A
	 * @param e The element for which the matrix will be mounted
	 * @return a matrix with the A values
	 */  
	public IMatrix getTotalA(Element e);

	/** 
	 * Mounts the problem equation's total matrix B
	 * @param e The element for which the matrix will be mounted
	 * @return a matrix with the B values
	 */
	public IMatrix getTotalB(Element e);

	/** 
	 * Mounts the problem equation's total matrix C
	 * @param e The element for which the matrix will be mounted
	 * @return a matrix with the C values
	 * @throws Exception (Added by Luciana, 08/07/07, in order to not break the execution when runned
	 * by web Service - substitution of system.exit)
	 */
	public IMatrix getTotalC(Element e) throws Exception;

	/** 
	 * A method to obtain a descritive text for the state variable
	 * @return a String with the State Variable
	 */
	public String getStateVariableLabel();

	/** 
	 * A method to obtain a descritive text for the derived state variable
	 * @return a String with the Derived State Variable
	 */
	public String getDerivedStateVariableLabel();

	/** 
	 * A method to obtain a descritive text for the second derived state variable
	 * @return a String with the Second Derived State Variable
	 */
	public String getSecondDerivedStateVariableLabel();

	/** 
	 * A method to obtain a descritive text for the dual variable
	 * @return a String with the Dual Variable
	 */
	public String getDualVariableLabel();

	/** 
	 * A method to obtain a descritive text for the internal variable
	 * @return a String with the internal Variable
	 */
	public String getInternalVariableLabel();

	/** 
	 * A method to obtain a descritive text for the internal dual variable
	 * @return a String with the internal dual Variable
	 */
	public String getInternalDualVariableLabel();

	/** 
	 * A method to obtain a descritive text for the material point internal variable
	 * @return a String with the material point internal Variable
	 */
	public String getMPInternalVariableLabel();

	/** 
	 * A method to obtain a descritive text for the material point internal dual variable
	 * @return a String with the material point internal dual Variable
	 */
	public String getMPInternalDualVariableLabel();

	/** 
	 * A method to obtain a descritive text for the unknown dual variable
	 * @return a String with the unknown dual state variable
	 */
	public String getUnknownDualVariableLabel();
	
	/** 
	 * A method to obtain a descritive text for the coefficient A
	 * @return a String with the coefficient A
	 */
	public String getCoefficientALabel();
	
	/** 
	 * A method to obtain a descritive text for the coefficient B
	 * @return a String with the coefficient B
	 */
	public String getCoefficientBLabel();
	
	/** 
	 * A method to obtain a descritive text for the coefficient C
	 * @return a String with the coefficient C
	 */
	public String getCoefficientCLabel();
	
}