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

import br.ufmg.dees.insane.util.linearalgebra.Tensor;

/**
 * A class representing an analysis model for a micro-polar continuum.
 * 
 * @author Lapo Gori
 * @since May 2016
 */
public abstract class MicroPolar extends GeneralizedContinuum {

  private static final long serialVersionUID = 1L;

  /**
   * 
   */
  public MicroPolar() {
    // TODO Auto-generated constructor stub
  }

  /*
   * (non-Javadoc)
   * 
   * @see
   * br.ufmg.dees.insane.analysismodel.GeneralizedContinuum#getSubTensor(br.ufmg
   * .dees.insane.util. linearAlgebra.Tensor, int)
   */
  @Override
  public Tensor getSubTensor(Tensor tn, int n) {

    int order = tn.getOrder();
    Tensor subTn = null;

    // Second-order tensors
    if (order == 2) {

      int[] initialInd = new int[2];
      int[] finalInd = new int[2];

      switch (n) {
      case 1:
        initialInd[0] = 1;
        initialInd[1] = 1;
        finalInd[0] = 3;
        finalInd[1] = 3;
        subTn = tn.getSubTensor(initialInd, finalInd);
        break;

      case 2:
        initialInd[0] = 4;
        initialInd[1] = 4;
        finalInd[0] = 6;
        finalInd[1] = 6;
        subTn = tn.getSubTensor(initialInd, finalInd);
        break;

      default:
        break;
      }
    } else if (order == 4) { // Fourth-order tensors

      int[] initialInd = new int[4];
      int[] finalInd = new int[4];

      switch (n) {
      case 1:
        initialInd[0] = 1;
        initialInd[1] = 1;
        initialInd[2] = 1;
        initialInd[3] = 1;
        finalInd[0] = 3;
        finalInd[1] = 3;
        finalInd[2] = 3;
        finalInd[3] = 3;
        subTn = tn.getSubTensor(initialInd, finalInd);
        break;

      case 2:
        initialInd[0] = 4;
        initialInd[1] = 4;
        initialInd[2] = 4;
        initialInd[3] = 4;
        finalInd[0] = 6;
        finalInd[1] = 6;
        finalInd[2] = 6;
        finalInd[3] = 6;
        subTn = tn.getSubTensor(initialInd, finalInd);
        break;

      default:
        break;
      }
    }

    return subTn;
  }

  /*
   * (non-Javadoc)
   * 
   * @see
   * br.ufmg.dees.insane.analysismodel.GeneralizedContinuum#setSubTensor(br.ufmg
   * .dees.insane.util. linearAlgebra.Tensor,
   * br.ufmg.dees.insane.util.linearAlgebra.Tensor, int)
   */
  @Override
  public void setSubTensor(Tensor targetTensor, Tensor subTensor, int n) {

    int order = targetTensor.getOrder();

    if (order == 2) {

      int[] initialInd = new int[2];
      int[] finalInd = new int[2];

      switch (n) {
      case 1:
        initialInd[0] = 1;
        initialInd[1] = 1;
        finalInd[0] = 3;
        finalInd[1] = 3;
        targetTensor.setSubTensor(subTensor, initialInd, finalInd);
        break;

      case 2:
        initialInd[0] = 4;
        initialInd[1] = 4;
        finalInd[0] = 6;
        finalInd[1] = 6;
        targetTensor.setSubTensor(subTensor, initialInd, finalInd);
        break;

      default:
        break;
      }

    } else if (order == 4) {

      int[] initialInd = new int[4];
      int[] finalInd = new int[4];

      switch (n) {
      case 1:
        initialInd[0] = 1;
        initialInd[1] = 1;
        initialInd[2] = 1;
        initialInd[3] = 1;
        finalInd[0] = 3;
        finalInd[1] = 3;
        finalInd[2] = 3;
        finalInd[3] = 3;
        targetTensor.setSubTensor(subTensor, initialInd, finalInd);
        break;

      case 2:
        initialInd[0] = 4;
        initialInd[1] = 4;
        initialInd[2] = 4;
        initialInd[3] = 4;
        finalInd[0] = 6;
        finalInd[1] = 6;
        finalInd[2] = 6;
        finalInd[3] = 6;
        targetTensor.setSubTensor(subTensor, initialInd, finalInd);
        break;

      default:
        break;
      }

    }

  }

}
