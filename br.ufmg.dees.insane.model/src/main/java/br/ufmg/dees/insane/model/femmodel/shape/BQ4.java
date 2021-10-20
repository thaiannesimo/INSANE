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
 * A class representing a shape function for the SEQ4 element.
 * @since August 2012
 */
public class BQ4 extends Q4 implements SubElementable, Serializable {

  private static final long serialVersionUID = 1L;

  @Override
  public String getType() {
    return "BQ4";
  }

  @Override
  public IVector getShapeFunction(double[] g, IMatrix cN) {

//    return getShapeFunction(g, cN, new double[] { 1.0, 1.0, 1.0, 1.0 });
    double xi1 = g[0];
    double xi2 = g[1];
    IVector n = new IVector(4);
    n.setElement(0, (1.0 - xi1) * (1.0 - xi2) / 4.0);
    n.setElement(1, (1.0 + xi1) * (1.0 - xi2) / 4.0);
    n.setElement(2, (1.0 + xi1) * (1.0 + xi2) / 4.0);
    n.setElement(3, (1.0 - xi1) * (1.0 + xi2) / 4.0);
    return (n);
  }

  @Override
  public IVector getShapeFunction(double[] g, IMatrix cN, double[] lb) {

    double xi1 = g[0];
    double xi2 = g[1];

    double d1 = lb[0];
    double d2 = lb[1];
    double d3 = lb[2];
    double d4 = lb[3];

    double c = (d1 + d2) * (d3 + d4);

    IVector n = new IVector(4);

    n.setElement(0, (d2 - xi1) * (d4 - xi2) / c);
    n.setElement(1, (d1 + xi1) * (d4 - xi2) / c);
    n.setElement(2, (d1 + xi1) * (d3 + xi2) / c);
    n.setElement(3, (d2 - xi1) * (d3 + xi2) / c);
//---------------------------------------------------------apc
//    n.setElement(0, (d2 - xi1) * (d4 - xi2) / c);
//    n.setElement(1, (d1 + xi1) * (d3 - xi2) / c);
//    n.setElement(2, (d4 + xi1) * (d2 + xi2) / c);
//    n.setElement(3, (d3 - xi1) * (d1 + xi2) / c);
    
    return (n);

  }

  @Override
  public IMatrix getDerivedShapeFunction(double[] g, IMatrix cN) {

    return getDerivedShapeFunction(g, cN, new double[] { 1.0, 1.0, 1.0, 1.0 });

  }

  @Override
  public IMatrix getDerivedShapeFunction(double[] g, IMatrix cN, double[] lb) {

    double xi1 = g[0];
    double xi2 = g[1];

    double d1 = lb[0];
    double d2 = lb[1];
    double d3 = lb[2];
    double d4 = lb[3];

    double c = (d1 + d2) * (d3 + d4);

    IMatrix dl = new IMatrix(2, 4);

    // dN/dxi1
    dl.setElement(0, 0, -(d4 - xi2) / c);
    dl.setElement(0, 1, +(d4 - xi2) / c);
    dl.setElement(0, 2, +(d3 + xi2) / c);
    dl.setElement(0, 3, -(d3 + xi2) / c);
//---------------------------------------------------------apc
//    dl.setElement(0, 0, -(d3 + xi2) / c);
//    dl.setElement(0, 1, +(d3 - xi2) / c);
//    dl.setElement(0, 2, +(d2 + xi2) / c);
//    dl.setElement(0, 3, -(d1 + xi2) / c);
    
    // dN/dxi2
    dl.setElement(1, 0, -(d2 - xi1) / c);
    dl.setElement(1, 1, -(d1 + xi1) / c);
    dl.setElement(1, 2, +(d1 + xi1) / c);
    dl.setElement(1, 3, +(d2 - xi1) / c);
//---------------------------------------------------------apc
//    dl.setElement(1, 0, -(d2 - xi1) / c);
//    dl.setElement(1, 1, -(d1 + xi1) / c);
//    dl.setElement(1, 2, +(d4 + xi1) / c);
//    dl.setElement(1, 3, +(d3 - xi1) / c);

    return (dl);

  }

  @Override
  public IMatrix getNaturalNodalCoords(double[] lb) {

    double d1 = lb[0];
    double d2 = lb[1];
    double d3 = lb[2];
    double d4 = lb[3];

    IMatrix natCoords = new IMatrix(2, 4);

    // xi1
//    natCoords.setElement(0, 0, -d1);
//    natCoords.setElement(0, 1, +d2);
//    natCoords.setElement(0, 2, +d2);
//    natCoords.setElement(0, 3, -d1);
//---------------------------------------------------------apc, ok?
    natCoords.setElement(0, 0, -d1);
    natCoords.setElement(0, 1, +d2);
    natCoords.setElement(0, 2, +d3);
    natCoords.setElement(0, 3, -d4);
//---------------------------------------------------------    
    
    // xi2
//    natCoords.setElement(1, 0, -d3);
//    natCoords.setElement(1, 1, -d3);
//    natCoords.setElement(1, 2, +d4);
//    natCoords.setElement(1, 3, +d4);
//---------------------------------------------------------apc, ok?
    natCoords.setElement(1, 0, -d1);
    natCoords.setElement(1, 1, -d2);
    natCoords.setElement(1, 2, +d3);
    natCoords.setElement(1, 3, +d4);
//---------------------------------------------------------
    return natCoords;

  }

  @Override
  public Shape getSubElementShape() {
    return new BQ4();
  }

  @Override
  public double[] getNaturalCoordsArrayToMakeSubElements(int n, double[] lb) {

    double[] ds = lb.clone();

    if (n == 0) {
      ds[0] = 1f;
      ds[2] = 1f;
    }
    if (n == 1) {
      ds[1] = 1f;
      ds[2] = 1f;
    }
    if (n == 2) {
      ds[1] = 1f;
      ds[3] = 1f;
    }
    if (n == 3) {
      ds[0] = 1f;
      ds[3] = 1f;
    }

    return ds;

  }

  @Override
  public ArrayList<double[][]> getSubElementsNodesNaturalCoordinates(int n, double[] lb) {

    ArrayList<double[][]> elmsNaturalCoords = new ArrayList<double[][]>();

    double d1 = lb[0];
    double d2 = lb[1];
    double d3 = lb[2];
    double d4 = lb[3];

    IMatrix natCoords = getNaturalNodalCoords();

    double[] n1 = natCoords.getColumn(0).toDoubleArray();
    double[] n2 = natCoords.getColumn(1).toDoubleArray();
    double[] n3 = natCoords.getColumn(2).toDoubleArray();
    double[] n4 = natCoords.getColumn(3).toDoubleArray();

    double[] cp;

    switch (n) {
      case 1:

        cp = new double[] { -d1, -d3 };

        if (d1 == 1.0 && d3 == 1.0) {

          elmsNaturalCoords.add(new double[][] { cp, cp, n2, n3 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n3, n4 });

        } else if (d1 != 1.0 && d3 == 1.0) {

          elmsNaturalCoords.add(new double[][] { cp, cp, n2, n3 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n3, n4 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n4, n1 });

        } else if (d1 == 1.0 && d3 != 1.0) {

          elmsNaturalCoords.add(new double[][] { cp, cp, n1, n2 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n2, n3 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n3, n4 });

        } else if (d1 != 1.0 && d3 != 1.0) {

          elmsNaturalCoords.add(new double[][] { cp, cp, n1, n2 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n2, n3 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n3, n4 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n4, n1 });

        }

        break;
      case 2:

        cp = new double[] { +d2, -d3 };

        if (d2 == 1.0 && d3 == 1.0) {

          elmsNaturalCoords.add(new double[][] { cp, cp, n3, n4 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n4, n1 });

        } else if (d2 != 1.0 && d3 == 1.0) {

          elmsNaturalCoords.add(new double[][] { cp, cp, n2, n3 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n3, n4 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n4, n1 });

        } else if (d2 == 1.0 && d3 != 1.0) {

          elmsNaturalCoords.add(new double[][] { cp, cp, n3, n4 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n4, n1 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n1, n2 });

        } else if (d2 != 1.0 && d3 != 1.0) {

          elmsNaturalCoords.add(new double[][] { cp, cp, n1, n2 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n2, n3 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n3, n4 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n4, n1 });

        }

        break;
      case 3:

        cp = new double[] { +d2, +d4 };

        if (d2 == 1.0 && d4 == 1.0) {

          elmsNaturalCoords.add(new double[][] { cp, cp, n4, n1 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n1, n2 });

        } else if (d2 != 1.0 && d4 == 1.0) {

          elmsNaturalCoords.add(new double[][] { cp, cp, n4, n1 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n1, n2 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n2, n3 });

        } else if (d2 == 1.0 && d4 != 1.0) {

          elmsNaturalCoords.add(new double[][] { cp, cp, n3, n4 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n4, n1 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n1, n2 });

        } else if (d2 != 1.0 && d4 != 1.0) {

          elmsNaturalCoords.add(new double[][] { cp, cp, n1, n2 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n2, n3 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n3, n4 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n4, n1 });

        }

        break;
      case 4:

        cp = new double[] { -d1, +d4 };

        if (d1 == 1.0 && d4 == 1.0) {

          elmsNaturalCoords.add(new double[][] { cp, cp, n1, n2 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n2, n3 });

        } else if (d1 != 1.0 && d4 == 1.0) {

          elmsNaturalCoords.add(new double[][] { cp, cp, n4, n1 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n1, n2 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n2, n3 });

        } else if (d1 == 1.0 && d4 != 1.0) {

          elmsNaturalCoords.add(new double[][] { cp, cp, n1, n2 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n2, n3 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n3, n4 });

        } else if (d1 != 1.0 && d4 != 1.0) {

          elmsNaturalCoords.add(new double[][] { cp, cp, n1, n2 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n2, n3 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n3, n4 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n4, n1 });

        }

        break;
      default:
        throw new UnsupportedOperationException("Operation not supported");
    }

    return elmsNaturalCoords;

  }

  @Override
  public Shape getBoundaryShape() {
    return new BL2();
  }

  @Override
  public ArrayList<double[][]> getOuterBoundaryNodesNaturalCoordinates(int n, double[] lb) {

    ArrayList<double[][]> oBoundary = new ArrayList<double[][]>();

    ListIterator<double[][]> elIterator = getSubElementsNodesNaturalCoordinates(n, lb).listIterator();
    while (elIterator.hasNext()) {
      double[][] elmNaturalCoords = elIterator.next();
      oBoundary.add(new double[][] { elmNaturalCoords[2], elmNaturalCoords[3] });
    }

    return oBoundary;

  }

  @Override
  public int getIntegrationOrder() {
    return 2;
  }

  @Override
  public int[] getDerivedIntegrationOrder() {
    int[] a = { 2, 2 };
    return a;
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
  
  @Override
  public int getNumberOfNodes() {
    return 4;
  }

  
  
  
  
  
}