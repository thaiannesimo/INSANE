package br.ufmg.dees.insane.parser.transcriptor;

import br.ufmg.dees.insane.parser.transcriptor.mesh.TranscriptionMesh;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class TranscriptionGmshToMesh {
  
  private TranscriptionMesh mesh;
  private String gmshFile;

  public TranscriptionGmshToMesh(TranscriptionMesh mesh, String meshName) {
    this.mesh = mesh;
    mesh.setMeshName(meshName);
  }
  
  
  public TranscriptionMesh getMesh() {
    return mesh;
  }


  public void setMesh(TranscriptionMesh mesh) {
    this.mesh = mesh;
  }


  public TranscriptionGmshToMesh(String meshName) {
    this(new TranscriptionMesh(), meshName);
  }



  public void fillMeshFromGmsh() throws IOException {
    
    try (BufferedReader fileReader = new BufferedReader(new FileReader(gmshFile))) {
      
      boolean found = false;
      String line = null; 
      
      while (!found) {
        
        line = fileReader.readLine();
        
        if (line.equals("$Nodes")) {
          FillingMeshFromGmsh.readNodes(fileReader, mesh);
          found = true;
        }
      }
      
      found = false;
      while (!found) {
        
        line = fileReader.readLine();
        
        if (line.equals("$Elements")) {
          FillingMeshFromGmsh.readElements(fileReader, mesh);
          found = true;
        }
      } 
      
    } catch (Exception e) {
      String msg = "ERROR IN NODES READINGg\n" + e.getMessage();
      System.out.println(msg);
    }

  }
  
  /*
   * Copied from TranscriptionAnsys
   */
  
  public String getGmshFile() {
    return gmshFile;
  }

  public void setGmshFile(String gmshFile) {
    this.gmshFile = gmshFile;
  }
  
  


}
