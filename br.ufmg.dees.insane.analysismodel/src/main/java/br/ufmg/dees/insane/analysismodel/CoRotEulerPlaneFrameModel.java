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

package br.ufmg.dees.insane.analysismodel;

import br.ufmg.dees.insane.util.geometricproperties.GeometricProperties;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import java.io.Serializable;

/**
 * This class specifies the CoRotationalPlaneFrame AnalysisModel to Euler-Bernoulli beams.
 * 
 * @author Joao Felipe Melo and Roque Pitangueira
 * @since May 2017
 */
public class CoRotEulerPlaneFrameModel 
    extends CoRotPlaneFrameModel implements Serializable {

  private static final long serialVersionUID = 1L;

  /**
   * Constucts a  CoRotationalNonLinearEulerPlaneFrameModel analysis model.
   */
  public CoRotEulerPlaneFrameModel() {
  }
  
  @Override
  public IMatrix getGeometricOperator(IVector n1) {
    IMatrix g = new IMatrix(3, n1.getSize());
    for (int i = 0; i < (n1.getSize() / 3.0); i++) {
      g.setElement(0, 3 * i, n1.getElement(i * 3));
      g.setElement(1, 3 * i + 1, n1.getElement(i * 3));
      g.setElement(2, 3 * i + 2, n1.getElement(i * 3));
    }
    return g;
  }

  @Override
  public IMatrix getDualInternalVariablesOperator(IMatrix e) {
    IMatrix d = new IMatrix(2, 2);
    d.setElement(0, 0, e.getElement(0, 0));
    d.setElement(1, 1, e.getElement(1, 1));
    return d;
  }

  @Override
  public IVector modifyDualInternalVariablesVector(IVector s, GeometricProperties gps) {
    s.setElement(0, s.getElement(0) * gps.getArea());
    s.setElement(1, s.getElement(1) * gps.getInertiaZ());
    return s;
  }
  
  @Override
  public IMatrix modifyDualInternalVariablesOperator(IMatrix e, GeometricProperties gps) {
    e.setElement(0, 0, e.getElement(0, 0) * gps.getArea());
    e.setElement(1, 1, e.getElement(1, 1) * gps.getInertiaZ());
    return e;
  }
  
  @Override
  public IVector expandVector(IVector a) {
    return a;
  }
  
  @Override
  public double getIntegrationFactor() {
    return 1.0;
  }
}