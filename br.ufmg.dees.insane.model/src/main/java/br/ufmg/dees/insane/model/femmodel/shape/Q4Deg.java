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

package br.ufmg.dees.insane.model.femmodel.shape;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.io.Serializable;


/**
 * A class representing a shape function for the Q4 degenerated shell element.
 * @author Danilo B. Oliveira, Samuel Penna
 * @since 04/06/2021
 */
public class Q4Deg extends NcsQuadrilateral implements Colocation, Serializable {

  private static final long serialVersionUID = 1L;

  @Override
  public IVector getShapeFunction(double[] g, IMatrix cN) {
    double a = g[0];
    double b = g[1];
    double c = g[2];

    IVector n = new IVector(8);

    double n0 = ((0.25) * (1 - a) * (1 - b));
    double n1 = ((0.25) * (1 + a) * (1 - b));
    double n2 = ((0.25) * (1 + a) * (1 + b));
    double n3 = ((0.25) * (1 - a) * (1 + b));

    n.setElement(0, n0);
    n.setElement(1, n1);
    n.setElement(2, n2);
    n.setElement(3, n3);
    n.setElement(4, c * n0 / 2.0);
    n.setElement(5, c * n1 / 2.0);
    n.setElement(6, c * n2 / 2.0);
    n.setElement(7, c * n3 / 2.0);

    return (n);
  }

  @Override
  public IMatrix getDerivedShapeFunction(double[] g, IMatrix cN) {
    double a = g[0];
    double b = g[1];
    double c = g[2];
    
    IMatrix dl = new IMatrix(3, 8);

    // derivadas em relacao a xi (a = xi e b = eta e c = zeta)
    double dl0 = ((0.25) * (-1 + b));
    double dl1 = ((0.25) * (1 - b));
    double dl2 = ((0.25) * (1 + b));
    double dl3 = ((0.25) * (-1 - b));
    double dl4 = ((0.25) * (-1 + b)) * c / 2.0;
    double dl5 = ((0.25) * (1 - b)) * c / 2.0;
    double dl6 = ((0.25) * (1 + b)) * c / 2.0;
    double dl7 = ((0.25) * (-1 - b)) * c / 2.0;

    // derivadas em relacao a eta (a = xi e b = eta e c = zeta)
    double dl8 = ((0.25) * (-1 + a));
    double dl9 = ((0.25) * (-1 - a));
    double dl10 = ((0.25) * (1 + a));
    double dl11 = ((0.25) * (1 - a));
    double dl12 = ((0.25) * (-1 + a)) * c / 2.0;
    double dl13 = ((0.25) * (-1 - a)) * c / 2.0;
    double dl14 = ((0.25) * (1 + a)) * c / 2.0;
    double dl15 = ((0.25) * (1 - a)) * c / 2.0;
    
    // derivadas em relacao a zeta (a = xi e b = eta e c = zeta)
    double dl16 = ((0.25) * (1 - a) * (1 - b)) / 2.0;
    double dl17 = ((0.25) * (1 + a) * (1 - b)) / 2.0;
    double dl18 = ((0.25) * (1 + a) * (1 + b))/ 2.0;
    double dl19 = ((0.25) * (1 - a) * (1 + b)) / 2.0;
    

    // derivadas em relacao a xi na linha 0 da IMatrix
    dl.setElement(0, 0, dl0);
    dl.setElement(0, 1, dl1);
    dl.setElement(0, 2, dl2);
    dl.setElement(0, 3, dl3);
    dl.setElement(0, 4, dl4);
    dl.setElement(0, 5, dl5);
    dl.setElement(0, 6, dl6);
    dl.setElement(0, 7, dl7);

    // derivadas em relacao a eta na linha 1 da IMatrix
    dl.setElement(1, 0, dl8);
    dl.setElement(1, 1, dl9);
    dl.setElement(1, 2, dl10);
    dl.setElement(1, 3, dl11);
    dl.setElement(1, 4, dl12);
    dl.setElement(1, 5, dl13);
    dl.setElement(1, 6, dl14);
    dl.setElement(1, 7, dl15);
    
    // derivadas em relacao a zeta na linha 2 da IMatrix
    dl.setElement(2, 4, dl16);
    dl.setElement(2, 5, dl17);
    dl.setElement(2, 6, dl18);
    dl.setElement(2, 7, dl19);

    return (dl);
  }

  @Override
  public IMatrix getNaturalNodalCoords() {
    IMatrix natCoords = new IMatrix(3, 4);

    // coordenadas naturais de xi
    natCoords.setElement(0, 0, -1);
    natCoords.setElement(0, 1, 1);
    natCoords.setElement(0, 2, 1);
    natCoords.setElement(0, 3, -1);

    // coordenadas naturais de eta
    natCoords.setElement(1, 0, -1);
    natCoords.setElement(1, 1, -1);
    natCoords.setElement(1, 2, 1);
    natCoords.setElement(1, 3, 1);
    
 // coordenadas naturais de zeta
    natCoords.setElement(1, 0, 0);
    natCoords.setElement(1, 1, 0);
    natCoords.setElement(1, 2, 0);
    natCoords.setElement(1, 3, 0);

    return natCoords;
  }

  @Override
  public String getType() {
    return "Q4Deg";
  }

  @Override
  public NaturalCoordsShape getLineShape() {
    return new L2();
  }

  @Override
  public NaturalCoordsShape getAreaShape() {
    return new Q4();
  }

  @Override
  public NaturalCoordsShape getVolumeShape() {
    return this;
  }

  @Override
  public int getIntegrationOrder() {
    return 2;
  }

  @Override
  public int[] getDerivedIntegrationOrder() {
    int[] a = {2, 2, 2};
    return a;
  }

  @Override
  public int getNumberOfNodes() {
    return 4;
  }

  @Override
  public int getNumberOfNaturalCoords() {
    return 3;
  }
  
  @Override

  public IMatrix getApt(double[] g, IMatrix cN) {
    IMatrix apt = new IMatrix(3, 12);

    double e = g[0];
    double n = g[1];

    apt.setElement(0, 0, (1 - n));
    apt.setElement(0, 4, (1 + n));
    apt.setElement(1, 3, (1 + e));
    apt.setElement(1, 7, (1 - e));

    apt.scale(0.5);

    return apt;
  }

  @Override

  public IMatrix samplingPoints() {
    IMatrix sp = new IMatrix(4, 3);

    sp.setElement(0, 1, -1);
    sp.setElement(1, 0, 1);
    sp.setElement(2, 1, 1);
    sp.setElement(3, 0, -1);

    return sp;
  }

  

}