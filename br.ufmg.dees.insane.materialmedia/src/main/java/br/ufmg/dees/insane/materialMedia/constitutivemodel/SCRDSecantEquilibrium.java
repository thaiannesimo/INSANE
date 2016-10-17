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

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialMedia.constitutivemodel.filter.RotationalSmearedCrackingModelFilter;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

import java.io.Serializable;
import java.util.HashMap;

/**
 * This class represents a seared constitutive model.
 * 
 * @author Samuel Silva Penna
 * @since 12/06/2008
 */
public class SCRDSecantEquilibrium extends SCRotationalDirectionConstitutiveModel implements Serializable {

  private static final long serialVersionUID = 1L;

  /** Constructs this Constitutive Model. */
  public SCRDSecantEquilibrium() {
    RotationalSmearedCrackingModelFilter filter = new RotationalSmearedCrackingModelFilter();
    this.setFilter(filter);
  }

  /** {@inheritDoc} */
  @Override
  public String getLabel() {
    return "SCRDSecantEquilibrium";
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix mountCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    this.check(am, mat);
    // Global secant matrix
    IMatrix dSL = mountCs(am, mat, cv);
    return dSL;
  }

}
