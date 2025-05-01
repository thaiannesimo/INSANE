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
import java.math.BigDecimal;
import java.math.RoundingMode;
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
  private RVE rve;
  private FileWriter fileWriter;
  private SetUpXMLFile setup;
  private String path;
  private int contSurf;
  private int boundarySurf;
  private ArrayList<Integer> particles;
  private ArrayList<Integer> itz;
  private ArrayList<Integer> itzPart;
  private ArrayList<Integer> itzMap;
  private int curveLoopControl;
  private int curveControl;
  
  public GmeshFileGenerator(RVE rve, SetUpXMLFile setup, String path) {
    this.rve = rve;
	this.setup = setup;
	this.path = path;
	this.contSurf = 0;
	this.curveLoopControl = 0;
	this.curveControl = 0;
	this.itz = new ArrayList<Integer>();
	this.itzPart = new ArrayList<Integer>(); 
	this.itzMap = new ArrayList<Integer>(); 
	this.particles = this.rve.getTotalContainedPart();
	this.boundarySurf = this.rve.getNumberOfParticles()*2+1;
  };

  public void generateGmeshFile() {
    
    try {
      
      File file = new File(this.path);
      this.fileWriter = new FileWriter(file);
      String tagDegAgregate ="Degeneration: " + setup.getAgregateDegLabel();
      String tagDegItz ="Degeneration: " + setup.getItzDegLabel();
      String tagDegMatrix ="Degeneration: " + setup.getMatrixDegLabel();
      
      // Filling head of the file
      SimpleDateFormat formatter= new SimpleDateFormat("yyyy-MM-dd 'at' HH:mm:ss z");
      Date date = new Date(System.currentTimeMillis());
      String text = "// Gmsh project created on " + formatter.format(date) + "\n";
      this.fileWriter.append(text);
      this.fileWriter.append("SetFactory(\"OpenCASCADE\");\n \n");
      
      // Defining the initial variables of the script
      this.fileWriter.append("//Defining Model Variables;\n");
      this.fileWriter.append("itz_t = " + rve.getItzThickness() + "; ");
      this.fileWriter.append("dmed = " + (rve.getMaxAggregateSize()+rve.getMinAggregateSize())*0.5+ "; \n");
      this.fileWriter.append("l_evr = " + rve.getEvr_size()+ "; ");
      this.fileWriter.append("mesh_itz = " + rve.getItzMeshSize()+ "; \n"); 
      this.fileWriter.append("mesh_p = dmed/" + Double.toString(5)+ "; ");
      this.fileWriter.append("mesh_m = l_evr/" + Double.toString(5)+ "; \n \n");
      
      // Insertion of geometric elements
      insertParticles();
      insertParticlesITZ();
      insertBoundary();
      insertMeshReference();
      executeBooleanOperations();
      generateMeshDiscretization();
      
      // Definition of element sizes
      
      
      // Insertion of physical groups
      //insertPhysicalGroupSurface(rve.getAgregatesIdList(),fileWriter, tagDegAgregate);
      //insertPhysicalGroupSurface(rve.getItzIdList(), fileWriter, tagDegItz);
      //insertPhysicalGroupSurface(Integer.toString(rve.getNumberOfParticles()*2+1), fileWriter, tagDegMatrix);
      
      //insertPhysicalGroupBoundaryConditions(fileWriter, rve, test);
      //insertPhysicalGroupEVRLoad(fileWriter, rve, test, setup);
      
      this.fileWriter.append("Mesh.MeshSizeExtendFromBoundary =" +  0 + "; \n");
      this.fileWriter.append("Mesh.MeshSizeFromPoints =" + 0 + ";\n");
      this.fileWriter.append("Mesh.MeshSizeFromCurvature =" + 0 + "; \n");
      this.fileWriter.append("Mesh.Algorithm ="+ 5 + ";");
      
      // Closing the file writer
      this.fileWriter.flush();
      this.fileWriter.close();
      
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

  public void executeBooleanOperations() {
	  mergeIntersectingSurfaces();
	  addHolesToInterface();
	  clipParticlesByBoundary();
	  clipITZByBoundary();
	  matrixGeneration();
  }
  
  public void insertParticles() {
    
    try {
      
      FileWriter fileWriter = this.fileWriter;
      ArrayList<Particle> particles = this.rve.getEvrParticles();
      
      String text = "///////////////////////////////////////////////////////////////////////////\n";
      text += "//Inserting particles in model \n";
      text += "///////////////////////////////////////////////////////////////////////////\n";
      
      for (int i = 0; i<particles.size(); i++) {
    	contSurf += 1;
    	curveControl += 1;
    	curveLoopControl += 1;
        Particle particle = particles.get(i);
        int particleLabel = i+1;
        particle.setLabel(particleLabel);
        
        double xc = round(particle.getPosition().getX(),4);
        double yc = round(particle.getPosition().getY(),4);
        double zc = round(particle.getPosition().getZ(),4);
        double radius = round(particle.getCharacteristicDimension(),4);
        text += "//+ \n";
        text += "Circle(" + particleLabel + ") = {" + xc + ", " + yc + ", " + zc + ", " + radius + ", 0, 2*Pi};\n";       
        text += "Curve Loop(" + particleLabel + ") = {" + particleLabel + "};\n";
        text += "Plane Surface(" + particleLabel + ") = {" + particleLabel + "};\n //+ \n";
      }
      
      fileWriter.append(text);
    } catch (IOException e) {
        // TODO Auto-generated catch block
        e.printStackTrace();
    }
  }
  
  public void insertParticlesITZ2() {
    
    try {
    	
      FileWriter fileWriter = this.fileWriter;
      ArrayList<Particle> particles = this.rve.getEvrITZParticles();
      int itz = particles.size();
      
      String text = "///////////////////////////////////////////////////////////////////////////\n";
      text += "//Inserting particles interface transiton zone\n";
      text += "///////////////////////////////////////////////////////////////////////////\n";
     
      for (int i = 0; i<particles.size(); i++) {
    	contSurf += 1;  
        Particle particle = particles.get(i);
        int particleLabel = i+1;
        itz = particle.getLabel();

        double xc = round(particle.getPosition().getX(),4);
        double yc = round(particle.getPosition().getY(),4);
        double zc = round(particle.getPosition().getZ(),4);
        double radius = round(particle.getCharacteristicDimension()/(1+rve.getItzThickness()),4);
        
        text += "//+ \n";
        text += "Circle(" + itz + ") = {" + xc + ", " + yc + ", " + zc + ", " + radius + "  (1 + itz_t), 0, 2*Pi};\n";   
        text += "Curve Loop(" + itz + ") = {" + itz + "};\n";
        text += "Plane Surface(" + itz + ") = {" + itz + ", " + particleLabel + "};\n";
      }
      fileWriter.append(text);
    } catch (IOException e) {
        e.printStackTrace();
    }
  }
  
  public void insertParticlesITZ() {
    
    try {
    	
      FileWriter fileWriter = this.fileWriter;
      ArrayList<Particle> particles = this.rve.getEvrITZParticles();
      int itz = particles.size();
      
      String text = "///////////////////////////////////////////////////////////////////////////\n";
      text += "//Inserting particles interface transiton zone\n";
      text += "///////////////////////////////////////////////////////////////////////////\n";
     
      for (int i = 0; i<particles.size(); i++) {
    	contSurf += 1;
    	curveControl += 1;
    	curveLoopControl += 1;
        Particle particle = particles.get(i);
        itz = particle.getLabel();

        double xc = round(particle.getPosition().getX(),4);
        double yc = round(particle.getPosition().getY(),4);
        double zc = round(particle.getPosition().getZ(),4);
        double radius = round(particle.getCharacteristicDimension() - rve.getItzThickness(), 4);
        
        text += "//+ \n";
        text += "Circle(" + itz + ") = {" + xc + ", " + yc + ", " + zc + ", " + radius + "  + itz_t, 0, 2*Pi};\n";   
        text += "Curve Loop(" + itz + ") = {" + itz + "};\n";
        text += "Plane Surface(" + itz + ") = {" + itz + "};\n";
	      }
	      fileWriter.append(text);
	    } catch (IOException e) {
	        e.printStackTrace();
	    }
  }
  
  public void insertMeshReference() {
	    
    try {
	
      FileWriter fileWriter = this.fileWriter;
      ArrayList<Particle> particles = this.rve.getEvrITZParticles();
  
      String text = "///////////////////////////////////////////////////////////////////////////\n";
      text += "//Inserting Mesh Reference \n";
      text += "///////////////////////////////////////////////////////////////////////////\n";
 
      for (int i = 0; i<particles.size(); i++) {
    	curveControl += 1;
    	curveLoopControl += 1;
        Particle particle = particles.get(i);

        double xc = round(particle.getPosition().getX(),4);
        double yc = round(particle.getPosition().getY(),4);
        double zc = round(particle.getPosition().getZ(),4);
        double radius = round(particle.getCharacteristicDimension() - rve.getItzThickness(), 4);
    
        text += "//+ \n";
        text += "Circle(" + curveControl + ") = {" + xc + ", " + yc + ", " + zc + ", " + radius + "  + itz_t*0.5, 0, 2*Pi};\n";   
        text += "Curve Loop(" + curveLoopControl + ") = {" + curveControl + "};\n";
     }
      fileWriter.append(text);
    } catch (IOException e) {
        e.printStackTrace();
    }
  }
    
  public void addHolesToInterface() {
    try {
  	  FileWriter fileWriter = this.fileWriter;
  	  ArrayList<ArrayList<Integer>> group = rve.getGroupsITZ();
  	  ArrayList<Integer> partialContainedITZ = rve.getPartialContainedITZ();
  	  int cont = -1;
  	  int fator = rve.getNumberOfParticles();
	  // Criar Gãos de borda
	  String text = "///////////////////////////////////////////////////////////////////////////\n";
	  text += "//Add Holes To Interface\n";
	  text += "///////////////////////////////////////////////////////////////////////////\n";
	  for (ArrayList<Integer> arrayList : group) {
	    cont += 1;
		boolean isPartialContained = false;
        contSurf += 1;
        text += "BooleanDifference (" + contSurf +") =  { Surface{" + itzMap.get(cont) + "}; Delete; }{ Surface{";
        for (int i = 0; i < arrayList.size(); i++) {
    	  if (i == 0) {
		    text += (arrayList.get(i)-fator);
		  } else {
		    text += ", " + (arrayList.get(i)-fator);
		  }
	      if (partialContainedITZ.contains(arrayList.get(i))) {
	        isPartialContained = true;
		  }
	    }
        text += "}; };\n";
        if (isPartialContained) {
    	  this.itzPart.add(contSurf);
	    } else {
	      this.itz.add(contSurf);  
	    }
	  }
	  fileWriter.append(text);
	} catch (Exception e) {
		// TODO: handle exception
	}	  
  }
    
  public void clipParticlesByBoundary() {
    try {
      FileWriter fileWriter = this.fileWriter;
      ArrayList<Integer> particles = this.rve.getPartialContainedPart();
	  // Corta os grão na interface
	  String text = "///////////////////////////////////////////////////////////////////////////\n";
	  text += "//Clip particles partially contained within a boundary\n";
	  text += "///////////////////////////////////////////////////////////////////////////\n";
	  
      for (int i = 0; i < particles.size(); i++) {
    	contSurf += 1;
    	this.particles.add(contSurf);
        text += "BooleanIntersection(" + contSurf + ") = {Surface{" + particles.get(i);
        text += "}; Delete; }{ Surface{" + boundarySurf + "}; };\n";
	  }    
      fileWriter.append(text);
	} catch (Exception e) {
		// TODO: handle exception
		e.printStackTrace();
	}
  }
 
  public void clipITZByBoundary() {
	    try {
	      FileWriter fileWriter = this.fileWriter;
	      ArrayList<Integer> particles = this.itzPart;
		  // Corta os grão na interface
		  String text = "///////////////////////////////////////////////////////////////////////////\n";
		  text += "//Clip ITZ partially contained within a boundary\n";
		  text += "///////////////////////////////////////////////////////////////////////////\n";
		  
	      for (int i = 0; i < particles.size(); i++) {
	    	contSurf += 1;
	    	this.itz.add(contSurf);
	        text += "BooleanIntersection(" + contSurf + ") = {Surface{" + particles.get(i);
	        text += "}; Delete; }{ Surface{" + boundarySurf + "}; };\n";
		  }    
	      fileWriter.append(text);
		} catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
		}
	  }
	  
  public void matrixGeneration() {
    try {
      
      FileWriter fileWriter = this.fileWriter;
      ArrayList<Integer> particles = this.particles;
      contSurf += 1;
	  // Corta os grão na interface
	  String text = "///////////////////////////////////////////////////////////////////////////\n";
	  text += "//Matrix Generation \n";
	  text += "///////////////////////////////////////////////////////////////////////////\n";
	  text += "BooleanDifference (" + contSurf + ") = { Surface{" + boundarySurf + "}; Delete; } { Surface{";
	  for (int i = 0; i < particles.size(); i++) {
		if (i==0) {
		  text += particles.get(i);
		} else {
		  text += ", " + particles.get(i);
		}
	  }
	  particles = this.itz;
	  for (int i = 0; i < particles.size(); i++) {
	    text += ", " + particles.get(i);
	  }	  
	  text += "}; }; \n";
	  fileWriter.append(text);
	  boundarySurf = contSurf;
	} catch (Exception e) {
		// TODO: handle exception
		e.printStackTrace();
	}  
  }

  public void mergeIntersectingSurfaces() {
	try {
	  FileWriter fileWriter = this.fileWriter;
	  ArrayList<ArrayList<Integer>> group = rve.getGroupsITZ();  
	  // Criar Gãos de borda
	  String text = "";
	  for (ArrayList<Integer> arrayList : group) {
	    int len = arrayList.size();

	    if (len != 1) {
	  	  text += "///////////////////////////////////////////////////////////////////////////\n";
		  text += "//Inserting interface transiton zone joints\n";
		  text += "///////////////////////////////////////////////////////////////////////////\n";
	      contSurf += 1;
	      for (int i = 0; i < arrayList.size(); i++) {
	    	  
	    	if (i == 0) {
	     	  text += "BooleanUnion(" + contSurf +") =  {Surface{" + arrayList.get(i) + "}; Delete; }{ Surface{";
			} else if (i == 1) {
			  text += arrayList.get(i);
			} else {
			  text += ", " + arrayList.get(i);
			}
		  }
	      text += "};Delete;};\n";
	      itzMap.add(contSurf);     
		}else {
		  itzMap.add(arrayList.get(0));
		}
	  }
	  fileWriter.append(text);	  
	} catch (IOException e) {
	  // TODO Auto-generated catch block
	   e.printStackTrace();
	}
	  
  }
  
  public void mergeIntersectingSurfaces2() {
	try {
	  FileWriter fileWriter = this.fileWriter;
	  ArrayList<ArrayList<Integer>> group = rve.getGroupsITZ();
	  ArrayList<Integer> partialContainedITZ = rve.getPartialContainedITZ();
	  
	  // Criar Gãos de borda
	  String text = "///////////////////////////////////////////////////////////////////////////\n";
	  text += "//Inserting interface transiton zone joints\n";
	  text += "///////////////////////////////////////////////////////////////////////////\n";
	  for (ArrayList<Integer> arrayList : group) {
	    int len = arrayList.size();
	    boolean isPartialContained = false;
	    if (len != 1) {
	      contSurf += 1;

	      for (int i = 0; i < arrayList.size(); i++) {
	    	  
	    	if (i == 0) {
	     	  text += "BooleanUnion(" + contSurf +") =  {Surface{" + arrayList.get(i) + "}; Delete; }{ Surface{";
			} else if (i == 1) {
			  text += arrayList.get(i);
			} else {
			  text += ", " + arrayList.get(i);
			}
		    if (partialContainedITZ.contains(arrayList.get(i))) {
		      isPartialContained = true;
			}
		  }
	      text += "};Delete;};\n";
	      
	      if (isPartialContained) {
	    	this.itzPart.add(contSurf);
		  } else {
		    this.itz.add(contSurf);  
		  }
	      
		}else {
		  if (partialContainedITZ.contains(arrayList.get(0))) {
			this.itzPart.add(arrayList.get(0));
		  } else {
		    this.itz.add(arrayList.get(0));
		  }
		}
	  }
	  fileWriter.append(text);	  
	} catch (IOException e) {
	  // TODO Auto-generated catch block
	   e.printStackTrace();
	}
	  
  }
  
  public void insertBoundary() {
	  
	FileWriter fileWriter = this.fileWriter;    
    LinkedList<Vertex> vertexes = this.rve.getVerticesList();
    ArrayList<Edge> edges = this.rve.getBoundaryEdges();
    
    double matrixMeshSize = this.rve.getMatrixMeshSize();
    int numberOfParticles = this.rve.getEvrParticles().size();
    String text = "///////////////////////////////////////////////////////////////////////////\n";
    text += "//Filling the boundary\n";
    text += "///////////////////////////////////////////////////////////////////////////\n";
    
    try {
    
      // Inserting vertexes
      contSurf += 1;
      for (int i = 0; i < vertexes.size(); i++) {
        Vertex vertex = vertexes.get(i);
        String vertexId = "" + (i + numberOfParticles*2 + 1);
        vertex.setId(vertexId);
        text += "//+ \n";
        text += "Point(" + vertex.getId() + ") = {" + vertex.getCoords().getX() + 
        		", " + vertex.getCoords().getY() + ", " + vertex.getCoords().getZ() + ", " + matrixMeshSize + "};\n";
        }
      
      // Inserting lines
      fileWriter.append("// \n");
      for (int i = 0; i < edges.size(); i++) {
        String lineId = "" + (i + numberOfParticles*2+ 1);
        Edge edge = edges.get(i);
        edge.setId(lineId);
        String initialNode = edge.getVStart().getId();
        String finalNode = edge.getVEnd().getId();
        curveControl += 1;
        text += "Line(" + curveControl + ") = {" + initialNode + ", " + finalNode + "}; \n";
        text += "//+ \n";
        
      }
      fileWriter.append(text);
      // Curve loop of the boundary
  	  
  	  curveLoopControl += 1;
      text = "//+ \n";
      text += "Curve Loop(" + curveLoopControl + ") = {";
      text += "";
      for (int i = 0; i < edges.size(); i++) {
        text += edges.get(i).getId() + ",";
      }
      text = text.substring(0, text.length()-1);
      text += "};\n";

      
      // Plane surface of the boundary
      //int itz = particles.size();
      text += "// \n";
      text += "Plane Surface(" + contSurf + ") = {" + (curveLoopControl) + "};\n";
      fileWriter.append(text);
      
    } catch (IOException e) {
      // TODO Auto-generated catch block
      e.printStackTrace();
      
    } 
  }
  
  public void generateMeshDiscretization() {
    try {
      FileWriter fileWriter = this.fileWriter;  
      int start = curveControl - this.particles.size() + 1;
      int end = curveControl + 1;
      String text = "///////////////////////////////////////////////////////////////////////////\n";
      text += "//Mesh Definition - Particles \n";
      text += "///////////////////////////////////////////////////////////////////////////\n"; 
      text += "Field[1] = Distance; \n";
      text += "Field[1].CurvesList = {";
      for (int i = start; i < end; i++) {
    	if (i==start) {
    	  text += i;
		} else {
		  text += ", " + i;
		}
      }
      text += "}; \n";
      text += "Field[1].Sampling =200; \n";
         
      text += "Field[2] = Threshold; \n"; 
      text += "Field[2].InField =1; \n";
      text += "Field[2].SizeMin = mesh_itz; \n";
      text += "Field[2].SizeMax = mesh_p; \n";
      text += "Field[2].DistMin = itz_t; \n";
      text += "Field[2].DistMax = itz_t*5; \n";
  
  	  text += "Field[3] = Min; \n";
  	  text += "Field[3].FieldsList = {2}; \n";
  	  text += "Background Field = 3; \n";
  	  
  	  fileWriter.append(text);

	} catch (Exception e) {
		// TODO: handle exception
	}  
  }
  
  /**
   * Function to round values of a double or float.
   * 
   * @param value The value to be rounded.
   * @param place The number of decimals.
   *
   * @return rounded value
   */
  private static double round(double value, int places) {
    
    if (places < 0) throw new IllegalArgumentException();
    BigDecimal bd = new BigDecimal(Double.toString(value));
    bd = bd.setScale(places, RoundingMode.HALF_UP);
    return bd.doubleValue();
  }

}
