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
package br.ufmg.dees.insane.persistence;

import java.io.File;
import java.io.IOException;
import javax.xml.XMLConstants;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.TypeInfoProvider;
import javax.xml.validation.Validator;
import javax.xml.validation.ValidatorHandler;
import org.xml.sax.ErrorHandler;
import org.xml.sax.SAXException;
import org.xml.sax.XMLReader;
import org.xml.sax.helpers.DefaultHandler;

/**
 *  This class Validates a XML file against The insane.xsd XML Schema
 *
 *@author     Luciana, adapted from http://java.sun.com/developer/EJTechTips/2005/tt1025.html
 *@created    May 26, 2007
 */
public class ValidateSAXStream {
	
	 private Schema compiledSchema;
	    
	    /** Pass the schema against which the SAX Stream needs
	     * to be validated.
	     */
	    public ValidateSAXStream(String schema) throws SAXException{
	    	SchemaFactory sf = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
	        this.compiledSchema = sf.newSchema(new File(schema));
	    }
	    
	    /**
	     * @param args the command line arguments
	     */
	    public static String validateXml(String filename) {
	        
	        try{
	            ValidateSAXStream vss = new ValidateSAXStream("insane.xsd");
	            vss.validateSAXStream(vss.getSAXReader(), filename);     
	            return "The Validation of "+filename+" is ok!";
	        }catch(Exception ex){
	        	return "Not validated! \n"+ex.getLocalizedMessage();
	        }
	    }

	    /** Validate SAXStream against the given schema. This function makes use 
	     *  of <code>ValidatorHandler</code> to validate SAX events.
	     *
	     *  @param XMLReader SAXDriver
	     *  @param String path to schema
	     *  @param String xml path to XML file
	     */
	    public void validateSAXStream(XMLReader reader, String xml) throws SAXException, IOException{
	        ValidatorHandler vh = getValidatorHandler();
	        //key is to set "ValidatorHandler" as ContentHandler for the 
	        //SAXDriver so that SAX event can be validated by this "ValidatorHandler"
	        reader.setContentHandler(vh);
	        reader.parse(xml);
	    }
	    
	    /** Return new ValidatorHandler instance.
	     *
	     * @return ValidatorHandler New ValidatorHandler instance.
	     */
	    public ValidatorHandler getValidatorHandler()throws SAXException, IOException{
	        //Schema acts as a factory to create Validator or ValidatorHandler
	        //create ValidatorHandler which is capable of validating SAX events
	        ValidatorHandler vh = compiledSchema.newValidatorHandler();
	        //set Error Hanlder for reporting errors
	        vh.setErrorHandler(new MyErrorHandler());
	        //pass the output of ValidatorHandler to registered ContentHandler
	        //vh.setContentHandler(new ContentHandlerImpl());        
	        return vh;
	    }

	    /** Return new Validator instance. 
	     *
	     *  @return Validator new Validator instance.
	     */
	    public Validator getValidator(){
	        Validator validator = compiledSchema.newValidator();
	        validator.setErrorHandler(new MyErrorHandler());
	        return validator;
	    }
	    
	    protected XMLReader getSAXReader() throws ParserConfigurationException, SAXException{
	        //create SAXReader                        
	        SAXParserFactory spf = SAXParserFactory.newInstance();
	        spf.setNamespaceAware(true);
	        return spf.newSAXParser().getXMLReader();
	    }
	    
	    public class MyErrorHandler implements org.xml.sax.ErrorHandler{
	        
	        /** Creates a new instance of MyErrorHandler */
	        public MyErrorHandler() {
	        }	        

	        public void error(org.xml.sax.SAXParseException sAXParseException) throws org.xml.sax.SAXException {
	            throw new org.xml.sax.SAXException("ERROR: " + sAXParseException.toString());
	        }

	        public void fatalError(org.xml.sax.SAXParseException sAXParseException) throws org.xml.sax.SAXException {
	        	 throw new org.xml.sax.SAXException("FATAL ERROR: " + sAXParseException.toString());
	        }

	        public void warning(org.xml.sax.SAXParseException sAXParseException) throws org.xml.sax.SAXException {
	        	 throw new org.xml.sax.SAXException("WARNING: " + sAXParseException.toString());
	        }
	        
	    }


}
