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

package br.ufmg.dees.insane.model.meshfreemodel.basisfunctions;

import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * A class representing a set of basis functions to be used 
 * for the formation of meshfree shape functions.
 * 
 * @author Lapo Gori
 * @since june 2017
 *
 */
public abstract class BasisFunctions {
  
  /**
   * The number of elements that compose the set of functions.
   */
  private int nBasisFunctions;

  /**
   * Returns the values of the basis functions at the informed point.
   * @param point the point at which the basis functions are evaluated
   * @return the values of the basis functions at the informed point
   */
  public abstract IVector getBasisFunctions(IPoint3d point);
  
  /**
   * Returns the values of the first derivatives of the basis functions 
   * at the informed point. The first column contains the derivatives 
   * with respect to x, the second the ones with respect to y and the 
   * third one the derivative with respect to z.
   * @param point the point at which the derived basis functions are evaluated
   * @return the values of the first derivatives of the basis functions at the informed point
   */
  public abstract IMatrix getDerivedBasisFunctions(IPoint3d point);

  /**
   * Returns the number of functions of this basis.
   * @return the number of functions of this basis
   */
  public int getnBasisFunctions() {
    return nBasisFunctions;
  }

  /**
   * Set the number of functions of this basis.
   * @param nBasisFunctions the number of functions to set
   */
  public void setnBasisFunctions(int nBasisFunctions) {
    this.nBasisFunctions = nBasisFunctions;
  }
  
  public static BasisFunctions createInstance(String st) {
    
    if (st.equals(Polynomial1D.class.getSimpleName())) {
      return new Polynomial1D();
    }
    if (st.equals(Polynomial2D.class.getSimpleName())) {
      return new Polynomial2D();
    }
    if (st.equals(Polynomial3D.class.getSimpleName())) {
      return new Polynomial3D();
    }
    if (st.equals(RadialBasisFunctions1D.class.getSimpleName())) {
      return new RadialBasisFunctions1D();
    }
    if (st.equals(RadialBasisFunctions2D.class.getSimpleName())) {
      return new RadialBasisFunctions2D();
    }
    if (st.equals(RadialBasisFunctions3D.class.getSimpleName())) {
      return new RadialBasisFunctions3D();
    }
    if (st.equals(ScaledRadialBasisFunctions2D.class.getSimpleName())) {
        return new ScaledRadialBasisFunctions2D();
      }
    if (st.equals(ScaledRadialBasisFunctions1D.class.getSimpleName())) {
      return new ScaledRadialBasisFunctions1D();
    }
    return null;
  }

}
