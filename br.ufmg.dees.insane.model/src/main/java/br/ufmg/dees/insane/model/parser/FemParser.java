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

package br.ufmg.dees.insane.model.parser;

import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.integralj.JIntegralPath;

import java.awt.Polygon;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.ListIterator;

/**
 * A class representing a fem parser for LEFM crack propagation process.
 * @author Mohammad Malekan, Samuel Penna, Felicio Barros, Roque Pitangueira
 * @since June 2016
 */
public class FemParser {

  private FemModel model;
  private ComputationalGeometry geometry;
  private JIntegralPath pathRadius;
  private Polygon outerPoly;
  private Polygon innerPoly;
  private ArrayList<ArrayList<Double>> nodesOnOuterPoly = new ArrayList<ArrayList<Double>>();

  /**
   * Returns OuterPolygon.
   * @return OuterPolygon
   */
  public Polygon getOuterPolygon() {
    double radius = pathRadius.getPathOuterRadius();
    double[] theta0 = { 45, 135, 225, 315 };

    int[] xp = new int[4];
    int[] yp = new int[4];
    for (int i = 0; i < theta0.length; i++) {
      double x = radius * Math.cos(theta0[i]);
      xp[i] = (int) x;
      double y = radius * Math.sin(theta0[i]);
      yp[i] = (int) y;
    }

    outerPoly = new Polygon(xp, yp, xp.length);

    return outerPoly;
  }

  /**
   * Returns InnerPolygon.
   * @return InnerPolygon
   */
  public Polygon getInnerPolygon() {
    double radius = pathRadius.getpPathInnerRadius();
    double[] theta0 = { 45, 135, 225, 315 };

    int[] xp = new int[4];
    int[] yp = new int[4];
    for (int i = 0; i < theta0.length; i++) {
      double x = radius * Math.cos(theta0[i]);
      xp[i] = (int) x;
      double y = radius * Math.sin(theta0[i]);
      yp[i] = (int) y;
    }

    innerPoly = new Polygon(xp, yp, xp.length);

    return innerPoly;
  }

  /**
   * Returns ElementsOverPath.
   * @return ElementsOverPath
   */
  public ArrayList<Element> getElementsOverPath() {
    ArrayList<Element> listOfElement = new ArrayList<Element>();
    ListIterator<Element> elements = this.model.getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      // Coordinates of outer polygon nodes
      double[] xpOutPoly = Arrays.stream(getOuterPolygon().xpoints).asDoubleStream().toArray();
      double[] ypOutPoly = Arrays.stream(getOuterPolygon().ypoints).asDoubleStream().toArray();
      // Coordinates of outer polygon nodes
      double[] xpInPoly = Arrays.stream(getInnerPolygon().xpoints).asDoubleStream().toArray();
      double[] ypInPoly = Arrays.stream(getInnerPolygon().ypoints).asDoubleStream().toArray();

      // Loop over element nodes
      int nodeOnOuterPolygon = 0;
      for (int i = 0; i < element.getIncidence().size(); i++) {
        // check if node is over the outer polygon
        if (geometry.pointInPolygon(xpOutPoly, ypOutPoly, element.getIncidence().get(i).getX(), element.getIncidence().get(i).getY())) {
          nodeOnOuterPolygon = i;
          if (geometry.pointInPolygon(xpInPoly, ypInPoly, element.getIncidence().get(i).getX(), element.getIncidence().get(i).getY())) {
            listOfElement.add(element);
            // Storing nodes over the outer polygon
            ArrayList<Double> node = new ArrayList<Double>();
            node.add(Double.parseDouble(element.getIncidence().get(nodeOnOuterPolygon).getLabel()));
            node.add(element.getIncidence().get(nodeOnOuterPolygon).getX());
            node.add(element.getIncidence().get(nodeOnOuterPolygon).getY());
            this.nodesOnOuterPoly.add(node);
            //
            break;
          }
        }
      }
    }
    return listOfElement;
  }

  /**
   * Returns nodesOnOuterPoly.
   * @return nodesOnOuterPoly
   */
  public ArrayList<ArrayList<Double>> getNodesOnOuterPoly() {
    return nodesOnOuterPoly;
  }

}