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

package br.ufmg.dees.insane.materialmedia.constitutivemodel;

import br.ufmg.dees.insane.continuouspointmodel.ContinuousPointModel;
import br.ufmg.dees.insane.continuouspointmodel.MicroplanePointLeukart;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.MicroplaneMaterial;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.util.HashMap;

/**
 * A class representing a MicroplaneConstModel.
 * 
 * @author Jamile Fuina 10/09/2008
 */
public class MicroplaneConstModelLeukartSimo extends MicroplaneConstModelLeukart {

  private static final long serialVersionUID = 1L;

  /** Constructs this Constitutive Model. */
  public MicroplaneConstModelLeukartSimo() {

  }

  /** {@inheritDoc} */
  public String getLabel() {
    return "MicroplaneConstModelLeukartSimo";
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
      double aux3 = (3.0) / ((1.0 - (Double) cv.get(MicroplaneConstModelLeukart.DMIC))
          * (Double) cv.get(MicroplaneConstModelLeukart.EQUIVALENTSTRAIN));
      Tensor aux4 = devStress.iDOTijk(dev);
      Tensor aux5 = v.scale(aux3 * ((IVector) cv.get(MicroplaneConstModelLeukart.STRESS)).getElement(0))
          .add2(aux4.scale(aux3));
      Tensor aux6 = aux2.kroneckerProduct(aux5);
      Tensor aux7 = aux6.scale(derived);
      ct = ct.sub(cs, aux7);
      return ct;
    }

  }
}
