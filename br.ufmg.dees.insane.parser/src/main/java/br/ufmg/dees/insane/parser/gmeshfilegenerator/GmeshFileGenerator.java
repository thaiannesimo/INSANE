package br.ufmg.dees.insane.parser.gmeshfilegenerator;

import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;

import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.parser.gmeshToXml.SetUpXMLFile;
import br.ufmg.dees.insane.parser.parserRVE.RVE;
import br.ufmg.dees.insane.geometry.particlegenerator.Particle;
import br.ufmg.dees.insane.geometry.particlegenerator.ParticleGenerator;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.Date;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.LinkedList;

public class GmeshFileGenerator {
  
  // Distribution types (grading curve type)
  public static final String SIGMA_X = "SigmaX";
  public static final String SIGMA_Y = "SigmaY";
  public static final String SIGMA_XY = "SigmaXY";
  public static final String SIGMA_YX = "SigmaYX";
  
 
  public static void generateGmeshFile(RVE rve, SetUpXMLFile setup, String path, String test) {
    
    try {
      
      File file = new File(path);
      FileWriter fileWriter = new FileWriter(file);
      String tagDegAgregate ="Degeneration: " + setup.getAgregateDegLabel();
      String tagDegItz ="Degeneration: " + setup.getItzDegLabel();
      String tagDegMatrix ="Degeneration: " + setup.getMatrixDegLabel();
      
      // Filling head of the file
      SimpleDateFormat formatter= new SimpleDateFormat("yyyy-MM-dd 'at' HH:mm:ss z");
      Date date = new Date(System.currentTimeMillis());
      String text = "// Gmsh project created on " + formatter.format(date) + "\n";
      fileWriter.append(text);
      fileWriter.append("SetFactory(\"OpenCASCADE\");\n \n");
      
      // Defining the initial variables of the script
      fileWriter.append("//Defining Model Variables;\n");
      fileWriter.append("itz_t = " + rve.getItzThickness() + "; ");
      fileWriter.append("dmed = " + (rve.getMaxAggregateSize()+rve.getMinAggregateSize())*0.5+ "; \n");
      fileWriter.append("l_evr = " + rve.getEvr_size()+ "; ");
      fileWriter.append("mesh_itz = " + rve.getItzMeshSize()+ "; \n"); 
      fileWriter.append("mesh_p = dmed/" + Double.toString(5)+ "; ");
      fileWriter.append("mesh_m = l_evr/" + Double.toString(5)+ "; \n \n");
      
      // Insertion of geometric elements
      insertParticles(rve, fileWriter);
      insertParticlesITZ(rve, fileWriter);
      insertBoundary(rve, fileWriter);
      
      // Definition of element sizes
      
      
      // Insertion of physical groups
      insertPhysicalGroupSurface(rve.getAgregatesIdList(),fileWriter, tagDegAgregate);
      insertPhysicalGroupSurface(rve.getItzIdList(), fileWriter, tagDegItz);
      insertPhysicalGroupSurface(Integer.toString(rve.getNumberOfParticles()*2+1), fileWriter, tagDegMatrix);
      
      insertPhysicalGroupBoundaryConditions(fileWriter, rve, test);
      insertPhysicalGroupEVRLoad(fileWriter, rve, test, setup);
      
      fileWriter.append("Mesh.MeshSizeExtendFromBoundary =" +  0 + "; \n");
      fileWriter.append("Mesh.MeshSizeFromPoints =" + 0 + ";\n");
      fileWriter.append("Mesh.MeshSizeFromCurvature =" + 0 + "; \n");
      fileWriter.append("Mesh.Algorithm ="+ 5 + ";");
      
      // Closing the file writer
      fileWriter.flush();
      fileWriter.close();
      
    } catch (IOException e) {
      // TODO Auto-generated catch block
      e.printStackTrace();
    }
  }
  
  public static void insertPhysicalGroupEVRLoad(FileWriter fileWriter, RVE rve, String test, SetUpXMLFile setup) {
    
    int ref = rve.getNumberOfParticles()*2;
    String nodeControl = "";
    String loadTag = "";
    String controlTag = "";
    
    switch (test) {
      case GmeshFileGenerator.SIGMA_X:
        nodeControl = Integer.toString(ref + 4);
        loadTag = "NodeLoad: " + setup.getNodeLoad() + " 0.0";
        controlTag = "NodeControl: x " + setup.getLoadFactor();
        break;
    }
    
    insertPhysicalGroupPoint(nodeControl, fileWriter, loadTag);
    insertPhysicalGroupPoint(nodeControl, fileWriter, controlTag);
    
  }
  
  public static void insertPhysicalGroupBoundaryConditions(FileWriter fileWriter, RVE rve, String test) {
    
    int ref = rve.getNumberOfParticles()*2;
    String[] tagRest = new String[3];
    String[][] idNodes = new String[2][2];
    String[] idNodesMdof = new String[2];
    String[][] idCurves = new String[2][2];
    String masterDofTag= "";
    tagRest[2] = "Restraints: false false true";
    
    switch (test) {
      
      case GmeshFileGenerator.SIGMA_X:
        
        // Condi��es de contorno nodal
        idNodes[0][0] = Integer.toString((ref+1));
        idNodes[0][1] = Integer.toString((ref+7));
        idNodes[1][0] = Integer.toString((ref+8));
        
        idNodesMdof[0] = Integer.toString((ref+3));
        idNodesMdof[1] = Integer.toString((ref+5));
        
        
        idCurves[0][0] = Integer.toString(ref+7);
        idCurves[0][1] = Integer.toString(ref+8);
        idCurves[1][0] = Integer.toString(ref+3);
        idCurves[1][1] = Integer.toString(ref+4);
        
        tagRest[0] = "Restraints: true false true"; 
        tagRest[1] = "Restraints: true true true";
        
        masterDofTag = "MasterDOFs: " + (ref+4) + " false false";
        
        break;
        
      case GmeshFileGenerator.SIGMA_Y:
        
        // Condi��es de contorno nodal
        idNodes[0][0] = Integer.toString((ref+1));
        idNodes[0][1] = Integer.toString((ref+3));
        idNodes[1][0] = Integer.toString((ref+2));
        
        idNodesMdof[0] = Integer.toString((ref+5));
        idNodesMdof[1] = Integer.toString((ref+7));
        
        
        idCurves[0][0] = Integer.toString(ref+1);
        idCurves[0][1] = Integer.toString(ref+2);
        idCurves[1][0] = Integer.toString(ref+5);
        idCurves[1][1] = Integer.toString(ref+6);
        
        tagRest[0] = "Restraints: false true true"; 
        tagRest[1] = "Restraints: true true true";
        
        masterDofTag = "MasterDOFs: false " + (ref+6) + " false";
        break;
      
      case GmeshFileGenerator.SIGMA_XY:
        
        idNodes[0][0] = Integer.toString((ref+5));
        idNodes[0][1] = Integer.toString((ref+7));
        idNodes[1][0] = Integer.toString((ref+6));
        
        idCurves[0][0] = Integer.toString(ref+5);
        idCurves[0][1] = Integer.toString(ref+6);
        
        tagRest[0] = "Restraints: false true true";
        
        insertPhysicalGroupPoint(idNodes[0], fileWriter, tagRest[0]);
        insertPhysicalGroupPoint(idNodes[1][0], fileWriter, tagRest[0]);
        insertPhysicalGroupCurve(idCurves[0], fileWriter, tagRest[0]);
        
        
     // Condi��es de contorno nodal
        idNodes[0][0] = Integer.toString((ref+1));
        idNodes[0][1] = Integer.toString((ref+3));
        idNodes[1][0] = Integer.toString((ref+2));
        
        idNodesMdof[0] = Integer.toString((ref+5));
        idNodesMdof[1] = Integer.toString((ref+7));
        
        
        idCurves[0][0] = Integer.toString(ref+1);
        idCurves[0][1] = Integer.toString(ref+2);
        idCurves[1][0] = Integer.toString(ref+5);
        idCurves[1][1] = Integer.toString(ref+6);
        
        tagRest[0] = "Restraints: true true true"; 
        tagRest[1] = "Restraints: true true true";
        
        masterDofTag = "MasterDOFs: " + (ref+6) + " false false";
        break;

    }
    
    insertPhysicalGroupPoint(idNodes[0], fileWriter, tagRest[0]);
    insertPhysicalGroupPoint(idNodes[1][0], fileWriter, tagRest[1]);
    insertPhysicalGroupPoint(idNodesMdof, fileWriter, tagRest[2]);
    
    insertPhysicalGroupCurve(idCurves[0], fileWriter, tagRest[0]);
    insertPhysicalGroupCurve(idCurves[1], fileWriter, tagRest[2]);
    
    insertPhysicalGroupPoint(idNodesMdof, fileWriter, masterDofTag);
    insertPhysicalGroupCurve(idCurves[1], fileWriter, masterDofTag);
    
    
  }
  /**
   * This method This method adds a group of points to a PhysicalGroup
   * @param  fileWriter An object from FileWriter class of java.io package. Is used to write data in character form to file.
   * @param  id An Array containing the identification of the surfaces to be inserted in the group.
   * @param  tag Identification of the group to be inserted.
   */
  public static void insertPhysicalGroupPoint(String[] id, FileWriter fileWriter, String tag) {
    
    try {
      
      fileWriter.append("//+ \n");
      String text = "Physical Point(\"" + tag + "\") = {";
      
      for (String i : id) {
        text += i + ", ";
      }
      
      text = text.substring(0, text.length() - 2);
      text += "};\n";
      fileWriter.append(text);
      
    } catch (IOException e) {
      
      e.printStackTrace();
    }
  } 
  
  
  /**
   * This method This method add a point to a Physical Group
   * @param  fileWriter An object from FileWriter class of java.io package. Is used to write data in character form to file.
   * @param  id An Array containing the identification of the surfaces to be inserted in the group.
   * @param  tag Identification of the group to be inserted.
   */
  public static void insertPhysicalGroupPoint(String id, FileWriter fileWriter, String tag) {
    
    try {
      
      fileWriter.append("//+ \n");
      String text = "Physical Point(\"" + tag + "\") = {" + id + "};\n";
      fileWriter.append(text);
      
    } catch (IOException e) {
      
      e.printStackTrace();
    }
  }
  
  /**
   * This method This method adds a group of points to a PhysicalGroup
   * @param  fileWriter An object from FileWriter class of java.io package. Is used to write data in character form to file.
   * @param  id An Array containing the identification of the surfaces to be inserted in the group.
   * @param  tag Identification of the group to be inserted.
   */
  public static void insertPhysicalGroupCurve(String[] id, FileWriter fileWriter, String tag) {
    
    try {
      
      fileWriter.append("//+ \n");
      String text = "Physical Curve(\"" + tag + "\") = {";
      
      for (String i : id) {
        text += i + ", ";
      }
      
      text = text.substring(0, text.length() - 2);
      
      text += "};\n";
      fileWriter.append(text);
      
    } catch (IOException e) {
      
      e.printStackTrace();
    }
  } 
  
  
  /**
   * This method This method add a point to a Physical Group
   * @param  fileWriter An object from FileWriter class of java.io package. Is used to write data in character form to file.
   * @param  id An Array containing the identification of the surfaces to be inserted in the group.
   * @param  tag Identification of the group to be inserted.
   */
  public static void insertPhysicalGroupCurve(String id, FileWriter fileWriter, String tag) {
    
    try {
      
      fileWriter.append("//+ \n");
      String text = "Physical Curve(\"" + tag + "\") = {" + id + "};\n";
      fileWriter.append(text);
      
    } catch (IOException e) {
      
      e.printStackTrace();
    }
  } 
  
  /**
   * This method This method adds a group of surfaces to a PhysicalGroup
   * @param  fileWriter An object from FileWriter class of java.io package. Is used to write data in character form to file.
   * @param  id An Array containing the identification of the surfaces to be inserted in the group.
   * @param  tag Identification of the group to be inserted.
   */
  public static void insertPhysicalGroupSurface(String[] id, FileWriter fileWriter, String tag) {
    
    try {
      
      fileWriter.append("//+ \n");
      String text = "Physical Surface(\"" + tag + "\") = {";
      
      for (String i : id) {
        text += i + ", ";
      }
      
      text = text.substring(0, text.length() - 2);
      text += "};\n";
      fileWriter.append(text);
      
    } catch (IOException e) {
      
      e.printStackTrace();
    }
  } 
  
  
  /**
   * This method This method add a surfaces to a Physical Group
   * @param  fileWriter An object from FileWriter class of java.io package. Is used to write data in character form to file.
   * @param  id An Array containing the identification of the surfaces to be inserted in the group.
   * @param  tag Identification of the group to be inserted.
   */
  public static void insertPhysicalGroupSurface(String id, FileWriter fileWriter, String tag) {
    
    try {
      
      fileWriter.append("//+ \n");
      String text = "Physical Surface(\"" + tag + "\") = {" + id + "};\n";
      fileWriter.append(text);
      
    } catch (IOException e) {
      
      e.printStackTrace();
    }
  } 
  
  
  public static void insertPhysicalSurfaces(ParticleGenerator pg, FileWriter fileWriter) {
    try {
      ArrayList<Particle> particles = pg.getParticleList();
      fileWriter.append("//+ \n");
      String text = "Physical Surface(\"Agregate\") = {";
      
      for (int i = 0; i<particles.size(); i++) {
        Particle particle = particles.get(i);
        text += particle.getLabel() + ", ";
      }
      
      text = text.substring(0, text.length()-2);
      text += "};\n";
      fileWriter.append(text);
      fileWriter.append("//+ \n");
      text = "Physical Surface(\"Matrix\") = {" + (pg.getParticleList().size() + 1) + "};\n";
      fileWriter.append(text);
    } catch (IOException e) {
      // TODO Auto-generated catch block
      e.printStackTrace();
    }
  }

  public static void insertParticles(RVE rve, FileWriter fileWriter) {
    
    try {
      
      ArrayList<Particle> particles = rve.getParticleList();
      double particleMeshSize = rve.getParticleMeshSize();
      fileWriter.append("//Inserting particles \n");
      
      for (int i = 0; i<particles.size(); i++) {
        Particle particle = particles.get(i);
        
        int particleLabel = i+1;
        particle.setLabel(particleLabel);
        
        double xc = particle.getPosition().getX();
        double yc = particle.getPosition().getY();
        double zc = particle.getPosition().getZ();
        double radius = particle.getCharacteristicDimension();
        
        String text = "Circle(" + particleLabel + ") = {" + xc + ", " + yc + ", " + zc + ", " + radius + ", 0, 2*Pi};\n";
        fileWriter.append(text);
        
        text = "Curve Loop(" + particleLabel + ") = {" + particleLabel + "};\n";
        fileWriter.append(text);
        
        text = "Plane Surface(" + particleLabel + ") = {" + particleLabel + "};\n \n";
        fileWriter.append(text);
      }
      fileWriter.append("// Mesh Definition - Particles. \n");
      fileWriter.append("// \n");
      
      if (rve.transitionZone()) {
    	  
    	  String text = "// Definition of the distance field. \n";
    	  text +=  "// This field is responsible for computing the distance from any point to the curves that define the particles. \n \n";
    	  text += "Field[1] = Distance;\n";
    	  text += "Field[1].CurvesList = {";
	      for (int i = 0; i<particles.size(); i++) {
		    Particle particle = particles.get(i);
		    text += particle.getLabel() + ",";
		  }
	      text = text.substring(0,text.length()-1);
	      text += "}; \n";
	      text += "Field[1].Sampling =" + 200 + ";\n\n";
	      
	      //Inserting guidance into the script
	      text += "// \n";
	      text += "// Definition of the Threshold field, which uses the return value of the \n";
	      text += "// `Distance' field 1 in order to define a simple change in element size	\n";  
	      text += "// depending on the computed distances \n";
	      text += "// \n";
	      text += "// SizeMax -                     /------------------\n";
	      text += "//	                        / 	    \n";
	      text += "//	                       / 	    \n";
	      text += "//	                      / 	        \n";
	      text += "// SizeMin -o----------------/ 	        \n";
	      text += "//	    |                |   |       \n";
	      text += "//	  Point          DistMin  DistMax \n";
	      text += "// \n \n";
	      
	      text +="Field[2] = Threshold; \n";
	      text +="Field[2].InField =" + 1 + ";\n";
	      text +="Field[2].SizeMin = mesh_itz;\n";
	      text +="Field[2].SizeMax = mesh_p;\n";
	      text +="Field[2].DistMin = itz_t" + ";\n";
	      text +="Field[2].DistMax = itz_t*"+ 10 + ";\n \n";
	      fileWriter.append(text);
    	  
      }else{
    	  
	      fileWriter.append("//+ \n");
	      String text = "Characteristic Length {";
	      for (int i = 0; i<particles.size(); i++) {
	        Particle particle = particles.get(i);
	        text += particle.getLabel() + ",";
	      }
	      text = text.substring(0,text.length()-1);
	      text += "} = " + particleMeshSize + ";\n";
	      fileWriter.append(text);
      };
      
    } catch (IOException e) {
        // TODO Auto-generated catch block
        e.printStackTrace();
    }
  }
  
  public static void insertParticlesITZ(RVE rve, FileWriter fileWriter) {
    
    try {
      
      ArrayList<Particle> particles = rve.getParticleList();
      double itzParticleMeshSize = rve.getItzMeshSize();
      int itz = particles.size();
          
      for (int i = 0; i<particles.size(); i++) {
        Particle particle = particles.get(i);
        fileWriter.append("//+ \n");
        int particleLabel = i+1;
        itz += 1;
        particle.setLabel(particleLabel);
        
        double xc = particle.getPosition().getX();
        double yc = particle.getPosition().getY();
        double zc = particle.getPosition().getZ();
        double radius = particle.getCharacteristicDimension() + rve.getItzThickness();
        
        String text = "Circle(" + itz + ") = {" + xc + ", " + yc + ", " + zc + ", " + radius + ", 0, 2*Pi};\n";
        fileWriter.append(text);
        fileWriter.append("//+ \n");
        
        text = "Curve Loop(" + itz + ") = {" + itz + "};\n";
        fileWriter.append(text);
        fileWriter.append("//+ \n");
        
        text = "Plane Surface(" + itz + ") = {" + itz + ", " + particleLabel + "};\n";
        fileWriter.append(text);
      }
      
	  String text = "// Definition of the distance field. \n";
	  text +=  "// This field is responsible for computing the distance from any point to the ITZ. \n \n";
	  text += "Field[3] = Distance;\n";
	  text += "Field[3].CurvesList = {";
	  itz = particles.size();
	  
      for (int i = 0; i<particles.size(); i++) {
    	itz += 1;
	    text += itz + ",";
	  }
      
      text = text.substring(0,text.length()-1);
      text += "}; \n";
      text += "Field[3].Sampling =" + 200 + ";\n\n";
      
      //Inserting guidance into the script
      text += "// \n";
      text += "// Definition of the Threshold field, which uses the return value of the \n";
      text += "// `Distance' field 1 in order to define a simple change in element size	\n";  
      text += "// depending on the computed distances \n";
      text += "// \n";
      text += "// SizeMax -                     /------------------\n";
      text += "//	                        / 	    \n";
      text += "//	                       / 	    \n";
      text += "//	                      / 	        \n";
      text += "// SizeMin -o----------------/ 	        \n";
      text += "//	    |                |   |       \n";
      text += "//	  Point          DistMin  DistMax \n";
      text += "// \n \n";
      
      text +="Field[4] = Threshold; \n";
      text +="Field[4].InField =" + 3 + ";\n";
      text +="Field[4].SizeMin = mesh_itz;\n";
      text +="Field[4].SizeMax = mesh_m;\n";
      text +="Field[4].DistMin = itz_t;\n";
      text +="Field[4].DistMax = itz_t*"+ 15 + ";\n \n";
      
      text +="Field[" + 5 + "] = Min; \n";
      text +="Field[" + 5 + "].FieldsList = {2, 4}; \n";
      text +="Background Field = 5; \n \n";
      
      fileWriter.append(text);
      
      
      
      //itz = particles.size();
      //fileWriter.append("//+ \n");
      //String text = "Characteristic Length {";
      //for (int i = 0; i<particles.size(); i++) {
      //  itz += 1;
      //  text += itz + ",";
      //}
      //text = text.substring(0,text.length()-1);
      //text += "} = " + itzParticleMeshSize + ";\n";
      //fileWriter.append(text);
    } catch (IOException e) {
        // TODO Auto-generated catch block
        e.printStackTrace();
    }
  }
  
  public static void insertBoundary(RVE rve, FileWriter fileWriter) {
    
    LinkedList<Vertex> vertexes = rve.getVerticesList();
    ArrayList<Particle> particles = rve.getParticleList();
    ArrayList<Edge> edges = rve.getBoundaryEdges();
    
    double matrixMeshSize = rve.getMatrixMeshSize();
    int numberOfParticles = rve.getNumberOfParticles();
    
    try {
      fileWriter.append("// Filling the boundary \n");
    
      // Inserting vertexes
      for (int i = 0; i < vertexes.size(); i++) {
        Vertex vertex = vertexes.get(i);
        String vertexId = "" + (i + numberOfParticles*2 + 1);
        vertex.setId(vertexId);
          fileWriter.append("//+ \n");
          String text = "Point(" + vertex.getId() + ") = {" + vertex.getCoords().getX() + 
              ", " + vertex.getCoords().getY() + ", " + vertex.getCoords().getZ() + ", " + matrixMeshSize + "};";
          fileWriter.append(text + "\n");
        }
      
      // Inserting lines
      
      for (int i = 0; i < edges.size(); i++) {
        String lineId = "" + (i + numberOfParticles*2+ 1);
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
      String text = "Curve Loop(" + (numberOfParticles*2 + 1) + ") = {";
      fileWriter.append(text);
      text = "";
      for (int i = 0; i < edges.size(); i++) {
        text += edges.get(i).getId() + ",";
      }
      text = text.substring(0, text.length()-1);
      text += "};\n";
      fileWriter.append(text);
      
      // Plane surface of the boundary
      int itz = particles.size();
      fileWriter.append("//+ \n");
      text = "Plane Surface(" + (numberOfParticles*2 + 1) + ") = {" + (numberOfParticles*2 + 1) + ",";
      
      for (int i = 0; i<particles.size()-1; i++) {
        itz += 1;
        text += itz + ", ";
      }
      itz += 1;
      text += itz + "};\n";
      fileWriter.append(text);
    
    } catch (IOException e) {
      // TODO Auto-generated catch block
      e.printStackTrace();
      
    }
    
    
  }
  
  public static void generateMeshFile(String fileName) throws IOException {
    String path =  System.getProperty("user.home") + "\\Desktop\\" + fileName +".geo";
    Runtime.getRuntime().exec("gmsh " + path + " -2");
  }
  
 
  

}
