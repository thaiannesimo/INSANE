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



  public boolean fillMeshFromGmsh() throws IOException {
    
    try (BufferedReader fileReader = new BufferedReader(new FileReader(gmshFile))) {
      
      boolean found = false;
      String line = null; 
      
      while (!found) {
        System.out.println("start read line");
        line = fileReader.readLine();
        
        if (line.equals("$Nodes")) {
          System.out.println("found nodes");
          boolean readed = FillingMeshFromGmsh.readNodes(fileReader, mesh);
          found = true;
          if (!readed) {
            return false;
          }
        }
      }
    } catch (NullPointerException e) {
      String msg = "ERROR IN NODES READING\n" + e.getMessage();
      System.out.println(msg);
      e.printStackTrace();
      return false;
    } catch (Exception e) {
      String msg = "ERROR IN NODES READING\n" + e.getMessage();
      System.out.println(msg);
      e.printStackTrace();
      return false;
    }
    
    try (BufferedReader fileReader = new BufferedReader(new FileReader(gmshFile))) {
      
      boolean found = false;
      String line = null;
      
      while (!found) {
        
        line = fileReader.readLine();
        
        if (line.equals("$Elements")) {
          System.out.println("found elements");
          boolean readed = FillingMeshFromGmsh.readElements(fileReader, mesh);
          found = true;
          if (!readed) {
            return false;
          }
        }
      } 
      
    } catch (NullPointerException e) {
      String msg = "ERROR IN ELEMENTS READING\n" + e.getMessage();
      System.out.println(msg);
      e.printStackTrace();
      return false;
    } catch (Exception e) {
      String msg = "ERROR IN ELEMENTS READING\n" + e.getMessage();
      System.out.println(msg);
      e.printStackTrace();
      return false;
    }
    
    return true;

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
