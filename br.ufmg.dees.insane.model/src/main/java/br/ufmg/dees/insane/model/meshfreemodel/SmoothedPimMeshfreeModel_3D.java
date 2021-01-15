/**
 * 
 */
package br.ufmg.dees.insane.model.meshfreemodel;

import java.util.HashMap;
import java.util.ListIterator;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.discretevalues.DiscreteDomainValue;
import br.ufmg.dees.insane.model.discretevalues.DiscreteValues;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.meshfreemodel.SmoothedPimMeshfreeModel;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationCell;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationDomain;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.SmoothingDomain;
import br.ufmg.dees.insane.model.meshfreemodel.node.MeshfreeNode;
import br.ufmg.dees.insane.model.meshfreemodel.supportdomain.SupportDomain;
import br.ufmg.dees.insane.model.meshfreemodel.supportdomain.T3Scheme;

/**
 * The class SmoothedPimMeshfreeModel_3D represents a three-dimensional model 
 * based on the SPIM theory. It extends the class SmoothedPimMeshfreeModel in 
 * order to add and attribute capable to represent a three-dimensional domain 
 * topology. This attribute is an instance of the class TriangulationDataStructure3D, 
 * that is a wrapper for the CGAL 3D Triangulation package. 
 * 
 * @author Lapo Gori
 * @since january 2021
 *
 */
public class SmoothedPimMeshfreeModel_3D extends SmoothedPimMeshfreeModel {

	private HashMap<String, TriangulationDataStructure3D> domainTopologies;

	/**
	 * 
	 */
	public SmoothedPimMeshfreeModel_3D() {
		// TODO Auto-generated constructor stub
	}

	public void setDomainTopology(HashMap<String, TriangulationDataStructure3D> domainTopologies) {
		this.domainTopologies = domainTopologies;
	}

	public void addDomainTopology(String key, TriangulationDataStructure3D domain) {
		this.domainTopologies.put(key, domain);
	}

	public TriangulationDataStructure3D getDomainTopology(String key) {
		return this.domainTopologies.get(key);
	}
	
	public HashMap<String, TriangulationDataStructure3D> getDomainTopologies() {
		return this.domainTopologies;
	}
	
	@Override
	public void initSupportDomains() {
		this.computeSupportDomainsOnSmoothingDomainsBoundary();
		this.computeGeneralSmoothingDomains();
	}

	/**
	 * It finds the support nodes for the integration points on the 
	 * boundary of each smoothing domain.
	 */
	private void computeSupportDomainsOnSmoothingDomainsBoundary() {

		System.out.println("----------------------------------------------------");
		System.out.println("Selection of the support nodes on the boundary of the smoothing domains");
		final long startTime = System.currentTimeMillis();

		//Loop over the integration domains
		ExecutorService executor = Executors.newFixedThreadPool(
				Runtime.getRuntime().availableProcessors());
		ListIterator<IntegrationDomain> intDoms = this.getIntegrationDomains().listIterator();
		while (intDoms.hasNext()) {
			SmoothingDomain intDom = (SmoothingDomain) intDoms.next();

			Runnable runnable = new Runnable() {

				private IntegrationDomain currentIntegrationDomain;
				private SmoothedPimMeshfreeModel_3D model;

				@Override
				public void run() {
					//Loop over the integration cells of each integration domain
					ListIterator<IntegrationCell> intCells = currentIntegrationDomain.getIntegrationCells().listIterator();
					//					ListIterator<IntegrationCell> intCells = intDom.getIntegrationCells().listIterator();
					while (intCells.hasNext()) {
						IntegrationCell intCell = intCells.next();
						//Loop over the integration points of each integration cell
						ListIterator<Degeneration> dgs = intCell.getDegenerations().listIterator();
						while (dgs.hasNext()) {
							//This degeneration
							Degeneration dg = dgs.next();
							//Initialization of a new support domain
							SupportDomain sd = new SupportDomain();
							//Set the analysis model, problem driver and constitutive model
							sd.setAnalysisModel(intCell.getAnalysisModel());
							sd.setGlobalAnalysisModel(this.model.getGlobalAnalysisModel());
							sd.setProblemDriver(this.model.getProblemDriver());
							sd.setConstitutiveModel(intCell.getConstitutiveModel());
							//Set the degeneration
							sd.setDegeneration(dg);
							//Set the support node inside the degeneration
							dg.addMeshFreeValue(Degeneration.SUPPORT_DOMAIN, sd);
							//Find the support nodes
							currentIntegrationDomain.getSupportNodesStrategy().findSupportDomain(sd, 
									this.model.getDomainTopology(intDom.getDomainTopologyName()), 
									this.model);
							//Initialization of the support domain
							sd.init();
						}
					}

				}

				private Runnable setAttributes(IntegrationDomain integrationDomain, MeshfreeModel model) {
					this.currentIntegrationDomain = integrationDomain;
					this.model = (SmoothedPimMeshfreeModel_3D) model;
					return this;
				}

			}.setAttributes(intDom, this);
			executor.execute(runnable);
		}
		executor.shutdown();
		try {
			executor.awaitTermination(Long.MAX_VALUE, TimeUnit.NANOSECONDS);
		} catch (InterruptedException e) {
			e.printStackTrace();
		}

		//Loop over the loadings
		//		ListIterator<DiscreteValues> loadings = this.meshfreeLoadings.listIterator();
		//		DiscreteDomainValue value;
		//		while (loadings.hasNext()) {
		//			//Loop over the domain values
		//			ListIterator<DiscreteDomainValue> values = loadings.next().getDomainValues();
		//			while (values.hasNext()) {
		//				//This value
		//				value = values.next();
		//				//Loop over the integration points
		//				ListIterator<Degeneration> dgs = value.getIntegrationPoints().listIterator();
		//				while (dgs.hasNext()) {
		//					//The current degeneration
		//					Degeneration dg = dgs.next();
		//					//Initialization of a new support domain
		//					SupportDomain sd = new SupportDomain();
		//					//Set the analysis model, problem driver and constitutive model
		//					sd.setAnalysisModel(value.getBaseAnalysisModel());
		//					sd.setGlobalAnalysisModel(this.getGlobalAnalysisModel());
		//					sd.setProblemDriver(this.getProblemDriver());
		//					//Set the degeneration
		//					sd.setDegeneration(dg);
		//					//Set the support node inside the degeneration
		//					dg.addMeshFreeValue(Degeneration.SUPPORT_DOMAIN, sd);
		//					//Find the support nodes
		//					//TODO See if it's possible to add a selection scheme directly to the load
		//					T3Scheme t3scheme = new T3Scheme();
		//					t3scheme.findSupportDomain(sd, this.domainTopology);
		//					//Initialization of the support domain
		//					sd.init();
		//				}
		//			}
		//		}

		long endTime = System.currentTimeMillis();
		System.out.println("OPERATION SUCCEEDED");
		System.out.println("Time: " + (endTime - startTime) + " ms"); 
		System.out.println("----------------------------------------------------");
	}

	/**
	 * Compute the general support domain of each smoothing domain, using 
	 * the support domains of the integration points on its boundary.
	 */
	private void computeGeneralSmoothingDomains() {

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
					//Computes the nodes in the general support domain
					SupportDomain generalSupportDomain = new SupportDomain();
					generalSupportDomain.setAnalysisModel(currentSmoothingDomain.getAnalysisModel());
					generalSupportDomain.setGlobalAnalysisModel(model.getGlobalAnalysisModel());
					generalSupportDomain.setProblemDriver(model.getProblemDriver());
					generalSupportDomain.setConstitutiveModel(currentSmoothingDomain.getConstitutiveModel());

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



}
