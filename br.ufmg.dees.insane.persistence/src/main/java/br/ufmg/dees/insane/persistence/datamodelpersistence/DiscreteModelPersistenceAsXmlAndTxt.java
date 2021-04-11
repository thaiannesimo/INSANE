/**
 * 
 */
package br.ufmg.dees.insane.persistence.datamodelpersistence;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.StringTokenizer;

import javax.xml.namespace.QName;

import org.apache.axiom.om.OMElement;

import com.itextpdf.text.pdf.hyphenation.TernaryTree.Iterator;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.ReissnerMindlinPlate;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.meshfreemodel.MeshfreeModel;
import br.ufmg.dees.insane.model.meshfreemodel.SmoothedPimMeshfreeModel;
import br.ufmg.dees.insane.model.meshfreemodel.SmoothedPimMeshfreeModel_3D;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.FacetBasedSmoothingDomain;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationCell;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationCellVertex;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationDomain;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.NodeBasedSmoothingDomain;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.SmoothingDomain;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.TriangularIntCell;
import br.ufmg.dees.insane.model.meshfreemodel.node.MeshfreeNode;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;



/**
 * @author lapo
 *
 */
public class DiscreteModelPersistenceAsXmlAndTxt extends DiscreteModelPersistenceAsXml {

	@Override
	public void fillGeometricModelFromFile(OMElement omElement, String ns) {
		//Read the <GeometricModel>
		OMElement geomModelElement = omElement.getFirstChildWithName(new QName(ns, Persistence.GEOMETRIC_MODEL));
		if (geomModelElement != null) {

			if (geomModelElement.getAttribute(new QName(null, "type")) != null) {

				if (geomModelElement.getAttributeValue(new QName(null, "type")).equals("CGAL_Triangulation_3")) {
					this.fillCgalTriangulation3d(geomModelElement, ns);
				}
			} 
		}
	}

	@Override
	public void fillDiscreteModelFromFile(OMElement omElement, String ns) throws Exception {

		//Read the element <DiscreteModel>
		OMElement elmDiscreteModel = omElement.getFirstChildWithName(new QName(ns, "DiscreteModel"));
		if (!(elmDiscreteModel == null)) {
			//Read the model type
			String discreteModelType = elmDiscreteModel.getAttributeValue(new QName(null, "class")).trim();

			//Model instance
			this.setDiscreteModel((MeshfreeModel) Model.createInstance(discreteModelType));

			if (this.getDiscreteModel() instanceof SmoothedPimMeshfreeModel_3D) {
				System.out.println("    3.a SmoothedPimMeshfreeModel_3D");
				
				((SmoothedPimMeshfreeModel_3D) this.getDiscreteModel()).setDomainTopology(this.getGeometricModels3D());
				((SmoothedPimMeshfreeModel) this.getDiscreteModel()).addIntegrationCellAnalysisModel(
						ReissnerMindlinPlate.class.getSimpleName(), new ReissnerMindlinPlate());
			} else {
				this.getDiscreteModel().setDomainTopology(this.getGeometricModel());
			}

			//Fill the discrete model parameters
			System.out.println("    3.b Fill the discrete model parameters");
			this.fillDiscreteModelParametersFromFile(elmDiscreteModel, ns);

			//Fill the nodes list
			System.out.println("    3.c Fill the nodes list");
			this.fillNodesListFromFile(elmDiscreteModel, ns);

			System.out.println("    3.d Fill the integration cells vertices list");
			this.fillIntegrationCellsVerticesListFromFile(elmDiscreteModel, ns);

			//Fill the integration domains list
			System.out.println("    3.e Fill the integration domains list");
			this.fillIntegrationDomainsListFromFile(elmDiscreteModel, ns);

			//Fill the restraints list 
			this.fillRestraintsListFromFile(elmDiscreteModel, ns);

			//Fill the loadings list
			System.out.println("    3.f Fill the loadings list");
			this.fillLoadingsListFromFile(elmDiscreteModel, ns);

			//Fill the scalar functions
			this.fillScalarFunctionsFromFile(elmDiscreteModel, ns);
			this.getDiscreteModel().addScalarFunctions(this.getScalarFunctionsList());

			//Fill the loading combinations
			this.fillLoadCombinationsFromFile(elmDiscreteModel, ns);
			this.getDiscreteModel().addLoadCombinations(this.getLoadCombinationsList());

		}
	}

	@Override
	public void fillNodesListFromFile(OMElement omElement, String ns) throws IOException {
		OMElement nodesListElement = omElement.getFirstChildWithName(new QName(ns, "NodeList"));
		String fileName = nodesListElement.getAttributeValue(new QName(null, "filename")).trim();
		File file = new File(this.getPath() + File.separator + fileName);
		BufferedReader br = new BufferedReader(new FileReader(file));
		String line;
		//Read the first line of the file and check if it corresponds to "#Nodes"
		line = br.readLine();
		if (line.equals("#Nodes")) {

			//Read the number of nodes
			int numberOfNodes = Integer.parseInt(br.readLine().trim());
			int nodesCounter = 1;
			line = br.readLine();
			while ((!line.equals("#End nodes")) || (nodesCounter < numberOfNodes)) {
				MeshfreeNode node = new MeshfreeNode();

				//Use StringTokenizer on the string. 
				StringTokenizer st = new StringTokenizer(line, " ");
				//The node label
				node.setLabel(st.nextToken());
				//The vertex associated to the 
				node.setVertexIndexIn3dTriangulation(Integer.parseInt(st.nextToken()));
				//The coordinates of the node
				IPoint3d point = new IPoint3d();
				point.setX(Double.parseDouble(st.nextToken()));
				point.setY(Double.parseDouble(st.nextToken()));
				point.setZ(Double.parseDouble(st.nextToken()));
				node.setPoint(point);
				//The number of degrees of freedom at the node
				int numberOfDofs = Integer.parseInt(st.nextToken());
				//The degrees of freedom labels
				StringPointValues spv = new StringPointValues();
				for (int i = 0; i < numberOfDofs; i++) {
					spv.addPointValue(st.nextToken());
				}
				node.setNodeValues(Node.DOF_LABELS, spv);
				//The restraints
				BooleanPointValues bpv = new BooleanPointValues();
				for (int i = 0; i < numberOfDofs; i++) {
					bpv.addPointValue(Boolean.parseBoolean(st.nextToken()));
				}
				node.setNodeValues(Node.RESTRAINTS, bpv);
				
				while (st.hasMoreElements()) {
					String nextToken = st.nextToken();
					if (nextToken.equals("MasterDOFs")) {
						StringPointValues masterDofsSpv = new StringPointValues();
						for (int i = 0; i < numberOfDofs; i++) {
							masterDofsSpv.addPointValue(st.nextToken());
						}
						node.setNodeValues(Node.MASTER_SLAVE_DOF, masterDofsSpv);
					} else if (nextToken.equals("PredefinedDisplacements")) {
						DoublePointValues preDispDpv = new DoublePointValues();
						for (int i = 0; i < numberOfDofs; i++) {
							preDispDpv.addPointValue(Double.parseDouble(st.nextToken()));
						}
						node.setNodeValues(Node.PRE_STATE_VARIABLE, preDispDpv);
					}
				}

				this.getDiscreteModel().add(node);

				line = br.readLine();
				nodesCounter++;
			}

			if (!line.equals("#End nodes")) {
				br.close();//Closing the buffered reader
				throw new IOException("The nodes file must end with: #End nodes");
			}

		} else {
			br.close();//Closing the buffered reader
			throw new IOException("The nodes file is not valid");	
		}
		br.close();//Closing the buffered reader
	}

	@Override
	public void fillIntegrationCellsVerticesListFromFile(OMElement omElement, String ns) throws IOException {
		OMElement intCellVerteicesListElement = omElement.getFirstChildWithName(new QName(ns, "IntegrationCellsVerticesList"));
		String fileName = intCellVerteicesListElement.getAttributeValue(new QName(null, "filename")).trim();
		File file = new File(this.getPath() + File.separator + fileName);
		BufferedReader br = new BufferedReader(new FileReader(file));
		String line;
		//Read the first line of the file and check if it corresponds to "#Smoothing domains vertices"
		line = br.readLine();
		if (line.equals("#Smoothing domains vertices")) {

			//Read the number of nodes
			int numberOfVertices = Integer.parseInt(br.readLine().trim());
			int verticesCounter = 1;
			line = br.readLine();
			while ((!line.equals("#End smoothing domains vertices")) || (verticesCounter < numberOfVertices)) {
				IntegrationCellVertex vertex = new IntegrationCellVertex();

				//Use StringTokenizer on the string. 
				StringTokenizer st = new StringTokenizer(line, " ");
				//The vertex label
				vertex.setLabel(st.nextToken());
				//The coordinates of the node
				IPoint3d point = new IPoint3d();
				point.setX(Double.parseDouble(st.nextToken()));
				point.setY(Double.parseDouble(st.nextToken()));
				point.setZ(Double.parseDouble(st.nextToken()));
				vertex.setPoint(point);

				this.getDiscreteModel().addIntegrationCellsVertex(vertex);

				line = br.readLine();
				verticesCounter++;
			}

			if (!line.equals("#End smoothing domains vertices")) {
				br.close();//Closing the buffered reader
				throw new IOException("The integration cells vertices file must end with: #End smoothing domains vertices");
			}

		} else {
			br.close();//Closing the buffered reader
			throw new IOException("The integration cells vertices file must begin with: #Smoothing domains vertices");	
		}
		br.close();//Closing the buffered reader
	}

	@Override
	public void fillIntegrationDomainsListFromFile(OMElement omElement, String ns) throws Exception {
		OMElement intDomainsListElement = omElement.getFirstChildWithName(new QName(ns, "IntegrationDomainsList"));
		java.util.Iterator<OMElement> lists = intDomainsListElement.getChildrenWithName(new QName(ns, "List"));
		while (lists.hasNext()) {
			OMElement list = lists.next();
			String domainName = list.getAttributeValue(new QName(null, "domain_topology")).trim();
			String fileName = list.getAttributeValue(new QName(null, "filename")).trim();
			File file = new File(this.getPath() + File.separator + fileName);
			BufferedReader br = new BufferedReader(new FileReader(file));
			String line;
			//Read the first line of the file and check if it corresponds to "#Smoothing domains"
			line = br.readLine();
			if (line.equals("#Smoothing domains")) {

				//Read the number of smoothing domains
				int numberOfSd = Integer.parseInt(br.readLine().trim());
				int sdCounter = 1;
				line = br.readLine();
				while ((!line.equals("#End smoothing domains")) || (sdCounter < numberOfSd)) {
					//SD1 NodeBasedSmoothingDomain 1 0.018213470756105032 sh1 t3scheme degeneration SolidMeshfree 1 12
					StringTokenizer st = new StringTokenizer(line, " ");
					//Integration domain label
					String label = st.nextToken();
					//Type of smoothing domain
					String intDomainType = st.nextToken();
					SmoothingDomain sd = (SmoothingDomain) IntegrationDomain.createInstance(intDomainType);
					sd.setLabel(label);
					sd.setDomainTopologyName(domainName);
//					System.out.println("        Smoothing domain: " + label);
					//The object which the smoothing domain is associated to
					String sdCentralObjetc = st.nextToken();
					if (sd instanceof NodeBasedSmoothingDomain) {
						((NodeBasedSmoothingDomain) sd).setNode((MeshfreeNode) this.getDiscreteModel().getNode(sdCentralObjetc));
					} else if (sd instanceof FacetBasedSmoothingDomain) {
						((FacetBasedSmoothingDomain) sd).setFacet(sdCentralObjetc);
					} else {
						br.close();//Closing the buffered reader
						throw new IOException("The informed type of Smoothing Domain is not supported");
					}
					//The smoothing domain volume
					sd.setValue(SmoothingDomain.SMOOTHING_AREA, Double.parseDouble(st.nextToken()));
					//The shape function
					sd.setShapeFunction(this.getDiscreteModel().getShapeFunction(st.nextToken()));
					//The support nodes selection scheme
					sd.setSupportNodesStrategy(this.getDiscreteModel().getSupportNodesStrategy(st.nextToken()));
					//The degeneration
					sd.setDg(this.getDiscreteModel().getDegeneration(st.nextToken()));
					//The analysis model
					String analysisModel = st.nextToken();
					if (this.getDiscreteModel().getAnalysisModel(analysisModel) == null) {
						this.getDiscreteModel().add(AnalysisModel.createInstance(analysisModel));
					}
					sd.setAnalysisModel(this.getDiscreteModel().getAnalysisModel(analysisModel));
					//The constitutive model
					String constitutiveModel = st.nextToken();
					ConstitutiveModel cm = ConstitutiveModel.createInstance(constitutiveModel, 
							((SmoothingDomain) sd).getAnalysisModel().getClass().getSimpleName());
					((SmoothingDomain) sd).setConstitutiveModel(cm);
					//The integration order
					int[] intOrder = {0, 0, 0};
					intOrder[0] = Integer.parseInt(st.nextToken());
					intOrder[1] = Integer.parseInt(st.nextToken());
					intOrder[2] = Integer.parseInt(st.nextToken());
					sd.setIntegrationOrder(intOrder);

					//The number of integration cells
					int numberOfIntegrationCells = Integer.parseInt(st.nextToken());
					int integrationCellsCounter = 0;
					while (integrationCellsCounter < numberOfIntegrationCells) {
						integrationCellsCounter++;
						line = br.readLine();
						StringTokenizer intCellSt = new StringTokenizer(line, " ");
						//The label of the integration cell
						String intCellLabel = intCellSt.nextToken();
						//The type of integration cell + info from the smoothing domain
						IntegrationCell intCell = IntegrationCell.createInstance(intCellSt.nextToken());
						intCell.setLabel(intCellLabel);
						intCell.setIntegrationDomain(sd);
						//						intCell.setAnalysisModel(((SmoothingDomain) intCell.getIntegrationDomain()).getAnalysisModel());
						if (this.getDiscreteModel() instanceof SmoothedPimMeshfreeModel_3D) {
							intCell.setAnalysisModel(((SmoothedPimMeshfreeModel) this.getDiscreteModel())
									.getIntegrationCellAnalysisModel(ReissnerMindlinPlate.class.getSimpleName()));
						} else {
							intCell.setAnalysisModel(((SmoothingDomain) intCell.getIntegrationDomain()).getAnalysisModel());
						}
						ConstitutiveModel intCellCm = ConstitutiveModel.createInstance(constitutiveModel, intCell.getAnalysisModel().getClass().getSimpleName());
						intCell.setConstitutiveModel(intCellCm);
						intCell.addDegeneration(this.getDiscreteModel().getDegeneration(((SmoothingDomain) sd).getDg().getOriginalLabel()));
						//The incidence
						if (intCell instanceof TriangularIntCell) {
							intCell.addVertex(this.getDiscreteModel().getIntegrationCellsVertex(intCellSt.nextToken()));
							intCell.addVertex(this.getDiscreteModel().getIntegrationCellsVertex(intCellSt.nextToken()));
							intCell.addVertex(this.getDiscreteModel().getIntegrationCellsVertex(intCellSt.nextToken()));
						} else {
							br.close();//Closing the buffered reader
							throw new IOException("The informed type of integration cell is not supported");
						}
						//Check if the integration cell is on the boundary
						//this.boundaryCheck(sd, intCell);

						//The normal vector
						double[] outwardNormal = new double[3];
						outwardNormal[0] = Double.parseDouble(intCellSt.nextToken());
						outwardNormal[1] = Double.parseDouble(intCellSt.nextToken());
						outwardNormal[2] = Double.parseDouble(intCellSt.nextToken());
						intCell.addValue(IntegrationCell.OUTWARD_NORMAL, outwardNormal);
						
						if (intCellSt.hasMoreTokens()) {
							String containingFacet = intCellSt.nextToken();
							StringTokenizer vertexLabelTokenizer = new StringTokenizer(containingFacet, "-");
							vertexLabelTokenizer.nextToken();//c
							int cellIndex = Integer.parseInt(vertexLabelTokenizer.nextToken());
							vertexLabelTokenizer.nextToken();//i
							int facetIndex = Integer.parseInt(vertexLabelTokenizer.nextToken());
							int[] facet = {cellIndex, facetIndex};
							intCell.getDegenerations().get(0).getMeshFreeValues().put(Degeneration.FACE, facet);
						} else {
							for (IntegrationCellVertex intCellVertex : intCell.getIncidence()) {
								if (intCellVertex.getLabel().contains("c-")) {
									StringTokenizer vertexLabelTokenizer = new StringTokenizer(intCellVertex.getLabel(), "-");
									vertexLabelTokenizer.nextToken();//c
									int cellIndex = Integer.parseInt(vertexLabelTokenizer.nextToken());
									intCell.getDegenerations().get(0).getMeshFreeValues().put(Degeneration.TETRAHEDRON, cellIndex);
								}
							}
						}
						
						intCell.initShape();

						sd.addIntegrationCell(intCell);
					}//End integration cells

					this.getDiscreteModel().addIntegrationDomain(sd);

					sdCounter++;
					line = br.readLine();
				}

				if (!line.equals("#End smoothing domains")) {
					br.close();//Closing the buffered reader
					throw new IOException("The smoothing domains file must end with: #End smoothing domains");
				}

			} else {
				br.close();//Closing the buffered reader
				throw new IOException("The integration domains file must begin with: #Smoothing domains");	
			}
			br.close();//Closing the buffered reader

		}
	}

	private void boundaryCheck(SmoothingDomain sd, IntegrationCell intCell) throws IOException {
		if (sd instanceof NodeBasedSmoothingDomain) {
			/*
			 * For an NS domain, an integration cell is on the boundary if one of 
			 * its incidence vertices corresponds to a node, or if two of its 
			 * incidence vertices lie on two edges
			 */
			String labelsUnion = "";
			for (IntegrationCellVertex vertex : intCell.getIncidence()) {
				labelsUnion += vertex.getLabel();
			}
			int numberOfEdgeVertices = labelsUnion.length() - labelsUnion.replaceAll("e", "").length();
			if (labelsUnion.contains("n") && numberOfEdgeVertices != 2 && labelsUnion.contains("c") && labelsUnion.contains("i")) {
				/*
				 * The facet is composed by a node, and edge vertex, and a circumcenter.
				 */
				for (IntegrationCellVertex vertex : intCell.getIncidence()) {
					String vertexLabel = vertex.getLabel();
					if (vertexLabel.contains("c") && vertexLabel.contains("i")) {
						StringTokenizer vertexLabelTokenizer = new StringTokenizer(vertexLabel, "-");
						vertexLabelTokenizer.nextToken();
						int cellIndex = Integer.parseInt(vertexLabelTokenizer.nextToken());
						vertexLabelTokenizer.nextToken();
						int facetIndex = Integer.parseInt(vertexLabelTokenizer.nextToken());
						int[] facet = {cellIndex, facetIndex};
						intCell.getDegenerations().get(0).getMeshFreeValues().put(Degeneration.FACE, facet);
					} 
				}
				
			} else if (labelsUnion.contains("n") && numberOfEdgeVertices == 2) {
				/*
				 * The facet is composed by a node and two edge vertices. In order to identify the facet, 
				 * the other integration cell that share the same two edge vertices must be found.
				 */
				String[] edgeVertexLabels = {" ", " "};
				int edgeVertexCounter = 0;
				for (IntegrationCellVertex vertex : intCell.getIncidence()) {
					String vertexLabel = vertex.getLabel();
					if (vertexLabel.contains("e")) {
						edgeVertexLabels[edgeVertexCounter] = vertex.getLabel();
						edgeVertexCounter++;
					}
				}
				for (IntegrationCell auxiliaryIntCell : sd.getIntegrationCells()) {
					String auxiliaryLabelsUnion = "";
					for (IntegrationCellVertex vertex : auxiliaryIntCell.getIncidence()) {
						auxiliaryLabelsUnion += vertex.getLabel();
					}
					if (auxiliaryLabelsUnion.contains(edgeVertexLabels[0]) && auxiliaryLabelsUnion.contains(edgeVertexLabels[1])) {
						for (IntegrationCellVertex vertex : auxiliaryIntCell.getIncidence()) {
							if (vertex.getLabel().contains("c") && vertex.getLabel().contains("i")) {
								StringTokenizer vertexLabelTokenizer = new StringTokenizer(vertex.getLabel(), "-");
								vertexLabelTokenizer.nextToken();
								int cellIndex = Integer.parseInt(vertexLabelTokenizer.nextToken());
								vertexLabelTokenizer.nextToken();
								int facetIndex = Integer.parseInt(vertexLabelTokenizer.nextToken());
								int[] facet = {cellIndex, facetIndex};
								intCell.getDegenerations().get(0).getMeshFreeValues().put(Degeneration.FACE, facet);
							}
						}
					}
				}
				
			} else if ((!labelsUnion.contains("n")) && numberOfEdgeVertices == 2 && labelsUnion.contains("c") && labelsUnion.contains("i")) {
				/**
				 * The facet is composed by two edge vertices and a circumcenter.
				 */
				for (IntegrationCellVertex vertex : intCell.getIncidence()) {
					String vertexLabel = vertex.getLabel();
					if (vertexLabel.contains("c") && vertexLabel.contains("i")) {
						StringTokenizer vertexLabelTokenizer = new StringTokenizer(vertexLabel, "-");
						vertexLabelTokenizer.nextToken();
						int cellIndex = Integer.parseInt(vertexLabelTokenizer.nextToken());
						vertexLabelTokenizer.nextToken();
						int facetIndex = Integer.parseInt(vertexLabelTokenizer.nextToken());
						int[] facet = {cellIndex, facetIndex};
						intCell.getDegenerations().get(0).getMeshFreeValues().put(Degeneration.FACE, facet);
					} 
				}
			}
		} else {
			throw new IOException("The informed type of Smoothing Domain is not supported");
		}
	}

}
