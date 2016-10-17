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
import br.ufmg.dees.insane.continuouspointmodel.MicroplanePointMicropolar;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.PolarMicroplaneDamage;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.util.HashMap;

/**
 * A class representing a MicroplaneConstModel.
 * 
 * @author Jamile Fuina 28/08/2008
 */
public class MicroplaneConstModelMicropolarVree extends MicroplaneConstModelMicropolar {

  private static final long serialVersionUID = 1L;

  /** Constructs this Constitutive Model. */
  public MicroplaneConstModelMicropolarVree() {

  }

  /** {@inheritDoc} */
  public String getLabel() {
    return "MicroplaneConstModelMicropolarVree";
  }

  /** {@inheritDoc} */
  public Tensor mount2TermEuTan(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    Tensor aux14 = new Tensor(4);
    if ((Double) cv.get(MicroplaneConstModelMicropolar.EQUIVALENT_STRAIN) < mat
        .getMaterialValues(PolarMicroplaneDamage.KO_STRAIN)) {
      return aux14;
    } else {
      double derived = this.derivedDamageFunction(mat.getMaterialValues(PolarMicroplaneDamage.KO_STRAIN).doubleValue(),
          (Double) cv.get(MicroplaneConstModelMicropolar.KMIC_STRAIN),
          mat.getMaterialValues(PolarMicroplaneDamage.BETA_STRAIN).doubleValue(),
          mat.getMaterialValues(PolarMicroplaneDamage.ALFA_STRAIN).doubleValue());
      Tensor v = ((MicroplanePointMicropolar) am).getVolInternalVariableOperator();
      IVector normal = (IVector) cv.get(MicroplaneConstModelMicropolar.NORMAL);
      Tensor dev = ((MicroplanePointMicropolar) am).getDevInternalVariableOperator(normal);
      Tensor tanSkewSym = ((MicroplanePointMicropolar) am).getTanSkewSymInternalVariableOperator(normal);
      Tensor aux2 = v.scale(((IVector) cv.get(MicroplaneConstModelMicropolar.STRESS)).getElement(0));
      Tensor devStress = new Tensor(1);
      devStress.setElement(0, 0, ((IVector) cv.get(MicroplaneConstModelMicropolar.STRESS)).getElement(1));
      devStress.setElement(1, 0, ((IVector) cv.get(MicroplaneConstModelMicropolar.STRESS)).getElement(2));
      devStress.setElement(2, 0, ((IVector) cv.get(MicroplaneConstModelMicropolar.STRESS)).getElement(3));
      Tensor aux4 = dev.ijkTransposeDOTi(devStress);
      Tensor tanSkewSymStress = new Tensor(1);
      tanSkewSymStress.setElement(0, 0, ((IVector) cv.get(MicroplaneConstModelMicropolar.STRESS)).getElement(4));
      tanSkewSymStress.setElement(1, 0, ((IVector) cv.get(MicroplaneConstModelMicropolar.STRESS)).getElement(5));
      tanSkewSymStress.setElement(2, 0, ((IVector) cv.get(MicroplaneConstModelMicropolar.STRESS)).getElement(6));
      Tensor aux5 = tanSkewSym.ijkTransposeDOTi(tanSkewSymStress);
      Tensor aux6 = (aux2.add2(aux4).sub3(aux5))
          .scale(1.0 / (1.0 - (Double) cv.get(MicroplaneConstModelMicropolar.DMIC_STRAIN)));
      Tensor aux7 = v.scale((3.0 * ((PolarMicroplaneDamage) mat).getK0K1())
          + ((9.0 * Math.pow(((PolarMicroplaneDamage) mat).getK0K1(), 2.0)
              * ((IVector) cv.get(MicroplaneConstModelMicropolar.STRAINS)).getElement(0))
              / ((Double) cv.get(MicroplaneConstModelMicropolar.EQUIVALENT_STRAIN)
                  - 3.0 * ((PolarMicroplaneDamage) mat).getK0K1()
                      * ((IVector) cv.get(MicroplaneConstModelMicropolar.STRAINS)).getElement(0))));
      double aux8 = (3.0 * ((PolarMicroplaneDamage) mat).getK2())
          / (2.0 * ((Double) cv.get(MicroplaneConstModelMicropolar.EQUIVALENT_STRAIN)
              - 3.0 * ((PolarMicroplaneDamage) mat).getK0K1()
                  * ((IVector) cv.get(MicroplaneConstModelMicropolar.STRAINS)).getElement(0)));
      Tensor devStrain = new Tensor(1);
      devStrain.setElement(0, 0, ((IVector) cv.get(MicroplaneConstModelMicropolar.STRAINS)).getElement(1));
      devStrain.setElement(1, 0, ((IVector) cv.get(MicroplaneConstModelMicropolar.STRAINS)).getElement(2));
      devStrain.setElement(2, 0, ((IVector) cv.get(MicroplaneConstModelMicropolar.STRAINS)).getElement(3));
      Tensor aux9 = (devStrain.scale(aux8)).iDOTijk(dev);
      Tensor tanSkewStrain = new Tensor(1);
      tanSkewStrain.setElement(0, 0, ((IVector) cv.get(MicroplaneConstModelMicropolar.STRAINS)).getElement(4));
      tanSkewStrain.setElement(1, 0, ((IVector) cv.get(MicroplaneConstModelMicropolar.STRAINS)).getElement(5));
      tanSkewStrain.setElement(2, 0, ((IVector) cv.get(MicroplaneConstModelMicropolar.STRAINS)).getElement(6));
      Tensor aux10 = (tanSkewStrain.scale(aux8)).iDOTijk(tanSkewSym);
      Tensor aux11 = aux7.add2(aux9).sub3(aux10);
      Tensor aux12 = (aux6.kroneckerProduct(aux11)).scale(derived);
      return aux12;
    }

  }

  /** {@inheritDoc} */
  public Tensor mountEPhiTan(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    Tensor aux15 = new Tensor(4);
    if ((Double) cv.get(MicroplaneConstModelMicropolar.EQUIVALENT_CURVATURE) < mat
        .getMaterialValues(PolarMicroplaneDamage.KO_CURVATURE)) {
      return aux15;
    } else {
      double derived = this.derivedDamageFunction(
          mat.getMaterialValues(PolarMicroplaneDamage.KO_CURVATURE).doubleValue(),
          (Double) cv.get(MicroplaneConstModelMicropolar.KMIC_CURVATURE),
          mat.getMaterialValues(PolarMicroplaneDamage.BETA_CURVATURE).doubleValue(),
          mat.getMaterialValues(PolarMicroplaneDamage.ALFA_CURVATURE).doubleValue());
      IVector normal = (IVector) cv.get(MicroplaneConstModelMicropolar.NORMAL);
      Tensor nn = ((MicroplanePointMicropolar) am).getNormalInternalVariableOperator(normal);
      Tensor tanSym = ((MicroplanePointMicropolar) am).getTanSymInternalVariableOperator(normal);
      Tensor tanSkewSym = ((MicroplanePointMicropolar) am).getTanSkewSymInternalVariableOperator(normal);
      Tensor tanSymCoupleStress = new Tensor(1);
      tanSymCoupleStress.setElement(0, 0, ((IVector) cv.get(MicroplaneConstModelMicropolar.STRESS)).getElement(8));
      tanSymCoupleStress.setElement(1, 0, ((IVector) cv.get(MicroplaneConstModelMicropolar.STRESS)).getElement(9));
      tanSymCoupleStress.setElement(2, 0, ((IVector) cv.get(MicroplaneConstModelMicropolar.STRESS)).getElement(10));
      Tensor tanSkewSymCoupleStress = new Tensor(1);
      tanSkewSymCoupleStress.setElement(0, 0, ((IVector) cv.get(MicroplaneConstModelMicropolar.STRESS)).getElement(11));
      tanSkewSymCoupleStress.setElement(1, 0, ((IVector) cv.get(MicroplaneConstModelMicropolar.STRESS)).getElement(12));
      tanSkewSymCoupleStress.setElement(2, 0, ((IVector) cv.get(MicroplaneConstModelMicropolar.STRESS)).getElement(13));
      Tensor aux1 = tanSym.ijkTransposeDOTi(tanSymCoupleStress);
      Tensor aux2 = tanSkewSym.ijkTransposeDOTi(tanSkewSymCoupleStress);
      Tensor aux3 = nn.scale(((IVector) cv.get(MicroplaneConstModelMicropolar.STRESS)).getElement(7));
      Tensor aux4 = (aux3.add2(aux1).sub3(aux2))
          .scale(1.0 / (1.0 - (Double) cv.get(MicroplaneConstModelMicropolar.DMIC_CURVATURE)));
      double aux7 = (3.0 * ((PolarMicroplaneDamage) mat).getK2())
          / (2.0 * (Double) cv.get(MicroplaneConstModelMicropolar.EQUIVALENT_CURVATURE));
      Tensor tanSymCurvature = new Tensor(1);
      tanSymCurvature.setElement(0, 0, ((IVector) cv.get(MicroplaneConstModelMicropolar.STRAINS)).getElement(8));
      tanSymCurvature.setElement(1, 0, ((IVector) cv.get(MicroplaneConstModelMicropolar.STRAINS)).getElement(9));
      tanSymCurvature.setElement(2, 0, ((IVector) cv.get(MicroplaneConstModelMicropolar.STRAINS)).getElement(10));
      Tensor aux9 = (tanSymCurvature.scale(aux7)).iDOTijk(tanSym);
      Tensor tanSkewSymCurvature = new Tensor(1);
      tanSkewSymCurvature.setElement(0, 0, ((IVector) cv.get(MicroplaneConstModelMicropolar.STRAINS)).getElement(11));
      tanSkewSymCurvature.setElement(1, 0, ((IVector) cv.get(MicroplaneConstModelMicropolar.STRAINS)).getElement(12));
      tanSkewSymCurvature.setElement(2, 0, ((IVector) cv.get(MicroplaneConstModelMicropolar.STRAINS)).getElement(13));
      Tensor aux11 = (tanSkewSymCurvature.scale(aux7)).iDOTijk(tanSkewSym);
      Tensor aux13 = (aux9).sub3(aux11);
      Tensor aux14 = aux4.kroneckerProduct(aux13);
      aux15 = aux14.scale(derived);
      return aux15;
    }

  }

}
