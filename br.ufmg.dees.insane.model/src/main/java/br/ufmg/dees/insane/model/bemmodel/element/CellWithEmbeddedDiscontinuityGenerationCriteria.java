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

import br.ufmg.dees.insane.materialmedia.constitutivemodel.UnifiedConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.ElastoPlasticConstitutiveModelFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.IsotropicConstitutiveModelFilter;
import br.ufmg.dees.insane.materialmedia.degeneration.BemDegenerationForCsda;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.DamageLawExponentialForCsda;
import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.shape.BQ1;
import br.ufmg.dees.insane.model.femmodel.shape.BQ1Other;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;


/** A class representing a criterion to generate internal boundary elements
 *  with embedded discontinuity for non-linear analysis.
 *  @since September 2015 
 */
public class CellWithEmbeddedDiscontinuityGenerationCriteria extends CellGenerationCriteria {

  private static double newElementScaleFactor = 1.0;
  
  // -------------------------------------------------------------
  private static double newElementScaleFactor01 = 1.0;
  private static double newElementScaleFactor02 = 1.0;
  // -------------------------------------------------------------

  private static boolean stopGrowingElementSize = false;
  
  // -------------------------------------------------------------
  private static boolean stopGrowingElementSize01 = false;
  private static boolean stopGrowingElementSize02 = false;
  // -------------------------------------------------------------

  /** Returns a List of new internal elements.
   * @param model A BemModel.
   * @return newbes A list of new internal elements. */
  public ArrayList<BemElement> check(BemModel model) {

    ArrayList<BemElement> newbes = new ArrayList<BemElement>();

    ArrayList<BemNode> elemNodes = getEligibleNodesList(model);

    for (BemNode node : elemNodes) {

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

  /** Checks if a given node is in the non-linear regime.
   * @param node A BemNode.
   * @return a boolean. */
  private static boolean checkNode(BemNode node) {

    if ((node.getDgn().getRepresentation().getCm() instanceof UnifiedConstitutiveModel) 
        && !(node.getDgn() instanceof BemDegenerationForCsda)) {
      
      // (* Conventional non-linear analysis:

      if (((UnifiedConstitutiveModel) node.getDgn().getRepresentation().getCm()).getFilter() 
          instanceof ElastoPlasticConstitutiveModelFilter) {
        if (((IVector) node.getDgn().getRepresentation()
            .getConstitutiveVariables(ElastoPlasticConstitutiveModelFilter.ALPHA))
            .getElement(0) != 0.0) {
          return true;
        }
      } else if (((UnifiedConstitutiveModel) node.getDgn().getRepresentation().getCm()).getFilter()
          instanceof IsotropicConstitutiveModelFilter) {
        if ((Double) node.getDgn().getRepresentation()
            .getConstitutiveVariables(IsotropicConstitutiveModelFilter.SDAMAGE) != 0.0) {
          return true;
        }
      }
      
      // *)

    }

    if (node.getDgn() instanceof BemDegenerationForCsda) { 
      
      // (* Continuum Strong Discontinuity Approach:
      
      // ---------- Cells generation interruption: needs improvement ----------

      if (node.getPoint().getY() < 5.0 || node.getPoint().getY() > 195.0) { 
        //node.getPoint().getX() < 5.0 || node.getPoint().getX() > 55.0
        //node.getPoint().getY() > 158.0
        //node.getPoint().getX() > 498.0 Painel L
        //node.getPoint().getY() < 7.0 || node.getPoint().getY() > 193.0 Bocca1990
        // node.getPoint().getY() > 195.0
        // node.getPoint().getY() > 295.0
        return false;
      }
      
      // ----------------------------------------------------------------------

      return ((BemDegenerationForCsda) node.getDgn()).getDiscontActiveStatus();
      
      // *)
      
    }

    return false;

  }

  /** Returns a list of eligible nodes: 
   * nodes to be verified for generation of an adjacent internal element.
   *  @param model A BemModel.
   *  @return a list of eligible nodes. */
  private static ArrayList<BemNode> getEligibleNodesList(BemModel model) {

    ArrayList<BemNode> elemNodes = new ArrayList<BemNode>(); 

    ArrayList<BemElement> activeElems = model.getActiveElementsList();

    for (BemElement ae : activeElems) {

      if (ae.isInternal() && ae instanceof BemElementWithEmbeddedDiscontLinearDisplacements) {
        if (((BemElementWithEmbeddedDiscontLinearDisplacements) ae).getGeomIncOfDiscontFinalEdge().size() != 0) {

          for (int i = 0; 
              i < ((BemElementWithEmbeddedDiscontLinearDisplacements) ae).getGeomIncOfDiscontFinalEdge().size(); i++) {

            BemNode node = new BemNode(((BemElementWithEmbeddedDiscontLinearDisplacements) ae)
                .getGeomIncOfDiscontFinalEdge().get(i).getNode().getPoint());

            int count = 0;
            for (BemElement be : activeElems) {
              if (be.isInternal() && be.coincidesWithAnElementBoundaryPoint(node)) {
                count++;
              }
            }

            if (count == 1) {
              if (!elemNodes.contains(ae.getIncidence().get(0).getNode())) {
                elemNodes.add((BemNode) ae.getIncidence().get(0).getNode());
              }
            }

          }

        }
      }

    }

    return elemNodes;

  }

  /** Returns a list of new internal elements which are adjacent to an eligible node.
   *  @param model A BemModel.
   *  @param node The eligible node.
   *  @return a list of new elements. */
  private static ArrayList<BemElement> createNewInternalElements(BemModel model, BemNode node) {    

    ArrayList<BemElement> nie = model.getNodeInternalElements(node);
    BemElementWithEmbeddedDiscontLinearDisplacements refElem = (BemElementWithEmbeddedDiscontLinearDisplacements) nie.get(0);

    IVector refDirection = refElem.getDiscontinuityDirection();

    // ---------- Cells growth control: needs improvement ----------
    
    // -------------------------------------------------------------
    
//    if((refElem.getIncidence().get(0).getY() > 66.5 && refElem.getIncidence().get(0).getX() > 30.0) ||
//        (refElem.getIncidence().get(0).getY() > 53.5 && refElem.getIncidence().get(0).getX() < 30.0)) {
//      
//      if (refDirection.norm() <= 0.8) { // refDirection.norm() >= 8.0 - original
//        stopGrowingElementSize01 = true;
//      }
//      if (!stopGrowingElementSize01) {
//        refDirection.scale(newElementScaleFactor01);
//        newElementScaleFactor01 = newElementScaleFactor01 * 1.000;
//      }
//      
//    } else {
//      
//      if (refDirection.norm() <= 0.8) { // refDirection.norm() >= 8.0 - original
//        stopGrowingElementSize02 = true;
//      }
//      if (!stopGrowingElementSize02) {
//        refDirection.scale(newElementScaleFactor02);
//        newElementScaleFactor02 = newElementScaleFactor02 * 1.000;
//      }
//      
//    }
    
    if(refElem.getIncidence().get(0).getX() > 400.0) {
      
      if (refDirection.norm() >= 5.0) { // refDirection.norm() >= 8.0 - original
        stopGrowingElementSize01 = true;
      }
      if (!stopGrowingElementSize01) {
        refDirection.scale(newElementScaleFactor01);
        newElementScaleFactor01 = newElementScaleFactor01 * 1.003;
      }
      
    } else {
      
      if (refDirection.norm() >= 5.0) { // refDirection.norm() >= 8.0 - original
        stopGrowingElementSize02 = true;
      }
      if (!stopGrowingElementSize02) {
        refDirection.scale(newElementScaleFactor02);
        newElementScaleFactor02 = newElementScaleFactor02 * 1.003;
      }
      
    }
    
    // -------------------------------------------------------------
    
//    if (refDirection.norm() >= 8.0) { // refDirection.norm() >= 8.0 - original
//      stopGrowingElementSize = true;
//    }
//    if (!stopGrowingElementSize) {
//      refDirection.scale(newElementScaleFactor);
//      newElementScaleFactor = newElementScaleFactor * 1.000;
//    }
    
    // -------------------------------------------------------------

    IPoint3d refPoint = refElem.getFinalDiscontPoint(refElem.getFinalDiscontPos());
    refPoint.setX(refPoint.getX() + refDirection.getElement(0));
    refPoint.setY(refPoint.getY() + refDirection.getElement(1));

    IPoint3d p1 = new IPoint3d(refPoint.getX() + 0.5 * refDirection.getElement(1),
        refPoint.getY() - 0.5 * refDirection.getElement(0));
    BemNode n1 = new BemNode(p1);
    n1.setInternal(true); 
    n1.setActive(true); 
    n1.setLabel("GN" + (model.getGeometricNodesList().size() + 1)); 
    model.getGeometricNodesList().add(n1);
    
    
    IPoint3d p2 = new IPoint3d(refPoint.getX() - 0.5 * refDirection.getElement(1),
        refPoint.getY() + 0.5 * refDirection.getElement(0));
    BemNode n2 = new BemNode(p2);    
    n2.setInternal(true); 
    n2.setActive(true); 
    n2.setLabel("GN" + (model.getGeometricNodesList().size() + 1)); 
    model.getGeometricNodesList().add(n2);

    BemElementWithEmbeddedDiscontLinearDisplacements newElem = new BemElementWithEmbeddedDiscontLinearDisplacements();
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
    newElem.setShape(new BQ1Other()); // modificado Tiago
    newElem.setLabel("E" + (model.getElementsList().size() + 1));
    newElem.initDefaultLambdaValues();
    newElem.setActive(true);
    model.add(newElem);

    //---------------------

    Material mat = Material.createInstance(model.getMaterialsList().get(0).getLabel());
    mat.setMaterialValues(model.getMaterialsList().get(0).getMaterialValues());
    double gf = ((DamageLawExponentialForCsda) model
        .getMaterialsList().get(0).getDamageLaw()).getGf(); 
    double ro = ((DamageLawExponentialForCsda) model
        .getMaterialsList().get(0).getDamageLaw()).getRo();
    double kparam = ((DamageLawExponentialForCsda) model
        .getMaterialsList().get(0).getDamageLaw()).getK();
    double beta = ((DamageLawExponentialForCsda) model
        .getMaterialsList().get(0).getDamageLaw()).getBeta();
    boolean sd = ((DamageLawExponentialForCsda) model
        .getMaterialsList().get(0).getDamageLaw()).getDirectStrongDiscontRegime();
    mat.setDamageLaw(new DamageLawExponentialForCsda(gf, ro, kparam, beta, sd));
    model.add(mat);

    //-------------------------------------------------------------------------------------------------------- Modified - Tiago 06/12/2018
    newElem.init(model.getGlobalAnalysisModel(), mat, model.getConstitutiveModelsList().get(0));
     
    for (int i = 0; i < newElem.getIncidence().size(); i++) {
    ((BemNode) newElem.getIncidence().get(i).getNode())
      .init(model.getGlobalAnalysisModel(), mat, model.getConstitutiveModelsList().get(0));
    newElem.addDegeneration(((BemNode) newElem.getIncidence().get(i).getNode()).getDgn());
    model.add(newElem.getIncidence().get(i).getNode());
    }
    //--------------------------------------------------------------------------------------------------------
    
    for (int i = 0; i < newElem.getGeometricIncidences().size(); i++) {
      ((BemNode) newElem.getGeometricIncidences().get(i).getNode())
        .init(model.getGlobalAnalysisModel(), mat, model.getConstitutiveModelsList().get(0));
    }

    ArrayList<ElementNode> iieInitialEdge = new ArrayList<ElementNode>();
    iieInitialEdge.add(newElem.getGeometricIncidences().get(0));
    iieInitialEdge.add(newElem.getGeometricIncidences().get(1));
    newElem.setGeomIncOfDiscontInitialEdge(iieInitialEdge);
    newElem.setInitDiscontPos(1.0 - refElem.getFinalDiscontPos());

    IVector prevNormal = ((BemDegenerationForCsda) ((BemNode) refElem
        .getIncidence().get(0).getNode()).getDgn()).getDiscontinuityNormalVector();
    ((BemElementWithEmbeddedDiscontLinearDisplacements) newElem).setPrevDiscontinuityNormalVector(prevNormal);
    
    ArrayList<BemElement> aiiElems = new ArrayList<BemElement>();

    aiiElems.add(newElem);

    return aiiElems;

  }

}
