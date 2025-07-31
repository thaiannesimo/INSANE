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
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.HashMap;

/**
 * CrackingConstModel.
 * @author Kelson Wolff
 */
public abstract class CrackingConstModel extends ConstitutiveModel implements java.io.Serializable {

  private static final long serialVersionUID = 1L;

  @Override
  public IMatrix mountC(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    // TODO Auto-generated method stub
    return null;
  }
  
  public abstract IMatrix mountC(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv);

  @Override
  public IMatrix mountCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix mountCs(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector mountDualInternalVariableVector(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> pr) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public void check(AnalysisModel am) throws AnalysisModelNotValid {
    // TODO Auto-generated method stub
  }

  @Override
  public void check(Material mat) throws MaterialNotValid {
    // TODO Auto-generated method stub
  }

  @Override
  public String getLabel() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> vm) {
    // TODO Auto-generated method stub
  }

  @Override
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    // TODO Auto-generated method stub
  }

  @Override
  public int getNumberOfVariables() {
    // TODO Auto-generated method stub
    return 0;
  }

  @Override
  public int getNumberOfPreviousVariables() {
    // TODO Auto-generated method stub
    return 0;
  }
  
  public static CrackingConstModel createInstance(String constModel) {
    CrackingConstModel cm = null;
    if (CohesiveCrackConstModel.class.getSimpleName().equals(constModel)) {
      cm = new CohesiveCrackConstModel();
    } else if (ContinuumDamageToCohesiveCrackLawConstModel.class.getSimpleName().equals(constModel)) {
      cm = new ContinuumDamageToCohesiveCrackLawConstModel();
    }
    return cm;
  }

}