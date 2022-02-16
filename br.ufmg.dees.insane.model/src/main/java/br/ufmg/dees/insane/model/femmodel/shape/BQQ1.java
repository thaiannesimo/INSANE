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
import java.util.ArrayList;
import java.util.ListIterator;

/**
 * A class representing a shape function for quadrilateral constant elements with eight geometric nodes.
 */
public class BQQ1 extends BQ8 implements SubElementable, Serializable {

  private static final long serialVersionUID = 1L;

  @Override
  public String getType() {
    return "BQQ1";
  }

  @Override
  public IVector getShapeFunction(double[] g, IMatrix cN) {

    IVector n = new IVector(1);

    n.setElement(0, 1.0);

    return (n);

  }

  @Override
  public IVector getShapeFunction(double[] g, IMatrix cN, double[] lb) {

    return getShapeFunction(g, cN);

  }

  @Override
  public ArrayList<double[][]> getSubElementsNodesNaturalCoordinatesForConstElem() {

    ArrayList<double[][]> elmsNaturalCoords = new ArrayList<double[][]>();

    IMatrix natCoords = getNaturalNodalCoords();

    double[] n1 = natCoords.getColumn(0).toDoubleArray();
    double[] n2 = natCoords.getColumn(1).toDoubleArray();
    double[] n3 = natCoords.getColumn(2).toDoubleArray();
    double[] n4 = natCoords.getColumn(3).toDoubleArray();
    double[] n5 = natCoords.getColumn(4).toDoubleArray();
    double[] n6 = natCoords.getColumn(5).toDoubleArray();
    double[] n7 = natCoords.getColumn(6).toDoubleArray();
    double[] n8 = natCoords.getColumn(7).toDoubleArray();
    
    double[] cp = { 0.0, 0.0 };

    elmsNaturalCoords.add(new double[][] { cp, cp, n1, n5 });
    elmsNaturalCoords.add(new double[][] { cp, cp, n5, n2 });
    elmsNaturalCoords.add(new double[][] { cp, cp, n2, n6 });
    elmsNaturalCoords.add(new double[][] { cp, cp, n6, n3 });
    elmsNaturalCoords.add(new double[][] { cp, cp, n3, n7 });
    elmsNaturalCoords.add(new double[][] { cp, cp, n7, n4 });
    elmsNaturalCoords.add(new double[][] { cp, cp, n4, n8 });
    elmsNaturalCoords.add(new double[][] { cp, cp, n8, n1 });
    
    return elmsNaturalCoords;

  }

  @Override
  public ArrayList<double[][]> getOuterBoundaryNodesNaturalCoordinatesForConstElem() {

    ArrayList<double[][]> oBoundary = new ArrayList<double[][]>();

    ListIterator<double[][]> elIterator = getSubElementsNodesNaturalCoordinatesForConstElem().listIterator();
    while (elIterator.hasNext()) {
      double[][] elmNaturalCoords = elIterator.next();
      oBoundary.add(new double[][] { elmNaturalCoords[2], elmNaturalCoords[3] });
    }

    return oBoundary;

  }

  @Override
  public int getNumberOfNodes() {
    return 1;
  }

}