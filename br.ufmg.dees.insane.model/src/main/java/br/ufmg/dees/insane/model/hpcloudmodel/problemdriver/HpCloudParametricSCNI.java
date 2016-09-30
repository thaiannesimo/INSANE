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
package br.ufmg.dees.insane.model.hpcloudmodel.problemdriver;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.NodalIntegrationCell;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.hpcloudmodel.hpquadrilateralcell.HpBarCell;
import br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode;
import br.ufmg.dees.insane.model.mfreemodel.shape.MfreeShape;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.xfem.Segment;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.ListIterator;

/**
 * A class defining a mesh free SCNI (Stabilized Conforming Nodal Integration)
 * based solid mechanic problem driver.
 * 
 * @author Breno Faria, Roque Pitangueira, modification Hudson C. R. Pereira,
 *         Felicio B. Barros
 * @since September 2013, last modofication 29/01/2015
 */
public class HpCloudParametricSCNI extends HpCloudParametric {

  private static final long serialVersionUID = 1L;

  @Override
  public String getLabel() {
    return "HpCloudParametricSCNI";
  }

  /**
   * Constructor of HpCloudParametricSCNI.
   */
  public HpCloudParametricSCNI() {
    // super();
    // TODO Auto-generated constructor stub
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getC(Element e) throws Exception {
    IMatrix b = (IMatrix) e.getDegenerations().get(0).getMeshFreeValues()
        .get(Degeneration.INTERNAL_VAR_OPERATOR);

    AnalysisModel analysisModel = e.getAnalysisModel();
    Degeneration deg = e.getDegenerations().get(0);
    IMatrix stiffnessMatrix = new IMatrix(b.getNumCol(), b.getNumCol());
    IMatrix bx = deg.internalVariableOperatorModifier(b);
    IMatrix matrixC = deg.mountC();

    IMatrix k1 = new IMatrix(bx.getNumCol(), matrixC.getNumCol());
    k1.mulTransposeLeft(bx, matrixC);
    stiffnessMatrix.mul(k1, bx);
    double weight = deg.getRepresentation().getWeight();
    double jac = 1.0;
    double integrationFactor = analysisModel.getIntegrationFactor(null, null,
        deg.getGeometricProperties());
    double coeff = e.getElmCoefficient() * integrationFactor;
    stiffnessMatrix.setScale(weight * jac * coeff);

    return stiffnessMatrix;
  }

  /**
   * This method searches in the problem domain for the nodes which have the
   * same coordinates of the boundary element nodes. Then this method returns a
   * list of the nodes found and a list of the respective natural coords. This
   * is necessary because the boundary elements nodes don't belong to the domain
   * nodes group.
   * 
   * @param e the boundary element bar
   * @return the boundary element nodes and these natural coordinates
   */
  protected HashMap<String, ArrayList<?>> getBoundaryIncidenceFromDomain(Element e) {
    ArrayList<MfreeNode> nodes = new ArrayList<MfreeNode>();
    ArrayList<IPoint3d> naturalCoords = new ArrayList<IPoint3d>();
    ArrayList<MfreeNode> sd = e.getSupportDomain();
    ArrayList<ElementNode> boundaryIncidence = e.getIncidence();
    ArrayList<Double> weights = new ArrayList<Double>();
    IMatrix natCoords = e.getShape().getNaturalNodalCoords();

    for (int n = 0; n < sd.size(); ++n) {
      MfreeNode mfNode = sd.get(n);
      for (int i = 0; i < boundaryIncidence.size(); ++i) {
        MfreeNode incidence = boundaryIncidence.get(i).getMfreeNode();
        if (mfNode.getX() == incidence.getX() && mfNode.getY() == incidence.getY()) {
          nodes.add(mfNode);
          weights.add(incidence.getNodalIntegrationWeight());
          naturalCoords.add(new IPoint3d(natCoords.getElement(0, i)));
        }
      }
    }

    HashMap<String, ArrayList<?>> aux = new HashMap<String, ArrayList<?>>();

    aux.put("Nodes", nodes);
    aux.put("NaturalCoords", naturalCoords);
    aux.put("Weights", weights);

    return aux;
  }

  /** {@inheritDoc} */
  @Override
  public IVector getE(Element e) {
    IVector e1 = new IVector(e.getNumberOfDegreesOfFreedom());
    if (e instanceof HpBarCell) {
      e1.add(getN(e));
    }
    return e1;
  }

  /** {@inheritDoc} */
  // @SuppressWarnings("unchecked")
  @Override
  public IVector getF(Element e) throws Exception {
    return null;
  }

  /**
   * This method computes the matrixes B (Internal Variable Operators) related
   * only to plane (stress or strain) analysis model type. The matrixes B
   * correspond to the Cell's support domain. This Cell has a single node. The
   * list of matrixes B are availed at the node. The order of matrixes B is the
   * same order of the node support domain.
   * 
   * @param nodalIntegrationCell A cell which is the representative domain of a
   *          node.
   * @return The list of matrixes B of the node's support domain availed at this
   *         node.
   */
  public IMatrix getInternalVariablesOperator(NodalIntegrationCell nodalIntegrationCell) {
    // AnalysisModel analysisModel =
    // nodalIntegrationCell.getGlobalAnalysisModel();
    IMatrix c = nodalIntegrationCell.getGlobalCartesianNodalCoordsMatrix();
    ArrayList<MfreeNode> sd = nodalIntegrationCell.getSupportDomain();
    int nNos = sd.size();
    int ip = nodalIntegrationCell.getIntegrationOrder()[0];
    // int suportDomainOriginalDOFS =
    // nodalIntegrationCell.getNumberOfDegreesOfFreedom();
    int enrichedNodalDOFs = nodalIntegrationCell.getNumberOfEnrichedDOF();
    int originalNodalDOFs = nodalIntegrationCell.getAnalysisModel().getNumberOfDOF(1);
    double area = nodalIntegrationCell.getArea();

    IMatrix b = new IMatrix(3, 2 * (nNos * ((enrichedNodalDOFs - originalNodalDOFs) / 2 + 1)));

    MfreeShape mfShape = nodalIntegrationCell.getMfreeShape();
    List<Degeneration> degs = new ArrayList<Degeneration>();
    List<Segment> boundaries = nodalIntegrationCell.getListOfBoundaries();
    degs = nodalIntegrationCell.getBoundariesIntegrationPoints();

    int cont = 1;
    int i = 0;
    ListIterator<Degeneration> gns = degs.listIterator();

    IMatrix bx1 = new IMatrix(nodalIntegrationCell.getAnalysisModel().getNumberOfDOF(1),
        nNos * ((enrichedNodalDOFs - originalNodalDOFs) / 2 + 1));
    IMatrix by1 = new IMatrix(nodalIntegrationCell.getAnalysisModel().getNumberOfDOF(1),
        nNos * ((enrichedNodalDOFs - originalNodalDOFs) / 2 + 1));
    IMatrix bx2 = new IMatrix(nodalIntegrationCell.getAnalysisModel().getNumberOfDOF(1),
        nNos * ((enrichedNodalDOFs - originalNodalDOFs) / 2 + 1));
    IMatrix by2 = new IMatrix(nodalIntegrationCell.getAnalysisModel().getNumberOfDOF(1),
        nNos * ((enrichedNodalDOFs - originalNodalDOFs) / 2 + 1));

    // int nGL = b.getNumCol();

    while (gns.hasNext()) {
      Degeneration boundaryIntegrationPoint = gns.next();
      IMatrix phi = mfShape.getShapeFunctionOnly(
          boundaryIntegrationPoint.getRepresentation().getCartesianCoords(), sd, null, null,
          nodalIntegrationCell.getAnalysisModel());
      if (cont > ip) {
        cont = 1;
        ++i;
      }
      Segment boundary = boundaries.get(i);
      IVector n = boundary.getPerpendicularRightUnitaryVector();

      double weight = boundaryIntegrationPoint.getRepresentation().getWeight();
      double jac = boundary.getLength() / 2;
      double integrationFactor = nodalIntegrationCell.getAnalysisModel().getIntegrationFactor(null,
          null, boundaryIntegrationPoint.getGeometricProperties());
      double coeff = integrationFactor;

      IMatrix bx = phi.scale2(weight * coeff);
      IMatrix by = phi.scale2(weight * coeff);

      bx1.add(bx); // .add(bx);
      by1.add(by);

      if (cont == ip) {
        bx2.add(bx1.scale2((n.getElement(0)) * jac));
        by2.add(by1.scale2((n.getElement(1)) * jac));
        bx1.setZero();
        by1.setZero();

      }
      ++cont;
    }
    // IMatrix matrixB = analysisModel.getStateVariablesOperator(, null, null,
    // c);

    if (c.getNumCol() == 2) {
      for (int i1 = 0; i1 < bx2.getNumCol(); i1++) {
        b.setElement(0, (2 * i1), bx2.getElement(0, i1));
        b.setElement(1, ((2 * i1) + 1), by2.getElement(1, i1));
        b.setElement(2, (2 * i1), by2.getElement(1, i1));
        b.setElement(2, ((2 * i1) + 1), bx2.getElement(0, i1));
      }
    } else {
      for (int i1 = 0; i1 < bx2.getNumCol(); i1++) {
        b.setElement(0, (2 * i1), bx2.getElement(0, i1));
        b.setElement(1, ((2 * i1) + 1), by2.getElement(1, i1));
        b.setElement(2, (2 * i1), by2.getElement(1, i1));
        b.setElement(2, ((2 * i1) + 1), bx1.getElement(0, i1));
      }
    }
    // for (int nNode = 0; nNode < nNos; ++nNode) {
    // b.setElement(0, 2 * nNode, bx2.getElement(nNode));
    // b.setElement(2, 2 * nNode + 1, bx2.getElement(nNode));
    // b.setElement(1, 2 * nNode + 1, by2.getElement(nNode));
    // b.setElement(2, 2 * nNode, by2.getElement(nNode));
    // }
    // Teste de consistência (restrições de integração)
    IVector mTeste = new IVector(b.getNumRow());
    Double valor = 0.0;
    for (int j = 0; j < b.getNumRow(); j++) {
      for (int j2 = 0; j2 < b.getNumCol(); j2++) {
        valor = valor + b.getElement(j, j2);
      }
      mTeste.setElement(j, valor);
      valor = 0.0;
    }
    // Teste
    System.out.println("Integration Constraints: " + mTeste);
    return (b.scale2(1.0 / area));
  }

}
