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

package br.ufmg.dees.insane.materialMedia.constitutivemodel;

import br.ufmg.dees.insane.continuouspointmodel.ContinuousPointModel;
import br.ufmg.dees.insane.continuouspointmodel.MicroplanePointLeukart;
import br.ufmg.dees.insane.materialMedia.material.Leukart;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.material.MicroplaneMaterial;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.util.HashMap;

/**
 * A class representing a MicroplaneConstModel.
 * 
 * @author Jamile Fuina 10/09/2008
 */
public class MicroplaneConstModelLeukartVree extends MicroplaneConstModelLeukart {

  private static final long serialVersionUID = 1L;

  /** Constructs this Constitutive Model. */
  public MicroplaneConstModelLeukartVree() {

  }

  /** {@inheritDoc} */
  public String getLabel() {
    return "MicroplaneConstModelLeukartVree";
  }

  /** {@inheritDoc} */
  public Tensor mountCtTensor(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    this.check(am, mat);
    Tensor ct = new Tensor(4);
    Tensor cs = this.mountCsTensor(am, mat, cv);
    if ((Double) cv.get(MicroplaneConstModelLeukart.EQUIVALENTSTRAIN) < mat.getMaterialValues(MicroplaneMaterial.KO)) {
      return cs;
    } else {
      double derived = this.derivedDamageFunction(mat, cv);
      Tensor v = ((MicroplanePointLeukart) am).getVolInternalVariableOperator();
      Tensor dev = ((MicroplanePointLeukart) am)
          .getDevInternalVariableOperator((IVector) cv.get(MicroplaneConstModelLeukart.NORMAL));
      Tensor devStress = new Tensor(1);
      devStress.setElement(0, 0, ((IVector) cv.get(MicroplaneConstModelLeukart.STRESS)).getElement(1));
      devStress.setElement(1, 0, ((IVector) cv.get(MicroplaneConstModelLeukart.STRESS)).getElement(2));
      devStress.setElement(2, 0, ((IVector) cv.get(MicroplaneConstModelLeukart.STRESS)).getElement(3));
      Tensor aux1 = dev.ijkTransposeDOTi(devStress);
      Tensor aux2 = (v.scale(((IVector) cv.get(MicroplaneConstModelLeukart.STRESS)).getElement(0)).add2(aux1))
          .scale(1.0 / (1.0 - (Double) cv.get(MicroplaneConstModelLeukart.DMIC)));
      double aux3 = (3.0 * ((Leukart) mat).getK0K1()) + ((9.0 * Math.pow(((Leukart) mat).getK0K1(), 2.0)
          * ((IVector) cv.get(MicroplaneConstModelLeukart.STRAINS)).getElement(0))
          / ((Double) cv.get(MicroplaneConstModelLeukart.EQUIVALENTSTRAIN) - 3.0 * ((Leukart) mat).getK0K1()
              * ((IVector) cv.get(MicroplaneConstModelLeukart.STRAINS)).getElement(0)));
      double aux4 = (3.0 * ((Leukart) mat).getK2())
          / (2.0 * ((Double) cv.get(MicroplaneConstModelLeukart.EQUIVALENTSTRAIN) - 3.0 * ((Leukart) mat).getK0K1()
              * ((IVector) cv.get(MicroplaneConstModelLeukart.STRAINS)).getElement(0)));
      Tensor devStrain = new Tensor(1);
      devStrain.setElement(0, 0, ((IVector) cv.get(MicroplaneConstModelLeukart.STRAINS)).getElement(1));
      devStrain.setElement(1, 0, ((IVector) cv.get(MicroplaneConstModelLeukart.STRAINS)).getElement(2));
      devStrain.setElement(2, 0, ((IVector) cv.get(MicroplaneConstModelLeukart.STRAINS)).getElement(3));
      Tensor aux5 = devStrain.iDOTijk(dev);
      Tensor aux6 = v.scale(aux3).add2(aux5.scale(aux4));
      Tensor aux7 = aux2.kroneckerProduct(aux6);
      Tensor aux8 = aux7.scale(derived);
      ct = ct.sub(cs, aux8);
      return ct;
    }

  }

}
