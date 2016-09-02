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

import br.ufmg.dees.insane.materialMedia.constitutivemodel.UnifiedConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.constitutivemodel.filter.ElastoPlasticConstitutiveModelFilter;
import br.ufmg.dees.insane.materialMedia.constitutivemodel.filter.IsotropicConstitutiveModelFilter;
import br.ufmg.dees.insane.materialMedia.degeneration.BEMDegenerationForCSDA;
import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.shape.BQ1;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;

/**
 * A class representing a criterion to generate internal boundary elements with
 * embedded discontnuity for non-linear analysis.
 * 
 * @since September 2015
 */
public class CellWithEmbeddedDiscontinuityGenerationCriteria {

  /**
   * Returns a List of new internal elements.
   * 
   * @param model A bemmodel.
   * @return newbes A list of new internal elements.
   */
  public static ArrayList<BemElement> check(BemModel model) {

    ArrayList<BemElement> newbes = new ArrayList<BemElement>();

    ArrayList<BemNode> eNodes = getEligibleNodesList(model);

    for (BemNode node : eNodes) {

      if (checkNode(node)) {
        ArrayList<BemElement> aiie = createNewInternalElements(model, node);
        for (BemElement be : aiie) {
          if (!newbes.contains(be)) {
            newbes.add(be);
          }
        }
      }

    }

    return newbes;

  }

  /**
   * Checks if a given node is in the non-linear regime.
   * 
   * @param node A BemNode.
   * @return a boolean.
   */
  public static boolean checkNode(BemNode node) {

    if ((node.getDgn().getRepresentation().getCm() instanceof UnifiedConstitutiveModel)
        && !(node.getDgn() instanceof BEMDegenerationForCSDA)) {

      if (((UnifiedConstitutiveModel) node.getDgn().getRepresentation().getCm())
          .getFilter() instanceof ElastoPlasticConstitutiveModelFilter) {
        if (((IVector) node.getDgn().getRepresentation()
            .getConstitutiveVariables(ElastoPlasticConstitutiveModelFilter.ALPHA))
                .getElement(0) != 0.0) {
          return true;
        }
      } else if (((UnifiedConstitutiveModel) node.getDgn().getRepresentation().getCm())
          .getFilter() instanceof IsotropicConstitutiveModelFilter) {
        if ((Double) node.getDgn().getRepresentation()
            .getConstitutiveVariables(IsotropicConstitutiveModelFilter.SDAMAGE) != 0.0) {
          return true;
        }
      }

    }

    if (node.getDgn() instanceof BEMDegenerationForCSDA) {
      return ((BEMDegenerationForCSDA) node.getDgn()).getDiscontActiveStatus();
    }

    return false;

  }

  /**
   * Returns a list of eligible nodes: nodes to be verified for generation of an
   * adjacent internal element.
   * 
   * @param model A bemmodel.
   * @return a list of eligible nodes.
   */
  public static ArrayList<BemNode> getEligibleNodesList(BemModel model) {

    ArrayList<BemNode> eNodes = new ArrayList<BemNode>();

    ArrayList<BemElement> activeElems = model.getActiveElementsList();

    for (BemElement ae : activeElems) {

      if (ae.isInternal() && ae instanceof BemElementWithEmbeddedDiscont) {
        if (((BemElementWithEmbeddedDiscont) ae).getGeomIncOfDiscontFinalEdge().size() != 0) {

          for (int i = 0; i < ((BemElementWithEmbeddedDiscont) ae).getGeomIncOfDiscontFinalEdge()
              .size(); i++) {

            BemNode n = new BemNode(((BemElementWithEmbeddedDiscont) ae)
                .getGeomIncOfDiscontFinalEdge().get(i).getNode().getPoint());

            int count = 0;
            for (BemElement be : activeElems) {
              if (be.isInternal() && be.coincidesWithAnElementBoundaryPoint(n)) {
                count++;
              }
            }

            if (count == 1) {
              if (!eNodes.contains((BemNode) ae.getIncidence().get(0).getNode())) {
                eNodes.add((BemNode) ae.getIncidence().get(0).getNode());
              }
            }

          }

        }
      }

    }

    return eNodes;

  }

  /**
   * Returns a list of new internal elements which are adjacent to an eligible
   * node.
   * 
   * @param model A bemmodel.
   * @param node The eligible node.
   * @return a list of new elements.
   */
  public static ArrayList<BemElement> createNewInternalElements(BemModel model, BemNode node) {

    ArrayList<BemElement> aiiElems = new ArrayList<BemElement>();

    ArrayList<BemElement> nie = model.getNodeInternalElements(node);
    BemElementWithEmbeddedDiscont refElem = (BemElementWithEmbeddedDiscont) nie.get(0);

    IVector refDirection = refElem.getDiscontinuityDirection();
    // refDirection.scale(1.0 / refDirection.norm());
    // refDirection.scale(refElem.getFinalDiscontinuityEdgeLength());

    IPoint3d refPoint = refElem.getFinalDiscontPoint(0.5);
    // IPoint3d refPoint =
    // refElem.getFinalDiscontPoint(refElem.getFinalDiscontPos());
    refPoint.setX(refPoint.getX() + refDirection.getElement(0));
    refPoint.setY(refPoint.getY() + refDirection.getElement(1));

    IPoint3d p1 = new IPoint3d(refPoint.getX() + 0.5 * refDirection.getElement(1),
        refPoint.getY() - 0.5 * refDirection.getElement(0));
    IPoint3d p2 = new IPoint3d(refPoint.getX() - 0.5 * refDirection.getElement(1),
        refPoint.getY() + 0.5 * refDirection.getElement(0));

    BemNode n1 = new BemNode(p1);
    BemNode n2 = new BemNode(p2);
    n1.setInternal(true);
    n1.setActive(true);
    n1.setLabel("GN" + (model.getGeometricNodesList().size() + 1));
    model.getGeometricNodesList().add(n1);
    n2.setInternal(true);
    n2.setActive(true);
    n2.setLabel("GN" + (model.getGeometricNodesList().size() + 1));
    model.getGeometricNodesList().add(n2);

    BemElementWithEmbeddedDiscont newElem = new BemElementWithEmbeddedDiscont();
    ((BemNode) refElem.getGeomIncOfDiscontFinalEdge().get(1).getNode()).setDgn(null);
    ((BemNode) refElem.getGeomIncOfDiscontFinalEdge().get(0).getNode()).setDgn(null);
    newElem.addNode(refElem.getGeomIncOfDiscontFinalEdge().get(1).getNode());
    newElem.addNode(refElem.getGeomIncOfDiscontFinalEdge().get(0).getNode());
    newElem.addNode(n1);
    newElem.addNode(n2);
    newElem.setInternal(true);
    newElem.setAnalysisModel(model.getGlobalAnalysisModel());
    newElem.setConstitutiveModel(model.getConstitutiveModelsList().get(0));
    newElem.setProblemDriver(model.getProblemDriver());
    newElem.setShape(new BQ1());
    newElem.setLabel("E" + (model.getElementsList().size() + 1));
    newElem.initDefaultLambdaValues();
    newElem.setActive(true);
    model.add(newElem);

    newElem.init(model.getGlobalAnalysisModel(), model.getMaterialsList().get(0),
        model.getConstitutiveModelsList().get(0));
    ((BemNode) newElem.getIncidence().get(0).getNode()).init(model.getGlobalAnalysisModel(),
        model.getMaterialsList().get(0), model.getConstitutiveModelsList().get(0));
    newElem.addDegeneration(((BemNode) newElem.getIncidence().get(0).getNode()).getDgn());
    model.add(newElem.getIncidence().get(0).getNode());

    for (int i = 0; i < newElem.getGeometricIncidences().size(); i++) {
      ((BemNode) newElem.getGeometricIncidences().get(i).getNode()).init(
          model.getGlobalAnalysisModel(), model.getMaterialsList().get(0),
          model.getConstitutiveModelsList().get(0));
    }

    ArrayList<ElementNode> iieInitialEdge = new ArrayList<ElementNode>();
    iieInitialEdge.add(newElem.getGeometricIncidences().get(0));
    iieInitialEdge.add(newElem.getGeometricIncidences().get(1));
    newElem.setGeomIncOfDiscontInitialEdge(iieInitialEdge);
    newElem.setInitDiscontPos(1.0 - refElem.getFinalDiscontPos());
    // newElem.setInitDiscontPos(0.5);
    aiiElems.add(newElem);

    return aiiElems;

  }

}
