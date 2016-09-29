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

package br.ufmg.dees.insane.util;

import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import junit.framework.TestCase;

/**
 * A class representing IMatrixTest.
 * 
 * @author Marcos Fonseca
 * @since 30/09/2005
 */
public class TensorTest extends TestCase {

<<<<<<< HEAD
=======
  /** {@inheritDoc} */
>>>>>>> refs/heads/style
  @Override
  protected void setUp() throws Exception {
    super.setUp();
  }

  /**
   * Class under test for IVector mul(IVector).
   */
  public void testijkTransposeDOTi() {
    Tensor dev = new Tensor(3);
    dev.setElement(0, 0, 0.12506164939);
    dev.setElement(0, 1, -0.425325404176);
    dev.setElement(0, 2, -0.245561736594);
    dev.setElement(0, 3, 0.28355026945066664);
    dev.setElement(0, 4, 0.0937962370425);
    dev.setElement(0, 5, 0.0);
    dev.setElement(0, 6, 0.16370782439599998);
    dev.setElement(0, 7, 0.0);
    dev.setElement(0, 8, 0.0937962370425);

    dev.setElement(1, 0, -0.425325404176);
    dev.setElement(1, 1, -0.06253082469499999);
    dev.setElement(1, 2, 0.0);
    dev.setElement(1, 3, 0.0937962370425);
    dev.setElement(1, 4, -0.5671005389013334);
    dev.setElement(1, 5, -0.245561736594);
    dev.setElement(1, 6, 0.0);
    dev.setElement(1, 7, 0.16370782439599998);
    dev.setElement(1, 8, -0.425325404176);

    dev.setElement(2, 0, -0.245561736594);
    dev.setElement(2, 1, 0.0);
    dev.setElement(2, 2, -0.06253082469499999);
    dev.setElement(2, 3, 0.0);
    dev.setElement(2, 4, -0.245561736594);
    dev.setElement(2, 5, 0.28355026945066664);
    dev.setElement(2, 6, 0.0937962370425);
    dev.setElement(2, 7, -0.425325404176);
    dev.setElement(2, 8, -0.327415648792);

    Tensor devStress = new Tensor(1);
    devStress.setElement(0, 0, -1.0426840642300914);
    devStress.setElement(1, 0, -9.45604936524656);
    devStress.setElement(2, 0, 2.72954633145952);

    Tensor result = dev.ijkTransposeDOTi(devStress);

    for (int i = 0; i < 3; i++) {
      for (int j = 0; j < 3; j++) {
        assertEquals("error", -2.364817042, result.getElement(0, 0), 0.000000001);
      }

    }

  }

}
