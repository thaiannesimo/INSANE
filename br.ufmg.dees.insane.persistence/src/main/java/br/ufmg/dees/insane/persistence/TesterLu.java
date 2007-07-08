package br.ufmg.dees.insane.persistence;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.OutputStream;
import java.util.Iterator;

import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLOutputFactory;
import javax.xml.stream.XMLStreamReader;
import javax.xml.stream.XMLStreamWriter;

import org.apache.axiom.om.OMAbstractFactory;
import org.apache.axiom.om.OMDocument;
import org.apache.axiom.om.OMElement;
import org.apache.axiom.om.OMFactory;
import org.apache.axiom.om.OMNode;
import org.apache.axiom.om.impl.builder.StAXOMBuilder;


public class TesterLu {
	public static void main(String[] args) {
		 //String fileName="kelson1_xsd";
		//String fileName="FlexPuraEquilQ8EPlast_xsd";
		//String fileName="cow8een"; //(invalid element class)
		//		String fileName="bfs64esa"; //(demorou uns 10min)
		//		String fileName="laq8ci"; //(demorou mais de 10min - uns 20.....)
		 //String fileName="q816esaci"; // demorou uns 5min
		// vigaPlaneStressQ8I3X3_XSD.xml // demorou 43seg
		// T62ESACI.xml          // demorou 7seg
		//		 MZC25ESA-SP.xml // demorou 11seg
		//		 MZC1EEN.xml // demorou 3.3seg PerfPlastClassica_xsd
		//		 PerfPlastClassica_xsd.xml // demorou mais de 15min e parei.
		
        /*try{
        	Solver_XSD_WS.solveInsane(fileName);
        	 System.out.println("File: "+fileName+" solved! ");
        }
        catch (Exception e) {
        	System.out.println("Could not solve the File: "+fileName+" \n ");
        	System.out.println(e.getMessage());
		}
       
		// This code validates a xml file
		 String fileName="FlexPuraEquilQ8EPlast_xsd.xml";
        String valRes = ValidateSAXStream.validateXml(fileName);
        System.out.println(valRes);
        */
		//serializeTreeIntoXMLDocument();
		try{
		String figFileName="modelkelson.png";
		String xmlName="kelson1_xsd";
		//String fleName="kelson1_xsd-LoadComb1.isn";
		GenerateIsnNotSolved.generateISN(xmlName,"results/"+xmlName+".isn");
	}
		 catch (Exception e) {
	        	System.out.println("Could generate isn file: ");
	        	System.out.println(e.getMessage());
			}
		
	}
	public static void serializeTreeIntoXMLDocument() {		
		try {		
			// preparing to write the file 
			OutputStream os = new FileOutputStream("test.xml");
			XMLOutputFactory outputFactory = XMLOutputFactory.newInstance();
			XMLStreamWriter writer = outputFactory.createXMLStreamWriter(os);
			// creating a factory 
			OMFactory fac = OMAbstractFactory.getOMFactory();

			// creating a new documentelement
			OMDocument doc= fac.createOMDocument();	 

			//	 filling the document (xml header)
			doc.setXMLVersion("1.0");
			doc.setCharsetEncoding("UTF-8");
			doc.setOMDocumentElement(readXmlFile("kelson1_xsd.xml")); 
			// start to write the document
			// write the root element
			doc.serialize(os);
			doc.getOMDocumentElement().serializeAndConsume(writer);
			Iterator it = doc.getOMDocumentElement().getChildren();
					while(it.hasNext()) {
						OMNode omNode = (OMNode) it.next();
						omNode.serializeAndConsume(writer);
					}

			// close the file
			os.flush();
			os.close();	
		}
		catch (Exception e) {
			System.out.println("Problem serializing The Insane OMElement ");
			System.out.println(e.getLocalizedMessage());
			System.exit(1);
		}
		
		
	}// end of serializeTreeIntoXMLDocument
	public static OMElement readXmlFile(String filename) throws Exception{    	
//		create the parser
		XMLStreamReader parser;
		try {
			// Validates The XML file
			String validationMsg = ValidateSAXStream.validateXml(filename);
			if (validationMsg.startsWith("Not validated!")) throw new Exception(validationMsg);
			parser = XMLInputFactory.newInstance().createXMLStreamReader(new FileInputStream(filename)); 

			//		create the builder
			StAXOMBuilder builder = new StAXOMBuilder(parser);	
			/* todo: discover how to use schema with this parser
				//			load a W3C XML Schema
				Schema schema = schemaFac.newSchema(new File("myschema.xsd")); 
			 */

			// create the document element to send to the webservice (read from the file)!
			OMElement elem =  builder.getDocumentElement();
			return elem;
		}
		catch (Exception e) {
			throw new Exception(e.getLocalizedMessage());
		}
	}// end of readXmlFile
}
