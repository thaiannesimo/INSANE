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
package br.ufmg.dees.insane.model.femmodel;

import br.ufmg.dees.insane.analysismodel.ContactPointPlane;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.CohesiveCrackUnidimensionalConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfCmBrittleCrackFilter;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.Representation;
import br.ufmg.dees.insane.materialmedia.material.CohesiveMaterial;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.UnidimensionalCohesiveElement;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.shape.L2;
import br.ufmg.dees.insane.util.geometry.INaturalCoords;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.IntPointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import java.util.ArrayList;
import java.util.Iterator;

public class FemModelDiscreteCrackCohesive extends FemModel implements DiscreteCrack {

	   /**
	   * This parameter informs the limit value that informs a crack nucleation
	   */
	  private double crackLimitValue;
	  
	  /**
	   * This integer informs the crack nucleation criteria
	   * 1 - damage
	   * 2 - phase-field
	   */
	  private int nucleationCriteria;
	  
	  /**
<<<<<<< HEAD
	   * This integer informs the degradation calculus method   
	   * 1 - average
	   * 2 - maximum damage 
=======
	   * This integer informs the nucleation strategy   
	   * 1 - maximum value
	   * 2 - average 
>>>>>>> branch 'ContinuousDiscontinuous' of https://git.insane.dees.ufmg.br/insane/insane.git
	   */
	  private int nucleationStrategy;
	  
	   private double maxDamageErosion = 1.0;
	   private boolean isMaxDamageErosion = false;
	   
	   /**
	    * List of elements that at least one node has already gone through the duplication process.
	    */
	   ArrayList<Element> withDuplicateNodeElementList = new ArrayList<Element>();
	  
  private static final long serialVersionUID = 1L;

  private ArrayList<UnidimensionalCohesiveElement> elementList = new ArrayList<UnidimensionalCohesiveElement>();

  public void update() throws Exception {
    super.update();

    Iterator<Node> iterator = this.getNodesList().iterator();
    int nNewLabel = this.getNodesList().size();
    int nlabelCohesiveElm = this.getNumberOfElements();
    ArrayList<Node> newNodelsList = new ArrayList<Node>();
    ArrayList<Node> crackNodes = new ArrayList<Node>();
    boolean aux1 = false;

    // percorre a lista de nós do modelo e adiciona os nós trincados a
    // crackNodes
    while (iterator.hasNext()) {
      Node node = iterator.next();
      ArrayList<Element> nodalCloud = (ArrayList<Element>) node.getNodeValues().get(Node.CLOUD);
      boolean isCrack = false;

      for (int i = 0; i < nodalCloud.size(); i++) {
        Element e = nodalCloud.get(i);
        ArrayList<ElementNode> elmNodesList = e.getIncidence();
        for (int j = 0; j < elmNodesList.size(); j++) {
          ElementNode elmNode = elmNodesList.get(j);
          if (elmNode.getNode() == node) {
            PrescribedDegeneration dg = (PrescribedDegeneration) elmNode.getElementNodeValues().get(Node.NODAL_DEGENERATION);
            isCrack = (Boolean) dg.getRepresentation().getConstitutiveVariables().get(SlfCmBrittleCrackFilter.IS_CRACK);

            boolean isRestricted = false;
            for (int m = 0; m < node.getNumberOfDegreesOfFreedom(); m++) {
              if (node.nodeValuesContainsKey(Node.RESTRAINTS) && node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(m) == true) {
                isRestricted = true;
              }
            }

            if (isCrack && !isRestricted && nodalCloud.size() > 1 && (!node.nodeValuesContainsKey("Duplicated"))) {
              for (int k = 0; k < crackNodes.size(); k++) {
                if (crackNodes.get(k) == node) {
                  aux1 = true;
                }
              }

              if (!aux1) {
                crackNodes.add(node);
                // IVector principalD = (IVector)
                // dg.getRepresentation().getConstitutiveVariables().get("PrincipalDirection");
                // node.getNodeValues().put("PrincipalDirection", principalD);
              }
            }

            // break;
          }
        }
      }

    }

    // Percorre a lista de nós trincados (crackNodes)
    Iterator<Node> iterator2 = crackNodes.iterator();
    while (iterator2.hasNext()) {
      Node node = iterator2.next();
      ElementNode newElmnode = null;

      ArrayList<Element> cloudRedefinition = new ArrayList<Element>();
      ArrayList<Element> newCloudRedefinition = new ArrayList<Element>();
      ArrayList<Element> nodalCloud = (ArrayList<Element>) node.getNodeValues().get(Node.CLOUD);

      Iterator<Element> it = nodalCloud.iterator();
      while (it.hasNext()) {
        Element element = it.next();
        ArrayList<ElementNode> incidence = element.getIncidence();

        int index = 0;

        for (int k = 0; k < incidence.size(); k++) {
          ElementNode elmNode = incidence.get(k);
          if (elmNode.getNode() == node) {
            index = k;
            break;
          }
        }

        ElementNode aux = incidence.get(index);

        if ((!node.nodeValuesContainsKey("Duplicated"))) {
          nNewLabel += 1;
          String newlabel = String.valueOf(nNewLabel);

          newElmnode = nodalDuplication(aux, newlabel);
          newElmnode.getNode().getNodeValues().put("Duplicated", true);
          aux.getNode().getNodeValues().put("Duplicated", true);

          nlabelCohesiveElm += 1;
          String labelCohesiveElm = String.valueOf(nlabelCohesiveElm);
          insertCohesiveElm(newElmnode, aux, labelCohesiveElm);

        }

        double cx = 0.0;
        double cy = 0.0;
        double cz = 0.0;

        for (int i = 0; i < incidence.size(); i++) {
          cx = incidence.get(i).getPoint().getX() + cx;
          cy = incidence.get(i).getPoint().getY() + cy;
          cz = incidence.get(i).getPoint().getZ() + cz;
        }

        cx = cx / incidence.size();
        cy = cy / incidence.size();
        cz = cz / incidence.size();

        // IVector principalD = (IVector)
        // node.getNodeValues().get("PrincipalDirection");
        // double cx_rot = cx * principalD.getElement(1) - cy *
        // principalD.getElement(0);
        // double cy_rot = cx * principalD.getElement(0) + cy *
        // principalD.getElement(1);
        //
        // double coordX_node = node.getPoint().getX() *
        // principalD.getElement(1) + node.getPoint().getY() *
        // principalD.getElement(0);
        // double coordY_node = -node.getPoint().getX() *
        // principalD.getElement(0) + node.getPoint().getY() *
        // principalD.getElement(1);

        // if (cx_rot > coordX_node) {
        if (cx > node.getPoint().getX()) {
          element.setNewNode(newElmnode, index);
          if (!contains(newNodelsList, newElmnode)) {
            newNodelsList.add(newElmnode.getNode());
          }
          cloudRedefinition.add(element);
          // } else if (cx_rot < coordX_node) {
        } else if (cx < node.getPoint().getX()) {
          newCloudRedefinition.add(element);
        }
      }
      // fim: percorre os elementos da nuvem do nó

      // redefinição das nuvens
      ArrayList<Element> cloud = (ArrayList<Element>) node.getNodeValues().get(Node.CLOUD);
      for (int i = 0; i < cloudRedefinition.size(); i++) {
        Element aux = cloudRedefinition.get(i);
        if (cloud.contains(aux)) {
          cloud.remove(aux);
        }
      }

      if (newElmnode != null) {
        ArrayList<Element> newCloud = (ArrayList<Element>) newElmnode.getNode().getNodeValues().get(Node.CLOUD);
        for (int i = 0; i < newCloudRedefinition.size(); i++) {
          Element aux = newCloudRedefinition.get(i);
          if (newCloud.contains(aux)) {
            newCloud.remove(aux);
          }
        }
      }

    }

    // adicionando os novos nós no modelo
    for (int i = 0; i < newNodelsList.size(); i++) {
      this.getNodesList().add(newNodelsList.get(i));
    }

    updateCohesiveForces();

  }

  private boolean contains(ArrayList<Node> list, ElementNode elmNode) {
    boolean contains = false;
    for (int i = 0; i < list.size(); i++) {
      Node aux = list.get(i);
      if (aux.getLabel().equals(elmNode.getNode().getLabel())) {
        contains = true;
        break;
      }
    }
    return contains;
  }

  public ElementNode nodalDuplication(ElementNode elmNode, String newlabel) throws CloneNotSupportedException {

    double x = elmNode.getNode().getPoint().getX();
    double y = elmNode.getNode().getPoint().getY();
    double z = elmNode.getNode().getPoint().getZ();
    IPoint3d coord = new IPoint3d(x, y, z);

    // clonagem do Node
    Node newNode = new Node();
    newNode.setPoint(coord);
    newNode.setLabel(newlabel);

    if (elmNode.getNode().getAngle() != 0.0) {
      newNode.setAngle(elmNode.getAngle());
    }
    if (elmNode.getNode().getNodeValues().get(Node.PRE_STATE_VARIABLE) != null) {
      DoublePointValues aux = (DoublePointValues) elmNode.getNode().getNodeValues().get(Node.PRE_STATE_VARIABLE);
      DoublePointValues auxClone = (DoublePointValues) aux.clone();
      newNode.setNodeValues(Node.PRE_STATE_VARIABLE, auxClone);
    }
    if (elmNode.getNode().getNodeValues().get(Node.DOF_LABELS) != null) {
      StringPointValues spv = (StringPointValues) elmNode.getNode().getNodeValues().get(Node.DOF_LABELS);
      StringPointValues spvClone = (StringPointValues) spv.clone();
      newNode.setNodeValues(Node.DOF_LABELS, spvClone);
    }
    if (elmNode.getNode().getNodeValues().get(Node.COEFFICIENTS_A) != null) {
      DoublePointValues aux = (DoublePointValues) elmNode.getNode().getNodeValues().get(Node.COEFFICIENTS_A);
      DoublePointValues auxClone = (DoublePointValues) aux.clone();
      newNode.setNodeValues(Node.COEFFICIENTS_A, auxClone);
    }
    if (elmNode.getNode().getNodeValues().get(Node.COEFFICIENTS_B) != null) {
      DoublePointValues aux = (DoublePointValues) elmNode.getNode().getNodeValues().get(Node.COEFFICIENTS_B);
      DoublePointValues auxClone = (DoublePointValues) aux.clone();
      newNode.setNodeValues(Node.COEFFICIENTS_B, auxClone);
    }
    if (elmNode.getNode().getNodeValues().get(Node.COEFFICIENTS_C) != null) {
      DoublePointValues aux = (DoublePointValues) elmNode.getNode().getNodeValues().get(Node.COEFFICIENTS_C);
      DoublePointValues auxClone = (DoublePointValues) aux.clone();
      newNode.setNodeValues(Node.COEFFICIENTS_C, auxClone);
    }
    if (elmNode.getNode().getNodeValues().get(Node.DERIVED_STATE_VARIABLE) != null) {
      DoublePointValues aux = (DoublePointValues) elmNode.getNode().getNodeValues().get(Node.DERIVED_STATE_VARIABLE);
      DoublePointValues auxClone = (DoublePointValues) aux.clone();
      newNode.setNodeValues(Node.DERIVED_STATE_VARIABLE, auxClone);
    }
    if (elmNode.getNode().getNodeValues().get(Node.CLOUD) != null) {
      ArrayList<Element> newCloud = new ArrayList<Element>();
      ArrayList<Element> cloud = (ArrayList<Element>) elmNode.getNode().getNodeValues().get(Node.CLOUD);
      for (int i = 0; i < cloud.size(); i++) {
        newCloud.add(cloud.get(i));
      }
      newNode.getNodeValues().put(Node.CLOUD, newCloud);
    }
    if (elmNode.getNode().getNodeValues().get(Node.DUAL_VARIABLE) != null) {
      DoublePointValues aux = (DoublePointValues) elmNode.getNode().getNodeValues().get(Node.DUAL_VARIABLE);
      DoublePointValues auxClone = (DoublePointValues) aux.clone();
      newNode.setNodeValues(Node.DUAL_VARIABLE, auxClone);
    }
    if (elmNode.getNode().getNodeValues().get(Node.EQUATIONS) != null) {
      IntPointValues ipv = (IntPointValues) elmNode.getNode().getNodeValues().get(Node.EQUATIONS);
      IntPointValues ipvClone = (IntPointValues) ipv.clone();
      newNode.setNodeValues(Node.EQUATIONS, ipvClone);
    }
    if (elmNode.getNode().getNodeValues().get(Node.STATE_VARIABLE) != null) {
      DoublePointValues aux = (DoublePointValues) elmNode.getNode().getNodeValues().get(Node.STATE_VARIABLE);
      DoublePointValues auxClone = (DoublePointValues) aux.clone();
      newNode.setNodeValues(Node.STATE_VARIABLE, auxClone);
    }
    if (elmNode.getNode().getNodeValues().get(Node.SECOND_DERIVED_STATE_VARIABLE) != null) {
      DoublePointValues aux = (DoublePointValues) elmNode.getNode().getNodeValues().get(Node.SECOND_DERIVED_STATE_VARIABLE);
      DoublePointValues auxClone = (DoublePointValues) aux.clone();
      newNode.setNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE, auxClone);
    }
    if (elmNode.getNode().getNodeValues().get(Node.RESTRAINTS) != null) {
      BooleanPointValues bpv = (BooleanPointValues) elmNode.getNode().getNodeValues().get(Node.RESTRAINTS);
      BooleanPointValues bpvClone = (BooleanPointValues) bpv.clone();
      newNode.setNodeValues(Node.RESTRAINTS, bpvClone);
    }
    if (elmNode.getNode().getNodeValues().get(Node.UNKNOWN_DUAL_VARIABLE) != null) {
      DoublePointValues aux = (DoublePointValues) elmNode.getNode().getNodeValues().get(Node.UNKNOWN_DUAL_VARIABLE);
      DoublePointValues auxClone = (DoublePointValues) aux.clone();
      newNode.setNodeValues(Node.UNKNOWN_DUAL_VARIABLE, auxClone);
    }

    // clonagem do ElementNode
    ElementNode newElmnode = new ElementNode();
    newElmnode.setNode(newNode);
    newElmnode.setPoint(coord);
    newElmnode.setLabel(newlabel);

    if (elmNode.getAngle() != 0.0) {
      newElmnode.setAngle(elmNode.getAngle());
    }
    if (elmNode.getElementNodeValues().get(Node.PRE_STATE_VARIABLE) != null) {
      DoublePointValues aux = (DoublePointValues) elmNode.getElementNodeValues().get(Node.PRE_STATE_VARIABLE);
      DoublePointValues auxClone = (DoublePointValues) aux.clone();
      newElmnode.setElementNodeValues(Node.PRE_STATE_VARIABLE, auxClone);
    }
    if (elmNode.getElementNodeValues().get(Node.DOF_LABELS) != null) {
      StringPointValues spv = (StringPointValues) elmNode.getElementNodeValues().get(Node.DOF_LABELS);
      StringPointValues spvClone = (StringPointValues) spv.clone();
      newElmnode.setElementNodeValues(Node.DOF_LABELS, spvClone);
    }
    if (elmNode.getElementNodeValues().get(Node.COEFFICIENTS_A) != null) {
      DoublePointValues aux = (DoublePointValues) elmNode.getElementNodeValues().get(Node.COEFFICIENTS_A);
      DoublePointValues auxClone = (DoublePointValues) aux.clone();
      newElmnode.setElementNodeValues(Node.COEFFICIENTS_A, auxClone);
    }
    if (elmNode.getElementNodeValues().get(Node.COEFFICIENTS_B) != null) {
      DoublePointValues aux = (DoublePointValues) elmNode.getElementNodeValues().get(Node.COEFFICIENTS_B);
      DoublePointValues auxClone = (DoublePointValues) aux.clone();
      newElmnode.setElementNodeValues(Node.COEFFICIENTS_B, auxClone);
    }
    if (elmNode.getElementNodeValues().get(Node.COEFFICIENTS_C) != null) {
      DoublePointValues aux = (DoublePointValues) elmNode.getElementNodeValues().get(Node.COEFFICIENTS_C);
      DoublePointValues auxClone = (DoublePointValues) aux.clone();
      newElmnode.setElementNodeValues(Node.COEFFICIENTS_C, auxClone);
    }
    if (elmNode.getElementNodeValues().get(Node.DERIVED_STATE_VARIABLE) != null) {
      DoublePointValues aux = (DoublePointValues) elmNode.getElementNodeValues().get(Node.DERIVED_STATE_VARIABLE);
      DoublePointValues auxClone = (DoublePointValues) aux.clone();
      newElmnode.setElementNodeValues(Node.DERIVED_STATE_VARIABLE, auxClone);
    }
    if (elmNode.getElementNodeValues().get(Node.DUAL_VARIABLE) != null) {
      DoublePointValues aux = (DoublePointValues) elmNode.getElementNodeValues().get(Node.DUAL_VARIABLE);
      DoublePointValues auxClone = (DoublePointValues) aux.clone();
      newElmnode.setElementNodeValues(Node.DUAL_VARIABLE, auxClone);
    }
    if (elmNode.getElementNodeValues().get(Node.EQUATIONS) != null) {
      IntPointValues ipv = (IntPointValues) elmNode.getElementNodeValues().get(Node.EQUATIONS);
      IntPointValues ipvClone = (IntPointValues) ipv.clone();
      newElmnode.setElementNodeValues(Node.EQUATIONS, ipvClone);
    }
    if (elmNode.getElementNodeValues().get(Node.STATE_VARIABLE) != null) {
      DoublePointValues aux = (DoublePointValues) elmNode.getElementNodeValues().get(Node.STATE_VARIABLE);
      DoublePointValues auxClone = (DoublePointValues) aux.clone();
      newElmnode.setElementNodeValues(Node.STATE_VARIABLE, auxClone);
    }
    if (elmNode.getElementNodeValues().get(Node.SECOND_DERIVED_STATE_VARIABLE) != null) {
      DoublePointValues aux = (DoublePointValues) elmNode.getElementNodeValues().get(Node.SECOND_DERIVED_STATE_VARIABLE);
      DoublePointValues auxClone = (DoublePointValues) aux.clone();
      newElmnode.setElementNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE, auxClone);
    }
    if (elmNode.getElementNodeValues().get(Node.RESTRAINTS) != null) {
      BooleanPointValues bpv = (BooleanPointValues) elmNode.getElementNodeValues().get(Node.RESTRAINTS);
      BooleanPointValues bpvClone = (BooleanPointValues) bpv.clone();
      newElmnode.setElementNodeValues(Node.RESTRAINTS, bpvClone);
    }
    if (elmNode.getElementNodeValues().get(Node.UNKNOWN_DUAL_VARIABLE) != null) {
      DoublePointValues aux = (DoublePointValues) elmNode.getElementNodeValues().get(Node.UNKNOWN_DUAL_VARIABLE);
      DoublePointValues auxClone = (DoublePointValues) aux.clone();
      newElmnode.setElementNodeValues(Node.UNKNOWN_DUAL_VARIABLE, auxClone);
    }
    if (elmNode.getElementNodeValues().get(Node.NODAL_DEGENERATION) != null) {
      PrescribedDegeneration newNodalDgn = new PrescribedDegeneration();
      PrescribedDegeneration nodalDgn = (PrescribedDegeneration) elmNode.getElementNodeValues().get(Node.NODAL_DEGENERATION);
      newNodalDgn = (PrescribedDegeneration) nodalDgn.clone();
      newElmnode.getElementNodeValues().put(Node.NODAL_DEGENERATION, newNodalDgn);
    }

    newElmnode.setDofLables((StringPointValues) elmNode.getDofLables().clone());
    newElmnode.setGlobalDofIndexes((IntPointValues) elmNode.getGlobalDofIndexes().clone());

    return newElmnode;
  }

  public void insertCohesiveElm(ElementNode newElmNode, ElementNode elmNode, String labelCohesiveElm) throws Exception {

    UnidimensionalCohesiveElement cohesiveElm = new UnidimensionalCohesiveElement();

    // inserindo shape
    L2 shp = new L2();
    cohesiveElm.setShape(shp);

    // inserindo ProblemDriver
    cohesiveElm.setMyProblemDriver(this.getProblemDriver());

    // dúvida IntegrationPointType(0)
    cohesiveElm.setIntegrationPointType(0);

    // label
    cohesiveElm.setLabel(labelCohesiveElm);

    // ArrayList<ElementNode> incidence = new ArrayList();
    // incidence.add(elmNode);
    // incidence.add(newElmNode);
    // cohesiveElm.setIncidence(incidence);

    cohesiveElm.addNode(elmNode.getNode());
    cohesiveElm.addNode(newElmNode.getNode());

    CohesiveCrackUnidimensionalConstitutiveModel constmodel = new CohesiveCrackUnidimensionalConstitutiveModel();
    cohesiveElm.setConstitutiveModel(constmodel);

    // CohesiveLawHillerborgEs cohesiveLaw = new CohesiveLawHillerborgEs();
    // cohesiveLaw.setFt(3.5);
    // cohesiveLaw.setGf(0.07);
    // cohesiveLaw.setWe(0.0);
    // cohesiveLaw.setWc(0.1);
    // CohesiveMaterial material = new CohesiveMaterial();
    /// material.setCohesiveLawI(cohesiveLaw);
    CohesiveMaterial material = (CohesiveMaterial) this.getCohesiveMaterial();

    // degeneração
    PrescribedDegeneration dgn = new PrescribedDegeneration();
    double area = material.getMaterialValues().get(CohesiveMaterial.AF);
    dgn.setArea(area);
    dgn.setMaterial(material);

    cohesiveElm.addDegeneration(dgn);

    // Line2D aModel = new Line2D();
    ContactPointPlane aModel = new ContactPointPlane();
    cohesiveElm.setAnalysisModel(aModel);

    String aGlobalModel = this.getAnalysisModelsList().get(0).getLabel();
    cohesiveElm.setGlobalAnalysisModel(this.getAnalysisModel(aGlobalModel));
    cohesiveElm.init();

    Iterator<ElementNode> iterator = cohesiveElm.getIncidence().iterator();
    while (iterator.hasNext()) {
      ElementNode elmNode1 = iterator.next();
      IPoint3d naturalCoordsC = cohesiveElm.getNaturalCoords(elmNode1.getPoint());
      double[] coords = naturalCoordsC.getCoords();
      PrescribedDegeneration degeneration = new PrescribedDegeneration();
      Representation representation = new Representation();
      INaturalCoords nc = new INaturalCoords();
      nc.setCsi1(coords[0]);
      nc.setCsi2(coords[1]);
      representation.setNaturalcoords(nc);
      representation.setCartesianCoords(new IPoint3d(elmNode1.getPoint().getCoords()));
      representation.setAnalysisModel(cohesiveElm.getAnalysisModel());
      representation.setCm(cohesiveElm.getConstitutiveModel());
      degeneration.setRepresentation(representation);
      degeneration.setMaterial(cohesiveElm.getDegenerations().get(0).getMaterial());
      degeneration.setLabel("ND-" + elmNode1.getLabel());
      elmNode1.getElementNodeValues().put(Node.NODAL_DEGENERATION, degeneration);
    }

    this.getElementsList().add(cohesiveElm);
    elementList.add(cohesiveElm);

    // IVector f = cohesiveElm.getF();
    // f.scale(-1.0);
    //
    // // adicionando a força coesiva do nó já existente ao modelo
    // FemLoading load_1 = new FemLoading();
    // load_1.setLabel("CohesiveLoad-" + labelCohesiveElm);
    //
    // DoublePointValues dpv1 = new DoublePointValues();
    // dpv1.addPointValue(f.getElement(0));
    // dpv1.addPointValue(f.getElement(1));
    // load_1.setNodalValues(elmNode.getNode(), dpv1);
    // this.add(load_1);
    //
    // LoadCase loadCase_1 = new LoadCase();
    // loadCase_1.setLabel("CohesiveLoad-" + labelCohesiveElm);
    // loadCase_1.setIsIncremental(false);
    //
    // // adicionando a força coesiva do novo nó ao modelo
    // FemLoading load_2 = new FemLoading();
    // load_2.setLabel("CohesiveLoad_NewNode" + labelCohesiveElm);
    //
    // DoublePointValues dpv2 = new DoublePointValues();
    // dpv2.addPointValue(f.getElement(2));
    // dpv2.addPointValue(f.getElement(3));
    // load_2.setNodalValues(newElmNode.getNode(), dpv2);
    // this.add(load_2);
    //
    // LoadCase loadCase_2 = new LoadCase();
    // loadCase_2.setLabel("CohesiveLoad_NewNode" + labelCohesiveElm);
    // loadCase_2.setIsIncremental(false);
    //
    // ScalarFunction aux = this.getScalarFunctionsList().get(0);
    // loadCase_1.setScalarFunction(aux);
    // loadCase_2.setScalarFunction(aux);
    //
    // this.getLoadCombinationsList().get(0).add(loadCase_1);
    // this.getLoadCombinationsList().get(0).add(loadCase_2);
    //
    // FemLoading[] cohesiveForce = new FemLoading[2];
    // cohesiveForce[0] = load_1;
    // cohesiveForce[1] = load_2;
    // cohesiveElm.setCohesiveForce(cohesiveForce);

  }

  private Material getCohesiveMaterial() {
    CohesiveMaterial mat = null;
    for (int i = 0; i < this.getMaterialsList().size(); i++) {
      Material aux = this.getMaterialsList().get(i);
      if (aux instanceof CohesiveMaterial) {
        mat = (CohesiveMaterial) aux;
        break;
      }
    }
    return mat;
  }

  public void updateCohesiveForces() throws Exception {

    for (int i = 0; i < elementList.size(); i++) {
      UnidimensionalCohesiveElement elem = elementList.get(i);

      double[] desloc = elem.getStateVariables();

      double a = Math.abs(desloc[1] - desloc[3]);
      double b = Math.abs(desloc[0] - desloc[2]);

      double theta = Math.atan2((Math.abs(desloc[1] - desloc[3])), (Math.abs(desloc[0] - desloc[2])));
      elem.setOrientation(theta);

      IVector f = elem.getF();
      f.scale(-1.0);

      // FemLoading load_1 = elem.getCohesiveForce()[0];
      // DoublePointValues dpv1 = new DoublePointValues();
      // dpv1.addPointValue(f.getElement(0));
      // dpv1.addPointValue(f.getElement(1));
      // load_1.setNodalValues(elem.getIncidence().get(0).getNode(), dpv1);
      //
      // FemLoading load_2 = elem.getCohesiveForce()[1];
      // DoublePointValues dpv2 = new DoublePointValues();
      // dpv2.addPointValue(f.getElement(2));
      // dpv2.addPointValue(f.getElement(3));
      // load_2.setNodalValues(elem.getIncidence().get(1).getNode(), dpv2);

    }

  }

@Override
public void setMaxStrainErosion(double maxStrainErosion) {
	// TODO Auto-generated method stub
	
}

@Override
public void setErosion2(boolean isErosion2) {
	// TODO Auto-generated method stub
	
}

@Override
public void setPropagDirection(int propagDirection) {
	// TODO Auto-generated method stub
	
}

@Override
public void setNucleationNode(ArrayList<String> nucleantionNodes) {
	// TODO Auto-generated method stub
	
}

@Override
public void setSingleCrack(boolean isSingle) {
	// TODO Auto-generated method stub
	
}

@Override
public void setCohesion(Boolean cohesion) {
	// TODO Auto-generated method stub
	
}

@Override
public ArrayList<String> getNucleationNode() {
	// TODO Auto-generated method stub
	return null;
}

@Override
public int getPropagDirection() {
	// TODO Auto-generated method stub
	return 0;
}

/** This methods sets the integer that informs the nucleation criteria into the model
 * 1 - damage
 * 2 - phase-field
 * @param nucleationCriteria
 */
public void setNucleationCriteria(int nucleationCriteria) {
	this.nucleationCriteria = nucleationCriteria;
}

/** This method return the model crack nucleation criteria
 * 1 - damage
 * 2 - phase-field
 * @return nucleationCriteria
 */
public int getNucleationCriteria() {
	return this.nucleationCriteria;
}

/** This methods sets the way the degradation variable will be calculate
 * 1 - average
 * 2 - maximum value 
* @param nucleationStrategy
*/

public void setNucleationStrategy(int nucleationStrategy) {
	this.nucleationStrategy = nucleationStrategy;
}


/** This method return the degradation calculus selected
 * 1 - average
 * 2 - maximum value 
* @return nucleationStrategy
*/
public int getNucleationStrategy() {
	return this.nucleationStrategy;
}


public double getCrackLimitValue() {
	return crackLimitValue;
}

public void setCrackLimitValue(double crackLimitValue) {
	this.crackLimitValue = crackLimitValue;
}

@Override
public void setIsMaxDamageErosion(boolean isMaxDamageErosion) {
	this.isMaxDamageErosion = isMaxDamageErosion;
	
}

@Override
public boolean getIsMaxDamageErosion() {
	return this.isMaxDamageErosion;
}

@Override
public void setMaxDamageErosion(double maxDamageErosion) {
	this.maxDamageErosion = maxDamageErosion;
	
}

@Override
public double getMaxDamageErosion() {
	return this.maxDamageErosion;
}

@Override
public void setIsMaxStrainErosion(boolean isMaxStrainErosion) {
	// TODO Auto-generated method stub
	
}

@Override
public void setIsMaxPfErosion(boolean isMaxStrainErosion) {
	// TODO Auto-generated method stub
	
}

@Override
public boolean getIsMaxStrainErosion() {
	// TODO Auto-generated method stub
	return false;
}

@Override
public boolean getIsMaxPfErosion() {
	// TODO Auto-generated method stub
	return false;
}

@Override
public double getMaxStrainErosion() {
	// TODO Auto-generated method stub
	return 0;
}

@Override
public void setMaxPfErosion(double maxPfErosion) {
	// TODO Auto-generated method stub
	
}

@Override
public double getMaxPfErosion() {
	// TODO Auto-generated method stub
	return 0;
}

@Override
public ArrayList<Element> getWithDuplicateNodeElementList() {
	return this.withDuplicateNodeElementList;
}

@Override
public void setWithDuplicateNodeElementList(ArrayList<Element> withDuplicateNodeElementList) {
	this.withDuplicateNodeElementList = withDuplicateNodeElementList;
}

}
