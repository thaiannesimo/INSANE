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
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfepCmUnidimensionalPlasticity;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfoCmSpaceFrameFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.UnifiedConstitutiveModelFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.elastoplasticmodels.ElastoPlasticConstitutiveModelFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.elastoplasticmodels.SlfepCmMaterialPointVonMises;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/**
 * This class represents a unified constitutive model with a single loading function.
 * @author Samuel Silva Penna, Anderson Renato Vobornik Wolenski
 * @since 12/05/2010
 * @version 09/01/2012, last modified January 2012
 */
public class UcmSingleLoadingFunction extends UnifiedConstitutiveModel implements Serializable {

  private static final long serialVersionUID = 1L;

  /** Constructs this Constitutive Model. */
  public UcmSingleLoadingFunction() {
  }

  @Override
  public IMatrix mountCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    Tensor tangentOperator;
    Tensor secantOperator = new Tensor(this.getFilter().getSecantTensor(am, mat, cv));
    Tensor loadingGrad = new Tensor(this.getFilter().getLoadingFunctionPotential(am, mat, cv));
    Tensor damageGrad = new Tensor(this.getFilter().getInelasticPotential(am, mat, cv));
    double hardSoft = this.getFilter().getHardeningSofteningPotential(am, mat, cv).getElement(0, 0);
    Tensor delta = new Tensor(damageGrad.ijveckl(loadingGrad)); // ijVECkl is replaced by tensProd
    IMatrix r;
    if (this.getFilter() instanceof ElastoPlasticConstitutiveModelFilter) {
      if (((Double) cv.get(ElastoPlasticConstitutiveModelFilter.PLASTIC_MULTIPLIER)) == 0.0) {
        tangentOperator = new Tensor(secantOperator);
        r = am.reduceToMatrix(tangentOperator);
      } else {
        Tensor aux = delta.scale2(hardSoft);
        Tensor aux1 = secantOperator.add2(aux);
        tangentOperator = new Tensor(aux1);
        r = am.reduceToMatrix(tangentOperator);

        // r =
        // am.reduceToMatrix((Tensor)(((ElastoPlasticConstitutiveModelFilter)
        // this.getFilter()).getTangentConsistent(am, mat, cv)));
      }
    } else {
      tangentOperator = new Tensor(secantOperator.add2(delta.scale2(hardSoft)));
      r = am.reduceToMatrix(tangentOperator);
    }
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
    Tensor secantOperator = this.getFilter().getSecantTensor(cpm, mat, cv);
    Tensor loadingGrad = new Tensor(this.getFilter().getLoadingFunctionPotential(cpm, mat, cv));
    Tensor damageGrad = new Tensor(this.getFilter().getInelasticPotential(cpm, mat, cv));
    double hardSoft = this.getFilter().getHardeningSofteningPotential(cpm, mat, cv).getElement(0, 0);
    Tensor delta = new Tensor(damageGrad.ijveckl(loadingGrad));
    IMatrix r;
    if (this.getFilter() instanceof SlfepCmMaterialPointVonMises) {
      if (((Double) cv.get(SlfepCmMaterialPointVonMises.PLASTIC_MULTIPLIER)) == 0.0) {
        tangentOperator = new Tensor(secantOperator);
        r = cpm.reduceToMatrix(tangentOperator);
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
      } else {
        Tensor aux = delta.scale2(hardSoft);
        Tensor aux1 = secantOperator.add2(aux);
        tangentOperator = new Tensor(aux1);
        r = cpm.reduceToMatrix(tangentOperator);
        IMatrix pointCoords = new IMatrix(3, 1);
        IPoint3d mpCoords = ((IPoint3d) cv.get(OnePointConstModel.COORDS));
        pointCoords.setElement(0, 0, mpCoords.getX());
        pointCoords.setElement(1, 0, mpCoords.getY());
        pointCoords.setElement(2, 0, mpCoords.getZ());
        IMatrix l = cpm.getInternalVariableOperator(null, null, null, pointCoords);
        IMatrix matProps = mat.getPt(cpm.toTensor((IVector) cv.get(OnePointConstModel.STRAINS)));
        IMatrix ct = new IMatrix(l.getNumCol(), l.getNumCol());
        IMatrix aux2 = new IMatrix(l.getNumCol(), l.getNumRow());
        aux2.mulTransposeLeft(l, r);
        ct.mul(aux2, l);
        cpm.modifyInternalVariableOperator(ct, matProps);
        return ct;
      }
    }  
    Tensor deltaL = new Tensor(delta.scale(hardSoft));
    tangentOperator = new Tensor(secantOperator.add2(deltaL));
    r = cpm.reduceToMatrix(tangentOperator);
    if (this.getFilter() instanceof SlfoCmSpaceFrameFilter || this.getFilter() instanceof SlfepCmUnidimensionalPlasticity) {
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
    return r;
  }

  @Override
  public Tensor mountCtTensor(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) throws Exception {
    this.check(cpm, mat);
    Tensor secantOperator = this.getFilter().getSecantTensor(cpm, mat, cv);
    Tensor damageGrad = new Tensor(this.getFilter().getInelasticPotential(cpm, mat, cv));
    Tensor loadingGrad = new Tensor(this.getFilter().getLoadingFunctionPotential(cpm, mat, cv));
    double hardSoft = this.getFilter().getHardeningSofteningPotential(cpm, mat, cv).getValue();
    Tensor delta = new Tensor(damageGrad.ijveckl(loadingGrad)); // ijVECkl2 is replaced by tensProd
    Tensor deltaL = new Tensor(delta.scale2(hardSoft));
    Tensor tangentOperator = new Tensor(secantOperator.ijkladdijkl(deltaL));
    return tangentOperator;
  }
  
  @Override
  public Tensor mountCtTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor secantOperator = this.getFilter().getSecantTensor(am, mat, cv);
    secantOperator = am.getDualInternalVariablesOperatorTensorExpanded(secantOperator);
    Tensor loadingGrad = new Tensor(this.getFilter().getLoadingFunctionPotential(am, mat, cv));
    Tensor damageGrad = new Tensor(this.getFilter().getInelasticPotential(am, mat, cv));
    double hardSoft = this.getFilter().getHardeningSofteningPotential(am, mat, cv).getElement(0, 0);
    Tensor delta = new Tensor(damageGrad.ijveckl(loadingGrad));
    Tensor tangentOperator;
    if (this.getFilter() instanceof ElastoPlasticConstitutiveModelFilter) {
      if (((Double) cv.get(ElastoPlasticConstitutiveModelFilter.PLASTIC_MULTIPLIER)) == 0.0) {
        tangentOperator = new Tensor(secantOperator);
      } else {
        Tensor aux = delta.scale2(hardSoft);
        Tensor aux1 = secantOperator.add2(aux);
        tangentOperator = new Tensor(aux1);
      }
    } else {
      tangentOperator = new Tensor(secantOperator.add2(delta.scale2(hardSoft)));
    }
    return tangentOperator;
  }

  @Override
  public void check(AnalysisModel am) throws AnalysisModelNotValid {
    throw new UnsupportedOperationException("This is not a valid parameter!");
  }

  @Override
  public boolean isCombinable(AnalysisModel am) {
    throw new UnsupportedOperationException("This is not a valid parameter!");
  }
}