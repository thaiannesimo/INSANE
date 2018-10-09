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
 * A class representing a shape function for the SEQ8 element. OBS. Nodes numbered differently from Q8.
 * @since August 2011
 */
public class BQ8 extends NcsQuadrilateral implements SubElementable, Serializable {

  private static final long serialVersionUID = 1L;

  private Q8 q8 = new Q8();

  @Override
  public String getType() {
    return "BQ8";
  }

  @Override
  public IVector getShapeFunction(double[] g, IMatrix cN) {

    return getShapeFunction(g, cN, new double[] { 1.0, 1.0, 1.0, 1.0 });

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

    IVector n = new IVector(8);

    n.setElement(0, (d2 - xi1) * (d4 - xi2) * (-1 - (xi1 / d1) - (xi2 / d3)) / c);
    n.setElement(1, (d1 + xi1) * (d4 - xi2) * (-1 + (xi1 / d2) - (xi2 / d3)) / c);
    n.setElement(2, (d1 + xi1) * (d3 + xi2) * (-1 + (xi1 / d2) + (xi2 / d4)) / c);
    n.setElement(3, (d2 - xi1) * (d3 + xi2) * (-1 - (xi1 / d1) + (xi2 / d4)) / c);
    n.setElement(4, (d1 + xi1) * (d4 - xi2) * (d2 - xi1) / (d1 * d2 * (d3 + d4)));
    n.setElement(5, (d1 + xi1) * (d4 - xi2) * (d3 + xi2) / (d3 * d4 * (d1 + d2)));
    n.setElement(6, (d2 - xi1) * (d3 + xi2) * (d1 + xi1) / (d1 * d2 * (d3 + d4)));
    n.setElement(7, (d2 - xi1) * (d3 + xi2) * (d4 - xi2) / (d3 * d4 * (d1 + d2)));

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

    IMatrix dl = new IMatrix(2, 8);

    // dN/dxi1
    dl.setElement(0, 0, ((d4 - xi2) * (d1 * d3 - d2 * d3 + d1 * xi2 + 2 * d3 * xi1)) / (c * d1 * d3));
    dl.setElement(0, 1, ((d4 - xi2) * (d1 * d3 - d2 * d3 - d2 * xi2 + 2 * d3 * xi1)) / (c * d2 * d3));
    dl.setElement(0, 2, ((d3 + xi2) * (d1 * d4 - d2 * d4 + d2 * xi2 + 2 * d4 * xi1)) / (c * d2 * d4));
    dl.setElement(0, 3, ((d3 + xi2) * (d1 * d4 - d2 * d4 - d1 * xi2 + 2 * d4 * xi1)) / (c * d1 * d4));
    dl.setElement(0, 4, -((d4 - xi2) * (d1 - d2 + 2 * xi1)) / (d1 * d2 * (d3 + d4)));
    dl.setElement(0, 6, -((d3 + xi2) * (d1 - d2 + 2 * xi1)) / (d1 * d2 * (d3 + d4)));
    dl.setElement(0, 5, +((d4 - xi2) * (d3 + xi2)) / ((d1 + d2) * d3 * d4));
    dl.setElement(0, 7, -((d4 - xi2) * (d3 + xi2)) / ((d1 + d2) * d3 * d4));

    // dN/dxi2
    dl.setElement(1, 0, ((d2 - xi1) * (d1 * d3 - d1 * d4 + 2 * d1 * xi2 + d3 * xi1)) / (c * d1 * d3));
    dl.setElement(1, 1, ((d1 + xi1) * (d2 * d3 - d2 * d4 + 2 * d2 * xi2 - d3 * xi1)) / (c * d2 * d3));
    dl.setElement(1, 2, ((d1 + xi1) * (d2 * d3 - d2 * d4 + 2 * d2 * xi2 + d4 * xi1)) / (c * d2 * d4));
    dl.setElement(1, 3, ((d2 - xi1) * (d1 * d3 - d1 * d4 + 2 * d1 * xi2 - d4 * xi1)) / (c * d1 * d4));
    dl.setElement(1, 4, -((d2 - xi1) * (d1 + xi1)) / (d1 * d2 * (d3 + d4)));
    dl.setElement(1, 6, +((d2 - xi1) * (d1 + xi1)) / (d1 * d2 * (d3 + d4)));
    dl.setElement(1, 5, -((d3 - d4 + 2 * xi2) * (d1 + xi1)) / ((d1 + d2) * d3 * d4));
    dl.setElement(1, 7, -((d3 - d4 + 2 * xi2) * (d2 - xi1)) / ((d1 + d2) * d3 * d4));

    return (dl);

  }

  @Override
  public IMatrix getNaturalNodalCoords() {

    IMatrix temp = q8.getNaturalNodalCoords();

    IMatrix natCoords = new IMatrix(2, 8);

    natCoords.setElement(0, 0, temp.getElement(0, 0));
    natCoords.setElement(0, 1, temp.getElement(0, 2));
    natCoords.setElement(0, 2, temp.getElement(0, 4));
    natCoords.setElement(0, 3, temp.getElement(0, 6));
    natCoords.setElement(0, 4, temp.getElement(0, 1));
    natCoords.setElement(0, 5, temp.getElement(0, 3));
    natCoords.setElement(0, 6, temp.getElement(0, 5));
    natCoords.setElement(0, 7, temp.getElement(0, 7));

    natCoords.setElement(1, 0, temp.getElement(1, 0));
    natCoords.setElement(1, 1, temp.getElement(1, 2));
    natCoords.setElement(1, 2, temp.getElement(1, 4));
    natCoords.setElement(1, 3, temp.getElement(1, 6));
    natCoords.setElement(1, 4, temp.getElement(1, 1));
    natCoords.setElement(1, 5, temp.getElement(1, 3));
    natCoords.setElement(1, 6, temp.getElement(1, 5));
    natCoords.setElement(1, 7, temp.getElement(1, 7));

    return natCoords;
  }

  @Override
  public IMatrix getNaturalNodalCoords(double[] lb) {

    double d1 = lb[0];
    double d2 = lb[1];
    double d3 = lb[2];
    double d4 = lb[3];

    IMatrix natCoords = new IMatrix(2, 8);

    // xi1
    natCoords.setElement(0, 0, -d1);
    natCoords.setElement(0, 1, +d2);
    natCoords.setElement(0, 2, +d2);
    natCoords.setElement(0, 3, -d1);
    natCoords.setElement(0, 4, 0.0);
    natCoords.setElement(0, 5, +d2);
    natCoords.setElement(0, 6, 0.0);
    natCoords.setElement(0, 7, -d1);

    // xi2
    natCoords.setElement(1, 0, -d3);
    natCoords.setElement(1, 1, -d3);
    natCoords.setElement(1, 2, +d4);
    natCoords.setElement(1, 3, +d4);
    natCoords.setElement(1, 4, -d3);
    natCoords.setElement(1, 5, 0.0);
    natCoords.setElement(1, 6, +d4);
    natCoords.setElement(1, 7, 0.0);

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

    if (n == 4) {
      ds[2] = 1f;
    }
    if (n == 5) {
      ds[1] = 1f;
    }
    if (n == 6) {
      ds[3] = 1f;
    }
    if (n == 7) {
      ds[0] = 1f;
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
    double[] n5 = natCoords.getColumn(4).toDoubleArray();
    double[] n6 = natCoords.getColumn(5).toDoubleArray();
    double[] n7 = natCoords.getColumn(6).toDoubleArray();
    double[] n8 = natCoords.getColumn(7).toDoubleArray();

    double[] cp;

    switch (n) {
      case 1:

        cp = new double[] { -d1, -d3 };

        if (d1 == 1.0 && d3 == 1.0) {

          elmsNaturalCoords.add(new double[][] { cp, cp, n2, n6 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n6, n3 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n3, n7 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n7, n4 });

        } else if (d1 != 1.0 && d3 == 1.0) {

          elmsNaturalCoords.add(new double[][] { cp, cp, n2, n6 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n6, n3 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n3, n7 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n7, n4 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n4, n8 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n8, n1 });

        } else if (d1 == 1.0 && d3 != 1.0) {

          elmsNaturalCoords.add(new double[][] { cp, cp, n1, n5 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n5, n2 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n2, n6 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n6, n3 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n3, n7 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n7, n4 });

        } else if (d1 != 1.0 && d3 != 1.0) {

          elmsNaturalCoords.add(new double[][] { cp, cp, n1, n5 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n5, n2 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n2, n6 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n6, n3 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n3, n7 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n7, n4 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n4, n8 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n8, n1 });

        }

        break;
      case 2:

        cp = new double[] { +d2, -d3 };

        if (d2 == 1.0 && d3 == 1.0) {

          elmsNaturalCoords.add(new double[][] { cp, cp, n3, n7 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n7, n4 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n4, n8 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n8, n1 });

        } else if (d2 != 1.0 && d3 == 1.0) {

          elmsNaturalCoords.add(new double[][] { cp, cp, n2, n6 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n6, n3 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n3, n7 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n7, n4 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n4, n8 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n8, n1 });

        } else if (d2 == 1.0 && d3 != 1.0) {

          elmsNaturalCoords.add(new double[][] { cp, cp, n3, n7 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n7, n4 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n4, n8 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n8, n1 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n1, n5 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n5, n2 });

        } else if (d2 != 1.0 && d3 != 1.0) {

          elmsNaturalCoords.add(new double[][] { cp, cp, n1, n5 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n5, n2 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n2, n6 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n6, n3 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n3, n7 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n7, n4 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n4, n8 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n8, n1 });

        }

        break;
      case 3:

        cp = new double[] { +d2, +d4 };

        if (d2 == 1.0 && d4 == 1.0) {

          elmsNaturalCoords.add(new double[][] { cp, cp, n4, n8 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n8, n1 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n1, n5 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n5, n2 });

        } else if (d2 != 1.0 && d4 == 1.0) {

          elmsNaturalCoords.add(new double[][] { cp, cp, n4, n8 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n8, n1 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n1, n5 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n5, n2 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n2, n6 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n6, n3 });

        } else if (d2 == 1.0 && d4 != 1.0) {

          elmsNaturalCoords.add(new double[][] { cp, cp, n3, n7 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n7, n4 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n4, n8 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n8, n1 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n1, n5 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n5, n2 });

        } else if (d2 != 1.0 && d4 != 1.0) {

          elmsNaturalCoords.add(new double[][] { cp, cp, n1, n5 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n5, n2 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n2, n6 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n6, n3 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n3, n7 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n7, n4 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n4, n8 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n8, n1 });

        }
        break;
      case 4:

        cp = new double[] { -d1, +d4 };

        if (d1 == 1.0 && d4 == 1.0) {

          elmsNaturalCoords.add(new double[][] { cp, cp, n1, n5 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n5, n2 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n2, n6 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n6, n3 });

        } else if (d1 != 1.0 && d4 == 1.0) {

          elmsNaturalCoords.add(new double[][] { cp, cp, n4, n8 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n8, n1 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n1, n5 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n5, n2 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n2, n6 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n6, n3 });

        } else if (d1 == 1.0 && d4 != 1.0) {

          elmsNaturalCoords.add(new double[][] { cp, cp, n1, n5 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n5, n2 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n2, n6 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n6, n3 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n3, n7 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n7, n4 });

        } else if (d1 != 1.0 && d4 != 1.0) {

          elmsNaturalCoords.add(new double[][] { cp, cp, n1, n5 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n5, n2 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n2, n6 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n6, n3 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n3, n7 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n7, n4 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n4, n8 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n8, n1 });

        }

        break;
      case 5:

        cp = new double[] { 0.0, -d3 };

        if (d3 == 1.0) {

          elmsNaturalCoords.add(new double[][] { cp, cp, n2, n6 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n6, n3 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n3, n7 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n7, n4 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n4, n8 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n8, n1 });

        } else if (d3 != 1.0) {

          elmsNaturalCoords.add(new double[][] { cp, cp, n1, n5 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n5, n2 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n2, n6 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n6, n3 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n3, n7 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n7, n4 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n4, n8 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n8, n1 });

        }

        break;
      case 6:

        cp = new double[] { +d2, 0.0 };

        if (d2 == 1.0) {

          elmsNaturalCoords.add(new double[][] { cp, cp, n3, n7 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n7, n4 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n4, n8 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n8, n1 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n1, n5 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n5, n2 });

        } else if (d2 != 1.0) {

          elmsNaturalCoords.add(new double[][] { cp, cp, n1, n5 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n5, n2 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n2, n6 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n6, n3 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n3, n7 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n7, n4 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n4, n8 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n8, n1 });

        }

        break;
      case 7:

        cp = new double[] { 0.0, +d4 };

        if (d4 == 1.0) {

          elmsNaturalCoords.add(new double[][] { cp, cp, n4, n8 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n8, n1 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n1, n5 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n5, n2 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n2, n6 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n6, n3 });

        } else if (d4 != 1.0) {

          elmsNaturalCoords.add(new double[][] { cp, cp, n1, n5 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n5, n2 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n2, n6 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n6, n3 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n3, n7 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n7, n4 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n4, n8 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n8, n1 });

        }

        break;
      case 8:

        cp = new double[] { -d1, 0.0 };

        if (d1 == 1.0) {

          elmsNaturalCoords.add(new double[][] { cp, cp, n1, n5 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n5, n2 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n2, n6 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n6, n3 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n3, n7 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n7, n4 });

        } else if (d1 != 1.0) {

          elmsNaturalCoords.add(new double[][] { cp, cp, n1, n5 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n5, n2 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n2, n6 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n6, n3 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n3, n7 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n7, n4 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n4, n8 });
          elmsNaturalCoords.add(new double[][] { cp, cp, n8, n1 });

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
    return q8.getIntegrationOrder();
  }

  @Override
  public int[] getDerivedIntegrationOrder() {
    return q8.getDerivedIntegrationOrder();
  }

  @Override
  public int getNumberOfNodes() {
    return q8.getNumberOfNodes();
  }

  @Override
  public int getNumberOfNaturalCoords() {
    return q8.getNumberOfNaturalCoords();
  }

  @Override
  public NaturalCoordsShape getLineShape() {
    return new BL3();
  }

  @Override
  public NaturalCoordsShape getAreaShape() {
    return new BQ8();
  }

  @Override
  public NaturalCoordsShape getVolumeShape() {
    return new BQ8();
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
  public int getMaxPolynomialOrder() {
    return 2;
  }

}