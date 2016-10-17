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

package br.ufmg.dees.insane.continuouspointmodel;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

/**
 * A class representing MicroplanePointModel to the microstretch continuum.
 * 
 * @author Jamile Fuina
 * @since 04/08/2008
 */
public class MicroplanePointMicrostretch extends MicroplanePoint {

  private static final long serialVersionUID = 1L;

  /**
   * Constructs a Microplane Point Analysis Model to the microstretch
   * continuum..
   */
  public MicroplanePointMicrostretch() {
  }

  /** {@inheritDoc} */
  @Override
  public int getNumberOfInternalVariables() {
    return 16;
  }

  /** {@inheritDoc} */
  @Override
  public int getNumberOfDualInternalVariables() {
    return 16;
  }

  /** {@inheritDoc} */
  @Override
  public String[] getInternalVariablesLabels() {
    // GAMMAv, GAMMAd1, GAMMAd2, GAMMAd3, GAMMAtskw1, GAMMAtskw2, GAMMAtskw3,
    // KAPPAn, KAPPAtsym1, KAPPAtsym2, KAPPAtsym3, KAPPAtskw1, KAPPAtskw2,
    // KAPPAtskw3, PHI, PHIgrad
    String[] dlabels = { "\u03b3v", "\u03b3d1", "\u03b3d2", "\u03b3d3", "\u03b3tskw1", "\u03b3tskw2", "\u03b3tskw3",
        "\u03ban", "\u03batsym1", "\u03batsym2", "\u03batsym3", "\u03batskw1", "\u03batskw2", "\u03batskw3",
        "\u03c6mic", "\u03c6grad" };
    return dlabels;
  }

  /** {@inheritDoc} */
  @Override
  public String[] getDualInternalVariablesLabels() {
    // SIGMAv, SIGMAd1, SIGMAd2, SIGMAd3, SIGMAtskw1, SIGMAtskw2, SIGMAtskw3,
    // MUn, MUtsym1, MUtsym2, MUtsym3, MUtskw1, MUtskw2, MUtskw3, PSI,
    // LAMBDAgrad
    String[] tlabels = { "\u03c3v", "\u03c3d1", "\u03c3d2", "\u03c3d3", "\u03c3tskw1", "\u03c3tskw2", "\u03c3tskw3",
        "\u03bcn", "\u03bctsym1", "\u03bctsym2", "\u03bctsym3", "\u03bctskw1", "\u03bctskw2", "\u03bctskw3",
        "\u03cbmic", "\u03bbmic" };
    return tlabels;
  }

  /** {@inheritDoc} */
  @Override
  public String getLabel() {
    return "MicroplanePointMicrostretch";
  }

  /**
   * Returns the tangential symmetric projection third order tensor.
   * 
   * @param normal A vector representing the normal to microplane.
   * @return The tangential symmetric projection third order tensor.
   */
  public Tensor getTanSymInternalVariableOperator(IVector normal) {
    Tensor tanSym = new Tensor(3);
    Tensor n = new Tensor(1);
    n.setElement(0, 0, normal.getElement(0));
    n.setElement(1, 0, normal.getElement(1));
    n.setElement(2, 0, normal.getElement(2));
    Tensor iSym = tanSym.symmetricIdentity();
    tanSym = tanSym.iDOTijkl(n, iSym);
    Tensor aux = (n.kroneckerProduct(n)).kroneckerProduct(n);
    tanSym.sub2(aux);
    return tanSym;
  }

  /**
   * Returns the tangential skew-symmetric projection third order tensor.
   * 
   * @param normal A vector representing the normal to microplane.
   * @return The tangential skew-symmetric projection third order tensor.
   */
  public Tensor getTanSkewSymInternalVariableOperator(IVector normal) {
    Tensor tanAntiSym = new Tensor(3);
    Tensor n = new Tensor(1);
    n.setElement(0, 0, normal.getElement(0));
    n.setElement(1, 0, normal.getElement(1));
    n.setElement(2, 0, normal.getElement(2));
    Tensor iAntiSym = tanAntiSym.antiSymmetricIdentity();
    tanAntiSym = tanAntiSym.iDOTijkl(n, iAntiSym);
    return tanAntiSym;
  }

  /**
   * Returns the normal projection second order tensor.
   * 
   * @param normal A vector representing the normal to microplane.
   * @return The normal projection second order tensor.
   */
  public Tensor getNormalInternalVariableOperator(IVector normal) {
    Tensor nn = new Tensor(2);
    Tensor n = new Tensor(1);
    n.setElement(0, 0, normal.getElement(0));
    n.setElement(1, 0, normal.getElement(1));
    n.setElement(2, 0, normal.getElement(2));
    nn = n.kroneckerProduct(n);
    return nn;
  }

  /**
   * Returns the volumetric projection tensor.
   * 
   * @return The volumetric projection tensor.
   */
  public Tensor getVolInternalVariableOperator() {
    Tensor v = new Tensor(2);
    v.setElement(0, 0, 1.0 / 3.0); // s11
    v.setElement(1, 1, 1.0 / 3.0); // s22
    v.setElement(2, 2, 1.0 / 3.0); // s33
    return v;
  }

  /**
   * Returns the deviatoric projection third order tensor.
   * 
   * @param normal A vector representing the normal to microplane.
   * @return The deviatoric projection third order tensor.
   */
  public Tensor getDevInternalVariableOperator(IVector normal) {
    Tensor dev = new Tensor(3);
    Tensor n = new Tensor(1);
    n.setElement(0, 0, normal.getElement(0));
    n.setElement(1, 0, normal.getElement(1));
    n.setElement(2, 0, normal.getElement(2));
    Tensor iDev = dev.deviatoricIdentity();
    dev = dev.iDOTijkl(n, iDev);
    return dev;
  }

  /**
   * Returns the deviatoric projection transpose third order tensor.
   * 
   * @param normal A vector representing the normal to microplane.
   * @return The deviatoric projection transpose third order tensor.
   */
  public Tensor getDevTransposeInternalVariableOperator(IVector normal) {
    Tensor devt = new Tensor(3);
    Tensor n = new Tensor(1);
    n.setElement(0, 0, normal.getElement(0));
    n.setElement(1, 0, normal.getElement(1));
    n.setElement(2, 0, normal.getElement(2));
    Tensor iDev = devt.deviatoricIdentity();
    devt = devt.ijklDOTl(iDev, n);
    return devt;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix reduceToMatrix(Tensor tensor) {
    return null;
  }

}
