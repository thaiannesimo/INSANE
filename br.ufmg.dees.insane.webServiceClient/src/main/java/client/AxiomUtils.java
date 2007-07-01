/*
 *  INSANE - Interactive Structural Analysis Environment
 *
 *  Copyright (C) 2003-2006
 *  Universidade Federal de Minas Gerais
 *  Escola de Engenharia
 *  Departamento de Engenharia de Estruturas
 *
 *  Author's email :    insane@dees.ufmg.br
 *  Author's website :  http://www.dees.ufmg.br/insane
 *
 *  This program is free software; you can redistribute it and/or
 *  modify it under the terms of the GNU General Public License
 *  as published by the Free Software Foundation; either version 2
 *  of the License, or any later version.
 *
 *  This program is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with this program; if not, write to the Free Software
 *  Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
 */
package client;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.OutputStream;

import javax.activation.DataHandler;
import javax.activation.DataSource;
import javax.activation.FileDataSource;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamReader;

import org.apache.axiom.om.OMAbstractFactory;
import org.apache.axiom.om.OMDocument;
import org.apache.axiom.om.OMElement;
import org.apache.axiom.om.OMFactory;
import org.apache.axiom.om.OMNamespace;
import org.apache.axiom.om.OMText;
import org.apache.axiom.om.impl.builder.StAXOMBuilder;

/**
 *  A class with some methods to handle read/save files with axiom 
 *   
 *
 *@author     Luciana
 *@created    May 17, 2007
 *@since      24/05/2007
 */
public class AxiomUtils {
	/** save the Xml file from the root element 
	 * @param documentElement The xml file root element.
	 * @param filename The File Name that will be saved
	 * @return true if succeded, or false otherwise.
	 */
	public static boolean saveXmlFile(OMElement documentElement, String filename){
		boolean result=true;
		try {		
			// preparing to write the file 
			OutputStream os = new FileOutputStream(filename);

			// creating a factory 
			OMFactory fac = OMAbstractFactory.getOMFactory();

			// creating a new documentelement
			OMDocument doc= fac.createOMDocument();	

			//	 filling the document
			doc.setXMLVersion("1.0");
			doc.setOMDocumentElement(documentElement);

			// start to write the document
			// write the root element
			doc.serializeAndConsume(os);	
			// write the root element
			documentElement.serialize(os);

			// close the file
			os.flush();
			os.close();	
			result = true;
		}
		catch (Exception e) {
			result = false;
		}
		return result;
	}// end of saveXmlFile

	/** save the Binary file from an OMElement 
	 * @param documentElement The OMElement with the binary OMtext inside .
	 * @param filename The File Name that will be saved
	 * @return true if succeded, or false otherwise.
	 */
	public static boolean saveBinFile(OMElement documentElement, String filename){
		boolean result=true;
		try {	
			OMText binaryNode = (OMText) documentElement.getFirstOMChild();
			binaryNode.setBinary(true);

			//Extracting the data and saving
			DataHandler actualDH=(DataHandler) binaryNode.getDataHandler();   	   

			//DataSource ds = new inp
			FileOutputStream imageOutStream = new FileOutputStream(filename);
			actualDH.writeTo(imageOutStream);

			result = true;
		}
		catch (Exception e) {
			result =false;
		}   		
		return result;
	}// end of saveBinFile
	
	/** save the Binary file from an OMElement with the name of its datahandler
	 * @param documentElement The OMElement with the binary OMtext inside .
	 * @return the name of the file saved, empty if happens an error
	 */
	public String saveBinFile(OMElement documentElement){
		String result="";
		try {	
			OMText binaryNode = (OMText) documentElement.getFirstOMChild();
			binaryNode.setBinary(true);

			//Extracting the data and saving
			DataHandler actualDH=(DataHandler) binaryNode.getDataHandler();   	   
			
			// Getting the file name
			String filename = actualDH.getName();

			//DataSource ds = new inp
			FileOutputStream binOutStream = new FileOutputStream(filename);
			actualDH.writeTo(binOutStream);

			result = filename;
		}
		catch (Exception e) {
			result ="";
		}   		
		return result;
	}// end of saveBinFile

	/** read the binary file and return an element with the binary omtext inside 
	 * @param filename The File Name that will be read
	 * @return An element with the binary omtext inside 
	 */
	public static OMElement readBinFile(String filename){

		try {		
			OMFactory fac = OMAbstractFactory.getOMFactory();
//			creating a namespace
			OMNamespace omNs = fac.createOMNamespace("http://www.dees.ufmg.br", "ns");

			OMElement imageElement = fac.createOMElement(getShortFileName(filename), omNs);

			// Creating the Data Handler for the bin file.    	        
			DataSource dataSource = new FileDataSource(new File(filename));
			DataHandler dataHandler = new DataHandler(dataSource);

			//create an OMText node with the above DataHandler 
			OMText textData = fac.createOMText(dataHandler, false);
			imageElement.addChild(textData);
			return imageElement;
		}
		catch (Exception e) {
			return null;
		}
	}// end of readBinFile


	/** read the root element from a xml file 
	 * @param filename The File Name that will be read
	 * @return The xml file root element
	 */
	public static OMElement readXmlFile(String filename){
//		create the parser
		XMLStreamReader parser;
		try {
			parser = XMLInputFactory.newInstance().createXMLStreamReader(new FileInputStream(filename)); 

			//		create the builder
			StAXOMBuilder builder = new StAXOMBuilder(parser);			

			// create the document element to send to the webservice (read from the file)!
			OMElement elem =  builder.getDocumentElement();
			return elem;
		}
		catch (Exception e) {
			return null;
		}

	}// end of readXmlFile

	public static String getShortFileName(String fullFileName){
		String shortName=fullFileName.substring(fullFileName.lastIndexOf(File.separator)+1,fullFileName.length());		
		return shortName;
	}
}
