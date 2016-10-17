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

package br.ufmg.dees.insane.model.hpcloudmodel.cell;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.PlaneShell;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.Representation;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.HexahedralCell;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.shape.FlatShellShape;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode;
import br.ufmg.dees.insane.model.mfreemodel.shape.MfreeShape;
import br.ufmg.dees.insane.util.geometry.INaturalCoords;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.numericalintegration.GaussPoint;
import br.ufmg.dees.insane.util.numericalintegration.IntegrationPoint;
import br.ufmg.dees.insane.util.pointvalues.PointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.ListIterator;
import java.util.TreeSet;

/**
 * A class representing a Mesh Free Hexahedral cell for Hp Cloud method.
 * 
 * @author Hudson C. Reis Pereira, Felicio Bruzzi Barros
 * @since September 2014
 **/
public class HpCloudHexahedralCell extends HexahedralCell {

  private static final long serialVersionUID = 1L;

  /**
   * Sets DOF labels.
   */
  @Override
  public void setDOFLabels() {
    // TreeSet<MfreeNode> incidence = getSupportDomain();
    ArrayList<MfreeNode> incidence = getSupportDomain();
    ArrayList<StringPointValues> nodalDOFlabels = this.getAnalysisModel().getDOFLabels(incidence.size());
    // ListIterator<ElementNode> nodes = incidence.listIterator();
    Iterator<MfreeNode> nodes = incidence.iterator();
    int i = 0;
    StringPointValues oldDOFs = new StringPointValues();
    StringPointValues newDOFs = new StringPointValues();
    while (nodes.hasNext()) {
      // ElementNode node = nodes.next();
      MfreeNode node = nodes.next();
      newDOFs = nodalDOFlabels.get(i);
      node.setDofLables(newDOFs);
      // System.out.println(node.getNodeValues(Node.DOF_LABELS));
      // System.out.println(node.getNodeValues(MfreeNode.MLS_PARAMETERS));
      if (node.getNodeValues(Node.DOF_LABELS) == null) {
        this.getMfreeNode(i).init(newDOFs);
      } else {
        oldDOFs = (StringPointValues) node.getNodeValues(Node.DOF_LABELS);
        if (newDOFs.getSize() > oldDOFs.getSize()) {
          this.getMfreeNode(i).init(newDOFs);
        } else { // HpCloud
          this.getMfreeNode(i).init(oldDOFs); // HpCloud
        }
      }
      i++;
    }
  }

  /** {@inheritDoc} */
  @Override
  public void initDegenerations() {
    // A new set of this element support domain will be build from its
    // degenerations
    TreeSet<MfreeNode> elemSupportDomain = new TreeSet<MfreeNode>();
    MfreeShape mfShape = this.getMfreeShape();
    int k = 1;
    IntegrationPoint ip = new GaussPoint();
    for (int i = 0; i < (this.getIntegrationOrder()[0]); i++) {
      for (int j = 0; j < (this.getIntegrationOrder()[1]); j++) {
        for (int m = 0; m < (this.getIntegrationOrder()[2]); m++) {
          Representation representation = new Representation();
          INaturalCoords nc = new INaturalCoords();
          nc.setCsi1(ip.getCoord(this.getIntegrationOrder()[0] - 1, i));
          nc.setCsi2(ip.getCoord(this.getIntegrationOrder()[0] - 1, j));
          nc.setCsi3(ip.getCoord(this.getIntegrationOrder()[0] - 1, m));
          representation.setNaturalcoords(nc);
          representation.setWeight(
              ip.getWeight(this.getIntegrationOrder()[0] - 1, i) * ip.getWeight(this.getIntegrationOrder()[0] - 1, j)
                  * ip.getWeight(this.getIntegrationOrder()[0] - 1, m));
          representation.setAnalysisModel(this.getAnalysisModel());
          representation.setCm(this.getConstitutiveModel());
          (this.getDegenerations().get(k - 1)).setRepresentation(representation);
          (this.getDegenerations().get(k - 1)).setLabel("IP-" + k);
          // Mesh free settings
          HashMap<String, Object> meshFreeValues = new HashMap<String, Object>(4);
          meshFreeValues.put(Degeneration.COUPLING_ELEMENT, this.getCouplingElement());
          IPoint3d xq = new IPoint3d(this.getCartesianPointCoords(nc.toDouble()).toDoubleArray());
          // TODO Pesquisa segmento (ponto gauss + não) interceptando
          // lista de segmentos determinante próximo de zero.
          // ArrayList<MfreeNode> degsd = this.findPointSupportDomain(xq,
          // this.getSupportDomain());
          // ArrayList<MfreeNode> degsd = this.getSupportDomain();
          ArrayList<MfreeNode> degsd = findPointSupportDomain(xq, getSupportDomain(), getListOfSegments());
          // Adds this degeneration support domain to this element support
          // domain set
          for (int ii = 0; ii < degsd.size(); ii++) {
            elemSupportDomain.add(degsd.get(ii));
          }
          meshFreeValues.put(Degeneration.SUPPORT_DOMAIN, degsd);
          meshFreeValues.put(Degeneration.SHAPE_FUNCTIONS, mfShape.getShapeFunction(xq, degsd, null, null, null));
          // meshFreeValues.put(Degeneration.SHAPE_FUNCTIONS,
          // mfShape.getShapeFunction(xq, degsd, couplingElement));
          // getShapeFunction(IPoint3d xq, ArrayList<MfreeNode>
          // nodesOfInfluenceDomain, Element elem, ParametricElement parametric,
          // AnalysisModel analysisModel));
          if ((i == 0 || i == (this.getIntegrationOrder()[0] - 1))
              && (j == 0 || j == (this.getIntegrationOrder()[1] - 1))
              && (m == 0 || m == (this.getIntegrationOrder()[1] - 1))) {
            meshFreeValues.put(Degeneration.SHOULD_PERSIST, true); // persists
                                                                   // only
                                                                   // corners
                                                                   // values
          } else {
            meshFreeValues.put(Degeneration.SHOULD_PERSIST, false);
          }
          (this.getDegenerations().get(k - 1)).setMeshFreeValues(meshFreeValues);
          // end mesh free settings
          k++;
        }
      }
    }
    // This element will now contain the support domain of its degenerations
    this.getSupportDomain().clear();
    ArrayList<MfreeNode> dn = new ArrayList<MfreeNode>(elemSupportDomain.size());
    Iterator<MfreeNode> nodeIter = elemSupportDomain.iterator();
    while (nodeIter.hasNext()) {
      MfreeNode node = nodeIter.next();
      dn.add(node);
    }
    this.setSupportDomain(dn);
  }

  /** {@inheritDoc} */
  @Override
  public int getNumberOfDegreesOfFreedom() {

    ListIterator<MfreeNode> nds = this.getSupportDomain().listIterator();
    int ndf = 0;
    while (nds.hasNext()) {
      MfreeNode mfNode = (MfreeNode) nds.next();
      ndf += mfNode.getNumberOfDegreesOfFreedom(); // retorna o numero de graus
                                                   // de liberdade do elemento
    }
    // return
    // this.getAnalysisModel().getNumberOfDOF(this.getSupportDomain().size());
    return ndf;
  }

  /**
   * Returns the nodal state variable of this mesh free cell.
   * 
   * @param sd list of mfnodes.
   * @return state variables array (e.g. displacements).
   */
  public double[] getStateVariables(ArrayList<MfreeNode> sd) {
    // double[] elmNodeStateVariables = new
    // double[this.getAnalysisModel().getNumberOfDOF(sd.size())];
    // ListIterator<MfreeNode> nodes = sd.listIterator();
    // double[] elmNodeStateVariables = new
    // double[(this.getNumberOfDegreesOfFreedom())];
    // ListIterator<MfreeNode> nodes = getSupportDomain().listIterator();
    // ListIterator<ElementNode> nodes = getIncidence().listIterator();
    ArrayList<Double> elmNodeStateVariablesArrayList = new ArrayList<Double>();
    ListIterator<MfreeNode> nodesAux = sd.listIterator();
    ListIterator<MfreeNode> nodes = sd.listIterator();
    while (nodesAux.hasNext()) {
      MfreeNode mfreeNode = nodesAux.next();
      int mfDOF = mfreeNode.getNumberOfDegreesOfFreedom();
      for (int i = 0; i < mfDOF; i++) {
        elmNodeStateVariablesArrayList.add(i, 0.0);
      }
    }
    double[] elmNodeStateVariables = new double[elmNodeStateVariablesArrayList.size()];
    int j = 0;
    while (nodes.hasNext()) {
      int k = 0;
      MfreeNode node = nodes.next();
      // ElementNode node = nodes.next();
      PointValues pv = node.getNodeValues(Node.DOF_LABELS);
      // StringPointValues dofLabels = node.getDofLables();
      // int nDOF = dofLabels.getSize();
      int nDOF = pv.getSize();
      for (int i = 0; i < nDOF; i++) {
        if (nDOF == getGlobalAnalysisModel().getNumberOfDOF(1)) {
          elmNodeStateVariables[k + j] = node.getNodeValues(MfreeNode.MLS_PARAMETERS)
              .getDoublePointValue(node.getGlobalDOFIndexes().getIntPointValue(i));
          // elmNodeStateVariables[k + j] =
          // node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(node.getGlobalDOFIndexes().getIntPointValue(i));
        } else {
          elmNodeStateVariables[k + j] = node.getNodeValues(MfreeNode.MLS_PARAMETERS).getDoublePointValue(i);
          // elmNodeStateVariables[k + j] =
          // node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(i);
        }
        k++;
      }
      j = (j + nDOF);
    }
    return (elmNodeStateVariables);
  }

  /**
   * Return the Internal Variables in a provided point.
   * 
   * @param dg The Degeneration located in the point.
   * @return The IVector containing the Internal Variables in a provided point
   */
  @SuppressWarnings("unchecked")
  public IVector getPointInternalVariables(Degeneration dg) {
    // System.out.println("getPointInternalVariables(Degeneration dg) called for
    // cell # "
    // + this.getLabel());
    double[] a = dg.getRepresentation().getNaturalcoords().toDouble();
    IMatrix c = this.getCartesianNodalCoordsMatrix();
    ArrayList<MfreeNode> degsd = (ArrayList<MfreeNode>) dg.getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);
    IVector displ = new IVector(this.getStateVariables(degsd));
    AnalysisModel am = getAnalysisModel();
    IPoint3d xq = new IPoint3d(getCartesianPointCoords(a).toDoubleArray());

    // Element couplingElement = ((QuadrilateralCell)
    // this).getCouplingElement();
    // Element couplingElement = this.getElementContainingPoint(xq,
    // this.getCouplingElementsList());

    Element couplingElement = (Element) dg.getMeshFreeValues().get(Degeneration.COUPLING_ELEMENT);
    IMatrix aux = (IMatrix) dg.getMeshFreeValues().get(Degeneration.SHAPE_FUNCTIONS);

    // IMatrix aux = getMfreeShape().getShapeFunction(xq,
    // getSupportDomain(), couplingElement); // aux to phi, dphi
    // IMatrix aux = getMfreeShape().getShapeFunction(xq,
    // getSupportDomain(), getCouplingElementsList()); // aux to phi, dphi
    IVector phi = new IVector(aux.getNumCol()); // shape function in global
    // coordinates
    aux.getRow(0, phi);
    IMatrix dphi = new IMatrix(aux.getNumRow() - 1, aux.getNumCol()); // first
    // derivatives
    // of
    // phi
    aux.copySubMatrix(1, 0, aux.getNumRow() - 1, aux.getNumCol(), 0, 0, dphi);
    // IMatrix t =
    // am.getTransformationMatrix(shape.getDerivedShapeFunction(a, c), c);
    IMatrix matrixB;
    if (am instanceof PlaneShell) {
      Shape ms = ((FlatShellShape) this.getShape()).getMembraneShapeFunction();
      Shape bs = ((FlatShellShape) this.getShape()).getBendingShapeFunction();
      matrixB = ((PlaneShell) am).getInternalVariablesOperator(ms.getDerivedShapeFunction(a, c),
          ms.getSecondDerivedShapeFunction(a, c), ms.getShapeFunction(a, c), bs.getDerivedShapeFunction(a, c),
          bs.getSecondDerivedShapeFunction(a, c), bs.getShapeFunction(a, c), c);
    } else {
      matrixB = am.getInternalVariablesOperator(dphi, null, phi, c);
      // matrixB =
      // am.getInternalVariablesOperator(shape.getDerivedShapeFunction(a,
      // c), shape.getSecondDerivedShapeFunction(a, c),
      // shape.getShapeFunction(a, b), b);
    }
    matrixB = dg.internalVariableOperatorModifier(matrixB);
    IVector intVarMls = matrixB.mul(displ);
    IVector intVarFem = new IVector(intVarMls.getSize());

    // Gathers element's contribution
    if (couplingElement != null) {
      // Since couplingElement coincides with the integration cell, there
      // is no
      // need to map global to natural space. Use the
      double[] elemNaturalCoords = couplingElement.getNaturalCoords(xq).getCoords();
      // double[] elemNaturalCoords = a;

      // Check whether node is inside this element
      // No need anymore, since if it is a coupled element and coincides
      // with the integration cell,
      // then xq is already inside it.
      boolean insideElement = true;
      for (int i = 0; i < elemNaturalCoords.length; i++) {
        insideElement = insideElement && (Math.abs(elemNaturalCoords[i]) <= (1.0 + 1.0e-8));
        // insideElement = insideElement &&
        // (Math.abs(elemNaturalCoords[i]) <= 1.0);
        // insideElement = insideElement &&
        // (Math.abs(Math.abs(elemNaturalCoords[i]) - 1.0) <= 1.0e-16);
      }

      if (insideElement) {
        // foundElement = true;
        Shape femShape = couplingElement.getShape();
        IMatrix elemCartesianNodalCoordsMatrix = couplingElement.getLocalCartesianNodalCoordsMatrix();
        IVector femShapeFunction = femShape.getShapeFunction(elemNaturalCoords, elemCartesianNodalCoordsMatrix);
        IMatrix femDerivedShapeFunction = femShape.getDerivedShapeFunction(elemNaturalCoords,
            elemCartesianNodalCoordsMatrix);
        IMatrix femSecondDerivedShapeFunction = femShape.getSecondDerivedShapeFunction(elemNaturalCoords,
            elemCartesianNodalCoordsMatrix);

        // Evaluate matrix B for FEM
        AnalysisModel femAnalysisModel = couplingElement.getAnalysisModel();
        IMatrix femB = femAnalysisModel.getInternalVariablesOperator(femDerivedShapeFunction,
            femSecondDerivedShapeFunction, femShapeFunction, elemCartesianNodalCoordsMatrix);
        femB = dg.internalVariableOperatorModifier(femB);
        // femB =
        // couplingElement.getDegenerations().get(0).internalVariableOperatorModifier(femB);
        IMatrix femMatrixB = new IMatrix(femB.getNumRow(), femB.getNumCol());
        IVector femDispl = new IVector(couplingElement.getStateVariables());

        // Gather element's ACTIVE nodes displacements
        int nodeDOF;
        for (int i = 0; i < couplingElement.getIncidence().size(); i++) {
          nodeDOF = couplingElement.getIncidence().get(i).getNumberOfDegreesOfFreedom();
          if (couplingElement.getIncidence().get(i).getNodeValues(MfreeNode.ACTIVE).getBooleanPointValue(0)) {
            for (int n = 0; n < nodeDOF; n++) {
              for (int j = 0; j < femB.getNumRow(); j++) {
                femMatrixB.setElement(j, i * nodeDOF + n, femB.getElement(j, i * nodeDOF + n));
              }
            }
          }
        }
        intVarFem = femMatrixB.mul(femDispl);
      } // end inside
    } // end while

    intVarMls.add(intVarFem);

    return intVarMls;

    // IVector res = (matrixB.mul(t.mul(displ)));
    // return res;
  }
}
