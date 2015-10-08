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

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.OutputStream;
import java.io.Serializable;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.StringTokenizer;

import javax.xml.stream.XMLOutputFactory;
import javax.xml.stream.XMLStreamWriter;

import org.apache.axiom.om.OMAbstractFactory;
import org.apache.axiom.om.OMDocument;
import org.apache.axiom.om.OMElement;
import org.apache.axiom.om.OMFactory;
import org.apache.axiom.om.OMNamespace;

import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.construction.ConstructEdge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.construction.ConstructFace;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.construction.CreateHole;
import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.CubicCurve;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.L3Curve;
import br.ufmg.dees.insane.util.geometry.L4Curve;
import br.ufmg.dees.insane.util.geometry.QuadraticCurve;
import javanet.staxutils.StaxUtilsXMLOutputFactory;

/**
 * A class representing PersistenceAsXML using XML Schema for validation and Axiom (Axis2) to handle XML files.
 * 
 * The Class ValidateSAXStream, validates the XML file against the Insane XML Schema
 * 
 * @author Neves, Gabriel & Procopio, Carlos & Amorim, Maria & Sales, Gabriel & Dolabela, Mateus & Bernis, Anna.
 * @since 2015
 */

public class HEDSPersistence implements Serializable {

	private static final long serialVersionUID = 1L;

	private static HalfEdgeDataStructure heds;
	private String path;
	private String name;
	private String extension = ".xml";
	private static FileReader fi;

	/** creating the axiom factory. */
	private static OMFactory fac;

	/** creating a namespace. */
	private static OMNamespace omNs;

	/** Creating root element "Model". */
	private static OMElement elmModel;

	/** Creating root element "Insane". */
	private static OMElement root;

	/** The OMElement (root xml element=insane) which will be serialized. */
	private static OMElement docOutput;


	/**
	 * Default Constructor.
	 */
	public HEDSPersistence() {
	}

	/**
	 * Constructor.
	 * @param heds the dataStructure
	 * @param path the name of the file
	 */

	public HEDSPersistence(HalfEdgeDataStructure heds, String path) {
		super();
		this.heds = heds;
		this.path = path;
	}

	/**
	 * @return The dataStructure of this application.
	 */

	public HalfEdgeDataStructure getDataStructure() {
		return heds;
	}

	/**
	 * @param heds The new model value
	 */

	public void setDataStructure(HalfEdgeDataStructure heds) {
		this.heds = heds;
	}

	/**
	 * @return the fileName
	 */

	public String getFileName() {
		return path;
	}

	/**
	 * @param fileName the fileName to set
	 */

	public void setFileName(String fileName) {
		this.path = fileName;
	}	

	/**
	 * @param name the fileName to set
	 */

	public void setName(String name) {
		this.name = name;
	}	

	/**
	 * Initialize this persistence.
	 */

	private void init() {

		// creating the axiom factory
		fac = OMAbstractFactory.getOMFactory();

		// creating a namespace
		omNs = fac.createOMNamespace("http://www.dees.ufmg.br", "");

		// Creating root element "InsaneHEDS"
		root = fac.createOMElement("InsaneHEDS", "http://www.dees.ufmg.br", null);
		root.declareNamespace(omNs);
		root.declareNamespace("http://www.w3.org/2001/XMLSchema-instance", "xsi");
		root.addAttribute("xsi:schemaLocation", "http://www.dees.ufmg.br insaneHEDS.xsd", null);

		//Creating root element "DataStructure"
		elmModel = fac.createOMElement("DataStructure", "http://www.dees.ufmg.br", null);
		elmModel.addAttribute("name", name, null);
		root.addChild(elmModel);
		docOutput = root;
	}

	/**
	 * Initialize this persistence.
	 */
	private void initDegeneration() {

		// creating the axiom factory
		fac = OMAbstractFactory.getOMFactory();

		// creating a namespace
		omNs = fac.createOMNamespace("http://www.dees.ufmg.br", "");

		// Creating root element "Insane"
		root = fac.createOMElement("Insane", "http://www.dees.ufmg.br", null);
		root.declareNamespace(omNs);
		root.declareNamespace("http://www.w3.org/2001/XMLSchema-instance", "xsi");
		root.addAttribute("xsi:schemaLocation", "http://www.dees.ufmg.br insane.xsd", null);

		//Creating root element "Model"
		elmModel = fac.createOMElement("Model", "http://www.dees.ufmg.br", null);
		elmModel.addAttribute("class", "Discretized Cross Section", null);
		root.addChild(elmModel);
		docOutput = root;
	}

	/**
	 * This method fills a XML file with cross section data.
	 * @param heds The data structure.
	 */

	private void fillFileFromHEDS(HalfEdgeDataStructure heds) {

		// Creating format
		DecimalFormat fmt = new DecimalFormat();
		DecimalFormatSymbols fsym = new DecimalFormatSymbols();
		fsym.setDecimalSeparator('.');
		fmt.setDecimalFormatSymbols(fsym);
		fmt.applyPattern("0.000E00");

		OMElement elmVertexList = fac.createOMElement("VertexList", "http://www.dees.ufmg.br", null);
		OMElement elmEdgesList = fac.createOMElement("EdgesList", "http://www.dees.ufmg.br", null);
		OMElement elmFacesList = fac.createOMElement("FacesList", "http://www.dees.ufmg.br", null);
		OMElement elmHolesList = fac.createOMElement("HolesList", "http://www.dees.ufmg.br", null);

		for (int i = 0; i < heds.getVerticesList().size(); i++) {
			Vertex vertex = (Vertex) heds.getVerticesList().get(i);
			String label = heds.getVerticesList().get(i).getId();

			// Creating elements "Vertex"
			OMElement elmVertex = fac.createOMElement("Vertex", "http://www.dees.ufmg.br", null);
			elmVertex.addAttribute("Coord", " " + (String.valueOf(fmt.format(vertex.getCoords().getX()))) + " " + (String.valueOf(fmt.format(vertex.getCoords().getY()))) + " " + (String.valueOf(fmt.format(vertex.getCoords().getZ()))) + " ", null);
			elmVertex.addAttribute("label", "" + label, null);
			elmVertexList.addChild(elmVertex);
		}

		for (int i = 0; i < heds.getEdgesList().size(); i++) {
			Edge edge = (Edge) heds.getEdgesList().get(i);
			String label = heds.getEdgesList().get(i).getId();
			String shape = edge.toString();
			Vertex vS = edge.getVStart();
			Vertex vE = edge.getVEnd();
			String incidence = "";
			//getLength() == Math.sqrt(Math.pow(vS.getCoords().getX() - vE.getCoords().getX(), 2) + Math.pow(vS.getCoords().getY() - vE.getCoords().getY(), 2))
			if (edge.getShapeCurve() == null) {
				shape = "Edge";
				incidence = vS.getId() + " " + vE.getId() + " ";
			} else if (edge.getShapeCurve() instanceof Circle) {				
				Vertex vC = edge.getCenter();
				incidence = vS.getId() + " " + vE.getId() + " " + vC.getId() + " ";
				//										incidence = vS.getId() + " " + vE.getId() + " ";
				shape = "Circle";
			} else	if (edge.getShapeCurve() instanceof Arc) {
				Vertex vC = edge.getCenter();
				//						Vertex vAux = edge.getControl2();
				incidence = vS.getId() + " " + vE.getId() + " " + vC.getId() + " ";
				shape = "Arc";
			} else if (edge.getShapeCurve() instanceof L3Curve) {
				Vertex vCtrl1 = edge.getCenter();
				incidence = vS.getId() + " " + vE.getId() + " " + vCtrl1.getId() + " ";
				shape = "L3Curve";
			} else if (edge.getShapeCurve() instanceof QuadraticCurve) {
				Vertex vCtrl1 = edge.getControl1();
				shape = "QuadraticCurve";
				incidence = vS.getId() + " " + vE.getId() + " " + vCtrl1.getId() + " ";
			} else if (edge.getShapeCurve() instanceof CubicCurve) {
				Vertex vCtrl1 = edge.getControl1();
				Vertex vCtrl2 = edge.getControl2();
				shape = "CubicCurve";
				incidence = vS.getId() + " " + vE.getId() + " " + vCtrl1.getId() + " " + vCtrl2.getId() + " ";						
			} else if (edge.getShapeCurve() instanceof L4Curve) {
				Vertex vCtrl1 = edge.getControl1();
				Vertex vCtrl2 = edge.getControl2();
				shape = "L4Curve";
				incidence = vS.getId() + " " + vE.getId() + " " + vCtrl1.getId() + " " + vCtrl2.getId() + " ";
			}



			// Creating elements "Edge"
			OMElement elmEdge = fac.createOMElement("Edge", "http://www.dees.ufmg.br", null);
			elmEdge.addAttribute("Incidence", " " + incidence, null);
			elmEdge.addAttribute("label", "" + label, null);
			elmEdge.addAttribute("shape", "" + shape, null);
			elmEdgesList.addChild(elmEdge);
		}

		for (int i = 0; i < heds.getFacesList().size(); i++) {
			Face face = (Face) heds.getFacesList().get(i);
			String label = heds.getFacesList().get(i).getId();

			// Creating elements "Face"
			OMElement elmFace = fac.createOMElement("Face", "http://www.dees.ufmg.br", null);
			String facesIncidence = "";
			String auxFacesIncidence;

			LinkedList<Edge> edgesForHoleList = new LinkedList<Edge>();


			for (int countHELSize = 0; countHELSize < face.getLoopList().get(0).getHalfEdgeList().size(); countHELSize++) {
				auxFacesIncidence = face.getLoopList().get(0).getHalfEdgeList().get(countHELSize).getEdge().getId();

				if (face.getLoopList().get(0).getHalfEdgeList().get(countHELSize).getEdge().getShapeCurve() instanceof Circle) {
					facesIncidence = " " + auxFacesIncidence;
				} else {
					facesIncidence = facesIncidence + " " + auxFacesIncidence;
				}
			}

			for (int k = 1; k < face.getLoopList().size(); k++){
				String incidenceEdgesHole = " ";
				for (int countHELSize = 0; countHELSize < face.getLoopList().get(k).getHalfEdgeList().size(); countHELSize++) {
					Edge e = face.getLoopList().get(k).getHalfEdgeList().get(countHELSize).getEdge();

					if (!edgesForHoleList.contains(e)) {					
						edgesForHoleList.add(e);
						if (e.getShapeCurve() instanceof Circle) {
							incidenceEdgesHole = " " + e.getId() + " ";
						} else {
							incidenceEdgesHole = incidenceEdgesHole + e.getId() + " ";
						}
					}
				}

				OMElement elmHole = fac.createOMElement("hole", "http://www.dees.ufmg.br", null);
				elmHole.setText("" + incidenceEdgesHole);
				elmFace.addChild(elmHole);

			}


			elmFace.addAttribute("Incidence", "" + facesIncidence + " ", null);			
			elmFace.addAttribute("label", "" + label, null);


			elmFacesList.addChild(elmFace);
		}

		elmModel.addChild(elmVertexList);
		elmModel.addChild(elmEdgesList);
		elmModel.addChild(elmFacesList);

		docOutput = root;
	}

	/**
	 * Serializes the root OMElement into a XML file.
	 * @param resultFile The name of the output file.
	 */

	private void serializeTreeIntoXMLDocument(String resultFile) {
		try {
			// preparing to write the file
			OutputStream os = new FileOutputStream(resultFile);

			// setting output properties (indentation and so on...)
			XMLOutputFactory factory = new StaxUtilsXMLOutputFactory(XMLOutputFactory.newInstance());
			factory.setProperty(StaxUtilsXMLOutputFactory.INDENTING, Boolean.TRUE);
			XMLStreamWriter writer = factory.createXMLStreamWriter(os);

			// creating a factory
			OMFactory fac = OMAbstractFactory.getOMFactory();

			// creating a new documentElement
			OMDocument doc = fac.createOMDocument();

			// filling the document (xml header)
			doc.setXMLVersion("1.0");
			// doc.setCharsetEncoding("UTF-8");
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
	 * This method fills a degeneration XML file with cross section data.
	 * @param heds The data structure.
	 */

	private void fillDegenerationFileFromHEDS(HalfEdgeDataStructure heds) {

		// Creating format
		DecimalFormat fmt = new DecimalFormat();
		DecimalFormatSymbols fsym = new DecimalFormatSymbols();
		fsym.setDecimalSeparator('.');
		fmt.setDecimalFormatSymbols(fsym);

		OMElement elmDegeneration = fac.createOMElement("Degeneration", "http://www.dees.ufmg.br", null);

		for (int i = 0; i < heds.getFacesList().size(); i++) {

			IPoint3d baricenter;
			double area;	

			try {
				baricenter = (IPoint3d) heds.getFacesList().get(i).getValue("baricenter");
				area = (Double) heds.getFacesList().get(i).getValue("area");

			} catch (Exception e) {
				baricenter = new IPoint3d(0, 0, 0);
				area = 0;		
			}

			int label = i + 1;

			// Creating elements "DegenerationPoint"
			OMElement elmDegenerationPoint = fac.createOMElement("DegenerationPoint", "http://www.dees.ufmg.br", null);
			elmDegenerationPoint.addAttribute("SectionCoord", "" + (String.valueOf(fmt.format(baricenter.getX()))) + " " + (String.valueOf(fmt.format(baricenter.getY()))), null);
			elmDegenerationPoint.addAttribute("label", "" + label, null);
			elmDegeneration.addChild(elmDegenerationPoint);

			// Creating elements "Area"
			OMElement elmPointArea = fac.createOMElement("Area", "http://www.dees.ufmg.br", null);
			elmPointArea.addChild(fac.createOMText(String.valueOf(fmt.format(area)) + " " + 1));
			elmDegenerationPoint.addChild(elmPointArea);
		}

		elmModel.addChild(elmDegeneration);
		docOutput = root;
	}

	/**
	 * This method creates the file.
	 */

	public void fillFile() {

		init();
		File newdirPath = new File(path);
		fillFileFromHEDS(heds);
		serializeTreeIntoXMLDocument(newdirPath.getAbsolutePath() + extension);
	}	

	/**
	 * This method creates the file of the degeneration.
	 */

	public void fillDegenerationFile() {

		initDegeneration();
		File newdirPath = new File(path);
		fillDegenerationFileFromHEDS(heds);
		serializeTreeIntoXMLDocument(newdirPath.getAbsolutePath() + extension);
	}	

	/**
	 * @param newdirPath file which contains the dataStructure.
	 * @return Returns the HalfEdgeDataStructure
	 */

	public static HalfEdgeDataStructure fillInsaneFromFile(File newdirPath) {

		heds = new HalfEdgeDataStructure();		//Sujeito a mudancas.
		//		ConstructVertex opMV = new ConstructVertex(heds);
		ConstructEdge opME = new ConstructEdge(heds);
		ConstructFace opMF = new ConstructFace(heds);

		try {
			fi = new FileReader(newdirPath);
		} catch (Exception e) {
			String msg = "ERROR IN THE DATA READING!!!\n" + e.getMessage();
		}

		BufferedReader reader = new BufferedReader(fi);

		boolean aux = false;
		String line;

		while (aux == false) {
			try {
				line = reader.readLine();

				if (line.startsWith("      <Vertex Coord=")) {
					LinkedList<Vertex> verticesList = new LinkedList<Vertex>(); 

					while (line.startsWith("      <Vertex Coord=")) {
						String lineAux = line.substring(22);
						StringTokenizer st = new StringTokenizer(lineAux, " ");

						String x = st.nextToken();
						String y = st.nextToken();
						String z = st.nextToken();

						StringTokenizer rt = new StringTokenizer(lineAux, "\"");

						String coords = rt.nextToken();
						String discard = rt.nextToken();							
						String id = rt.nextToken();

						double cX = Double.parseDouble(x);
						double cY = Double.parseDouble(y);
						double cZ = Double.parseDouble(z);
						IPoint3d p = new IPoint3d(cX, cY, cZ);
						line = reader.readLine();
						Vertex v = new Vertex(id, p);
						verticesList.add(v);

					}
					
					heds.setVerticesList(verticesList);
				}	

				if (line.startsWith("      <Edge Incidence=\"")) {
					LinkedList<Edge> edgesList = new LinkedList<Edge>();
					//					LinkedLis <Curve> curveslist = new

					while (line.startsWith("      <Edge Incidence=\"")) {

						String lineAux = line.substring(24);

						StringTokenizer rt = new StringTokenizer(lineAux, "\"");

						String incidences = rt.nextToken();					
						String discard = rt.nextToken();							
						String idEdge = rt.nextToken();	
						String discardShape = rt.nextToken();
						String shape = rt.nextToken();

						StringTokenizer st = new StringTokenizer(incidences, " ");

						int i = st.countTokens();
						String[] vertices = new String[i];
						for (int j = 0; j < i; j++) {
							vertices[j] = st.nextToken();
						}

						if (shape.equals("Edge")) {

							Vertex start = heds.getVertex(vertices[0]);
							Vertex end = heds.getVertex(vertices[1]);

							Edge edge = new Edge(idEdge, start, end);
							opME.addEdge(start, end, idEdge);

						} else if (shape.equals("Circle")) {

							Vertex start = heds.getVertex(vertices[0]);
							Vertex center = heds.getVertex(vertices[2]);
							center.setCtrlVertex(true);

							Circle circle = new Circle(center.getCoords(), start.getCoords());
							opME.addEdge(center, start, circle, idEdge);

						} else if (shape.equals("Arc")) {

							Vertex start = heds.getVertex(vertices[0]);
							Vertex end = heds.getVertex(vertices[1]);
							Vertex center = heds.getVertex(vertices[2]);
							IPoint3d aux1 = new IPoint3d(center.getCoords().getX() + 15.0, center.getCoords().getY(), center.getCoords().getZ());
							center.setCtrlVertex(true);

							Arc arc = new Arc(center.getCoords(), start.getCoords(), end.getCoords(), aux1);
							opME.addEdge(start, end, center, arc);

						} else if (shape.equals("L3Curve")) {

							Vertex start = heds.getVertex(vertices[0]);
							Vertex end = heds.getVertex(vertices[1]);
							Vertex ctrl = heds.getVertex(vertices[2]);
							ctrl.setCtrlVertex(true);

							L3Curve l3curve = new L3Curve(start.getCoords(), ctrl.getCoords(), end.getCoords());
							opME.addEdge(start, end, ctrl, l3curve);

						} else if (shape.equals("QuadraticCurve")) {

							Vertex start = heds.getVertex(vertices[0]);
							Vertex end = heds.getVertex(vertices[1]);
							Vertex ctrl = heds.getVertex(vertices[2]);
							ctrl.setCtrlVertex(true);

							QuadraticCurve qcurve = new QuadraticCurve(start.getCoords(), ctrl.getCoords(), end.getCoords());
							opME.addEdge(start, end, ctrl, qcurve);


						} else if (shape.equals("L4Curve")) {

							Vertex start = heds.getVertex(vertices[0]);
							Vertex end = heds.getVertex(vertices[1]);
							Vertex ctrl1 = heds.getVertex(vertices[2]);
							Vertex ctrl2 = heds.getVertex(vertices[3]);
							ctrl1.setCtrlVertex(true);
							ctrl2.setCtrlVertex(true);

							L4Curve l4curve = new L4Curve(start.getCoords(), ctrl1.getCoords(), ctrl2.getCoords(), end.getCoords());
							opME.addEdge(start, end, ctrl1, ctrl2, l4curve);


						} else if (shape.equals("CubicCurve")) {

							Vertex start = heds.getVertex(vertices[0]);
							Vertex end = heds.getVertex(vertices[1]);
							Vertex ctrl1 = heds.getVertex(vertices[2]);
							Vertex ctrl2 = heds.getVertex(vertices[3]);
							ctrl1.setCtrlVertex(true);
							ctrl2.setCtrlVertex(true);

							CubicCurve cubiccurve = new CubicCurve(start.getCoords(), ctrl1.getCoords(), ctrl2.getCoords(), end.getCoords());
							opME.addEdge(start, end, ctrl1, ctrl2, cubiccurve);

						}

						line = reader.readLine();
					}
				}	

				if (line.startsWith("      <Face Incidence=\"")) {
					while (line.startsWith("      <Face Incidence=\"")) {

						String lineAux = line.substring(24);
						int h = lineAux.indexOf("\"");
						String lineAux2 = lineAux.substring(0, h);

						StringTokenizer rt = new StringTokenizer(lineAux, "\"");

						String incidences = rt.nextToken();
						String discard = rt.nextToken();							
						String idFace = rt.nextToken();		
						String discar2 = rt.nextToken();

						//Creates the original face.
						StringTokenizer st = new StringTokenizer(lineAux2, " ");
						ArrayList<Edge> edgesList = new ArrayList<Edge>(); 

						if (st.countTokens() == 1) { // if circle
							String auxEdgeString = st.nextToken();
							Edge edge = heds.getEdge(auxEdgeString);
							edgesList.add(edge);
							opMF.addCircularFace(edge);

						} else {

							int i = st.countTokens();
							int j = 0;

							while (j < i) {
								String auxEdgeString = st.nextToken();
								Edge edge = heds.getEdge(auxEdgeString);
								edgesList.add(edge);
								j++;
							}
						}

						LinkedList<HalfEdge> hEdgesOriginalFaceList = heds.getHalfEdgesToFace(edgesList);


						try {
							String holeIncidence = rt.nextToken();
							StringTokenizer lt = new StringTokenizer(holeIncidence, " ");
							ArrayList<Edge> holeEdgeList = new ArrayList<Edge>(); 

							int hIncidenceLenght = lt.countTokens();
							int m = 0;

							opMF.addFace(hEdgesOriginalFaceList); //Adds the original face to the HEDS.
							Face originalFace = heds.getFacesList().getLast();

							//							HOLE
							if (hIncidenceLenght != 1) {

								while (m < hIncidenceLenght) {
									String auxEdgeString = lt.nextToken();
									Edge edge = heds.getEdge(auxEdgeString);
									holeEdgeList.add(edge);
									m++;
								}

								LinkedList<HalfEdge> holeHEdgesList = heds.getHalfEdgesToFace(holeEdgeList);

								opMF.addFace(holeHEdgesList); //Adds the face of the hole to the HEDS.
								Face faceHole = heds.getFacesList().getLast();

								CreateHole opKFME = new CreateHole(heds); // Kills the internal face and creates the hole on the original face
								opKFME.makeHole(originalFace, faceHole);

							} else {

								String auxEdgeString = lt.nextToken();
								Edge edge = heds.getEdge(auxEdgeString);

								if (edge.getShapeCurve() instanceof Circle) {

									CreateHole opKFME = new CreateHole(heds); // Kills the internal face and creates the hole on the original face
									opKFME.makeCircularHole(originalFace, edge);

								}
							}

						} catch (Exception e) {
							// TODO: handle exception

							if (incidences.length() == 1) {								
								opMF.addCircularFace(edgesList.get(0));								
							} else {
								opMF.addFace(hEdgesOriginalFaceList); //Adds just the original face to the HEDS.
							}

						}




						line = reader.readLine();
					}

					aux = true;
				}
			} catch (Exception e) {
				aux = true;			
			}
		}
		return heds;
	}

	public String getExtension() {
		return extension;
	}

	public void setExtension(String extension) {
		this.extension = extension;
	}
}