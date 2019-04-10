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

package br.ufmg.dees.insane.parser.transcriptor;

import br.ufmg.dees.insane.parser.transcriptor.modeldata.TranscriptionModel;

import java.io.FileReader;
import java.io.IOException;

/**
 * Class responsible for transcription file information of ANSYS to model the data.
 * @author Igor Silva & Samuel Penna
 * @since 14/12/2011
 */

public class TranscriptionAnsysToModelData {

  private TranscriptionModel model;

  private String elementTypeFile;
  private String materialListFile;
  private String nodeListFile;
  private String restraintsListFile;
  private String elementListFile;
  private String nodalLoadListFile;
  private String elementLoadListFile;

  /**
   * The constructor of this class.
   */
  public TranscriptionAnsysToModelData() {
    this.model = new TranscriptionModel();
  }

  /**
   * fillModelFromAnsys method.
   * @throws IOException e
   */
  public void fillModelFromAnsys() throws IOException {

    String classeM = "FemModel";
    String problema = "Parametric";

    model = new TranscriptionModel(classeM, problema);

    String nomeArqElemT = elementTypeFile;
    FileReader fiTe = null;
    int[] val = null;
    try {
      fiTe = new FileReader(nomeArqElemT);
      //val[0] = número de graus de liberdade
      //val[1] = tipo de elemento
      //1 = solid45; 2 = solid186 e solid 285; 3 = SOLID187; 4 = PLANE42 e PLANE182; 5 = PLANE183
      val = FillingModelDataFromAnsysFiles.readElementType(fiTe, model);

    } catch (Exception e) {
      String msg = "ERRO DE LEITURA DE DADOS!!!\n" + e.getMessage();
      System.out.println(msg);
    }

    int gL = val[0];
    int ref = val[1];

    // Material
    String nomeArqMaterial = materialListFile;
    FileReader fiM = null;
    try {
      fiM = new FileReader(nomeArqMaterial);

      FillingModelDataFromAnsysFiles.readMaterial(fiM, model);

    } catch (Exception e) {
      String msg = "ERRO DE LEITURA DE DADOS!!!\n" + e.getMessage();
      System.out.println(msg);
    }

    // Section
    for (int i = 0; i < 1; i++) {
      model.setSections(FillingModelDataFromAnsysFiles.readSection(model));
    }

    // Nodes
    String nomeArqNo = nodeListFile;
    FileReader fiN = null;
    try {
      fiN = new FileReader(nomeArqNo);

      FillingModelDataFromAnsysFiles.readNode(fiN, model, gL);

    } catch (Exception e) {
      String msg = "DATA READING ERROR!!!\n" + e.getMessage();
      System.out.println(msg);
    }

    // Restraints
    String nomeArqRestr = restraintsListFile;
    FileReader fiR = null;
    try {
      fiR = new FileReader(nomeArqRestr);

      FillingModelDataFromAnsysFiles.readRestriction(fiR, gL, model);

    } catch (Exception e) {
      String msg = "DATA READING ERROR!!!\n" + e.getMessage();
      System.out.println(msg);
    }

    boolean[] rest = null;
    for (int i = 0; i < model.getNodes().length; i++) {
      rest = model.getNodes()[i].getRestraint();
      for (int j = 0; j < model.getNodes()[i].getRestraintDof().length; j++) {
        rest[j] = model.getNodes()[i].getRestraintDof()[j];
      }
      model.getNodes()[i].setRestraint(rest);
    }

    // Elements
    String nomeArqElem = elementListFile;
    FileReader fiE = null;
    try {
      fiE = new FileReader(nomeArqElem);
      FillingModelDataFromAnsysFiles.readElement(fiE, model, ref, model.getSections()[0]);

    } catch (Exception e) {
      String msg = "DATA READING ERROR!!!\n" + e.getMessage();
      System.out.println(msg);
    }
    
    if (this.nodalLoadListFile != null) {
      model.setLoading(true);
      fiE = new FileReader(this.nodalLoadListFile);
      FillingModelDataFromAnsysFiles.readNodalLoadList(fiE, model);
    }
    
    if (this.elementLoadListFile != null) {
      model.setLoading(true);
      fiE = new FileReader(this.elementLoadListFile);
      FillingModelDataFromAnsysFiles.readElementLineLoads(fiE, model);
    }
    
  }

  /**
   * Returns model.
   * @return model
   */
  public TranscriptionModel getModel() {
    return model;
  }

  /**
   * Sets model.
   * @param model model.
   */
  public void setModel(TranscriptionModel model) {
    this.model = model;
  }

  /**
   * Returns elementTypeFile.
   * @return elementTypeFile
   */
  public String getElementTypeFile() {
    return elementTypeFile;
  }

  /**
   * Sets elementTypeFile.
   * @param elementTypeFile string
   */
  public void setElementTypeFile(String elementTypeFile) {
    this.elementTypeFile = elementTypeFile;
  }

  /**
   * Returns materialListFile.
   * @return materialListFile
   */
  public String getMaterialListFile() {
    return materialListFile;
  }

  /**
   * Sets materialListFile.
   * @param materialListFile string
   */
  public void setMaterialListFile(String materialListFile) {
    this.materialListFile = materialListFile;
  }

  /**
   * Returns nodeListFile.
   * @return nodeListFile
   */
  public String getNodeListFile() {
    return nodeListFile;
  }

  /**
   * Sets nodeListFile.
   * @param nodeListFile string
   */
  public void setNodeListFile(String nodeListFile) {
    this.nodeListFile = nodeListFile;
  }

  /**
   * Returns restraintsListFile.
   * @return restraintsListFile
   */
  public String getRestraintsListFile() {
    return restraintsListFile;
  }

  /**
   * Sets restraintsListFile.
   * @param restraintsListFile restraintsListFile
   */
  public void setRestraintsListFile(String restraintsListFile) {
    this.restraintsListFile = restraintsListFile;
  }

  /**
   * Returns elementListFile.
   * @return elementListFile
   */
  public String getElementListFile() {
    return elementListFile;
  }

  /**
   * Sets elementListFile.
   * @param elementListFile string
   */
  public void setElementListFile(String elementListFile) {
    this.elementListFile = elementListFile;
  }

  public String getNodalLoadListFile() {
    return nodalLoadListFile;
  }

  public void setNodalLoadListFile(String nodalLoadListFile) {
    this.nodalLoadListFile = nodalLoadListFile;
  }

  public String getElementLoadListFile() {
    return elementLoadListFile;
  }

  public void setElementLoadListFile(String elementLoadListFile) {
    this.elementLoadListFile = elementLoadListFile;
  }

}