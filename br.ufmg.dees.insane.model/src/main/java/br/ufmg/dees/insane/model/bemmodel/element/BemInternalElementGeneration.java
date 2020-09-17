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

package br.ufmg.dees.insane.model.bemmodel.element;

import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.femmodel.shape.BL2;
import br.ufmg.dees.insane.model.femmodel.shape.BL3;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;

public class BemInternalElementGeneration {

  /**
   * createInternalElement.
   * @param model model
   * @param be be
   * @param length length
   * @param dir dir
   * @return ArrayList
   */
  public static ArrayList<BemElement> createInternalElement(BemModel model, BemElement be, double length, IVector[] dir) {

    final double tol = 0.01 * length;

    int nodesCount = model.getNumberOfActiveNodes() + 1;
    int elementsCount = model.getNumberOfActiveElements() + 1;

    BemElement ibe = null;

    if (be instanceof BemElement) {
      ibe = new BemElement();
    }
    if (be instanceof BemElementWithEmbeddedDiscont) {
      ibe = new BemElementWithEmbeddedDiscont();

    }

    ibe.setLabel("E" + elementsCount);
    ibe.setConstitutiveModel(model.getConstitutiveModelsList().get(0));
    ibe.setAnalysisModel(model.getGlobalAnalysisModel());
    ibe.setProblemDriver(model.getProblemDriver());
    model.add(ibe);

    dir[0].normalize();
    dir[1].normalize();

    IPoint3d p0 = new IPoint3d(be.getIncidence().get(0).getNode().getPoint().getX(), be.getIncidence().get(0).getNode().getPoint().getY());
    IPoint3d p1 = new IPoint3d(be.getIncidence().get(1).getNode().getPoint().getX(), be.getIncidence().get(1).getNode().getPoint().getY());
    IPoint3d p2 = new IPoint3d(p1.getX() + dir[1].getElement(0) * length, p1.getY() + dir[1].getElement(1) * length);
    IPoint3d p3 = new IPoint3d(p0.getX() + dir[0].getElement(0) * length, p0.getY() + dir[0].getElement(1) * length);

    BemNode n2 = model.getBemNode(p2, tol);
    if (n2 == null) {
      n2 = new BemNode(p2);
      n2.setLabel("" + nodesCount);
      n2.setInternal(true);
      model.add(n2);
      nodesCount++;
    }

    BemNode n3 = model.getBemNode(p3, tol);
    if (n3 == null) {
      n3 = new BemNode(p3);
      n3.setLabel("" + nodesCount);
      n3.setInternal(true);
      model.add(n3);
      nodesCount++;
    }

    ibe.addNode(be.getIncidence().get(0).getNode());
    ibe.addNode(be.getIncidence().get(1).getNode());
    ibe.addNode(n2);
    ibe.addNode(n3);

    if (be.getShape() instanceof BL2) {

      ibe.setShape(model.getShape("BQ4"));

    }

    if (be.getShape() instanceof BL3) {

      IPoint3d p4 = new IPoint3d(be.getIncidence().get(2).getNode().getPoint().getX(), be.getIncidence().get(2).getNode().getPoint().getY());
      IPoint3d p5 = new IPoint3d(p1.getX() + dir[1].getElement(0) * 0.5 * length, p1.getY() + dir[1].getElement(1) * 0.5 * length);
      IPoint3d p6 = new IPoint3d(p4.getX() + dir[2].getElement(0) * length, p4.getY() + dir[2].getElement(1) * length);
      IPoint3d p7 = new IPoint3d(p0.getX() + dir[0].getElement(0) * 0.5 * length, p0.getY() + dir[0].getElement(1) * 0.5 * length);

      BemNode n5 = model.getBemNode(p5, tol);
      if (n5 == null) {
        n5 = new BemNode(p5);
        n5.setLabel("" + nodesCount);
        n5.setInternal(true);
        model.add(n5);
        nodesCount++;
      }

      BemNode n6 = model.getBemNode(p6, tol);
      if (n6 == null) {
        n6 = new BemNode(p6);
        n6.setLabel("" + nodesCount);
        n6.setInternal(true);
        model.add(n6);
        nodesCount++;
      }

      BemNode n7 = model.getBemNode(p7, tol);
      if (n7 == null) {
        n7 = new BemNode(p7);
        n7.setLabel("" + nodesCount);
        n7.setInternal(true);
        model.add(n7);
      }

      ibe.addNode(n5);
      ibe.addNode(n6);
      ibe.addNode(n7);

      ibe.setShape(model.getShape("BQ8"));

    }

    ibe.init();

    ArrayList<BemElement> newElem = new ArrayList<BemElement>();
    newElem.add(ibe);
    return newElem;

  }

  /**
   * getNodeReferenceBaseElements.
   * @param model model
   * @param bn bn
   * @return ArrayList
   */
  public static ArrayList<BemElement> getNodeReferenceBaseElements(BemModel model, BemNode bn) {
    if (!bn.isInternal()) {
      return model.getNodeBoundaryElements(bn);
    }
    return null;

  }

}