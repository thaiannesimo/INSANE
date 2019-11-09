/**
 * 
 */

package com.github.grlapo.gmshtoinsane.persistence;

import com.github.grlapo.gmshtoinsane.model.Edge;
import com.github.grlapo.gmshtoinsane.model.Element;
import com.github.grlapo.gmshtoinsane.model.Mesh;
import com.github.grlapo.gmshtoinsane.model.Vertex;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;
import java.util.ListIterator;
import java.util.StringTokenizer;

import javax.xml.stream.XMLOutputFactory;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamWriter;

/**
 * The class {@link Persistence} is responsible for the persistence of 
 * data. It manages the process of reading an input file and filling 
 * the mesh model, and the process of reading the mesh model and 
 * filling the output file.
 * 
 * @author Lapo Gori
 * @since october 2017
 *
 */
public class Persistence {

  /**
   * A {@link String} object defining the directory of the input and output file.
   */
  private String directory;
  
  /**
   * A {@link String} object defining the name of the input file.
   */
  private String inputFileName;
  
  /**
   * The model of a mesh.
   */
  private Mesh meshModel;
  
  public static final String NEW_LINE = "\n";
  
  public static final String SPACE = "    ";
  
  /**
   * Instantiates the class {@link Persistence} and initializes 
   * its attribute meshModel and a new instance of the class {@link Mesh}.
   */
  public Persistence() {
    this.meshModel = new Mesh();
  }
  
  /**
   * Read the informed instance of the class {@link File} and fills the mesh 
   * model, an instance of the class {@link Mesh}.
   * @param file an instance of the class {@link File}
   */
  public void fillMeshModelFromFile(File file) {
    
    this.directory = file.getParent();
    this.inputFileName = file.getName();
    
    try {
      BufferedReader bufferedReader = this.getBufferedReader(file);
      
      String line;
      
      do {
        line = bufferedReader.readLine();
        
        if (line != null && line.equals("$Nodes")) {
          this.fillVerticesSetFromFile(bufferedReader);
        }
        
        if (line != null && line.equals("$Elements")) {
          this.fillElementsSetAndEdgesSetFromFile(bufferedReader);
        }
        
      } while (line != null);
      
      bufferedReader.close();
      
    } catch (IOException e) {
      e.printStackTrace();
    }
    
  }
  
  /**
   * Converts the input file in an instance of the class {@link BufferedReader}.
   * @param file an instance of the class {@link File}
   * @return an instance of the class {@link BufferedReader}
   * @throws FileNotFoundException exception for file not found case
   */
  private BufferedReader getBufferedReader(File file) throws FileNotFoundException {
    
    InputStream inputStream = new FileInputStream(file);
    InputStreamReader inputStreamReader = new InputStreamReader(inputStream, 
        StandardCharsets.UTF_8);
    BufferedReader bufferedReader = new BufferedReader(inputStreamReader);
    
    return bufferedReader;
  }
  
  /**
   * Reads the part of the input file containing the vertices informations and 
   * fills the vertices set of the mesh model.
   * @param bufferedReader an instance of the class {@link BufferedReader}
   */
  private void fillVerticesSetFromFile(BufferedReader bufferedReader) {
    
    try {
      String line = bufferedReader.readLine();
      
      int numberOfVertices = Integer.parseInt(line.trim());
      for (int i = 0; i < numberOfVertices; i++) {
        
        StringTokenizer stk = new StringTokenizer(bufferedReader.readLine(), " ");
        String label = stk.nextToken();
        String coordX = stk.nextToken();
        String coordY = stk.nextToken();
        String coordZ = stk.nextToken();
        
        Vertex vertex = new Vertex(label);
        vertex.setCoordX(Double.parseDouble(coordX));
        vertex.setCoordY(Double.parseDouble(coordY));
        vertex.setCoordZ(Double.parseDouble(coordZ));
        
        this.meshModel.addVertex(vertex);
        
      }
      
    } catch (IOException e) {
      e.printStackTrace();
    }
    
  }
  
  /**
   * Reads the part of the input file containing the elements informations and fills 
   * both the elements and edges sets of the mesh model.
   * @param bufferedReader an instance of the class {@link BufferedReader}
   */
  private void fillElementsSetAndEdgesSetFromFile(BufferedReader bufferedReader) {
    
    try {
      String line = bufferedReader.readLine();
      
      int numberOfElements = Integer.parseInt(line.trim());
      for (int i = 0; i < numberOfElements; i++) {
        
        StringTokenizer stk = new StringTokenizer(bufferedReader.readLine(), " ");
        String label = stk.nextToken();
        String elementType = stk.nextToken();
        
        if (elementType.equals("2")) { //Three nodes triangle
          int numberOfTags = Integer.parseInt(stk.nextToken());
          for (int j = 0; j < numberOfTags; j++) {
            //TODO does nothing at the moment
            stk.nextToken();
          }
          Vertex firstVertex = this.meshModel.getVertex(stk.nextToken());
          Vertex secondVertex = this.meshModel.getVertex(stk.nextToken());
          Vertex thirdVertex = this.meshModel.getVertex(stk.nextToken());
 
          Element element = new Element();
          element.setLabel(label);
          
          Edge firstEdge = new Edge(firstVertex, secondVertex);
          if (this.meshModel.getEdges().contains(firstEdge)) {
            element.addEdge(this.meshModel.getEdge(firstEdge.getLabel()));
          } else {
            element.addEdge(firstEdge);
            this.meshModel.addEdge(firstEdge);
          }
          
          Edge secondEdge = new Edge(secondVertex, thirdVertex);
          if (this.meshModel.getEdges().contains(secondEdge)) {
            element.addEdge(this.meshModel.getEdge(secondEdge.getLabel()));
          } else {
            element.addEdge(secondEdge);
            this.meshModel.addEdge(secondEdge);
          }
          
          Edge thirdEdge = new Edge(thirdVertex, firstVertex);
          if (this.meshModel.getEdges().contains(thirdEdge)) {
            element.addEdge(this.meshModel.getEdge(thirdEdge.getLabel()));
          } else {
            element.addEdge(thirdEdge);
            this.meshModel.addEdge(thirdEdge);
          } 
          this.meshModel.addElement(element);
          
        } else if (elementType.equals("3")) { //Four nodes quadrangle
          int numberOfTags = Integer.parseInt(stk.nextToken());
          for (int j = 0; j < numberOfTags; j++) {
            //TODO does nothing at the moment
            stk.nextToken();
          }
          Vertex firstVertex = this.meshModel.getVertex(stk.nextToken());
          Vertex secondVertex = this.meshModel.getVertex(stk.nextToken());
          Vertex thirdVertex = this.meshModel.getVertex(stk.nextToken());
          Vertex fourthVertex = this.meshModel.getVertex(stk.nextToken());
 
          Element element = new Element();
          element.setLabel(label);
          
          Edge firstEdge = new Edge(firstVertex, secondVertex);
          if (this.meshModel.getEdges().contains(firstEdge)) {
            element.addEdge(this.meshModel.getEdge(firstEdge.getLabel()));
          } else {
            element.addEdge(firstEdge);
            this.meshModel.addEdge(firstEdge);
          }
          
          Edge secondEdge = new Edge(secondVertex, thirdVertex);
          if (this.meshModel.getEdges().contains(secondEdge)) {
            element.addEdge(this.meshModel.getEdge(secondEdge.getLabel()));
          } else {
            element.addEdge(secondEdge);
            this.meshModel.addEdge(secondEdge);
          }
          
          Edge thirdEdge = new Edge(thirdVertex, fourthVertex);
          if (this.meshModel.getEdges().contains(thirdEdge)) {
            element.addEdge(this.meshModel.getEdge(thirdEdge.getLabel()));
          } else {
            element.addEdge(thirdEdge);
            this.meshModel.addEdge(thirdEdge);
          } 
          
          Edge fourthEdge = new Edge(fourthVertex, firstVertex);
          if (this.meshModel.getEdges().contains(fourthEdge)) {
            element.addEdge(this.meshModel.getEdge(fourthEdge.getLabel()));
          } else {
            element.addEdge(fourthEdge);
            this.meshModel.addEdge(fourthEdge);
          } 
          this.meshModel.addElement(element);
        }
        
      }
    } catch (IOException e) {
      e.printStackTrace();
    }
  }
  
  /**
   * Fill the .imesh file.
   */
  public File fillInsaneMeshFileFromModel() {
    
    String outputFileName = this.inputFileName.replace(".msh", ".imesh");
    File outputFile = new File(directory, outputFileName);
    XMLOutputFactory xmlOutputFacotory = XMLOutputFactory.newInstance();
    try {
      XMLStreamWriter xmlw = xmlOutputFacotory
          .createXMLStreamWriter(new FileOutputStream(outputFile));
      
      xmlw.writeStartDocument();
      xmlw.writeCharacters(NEW_LINE);
      
      //The root element
      xmlw.writeStartElement("InsaneHEDS");
      xmlw.writeDefaultNamespace("http://www.dees.ufmg.br");
      xmlw.writeNamespace("xsi", "http://www.w3.org/2001/XMLSchema-instance");
      xmlw.writeAttribute("xsi:schemaLocation", "http://www.dees.ufmg.br insaneHEDS.xsd");
      xmlw.writeCharacters(NEW_LINE);
      
      xmlw.writeCharacters(SPACE);
      xmlw.writeStartElement("DataStructure");
      xmlw.writeAttribute("name", this.inputFileName);
      xmlw.writeCharacters(NEW_LINE);
      
      //Writing the <VertexList>
      xmlw.writeCharacters(SPACE);
      xmlw.writeCharacters(SPACE);
      xmlw.writeStartElement("VertexList");
      xmlw.writeCharacters(NEW_LINE);
      
      Iterator<Vertex> vertices = this.meshModel.getVertices().iterator();
      while (vertices.hasNext()) {
        Vertex vertex = vertices.next();
        xmlw.writeCharacters(SPACE);
        xmlw.writeCharacters(SPACE);
        xmlw.writeCharacters(SPACE);
        //Writing the <Vertex>
        xmlw.writeStartElement("Vertex");
        xmlw.writeAttribute("label", vertex.getLabel());
        xmlw.writeCharacters(NEW_LINE);
        
        xmlw.writeCharacters(SPACE);
        xmlw.writeCharacters(SPACE);
        xmlw.writeCharacters(SPACE);
        xmlw.writeCharacters(SPACE);
        xmlw.writeStartElement("Coord");
        xmlw.writeCharacters(String.valueOf(vertex.getCoordX()) + " " 
            + String.valueOf(vertex.getCoordY()) + " " + String.valueOf(vertex.getCoordZ()));
        //End the <Coord>
        xmlw.writeEndElement();
        xmlw.writeCharacters(NEW_LINE);
        //End the <Vertex>
        xmlw.writeCharacters(SPACE);
        xmlw.writeCharacters(SPACE);
        xmlw.writeCharacters(SPACE);
        xmlw.writeEndElement();
        xmlw.writeCharacters(NEW_LINE);
      }
      //End the <VertexList>
      xmlw.writeCharacters(SPACE);
      xmlw.writeCharacters(SPACE);
      xmlw.writeEndElement();
      xmlw.writeCharacters(NEW_LINE);
      
      //Writing the <EdgeList>
      xmlw.writeCharacters(SPACE);
      xmlw.writeCharacters(SPACE);
      xmlw.writeStartElement("EdgeList");
      xmlw.writeCharacters(NEW_LINE);
      
      Iterator<Edge> edges = this.meshModel.getEdges().iterator();
      while (edges.hasNext()) {
        Edge edge = edges.next();
        xmlw.writeCharacters(SPACE);
        xmlw.writeCharacters(SPACE);
        xmlw.writeCharacters(SPACE);
        //Writing the <Edge>
        xmlw.writeStartElement("Edge");
        xmlw.writeAttribute("label", edge.getLabel());
        xmlw.writeCharacters(NEW_LINE);
        
        xmlw.writeCharacters(SPACE);
        xmlw.writeCharacters(SPACE);
        xmlw.writeCharacters(SPACE);
        xmlw.writeCharacters(SPACE);
        //Writing the <VertexIncidence>
        xmlw.writeStartElement("VertexIncidence");
        xmlw.writeCharacters(edge.getFirstVertex().getLabel() + " " 
            + edge.getSecondVertex().getLabel());
        //End the <VertexIncidence>
        xmlw.writeEndElement();
        xmlw.writeCharacters(NEW_LINE);
        
        xmlw.writeCharacters(SPACE);
        xmlw.writeCharacters(SPACE);
        xmlw.writeCharacters(SPACE);
        xmlw.writeCharacters(SPACE);
        //Write the <Shape>
        xmlw.writeStartElement("Shape");
        xmlw.writeCharacters("Edge");
        //End the <Shape>
        xmlw.writeEndElement();
        xmlw.writeCharacters(NEW_LINE);
        
        //End the <Edge>
        xmlw.writeCharacters(SPACE);
        xmlw.writeCharacters(SPACE);
        xmlw.writeCharacters(SPACE);
        xmlw.writeEndElement();
        xmlw.writeCharacters(NEW_LINE);
      }
      
      //End the <EdgeList>
      xmlw.writeCharacters(SPACE);
      xmlw.writeCharacters(SPACE);
      xmlw.writeEndElement();
      xmlw.writeCharacters(NEW_LINE);
      
      //Writing the <FaceList>
      xmlw.writeCharacters(SPACE);
      xmlw.writeCharacters(SPACE);
      xmlw.writeStartElement("FaceList");
      xmlw.writeCharacters(NEW_LINE);
      
      Iterator<Element> elements = this.meshModel.getElements().iterator();
      while (elements.hasNext()) {
        Element element = elements.next();
        xmlw.writeCharacters(SPACE);
        xmlw.writeCharacters(SPACE);
        xmlw.writeCharacters(SPACE);
        //Writing the <Face>
        xmlw.writeStartElement("Face");
        xmlw.writeAttribute("label", element.getLabel());
        xmlw.writeCharacters(NEW_LINE);
        
        xmlw.writeCharacters(SPACE);
        xmlw.writeCharacters(SPACE);
        xmlw.writeCharacters(SPACE);
        xmlw.writeCharacters(SPACE);
        //Writing the <EdgeIncidence>
        xmlw.writeStartElement("EdgeIncidence");
        String aux = "";
        ListIterator<Edge> edgesListIterator = element.getEdgesList().listIterator();
        while (edgesListIterator.hasNext()) {
          String label = edgesListIterator.next().getLabel();
          aux += label + " ";
        }
        aux.trim();
        xmlw.writeCharacters(aux);
//        xmlw.writeCharacters(element.getEdgesList().get(0).getLabel() + " "
//            + element.getEdgesList().get(1).getLabel() + " "
//            + element.getEdgesList().get(2).getLabel());
        //End the <EdgeIncidence>
        xmlw.writeEndElement();
        xmlw.writeCharacters(NEW_LINE);
        
        //End the <Edge>
        xmlw.writeCharacters(SPACE);
        xmlw.writeCharacters(SPACE);
        xmlw.writeCharacters(SPACE);
        xmlw.writeEndElement();
        xmlw.writeCharacters(NEW_LINE);
      }
      
      //End the <FaceList>
      xmlw.writeCharacters(SPACE);
      xmlw.writeCharacters(SPACE);
      xmlw.writeEndElement();
      xmlw.writeCharacters(NEW_LINE);
      
      //End the <DataStructure>
      xmlw.writeCharacters(SPACE);
      xmlw.writeEndElement();
      xmlw.writeCharacters(NEW_LINE);
      
      //End the <InsaneHEDS>
      xmlw.writeEndElement();
      
      // End the XML document
      xmlw.writeEndDocument();

      // Close the XMLStreamWriter to free up resources
      xmlw.close();
      
      System.out.println("Mesh from the file ''" + inputFileName + "'' generated");
      
    } catch (FileNotFoundException | XMLStreamException e) {
      e.printStackTrace();
    }
    
    return outputFile;
    
  }
  
}
