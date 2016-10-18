/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.insane.dees.ufmg.br
 * 
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU General Public License
 * as published by the Free Software Foundation; either version 2
 * of the License, or any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program; if not, write to the Free Software
 * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
 */

package br.ufmg.dees.insane.ui.rich.attributes.view.command;

import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.parser.transcriptor.TranscriptionAbaqusToModelData;
import br.ufmg.dees.insane.parser.transcriptor.XmlWritterAbaqusToFemModel;
import br.ufmg.dees.insane.persistence.PersistenceHalfEdgeAsXML;

import java.io.File;
import java.io.IOException;

/**
 * This class is an implementation of the interface Command. It's unabled to
 * undo or redo. Its "execute" method fills the current fem model with the data
 * from a XML file in a given file.
 * 
 * @author Samuel Penna, Roque Pitangueira, Ramon Silva, Mohammad Malekan
 *         (Standalone version)
 * @since 19/10/2008, 2015
 */

public class ImportAbaqusFilesStandalone {

  private static boolean validFile;

  /**
   * Calls the file chooser an encode the fem model as a XML file.
   * 
   * @param args .
   * @throws Exception
   */
  public static void main(String[] args) {
    File[] files = new File[5];
    String path = System.getProperty("user.dir");

    setValidFile(false);

    files[0] = new File(path + File.separator + "ElementTypeList.lis");
    files[1] = new File(path + File.separator + "MaterPropList.lis");
    files[2] = new File(path + File.separator + "NodeList.lis");
    files[3] = new File(path + File.separator + "BoundCondList.lis");
    files[4] = new File(path + File.separator + "ElementList.lis");
    // files[5] = new File(path + File.separator + "FLIST.lis");

    for (int i = 0; i < files.length; i++) {
      File file = files[i];
      if (file.exists() && file.isFile() && file.canRead()) {
        setValidFile(true);
      } else {
        System.out.println("File \"" + file.getPath() + "\" doesn't exist.");
        setValidFile(false);
      }
    }

    if (!isValidFile()) {
      System.exit(1);
    }

    String name = "Abaqus-Insane-FemXML";
    String fileName = path + File.separator + name + ".xml";
    String elementTypeFile = files[0].getPath();
    String materialListFile = files[1].getPath();
    String nodeListFile = files[2].getPath();
    String restraintsListFile = files[3].getPath();
    String elementListFile = files[4].getPath();
    // String loadingListFile = files[5].getPath();

    TranscriptionAbaqusToModelData transcriptor = new TranscriptionAbaqusToModelData();
    transcriptor.setElementTypeFile(elementTypeFile);
    transcriptor.setElementListFile(elementListFile);
    transcriptor.setMaterialListFile(materialListFile);
    transcriptor.setNodeListFile(nodeListFile);
    transcriptor.setRestraintsListFile(restraintsListFile);
    // transcriptor.setLoadingListFile(loadingListFile);

    try {
      transcriptor.fillModelFromAbaqus();
    } catch (IOException e1) {
      e1.printStackTrace();
    }

    XmlWritterAbaqusToFemModel writter = new XmlWritterAbaqusToFemModel(fileName);
    writter.setModel(transcriptor.getModel());
    try {
      writter.fillXMLFromModelData();
    } catch (IOException e1) {
      e1.printStackTrace();
    }

    PersistenceHalfEdgeAsXML p = new PersistenceHalfEdgeAsXML();
    @SuppressWarnings("unused")
    HalfEdgeDataStructure hemodel = new HalfEdgeDataStructure();
    try {
      p.fillInsaneFromFile(fileName);
      hemodel = p.getHeModel();
    } catch (Exception e) {
      e.printStackTrace();
    }

  }

  /**
   * Impossible to undo - not implemented.
   */
  public void undo() {
  }

  /**
   * Impossible to redo - not implemented.
   */
  public void redo() {
  }

  public static boolean isValidFile() {
    return validFile;
  }

  public static void setValidFile(boolean valid) {
    validFile = valid;
  }

}