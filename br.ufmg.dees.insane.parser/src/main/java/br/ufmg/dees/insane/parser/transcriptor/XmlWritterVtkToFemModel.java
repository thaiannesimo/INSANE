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

import br.ufmg.dees.insane.parser.transcriptor.modeldata.CrackTranscription;
import br.ufmg.dees.insane.parser.transcriptor.modeldata.ElementTranscription;
import br.ufmg.dees.insane.parser.transcriptor.modeldata.MaterialTranscription;
import br.ufmg.dees.insane.parser.transcriptor.modeldata.NodeTranscription;
import br.ufmg.dees.insane.parser.transcriptor.modeldata.SectionTranscription;
import br.ufmg.dees.insane.parser.transcriptor.modeldata.SurfaceDiscontinuityTranscription;
import br.ufmg.dees.insane.parser.transcriptor.modeldata.TranscriptionModel;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintStream;

/**
 * Class responsible for writing a file with information from the data model of VTK.
 * @author Kelson Wolff & Roque Pitangueira
 * @since July 2017
 */
public class XmlWritterVtkToFemModel {
  
  private TranscriptionModel model;
  private String fileName;

  /**
   * The constructor of this class.
   * @param fileName file
   */
  public XmlWritterVtkToFemModel(String fileName) {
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
    text.println();
    text.println("  <Solution class='StaticEquilibriumPath'>");
    text.println("    <SolverType>20</SolverType>");
    text.println("    <NumMaxSteps>100</NumMaxSteps>");
    text.println("    <Step class=\"StandardNewtonRaphson\">");
    text.println("      <NumMaxIterations>5</NumMaxIterations>");
    text.println("      <Tolerance>1.0E-5</Tolerance>");
    text.println("      <ConvergenceType>1</ConvergenceType>");
    text.println("      <EquilibriumType>1</EquilibriumType>");
    text.println("      <LoadFactorMultiplier>1</LoadFactorMultiplier>");
    text.println("    </Step>");
    text.println();
    text.println("    <IterativeStrategyList>");
    text.println("      <IterativeStrategy class=\"DisplacementControl\" LoadFactor=\"-5.0E-1\">");
    text.println("        <NodeControl>00</NodeControl>");
    text.println("        <DirectionControl>z</DirectionControl>");
    text.println("      </IterativeStrategy>");
    text.println("    </IterativeStrategyList>");
    text.println("  </Solution>");
    text.println();
    text.println("  <Model class='" + model.getClassC() + "'>");
    text.println("    <ProblemDriver>" + model.getProblemP() + "</ProblemDriver>");
    text.println("    <GlobalAnalysisModel>" + model.getAnalysis() + "</GlobalAnalysisModel>");
    text.println();

    MaterialTranscription[] materiais = model.getMaterials();
    text.println("    <MaterialList>");
    for (int i = 0; i < materiais.length; i++) {
      text.println("      <Material class='" + materiais[i].getClassM() + "' label='" + materiais[i].getId() + "'>");
      text.println("        <Elasticity>" + materiais[i].getE() + "</Elasticity>");
      text.println("        <Poisson>" + materiais[i].getN() + "</Poisson>");
      text.println("        <ShearModulus>" + materiais[i].getG() + "</ShearModulus>");
      text.println("        <FractureEnergy>" + materiais[i].getFractureEnery() + "</FractureEnergy>");
      text.println("        <TensileStrength>" + materiais[i].getFt() + "</TensileStrength>");
      text.println("        <InitialCrackShearStiffness>" + materiais[i].getInitCrackShearStiff() + "</InitialCrackShearStiffness>");
      text.println("        <IntermediateCrackShearStiffness>" + materiais[i].getIntermedCrackShearStiff() + "</IntermediateCrackShearStiffness>");
      text.println("        <CriticalOpening>" + materiais[i].getCriticalOpening() + "</CriticalOpening>");
      text.println("      </Material>");
    }
    text.println("    </MaterialList>");
    text.println();

    SectionTranscription[] secoes = model.getSections();
    text.println("    <DegenerationList>");
    for (int i = 0; i < secoes.length; i++) {
      text.println("      <Degeneration class='" + secoes[i].getClasse() + "' label='" + secoes[i].getId() + "'>");
      text.println("        <Height>" + secoes[i].getH() + "</Height>");
      text.println("        <CSMaterial>" + secoes[i].getMat().getId() + "</CSMaterial>");
      text.println("        <Thickness>" + secoes[i].getT() + "</Thickness>");
      text.println("      </Degeneration>");
    }
    text.println("    </DegenerationList>");
    text.println();
    
    text.println("    <EnrichmentList>");
    text.println("      <Enrichment class='PolynomialEnrichment' label='Enrich1Poly'>");
    text.println("        <X>0</X>");
    text.println("        <Y>0</Y>");
    text.println("        <Z>0</Z>");
    text.println("      </Enrichment>");
    text.println("    </EnrichmentList>");
    text.println();

    NodeTranscription[] nos = model.getNodes();
    text.println("    <NodeList>");
    for (int i = 0; i < nos.length; i++) {
      text.println("      <Node label='" + nos[i].getId() + "'>");
      text.println("         <Coord>" + nos[i].printCoord() + "</Coord>");
      text.println("         <NodeValues>");
      text.println("           <DOFLabels>" + nos[i].dofFem() + "</DOFLabels>");
      text.println("           <Restraints>" + nos[i].printRestraint() + "</Restraints>");
      text.println("           <PreDisplacements>" + nos[i].printPreDisplacements() + "</PreDisplacements>");
      text.println("           <EnrichmentType>" + "</EnrichmentType>");
      text.println("           <ScalingFactor>" + String.valueOf(1.0) + "</ScalingFactor>"); 
      text.println("         </NodeValues>");
      text.println("      </Node>");
    }
    text.println("    </NodeList>");
    text.println();

    ElementTranscription[] elementos = model.getElements();
    text.println("    <ElementList>");
    for (int i = 0; i < elementos.length; i++) {
      text.println("      <Element class='" + elementos[i].getClasse() + "' label='" + elementos[i].getId() + "'>");
      text.println("        <Incidence>" + elementos[i].printInc() + "</Incidence>");
      text.println("        <AnalysisModel>" + elementos[i].getMd().getAnalysis() + "</AnalysisModel>");
      text.println("        <IntegrationOrder>" + elementos[i].printOrdInt() + "</IntegrationOrder>");
      text.println("        <ConstitutiveModel>" + elementos[i].getConstitutiveModel() + "</ConstitutiveModel>");
      text.println("        <ElmDegenerations>" + elementos[i].getSec().getId() + "</ElmDegenerations>");
      text.println("      </Element>");
    }
    text.println("    </ElementList>");
    text.println();
    
    CrackTranscription crackPropagation = model.getCrack();
    if (crackPropagation != null) {
      text.println("    <IsWithCrackPropagation boolean='" + crackPropagation.isWithCrackPropagation() + "'>");
      text.println("      <OnlyOneCrack>" + crackPropagation.isOnlyOneCrack() + "</OnlyOneCrack>");
      text.println("    </IsWithCrackPropagation>");
      text.println();
    } else {
      text.println("    <IsWithCrackPropagation boolean='false'>");
      text.println("      <OnlyOneCrack>true</OnlyOneCrack>");
      text.println("    </IsWithCrackPropagation>");
      text.println();
    }
    
    SurfaceDiscontinuityTranscription surfaceDiscontinuity = model.getSurfaceDiscontinuity();
    if (surfaceDiscontinuity != null) {
      text.println("    <SurfaceDiscontinuityList>");
      text.println("      <SurfaceDiscontinuity class='" + surfaceDiscontinuity.getDiscontinuityClass() + "' label='surface discontinuity'>");
      text.println("        <NumberOfIntegrationPoints>" + surfaceDiscontinuity.getNumberOfIntegrationPoints() + "</NumberOfIntegrationPoints>");
      text.println("        <NumberOfAdditionalBranchEnrichedLayers>" + Integer.valueOf(0) + "</NumberOfAdditionalBranchEnrichedLayers>");
      text.println("        <DiscardBranchEnrichedElementsOnDCMComputations>" + Boolean.valueOf(true) + "</DiscardBranchEnrichedElementsOnDCMComputations>");
      text.println("        <TreatBlendingElements>" + Boolean.valueOf(false) + "</TreatBlendingElements>");
      text.println("        <OffsetSurfaceDiscontinuity>" + Boolean.valueOf(true) + "</OffsetSurfaceDiscontinuity>");
      text.println("        <DisplacedMeshScaleFactor>" + Double.valueOf(1.0) + "</DisplacedMeshScaleFactor>");
      text.println("        <PolynomialEnrichmentDegree>" + Integer.valueOf(0) + "</PolynomialEnrichmentDegree>");
      text.println("        <PolynomialEnrichmentRegionVertex1>" + Double.valueOf(0.0) + " " + Double.valueOf(0.0) + " " + Double.valueOf(0.0) +  "</PolynomialEnrichmentRegionVertex1>");
      text.println("        <PolynomialEnrichmentRegionVertex2>" + Double.valueOf(0.0) + " " + Double.valueOf(0.0) + " " + Double.valueOf(0.0) +  "</PolynomialEnrichmentRegionVertex2>");
      text.println("        <GlobalCrackFrontConormalVector>" + Double.valueOf(0.0) + " " + Double.valueOf(0.0) + " " + Double.valueOf(0.0) +  "</GlobalCrackFrontConormalVector>");
      text.println("        <GlobalCrackFrontNormalVector>" + Double.valueOf(0.0) + " " + Double.valueOf(0.0) + " " + Double.valueOf(0.0) + "</GlobalCrackFrontNormalVector>");
      text.println("        <GlobalCrackFrontTangentVector>" + Double.valueOf(0.0) + " " + Double.valueOf(0.0) + " " + Double.valueOf(0.0) + "</GlobalCrackFrontTangentVector>");
      text.println("        <PhiCCWAboveFactor>" + Double.valueOf(1.0) + "</PhiCCWAboveFactor>");
      text.println("        <IsCohesiveCrack>" + Boolean.valueOf(false) + "</IsCohesiveCrack>");
      text.println("        <PrescribedCrackFrontAdvance>" + Double.valueOf(0.0) + "</PrescribedCrackFrontAdvance>");
      text.println("        <CrackMustCompletelySplitTheSolid>" + Boolean.valueOf(false) + "</CrackMustCompletelySplitTheSolid>");
      text.println("        <FixedCrackDirectionVector>" + Double.valueOf(0.0) + " " + Double.valueOf(0.0) + " " + Double.valueOf(0.0) + "</FixedCrackDirectionVector>");
      text.println("        <ApplyAveragedAdvanceVector>" + Boolean.valueOf(false) + "</ApplyAveragedAdvanceVector>");
      text.println("        <IsSGFEM>" + Boolean.valueOf(false) + "</IsSGFEM>");
      text.println("        <IsCohesiveCrackLengthControl>" + Boolean.valueOf(false) + "</IsCohesiveCrackLengthControl>");
      text.println("        <NotchLength>" + Double.valueOf(0.00) + "</NotchLength>");
      text.println("        <RateOfHybridCriterionForCrackDirection>" + Double.valueOf(0.00) + "</RateOfHybridCriterionForCrackDirection>");
      text.println("      </SurfaceDiscontinuity>");
      text.println("    </SurfaceDiscontinuityList>");
    }
    
    text.println("  </Model>");
    text.println();

    nos = model.getNodes();
    boolean hasLoad = false;
    text.println("  <LoadingList>");
    text.println("    <Loading label='C1'>");
    for (int i = 0; i < nos.length; i++) {
      if (nos[i].hasPointLoad()) {
        hasLoad = true;
        text.println("       <PointLoad elm='" + nos[i].getPointLoadElementId() + "'>");
        text.println("         <Point>" + nos[i].printCoord() + "</Point>");
        text.println("         <Load>" + nos[i].printNodalLoad() + "</Load>"); 
        text.println("       </PointLoad>");
      }
    }
    if (!hasLoad) {
      text.println("       <PointLoad elm='E1'>");
      text.println("         <Point>0.0 0.0 0.0</Point>");
      text.println("         <Load>0.000E00 0.000E00 0.000E00</Load>");
      text.println("       </PointLoad>");
    }
    text.println("    </Loading>");
    text.println("  </LoadingList>");
    text.println(); 

    text.println("  <ScalarFunctions>");
    text.println("    <ScalarFunction type='ConstantFunction' label='Constant'>");
    text.println("      <Amplitude>" + 1.0 + "</Amplitude>");
    text.println("    </ScalarFunction>");
    text.println("  </ScalarFunctions>");
    text.println();

    text.println("  <LoadCombinations>");
    text.println("    <LoadCombination label='1_PP'>");
    text.println("      <LoadCase loading='C1' inc='true' scalarFunction='Constant' />");
    text.println("    </LoadCombination>");
    text.println("  </LoadCombinations>");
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
