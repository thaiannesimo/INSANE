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
import br.ufmg.dees.insane.model.meshfreemodel.shape.MeshfreeShape;
import br.ufmg.dees.insane.model.meshfreemodel.supportdomain.SupportDomain;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

import java.util.ArrayList;
import java.util.ListIterator;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * A class representing a NS-PIM/NS-RPIM meshfree model.
 * 
 * @author Lapo Gori
 * @since march 2017
 *
 */
public class SmoothedPimMeshfreeModel extends MeshfreeModel {

	/**
	 * The list of background integration domains used in a PIM 
	 * model to integrate the vector of nodal forces. Usually a 
	 * set of triangular domains.
	 */
	private ArrayList<IntegrationDomain> backgroundIntegrationDomains = new ArrayList<IntegrationDomain>();

	/**
	 * Construct a PIM meshfree model.
	 */
	public SmoothedPimMeshfreeModel() {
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

	/**
	 * Compute the shape functions at the integration points of a smoothed meshfree model. 
	 * <p>
	 * This 
	 * method compute three kind of shape function. First, it evaluates the shape function values 
	 * at the integration points along the boundary of each smoothing domain. These values are stored 
	 * in a matrix inside the degeneration associated to each integration point, under the tag 
	 * "Degeneration.MESHFREE_SHAPE_FUNCTIONS". This matrix contains only the values of the 
	 * shape functions in one row, ordered as the nodes ordering within each support domain; the 
	 * first derivatives are not evaluated, since they are not needed in a smoothed model. 
	 * <p>
	 * Then, it evaluates the shape function values at the central degeneration of each smoothing 
	 * domain. This shape function values are stored in a matrix inside the degeneration under the tag 
	 * "Degeneration.MESHFREE_SHAPE_FUNCTIONS". This is a "1 x N" matrix, where N is the number of 
	 * nodes in the general support domain associated to the smoothing domain. However, not all the N position 
	 * are filled with shape functions values. The shape functions stored in this matrix are are evaluated 
	 * for a reduced number of nodes, which are stored in the degeneration of the smoothing domain, under 
	 * the tag "Degeneration.LOCAL_SUPPORT_DOMAIN". This matrix is used only in problems characterized by 
	 * internal variables which also are field variables, like axisymmetric, micropolar, and phase-field problems. 
	 * <p>
	 * Finally, the method computes the shape functions associated to integration points along 
	 * distributed loads. 
	 */
	@Override
	public void computeShapeFunctions() {

		//Init the support domains of the smoothing domains
		System.out.println("----------------------------------------------------");
		System.out.println("Computation of the shape functions and of their smoothed derivatives");
		final long startTime = System.currentTimeMillis();

		/*
		 * Compute the shape functions at the integration points of the boundary 
		 * cells of each smoothing domain, as well as the shape functions at the 
		 * central degeneration of each smoothing domain.
		 */

		////////////////////////////////////////////////////////
		//This block can be used once the shape functions have been updated in order to be thread safe

		//		ExecutorService executor = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors());
		//		for (IntegrationDomain integrationDomain : this.getIntegrationDomains()) {
		//			ComputeShapeFunctionsRunnable runnable = new ComputeShapeFunctionsRunnable();
		//			runnable.setAttributes(integrationDomain);
		//			executor.execute(runnable);
		//		} //End of loop over the integration points in the smoothing domains
		//		executor.shutdown();
		//		try {
		//			executor.awaitTermination(Long.MAX_VALUE, TimeUnit.NANOSECONDS);
		//		} catch (InterruptedException e) {
		//			e.printStackTrace();
		//		}
		////////////////////////////////////////////////////////

		////////////////////////////////////////////////////////
		//This block must be used until the shape functions have been updated in order to be thread safe
		for (IntegrationDomain integrationDomain : this.getIntegrationDomains()) {
			MeshfreeShape shapeFunction = integrationDomain.getShapeFunction();

			/*
			 * Compute the shape functions at the integration points of the boundary 
			 * cells of each smoothing domain.
			 */
			for (IntegrationCell integrationCell : integrationDomain.getIntegrationCells()) {
				for (Degeneration degeneration : integrationCell.getDegenerations()) {
					//Evaluates the shape functions at this integration point
					IMatrix shapes = shapeFunction.getShapeFunction(degeneration.getRepresentation().getCartesianCoords(), 
							((SupportDomain) degeneration.getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN)).getNodesList());
					//Storing the shape functions values into the integration point
					degeneration.addMeshFreeValue(Degeneration.MESHFREE_SHAPE_FUNCTIONS, shapes);
				}
			}

			/*
			 * Compute the shape functions at the central degeneration of each smoothing domain. 
			 */
			Degeneration degeneration = ((SmoothingDomain) integrationDomain).getDg();
			if (degeneration.getMeshFreeValues().containsKey(Degeneration.LOCAL_SUPPORT_DOMAIN)) {
				IMatrix shapes = shapeFunction.getShapeFunction(degeneration.getRepresentation().getCartesianCoords(), 
						((SupportDomain) degeneration.getMeshFreeValues().get(Degeneration.LOCAL_SUPPORT_DOMAIN)).getNodesList());

				/*
				 * Expanding the matrix containing the shape functions to a matrix 
				 * with a number of columns equal to the number nodes in the general 
				 * support domain associated to the smoothing domain.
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
			}
			
			/*
       * Computing the shape functions evaluated at the centre of the 
       * smoothing domain.
       */
      //Degeneration degeneration = ((SmoothingDomain) integrationDomain).getDg();
      //IMatrix centralShape = shapeFunction.getShapeFunction(
         // degeneration.getRepresentation().getCartesianCoords(), 
          //((SupportDomain) degeneration.getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN)).getNodesList());

      //degeneration.addMeshFreeValue(Degeneration.MESHFREE_SHAPE_FUNCTIONS, centralShape);
      
		}

		///////////////////////////////////////////////////////

		/*
		 * Compute the shape functions at the integration points of the distributed loadings.
		 */
		ListIterator<DiscreteValues> loadings = this.getMeshfreeLoadings().listIterator();
		while (loadings.hasNext()) {
			//Loop over the domain values
			ListIterator<DiscreteDomainValue> values = loadings.next().getDomainValues();
			while (values.hasNext()) {
				DiscreteDomainValue domainValue = values.next();
				MeshfreeShape domainValueShapeFunction = domainValue.getShapeFunction();
				ListIterator<Degeneration> dgs = domainValue.getIntegrationPoints().listIterator();
				while (dgs.hasNext()) {
					Degeneration dg = dgs.next();
					//Evaluates the shape functions at this integration point
					IMatrix shapes = domainValueShapeFunction.getShapeFunction(dg.getRepresentation().getCartesianCoords(), 
							((SupportDomain) dg.getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN)).getNodesList());
					//Storing the shape functions values into the integration point
					dg.addMeshFreeValue(Degeneration.MESHFREE_SHAPE_FUNCTIONS, shapes);
				}
			}
		} //End loop over the loadings

		//		this.computeSmoothedInternalVariablesOperators();
		this.computeSmoothedShapeFunctionsDerivatives();

		long endTime = System.currentTimeMillis();
		System.out.println("OPERATION SUCCEEDED");
		System.out.println("Time: " + (endTime - startTime) + " ms"); 
		System.out.println("----------------------------------------------------");

	}

	/**
	 * 
	 * @author Lapo Gori
	 * @since october 2020
	 *
	 */
	private class ComputeShapeFunctionsRunnable implements Runnable {

		private IntegrationDomain currentIntegrationDomain; 

		@Override
		public void run() {
			MeshfreeShape shapeFunction = currentIntegrationDomain.getShapeFunction();

			/*
			 * Compute the shape functions at the integration points of the boundary 
			 * cells of each smoothing domain.
			 */
			for (IntegrationCell integrationCell : currentIntegrationDomain.getIntegrationCells()) {
				for (Degeneration degeneration : integrationCell.getDegenerations()) {
					//Evaluates the shape functions at this integration point
					IMatrix shapes = shapeFunction.getShapeFunction(degeneration.getRepresentation().getCartesianCoords(), 
							((SupportDomain) degeneration.getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN)).getNodesList());
					//Storing the shape functions values into the integration point
					degeneration.addMeshFreeValue(Degeneration.MESHFREE_SHAPE_FUNCTIONS, shapes);
				}
			}

			/*
			 * Compute the shape functions at the central degeneration of each smoothing domain. 
			 */
			Degeneration degeneration = ((SmoothingDomain) currentIntegrationDomain).getDg();
			if (degeneration.getMeshFreeValues().containsKey(Degeneration.LOCAL_SUPPORT_DOMAIN)) {
				IMatrix shapes = shapeFunction.getShapeFunction(degeneration.getRepresentation().getCartesianCoords(), 
						((SupportDomain) degeneration.getMeshFreeValues().get(Degeneration.LOCAL_SUPPORT_DOMAIN)).getNodesList());

				/*
				 * Expanding the matrix containing the shape functions to a matrix 
				 * with a number of columns equal to the number nodes in the general 
				 * support domain associated to the smoothing domain.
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
			}
		}//End run method

		public void setAttributes(IntegrationDomain integrationDomain) {
			this.currentIntegrationDomain = integrationDomain;
		}
	}

	/**
	 * Computes the smoothed derivatives of the shape functions, for each smoothing domain. These smoothed derivatives 
	 * are stored in the degeneration of the smoothing domain which they are associated to, under the 
	 * tag "Degeneration.MESHFREE_SHAPE_FUNCTIONS_SMOOTHED_DERIVATIVES". They are represented in a 
	 * matrix, with a number of rows equal to the size of the problem, and a number of columns 
	 * equal to the number of nodes in the general support domain associated to the smoothing domain. The 
	 * first line contains the smoothed derivatives in the X direction, and so on. 
	 */
	private void computeSmoothedShapeFunctionsDerivatives() {

		ListIterator<IntegrationDomain> smoothingDomains = this.getIntegrationDomains().listIterator();
		while (smoothingDomains.hasNext()) {

			SmoothingDomain smoothingDomain = (SmoothingDomain) smoothingDomains.next();

			//The general support domain of the smoothing domain
			SupportDomain generalSd = (SupportDomain) smoothingDomain.getDg().getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);

			//Initialization of the general matrices of shape functions and smoothed shape functions
			IMatrix generalSmoothedShapeFunctions = new IMatrix(generalSd.getAnalysisModel().getDominion(), generalSd.getNodesList().size());

			for (IntegrationCell integrationCell : smoothingDomain.getIntegrationCells()) {
				for (Degeneration degeneration : integrationCell.getDegenerations()) {

					SupportDomain supportDomain = (SupportDomain) degeneration.getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);

					//The shape functions
					IMatrix shapeFunctions = (IMatrix) supportDomain.getDegeneration().getMeshFreeValues().get(Degeneration.MESHFREE_SHAPE_FUNCTIONS);

					//The components of the outward normal of this integration cell for the smoothing operation.
					double[] outwardNormal = (double[]) integrationCell.getValues().get(IntegrationCell.OUTWARD_NORMAL);

					//The integration weight of the degeneration associated to the support domain
					double weight = supportDomain.getDegeneration().getRepresentation().getWeight();

					//The Jacobian of transformation of the integration cell
					double jac = integrationCell.getJacobianTransformation(supportDomain.getDegeneration());

					/*
					 * The integration factor associated to the kind of integration cell. 
					 * Is different from one only for triangular (1/2) and tetrahedral (1/6)
					 * cells (i.e., the ones that use area or volume coordinates)?
					 */
					double coeff = integrationCell.getCoordIntegrationFactor();

					//Evaluation of the matrix of smoothed shape functions
					IMatrix smoothedShapes = new IMatrix(outwardNormal.length, shapeFunctions.getNumCol());
					for (int i = 0; i < outwardNormal.length; i++) {
						for (int j = 0; j < smoothedShapes.getNumCol(); j++) {
							smoothedShapes.setElement(i, j, outwardNormal[i] * shapeFunctions.getElement(0, j));
						}
					}
					smoothedShapes.scale(weight * jac * coeff);

					/*
					 * Expanding the matrix containing the smoothed functions to a matrix 
					 * with a number of columns equal to the number nodes in the general 
					 * support domain associated to the smoothing domain
					 */
					IMatrix aux = new IMatrix(smoothedShapes.getNumRow(), generalSd.getNodesList().size());
					int nodesCounter = 0;
					for (MeshfreeNode node : supportDomain.getNodesList()) {
						int pos = generalSd.getNodesList().indexOf(node);
						smoothedShapes.copySubMatrix(0, nodesCounter, smoothedShapes.getNumRow(), 1, 0, pos, aux);
						nodesCounter++;
					}
					generalSmoothedShapeFunctions.add(aux);
				}
			}
			double smoothingArea = (double) smoothingDomain.getValues().get(SmoothingDomain.SMOOTHING_AREA);
			generalSmoothedShapeFunctions.scale(1.0 / smoothingArea);
			smoothingDomain.getDg().addMeshFreeValue(Degeneration.MESHFREE_SHAPE_FUNCTIONS_SMOOTHED_DERIVATIVES, generalSmoothedShapeFunctions);
		}//End while loop over the smoothing domains

	}



	/**
	 * Compute the smoothed internal variables operators.
	 * smoothing domain.
	 */
	@Deprecated
	private void computeSmoothedInternalVariablesOperators() {

		ListIterator<IntegrationDomain> smoothingDomains = this.getIntegrationDomains().listIterator();
		while (smoothingDomains.hasNext()) {

			SmoothingDomain smoothDom = (SmoothingDomain) smoothingDomains.next();

			//The general support domain of the smoothing domain
			SupportDomain generalSd = (SupportDomain) smoothDom.getDg().getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);

			//The number of DOFs of the support domain, defining the size of the stiffness matrix
			int dofs = generalSd.getAnalysisModel().getDofLabels().getSize();

			//Initialization of the general matrices of shape functions and smoothed shape functions
			IMatrix generalShapes = new IMatrix(1, generalSd.getNodesList().size());
			IMatrix generalSmoothedShapes = new IMatrix(generalSd.getAnalysisModel().getDominion(), generalSd.getNodesList().size());
			IMatrix generalCoords = new IMatrix(generalSd.getNodesList().size(), generalSd.getAnalysisModel().getDominion());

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

					//Evaluation of the matrix of smoothed shape functions
					IMatrix smoothedShapes = new IMatrix(outwardNormal.length, shape.getNumCol());
					for (int i = 0; i < outwardNormal.length; i++) {
						for (int j = 0; j < smoothedShapes.getNumCol(); j++) {
							smoothedShapes.setElement(i, j, outwardNormal[i] * shape.getElement(0, j));
						}
					}
					smoothedShapes.scale(weight * jac * coeff);

					/*
					 * Expanding the matrix containing the smoothed functions to a matrix 
					 * with a number of columns equal to the number of support nodes of the 
					 * whole smoothing domain. 
					 */
					IMatrix aux = new IMatrix(smoothedShapes.getNumRow(), generalSd.getNodesList().size());
					IMatrix aux2 = new IMatrix(1, generalSd.getNodesList().size());
					IMatrix aux3 = new IMatrix(generalSd.getNodesList().size(), generalSd.getAnalysisModel().getDominion());
					//Loop over the nodes of the support domain
					ListIterator<MeshfreeNode> nodes = cellSd.getNodesList().listIterator();
					int counter = 0;
					while (nodes.hasNext()) {
						//The current node
						MeshfreeNode node = nodes.next();
						//The position of this node in the general support domain
						int pos = generalSd.getNodesList().indexOf(node);
						//Mapping the submatrices associated to the current node
						shape.copySubMatrix(0, counter, 1, 1, 0, pos, aux2);
						smoothedShapes.copySubMatrix(0, counter, smoothedShapes.getNumRow(), 1, 0, pos, aux);
						coords.copySubMatrix(counter, 0, 1, coords.getNumCol(), pos, 0, aux3);
						counter++;
					}
					//Add the auxiliary matrix to the smoothed shapes matrix
					generalShapes.add(aux2);
					generalSmoothedShapes.add(aux);
					generalCoords.add(aux3);
				} //End loop over the degenerations 
			} //End loop over the cells

			double smoothingArea = (double) smoothDom.getValues().get(SmoothingDomain.SMOOTHING_AREA);
			generalSmoothedShapes.scale(1.0 / smoothingArea);

			IMatrix smoothedB = generalSd.getAnalysisModel().getSmoothedInternalVariablesOperator(generalShapes, generalSmoothedShapes, generalCoords);
			generalSd.getDegeneration().internalVariableOperatorModifier(smoothedB);

			//Persisting the smoothed internal variables operator in the degeneration
			smoothDom.getDg().addMeshFreeValue(Degeneration.MESHFREE_SMOOTHED_INTVAR_OPERATOR, smoothedB);
		}
	}

	@Override
	public void initSupportDomains() {

		//Init the support domains of the degenerations in the integration cells
		super.initSupportDomains();

		//Init the support domains of the smoothing domains
		System.out.println("----------------------------------------------------");
		System.out.println("Selection of the support nodes of the smoothing domains");
		final long startTime = System.currentTimeMillis();

		ExecutorService executor = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors());
		ListIterator<IntegrationDomain> smoothDoms = this.getIntegrationDomains().listIterator();
		while (smoothDoms.hasNext()) {
			//The current smoothing domain
			SmoothingDomain smoothingDomain = (SmoothingDomain) smoothDoms.next();

			/////////////Start Runnable
			Runnable runnable = new Runnable() {

				private MeshfreeModel model;
				private SmoothingDomain currentSmoothingDomain;

				@Override
				public void run() {
					//Initialization of a new support domain
					SupportDomain sd = new SupportDomain();
					//Computes the nodes in the general support domain
					SupportDomain generalSupportDomain = new SupportDomain();
					generalSupportDomain.setAnalysisModel(currentSmoothingDomain.getAnalysisModel());
					generalSupportDomain.setGlobalAnalysisModel(model.getGlobalAnalysisModel());
					generalSupportDomain.setProblemDriver(model.getProblemDriver());
					generalSupportDomain.setConstitutiveModel(currentSmoothingDomain.getConstitutiveModel());

					//Set the analysis model, problem driver and constitutive model
					sd.setAnalysisModel(currentSmoothingDomain.getAnalysisModel());
					sd.setGlobalAnalysisModel(model.getGlobalAnalysisModel());
					sd.setProblemDriver(model.getProblemDriver());
					sd.setConstitutiveModel(currentSmoothingDomain.getConstitutiveModel());
					//Fill the nodes list using the support domains of the cells integration points
					for (IntegrationCell integrationCell : currentSmoothingDomain.getIntegrationCells()) {
						for (Degeneration degeneration : integrationCell.getDegenerations()) {
							for (MeshfreeNode node : ((SupportDomain) degeneration.getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN)).getNodesList()) {
								if (!(generalSupportDomain.getNodesList().contains(node))) {
									generalSupportDomain.addNode(node);
								}
							} //End loop nodes of support domain 
						} //End loop degenerations
					} //End loop integration cells
					generalSupportDomain.setDegeneration(currentSmoothingDomain.getDg());
					currentSmoothingDomain.getDg().addMeshFreeValue(Degeneration.SUPPORT_DOMAIN, generalSupportDomain); 
					//					generalSupportDomain.init();//The init method is already called in the super class

					//Fill the nodes list using the support domains of the cells integration points
					for (IntegrationCell integrationCell : currentSmoothingDomain.getIntegrationCells()) {
						for (Degeneration degeneration : integrationCell.getDegenerations()) {
							for (MeshfreeNode node : ((SupportDomain) degeneration.getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN)).getNodesList()) {
								if (!(sd.getNodesList().contains(node))) {
									sd.addNode(node);
								}
							} //End loop nodes of support domain 
						} //End loop degenerations
					} //End loop integration cells
					/////////////////////////////////////////////
					//Computes the nodes in the local support domain
					//TODO 
					/*
					 * Create the local support domain with a proper node selection strategy. See how to 
					 * evaluate the shape functions at this local nodes. The init() method should be called?
					 */
					//					SupportDomain localSupportDomain = new SupportDomain();
					//					localSupportDomain.setNodesList(generalSupportDomain.getNodesList());
					//					localSupportDomain.setDegeneration(currentSmoothingDomain.getDg());
					//					currentSmoothingDomain.getDg().addMeshFreeValue(Degeneration.LOCAL_SUPPORT_DOMAIN, localSupportDomain);
					///////////////////////////////////////////

					//Set the degeneration
					sd.setDegeneration(currentSmoothingDomain.getDg());
					//Set the support node inside the degeneration
					currentSmoothingDomain.getDg().addMeshFreeValue(Degeneration.SUPPORT_DOMAIN, sd); 

					sd.init();
				
				}//End run method

				private Runnable setAttributes(SmoothingDomain sd, MeshfreeModel model) {
					this.currentSmoothingDomain = sd;
					this.model = model;
					return this;
				}
			}.setAttributes(smoothingDomain, this);
			/////////////End Runnable

			executor.execute(runnable);
		}//End loop smoothing domains
		executor.shutdown();
		try {
			executor.awaitTermination(Long.MAX_VALUE, TimeUnit.NANOSECONDS);
		} catch (InterruptedException e) {
			e.printStackTrace();
		}

		long endTime = System.currentTimeMillis();
		System.out.println("OPERATION SUCCEEDED");
		System.out.println("Time: " + (endTime - startTime) + " ms"); 
		System.out.println("----------------------------------------------------");
	}

	//	@Override
	//	public void initSupportDomains() {
	//
	//		//TODO this method could be embedded in the one of the superclass
	//
	//		//Init the support domains of the degenerations in the integration cells
	//		super.initSupportDomains();
	//
	//		//Init the support domains of the smoothing domains
	//		ListIterator<IntegrationDomain> smoothDoms = this.getIntegrationDomains().listIterator();
	//		SmoothingDomain smoothDom;
	//		while (smoothDoms.hasNext()) {
	//			//The current smoothing domain
	//			smoothDom = (SmoothingDomain) smoothDoms.next();
	//
	//			//Initialization of a new support domain
	//			SupportDomain sd = new SupportDomain();
	//
	//			//Set the analysis model, problem driver and constitutive model
	//			sd.setAnalysisModel(smoothDom.getAnalysisModel());
	//			sd.setGlobalAnalysisModel(this.getGlobalAnalysisModel());
	//			sd.setProblemDriver(this.getProblemDriver());
	//			sd.setConstitutiveModel(smoothDom.getConstitutiveModel());
	//
	//			//Fill the nodes list using the support domains of the cells integration points
	//			ListIterator<IntegrationCell> integratinCells = smoothDom.getIntegrationCells().listIterator();
	//			while (integratinCells.hasNext()) {
	//				IntegrationCell integrationCell = integratinCells.next();
	//				ListIterator<Degeneration> degenerations = integrationCell.getDegenerations().listIterator();
	//				while (degenerations.hasNext()) {
	//					Degeneration degeneration = degenerations.next();
	//					ListIterator<MeshfreeNode> nodes = ((SupportDomain) degeneration.getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN)).getNodesList().listIterator();
	//					while (nodes.hasNext()) {
	//						MeshfreeNode node = nodes.next();
	//						if (!(sd.getNodesList().contains(node))) {
	//							sd.addNode(node);
	//						}
	//					} //End loop nodes of support domain 
	//				} //End loop degenerations
	//			} //End loop integration cells
	//
	//			//Set the degeneration
	//			sd.setDegeneration(smoothDom.getDg());
	//			//Set the support node inside the degeneration
	//			smoothDom.getDg().addMeshFreeValue(Degeneration.SUPPORT_DOMAIN, sd); 
	//		//Init the support domains of the degenerations in the integration cells
	//		super.initSupportDomains();
	//
	//		//Init the support domains of the smoothing domains
	//		ListIterator<IntegrationDomain> smoothDoms = this.getIntegrationDomains().listIterator();
	//		SmoothingDomain smoothingDomain;
	//		while (smoothDoms.hasNext()) {
	//			//The current smoothing domain
	//			smoothingDomain = (SmoothingDomain) smoothDoms.next();
	//
	//			//Initialization of a new support domain
	//			SupportDomain sd = new SupportDomain();
	//
	//			//Set the analysis model, problem driver and constitutive model
	//			sd.setAnalysisModel(smoothingDomain.getAnalysisModel());
	//			sd.setGlobalAnalysisModel(this.getGlobalAnalysisModel());
	//			sd.setProblemDriver(this.getProblemDriver());
	//			sd.setConstitutiveModel(smoothingDomain.getConstitutiveModel());
	//
	//			//Fill the nodes list using the support domains of the cells integration points
	//			ListIterator<IntegrationCell> integratinCells = smoothingDomain.getIntegrationCells().listIterator();
	//			while (integratinCells.hasNext()) {
	//				IntegrationCell integrationCell = integratinCells.next();
	//				ListIterator<Degeneration> degenerations = integrationCell.getDegenerations().listIterator();
	//				while (degenerations.hasNext()) {
	//					Degeneration degeneration = degenerations.next();
	//					ListIterator<MeshfreeNode> nodes = ((SupportDomain) degeneration.getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN)).getNodesList().listIterator();
	//					while (nodes.hasNext()) {
	//						MeshfreeNode node = nodes.next();
	//						if (!(sd.getNodesList().contains(node))) {
	//							sd.addNode(node);
	//						}
	//					} //End loop nodes of support domain 
	//				} //End loop degenerations
	//			} //End loop integration cells
	//
	//			//Set the degeneration
	//			sd.setDegeneration(smoothingDomain.getDg());
	//			//Set the support node inside the degeneration
	//			smoothingDomain.getDg().addMeshFreeValue(Degeneration.SUPPORT_DOMAIN, sd); 
	//
	//			sd.init();
	//
	//		} //End loop over the smoothing domains
	//
	//	}



}
