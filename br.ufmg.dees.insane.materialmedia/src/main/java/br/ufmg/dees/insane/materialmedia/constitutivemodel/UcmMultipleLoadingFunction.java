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

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.continuouspointmodel.ContinuousPointModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.UnifiedConstitutiveModelFilter;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/**
 * This class represents a unified constitutive model with multiples loading function.
 * @author Samuel Silva Penna
 * @since 12/05/2010
 */
public class UcmMultipleLoadingFunction extends UnifiedConstitutiveModel implements Serializable {

  private static final long serialVersionUID = 1L;

  /** Constructs this Constitutive Model. */
  public UcmMultipleLoadingFunction() {

  }

  @Override
  public IMatrix mountCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    Tensor tangentOperator;
    Tensor secantOperator = new Tensor(this.getFilter().getSecantTensor(am, mat, cv));
    
    //System.out.println("Secant Tensor");//Lívia test
    //System.out.println(secantOperator);//Lívia test
    
    Tensor loadingGrad = new Tensor(this.getFilter().getLoadingFunctionPotential(am, mat, cv));
    Tensor damageGrad = new Tensor(this.getFilter().getInelasticPotential(am, mat, cv));
    Tensor hardSoft = this.getFilter().getHardeningSofteningPotential(am, mat, cv);
    Tensor delta = new Tensor(damageGrad.mijvecnkl(loadingGrad));
    Tensor deltaL = new Tensor(hardSoft.nmdotnmijkl(delta));
    tangentOperator = new Tensor(secantOperator.add2(deltaL));
    
    //System.out.println("Tangent Tensor");//Lívia test
    //System.out.println(tangentOperator);//Lívia test
    
    IMatrix r = am.reduceToMatrix(tangentOperator);
    if (cv.containsKey(UnifiedConstitutiveModelFilter.TRANSFORMATION_MATRIX)) {
      IMatrix t = new IMatrix((IMatrix) cv.get(UnifiedConstitutiveModelFilter.TRANSFORMATION_MATRIX));
      IMatrix tt = new IMatrix(t);
      tt.transpose();
      tt.mul(r);
      tt.mul(t);
      r = tt;
    }
    if (cv.containsKey("ELEMENT_TRANSFORMATION_MATRIX")) {
      IMatrix t = new IMatrix((IMatrix) cv.get("ELEMENT_TRANSFORMATION_MATRIX"));
      IMatrix tt = new IMatrix(t);
      tt.transpose();
      tt.mul(r);
      tt.mul(t);
      r = tt;
    }
    if (this.getFilter().isSymmetrized()) {
      IMatrix rt = new IMatrix(r);
      rt.transpose();
      r.add(rt);
      r.scale(0.5);
    }
    return r;
  }

  @Override
  public IMatrix mountCt(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    Tensor tangentOperator;
    Tensor secantOperator = new Tensor(this.getFilter().getSecantTensor(cpm, mat, cv));
    Tensor loadingGrad = new Tensor(this.getFilter().getLoadingFunctionPotential(cpm, mat, cv));
    Tensor damageGrad = new Tensor(this.getFilter().getInelasticPotential(cpm, mat, cv));
    Tensor hardSoft = this.getFilter().getHardeningSofteningPotential(cpm, mat, cv);
    Tensor delta = new Tensor(damageGrad.mijvecnkl(loadingGrad));
    Tensor deltaL = new Tensor(hardSoft.nmdotnmijkl(delta));
    tangentOperator = new Tensor(secantOperator.add2(deltaL));
    IMatrix r = cpm.reduceToMatrix(tangentOperator);
    if (cv.containsKey(UnifiedConstitutiveModelFilter.TRANSFORMATION_MATRIX)) {
      IMatrix t = new IMatrix((IMatrix) cv.get(UnifiedConstitutiveModelFilter.TRANSFORMATION_MATRIX));
      IMatrix tt = new IMatrix(t);
      tt.transpose();
      tt.mul(r);
      tt.mul(t);
      r = tt;
    }

    IMatrix rt = new IMatrix(r);
    rt.transpose();
    r.add(rt);
    r.scale(0.5);

    IMatrix pointCoords = new IMatrix(3, 1);
    IPoint3d mpCoords = ((IPoint3d) cv.get(OnePointConstModel.COORDS));
    pointCoords.setElement(0, 0, mpCoords.getX());
    pointCoords.setElement(1, 0, mpCoords.getY());
    pointCoords.setElement(2, 0, mpCoords.getZ());
    IMatrix l = cpm.getInternalVariableOperator(null, null, null, pointCoords);
    IMatrix matProps = mat.getPt(cpm.toTensor((IVector) cv.get(OnePointConstModel.STRAINS)));

    IMatrix ct = new IMatrix(l.getNumCol(), l.getNumCol());
    IMatrix aux = new IMatrix(l.getNumCol(), l.getNumRow());
    aux.mulTransposeLeft(l, r);
    ct.mul(aux, l);
    cpm.modifyInternalVariableOperator(ct, matProps);
    return ct;
  }
  
  @Override
  public Tensor mountCtTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor secantOperator = this.getFilter().getSecantTensor(am, mat, cv);
    secantOperator = am.getDualInternalVariablesOperatorTensorExpanded(secantOperator);
    Tensor loadingGrad = new Tensor(this.getFilter().getLoadingFunctionPotential(am, mat, cv));
    Tensor damageGrad = new Tensor(this.getFilter().getInelasticPotential(am, mat, cv));
    Tensor hardSoft = this.getFilter().getHardeningSofteningPotential(am, mat, cv);
    Tensor delta = new Tensor(damageGrad.mijvecnkl(loadingGrad));
    Tensor deltaL = new Tensor(hardSoft.nmdotnmijkl(delta));
    Tensor tangentOperator = new Tensor(secantOperator.add2(deltaL));
    return tangentOperator;
  }

  @Override
  public void check(AnalysisModel am) throws AnalysisModelNotValid {
    throw new UnsupportedOperationException("This is not a valid parameter!");
  }

  @Override
  public void check(Material mat) throws MaterialNotValid {
    throw new UnsupportedOperationException("This is not a valid parameter!");
  }

  @Override
  public boolean isCombinable(AnalysisModel am) {
    throw new UnsupportedOperationException("This is not a valid parameter!");
  }

}