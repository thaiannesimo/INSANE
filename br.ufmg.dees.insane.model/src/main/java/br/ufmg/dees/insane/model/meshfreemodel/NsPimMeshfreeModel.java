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

import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.discretevalues.DiscreteDomainValue;
import br.ufmg.dees.insane.model.discretevalues.DiscreteValues;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationCell;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationDomain;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.SmoothingDomain;
import br.ufmg.dees.insane.model.meshfreemodel.node.MeshfreeNode;
import br.ufmg.dees.insane.model.meshfreemodel.supportdomain.SupportDomain;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

import java.util.ArrayList;
import java.util.ListIterator;

/**
 * A class representing a NS-PIM/NS-RPIM meshfree model.
 * 
 * @author Lapo Gori
 * @since march 2017
 *
 */
public class NsPimMeshfreeModel extends MeshfreeModel {

  /**
   * The list of background integration domains used in a PIM 
   * model to integrate the vector of nodal forces. Usually a 
   * set of triangular domains.
   */
  private ArrayList<IntegrationDomain> backgroundIntegrationDomains = new ArrayList<IntegrationDomain>();

  /**
   * Construct a PIM meshfree model.
   */
  public NsPimMeshfreeModel() {
    super();
  }

  /**
   * Returns the background integration domains.
   * @return the background integration domains
   */
  public ArrayList<IntegrationDomain> getBackgroundIntegrationDomains() {
    return backgroundIntegrationDomains;
  }

  /**
   * Set the background integration domains.
   * @param backgroundIntegrationDomains the background integration domains to set
   */
  public void setBackgroundIntegrationDomains(ArrayList<IntegrationDomain> backgroundIntegrationDomains) {
    this.backgroundIntegrationDomains = backgroundIntegrationDomains;
  }



  @Override
  public void computeShapeFunctions() {

    //Loop over the integration points in the smoothing domains
    ListIterator<IntegrationDomain> integrationDomains = this.getIntegrationDomains().listIterator();
    Degeneration dg;
    while (integrationDomains.hasNext()) {
      IntegrationDomain intDom = integrationDomains.next();
      ListIterator<IntegrationCell> intCells = intDom.getIntegrationCells().listIterator();
      while (intCells.hasNext()) {
        IntegrationCell intCell = intCells.next();
        ListIterator<Degeneration> dgs = intCell.getDegenerations().listIterator();
        while (dgs.hasNext()) {
          dg = dgs.next();
          //Evaluates the shape functions at this integration point
          IMatrix shapes = this.getShape().getShapeFunction(dg.getRepresentation().getCartesianCoords(), 
              ((SupportDomain) dg.getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN)).getNodesList());
          //Storing the shape functions values into the integration point
          dg.addMeshFreeValue(Degeneration.MESHFREE_SHAPE_FUNCTIONS, shapes);
        }
      }
    } //End of loop over the integration points in the smoothing domains

    //Loop over the integration points in the integration domains defining the loadings
    ListIterator<DiscreteValues> loadings = this.getMeshfreeLoadings().listIterator();
    while (loadings.hasNext()) {
      //Loop over the domain values
      ListIterator<DiscreteDomainValue> values = loadings.next().getDomainValues();
      while (values.hasNext()) {
        ListIterator<Degeneration> dgs = values.next().getIntegrationPoints().listIterator();
        while (dgs.hasNext()) {
          dg = dgs.next();
          //Evaluates the shape functions at this integration point
          IMatrix shapes = this.getShape().getShapeFunction(dg.getRepresentation().getCartesianCoords(), 
              ((SupportDomain) dg.getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN)).getNodesList());
          //Storing the shape functions values into the integration point
          dg.addMeshFreeValue(Degeneration.MESHFREE_SHAPE_FUNCTIONS, shapes);
        }
      }
    } //End loop over the loadings

    this.computeSmoothedInternalVariablesOperators();

  }

  /**
   * Compute the smoothed internal variables operators.
   * smoothing domain.
   */
  private void computeSmoothedInternalVariablesOperators() {

    ListIterator<IntegrationDomain> smoothingDomains = this.getIntegrationDomains().listIterator();
    while (smoothingDomains.hasNext()) {
      
      SmoothingDomain smoothDom = (SmoothingDomain) smoothingDomains.next();
      
      //The general support domain of the smoothing domain
      SupportDomain generalSd = (SupportDomain) smoothDom.getDg().getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);

      //The number of DOFs of the support domain, defining the size of the stiffness matrix
      int dofs = generalSd.getAnalysisModel().getDofLabels().getSize();

      //Initialization of the general internal variables operator
      IMatrix smoothedB = new IMatrix(generalSd.getAnalysisModel().getNumberOfInternalVariables(), dofs * generalSd.getNodesList().size());

      //The smoothing area
      double smoothingArea = (double) smoothDom.getValues().get(SmoothingDomain.SMOOTHING_AREA);

      //Loop over the cells of the smoothing domain
      ListIterator<IntegrationCell> cells = smoothDom.getIntegrationCells().listIterator();
      IntegrationCell cell;
      while (cells.hasNext()) {
        //The current cell
        cell = cells.next();

        //Loop over the integration points of this cell
        ListIterator<Degeneration> dgs = cell.getDegenerations().listIterator();
        Degeneration dg;
        while (dgs.hasNext()) {
          //The current degeneration
          dg = dgs.next();

          //The current support domain
          SupportDomain cellSd = (SupportDomain) dg.getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);

          //The shape functions
          IMatrix shape = (IMatrix) cellSd.getDegeneration().getMeshFreeValues().get(Degeneration.MESHFREE_SHAPE_FUNCTIONS);

          // The cartesian coordinates of the nodes of this support domain 
          IMatrix coords = cellSd.getLocalCartesianNodalCoordsMatrix();

          //The components of the outward normal of this integration cell for the smoothing operation.
          double[] outwardNormal = (double[]) cell.getValues().get(IntegrationCell.OUTWARD_NORMAL);

          //The internal variables operator
          IMatrix matrixB = cellSd.getAnalysisModel().getSmoothedInternalVariablesOperator(shape, coords, outwardNormal, smoothingArea);

          //Modify the matrix B with proper material parameters, if necessary
          matrixB = cellSd.getDegeneration().internalVariableOperatorModifier(matrixB);

          /*
           * The integration factor, depending on the geometrical properties of the degeneration 
           * and on the analysis model (e.g., the thickness of a plane model).
           */
//          double intFactor = cellSd.getAnalysisModel().getMeshfreeIntegrationFactor(shape, coords, cellSd.getDegeneration().getGeometricProperties());
          double intFactor = 1.0;
          
          //The integration weight of the degeneration associated to the support domain
          double weight = cellSd.getDegeneration().getRepresentation().getWeight();

          //The Jacobian of transformation of the integration cell
          double jac = cell.getJacobianTransformation(cellSd.getDegeneration());

          /*
           * The integration factor associated to the kind of integration cell. 
           * Is different from one only for triangular (1/2) and tetrahedral (1/6)
           * cells (i.e., the ones that use area or volume coordinates)?
           */
          double coeff = cell.getCoordIntegrationFactor();

          //Multiplication of the matrix with the integration factors
          matrixB.scale(intFactor * weight * jac * coeff);

          /*
           * Expanding matrixB to a matrix with the same dimension as the general one
           */
          //Auxiliary matrix with the same size as the general one
          IMatrix aux = new IMatrix(generalSd.getAnalysisModel().getNumberOfInternalVariables(), dofs * generalSd.getNodesList().size());
          //Loop over the nodes of the support domain
          ListIterator<MeshfreeNode> nodes = cellSd.getNodesList().listIterator();
          int counter = 0;
          while (nodes.hasNext()) {
            //The current node
            MeshfreeNode node = nodes.next();
            //The position of this node in the general support domain
            int pos = generalSd.getNodesList().indexOf(node);
            //Mapping the submatrix associated to the curent node
            matrixB.copySubMatrix(0, counter * dofs, cellSd.getAnalysisModel().getNumberOfInternalVariables(), dofs, 0, pos * dofs, aux);
            counter++;
          }
          //Add the auxiliary matrix to the smoothed matrix
          smoothedB.add(aux);
        } //End loop over the degenerations 
      } //End loop over the cells

      //Persisting the smoothed internal variables operator in the degeneration
      smoothDom.getDg().addMeshFreeValue(Degeneration.MESHFREE_SMOOTHED_INTVAR_OPERATOR, smoothedB);
    }
  }

  @Override
  public void initSupportDomains() {

    //TODO this method could be embedded in the one of the superclass

    //Init the support domains of the degenerations in the integration cells
    super.initSupportDomains();

    //Init the support domains of the smoothing domains
    ListIterator<IntegrationDomain> smoothDoms = this.getIntegrationDomains().listIterator();
    SmoothingDomain smoothDom;
    while (smoothDoms.hasNext()) {
      //The current smoothing domain
      smoothDom = (SmoothingDomain) smoothDoms.next();

      //Initialization of a new support domain
      SupportDomain sd = new SupportDomain();

      //Set the analysis model, problem driver and constitutive model
      sd.setAnalysisModel(smoothDom.getAnalysisModel());
      sd.setGlobalAnalysisModel(this.getGlobalAnalysisModel());
      sd.setProblemDriver(this.getProblemDriver());
      sd.setConstitutiveModel(smoothDom.getConstitutiveModel());

      //Fill the nodes list using the support domains of the cells integration points
      ListIterator<IntegrationCell> integratinCells = smoothDom.getIntegrationCells().listIterator();
      while (integratinCells.hasNext()) {
        IntegrationCell integrationCell = integratinCells.next();
        ListIterator<Degeneration> degenerations = integrationCell.getDegenerations().listIterator();
        while (degenerations.hasNext()) {
          Degeneration degeneration = degenerations.next();
          ListIterator<MeshfreeNode> nodes = ((SupportDomain) degeneration.getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN)).getNodesList().listIterator();
          while (nodes.hasNext()) {
            MeshfreeNode node = nodes.next();
            if (!(sd.getNodesList().contains(node))) {
              sd.addNode(node);
            }
          } //End loop nodes of support domain 
        } //End loop degenerations
      } //End loop integration cells

      //Set the degeneration
      sd.setDegeneration(smoothDom.getDg());
      //Set the support node inside the degeneration
      smoothDom.getDg().addMeshFreeValue(Degeneration.SUPPORT_DOMAIN, sd); 

      sd.init();

    } //End loop over the smoothing domains

  }



}
