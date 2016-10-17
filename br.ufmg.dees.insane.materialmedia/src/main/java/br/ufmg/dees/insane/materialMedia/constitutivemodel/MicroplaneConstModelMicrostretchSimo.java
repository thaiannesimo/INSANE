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
import br.ufmg.dees.insane.continuouspointmodel.MicroplanePointMicrostretch;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.material.StretchPolarMicroplaneDamage;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.util.HashMap;

/**
 * A class representing a MicroplaneConstModel.
 * 
 * @author Jamile Fuina 27/08/2008
 */
public class MicroplaneConstModelMicrostretchSimo extends MicroplaneConstModelMicrostretch {

  private static final long serialVersionUID = 1L;

  /** Constructs this Constitutive Model. */
  public MicroplaneConstModelMicrostretchSimo() {

  }

  /** {@inheritDoc} */
  public String getLabel() {
    return "MicroplaneConstModelMicrostretchSimo";
  }

  /** {@inheritDoc} */
  public Tensor mount2TermEuTan(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    Tensor aux14 = new Tensor(4);
    if ((Double) cv.get(MicroplaneConstModelMicrostretch.EQUIVALENT_STRAIN) < mat
        .getMaterialValues(StretchPolarMicroplaneDamage.KO_STRAIN)) {
      return aux14;
    } else {
      double derived = this.derivedDamageFunction(
          mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_STRAIN).doubleValue(),
          (Double) cv.get(MicroplaneConstModelMicrostretch.KMIC_STRAIN),
          mat.getMaterialValues(StretchPolarMicroplaneDamage.BETA_STRAIN).doubleValue(),
          mat.getMaterialValues(StretchPolarMicroplaneDamage.ALFA_STRAIN).doubleValue());
      double aux1 = (3.0) / (((Double) cv.get(MicroplaneConstModelMicrostretch.EQUIVALENT_STRAIN))
          * (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_STRAIN)));
      double derive1 = ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(0) * (aux1);
      Tensor devStress = new Tensor(1);
      devStress.setElement(0, 0, ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(1));
      devStress.setElement(1, 0, ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(2));
      devStress.setElement(2, 0, ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(3));
      Tensor derive2 = devStress.scale(aux1);
      Tensor tanSkewSymStress = new Tensor(1);
      tanSkewSymStress.setElement(0, 0, ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(4));
      tanSkewSymStress.setElement(1, 0, ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(5));
      tanSkewSymStress.setElement(2, 0, ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(6));
      Tensor derive3 = tanSkewSymStress.scale(aux1);
      IVector normal = (IVector) cv.get(MicroplaneConstModelMicrostretch.NORMAL);
      Tensor v = ((MicroplanePointMicrostretch) am).getVolInternalVariableOperator();
      Tensor dev = ((MicroplanePointMicrostretch) am).getDevInternalVariableOperator(normal);
      Tensor tanSkewSym = ((MicroplanePointMicrostretch) am).getTanSkewSymInternalVariableOperator(normal);
      Tensor aux2 = derive2.iDOTijk(dev);
      Tensor aux3 = derive3.iDOTijk(tanSkewSym);
      Tensor aux4 = ((v.scale(derive1)).add2(aux2)).sub3(aux3);
      Tensor aux5 = dev.ijkTransposeDOTi(devStress);
      Tensor aux6 = tanSkewSym.ijkTransposeDOTi(tanSkewSymStress);
      Tensor aux7 = ((v.scale(((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(0))).add2(aux5))
          .sub3(aux6);
      Tensor aux8 = aux7.scale(1.0 / ((1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_STRAIN))));
      Tensor aux9 = aux8.kroneckerProduct(aux4);
      return (aux9.scale(derived));
    }

  }

  /** {@inheritDoc} */
  public Tensor mountEstressPhiTan(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    Tensor aux3 = new Tensor(2);
    if ((Double) cv.get(MicroplaneConstModelMicrostretch.EQUIVALENT_STRAIN) < mat
        .getMaterialValues(StretchPolarMicroplaneDamage.KO_STRAIN)) {
      return aux3;
    } else {
      double derived = this.derivedDamageFunction(
          mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_STRAIN).doubleValue(),
          (Double) cv.get(MicroplaneConstModelMicrostretch.KMIC_STRAIN),
          mat.getMaterialValues(StretchPolarMicroplaneDamage.BETA_STRAIN).doubleValue(),
          mat.getMaterialValues(StretchPolarMicroplaneDamage.ALFA_STRAIN).doubleValue());
      double aux1 = (3.0 * ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(14))
          / (((Double) cv.get(MicroplaneConstModelMicrostretch.EQUIVALENT_STRAIN))
              * (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_STRAIN)));
      IVector normal = (IVector) cv.get(MicroplaneConstModelMicrostretch.NORMAL);
      Tensor v = ((MicroplanePointMicrostretch) am).getVolInternalVariableOperator();
      Tensor dev = ((MicroplanePointMicrostretch) am).getDevInternalVariableOperator(normal);
      Tensor tanSkewSym = ((MicroplanePointMicrostretch) am).getTanSkewSymInternalVariableOperator(normal);
      Tensor devStress = new Tensor(1);
      devStress.setElement(0, 0, ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(1));
      devStress.setElement(1, 0, ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(2));
      devStress.setElement(2, 0, ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(3));
      Tensor aux5 = dev.ijkTransposeDOTi(devStress);
      Tensor tanSkewSymStress = new Tensor(1);
      tanSkewSymStress.setElement(0, 0, ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(4));
      tanSkewSymStress.setElement(1, 0, ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(5));
      tanSkewSymStress.setElement(2, 0, ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(6));
      Tensor aux6 = tanSkewSym.ijkTransposeDOTi(tanSkewSymStress);
      Tensor aux7 = ((v.scale(((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(0))).add2(aux5))
          .sub3(aux6);
      Tensor aux8 = aux7.scale(1.0 / ((1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_STRAIN))));
      return (aux8.scale(derived * aux1));
    }

  }

  /** {@inheritDoc} */
  public Tensor mountEPhiTan(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    Tensor aux15 = new Tensor(4);
    if ((Double) cv.get(MicroplaneConstModelMicrostretch.EQUIVALENT_CURVATURE) < mat
        .getMaterialValues(StretchPolarMicroplaneDamage.KO_CURVATURE)) {
      return aux15;
    } else {
      double derived = this.derivedDamageFunction(
          mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_CURVATURE).doubleValue(),
          (Double) cv.get(MicroplaneConstModelMicrostretch.KMIC_CURVATURE),
          mat.getMaterialValues(StretchPolarMicroplaneDamage.BETA_CURVATURE).doubleValue(),
          mat.getMaterialValues(StretchPolarMicroplaneDamage.ALFA_CURVATURE).doubleValue());
      IVector normal = (IVector) cv.get(MicroplaneConstModelMicrostretch.NORMAL);
      Tensor nn = ((MicroplanePointMicrostretch) am).getNormalInternalVariableOperator(normal);
      Tensor tanSym = ((MicroplanePointMicrostretch) am).getTanSymInternalVariableOperator(normal);
      Tensor tanSkewSym = ((MicroplanePointMicrostretch) am).getTanSkewSymInternalVariableOperator(normal);
      Tensor tanSymCoupleStress = new Tensor(1);
      tanSymCoupleStress.setElement(0, 0, ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(8));
      tanSymCoupleStress.setElement(1, 0, ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(9));
      tanSymCoupleStress.setElement(2, 0, ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(10));
      Tensor tanSkewSymCoupleStress = new Tensor(1);
      tanSkewSymCoupleStress.setElement(0, 0,
          ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(11));
      tanSkewSymCoupleStress.setElement(1, 0,
          ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(12));
      tanSkewSymCoupleStress.setElement(2, 0,
          ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(13));
      Tensor aux1 = tanSym.ijkTransposeDOTi(tanSymCoupleStress);
      Tensor aux2 = tanSkewSym.ijkTransposeDOTi(tanSkewSymCoupleStress);
      Tensor aux3 = nn.scale(((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(7)
          / (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_CURVATURE)));
      Tensor aux4 = aux1.scale(1.0 / (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_CURVATURE)));
      Tensor aux5 = aux2.scale(1.0 / (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_CURVATURE)));
      Tensor aux6 = aux3.add2(aux4).sub3(aux5);
      double aux7 = 3.0 / (((Double) cv.get(MicroplaneConstModelMicrostretch.EQUIVALENT_CURVATURE))
          * (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_CURVATURE)));
      Tensor aux8 = nn.scale(aux7 * ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(7));
      Tensor aux9 = tanSymCoupleStress.scale(aux7);
      Tensor aux10 = aux9.iDOTijk(tanSym);
      Tensor aux11 = tanSkewSymCoupleStress.scale(aux7);
      Tensor aux12 = aux11.iDOTijk(tanSkewSym);
      Tensor aux13 = aux8.add2(aux10).sub3(aux12);
      Tensor aux14 = aux6.kroneckerProduct(aux13);
      aux15 = aux14.scale(derived);
      return aux15;
    }

  }

  /** {@inheritDoc} */
  public double mountEMicrostressTan(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv)
      throws Exception {
    double aux3 = 0.0;
    if ((Double) cv.get(MicroplaneConstModelMicrostretch.EQUIVALENT_STRAIN) < mat
        .getMaterialValues(StretchPolarMicroplaneDamage.KO_STRAIN)) {
      return aux3;
    } else {
      double derived = this.derivedDamageFunction(
          mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_STRAIN).doubleValue(),
          (Double) cv.get(MicroplaneConstModelMicrostretch.KMIC_STRAIN),
          mat.getMaterialValues(StretchPolarMicroplaneDamage.BETA_STRAIN).doubleValue(),
          mat.getMaterialValues(StretchPolarMicroplaneDamage.ALFA_STRAIN).doubleValue());
      double aux1 = (3.0 * ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(14))
          / (((Double) cv.get(MicroplaneConstModelMicrostretch.EQUIVALENT_STRAIN))
              * (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_STRAIN)));
      double aux2 = ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(14)
          / (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_STRAIN));
      return (derived * aux1 * aux2);
    }

  }

  /** {@inheritDoc} */
  public Tensor mountEmicrostressGammaTan(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv)
      throws Exception {
    Tensor aux3 = new Tensor(2);
    if ((Double) cv.get(MicroplaneConstModelMicrostretch.EQUIVALENT_STRAIN) < mat
        .getMaterialValues(StretchPolarMicroplaneDamage.KO_STRAIN)) {
      return aux3;
    } else {
      double derived = this.derivedDamageFunction(
          mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_STRAIN).doubleValue(),
          (Double) cv.get(MicroplaneConstModelMicrostretch.KMIC_STRAIN),
          mat.getMaterialValues(StretchPolarMicroplaneDamage.BETA_STRAIN).doubleValue(),
          mat.getMaterialValues(StretchPolarMicroplaneDamage.ALFA_STRAIN).doubleValue());
      double aux1 = (3.0) / (((Double) cv.get(MicroplaneConstModelMicrostretch.EQUIVALENT_STRAIN))
          * (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_STRAIN)));
      double derive1 = ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(0) * (aux1);
      Tensor devStress = new Tensor(1);
      devStress.setElement(0, 0, ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(1));
      devStress.setElement(1, 0, ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(2));
      devStress.setElement(2, 0, ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(3));
      Tensor derive2 = devStress.scale(aux1);
      Tensor tanSkewSymStress = new Tensor(1);
      tanSkewSymStress.setElement(0, 0, ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(4));
      tanSkewSymStress.setElement(1, 0, ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(5));
      tanSkewSymStress.setElement(2, 0, ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(6));
      Tensor derive3 = tanSkewSymStress.scale(aux1);
      IVector normal = (IVector) cv.get(MicroplaneConstModelMicrostretch.NORMAL);
      Tensor v = ((MicroplanePointMicrostretch) am).getVolInternalVariableOperator();
      Tensor dev = ((MicroplanePointMicrostretch) am).getDevInternalVariableOperator(normal);
      Tensor tanSkewSym = ((MicroplanePointMicrostretch) am).getTanSkewSymInternalVariableOperator(normal);
      Tensor aux2 = derive2.iDOTijk(dev);
      Tensor aux4 = derive3.iDOTijk(tanSkewSym);
      Tensor aux5 = ((v.scale(derive1)).add2(aux2)).sub3(aux4);
      double aux6 = ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(14)
          / (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_STRAIN));
      return (aux5.scale(derived * aux6));
    }

  }

  /** {@inheritDoc} */
  public Tensor mountELambdaTan(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    Tensor aux4 = new Tensor(2);
    if ((Double) cv.get(MicroplaneConstModelMicrostretch.EQUIVALENT_MICROEXPANSION_GRAD) < mat
        .getMaterialValues(StretchPolarMicroplaneDamage.KO_MICROEXPANSION_GRAD)) {
      return aux4;
    } else {
      double derived = this.derivedDamageFunction(
          mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_MICROEXPANSION_GRAD).doubleValue(),
          (Double) cv.get(MicroplaneConstModelMicrostretch.KMIC_MICROEXPANSION_GRAD),
          mat.getMaterialValues(StretchPolarMicroplaneDamage.BETA_MICROEXPANSION_GRAD).doubleValue(),
          mat.getMaterialValues(StretchPolarMicroplaneDamage.ALFA_MICROEXPANSION_GRAD).doubleValue());
      IVector normal = (IVector) cv.get(MicroplaneConstModelMicrostretch.NORMAL);
      Tensor nn = ((MicroplanePointMicrostretch) am).getNormalInternalVariableOperator(normal);
      Tensor aux2 = nn.scale(((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(16)
          / (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_MICROEXPANSION_GRAD)));
      Tensor aux3 = aux2.scale(3.0 * ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(16)
          / (Double) cv.get(MicroplaneConstModelMicrostretch.EQUIVALENT_MICROEXPANSION_GRAD)
          * (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_MICROEXPANSION_GRAD)));
      aux4 = aux3.scale(derived);
      return aux4;
    }

  }

}
