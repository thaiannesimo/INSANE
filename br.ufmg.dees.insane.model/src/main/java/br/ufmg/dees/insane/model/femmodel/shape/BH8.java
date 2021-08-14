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
 * A class representing a shape function for the SEH8 element.
 * @since August 2012
 */
public class BH8 extends H8 implements SubElementable, Serializable {

  private static final long serialVersionUID = 1L;

  @Override
  public String getType() {
    return "BH8";
  }

  @Override
  public IMatrix getNaturalNodalCoords(double[] lb) {

    return getNaturalNodalCoords();

  }

  @Override
  public Shape getSubElementShape() {
    return new BH8();
  }

  @Override
  public double[] getNaturalCoordsArrayToMakeSubElements(int n, double[] lb) {

    double[] ds = lb.clone();

    // to do (used for discontinuous element singular integration.)

    return ds;

  }

  @Override
  public ArrayList<double[][]> getSubElementsNodesNaturalCoordinates(int n, double[] lb) {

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

    switch (n) {
      case 1:

        elmsNaturalCoords.add(new double[][] { n1, n1, n1, n1, n5, n6, n7, n8 });
        elmsNaturalCoords.add(new double[][] { n1, n1, n1, n1, n2, n3, n7, n6 });
        elmsNaturalCoords.add(new double[][] { n1, n1, n1, n1, n4, n8, n7, n3 });

        break;
      case 2:

        elmsNaturalCoords.add(new double[][] { n2, n2, n2, n2, n6, n7, n8, n5 });
        elmsNaturalCoords.add(new double[][] { n2, n2, n2, n2, n1, n5, n8, n4 });
        elmsNaturalCoords.add(new double[][] { n2, n2, n2, n2, n3, n4, n8, n7 });

        break;
      case 3:

        elmsNaturalCoords.add(new double[][] { n3, n3, n3, n3, n7, n8, n5, n6 });
        elmsNaturalCoords.add(new double[][] { n3, n3, n3, n3, n4, n1, n5, n8 });
        elmsNaturalCoords.add(new double[][] { n3, n3, n3, n3, n2, n6, n5, n1 });

        break;
      case 4:

        elmsNaturalCoords.add(new double[][] { n4, n4, n4, n4, n8, n5, n6, n7 });
        elmsNaturalCoords.add(new double[][] { n4, n4, n4, n4, n1, n2, n6, n5 });
        elmsNaturalCoords.add(new double[][] { n4, n4, n4, n4, n3, n7, n6, n2 });

        break;
      case 5:

        elmsNaturalCoords.add(new double[][] { n5, n5, n5, n5, n1, n4, n3, n2 });
        elmsNaturalCoords.add(new double[][] { n5, n5, n5, n5, n8, n7, n3, n4 });
        elmsNaturalCoords.add(new double[][] { n5, n5, n5, n5, n6, n2, n3, n7 });

        break;
      case 6:

        elmsNaturalCoords.add(new double[][] { n6, n6, n6, n6, n7, n3, n4, n8 });
        elmsNaturalCoords.add(new double[][] { n6, n6, n6, n6, n5, n8, n4, n1 });
        elmsNaturalCoords.add(new double[][] { n6, n6, n6, n6, n2, n1, n4, n3 });

        break;
      case 7:

        elmsNaturalCoords.add(new double[][] { n7, n7, n7, n7, n3, n2, n1, n4 });
        elmsNaturalCoords.add(new double[][] { n7, n7, n7, n7, n8, n4, n1, n5 });
        elmsNaturalCoords.add(new double[][] { n7, n7, n7, n7, n6, n5, n1, n2 });

        break;
      case 8:

        elmsNaturalCoords.add(new double[][] { n8, n8, n8, n8, n5, n1, n2, n6 });
        elmsNaturalCoords.add(new double[][] { n8, n8, n8, n8, n7, n6, n2, n3 });
        elmsNaturalCoords.add(new double[][] { n8, n8, n8, n8, n4, n3, n2, n1 });

        break;
      default:
        throw new UnsupportedOperationException("Operation not supported");
    }

    return elmsNaturalCoords;

  }
  
  
  @Override
  public Shape getBoundaryShape() {
    return new BQ4();
  }

  @Override
  public ArrayList<double[][]> getOuterBoundaryNodesNaturalCoordinates(int n, double[] lb) {

    ArrayList<double[][]> oBoundary = new ArrayList<double[][]>();

    ListIterator<double[][]> elIterator = getSubElementsNodesNaturalCoordinates(n, lb).listIterator();
    while (elIterator.hasNext()) {
      double[][] elmNaturalCoords = elIterator.next();
      oBoundary.add(new double[][] { elmNaturalCoords[4], elmNaturalCoords[5], elmNaturalCoords[6], elmNaturalCoords[7] });
    }

    return oBoundary;

  }

  @Override
  public ArrayList<double[][]> getSubElementsNodesNaturalCoordinatesForConstElem() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<double[][]> getOuterBoundaryNodesNaturalCoordinatesForConstElem() {
    // TODO Auto-generated method stub
    return null;
  }

}