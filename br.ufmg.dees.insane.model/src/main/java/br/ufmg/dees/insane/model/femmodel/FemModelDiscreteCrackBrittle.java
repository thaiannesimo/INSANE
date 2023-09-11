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
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.UnifiedConstitutiveModelFilter;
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

public class FemModelDiscreteCrackBrittle extends FemModel implements DiscreteCrack {

  /**
   * 
   */
  private static final long serialVersionUID = 1L;

  private ArrayList<UnidimensionalCohesiveElement> elementList = new ArrayList<UnidimensionalCohesiveElement>();
  private ArrayList<Element> elementErosionVerificationList = new ArrayList<Element>();

  /**
   * This integer informs the crack nucleation criteria 1 - damage 2 - phase-field
   */
  private int nucleationCriteria;

  /**
   * This integer informs the nucleation strategy 1 - maximum value 2 - average
   */
  private int nucleationStrategy;

  private double maxDamageErosion = 1.0;

  /**
   * This parameter informs the limit value that informs a crack nucleation
   */
  private double crackLimitValue;

  private int nodalCont = 0;
  private int elementCont = 0;
  private ArrayList<Node> crackNodes = new ArrayList<Node>();
  private ArrayList<ElementNode> newNodes = new ArrayList<ElementNode>();

  private ArrayList<Node> crackNodesPath = new ArrayList<Node>();

  private ArrayList<Node> newNodelsList = new ArrayList<Node>();

  private ArrayList<Node> secondDuplicationList = new ArrayList<Node>();

  private boolean singleCrack = true;

  private ElementNode maxDmgElmNode;

  private ArrayList<String> nucleationNode = new ArrayList<String>();

  private boolean isMaxDamageErosion = false;
  private boolean isMaxStrainErosion = false;
  private boolean isErosion2 = false;
  private int propagDirection = 1;
  private boolean cohesion = false;
  private double maxStrainErosion = 0.0;

  private ArrayList<Element> nodalCloudRedefinition = new ArrayList<Element>();
  private ArrayList<Element> nodalNewCloudRedefinition = new ArrayList<Element>();

  private IMatrix transformation;

  private double[] referenceAngle = { 90.0 };
  private boolean[] first = { true }; // variavel de controle para inicializacao do referenceAngle

  private Node[] previousNode;
  private Node[] currentNode;
  private Node[] nextNode;
  
  /**
   * List of elements that at least one node has already gone through the duplication process.
   */
  ArrayList<Element> withDuplicateNodeElementList = new ArrayList<Element>();

  @Override
  public void init() {
    // semelhante ao init() do FemModel com alteracao apenas na vinculacao do modelo
    // com o elemento TriangularDiscreteCrack ou QuadrilateralDiscreteCrack
    this.initKeys();
    ListIterator<Node> it = this.getNodesList().listIterator();
    while (it.hasNext()) {
      Node node = it.next();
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

    previousNode = new Node[nucleationNode.size()];
    currentNode = new Node[nucleationNode.size()];
    nextNode = new Node[nucleationNode.size()];

    referenceAngle = new double[nucleationNode.size()];
    first = new boolean[nucleationNode.size()];
    for (int i = 0; i < first.length; i++) {
      first[i] = true;
    }
  }

  public void update() throws Exception {
    super.update();

    if (singleCrack) {
      // verificao com 1 frente de trinca
      crackNodes = new ArrayList();
      boolean isCracked = this.nucleation();
      if (isCracked) {
        nodalDuplicationA(crackNodes);
      }
    } else {
      // verificao com multiplas frentes de trinca
      this.crackNodes = this.nodalCrackDefinition();
      this.nodalDuplication(crackNodes);
    }

    if (isMaxDamageErosion) {
      // erosao de elementos baseado no dano maximo
      this.computeElementErosionByMaxDamage();
    }

    if (isMaxStrainErosion) {
      // erosao de elementos baseado na deformaca maxima
      this.computeElementErosionByMaxStrain();
    }

    // erosao de elementos "pendurados" por um unico no
    if (isErosion2) {
      this.computeElementErosion2();
    }
    // elementErosionVerificationList = new ArrayList<Element>();
  }

  /**
   * This method check if the observed nodes is cracked and in case of crack add the cracked node in the crackNodesList
   * 
   * @return
   * @throws CloneNotSupportedException
   */
  public boolean nucleation() throws CloneNotSupportedException {
    boolean isCrack = false;
    for (int k = 0; k < nucleationNode.size(); k++) {
      Node node = this.getNode(nucleationNode.get(k));
      String nucleationNodeLabel = nucleationNode.get(k);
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
            }
          }
        }
      }
    }

    // for (int k = 0; k < secondDuplicationList.size(); k++) {
    // Node node = secondDuplicationList.get(k);
    // String nucleationNodeLabel = node.getLabel();
    // @SuppressWarnings("unchecked")
    // ArrayList<Element> nodalCloud = (ArrayList<Element>) node.getNodeValues().get(Node.CLOUD);
    // for (int i = 0; i < nodalCloud.size(); i++) {
    // Element e = nodalCloud.get(i);
    // ElementNode elmNode = e.getNode(nucleationNodeLabel);
    // if (elmNode != null) {
    // PrescribedDegeneration dg = (PrescribedDegeneration) elmNode.getElementNodeValues().get(Node.NODAL_DEGENERATION);
    // boolean crack = (Boolean) dg.getRepresentation().getConstitutiveVariables().get(SlfCmBrittleCrackFilter.SECOND_DUPLICATION);
    // if (crack) {
    // if (!crackNodes.contains(node)) {
    // crackNodes.add(node);
    // node.getNodeValues().put("Duplicated2", false);
    // }
    // }
    // }
    // }
    // }

    if (!crackNodes.isEmpty()) {
      isCrack = true;
    }
    return isCrack;
  }

  @SuppressWarnings("unchecked")
  public void nodalDuplicationA(ArrayList<Node> crackNodes) throws Exception {
    // Percorre a lista de nos trincados (crackNodes)
    Iterator<Node> iterator = crackNodes.iterator();
    int aux_cont = 0;
    while (iterator.hasNext()) {
      Node node = iterator.next();
      ArrayList<Element> nodalCloud = (ArrayList<Element>) node.getNodeValues().get(Node.CLOUD);
      ElementNode newElmNode = null;
      ElementNode originalElmNode = null;
      // buscando na nuvem do no do ElementNode que sera duplicado
      Iterator<Element> it = nodalCloud.iterator();
      while (it.hasNext()) {
        Element element = it.next();
        originalElmNode = element.getNode(node.getLabel());
        // Duplicando o no
        if (originalElmNode != null && originalElmNode.getNode().getLabel().equals(node.getLabel())) {
          if (!node.nodeValuesContainsKey("Duplicated") || !(boolean) node.getNodeValues().get("Duplicated")) {
            nodalCont += 1;
            String newlabel = String.valueOf(nodalCont);
            newElmNode = nodalCopy(originalElmNode, newlabel);
            addNewNodeInModel(newElmNode.getNode());

            newElmNode.getNode().getNodeValues().put("Duplicated", true);
            originalElmNode.getNode().getNodeValues().put("Duplicated", true);

            if (newElmNode != null && !originalElmNode.getNodeValues().containsKey("Duplicated2")) {
              currentNode[aux_cont] = originalElmNode;
              nextNodeDuplicate(newElmNode, originalElmNode, aux_cont);
            }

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
            incidenceRedefinition(element, newElmNode, originalElmNode, this.previousNode[aux_cont], this.currentNode[aux_cont], this.nextNode[aux_cont]);
          } else {
            incidenceRedefinition2(element, newElmNode, originalElmNode, aux_cont);
          }
        }

        // adicionando o elemento para a lista de verificacao da erosao
        if (!elementErosionVerificationList.contains(element)) {
          elementErosionVerificationList.add(element);
        }
      }

      this.previousNode[aux_cont] = originalElmNode;
      this.currentNode[aux_cont] = this.nextNode[aux_cont];

      // redefini��o das nuvens
      cloudRedefinition(nodalCloudRedefinition, node);
      cloudRedefinition(nodalNewCloudRedefinition, newElmNode.getNode());

      nodalCloudRedefinition = new ArrayList<Element>();
      nodalNewCloudRedefinition = new ArrayList<Element>();

      aux_cont += 1;
    }
    nodesListRedefinition();
  }

  // identifica o proximo no a ser duplicado
  @SuppressWarnings("unchecked")
  public void nextNodeDuplicate(ElementNode newElmNode, ElementNode originalElmNode, int index) {
    ArrayList<Element> nodalCloud = (ArrayList<Element>) newElmNode.getNode().getNodeValues().get(Node.CLOUD);

    // definindo a matriz de transformacao
    IMatrix rotationMatrix = null;
    // direcao de propagacao segundo a matriz de transformacao (modelo constitutivo)
    if (propagDirection == 1) {
      rotationMatrix = getPropagationDirectionByTransformationMatrix(nodalCloud, newElmNode);
    }
    // dire��o de propagacao do dano com base no no vizinho de maior dano
    else if (propagDirection == 2) {
      rotationMatrix = getPropagationDirectionByMaxDamage(nodalCloud, originalElmNode, index);
    }
    // direcao de propagacao do dano com base no no vizinho de maior tensao
    // principal
    else if (propagDirection == 3) {
      rotationMatrix = getPropagationDirectionByMaxStress(nodalCloud, newElmNode, index);
    }
    // direcao de propagacao do dano com base na direcao principal
    else if (propagDirection == 4) {
      rotationMatrix = getPropagationDirectionByPrincipalDirection(nodalCloud, newElmNode);
    } else {
      rotationMatrix = new IMatrix(3, 3);
      rotationMatrix.setIdentity();
    }

    Node nextNode = null;

    if (propagDirection == 1 || propagDirection == 4) {
      double sen_aux = rotationMatrix.getElement(0, 1);
      double cos_aux = rotationMatrix.getElement(0, 0);

      double angle_aux = this.getAngle(sen_aux, cos_aux);
      System.out.println("angle_aux: " + angle_aux);

      double sen_ref = cos_aux;
      double cos_ref = -sen_aux;

      double angle_ref = this.getAngle(sen_ref, cos_ref);

      System.out.println("angle_ref: " + angle_ref + " Seno de refer�ncia: " + sen_ref + "Cosseno refer�ncia: " + cos_ref);

      double dif_sen = 1.0;
      double dif_cos = 1.0;
      double dif_angle = 360.0;

      nextNode = null;

      ArrayList<ElementNode> conectedNodes = getConnectedNodes(nodalCloud, originalElmNode);
      // Percorre os nos do elemento
      for (int j = 0; j < conectedNodes.size(); j++) {
        ElementNode n = conectedNodes.get(j);
        String label = n.getLabel();

        if (!label.equals(originalElmNode.getLabel())) {
          if (!label.equals(newElmNode.getNode().getLabel())) {

            double deltaX = n.getX() - originalElmNode.getX();
            double deltaY = n.getY() - originalElmNode.getY();
            double h = Math.sqrt(Math.pow(deltaX, 2) + Math.pow(deltaY, 2));
            double sen = deltaY / h;
            double cos = deltaX / h;
            double angle = this.getAngle(deltaY, deltaX);
            System.out.println("N� " + n.getLabel() + " Seno: " + sen + "Cosseno: " + cos + " angle:" + angle);

            if (Math.abs(cos - cos_ref) < Math.abs(dif_cos) && Math.abs(sen - sen_ref) < Math.abs(dif_sen) && Math.abs(angle - angle_ref) < Math.abs(dif_angle)) {
              nextNode = n;
              dif_sen = sen - sen_ref;
              dif_cos = cos - cos_ref;
              dif_angle = angle - angle_ref;
              System.out.println("dif_sen: " + dif_sen + " dif_cos: " + dif_cos + " dif_angle: " + dif_angle);
            }
            // else {
            // if (nextNode == null) {
            // nextNode = maxDmgElmNode.getNode();
            // }
            // }
          }
        }
      }

    } else if (propagDirection == 2 || propagDirection == 3) {
      nextNode = maxDmgElmNode.getNode();
    }

    int cont = 0;

    for (int i = 0; i < nucleationNode.size(); i++) {
      if (nucleationNode.get(i).equals(originalElmNode.getLabel())) {
        cont = i;
      }
    }

    nucleationNode.set(cont, nextNode.getLabel());
    this.nextNode[cont] = nextNode;

    // Setar aqui a matriz de transformacao baseada nos nos
    // Setar tambem a matriz previous e current

    double dx = nextNode.getX() - originalElmNode.getX();
    double dy = nextNode.getY() - originalElmNode.getY();

    double angle = this.getAngle(dy, dx);
    double rad = angle * Math.PI / 180.0;

    double s = Math.sin(rad);
    double c = Math.cos(rad);

    IMatrix transformation = new IMatrix(3, 3);
    transformation.setElement(0, 0, c);
    transformation.setElement(0, 1, s);
    transformation.setElement(1, 0, -s);
    transformation.setElement(1, 1, c);
    transformation.setElement(2, 2, 1.0);
    this.transformation = transformation;

    System.out.println("Pr�ximo n� a duplicar: " + nextNode.getLabel());
  }

  @SuppressWarnings("unlikely-arg-type")
  private ArrayList<ElementNode> getConnectedNodes(ArrayList<Element> nodalCloud, ElementNode originalElmNode) {
    ArrayList<ElementNode> conectedNodes = new ArrayList<ElementNode>();
    for (int i = 0; i < nodalCloud.size(); i++) {
      Element elm = nodalCloud.get(i);
      ArrayList<ElementNode> incidence = elm.getIncidence();
      int size = incidence.size();
      int indexON = incidence.indexOf(originalElmNode);
      ElementNode prevN = null;
      ElementNode nextN = null;
      if (indexON == 0) {
        prevN = incidence.get(size - 1);
        nextN = incidence.get(indexON + 1);
      } else if (indexON == (size - 1)) {
        prevN = incidence.get(indexON - 1);
        nextN = incidence.get(0);
      } else {
        prevN = incidence.get(indexON - 1);
        nextN = incidence.get(indexON + 1);
      }

      if (!conectedNodes.contains(prevN)) {
        conectedNodes.add(prevN);
      }
      if (!conectedNodes.contains(nextN)) {
        conectedNodes.add(nextN);
      }
    }

    return conectedNodes;
  }

  private void incidenceRedefinition(Element element, ElementNode newElmNode, ElementNode originalElmNode, Node previousCrakcTip, Node curretCrakcTip, Node nextCrakcTip) {
    ArrayList<ElementNode> incidence = element.getIncidence();

    // Redefinindo a incidencia apos a duplicacao
    // calculando as coordenadas do baricentro do elemento
    // ------------------------------------------------------------------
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
    // ------------------------------------------------------------------

    IVector centroidCoordsRot = getRotatedCoordinates(originalElmNode.getNode().getPoint().toVector(), centroidCoords, transformation);
    IVector nodeCoordsRot = getRotatedCoordinates(originalElmNode.getNode().getPoint().toVector(), newElmNode.getNode().getPoint().toVector(), transformation);

    double cx_rot = centroidCoordsRot.getElement(0);
    double cy_rot = centroidCoordsRot.getElement(1);
    double coordX_node = nodeCoordsRot.getElement(0);
    double coordY_node = nodeCoordsRot.getElement(1);

    if (cx_rot < coordX_node && previousCrakcTip != null) {
      centroidCoordsRot = getRotatedCoordinates(newElmNode.getNode().getPoint().toVector(), centroidCoords, getRotationMatrix(previousCrakcTip, curretCrakcTip));
      cx_rot = centroidCoordsRot.getElement(0);
      cy_rot = centroidCoordsRot.getElement(1);
    } else {

    }

    if (cy_rot > coordY_node) {
      // remove da incidencia do elemento o no original e adiciona o novo no
      element.setChangeNode(originalElmNode, newElmNode);
      nodalCloudRedefinition.add(element);
    } else {
      nodalNewCloudRedefinition.add(element);
    }

  }

  private IMatrix getRotationMatrix(Node previousNode, Node curretNode) {
    double dx = curretNode.getX() - previousNode.getX();
    double dy = curretNode.getY() - previousNode.getY();

    double angle = this.getAngle(dy, dx);
    double rad = -angle * Math.PI / 180.0;

    double s = Math.sin(rad);
    double c = Math.cos(rad);

    IMatrix rotation = new IMatrix(3, 3);
    rotation.setElement(0, 0, c);
    rotation.setElement(0, 1, -s);
    rotation.setElement(1, 0, s);
    rotation.setElement(1, 1, c);
    rotation.setElement(2, 2, 1.0);

    return rotation;
  }

  private void incidenceRedefinition2(Element element, ElementNode newElmNode, ElementNode originalElmNode, int index) {
    ArrayList<ElementNode> incidence = element.getIncidence();

    // Redefinindo a incidencia apos a duplicacao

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

    // definindo a matriz de transformacao
    IMatrix rotationMatrix = null;
    ArrayList<Element> nodalCloud = (ArrayList<Element>) originalElmNode.getNode().getNodeValues().get(Node.CLOUD);
    // direcao de propagacao segundo a matriz de transformacao (modelo
    // constitutivo)
    if (propagDirection == 1) {
      rotationMatrix = getPropagationDirectionByTransformationMatrix(nodalCloud, originalElmNode);
    }
    // direcao de propagacao do dano com base no no vizinho de maior dano
    else if (propagDirection == 2) {
      rotationMatrix = getPropagationDirectionByMaxDamage(nodalCloud, originalElmNode, index);
    }
    // direcao de propagacao do dano com base no no vizinho de maior tensao
    // principal
    else if (propagDirection == 3) {
      rotationMatrix = getPropagationDirectionByMaxStress(nodalCloud, originalElmNode, index);
    }
    // direcao de propagacao do dano com base na direcao principal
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
      // remove da incidencia do elemento o no original e adiciona o novo no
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

    // verifica se apos a redefinicao da nuvem o no ficou sem elementos asoociados a ele.
    // neste caso o no nao tem incidencia em elemento nenhum da malha e deve ser removido do modelo
    if (((ArrayList<Element>) node.getNodeValues().get(Node.CLOUD)).isEmpty()) {
      this.getNodesList().remove(node);
    }

    if (((ArrayList<Element>) node.getNodeValues().get(Node.CLOUD)).isEmpty()) {
      // this.getNodesList().remove(node);
      this.remove(node);

    }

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
    // for (int i = 0; i < crackNodes.size(); i++) {
    // Node node = crackNodes.get(i);
    // if (((ArrayList<Element>) node.getNodeValues().get(Node.CLOUD)).isEmpty()) {
    // this.getNodesList().remove(node);
    // }
    // }
    // for (int i = 0; i < newNodelsList.size(); i++) {
    // Node node = newNodelsList.get(i);
    // if (((ArrayList<Element>) node.getNodeValues().get(Node.CLOUD)).isEmpty()) {
    // this.getNodesList().remove(node);
    // }
    // }
    //
    // for (int i = 0; i < crackNodesPath.size(); i++) {
    // Node node = crackNodesPath.get(i);
    // if (((ArrayList<Element>) node.getNodeValues().get(Node.CLOUD)).isEmpty()) {
    // this.getNodesList().remove(node);
    // }
    // }
  }

  private void crackTipDefinition(String currentNodeCrackTipLabel, String newNodeCrackTipLabel) {
    for (int i = 0; i < nucleationNode.size(); i++) {
      if (currentNodeCrackTipLabel.equals(newNodeCrackTipLabel)) {
        nucleationNode.set(i, newNodeCrackTipLabel);
      }
    }
  }

  // percorre a lista de nos do modelo e adiciona os nos trincados a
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

  public void nodalDuplication(ArrayList<Node> crackNodes) throws Exception {
    int nNewLabel = nodalCont;
    int nlabelCohesiveElm = elementCont;
    ArrayList<Node> newNodelsList = new ArrayList<Node>();
    boolean nextNodeDefined = false;

    // Percorre a lista de nos trincados (crackNodes)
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

          System.out.println("Duplicando o n�: " + aux.getNode().getLabel() + " Novo n�: " + newElmnode.getNode().getLabel());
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

        // direcao de propagacao segundo a matriz de transformacao (modelo constitutivo)
        if (propagDirection == 1) {
          rotationMatrix = getPropagationDirectionByTransformationMatrix(nodalCloud, aux);
        }
        // direcao de propagacao do dano com base no no vizinho de maior dano
        else if (propagDirection == 2) {
          rotationMatrix = getPropagationDirectionByMaxDamage(nodalCloud, aux, 0);
        }
        // direcao de propagacao do dano com base no no vizinho de maior tensao
        // principal
        else if (propagDirection == 3) {
          rotationMatrix = getPropagationDirectionByMaxStress(nodalCloud, aux, 0);
        }
        // direcao de propagacao do dano com base na direcao principal
        else if (propagDirection == 4) {
          rotationMatrix = getPropagationDirectionByPrincipalDirection(nodalCloud, aux);
        }

        IVector centroidCoordsRot = getRotatedCoordinates(centroidCoords, rotationMatrix);
        IVector nodeCoordsRot = getRotatedCoordinates(aux.getNode().getPoint().toVector(), rotationMatrix);

        double cx_rot = centroidCoordsRot.getElement(0);
        double coordX_node = nodeCoordsRot.getElement(0);

        if (cx_rot > coordX_node) {
          element.setNewNode(newElmnode, index);
          if (!contains(newNodelsList, newElmnode.getNode())) {
            newNodelsList.add(newElmnode.getNode());
          }
          cloudRedefinition.add(element);

          if (!elementErosionVerificationList.contains(element)) {
            elementErosionVerificationList.add(element);
          }

        } else if (cx_rot < coordX_node) {
          newCloudRedefinition.add(element);
          if (!elementErosionVerificationList.contains(element)) {
            elementErosionVerificationList.add(element);
          }
        }

      }
      // fim: percorre os elementos da nuvem do no

      if (singleCrack && !nextNodeDefined) {
        nextNodeDefined = true;
      }
      newNodes.add(newElmnode);

      // redefinicao das nuvens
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
    }

    // adicionando os novos nos no modelo
    for (int i = 0; i < newNodelsList.size(); i++) {
      this.getNodesList().add(newNodelsList.get(i));
      crackNodes.add(newNodelsList.get(i));
    }
  }

  // calcula a erosao com base na deformacao maxima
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

        // redefine a nuvem dos nos que ficaram
        // --------------------------------------------------------------
        for (int k = 0; k < incidence.size(); k++) {
          Node n = incidence.get(k).getNode();
          ArrayList<Element> nodalCloud = (ArrayList<Element>) n.getNodeValues().get(Node.CLOUD);
          nodalCloud.remove(elm);
        }

        // verifica se os nos associados ao elemento que foi erodido
        // permaneceram ou deve ser removidos tambem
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
      // remove os nos "soltos" (nos sem elemento)
      for (int k = 0; k < removeNodeList.size(); k++) {
        System.out.println("Removendo o n�:" + removeNodeList.get(k).getLabel());
        this.getNodesList().remove(removeNodeList.get(k));
      }

      for (int i1 = 0; i1 < this.getNodesList().size(); i1++) {
        Node node = this.getNodesList().get(i1);
        ArrayList<Element> cloud = (ArrayList<Element>) node.getNodeValues().get(Node.CLOUD);
        if (cloud.isEmpty()) {
          System.out.println("Removendo o n�:" + node.getLabel());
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

  // calcula a erosao com base no dano maximo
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
        System.out.println("Node:" + elmNode.getNode().getLabel() + " Dano:" + d);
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

        // redefine a nuvem dos nos que ficaram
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

        // verifica se os nos associados ao elemento que foi erodido
        // permaneceram ou deve ser removidos tambem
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
      // remove os nos "soltos" (nos sem elemento)
      for (int k = 0; k < removeNodeList.size(); k++) {
        System.out.println("Removendo o n�:" + removeNodeList.get(k).getLabel());
        if (removeNodeList.get(k).getLabel().equals("118")) {
          int a = 0;
        }
        this.getNodesList().remove(removeNodeList.get(k));
      }

      for (int i1 = 0; i1 < this.getNodesList().size(); i1++) {
        Node node = this.getNodesList().get(i1);
        ArrayList<Element> cloud = (ArrayList<Element>) node.getNodeValues().get(Node.CLOUD);
        if (cloud.isEmpty()) {
          System.out.println("Removendo o no:" + node.getLabel());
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

  // calcula a eros�o de elementos "pendurados por um �nico n�"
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

        // redefine a nuvem dos n�s que ficaram
        // --------------------------------------------------------------
        for (int k = 0; k < incidence.size(); k++) {

          Node n = incidence.get(k).getNode();
          ArrayList<Element> nodalCloud = (ArrayList<Element>) n.getNodeValues().get(Node.CLOUD);
          nodalCloud.remove(elm);
        }

        // verifica se os n�s associados ao elemento que foi erodido
        // permaneceram ou deve ser removido tamb�m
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

      // remove os n�s "soltos" (n�s sem elemento)
      for (int k = 0; k < removeNodeList.size(); k++) {
        System.out.println("Removendo o n�:" + removeNodeList.get(k).getLabel());
        this.getNodesList().remove(removeNodeList.get(k));
      }

    }

    for (int i = 0; i < aux_list.size(); i++) {
      elementErosionVerificationList.remove(aux_list.get(i));
    }

    aux_list = new ArrayList<Element>();

  }

  // calcula a matriz de rota��o para propaga��o da trinca segundo a
  // matriz de transforma��o (modelo constitutivo)
  private IMatrix getPropagationDirectionByMaxDamage(ArrayList<Element> nodalCloud, ElementNode originalElmNode, int index) {
    maxDmgElmNode = getMaxDamageElmNode(nodalCloud, originalElmNode, index);

    double deltaX = maxDmgElmNode.getNode().getX() - originalElmNode.getNode().getX();
    double deltaY = maxDmgElmNode.getNode().getY() - originalElmNode.getNode().getY();

    double h = Math.sqrt(deltaX * deltaX + deltaY * deltaY);
    double sen = deltaY / h;
    double cos = deltaX / h;

    System.out.println("\nSeno: " + sen + " Coseno: " + cos);

    IMatrix rotationMatrix = new IMatrix(3, 3);
    rotationMatrix.setElement(0, 0, cos);
    rotationMatrix.setElement(0, 1, sen);
    rotationMatrix.setElement(1, 0, -sen);
    rotationMatrix.setElement(1, 1, cos);
    rotationMatrix.setElement(2, 2, 1.0);

    return rotationMatrix;
  }

  // calcula a matriz de rota��o para propaga��o da trinca segundo a
  // o n� vizinho de maior dano
  private IMatrix getPropagationDirectionByMaxStress(ArrayList<Element> nodalCloud, ElementNode originalElmNode, int index) {
    maxDmgElmNode = getMaxStressElmNode(nodalCloud, originalElmNode, index);

    double deltaX = maxDmgElmNode.getNode().getX() - originalElmNode.getNode().getX();
    double deltaY = maxDmgElmNode.getNode().getY() - originalElmNode.getNode().getY();

    double h = Math.sqrt(deltaX * deltaX + deltaY * deltaY);
    double sen = deltaY / h;
    double cos = deltaX / h;

    System.out.println("\nSeno: " + sen + " Coseno: " + cos);

    IMatrix rotationMatrix = new IMatrix(3, 3);
    rotationMatrix.setElement(0, 0, cos);
    rotationMatrix.setElement(0, 1, sen);
    rotationMatrix.setElement(1, 0, -sen);
    rotationMatrix.setElement(1, 1, cos);
    rotationMatrix.setElement(2, 2, 1.0);

    return rotationMatrix;
  }

  // calcula a matriz de rota��o para de propaga��o da trinca segundo a
  // dire��o principal
  private IMatrix getPropagationDirectionByPrincipalDirection(ArrayList<Element> nodalCloud, ElementNode elmNode) {
    PrescribedDegeneration dg = (PrescribedDegeneration) elmNode.getElementNodeValues().get(Node.NODAL_DEGENERATION);
    IVector principalD = (IVector) dg.getRepresentation().getConstitutiveVariables().get("PrincipalDirection");

    double senAux = principalD.getElement(0);
    double cosAux = principalD.getElement(1);

    double sen = -cosAux;
    double cos = senAux;

    IMatrix rotationMatrix = new IMatrix(3, 3);
    rotationMatrix.setElement(0, 0, cos);
    rotationMatrix.setElement(0, 1, sen);
    rotationMatrix.setElement(1, 0, -sen);
    rotationMatrix.setElement(1, 1, cos);
    rotationMatrix.setElement(2, 2, 1.0);

    return rotationMatrix;
  }

  // calcula a matriz de tranforma��o para de propaga��o da trinca segundo a
  // o n� vizinho de maior tens�o principal
  private IMatrix getPropagationDirectionByTransformationMatrix(ArrayList<Element> nodalCloud, ElementNode elmNode) {
    PrescribedDegeneration dg = (PrescribedDegeneration) elmNode.getElementNodeValues().get(Node.NODAL_DEGENERATION);
    IVector direction = (IVector) dg.getRepresentation().getConstitutiveVariables().get(UnifiedConstitutiveModelFilter.DIRECTION_COSINES);

    double senAux = direction.getElement(1);
    double cosAux = direction.getElement(0);

    // double sen = -cosAux;
    // double cos = senAux;
    double sen = -senAux;
    double cos = cosAux;

    System.out.println("\nSeno: " + sen + " Coseno: " + cos);

    IMatrix rotationMatrix = new IMatrix(3, 3);
    rotationMatrix.setElement(0, 0, cos);
    rotationMatrix.setElement(0, 1, sen);
    rotationMatrix.setElement(1, 0, -sen);
    rotationMatrix.setElement(1, 1, cos);
    rotationMatrix.setElement(2, 2, 1.0);

    return rotationMatrix;
  }

  @SuppressWarnings("unchecked")
  private ElementNode getMaxDamageElmNode(ArrayList<Element> nodalCloud, ElementNode originalElmNode, int index) {
    System.out.println("Ponta da trinca: " + originalElmNode.getNode().getLabel());
    double d = 0.0;
    double aux_angle = 0;
    ElementNode node_direction = null;

    ArrayList<ElementNode> connectedNodes = this.getConnectedNodes(nodalCloud, originalElmNode);
    for (int j = 0; j < connectedNodes.size(); j++) {
      ElementNode node = connectedNodes.get(j);

      if (node.getLabel().equals("400")) {
        int i = 0;
      }

      double deltaY = (node.getPoint().getY() - originalElmNode.getPoint().getY());
      double deltaX = (node.getPoint().getX() - originalElmNode.getPoint().getX());
      double angle = getAngle(deltaY, deltaX);
      double deltaAngle = 90.0;

      double teta = 0.0;

      if (first[index]) {
        referenceAngle[index] = angle;
        teta = referenceAngle[index];
      } else {
        teta = referenceAngle[index];
      }

      // rever estas compara��es pois teta-deltaangle pode ser negativo
      // deve-se fazer a compara��o em rela��o a limite superiro teta1 = teta+ deltaangle
      // e limite inferiro teta2 = teta + deltaangle

      // os teta 1 e teta 2 devem verificar todas aspossibilidades de valores de angulos, positivos e negativos
      // e em caso de angulos negativos deve-se converter para angulos positivos.
      double teta1 = teta + deltaAngle;
      if (teta1 > 360) {
        teta1 = teta1 - 360.0;
      }
      double teta2 = teta - deltaAngle;
      if (teta2 < 0) {
        teta2 = teta2 + 360.0;
      }

      // definição da estratégia de nucleação que pode ser
      // por média dos valores de dano nos nós, ou simplesmente pelo valor do dano máximo
      double d_aux = 0.0;
      if (nucleationStrategy == 1) {
        d_aux = this.getNodalDamageAverage(node);
      } else if (nucleationStrategy == 2) {
        d_aux = this.getNodalDamageMax(node);
      } else {
        d_aux = this.getNodalDamageAverage(node);
      }

      System.out.println("N�: " + node.getNode().getLabel() + " Dano: " + d_aux);

      // Defini��o do n� de maior dano
      // if (d_aux > d && !node.getNode().getLabel().equals(originalElmNode.getNode().getLabel()) && !node.nodeValuesContainsKey("Duplicated")) {
      // d = d_aux;
      // node_direction = node;
      // aux_angle = angle;
      // }

      // propagacao 1o quadrante
      if ((angle >= 0.0 && angle < 90.0)) {
        if ((angle >= 0 && angle <= teta1) || (angle >= teta2 && angle <= 360.0)) {
          // Defini��o do n� de maior dano
          if (d_aux > d && !node.getNode().getLabel().equals(originalElmNode.getNode().getLabel()) && !node.nodeValuesContainsKey("Duplicated")) {
            d = d_aux;
            node_direction = node;
            aux_angle = angle;
          }
        }
      }

      // propagacao 2o quadrante
      if ((angle >= 90.0 && angle < 180.0)) {
        if ((angle >= teta2 && angle <= teta1)) {
          // Defini��o do n� de maior dano
          if (d_aux > d && !node.getNode().getLabel().equals(originalElmNode.getNode().getLabel()) && !node.nodeValuesContainsKey("Duplicated")) {
            d = d_aux;
            node_direction = node;
            aux_angle = angle;
          }
        }
      }

      // propagacao 3o quadrante (igual ao 2o)
      if ((angle >= 180.0 && angle < 270.0)) {
        if ((angle > teta2 && angle < teta1)) {
          // Defini��o do n� de maior dano
          if (d_aux > d && !node.getNode().getLabel().equals(originalElmNode.getNode().getLabel()) && !node.nodeValuesContainsKey("Duplicated")) {
            d = d_aux;
            node_direction = node;
            aux_angle = angle;
          }
        }
      }

      // propagacao 4o quadrante
      if ((angle >= 270.0 && angle < 360.0)) {
        if ((angle >= teta2 && angle <= 360.0) || (angle >= 0 && angle <= 90.0) && (angle <= teta1)) {
          // Defini��o do n� de maior dano
          if (d_aux > d && !node.getNode().getLabel().equals(originalElmNode.getNode().getLabel()) && !node.nodeValuesContainsKey("Duplicated")) {
            d = d_aux;
            node_direction = node;
            aux_angle = angle;
          }
        }
      }

    }

    // IF da exceção: caso não tenha sido selecionado nenhum nó,
    // este IF evita que node_direction seja nulo, entretanto pode fazer com que a trinca sofra desvio
    // if(node_direction==null) {
    // for (int j = 0; j < connectedNodes.size(); j++) {
    // ElementNode node = connectedNodes.get(j);
    //
    // double deltaY = (node.getPoint().getY() - originalElmNode.getPoint().getY());
    // double deltaX = (node.getPoint().getX() - originalElmNode.getPoint().getX());
    // double angle = getAngle(deltaY, deltaX);
    //
    // double d_aux = 0.0;
    // if(nucleationStrategy==1) {
    // d_aux = this.getNodalDamageAverage(node);
    // }else if(nucleationStrategy==2){
    // d_aux = this.getNodalDamageMax(node);
    // } else {
    // d_aux = this.getNodalDamageAverage(node);
    // }
    //
    // // Definicao Nó de maior dano
    // if (d_aux > d && !node.getNode().getLabel().equals(originalElmNode.getNode().getLabel()) && !node.nodeValuesContainsKey("Duplicated")) {
    // d = d_aux;
    // node_direction = node;
    // aux_angle = angle;
    // }
    // }
    // System.out.println("ZZZZZZZZZZZZZZZZZZZ");
    // }

    System.out.println("Nova ponta da trinca: " + node_direction.getNode().getLabel() + " Dano: " + d);

    if (first[index]) {
      first[index] = false;
    }

    referenceAngle[index] = aux_angle;

    System.out.println("\nN� de maior dano: " + node_direction.getNode().getLabel() + " coord_x:" + node_direction.getPoint().getX() + " coord_y:" + node_direction.getPoint().getY());
    System.out.println("Delta y: " + (node_direction.getPoint().getY() - originalElmNode.getPoint().getY()));
    System.out.println("Delta x: " + (node_direction.getPoint().getX() - originalElmNode.getPoint().getX()));
    System.out.println("Delta y/deltax: " + (node_direction.getPoint().getY() - originalElmNode.getPoint().getY()) / (node_direction.getPoint().getX() - originalElmNode.getPoint().getX()));

    return node_direction;
  }

  @SuppressWarnings("unchecked")
  private double getNodalDamageAverage(ElementNode elmNode) {
    Node node = elmNode.getNode();
    int n_cont = 0;
    double d_total = 0;
    ArrayList<Element> nodalCloud = (ArrayList<Element>) node.getNodeValues().get(Node.CLOUD);
    for (int i = 0; i < nodalCloud.size(); i++) {
      Element elm = nodalCloud.get(i);
      ElementNode en = elm.getNode(node.getLabel());
      PrescribedDegeneration dg = (PrescribedDegeneration) en.getElementNodeValues().get(Node.NODAL_DEGENERATION);
      d_total += ((double) dg.getRepresentation().getConstitutiveVariables().get(SlfCmBrittleCrackFilter.SDAMAGE));
      n_cont++;
    }
    double d_average = ((double) (d_total / n_cont));
    return d_average;
  }

  @SuppressWarnings("unchecked")
  private double getNodalDamageMax(ElementNode elmNode) {
    Node node = elmNode.getNode();
    double d_max = 0;
    ArrayList<Element> nodalCloud = (ArrayList<Element>) node.getNodeValues().get(Node.CLOUD);
    for (int i = 0; i < nodalCloud.size(); i++) {
      Element elm = nodalCloud.get(i);
      ElementNode en = elm.getNode(node.getLabel());
      PrescribedDegeneration dg = (PrescribedDegeneration) en.getElementNodeValues().get(Node.NODAL_DEGENERATION);
      double d_aux = ((double) dg.getRepresentation().getConstitutiveVariables().get(SlfCmBrittleCrackFilter.SDAMAGE));
      if (d_aux > d_max) {
        d_max = d_aux;
      }
    }
    return d_max;
  }

  private IVector getRotatedCoordinates(IVector coords, IMatrix rotationMatrix) {
    IVector localCoords = rotationMatrix.mul(coords);
    return localCoords;
  }

  private IVector getRotatedCoordinates(IVector refCoords, IVector coords, IMatrix rotationMatrix) {
    // translacao em rela��o ao n� de referencia que � o duplicado
    double ax = coords.getElement(0) - refCoords.getElement(0);
    double ay = coords.getElement(1) - refCoords.getElement(1);
    double az = coords.getElement(2) - refCoords.getElement(2);

    IVector coordsTranlated = new IVector(3);
    coordsTranlated.setElement(0, ax);
    coordsTranlated.setElement(1, ay);
    coordsTranlated.setElement(2, az);

    double angle = this.getAngle(rotationMatrix.getElement(0, 1), rotationMatrix.getElement(0, 0));
    double rad = -angle * Math.PI / 180.0;
    double s = Math.sin(rad);
    double c = Math.cos(rad);

    IMatrix rotation = new IMatrix(3, 3);
    rotation.setElement(0, 0, c);
    rotation.setElement(0, 1, -s);
    rotation.setElement(1, 0, s);
    rotation.setElement(1, 1, c);
    rotation.setElement(2, 2, 1.0);

    IVector localCoords = rotation.mul(coordsTranlated);
    return localCoords;
  }

  private double getAngle(double deltaY, double deltaX) {
    double angle = 0.0;
    if (deltaX >= 0 && deltaY >= 0) {
      angle = Math.atan(deltaY / deltaX);
    } else if (deltaX <= 0 && deltaY >= 0) {
      angle = Math.PI - Math.abs(Math.atan(deltaY / deltaX));
      // angle = ath.abs(Math.atan(deltaY / deltaX)) + Math.PI; livia
    } else if (deltaX <= 0 && deltaY <= 0) {
      angle = Math.abs(Math.atan(deltaY / deltaX)) + Math.PI;
    } else if (deltaX >= 0 && deltaY <= 0) {
      angle = Math.atan(deltaY / deltaX) + 2.0 * Math.PI;
      ;
    }
    return angle * 180.0 / Math.PI;
  }

  private ElementNode getMaxStressElmNode(ArrayList<Element> nodalCloud, ElementNode originalElmNode, int index) {
    System.out.println("Ponta da trinca: " + originalElmNode.getNode().getLabel());
    double s = 0.0;
    double aux_angle = 0;
    ElementNode node_direction = null;

    ArrayList<ElementNode> connectedNodes = this.getConnectedNodes(nodalCloud, originalElmNode);
    for (int j = 0; j < connectedNodes.size(); j++) {
      ElementNode node = connectedNodes.get(j);

      double deltaY = (node.getPoint().getY() - originalElmNode.getPoint().getY());
      double deltaX = (node.getPoint().getX() - originalElmNode.getPoint().getX());
      double angle = getAngle(deltaY, deltaX);
      double deltaAngle = 90.0;

      if (first[index]) {
        referenceAngle[index] = angle;
        first[index] = false;
      }

      if ((angle > (referenceAngle[index] - deltaAngle) && angle < (referenceAngle[index] + deltaAngle))) {
        double s_aux = this.getNodalStressAverage(node);

        System.out.println("N�: " + node.getNode().getLabel() + " Stress: " + s_aux);

        // Defini��o do n� de maior dano
        if (s_aux > s && !node.getNode().getLabel().equals(originalElmNode.getNode().getLabel()) && !node.nodeValuesContainsKey("Duplicated")) {
          s = s_aux;
          node_direction = node;
          aux_angle = angle;

        }
      }
    }

    // }

    // if(node_direction==null) {
    // for (int i = 0; i < nodalCloud.size(); i++) {
    // Element elm = nodalCloud.get(i);
    //
    // System.out.println("Elemento: " + elm.getLabel());
    //
    // // Percorre os n�s do elemento
    // for (int j = 0; j < elm.getIncidence().size(); j++) {
    // ElementNode node = elm.getIncidence().get(j);
    // PrescribedDegeneration dg = (PrescribedDegeneration) node.getElementNodeValues().get(Node.NODAL_DEGENERATION);
    //
    // double deltaY = (node.getPoint().getY() - originalElmNode.getPoint().getY());
    // double deltaX = (node.getPoint().getX() - originalElmNode.getPoint().getX());
    // // double angle = Math.atan2(deltaY, deltaX);
    // double angle = getAngle(deltaY, deltaX);
    // double ref = 120.0;
    //
    // if(first[index]) {
    // referenceAngle[index] = angle;
    // first[index] = false;
    // }
    //
    // if (angle > (referenceAngle[index] - ref) && angle < (referenceAngle[index] + ref)) {
    //
    // //double d_aux = (double) dg.getRepresentation().getConstitutiveVariables().get(SlfCmBrittleCrackFilter.SDAMAGE);
    // double d_aux = this.getNodalDamageAverage(node);
    //
    // String label = node.getNode().getLabel();
    // String lb2 = originalElmNode.getNode().getLabel();
    // System.out.println("N�: " + node.getNode().getLabel() + " Dano: " + d_aux);
    //
    // // Defini��o do n� de maior dano
    // if (d_aux > d && !node.getNode().getLabel().equals(originalElmNode.getNode().getLabel()) && !node.nodeValuesContainsKey("Duplicated")) {
    // d = d_aux;
    // node_direction = node;
    // aux_angle = angle;
    // }
    // }
    // }
    // }
    // }

    referenceAngle[index] = aux_angle;

    System.out.println("\nN� de maior dano: " + node_direction.getNode().getLabel() + " coord_x:" + node_direction.getPoint().getX() + " coord_y:" + node_direction.getPoint().getY());
    System.out.println("Delta y: " + (node_direction.getPoint().getY() - originalElmNode.getPoint().getY()));
    System.out.println("Delta x: " + (node_direction.getPoint().getX() - originalElmNode.getPoint().getX()));
    System.out.println("Delta y/deltax: " + (node_direction.getPoint().getY() - originalElmNode.getPoint().getY()) / (node_direction.getPoint().getX() - originalElmNode.getPoint().getX()));

    return node_direction;

  }

  private double getNodalStressAverage(ElementNode elmNode) {
    Node node = elmNode.getNode();
    int n_cont = 0;
    double s_total = 0;

    ArrayList<Element> nodalCloud = (ArrayList<Element>) node.getNodeValues().get(Node.CLOUD);
    for (int i = 0; i < nodalCloud.size(); i++) {
      Element elm = nodalCloud.get(i);
      ElementNode en = elm.getNode(node.getLabel());
      PrescribedDegeneration dg = (PrescribedDegeneration) en.getElementNodeValues().get(Node.NODAL_DEGENERATION);
      s_total += ((double) dg.getRepresentation().getConstitutiveVariables().get("PRINCIPAL_STRESS"));
      n_cont++;
    }

    double s_average = ((double) (s_total / n_cont));

    return s_average;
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

    // d�vida IntegrationPointType(0)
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

    // degenera��o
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
    // // adicionando a for�a coesiva do n� j� existente ao modelo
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
    // // adicionando a for�a coesiva do novo n� ao modelo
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

  public ArrayList<String> getNucleationNode() {
    return nucleationNode;
  }

  public void setNucleationNode(ArrayList<String> nucleationNode) {
    this.nucleationNode = nucleationNode;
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

  @Override
  public void setCohesion(Boolean cohesion) {
    // TODO Auto-generated method stub

  }

  /**
   * This methods sets the integer that informs the nucleation criteria into the model 1 - damage 2 - phase-field
   * @param nucleationCriteria
   */
  public void setNucleationCriteria(int nucleationCriteria) {
    this.nucleationCriteria = nucleationCriteria;
  }

  /**
   * This method return the model crack nucleation criteria 1 - damage 2 - phase-field
   * @return nucleationCriteria
   */
  public int getNucleationCriteria() {
    return this.nucleationCriteria;
  }

  /**
   * This methods sets the way the degradation variable will be calculate <<<<<<< HEAD 1 - average 2 - maximum value ======= 1 - maximum value 2 -
   * average >>>>>>> branch 'ContinuousDiscontinuous' of https://git.insane.dees.ufmg.br/insane/insane.git
   * @param nucleationStrategy
   */
  public void setNucleationStrategy(int nucleationStrategy) {
    this.nucleationStrategy = nucleationStrategy;
  }

  /**
   * This method return the degradation calculus selected 1 - average 2 - maximum value
   * @return degradationCalculus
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
