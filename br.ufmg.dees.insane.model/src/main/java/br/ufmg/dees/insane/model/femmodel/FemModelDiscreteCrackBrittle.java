/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * S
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

import java.util.ArrayList;
import java.util.Iterator;
import java.util.ListIterator;

import br.ufmg.dees.insane.analysismodel.ContactPointPlane;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.CohesiveCrackUnidimensionalConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfCmBrittleCrackFilter;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.Representation;
import br.ufmg.dees.insane.materialmedia.material.CohesiveMaterial;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.QuadrilateralDiscreteCrack;
import br.ufmg.dees.insane.model.femmodel.element.TriangularDiscreteCrack;
import br.ufmg.dees.insane.model.femmodel.element.UnidimensionalCohesiveElement;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.shape.L2;
import br.ufmg.dees.insane.util.geometry.INaturalCoords;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.IntPointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

public class FemModelDiscreteCrackBrittle extends FemModel {

  /**
   * 
   */
  private static final long serialVersionUID = 1L;

  private ArrayList<UnidimensionalCohesiveElement> elementList = new ArrayList<UnidimensionalCohesiveElement>();
  private ArrayList<Element> elementErosionVerificationList = new ArrayList<Element>();
  private ArrayList<String> nodalCloudUpdateList = new ArrayList<String>();

  private int nodalCont = 0;
  private int elementCont = 0;
  private ArrayList<Node> crackNodes = new ArrayList();
  private ArrayList<ElementNode> newNodes = new ArrayList();

  private ArrayList<Node> crackNodesPath = new ArrayList();

  private ArrayList<Node> newNodelsList = new ArrayList<Node>();

  private ArrayList<Node> secondDuplicationList = new ArrayList<Node>();

  private boolean singleCrack = true;

  private ElementNode maxDmgElmNode;

  private String[] nucleatioNode = { "72" };

  private boolean isMaxDamageErosion = false;
  private boolean isMaxStrainErosion = false;
  private boolean isErosion2 = false;
  private int propagDirection = 1;
  private boolean cohesion = false;
  private double maxStrainErosion = 0.0;

  private double previousDirection = 90.0;

  private ArrayList<Element> nodalCloudRedefinition = new ArrayList<Element>();
  private ArrayList<Element> nodalNewCloudRedefinition = new ArrayList<Element>();
  private IMatrix transformation;

  @Override
  public void init() {
    // super.init();

    // semelhante ao super.init() com alteração apenas na vinculação do modelo
    // com o elemento
    this.initKeys();
    ListIterator<Node> i = this.getNodesList().listIterator();
    while (i.hasNext()) {
      Node node = i.next();
      node.clearDofLables();
    }
    ListIterator<Element> j = this.getElementsList().listIterator();
    while (j.hasNext()) {
      Element elem = j.next();
      elem.setGlobalAnalysisModel(this.getGlobalAnalysisModel());
      elem.init();

      if (elem instanceof TriangularDiscreteCrack) {
        ((TriangularDiscreteCrack) elem).setModel(this);
      } else if (elem instanceof QuadrilateralDiscreteCrack) {
        ((QuadrilateralDiscreteCrack) elem).setModel(this);
      }

    }

    nodalCont = this.getNodesList().size();
    elementCont = this.getElementsList().size();
  }

  public void update() throws Exception {
    super.update();

    // if (singleCrack) {
    // // verificação com 1 frente de trinca
    // crackNodes = new ArrayList();
    // this.nucleation();
    // this.nodalDuplication(crackNodes);
    //
    // }
    // }

    if (singleCrack) {
      // verificação com 1 frente de trinca
      crackNodes = new ArrayList();
      boolean isCracked = this.nucleation();
      if (isCracked) {
        // this.nodalDuplication(crackNodes);

        nodalDuplicationA(crackNodes);
      }
    } else {
      // verificação com múltiplas frentes de trinca
      this.crackNodes = this.nodalCrackDefinition();
      this.nodalDuplication(crackNodes);
    }

    // ArrayList<Node> crackNodes2 = this.nodalCrackDefinition2(crackNodes);
    // this.nodalDuplication2(crackNodes2);

    if (isMaxDamageErosion) {
      // erosão de elementos baseado no dano máximo
      this.computeElementErosionByMaxDamage();
    }

    if (isMaxStrainErosion) {
      // erosão de elementos baseado na deformação máxima
      this.computeElementErosionByMaxStrain();
    }

    // erosão de elementos "pendurados" por um único nó
    if (isErosion2) {
      this.computeElementErosion2();
    }

    // elementErosionVerificationList = new ArrayList<Element>();

  }

  /**
   * This method check if the observed nodes is cracked and in case of crack add
   * the cracked node in the crackNodesList
   * 
   * @return
   * @throws CloneNotSupportedException
   */
  public boolean nucleation() throws CloneNotSupportedException {
    boolean isCrack = false;
    for (int k = 0; k < nucleatioNode.length; k++) {

      Node node = this.getNode(nucleatioNode[k]);

      String nucleationNodeLabel = nucleatioNode[k];
      @SuppressWarnings("unchecked")
      ArrayList<Element> nodalCloud = (ArrayList<Element>) node.getNodeValues().get(Node.CLOUD);
      for (int i = 0; i < nodalCloud.size(); i++) {
        Element e = nodalCloud.get(i);
        ElementNode elmNode = e.getNode(nucleationNodeLabel);
        if (elmNode != null) {
          PrescribedDegeneration dg = (PrescribedDegeneration) elmNode.getElementNodeValues().get(Node.NODAL_DEGENERATION);
          boolean crack = (Boolean) dg.getRepresentation().getConstitutiveVariables().get(SlfCmBrittleCrackFilter.IS_CRACK);
          if (crack) {
            if (!crackNodes.contains(node)) {
              this.crackNodes.add(node);
              // isCrack = true;
              // break;
            }
          }
        }
      }
    }

    for (int k = 0; k < secondDuplicationList.size(); k++) {
      Node node = secondDuplicationList.get(k);
      String nucleationNodeLabel = node.getLabel();
      @SuppressWarnings("unchecked")
      ArrayList<Element> nodalCloud = (ArrayList<Element>) node.getNodeValues().get(Node.CLOUD);
      for (int i = 0; i < nodalCloud.size(); i++) {
        Element e = nodalCloud.get(i);
        ElementNode elmNode = e.getNode(nucleationNodeLabel);
        if (elmNode != null) {
          PrescribedDegeneration dg = (PrescribedDegeneration) elmNode.getElementNodeValues().get(Node.NODAL_DEGENERATION);
          boolean crack = (Boolean) dg.getRepresentation().getConstitutiveVariables().get(SlfCmBrittleCrackFilter.SECOND_DUPLICATION);
          if (crack) {
            if (!crackNodes.contains(node)) {
              crackNodes.add(node);
              node.getNodeValues().put("Duplicated2", false);
            }
          }
        }
      }
    }

    if (!crackNodes.isEmpty()) {
      isCrack = true;
    }

    return isCrack;
  }

  // public void nucleation() throws CloneNotSupportedException {
  // boolean isCrack = false;
  // Iterator<Node> iterator = this.getNodesList().iterator();
  // while (iterator.hasNext()) {
  // boolean aux = false;
  // Node node = iterator.next();
  // ArrayList<Element> nodalCloud = (ArrayList<Element>)
  // node.getNodeValues().get(Node.CLOUD);
  //
  // if (nodalCloud.size() == 0) {
  // int a = 0;
  // }
  //
  // if (node.getLabel().equals(nucleatioNode)) {
  // for (int i = 0; i < nodalCloud.size(); i++) {
  // Element e = nodalCloud.get(i);
  // ArrayList<ElementNode> elmNodesList = e.getIncidence();
  // for (int j = 0; j < elmNodesList.size(); j++) {
  // ElementNode elmNode = elmNodesList.get(j);
  // String llabel = elmNode.getNode().getLabel();
  // if (elmNode.getNode().getLabel().equals(nucleatioNode)) {
  // PrescribedDegeneration dg = (PrescribedDegeneration)
  // elmNode.getElementNodeValues().get(Node.NODAL_DEGENERATION);
  // isCrack = (Boolean)
  // dg.getRepresentation().getConstitutiveVariables().get(SlfCmBrittleCrackFilter.IS_CRACK);
  // if (isCrack) {
  // IVector principalD = (IVector)
  // dg.getRepresentation().getConstitutiveVariables().get("PrincipalDirection");
  // node.getNodeValues().put("PrincipalDirection", principalD);
  // this.crackNodes.add(node);
  // }
  // aux = true;
  // break;
  // }
  // }
  // if (aux) {
  // break;
  // }
  // }
  // }
  //
  // // if (isCrack) {
  // // this.nodalDuplication(crackNodes);
  // // // procura qual será o no vigiado
  // // // propagation();
  // // break;
  // // }
  // }
  // }

  @SuppressWarnings("unchecked")
  public void nodalDuplicationA(ArrayList<Node> crackNodes) throws Exception {

    // Percorre a lista de nós trincados (crackNodes)
    Iterator<Node> iterator = crackNodes.iterator();

    int aux_cont = 0;
    while (iterator.hasNext()) {

      Node node = iterator.next();
      ArrayList<Element> nodalCloud = (ArrayList<Element>) node.getNodeValues().get(Node.CLOUD);
      ElementNode newElmNode = null;
      // buscando na nuvem do nó o ElementNode que será duplicado
      Iterator<Element> it = nodalCloud.iterator();
      while (it.hasNext()) {
        Element element = it.next();
        ElementNode originalElmNode = element.getNode(node.getLabel());

        // Duplicando o nó
        if (originalElmNode != null && originalElmNode.getNode().getLabel().equals(node.getLabel())) {
          if (!node.nodeValuesContainsKey("Duplicated") || !(boolean) node.getNodeValues().get("Duplicated")) {
            nodalCont += 1;
            String newlabel = String.valueOf(nodalCont);
            newElmNode = nodalCopy(originalElmNode, newlabel);
            addNewNodeInModel(newElmNode.getNode());

            newElmNode.getNode().getNodeValues().put("Duplicated", true);
            originalElmNode.getNode().getNodeValues().put("Duplicated", true);

            if (!secondDuplicationList.contains(newElmNode.getNode())) {
              secondDuplicationList.add(newElmNode.getNode());
              secondDuplicationList.add(originalElmNode.getNode());
            }

            // Inserindo elementos coesivos
            if (cohesion) {
              elementCont += 1;
              int nlabelCohesiveElm = elementCont;
              String labelCohesiveElm = String.valueOf(nlabelCohesiveElm);
              insertCohesiveElm(newElmNode, originalElmNode, labelCohesiveElm);
            }
            // System.out.println("Duplicando o nó: " + aux.getNode().getLabel()
            // + " Novo nó: " + newElmnode.getNode().getLabel());
            crackNodesPath.add(originalElmNode.getNode());
            crackNodesPath.add(newElmNode.getNode());
          } else if (node.nodeValuesContainsKey("Duplicated2") && !(boolean) node.getNodeValues().get("Duplicated2")) {
            nodalCont += 1;
            String newlabel = String.valueOf(nodalCont);
            newElmNode = nodalCopy(originalElmNode, newlabel);
            addNewNodeInModel(newElmNode.getNode());

            newElmNode.getNode().getNodeValues().put("Duplicated", true);
            originalElmNode.getNode().getNodeValues().put("Duplicated", true);
          }
        }
        if (newElmNode != null) {
          if (!node.nodeValuesContainsKey("Duplicated2")) {
            incidenceRedefinition(element, newElmNode, originalElmNode);
          } else {
            incidenceRedefinition2(element, newElmNode, originalElmNode);
          }
          // elmcloudredef.add(element);
          // cloudRedefinition(newElmNode, element);
        }

        if (newElmNode != null && !originalElmNode.getNodeValues().containsKey("Duplicated2")) {
          nextNodeDuplicate(newElmNode, originalElmNode);
        }

        // adicionando o elemento para a lista de verificação da erosão
        if (!elementErosionVerificationList.contains(element)) {
          elementErosionVerificationList.add(element);
        }

      }

      // redefinição das nuvens
      cloudRedefinition(nodalCloudRedefinition, node);
      cloudRedefinition(nodalNewCloudRedefinition, newElmNode.getNode());

      nodalCloudRedefinition = new ArrayList<Element>();
      nodalNewCloudRedefinition = new ArrayList<Element>();

      aux_cont += 1;

    }
    // nodesListRedefinition();
  }

  private void incidenceRedefinition(Element element, ElementNode newElmNode, ElementNode originalElmNode) {
    ArrayList<ElementNode> incidence = element.getIncidence();

    // Redefinindo a incidencia apos a duplicação

    // calculando as coordenadas do baricentro do elemento
    ///////////////////////////////////////////////////////////////////////////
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
    IVector centroidCoords = new IVector(3);
    centroidCoords.setElement(0, cx);
    centroidCoords.setElement(1, cy);
    centroidCoords.setElement(2, cz);
    ///////////////////////////////////////////////////////////////////////////

    // definindo a matriz de transformação
    IMatrix rotationMatrix = null;
    ArrayList<Element> nodalCloud = (ArrayList<Element>) originalElmNode.getNode().getNodeValues().get(Node.CLOUD);
    // direção de propagação segundo a matriz de transformação (modelo
    // constitutivo)
    if (propagDirection == 1) {
      rotationMatrix = getPropagationDirectionByTransformationMatrix(nodalCloud, originalElmNode);
    }
    // direção de propagação do dano com base no nó vizinho de maior dano
    else if (propagDirection == 2) {
      rotationMatrix = getPropagationDirectionByMaxDamage(nodalCloud, originalElmNode);
    }
    // direção de propagação do dano com base no nó vizinho de maior tensão
    // principal
    else if (propagDirection == 3) {
      rotationMatrix = getPropagationDirectionByMaxStress(nodalCloud, originalElmNode);
    }
    // direção de propagação do dano com base na direção principal
    else if (propagDirection == 4) {
      rotationMatrix = getPropagationDirectionByPrincipalDirection(nodalCloud, originalElmNode);
    }
    transformation = rotationMatrix;

    IVector centroidCoordsRot = getRotatedCoordinates(newElmNode.getNode().getPoint().toVector(), centroidCoords, rotationMatrix);
    IVector nodeCoordsRot = getRotatedCoordinates(newElmNode.getNode().getPoint().toVector(), newElmNode.getNode().getPoint().toVector(), rotationMatrix);

    double cx_rot = centroidCoordsRot.getElement(0);
    double coordX_node = nodeCoordsRot.getElement(0);

    if (cx_rot > coordX_node) {
      // remove da incidencia do elemento o nó original e adiciona o novo nó
      element.setChangeNode(originalElmNode, newElmNode);
      nodalCloudRedefinition.add(element);
    } else {
      nodalNewCloudRedefinition.add(element);
    }

  }

  private void incidenceRedefinition2(Element element, ElementNode newElmNode, ElementNode originalElmNode) {
    ArrayList<ElementNode> incidence = element.getIncidence();

    // Redefinindo a incidencia apos a duplicação

    // calculando as coordenadas do baricentro do elemento
    ///////////////////////////////////////////////////////////////////////////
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
    IVector centroidCoords = new IVector(3);
    centroidCoords.setElement(0, cx);
    centroidCoords.setElement(1, cy);
    centroidCoords.setElement(2, cz);
    ///////////////////////////////////////////////////////////////////////////

    // definindo a matriz de transformação
    IMatrix rotationMatrix = null;
    ArrayList<Element> nodalCloud = (ArrayList<Element>) originalElmNode.getNode().getNodeValues().get(Node.CLOUD);
    // direção de propagação segundo a matriz de transformação (modelo
    // constitutivo)
    if (propagDirection == 1) {
      rotationMatrix = getPropagationDirectionByTransformationMatrix(nodalCloud, originalElmNode);
    }
    // direção de propagação do dano com base no nó vizinho de maior dano
    else if (propagDirection == 2) {
      rotationMatrix = getPropagationDirectionByMaxDamage(nodalCloud, originalElmNode);
    }
    // direção de propagação do dano com base no nó vizinho de maior tensão
    // principal
    else if (propagDirection == 3) {
      rotationMatrix = getPropagationDirectionByMaxStress(nodalCloud, originalElmNode);
    }
    // direção de propagação do dano com base na direção principal
    else if (propagDirection == 4) {
      rotationMatrix = getPropagationDirectionByPrincipalDirection(nodalCloud, originalElmNode);
    }
    transformation = rotationMatrix;

    // IVector centroidCoordsRot =
    // getRotatedCoordinates(newElmNode.getNode().getPoint().toVector(),
    // centroidCoords, rotationMatrix);
    // IVector nodeCoordsRot =
    // getRotatedCoordinates(newElmNode.getNode().getPoint().toVector(),
    // newElmNode.getNode().getPoint().toVector(), rotationMatrix);

    double cx_rot = centroidCoords.getElement(0);
    double coordX_node = newElmNode.getNode().getPoint().getX();

    if (cx_rot > coordX_node) {
      // remove da incidencia do elemento o nó original e adiciona o novo nó
      element.setChangeNode(originalElmNode, newElmNode);
      nodalCloudRedefinition.add(element);
    } else {
      nodalNewCloudRedefinition.add(element);
    }

  }

  @SuppressWarnings("unchecked")
  private void cloudRedefinition(ArrayList<Element> elmcloudredef, Node node) {
    ArrayList<Element> cloud = (ArrayList<Element>) node.getNodeValues().get(Node.CLOUD);
    for (int i = 0; i < elmcloudredef.size(); i++) {
      Element aux = elmcloudredef.get(i);
      if (cloud.contains(aux)) {
        cloud.remove(aux);
      }
    }

    // //verifica se após a redefinição da nuvem o nó ficou sem elementos
    // asoociados a ele.
    // //neste caso o nó não tem incidencia em elemento nenhum da malha e deve
    // ser removido do modelo
    // if (((ArrayList<Element>)
    // node.getNodeValues().get(Node.CLOUD)).isEmpty()) {
    // this.getNodesList().remove(node);
    // }

  }

  @SuppressWarnings("unchecked")
  private void removeElementFromCloud(Node node, Element element) {
    ArrayList<Element> nodalCloud = (ArrayList<Element>) node.getNodeValues().get(Node.CLOUD);
    nodalCloud.remove(element);
  }

  @SuppressWarnings("unchecked")
  private void addElementInCloud(ElementNode elmNode, Element element) {
    @SuppressWarnings("unchecked")
    ArrayList<Element> nodalCloud = (ArrayList<Element>) elmNode.getNode().getNodeValues().get(Node.CLOUD);
    nodalCloud.add(element);
  }

  private void addNewNodeInModel(Node node) {
    if (!contains(newNodelsList, node)) {
      this.getNodesList().add(node);
      newNodelsList.add(node);
    }
  }

  @SuppressWarnings("unchecked")
  private void nodesListRedefinition() {
    for (int i = 0; i < crackNodes.size(); i++) {
      Node node = crackNodes.get(i);
      if (((ArrayList<Element>) node.getNodeValues().get(Node.CLOUD)).isEmpty()) {
        this.getNodesList().remove(node);
      }
    }
    for (int i = 0; i < newNodelsList.size(); i++) {
      Node node = newNodelsList.get(i);
      if (((ArrayList<Element>) node.getNodeValues().get(Node.CLOUD)).isEmpty()) {
        this.getNodesList().remove(node);
      }
    }

  }

  // identifica o próximo nó a ser duplicado
  public void nextNodeDuplicate(ElementNode newElmNode, Node node) {
    // IMatrix transformation = null;

    ArrayList<Element> nodalCloud = (ArrayList<Element>) newElmNode.getNode().getNodeValues().get(Node.CLOUD);

    Node nextNode = null;

    if (propagDirection == 1 || propagDirection == 4) {
      double sen_aux = (transformation.getElement(0, 1));
      double cos_aux = (transformation.getElement(0, 0));

      double sen_ref = cos_aux;
      double cos_ref = -sen_aux;

      double angle_ref = this.getAngle(sen_ref, cos_ref);

      // sen_ref = 1.0;
      // cos_ref = 0.0;

      System.out.println("Seno de referência: " + sen_ref + "Cosseno referência: " + cos_ref);

      double dif_sen = 1.0;
      double dif_cos = 1.0;
      double dif_angle = 360.0;

      nextNode = null;

      // ArrayList<Element> nodalCloud = (ArrayList<Element>)
      // newElmNode.getNode().getNodeValues().get(Node.CLOUD);
      for (int i = 0; i < nodalCloud.size(); i++) {
        Element elm = nodalCloud.get(i);
        ArrayList<ElementNode> incidence = elm.getIncidence();

        System.out.println("Elemento: " + elm.getLabel());

        for (int j = 0; j < incidence.size(); j++) {
          Node n = incidence.get(j).getNode();
          String label = n.getLabel();

          if (!label.equals(node.getLabel())) {
            if (!label.equals(newElmNode.getNode().getLabel())) {

              double deltaX = n.getX() - node.getX();
              double deltaY = n.getY() - node.getY();
              double h = Math.sqrt(Math.pow(deltaX, 2) + Math.pow(deltaY, 2));
              double sen = deltaY / h;
              double cos = deltaX / h;
              double angle = this.getAngle(deltaY, deltaX);
              System.out.println("Nó " + n.getLabel() + " Seno: " + sen + "Cosseno: " + cos + "angle:" + angle);

              // if (Math.abs(cos - cos_ref) < Math.abs(dif_cos)) {
              // if (Math.abs(sen - sen_ref) < Math.abs(dif_sen)) {
              if (Math.abs(angle - angle_ref) < Math.abs(dif_angle)) {
                nextNode = n;
                dif_sen = sen - sen_ref;
                dif_cos = cos - cos_ref;
                dif_angle = angle - angle_ref;
                System.out.println("dif_sen: " + dif_sen + " dif_cos: " + dif_cos + " dif_angle: " + dif_angle);
              }
              // }
              // }

            }
          }
        }
      }
    } else if (propagDirection == 2 || propagDirection == 3) {
      nextNode = maxDmgElmNode.getNode();
    }

    int cont = 0;

    for (int i = 0; i < nucleatioNode.length; i++) {
      if (nucleatioNode[i].equals(node.getLabel())) {
        cont = i;
      }
    }

    nucleatioNode[cont] = nextNode.getLabel();

    // crackTipDefinition(node.getLabel(),nextNode.getLabel());

    System.out.println("Próximo nó a duplicar: " + nextNode.getLabel());

  }

  private void crackTipDefinition(String currentNodeCrackTipLabel, String newNodeCrackTipLabel) {
    for (int i = 0; i < nucleatioNode.length; i++) {
      if (currentNodeCrackTipLabel.equals(newNodeCrackTipLabel)) {
        nucleatioNode[i] = newNodeCrackTipLabel;
      }
    }
  }

  // percorre a lista de nós do modelo e adiciona os nós trincados a
  // crackNodes
  public ArrayList<Node> nodalCrackDefinition() {

    ArrayList<Node> crackNodes = new ArrayList<Node>();
    boolean aux1 = false;

    Iterator<Node> iterator = this.getNodesList().iterator();
    while (iterator.hasNext()) {
      Node node = iterator.next();
      node.getNodeValues().put("IsGrowth", false);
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
            // isCrack = (Boolean)
            // dg.getRepresentation().getConstitutiveVariables().get(BrittleCrackConstModel.IS_CRACK);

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
                IVector principalD = (IVector) dg.getRepresentation().getConstitutiveVariables().get("PrincipalDirection");
                node.getNodeValues().put("PrincipalDirection", principalD);
              }
            }

            // break;
          }
        }
      }

    }
    return crackNodes;
  }

  // public ArrayList<Node> nodalCrackDefinition2(ArrayList<Node> crackNodes) {
  // boolean aux1 = false;
  // // percorre a lista de nós do modelo e adiciona os nós trincados a
  // // crackNodes
  // Iterator<Node> iterator = crackNodes.iterator();
  // ArrayList<Node> crackNodes2 = new ArrayList<Node>();
  // while (iterator.hasNext()) {
  // Node node = iterator.next();
  // ArrayList<Element> nodalCloud = (ArrayList<Element>)
  // node.getNodeValues().get(Node.CLOUD);
  // if ((Boolean) node.getNodeValues().get("Duplicated") && nodalCloud.size()
  // == 2) {
  // crackNodes2.add(node);
  // // node.getNodeValues().put("Duplicated", false);
  // }
  // }
  // return crackNodes2;
  // }

  public void nodalDuplication(ArrayList<Node> crackNodes) throws Exception {
    int nNewLabel = nodalCont;
    int nlabelCohesiveElm = elementCont;
    ArrayList<Node> newNodelsList = new ArrayList<Node>();
    boolean nextNodeDefined = false;

    // Percorre a lista de nós trincados (crackNodes)
    Iterator<Node> iterator2 = crackNodes.iterator();

    int aux_cont = 0;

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

        if (!node.nodeValuesContainsKey("Duplicated") || !(boolean) node.getNodeValues().get("Duplicated")) {
          nodalCont += 1;
          nNewLabel = nodalCont;
          String newlabel = String.valueOf(nNewLabel);

          newElmnode = nodalCopy(aux, newlabel);
          newElmnode.getNode().getNodeValues().put("Duplicated", true);
          aux.getNode().getNodeValues().put("Duplicated", true);

          if (cohesion) {
            elementCont += 1;
            nlabelCohesiveElm = elementCont;
            String labelCohesiveElm = String.valueOf(nlabelCohesiveElm);
            insertCohesiveElm(newElmnode, aux, labelCohesiveElm);
          }

          System.out.println("Duplicando o nó: " + aux.getNode().getLabel() + " Novo nó: " + newElmnode.getNode().getLabel());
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

        IVector centroidCoords = new IVector(3);
        centroidCoords.setElement(0, cx);
        centroidCoords.setElement(1, cy);
        centroidCoords.setElement(2, cz);

        IMatrix rotationMatrix = null;

        // direção de propagação segundo a matriz de transformação (modelo
        // constitutivo)
        if (propagDirection == 1) {
          rotationMatrix = getPropagationDirectionByTransformationMatrix(nodalCloud, aux);
        }
        // direção de propagação do dano com base no nó vizinho de maior dano
        else if (propagDirection == 2) {
          rotationMatrix = getPropagationDirectionByMaxDamage(nodalCloud, aux);
        }
        // direção de propagação do dano com base no nó vizinho de maior tensão
        // principal
        else if (propagDirection == 3) {
          rotationMatrix = getPropagationDirectionByMaxStress(nodalCloud, aux);
        }
        // direção de propagação do dano com base na direção principal
        else if (propagDirection == 4) {
          rotationMatrix = getPropagationDirectionByPrincipalDirection(nodalCloud, aux);
        }

        IVector centroidCoordsRot = getRotatedCoordinates(centroidCoords, rotationMatrix);
        IVector nodeCoordsRot = getRotatedCoordinates(aux.getNode().getPoint().toVector(), rotationMatrix);

        double cx_rot = centroidCoordsRot.getElement(0);
        double coordX_node = nodeCoordsRot.getElement(0);

        if (cx_rot > coordX_node) {
          // if (cx > node.getPoint().getX()) {
          element.setNewNode(newElmnode, index);
          if (!contains(newNodelsList, newElmnode.getNode())) {
            newNodelsList.add(newElmnode.getNode());
          }
          cloudRedefinition.add(element);

          if (!elementErosionVerificationList.contains(element)) {
            elementErosionVerificationList.add(element);
          }

        } else if (cx_rot < coordX_node) {
          // } else if (cx < node.getPoint().getX()) {
          newCloudRedefinition.add(element);
          if (!elementErosionVerificationList.contains(element)) {
            elementErosionVerificationList.add(element);
          }
        }

      }
      // fim: percorre os elementos da nuvem do nó

      if (singleCrack && !nextNodeDefined) {
        this.nextNodeDuplicate(newElmnode, node);
        nextNodeDefined = true;
      }
      newNodes.add(newElmnode);

      // redefinição das nuvens
      ArrayList<Element> cloud = (ArrayList<Element>) node.getNodeValues().get(Node.CLOUD);
      for (int i = 0; i < cloudRedefinition.size(); i++) {
        Element aux = cloudRedefinition.get(i);
        if (cloud.contains(aux)) {
          cloud.remove(aux);
        }

        if (((ArrayList<Element>) node.getNodeValues().get(Node.CLOUD)).isEmpty()) {
          this.getNodesList().remove(node);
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

      // this.nextNodeDuplicate2(newElmnode, node);

    }

    // adicionando os novos nós no modelo
    for (int i = 0; i < newNodelsList.size(); i++) {
      this.getNodesList().add(newNodelsList.get(i));
      crackNodes.add(newNodelsList.get(i));
    }
  }

  // public void nodalDuplication2(ArrayList<Node> crackNodes) throws
  // CloneNotSupportedException {
  // int nNewLabel;
  // int nlabelCohesiveElm = this.getNumberOfElements();
  // ArrayList<Node> newNodelsList = new ArrayList<Node>();
  //
  // // Percorre a lista de nós trincados (crackNodes)
  // Iterator<Node> iterator2 = crackNodes.iterator();
  // while (iterator2.hasNext()) {
  // Node node = iterator2.next();
  // ElementNode newElmnode = null;
  // ArrayList<Element> nodalCloud = (ArrayList<Element>)
  // node.getNodeValues().get(Node.CLOUD);
  //
  // Element element = nodalCloud.get(0);
  // ArrayList<ElementNode> incidence = element.getIncidence();
  //
  // int index = 0;
  //
  // for (int k = 0; k < incidence.size(); k++) {
  // ElementNode elmNode = incidence.get(k);
  // if (elmNode.getNode() == node) {
  // index = k;
  // break;
  // }
  // }
  //
  // ElementNode aux = incidence.get(index);
  // if (!(node.nodeValuesContainsKey("Duplicated2"))) {
  // nodalCont += 1;
  // nNewLabel = nodalCont;
  // String newlabel = String.valueOf(nNewLabel);
  //
  // newElmnode = nodalCopy(aux, newlabel);
  // newElmnode.getNode().getNodeValues().put("Duplicated2", true);
  // aux.getNode().getNodeValues().put("Duplicated2", true);
  //
  // nlabelCohesiveElm += 1;
  // String labelCohesiveElm = String.valueOf(nlabelCohesiveElm);
  // // insertCohesiveElm(newElmnode, aux, labelCohesiveElm);
  //
  // }
  //
  // System.out.println("Nó antigo: " + aux.getNode().getLabel() + " Novo nó:" +
  // newElmnode.getNode().getLabel());
  //
  // Element elm1 = nodalCloud.get(0);
  //
  // System.out.println(elm1.getIncidence().get(0).getLabel() + " " +
  // elm1.getIncidence().get(1).getLabel() + " " +
  // elm1.getIncidence().get(2).getLabel() + " ");
  //
  // Element elm2 = nodalCloud.get(1);
  //
  // System.out.println("IncidÊncia antiga" +
  // elm2.getIncidence().get(0).getLabel() + " " +
  // elm2.getIncidence().get(1).getLabel() + " " +
  // elm2.getIncidence().get(2).getLabel() + " ");
  //
  // for (int k = 0; k < elm2.getIncidence().size(); k++) {
  // ElementNode elmNode = elm2.getIncidence().get(k);
  // if (elmNode.getNode() == node) {
  // index = k;
  // break;
  // }
  // }
  //
  // elm2.setNewNode(newElmnode, index);
  //
  // System.out.println("Nova IncidÊncia " +
  // elm2.getIncidence().get(0).getLabel() + " " +
  // elm2.getIncidence().get(1).getLabel() + " " +
  // elm2.getIncidence().get(2).getLabel() + " ");
  //
  // System.out.println("Nuvem antiga do antigo nó: " + nodalCloud);
  //
  // nodalCloud.remove(elm2);
  //
  // System.out.println("Nuvem nova do antigo nó: " + nodalCloud);
  //
  // ArrayList<Element> newnodalCloud = (ArrayList<Element>)
  // newElmnode.getNode().getNodeValues().get(Node.CLOUD);
  //
  // System.out.println("Nuvem antiga do novo nó: " + newnodalCloud);
  // newnodalCloud.remove(elm1);
  //
  // System.out.println("Nuvem nova do novo nó: " + newnodalCloud);
  //
  // // adicionando o novo nó ao modelo
  //
  // this.getNodesList().add(newElmnode.getNode());
  // elementErosionVerificationList.add(elm1);
  // elementErosionVerificationList.add(elm2);
  //
  // }
  //
  // }

  // calcula a erosão com base na deformação máxima
  public void computeElementErosionByMaxStrain() {

    ArrayList<Element> aux_list = new ArrayList<Element>();
    for (int i = 0; i < elementErosionVerificationList.size(); i++) {
      Element elm = elementErosionVerificationList.get(i);
      System.out.println("Elemento:" + elm.getLabel());
      // boolean erosion = true;
      ArrayList<ElementNode> incidence = elm.getIncidence();
      boolean erosion = false;
      double m = 0.0;
      int size = incidence.size();
      for (int j = 0; j < incidence.size(); j++) {
        ElementNode elmNode = incidence.get(j);
        double first_invariant = (double) ((PrescribedDegeneration) elmNode.getElementNodeValues().get(Node.NODAL_DEGENERATION)).getRepresentation()
            .getConstitutiveVariables(SlfCmBrittleCrackFilter.FIRST_INVARIANT);
        m = m + first_invariant;
      }
      m = m / size;

      System.out.println(m);

      if (m > maxStrainErosion) {
        erosion = true;
      }

      ArrayList<Node> removeNodeList = new ArrayList<Node>();
      if (erosion) {
        // remove o elemento por erosao
        // ----------------------------------------
        System.out.println("Removendo o elemento:" + elm.getLabel());
        this.getElementsList().remove(elm);
        aux_list.add(elm);
        // ----------------------------------------

        // redefine a nuvem dos nós que ficaram
        // --------------------------------------------------------------
        for (int k = 0; k < incidence.size(); k++) {
          Node n = incidence.get(k).getNode();
          ArrayList<Element> nodalCloud = (ArrayList<Element>) n.getNodeValues().get(Node.CLOUD);
          nodalCloud.remove(elm);
        }

        // verifica se os nós associados ao elemento que foi erodido
        // permaneceram ou deve ser removidos também
        // --------------------------------------------------------------
        for (int k = 0; k < incidence.size(); k++) {
          Node n = incidence.get(k).getNode();
          ArrayList<Element> nodalCloud = (ArrayList<Element>) n.getNodeValues().get(Node.CLOUD);
          if (nodalCloud.size() < 1) {
            removeNodeList.add(n);
          }
        }
        // --------------------------------------------------------------

      }

      // --------------------------------------------------------------
      // remove os nós "soltos" (nós sem elemento)
      for (int k = 0; k < removeNodeList.size(); k++) {
        System.out.println("Removendo o nó:" + removeNodeList.get(k).getLabel());
        this.getNodesList().remove(removeNodeList.get(k));
      }

      for (int i1 = 0; i1 < this.getNodesList().size(); i1++) {
        Node node = this.getNodesList().get(i1);
        ArrayList<Element> cloud = (ArrayList<Element>) node.getNodeValues().get(Node.CLOUD);
        if (cloud.isEmpty()) {
          System.out.println("Removendo o nó:" + node.getLabel());
          this.getNodesList().remove(node);
        }
      }
      // --------------------------------------------------------------

    }

    for (int i = 0; i < aux_list.size(); i++) {
      elementErosionVerificationList.remove(aux_list.get(i));
    }

    aux_list = new ArrayList<Element>();

  }

  // calcula a erosão com base no dano máximo
  public void computeElementErosionByMaxDamage() {

    ArrayList<Element> aux_list = new ArrayList<Element>();

    for (int i = 0; i < elementErosionVerificationList.size(); i++) {
      Element elm = elementErosionVerificationList.get(i);
      System.out.println("Elemento:" + elm.getLabel());
      boolean erosion = true;
      ArrayList<ElementNode> incidence = elm.getIncidence();
      for (int j = 0; j < incidence.size(); j++) {
        ElementNode elmNode = incidence.get(j);
        double d = (double) ((PrescribedDegeneration) elmNode.getElementNodeValues().get(Node.NODAL_DEGENERATION)).getRepresentation().getConstitutiveVariables(SlfCmBrittleCrackFilter.SDAMAGE);
        boolean aux = (boolean) ((PrescribedDegeneration) elmNode.getElementNodeValues().get(Node.NODAL_DEGENERATION)).getRepresentation().getConstitutiveVariables(SlfCmBrittleCrackFilter.IS_EROSION);
        if (!aux) {
          erosion = false;

        }
        System.out.println("Nó:" + elmNode.getNode().getLabel() + " Dano:" + d);
      }

      ArrayList<Node> removeNodeList = new ArrayList<Node>();
      if (erosion) {
        // remove o elemento por erosao
        // ----------------------------------------
        System.out.println("Removendo o elemento:" + elm.getLabel());

        this.getElementsList().remove(elm);

        aux_list.add(elm);
        // elementErosionVerificationList.remove(elm);
        // ----------------------------------------

        // redefine a nuvem dos nós que ficaram
        // --------------------------------------------------------------
        for (int k = 0; k < incidence.size(); k++) {
          Node n = incidence.get(k).getNode();
          ArrayList<Element> nodalCloud = (ArrayList<Element>) n.getNodeValues().get(Node.CLOUD);
          // nodalCloud.remove(elm);
          int aux_size = nodalCloud.size();
          for (int m = 0; m < aux_size; m++) {
            if (nodalCloud.get(m).equals(elm)) {
              nodalCloud.remove(m);
              break;
            }
          }

          // this.removeElementFromCloud(n, elm);
        }

        // verifica se os nós associados ao elemento que foi erodido
        // permaneceram ou deve ser removidos também
        // --------------------------------------------------------------
        for (int k = 0; k < incidence.size(); k++) {
          Node n = incidence.get(k).getNode();

          if (n.getLabel().equals("118")) {
            int a = 0;
          }

          ArrayList<Element> nodalCloud = (ArrayList<Element>) n.getNodeValues().get(Node.CLOUD);
          if (nodalCloud.size() < 1) {
            removeNodeList.add(n);
          }
        }
        // --------------------------------------------------------------

      }

      // --------------------------------------------------------------
      // remove os nós "soltos" (nós sem elemento)
      for (int k = 0; k < removeNodeList.size(); k++) {
        System.out.println("Removendo o nó:" + removeNodeList.get(k).getLabel());
        if (removeNodeList.get(k).getLabel().equals("118")) {
          int a = 0;
        }
        this.getNodesList().remove(removeNodeList.get(k));
      }

      for (int i1 = 0; i1 < this.getNodesList().size(); i1++) {
        Node node = this.getNodesList().get(i1);
        ArrayList<Element> cloud = (ArrayList<Element>) node.getNodeValues().get(Node.CLOUD);
        if (cloud.isEmpty()) {
          System.out.println("Removendo o nó:" + node.getLabel());
          if (node.getLabel().equals("118")) {
            int a = 0;
          }
          this.getNodesList().remove(node);
        }
      }
      // --------------------------------------------------------------

    }

    for (int i = 0; i < aux_list.size(); i++) {
      elementErosionVerificationList.remove(aux_list.get(i));
    }

    aux_list = new ArrayList<Element>();

  }

  // calcula a erosão de elementos "pendurados por um único nó"
  public void computeElementErosion2() {

    ArrayList<Element> aux_list = new ArrayList<Element>();

    for (int i = 0; i < elementErosionVerificationList.size(); i++) {
      Element elm = elementErosionVerificationList.get(i);
      ArrayList<ElementNode> incidence = elm.getIncidence();

      int cont = 0;
      for (int k = 0; k < incidence.size(); k++) {
        Node n = incidence.get(k).getNode();
        ArrayList<Element> nodalCloud = (ArrayList<Element>) n.getNodeValues().get(Node.CLOUD);
        if (nodalCloud.size() == 1) {
          cont += 1;
        }

      }

      ArrayList<Node> removeNodeList = new ArrayList<Node>();

      if (cont >= (incidence.size() - 1)) {
        System.out.println("Removendo o elemento:" + elm.getLabel());
        this.getElementsList().remove(elm);
        aux_list.add(elm);

        // redefine a nuvem dos nós que ficaram
        // --------------------------------------------------------------
        for (int k = 0; k < incidence.size(); k++) {

          Node n = incidence.get(k).getNode();
          ArrayList<Element> nodalCloud = (ArrayList<Element>) n.getNodeValues().get(Node.CLOUD);
          nodalCloud.remove(elm);
        }

        // verifica se os nós associados ao elemento que foi erodido
        // permaneceram ou deve ser removido também
        // --------------------------------------------------------------
        for (int k = 0; k < incidence.size(); k++) {
          Node n = incidence.get(k).getNode();
          ArrayList<Element> nodalCloud = (ArrayList<Element>) n.getNodeValues().get(Node.CLOUD);
          if (nodalCloud.size() < 1) {
            removeNodeList.add(n);
          }
        }
        // --------------------------------------------------------------

      }

      // remove os nós "soltos" (nós sem elemento)
      for (int k = 0; k < removeNodeList.size(); k++) {
        System.out.println("Removendo o nó:" + removeNodeList.get(k).getLabel());
        this.getNodesList().remove(removeNodeList.get(k));
      }

    }

    for (int i = 0; i < aux_list.size(); i++) {
      elementErosionVerificationList.remove(aux_list.get(i));
    }

    aux_list = new ArrayList<Element>();

  }

  // calcula a matriz de rotação para propagação da trinca segundo a
  // matriz de transformação (modelo constitutivo)
  private IMatrix getPropagationDirectionByMaxDamage(ArrayList<Element> nodalCloud, ElementNode elmNode) {
    IMatrix rotationMatrix = new IMatrix(3, 3);
    maxDmgElmNode = getMaxDamageElmNode(nodalCloud, elmNode);

    double deltaX = maxDmgElmNode.getNode().getX() - elmNode.getNode().getX();
    double deltaY = maxDmgElmNode.getNode().getY() - elmNode.getNode().getY();

    double h = Math.sqrt(deltaX * deltaX + deltaY * deltaY);
    double senAux = deltaY / h;
    double cosAux = deltaX / h;

    double sen = -cosAux;
    double cos = senAux;

    // double sen = cosAux;
    // double cos = senAux;

    if (Math.abs(sen) < 0.0000000000001) {
      sen = 0;
      cos = 1;
    }

    System.out.println("\nSeno: " + sen + " Coseno: " + cos);

    rotationMatrix.setElement(0, 0, cos);
    rotationMatrix.setElement(0, 1, sen);
    rotationMatrix.setElement(1, 0, -sen);
    rotationMatrix.setElement(1, 1, cos);
    rotationMatrix.setElement(2, 2, 1.0);

    return rotationMatrix;
  }

  // calcula a matriz de rotação para propagação da trinca segundo a
  // o nó vizinho de maior dano
  private IMatrix getPropagationDirectionByMaxStress(ArrayList<Element> nodalCloud, ElementNode elmNode) {
    IMatrix rotationMatrix = new IMatrix(3, 3);

    maxDmgElmNode = getMaxStressElmNode(nodalCloud, elmNode);

    double deltaX = maxDmgElmNode.getNode().getX() - elmNode.getNode().getX();
    double deltaY = maxDmgElmNode.getNode().getY() - elmNode.getNode().getY();

    double h = Math.sqrt(deltaX * deltaX + deltaY * deltaY);
    double senAux = deltaY / h;
    double cosAux = deltaX / h;

    double sen = -cosAux;
    double cos = senAux;

    if (Math.abs(sen) < 0.0000000000001) {
      sen = 0;
      cos = 1;
    }

    System.out.println("\nSeno: " + sen + " Coseno: " + cos);

    rotationMatrix.setElement(0, 0, cos);
    rotationMatrix.setElement(0, 1, sen);
    rotationMatrix.setElement(1, 0, -sen);
    rotationMatrix.setElement(1, 1, cos);
    rotationMatrix.setElement(2, 2, 1.0);

    return rotationMatrix;
  }

  // calcula a matriz de rotação para de propagação da trinca segundo a
  // direção principal
  private IMatrix getPropagationDirectionByPrincipalDirection(ArrayList<Element> nodalCloud, ElementNode elmNode) {
    // IVector principalD = (IVector)
    // elmNode.getNode().getNodeValues().get("PrincipalDirection");
    PrescribedDegeneration dg = (PrescribedDegeneration) elmNode.getElementNodeValues().get(Node.NODAL_DEGENERATION);
    IMatrix rotationMatrix = new IMatrix(3, 3);
    IVector principalD = (IVector) dg.getRepresentation().getConstitutiveVariables().get("PrincipalDirection");

    double sen = principalD.getElement(0);
    double cos = principalD.getElement(1);

    if (Math.abs(sen) < 0.0000000000001) {
      sen = 0;
      cos = 1;
    }

    rotationMatrix.setElement(0, 0, cos);
    rotationMatrix.setElement(0, 1, sen);
    rotationMatrix.setElement(1, 0, -sen);
    rotationMatrix.setElement(1, 1, cos);
    rotationMatrix.setElement(2, 2, 1.0);

    return rotationMatrix;
  }

  // calcula a matriz de tranformação para de propagação da trinca segundo a
  // o nó vizinho de maior tensão principal
  private IMatrix getPropagationDirectionByTransformationMatrix(ArrayList<Element> nodalCloud, ElementNode elmNode) {
    IMatrix rotationMatrix = new IMatrix(3, 3);

    PrescribedDegeneration dg = (PrescribedDegeneration) elmNode.getElementNodeValues().get(Node.NODAL_DEGENERATION);
    IMatrix transformation = (IMatrix) dg.getRepresentation().getConstitutiveVariables().get("TRANSFORMATION_MATRIX");

    double sen = Math.sqrt(transformation.getElement(0, 1));
    double cos = Math.sqrt(transformation.getElement(0, 0));

    if (Math.abs(sen) < 0.0000000000001) {
      sen = 0;
      cos = 1;
    }

    // sen = 0.5;
    // cos = 0.86602540378;
    //
    sen = -1.0;
    cos = 0.0;

    System.out.println("\nSeno: " + sen + " Coseno: " + cos);

    rotationMatrix.setElement(0, 0, cos);
    rotationMatrix.setElement(0, 1, sen);
    rotationMatrix.setElement(1, 0, -sen);
    rotationMatrix.setElement(1, 1, cos);
    rotationMatrix.setElement(2, 2, 1.0);

    return rotationMatrix;
  }

  private IVector getRotatedCoordinates(IVector coords, IMatrix rotationMatrix) {
    IVector localCoords = rotationMatrix.mul(coords);
    return localCoords;
  }

  private IVector getRotatedCoordinates(IVector refCoords, IVector coords, IMatrix rotationMatrix) {
    // translacao em relação ao nó de referencia que é o duplicado
    double ax = coords.getElement(0) - refCoords.getElement(0);
    double ay = coords.getElement(1) - refCoords.getElement(1);
    double az = coords.getElement(2) - refCoords.getElement(2);

    IVector coordsTranlated = new IVector(3);
    coordsTranlated.setElement(0, ax);
    coordsTranlated.setElement(1, ay);
    coordsTranlated.setElement(2, az);

    IVector localCoords = rotationMatrix.mul(coordsTranlated);
    return localCoords;
  }

  private ElementNode getMaxDamageElmNode(ArrayList<Element> nodalCloud, ElementNode aux) {
    System.out.println("Nó duplicado: " + aux.getNode().getLabel());
    double d = 0.0;

    double aux_angle = 0;

    ElementNode node_direction = null;

    Iterator<Element> it2 = nodalCloud.iterator();

    System.out.println("Elementos da nuvem do nó");

    // Percorre a nuvem de elementos do nó
    for (int i = 0; i < nodalCloud.size(); i++) {
      Element elm = it2.next();

      System.out.println("Elemento: " + elm.getLabel());

      // Percorre os nós do elemento
      for (int j = 0; j < elm.getIncidence().size(); j++) {
        ElementNode node = elm.getIncidence().get(j);
        PrescribedDegeneration dg = (PrescribedDegeneration) node.getElementNodeValues().get(Node.NODAL_DEGENERATION);
        double d_aux = (double) dg.getRepresentation().getConstitutiveVariables().get(SlfCmBrittleCrackFilter.SDAMAGE);

        String label = node.getNode().getLabel();
        String lb2 = aux.getNode().getLabel();

        System.out.println("Nó: " + node.getNode().getLabel() + " Dano: " + d_aux);

        // Definição do nó de maior dano
        if (d_aux > d && !node.getNode().getLabel().equals(aux.getNode().getLabel()) && !node.nodeValuesContainsKey("Duplicated")) {

          double deltaY = (node.getPoint().getY() - aux.getPoint().getY());
          double deltaX = (node.getPoint().getX() - aux.getPoint().getX());
          // double angle = Math.atan2(deltaY, deltaX);
          double angle = getAngle(deltaY, deltaX);
          double ref = 30.0;

          if (angle > (previousDirection - ref) && angle < (previousDirection + ref)) {
            d = d_aux;
            node_direction = node;
            aux_angle = angle;
          }

        }
      }

    }

    previousDirection = aux_angle;

    System.out.println("\nNó de maior dano: " + node_direction.getNode().getLabel() + "cx:" + node_direction.getPoint().getX() + "cy:" + node_direction.getPoint().getY());
    System.out.println("Delta y: " + (node_direction.getPoint().getY() - aux.getPoint().getY()));
    System.out.println("Delta x: " + (node_direction.getPoint().getX() - aux.getPoint().getX()));
    System.out.println("Delta y/deltax: " + (node_direction.getPoint().getY() - aux.getPoint().getY()) / (node_direction.getPoint().getX() - aux.getPoint().getX()));

    return node_direction;

  }

  private double getAngle(double deltaY, double deltaX) {
    double angle = 0.0;
    if (deltaX >= 0 && deltaY >= 0) {
      angle = Math.atan(deltaY / deltaX);
    } else if (deltaX <= 0 && deltaY >= 0) {
      double aux = deltaY / deltaX;
      angle = Math.PI - Math.abs(Math.atan(deltaY / deltaX));
    } else if (deltaX <= 0 && deltaY <= 0) {
      angle = Math.abs(Math.atan(deltaY / deltaX)) + Math.PI;
    } else if (deltaX >= 0 && deltaY <= 0) {
      angle = Math.atan(deltaY / deltaX);
    }
    return angle * 180.0 / Math.PI;
  }

  private ElementNode getMaxStressElmNode(ArrayList<Element> nodalCloud, ElementNode aux) {
    System.out.println("\nNó duplicado: " + aux.getNode().getLabel());

    System.out.println("Nó duplicado: " + aux.getNode().getLabel());
    Iterator<Element> it2 = nodalCloud.iterator();
    ElementNode node_direction = null;
    double s = 0.0;

    System.out.println("Elementos da nuvem do nó");

    // Percorre a nuvem de elementos do nó
    for (int i = 0; i < nodalCloud.size(); i++) {
      Element elm = it2.next();

      System.out.println("Elemento: " + elm.getLabel());

      // Percorre os nós do elemento
      for (int j = 0; j < elm.getIncidence().size(); j++) {
        ElementNode node = elm.getIncidence().get(j);
        PrescribedDegeneration dg = (PrescribedDegeneration) node.getElementNodeValues().get(Node.NODAL_DEGENERATION);
        double d_aux = (double) dg.getRepresentation().getConstitutiveVariables().get("PRINCIPAL_STRESS");

        String label = node.getNode().getLabel();
        String lb2 = aux.getNode().getLabel();

        System.out.println("Nó: " + node.getNode().getLabel() + " Tensão principal: " + d_aux);

        // Definição do nó de maior dano
        if (d_aux > s && !node.getNode().getLabel().equals(aux.getNode().getLabel()) && !node.nodeValuesContainsKey("Duplicated")) {
          s = d_aux;
          node_direction = node;
        }
      }

    }

    System.out.println("\nNó de maior tensão: " + node_direction.getNode().getLabel() + "cx:" + node_direction.getPoint().getX() + "cy:" + node_direction.getPoint().getY());

    System.out.println("Delta y: " + (node_direction.getPoint().getY() - aux.getPoint().getY()));
    System.out.println("Delta x: " + (node_direction.getPoint().getX() - aux.getPoint().getX()));
    System.out.println("Delta y/deltax: " + (node_direction.getPoint().getY() - aux.getPoint().getY()) / (node_direction.getPoint().getX() - aux.getPoint().getX()));
    return node_direction;
  }

  private boolean contains(ArrayList<Node> list, Node node) {
    boolean contains = false;
    for (int i = 0; i < list.size(); i++) {
      Node aux = list.get(i);
      if (aux.getLabel().equals(node.getLabel())) {
        contains = true;
        break;
      }
    }
    return contains;
  }

  public ElementNode nodalCopy(ElementNode elmNode, String newlabel) throws CloneNotSupportedException {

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

    CohesiveCrackUnidimensionalConstitutiveModel constmodel = new CohesiveCrackUnidimensionalConstitutiveModel();
    cohesiveElm.setConstitutiveModel(constmodel);

    // Line2D aModel = new Line2D();
    ContactPointPlane aModel = new ContactPointPlane();
    cohesiveElm.setAnalysisModel(aModel);

    String aGlobalModel = this.getAnalysisModelsList().get(0).getLabel();
    cohesiveElm.setGlobalAnalysisModel(this.getAnalysisModel(aGlobalModel));

    // ArrayList<ElementNode> incidence = new ArrayList();
    // incidence.add(elmNode);
    // incidence.add(newElmNode);
    // cohesiveElm.setIncidence(incidence);

    cohesiveElm.addNode(elmNode.getNode());
    cohesiveElm.addNode(newElmNode.getNode());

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

  public boolean isSingleCrack() {
    return singleCrack;
  }

  public void setSingleCrack(boolean singleCrack) {
    this.singleCrack = singleCrack;
  }

  public String[] getNucleatioNode() {
    return nucleatioNode;
  }

  public void setNucleatioNode(String[] nucleatioNode) {
    this.nucleatioNode = nucleatioNode;
  }

  public boolean isMaxDamageErosion() {
    return isMaxDamageErosion;
  }

  public void setMaxDamageErosion(boolean isMaxDamageErosion) {
    this.isMaxDamageErosion = isMaxDamageErosion;
  }

  public boolean isMaxStrainErosion() {
    return isMaxStrainErosion;
  }

  public void setMaxStrainErosion(boolean isMaxStrainErosion) {
    this.isMaxStrainErosion = isMaxStrainErosion;
  }

  public boolean isErosion2() {
    return isErosion2;
  }

  public void setErosion2(boolean isErosion2) {
    this.isErosion2 = isErosion2;
  }

  public int getPropagDirection() {
    return propagDirection;
  }

  public void setPropagDirection(int propagDirection) {
    this.propagDirection = propagDirection;
  }

  public boolean isCohesion() {
    return cohesion;
  }

  public void setCohesion(boolean cohesion) {
    this.cohesion = cohesion;
  }

  public double getMaxStrainErosion() {
    return maxStrainErosion;
  }

  public void setMaxStrainErosion(double maxStrainErosion) {
    this.maxStrainErosion = maxStrainErosion;
  }

}

// métodos não usados
// public void updateCohesiveForces() throws Exception {
//
// for (int i = 0; i < elementList.size(); i++) {
// UnidimensionalCohesiveElement elem = elementList.get(i);
//
// double[] desloc = elem.getStateVariables();
//
// double a = Math.abs(desloc[1] - desloc[3]);
// double b = Math.abs(desloc[0] - desloc[2]);
//
// double theta = Math.atan2((Math.abs(desloc[1] - desloc[3])),
// (Math.abs(desloc[0] - desloc[2])));
// elem.setOrientation(theta);
//
// // IVector f = elem.getF();
// // f.scale(-1.0);
//
// // FemLoading load_1 = elem.getCohesiveForce()[0];
// // DoublePointValues dpv1 = new DoublePointValues();
// // dpv1.addPointValue(f.getElement(0));
// // dpv1.addPointValue(f.getElement(1));
// // load_1.setNodalValues(elem.getIncidence().get(0).getNode(), dpv1);
// //
// // FemLoading load_2 = elem.getCohesiveForce()[1];
// // DoublePointValues dpv2 = new DoublePointValues();
// // dpv2.addPointValue(f.getElement(2));
// // dpv2.addPointValue(f.getElement(3));
// // load_2.setNodalValues(elem.getIncidence().get(1).getNode(), dpv2);
//
// }
//
// }

// public void nextNodeDuplicate(Node newNode, Node node) {
// ArrayList<Element> newNodalCloud = (ArrayList<Element>)
// newNode.getNodeValues().get(Node.CLOUD);
// ArrayList<Element> nodalCloud = (ArrayList<Element>)
// node.getNodeValues().get(Node.CLOUD);
// boolean aux = false;
//
// for (int i = 0; i < nodalCloud.size(); i++) {
// Element elm1 = nodalCloud.get(i);
// ArrayList<ElementNode> incidence1 = elm1.getIncidence();
// for (int j = 0; j < newNodalCloud.size(); j++) {
// Element elm2 = newNodalCloud.get(j);
// ArrayList<ElementNode> incidence2 = elm2.getIncidence();
// for (int k = 0; k < incidence1.size(); k++) {
// String label1 = incidence1.get(k).getLabel();
// for (int m = 0; m < incidence2.size(); m++) {
// String label2 = incidence2.get(m).getLabel();
// if (label1.equals(label2)) {
// nucleatioNode = label1;
//
// System.out.println("Proximo nó a duplicar: " + nucleatioNode);
//
// aux = true;
// break;
// }
// }
// if (aux) {
// break;
// }
// }
// if (aux) {
// break;
// }
// }
// if (aux) {
// break;
// }
// }
// }

// private IVector getPropagationDirection(ArrayList<Element> nodalCloud,
// ElementNode aux) {
//
// System.out.println("Nó duplicado: " + aux.getNode().getLabel());
//
// Iterator<Element> it2 = nodalCloud.iterator();
// ElementNode node_direction = null;
// double d = 0.0;
//
// System.out.println("Elementos da nuvem do nó");
//
// // Percorre a nuvem de elementos do nó
// for (int i = 0; i < nodalCloud.size(); i++) {
// Element elm = it2.next();
//
// System.out.println("Elemento: " + elm.getLabel());
//
// // Percorre os nós do elemento
// for (int j = 0; j < elm.getIncidence().size(); j++) {
// ElementNode node = elm.getIncidence().get(j);
// PrescribedDegeneration dg = (PrescribedDegeneration)
// node.getElementNodeValues().get(Node.NODAL_DEGENERATION);
// double d_aux = (double)
// dg.getRepresentation().getConstitutiveVariables().get(SlfCmBrittleCrackFilter.SDAMAGE);
//
// String label = node.getNode().getLabel();
// String lb2 = aux.getNode().getLabel();
//
// System.out.println("Nó: " + node.getNode().getLabel() + " Dano: " + d_aux);
//
// // Definição do nó de maior dano
// if (d_aux > d && !node.getNode().getLabel().equals(aux.getNode().getLabel()))
// {
// d = d_aux;
// node_direction = node;
// }
// }
//
// }
//
// System.out.println("\nNó de maior dano: " +
// node_direction.getNode().getLabel() + "cx:" +
// node_direction.getPoint().getX() + "cy:" + node_direction.getPoint().getY());
//
// System.out.println("Delta y: " + (node_direction.getPoint().getY() -
// aux.getPoint().getY()));
// System.out.println("Delta x: " + (node_direction.getPoint().getX() -
// aux.getPoint().getX()));
// System.out.println("Delta y/deltax: " + (node_direction.getPoint().getY() -
// aux.getPoint().getY()) / (node_direction.getPoint().getX() -
// aux.getPoint().getX()));
//
// double angle = (Math.atan2((node_direction.getPoint().getY() -
// aux.getPoint().getY()), (node_direction.getPoint().getX() -
// aux.getPoint().getX())));
//
// double new_angle = 0;
//
// if (angle >= 0) {
// new_angle = 0.5 * Math.PI - angle;
// } else if (angle < 0) {
// new_angle = 0.5 * Math.PI - (2.0 * Math.PI - Math.abs(angle));
// }
//
// IVector propagDirection = new IVector(3);
// System.out.println("ângulo: " + angle * 180 * Math.pow(Math.PI, -1));
// System.out.println("Novo ângulo: " + new_angle * 180 * Math.pow(Math.PI,
// -1));
// propagDirection.setElement(0, Math.sin(new_angle));
// propagDirection.setElement(1, Math.cos(new_angle));
// propagDirection.setElement(2, new_angle);
//
// return propagDirection;
//
// }
