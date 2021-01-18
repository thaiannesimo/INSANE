package br.ufmg.dees.insane.parser.transcriptor;

import br.ufmg.dees.insane.parser.transcriptor.mesh.MeshEdgeTranscription;
import br.ufmg.dees.insane.parser.transcriptor.mesh.MeshFaceTranscription;
import br.ufmg.dees.insane.parser.transcriptor.mesh.MeshNodeTranscription;
import br.ufmg.dees.insane.parser.transcriptor.mesh.TranscriptionMesh;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * Class responsible for writing a file with information from the mesh of Gmsh. 
 * @author Rafael Bayao
 * @since 23/11/2020
 */
public class XmlWritterGmshToMesh {
  
  private TranscriptionMesh model;
  private String fileName;
  
  /**
   * The constructor of this class.
   * @param fileName fileName
   */
  public XmlWritterGmshToMesh(String fileName) {
    this.fileName = fileName;
  }
  
  /**
   * fillXmlFromMesh method.
   * @throws IOException e
   */
  public void fillXmlFromMesh() throws IOException {
    
    File exitFile = new File(fileName);
    
    PrintWriter text = new PrintWriter(new BufferedWriter(new FileWriter(exitFile)));
    
    text.println("<?xml version='1.0' encoding='utf-8'?>");
    text.println("<InsaneHEDS xmlns='http://www.dees.ufmg.br' xmlns:xsi='http://www.w3.org/2001/XMLSchema-instance' xsi:schemaLocation='http://www.dees.ufmg.br insane.xsd'>\n");
    text.println("\t<DataStructure name=\"" + model.getMeshName() + "\">");
    text.println("\t\t<VertexList>");
    for (MeshNodeTranscription node : model.getNodes()) {
      text.println("\t\t\t<Vertex label=\"" + node.getIdGmsh() + "\">");
      text.println("\t\t\t\t<Coord>" + node.getX() + " " + node.getY() + " " + node.getZ() + "</Coord>");
      text.println("\t\t\t</Vertex>");
    }
    text.println("\t\t</VertexList>");
    text.println("\t\t<EdgeList>");
    for (MeshEdgeTranscription edge : model.getEdges()) {
      text.println("\t\t\t<Edge label=\"" + edge.getIdGmsh() + "\">");
      text.println("\t\t\t\t<VertexIncidence>" + edge.getNode1() + " " + edge.getNode2() + "</VertexIncidence>");
      text.println("\t\t\t\t<Shape>Edge</Shape>");
      text.println("\t\t\t</Edge>");
    }
    text.println("\t\t</EdgeList>");
    text.println("\t\t<FaceList>");
    int counter = 1;
    for (MeshFaceTranscription face : model.getFace()) {
      text.println("\t\t\t<Face label=\"" + counter + "\">");
      text.println("\t\t\t\t<EdgeIncidence>" + face.printEdges() + "</EdgeIncidence>");
      text.println("\t\t\t</Face>");
      counter++;
    }
    text.println("\t\t</FaceList>");
    text.println("\t</DataStructure>");
    text.println("</InsaneHEDS>");
    text.close();
  }

  /**
   * Return the model the TranscriptionMesh.
   * @return model the TranscriptionMesh
   */
  public TranscriptionMesh getModel() {
    return model;
  }

  /**
   * Set the model the TranscriptionMesh.
   * @param model the TranscriptionMesh
   */
  public void setModel(TranscriptionMesh model) {
    this.model = model;
  }

  /**
   * Return the fileName the String.
   * @return fileName the String
   */
  public String getFileName() {
    return fileName;
  }

  /**
   * Set the fileName the String.
   * @param fileName the String
   */
  public void setFileName(String fileName) {
    this.fileName = fileName;
  }
  
}





