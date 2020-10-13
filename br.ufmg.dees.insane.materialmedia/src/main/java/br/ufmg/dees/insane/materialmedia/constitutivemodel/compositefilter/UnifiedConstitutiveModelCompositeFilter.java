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

package br.ufmg.dees.insane.materialmedia.constitutivemodel.compositefilter;

import java.io.Serializable;

import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.UnifiedConstitutiveModelFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.phasefield.PhaseFieldConstitutiveModelFilter;

/**
 * This class represents a unified constitutive model phase-field filter.
 * @author Livia Ramos
 * @since 18/09/2020
 */
public class UnifiedConstitutiveModelCompositeFilter implements Serializable {

  private static final long serialVersionUID = 1L;

  private PhaseFieldConstitutiveModelFilter filterPf;
  private UnifiedConstitutiveModelFilter filter;

  /** Constructs this Constitutive Model Composite Filter. */
  public UnifiedConstitutiveModelCompositeFilter() {
  }

public PhaseFieldConstitutiveModelFilter getFilterPf() {
	return filterPf;
}

public void setFilterPf(PhaseFieldConstitutiveModelFilter filterPf) {
	this.filterPf = filterPf;
}

public UnifiedConstitutiveModelFilter getFilter() {
	return filter;
}

public void setFilter(UnifiedConstitutiveModelFilter filter) {
	this.filter = filter;
}

/**
 * init.
 * @param previous The previous constitutives variables.
 * @param cv The constitutives variables.
 * @param am The analysis model.
 * @param mat The material model.
 */
/*public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
  this.getFilter().init(previous, cv, am, mat);
  this.getFilterPf().init(previous, cv, am, mat);
}*/

/**
 * update.
 * @param previous The previous constitutives variables.
 * @param cv The constitutives variables.
 */
/*public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
	this.getFilter().update(previous, cv);
	this.getFilterPf().update(previous, cv);
}*/



}