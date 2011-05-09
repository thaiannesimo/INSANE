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
package br.ufmg.dees.insane.persistence.postpPersistence;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.ListIterator;
import java.util.Observable;
import java.util.Observer;
import java.util.StringTokenizer;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.w3c.dom.Document;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

import br.ufmg.dees.insane.model.postp.oldPostpModel.OldBoundary;
import br.ufmg.dees.insane.model.postp.oldPostpModel.OldGeoPostpModel;
import br.ufmg.dees.insane.model.postp.oldPostpModel.OldPatch;
import br.ufmg.dees.insane.model.postp.oldPostpModel.OldPointModel;
import br.ufmg.dees.insane.model.postp.oldPostpModel.OldStepPostp;
import br.ufmg.dees.insane.persistence.Persistence;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/** 
 * A class representing postpPersistenceAsXML.
 * @author Samuel Silva Penna
 * @since 27/08/2005
 */
public class PostpPersistenceAsXML implements Persistence, Observer {

	private static final long serialVersionUID = 1L;

	/** The Model of this persistence. */
	private static OldStepPostp stepPostp;

	/** The Object which will be serialized. */
	private static Object docOutput;

	private boolean isValid = true;

	/** 
	 * Returns the Model of this application.
	 * @return The Model of this application.
	 */
	public OldStepPostp getStep() {
		return (stepPostp);
	}

	/** 
	 * Sets the Model of this application.
	 * @param s The Model of this application.
	 */
	public void setStepPostp(OldStepPostp s) {
		stepPostp = s;
	}

	/** {@inheritDoc} */
	
	public void fillInsaneFromFile(String file) {

		//Creating and configuring the SAXParser
		SAXParserFactory parserFac = SAXParserFactory.newInstance();

		parserFac.setValidating(true);

		try {
			SAXParser parser = parserFac.newSAXParser();

			//implementing DefaultHandler
			parser.parse(file, new DefaultHandler() {
				private StringBuffer content = new StringBuffer();

				//All the classes which will be instantiated are declared here
				private ArrayList<OldPointModel> pointsList;
				private ArrayList<OldPatch> patchesList;
				private ArrayList<OldBoundary> boundariesList;
				private ArrayList<OldGeoPostpModel> geoPostpModelList;
				private OldPointModel point;
				private OldBoundary boundary;
				private OldPatch patch;
				private OldGeoPostpModel geoPostpModel;
				private IPoint3d coord;

				/** {@inheritDoc} */
				@Override
				public void setDocumentLocator(Locator locator) {

				}

				/** {@inheritDoc} */
				@Override
				public void characters(char[] ch, int start, int length) {
					this.content.append(ch, start, length);
				}

				/** {@inheritDoc} */
				@Override
				public void startElement(String uri, String localName, String qName, Attributes attributes) {
					if ("PostpData".equals(qName)) {
					} else if ("Step".equals(qName)) {
						stepPostp = new OldStepPostp();
						stepPostp.setLabel(attributes.getValue("label"));

						// Read "<StepValues ...>"
					} else if ("StepAttributes".equals(qName)) {

					} else if ("GeoPostpModelList".equals(qName)) {
						geoPostpModelList = new ArrayList<OldGeoPostpModel>();

					} else if ("GeoPostpModel".equals(qName)) {
						geoPostpModel = new OldGeoPostpModel();

						//Read "<PointsList ...>"
					} else if ("PointsList".equals(qName)) {
						pointsList = new ArrayList<OldPointModel>();

						//Read "<PointModel ...>"
					} else if ("PointModel".equals(qName)) {
						point = new OldPointModel();
						point.setLabel(attributes.getValue("label"));

						// Read "<coord ...>"
					} else if ("Coord".equals(qName)) {
						coord = new IPoint3d();

						// Read "<Restraints ...>"
					} else if ("Value".equals(qName)) {

						// Read "<PatchesList ...>"
					} else if ("PatchesList".equals(qName)) {
						patchesList = new ArrayList<OldPatch>();

						// Read "<Patch ...>"
					} else if ("Patch".equals(qName)) {
						patch = new OldPatch();
						patch.setLabel(attributes.getValue("label"));

						// Read "<patchPointsLabels ...>"
					} else if ("PatchPointsLabels".equals(qName)) {

						// Read "<BoundariesList ...>"
					} else if ("BoundariesList".equals(qName)) {
						boundariesList = new ArrayList<OldBoundary>();

						// Read "<Boundary ...>"
					} else if ("Boundary".equals(qName)) {
						boundary = new OldBoundary();
						boundary.setLabel(attributes.getValue("label"));

						// Read "<patchPointsLabels ...>"
					} else if ("BoundPointsLabels".equals(qName)) {

					}

				} 

				@Override
				public void endElement(String uri, String localName, String qName) {

					if ("PostpData".equals(qName)) {

					} else if ("GeoPostpModelList".equals(qName)) {

					} else if ("GeoPostpModel".equals(qName)) {
						geoPostpModel.setPoints(pointsList);
						geoPostpModel.setBoundaries(boundariesList);
						geoPostpModel.setPatches(patchesList);
						geoPostpModelList.add(geoPostpModel);

						// Read "</PointsList>"
					} else if ("PointsList".equals(qName)) {

						// Read "</PointModel>"
					} else if ("PointModel".equals(qName)) {
						if (!checkPoint(this.point, this.pointsList)) {
							this.pointsList.add(this.point);
						}

						// Read "</coord>"
					} else if ("Coord".equals(qName)) {
						StringTokenizer stk = new StringTokenizer(content.toString());
						coord.setX(Double.parseDouble(stk.nextToken()));
						coord.setY(Double.parseDouble(stk.nextToken()));
						coord.setZ(Double.parseDouble(stk.nextToken()));
						point.setCoord(coord);

						// Read "</value>"
					} else if ("Value".equals(qName)) {
						StringTokenizer stk = new StringTokenizer(content.toString());
						Object o1 = stk.nextToken();
						Object o2 = stk.nextToken();
						if (o1.equals("RESTRAINTS-Dx") || o1.equals("RESTRAINTS-Dy") || o1.equals("RESTRAINTS-Dz") || o1.equals("RESTRAINTS-Dx") || o1.equals("RESTRAINTS-Dy") || o1.equals("RESTRAINTS-Rz")) {
							point.putValue((String) o1, Boolean.parseBoolean((String) o2));
						} else {
							point.putValue((String) o1, Double.parseDouble((String) o2));
						}

						// Read "</PatchesList ...>"
					} else if ("PatchesList".equals(qName)) {

						// Read "</Patch ...>"
					} else if ("Patch".equals(qName)) {
						patchesList.add(patch);

						// Read "</patchPointsLabels ...>"
					} else if ("PatchPointsLabels".equals(qName)) {
						StringTokenizer stk = new StringTokenizer(content.toString());
						int cont = stk.countTokens();
						String[] patchPoints = new String[cont];
						for (int i = 0; i < cont; i++) {
							patchPoints[i] = stk.nextToken();
						}
						patch.setPointsLabels(patchPoints);

						// Read "</BoundariesList ...>"
					} else if ("BoundariesList".equals(qName)) {

						// Read "</Boundary ...>"
					} else if ("Boundary".equals(qName)) {
						boundariesList.add(boundary);

						// Read "<boundPointsLabels ...>"
					} else if ("BoundPointsLabels".equals(qName)) {
						StringTokenizer stk = new StringTokenizer(content.toString());
						int cont = stk.countTokens();
						String[] boundaryPoints = new String[cont];
						for (int i = 0; i < cont; i++) {
							boundaryPoints[i] = stk.nextToken();
						}
						boundary.setPointsLabels(boundaryPoints);
					} else if ("Step".equals(qName)) {
						stepPostp.setGeoPostpModelList(geoPostpModelList);

						// Read "</stepAttributes>"
					} else if ("stepAttributes".equals(qName)) {
						StringTokenizer stk = new StringTokenizer(content.toString());
						stepPostp.putStepValue(stk.nextToken(), new Double(Double.parseDouble(stk.nextToken())));
					}

					content = new StringBuffer();

				}

			});

		} catch (ParserConfigurationException pce) {
			System.out.println("Could not create that parser.");
			System.out.println(pce.getMessage());
		} catch (SAXException se) {
			System.out.println("Problem with the SAX parser.");
			System.out.println(se.getMessage());
		} catch (IOException ioe) {
			System.out.println("Error reading file.");
			System.out.println(ioe.getMessage());
			this.isValid = false;
		}

	}

	/** {@inheritDoc} */
	
	public void fillFileFromModelOutputData() {

		try {
			DocumentBuilder builder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
			Document doc = builder.newDocument();

			//Creating formator
			DecimalFormat fmt = new DecimalFormat();
			DecimalFormatSymbols fsym = new DecimalFormatSymbols();
			fsym.setDecimalSeparator('.');
			fmt.setDecimalFormatSymbols(fsym);

			//All the classes which will be instantiated are declared here
			OldPointModel point;
			OldBoundary boundary;
			OldPatch patch;

			//Creating root DOM element "PostpData"
			org.w3c.dom.Element root = doc.createElement("PostpData");
			doc.appendChild(root);

			//Creating DOM element "Step"
			org.w3c.dom.Element elemStep = doc.createElement("Step");
			elemStep.setAttribute("label", "" + stepPostp.getLabel());
			root.appendChild(elemStep);

			//Creating DOM element "GeoPostpModelList"
			org.w3c.dom.Element elemGeoPostpModelList = doc.createElement("GeoPostpModelList");
			elemStep.appendChild(elemGeoPostpModelList);

			//Creating DOM elements "GeoPostpModel"
			ListIterator<OldGeoPostpModel> geoPostpModelIT = stepPostp.getGeoPostpModelList().listIterator();
			while (geoPostpModelIT.hasNext()) {
				OldGeoPostpModel geoPostpModel = geoPostpModelIT.next();

				//Creating DOM element "GeoPostpModel"
				org.w3c.dom.Element elemGeoPostpModel = doc.createElement("GeoPostpModel");
				elemGeoPostpModel.setAttribute("label", "" + geoPostpModel.getLabel());
				elemGeoPostpModelList.appendChild(elemGeoPostpModel);

				//Creating DOM element "PointsList"
				org.w3c.dom.Element elemPointsList = doc.createElement("PointsList");
				elemGeoPostpModel.appendChild(elemPointsList);

				//Creating DOM elements "PointModel"
				ListIterator<OldPointModel> pointsIT = geoPostpModel.getPoints().listIterator();
				while (pointsIT.hasNext()) {
					point = pointsIT.next();

					org.w3c.dom.Element elemPointModel = doc.createElement("PointModel");
					elemPointModel.setAttribute("label", "" + point.getLabel());
					elemPointsList.appendChild(elemPointModel);

					//Creating DOM elements "Coord"
					org.w3c.dom.Element elemCoord = doc.createElement("Coord");
					fmt.applyPattern("0.0000E00");
					elemCoord.appendChild(doc.createTextNode(String.valueOf(fmt.format(point.getX()))));
					elemCoord.appendChild(doc.createTextNode(" "));
					elemCoord.appendChild(doc.createTextNode(String.valueOf(fmt.format(point.getY()))));
					elemCoord.appendChild(doc.createTextNode(" "));
					elemCoord.appendChild(doc.createTextNode(String.valueOf(fmt.format(point.getZ()))));
					elemPointModel.appendChild(elemCoord);

					// Creating DOM elements "value"
					for (int j = 0; j < point.getKeys().size(); j++) {
						org.w3c.dom.Element elemValue = doc.createElement("Value");
						elemValue.appendChild(doc.createTextNode(point.getKeys().get(j)));
						elemValue.appendChild(doc.createTextNode(" "));
						elemValue.appendChild(doc.createTextNode(String.valueOf(point.getValue(point.getKeys().get(j)))));
						elemValue.appendChild(doc.createTextNode(" "));
						elemPointModel.appendChild(elemValue);
					}
				}

				//Creating DOM element "PointsList"
				org.w3c.dom.Element elemPatchesList = doc.createElement("PatchesList");
				elemGeoPostpModel.appendChild(elemPatchesList);

				// Creating DOM elements "Patch"
				ListIterator<OldPatch> patchesIT = geoPostpModel.getPatches().listIterator();
				while (patchesIT.hasNext()) {
					patch = patchesIT.next();
					org.w3c.dom.Element elemPatch = doc.createElement("Patch");
					elemPatch.setAttribute("label", "" + patch.getLabel());
					elemPatchesList.appendChild(elemPatch);

					// Creating DOM elements "patchPointsLabels"
					org.w3c.dom.Element elemPatchPointsLabels = doc.createElement("PatchPointsLabels");
					for (int i = 0; i < patch.getPointsLabels().length; i++) {
						elemPatchPointsLabels.appendChild(doc.createTextNode(patch.getPointsLabels()[i]));
						elemPatchPointsLabels.appendChild(doc.createTextNode(" "));
						elemPatch.appendChild(elemPatchPointsLabels);
					}

				}

				//Creating DOM element "BoundariesList"
				org.w3c.dom.Element elemBoundariesList = doc.createElement("BoundariesList");
				elemGeoPostpModel.appendChild(elemBoundariesList);

				// Creating DOM elements "Boundary"
				ListIterator<OldBoundary> boundariesIT = geoPostpModel.getBoundaries().listIterator();
				while (boundariesIT.hasNext()) {
					boundary = boundariesIT.next();
					// Creating DOM element "Boundary"
					org.w3c.dom.Element elemBoundary = doc.createElement("Boundary");
					elemBoundary.setAttribute("label", "" + boundary.getLabel());
					elemBoundariesList.appendChild(elemBoundary);

					// Creating DOM elements "BoundPointsLabels"
					org.w3c.dom.Element elemBoundPointsLabels = doc.createElement("BoundPointsLabels");
					for (int i = 0; i < boundary.getPointsLabels().length; i++) {
						elemBoundPointsLabels.appendChild(doc.createTextNode(boundary.getPointsLabels()[i]));
						elemBoundPointsLabels.appendChild(doc.createTextNode(" "));
						elemBoundary.appendChild(elemBoundPointsLabels);
					}

				}

			}

			// Creating DOM elements "stepAttributes"
			for (int j = 0; j < stepPostp.getKeys().size(); j++) {
				org.w3c.dom.Element elemStepAttributes = doc.createElement("StepAttributes");
				elemStepAttributes.appendChild(doc.createTextNode(stepPostp.getKeys().get(j)));
				elemStepAttributes.appendChild(doc.createTextNode(" "));
				elemStepAttributes.appendChild(doc.createTextNode(String.valueOf(fmt.format(stepPostp.getStepValue(stepPostp.getKeys().get(j))))));
				elemStepAttributes.appendChild(doc.createTextNode(" "));
				elemStep.appendChild(elemStepAttributes);
			}

			docOutput = doc;
		} catch (ParserConfigurationException pce) {
			System.out.println("Could not create DOM parser.");
			System.out.println(pce.getMessage());
			System.exit(4);
		}

	}

	/** 
	 * Serializes the DOM tree into a XML file.
	 * @param resultFile The name of the output file.
	 */
	public void serializeDOMTreeIntoXMLDocument(String resultFile) {
		try {
			TransformerFactory tf = TransformerFactory.newInstance();
			tf.setAttribute("indent-number", new Integer(4));
			Transformer t = tf.newTransformer();
			t.setOutputProperty(OutputKeys.DOCTYPE_SYSTEM, "insane.dtd");
			t.setOutputProperty(OutputKeys.INDENT, "yes");
			t.setOutputProperty(OutputKeys.ENCODING, "ISO8859-1");
			t.transform(new DOMSource((Document) docOutput), new StreamResult(new FileWriter(resultFile)));
		} catch (TransformerException te) {
			System.out.println("Problem serializing DOM tree");
			System.out.println(te.getMessageAndLocation());
			System.exit(1);
		} catch (IOException e) {
			System.out.println("Problem serializing DOM tree");
			System.out.println(e.getLocalizedMessage());
			System.exit(1);
		}
	}

	/**
	 * Prints file.
	 */
	public void printFile() {
		File newdir0 = new File("RESULTS");
		newdir0.mkdir();
		File newdir1;
		if (newdir0.getAbsolutePath() + File.separator + stepPostp.getLabel() == null) {
			newdir1 = new File(newdir0.getAbsolutePath() + File.separator + stepPostp.getLabel());
		}
		newdir1 = new File(newdir0.getAbsolutePath() + File.separator + stepPostp.getLabel());
		newdir1.mkdir();
		File newdir = new File(newdir1.getAbsolutePath() + File.separator + "XMLs");
		newdir.mkdir();
		this.fillFileFromModelOutputData();

		File newdir2 = new File(newdir1.getAbsolutePath() + File.separator + "XMLs");
		newdir2.mkdir();
		this.fillFileFromModelOutputData();
		this.serializeDOMTreeIntoXMLDocument(newdir.getAbsolutePath() + File.separator + "Result-" + stepPostp.getLabel() + ".xml");

	}

	//int cont = 1;

	/** {@inheritDoc} */
	
	public void update(Observable arg0, Object arg) {
//		String label = stepPostp.getLabel();
//		stepPostp = (GeoPostpModel)(((StepPostp)((FemModelToPostpModel)arg0).getStepPostp())).getGeoPostpModelList().get(0);
//		stepPostp.setLabel(label);

//		File newdir0 = new File("RESULTS");
//		if (newdir0.mkdir());
//		File newdir1 = new File(newdir0.getAbsolutePath()+File.separator+stepPostp.getLabel());
//		if (newdir1.mkdir());
//		File newdir = new File(newdir1.getAbsolutePath()+File.separator+"XMLs");
//		if (newdir.mkdir());
//		this.fillFileFromModel();

//		DecimalFormat fmt = new DecimalFormat();
//		fmt.applyPattern("000");
//		this.serializeDOMTreeIntoXMLDocument(newdir.getAbsolutePath()+File.separator+stepPostp.getLabel()+"-STEP-"+fmt.format(cont)+".xml");

//		cont++;

	}

	/**
	 * checkPoint.
	 * @param point point
	 * @param pointList pointList
	 * @return boolean
	 */
	public boolean checkPoint(OldPointModel point, ArrayList<OldPointModel> pointList) {
		boolean compare = false;
		ListIterator<OldPointModel> itr = pointList.listIterator();
		while (itr.hasNext()) {
			OldPointModel p = itr.next();
			if (p.getLabel().equals(point.getLabel())) {
				compare = true;
				return compare;
			} else {
				continue;
			}
		}
		return compare;
	}

	/**
	 * searchsElementNode.
	 * @param point point
	 * @param pointList pointList
	 * @return PointModel
	 */
	public OldPointModel searchElementNode(OldPointModel point, ArrayList<OldPointModel> pointList) {
		OldPointModel p = new OldPointModel();
		ListIterator<OldPointModel> itr = pointList.listIterator();
		while (itr.hasNext()) {
			p = itr.next();
			if (p.getLabel().equals(point.getLabel())) {
				return p;
			} else {
				continue;
			}
		}
		return null;
	}

	/**
	 * The method return the isValid.
	 * @return Returns The isValid.
	 */
	public boolean isValid() {
		return isValid;
	}

	/**
	 * The method set the field isValid from the parameter isValid.
	 * @param isValid The isValid to set.
	 */
	public void setValid(boolean isValid) {
		this.isValid = isValid;
	}

}
