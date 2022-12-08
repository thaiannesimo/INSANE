package br.ufmg.dees.insane.parser.transcriptor;

import br.ufmg.dees.insane.parser.transcriptor.mesh.GmshMeshTranscription;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

/**
 * Transcriptor for Gmsh to Insane
 * 
 * @author Rafael Bayao
 * @since 2020
 */
public class TranscriptionGmshToMesh {

  private GmshMeshTranscription mesh;
  private String gmshFile;

  /**
   * The constructor of this class
   * @param mesh
   * @param meshName
   */
  public TranscriptionGmshToMesh(GmshMeshTranscription mesh, String meshName) {
    this.mesh = mesh;
    mesh.setMeshName(meshName);
  }
  
  public TranscriptionGmshToMesh(String meshName) {
    this(new GmshMeshTranscription(), meshName);
  }

  public GmshMeshTranscription getMesh() {
    return mesh;
  }

  public void setMesh(GmshMeshTranscription mesh) {
    this.mesh = mesh;
  }

  /**
   * Fill Insane with the nodes, elements and blocks from gmsh
   * @return
   * @throws IOException
   */
  public boolean fillMeshFromGmsh() throws IOException {

    try (BufferedReader fileReader = new BufferedReader(new FileReader(gmshFile))) {

      boolean found = false;
      String line = null;

      // Read the nodes
      while (!found) {
        line = fileReader.readLine();

        if (line.equals("$Nodes")) {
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

      // Read the elements
      while (!found) {

        line = fileReader.readLine();

        if (line.equals("$Elements")) {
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
