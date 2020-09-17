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

package br.ufmg.dees.insane.persistence;

/**
 * A class that represents a Q16 sub-parametric element.
 * @author Lapo Gori
 * @since december 2014
 */
public class SubQ16 extends SubParametricQuadrilateral {

  /**
   * Constructor.
   * @param nNodes number of nodes
   */
  public SubQ16(int nNodes) {
    super(nNodes);
    // TODO Auto-generated constructor stub
  }

  @Override
  public void generatesNodes() {

    /** The xi coordinates of the nodes to be added to a specific side. */
    double[] a = new double[2];

    /** The eta coordinates of the nodes to be added to a specific side. */
    double[] b = new double[2];

    // Node 1
    super.getElement().addNode(super.getNode(0));

    // Nodes 2 and 3
    a[0] = -1. / 3;
    b[0] = -1;
    a[1] = 1. / 3;
    b[1] = -1;
    setBoundaryNodes(0, 1, a, b);

    // Node 4
    super.getElement().addNode(super.getNode(1));

    // Nodes 5 and 6
    a[0] = 1;
    b[0] = -1. / 3;
    a[1] = 1;
    b[1] = 1. / 3;
    setBoundaryNodes(1, 2, a, b);

    // Node 7
    super.getElement().addNode(super.getNode(2));

    // Nodes 8 and 9
    a[0] = 1. / 3;
    b[0] = 1;
    a[1] = -1. / 3;
    b[1] = 1;
    setBoundaryNodes(3, 2, a, b);

    // Node 10
    super.getElement().addNode(super.getNode(3));

    // Nodes 11 and 12
    a[0] = -1;
    b[0] = 1. / 3;
    a[1] = -1;
    b[1] = -1. / 3;
    setBoundaryNodes(0, 3, a, b);

    // Node 13
    setInternalNode("13", -1. / 3, -1. / 3);

    // Node 14
    setInternalNode("14", 1. / 3, -1. / 3);

    // Node 15
    setInternalNode("15", 1. / 3, 1. / 3);

    // Node 16
    setInternalNode("16", -1. / 3, 1. / 3);

  }
  
}