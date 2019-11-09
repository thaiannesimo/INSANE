/**
 * 
 */

package com.github.grlapo.gmshtoinsane;

import com.github.grlapo.gmshtoinsane.persistence.Persistence;

import java.io.File;



/**
 * The {@link Class} {@link GmshToInsane} contains the main method of the application.
 * 
 * @author Lapo Gori
 * @since october 2017
 *
 */
public class GmshToInsane {
  
  public static File convertGmshMesh(File inputFile) {
    Persistence persistence = new Persistence();
    persistence.fillMeshModelFromFile(inputFile);
    return persistence.fillInsaneMeshFileFromModel();
  }

}
