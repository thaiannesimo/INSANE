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

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.io.Serializable;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;

import javanet.staxutils.StaxUtilsXMLOutputFactory;

import javax.xml.stream.XMLOutputFactory;
import javax.xml.stream.XMLStreamWriter;

import org.apache.axiom.om.OMAbstractFactory;
import org.apache.axiom.om.OMDocument;
import org.apache.axiom.om.OMElement;
import org.apache.axiom.om.OMFactory;
import org.apache.axiom.om.OMNamespace;

import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * A class representing PersistenceAsXML using XML Schema for validation and Axiom (Axis2) to handle xml files.
 * 
 * The Class ValidateSAXStream, validates the xml file against the Insane XML Schema
 * 
 * @author Roque Pitangueira, Flavio Fonseca, Samir Silva, Marcos Fonseca, Jamile Fuina, Samuel Penna, Luciana Camara, Anderson Wolenski
 * @since September 2003.
 * @version 14/11/2012, last modified May 2014
 */
public class HEDSPersistence_Gabriel implements Serializable {

	private static final long serialVersionUID = 1L;

	private HalfEdgeDataStructure dataStructure;

	private String fileName = "model";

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


	public HEDSPersistence_Gabriel() {

	}

	public HEDSPersistence_Gabriel(HalfEdgeDataStructure dataStructure, String fileName) {
		super();
		this.dataStructure = dataStructure;
		this.fileName = fileName;
	}


	/**
	 * @return The dataStructure of this application.
	 */
	public HalfEdgeDataStructure getDataStructure() {
		return dataStructure;
	}

	/**
	 * @param dataStructure The new model value
	 */
	public void setDataStructure(HalfEdgeDataStructure dataStructure) {
		this.dataStructure = dataStructure;
	}

	/**
	 * @return the fileName
	 */
	public String getFileName() {
		return fileName;
	}

	/**
	 * @param fileName the fileName to set
	 */
	public void setFileName(String fileName) {
		this.fileName = fileName;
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
	 * This method fills a xml file with cross section data.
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
	 * Serializes the root OMElement into a XML file.
	 * 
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

			// creating a new documentelement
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
	 * This method creates the file.
	 */
	public void fillDegenerationFile() {

		initDegeneration();

		File newdirPath = new File(fileName);

		fillDegenerationFileFromHEDS(dataStructure);

		serializeTreeIntoXMLDocument(newdirPath.getAbsolutePath() + ".xml");

	}	

}

