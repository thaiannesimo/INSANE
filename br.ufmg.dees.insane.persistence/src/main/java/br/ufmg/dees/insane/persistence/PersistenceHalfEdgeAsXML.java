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
package br.ufmg.dees.insane.persistence;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.ListIterator;
import java.util.Observable;
import java.util.Observer;
import java.util.StringTokenizer;

import javanet.staxutils.StaxUtilsXMLOutputFactory;

import javax.xml.namespace.QName;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLOutputFactory;
import javax.xml.stream.XMLStreamReader;
import javax.xml.stream.XMLStreamWriter;

import org.apache.axiom.om.OMAbstractFactory;
import org.apache.axiom.om.OMDocument;
import org.apache.axiom.om.OMElement;
import org.apache.axiom.om.OMFactory;
import org.apache.axiom.om.OMNamespace;
import org.apache.axiom.om.impl.builder.StAXOMBuilder;

import br.ufmg.dees.insane.analysisModel.Axisymmetric;
import br.ufmg.dees.insane.analysisModel.BFSKirchhoffPlate;
import br.ufmg.dees.insane.analysisModel.Beam;
import br.ufmg.dees.insane.analysisModel.CKZKirchhoffPlate;
import br.ufmg.dees.insane.analysisModel.CKZPlaneShell;
import br.ufmg.dees.insane.analysisModel.CowperKirchhoffPlate;
import br.ufmg.dees.insane.analysisModel.DiscreteKirchhoffQuadrilateralPlate;
import br.ufmg.dees.insane.analysisModel.DiscreteKirchhoffQuadrilateralShell;
import br.ufmg.dees.insane.analysisModel.DiscreteKirchhoffTriangularPlate;
import br.ufmg.dees.insane.analysisModel.DiscreteKirchhoffTriangularShell;
import br.ufmg.dees.insane.analysisModel.EulerSpaceFrame;
import br.ufmg.dees.insane.analysisModel.Grid;
import br.ufmg.dees.insane.analysisModel.Heterosis;
import br.ufmg.dees.insane.analysisModel.LineStretch;
import br.ufmg.dees.insane.analysisModel.Line_1D;
import br.ufmg.dees.insane.analysisModel.Line_2D;
import br.ufmg.dees.insane.analysisModel.Line_3D;
import br.ufmg.dees.insane.analysisModel.MZCKirchhoffPlate;
import br.ufmg.dees.insane.analysisModel.MZCPlaneShell;
import br.ufmg.dees.insane.analysisModel.PlaneFrame;
import br.ufmg.dees.insane.analysisModel.PlaneStrain;
import br.ufmg.dees.insane.analysisModel.PlaneStrainCosserat;
import br.ufmg.dees.insane.analysisModel.PlaneStress;
import br.ufmg.dees.insane.analysisModel.PlaneStressMfree;
import br.ufmg.dees.insane.analysisModel.PlaneStressMicroplane;
import br.ufmg.dees.insane.analysisModel.PlaneTruss;
import br.ufmg.dees.insane.analysisModel.PolarPlaneStrain;
import br.ufmg.dees.insane.analysisModel.PolarPlaneStrainMicroplane;
import br.ufmg.dees.insane.analysisModel.PolarPlaneStress;
import br.ufmg.dees.insane.analysisModel.PolarPlaneStressMicroplane;
import br.ufmg.dees.insane.analysisModel.ReissnerMindlinPlaneShell;
import br.ufmg.dees.insane.analysisModel.ReissnerMindlinPlate;
import br.ufmg.dees.insane.analysisModel.Solid;
import br.ufmg.dees.insane.analysisModel.SpaceFrame;
import br.ufmg.dees.insane.analysisModel.SpaceTruss;
import br.ufmg.dees.insane.analysisModel.StretchPolarPlaneStrain;
import br.ufmg.dees.insane.analysisModel.StretchPolarPlaneStrainMicroplane;
import br.ufmg.dees.insane.analysisModel.StretchPolarPlaneStress;
import br.ufmg.dees.insane.analysisModel.StretchPolarPlaneStressMicroplane;
import br.ufmg.dees.insane.analysisModel.TimoSpaceFrame;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Loop;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.PlanarSubdivision;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.materialMedia.material.Concrete;
import br.ufmg.dees.insane.materialMedia.material.ConcreteCohesiveCrack;
import br.ufmg.dees.insane.materialMedia.material.DamageMaterial;
import br.ufmg.dees.insane.materialMedia.material.ElastoPlasticMaterial;
import br.ufmg.dees.insane.materialMedia.material.FractureMechanicsBasedMaterials;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.material.MicromorphicMaterial;
import br.ufmg.dees.insane.materialMedia.material.MicroplaneMaterial;
import br.ufmg.dees.insane.materialMedia.material.PolarMicroplaneDamage;
import br.ufmg.dees.insane.materialMedia.material.Steel;
import br.ufmg.dees.insane.materialMedia.material.StretchPolarMicroplaneDamage;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.solution.DynamicEquilibriumPath;
import br.ufmg.dees.insane.solution.DynamicNonLinearSolution;
import br.ufmg.dees.insane.solution.iterativeStrategy.DisplacementControl;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.pointValues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointValues.DoublePointValues;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;

/**
 * 
 * 
 * @author Samuel Silva Penna
 * @since 07/06/2010
 */
public class PersistenceHalfEdgeAsXML implements Persistence, Observer {

	private static final long serialVersionUID = 1L;

	/** The Model of this persistence. */
	private HalfEdgeDataStructure heModel;
	private LinkedList<PlanarSubdivision> solidsList = new LinkedList<PlanarSubdivision>();
	private HashMap<String, Vertex> verticesMap = new HashMap<String, Vertex>();
	
	private LinkedList<Vertex> vertices = new LinkedList<Vertex>();
	private LinkedList<Edge> edges = new LinkedList<Edge>();
	private LinkedList<Face> faces = new LinkedList<Face>();
	
	private StringPointValues dofLabels;

//	private int q = 0;
//	private int cont = 0;
	private static int printSteps = 1;
	private static String path = "";
	private static String fileName = "model";

	// creating the axiom factory
	private static OMFactory fac;

	// creating a namespace
	private static OMNamespace omNs;

	// Creating root element "Insane"
	private static OMElement root;

	// Creating root element "Model"
//	private static OMElement elmModel;

	/** The OMElement (root xml element=insane) which will be serialized. */
	private static OMElement docOutput;

	/**
	 * Initialize this persistence.
	 */
	public void init() {
		// creating the axiom factory
		fac = OMAbstractFactory.getOMFactory();
		// creating a namespace
		omNs = fac.createOMNamespace("http://www.dees.ufmg.br","");
		//omNs.
		// Creating root element "Insane"
		root = fac.createOMElement("Insane", "http://www.dees.ufmg.br",null);
		root.declareNamespace(omNs);
		root.declareNamespace("http://www.w3.org/2001/XMLSchema-instance", "xsi");
		root.addAttribute("xsi:schemaLocation", "http://www.dees.ufmg.br insane.xsd", null);
	}

	/**
	 * Generates an Insane Model Object from a XML file. The AXIOM (Axis2 api)
	 * is used to handle the reading of the xml
	 * @param fileName The output file name
	 * @throws Exception An Exception can be thrown
	 */
	// @SuppressWarnings({ "unchecked" })
	public void fillInsaneFromFile(String fileName) throws Exception {
		// getting the root element: "Insane"
		OMElement root = readXmlFile(fileName);
		PersistenceHalfEdgeAsXML.fileName = fileName;
		
		// ns= main namespace: needed when finding getFirstChildWithName;
		String ns = root.getNamespace().getNamespaceURI();
		
		fillModelFromFile(fileName, root, ns);
		fillSolutionFromFile(fileName, root, ns);
		fillProblemDriverFromFile(fileName, root, ns);
		fillGlobalAnalysisModelFromFile(fileName, root, ns);
		fillNodesListFromFile(fileName, root, ns);
		fillMaterialsListFromFile(fileName, root, ns);
		fillCrossSetionsListFromFile(fileName, root, ns);
		fillElementsListFromFile(fileName, root, ns);
		//fillLoadingsFromFile(fileName);
	}

	/**
	 * This method fill the model.
	 * @param fileName the with data.
	 * @throws Exception The exception.
	 */
//	@SuppressWarnings("unchecked")
	public void fillModelFromFile(String fileName, OMElement root, String ns) throws Exception {
		// All the classes which will be instantiated are declared here
		 heModel = new HalfEdgeDataStructure();
		
		try {
			// Read "<Model ...>"
			OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));
			if (!(modelElement == null)) {
				if ((modelElement.getAttributeValue(new QName(null, "class"))).trim().equals("FemModel")) {
					heModel.setId("FemModel");
				} else if ((modelElement.getAttributeValue(new QName(null, "class"))).trim().equals("MfreeModel")) {
					heModel.setId("MfreeModel");
				} else if ((modelElement.getAttributeValue(new QName(null, "class"))).trim().equals("XFemModel")) {
					heModel.setId("XFemModel");
				} else {
					throw new Exception("Invalid Model Class");
				}
			} 
			
			heModel.setSolidList(solidsList);
			heModel.setVertices(vertices);
			heModel.setEdges(edges);
			heModel.setFaces(faces);
			
		} catch (Exception e) {
			System.out.println("Error fill model");
		}
	}

	/**
	 * This method fill the solution.
	 * @param fileName the with data.
	 * @throws Exception The exception.
	 */
	@SuppressWarnings("unchecked")
	public void fillSolutionFromFile(String fileName, OMElement root, String ns) throws Exception {
		
		try {
			// Read "<Solution ...>"
			OMElement solElement = root.getFirstChildWithName(new QName(ns, "Solution"));
			if ((solElement.getAttributeValue(new QName(null, "class"))).trim().equals("SteadyState")) {
				heModel.setValue("Solution", "SteadyState");
			} else if ((solElement.getAttributeValue(new QName(null, "class"))).trim().equals("StaticEquilibriumPath")) {
				heModel.setValue("Solution", "StaticEquilibriumPath");
			} else if ((solElement.getAttributeValue(new QName(null, "class"))).trim().equals("ModalVibration")) {
				heModel.setValue("Solution", "ModalVibration");
			} else if ((solElement.getAttributeValue(new QName(null, "class"))).trim().equals("NewmarkBeta")) {
				heModel.setValue("Solution", "NewmarkBeta");
			} else if ((solElement.getAttributeValue(new QName(null, "class"))).trim().equals("AccelerationSuperposition")) {
				heModel.setValue("Solution", "AccelerationSuperposition");
			} else if ((solElement.getAttributeValue(new QName(null, "class"))).trim().equals("DisplacementSuperposition")) {
				heModel.setValue("Solution", "DisplacementSuperposition");
			} else if ((solElement.getAttributeValue(new QName(null, "class"))).trim().equals("CentralDifference")) {
				heModel.setValue("Solution", "CentralDifference");
			} else if ((solElement.getAttributeValue(new QName(null, "class"))).trim().equals("WilsonTheta")) {
				heModel.setValue("Solution", "WilsonTheta");
			} else if ((solElement.getAttributeValue(new QName(null, "class"))).trim().equals("NonLinearNewmarkBeta")) {
				heModel.setValue("Solution", "NonLinearNewmarkBeta");
			} else if ((solElement.getAttributeValue(new QName(null, "class"))).trim().equals("NonLinearWilsonTheta")) {
				heModel.setValue("Solution", "NonLinearWilsonTheta");
			} else {
				throw new Exception("Invalid Solution Class");
			}

			String text;
			// Read "<NumMaxSteps ...>"
			OMElement xmlElement = solElement.getFirstChildWithName(new QName(ns, "NumMaxSteps"));
			if (!(xmlElement == null)) {
				text = xmlElement.getText().trim();
				heModel.setValue("NumMaxSteps", Integer.parseInt(text));
			}

			// Read "<PrintSteps ...>"
			xmlElement = solElement.getFirstChildWithName(new QName(ns, "PrintSteps"));
			if (!(xmlElement == null)) {
				text = xmlElement.getText().trim();
				heModel.setValue("PrintSteps", Integer.parseInt(text));
			}
			
			// Read "<StepNumber ...>"
			xmlElement = solElement.getFirstChildWithName(new QName(ns, "StepNumber"));
			if (!(xmlElement == null)) {
				text = xmlElement.getText().trim();
				heModel.setValue("StepNumber", Integer.parseInt(text));
			}
			
			// Read "<FinalLoadFactor ...>"
			xmlElement = solElement.getFirstChildWithName(new QName(ns, "FinalLoadFactor"));
			if (!(xmlElement == null)) {
				text = xmlElement.getText().trim();
				heModel.setValue("FinalLoadFactor", Double.parseDouble(text));
			}

			// Read "<Step ...>"
			OMElement stepElement = solElement.getFirstChildWithName(new QName(ns, "Step"));
			if (!(stepElement == null)) {
				if ((stepElement.getAttributeValue(new QName(null, "class"))).trim().equals("StandardNewtonRaphson")) {
					heModel.setValue("Step", "StandardNewtonRaphson");
				} else if ((stepElement.getAttributeValue(new QName(null, "class"))).trim().equals("ModifiedNewtonRaphson")) {
					heModel.setValue("Step", "ModifiedNewtonRaphson");
				} else if ((stepElement.getAttributeValue(new QName(null, "class"))).trim().equals("OrthogonalResidueStandardNewtonRaphson")) {
					heModel.setValue("Step", "OrthogonalResidueStandardNewtonRaphson");
				} else {
					throw new Exception("Invalid Step Class");
				}
				xmlElement = stepElement.getFirstChildWithName(new QName(ns, "NumMaxIterations"));
				if (!(xmlElement == null)) {
					text = xmlElement.getText().trim();
					heModel.setValue("NumMaxIterations", Integer.parseInt(text));
				}

				// Read "<Tolerance ...>"
				xmlElement = stepElement.getFirstChildWithName(new QName(ns, "Tolerance"));
				if (!(xmlElement == null)) {
					text = xmlElement.getText().trim();
					heModel.setValue("Tolerance", Double.parseDouble(text));
				}

				// Read "<ConvergenceType ...>"
				xmlElement = stepElement.getFirstChildWithName(new QName(ns, "ConvergenceType"));
				if (!(xmlElement == null)) {
					text = xmlElement.getText().trim();
					heModel.setValue("ConvergenceType", Byte.parseByte(text));
				}

				xmlElement = stepElement.getFirstChildWithName(new QName(ns, "DisplacementMax"));
				if (!(xmlElement == null)) {
					text = xmlElement.getText().trim();
					heModel.setValue("DisplacementMax", Double.parseDouble(text));
				}

			} 

			// Read "<ToleranceControl ...>"
			OMElement toleranceControlElement = solElement.getFirstChildWithName(new QName(ns, "ToleranceControl"));
			if (!(toleranceControlElement == null)) {
				heModel.setValue("ToleranceControl", true);

				// Read "<IncrementalFactor ...>"
				xmlElement = toleranceControlElement.getFirstChildWithName(new QName(ns, "IncrementalFactor"));
				if (!(xmlElement == null)) {
					text = xmlElement.getText().trim();
					heModel.setValue("IncrementalFactor",Double.parseDouble(text));
				}

				// Read "<IterationControl ...>"
				xmlElement = toleranceControlElement.getFirstChildWithName(new QName(ns, "IterationControl"));
				if (!(xmlElement == null)) {
					text = xmlElement.getText().trim();
					heModel.setValue("IterationControl", Integer.parseInt(text));
				}

				// Read "<ToleranceLimit ...>"
				xmlElement = toleranceControlElement.getFirstChildWithName(new QName(ns, "ToleranceLimit"));
				if (!(xmlElement == null)) {
					text = xmlElement.getText().trim();
					heModel.setValue("IterationControl", Double.parseDouble(text));
				}
				
			} 

			// Read "<IterativeStrategyList ...>"
			OMElement iterStragListElement = solElement.getFirstChildWithName(new QName(ns, "IterativeStrategyList"));
			if (!(iterStragListElement == null)) {
				// read each IterativeStrategy
				Iterator<OMElement> iterStragListIter = iterStragListElement.getChildElements();
				while (iterStragListIter.hasNext()) {
					OMElement isNode = iterStragListIter.next();
					if (!(isNode == null) && (isNode.getLocalName().trim().equals("IterativeStrategy"))) {
						String isClass = (isNode.getAttributeValue(new QName(null, "class"))).trim();
						String isLoadFactor = (isNode.getAttributeValue(new QName(null, "LoadFactor"))).trim();
						heModel.setValue("LoadFactor", Double.parseDouble(isLoadFactor));
						if (isClass.equals("CilindricalArcLengthControl")) {
							heModel.setValue("IterativeStrategy", "CilindricalArcLengthControl");
						} else if (isClass.equals("InitialOrthogonalArcLengthControl")) {
							heModel.setValue("IterativeStrategy", "InitialOrthogonalArcLengthControl");
						} else if (isClass.equals("UpdateOrthogonalArcLengthControl")) {
							heModel.setValue("IterativeStrategy", "UpdateOrthogonalArcLengthControl");
						} else if (isClass.equals("DisplacementControl")) {
							heModel.setValue("IterativeStrategy", "DisplacementControl");
						} else if (isClass.equals("GeneralizedDisplacementControl")) {
							heModel.setValue("IterativeStrategy", "GeneralizedDisplacementControl");
						} else if (isClass.equals("LoadControl")) {
							heModel.setValue("IterativeStrategy", "LoadControl");
						} else if (isClass.equals("OrthogonalResidueControl")) {
							heModel.setValue("IterativeStrategy", "OrthogonalResidueControl");
						} else if (isClass.equals("WorkControl")) {
							heModel.setValue("IterativeStrategy", "WorkControl");
						} else {
							throw new Exception("Invalid IterativeStrategy Class");
						}
						
//						xmlElement = isNode.getFirstChildWithName(new QName(ns, "LoadFactor"));
//						if (!(xmlElement == null)) {
//						}

						// Read "<NodeControl ...>"
						xmlElement = isNode.getFirstChildWithName(new QName(ns, "NodeControl"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue("NodeControl", text);
						}

						// Read "<DirectionControl ...>"
						xmlElement = isNode.getFirstChildWithName(new QName(ns, "DirectionControl"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							try {
								heModel.setValue("DirectionControl", Integer.parseInt(text));
							} catch (NumberFormatException e) {
								text = text.toLowerCase();
								if (text.equals("x")) {
									heModel.setValue("DirectionControl", DisplacementControl.DIRECTION_X);
								} else if (text.equals("y")) {
									heModel.setValue("DirectionControl", DisplacementControl.DIRECTION_Y);
								} else if (text.equals("z")) {
									heModel.setValue("DirectionControl", DisplacementControl.DIRECTION_Z);
								} else {
									throw new Exception("Invalid Direction Control");
								}
							}
						}
						
					} // end of if
				} // enf of while (iterStragListIter.hasNext())
			} // end of if (!(iterStragListElement==null)){

			// Read "<ModalProblem ...>"
			xmlElement = solElement.getFirstChildWithName(new QName(ns, "ModalProblem"));
			if (!(xmlElement == null)) {
				if ((xmlElement.getAttributeValue(new QName(null, "type"))).trim().equals("InverseIteration")) {
					heModel.setValue("ModalProblem", "InverseIteration");
				} else if ((xmlElement.getAttributeValue(new QName(null, "type"))).trim().equals("SubspaceIteration")) {
					heModel.setValue("ModalProblem", "SubspaceIteration");
				} else {
					throw new Exception("Invalid IterationType Class");
				}
				// Read "<NumberOfModes ...>"
				OMElement xmlNumberOfModes = xmlElement.getFirstChildWithName(new QName(ns, "NumberOfModes"));
				if (!(xmlNumberOfModes == null)) {
					text = xmlNumberOfModes.getText().trim();
					heModel.setValue("NumberOfModes", Integer.parseInt(text));
				}
				// Read "<Precision ...>"
				xmlNumberOfModes = xmlElement.getFirstChildWithName(new QName(ns, "Precision"));
				if (!(xmlNumberOfModes == null)) {
					text = xmlNumberOfModes.getText().trim();
					heModel.setValue("Precision", Double.parseDouble(text));
				}
			}

			// Read "<EndTime ...>"
			xmlElement = solElement.getFirstChildWithName(new QName(ns, "EndTime"));
			if (!(xmlElement == null)) {
				text = xmlElement.getText().trim();
				heModel.setValue("EndTime", Double.parseDouble(text));
			}

			// Read "<TimeStepLength ...>"
			xmlElement = solElement.getFirstChildWithName(new QName(ns, "TimeStepLength"));
			if (!(xmlElement == null)) {
				text = xmlElement.getText().trim();
				heModel.setValue("TimeStepLength", Double.parseDouble(text));
			}

			// Read "<HilberFactor ...>"
			xmlElement = solElement.getFirstChildWithName(new QName(ns, "HilberFactor"));
			if (!(xmlElement == null)) {
				text = xmlElement.getText().trim();
				heModel.setValue("HilberFactor", Double.parseDouble(text));
			}

			// Read "<NewmarkFactor ...>"
			xmlElement = solElement.getFirstChildWithName(new QName(ns, "NewmarkFactor"));
			if (!(xmlElement == null)) {
				text = xmlElement.getText().trim();
				heModel.setValue("NewmarkFactor", Double.parseDouble(text));
			}

			// Read "<NumericalDampingFactor ...>"
			xmlElement = solElement.getFirstChildWithName(new QName(ns, "NumericalDampingFactor"));
			if (!(xmlElement == null)) {
				text = xmlElement.getText().trim();
				heModel.setValue("NumericalDampingFactor", Double.parseDouble(text));
			}

			// Read "<ThetaFactor ...>"
			xmlElement = solElement.getFirstChildWithName(new QName(ns, "ThetaFactor"));
			if (!(xmlElement == null)) {
				text = xmlElement.getText().trim();
				heModel.setValue("ThetaFactor", Double.parseDouble(text));
			}

			// Read "<IterationMethod ...>"
			xmlElement = solElement.getFirstChildWithName(new QName(ns, "IterationMethod"));
			if (!(xmlElement == null)) {
				text = xmlElement.getText();
				if (text.equals(DynamicNonLinearSolution.STANDARD_NEWTON_RAPHSON)) {
					heModel.setValue("IterationMethod", DynamicNonLinearSolution.STANDARD_NEWTON_RAPHSON);
				} else if (text.equals(DynamicNonLinearSolution.MODIFIED_NEWTON_RAPHSON)) {
					heModel.setValue("IterationMethod", DynamicNonLinearSolution.MODIFIED_NEWTON_RAPHSON);
				}
			}

			// Read "<NumMaxIterations ...>"
			xmlElement = solElement.getFirstChildWithName(new QName(ns, "NumMaxIterations"));
			if (!(xmlElement == null)) {
				text = xmlElement.getText().trim();
				heModel.setValue("NumMaxIterations", Integer.parseInt(text));
			}

			// Read "<Tolerance ...>"
			xmlElement = solElement.getFirstChildWithName(new QName(ns, "Tolerance"));
			if (!(xmlElement == null)) {
				text = xmlElement.getText().trim();
				heModel.setValue("Tolerance", Double.parseDouble(text));
			}

			// Read "<ConvergenceType ...>"
			xmlElement = solElement.getFirstChildWithName(new QName(ns, "ConvergenceType"));
			if (!(xmlElement == null)) {
				text = xmlElement.getText().trim();
				heModel.setValue("ConvergenceType", Byte.parseByte(text));
			}

			// Read "<DampingType ...>"
			xmlElement = solElement.getFirstChildWithName(new QName(ns, "DampingType"));
			if (!(xmlElement == null)) {
				text = xmlElement.getAttributeValue(new QName(null, "type")).trim();
				if (text.equals(DynamicEquilibriumPath.MATERIAL_DAMPING)) {
					heModel.setValue("DampingType", DynamicEquilibriumPath.MATERIAL_DAMPING);
				} else if (text.equals(DynamicEquilibriumPath.PRESCRIBED_DAMPING)) {
					heModel.setValue("DampingType", DynamicEquilibriumPath.PRESCRIBED_DAMPING);
					// Read "<ModalDampingVector ...>"
					OMElement xmlModalDamping = xmlElement.getFirstChildWithName(new QName(ns, "ModalDampingVector"));
					if (!(xmlModalDamping == null)) {
						text = xmlModalDamping.getText().trim();
						StringTokenizer stk = new StringTokenizer(text, " ");
						int cont = stk.countTokens();
						IVector modalDamping = new IVector(cont);
						for (int i = 0; i < cont; i++) {
							modalDamping.setElement(i, Double.parseDouble(stk.nextToken()));
						}
						heModel.setValue("DampingType","ModalDampingVector");
						heModel.setValue("ModalDampingVector", modalDamping);
					}
				} else if (text.equals(DynamicEquilibriumPath.RAYLEIGH_DAMPING)) {
					heModel.setValue("DampingType",DynamicEquilibriumPath.RAYLEIGH_DAMPING);
					
					// Read "<RayleighCoefficients ...>"
					OMElement xmlRayleighCoeff = xmlElement.getFirstChildWithName(new QName(ns, "RayleighCoefficients"));
					if (!(xmlRayleighCoeff == null)) {
						text = xmlRayleighCoeff.getText().trim();
						StringTokenizer stk = new StringTokenizer(text, " ");
						heModel.setValue("RayleighCoefficients-A", Double.parseDouble(stk.nextToken()));
						heModel.setValue("RayleighCoefficients-B", Double.parseDouble(stk.nextToken()));
					}
				} else {
					throw new Exception("Invalid Damping Type");
				}
			}
		} catch (Exception e) {
			System.out.println("Error loading Solution from file!");
		}
	}
	
	
	/**
	 * This method fill the problem driver.
	 * @param fileName the with data.
	 * @throws Exception The exception.
	 */
	public void fillProblemDriverFromFile(String fileName, OMElement root, String ns) throws Exception {

		
		try {
			String text;

			// Read "<Model ...>"
			OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));

			// Read "<ProblemDriver ...>"
			OMElement xmlElement = modelElement.getFirstChildWithName(new QName(ns, "ProblemDriver"));
			if (!(xmlElement == null)) {
				text = xmlElement.getText().trim();
				if (text.equals("Parametric")) {
					heModel.setValue("ProblemDriver", "Parametric");
				} else if (text.equals("PhysicallyNonLinear")) {
					heModel.setValue("ProblemDriver", "PhysicallyNonLinear");
				} else if (text.equals("ReissnerMindlinThinPlate")) {
					heModel.setValue("ProblemDriver", "ReissnerMindlinThinPlate");
				} else if (text.equals("RMThinPlateSubstituteShearStrain")) {
					heModel.setValue("ProblemDriver", "RMThinPlateSubstituteShearStrain");
				} else if (text.equals("KirchhoffThinPlate")) {
					heModel.setValue("ProblemDriver", "KirchhoffThinPlate");
				} else if (text.equals("Frame")) {
					heModel.setValue("ProblemDriver", "Frame");
				} else if (text.equals("FrameGeometricallyNonLinear")) {
					heModel.setValue("ProblemDriver", "FrameGeometricallyNonLinear");
				} else if (text.equals("GeometricallyNonLinearUL")) {
					heModel.setValue("ProblemDriver", "GeometricallyNonLinearUL");
				} else if (text.equals("GeometricallyNonLinearTL")) {
					heModel.setValue("ProblemDriver", "GeometricallyNonLinearTL");
				} else if (text.equals("FlatShell")) {
					heModel.setValue("ProblemDriver", "FlatShell");
				} else if (text.equals("FlatShellRMCI")) {
					heModel.setValue("ProblemDriver", "FlatShellRMCI");
				} else if (text.equals("FlatShellRMSI")) {
					heModel.setValue("ProblemDriver", "FlatShellRMSI");
				} else if (text.equals("MfreeParametric")) {
					heModel.setValue("ProblemDriver", "MfreeParametric");
				} else if (text.equals("CohesiveCrackProblemDriver")) {
					heModel.setValue("ProblemDriver", "CohesiveCrackProblemDriver");
				} else {
					throw new Exception("Invalid ProblemDriver");
				}
			} // end of if (!(xmlElement==null))

		} catch (Exception e) {
			System.out.println("Error fill Problem Driver!");
			System.out.println(e.getLocalizedMessage());
			throw new Exception("Error at the xml file.\n" + e.getLocalizedMessage());
		}

	}
	

	/**
	 * This method fill the global analysis model.
	 * @param fileName the with data.
	 * @throws Exception The exception.
	 */
	public void fillGlobalAnalysisModelFromFile(String fileName, OMElement root, String ns) throws Exception {

		try {
			String text;

			// Read "<Model ...>"
			OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));

			// Read "<GlobalAnalysisModel>"
			OMElement xmlElement = modelElement.getFirstChildWithName(new QName(ns, "GlobalAnalysisModel"));
			if (!(xmlElement == null)) {
				text = xmlElement.getText().trim();
				if (text.equals("ReissnerMindlinPlate")) {
					heModel.setValue("GlobalAnalysisModel", "ReissnerMindlinPlate");
					ReissnerMindlinPlate anl = new ReissnerMindlinPlate();
					this.dofLabels = anl.getDOFLabels();
				} else if (text.equals("Axisymmetric")) {
					heModel.setValue("GlobalAnalysisModel", "Axisymmetric");
					Axisymmetric anl = new Axisymmetric();
					this.dofLabels = anl.getDOFLabels();
				} else if (text.equals("Line_1D")) {
					heModel.setValue("GlobalAnalysisModel", "Line_1D");
					Line_1D anl = new Line_1D();
					this.dofLabels = anl.getDOFLabels();
				} else if (text.equals("Line_2D")) {
					heModel.setValue("GlobalAnalysisModel", "Line_2D");
					Line_2D anl = new Line_2D();
					this.dofLabels = anl.getDOFLabels();
				} else if (text.equals("Line_3D")) {
					heModel.setValue("GlobalAnalysisModel", "Line_3D");
					Line_3D anl = new Line_3D();
					this.dofLabels = anl.getDOFLabels();
				} else if (text.equals("Heterosis")) {
					heModel.setValue("GlobalAnalysisModel", "Heterosis");
					Heterosis anl = new Heterosis();
					this.dofLabels = anl.getDOFLabels();
				} else if (text.equals("MZCKirchhoffPlate")) {
					heModel.setValue("GlobalAnalysisModel", "MZCKirchhoffPlate");
					MZCKirchhoffPlate anl = new MZCKirchhoffPlate();
					this.dofLabels = anl.getDOFLabels();
				} else if (text.equals("BFSKirchhoffPlate")) {
					heModel.setValue("GlobalAnalysisModel", "BFSKirchhoffPlate");
					BFSKirchhoffPlate anl = new BFSKirchhoffPlate();
					this.dofLabels = anl.getDOFLabels();
				} else if (text.equals("CKZKirchhoffPlate")) {
					heModel.setValue("GlobalAnalysisModel", "CKZKirchhoffPlate");
					CKZKirchhoffPlate anl = new CKZKirchhoffPlate();
					this.dofLabels = anl.getDOFLabels();
				} else if (text.equals("CowperKirchhoffPlate")) {
					heModel.setValue("GlobalAnalysisModel", "CowperKirchhoffPlate");
					CowperKirchhoffPlate anl = new CowperKirchhoffPlate();
					this.dofLabels = anl.getDOFLabels();
				} else if (text.equals("TimoshenkoSpaceFrame")) {
					heModel.setValue("GlobalAnalysisModel", "TimoshenkoSpaceFrame");
					TimoSpaceFrame anl = new TimoSpaceFrame();
					this.dofLabels = anl.getDOFLabels();
				} else if (text.equals("EulerSpaceFrame")) {
					heModel.setValue("GlobalAnalysisModel", "EulerSpaceFrame");
					EulerSpaceFrame anl = new EulerSpaceFrame();
					this.dofLabels = anl.getDOFLabels();
				} else if (text.equals("PolarPlaneStrain")) {
					heModel.setValue("GlobalAnalysisModel", "PolarPlaneStrain");
					PolarPlaneStrain anl = new PolarPlaneStrain();
					this.dofLabels = anl.getDOFLabels();
				} else if (text.equals("PolarPlaneStress")) {
					heModel.setValue("GlobalAnalysisModel", "PolarPlaneStress");
					PolarPlaneStress anl = new PolarPlaneStress();
					this.dofLabels = anl.getDOFLabels();
				} else if (text.equals("PolarPlaneStressMicroplane")) {
					heModel.setValue("GlobalAnalysisModel", "PolarPlaneStressMicroplane");
					PolarPlaneStressMicroplane anl = new PolarPlaneStressMicroplane();
					this.dofLabels = anl.getDOFLabels();
				} else if (text.equals("PolarPlaneStrainMicroplane")) {
					heModel.setValue("GlobalAnalysisModel", "PolarPlaneStrainMicroplane");
					PolarPlaneStrainMicroplane anl = new PolarPlaneStrainMicroplane();
					this.dofLabels = anl.getDOFLabels();
				} else if (text.equals("StretchPolarPlaneStressMicroplane")) {
					heModel.setValue("GlobalAnalysisModel", "StretchPolarPlaneStressMicroplane");
					StretchPolarPlaneStressMicroplane anl = new StretchPolarPlaneStressMicroplane();
					this.dofLabels = anl.getDOFLabels();
				} else if (text.equals("StretchPolarPlaneStrainMicroplane")) {
					heModel.setValue("GlobalAnalysisModel", "StretchPolarPlaneStrainMicroplane");
					StretchPolarPlaneStrainMicroplane anl = new StretchPolarPlaneStrainMicroplane();
					this.dofLabels = anl.getDOFLabels();
				} else if (text.equals("StretchPolarPlaneStress")) {
					heModel.setValue("GlobalAnalysisModel", "StretchPolarPlaneStress");
					StretchPolarPlaneStress anl = new StretchPolarPlaneStress();
					this.dofLabels = anl.getDOFLabels();
				} else if (text.equals("StretchPolarPlaneStrain")) {
					heModel.setValue("GlobalAnalysisModel", "StretchPolarPlaneStrain");
					StretchPolarPlaneStrain anl = new StretchPolarPlaneStrain();
					this.dofLabels = anl.getDOFLabels();
				} else if (text.equals("LineStretch")) {
					heModel.setValue("GlobalAnalysisModel", "LineStretch");
					LineStretch anl = new LineStretch();
					this.dofLabels = anl.getDOFLabels();
				} else if (text.equals("PlaneStrain")) {
					heModel.setValue("GlobalAnalysisModel", "PlaneStrain");
					PlaneStrain anl = new PlaneStrain();
					this.dofLabels = anl.getDOFLabels();
				} else if (text.equals("PlaneStrainCosserat")) {
					heModel.setValue("GlobalAnalysisModel", "PlaneStrainCosserat");
					PlaneStrainCosserat anl = new PlaneStrainCosserat();
					this.dofLabels = anl.getDOFLabels();
				} else if (text.equals("PlaneStress")) {
					heModel.setValue("GlobalAnalysisModel", "PlaneStress");
					PlaneStress anl = new PlaneStress();
					this.dofLabels = anl.getDOFLabels();
				} else if (text.equals("PlaneStressMicroplane")) {
					heModel.setValue("GlobalAnalysisModel", "PlaneStressMicroplane");
					PlaneStressMicroplane anl = new PlaneStressMicroplane();
					this.dofLabels = anl.getDOFLabels();
				} else if (text.equals("PlaneStressMfree")) {
					heModel.setValue("GlobalAnalysisModel", "PlaneStressMfree");
					PlaneStressMfree anl = new PlaneStressMfree();
					this.dofLabels = anl.getDOFLabels();
				} else if (text.equals("PlaneTruss")) {
					heModel.setValue("GlobalAnalysisModel", "PlaneTruss");
					PlaneTruss anl = new PlaneTruss();
					this.dofLabels = anl.getDOFLabels();
				} else if (text.equals("Beam")) {
					heModel.setValue("GlobalAnalysisModel", "Beam");
					Beam anl = new Beam();
					this.dofLabels = anl.getDOFLabels();
				} else if (text.equals("Grid")) {
					heModel.setValue("GlobalAnalysisModel", "Grid");
					Grid anl = new Grid();
					this.dofLabels = anl.getDOFLabels();
				} else if (text.equals("PlaneFrame")) {
					heModel.setValue("GlobalAnalysisModel", "PlaneFrame");
					PlaneFrame anl = new PlaneFrame();
					this.dofLabels = anl.getDOFLabels();
				} else if (text.equals("SpaceTruss")) {
					heModel.setValue("GlobalAnalysisModel", "SpaceTruss");
					SpaceTruss anl = new SpaceTruss();
					this.dofLabels = anl.getDOFLabels();
				} else if (text.equals("SpaceFrame")) {
					heModel.setValue("GlobalAnalysisModel", "SpaceFrame");
					SpaceFrame anl = new SpaceFrame();
					this.dofLabels = anl.getDOFLabels();
				} else if (text.equals("Solid")) {
					heModel.setValue("GlobalAnalysisModel", "Solid");
					Solid anl = new Solid();
					this.dofLabels = anl.getDOFLabels();
				} else if (text.equals("ReissnerMindlinPlaneShell")) {
					heModel.setValue("GlobalAnalysisModel", "ReissnerMindlinPlaneShell");
					ReissnerMindlinPlaneShell anl = new ReissnerMindlinPlaneShell();
					this.dofLabels = anl.getDOFLabels();
				} else if (text.equals("DiscreteKirchhoffQuadrilateralShell")) {
					heModel.setValue("GlobalAnalysisModel", "DiscreteKirchhoffQuadrilateralShell");
					DiscreteKirchhoffQuadrilateralShell anl = new DiscreteKirchhoffQuadrilateralShell();
					this.dofLabels = anl.getDOFLabels();
				} else if (text.equals("DiscreteKirchhoffTriangularShell")) {
					heModel.setValue("GlobalAnalysisModel", "DiscreteKirchhoffTriangularShell");
					DiscreteKirchhoffTriangularShell anl = new DiscreteKirchhoffTriangularShell();
					this.dofLabels = anl.getDOFLabels();
				} else if (text.equals("MZCPlaneShell")) {
					heModel.setValue("GlobalAnalysisModel", "MZCPlaneShell");
					MZCPlaneShell anl = new MZCPlaneShell();
					this.dofLabels = anl.getDOFLabels();
				} else if (text.equals("CKZPlaneShell")) {
					heModel.setValue("GlobalAnalysisModel", "CKZPlaneShell");
					CKZPlaneShell anl = new CKZPlaneShell();
					this.dofLabels = anl.getDOFLabels();
				} else if (text.equals("DiscreteKirchhoffQuadrilateralPlate")) {
					heModel.setValue("GlobalAnalysisModel", "DiscreteKirchhoffQuadrilateralPlate");
					DiscreteKirchhoffQuadrilateralPlate anl = new DiscreteKirchhoffQuadrilateralPlate();
					this.dofLabels = anl.getDOFLabels();
				} else if (text.equals("DiscreteKirchhoffTriangularPlate")) {
					heModel.setValue("GlobalAnalysisModel", "DiscreteKirchhoffTriangularPlate");
					DiscreteKirchhoffTriangularPlate anl = new DiscreteKirchhoffTriangularPlate();
					this.dofLabels = anl.getDOFLabels();
				} else {
					throw new Exception("Invalid GlobalAnalysisModel");
				}
			} // end of if (!(xmlElement==null))

		} catch (Exception e) {
			System.out.println("Error filling Global Analysis Model!");
			System.out.println(e.getLocalizedMessage());
			throw new Exception("Error at the xml file.\n" + e.getLocalizedMessage());
		}

	}

	/**
	 * This method fill the nodes list.
	 * @param fileName the with data.
	 * @throws Exception The exception.
	 */
	@SuppressWarnings("unchecked")
	public void fillNodesListFromFile(String fileName, OMElement root, String ns) throws Exception {
		Vertex vertex;
		IPoint3d coord;

		try {
			String text;

			OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));
			OMElement xmlElement;

			// Read "<NodeList ...>"
			OMElement nodeListElement = modelElement.getFirstChildWithName(new QName(ns, "NodeList"));
			if (!(nodeListElement == null)) {
				Iterator nodeListIter = nodeListElement.getChildElements();
				while (nodeListIter.hasNext()) {
					OMElement isNode = (OMElement) nodeListIter.next();
					// read each node
					if (!(isNode == null) && (isNode.getLocalName().trim().equals("Node"))) {
						vertex = new Vertex();
						vertex.setId((isNode.getAttributeValue(new QName(null, "label"))).trim());
						// Each node has "Coord" and "NodeValues" elements
						// Read "<Coord ...>"
						xmlElement = isNode.getFirstChildWithName(new QName(ns, "Coord"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							coord = new IPoint3d();
							StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
							coord.setX(Double.parseDouble(stk.nextToken()));
							coord.setY(Double.parseDouble(stk.nextToken()));
							if (stk.hasMoreTokens()) {
								coord.setZ(Double.parseDouble(stk.nextToken()));
							}
							vertex.setCoords(coord);
						} // end of Read "<Coord ...>"
						
						// Read all the Node children
						Iterator nodeValuesIter = isNode.getChildElements();
						while (nodeValuesIter.hasNext()) {
							OMElement nodeValuesElement = (OMElement) nodeValuesIter.next();
							// read each NodeValues
							if (!(nodeValuesElement == null) && (nodeValuesElement.getLocalName().trim().equals("NodeValues"))) {
								// read the nodevalues: DOFLabels Restraints
								// PreDisplacements Coefficients

								// Read "<Angle ...>"
								xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "Angle"));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									vertex.setValue("Angle", Double.parseDouble(text));
								} // end of Read "<Angle ...>"

								// Read "<DOFLabels ...>"
								xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "DOFLabels"));
								StringPointValues dof = new StringPointValues();
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									StringTokenizer stk = new StringTokenizer(text, " ");
									int cont = stk.countTokens();
									for (int i = 0; i < cont; i++) {
										String s = stk.nextToken();
										dof.addPointValue(s);
									}
									vertex.setValue(Node.DOF_LABELS, dof);
								} // end of Read "<DOFLabels ...>"

								// Read "<Restraints ...>"
								xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "Restraints"));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									StringTokenizer stk = new StringTokenizer(text, " ");
									int cont = stk.countTokens();
									for (int i = 0; i < cont; i++) {
										if (stk.nextToken().toLowerCase().equals("true")) {
											vertex.setValue(Node.RESTRAINTS+"-"+this.dofLabels.getStringPointValue(i), true);
										} else {
											vertex.setValue(Node.RESTRAINTS+"-"+this.dofLabels.getStringPointValue(i), false);
										}
									}
								} // end of Read "<Restraints ...>"

								// Read "<Stiffness ...>"
								xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "Stiffness"));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									StringTokenizer stk = new StringTokenizer(text, " ");
									int cont = stk.countTokens();
									for (int i = 0; i < cont; i++) {
										vertex.setValue("Stiffness"+"-"+this.dofLabels.getStringPointValue(i), Double.parseDouble(stk.nextToken()));
									}
								} // end of Read "<Stiffness ...>"

								// Read "<Mass ...>"
								xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "Mass"));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									StringTokenizer stk = new StringTokenizer(text, " ");
									int cont = stk.countTokens();
									for (int i = 0; i < cont; i++) {
										vertex.setValue("Mass"+"-"+this.dofLabels.getStringPointValue(i), Double.parseDouble(stk.nextToken()));
									}
								} // end of Read "<Mass ...>"

								// Read "<Damping ...>"
								xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "Damping"));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									StringTokenizer stk = new StringTokenizer(text, " ");
									int cont = stk.countTokens();
									for (int i = 0; i < cont; i++) {
										vertex.setValue("Damping"+"-"+this.dofLabels.getStringPointValue(i), Double.parseDouble(stk.nextToken()));
									}
								} // end of Read "<Damping ...>"

								// Read "<PreDisplacements ...>"
								xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "PreDisplacements"));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									StringTokenizer stk = new StringTokenizer(text, " ");
									int cont = stk.countTokens();
									for (int i = 0; i < cont; i++) {
										vertex.setValue("PreDisplacements"+"-"+this.dofLabels.getStringPointValue(i), Double.parseDouble(stk.nextToken()));
									}
								} // end of Read "<PreDisplacements ...>"

								// Read "<PreVelocities ...>"
								xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "PreVelocities"));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									StringTokenizer stk = new StringTokenizer(text, " ");
									int cont = stk.countTokens();
									for (int i = 0; i < cont; i++) {
										vertex.setValue("PreVelocities"+"-"+this.dofLabels.getStringPointValue(i), Double.parseDouble(stk.nextToken()));
									}
								} // end of Read "<PreVelocities ...>"

								// Read "<Displacements ...>"
								xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "Displacements"));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									StringTokenizer stk = new StringTokenizer(text, " ");
									int cont = stk.countTokens();
									for (int i = 0; i < cont; i++) {
										String key = "Displacement"+"-"+this.dofLabels.getStringPointValue(i);
										vertex.setValue(key, Double.parseDouble(stk.nextToken()));
									}
								} // end of Read "<Displacements ...>"
								
								// Read "<Velocities ...>"
								xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "Velocities"));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									StringTokenizer stk = new StringTokenizer(text, " ");
									int cont = stk.countTokens();
									for (int i = 0; i < cont; i++) {
										vertex.setValue("Velocities"+"-"+this.dofLabels.getStringPointValue(i), Double.parseDouble(stk.nextToken()));
									}
								} // end of Read "<Velocities ...>"
								
								// Read "<Accelerations ...>"
								xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "Accelerations"));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									StringTokenizer stk = new StringTokenizer(text, " ");
									int cont = stk.countTokens();
									for (int i = 0; i < cont; i++) {
										vertex.setValue("Accelerations"+"-"+this.dofLabels.getStringPointValue(i), Double.parseDouble(stk.nextToken()));
									}
								} // end of Read "<Accelerations ...>"
								
								// Read "<Reactions ...>"
								xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "Reactions"));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									StringTokenizer stk = new StringTokenizer(text, " ");
									int cont = stk.countTokens();
									for (int i = 0; i < cont; i++) {
										vertex.setValue("Reactions"+"-"+this.dofLabels.getStringPointValue(i), Double.parseDouble(stk.nextToken()));
									}
								} // end of Read "<Reactions ...>"
								
							} // end of Read "<NodeValues ...>
						} // end of while (nodeValuesIter.hasNext())
						
//						if(model instanceof XFemModel){
//							HashMap<String,Object> xfemNodeValues = new HashMap<String,Object>();
//							List<XFEMElement> elementsThatIBelongTo = new ArrayList<XFEMElement>();
//							List<EnrichmentItem> enrichmentItemListOfNode = new ArrayList<EnrichmentItem>();
//							xfemNodeValues.put(XFEMElementNode.ELEMENTS_THAT_I_BELONG_TO, elementsThatIBelongTo);
//							xfemNodeValues.put(XFEMElementNode.ENRICHMENT_ITEM_LIST_OF_NODE, enrichmentItemListOfNode);
//							xfemNodeValues.put(XFEMElementNode.IS_ENRICHED, new Boolean(false));
//							xfemNodeValues.put(XFEMElementNode.IS_UPDATED, new Boolean(false));
//							xfemNodeValues.put(XFEMElementNode.POSITION, new Integer(2));
//							xfemNodeValues.put(XFEMElementNode.IS_ENRICHABLE, new Boolean(false));
//							node.setNodeValues(XFEMElementNode.XFEM_NODE_VALUES, xfemNodeValues);
//						}
//						model.add(node);
						verticesMap.put(vertex.getId(), vertex);
						this.vertices.add(vertex);
					} // end of each node
				} // end of node list
			}
		} catch (Exception e) {
			System.out.println("Error fill node list");
		}

	}

//	/**
//	 * This method fill the nodes list.
//	 * @param fileName the with data.
//	 * @throws Exception The exception.
//	 */
//	@SuppressWarnings("unchecked")
//	public void fillMfreeNodesListFromFile(String fileName) throws Exception {
//		// All the classes which will be instantiated are declared here
//		MfreeNode mfnode;
//
//		// ***********************************************************************************************************
//		// do a xml schema validation with sax.
//		// see: http://www.herongyang.com/xml/xsd_validation.html
//		// or see:
//		// http://www.oracle.com/technology/pub/articles/vohra_xmlschema.html
//		// ***********************************************************************************************************
//		try {
//			// getting the root element: "Insane"
//			OMElement root = readXmlFile(fileName);
//			PersistenceHalfEdgeAsXML.fileName = fileName;
//
//			// ns= main namespace: needed when finding getFirstChildWithName;
//			String ns = root.getNamespace().getNamespaceURI();
//			String text;
//
//			OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));
//			OMElement xmlElement;
//
//			// ***TAGS FOR NODES DATA INPUT***
//			// Read "<MfreeNodeList ...>"
//			OMElement nodeListElement = modelElement.getFirstChildWithName(new QName(ns, "MfreeNodeList"));
//			if (!(nodeListElement == null)) {
//				Iterator nodeListIter = nodeListElement.getChildElements();
//				while (nodeListIter.hasNext()) {
//					OMElement isNode = (OMElement) nodeListIter.next();
//					// read each node
//					if (!(isNode == null) && (isNode.getLocalName().trim().equals("MfreeNode"))) {
//						mfnode = new MfreeNode(model.getNode((isNode.getAttributeValue(new QName(null, "label"))).trim()));
//						// Read all the Node children
//						Iterator nodeValuesIter = isNode.getChildElements();
//						while (nodeValuesIter.hasNext()) {
//							OMElement nodeValuesElement = (OMElement) nodeValuesIter.next();
//							// read each NodeValues
//							if (!(nodeValuesElement == null) && (nodeValuesElement.getLocalName().trim().equals("MfreeNodeValues"))) {
//								// read the nodevalues: 
//								// Read "<InfluenceDomain ...>"
//								xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "InfluenceDomain"));
//								if (!(xmlElement == null)) {
//									text = xmlElement.getText().trim();
//									mfnode.setInfluenceDomain(((MfreeModel) model).getInfluenceDomain(text));
//									mfnode.setWeightFunction(((MfreeModel) model).getInfluenceDomain(text).getWeightFunction());
//								} // end of Read "<InfluenceDomain ...>"
//							} // end of Read "<NodeValues ...>
//						} // end of while (nodeValuesIter.hasNext())
//						((MfreeModel) model).add(mfnode);
//					} // end of each node
//				} // end of node list
//			}
//		} catch (Exception e) {
//
//			System.out.println("Error fill mesh free node list");
//
//		}
//
//	}
// 
//	/**
//	 * This method fill the influence domain list.
//	 * @param fileName the with data.
//	 * @throws Exception The exception.
//	 */
//	@SuppressWarnings("unchecked")
//	public void fillInfluenceDomainListFromFile(String fileName) throws Exception {
//		// All the classes which will be instantiated are declared here
//		InfluenceDomain id;
//		WeightFunction wf;
//
//		// ***********************************************************************************************************
//		// do a xml schema validation with sax.
//		// see: http://www.herongyang.com/xml/xsd_validation.html
//		// or see:
//		// http://www.oracle.com/technology/pub/articles/vohra_xmlschema.html
//		// ***********************************************************************************************************
//		try {
//			// getting the root element: "Insane"
//			OMElement root = readXmlFile(fileName);
//			PersistenceHalfEdgeAsXML.fileName = fileName;
//
//			// ns= main namespace: needed when finding getFirstChildWithName;
//			String ns = root.getNamespace().getNamespaceURI();
//			String text;
//
//			OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));
//			OMElement xmlElement;
//
//			// ***TAGS FOR NODES DATA INPUT***
//			// Read "<InfluenceDomainList ...>"
//			OMElement influenceDomainListElement = modelElement.getFirstChildWithName(new QName(ns, "InfluenceDomainList"));
//			if (!(influenceDomainListElement == null)) {
////				id = null;
////				wf = null;
//				Iterator influenceDomainListIter = influenceDomainListElement.getChildElements();
//				while (influenceDomainListIter.hasNext()) {
//					OMElement influenceDomainNode = (OMElement) influenceDomainListIter.next();
//					// read each Geometry
//					if (!(influenceDomainNode == null) && (influenceDomainNode.getLocalName().trim().equals("Geometry"))) {
////						id = null;
////						wf = null;
//						if (influenceDomainNode.getAttributeValue(new QName(null, "class")).trim().equals("Rectangle")) {
//							id = new Rectangle();
//						} else if (influenceDomainNode.getAttributeValue(new QName(null, "class")).trim().equals("Brick")) {
//							id = new Brick();
//						} else if (influenceDomainNode.getAttributeValue(new QName(null, "class")).trim().equals("Circle")) {
//							id = new Circle();
//						} else if (influenceDomainNode.getAttributeValue(new QName(null, "class")).trim().equals("Sphere")) {
//							id = new Sphere();	
//						} else {
//							throw new Exception("Invalid Influence Domain Geometry Class");
//						}
//						id.setLabel(influenceDomainNode.getAttributeValue(new QName(null, "label")).trim());
//						// Read InfluenceDomain elements
//						// Read "<Side ...>"
//						xmlElement = influenceDomainNode.getFirstChildWithName(new QName(ns, "Sides"));
//						if (!(xmlElement == null)) {
//							text = xmlElement.getText().trim();
//							StringTokenizer stk = new StringTokenizer(text, " ");
//							((Tensorial) id).setSideX(Double.parseDouble(stk.nextToken()));
//							((Tensorial) id).setSideY(Double.parseDouble(stk.nextToken()));
//							if (stk.hasMoreTokens()) {
//								((Tensorial) id).setSideZ(Double.parseDouble(stk.nextToken()));
//							}
//						}
//						// Read "<Radius ...>"
//						xmlElement = influenceDomainNode.getFirstChildWithName(new QName(ns, "Radius"));
//						if (!(xmlElement == null)) {
//							text = xmlElement.getText().trim();
//							StringTokenizer stk = new StringTokenizer(text, " ");
//							((Radial) id).setRadius(Double.parseDouble(stk.nextToken()));
//						}
//						// Read "<Weight Function ...>"
////						if (!(influenceDomainNode == null) && (influenceDomainNode.getLocalName().trim().equals("WeightFunction"))) {
//						xmlElement = influenceDomainNode.getFirstChildWithName(new QName(ns, "WeightFunction"));
//						if (!(xmlElement == null)) {
//							text = xmlElement.getText().trim();
//							if (text.equalsIgnoreCase("CubicSpline")) {
//								wf = new CubicSpline();
//							} else if (text.equalsIgnoreCase("QuarticSpline")) {
//								wf = new QuarticSpline();
//							} else {
//								throw new Exception("Invalid Weight Function");
//							}
//							id.setWeightFunction(wf);
//						}
//						((MfreeModel) model).add(id);						
//					}
//				}
//			}
//		} catch (Exception e) {
//			System.out.println("Error fill influence domain list");
//		}
//
//	}
	
	/**
	 * This method fill the material list.
	 * @param fileName the with data.
	 * @throws Exception The exception.
	 */
	@SuppressWarnings("unchecked")
	public void fillMaterialsListFromFile(String fileName, OMElement root, String ns) throws Exception {
		//todos os labels dos materiais existentes no modelo.
		ArrayList<String> materialsList = new ArrayList<String>();
		String label = "";

		try {
			String text;

			OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));
			OMElement xmlElement;

			// Read "<MaterialList ...>"
			OMElement materialListElement = modelElement.getFirstChildWithName(new QName(ns, "MaterialList"));
			if (!(materialListElement == null)) {
				Iterator materialListIter = materialListElement.getChildElements();
				while (materialListIter.hasNext()) {
					OMElement materialNode = (OMElement) materialListIter.next();
					
					// read each Material
					if (!(materialNode == null) && (materialNode.getLocalName().trim().equals("Material"))) {
						label = materialNode.getAttributeValue(new QName(null, "label")).trim();
						materialsList.add(label);
						if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("LinearElasticIsotropic")) {
							heModel.setValue("Material"+"-"+label, "LinearElasticIsotropic");
						} else if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("PolarLinearElasticIsotropic")) {
							heModel.setValue("Material"+"-"+label, "PolarLinearElasticIsotropic");
						} else if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("StretchPolarLinearElasticIsotropic")) {
							heModel.setValue("Material"+"-"+label, "StretchPolarLinearElasticIsotropic");
						} else if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("LinearElasticOrthotropic")) {
							heModel.setValue("Material"+"-"+label, "LinearElasticOrthotropic");
						} else if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("LinearPlasticIsotropic")) {
							heModel.setValue("Material"+"-"+label, "LinearPlasticIsotropic");
						} else if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("BilinearPlasticIsotropic")) {
							heModel.setValue("Material"+"-"+label, "BilinearPlasticIsotropic");
						} else if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("ConcreteNB1")) {
							heModel.setValue("Material"+"-"+label, "ConcreteNB1");
						} else if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("ConcreteEC2")) {
							heModel.setValue("Material"+"-"+label, "ConcreteEC2");
						} else if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("ConcreteCarreira")) {
							heModel.setValue("Material"+"-"+label, "ConcreteCarreira");
						} else if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("ConcreteIzzudin2002")) {
							heModel.setValue("Material"+"-"+label, "ConcreteIzzudin2002");
						} else if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("ConcreteSun1993")) {
							heModel.setValue("Material"+"-"+label, "ConcreteSun1993");
						} else if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("VonMises")) {
							heModel.setValue("Material"+"-"+label, "VonMises");
						} else if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("PolarVonMises")) {
							heModel.setValue("Material"+"-"+label, "PolarVonMises");
						} else if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("Ozbolt")) {
							heModel.setValue("Material"+"-"+label, "Ozbolt");
						} else if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("Leukart")) {
							heModel.setValue("Material"+"-"+label, "Leukart");
						} else if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("StretchPolarMicroplaneDamage")) {
							heModel.setValue("Material"+"-"+label, "StretchPolarMicroplaneDamage");
						} else if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("PolarMicroplaneDamage")) {
							heModel.setValue("Material"+"-"+label, "PolarMicroplaneDamage");
						} else if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("FMBMBilinear")) {
							heModel.setValue("Material"+"-"+label, "FMBMBilinear");
						} else if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("FMBMCarreiraIngraffea")) {
							heModel.setValue("Material"+"-"+label, "FMBMCarreiraIngraffea");
						} else if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("FMBMCarreira")) {
							heModel.setValue("Material"+"-"+label, "FMBMCarreira");
						} else if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("FMBMCarreiraBilinear")) {
							heModel.setValue("Material"+"-"+label, "FMBMCarreiraBilinear");
						} else if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("FMBMBilinearIngraffea")) {
							heModel.setValue("Material"+"-"+label, "FMBMBilinearIngraffea");
						} else if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("FMBMBilinearCarreira")) {
							heModel.setValue("Material"+"-"+label, "FMBMBilinearCarreira");
						} else if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("FMBMTrilinear")) {
							heModel.setValue("Material"+"-"+label, "FMBMTrilinear");
						} else if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("FMBMStandardTrilinear")) {
							heModel.setValue("Material"+"-"+label, "FMBMStandardTrilinear");
						} else if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("DamageMaterial")) {
							heModel.setValue("Material"+"-"+label, "DamageMaterial");
						} else if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("ConcreteCohesiveCrack")) {
							heModel.setValue("Material"+"-"+label, "ConcreteCohesiveCrack");
						} else {
							throw new Exception("Invalid Material Class");
						}
					
						// read Material elements
						// Read "<Elasticity ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Elasticity"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+Material.ELASTICITY, Double.parseDouble(text));
						}
						// Read "<Elasticity22 ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Elasticity22"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+Material.ELASTICITY22, Double.parseDouble(text));
						}
						// Read "<Elasticity33 ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Elasticity33"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+Material.ELASTICITY33, Double.parseDouble(text));
						}
						// Read "<Poisson ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Poisson"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+Material.POISSON, Double.parseDouble(text));
						}
						// Read "<Poisson12 ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Poisson12"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+Material.POISSON12, Double.parseDouble(text));
						}
						// Read "<Poisson13 ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Poisson13"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+Material.POISSON13, Double.parseDouble(text));
						}
						// Read "<Poisson21 ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Poisson21"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+Material.POISSON21, Double.parseDouble(text));
						}
						// Read "<Poisson23 ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Poisson23"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+Material.POISSON23, Double.parseDouble(text));
						}
						// Read "<Poisson31 ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Poisson31"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+Material.POISSON31, Double.parseDouble(text));
						}
						// Read "<Poisson32 ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Poisson32"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+Material.POISSON32, Double.parseDouble(text));
						}
						// Read "<ThermalCoeff ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "ThermalCoeff"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+Material.THERMAL_COEFF, Double.parseDouble(text));
						}
						// Read "<Density ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Density"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+Material.DENSITY, Double.parseDouble(text));
						}
						// Read "<DampingFactor ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "DampingFactor"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+Material.DAMPING_FACTOR, Double.parseDouble(text));
						}
						// Read "<Ec0 ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Ec0"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+Concrete.E_C0, Double.parseDouble(text));
						}
						// Read "<Ecm ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Ecm"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+Concrete.E_CM, Double.parseDouble(text));
						}
						// Read "<Fcm ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Fcm"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+Concrete.F_CM, Double.parseDouble(text));
						}
						// Read "<Dc1 ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Dc1"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+Concrete.D_C1, Double.parseDouble(text));
						}
						// Read "<Dcu ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Dcu"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+Concrete.D_CU, Double.parseDouble(text));
						}
						// Read "<ShearModulus ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "ShearModulus"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+Material.SHEAR_MODULUS, Double.parseDouble(text));
						}
						// Read "<ShearModulus ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "ShearModulus13"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+Material.SHEAR_MODULUS13, Double.parseDouble(text));
						}
						// Read "<ShearModulus ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "ShearModulus23"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+Material.SHEAR_MODULUS23, Double.parseDouble(text));
						}
						// Read "<ShearFactor ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "ShearFactor"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+Material.SHEAR_FACTOR, Double.parseDouble(text));
						}
						// Read "<Yielding ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Yielding"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+Steel.YIELDING, Double.parseDouble(text));
						}
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Yielding"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+ElastoPlasticMaterial.YIELDING, Double.parseDouble(text));
						}
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Yielding"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+MicromorphicMaterial.YIELDING, Double.parseDouble(text));
						}
						// Read "<HardeningModulus ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "HardeningModulus"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+ElastoPlasticMaterial.HARDENING_MODULUS, Double.parseDouble(text));
						}
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "HardeningModulus"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+MicromorphicMaterial.HARDENING_MODULUS, Double.parseDouble(text));
						}
						// Read "<Fck ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Fck"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+Concrete.F_CK, Double.parseDouble(text));
						}
						// Read "<Fc ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Fc"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+Concrete.F_C, Double.parseDouble(text));
						}
						// Read "<Ft ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Ft"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+Concrete.F_T, Double.parseDouble(text));
						}
						// Read "<Ftr1 ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Ftr1"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+Concrete.F_T_R1, Double.parseDouble(text));
						}
						// Read "<Ftr3 ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Ftr3"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+Concrete.F_T_R3, Double.parseDouble(text));
						}
						// Read "<lcs ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "lcs"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+Concrete.L_C_S, Double.parseDouble(text));
						}
						// Read "<alpha ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "alpha"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+FractureMechanicsBasedMaterials.ALPHA, Double.parseDouble(text));
						}
						// Read "<sp1 ...>" "TrilinearMaterial"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "sp1"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+FractureMechanicsBasedMaterials.SP1, Double.parseDouble(text));
						}
						// Read "<sp2 ...>" "TrilinearMaterial"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "sp2"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+FractureMechanicsBasedMaterials.SP2, Double.parseDouble(text));
						}
						// Read "<ec ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "ec"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+Concrete.E_C, Double.parseDouble(text));
						}
						// Read "<et ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "et"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+Concrete.E_T, Double.parseDouble(text));
						}
						// Read "<E0 ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "E0"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+Concrete.E0, Double.parseDouble(text));
						}
						// Read "<Es ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Es"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+Concrete.E_S, Double.parseDouble(text));
						}
						// Read "<gf ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "gf"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+Concrete.GF, Double.parseDouble(text));
						}
						// Read "<beta ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "BETA"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+Concrete.BETA, Double.parseDouble(text));
						}
						// Read "<Alpha ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Alpha"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+MicromorphicMaterial.ALPHA, Double.parseDouble(text));
						}
						// Read "<Eta ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Eta"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+MicromorphicMaterial.ETA, Double.parseDouble(text));
						}
						// Read "<LengthBending ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "LengthBending"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+MicromorphicMaterial.LENGTH_BENDING, Double.parseDouble(text));
						}
						// Read "<LengthTorsion ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "LengthTorsion"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+MicromorphicMaterial.LENGTH_TORSION, Double.parseDouble(text));
						}
						// Read "<a1 ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "a1"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+MicroplaneMaterial.A1, Double.parseDouble(text));
						}
						// Read "<p1 ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "p1"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+MicroplaneMaterial.P1, Double.parseDouble(text));
						}
						// Read "<a ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "a"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+MicroplaneMaterial.A, Double.parseDouble(text));
						}
						// Read "<b ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "b"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+MicroplaneMaterial.B, Double.parseDouble(text));
						}
						// Read "<p ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "p"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+MicroplaneMaterial.P, Double.parseDouble(text));
						}
						// Read "<q ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "q"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+MicroplaneMaterial.Q, Double.parseDouble(text));
						}
						// Read "<a2 ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "a2"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+MicroplaneMaterial.A2, Double.parseDouble(text));
						}
						// Read "<p2 ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "p2"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+MicroplaneMaterial.P2, Double.parseDouble(text));
						}
						// Read "<a3 ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "a3"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+MicroplaneMaterial.A3, Double.parseDouble(text));
						}
						// Read "<p3 ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "p3"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+MicroplaneMaterial.P3, Double.parseDouble(text));
						}
						// Read "<etaO ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "etaO"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+MicroplaneMaterial.ETAO, Double.parseDouble(text));
						}
						// Read "<ka ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "ka"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+MicroplaneMaterial.KA, Double.parseDouble(text));
						}
						// Read "<a3O ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "a30"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+MicroplaneMaterial.A30, Double.parseDouble(text));
						}
						// Read "<alfa ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Alfa"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+MicroplaneMaterial.ALFA, Double.parseDouble(text));
						}
						// Read "<beta ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Beta"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+MicroplaneMaterial.BETA, Double.parseDouble(text));
						}
						// Read "<k0 ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "K0"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+MicroplaneMaterial.KO, Double.parseDouble(text));
						}
						// Read "<ratio ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Ratio"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+MicroplaneMaterial.RATIO, Double.parseDouble(text));
						}
						// Read "<C ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "C"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+MicromorphicMaterial.C, Double.parseDouble(text));
						}
						// Read "<H ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "H"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+MicromorphicMaterial.H, Double.parseDouble(text));
						}
						// Read "<LengthTension ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "LengthTension"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+MicromorphicMaterial.LENGTH_TENSION, Double.parseDouble(text));
						}
						// Read "<AlfaStrainMic ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "AlfaStrainMic"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+StretchPolarMicroplaneDamage.ALFA_STRAIN, Double.parseDouble(text));
						}
						// Read "<AlfaCurvature ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "AlfaCurvature"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+StretchPolarMicroplaneDamage.ALFA_CURVATURE, Double.parseDouble(text));
						}
						// Read "<AlfaMicroexpansionGrad ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "AlfaMicroexpansionGrad"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+StretchPolarMicroplaneDamage.ALFA_MICROEXPANSION_GRAD, Double.parseDouble(text));
						}
						// Read "<BetaStrainMic ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "BetaStrainMic"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+StretchPolarMicroplaneDamage.BETA_STRAIN, Double.parseDouble(text));
						}
						// Read "<BetaCurvature ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "BetaCurvature"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+StretchPolarMicroplaneDamage.BETA_CURVATURE, Double.parseDouble(text));
						}
						// Read "<BetaMicroexpansionGrad ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "BetaMicroexpansionGrad"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+StretchPolarMicroplaneDamage.BETA_MICROEXPANSION_GRAD, Double.parseDouble(text));
						}
						// Read "<k0StrainMic ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "k0StrainMic"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+StretchPolarMicroplaneDamage.KO_STRAIN, Double.parseDouble(text));
						}
						// Read "<k0Curvature ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "k0Curvature"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+StretchPolarMicroplaneDamage.KO_CURVATURE, Double.parseDouble(text));
						}
						// Read "<k0MicroexpansionGrad ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "k0MicroexpansionGrad"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+StretchPolarMicroplaneDamage.KO_MICROEXPANSION_GRAD, Double.parseDouble(text));
						}
						// Read "<AlfaStrain ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "AlfaStrain"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+PolarMicroplaneDamage.ALFA_STRAIN, Double.parseDouble(text));
						}
						// Read "<AlfaCurvature ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "AlfaCurvature"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+PolarMicroplaneDamage.ALFA_CURVATURE, Double.parseDouble(text));
						}
						// Read "<BetaStrain ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "BetaStrain"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+PolarMicroplaneDamage.BETA_STRAIN, Double.parseDouble(text));
						}
						// Read "<BetaCurvature ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "BetaCurvature"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+PolarMicroplaneDamage.BETA_CURVATURE, Double.parseDouble(text));
						}
						// Read "<k0Strain ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "k0Strain"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+PolarMicroplaneDamage.KO_STRAIN, Double.parseDouble(text));
						}
						// Read "<k0Curvature ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "k0Curvature"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+PolarMicroplaneDamage.KO_CURVATURE, Double.parseDouble(text));
						}
						// Read "<LC ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "LC"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+FractureMechanicsBasedMaterials.H, Double.parseDouble(text));
						}
						// Read "<Bth ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Bth"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+FractureMechanicsBasedMaterials.BTH, Double.parseDouble(text));
						}
						// Read "<KAPPA_0 ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "KAPPA_0"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+DamageMaterial.KAPPA_0, Double.parseDouble(text));
						}
						// Read "<E2 ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "E2"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+FractureMechanicsBasedMaterials.E2, Double.parseDouble(text));
						}
						// Read "<Kc ...>" used in materials FMBMCarreira
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "KC"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+FractureMechanicsBasedMaterials.KC, Double.parseDouble(text));
						}
						// Read "<Kt ...>" used in materials FMBMCarreira
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "KT"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+FractureMechanicsBasedMaterials.KT, Double.parseDouble(text));
						}
						// Read "<Betha ...>" used in materials DamageMaterial
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Betha"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+DamageMaterial.BETHA, Double.parseDouble(text));
						}
						// Read "<Aph ...>" used in materials DamageMaterial
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Aph"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+DamageMaterial.ALPHA, Double.parseDouble(text));
						}
						// Read "<KAPPA_0 ...>" used in materials DamageMaterial
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "KAPPA_0"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+DamageMaterial.KAPPA_0, Double.parseDouble(text));
						}
						// Read "<FractureEnergy ...>" used in materials ConcreteCohesiveCrack
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "FractureEnergy"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+ConcreteCohesiveCrack.FRACTURE_ENERGY, Double.parseDouble(text));
						}
						// Read "<TensileStrength ...>" used in materials ConcreteCohesiveCrack
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "TensileStrength"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+ConcreteCohesiveCrack.TENSILE_STRENGTH, Double.parseDouble(text));
						}
						// Read "<InitialCrackShearStiffness ...>" used in materials ConcreteCohesiveCrack
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "InitialCrackShearStiffness"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+ConcreteCohesiveCrack.INITIAL_CRACK_SHEAR_STIFFNESS, Double.parseDouble(text));
						}
					} // end of read each Material
				} // end of while (materialListIter.hasNext())
				heModel.setValue("MaterialsList", materialsList);
			} // end of MaterialListElement
		} catch (Exception e) {
			System.out.println("Erro fill material");
		}

	}

	/**
	 * This method fill the cross sections list.
	 * @param fileName the with data.
	 * @throws Exception The exception.
	 */
	@SuppressWarnings("unchecked")
	public void fillCrossSetionsListFromFile(String fileName, OMElement root, String ns) throws Exception {
		//todos os labels das degenerações existentes no modelo.
		ArrayList<String> degenerationsList = new ArrayList<String>();
		String label = "";

		try {
			String text;

			OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));
			OMElement xmlElement;

			// Read "<DegenerationList ...>"
			OMElement degenerationListElement = modelElement.getFirstChildWithName(new QName(ns, "DegenerationList"));
			if (!(degenerationListElement == null)) {
				Iterator degenerationListIter = degenerationListElement.getChildElements();
				while (degenerationListIter.hasNext()) {
					OMElement degenerationNode = (OMElement) degenerationListIter.next();
					// read each Degeneration
					if (!(degenerationNode == null) && (degenerationNode.getLocalName().trim().equals("Degeneration"))) {
						label = degenerationNode.getAttributeValue(new QName(null, "label")).trim();
						degenerationsList.add(label);
						if (degenerationNode.getAttributeValue(new QName(null, "class")).trim().equals("PrescribedDegeneration")) {
							heModel.setValue("Degeneration"+"-"+label, "PrescribedDegeneration");
						} else if (degenerationNode.getAttributeValue(new QName(null, "class")).trim().equals("MicroplaneDegenerationOzbolt")) {
							heModel.setValue("Degeneration"+"-"+label, "MicroplaneDegenerationOzbolt");
						} else if (degenerationNode.getAttributeValue(new QName(null, "class")).trim().equals("MicroplaneDegenerationLeukartVree")) {
							heModel.setValue("Degeneration"+"-"+label, "MicroplaneDegenerationLeukartVree");
						} else if (degenerationNode.getAttributeValue(new QName(null, "class")).trim().equals("MicroplaneDegenerationLeukartSimo")) {
							heModel.setValue("Degeneration"+"-"+label, "MicroplaneDegenerationLeukartSimo");
						} else if (degenerationNode.getAttributeValue(new QName(null, "class")).trim().equals("MicroplaneDegenerationMicrostretchVree")) {
							heModel.setValue("Degeneration"+"-"+label, "MicroplaneDegenerationMicrostretchVree");
						} else if (degenerationNode.getAttributeValue(new QName(null, "class")).trim().equals("MicroplaneDegenerationMicrostretchSimo")) {
							heModel.setValue("Degeneration"+"-"+label, "MicroplaneDegenerationMicrostretchSimo");
						} else if (degenerationNode.getAttributeValue(new QName(null, "class")).trim().equals("MicroplaneDegenerationMicropolarVree")) {
							heModel.setValue("Degeneration"+"-"+label, "MicroplaneDegenerationMicropolarVree");
						} else if (degenerationNode.getAttributeValue(new QName(null, "class")).trim().equals("MicroplaneDegenerationMicropolarSimo")) {
							heModel.setValue("Degeneration"+"-"+label, "MicroplaneDegenerationMicropolarSimo");
						} else if (degenerationNode.getAttributeValue(new QName(null, "class")).trim().equals("CrossSection")) {
							heModel.setValue("Degeneration"+"-"+label, "CrossSection");
						} else if (degenerationNode.getAttributeValue(new QName(null, "class")).trim().equals("XFEMPrescribedDegeneration")) {
							heModel.setValue("Degeneration"+"-"+label, "XFEMPrescribedDegeneration");
						} else {
							throw new Exception("Invalid Degeneration Class");
						}

						// Read all the "<DegenerationPoint ...>"
						Iterator degenerationPointListIter = degenerationNode.getChildElements();
						while (degenerationPointListIter.hasNext()) {
							OMElement dpElement = (OMElement) degenerationPointListIter.next();
							
							// read each Degeneration Point
							if (!(dpElement == null) && (dpElement.getLocalName().trim().equals("DegenerationPoint"))) {
								text = dpElement.getText().trim();
								StringTokenizer stk = new StringTokenizer(dpElement.getAttributeValue(new QName(null, "SectionCoord")).trim(), " ");
								
								String mpLabel = dpElement.getAttributeValue(new QName(null, "label")).trim();
								double x = Double.parseDouble(stk.nextToken());
								double y = Double.parseDouble(stk.nextToken());
								heModel.setValue("Degeneration"+"-"+label+"-"+"MP-"+mpLabel, new IPoint3d(x, y));
								
								// Read "<PointConstitutiveModel ...>"
								xmlElement = dpElement.getFirstChildWithName(new QName(ns, "PointConstitutiveModel"));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									
									heModel.setValue("PointConstitutiveModel"+"-"+label+"-"+"MP-"+mpLabel, text);
									
									if (text.equals("LinearElasticConstModel")) {
										
									} else if (text.equals("OnePointConstModel")) {
										
									} else if (text.equals("VonMisesConstModel")) {
										
									} else if (text.equals("MicroplaneConstModelOzbolt")) {
										
									} else if (text.equals("MicroplaneConstModelLeukartVree")) {
										
									} else if (text.equals("MicroplaneConstModelLeukartSimo")) {
										
									} else if (text.equals("MicroplaneConstModelMicrostretchVree")) {
										
									} else if (text.equals("MicroplaneConstModelMicrostretchSimo")) {
										
									} else if (text.equals("MicroplaneConstModelMicropolarVree")) {
										
									} else if (text.equals("MicroplaneConstModelMicropolarSimo")) {
										
									} else {
										throw new Exception("Invalid PointConstitutiveModel");
									}
								} // end of Read "<PointConstitutiveModel...>"
								
								// Read "<PointAnalysisModel ...>"
								xmlElement = dpElement.getFirstChildWithName(new QName(ns, "PointAnalysisModel"));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									String key = "PointAnalysisModel" + "-" + label + "-" + "MP-" + mpLabel;
									if (text.equals("TimoshenkoPoint")) {
										heModel.setValue(key, "TimoshenkoPoint");
									} else if (text.equals("EulerPoint")) {
										heModel.setValue(key, "EulerPoint");
									} else if (text.equals("ReissnerMindlinPlatePoint")) {
										heModel.setValue(key, "ReissnerMindlinPlatePoint");
									} else if (text.equals("KirchhoffPlatePoint")) {
										heModel.setValue(key, "KirchhoffPlatePoint");
									} else if (text.equals("MicroplanePointModelOzbolt")) {
										heModel.setValue(key, "MicroplanePointModelOzbolt");
									} else if (text.equals("MicroplanePointModelLeukart")) {
										heModel.setValue(key, "MicroplanePointModelLeukart");
									} else if (text.equals("MicroplanePointMicrostretch")) {
										heModel.setValue(key, "MicroplanePointMicrostretch");
									} else if (text.equals("MicroplanePointMicropolar")) {
										heModel.setValue(key, "MicroplanePointMicropolar");
									} else {
										throw new Exception("Invalid PointAnalysisModel");
									}
								} // end of Read "<PointAnalysisModel ...>"
							
								// Read "<PointMaterial ...>"
								xmlElement = dpElement.getFirstChildWithName(new QName(ns, "PointMaterial"));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									
								} // end of Read "<PointMaterial ...>"
								
								// Read "<Area ...>"
								xmlElement = dpElement.getFirstChildWithName(new QName(ns, "Area"));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									StringTokenizer stk1 = new StringTokenizer(text, " ");
									double dy = Double.parseDouble(stk1.nextToken());
									double dz = Double.parseDouble(stk1.nextToken());
								
								} // end of Read "<Area ...>"
							} // end of Read each "<DegenerationPoint ...>"
						} // end of while (DegenerationPointListIter.hasNext())
						
						
						// Read "<Area ...>"
						xmlElement = degenerationNode.getFirstChildWithName(new QName(ns, "Area"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+"Area", Double.parseDouble(text));
						} // end of Read "<Area ...>"
						
						// Read "<Ix ...>"
						xmlElement = degenerationNode.getFirstChildWithName(new QName(ns, "Ix"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+"Ix", Double.parseDouble(text));
						} // end of Read "<Ix ...>"

						// Read "<Iy ...>"
						xmlElement = degenerationNode.getFirstChildWithName(new QName(ns, "Iy"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+"Iy", Double.parseDouble(text));
						} // end of Read "<Iy ...>"

						// Read "<Iz ...>"
						xmlElement = degenerationNode.getFirstChildWithName(new QName(ns, "Iz"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+"Iz", Double.parseDouble(text));
						} // end of Read "<Iz ...>"

						// Read "<Height ...>"
						xmlElement = degenerationNode.getFirstChildWithName(new QName(ns, "Height"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+"Height", Double.parseDouble(text));
						} // end of Read "<Height ...>"

						// Read "<Thickness ...>"
						xmlElement = degenerationNode.getFirstChildWithName(new QName(ns, "Thickness"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+"Thickness", Double.parseDouble(text));
						} // end of Read "<Thickness ...>"

						// Read "<CSMaterial ...>"
						xmlElement = degenerationNode.getFirstChildWithName(new QName(ns, "CSMaterial"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+"CSMaterial", text);
						} // end of Read "<CSMaterial ...>"

						// Read "<FormFactorY ...>"
						xmlElement = degenerationNode.getFirstChildWithName(new QName(ns, "FormFactorY"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+"FormFactorY", Double.parseDouble(text));
						} // end of Read "<FormFactorY ...>"

						// Read "<FormFactorZ ...>"
						xmlElement = degenerationNode.getFirstChildWithName(new QName(ns, "FormFactorZ"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+"FormFactorZ", Double.parseDouble(text));
						} // end of Read "<FormFactorZ ...>"
						
						// Read "<Position ...>"
						xmlElement = degenerationNode.getFirstChildWithName(new QName(ns, "Position"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue(label+"-"+"Position", Integer.parseInt(text));
						} // end of Read "<Position ...>"

						// Read "<numMaxMicroplanes ...>"
						xmlElement = degenerationNode.getFirstChildWithName(new QName(ns, "numMaxMicroplanes"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							//***************************************************
							//	
							//	Decidir como fazer a persistencia de microplanos
							//	
							//***************************************************
						} // end of Read "<numMaxMicroplanes ...>"

						// Read "<symmetric ...>"
						xmlElement = degenerationNode.getFirstChildWithName(new QName(ns, "symmetric"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							if (Boolean.parseBoolean(text)) {
								//***************************************************
								//	
								//	Decidir como fazer a persistencia de microplanos
								//	
								//***************************************************
							}
						} // end of Read "<symmetric ...>"

						// Read "<radius ...>"
						xmlElement = degenerationNode.getFirstChildWithName(new QName(ns, "radius"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							//***************************************************
							//	
							//	Decidir como fazer a persistencia de microplanos
							//	
							//***************************************************
						} // end of Read "<radius ...>"

						// Read "<thickness ...>"
						xmlElement = degenerationNode.getFirstChildWithName(new QName(ns, "Thickness"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							heModel.setValue("Thickness",Double.parseDouble(text));
						} // end of Read "<thickness ...>"

						// Read "<pmaterial ...>" MicrpPlaneMaterial
						xmlElement = degenerationNode.getFirstChildWithName(new QName(ns, "MPmaterial"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							//***************************************************
							//	
							//	Decidir como fazer a persistencia de microplanos
							//	
							//***************************************************	
						} // end of Read "<pmaterial ...>"
					} // end of each Degeneration
					heModel.setValue("DegenerationList",degenerationsList);
				} // end of while (DegenerationListIter.hasNext())
			}
		} catch (Exception e) {
			System.out.println("Error fill Cross sections");
		}
	}
	
	
	/**
	 * This method fill the elements list.
	 * @param fileName the with data.
	 * @throws Exception The exception.
	 */
	@SuppressWarnings("unchecked")
	public void fillElementsListFromFile(String fileName, OMElement root, String ns) throws Exception {
		PlanarSubdivision solid;
		String label = "";
		ArrayList<String> incidence;
		StringPointValues intVar = new StringPointValues();
		StringPointValues intDualVar = new StringPointValues();
		
		try {
			String text;

			OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));
			OMElement xmlElement;

			// Read "<ElementList ...>"
			OMElement elementListElement = modelElement.getFirstChildWithName(new QName(ns, "ElementList"));
			if (!(elementListElement == null)) {
				
				Iterator elementListIter = elementListElement.getChildElements();
				while (elementListIter.hasNext()) {
					OMElement elementNode = (OMElement) elementListIter.next();
					label = elementNode.getAttributeValue(new QName(null, "label")).trim();
					
					// Read "<Incidence ...>"
					incidence = new ArrayList<String>();
					xmlElement = elementNode.getFirstChildWithName(new QName(ns, "Incidence"));
					if (!(xmlElement == null)) {
						text = xmlElement.getText().trim();
						StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
						while (stk.hasMoreTokens()) {
							incidence.add(stk.nextToken().trim());
						}
					} // end of Read "<Incidence ...>"
					
					// read each Element
					solid = new PlanarSubdivision(label);
					if (!(elementNode == null) && (elementNode.getLocalName().trim().equals("Element"))) {
						if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.Q4") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.AxiQ4") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("Q4")) {
							solid.setValue(label+"-"+"Shape", "Q4");
							LinkedList<Vertex> vList = new LinkedList<Vertex>();
							for (int i = 0; i < incidence.size(); i++) {
								Vertex v = verticesMap.get(incidence.get(i));
								v.getFacesID().add(label);
								vList.add(v);
							}
							createFace(vList, label, solid);
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.RMCIQ4") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("RMCIQ4")) {
							solid.setValue(label+"-"+"Shape", "RMCIQ4");
							LinkedList<Vertex> vList = new LinkedList<Vertex>();
							for (int i = 0; i < incidence.size(); i++) {
								Vertex v = verticesMap.get(incidence.get(i));
								v.getFacesID().add(label);
								vList.add(v);
							}
							createFace(vList, label, solid);
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.QuadrilateralCell.Q4") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("CELLQ4")) {
							solid.setValue(label+"-"+"Shape", "Q4");
							LinkedList<Vertex> vList = new LinkedList<Vertex>();
							for (int i = 0; i < incidence.size(); i++) {
								Vertex v = verticesMap.get(incidence.get(i));
								v.getFacesID().add(label);
								vList.add(v);
							}
							createFace(vList, label, solid);
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.Q8") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.AxiQ8") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("Q8")) {
							solid.setValue(label+"-"+"Shape", "Q8");
							LinkedList<Vertex> vList = new LinkedList<Vertex>();
							for (int i = 0; i < incidence.size(); i++) {
								Vertex v = verticesMap.get(incidence.get(i));
								v.getFacesID().add(label);
								vList.add(v);
							}
							createFace(vList, label, solid);
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.Q8QP1") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.AxiQ8QP1") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("Q8QP1")) {
							solid.setValue(label+"-"+"Shape", "Q8QP1");
							LinkedList<Vertex> vList = new LinkedList<Vertex>();
							for (int i = 0; i < incidence.size(); i++) {
								Vertex v = verticesMap.get(incidence.get(i));
								v.getFacesID().add(label);
								vList.add(v);
							}
							createFace(vList, label, solid);
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.Q8QPC") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.AxiQ8QPC") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("Q8QPC")) {
							solid.setValue(label+"-"+"Shape", "Q8QPC");
							LinkedList<Vertex> vList = new LinkedList<Vertex>();
							for (int i = 0; i < incidence.size(); i++) {
								Vertex v = verticesMap.get(incidence.get(i));
								v.getFacesID().add(label);
								vList.add(v);
							}
							createFace(vList, label, solid);
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.Q8QP2") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.AxiQ8QP2") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("Q8QP2")) {
							solid.setValue(label+"-"+"Shape", "Q8QP2");
							LinkedList<Vertex> vList = new LinkedList<Vertex>();
							for (int i = 0; i < incidence.size(); i++) {
								Vertex v = verticesMap.get(incidence.get(i));
								v.getFacesID().add(label);
								vList.add(v);
							}
							createFace(vList, label, solid);
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.RMCIQ8") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("RMCIQ8")) {
							solid.setValue(label+"-"+"Shape", "RMCIQ8");
							LinkedList<Vertex> vList = new LinkedList<Vertex>();
							for (int i = 0; i < incidence.size(); i++) {
								Vertex v = verticesMap.get(incidence.get(i));
								v.getFacesID().add(label);
								vList.add(v);
							}
							createFace(vList, label, solid);
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.Q9") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.AxiQ9") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("Q9")) {
							solid.setValue(label+"-"+"Shape", "Q9");
							LinkedList<Vertex> vList = new LinkedList<Vertex>();
							for (int i = 0; i < incidence.size()-1; i++) {
								Vertex v = verticesMap.get(incidence.get(i));
								v.getFacesID().add(label);
								vList.add(v);
							}
							createFace(vList, label, solid);
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.RMCIQ9") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("RMCIQ9")) {
							solid.setValue(label+"-"+"Shape", "RMCIQ9");
							LinkedList<Vertex> vList = new LinkedList<Vertex>();
							for (int i = 0; i < incidence.size()-1; i++) {
								Vertex v = verticesMap.get(incidence.get(i));
								v.getFacesID().add(label);
								vList.add(v);
							}
							createFace(vList, label, solid);
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.Q9H") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("Q9H")) {
							solid.setValue(label+"-"+"Shape", "Q9H");
							LinkedList<Vertex> vList = new LinkedList<Vertex>();
							for (int i = 0; i < incidence.size()-1; i++) {
								Vertex v = verticesMap.get(incidence.get(i));
								v.getFacesID().add(label);
								vList.add(v);
							}
							createFace(vList, label, solid);
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.MZC") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("MZC")) {
							solid.setValue(label+"-"+"Shape", "MZC");
							LinkedList<Vertex> vList = new LinkedList<Vertex>();
							for (int i = 0; i < incidence.size(); i++) {
								Vertex v = verticesMap.get(incidence.get(i));
								v.getFacesID().add(label);
								vList.add(v);
							}
							createFace(vList, label, solid);
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.BFS") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("BFS")) {
							solid.setValue(label+"-"+"Shape", "BFS");
							LinkedList<Vertex> vList = new LinkedList<Vertex>();
							for (int i = 0; i < incidence.size(); i++) {
								Vertex v = verticesMap.get(incidence.get(i));
								v.getFacesID().add(label);
								vList.add(v);
							}
							createFace(vList, label, solid);
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.DKQ") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("DKQ")) {
							solid.setValue(label+"-"+"Shape", "Q8");
							LinkedList<Vertex> vList = new LinkedList<Vertex>();
							for (int i = 0; i < incidence.size(); i++) {
								Vertex v = verticesMap.get(incidence.get(i));
								v.getFacesID().add(label);
								vList.add(v);
							}
							createFace(vList, label, solid);
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Triangular.DKT") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("DKT")) {
							solid.setValue(label+"-"+"Shape", "T6");
							LinkedList<Vertex> vList = new LinkedList<Vertex>();
							for (int i = 0; i < incidence.size(); i++) {
								Vertex v = verticesMap.get(incidence.get(i));
								v.getFacesID().add(label);
								vList.add(v);
							}
							createFace(vList, label, solid);
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.FlatShell.Q4") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("Q4")) {
							solid.setValue(label+"-"+"Shape", "Q4");
							LinkedList<Vertex> vList = new LinkedList<Vertex>();
							for (int i = 0; i < incidence.size(); i++) {
								Vertex v = verticesMap.get(incidence.get(i));
								v.getFacesID().add(label);
								vList.add(v);
							}
							createFace(vList, label, solid);
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.FlatShell.RMCIQ4") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("RMCIQ4")) {
							solid.setValue(label+"-"+"Shape", "Q4");
							LinkedList<Vertex> vList = new LinkedList<Vertex>();
							for (int i = 0; i < incidence.size(); i++) {
								Vertex v = verticesMap.get(incidence.get(i));
								v.getFacesID().add(label);
								vList.add(v);
							}
							createFace(vList, label, solid);
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.FlatShell.RMCIQ8") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("RMCIQ8")) {
							solid.setValue(label+"-"+"Shape", "Q8");
							LinkedList<Vertex> vList = new LinkedList<Vertex>();
							for (int i = 0; i < incidence.size(); i++) {
								Vertex v = verticesMap.get(incidence.get(i));
								v.getFacesID().add(label);
								vList.add(v);
							}
							createFace(vList, label, solid);
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.FlatShell.RMCIQ9") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("RMCIQ9")) {
							solid.setValue(label+"-"+"Shape", "Q9");
							LinkedList<Vertex> vList = new LinkedList<Vertex>();
							for (int i = 0; i < incidence.size()-1; i++) {
								Vertex v = verticesMap.get(incidence.get(i));
								v.getFacesID().add(label);
								vList.add(v);
							}
							createFace(vList, label, solid);
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Triangular.FlatShell.RMCIT6") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("Q4")) {
							solid.setValue(label+"-"+"Shape", "T6");
							LinkedList<Vertex> vList = new LinkedList<Vertex>();
							for (int i = 0; i < incidence.size(); i++) {
								Vertex v = verticesMap.get(incidence.get(i));
								v.getFacesID().add(label);
								vList.add(v);
							}
							createFace(vList, label, solid);
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.FlatShell.RMSIQ4") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("RMSIQ4")) {
							solid.setValue(label+"-"+"Shape", "Q4");
							LinkedList<Vertex> vList = new LinkedList<Vertex>();
							for (int i = 0; i < incidence.size(); i++) {
								Vertex v = verticesMap.get(incidence.get(i));
								v.getFacesID().add(label);
								vList.add(v);
							}
							createFace(vList, label, solid);
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.FlatShell.RMSIQ8") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("RMSIQ8")) {
							solid.setValue(label+"-"+"Shape", "Q8");
							LinkedList<Vertex> vList = new LinkedList<Vertex>();
							for (int i = 0; i < incidence.size(); i++) {
								Vertex v = verticesMap.get(incidence.get(i));
								v.getFacesID().add(label);
								vList.add(v);
							}
							createFace(vList, label, solid);
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.FlatShell.RMSIQ9") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("RMSIQ9")) {
							solid.setValue(label+"-"+"Shape", "Q9");
							LinkedList<Vertex> vList = new LinkedList<Vertex>();
							for (int i = 0; i < incidence.size()-1; i++) {
								Vertex v = verticesMap.get(incidence.get(i));
								v.getFacesID().add(label);
								vList.add(v);
							}
							createFace(vList, label, solid);
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.FlatShell.Q8") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("Q8")) {
							solid.setValue(label+"-"+"Shape", "Q8");
							LinkedList<Vertex> vList = new LinkedList<Vertex>();
							for (int i = 0; i < incidence.size(); i++) {
								Vertex v = verticesMap.get(incidence.get(i));
								v.getFacesID().add(label);
								vList.add(v);
							}
							createFace(vList, label, solid);
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.FlatShell.Q9") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("Q9")) {
							solid.setValue(label+"-"+"Shape", "Q9");
							LinkedList<Vertex> vList = new LinkedList<Vertex>();
							for (int i = 0; i < incidence.size()-1; i++) {
								Vertex v = verticesMap.get(incidence.get(i));
								v.getFacesID().add(label);
								vList.add(v);
							}
							createFace(vList, label, solid);
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Triangular.FlatShell.T3") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("T3")) {
							solid.setValue(label+"-"+"Shape", "T3");
							LinkedList<Vertex> vList = new LinkedList<Vertex>();
							for (int i = 0; i < incidence.size(); i++) {
								Vertex v = verticesMap.get(incidence.get(i));
								v.getFacesID().add(label);
								vList.add(v);
							}
							createFace(vList, label, solid);
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Triangular.FlatShell.T6") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("T6")) {
							solid.setValue(label+"-"+"Shape", "T6");
							LinkedList<Vertex> vList = new LinkedList<Vertex>();
							for (int i = 0; i < incidence.size(); i++) {
								Vertex v = verticesMap.get(incidence.get(i));
								v.getFacesID().add(label);
								vList.add(v);
							}
							createFace(vList, label, solid);
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Triangular.FlatShell.T10") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("T10")) {
							solid.setValue(label+"-"+"Shape", "T10");
							LinkedList<Vertex> vList = new LinkedList<Vertex>();
							for (int i = 0; i < incidence.size()-1; i++) {
								Vertex v = verticesMap.get(incidence.get(i));
								v.getFacesID().add(label);
								vList.add(v);
							}
							createFace(vList, label, solid);
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.FlatShell.DKQ") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("DKQ")) {
							solid.setValue(label+"-"+"Shape", "Q4");
							LinkedList<Vertex> vList = new LinkedList<Vertex>();
							for (int i = 0; i < incidence.size(); i++) {
								Vertex v = verticesMap.get(incidence.get(i));
								v.getFacesID().add(label);
								vList.add(v);
							}
							createFace(vList, label, solid);
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.FlatShell.MZC") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("MZC")) {
							solid.setValue(label+"-"+"Shape", "Q4");
							LinkedList<Vertex> vList = new LinkedList<Vertex>();
							for (int i = 0; i < incidence.size(); i++) {
								Vertex v = verticesMap.get(incidence.get(i));
								v.getFacesID().add(label);
								vList.add(v);
							}
							createFace(vList, label, solid);
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Triangular.FlatShell.DKT") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("DKT")) {
							solid.setValue(label+"-"+"Shape", "T3");
							LinkedList<Vertex> vList = new LinkedList<Vertex>();
							for (int i = 0; i < incidence.size(); i++) {
								Vertex v = verticesMap.get(incidence.get(i));
								v.getFacesID().add(label);
								vList.add(v);
							}
							createFace(vList, label, solid);
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Triangular.FlatShell.CKZ") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("CKZ")) {
							solid.setValue(label+"-"+"Shape", "T3");
							LinkedList<Vertex> vList = new LinkedList<Vertex>();
							for (int i = 0; i < incidence.size(); i++) {
								Vertex v = verticesMap.get(incidence.get(i));
								v.getFacesID().add(label);
								vList.add(v);
							}
							createFace(vList, label, solid);
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Triangular.T3") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("T3")) {
							solid.setValue(label+"-"+"Shape", "T3");
							LinkedList<Vertex> vList = new LinkedList<Vertex>();
							for (int i = 0; i < incidence.size(); i++) {
								Vertex v = verticesMap.get(incidence.get(i));
								v.getFacesID().add(label);
								vList.add(v);
							}
							createFace(vList, label, solid);
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Triangular.T6") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("T6")) {
							solid.setValue(label+"-"+"Shape", "T6");
							LinkedList<Vertex> vList = new LinkedList<Vertex>();
							for (int i = 0; i < incidence.size(); i++) {
								Vertex v = verticesMap.get(incidence.get(i));
								v.getFacesID().add(label);
								vList.add(v);
							}
							createFace(vList, label, solid);
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Triangular.T6QP") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("T6QP")) {
							solid.setValue(label+"-"+"Shape", "T6QP");
							LinkedList<Vertex> vList = new LinkedList<Vertex>();
							for (int i = 0; i < incidence.size(); i++) {
								Vertex v = verticesMap.get(incidence.get(i));
								v.getFacesID().add(label);
								vList.add(v);
							}
							createFace(vList, label, solid);
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Triangular.RMCIT6") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("RMCIT6")) {
							solid.setValue(label+"-"+"Shape", "RMCIT6");
							LinkedList<Vertex> vList = new LinkedList<Vertex>();
							for (int i = 0; i < incidence.size(); i++) {
								Vertex v = verticesMap.get(incidence.get(i));
								v.getFacesID().add(label);
								vList.add(v);
							}
							createFace(vList, label, solid);
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Triangular.T10") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("T10")) {
							solid.setValue(label+"-"+"Shape", "T10");
							LinkedList<Vertex> vList = new LinkedList<Vertex>();
							for (int i = 0; i < incidence.size()-1; i++) {
								Vertex v = verticesMap.get(incidence.get(i));
								v.getFacesID().add(label);
								vList.add(v);
							}
							createFace(vList, label, solid);
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Triangular.CKZ") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("CKZ")) {
							solid.setValue(label+"-"+"Shape", "CKZ");
							LinkedList<Vertex> vList = new LinkedList<Vertex>();
							for (int i = 0; i < incidence.size(); i++) {
								Vertex v = verticesMap.get(incidence.get(i));
								v.getFacesID().add(label);
								vList.add(v);
							}
							createFace(vList, label, solid);
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Hexahedral.H8") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("H8")) {
							solid.setValue(label+"-"+"Shape", "H8");
							for (int i = 0; i < incidence.size(); i++) {
								Vertex v = verticesMap.get(incidence.get(i));
								v.getFacesID().add(label);
							}
							
							LinkedList<Vertex> vList = new LinkedList<Vertex>();
							vList.add(verticesMap.get(incidence.get(4)));
							vList.add(verticesMap.get(incidence.get(5)));
							vList.add(verticesMap.get(incidence.get(6)));
							vList.add(verticesMap.get(incidence.get(7)));
							createFace(vList, label, solid);
							
							vList = new LinkedList<Vertex>();
							vList.add(verticesMap.get(incidence.get(0)));
							vList.add(verticesMap.get(incidence.get(3)));
							vList.add(verticesMap.get(incidence.get(2)));
							vList.add(verticesMap.get(incidence.get(1)));
							createFace(vList, label, solid);
							
							vList = new LinkedList<Vertex>();
							vList.add(verticesMap.get(incidence.get(5)));
							vList.add(verticesMap.get(incidence.get(6)));
							vList.add(verticesMap.get(incidence.get(2)));
							vList.add(verticesMap.get(incidence.get(1)));
							createFace(vList, label, solid);
							
							vList = new LinkedList<Vertex>();
							vList.add(verticesMap.get(incidence.get(0)));
							vList.add(verticesMap.get(incidence.get(4)));
							vList.add(verticesMap.get(incidence.get(7)));
							vList.add(verticesMap.get(incidence.get(3)));
							createFace(vList, label, solid);
							
							vList = new LinkedList<Vertex>();
							vList.add(verticesMap.get(incidence.get(2)));
							vList.add(verticesMap.get(incidence.get(3)));
							vList.add(verticesMap.get(incidence.get(7)));
							vList.add(verticesMap.get(incidence.get(6)));
							createFace(vList, label, solid);
							
							vList = new LinkedList<Vertex>();
							vList.add(verticesMap.get(incidence.get(0)));
							vList.add(verticesMap.get(incidence.get(1)));
							vList.add(verticesMap.get(incidence.get(5)));
							vList.add(verticesMap.get(incidence.get(4)));
							createFace(vList, label, solid);
							
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Hexahedral.H20") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("H20")) {
							solid.setValue(label+"-"+"Shape", "H20");
							for (int i = 0; i < incidence.size(); i++) {
								Vertex v = verticesMap.get(incidence.get(i));
								v.getFacesID().add(label);
							}
							
							LinkedList<Vertex> vList = new LinkedList<Vertex>();
							vList.add(verticesMap.get(incidence.get(12)));
							vList.add(verticesMap.get(incidence.get(13)));
							vList.add(verticesMap.get(incidence.get(14)));
							vList.add(verticesMap.get(incidence.get(15)));
							vList.add(verticesMap.get(incidence.get(16)));
							vList.add(verticesMap.get(incidence.get(17)));
							vList.add(verticesMap.get(incidence.get(18)));
							vList.add(verticesMap.get(incidence.get(19)));
							createFace(vList, label, solid);
							
							vList = new LinkedList<Vertex>();
							vList.add(verticesMap.get(incidence.get(0)));
							vList.add(verticesMap.get(incidence.get(7)));
							vList.add(verticesMap.get(incidence.get(6)));
							vList.add(verticesMap.get(incidence.get(5)));
							vList.add(verticesMap.get(incidence.get(4)));
							vList.add(verticesMap.get(incidence.get(3)));
							vList.add(verticesMap.get(incidence.get(2)));
							vList.add(verticesMap.get(incidence.get(1)));
							createFace(vList, label, solid);
							
							vList = new LinkedList<Vertex>();
							vList.add(verticesMap.get(incidence.get(2)));
							vList.add(verticesMap.get(incidence.get(3)));
							vList.add(verticesMap.get(incidence.get(4)));
							vList.add(verticesMap.get(incidence.get(10)));
							vList.add(verticesMap.get(incidence.get(16)));
							vList.add(verticesMap.get(incidence.get(15)));
							vList.add(verticesMap.get(incidence.get(14)));
							vList.add(verticesMap.get(incidence.get(9)));
							createFace(vList, label, solid);
							
							vList = new LinkedList<Vertex>();
							vList.add(verticesMap.get(incidence.get(0)));
							vList.add(verticesMap.get(incidence.get(8)));
							vList.add(verticesMap.get(incidence.get(12)));
							vList.add(verticesMap.get(incidence.get(19)));
							vList.add(verticesMap.get(incidence.get(18)));
							vList.add(verticesMap.get(incidence.get(11)));
							vList.add(verticesMap.get(incidence.get(6)));
							vList.add(verticesMap.get(incidence.get(7)));
							createFace(vList, label, solid);
							
							vList = new LinkedList<Vertex>();
							vList.add(verticesMap.get(incidence.get(4)));
							vList.add(verticesMap.get(incidence.get(5)));
							vList.add(verticesMap.get(incidence.get(6)));
							vList.add(verticesMap.get(incidence.get(11)));
							vList.add(verticesMap.get(incidence.get(18)));
							vList.add(verticesMap.get(incidence.get(17)));
							vList.add(verticesMap.get(incidence.get(16)));
							vList.add(verticesMap.get(incidence.get(10)));
							createFace(vList, label, solid);
							
							vList = new LinkedList<Vertex>();
							vList.add(verticesMap.get(incidence.get(0)));
							vList.add(verticesMap.get(incidence.get(1)));
							vList.add(verticesMap.get(incidence.get(2)));
							vList.add(verticesMap.get(incidence.get(9)));
							vList.add(verticesMap.get(incidence.get(14)));
							vList.add(verticesMap.get(incidence.get(13)));
							vList.add(verticesMap.get(incidence.get(12)));
							vList.add(verticesMap.get(incidence.get(8)));
							createFace(vList, label, solid);
							
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Tetrahedral.Tetra4") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("Tetra4")) {
							solid.setValue(label+"-"+"Shape", "Tetra4");
							for (int i = 0; i < incidence.size(); i++) {
								Vertex v = verticesMap.get(incidence.get(i));
								v.getFacesID().add(label);
							}
							
							LinkedList<Vertex> vList = new LinkedList<Vertex>();
							vList.add(verticesMap.get(incidence.get(0)));
							vList.add(verticesMap.get(incidence.get(1)));
							vList.add(verticesMap.get(incidence.get(3)));
							createFace(vList, label, solid);
							
							vList = new LinkedList<Vertex>();
							vList.add(verticesMap.get(incidence.get(1)));
							vList.add(verticesMap.get(incidence.get(2)));
							vList.add(verticesMap.get(incidence.get(3)));
							createFace(vList, label, solid);
							
							vList = new LinkedList<Vertex>();
							vList.add(verticesMap.get(incidence.get(0)));
							vList.add(verticesMap.get(incidence.get(3)));
							vList.add(verticesMap.get(incidence.get(2)));
							createFace(vList, label, solid);
							
							vList = new LinkedList<Vertex>();
							vList.add(verticesMap.get(incidence.get(0)));
							vList.add(verticesMap.get(incidence.get(2)));
							vList.add(verticesMap.get(incidence.get(1)));
							createFace(vList, label, solid);
							
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Bar.L2") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("L2")) {
							solid.setValue(label+"-"+"Shape", "L2");
							LinkedList<Vertex> vList = new LinkedList<Vertex>();
							for (int i = 0; i < incidence.size(); i++) {
								Vertex v = verticesMap.get(incidence.get(i));
								v.getFacesID().add(label);
								vList.add(v);
							}
							createFace(vList, label, solid);
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Bar.L3") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("L3")) {
							solid.setValue(label+"-"+"Shape", "L3");
							LinkedList<Vertex> vList = new LinkedList<Vertex>();
							for (int i = 0; i < incidence.size(); i++) {
								Vertex v = verticesMap.get(incidence.get(i));
								v.getFacesID().add(label);
								vList.add(v);
							}
							createFace(vList, label, solid);
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Bar.L4") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("L4")) {
							solid.setValue(label+"-"+"Shape", "L4");
							LinkedList<Vertex> vList = new LinkedList<Vertex>();
							for (int i = 0; i < incidence.size(); i++) {
								Vertex v = verticesMap.get(incidence.get(i));
								v.getFacesID().add(label);
								vList.add(v);
							}
							createFace(vList, label, solid);
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Bar.HermiteL2") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("HermiteL2")) {
							solid.setValue(label+"-"+"Shape", "HermiteL2");
							LinkedList<Vertex> vList = new LinkedList<Vertex>();
							for (int i = 0; i < incidence.size(); i++) {
								Vertex v = verticesMap.get(incidence.get(i));
								v.getFacesID().add(label);
								vList.add(v);
							}
							createFace(vList, label, solid);
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ThinPlateElement.MZC") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("MZC")) {
							solid.setValue(label+"-"+"Shape", "MZC");
							LinkedList<Vertex> vList = new LinkedList<Vertex>();
							for (int i = 0; i < incidence.size(); i++) {
								Vertex v = verticesMap.get(incidence.get(i));
								v.getFacesID().add(label);
								vList.add(v);
							}
							createFace(vList, label, solid);
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ThinPlateElement.BFS") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("BFS")) {
							solid.setValue(label+"-"+"Shape", "BFS");
							LinkedList<Vertex> vList = new LinkedList<Vertex>();
							for (int i = 0; i < incidence.size(); i++) {
								Vertex v = verticesMap.get(incidence.get(i));
								v.getFacesID().add(label);
								vList.add(v);
							}
							createFace(vList, label, solid);
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ThinPlateElement.CKZ") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("CKZ")) {
							solid.setValue(label+"-"+"Shape", "CKZ");
							LinkedList<Vertex> vList = new LinkedList<Vertex>();
							for (int i = 0; i < incidence.size(); i++) {
								Vertex v = verticesMap.get(incidence.get(i));
								v.getFacesID().add(label);
								vList.add(v);
							}
							createFace(vList, label, solid);
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ThinPlateElement.Cowper") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("Cowper")) {
							solid.setValue(label+"-"+"Shape", "Cowper");
							LinkedList<Vertex> vList = new LinkedList<Vertex>();
							for (int i = 0; i < incidence.size(); i++) {
								Vertex v = verticesMap.get(incidence.get(i));
								v.getFacesID().add(label);
								vList.add(v);
							}
							createFace(vList, label, solid);
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("FrameElement")) {
							solid.setValue(label+"-"+"Shape", "LinearCubic1DCart");
							LinkedList<Vertex> vList = new LinkedList<Vertex>();
							for (int i = 0; i < incidence.size(); i++) {
								Vertex v = verticesMap.get(incidence.get(i));
								v.getFacesID().add(label);
								vList.add(v);
							}
							createFace(vList, label, solid);
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.XFEMElement.XFEMTriangular.XFEMElementT6") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("XFEMElementT6")) {
							solid.setValue(label+"-"+"Shape", "T6");
							LinkedList<Vertex> vList = new LinkedList<Vertex>();
							for (int i = 0; i < incidence.size(); i++) {
								Vertex v = verticesMap.get(incidence.get(i));
								v.getFacesID().add(label);
								vList.add(v);
							}
							createFace(vList, label, solid);
						} else {
							throw new Exception("Invalid Element Class");
						}
						
						// Read "<IntegrationOrder>"
						xmlElement = elementNode.getFirstChildWithName(new QName(ns, "IntegrationOrder"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							StringTokenizer stk = new StringTokenizer(text, " ");
							int[] io = new int[stk.countTokens()];
							int i = 0;
							while (stk.hasMoreTokens()) {
								io[i] = Integer.parseInt(stk.nextToken());
								i++;
							}
							solid.setValue("IntegrationOrder"+"-"+label, io);
						} // end of Read "<IntegrationOrder>"
					
						// Read "<ConstitutiveModel>"
						xmlElement = elementNode.getFirstChildWithName(new QName(ns, "ConstitutiveModel"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							if (text.equals("LinearElasticConstModel")) {
								solid.setValue("ConstitutiveModel"+"-"+label, "LinearElasticConstModel");
							} else if (text.equals("VonMisesConstModel")) {
								solid.setValue("ConstitutiveModel"+"-"+label, "VonMisesConstModel");
							} else if (text.equals("PolarVonMisesConstModel")) {
								solid.setValue("ConstitutiveModel"+"-"+label, "PolarVonMisesConstModel");
							} else if (text.equals("SCFDTangentEquilibrium")) {
								solid.setValue("ConstitutiveModel"+"-"+label, "SCFDTangentEquilibrium");
							} else if (text.equals("SCFDSecantEquilibrium")) {
								solid.setValue("ConstitutiveModel"+"-"+label, "SCFDSecantEquilibrium");
							} else if (text.equals("SCRDTangentEquilibrium")) {
								solid.setValue("ConstitutiveModel"+"-"+label, "SCRDTangentEquilibrium");
							} else if (text.equals("SCRDSecantEquilibrium")) {
								solid.setValue("ConstitutiveModel"+"-"+label, "SCRDSecantEquilibrium");
							} else if (text.equals("SORotationalDamage")) {
								solid.setValue("ConstitutiveModel"+"-"+label, "SORotationalDamage");
								solid.setValue("EquivalenteStrain"+"-"+label, "MazarsEquivalenteStrain");
							} else if (text.equals("SOFixedDamage")) {
								solid.setValue("ConstitutiveModel"+"-"+label, "SOFixedDamage");
								solid.setValue("EquivalenteStrain"+"-"+label, "MazarsEquivalenteStrain");
							} else if (text.equals("SIDamage")) {
								solid.setValue("ConstitutiveModel"+"-"+label, "SIDamage");
								solid.setValue("EquivalenteStrain"+"-"+label, "MazarsEquivalenteStrain");
							} else if (text.equals("SLFICM_MazarsLemaitre")) {
								solid.setValue("ConstitutiveModel"+"-"+label, "SLFICM_MazarsLemaitre");
							} else if (text.equals("SLFICM_SimoJu")) {
								solid.setValue("ConstitutiveModel"+"-"+label, "SLFICM_SimoJu");
							} else if (text.equals("SLFICM_Ju")) {
								solid.setValue("ConstitutiveModel"+"-"+label, "SLFICM_Ju");
							} else if (text.equals("SLFICM_SIDamage")) {
								solid.setValue("ConstitutiveModel"+"-"+label, "SLFICM_SIDamage");
							} else if (text.equals("SLFOCM_SODamage_EPT")) {
								solid.setValue("ConstitutiveModel"+"-"+label, "SLFOCM_SODamage_EPT");
							}else {
								throw new Exception("Invalid ConstitutiveModel");
							}
						} // end of Read "<ConstitutiveModel>"

						// Read "<ElmDegenerations>"
						xmlElement = elementNode.getFirstChildWithName(new QName(ns, "ElmDegenerations"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							solid.setValue("ElmDegenerations"+"-"+label, text);
						} // end of Read "<ElmDegenerations>"

						// Read "<AnalysisModel ...>"
						xmlElement = elementNode.getFirstChildWithName(new QName(ns, "AnalysisModel"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							solid.setValue("AnalysisModel"+"-"+label, text);
							
							if (text.equals("TimoshenkoSpaceFrame")) {
								solid.setValue("AnalysisModel"+"-"+label, "TimoshenkoSpaceFrame");
							} else if (text.equals("EulerSpaceFrame")) {
								solid.setValue("AnalysisModel"+"-"+label, "EulerSpaceFrame");
							} else if (text.equals("Axisymmetric")) {
								solid.setValue("AnalysisModel"+"-"+label, "Axisymmetric");
							} else if (text.equals("PlaneStress")) {
								solid.setValue("AnalysisModel"+"-"+label, "PlaneStress");
							} else if (text.equals("PlaneStressMicroplane")) {
								solid.setValue("AnalysisModel"+"-"+label, "PlaneStressMicroplane");
							} else if (text.equals("PlaneStressMfree")) {
								solid.setValue("AnalysisModel"+"-"+label, "PlaneStressMfree");
							} else if (text.equals("PlaneStrain")) {
								solid.setValue("AnalysisModel"+"-"+label, "PlaneStrain");
							} else if (text.equals("PlaneStrainCosserat")) {
								solid.setValue("AnalysisModel"+"-"+label, "PlaneStrainCosserat");
							}else if (text.equals("ReissnerMindlinPlate")) {
								solid.setValue("AnalysisModel"+"-"+label, "ReissnerMindlinPlate");
							} else if (text.equals("Heterosis")) {
								solid.setValue("AnalysisModel"+"-"+label, "Heterosis");
							} else if (text.equals("MZCKirchhoffPlate")) {
								solid.setValue("AnalysisModel"+"-"+label, "MZCKirchhoffPlate");
							} else if (text.equals("BFSKirchhoffPlate")) {
								solid.setValue("AnalysisModel"+"-"+label, "BFSKirchhoffPlate");
							} else if (text.equals("CKZKirchhoffPlate")) {
								solid.setValue("AnalysisModel"+"-"+label, "CKZKirchhoffPlate");
							} else if (text.equals("CowperKirchhoffPlate")) {
								solid.setValue("AnalysisModel"+"-"+label, "CowperKirchhoffPlate");
							} else if (text.equals("PolarPlaneStrain")) {
								solid.setValue("AnalysisModel"+"-"+label, "PolarPlaneStrain");
							} else if (text.equals("PolarPlaneStress")) {
								solid.setValue("AnalysisModel"+"-"+label, "PolarPlaneStress");
							} else if (text.equals("PolarPlaneStressMicroplane")) {
								solid.setValue("AnalysisModel"+"-"+label, "PolarPlaneStressMicroplane");
							} else if (text.equals("PolarPlaneStrainMicroplane")) {
								solid.setValue("AnalysisModel"+"-"+label, "PolarPlaneStrainMicroplane");
							} else if (text.equals("StretchPolarPlaneStressMicroplane")) {
								solid.setValue("AnalysisModel"+"-"+label, "StretchPolarPlaneStressMicroplane");
							} else if (text.equals("StretchPolarPlaneStrainMicroplane")) {
								solid.setValue("AnalysisModel"+"-"+label, "StretchPolarPlaneStrainMicroplane");
							} else if (text.equals("StretchPolarPlaneStress")) {
								solid.setValue("AnalysisModel"+"-"+label, "StretchPolarPlaneStress");
							} else if (text.equals("StretchPolarPlaneStrain")) {
								solid.setValue("AnalysisModel"+"-"+label, "StretchPolarPlaneStrain");
							} else if (text.equals("LineStretch")) {
								solid.setValue("AnalysisModel"+"-"+label, "LineStretch");
							} else if (text.equals("PlaneTruss")) {
								solid.setValue("AnalysisModel"+"-"+label, "PlaneTruss");
							} else if (text.equals("Beam")) {
								solid.setValue("AnalysisModel"+"-"+label, "Beam");
							} else if (text.equals("Grid")) {
								solid.setValue("AnalysisModel"+"-"+label, "Grid");
							} else if (text.equals("PlaneFrame")) {
								solid.setValue("AnalysisModel"+"-"+label, "PlaneFrame");
							} else if (text.equals("SpaceTruss")) {
								solid.setValue("AnalysisModel"+"-"+label, "SpaceTruss");
							} else if (text.equals("SpaceFrame")) {
								solid.setValue("AnalysisModel"+"-"+label, "SpaceFrame");
							} else if (text.equals("Solid")) {
								solid.setValue("AnalysisModel"+"-"+label, "Solid");
							} else if (text.equals("Line_1D")) {
								solid.setValue("AnalysisModel"+"-"+label, "Line_1D");
							} else if (text.equals("Line_2D")) {
								solid.setValue("AnalysisModel"+"-"+label, "Line_2D");
							} else if (text.equals("Line_3D")) {
								solid.setValue("AnalysisModel"+"-"+label, "Line_3D");
							} else if (text.equals("ReissnerMindlinPlaneShell")) {
								solid.setValue("AnalysisModel"+"-"+label, "ReissnerMindlinPlaneShell");
							} else if (text.equals("DiscreteKirchhoffQuadrilateralShell")) {
								solid.setValue("AnalysisModel"+"-"+label, "DiscreteKirchhoffQuadrilateralShell");
							} else if (text.equals("DiscreteKirchhoffTriangularShell")) {
								solid.setValue("AnalysisModel"+"-"+label, "DiscreteKirchhoffTriangularShell");
							} else if (text.equals("MZCPlaneShell")) {
								solid.setValue("AnalysisModel"+"-"+label, "MZCPlaneShell");
							} else if (text.equals("CKZPlaneShell")) {
								solid.setValue("AnalysisModel"+"-"+label, "CKZPlaneShell");
							} else if (text.equals("DiscreteKirchhoffQuadrilateralPlate")) {
								solid.setValue("AnalysisModel"+"-"+label, "DiscreteKirchhoffQuadrilateralPlate");
							} else if (text.equals("DiscreteKirchhoffTriangularPlate")) {
								solid.setValue("AnalysisModel"+"-"+label, "DiscreteKirchhoffTriangularPlate");
							} else {
								throw new Exception("Invalid AnalysisModel Element");
							}
						} // end of Read "<AnalysisModel>"

						intVar = new StringPointValues();
						intDualVar = new StringPointValues();
					// Read <ElementInternalValues>
						xmlElement = elementNode.getFirstChildWithName(new QName(ns, "ElementInternalValues"));
						if (!(xmlElement == null)) {
							Iterator elmIntValIter = xmlElement.getChildElements();
							while (elmIntValIter.hasNext()) {
								OMElement elmIntVal = (OMElement) elmIntValIter.next();
								
								// Read <IntVarLabels>
								if (!(elmIntVal == null) && (elmIntVal.getLocalName().trim().equals("IntVarLabels"))) {
									text = elmIntVal.getText().trim();
									StringTokenizer stk = new StringTokenizer(text, " ");
									int cont = stk.countTokens();
									for (int i = 0; i < cont; i++) {
										intVar.addPointValue(stk.nextToken());
									}
								} // End of <IntVarLabels>
								
								// Read <IntVarLabels>
								if (!(elmIntVal == null) && (elmIntVal.getLocalName().trim().equals("DualIntVarLabels"))) {
									text = elmIntVal.getText().trim();
									StringTokenizer stk = new StringTokenizer(text, " ");
									int cont = stk.countTokens();
									for (int i = 0; i < cont; i++) {
										intDualVar.addPointValue(stk.nextToken());
									}
								} // End of <IntVarLabels>
								
							}
						}
						
						// Read <ElementNodeValues>
						xmlElement = elementNode.getFirstChildWithName(new QName(ns, "ElementNodeValues"));
						if (!(xmlElement == null)) {
							Iterator elmNodeValIter = xmlElement.getChildElements();
							int media = 0;
							while (elmNodeValIter.hasNext()) {
								OMElement elmNodeVal = (OMElement) elmNodeValIter.next();

								// Read <ElmNode>
								if (!(elmNodeVal == null) && (elmNodeVal.getLocalName().trim().equals("ElmNode"))) {
									Iterator elmNodeIter = elmNodeVal.getChildElements();
									String nodeID = (elmNodeVal.getAttributeValue(new QName(null, "label"))).trim();
									
									Vertex v = this.verticesMap.get(nodeID);
									
								//	v = getVertex(nodeID, solid);
									
									if(v.getValues().containsKey("cont")){
										int value = (Integer)v.getValue("cont")+1; 
										v.getValues().put("cont", value);
									} else {
										v.getValues().put("cont", 1);
									}
									
									while (elmNodeIter.hasNext()) {
										OMElement elmNode = (OMElement) elmNodeIter.next();
										// Read <NodalGeneralizedStrains>
										if (!(elmNode == null) && (elmNode.getLocalName().trim().equals("NodalGeneralizedStrains"))) {
											text = elmNode.getText().trim();
											StringTokenizer stk = new StringTokenizer(text, " ");
											int cont = stk.countTokens();
											for (int i = 0; i < cont; i++) {
												String key = intVar.getPointValue(i);
												if(v.getValues().containsKey(key)){
													double value = (Double)v.getValue(key)+Double.parseDouble(stk.nextToken());
													v.setValue(key, value);
												} else{
													double value = Double.parseDouble(stk.nextToken());
													v.setValue(key, value);
												}
											}
										} // End of <NodalGeneralizedStrains>
										
										// Read <NodalGeneralizedStresses>
										if (!(elmNode == null) && (elmNode.getLocalName().trim().equals("NodalGeneralizedStresses"))) {
											text = elmNode.getText().trim();
											StringTokenizer stk = new StringTokenizer(text, " ");
											int cont = stk.countTokens();
											for (int i = 0; i < cont; i++) {
												String key = intDualVar.getPointValue(i);
												if(v.getValues().containsKey(key)){
													double value = (Double)v.getValue(key)+Double.parseDouble(stk.nextToken());
													v.setValue(key, value);
												} else{
													double value = Double.parseDouble(stk.nextToken());
													v.setValue(key, value);
												}
												
											}
										} // End of <NodalGeneralizedStresses>
									}
								} // End of <ElmNode>	
								
								
								// Read <Liberations>
								if (!(elmNodeVal == null) && (elmNodeVal.getLocalName().trim().equals("Liberations"))) {
									text = elmNodeVal.getText().trim();
									StringTokenizer stk = new StringTokenizer(text, " ");
									BooleanPointValues bpv = new BooleanPointValues();
									int cont = stk.countTokens();
									for (int i = 0; i < cont; i++) {
										bpv.addPointValue(Boolean.parseBoolean(stk.nextToken()));
									}
									solid.setValue("Liberations"+"-"+label, bpv);
								} // End of <Liberations>

								// Read <ElmPreDisplacements>
								if (!(elmNodeVal == null) && (elmNodeVal.getLocalName().trim().equals("ElmPreDisplacements"))) {
									text = elmNodeVal.getText().trim();
									StringTokenizer stk = new StringTokenizer(text, " ");
									DoublePointValues dpv = new DoublePointValues();
									int cont = stk.countTokens();
									for (int i = 0; i < cont; i++) {
										dpv.addPointValue(Double.parseDouble(stk.nextToken()));
									}
									solid.setValue("ElmPreDisplacements"+"-"+label, dpv);
								} // End of <ElmPreDisplacements>

							}
						} // end of Read "<ElementNodeValues>"
						
						
						//
						//
						//
						// Inserir aqui a leitura das tensões e deformações nos nós e nos pontos de gauss
						//
						//
						//
						//
						
						
						
						
						
						
						
						
						
					} // end of each Element
					solidsList.add(solid);
					
				} // end of while (ElementListIter.hasNext())
				this.heModel.setSolidList(solidsList);
				
				for (int i = 0; i < vertices.size(); i++) {
					Vertex v = vertices.get(i);
					double cont = v.getFacesID().size();
					for(int j=0;j<intVar.getSize();j++){
						String key = intVar.getPointValue(j);
						double value = ((Double)v.getValue(key))/cont;
						v.getValues().put(new String(key),new Double(value));
						
						key = intDualVar.getPointValue(j);
						value = ((Double)v.getValue(key))/cont;
						v.getValues().put(new String(key),new Double(value));
					}
				}

			} // end of ElementListElement
		} catch (Exception e) {
			System.out.println("Error fill Elements list.");
		}

	}

//	/**
//	 * This method fill the loadings.
//	 * @param fileName the with data.
//	 * @throws Exception The exception.
//	 */
//	@SuppressWarnings("unchecked")
//	public void fillLoadingsFromFile(String fileName) throws Exception {
//		// All the classes which will be instantiated are declared here
//		Node node;
//
//		Element elm;
//
//		Loading load;
//
//		LoadCombination loadComb;
//
//		ScalarFunction scalarFunction;
//
//		LoadCase loadCas;
//
//		PointLoad ptLoad;
//
//		ElementLoad elmLoad;
//
//		// ***********************************************************************************************************
//		// do a xml schema validation with sax.
//		// see: http://www.herongyang.com/xml/xsd_validation.html
//		// or see:
//		// http://www.oracle.com/technology/pub/articles/vohra_xmlschema.html
//		// ***********************************************************************************************************
//		try {
//			// getting the root element: "Insane"
//			OMElement root = readXmlFile(fileName);
//			PersistenceHalfEdgeAsXML.fileName = fileName;
//
//			// ns= main namespace: needed when finding getFirstChildWithName;
//			String ns = root.getNamespace().getNamespaceURI();
//			String text;
//
//			OMElement xmlElement;
//
//			// ***TAGS FOR LOADING DATA INPUT***
//			// Read "<LoadingList ...>"
//			OMElement loadingListElement = root.getFirstChildWithName(new QName(ns, "LoadingList"));
//			if (!(loadingListElement == null)) {
//				Iterator loadingListIter = loadingListElement.getChildElements();
//				while (loadingListIter.hasNext()) {
//					OMElement loadingNode = (OMElement) loadingListIter.next();
//					// read each Loading
//					if (!(loadingNode == null) && (loadingNode.getLocalName().trim().equals("Loading"))) {
//						load = new Loading();
//						load.setLabel(loadingNode.getAttributeValue(new QName(null, "label")).trim());
//						// read all Loads
//						Iterator loadIter = loadingNode.getChildElements();
//						while (loadIter.hasNext()) {
//							// Read each "<NodeLoad ...>"
//							xmlElement = (OMElement) loadIter.next();
//							if (!(xmlElement == null) && (xmlElement.getLocalName().trim().equals("NodeLoad"))) {
//								text = xmlElement.getText().trim();
//								node = model.getNode(xmlElement.getAttributeValue(new QName(null, "node")).trim());
//								StringTokenizer stk = new StringTokenizer(text, " ");
//								DoublePointValues dpv = new DoublePointValues();
//								int cont = stk.countTokens();
//								for (int i = 0; i < cont; i++) {
//									dpv.addPointValue(Double.parseDouble(stk.nextToken()));
//								}
//								load.setNodalValues(node, dpv);
//							} // end of Read each "<NodeLoad ...>"
//
//							// Read <InitialEquivalentNodalLoad>
//							if (!(xmlElement == null) && (xmlElement.getLocalName().trim().equals("InitialEquivalentNodalLoad"))) {
//								Element elmElm = model.getElement(xmlElement.getAttributeValue(new QName(null, "elm")).trim());
//								InitialEquivalentNodalLoad iniEqLoad = new InitialEquivalentNodalLoad();
//								iniEqLoad.setElement(elmElm);
//								iniEqLoad.setNodeLabel(xmlElement.getAttributeValue(new QName(null, "node")).trim());
//								text = xmlElement.getText().trim();
//								StringTokenizer stk = new StringTokenizer(text, " ");
//								DoublePointValues dpv = new DoublePointValues();
//								int cont = stk.countTokens();
//								for (int i = 0; i < cont; i++) {
//									dpv.addPointValue(Double.parseDouble(stk.nextToken()));
//								}
//								iniEqLoad.setLoad(dpv);
//								load.addInitialEquivalentNodalLoad(iniEqLoad);
//							} // End of <InitialEquivalentNodalLoad>
//
//							// Read each "<PointLoad ...>"
//							if (!(xmlElement == null) && (xmlElement.getLocalName().trim().equals("PointLoad"))) {
//								text = xmlElement.getText().trim();
//								elm = model.getElement(xmlElement.getAttributeValue(new QName(null, "elm")).trim());
//								ptLoad = new PointLoad();
//								OMElement coords = xmlElement.getFirstChildWithName(new QName(ns, "Point"));
//								if (!(coords == null)) {
//									text = coords.getText().trim();
//									StringTokenizer stk = new StringTokenizer(text, " ");
//									double x = Double.parseDouble(stk.nextToken());
//									double y = Double.parseDouble(stk.nextToken());
//									double z = Double.parseDouble(stk.nextToken());
//									ptLoad.setCoord(new IPoint3d(x, y, z));
//								}
//								OMElement loadValue = xmlElement.getFirstChildWithName(new QName(ns, "Load"));
//								if (!(loadValue == null)) {
//									text = loadValue.getText().trim();
//									StringTokenizer stk = new StringTokenizer(text, " ");
//									DoublePointValues dpv = new DoublePointValues();
//									int cont = stk.countTokens();
//									for (int i = 0; i < cont; i++) {
//										dpv.addPointValue(Double.parseDouble(stk.nextToken()));
//									}
//									ptLoad.setLoad(dpv);
//								}
//								load.addPointLoad(elm, ptLoad);
//							} // end of Read each "<PointLoad ...>"
//
//							// Read each "<LineLoad ...>"
//							if (!(xmlElement == null) && (xmlElement.getLocalName().trim().equals("LineLoad"))) {
//								text = xmlElement.getText().trim();
//								elm = model.getElement(xmlElement.getAttributeValue(new QName(null, "elm")).trim());
//								elmLoad = new ElementLineLoad();
//								Iterator elmLoadIter = xmlElement.getChildElements();
//								while (elmLoadIter.hasNext()) {
//									OMElement xmlElement2 = (OMElement) elmLoadIter.next();
//									if (!(xmlElement2 == null) && (xmlElement2.getLocalName().trim().equals("PointLoad"))) {
//										text = xmlElement2.getText().trim();
//										ptLoad = new PointLoad();
//										OMElement coords = xmlElement2.getFirstChildWithName(new QName(ns, "Point"));
//										if (!(coords == null)) {
//											text = coords.getText().trim();
//											StringTokenizer stk = new StringTokenizer(text, " ");
//											double x = Double.parseDouble(stk.nextToken());
//											double y = Double.parseDouble(stk.nextToken());
//											double z = Double.parseDouble(stk.nextToken());
//											ptLoad.setCoord(new IPoint3d(x, y, z));
//										}
//										OMElement loadValue = xmlElement2.getFirstChildWithName(new QName(ns, "Load"));
//										if (!(loadValue == null)) {
//											text = loadValue.getText().trim();
//											StringTokenizer stk = new StringTokenizer(text, " ");
//											DoublePointValues dpv = new DoublePointValues();
//											int cont = stk.countTokens();
//											for (int i = 0; i < cont; i++) {
//												dpv.addPointValue(Double.parseDouble(stk.nextToken()));
//											}
//											ptLoad.setLoad(dpv);
//										}
//										elmLoad.add(ptLoad);
//									}
//								}
//								elmLoad.initShape();
//								load.addLineLoad(elm, elmLoad);
//							} // end of Read each "<LineLoad ...>"
//
//							// Read each "<AreaLoad ...>"
//							if (!(xmlElement == null) && (xmlElement.getLocalName().trim().equals("AreaLoad"))) {
//								text = xmlElement.getText().trim();
//								elm = model.getElement(xmlElement.getAttributeValue(new QName(null, "elm")).trim());
//								elmLoad = new ElementAreaLoad();
//								Iterator elmLoadIter = xmlElement.getChildElements();
//								while (elmLoadIter.hasNext()) {
//									OMElement xmlElement2 = (OMElement) elmLoadIter.next();
//									if (!(xmlElement2 == null) && (xmlElement2.getLocalName().trim().equals("PointLoad"))) {
//										text = xmlElement2.getText().trim();
//										ptLoad = new PointLoad();
//										OMElement coords = xmlElement2.getFirstChildWithName(new QName(ns, "Point"));
//										if (!(coords == null)) {
//											text = coords.getText().trim();
//											StringTokenizer stk = new StringTokenizer(text, " ");
//											double x = Double.parseDouble(stk.nextToken());
//											double y = Double.parseDouble(stk.nextToken());
//											double z = Double.parseDouble(stk.nextToken());
//											ptLoad.setCoord(new IPoint3d(x, y, z));
//										}
//										OMElement loadValue = xmlElement2.getFirstChildWithName(new QName(ns, "Load"));
//										if (!(loadValue == null)) {
//											text = loadValue.getText().trim();
//											StringTokenizer stk = new StringTokenizer(text, " ");
//											DoublePointValues dpv = new DoublePointValues();
//											int cont = stk.countTokens();
//											for (int i = 0; i < cont; i++) {
//												dpv.addPointValue(Double.parseDouble(stk.nextToken()));
//											}
//											ptLoad.setLoad(dpv);
//										}
//										elmLoad.add(ptLoad);
//									}
//								}
//								elmLoad.initShape();
//								load.addAreaLoad(elm, elmLoad);
//							} // end of Read each "<AreaLoad ...>"
//
//							// Read each "<VolumeLoad ...>"
//							if (!(xmlElement == null) && (xmlElement.getLocalName().trim().equals("VolumeLoad"))) {
//								text = xmlElement.getText().trim();
//								elm = model.getElement(xmlElement.getAttributeValue(new QName(null, "elm")).trim());
//								elmLoad = new ElementVolumeLoad();
//								Iterator elmLoadIter = xmlElement.getChildElements();
//								while (elmLoadIter.hasNext()) {
//									OMElement xmlElement2 = (OMElement) elmLoadIter.next();
//									if (!(xmlElement2 == null) && (xmlElement2.getLocalName().trim().equals("PointLoad"))) {
//										text = xmlElement2.getText().trim();
//										ptLoad = new PointLoad();
//										OMElement coords = xmlElement2.getFirstChildWithName(new QName(ns, "Point"));
//										if (!(coords == null)) {
//											text = coords.getText().trim();
//											StringTokenizer stk = new StringTokenizer(text, " ");
//											double x = Double.parseDouble(stk.nextToken());
//											double y = Double.parseDouble(stk.nextToken());
//											double z = Double.parseDouble(stk.nextToken());
//											ptLoad.setCoord(new IPoint3d(x, y, z));
//										}
//										OMElement loadValue = xmlElement2.getFirstChildWithName(new QName(ns, "Load"));
//										if (!(loadValue == null)) {
//											text = loadValue.getText().trim();
//											StringTokenizer stk = new StringTokenizer(text, " ");
//											DoublePointValues dpv = new DoublePointValues();
//											int cont = stk.countTokens();
//											for (int i = 0; i < cont; i++) {
//												dpv.addPointValue(Double.parseDouble(stk.nextToken()));
//											}
//											ptLoad.setLoad(dpv);
//										}
//										elmLoad.add(ptLoad);
//									}
//								}
//								elmLoad.initShape();
//								load.addVolumeLoad(elm, elmLoad);
//							} // end of Read each "<AreaLoad ...>"
//
//							// Read each "<ThermalLoad ...>"
//							if (!(xmlElement == null) && (xmlElement.getLocalName().trim().equals("ThermalLoad"))) {
//								text = xmlElement.getText().trim();
//								elm = model.getElement(xmlElement.getAttributeValue(new QName(null, "elm")).trim());
//								StringTokenizer stk = new StringTokenizer(text, " ");
//								DoublePointValues dpv = new DoublePointValues();
//								int cont = stk.countTokens();
//								for (int i = 0; i < cont; i++) {
//									dpv.addPointValue(Double.parseDouble(stk.nextToken()));
//								}
//								load.setElmThermalLoad(elm, dpv);
//							} // end of Read each "<ThermalLoad ...>"
//
//						} // end of while (loadIter.hasNext())
//						model.add(load);
//					} // end of each Loading
//				} // end of while (LoadingListIter.hasNext())
//			} // end of LoadingListElement
//
//			// ***TAGS FOR LOADCOMBINATIONS DATA INPUT***
//
//			// Read "<ScalarFunctions ...>"
//			OMElement scalarFunctionsElement = root.getFirstChildWithName(new QName(ns, "ScalarFunctions"));
//			if (!(scalarFunctionsElement == null)) {
//				Iterator scalarFunctionsIter = scalarFunctionsElement.getChildElements();
//				while (scalarFunctionsIter.hasNext()) {
//					OMElement scalarFunctionNode = (OMElement) scalarFunctionsIter.next();
//					// read each ScalarFunction
//					if (!(scalarFunctionNode == null) && (scalarFunctionNode.getLocalName().trim().equals("ScalarFunction"))) {
//						text = scalarFunctionNode.getAttributeValue(new QName(null, "type")).trim();
//						String label = scalarFunctionNode.getAttributeValue(new QName(null, "label")).trim();
//						scalarFunction = null;
//						if (text.equals("ConstantFunction")) {
//							if (model.getScalarFunction(label) == null) {
//								scalarFunction = new ConstantFunction();
//							}
//						} else if (text.equals("RampFunction")) {
//							if (model.getScalarFunction(label) == null) {
//								scalarFunction = new RampFunction();
//							}
//						} else if (text.equals("HarmonicFunction")) {
//							if (model.getScalarFunction(label) == null) {
//								scalarFunction = new HarmonicFunction();
//							}
//						} else {
//							throw new Exception("Invalid ScalarFunction Element");
//						}
//						scalarFunction.setLabel(label);
//
//						// Read "<Amplitude>"
//						xmlElement = scalarFunctionNode.getFirstChildWithName(new QName(ns, "Amplitude"));
//						if (!(xmlElement == null)) {
//							scalarFunction.setAmplitude(Double.parseDouble(xmlElement.getText().trim()));
//						} // end of Read "<Amplitude>"
//
//						// Read "<PhaseAngle>"
//						xmlElement = scalarFunctionNode.getFirstChildWithName(new QName(ns, "PhaseAngle"));
//						if (!(xmlElement == null)) {
//							scalarFunction.setPhaseAngle(Double.parseDouble(xmlElement.getText().trim()));
//						} // end of Read "<PhaseAngle>"
//
//						// Read "<Period>"
//						xmlElement = scalarFunctionNode.getFirstChildWithName(new QName(ns, "Period"));
//						if (!(xmlElement == null)) {
//							scalarFunction.setPeriod(Double.parseDouble(xmlElement.getText().trim()));
//						} // end of Read "<Period>"
//
//						// Read "<Frequency>"
//						xmlElement = scalarFunctionNode.getFirstChildWithName(new QName(ns, "Frequency"));
//						if (!(xmlElement == null)) {
//							((HarmonicFunction) scalarFunction).setFrequency(Double.parseDouble(xmlElement.getText().trim()));
//						} // end of Read "<Frequency>"
//
//						// Read "<EndAmplitude>"
//						xmlElement = scalarFunctionNode.getFirstChildWithName(new QName(ns, "EndAmplitude"));
//						if (!(xmlElement == null)) {
//							((RampFunction) scalarFunction).setEndAmplitude(Double.parseDouble(xmlElement.getText().trim()));
//						} // end of Read "<EndAmplitude>"
//
//						// Read "<Duration>"
//						xmlElement = scalarFunctionNode.getFirstChildWithName(new QName(ns, "Duration"));
//						if (!(xmlElement == null)) {
//							((RampFunction) scalarFunction).setDuration(Double.parseDouble(xmlElement.getText().trim()));
//						} // end of Read "<Duration>"
//
//						// Read "<FunctionStart>"
//						xmlElement = scalarFunctionNode.getFirstChildWithName(new QName(ns, "FunctionStart"));
//						if (!(xmlElement == null)) {
//							scalarFunction.setStart(Double.parseDouble(xmlElement.getText().trim()));
//						} // end of Read "<FunctionStart>"
//
//						// Read "<FunctionEnd>"
//						xmlElement = scalarFunctionNode.getFirstChildWithName(new QName(ns, "FunctionEnd"));
//						if (!(xmlElement == null)) {
//							scalarFunction.setEnd(Double.parseDouble(xmlElement.getText().trim()));
//						} // end of Read "<FunctionEnd>"
//
//						model.add(scalarFunction);
//					} // end of read each ScalarFunction
//				} // end of while (scalarFunctionsIter.hasNext())
//			} // end of scalarFunctionsElement
//
//			// Read "<LoadCombinations ...>"
//			OMElement loadCombinationsElement = root.getFirstChildWithName(new QName(ns, "LoadCombinations"));
//			if (!(loadCombinationsElement == null)) {
//				Iterator loadCombinationIter = loadCombinationsElement.getChildElements();
//				while (loadCombinationIter.hasNext()) {
//					OMElement loadCombinationNode = (OMElement) loadCombinationIter.next();
//					// read each LoadCombination
//					if (!(loadCombinationNode == null) && (loadCombinationNode.getLocalName().trim().equals("LoadCombination"))) {
//						loadCas = null;
//						loadComb = new LoadCombination();
//						loadComb.setLabel(loadCombinationNode.getAttributeValue(new QName(null, "label")).trim());
//						// read all LoadCases
//						Iterator loadCaseIter = loadCombinationNode.getChildElements();
//						while (loadCaseIter.hasNext()) {
//							// Read each "<LoadCase ...>"
//							xmlElement = (OMElement) loadCaseIter.next();
//							if (!(xmlElement == null) && (xmlElement.getLocalName().trim().equals("LoadCase"))) {
//								text = xmlElement.getText().trim();
//								loadCas = new LoadCase();
//								loadCas.setLabel(xmlElement.getAttributeValue(new QName(null, "loading")).trim());
//								loadCas.setIsIncremental(Boolean.parseBoolean(xmlElement.getAttributeValue(new QName(null, "inc")).trim()));
//								loadCas.setScalarFunction(model.getScalarFunction(xmlElement.getAttributeValue(new QName(null, "scalarFunction")).trim()));
//								loadComb.add(loadCas);
//							} // end of Read each "<LoadCase ...>"
//						} // end of while (LoadCaseIter.hasNext()) {
//						model.add(loadComb);
//					} // end of each LoadCombination
//				} // end of while (LoadCombinationIter.hasNext()) {
//			} // end of LoadCombinationsElement
//		} catch (Exception e) {
//			System.out.println("Error fill loadings.");
//		}
//	}
	
//	/**
//	 * This method fill the Geometry Description to XFEM Model.
//	 * @param fileName the with data.
//	 * @throws Exception The exception.
//	 */
//	public void fillGeometryDescriptionFromFile(String fileName) throws Exception {
//		// All the classes which will be instantiated are declared here
//		GeometryDescription geoDescription;
//
//		// ***********************************************************************************************************
//		// do a xml schema validation with sax.
//		// see: http://www.herongyang.com/xml/xsd_validation.html
//		// or see:
//		// http://www.oracle.com/technology/pub/articles/vohra_xmlschema.html
//		// ***********************************************************************************************************
//		try {
//			// getting the root element: "Insane"
//			OMElement root = readXmlFile(fileName);
//			PersistenceHalfEdgeAsXML.fileName = fileName;
//
//			// ns= main namespace: needed when finding getFirstChildWithName;
//			String ns = root.getNamespace().getNamespaceURI();
//			String text;
//
//			// ***TAGS FOR MODEL DATA INPUT***
//
//			// Read "<Model ...>"
//			OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));
//
//			// Read "<GeometryDescription ...>"
//			OMElement xmlElement = modelElement.getFirstChildWithName(new QName(ns, "GeometryDescription"));
//			if (!(xmlElement == null)) {
//				geoDescription = null;
//				text = xmlElement.getText().trim();
//				if (text.equals("StandardDescription")) {
//					geoDescription = new StandardDescription();;
//				} else if (text.equals("LevelSetDescription")) {
//					geoDescription = new LevelSetDescription();
//				} else {
//					throw new Exception("Invalid GeometryDescription");
//				}
//				((XFemModel)model).setGeoDescription(geoDescription);
//			} // end of if (!(xmlElement==null))
//
//		} catch (Exception e) {
//			System.out.println("Error fill GeometryDescription!");
//			System.out.println(e.getLocalizedMessage());
//			throw new Exception("Error at the xml file.\n" + e.getLocalizedMessage());
//		}
//	}
//	
//	/**
//	 * This method fill the Geometry Entity List to XFEM Model.
//	 * @param fileName the with data.
//	 * @throws Exception The exception.
//	 */
//	@SuppressWarnings("unchecked")
//	public void fillGeometryEntityListFromFile(String fileName) throws Exception {
//		// All the classes which will be instantiated are declared here
//		PiecewiseLinear geoEntityLinear;
//		Vertex geoEntityVertex;
//
//		// ***********************************************************************************************************
//		// do a xml schema validation with sax.
//		// see: http://www.herongyang.com/xml/xsd_validation.html
//		// or see:
//		// http://www.oracle.com/technology/pub/articles/vohra_xmlschema.html
//		// ***********************************************************************************************************
//		try {
//			// getting the root element: "Insane"
//			OMElement root = readXmlFile(fileName);
//			PersistenceHalfEdgeAsXML.fileName = fileName;
//
//			// ns= main namespace: needed when finding getFirstChildWithName;
//			String ns = root.getNamespace().getNamespaceURI();
//			String text;
//
//			// ***TAGS FOR MODEL DATA INPUT***
//
//			// Read "<Model ...>"
//			OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));
//			OMElement xmlElement;
//
//			// Read "<GeometryEntityList ...>"
//			OMElement geoEntityList = modelElement.getFirstChildWithName(new QName(ns, "GeometryEntityList"));
//			if (!(geoEntityList == null)) {
//				Iterator geoEntityListIter = geoEntityList.getChildElements();
//				while(geoEntityListIter.hasNext()){
//					OMElement geoEntity = (OMElement) geoEntityListIter.next();
//					if (!(geoEntity == null) && (geoEntity.getLocalName().trim().equals("GeometryEntity"))){
//						Iterator geometryEntityListIter = geoEntity.getChildElements();
//						while(geometryEntityListIter.hasNext()){
//							OMElement geometryEntity = (OMElement) geometryEntityListIter.next();
//							if (!(geometryEntity == null) && (geometryEntity.getLocalName().trim().equals("Vertex"))){
//								if (geometryEntity.getAttributeValue(new QName(null, "class")).trim().equals("GeometryEntity.Vertex") || geometryEntity.getAttributeValue(new QName(null, "class")).trim().equals("Vertex")){
//									geoEntityVertex = new Vertex();
//									geoEntityVertex.setLabel(geometryEntity.getAttributeValue(new QName(null, "label")).trim());
//									xmlElement = geometryEntity.getFirstChildWithName(new QName(ns, "Coords"));
//									if (!(xmlElement == null)){
//										text = xmlElement.getText().trim();
//										StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
//										double x = Double.parseDouble(stk.nextToken());
//										double y = Double.parseDouble(stk.nextToken());
//										geoEntityVertex.setCoordinates(x,y);
//									}
//									((XFemModel)model).setGeoEntity(geoEntityVertex);
//								}
//							}
//						}
//
//						geometryEntityListIter = geoEntity.getChildElements();
//						while(geometryEntityListIter.hasNext()){
//							OMElement geometryEntity = (OMElement) geometryEntityListIter.next();
//							if (!(geometryEntity == null) && (geometryEntity.getLocalName().trim().equals("PiecewiseLinear"))){
//								if (geometryEntity.getAttributeValue(new QName(null, "class")).trim().equals("GeometryEntity.PiecewiseLinear") || geometryEntity.getAttributeValue(new QName(null, "class")).trim().equals("PiecewiseLinear")){
//									geoEntityLinear = new PiecewiseLinear();
//									geoEntityLinear.setLabel(geometryEntity.getAttributeValue(new QName(null, "label")).trim());
//									xmlElement = geometryEntity.getFirstChildWithName(new QName(ns, "Vertices"));
//									if (!(xmlElement == null)){
//										text = xmlElement.getText().trim();
//										StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
//										while (stk.hasMoreTokens()){
//											geoEntityLinear.setVertex((Vertex)((XFemModel)model).getGeoEntity(stk.nextToken()));
//										}
//									}
//									xmlElement = geometryEntity.getFirstChildWithName(new QName(ns, "GeoDescription"));
//									if (!(xmlElement == null)){
//										text = xmlElement.getText().trim();
//										if(text.equals(((XFemModel)model).getGeoDescriptionName())){
//											geoEntityLinear.setMyGeoDescription(((XFemModel)model).getGeoDescription());
//										}
//									}
//									((XFemModel)model).setGeoEntity(geoEntityLinear);
//								}
//							}
//						}
//					}
//				}
//			} // end of if (!(geoEntityList == null))
//
//		} catch (Exception e) {
//			System.out.println("Error fill GeometryEntityList!");
//			System.out.println(e.getLocalizedMessage());
//			throw new Exception("Error at the xml file.\n" + e.getLocalizedMessage());
//		}
//	}
//	
//	/**
//	 * This method fill the Enrichment Function List to XFEM Model.
//	 * @param fileName the with data.
//	 * @throws Exception The exception.
//	 */
//	@SuppressWarnings("unchecked")
//	public void fillEnrichmentFunctionListFromFile(String fileName) throws Exception {
//		// All the classes which will be instantiated are declared here
//		EnrichmentFunction enrFunction;
//
//		// ***********************************************************************************************************
//		// do a xml schema validation with sax.
//		// see: http://www.herongyang.com/xml/xsd_validation.html
//		// or see:
//		// http://www.oracle.com/technology/pub/articles/vohra_xmlschema.html
//		// ***********************************************************************************************************
//		try {
//			// getting the root element: "Insane"
//			OMElement root = readXmlFile(fileName);
//			PersistenceHalfEdgeAsXML.fileName = fileName;
//
//			// ns= main namespace: needed when finding getFirstChildWithName;
//			String ns = root.getNamespace().getNamespaceURI();
//			String text;
//
//			// ***TAGS FOR MODEL DATA INPUT***
//
//			// Read "<Model ...>"
//			OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));
//			OMElement xmlElement;
//
//			// Read "<EnrichmentFunction ...>"
//			OMElement enrichFunctionList = modelElement.getFirstChildWithName(new QName(ns, "EnrichmentFunctionList"));
//			if (!(enrichFunctionList == null)) {
//				Iterator enrichFunctionListIter = enrichFunctionList.getChildElements();
//				while(enrichFunctionListIter.hasNext()){
//					OMElement enrichFunction = (OMElement) enrichFunctionListIter.next();
//					if (!(enrichFunction == null) && (enrichFunction.getLocalName().trim().equals("EnrichmentFunction"))){
//						enrFunction = null;
//						if (enrichFunction.getAttributeValue(new QName(null, "class")).trim().equals("EnrichmentFunction.DiscontinuousFunction") || enrichFunction.getAttributeValue(new QName(null, "class")).trim().equals("DiscontinuousFunction")){
//							enrFunction = new DiscontinuousFunction();
//							((EnrichmentFunction)enrFunction).setLabel(enrichFunction.getAttributeValue(new QName(null, "label")).trim());
//							xmlElement = enrichFunction.getFirstChildWithName(new QName(ns, "EnrichedDofLabels"));
//							if (!(xmlElement == null)){
//								PointValues spv = new StringPointValues();
//								text = xmlElement.getText().trim();
//								StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
//								while (stk.hasMoreTokens()){
//									String s = stk.nextToken();
//									spv.addPointValue(s);
//								}
//								enrFunction.setEnrichedDofLabels(spv);
//							}
//						}	
//						((XFemModel)model).setEnrichmentFunction(enrFunction);
//					}
//				}
//			} // end of if (!(enrichFunctionList == null))
//
//		} catch (Exception e) {
//			System.out.println("Error fill EnrichmentFunctionList!");
//			System.out.println(e.getLocalizedMessage());
//			throw new Exception("Error at the xml file.\n" + e.getLocalizedMessage());
//		}
//	}
//	
//	/**
//	 * This method fill the Enrichment Item List to XFEM Model.
//	 * @param fileName the with data.
//	 * @throws Exception The exception.
//	 */
//	@SuppressWarnings("unchecked")
//	public void fillEnrichmentItemListFromFile(String fileName) throws Exception {
//		// All the classes which will be instantiated are declared here
//		EnrichmentItem enrItem;
//		ConstitutiveModel nonLinearConstModel;
//
//		// ***********************************************************************************************************
//		// do a xml schema validation with sax.
//		// see: http://www.herongyang.com/xml/xsd_validation.html
//		// or see:
//		// http://www.oracle.com/technology/pub/articles/vohra_xmlschema.html
//		// ***********************************************************************************************************
//		try {
//			// getting the root element: "Insane"
//			OMElement root = readXmlFile(fileName);
//			PersistenceHalfEdgeAsXML.fileName = fileName;
//
//			// ns= main namespace: needed when finding getFirstChildWithName;
//			String ns = root.getNamespace().getNamespaceURI();
//			String text;
//
//			// ***TAGS FOR MODEL DATA INPUT***
//
//			// Read "<Model ...>"
//			OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));
//			OMElement xmlElement;
//
//			// Read "<EnrichmentFunction ...>"
//			OMElement enrichItemList = modelElement.getFirstChildWithName(new QName(ns, "EnrichmentItemList"));
//			if (!(enrichItemList == null)) {
//				Iterator enrichItemListIter = enrichItemList.getChildElements();
//				while(enrichItemListIter.hasNext()){
//					OMElement enrichItem = (OMElement) enrichItemListIter.next();
//					if (!(enrichItem == null) && (enrichItem.getLocalName().trim().equals("EnrichmentItem"))){
//						enrItem = null;
//						Iterator enrichmentItemIter = enrichItem.getChildElements();
//						while(enrichmentItemIter.hasNext()){
//							OMElement enrichmentItem = (OMElement) enrichmentItemIter.next();
//							if (enrichmentItem.getAttributeValue(new QName(null, "class")).trim().equals("EnrichmentItem.CrackTip") || enrichmentItem.getAttributeValue(new QName(null, "class")).trim().equals("CrackTip")){
//								enrItem = new CrackTip();
//								((EnrichmentItem)enrItem).setLabel(enrichmentItem.getAttributeValue(new QName(null, "label")).trim());
//								xmlElement = enrichmentItem.getFirstChildWithName(new QName(ns, "GEVertex"));
//								if (!(xmlElement == null)){
//									text = xmlElement.getText().trim();
//									((EnrichmentItem)enrItem).setMyGeometry(((XFemModel)model).getGeoEntity(text));
//								}
//								xmlElement = enrichmentItem.getFirstChildWithName(new QName(ns, "CTEnrichFns"));
//								if (!(xmlElement == null)){
//									text = xmlElement.getText().trim();
//									StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
//									while (stk.hasMoreTokens()){
//										((EnrichmentItem)enrItem).setMyEnrichFn(((XFemModel)model).getEnrichmentFunctionLabel(stk.nextToken()));
//									}
//								}
//							}
//							else if (enrichmentItem.getAttributeValue(new QName(null, "class")).trim().equals("EnrichmentItem.CrackInterior") || enrichmentItem.getAttributeValue(new QName(null, "class")).trim().equals("CrackInterior")){
//								enrItem = new CrackInterior();
//								((EnrichmentItem)enrItem).setLabel(enrichmentItem.getAttributeValue(new QName(null, "label")).trim());
//								xmlElement = enrichmentItem.getFirstChildWithName(new QName(ns, "GELinear"));
//								if (!(xmlElement == null)){
//									text = xmlElement.getText().trim();
//									((EnrichmentItem)enrItem).setMyGeometry(((XFemModel)model).getGeoEntity(text));
//								}
//								xmlElement = enrichmentItem.getFirstChildWithName(new QName(ns, "Tips"));
//								if (!(xmlElement == null)){
//									text = xmlElement.getText().trim();
//									StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
//									while (stk.hasMoreTokens()){
//										((CrackInterior)enrItem).setMyTips((CrackTip)((XFemModel)model).getEnrichmentItem(stk.nextToken()));
//									}
//								}
//								xmlElement = enrichmentItem.getFirstChildWithName(new QName(ns, "InteractedElm"));
//								if (!(xmlElement == null)){
//									text = xmlElement.getText().trim();
//									((CrackInterior)enrItem).setInteractedElements((XFEMElement)((XFemModel)model).getElement(text));
//								}
//								xmlElement = enrichmentItem.getFirstChildWithName(new QName(ns, "CIEnrichFns"));
//								if (!(xmlElement == null)){
//									text = xmlElement.getText().trim();
//									StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
//									while (stk.hasMoreTokens()){
//										((EnrichmentItem)enrItem).setMyEnrichFn(((XFemModel)model).getEnrichmentFunctionLabel(stk.nextToken()));
//									}
//								}
//								xmlElement = enrichmentItem.getFirstChildWithName(new QName(ns, "ConstModel"));
//								if (!(xmlElement == null)){
//									if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("CrackingConstModel.CohesiveCrackConstModel") || xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("CohesiveCrackConstModel")){
//										nonLinearConstModel = new CohesiveCrackConstModel();
//										((CrackInterior)enrItem).setMyConstitutiveModel(nonLinearConstModel);
//									}
//								}
//							}
//							((XFemModel)model).setEnrichmentItem(enrItem);
//						}	
//					}
//				}
//			} // end of if (!(enrichItemList == null))
//
//		} catch (Exception e) {
//			System.out.println("Error fill EnrichmentItemList!");
//			System.out.println(e.getLocalizedMessage());
//			throw new Exception("Error at the xml file.\n" + e.getLocalizedMessage());
//		}
//	}
//	
//	/**
//	 * This method fill the Crack Growth Direction Law to XFEM Model.
//	 * @param fileName the with data.
//	 * @throws Exception The exception.
//	 */
//	public void fillCrackGrowthDirectionLawFromFile(String fileName) throws Exception {
//		// All the classes which will be instantiated are declared here
//		CrackGrowthDirectionLaw dirLaw;
//
//		// ***********************************************************************************************************
//		// do a xml schema validation with sax.
//		// see: http://www.herongyang.com/xml/xsd_validation.html
//		// or see:
//		// http://www.oracle.com/technology/pub/articles/vohra_xmlschema.html
//		// ***********************************************************************************************************
//		try {
//			// getting the root element: "Insane"
//			OMElement root = readXmlFile(fileName);
//			PersistenceHalfEdgeAsXML.fileName = fileName;
//
//			// ns= main namespace: needed when finding getFirstChildWithName;
//			String ns = root.getNamespace().getNamespaceURI();
//			String text;
//
//			// ***TAGS FOR MODEL DATA INPUT***
//
//			// Read "<Model ...>"
//			OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));
//
//			// Read "<CrackGrowthDirectionLaw ...>"
//			OMElement crackGrowthDirLaw = modelElement.getFirstChildWithName(new QName(ns, "CrackGrowthDirectionLaw"));
//			if (!(crackGrowthDirLaw == null)) {
//				dirLaw = null;
//				if (crackGrowthDirLaw.getAttributeValue(new QName(null, "class")).trim().equals("CrackGrowthDirectionLaw.NonLocalPrincipalStressDirection.GaussFunctionDirection") || crackGrowthDirLaw.getAttributeValue(new QName(null, "class")).trim().equals("GaussFunctionDirection")){
//					dirLaw = new GaussFunctionDirection();
//				}
//				else if (crackGrowthDirLaw.getAttributeValue(new QName(null, "class")).trim().equals("CrackGrowthDirectionLaw.NonLocalPrincipalStressDirection.BellShapedFunctionDirection") || crackGrowthDirLaw.getAttributeValue(new QName(null, "class")).trim().equals("BellShapedFunctionDirection")){
//					dirLaw = new BellShapedFunctionDirection();
//				}
//				else {
//					throw new Exception("Invalid CrackGrowthDirectionLaw");
//				}
//				OMElement xmlElement = crackGrowthDirLaw.getFirstChildWithName(new QName(ns, "DeclineWeightedFunc"));
//				if (!(xmlElement == null)){
//					text = xmlElement.getText().trim();
//					if((dirLaw instanceof GaussFunctionDirection) || (dirLaw instanceof BellShapedFunctionDirection)){
//						((NonLocalPrincipalStressDirection)dirLaw).setDeclineL(Double.parseDouble(text));
//					}
//				}
//				((XFemModel)model).setDirectionLaw(dirLaw);
//			} // end of if (!(crackGrowthDirLaw == null))
//
//		} catch (Exception e) {
//			System.out.println("Error fill CrackGrowthDirectionLaw!");
//			System.out.println(e.getLocalizedMessage());
//			throw new Exception("Error at the xml file.\n" + e.getLocalizedMessage());
//		}
//	}
//	
//	/**
//	 * This method fill the Crack Growth Increment Law to XFEM Model.
//	 * @param fileName the with data.
//	 * @throws Exception The exception.
//	 */
//	public void fillCrackGrowthIncrementLawFromFile(String fileName) throws Exception {
//		// All the classes which will be instantiated are declared here
//		CrackGrowthIncrementLaw incLaw;
//
//		// ***********************************************************************************************************
//		// do a xml schema validation with sax.
//		// see: http://www.herongyang.com/xml/xsd_validation.html
//		// or see:
//		// http://www.oracle.com/technology/pub/articles/vohra_xmlschema.html
//		// ***********************************************************************************************************
//		try {
//			// getting the root element: "Insane"
//			OMElement root = readXmlFile(fileName);
//			PersistenceHalfEdgeAsXML.fileName = fileName;
//
//			// ns= main namespace: needed when finding getFirstChildWithName;
//			String ns = root.getNamespace().getNamespaceURI();
//			String text;
//
//			// ***TAGS FOR MODEL DATA INPUT***
//
//			// Read "<Model ...>"
//			OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));
//
//			// Read "<CrackGrowthIncrementLaw ...>"
//			OMElement crackGrowthIncLaw = modelElement.getFirstChildWithName(new QName(ns, "CrackGrowthIncrementLaw"));
//			if (!(crackGrowthIncLaw == null)) {
//				incLaw = null;
//				if (crackGrowthIncLaw.getAttributeValue(new QName(null, "class")).trim().equals("CrackGrowthIncrementLaw.BoundaryElementIncrement") || crackGrowthIncLaw.getAttributeValue(new QName(null, "class")).trim().equals("BoundaryElementIncrement")){
//					incLaw = new BoundaryElementIncrement();
//				}
//				else if (crackGrowthIncLaw.getAttributeValue(new QName(null, "class")).trim().equals("CrackGrowthIncrementLaw.FixedIncrement") || crackGrowthIncLaw.getAttributeValue(new QName(null, "class")).trim().equals("FixedIncrement")){
//					incLaw = new FixedIncrement();
//				}
//				else {
//					throw new Exception("Invalid CrackGrowthIncrementLaw");
//				}
//				OMElement xmlElement = crackGrowthIncLaw.getFirstChildWithName(new QName(ns, "Delta"));
//				if (!(xmlElement == null)){
//					text = xmlElement.getText().trim();
//					if(incLaw instanceof FixedIncrement){
//						((FixedIncrement)incLaw).setDelta(Double.parseDouble(text));
//					}
//				}
//				((XFemModel)model).setIncrementLaw(incLaw);
//			} // end of if (!(crackGrowthIncLaw == null))
//
//		} catch (Exception e) {
//			System.out.println("Error fill CrackGrowthIncrementLaw!");
//			System.out.println(e.getLocalizedMessage());
//			throw new Exception("Error at the xml file.\n" + e.getLocalizedMessage());
//		}
//	}
//	
//	/**
//	 * This method fill the Crack Propagation to XFEM Model.
//	 * @param fileName the with data.
//	 * @throws Exception The exception.
//	 */
//	public void fillCrackPropagationFromFile(String fileName) throws Exception {
//		// All the classes which will be instantiated are declared here
//		PhenomenaDetector crackPropagation;
//
//		// ***********************************************************************************************************
//		// do a xml schema validation with sax.
//		// see: http://www.herongyang.com/xml/xsd_validation.html
//		// or see:
//		// http://www.oracle.com/technology/pub/articles/vohra_xmlschema.html
//		// ***********************************************************************************************************
//		try {
//			// getting the root element: "Insane"
//			OMElement root = readXmlFile(fileName);
//			PersistenceHalfEdgeAsXML.fileName = fileName;
//
//			// ns= main namespace: needed when finding getFirstChildWithName;
//			String ns = root.getNamespace().getNamespaceURI();
//
//			// ***TAGS FOR MODEL DATA INPUT***
//
//			// Read "<Model ...>"
//			OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));
//
//			// Read "<CrackPropagation ...>"
//			OMElement crackPropag = modelElement.getFirstChildWithName(new QName(ns, "CrackPropagation"));
//			if (!(crackPropag == null)) {
//				crackPropagation = null;
//				if (crackPropag.getAttributeValue(new QName(null, "class")).trim().equals("PhenomenaDetector.CohesiveCrackPropagation") || crackPropag.getAttributeValue(new QName(null, "class")).trim().equals("CohesiveCrackPropagation")){
//					crackPropagation = new CohesiveCrackPropagation();
//					ListIterator<Material> matListIter = ((XFemModel)model).getMaterialsList().listIterator();
//					while(matListIter.hasNext()){
//						Material mat = matListIter.next();
//						if(mat.getMaterialValues().containsKey("TENSILE_STRENGTH")){
//							((CohesiveCrackPropagation)crackPropagation).setTensileStrength(((ConcreteCohesiveCrack)mat).getMaterialValues("TENSILE_STRENGTH"));
//						}
//					}
//				}
//				else {
//					throw new Exception("Invalid CrackPropagation");
//				}
//				((XFemModel)model).setCrackPropagation(crackPropagation);
//			} // end of if (!(crackPropag == null))
//
//		} catch (Exception e) {
//			System.out.println("Error fill CrackPropagation!");
//			System.out.println(e.getLocalizedMessage());
//			throw new Exception("Error at the xml file.\n" + e.getLocalizedMessage());
//		}
//	}
//	
//	/**
//	 * This method fill the NonLinear Constitutive Model to XFEM Model.
//	 * @param fileName the with data.
//	 * @throws Exception The exception.
//	 */
//	public void fillNonLinearConstitutiveModelFromFile(String fileName) throws Exception {
//		// All the classes which will be instantiated are declared here
//		ConstitutiveModel nonLinearConstModel;
//
//		// ***********************************************************************************************************
//		// do a xml schema validation with sax.
//		// see: http://www.herongyang.com/xml/xsd_validation.html
//		// or see:
//		// http://www.oracle.com/technology/pub/articles/vohra_xmlschema.html
//		// ***********************************************************************************************************
//		try {
//			// getting the root element: "Insane"
//			OMElement root = readXmlFile(fileName);
//			PersistenceHalfEdgeAsXML.fileName = fileName;
//
//			// ns= main namespace: needed when finding getFirstChildWithName;
//			String ns = root.getNamespace().getNamespaceURI();
//
//			// ***TAGS FOR MODEL DATA INPUT***
//
//			// Read "<Model ...>"
//			OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));
//
//			// Read "<NonLinearConstitutiveModel ...>"
//			OMElement nonLinearCModel = modelElement.getFirstChildWithName(new QName(ns, "NonLinearConstitutiveModel"));
//			if (!(nonLinearCModel == null)) {
//				nonLinearConstModel = null;
//				if (nonLinearCModel.getAttributeValue(new QName(null, "class")).trim().equals("CrackingConstModel.CohesiveCrackConstModel") || nonLinearCModel.getAttributeValue(new QName(null, "class")).trim().equals("CohesiveCrackConstModel")){
//					nonLinearConstModel = new CohesiveCrackConstModel();
//				}
//				else {
//					throw new Exception("Invalid NonLinearConstitutiveModel");
//				}
//				((XFemModel)model).setNonLinearConstitutiveModel(nonLinearConstModel);
//			} // end of if (!(nonLinearCModel == null))
//
//		} catch (Exception e) {
//			System.out.println("Error fill NonLinearConstitutiveModel!");
//			System.out.println(e.getLocalizedMessage());
//			throw new Exception("Error at the xml file.\n" + e.getLocalizedMessage());
//		}
//	}

	// ***********************************************************************************************************

	// END OF
	// FILLMODELFROMFILE**********************************************************

	// ***********************************************************************************************************

	/**
	 * Generates a XML file from the Insane Model Object. The AXIOM (Axis2 api)
	 * is used to handle the creation of the xml.
	 */
	public void fillFileFromModelOutputData() {
//		fillFileFromSolution();
//		fillFileFromModelTree();
//		fillFileFromProblemDriver();
//		fillFileFromGlobalAnalysisModel();
//		fillFileFromMaterial();
//		fillFileFromCrossSections();
//		fillFileFromNodesOutputData();
//		fillFileFromElementsOutputData();
//		fillFileFromLoadings();
	}
	
	/**
	 * Serializes the root OMElement into a XML file.
	 * @param resultFile The name of the output file.
	 */
	public void serializeTreeIntoXMLDocument(String resultFile) {
		try {
			// preparing to write the file
			OutputStream os = new FileOutputStream(resultFile);

			// setting output properties (indentation and so on...)
			XMLOutputFactory factory = new StaxUtilsXMLOutputFactory(XMLOutputFactory.newInstance());
			factory.setProperty(StaxUtilsXMLOutputFactory.INDENTING, Boolean.TRUE);
			XMLStreamWriter writer = factory.createXMLStreamWriter(os);

			
			// creating a factory
			OMFactory fac = OMAbstractFactory.getOMFactory();

			// creating a new documentelement
			OMDocument doc = fac.createOMDocument();

			// filling the document (xml header)
			doc.setXMLVersion("1.0");
			doc.setCharsetEncoding("UTF-8");
			doc.setOMDocumentElement(docOutput);

			// write the xml headers
			doc.serialize(os);
			os.write("\n".getBytes());
			// write the root element
			doc.getOMDocumentElement().serializeAndConsume(writer);

			// close the file
			os.flush();
			os.close();
		} catch (Exception e) {
			System.out.println("Problem serializing The Insane OMElement ");
			System.out.println(e.getLocalizedMessage());
			System.exit(1);
		}
	} // end of serializeTreeIntoXMLDocument

	/**
	 * This method is actioned by Observable class when any insane parameters
	 * changes. The "newdir" indicates the full path to the result file.
	 * @param o observable
	 * @param arg object
	 */
	public void update(Observable o, Object arg) {
		
	} // end of update

	/**
	 * Reads the root element from a xml file.
	 * @param filename The File Name that will be read
	 * @return The xml file root element - an Axiom OMElement object
	 * @throws Exception An Exception can be thrown
	 */
	public OMElement readXmlFile(String filename) throws Exception {
		// create the parser
		XMLStreamReader parser;
		try {
			// Validates The XML file
			String validationMsg = ValidateSAXStream.validateXml("file:///" + filename);
			if (validationMsg.startsWith("Not validated!")) {
				throw new Exception(validationMsg);
			}
			parser = XMLInputFactory.newInstance().createXMLStreamReader(new FileInputStream(filename));

			// create the builder
			StAXOMBuilder builder = new StAXOMBuilder(parser);
			// todo: discover how to use schema with this parser
			// load a W3C XML Schema Schema schema = schemaFac.newSchema(new
			// File("myschema.xsd"));

			// create the document element to send to the webservice (read from
			// the file)!
			OMElement elem = builder.getDocumentElement();
			// docElement=builder.getDocument();
			return elem;
		} catch (Exception e) {
			throw new Exception(e.getLocalizedMessage());
		}
	} // end of readXmlFile

	
//	/**
//	 * The method fill a face through their vertices and the face id and put it in the planar
//	 * subdivision. Edges list of the face are filled, as well as the half-Edges list and Loops
//	 * list. At last the face is added in the model.
//	 * 
//	 * @param vertices The List of vertices of this face.
//	 * @param faceId The identification of this face.
//	 */
//	public void createFace(LinkedList<Vertex> vertices, String faceId, PlanarSubdivision planarSubdivision) {
//		int i;
//		Edge edge = new Edge();
//		HalfEdge he;
//		// a loop is created
//		Loop loop = new Loop(faceId);
//		// this for creates the edges and halfeEdges and add them to the model.
//		for (i = 0; i < vertices.size(); i++) {
//			// Check if the vertice was added. If it does, search the respective
//			// vertex and put it
//			// on the list.
//			// If it doesn't just put it on the list.
//			if (planarSubdivision.getVertexList().contains(vertices.get(i))) {
//				Vertex v = verticesMap.get(vertices.get(i).getId());
//				int cont = vertices.indexOf(vertices.get(i));
//				vertices.remove(vertices.get(i));
//				vertices.add(cont, v);
//			} else {
//				planarSubdivision.getVertexList().add(verticesMap.get(vertices.get(i).getId()));
//			}
//			// Starts creeating the data structure
//			if ((i + 1) == vertices.size()) {
//				// A edge is create.
//				edge = new Edge(vertices.get(i), vertices.getFirst());
//				// Check if the edge exist. If it does, search the respective
//				// edge and put it on the
//				// list.
//				// If it doesn't create the edge and put it on the list.
//				if (checkEdge(edge, planarSubdivision.getEdgeList())) {
//					edge = searchEdge(edge, planarSubdivision.getEdgeList());
//					he = new HalfEdge(vertices.get(i), loop, edge);
//					// The halfEdegs are created and add in the loop list of
//					// this face.
//					loop.getHalfEdgeList().add(he);
//				} else {
//					he = new HalfEdge(vertices.get(i), loop, edge);
//					loop.getHalfEdgeList().add(he);
//					planarSubdivision.getEdgeList().add(edge);
//				}
//			} else {
//				edge = new Edge(vertices.get(i), vertices.get(i + 1));
//				if (checkEdge(edge, planarSubdivision.getEdgeList())) {
//					edge = searchEdge(edge, planarSubdivision.getEdgeList());;
//					he = new HalfEdge(vertices.get(i), loop, edge);
//					loop.getHalfEdgeList().add(he);
//				} else {
//					he = new HalfEdge(vertices.get(i), loop, edge);
//					loop.getHalfEdgeList().add(he);
//					planarSubdivision.getEdgeList().add(edge);
//				}
//			}
//
//		}
//		Face face = new Face(faceId, loop);
//		planarSubdivision.getFaceList().add(face);
//		loop.setFace(face);
//		this.heModel.getFaces().add(face);
//		this.heModel.getEdges().add(edge);
//	}
	
	/**
	 * The method fill a face through their vertices and the face id and put it in the planar
	 * subdivision. Edges list of the face are filled, as well as the half-Edges list and Loops
	 * list. At last the face is added in the model.
	 * 
	 * @param vertices The List of vertices of this face.
	 * @param faceId The identification of this face.
	 */
	public void createFace(LinkedList<Vertex> vertices, String faceId, PlanarSubdivision planarSubdivision) {
		int i;
		Edge edge;
		HalfEdge he;
		// a loop is created
		Loop loop = new Loop(faceId);
		// this for creates the edges and halfeEdges and add them to the model.
		for (i = 0; i < vertices.size(); i++) {
			// Check if the vertice was added. If it does, search the respective
			// vertex and put it
			// on the list.
			// If it doesn't just put it on the list.
			if (this.checkVertex(vertices.get(i), planarSubdivision.getVertexList())) {
				Vertex v = (this.searchVertex(vertices.get(i), planarSubdivision.getVertexList()));
				int cont = vertices.indexOf(vertices.get(i));
				vertices.remove(vertices.get(i));
				vertices.add(cont, v);
			} else {
				planarSubdivision.getVertexList().add(vertices.get(i));
			}
			// Starts creeating the data structure
			if ((i + 1) == vertices.size()) {
				// A edge is create.
				edge = new Edge(vertices.get(i), vertices.getFirst());
				// Check if the edge exist. If it does, search the respective
				// edge and put it on the
				// list.
				// If it doesn't create the edge and put it on the list.
				if (this.checkEdge(edge, planarSubdivision.getEdgeList())) {
					edge = this.searchEdge(edge, planarSubdivision.getEdgeList());
					he = new HalfEdge(vertices.get(i), loop, edge);
					// The halfEdegs are created and add in the loop list of
					// this face.
					loop.getHalfEdgeList().add(he);
				} else {
					he = new HalfEdge(vertices.get(i), loop, edge);
					loop.getHalfEdgeList().add(he);
					planarSubdivision.getEdgeList().add(edge);
					this.edges.add(edge);
				}
			} else {
				edge = new Edge(vertices.get(i), vertices.get(i + 1));
				if (this.checkEdge(edge, planarSubdivision.getEdgeList())) {
					edge = this.searchEdge(edge, planarSubdivision.getEdgeList());
					he = new HalfEdge(vertices.get(i), loop, edge);
					loop.getHalfEdgeList().add(he);
				} else {
					he = new HalfEdge(vertices.get(i), loop, edge);
					loop.getHalfEdgeList().add(he);
					planarSubdivision.getEdgeList().add(edge);
					this.edges.add(edge);
				}
			}

		}
		Face face = new Face(faceId, loop); 
		loop.setFace(face);
		planarSubdivision.getFaceList().add(new Face(faceId, loop));
		this.faces.add(face);
	}
	
	/**
	 * Returns the vertex.
	 * @param id The vertex identification.
	 * @return the specified vertex
	 */
	public Vertex getVertex(String id, PlanarSubdivision solid) {
		Vertex v = new Vertex();
		for (int i = 0; i < solid.getVertexList().size(); i++) {
			if (id.equals((solid.getVertexList().get(i)).getId())) {
				v = (solid.getVertexList().get(i));
			}
		}
		return v;
	}
	
	/**
	 * Returns the vertex.
	 * @param id The vertex identification.
	 * @return the specified vertex
	 */
	public Vertex getVertex(String id) {
		Vertex v = null;
		for (int i = 0; i < this.vertices.size(); i++) {
			if (id.equals(this.vertices.get(i).getId())) {
				v = this.vertices.get(i);
			}
		}
		return v;
	}
	
	/**
	 * The method check if a vertex exist in a linkedList. If they are equals return true if are not
	 * return false.
	 * @param vertex The vertex.
	 * @param verticesList The linkedList
	 * @return compare true or false.
	 */
	public boolean checkVertex(Vertex vertex, LinkedList<Vertex> verticesList) {
		boolean compare = false;
		ListIterator<Vertex> itr = verticesList.listIterator();
		while (itr.hasNext()) {
			Vertex v = itr.next();
			if (v.getId().equals(vertex.getId())) {
				return true;
			} else {
				continue;
			}
		}
		return compare;
	}

	/**
	 * The method search in a linkedList a vertex equals to the vertex passed as parameter.
	 * @param vertex The vertex
	 * @param verticesList The linkedList
	 * @return The vertex founded
	 */
	public Vertex searchVertex(Vertex vertex, LinkedList<Vertex> verticesList) {
		Vertex v = new Vertex();
		ListIterator<Vertex> itr = verticesList.listIterator();
		while (itr.hasNext()) {
			v = itr.next();
			if (v.getId().equals(vertex.getId())) {
				return v;
			} else {
				continue;
			}
		}
		return null;
	}
	
	/**
	 * The method check if an edges exist in a linkedlist. If they are equals return true if are not
	 * return false.
	 * @param edge The edge.
	 * @param edgesList The linkedList.
	 * @return compare true or false.
	 */
	public boolean checkEdge(Edge edge, LinkedList<Edge> edgesList) {
		boolean compare = false;
		ListIterator<Edge> itr = edgesList.listIterator();
		while (itr.hasNext()) {
			Edge ed = itr.next();
			if (ed.getVStart().getId().equals(edge.getVStart().getId()) && ed.getVEnd().getId().equals(edge.getVEnd().getId())) {
				return true;
			} else if (ed.getVStart().getId().equals(edge.getVEnd().getId()) && ed.getVEnd().getId().equals(edge.getVStart().getId())) {
				return true;
			} else {
				continue;
			}
		}
		return compare;
	}
	
	/**
	 * The method search in a linkedList an edge equals to the edge passed as parameter.
	 * @param edge The edge.
	 * @param edgesList The linkedList.
	 * @return The edge founded.
	 */
	public Edge searchEdge(Edge edge, LinkedList<Edge> edgesList) {
		Edge edgeReturn = edge;
		ListIterator<Edge> itr = edgesList.listIterator();
		while (itr.hasNext()) {
			Edge ed = itr.next();
			if (ed.getVStart().getId().equals(edge.getVStart().getId()) && ed.getVEnd().getId().equals(edge.getVEnd().getId())) {
				edgeReturn = ed;
			} else if (ed.getVStart().getId().equals(edge.getVEnd().getId()) && ed.getVEnd().getId().equals(edge.getVStart().getId())) {
				edgeReturn = ed;
			}
		}
		return edgeReturn;
	}
	
	
	/**
	 * @return the path
	 */
	public static String getPath() {
		return path;
	}

	/**
	 * @param path the path to set
	 */
	public static void setPath(String path) {
		PersistenceHalfEdgeAsXML.path = path;
	}

	/**
	 * @return the fileName
	 */
	public static String getFileName() {
		return fileName;
	}

	/**
	 * @param fileName the fileName to set
	 */
	public static void setFileName(String fileName) {
		PersistenceHalfEdgeAsXML.fileName = fileName;
	}

	/**
	 * The method return the getPrintSteps.
	 * @return the printSteps
	 */
	public static int getPrintSteps() {
		return printSteps;
	}

	/**
	 * The method sets the int.
	 * @param printSteps the printSteps to set
	 */
	public static void setPrintSteps(int printSteps) {
		PersistenceHalfEdgeAsXML.printSteps = printSteps;
	}

	/**
	 * Return the HalfEdgeDataStructure.
	 * @return the heModel the HalfEdgeDataStructure.
	 */
	public HalfEdgeDataStructure getHeModel() {
		return heModel;
	}

	/**
	 * Set the HalfEdgeDataStructure to heModel.
	 * @param heModel the heModel to set
	 */
	public void setHeModel(HalfEdgeDataStructure heModel) {
		this.heModel = heModel;
	}

}
