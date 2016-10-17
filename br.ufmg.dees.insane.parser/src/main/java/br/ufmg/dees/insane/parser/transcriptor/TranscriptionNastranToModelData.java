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
 * Class responsible for transcription file information from Nastran to model.
 * 
 * @author Frederico Mol
 * @since 15/05/2013
 */

public class TranscriptionNastranToModelData {

  private TranscriptionModel model;

  /**
   * The constructor of this class.
   */
  public TranscriptionNastranToModelData() {
    this.model = new TranscriptionModel();
  }

  /**
   * @param nomeArq File name to be read
   * @throws IOException exception
   */
  public void fillModelFromNastran(String nomeArq) throws IOException {

    String classeM = "FemModel";
    String problema = "Parametric";

    model = new TranscriptionModel(classeM, problema);

    FileReader fiTE = null;
    int[] val = null;
    try {
      fiTE = new FileReader(nomeArq);

      val = FillingModelDataFromNastranFiles.readElementType(fiTE, model);

    } catch (Exception e) {
      String msg = "ERRO DE LEITURA DE DADOS!!!\n" + e.getMessage();
      System.out.println(msg);
    }

    int gL = val[0];
    int ref = val[1];

    // Material

    try {
      fiTE = new FileReader(nomeArq);

      FillingModelDataFromNastranFiles.readMaterial(fiTE, model);

    } catch (Exception e) {
      String msg = "ERRO DE LEITURA DE DADOS!!!\n" + e.getMessage();
      System.out.println(msg);
    }

    // Secao
    for (int i = 0; i < 1; i++) {
      model.setSections(FillingModelDataFromNastranFiles.readSection(model));
    }

    // Nodes

    try {
      fiTE = new FileReader(nomeArq);

      FillingModelDataFromNastranFiles.readNode(fiTE, model, gL);

    } catch (Exception e) {
      String msg = "ERRO DE LEITURA DE DADOS!!!\n" + e.getMessage();
      System.out.println(msg);
    }

    // Restraints

    // try {
    // fiTE = new FileReader(nomeArq);
    //
    // FillingModelDataFromNastranFiles.readRestriction(fiTE, gL, model);
    //
    // } catch (Exception e) {
    // String msg = "ERRO DE LEITURA DE DADOS!!!\n" + e.getMessage();
    // System.out.println(msg);
    // }

    boolean[] rest = null;
    for (int i = 0; i < model.getNodes().length; i++) {
      rest = model.getNodes()[i].getRestr();
      for (int j = 0; j < model.getNodes()[i].getRestrGL().length; j++) {
        rest[j] = model.getNodes()[i].getRestrGL()[j];
      }
      model.getNodes()[i].setRestr(rest);
    }

    // Elements

    try {
      fiTE = new FileReader(nomeArq);

      FillingModelDataFromNastranFiles.readElement(fiTE, model, ref, model.getSections()[0]);

    } catch (Exception e) {
      String msg = "ERRO DE LEITURA DE DADOS!!!\n" + e.getMessage();
      System.out.println(msg);
    }
  }

  /**
   * @return model
   */
  public TranscriptionModel getModel() {
    return model;
  }

  /**
   * @param model model.
   */
  public void setModel(TranscriptionModel model) {
    this.model = model;
  }

}
