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

import br.ufmg.dees.insane.parser.transcriptor.modeldata.ElementLoadTranscription;
import br.ufmg.dees.insane.parser.transcriptor.modeldata.ElementTranscription;
import br.ufmg.dees.insane.parser.transcriptor.modeldata.LoadingTranscription;
import br.ufmg.dees.insane.parser.transcriptor.modeldata.MaterialTranscription;
import br.ufmg.dees.insane.parser.transcriptor.modeldata.NodeTranscription;
import br.ufmg.dees.insane.parser.transcriptor.modeldata.SectionTranscription;
import br.ufmg.dees.insane.parser.transcriptor.modeldata.TranscriptionModel;

import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * Class responsible for writing a file with information from the data model of ANSYS.
 * @author Igor Silva & Samuel Penna
 * @since 14/12/2011
 */

public class XmlWritterAnsysToFemModel {

  private TranscriptionModel model;
  private String fileName;

  /**
   * The constructor of this class.
   * @param fileName file
   */
  public XmlWritterAnsysToFemModel(String fileName) {
    this.fileName = fileName;
    this.model = new TranscriptionModel();
  }

  /**
   * fillXmlFromModelData method.
   * @throws IOException e
   */
  public void fillXmlFromModelData() throws IOException {

    String nomeArq = fileName;
    File arquivodesaida = new File(nomeArq);
    DataOutputStream fo = new DataOutputStream(new FileOutputStream(arquivodesaida));
    PrintStream text = new PrintStream(fo);

    text.println("<?xml version='1.0' encoding='utf-8'?>");
    text.println("<Insane xmlns='http://www.dees.ufmg.br' xmlns:xsi='http://www.w3.org/2001/XMLSchema-instance' xsi:schemaLocation='http://www.dees.ufmg.br insane.xsd'>\n");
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
      text.println("\t     <Coord>" + nos[i].printCoord() + "</Coord>");
      text.println("\t     <NodeValues>");
      text.println("\t       <DOFLabels>" + nos[i].dofFem() + "</DOFLabels>");
      text.println("\t       <Restraints>" + nos[i].printRestraint() + "</Restraints>");
      text.println("\t     </NodeValues>");
      text.println("\t  </Node>");
    }
    text.println("\t</NodeList>");
    text.println();

    ElementTranscription[] elementos = model.getElements();
    text.println("\t<ElementList>");
    for (int i = 0; i < elementos.length; i++) {
      text.println("\t  <Element class='" + elementos[i].getClasse() + "' label='" + elementos[i].getId() + "'>");
      text.println("\t     <Incidence>" + elementos[i].printInc() + "</Incidence>");
      text.println("\t     <AnalysisModel>" + elementos[i].getMd().getAnalysis() + "</AnalysisModel>");
      text.println("\t     <ConstitutiveModel>" + elementos[i].getConstitutiveModel() + "</ConstitutiveModel>");
      text.println("\t     <ElmDegenerations>" + elementos[i].getSec().getId() + "</ElmDegenerations>");
      text.println("\t  </Element>");
    }
    text.println("\t</ElementList>");
    text.println();
    text.println("</Model>");
    text.println();

    NodeTranscription[] nodeList = null;
    ArrayList<ElementLoadTranscription> elementLineLoads = null;
    if (model.isLoading()) {
      LoadingTranscription load = model.getCar();
      nodeList = load.getNodalLoadList();
      elementLineLoads = load.getElementLineLoads();
    }
    text.println("\t<LoadingList>");
    text.println("\t  <Loading label='C1'>");
    
    if (!model.isLoading()) {
      text.println("\t     <NodeLoad node='1'>0 0 0</NodeLoad>");
    } else {
      if (nodeList != null) {
        for (NodeTranscription node : nodeList) {
          text.println("\t     <NodeLoad node='" + node.getId() + "'>" + node.getLoadX() + " " + node.getLoadY()
              + " " + node.getLoadZ() + " </NodeLoad>");
        }
      }
      if (elementLineLoads != null) {
        for (ElementLoadTranscription loadLine : elementLineLoads) {
          text.println("     <LineLoad elm='" + loadLine.getElement().getId() + "'>");
          text.println("         <PointLoad>");
          text.println("          <Point>" + loadLine.getPointLoads().get(0).getCoord().getX() + " " 
              + loadLine.getPointLoads().get(0).getCoord().getY() + " "
              + loadLine.getPointLoads().get(0).getCoord().getZ() + "</Point>");
          text.println("          <Load>" + loadLine.getPointLoads().get(0).getLoad(0) + " "
              + loadLine.getPointLoads().get(0).getLoad(1) + "</Load>");
          text.println("         </PointLoad>");
         
          text.println("         <PointLoad>");
          text.println("          <Point>" + loadLine.getPointLoads().get(1).getCoord().getX() + " " 
              + loadLine.getPointLoads().get(1).getCoord().getY() + " "
              + loadLine.getPointLoads().get(1).getCoord().getZ() + "</Point>");
          text.println("          <Load>" + loadLine.getPointLoads().get(1).getLoad(0) + " "
              + loadLine.getPointLoads().get(1).getLoad(1) + "</Load>");
          text.println("         </PointLoad>");
          text.println("      </LineLoad>");
        }
      }
    }
    text.println("\t  </Loading>");
    text.println("\t</LoadingList>");
    text.println();

    text.println("\t<ScalarFunctions>");
    text.println("\t  <ScalarFunction type='ConstantFunction' label='Constant'>");
    text.println("\t     <Amplitude>" + 1.0 + "</Amplitude>");
    text.println("\t  </ScalarFunction>");
    text.println("\t</ScalarFunctions>");
    text.println();

    text.println("\t<LoadCombinations>");
    text.println("\t  <LoadCombination label='1_PP'>");
    text.println("\t     <LoadCase loading='C1' inc='false' scalarFunction='Constant' />");
    text.println("\t  </LoadCombination>");
    text.println("\t</LoadCombinations>");
    text.println();

    text.println("</Insane>");
    text.close();
  }

  /**
   * Return the TranscriptionModel.
   * @return the model the TranscriptionModel.
   */
  public TranscriptionModel getModel() {
    return model;
  }

  /**
   * Set the TranscriptionModel to model.
   * @param model the model to set
   */
  public void setModel(TranscriptionModel model) {
    this.model = model;
  }

  /**
   * Return the String.
   * @return the fileName the String.
   */
  public String getFileName() {
    return fileName;
  }

  /**
   * Set the String to fileName.
   * @param fileName the fileName to set
   */
  public void setFileName(String fileName) {
    this.fileName = fileName;
  }

}
