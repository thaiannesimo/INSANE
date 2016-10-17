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

package br.ufmg.dees.insane.materialMedia.constitutivemodel.filter;

import br.ufmg.dees.insane.continuouspointmodel.ContinuousPointModel;
import br.ufmg.dees.insane.continuouspointmodel.MicroplanePointLeukart;
import br.ufmg.dees.insane.materialMedia.materialpoint.MicroplaneMaterialPoint;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/**
 * This class represents a Microplane Constitutive Model Filter for V-D Split.
 * 
 * @author Anderson Renato Vobornik Wolenski, Samuel Penna, Roque Pitangueira
 * @since 19/07/2012
 * @version 17/12/2012, last modified December 2012
 */
public abstract class VDSplitToMicroplaneModelFilter extends MicroplaneConstitutiveModelFilter implements Serializable {

  private static final long serialVersionUID = 1L;

  /**
   * Constructs one null MicroplaneConstitutiveModelFilter for V-D Split.
   */
  public VDSplitToMicroplaneModelFilter() {
  }

  /** {@inheritDoc} */
  @Override
  public IVector getSplitStrain(Tensor strainTensor, ContinuousPointModel cpm, HashMap<Object, Object> cv)
      throws Exception {
    // Parcel Volumetric
    Tensor vol = new Tensor(2);
    vol = ((MicroplanePointLeukart) cpm).getVolInternalVariableOperator();
    Tensor eV = vol.ijDOTij(strainTensor);
    // Parcel Deviatoric
    Tensor dev = new Tensor(3);
    dev = ((MicroplanePointLeukart) cpm)
        .getDevInternalVariableOperator((IVector) cv.get(MicroplaneMaterialPoint.NORMAL));
    Tensor eD = dev.ijkDOTij(strainTensor);
    // Strain Vector with V-D Split
    IVector splitStrain = new IVector(4);
    splitStrain.setElement(0, eV.getValue());
    splitStrain.setElement(1, eD.getValue(1));
    splitStrain.setElement(2, eD.getValue(2));
    splitStrain.setElement(3, eD.getValue(3));
    cv.put(SLFMMLeukartRamm.STRAINS, splitStrain);
    return splitStrain;
  }
}