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
import br.ufmg.dees.insane.continuouspointmodel.MicroplanePoint;
import br.ufmg.dees.insane.continuouspointmodel.MicroplanePointMicrostretch;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.MicroplaneConstModelMicrostretch;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.MicroplaneConstModelMicrostretchSimo;
import br.ufmg.dees.insane.materialmedia.material.MicromorphicMaterial;
import br.ufmg.dees.insane.materialmedia.material.StretchPolarMicroplaneDamage;
import br.ufmg.dees.insane.materialmedia.materialpoint.MicroplaneMaterialPoint;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

/**
 * @author Jamile Fuina 05/08/2008
 */
public class MicroplaneDegenerationMicrostretchSimo extends MicroplaneDegenerationMicrostretch {

  private static final long serialVersionUID = 1L;

  /**
   * The constructor.
   */
  public MicroplaneDegenerationMicrostretchSimo() {
    this.setMicroplaneCM(new MicroplaneConstModelMicrostretchSimo());
    this.setMicroplanePM(new MicroplanePointMicrostretch());
  }

  /** {@inheritDoc} */
  @Override
  public IVector getMPInternalVariables(String mplabel, IVector dgintvar) {
    IVector mpintvar = new IVector(16);
    MicroplaneMaterialPoint mp = (MicroplaneMaterialPoint) this.getMaterialPoint(mplabel);
    IVector normal = mp.getNormal();
    IMatrix normalMatrix = normal.toMatrix();
    Tensor v = ((MicroplanePointMicrostretch) mp.getContinuousPointModel()).getVolInternalVariableOperator();
    Tensor dev = ((MicroplanePointMicrostretch) mp.getContinuousPointModel()).getDevInternalVariableOperator(normal);
    Tensor nn = ((MicroplanePointMicrostretch) mp.getContinuousPointModel()).getNormalInternalVariableOperator(normal);
    Tensor tSym = ((MicroplanePointMicrostretch) mp.getContinuousPointModel())
        .getTanSymInternalVariableOperator(normal);
    Tensor tSkewSym = ((MicroplanePointMicrostretch) mp.getContinuousPointModel())
        .getTanSkewSymInternalVariableOperator(normal);
    IVector dgstrain = this.getRepresentation().getAnalysisModel().expandVector(dgintvar);
    dgstrain.setElement(9,
        dgstrain.getElement(9) / mp.getMaterial().getMaterialValues(MicromorphicMaterial.LENGTH_TORSION));
    dgstrain.setElement(10,
        dgstrain.getElement(10) / mp.getMaterial().getMaterialValues(MicromorphicMaterial.LENGTH_BENDING));
    dgstrain.setElement(11,
        dgstrain.getElement(11) / mp.getMaterial().getMaterialValues(MicromorphicMaterial.LENGTH_BENDING));
    dgstrain.setElement(12,
        dgstrain.getElement(12) / mp.getMaterial().getMaterialValues(MicromorphicMaterial.LENGTH_BENDING));
    dgstrain.setElement(13,
        dgstrain.getElement(13) / mp.getMaterial().getMaterialValues(MicromorphicMaterial.LENGTH_TORSION));
    dgstrain.setElement(14,
        dgstrain.getElement(14) / mp.getMaterial().getMaterialValues(MicromorphicMaterial.LENGTH_BENDING));
    dgstrain.setElement(15,
        dgstrain.getElement(15) / mp.getMaterial().getMaterialValues(MicromorphicMaterial.LENGTH_BENDING));
    dgstrain.setElement(16,
        dgstrain.getElement(16) / mp.getMaterial().getMaterialValues(MicromorphicMaterial.LENGTH_BENDING));
    dgstrain.setElement(17,
        dgstrain.getElement(17) / mp.getMaterial().getMaterialValues(MicromorphicMaterial.LENGTH_TORSION));
    dgstrain.setElement(19,
        dgstrain.getElement(19) / mp.getMaterial().getMaterialValues(MicromorphicMaterial.LENGTH_TENSION));
    dgstrain.setElement(20,
        dgstrain.getElement(20) / mp.getMaterial().getMaterialValues(MicromorphicMaterial.LENGTH_TENSION));
    dgstrain.setElement(21,
        dgstrain.getElement(21) / mp.getMaterial().getMaterialValues(MicromorphicMaterial.LENGTH_TENSION));
    Tensor strain = ((Micromorphic) this.getRepresentation().getAnalysisModel()).getStressOrStrainTensor(dgstrain,
        mp.getMaterial().getPt());
    Tensor curvature = ((Micromorphic) this.getRepresentation().getAnalysisModel())
        .getCoupleStressOrCurvaturesTensor(dgstrain);
    Tensor microexpansion = new Tensor(dgstrain.getElement(18));
    Tensor gradMicroexpansion = ((Micromorphic) this.getRepresentation().getAnalysisModel())
        .getMicroforceOrGradMicroexpansionTensor(dgstrain);
    Tensor gamaV = v.ijDOTij(strain);
    Tensor gamaD = dev.ijkDOTij(strain);
    Tensor gamaTSkewSym = tSkewSym.negate(tSkewSym).ijkDOTij(strain);
    Tensor kappaN = nn.ijDOTij(curvature);
    Tensor kappaTSym = tSym.ijkDOTij(curvature);
    Tensor kappaTSkewSym = tSkewSym.negate(tSkewSym).ijkDOTij(curvature);
    Tensor phiGrad = gradMicroexpansion.iDOTi(((MicroplanePoint) mp.getContinuousPointModel()).toTensor(normalMatrix));
    mpintvar.setElement(0,
        ((MicroplanePointMicrostretch) mp.getContinuousPointModel()).toMatrix(gamaV).getElement(0, 0));
    mpintvar.setElement(1,
        ((MicroplanePointMicrostretch) mp.getContinuousPointModel()).toMatrix(gamaD).getElement(0, 0));
    mpintvar.setElement(2,
        ((MicroplanePointMicrostretch) mp.getContinuousPointModel()).toMatrix(gamaD).getElement(1, 0));
    mpintvar.setElement(3,
        ((MicroplanePointMicrostretch) mp.getContinuousPointModel()).toMatrix(gamaD).getElement(2, 0));
    mpintvar.setElement(4,
        ((MicroplanePointMicrostretch) mp.getContinuousPointModel()).toMatrix(gamaTSkewSym).getElement(0, 0));
    mpintvar.setElement(5,
        ((MicroplanePointMicrostretch) mp.getContinuousPointModel()).toMatrix(gamaTSkewSym).getElement(1, 0));
    mpintvar.setElement(6,
        ((MicroplanePointMicrostretch) mp.getContinuousPointModel()).toMatrix(gamaTSkewSym).getElement(2, 0));
    mpintvar.setElement(7,
        ((MicroplanePointMicrostretch) mp.getContinuousPointModel()).toMatrix(kappaN).getElement(0, 0));
    mpintvar.setElement(8,
        ((MicroplanePointMicrostretch) mp.getContinuousPointModel()).toMatrix(kappaTSym).getElement(0, 0));
    mpintvar.setElement(9,
        ((MicroplanePointMicrostretch) mp.getContinuousPointModel()).toMatrix(kappaTSym).getElement(1, 0));
    mpintvar.setElement(10,
        ((MicroplanePointMicrostretch) mp.getContinuousPointModel()).toMatrix(kappaTSym).getElement(2, 0));
    mpintvar.setElement(11,
        ((MicroplanePointMicrostretch) mp.getContinuousPointModel()).toMatrix(kappaTSkewSym).getElement(0, 0));
    mpintvar.setElement(12,
        ((MicroplanePointMicrostretch) mp.getContinuousPointModel()).toMatrix(kappaTSkewSym).getElement(1, 0));
    mpintvar.setElement(13,
        ((MicroplanePointMicrostretch) mp.getContinuousPointModel()).toMatrix(kappaTSkewSym).getElement(2, 0));
    mpintvar.setElement(14,
        ((MicroplanePointMicrostretch) mp.getContinuousPointModel()).toMatrix(microexpansion).getElement(0, 0));
    mpintvar.setElement(15,
        ((MicroplanePointMicrostretch) mp.getContinuousPointModel()).toMatrix(phiGrad).getElement(0, 0));
    mp.setConstitutiveVariables(MicroplaneConstModelMicrostretch.STRAINS, mpintvar);
    Tensor evu = new Tensor(((StretchPolarMicroplaneDamage) mp.getMaterial()).getEvu());
    Tensor edu = new Tensor(((StretchPolarMicroplaneDamage) mp.getMaterial()).getEdu());
    Tensor etuSkewSym = new Tensor(((StretchPolarMicroplaneDamage) mp.getMaterial()).getEtuSkw());
    Tensor enPhi = new Tensor(((StretchPolarMicroplaneDamage) mp.getMaterial()).getEnphi());
    Tensor etPhiSym = new Tensor(((StretchPolarMicroplaneDamage) mp.getMaterial()).getEtphiSym());
    Tensor etPhiSkewSym = new Tensor(((StretchPolarMicroplaneDamage) mp.getMaterial()).getEtphiSkw());
    Tensor ePhi = new Tensor(((StretchPolarMicroplaneDamage) mp.getMaterial()).getEphi());
    Tensor ePhiGrad = new Tensor(((StretchPolarMicroplaneDamage) mp.getMaterial()).getEphiGrad());
    Tensor ePhiGamma = new Tensor(((StretchPolarMicroplaneDamage) mp.getMaterial()).getEphiGamma());
    Tensor evuTerm = (evu.scale(3.0 * gamaV.getElement(0, 0))).scale(gamaV.getElement(0, 0));
    Tensor eduTerm = gamaD.iDOTi(gamaD).scale(3.0 * edu.getElement(0, 0));
    Tensor etuSkewSymTerm = gamaTSkewSym.iDOTi(gamaTSkewSym).scale(3.0 * etuSkewSym.getElement(0, 0));
    Tensor enPhiTerm = (enPhi.scale(3.0 * kappaN.getElement(0, 0))).scale(kappaN.getElement(0, 0));
    Tensor etPhiSymTerm = kappaTSym.iDOTi(kappaTSym).scale(3.0 * etPhiSym.getElement(0, 0));
    Tensor etPhiSkewSymTerm = kappaTSkewSym.iDOTi(kappaTSkewSym).scale(3.0 * etPhiSkewSym.getElement(0, 0));
    Tensor ePhiTerm = (ePhi.scale(3.0 * microexpansion.getElement(0, 0))).scale(microexpansion.getElement(0, 0));
    Tensor ePhiGradTerm = (ePhiGrad.scale(3.0 * phiGrad.getElement(0, 0))).scale(phiGrad.getElement(0, 0));
    Tensor ePhiGammaTerm = (ePhiGamma.scale(6.0 * microexpansion.getElement(0, 0))).scale(gamaV.getElement(0, 0));
    Tensor aux1 = (((evuTerm.add2(ePhiTerm)).add2(ePhiGammaTerm)).add2(eduTerm)).add2(etuSkewSymTerm);
    mp.setConstitutiveVariables(MicroplaneConstModelMicrostretch.EQUIVALENT_STRAIN, Math.sqrt(aux1.getElement(0, 0)));
    Tensor aux3 = (enPhiTerm.add2(etPhiSymTerm)).add2(etPhiSkewSymTerm);
    mp.setConstitutiveVariables(MicroplaneConstModelMicrostretch.EQUIVALENT_CURVATURE,
        Math.sqrt(aux3.getElement(0, 0)));
    mp.setConstitutiveVariables(MicroplaneConstModelMicrostretch.EQUIVALENT_MICROEXPANSION_GRAD,
        Math.sqrt(ePhiGradTerm.getElement(0, 0)));
    return mpintvar;
  }

  /** {@inheritDoc} */
  @Override
  public Object clone() throws CloneNotSupportedException {
    MicroplaneDegenerationMicrostretch mpdg = new MicroplaneDegenerationMicrostretchSimo();
    mpdg.setLabel(this.getLabel());
    mpdg.setOriginalLabel(this.getOriginalLabel());
    mpdg.setRepresentation(this.getRepresentation());
    mpdg.setMaterial(this.getMaterial());
    mpdg.setNumMaxMicroplanes(this.getNumMaxMicroplanes());
    mpdg.setRadius(this.getRadius());
    mpdg.setThickness(this.getThickness());
    return mpdg;
  }
}
