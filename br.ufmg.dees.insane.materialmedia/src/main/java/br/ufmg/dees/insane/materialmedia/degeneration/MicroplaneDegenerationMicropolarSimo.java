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

package br.ufmg.dees.insane.materialmedia.degeneration;

import br.ufmg.dees.insane.analysismodel.Micromorphic;
import br.ufmg.dees.insane.continuouspointmodel.MicroplanePointMicropolar;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.MicroplaneConstModelMicropolar;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.MicroplaneConstModelMicropolarSimo;
import br.ufmg.dees.insane.materialmedia.material.MicromorphicMaterial;
import br.ufmg.dees.insane.materialmedia.material.PolarMicroplaneDamage;
import br.ufmg.dees.insane.materialmedia.materialpoint.MicroplaneMaterialPoint;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

/**
 * MicroplaneDegenerationMicropolarSimo.
 * @author Jamile Fuina 28/08/2008
 */
public class MicroplaneDegenerationMicropolarSimo extends MicroplaneDegenerationMicropolar {

  private static final long serialVersionUID = 1L;

  /**
   * The constructor.
   */
  public MicroplaneDegenerationMicropolarSimo() {
    this.setMicroplaneCm(new MicroplaneConstModelMicropolarSimo());
    this.setMicroplanePm(new MicroplanePointMicropolar());
  }

  @Override
  public IVector getMpInternalVariables(String mplabel, IVector dgintvar) {
    MicroplaneMaterialPoint mp = (MicroplaneMaterialPoint) this.getMaterialPoint(mplabel);
    IVector normal = mp.getNormal();
    Tensor v = ((MicroplanePointMicropolar) mp.getContinuousPointModel()).getVolInternalVariableOperator();
    Tensor dev = ((MicroplanePointMicropolar) mp.getContinuousPointModel()).getDevInternalVariableOperator(normal);
    Tensor nn = ((MicroplanePointMicropolar) mp.getContinuousPointModel()).getNormalInternalVariableOperator(normal);
    Tensor tSym = ((MicroplanePointMicropolar) mp.getContinuousPointModel()).getTanSymInternalVariableOperator(normal);
    Tensor tSkewSym = ((MicroplanePointMicropolar) mp.getContinuousPointModel()).getTanSkewSymInternalVariableOperator(normal);
    IVector dgstrain = this.getRepresentation().getAnalysisModel().expandVector(dgintvar);
    dgstrain.setElement(9, dgstrain.getElement(9) / mp.getMaterial().getMaterialValues(MicromorphicMaterial.LENGTH_TORSION));
    dgstrain.setElement(10, dgstrain.getElement(10) / mp.getMaterial().getMaterialValues(MicromorphicMaterial.LENGTH_BENDING));
    dgstrain.setElement(11, dgstrain.getElement(11) / mp.getMaterial().getMaterialValues(MicromorphicMaterial.LENGTH_BENDING));
    dgstrain.setElement(12, dgstrain.getElement(12) / mp.getMaterial().getMaterialValues(MicromorphicMaterial.LENGTH_BENDING));
    dgstrain.setElement(13, dgstrain.getElement(13) / mp.getMaterial().getMaterialValues(MicromorphicMaterial.LENGTH_TORSION));
    dgstrain.setElement(14, dgstrain.getElement(14) / mp.getMaterial().getMaterialValues(MicromorphicMaterial.LENGTH_BENDING));
    dgstrain.setElement(15, dgstrain.getElement(15) / mp.getMaterial().getMaterialValues(MicromorphicMaterial.LENGTH_BENDING));
    dgstrain.setElement(16, dgstrain.getElement(16) / mp.getMaterial().getMaterialValues(MicromorphicMaterial.LENGTH_BENDING));
    dgstrain.setElement(17, dgstrain.getElement(17) / mp.getMaterial().getMaterialValues(MicromorphicMaterial.LENGTH_TORSION));
    Tensor strain = ((Micromorphic) this.getRepresentation().getAnalysisModel()).getStressOrStrainTensor(dgstrain, mp.getMaterial().getPt());
    Tensor curvature = ((Micromorphic) this.getRepresentation().getAnalysisModel()).getCoupleStressOrCurvaturesTensor(dgstrain);
    Tensor gamaV = v.ijdotij(strain);
    Tensor gamaD = dev.ijkdotij(strain);
    Tensor gamaTSkewSym = tSkewSym.negate(tSkewSym).ijkdotij(strain);
    Tensor kappaN = nn.ijdotij(curvature);
    Tensor kappaTSym = tSym.ijkdotij(curvature);
    Tensor kappaTSkewSym = tSkewSym.negate(tSkewSym).ijkdotij(curvature);
    IVector mpintvar = new IVector(14);
    mpintvar.setElement(0, ((MicroplanePointMicropolar) mp.getContinuousPointModel()).toMatrix(gamaV).getElement(0, 0));
    mpintvar.setElement(1, ((MicroplanePointMicropolar) mp.getContinuousPointModel()).toMatrix(gamaD).getElement(0, 0));
    mpintvar.setElement(2, ((MicroplanePointMicropolar) mp.getContinuousPointModel()).toMatrix(gamaD).getElement(1, 0));
    mpintvar.setElement(3, ((MicroplanePointMicropolar) mp.getContinuousPointModel()).toMatrix(gamaD).getElement(2, 0));
    mpintvar.setElement(4, ((MicroplanePointMicropolar) mp.getContinuousPointModel()).toMatrix(gamaTSkewSym).getElement(0, 0));
    mpintvar.setElement(5, ((MicroplanePointMicropolar) mp.getContinuousPointModel()).toMatrix(gamaTSkewSym).getElement(1, 0));
    mpintvar.setElement(6, ((MicroplanePointMicropolar) mp.getContinuousPointModel()).toMatrix(gamaTSkewSym).getElement(2, 0));
    mpintvar.setElement(7, ((MicroplanePointMicropolar) mp.getContinuousPointModel()).toMatrix(kappaN).getElement(0, 0));
    mpintvar.setElement(8, ((MicroplanePointMicropolar) mp.getContinuousPointModel()).toMatrix(kappaTSym).getElement(0, 0));
    mpintvar.setElement(9, ((MicroplanePointMicropolar) mp.getContinuousPointModel()).toMatrix(kappaTSym).getElement(1, 0));
    mpintvar.setElement(10, ((MicroplanePointMicropolar) mp.getContinuousPointModel()).toMatrix(kappaTSym).getElement(2, 0));
    mpintvar.setElement(11, ((MicroplanePointMicropolar) mp.getContinuousPointModel()).toMatrix(kappaTSkewSym).getElement(0, 0));
    mpintvar.setElement(12, ((MicroplanePointMicropolar) mp.getContinuousPointModel()).toMatrix(kappaTSkewSym).getElement(1, 0));
    mpintvar.setElement(13, ((MicroplanePointMicropolar) mp.getContinuousPointModel()).toMatrix(kappaTSkewSym).getElement(2, 0));
    mp.setConstitutiveVariables(MicroplaneConstModelMicropolar.STRAINS, mpintvar);
    Tensor evu = new Tensor(((PolarMicroplaneDamage) mp.getMaterial()).getEvu());
    Tensor edu = new Tensor(((PolarMicroplaneDamage) mp.getMaterial()).getEdu());
    Tensor etuSkewSym = new Tensor(((PolarMicroplaneDamage) mp.getMaterial()).getEtuSkw());
    Tensor enPhi = new Tensor(((PolarMicroplaneDamage) mp.getMaterial()).getEnphi());
    Tensor etPhiSym = new Tensor(((PolarMicroplaneDamage) mp.getMaterial()).getEtphiSym());
    Tensor etPhiSkewSym = new Tensor(((PolarMicroplaneDamage) mp.getMaterial()).getEtphiSkw());
    Tensor evuTerm = (evu.scale(3.0 * gamaV.getElement(0, 0))).scale(gamaV.getElement(0, 0));
    Tensor eduTerm = gamaD.idoti(gamaD).scale(3.0 * edu.getElement(0, 0));
    Tensor etuSkewSymTerm = gamaTSkewSym.idoti(gamaTSkewSym).scale(3.0 * etuSkewSym.getElement(0, 0));
    Tensor enPhiTerm = (enPhi.scale(3.0 * kappaN.getElement(0, 0))).scale(kappaN.getElement(0, 0));
    Tensor etPhiSymTerm = kappaTSym.idoti(kappaTSym).scale(3.0 * etPhiSym.getElement(0, 0));
    Tensor etPhiSkewSymTerm = kappaTSkewSym.idoti(kappaTSkewSym).scale(3.0 * etPhiSkewSym.getElement(0, 0));
    Tensor aux1 = (evuTerm.add2(eduTerm)).add2(etuSkewSymTerm);
    mp.setConstitutiveVariables(MicroplaneConstModelMicropolar.EQUIVALENT_STRAIN, Math.sqrt(aux1.getElement(0, 0)));
    Tensor aux3 = (enPhiTerm.add2(etPhiSymTerm)).add2(etPhiSkewSymTerm);
    mp.setConstitutiveVariables(MicroplaneConstModelMicropolar.EQUIVALENT_CURVATURE, Math.sqrt(aux3.getElement(0, 0)));
    return mpintvar;
  }

  @Override
  public Object clone() throws CloneNotSupportedException {
    MicroplaneDegenerationMicropolar mpdg = new MicroplaneDegenerationMicropolarSimo();
    mpdg.setLabel(this.getLabel());
    mpdg.setOriginalLabel(this.getOriginalLabel());
    mpdg.setRepresentation(this.getRepresentation());
    mpdg.setMaterial(this.getMaterial());
    mpdg.setNumMaxMicroplanes(this.getNumMaxMicroplanes());
    mpdg.setRadius(this.getRadius());
    mpdg.setThickness(this.getThickness());
    return mpdg;
  }

  @Override
  public IMatrix mountA() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

}