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

package br.ufmg.dees.insane.analysismodel;

import br.ufmg.dees.insane.util.geometricproperties.GeometricProperties;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * A interface representing a GFem Ananlysisi Model.
 * 
 * @author Phillipe Alves
 *
 */
public interface GFemAnalysisModel {

  /**
   * @param dG IMatrix
   * @param d2 IMatrix
   * @param n IMatrix
   * @param c IMatrix
   * @return IMatrix
   */
  public IMatrix getInternalVariablesOperator(IMatrix dG, IMatrix d2, IMatrix n, IMatrix c);
  
  /**
   * @param dG IMatrix
   * @param d2 IMatrix
   * @param n IMatrix
   * @param c IMatrix
   * @param u IMatrix
   * @return IMatrix
   */  
  public IMatrix getInternalVariablesOperator(IMatrix dG, IMatrix d2, IMatrix n, IMatrix c, IMatrix u);//para geometricamente nao linear

  /**
   * @param dl IMatrix
   * @param cN IMatrix
   * @return IMatrix
   */
  public double getJacobianTransformation(IMatrix dl, IMatrix cN);

  /**
   * @param n IVector
   * @param cN IMatrix
   * @param gps GeometricProperties
   * @return double
   */
  public double getIntegrationFactor(IVector n, IMatrix cN, GeometricProperties gps);

  /**
   * @param dl IMatrix
   * @param cN IMatrix
   * @return IMatrix
   */
  public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cN);

  /**
   * @param d IMatrix
   * @param n IMatrix
   * @param c IMatrix
   * @return IMatrix
   */
  public IMatrix getStateVariablesOperator(IMatrix d, IMatrix n, IMatrix c);

}
