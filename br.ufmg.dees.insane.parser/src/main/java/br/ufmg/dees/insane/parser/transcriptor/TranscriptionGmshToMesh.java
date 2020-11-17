package br.ufmg.dees.insane.parser.transcriptor;

import br.ufmg.dees.insane.parser.transcriptor.mesh.TranscriptionMesh;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;

public class TranscriptionGmshToMesh {
  
  private TranscriptionMesh mesh;
  private String gmshFile;

  public TranscriptionGmshToMesh(TranscriptionMesh mesh) {
    this.mesh = mesh;
  }
  
  
  public TranscriptionGmshToMesh() {
    this(new TranscriptionMesh());
  }



  public void fillMeshFromGmsh() throws IOException {
    
    try (BufferedReader fileReader = new BufferedReader(new FileReader(gmshFile))) {
      
      boolean found = false;
      String line = null;
      while (!found) {
        line = fileReader.readLine();
        if (line == "$Nodes") {
          FillingMeshFromGmsh.readNodes(fileReader, mesh);
          found = true;
        }
      }
      
    } catch (Exception e) {
      String msg = "ERROR IN DATA READING\n" + e.getMessage();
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
