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

package br.ufmg.dees.insane.model.meshfreemodel;

import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.discretevalues.DiscreteDomainValue;
import br.ufmg.dees.insane.model.discretevalues.DiscreteValues;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationCell;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationDomain;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.SmoothingDomain;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.EdgeBasedSmoothingDomain1D;
import br.ufmg.dees.insane.model.meshfreemodel.node.MeshfreeNode;
import br.ufmg.dees.insane.model.meshfreemodel.shape.MeshfreeShape;
import br.ufmg.dees.insane.model.meshfreemodel.supportdomain.SupportDomain;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;
import java.util.ListIterator;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * A class representing a ES-PIM meshfree model for framed structures.
 * 
 * @author Felipe Pereira
 * @since june 2021
 *
 */

public class SmoothedPimMeshfreeModelFrames extends SmoothedPimMeshfreeModel {

  /**
   * Construct a PIM meshfree model.
   */
  public SmoothedPimMeshfreeModelFrames() {
   // super();
  }

  /**
   * The list of background integration domains used in a PIM model to integrate
   * the vector of nodal forces. Usually a set of triangular domains.
   */

  private ArrayList<IntegrationDomain> backgroundIntegrationDomains = new ArrayList<IntegrationDomain>();

  /**
   * Returns the background integration domains.
   * @return the background integration domains
   */

  public ArrayList<IntegrationDomain> getBackgroundIntegrationDomains() {
    return backgroundIntegrationDomains;
  }

  /**
   * Set the background integration domains.
   * @param backgroundIntegrationDomains the background integration domains to
   * set
   */
  public void setBackgroundIntegrationDomains(ArrayList<IntegrationDomain> backgroundIntegrationDomains) {
    this.backgroundIntegrationDomains = backgroundIntegrationDomains;
  }

  @Override
  public void computeShapeFunctions() {

    // Init the support domains of the smoothing domains
    System.out.println("----------------------------------------------------");
    System.out.println("Computation of the shape functions and of their smoothed derivatives");
    final long startTime = System.currentTimeMillis();

    for (IntegrationDomain integrationDomain : this.getIntegrationDomains()) {
      MeshfreeShape shapeFunction = integrationDomain.getShapeFunction();

      /*
       * Compute the shape functions at the integration points of the boundary
       * cells of each smoothing domain.
       */
      for (IntegrationCell integrationCell : integrationDomain.getIntegrationCells()) {
        for (Degeneration degeneration : integrationCell.getDegenerations()) {
          // Evaluates the shape functions at this integration point
          // Before computing the shape functions, the degeneration point is
          // rotated into a local coordinate system
          // and the supportNodes are also rotated into a local coordinate
          // system
          IMatrix shapes = shapeFunction.getShapeFunction(this.getRotatedPoint2(integrationDomain,degeneration.getRepresentation().getCartesianCoords()),
              this.getRotatedNodes(integrationDomain, ((SupportDomain) degeneration.getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN)).getNodesList()));
          // Storing the shape functions values into the integration point
          degeneration.addMeshFreeValue(Degeneration.MESHFREE_SHAPE_FUNCTIONS, shapes);
        }
      }

      /*
       * Compute the shape functions at the central degeneration of each
       * smoothing domain. //TODO See how to treat the LOCAL_SUPPORT_DOMAIN
       */
      Degeneration degeneration = ((SmoothingDomain) integrationDomain).getDg();
      if (degeneration.getMeshFreeValues().containsKey(Degeneration.LOCAL_SUPPORT_DOMAIN)) {
        IMatrix shapes = shapeFunction.getShapeFunction(this.getRotatedPoint(integrationDomain),
            this.getRotatedNodes(integrationDomain, ((SupportDomain) degeneration.getMeshFreeValues().get(Degeneration.LOCAL_SUPPORT_DOMAIN)).getNodesList()));

        /*
         * Expanding the matrix containing the shape functions to a matrix with
         * a number of columns equal to the number nodes in the general support
         * domain associated to the smoothing domain.
         */
        SupportDomain generalSupportDomain = (SupportDomain) degeneration.getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);
        SupportDomain localSupportDomain = (SupportDomain) degeneration.getMeshFreeValues().get(Degeneration.LOCAL_SUPPORT_DOMAIN);
        IMatrix expandedShapes = new IMatrix(1, generalSupportDomain.getNodesList().size());
        int nodesCounter = 0;
        for (MeshfreeNode node : localSupportDomain.getNodesList()) {
          int pos = generalSupportDomain.getNodesList().indexOf(node);
          shapes.copySubMatrix(0, nodesCounter, shapes.getNumRow(), 1, 0, pos, expandedShapes);
          nodesCounter++;
        }
        degeneration.addMeshFreeValue(Degeneration.MESHFREE_SHAPE_FUNCTIONS, expandedShapes);
      } else {
        IMatrix centralShape = shapeFunction.getShapeFunction(this.getRotatedPoint(integrationDomain),
            this.getRotatedNodes(integrationDomain, ((SupportDomain) degeneration.getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN)).getNodesList()));

        degeneration.addMeshFreeValue(Degeneration.MESHFREE_SHAPE_FUNCTIONS, centralShape);
      }

    }

    ///////////////////////////////////////////////////////

    /*
     * Compute the shape functions at the integration points of the distributed
     * loadings.
     */
    ListIterator<DiscreteValues> loadings = this.getMeshfreeLoadings().listIterator();
    while (loadings.hasNext()) {
      // Loop over the domain values
      ListIterator<DiscreteDomainValue> values = loadings.next().getDomainValues();
      while (values.hasNext()) {
        DiscreteDomainValue domainValue = values.next();
        MeshfreeShape domainValueShapeFunction = domainValue.getShapeFunction();
        ListIterator<Degeneration> dgs = domainValue.getIntegrationPoints().listIterator();
        while (dgs.hasNext()) {
          Degeneration dg = dgs.next();
          // Evaluates the shape functions at this integration point
          IMatrix shapes = domainValueShapeFunction.getShapeFunction(dg.getRepresentation().getCartesianCoords(),
              ((SupportDomain) dg.getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN)).getNodesList());
          // Storing the shape functions values into the integration point
          dg.addMeshFreeValue(Degeneration.MESHFREE_SHAPE_FUNCTIONS, shapes);
        }
      }
    } // End loop over the loadings

    // this.computeSmoothedInternalVariablesOperators();
    this.computeSmoothedShapeFunctionsDerivatives();

    long endTime = System.currentTimeMillis();
    System.out.println("OPERATION SUCCEEDED");
    System.out.println("Time: " + (endTime - startTime) + " ms");
    System.out.println("----------------------------------------------------");

  }

  /**
   * Returns the global cartesian nodal coordinates of the nodes of this support
   * domain.
   * @return a matrix containing the global cartesian coordinates of the nodes
   * of this support domain
   */
  protected IMatrix getGlobalCartesianNodalCoordsMatrix(ArrayList<MeshfreeNode> nodes) {
    // The number of columns refers to the number of coordinates (3)
    IMatrix cN = new IMatrix(nodes.size(), 3);
    ListIterator<MeshfreeNode> nodesList = nodes.listIterator();
    int position = 0;
    while (nodesList.hasNext()) {
      Node node = nodesList.next();
      // The number of columns refers to the number of coordinates (3)
      // for (int i = 0; i < 3; i++) {
      cN.setRow(position, node.getCoords());
      // }
      position++;
    }

    return (cN);
  }

  protected ArrayList<MeshfreeNode> getRotatedNodes(IntegrationDomain integrationDomain, ArrayList<MeshfreeNode> supportNodes) {
    IMatrix cN = this.getGlobalCartesianNodalCoordsMatrix(supportNodes);
    ArrayList<MeshfreeNode> auxNodesSP = new ArrayList();
    // cN =
    // this.getAnalysisModel(getLabel()).getLocalCartesianNodalCoordsMatrix(cN);
    cN = ((EdgeBasedSmoothingDomain1D) integrationDomain).getAnalysisModel().getLocalCartesianNodalCoordsMatrix(cN);
    ListIterator<MeshfreeNode> nodesList = supportNodes.listIterator();
    int position = 0;
    while (nodesList.hasNext()) {
      Node node = nodesList.next(); //At this point the original nodes coordinates changed 
      Node auxNode = new MeshfreeNode();
      IPoint3d point = new IPoint3d(cN.getElement(position, 0),cN.getElement(position, 1),cN.getElement(position, 2));
      //auxNode.setX(cN.getElement(position, 0));
      //auxNode.setY(cN.getElement(position, 1));
      //auxNode.setZ(cN.getElement(position, 2));
      auxNode.setPoint(point);
      auxNode.setLabel(node.getLabel());
      auxNodesSP.add((MeshfreeNode) auxNode);

      position++;
    }

    return auxNodesSP ;

  }

  protected IPoint3d getRotatedPoint(IntegrationDomain integrationDomain) {
    IPoint3d point = new IPoint3d();
    //((EdgeBasedSmoothingDomain1D) integrationDomain).getDg().getRepresentation().getc
    point = ((EdgeBasedSmoothingDomain1D) integrationDomain).getLocalCartesianNodalCoordsMidPoint();

    return point;
  }

  // This is another option to rotate the mid point of edge on the
  // degeneration.Representation()
  protected IPoint3d getRotatedPoint2(IntegrationDomain integrationDomain, IPoint3d point) {
    // This is just a point
    IMatrix cN = new IMatrix(3, 3);
    cN.setRow(0, ((EdgeBasedSmoothingDomain1D) integrationDomain).getEdge().getLeftHalfEdge().getVertex().getCoords().toVector());
    cN.setRow(1, ((EdgeBasedSmoothingDomain1D) integrationDomain).getEdge().getRightHalfEdge().getVertex().getCoords().toVector());
    cN.setRow(2, point.toVector());
    cN = ((EdgeBasedSmoothingDomain1D) integrationDomain).getAnalysisModel().getLocalCartesianNodalCoordsMatrix(cN);
    point.setX(cN.getElement(2, 0));
    point.setY(cN.getElement(2, 1));
    point.setZ(cN.getElement(2, 2));
    return point;
  }

}
