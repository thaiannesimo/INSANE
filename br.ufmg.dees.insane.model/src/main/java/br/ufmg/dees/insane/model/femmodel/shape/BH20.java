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

import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.ListIterator;

/**
 * A class representing a shape function for the SEH20 element. OBS. Nodes numbered differently from H20.
 * @since April 2012
 */
public class BH20 extends NcsHexahedral implements SubElementable, Serializable {

  private static final long serialVersionUID = 1L;

  private H20 h20 = new H20();

  @Override
  public String getType() {
    return "BH20";
  }

  @Override
  public IVector getShapeFunction(double[] g, IMatrix cN) {

    IVector temp = h20.getShapeFunction(g, cN);

    IVector s = new IVector(20);

    s.setElement(0, temp.getElement(0));
    s.setElement(1, temp.getElement(2));
    s.setElement(2, temp.getElement(4));
    s.setElement(3, temp.getElement(6));
    s.setElement(4, temp.getElement(12));
    s.setElement(5, temp.getElement(14));
    s.setElement(6, temp.getElement(16));
    s.setElement(7, temp.getElement(18));
    s.setElement(8, temp.getElement(1));
    s.setElement(9, temp.getElement(3));
    s.setElement(10, temp.getElement(5));
    s.setElement(11, temp.getElement(7));
    s.setElement(12, temp.getElement(13));
    s.setElement(13, temp.getElement(15));
    s.setElement(14, temp.getElement(17));
    s.setElement(15, temp.getElement(19));
    s.setElement(16, temp.getElement(8));
    s.setElement(17, temp.getElement(9));
    s.setElement(18, temp.getElement(10));
    s.setElement(19, temp.getElement(11));

    return (s);

  }

  @Override
  public IMatrix getDerivedShapeFunction(double[] g, IMatrix cN) {

    IMatrix temp = h20.getDerivedShapeFunction(g, cN);

    IMatrix dl = new IMatrix(3, 20);

    dl.setElement(0, 0, temp.getElement(0, 0));
    dl.setElement(0, 1, temp.getElement(0, 2));
    dl.setElement(0, 2, temp.getElement(0, 4));
    dl.setElement(0, 3, temp.getElement(0, 6));
    dl.setElement(0, 4, temp.getElement(0, 12));
    dl.setElement(0, 5, temp.getElement(0, 14));
    dl.setElement(0, 6, temp.getElement(0, 16));
    dl.setElement(0, 7, temp.getElement(0, 18));
    dl.setElement(0, 8, temp.getElement(0, 1));
    dl.setElement(0, 9, temp.getElement(0, 3));
    dl.setElement(0, 10, temp.getElement(0, 5));
    dl.setElement(0, 11, temp.getElement(0, 7));
    dl.setElement(0, 12, temp.getElement(0, 13));
    dl.setElement(0, 13, temp.getElement(0, 15));
    dl.setElement(0, 14, temp.getElement(0, 17));
    dl.setElement(0, 15, temp.getElement(0, 19));
    dl.setElement(0, 16, temp.getElement(0, 8));
    dl.setElement(0, 17, temp.getElement(0, 9));
    dl.setElement(0, 18, temp.getElement(0, 10));
    dl.setElement(0, 19, temp.getElement(0, 11));

    dl.setElement(1, 0, temp.getElement(1, 0));
    dl.setElement(1, 1, temp.getElement(1, 2));
    dl.setElement(1, 2, temp.getElement(1, 4));
    dl.setElement(1, 3, temp.getElement(1, 6));
    dl.setElement(1, 4, temp.getElement(1, 12));
    dl.setElement(1, 5, temp.getElement(1, 14));
    dl.setElement(1, 6, temp.getElement(1, 16));
    dl.setElement(1, 7, temp.getElement(1, 18));
    dl.setElement(1, 8, temp.getElement(1, 1));
    dl.setElement(1, 9, temp.getElement(1, 3));
    dl.setElement(1, 10, temp.getElement(1, 5));
    dl.setElement(1, 11, temp.getElement(1, 7));
    dl.setElement(1, 12, temp.getElement(1, 13));
    dl.setElement(1, 13, temp.getElement(1, 15));
    dl.setElement(1, 14, temp.getElement(1, 17));
    dl.setElement(1, 15, temp.getElement(1, 19));
    dl.setElement(1, 16, temp.getElement(1, 8));
    dl.setElement(1, 17, temp.getElement(1, 9));
    dl.setElement(1, 18, temp.getElement(1, 10));
    dl.setElement(1, 19, temp.getElement(1, 11));

    dl.setElement(2, 0, temp.getElement(2, 0));
    dl.setElement(2, 1, temp.getElement(2, 2));
    dl.setElement(2, 2, temp.getElement(2, 4));
    dl.setElement(2, 3, temp.getElement(2, 6));
    dl.setElement(2, 4, temp.getElement(2, 12));
    dl.setElement(2, 5, temp.getElement(2, 14));
    dl.setElement(2, 6, temp.getElement(2, 16));
    dl.setElement(2, 7, temp.getElement(2, 18));
    dl.setElement(2, 8, temp.getElement(2, 1));
    dl.setElement(2, 9, temp.getElement(2, 3));
    dl.setElement(2, 10, temp.getElement(2, 5));
    dl.setElement(2, 11, temp.getElement(2, 7));
    dl.setElement(2, 12, temp.getElement(2, 13));
    dl.setElement(2, 13, temp.getElement(2, 15));
    dl.setElement(2, 14, temp.getElement(2, 17));
    dl.setElement(2, 15, temp.getElement(2, 19));
    dl.setElement(2, 16, temp.getElement(2, 8));
    dl.setElement(2, 17, temp.getElement(2, 9));
    dl.setElement(2, 18, temp.getElement(2, 10));
    dl.setElement(2, 19, temp.getElement(2, 11));

    return (dl);
  }

  @Override
  public IMatrix getNaturalNodalCoords() {

    IMatrix temp = h20.getNaturalNodalCoords();

    IMatrix natCoords = new IMatrix(3, 20);

    natCoords.setElement(0, 0, temp.getElement(0, 0));
    natCoords.setElement(0, 1, temp.getElement(0, 2));
    natCoords.setElement(0, 2, temp.getElement(0, 4));
    natCoords.setElement(0, 3, temp.getElement(0, 6));
    natCoords.setElement(0, 4, temp.getElement(0, 12));
    natCoords.setElement(0, 5, temp.getElement(0, 14));
    natCoords.setElement(0, 6, temp.getElement(0, 16));
    natCoords.setElement(0, 7, temp.getElement(0, 18));
    natCoords.setElement(0, 8, temp.getElement(0, 1));
    natCoords.setElement(0, 9, temp.getElement(0, 3));
    natCoords.setElement(0, 10, temp.getElement(0, 5));
    natCoords.setElement(0, 11, temp.getElement(0, 7));
    natCoords.setElement(0, 12, temp.getElement(0, 13));
    natCoords.setElement(0, 13, temp.getElement(0, 15));
    natCoords.setElement(0, 14, temp.getElement(0, 17));
    natCoords.setElement(0, 15, temp.getElement(0, 19));
    natCoords.setElement(0, 16, temp.getElement(0, 8));
    natCoords.setElement(0, 17, temp.getElement(0, 9));
    natCoords.setElement(0, 18, temp.getElement(0, 10));
    natCoords.setElement(0, 19, temp.getElement(0, 11));

    natCoords.setElement(1, 0, temp.getElement(1, 0));
    natCoords.setElement(1, 1, temp.getElement(1, 2));
    natCoords.setElement(1, 2, temp.getElement(1, 4));
    natCoords.setElement(1, 3, temp.getElement(1, 6));
    natCoords.setElement(1, 4, temp.getElement(1, 12));
    natCoords.setElement(1, 5, temp.getElement(1, 14));
    natCoords.setElement(1, 6, temp.getElement(1, 16));
    natCoords.setElement(1, 7, temp.getElement(1, 18));
    natCoords.setElement(1, 8, temp.getElement(1, 1));
    natCoords.setElement(1, 9, temp.getElement(1, 3));
    natCoords.setElement(1, 10, temp.getElement(1, 5));
    natCoords.setElement(1, 11, temp.getElement(1, 7));
    natCoords.setElement(1, 12, temp.getElement(1, 13));
    natCoords.setElement(1, 13, temp.getElement(1, 15));
    natCoords.setElement(1, 14, temp.getElement(1, 17));
    natCoords.setElement(1, 15, temp.getElement(1, 19));
    natCoords.setElement(1, 16, temp.getElement(1, 8));
    natCoords.setElement(1, 17, temp.getElement(1, 9));
    natCoords.setElement(1, 18, temp.getElement(1, 10));
    natCoords.setElement(1, 19, temp.getElement(1, 11));

    natCoords.setElement(2, 0, temp.getElement(2, 0));
    natCoords.setElement(2, 1, temp.getElement(2, 2));
    natCoords.setElement(2, 2, temp.getElement(2, 4));
    natCoords.setElement(2, 3, temp.getElement(2, 6));
    natCoords.setElement(2, 4, temp.getElement(2, 12));
    natCoords.setElement(2, 5, temp.getElement(2, 14));
    natCoords.setElement(2, 6, temp.getElement(2, 16));
    natCoords.setElement(2, 7, temp.getElement(2, 18));
    natCoords.setElement(2, 8, temp.getElement(2, 1));
    natCoords.setElement(2, 9, temp.getElement(2, 3));
    natCoords.setElement(2, 10, temp.getElement(2, 5));
    natCoords.setElement(2, 11, temp.getElement(2, 7));
    natCoords.setElement(2, 12, temp.getElement(2, 13));
    natCoords.setElement(2, 13, temp.getElement(2, 15));
    natCoords.setElement(2, 14, temp.getElement(2, 17));
    natCoords.setElement(2, 15, temp.getElement(2, 19));
    natCoords.setElement(2, 16, temp.getElement(2, 8));
    natCoords.setElement(2, 17, temp.getElement(2, 9));
    natCoords.setElement(2, 18, temp.getElement(2, 10));
    natCoords.setElement(2, 19, temp.getElement(2, 11));

    return (natCoords);

  }

  @Override
  public IMatrix getNaturalNodalCoords(double[] lb) {

    return getNaturalNodalCoords();

  }

  @Override
  public int getIntegrationOrder() {
    return h20.getIntegrationOrder();
  }

  @Override
  public int[] getDerivedIntegrationOrder() {
    return h20.getDerivedIntegrationOrder();
  }

  @Override
  public int getNumberOfNodes() {
    return h20.getNumberOfNodes();
  }

  @Override
  public int getNumberOfNaturalCoords() {
    return h20.getNumberOfNaturalCoords();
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
    return new BH20();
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
    double[] n9 = natCoords.getColumn(8).toDoubleArray();
    double[] n10 = natCoords.getColumn(9).toDoubleArray();
    double[] n11 = natCoords.getColumn(10).toDoubleArray();
    double[] n12 = natCoords.getColumn(11).toDoubleArray();
    double[] n13 = natCoords.getColumn(12).toDoubleArray();
    double[] n14 = natCoords.getColumn(13).toDoubleArray();
    double[] n15 = natCoords.getColumn(14).toDoubleArray();
    double[] n16 = natCoords.getColumn(15).toDoubleArray();
    double[] n17 = natCoords.getColumn(16).toDoubleArray();
    double[] n18 = natCoords.getColumn(17).toDoubleArray();
    double[] n19 = natCoords.getColumn(18).toDoubleArray();
    double[] n20 = natCoords.getColumn(19).toDoubleArray();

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
      case 9:
        elmsNaturalCoords.add(new double[][] { n9, n9, n9, n9, n5, n6, n7, n8 });
        elmsNaturalCoords.add(new double[][] { n9, n9, n9, n9, n3, n4, n8, n7 });
        elmsNaturalCoords.add(new double[][] { n9, n9, n9, n9, n2, n3, n7, n6 });
        elmsNaturalCoords.add(new double[][] { n9, n9, n9, n9, n1, n5, n8, n4 });

        break;
      case 10:
        elmsNaturalCoords.add(new double[][] { n10, n10, n10, n10, n6, n7, n8, n5 });
        elmsNaturalCoords.add(new double[][] { n10, n10, n10, n10, n4, n1, n5, n8 });
        elmsNaturalCoords.add(new double[][] { n10, n10, n10, n10, n2, n6, n5, n1 });
        elmsNaturalCoords.add(new double[][] { n10, n10, n10, n10, n3, n4, n8, n7 });

        break;
      case 11:
        elmsNaturalCoords.add(new double[][] { n11, n11, n11, n11, n7, n8, n5, n6 });
        elmsNaturalCoords.add(new double[][] { n11, n11, n11, n11, n3, n7, n6, n2 });
        elmsNaturalCoords.add(new double[][] { n11, n11, n11, n11, n1, n2, n6, n5 });
        elmsNaturalCoords.add(new double[][] { n11, n11, n11, n11, n4, n1, n5, n8 });

        break;
      case 12:
        elmsNaturalCoords.add(new double[][] { n12, n12, n12, n12, n8, n5, n6, n7 });
        elmsNaturalCoords.add(new double[][] { n12, n12, n12, n12, n4, n8, n7, n3 });
        elmsNaturalCoords.add(new double[][] { n12, n12, n12, n12, n1, n2, n6, n5 });
        elmsNaturalCoords.add(new double[][] { n12, n12, n12, n12, n2, n3, n7, n6 });

        break;
      case 13:
        elmsNaturalCoords.add(new double[][] { n13, n13, n13, n13, n8, n7, n3, n4 });
        elmsNaturalCoords.add(new double[][] { n13, n13, n13, n13, n2, n1, n4, n3 });
        elmsNaturalCoords.add(new double[][] { n13, n13, n13, n13, n6, n2, n3, n7 });
        elmsNaturalCoords.add(new double[][] { n13, n13, n13, n13, n5, n8, n4, n1 });

        break;
      case 14:
        elmsNaturalCoords.add(new double[][] { n14, n14, n14, n14, n7, n3, n4, n8 });
        elmsNaturalCoords.add(new double[][] { n14, n14, n14, n14, n5, n8, n4, n1 });
        elmsNaturalCoords.add(new double[][] { n14, n14, n14, n14, n6, n5, n1, n2 });
        elmsNaturalCoords.add(new double[][] { n14, n14, n14, n14, n3, n2, n1, n4 });

        break;
      case 15:
        elmsNaturalCoords.add(new double[][] { n15, n15, n15, n15, n6, n5, n1, n2 });
        elmsNaturalCoords.add(new double[][] { n15, n15, n15, n15, n7, n6, n2, n3 });
        elmsNaturalCoords.add(new double[][] { n15, n15, n15, n15, n4, n3, n2, n1 });
        elmsNaturalCoords.add(new double[][] { n15, n15, n15, n15, n8, n4, n1, n5 });

        break;
      case 16:
        elmsNaturalCoords.add(new double[][] { n16, n16, n16, n16, n1, n4, n3, n2 });
        elmsNaturalCoords.add(new double[][] { n16, n16, n16, n16, n5, n1, n2, n6 });
        elmsNaturalCoords.add(new double[][] { n16, n16, n16, n16, n7, n6, n2, n3 });
        elmsNaturalCoords.add(new double[][] { n16, n16, n16, n16, n8, n7, n3, n4 });

        break;
      case 17:
        elmsNaturalCoords.add(new double[][] { n17, n17, n17, n17, n6, n2, n3, n7 });
        elmsNaturalCoords.add(new double[][] { n17, n17, n17, n17, n5, n6, n7, n8 });
        elmsNaturalCoords.add(new double[][] { n17, n17, n17, n17, n4, n8, n7, n3 });
        elmsNaturalCoords.add(new double[][] { n17, n17, n17, n17, n1, n4, n3, n2 });

        break;
      case 18:
        elmsNaturalCoords.add(new double[][] { n18, n18, n18, n18, n7, n3, n4, n8 });
        elmsNaturalCoords.add(new double[][] { n18, n18, n18, n18, n6, n7, n8, n5 });
        elmsNaturalCoords.add(new double[][] { n18, n18, n18, n18, n1, n5, n8, n4 });
        elmsNaturalCoords.add(new double[][] { n18, n18, n18, n18, n2, n1, n4, n3 });

        break;
      case 19:
        elmsNaturalCoords.add(new double[][] { n19, n19, n19, n19, n8, n4, n1, n5 });
        elmsNaturalCoords.add(new double[][] { n19, n19, n19, n19, n7, n8, n5, n6 });
        elmsNaturalCoords.add(new double[][] { n19, n19, n19, n19, n2, n6, n5, n1 });
        elmsNaturalCoords.add(new double[][] { n19, n19, n19, n19, n3, n2, n1, n4 });

        break;
      case 20:
        elmsNaturalCoords.add(new double[][] { n20, n20, n20, n20, n5, n1, n2, n6 });
        elmsNaturalCoords.add(new double[][] { n20, n20, n20, n20, n8, n5, n6, n7 });
        elmsNaturalCoords.add(new double[][] { n20, n20, n20, n20, n3, n7, n6, n2 });
        elmsNaturalCoords.add(new double[][] { n20, n20, n20, n20, n4, n3, n2, n1 });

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
  protected ArrayList<ElementNode> getNodesOfA1(ArrayList<ElementNode> incidence) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  protected ArrayList<ElementNode> getNodesOfA2(ArrayList<ElementNode> incidence) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  protected ArrayList<ElementNode> getNodesOfA3(ArrayList<ElementNode> incidence) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  protected ArrayList<ElementNode> getNodesOfA4(ArrayList<ElementNode> incidence) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  protected ArrayList<ElementNode> getNodesOfA5(ArrayList<ElementNode> incidence) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  protected ArrayList<ElementNode> getNodesOfA6(ArrayList<ElementNode> incidence) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  protected ArrayList<ElementNode> getNodesOfL1(ArrayList<ElementNode> incidence) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  protected ArrayList<ElementNode> getNodesOfL2(ArrayList<ElementNode> incidence) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  protected ArrayList<ElementNode> getNodesOfL3(ArrayList<ElementNode> incidence) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  protected ArrayList<ElementNode> getNodesOfL4(ArrayList<ElementNode> incidence) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  protected ArrayList<ElementNode> getNodesOfL5(ArrayList<ElementNode> incidence) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  protected ArrayList<ElementNode> getNodesOfL6(ArrayList<ElementNode> incidence) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  protected ArrayList<ElementNode> getNodesOfL7(ArrayList<ElementNode> incidence) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  protected ArrayList<ElementNode> getNodesOfL8(ArrayList<ElementNode> incidence) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  protected ArrayList<ElementNode> getNodesOfL9(ArrayList<ElementNode> incidence) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  protected ArrayList<ElementNode> getNodesOfL10(ArrayList<ElementNode> incidence) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  protected ArrayList<ElementNode> getNodesOfL11(ArrayList<ElementNode> incidence) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  protected ArrayList<ElementNode> getNodesOfL12(ArrayList<ElementNode> incidence) {
    // TODO Auto-generated method stub
    return null;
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