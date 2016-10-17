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

package br.ufmg.dees.insane.model.mfreemodel;

import br.ufmg.dees.insane.model.mfreemodel.influencedomain.InfluenceDomain;
import br.ufmg.dees.insane.model.mfreemodel.influencedomain.Rectangle;
import br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.weightfunction.CubicSpline;
import br.ufmg.dees.insane.util.weightfunction.WeightFunction;

import junit.framework.TestCase;

import java.util.ArrayList;

/**
 * Unit test for class MfreeNode.
 * 
 * @author Ramon Silva, Roque Pitangueira
 * @since April 2008, last modified September 2009
 **/

public class NodeTest extends TestCase {
  private ArrayList<MfreeNode> nodes; // a list of nodes

  /** {@inheritDoc} */
  @Override
  protected void setUp() throws Exception {
    super.setUp();
  }

  /**
   * Unit test for class.
   **/
  public final void testNodeWeightFunction() {
    int nNodes = 0; // number of field nodes
    double x; // node x Cartesian coordinate
    double y; // node y Cartesian coordinate
    double xLength = 2.0; // length in x direction
    double yLength = 2.0; // length in y direction
    int nDivX = 4; // number of divisions in x direction
    int nDivY = 4; // number of divisions in y direction
    double xStep = xLength / nDivX; // increment in x direction
    double yStep = yLength / nDivY; // increment in y direction

    nodes = new ArrayList<MfreeNode>(); // list of nodes
    MfreeNode node; // a node
    IPoint3d coord; // node Cartesian coordinates
    InfluenceDomain id;
    WeightFunction wf = new CubicSpline();
    double dx; // aux to length of inf. dom. x-axis
    double dy; // aux to length of inf. dom. y-axis

    System.out.println("Test node with cubic spline weight function.");

    // Create the field nodes
    for (int i = 0; i <= nDivX; i++) {
      x = -1.0 + xStep * i;
      for (int j = 0; j <= nDivY; j++) {
        y = -1.0 + yStep * j;
        node = new MfreeNode();
        node.setLabel(Integer.toString(nNodes));
        nNodes++;
        // set this node coordinates
        coord = new IPoint3d();
        coord.setX(x);
        coord.setY(y);
        node.setPoint(coord);

        // compute the support domain's geometry
        if (Math.abs(x - 1.0) < Math.abs(x + 1.0)) {
          dx = Math.abs(x + 1.0);
        } else {
          dx = Math.abs(x - 1.0);
        }
        if (Math.abs(y - 1.0) < Math.abs(y + 1.0)) {
          dy = Math.abs(y + 1.0);
        } else {
          dy = Math.abs(y - 1.0);
        }
        id = new Rectangle(dx, dy);

        // set the this node's influence domain
        node.setInfluenceDomain(id);
        node.setWeightFunction(wf);

        // add this node to the list
        nodes.add(node);
      } // end j
    } // end i

    assertEquals("*** Error: number of field nodes ***", 25, nNodes);
  }
}
