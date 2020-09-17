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
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.RotationalSmearedCrackingModelFilter;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

import java.io.Serializable;
import java.util.HashMap;

/**
 * This class represents a seared constitutive model.
 * @author Samuel Silva Penna
 * @since 12/06/2008
 */
public class ScrdTangentEquilibrium extends ScRotationalDirectionConstitutiveModel implements Serializable {

  private static final long serialVersionUID = 1L;

  /** Constructs this Constitutive Model. */
  public ScrdTangentEquilibrium() {
    RotationalSmearedCrackingModelFilter filter = new RotationalSmearedCrackingModelFilter();
    this.setFilter(filter);
  }

  @Override
  public int getNumberOfPreviousVariables() {
    return 4;
  }

  @Override
  public int getNumberOfVariables() {
    return 8;
  }

  @Override
  public String getLabel() {
    return this.getClass().getSimpleName();
  }

  @Override
  public IMatrix mountCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    this.check(am, mat);

    // Local secant matrix
    IMatrix dSl = this.getFilter().getConstitutiveMatrix(am, mat, cv);

    // Local secant matrix differentiation
    IMatrix derivedMatrix = this.getFilter().getTangetOperatorMatrix(am, mat, cv);
    dSl.add(derivedMatrix);

    // the strains transformation matrix
    IMatrix te = (IMatrix) cv.get(SmearedCrackingConstitutiveModel.TRANSFORMATION_MATRIX);
    IMatrix tet = new IMatrix(te);
    tet.transpose();

    // the operation local to global
    tet.mul(dSl);
    tet.mul(te);

    IMatrix rotationalMatrix = ((RotationalSmearedCrackingModelFilter) this.getFilter()).rotationalParcel(am, mat, cv);
    tet.add(rotationalMatrix);

    return tet;
  }

}