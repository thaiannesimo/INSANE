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

import br.ufmg.dees.insane.parser.transcriptor.modeldata.ElementTranscription;
import br.ufmg.dees.insane.parser.transcriptor.modeldata.MaterialTranscription;
import br.ufmg.dees.insane.parser.transcriptor.modeldata.NodeTranscription;
import br.ufmg.dees.insane.parser.transcriptor.modeldata.SectionTranscription;
import br.ufmg.dees.insane.parser.transcriptor.modeldata.TranscriptionModel;

import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintStream;

/**
 * Class responsible for writing a file with model information from Nastran.
 * 
 * @author Frederico Mol
 * @since 15/05/2013
 */

public class XmlWritterNastranToMeshlessModel {

  private TranscriptionModel model;
  private String fileName;

  /**
   * The constructor of this class.
   * 
   * @param fileName file
   */
  public XmlWritterNastranToMeshlessModel(String fileName) {
    this.fileName = fileName;
    this.model = new TranscriptionModel();
  }

  /**
   * @throws IOException e
   */
  public void fillXMLFromModelData() throws IOException {

    String nomeArq = fileName;
    File arquivodesaida = new File(nomeArq);
    DataOutputStream fo = new DataOutputStream(new FileOutputStream(arquivodesaida));
    PrintStream text = new PrintStream(fo);

    text.println("<?xml version='1.0' encoding='utf-8'?>");
    text.println(
        "<Insane xmlns='http://www.dees.ufmg.br' xmlns:xsi='http://www.w3.org/2001/XMLSchema-instance' xsi:schemaLocation='http://www.dees.ufmg.br insane.xsd'>\n");
    text.println("<Solution class='SteadyState'>");
    text.println("</Solution>");
    text.println();
    text.println();

    text.println("<Model class='" + model.getClassC() + "'>");
    text.println("\t<ProblemDriver>" + model.getProblemP() + "</ProblemDriver>");
    text.println("\t<GlobalAnalysisModel>" + model.getAnalysis() + "</GlobalAnalysisModel>");
    text.println();

    MaterialTranscription[] materiais = model.getMaterials();
    text.println("\t<MaterialList>");
    for (int i = 0; i < materiais.length; i++) {
      text.println("\t\t<Material class='" + materiais[i].getClassM() + "' label='" + materiais[i].getId() + "'>");
      text.println("\t\t\t<Elasticity>" + materiais[i].getE() + "</Elasticity>");
      text.println("\t\t\t<Poisson>" + materiais[i].getN() + "</Poisson>");
      text.println("\t\t\t<ShearModulus>" + materiais[i].getG() + "</ShearModulus>");
      text.println("\t\t</Material>");
    }
    text.println("\t</MaterialList>");
    text.println();

    SectionTranscription[] secoes = model.getSections();
    text.println("\t<DegenerationList>");
    for (int i = 0; i < secoes.length; i++) {
      text.println("\t\t<Degeneration class='" + secoes[i].getClasse() + "' label='" + secoes[i].getId() + "'>");
      text.println("\t\t\t<Height>" + secoes[i].getH() + "</Height>");
      text.println("\t\t\t<CSMaterial>" + secoes[i].getMat().getId() + "</CSMaterial>");
      text.println("\t\t\t<Thickness>" + secoes[i].getT() + "</Thickness>");
      text.println("\t\t</Degeneration>");
    }
    text.println("\t</DegenerationList>");
    text.println();

    NodeTranscription[] nos = model.getNodes();
    text.println("\t<NodeList>");
    for (int i = 0; i < nos.length; i++) {
      text.println("\t  <Node label='" + nos[i].getId() + "'>");
      // text.println("\t <Coord>" + nos[i].printCoord() + "</Coord>");
      text.println("\t     <Coord>" + nos[i].getX() + " " + nos[i].getY() + " " + "</Coord>");
      text.println("\t     <NodeValues>");
      text.println("\t       <DOFLabels>" + nos[i].grauLibFEM() + "</DOFLabels>");
      text.println("\t       <Restraints>" + nos[i].printRestricao() + "</Restraints>");
      text.println("\t     </NodeValues>");
      text.println("\t  </Node>");
    }
    text.println("\t</NodeList>");
    text.println();

    // Mesh free node list
    text.println("\t<MfreeNodeList>");
    for (int i = 0; i < nos.length; i++) {
      text.println("\t  <MfreeNode label='" + nos[i].getId() + "'>");
      text.println("\t     <MfreeNodeValues>");
      text.println("\t       <InfluenceDomain>rad</InfluenceDomain>");
      text.println("\t         <ActiveNode>false</ActiveNode>");
      text.println("\t     </MfreeNodeValues>");
      text.println("\t  </MfreeNode>");
    }
    text.println("\t</MfreeNodeList>");
    text.println();

    // Meshless elements

    ElementTranscription[] elementos = model.getElements();
    text.println("\t<ElementList>");
    for (int i = 0; i < elementos.length; i++) {
      text.println(
          "\t  <Element class='" + elementos[i].getClasse() + "' label='" + "C0" + elementos[i].getId() + "'>");
      text.println("\t     <Incidence>" + elementos[i].printInc() + "</Incidence>");
      text.println("\t     <AnalysisModel>" + elementos[i].getMd().getAnalysis() + "</AnalysisModel>");
      text.println("\t     <ConstitutiveModel>" + elementos[i].getModConst() + "</ConstitutiveModel>");
      text.println("\t     <IntegrationOrder>" + "10 10 1" + "</IntegrationOrder>");
      text.println("\t     <ElmDegenerations>" + elementos[i].getSec().getId() + "</ElmDegenerations>");
      text.println("\t  </Element>");
    }
    text.println("\t</ElementList>");
    text.println();
    text.println("</Model>");
    text.println();
    //
    // text.println("\t<LoadingList>");
    // text.println("\t <Loading label='C1'>");
    // text.println("\t <NodeLoad node='1'>0 0 0</NodeLoad>");
    // text.println("\t </Loading>");
    // text.println("\t</LoadingList>");
    // text.println();
    //
    // text.println("\t<ScalarFunctions>");
    // text.println("\t <ScalarFunction type='ConstantFunction'
    // label='Constant'>");
    // text.println("\t <Amplitude>" + 1.0 + "</Amplitude>");
    // text.println("\t </ScalarFunction>");
    // text.println("\t</ScalarFunctions>");
    // text.println();
    //
    // text.println("\t<LoadCombinations>");
    // text.println("\t <LoadCombination label='1_PP'>");
    // text.println("\t <LoadCase loading='C1' inc='false'
    // scalarFunction='Constant' />");
    // text.println("\t </LoadCombination>");
    // text.println("\t</LoadCombinations>");
    // text.println();

    text.println("</Insane>");
    text.close();
  }

  /**
   * Return the TranscriptionModel.
   * 
   * @return the model the TranscriptionModel.
   */
  public TranscriptionModel getModel() {
    return model;
  }

  /**
   * Set the TranscriptionModel to model.
   * 
   * @param model the model to set
   */
  public void setModel(TranscriptionModel model) {
    this.model = model;
  }

  /**
   * Return the String.
   * 
   * @return the fileName the String.
   */
  public String getFileName() {
    return fileName;
  }

  /**
   * Set the String to fileName.
   * 
   * @param fileName the fileName to set
   */
  public void setFileName(String fileName) {
    this.fileName = fileName;
  }

}
