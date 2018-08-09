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

package br.ufmg.dees.insane.predefinedmodels.meshing;

import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryEdge;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ArrayList;

/**
 * StrayNodes class.
 **/
public class StrayNodes {

  /**
   * meshGeometricElementsForInternalControlPoints.
   * @param takes A integer.
   * @param numberPerTake A integer.
   * @param model A BemModel.
   * @param internalNodesGeometricElements A ArrayList with GeometryElements.
   */
  public static void meshGeometricElementsForInternalControlPoints(int takes, int numberPerTake, BemModel model, ArrayList<GeometryEdge> internalNodesGeometricElements) {

    int nodesCount = model.getNumberOfActiveAndInactiveInternalNodes();

    for (int c = 0; c < internalNodesGeometricElements.size(); c++) {
      GeometryEdge g = internalNodesGeometricElements.get(c);

      boolean first = true;

      for (int i = takes; i > 0; i--) {
        Integer f = (int) Math.pow(numberPerTake, i);
        Integer k = 0;
        if (!first) {
          k = 2;
        }

        while (k <= numberPerTake) {

          double x = g.getXCoordAt((k.doubleValue() / f.doubleValue()));
          double y = g.getYCoordAt((k.doubleValue() / f.doubleValue()));
          BemNode n = new BemNode(new IPoint3d(x, y));
          n.setLabel("N" + g.getLabel() + nodesCount);
          n.setInternal(true);
          n.setDetached(true);
          model.add(n);
          nodesCount++;
          k++;

        }
        first = false;
      }
    }
  }

  /**
   * meshGeometricElementsForInternalControlPointsEvenly.
   * @param number A integer.
   * @param model A BemModel.
   * @param internalNodesGeometricElements A ArrayList with GeometryElements.
   */
  public static void meshGeometricElementsForInternalControlPointsEvenly(int number, BemModel model, ArrayList<GeometryEdge> internalNodesGeometricElements) {

    int nodesCount = model.getNumberOfActiveAndInactiveInternalNodes();

    for (int c = 0; c < internalNodesGeometricElements.size(); c++) {
      GeometryEdge g = internalNodesGeometricElements.get(c);

      Integer f = number;
      Integer k = 0;
      while (k <= number) {

        double x = g.getXCoordAt((k.doubleValue() / f.doubleValue()));
        double y = g.getYCoordAt((k.doubleValue() / f.doubleValue()));
        BemNode n = new BemNode(new IPoint3d(x, y));
        n.setLabel("N" + g.getLabel() + nodesCount);
        n.setInternal(true);
        n.setDetached(true);
        model.add(n);
        nodesCount++;
        k++;
      }
    }
  }

}