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

package br.ufmg.dees.insane.model.femmodel.load;

import br.ufmg.dees.insane.analysismodel.PlaneStress;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.element.Quadrilateral;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.shape.L2;
import br.ufmg.dees.insane.model.femmodel.shape.Q4;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.loads.PointLoad;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import junit.framework.TestCase;

import java.util.ArrayList;

/**
 * A test of class LineEquivalentNodalValue.
 * 
 * @author Samuel Penna, Roque Pitangueira
 * @since October 2007, last modified October 2007
 * @see Element, ElementLoad
 */
public class LineEquivalentNodalValueTest extends TestCase {

  private ParametricElement element;
  private PlaneStress am;
  private ArrayList<StringPointValues> dl;
  private Node n1;
  private Node n2;
  private Node n3;
  private Node n4;
  private Q4 shp;
  private ArrayList<ElementNode> inc;

  private ElementLoad load;
  private PointLoad pl1;
  private PointLoad pl2;

  private EquivalentNodalValue eqNodalvalue;

  /** {@inheritDoc} */
  @Override
  protected void setUp() throws Exception {
    element = new Quadrilateral();

    am = new PlaneStress();
    dl = am.getDOFLabels(4);

    n1 = new Node(new IPoint3d(0, 0));
    n1.setLabel("1");
    n1.setNodeValues(Node.DOF_LABELS, dl.get(0));

    n2 = new Node(new IPoint3d(2, 0));
    n2.setLabel("2");
    n2.setNodeValues(Node.DOF_LABELS, dl.get(1));

    n3 = new Node(new IPoint3d(2, 2));
    n3.setLabel("3");
    n3.setNodeValues(Node.DOF_LABELS, dl.get(2));

    n4 = new Node(new IPoint3d(0, 2));
    n4.setLabel("4");
    n4.setNodeValues(Node.DOF_LABELS, dl.get(3));

    shp = new Q4();

    inc = new ArrayList<ElementNode>();
    inc.add(0, new ElementNode(n1));
    inc.add(1, new ElementNode(n2));
    inc.add(2, new ElementNode(n3));
    inc.add(3, new ElementNode(n4));

    element.addNode(n1);
    element.addNode(n2);
    element.addNode(n3);
    element.addNode(n4);
    element.setAnalysisModel(am);
    element.setShape(shp);
    element.setIncidence(inc);
    element.setDOFLabels();

    DoublePointValues l1 = new DoublePointValues();
    l1.addDoublePointValue(0, 2.0);
    l1.addDoublePointValue(1, 0.0);

    DoublePointValues l2 = new DoublePointValues();
    l2.addDoublePointValue(0, 2.0);
    l2.addDoublePointValue(1, 0.0);

    pl1 = new PointLoad();
    pl1.setCoord(2.0, 0.0, 0.0);
    pl1.setLoad(l1);

    pl2 = new PointLoad();
    pl2.setCoord(2.0, 2.0, 0.0);
    pl2.setLoad(l2);

    load = new ElementLineLoad();
    load.setShape(new L2());
    load.add(pl1);
    load.add(pl2);

    eqNodalvalue = new LineEquivalentNodalValue(element, load);
  }

  /**
   * testGetEquivalentNodalValues.
   */
  public void testGetEquivalentNodalValues() {

    IVector feq = new IVector(8);
    feq.zero();
    feq.setElement(0, 0.0);
    feq.setElement(1, 0.0);
    feq.setElement(2, 2.0);
    feq.setElement(3, 0.0);
    feq.setElement(4, 2.0);
    feq.setElement(5, 0.0);
    feq.setElement(6, 0.0);
    feq.setElement(7, 0.0);

    IVector feqcalc = eqNodalvalue.getEquivalentNodalValues();
    for (int i = 0; i < 8; i++) {
      assertEquals("error", feq.getElement(i), feqcalc.getElement(i), 0.00000001);
    }

  }
}
