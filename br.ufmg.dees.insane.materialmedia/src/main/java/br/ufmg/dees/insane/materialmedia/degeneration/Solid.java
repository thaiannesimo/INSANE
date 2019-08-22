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

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.HashMap;

/**
 * A class representing Solid Degeneration.
 * @author Marcos Fonseca
 * @since 02/12/2005
 */
public class Solid extends Degeneration {

  private static final long serialVersionUID = 1L;

  @Override
  public void init() {
    // TODO
    super.init();
  }

  @Override
  public IMatrix mountC() throws Exception {
    // TODO
    return null;
  }

  @Override
  public IMatrix mountCt() throws Exception {
    // TODO
    return null;
  }

  @Override
  public IVector mountDualInternalVariableVector(IVector v) throws Exception {
    return null;
  }

  @Override
  public void update() {
    // TODO
    super.update();
  }

  @Override
  public boolean isCombinable(AnalysisModel am) {
    if (am instanceof br.ufmg.dees.insane.analysismodel.Solid) {
      return true;
    }
    return false;
  }

  @Override
  public HashMap<String, Double> getDegenerationValues() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public void setDegenerationValues(String key, double d) {
    // TODO Auto-generated method stub
  }

  @Override
  public IMatrix mountA() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

}