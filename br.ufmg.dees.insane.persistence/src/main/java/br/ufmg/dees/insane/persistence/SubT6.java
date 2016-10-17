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
 * @author Lapo Gori
 * @since november 2015
 *
 */
public class SubT6 extends SubParametricTriangular {

  /**
   * @param nNodes number of nodes
   */
  public SubT6(int nNodes) {
    super(nNodes);
    // TODO Auto-generated constructor stub
  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.persistence.SubParametricElement#generatesNodes()
   */
  @Override
  public void generatesNodes() {

    /** The xi coordinates of the nodes to be added to a specific side. */
    double[] a = new double[1];

    /** The eta coordinates of the nodes to be added to a specific side. */
    double[] b = new double[1];

    // Node 1
    super.getElement().addNode(super.getNode(0));

    // Nodes 2
    a[0] = 0.5;
    b[0] = 0.0;
    setBoundaryNodes(0, 1, a, b);

    // Node 3
    super.getElement().addNode(super.getNode(1));

    // Nodes 4
    a[0] = 0.5;
    b[0] = 0.5;
    setBoundaryNodes(1, 2, a, b);

    // Node 5
    super.getElement().addNode(super.getNode(2));

    // Nodes 6
    a[0] = 0.0;
    b[0] = 0.5;
    setBoundaryNodes(2, 0, a, b);

  }

}
