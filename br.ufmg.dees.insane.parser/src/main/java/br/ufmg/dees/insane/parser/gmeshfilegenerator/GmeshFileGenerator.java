package br.ufmg.dees.insane.parser.gmeshfilegenerator;

import br.ufmg.dees.insane.analysismodel.PlaneStressPhaseFieldStaggeredSolver;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.geometry.particlegenerator.Particle;
import br.ufmg.dees.insane.geometry.particlegenerator.ParticleGenerator;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.model.mesostructuremodel.MesoModelTags;
import br.ufmg.dees.insane.model.modeldatamanager.ParticleDataManager;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;

import java.io.FileWriter;
import java.io.IOException;
import java.sql.Date;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.LinkedList;

import javax.swing.JFileChooser;
import javax.swing.JMenuItem;

public class GmeshFileGenerator {

  public static void main(String[] args) {
    double minSieveSize = 6.3;
    double maxSieveSize = 19.0;

    double fullerExp = 0.5;
    double particleFraction = 0.2;

    double distributionFactor = 0.2;
    String particleType = ParticleGenerator.CIRCULAR;

    double matrixMeshSize = 1.0;
    double particleMeshSize = 3.0;
    
    String distributionType = ParticleGenerator.CONTINUOUS;
    
    HalfEdgeDataStructure heds = createHead();
    
    ParticleGenerator pg = new ParticleGenerator();
    pg.setMinSieveSize(minSieveSize);
    pg.setMaxSieveSize(maxSieveSize);
    pg.setDistributionType(distributionType);
    pg.setParticleType(particleType);
    pg.setFullerExp(fullerExp);
    pg.setDistributionFactor(distributionFactor);
    pg.setParticleFraction(particleFraction);
    pg.setHalfEdgeDataStructure(heds);
    
    pg.init();
    
    generateGmeshFile(pg, matrixMeshSize, particleMeshSize);
      

  }
  
  public static HalfEdgeDataStructure createHead() {

    IPoint3d pointA = new IPoint3d(0.0, 0.0, 0.0);
    Vertex vertexA = new Vertex("1", pointA);

    IPoint3d pointB = new IPoint3d(200.0, 0.0, 0.0);
    Vertex vertexB = new Vertex("2", pointB);

    IPoint3d pointC = new IPoint3d(200.0, 200.0, 0.0);
    Vertex vertexC = new Vertex("3", pointC);

    IPoint3d pointD = new IPoint3d(0.0, 200.0, 0.0);
    Vertex vertexD = new Vertex("4", pointD);

    LinkedList<Vertex> verticesList = new LinkedList<Vertex>();
    verticesList.add(vertexA);
    verticesList.add(vertexB);
    verticesList.add(vertexC);
    verticesList.add(vertexD);

    HalfEdgeDataStructure boundary = new HalfEdgeDataStructure();
    boundary.fillHalfEdgeDataStructureFromFace(verticesList, "boundary");
    boundary.setVerticesList(verticesList);
    
    
    return boundary;
  }
  
  public static void generateGmeshFile(ParticleGenerator pg, double matrixMeshSize, double particleMeshSize) {
    try {
      String path =  System.getProperty("user.home") + "\\Desktop\\file.geo";
      File file = new File(path);
      FileWriter fileWriter = new FileWriter(file);
      
      // Filling head of the file
      SimpleDateFormat formatter= new SimpleDateFormat("yyyy-MM-dd 'at' HH:mm:ss z");
      Date date = new Date(System.currentTimeMillis());
      String text = "// Gmsh project created on " + formatter.format(date) + "\n";
      fileWriter.append(text);
      fileWriter.append("SetFactory(\"OpenCASCADE\");\n");
      
      insertParticles(pg, fileWriter, particleMeshSize);
      insertBoundary(pg, fileWriter, matrixMeshSize);
      
      
      
      
      
      
      
      // Closing the file writer
      fileWriter.flush();
      fileWriter.close();
      
    } catch (IOException e) {
      // TODO Auto-generated catch block
      e.printStackTrace();
    }
  }
  
  public static void insertParticles(ParticleGenerator pg, FileWriter fileWriter, double particleMeshSize) {
    try {
      ArrayList<Particle> particles = pg.getParticleList();
      for (int i = 0; i<particles.size(); i++) {
        Particle particle = particles.get(i);
          fileWriter.append("//+ \n");
          int particleLabel = i+1;
          particle.setLabel(particleLabel);
          double xc = particle.getPosition().getX();
          double yc = particle.getPosition().getY();
          double zc = particle.getPosition().getZ();
          double radius = particle.getCharacteristicDimension();
          String text = "Circle(" + particleLabel + ") = {" + xc + ", " + yc + ", " + zc + ", " + radius + ", 0, 2*Pi};\n";
          fileWriter.append(text);
          fileWriter.append("//+ \n");
          text = "Curve Loop(" + particleLabel + ") = {" + particleLabel + "};\n";
          fileWriter.append(text);
          fileWriter.append("//+ \n");
          text = "Plane Surface(" + particleLabel + ") = {" + particleLabel + "};\n";
          fileWriter.append(text);
      }
      fileWriter.append("//+ \n");
      String text = "Characteristic Length {";
      for (int i = 0; i<particles.size(); i++) {
        Particle particle = particles.get(i);
        text += particle.getLabel() + ",";
      }
      text = text.substring(0,text.length()-1);
      text += "} = " + particleMeshSize + ";\n";
      fileWriter.append(text);
    } catch (IOException e) {
        // TODO Auto-generated catch block
        e.printStackTrace();
    }
  }
  
  public static void insertBoundary(ParticleGenerator pg, FileWriter fileWriter, double matrixMeshSize) {
    LinkedList<Vertex> vertexes = pg.getHalfEdgeDataStructure().getVerticesList();
    try {
      fileWriter.append("// Filling the boundary \n");
    
      // Inserting vertexes
      for (int i = 0; i < vertexes.size(); i++) {
        Vertex vertex = vertexes.get(i);
        String vertexId = "" + (i + pg.getParticleList().size() + 1);
        vertex.setId(vertexId);
          fileWriter.append("//+ \n");
          String text = "Point(" + vertex.getId() + ") = {" + vertex.getCoords().getX() + 
              ", " + vertex.getCoords().getY() + ", " + vertex.getCoords().getZ() + ", " + matrixMeshSize + "};";
          fileWriter.append(text + "\n");
        }
      
      // Inserting lines
      ArrayList<Edge> edges = pg.getHalfEdgeDataStructure().getBoundaryEdges();
      for (int i = 0; i < edges.size(); i++) {
        String lineId = "" + (i + pg.getParticleList().size() + 1);
        Edge edge = edges.get(i);
        edge.setId(lineId);
        String initialNode = edge.getVStart().getId();
        String finalNode = edge.getVEnd().getId();
        
        fileWriter.append("//+ \n");
        String text = "Line(" + lineId + ") = {" + initialNode + ", " + finalNode + "};";
        fileWriter.append(text + "\n");
      }
      
      // Curve loop of the boundary
      fileWriter.append("//+ \n");
      String text = "Curve Loop(" + (pg.getParticleList().size() + 1) + ") = {";
      fileWriter.append(text);
      text = "";
      for (int i = 0; i < edges.size(); i++) {
        text += edges.get(i).getId() + ",";
      }
      text = text.substring(0, text.length()-1);
      text += "};\n";
      fileWriter.append(text);
      
      // Plane surface of the boundary
      fileWriter.append("//+ \n");
      text = "Plane Surface(" + (pg.getParticleList().size() + 1) + ") = {";
      ArrayList<Particle> particles = pg.getParticleList();
      for (int i = 0; i<particles.size(); i++) {
        Particle particle = particles.get(i);
        text += particle.getLabel() + ", ";
      }
      text += (pg.getParticleList().size() + 1) + "};\n";
      fileWriter.append(text);
    
    } catch (IOException e) {
      // TODO Auto-generated catch block
      e.printStackTrace();
      
    }
    
    
  }
  
  
 
  

}
