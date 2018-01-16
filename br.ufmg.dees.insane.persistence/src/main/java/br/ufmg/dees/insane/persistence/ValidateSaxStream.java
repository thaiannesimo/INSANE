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
import java.io.IOException;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParserFactory;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import javax.xml.validation.ValidatorHandler;

import org.xml.sax.SAXException;
import org.xml.sax.XMLReader;

/**
 * This class Validates a XML file against The insane.xsd XML Schema.
 * @author Luciana Camara, adapted from http://java.sun.com/developer/EJTechTips/2005/tt1025.html
 * @since May 26, 2007
 */
public class ValidateSaxStream {

  private final Schema compiledSchema;

  /**
   * Passes the schema against which the SAX Stream needs to be validated.
   * @param schema the schema
   * @throws SAXException A SAXException can be thrown
   */
  public ValidateSaxStream(String schema) throws SAXException {
    // SchemaFactory sf =
    // SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
    SchemaFactory sf = SchemaFactory.newInstance("http://www.w3.org/2001/XMLSchema");
    this.compiledSchema = sf.newSchema(new File(schema));
  }

  /**
   * Validates Xml.
   * @param filename the command line arguments
   * @return a message
   */
  public static String validateXml(String filename) {
    try {
      String s = "insane.xsd";
      ValidateSaxStream vss = new ValidateSaxStream(s);
      vss.validateSaxStream(vss.getSaxReader(), filename);
      return "The Validation of " + filename + " is ok!";
    } catch (Exception ex) {
      return "Not validated! \n" + ex.getLocalizedMessage();
    }
  }

  /**
   * Validate Xml Heds.
   * @param filename the command line arguments
   * @return a message
   */
  public static String validateXmlHeds(String filename) {
    try {
      String s = "insaneHEDS.xsd";
      ValidateSaxStream vss = new ValidateSaxStream(s);
      vss.validateSaxStream(vss.getSaxReader(), filename);
      return "The Validation of " + filename + " is ok!";
    } catch (Exception ex) {
      return "Not validated! \n" + ex.getLocalizedMessage();
    }
  }
  
  /**
   * Validate the xml input file containing the data model.
   * @param filename the file name
   * @return the result of the validation
   */
  public static String validateXmlDataModel(String filename) {
    try {
      String s = "insaneDataModel.xsd";
      ValidateSaxStream vss = new ValidateSaxStream(s);
      vss.validateSaxStream(vss.getSaxReader(), filename);
      return "The Validation of " + filename + " is ok!";
    } catch (Exception ex) {
      return "Not validated! \n" + ex.getLocalizedMessage();
    }
  }

  /**
   * Validates SAXStream against the given schema. This function makes use of <code>ValidatorHandler</code> to validate
   * SAX events.
   * @param reader SAXDriver
   * @param xml path to XML file
   * @throws SAXException SAXException
   * @throws IOException IOException
   */
  public void validateSaxStream(XMLReader reader, String xml) throws SAXException, IOException {
    ValidatorHandler vh = getValidatorHandler();
    // key is to set "ValidatorHandler" as ContentHandler for the
    // SAXDriver so that SAX event can be validated by this "ValidatorHandler"
    reader.setContentHandler(vh);
    reader.parse(xml);
  }

  /**
   * Returns new ValidatorHandler instance.
   * @return ValidatorHandler New ValidatorHandler instance.
   * @throws SAXException SAXException
   * @throws IOException IOException
   */
  public ValidatorHandler getValidatorHandler() throws SAXException, IOException {
    // Schema acts as a factory to create Validator or ValidatorHandler
    // create ValidatorHandler which is capable of validating SAX events
    ValidatorHandler vh = compiledSchema.newValidatorHandler();
    // set Error Handler for reporting errors
    vh.setErrorHandler(new MyErrorHandler());
    // pass the output of ValidatorHandler to registered ContentHandler
    // vh.setContentHandler(new ContentHandlerImpl());
    return vh;
  }

  /**
   * Returns new Validator instance.
   * @return Validator new Validator instance.
   */
  public Validator getValidator() {
    Validator validator = compiledSchema.newValidator();
    validator.setErrorHandler(new MyErrorHandler());
    return validator;
  }

  /**
   * Returns SAX reader.
   * @return SAX reader
   * @throws ParserConfigurationException ParserConfigurationException
   * @throws SAXException SAXException
   */
  protected XMLReader getSaxReader() throws ParserConfigurationException, SAXException {
    // create SAXReader
    SAXParserFactory spf = SAXParserFactory.newInstance();
    spf.setNamespaceAware(true);
    return spf.newSAXParser().getXMLReader();
  }

  /**
   * MyErrorHandler.
   * @author Luciana Camara
   */
  public class MyErrorHandler implements org.xml.sax.ErrorHandler {

    /**
     * Creates a new instance of MyErrorHandler.
     */
    public MyErrorHandler() {
    }

    /**
     * error.
     * @param saxParseException sAXParseException
     * @throws org.xml.sax.SAXException org.xml.sax.SAXException
     */
    public void error(org.xml.sax.SAXParseException saxParseException) throws org.xml.sax.SAXException {
      throw new org.xml.sax.SAXException("ERROR: " + saxParseException.toString());
    }

    /**
     * fatalError.
     * @param saxParseException sAXParseException
     * @throws org.xml.sax.SAXException org.xml.sax.SAXException
     */
    public void fatalError(org.xml.sax.SAXParseException saxParseException) throws org.xml.sax.SAXException {
      throw new org.xml.sax.SAXException("FATAL ERROR: " + saxParseException.toString());
    }

    /**
     * warning.
     * @param saxParseException sAXParseException
     * @throws org.xml.sax.SAXException org.xml.sax.SAXException
     */
    public void warning(org.xml.sax.SAXParseException saxParseException) throws org.xml.sax.SAXException {
      throw new org.xml.sax.SAXException("WARNING: " + saxParseException.toString());
    }

  }

}