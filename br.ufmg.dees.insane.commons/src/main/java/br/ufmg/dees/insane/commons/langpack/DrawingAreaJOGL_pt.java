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

package br.ufmg.dees.insane.commons.langpack;

import java.util.ListResourceBundle;

/**
 * Class containing localized settings for package
 * br.dees.ufmg.insane.drawingAreaJOGL<br>
 * Portuguese version.
 * 
 * @author Carlos Henrique Belem Vilela
 * @since 19 March 09
 */
public class DrawingAreaJOGL_pt extends ListResourceBundle {

  /**
   * {@inheritDoc}.
   **/
  @Override
  protected Object[][] getContents() {
    return CONTENTS;
  }

  static final Object[][] CONTENTS = {

      // Dialogs

      // Commons
      { "dlgVertexID", "ID do vértice" },
      { "dlgCoordX", "Coord. X" },
      { "dlgCoordX2", "Coord. X" },
      { "dlgCoordY", "Coord. Y" },
      { "dlgCoordY2", "Coord. Y" },
      { "dlgCoordZ", "Coord. Z" },
      { "dlgCoordZ2", "Coord. Z" },
      { "dlgEdgeID", "ID da aresta" },
      { "dlgFaceID", "ID da face" },

      { "dlgStart", "Inicial" },
      { "dlgEnd", "Final" },
      { "dlgCenter", "Centro" },

      { "dlgFill", "Preencher polígono (face)" },
      { "dlgExisting", "Usar vértice existente" },
      { "dlgExisting2", "Vértice existente" },
      { "dlgCreateNew", "Criar novo vértice" },
      { "dlgFit", "Enquadrar o desenho automaticamente." },

      { "dlgApply", "Aplicar" },
      { "dlgAccept", "Aceitar" },
      { "dlgCancel", "Cancelar" },
      { "dlgClose", "Fechar" },
      { "dlgNull", "nulo" },
      { "dlgSelect", "Selec." },

      { "dlgVertexExists", "Este vértice já existe!" },
      { "dlgEdgeExists", "Esta aresta já existe!" },
      { "dlgFaceExists", "Esta face já existe!" },

      // Lock Z Dialog
      { "dlgLockZTitle", "Fixar coordenada Z" },
      { "dlgLockZPR", "Escolher referÊncia" },
      { "dlgLockZUR", "Usar referência" },

      // Break Edge Relative Dialog
      { "dlgBERTitle", "Quebrar relativo" },
      { "dlgBERPanelInfo", "Informações" },
      { "dlgBERLenght", "Comprim." },
      { "dlgBERPanelFeat", "Características" },
      { "dlgBERRefV", "V. de referência:" },
      { "dlgBERStart", "inicial" },
      { "dlgBEREnd", "final" },
      { "dlgBERDist", "Distância" },
      { "dlgBERHalf", "Meio" },

      // Select Vertex
      { "dlgSVDTitle", "Selecionar vértice" },
      { "dlgSVDMessage1", "Esses vértices foram selecionados: " },
      { "dlgSVDMessage2", " Escolha um entre eles" },

      // Color Settings Dialog
      { "dlgCSTitle", "Configurações de cor" },
      { "dlgCSElements", "Elementos" },
      { "dlgCSVertices", "Vértices" },
      { "dlgCSCtrl", "Pontos de controle" },
      { "dlgCSEdges", "Arestas" },
      { "dlgCSFID", "ID de faces" },
      { "dlgCSDA", "Área de desenho" },
      { "dlgCSGrid", "Grade" },
      { "dlgCSSelV", "Vértices selecionados" },
      { "dlgCSSelE", "Arestas selecionadas" },
      { "dlgCSSelF", "Faces selecionadas" },

      // Configure Elements Dialog
      { "dlgCETitle", "Configurar Elementos" },
      { "dlgCEPanelVertices", "Vértices" },
      { "dlgCEVerticesColor", "Cor" },
      { "dlgCEVerticesShow", "Mostrar" },
      { "dlgCEVerticesID", "ID ligado" },
      { "dlgCEVerticesSelectable", "Selecionável" },
      { "dlgCEVerticesFontSize", "Tam. da fonte" },
      { "dlgCEVerticesMarkSize", "Tam. da marca" },
      { "dlgCEVerticesShowCoords", "Mostrar coordenadas" },
      { "dlgCEPanelEdges", "Arestas" },
      { "dlgCEEdgesColor", "Cor" },
      { "dlgCEEdgesShow", "Mostrar" },
      { "dlgCEEdgesID", "ID ligado" },
      { "dlgCEEdgesSelectable", "Selecionável" },
      { "dlgCEEdgesFontSize", "Tam. da fonte" },
      { "dlgCEEdgesShowCtrl", "Mostrar pts. de controle" },
      { "dlgCEPanelFaces", "Faces" },
      { "dlgCEFacesColor", "Cor" },
      { "dlgCEFacesShow", "Mostrar" },
      { "dlgCEFacesID", "ID ligado" },
      { "dlgCEFacesSelectable", "Selecionável" },
      { "dlgCEFacesFontSize", "Tam. da fonte" },
      { "dlgCEFacesFilling", "Preenchimento" },
      { "dlgCEPanelAttributes", "Atributos" },
      { "dlgCEPanelNode", "Nó" },
      { "dlgCEShowRestraints", "Mostrar restrições" },
      { "dlgCEShowSprings", "Mostrar molas" },
      { "dlgCEShowPreDisp", "Mostrar pré-deslocamentos" },
      { "dlgCEShowNodalLoads", "Mostrar carregamento nodal" },
      { "dlgCEPanelElement", "Elemento" },
      { "dlgCEShowReleases", "Mostrar liberações" },
      { "dlgCEShowTemperature", "Mostrar variações de temperatura" },
      { "dlgCEShowCrossSection", "Mostrar ID das seções transversais" },
      { "dlgCEShowElementLoads", "Mostrar carregamento no elemento" },

      // Copy Object Dialog
      { "dlgCOTitle", "Copiar Objetos" },
      { "dlgCOPanelVertices", "Vértices a copiar" },
      { "dlgCOPanelEdges", "Arestas a copiar" },
      { "dlgCOPanelFaces", "Faces a copiar" },
      { "dlgCOPanelBase", "Ponto base" },
      { "dlgCOGetBasePoint", "Pegar ponto base" },
      { "dlgCOPanelFinal", "Ponto final" },
      { "dlgCOGetFinalPoint", "Pegar ponto final" },
      { "dlgCOExistingVertex", "Vértice existente" },
      { "dlgCONonExistingVertex", "Vértice não existente" },
      { "dlgCOGetPointFromView", "Pegar ponto da vista" },
      { "dlgCOError", "Erro na entrada de dados" },
      { "dlgCOError1", "1- As coordenadas do vértice devem ser números reais;" },
      { "dlgCOError2", "\n2- O ID deve ser válido." },
      { "dlgCOError3", "Os vértices devem ser diferentes." },
      { "dlgCOError4", "Nenhum objeto foi selecionado." },

      // Divide Edges Dialog
      { "dlgDETitle", "Dividir Arestas" },
      { "dlgDEPanelCharacteristics", "Características" },
      { "dlgDEDivideIn", "Dividir em" },
      { "dlgDESegments", "segmentos." },
      { "dlgDEOnlyNew", "Apenas inserir novos vértices." },
      { "dlgDEBreak", "Quebrar nas interseções." },
      { "dlgDEMsg1", "ATENÇÂO: Quando se quebra a aresta" },
      { "dlgDEMsg2", "original, este comando cria arestas retas" },
      { "dlgDEMsg3", "conectando seus vértices." },
      { "dlgDEError", "Erro na entrada de dados" },
      { "dlgDEError1", "O número de segmentos deve ser um inteiro positivo" },

      // Draw Arc Dialog
      { "dlgDATitle", "Desenhar Arco" },
      { "dlgDAMakeCircularRegion", "Formar região circular (polígono fechado)" },
      { "dlgDAMsg1", "ATENÇÂO: As distâncias entre o centro e o vértice inicial e o "
        + "vértice final devem ser iguais." },
      { "dlgDAMsg2", "Se não, use os comandos 'desenhar curva cúbica' ou "
        + "'desenhar curva quadrática'." },
      { "dlgDAError", "Erro na entrada de dados" },
      { "dlgDAError1", "1-  As coordenadas do vértice devem ser números reais;" },
      { "dlgDAError2", "\n2- O ID deve ser válido." },
      { "dlgDAError3", "Os vértices devem ser diferentes." },
      { "dlgDAMsgDist1", "\nDistância CENTRO-INICIAL = " },
      { "dlgDAMsgDist2", "\nDistância CENTRO-FINAL = " },
      { "dlgDAMsgDist3", "As distâncias entre os pares [centro-inicial] e "
        + "[centro-final] são diferentes:" },

      // Draw Circle Dialog
      { "dlgDCTitle", "Desenhar círculo" },
      { "dlgDCUseExisting", "Usar vértice existente" },
      { "dlgDCVertexID", "ID do vértice" },
      { "dlgDCCreateNew", "Criar novo vértice" },
      { "dlgDCPanelExisting", "Vértice existente" },
      { "dlgDCPanelNew", "Novo vértice" },
      { "dlgDCRay", "Raio" },
      { "dlgDCEdgePosition", "Posição do vértice" }, 
      { "dlgDCRight", "Direita" },
      { "dlgDCLeft", "Esquerda" },
      { "dlgDCUp", "Acima" },
      { "dlgDCDown", "Abaixo" },
      { "dlgDCError", "Erro na entrada de dados" },
      { "dlgDCError2", "\n2- As coordenadas do vértice devem ser números reais." },
      { "dlgDCError1", "1- O raio deve ser um número real positivo;" },
      { "dlgDCError3", "\n2- O ID deve ser válido." },

      // Draw Cubic Curve Dialog
      { "dlgDCCTitle", "Desenhar curva cúbica" },
      { "dlgDCCControl1", "Controle 1" },
      { "dlgDCCControl2", "Controle 2" },
      { "dlgDCCClosePoly", "Formar região circular (polígono fechado) usando o ponto controle 1." },
      { "dlgDCCError", "Erro na entrada de dados" },
      { "dlgDCCError1", "1- As coordenadas do vértice devem ser números reais;" },
      { "dlgDCCError2", "\n2- O ID deve ser válido;" },
      { "dlgDCCError3", "\n3- Os vértices devem ser diferentes." },

      // Draw Edge Dialog
      { "dlgDEdTitle", "Desenhar Aresta" },
      { "dlgDEPanelV1", "Vértice 1" },
      { "dlgDEPanelV2", "Vértice 2" },
      { "dlgDEdError", "Erro na entrada de dados" },
      { "dlgDEdError1", "1- As coordenadas do vértice devem ser números reais;" },
      { "dlgDEdError2", "\n2- O ID deve ser válido." },
      { "dlgDEdError3", "Os vértices devem ser diferentes" },

      // Draw Circular Face Dialog (DrawFaceCirDialog)
      { "dlgDCFTitle", "Desenhar face circular" },

      // Draw Rectangular Face Dialog (DrawFaceRecDialog)
      { "dlgDRFTitle", "Desenhar face retangular" },
      { "dlgDRFPanelV1", "Vértice 1 (centro)" },
      { "dlgDRFPanelV2", "Vértice 2 (borda)" },
      { "dlgDRFMsg", "ATENÇÃO: Os vértices formam a diagonal do retângulo." },

      // Draw Wall (DrawWallDialog)
      { "dlgDWTitle", "Desenhar chapa" },
      { "dlgDWMsg", "ATENÇÃO: Os vértices formam a diagonal da chapa." },
      { "dlgDWSub", "Subdivisões" },
      { "dlgDWHor", "Horizontal" },
      { "dlgDWVer", "Vertical" },
      { "dlgDWPanelV1", "Vértice 1" },
      { "dlgDWPanelV2", "Vértice 2" },

      // Draw Frame Wall (DrawFrameWallDialog)
      { "dlgDFWTitle", "Desenhar chapa reticulada" },
      { "dlgDFWMsg", "ATENÇÃO: Os vértices formam a diagonal da chapa." },
      { "dlgDFWSub", "Subdivisões" },
      { "dlgDFWHor", "Horizontal" },
      { "dlgDFWVer", "Vertical" },
      { "dlgDFWPanelV1", "Vértice 1" },
      { "dlgDFWPanelV2", "Vértice 2" },

      // Draw Slab (DrawSlabDialog)
      { "dlgDSTitle", "Desenhar placa" },
      { "dlgDSMsg", "ATENÇÃO: Os vértices formam a diagonal da placa." },
      { "dlgDSSub", "Subdivisões" },
      { "dlgDSAxisX", "Eixo X" },
      { "dlgDSAxisY", "Eixo Y" },

      // Draw Frame Slab (DrawFrameSlabDialog)
      { "dlgDFSTitle", "Desenhar placa reticulada" },
      { "dlgDFSMsg", "ATENÇÃO: Os vértices formam a diagonal da placa." },
      { "dlgDFSSub", "Subdivisões" },
      { "dlgDFSAxisX", "Eixo X" },
      { "dlgDFSAxisY", "Eixo Y" },

      // Draw Spherical Dome (DrawSphericalDomeDialog)
      { "dlgDSDTitle", "Desenhar domo esférico" },
      { "dlgDSDVertexCenter", "Vértice (centro)" },
      { "dlgDSDRay", "Raio" },
      { "dlgDSDRaySize", "Tamanho" },
      { "dlgDSDOrientation", "Orientação (eixo Z)" },
      { "dlgDSDZPositive", "Z positivo" },
      { "dlgDSDZNegative", "Z negativo" },
      { "dlgDSDSub", "Subdivisões" },
      { "dlgDSDTrop", "Trópicos" },
      { "dlgDSDMeridian", "Meridianos" },
      { "dlgDSDError1", "ERRO: o formato dos números está errado!" },
      { "dlgDSDError2", "\n\n1- As coordenadas do centro e o raio devem ser números reais." },
      { "dlgDSDError3", "\n2- O raio deve ser positivo." },
      { "dlgDSDError4", "\n3- As subdivisões (trópicos e meridianos) "
         + "devem ser números inteiros: trópicos >= 0 e meridianos >= 4." },

      // Draw Frame Spherical Dome (DrawFrameSphericalDomeDialog)
      { "dlgDFSDTitle", "Desenhar domo esférico reticulado" },
      { "dlgDFSDVertexCenter", "Vértice (centro)" },
      { "dlgDFSDRay", "Raio" },
      { "dlgDFSDRaySize", "Tamanho" },
      { "dlgDFSDOrientation", "Orientação (eixo Z)" },
      { "dlgDFSDZPositive", "Z positivo" },
      { "dlgDFSDZNegative", "Z negativo" },
      { "dlgDFSDDim", "Dimensões angulares" },
      { "dlgDFSDHor", "Horizontal" },
      { "dlgDFSDVer", "Vertical" },
      { "dlgDFSDSub", "Subdivisões" },
      { "dlgDFSDTrop", "Trópicos" },
      { "dlgDFSDMeridian", "Meridianos" },
      { "dlgDFSDError1", "ERRO: o formato dos números está errado!" },
      { "dlgDFSDError2", "1- As coordenadas do centro e o raio devem ser números reais;" },
      { "dlgDFSDError3", "\n2- O raio deve ser positivo;" },
      { "dlgDFSDError4",
        "\n3- As dimensões angulares (horizontal e vertical) "
        + "devem ser números reais (0 < horizontal <= 360 \n    e 0 < vertical <= 90);" },
      { "dlgDFSDError5",
        "\n4- As subdivisões (trópicos e meridianos) "
        + "devem ser números inteiros (trópicos >= 1 e meridianos >= 3)." },
      { "dlgDSDWMsg", "ATENÇÃO: este atalho apagará toda a geometria atual" },

      // Draw Plane Shell (DrawPlaneShellDialog)
      { "dlgDPSTitle", "Desenhar casca plana" },
      { "dlgDPSVertex1", "Vértice 1" },
      { "dlgDPSVertex2", "Vértice 2" },
      { "dlgDPSSubdivisions", "Subdivisões" },
      { "dlgDPSSubHor", "Horizontal" },
      { "dlgDPSSubVer", "Vertical" },
      { "dlgDPSSpace", "Espaço" },
      { "dlgDPSXY", "Plano XY" },
      { "dlgDPSYZ", "Plano YZ" },
      { "dlgDPSXZ", "Plano XZ" },
      { "dlgDPSError", "ERRO: o formato dos números está errado!" },
      { "dlgDPSError1", "\n\n1- As coordenadas dos vértices devem ser números reais." },
      { "dlgDPSError2", "\n2- As subdivisões (horizontal e vertical) devem ser " 
        + "inteiros positivos." },
      { "dlgDPSError3", "ERRO: não é possível fazer, nesse plano, um "
        + "retângulo com os vértices dados." },

      // Draw Frame Plane Shell (DrawFramePlaneShellDialog)
      { "dlgDFPSTitle", "Desenhar casca plana reticulada" },
      { "dlgDFPSVertex1", "Vértice 1" },
      { "dlgDFPSVertex2", "Vértice 2" },
      { "dlgDFPSSubdivisions", "Subdivisões" },
      { "dlgDFPSSubHor", "Horizontal" },
      { "dlgDFPSSubVer", "Vertical" },
      { "dlgDFPSSpace", "Espaço" },
      { "dlgDFPSXY", "Plano XY" },
      { "dlgDFPSYZ", "Plano YZ" },
      { "dlgDFPSXZ", "Plano XZ" },
      { "dlgDFPSError", "ERRO: o formato dos números está errado!" },
      { "dlgDFPSError1", "\n\n1- As coordenadas dos vértices devem ser números reais." },
      { "dlgDFPSError2", "\n2- As subdivis~pes (horizontal e vertical) devem ser " 
        + "inteiros positivos." },
      { "dlgDFPSError3", "ERRO: não é possível fazer, nesse plano, um "
              + "retângulo com os vértices dados." },

      // Draw Cylindrical Shell (DrawCylindricalShellDialog)
      { "dlgDCYSTitle", "Desenhar casca cilíndrica" },
      { "dlgDCYSVertex", "Vértice (eixo de rot.)" },
      { "dlgDCYSSubdivisions", "Subdivisões" },
      { "dlgDCYSSubHor", "Horizontal" },
      { "dlgDCYSSubVer", "Vertical" },
      { "dlgDCYSDim", "Dimensões" },
      { "dlgDCYSAngle", "Ângulo" },
      { "dlgDCYSAngleD", "°" },
      { "dlgDCYSSize", "Comprimento" },
      { "dlgDCYSRay", "Raio" },
      { "dlgDCYSError", "Erro na entrada de dados" },
      { "dlgDCYSError1", "\n\n1- As coordenadas do vértice e o raio devem ser números" 
        + " reais (raio > 0)." },
      { "dlgDCYSError2", "\n2- As subdivisões (horizontal e vertical) devem ser " 
        + "inteiros positivos." },
      { "dlgDCYSError3", "\n3- O ângulo e o comprimento do cilindro devem"
        + " ser números reais (ângulo ≠ 0  e  comprimento > 0)." },

      // Draw Frame Cylinder (DrawFrameCylindricalShellDialog)
      { "dlgDFCYSTitle", "Desenhar casca cilíndrica reticulada" },
      { "dlgDFCYSVertex", "Vértice (eixo)" },
      { "dlgDFCYSSubdivisions", "Subdivisões" },
      { "dlgDFCYSSubHor", "Horizontal" },
      { "dlgDFCYSSubVer", "Vertical" },
      { "dlgDFCYSDim", "Dimensões" },
      { "dlgDFCYSAngle", "Ângulo" },
      { "dlgDFCYSAngleD", "°" },
      { "dlgDFCYSSize", "Comprimento" },
      { "dlgDFCYSRay", "Raio" },
      { "dlgDFCYSError", "ERRO: o formato dos números está errado!" },
      { "dlgDFCYSError1", "1- As coordenadas do vértice e o raio devem ser números" 
        + " reais (raio > 0);" },
      { "dlgDFCYSError2",
          "\n2- As subdivisões (horizontal e vertical) devem ser " 
        + "inteiros positivos (vertical >= 3);" },
      { "dlgDFCYSError3",
        "\n3- O ângulo e o comprimento do cilindro devem"
        + " ser números reais (ângulo ≠ 0  e  comprimento > 0)." },
      { "dlgDCYSWMsg", "ATENÇÃO: este atalho apagará toda a geometria atual" },

      // Draw Section (DrawSectionDialog)
      { "dlgDSectionTitle", "Desenhar Perfil" },
      { "dlgDSectionVertex", "Vértice" },
      { "dlgDSectionDim", "Dimensões" },
      { "dlgDSectionLength", "Comprimento" },
      { "dlgDSectionBreadth", "Largura" },
      { "dlgDSectionHeight", "Altura" },
      { "dlgDSectionModels", "Modelo" },
      { "dlgDSectionModelT", " T" },
      { "dlgDSectionModelI", " I" },
      { "dlgDSectionModelC", " C" },
      { "dlgDSectionModelL", " L" },
      { "dlgDSectionSub", "Subdivisões" },
      { "dlgDSectionError", "Erro: entrada de dados." },
      { "dlgDSectionError2", "Erro: o número de subdivisões no campo largura" 
        + " deve ser um inteiro par." },

      // Draw Plane Frame Dialog (DrawPlaneFrameDialog)
      { "dlgDPFrameTitle", "Desenhar pórtico plano" },
      { "dlgDPFVertex", "Vértice" },
      { "dlgPFPanelDist", "Distâncias" },
      { "dlgDPFHor", "Horizontal" },
      { "dlgDPFVer", "Vertical" },
      { "dlgPFSub", "Subdivisões" },
      { "dlgPFError", "Erro na entrada de dados" },
      { "dlgPFError1", "1- As coordenadas do vértice devem ser números" 
        + " reais;" },
      { "dlgPFError2", "\n2- As distâncias (horizontal e vertical) devem ser" 
        + " números reais positivos;" },
      { "dlgPFError3", "\n3- As subdivisões (horizontal e vertical) devem ser " 
        + "inteiros positivos." },
      { "dlgDPFWMsg", "ATENÇÃO: este atalho apagará toda a geometria atual" },

      // Draw Space Frame Dialog (DrawSpaceFrameDialog)
      { "dlgDSFrameTitle", "Desenhar pórtico espacial" },
      { "dlgDSFVertex", "Vértice" },
      { "dlgPSPanelDist", "Distâncias" },
      { "dlgDSFX", "dx" },
      { "dlgDSFY", "dy" },
      { "dlgDSFZ", "dz" },
      { "dlgSFSub", "Subdivisões segundo os eixos" },
      { "dlgDSFAX", "X" },
      { "dlgDSFAY", "Y" },
      { "dlgDSFAZ", "Z" },
      { "dlgSFError", "Erro na entrada de dados" },
      { "dlgSFError1", "1- As coordenadas do vértice devem ser números  reais;" },
      { "dlgSFError2", "\n2- As distâncias (dx, dx e dz) devem ser números reais positivos;" },
      { "dlgSFError3", "\n3- As subdivisões (eixos X, Y e Z) devem ser inteiros positivos." },
      { "dlgSPFWMsg", "ATENÇÃO: este atalho apagará toda a geometria atual" },

      // Draw Grid Dialog (DrawGridDialog)
      { "dlgDGridTitle", "Desenhar Grelha" },
      { "dlgDGVertex", "Vértice" },
      { "dlgDGPanelDist", "Distâncias" },
      { "dlgDGDistHor", "dx" },
      { "dlgDGDistVer", "dz" },
      { "dlgDGSub", "Subdivisões" },
      { "dlgDGHor", "X" },
      { "dlgDGVer", "Z" },
      { "dlgDGError", "Erro na entrada de dados" },
      { "dlgDGError1", "1- As coordenadas do vértice devem ser números reais;" },
      { "dlgDGError2", "\n2- As distâncias (dx e dz) devem ser números reais positivos;" },
      { "dlgDGError3", "\n3- As subdivisões (eixos X e Z) devem ser inteiros positivos." },
      { "dlgDGWMsg", "ATENÇÃO: este atalho apagará toda a geometria atual" },

      // Draw Beam Dialog (DrawBeamDialog)
      { "dlgDBeamTitle", "Desenhar viga" },
      { "dlgDBVertex", "Vértice" },
      { "dlgDBPanelDetails", "Detalhes" },
      { "dlgDBLength", "Comprimento" },
      { "dlgDBSub", "Subdivisões" },
      { "dlgDBSpan", "Vão" },
      { "dlgDBSameSpans", "Vãos iguais" },
      { "dlgDBDifferentSpans", "Vãos diferentes" },
      { "dlgDBAdd", "Adicionar" },
      { "dlgDBError", "Erro na entrada de dados" },
      { "dlgDBError1", "1- As coordenadas do vértice devem ser números" + " reais;" },
      { "dlgDBError2", "\n2- O comprimento deve ser um número real positivo;" },
      { "dlgDBError3", "\n3- O número de subdivisões deve ser um inteiro positivo." },
      { "dlgDBError4", "\n2- O comprimento do vão deve ser um número real positivo." },
      { "dlgDBWMsg", "ATENÇÃO: este atalho apagará toda a geometria atual" },

      // Draw Truss
      { "dlgDPTTitle", "Desenhar treliça Pratt" },
      { "dlgDRPTTitle", "Desenhar treliça Pratt retangular" },
      { "dlgDHTTitle", "Desenhar treliça Howe" },
      { "dlgDRHTTitle", "Desenhar treliça Howe retangular" },
      { "dlgDPTVertex", "Vértice" },
      { "dlgDPTPanelDetails", "Detalhes" },
      { "dlgDPTLength", "Comprimento" },
      { "dlgDPTSub", "Subdivisões" },
      { "dlgDPTHeight", "Altura" },
      { "dlgDPTError", "Erro na entrada de dados" },
      { "dlgDPTError1", "1- As coordenadas do vértice devem ser números reais;" },
      { "dlgDPTError2", "\n2- O comprimento e a altura devem ser números reais positivos;" },
      { "dlgDPTError3", "\n3- O número de subdivisões deve ser um inteiro par positivo." },
      { "dlgDPTWMsg", "ATENÇÃO: este atalho apagará toda a geometria atual" },

      // Draw Frame Section (DrawFrameSectionDialog)
      { "dlgDFSectionTitle", "Desenhar perfil reticulado" },
      { "dlgDFSectionVertex", "Vértice" },
      { "dlgDFSectionDim", "Dimensões" },
      { "dlgDFSectionLength", "Comprimento" },
      { "dlgDFSectionBreadth", "Largura" },
      { "dlgDFSectionHeight", "Altura" },
      { "dlgDFSectionModels", "Modelo" },
      { "dlgDFSectionModelT", " T" },
      { "dlgDFSectionModelI", " I" },
      { "dlgDFSectionModelC", " C" },
      { "dlgDFSectionModelL", " L" },
      { "dlgDFSectionSub", "Subdivisões" },
      { "dlgDFSectionError", "Erro: entrada de dados." },
      { "dlgDFSectionError2", "Erro: o número de subdivisões no campo Largura"
        + " deve ser um inteiro par." },

      // Draw Multiline Dialog
      { "dlgDMTitle", "Des. multilinha" },
      { "dlgDMPanelVCoords", "Coordenadas" },
      { "dlgDMAddV", "+ Vértice" },
      { "dlgDMClosePoly", "Fechar pol." },
      { "dlgDMMakeFace", "Formar face" },
      { "dlgDMMsg", "Devem existir ao menos 3 arestas para compor uma face!" },
      { "dlgDMError", "Erro: entrada de dados." },
      { "dlgDMError1", "As coordenadas do vértice devem ser números reais" },

      // Draw Quad Dialog
      { "dlgDQCTitle", "Desenhar curva quádrica" },
      { "dlgDQCControl", "Controle" },
      { "dlgDQCID", "ID do vétice" },
      { "dlgDQCX", "Coord. X" },
      { "dlgDQCY", "Coord. Y" },
      { "dlgDQCZ", "Coord. Z" },
      { "dlgDQCClosePoly", "Fechar polígono (com uma aresta reta)" },
      { "dlgDQDExisting", "Vértice existente" },
      { "dlgDQError", "Erro na entrada de dados" },
      { "dlgDQError1", "1- As coordenadas do vértice devem ser números reais;" },
      { "dlgDQError2", "\n2- O ID deve ser válido;" },
      { "dlgDQError3", "\n3- Os vértices devem ser diferentes." },

      // Draw Rectangle Dialog
      { "dlgDRTitle", "Desenhar retângulo" },
      { "dlgDRError", "Erro na entrada de dados" },
      { "dlgDRError1", "1- As coordenadas do vértice devem ser números reais;" },
      { "dlgDRError2", "\n2- O ID deve ser válido." },
      { "dlgDRError3", "Impossível criar nos planos fundamentais um retângulo" 
        + " com os vértices fornecidos." },

      // Draw Region Dialog
      { "dlgDReTitle", "Desenhar região" },
      { "dlgDRePanelMethod", "Método de criação da face" },
      { "dlgDReMsg4", "OBS.: A face é criada usando apenas arestas retas." },
      { "dlgDRePanelEdges", "Criar por arestas" },
      { "dlgDReAddEdge", "+ aresta" },
      { "dlgDReClear", "Limpar" },
      { "dlgDReFinish", "Terminar!" },
      { "dlgDRePanelSelectedEdges", "Arestas selec." },
      { "dlgDRePanelVertex", "Criar por vértices" },
      { "dlgDReAddVertex", "+ vértice" },
      { "dlgDRePanelSelectedVertices", "Vértices selec." },
      { "dlgDReByEdges", "Por arestas" },
      { "dlgDReByVertices", "Por vértices" },
      { "dlgDReMsg1", "ATENÇÃO: Ao usar o método 'criar por vértices', tenha" },
      { "dlgDReMsg2", "a certeza de que os vértices são selecionados na" },
      { "dlgDReMsg3", "ordem correta (horária ou anti-horária)." },
      { "dlgDReMsg4", "Você deve selecionar um polígono fechado para criar uma face!" },
      { "dlgDReMsg5", "Você deve selecionar ao menos 3 vértices para compor uma face!" },

      // Draw Vertex Dialog
      { "dlgDVTitle", "Des. vértice" },
      { "dlgDVCoords", "Coordenadas" },
      { "dlgDVError", "Erro na entrada de dados" },
      { "dlgDVError1", "As coordenadas do vértice devem ser números reais" },

      // Edge Info Dialog
      { "dlgEITitle", "Info arestas" },
      { "dlgEIPanelIFV", "Vértices inicial/final" },
      { "dlgEIGetV", "Obter vértices" },
      { "dlgEIIniV", "ID vértice inicial: " },
      { "dlgEIFinV", "ID vértice final: " },
      { "dlgEISwap", "Trocar vértices" },
      { "dlgEIFirstVID", "ID 1º vértice" },
      { "dlgEISecVID", "ID 2º vértice" },
      { "dlgEIGetEID", "Obter ID" },
      { "dlgEIError", "Erro na entrada de dados" },
      { "dlgEIError1", "ID inválido." },

      // Face Info Dialog
      { "dlgFITitle", "Info Faces" },
      { "dlgFIGetInfo", "Obter Info" },
      { "dlgFIVertices", "Vértices" },
      { "dlgFIEdges", "Arestas" },

      // Make Circular Hole Dialog
      { "dlgMCHTitle", "Desenhar furo circular" },
      { "dlgMCHFaceSelection", "Seleção da face" },
      { "dlgMCHMsg", "Você deve selecionar uma face existente!" },

      // Make Polygonal Hole Dialog
      { "dlgMPHTitle", "Desenhar furo poligonal" },
      { "dlgMPHOFace", "Face original" },
      { "dlgMPHPolyVCoords", "Coord. do vértice do polígono" },
      { "dlgMPHMakeHole", "Formar furo" },
      { "dlgMPHMsg", "Devem existir ao menos 3 arestas para formar o furo!" },

      // Make Rectangular Hole Dialog
      { "dlgMRHTitle", "Desenhar furo retangular" },

      // Mirror Object Dialog
      { "dlgMOTitle", "Espelhar ebjetos" },
      { "dlgMOPanelPlane", "Plano de espelhamento" },
      { "dlgMOPositionZ", "Posição do plano no eixo Z   =" },
      { "dlgMOPositionY", "Posição do plano no eixo Y   =" },
      { "dlgMOPositionX", "Posição do plano no eixo X   =" },
      { "dlgMOPanelDetails", "Detalhes" },
      { "dlgMODelete", "Deletar os objetos originais." },
      { "dlgMOError", "Erro na entrada de dados" },
      { "dlgMOError1", "A posição deve ser um número real." },
      { "dlgMOError2", "VocÊ deve discretizar o arco antes de espelhar." },

      // Move Edge Dialog
      { "dlgMETitle", "Mov. arestas" },
      { "dlgMEMove", "Mover" },
      { "dlgMEError", "Erro na entrada de dados" },
      { "dlgMEError1", "Os deltas devem ser números reais." },
      { "dlgMError2", "Ao menos um dos deltas deve ser diferente de zero." },

      // Move Object Dialog
      { "dlgMoObTitle", "Mover objetos" },
      { "dlgMoObPanelV", "Vértices a mover" },
      { "dlgMoObPanelE", "Arestas a mover" },
      { "dlgMoObPanelF", "Faces a mover" },
      { "dlgMoObError", "Erro na entrada de dados" },
      { "dlgMoObError1", "1- As coordenadas do vértice devem ser números reais;" },
      { "dlgMoObError2", "\n2- O ID deve ser válido." },
      { "dlgMoObError3", "Os vértices devem ser diferentes." },
      { "dlgMoObError4", "Nenhum objeto foi selecionado." },

      // Move Vertex Dialog
      { "dlgMVTitle", "Mover vértice" },
      { "dlgMVError", "Erro na entrada de dados" },
      { "dlgMVError1", "Os deltas devem ser números reais." },
      { "dlgMVError2", "Ao menos um dos deltas deve ser diferente de zero." },

      // Objects Info Dialog
      { "dlgOITitle", "Info Objetos" },
      { "dlgOINumberV", "Número de vértices: " },
      { "dlgOINumberE", "Número de arestas: " },
      { "dlgOINumberF", "Número de faces: " },
      { "dlgOIRefreshPanel", "Atualizar painel" },
      { "dlgOIRenumber", "Renumerar objetos" },

      // Offset Object Dialog
      { "dlgOfOTitle", "Copiar objetos em 3D" },
      { "dlgOfOPanelAxis", "Eixo" },
      { "dlgOfONumberOfCopies", "Número de cópias:" },
      { "dlgOfODistance", "Distância (+/-):" },
      { "dlgOfOError", "Erro na entrada de dados" },
      { "dlgOfOError1", "1- O número de cópias deve ser um inteiro positivo;" },
      { "dlgOfOError2", "\n2- A distância deve ser um número real." },

      // Remove Hole Dialog
      { "dlgRHTitle", "Remover furo" },
      { "dlgRHHoles", "Furos" },
      { "dlgRHVertices", "Vértices" },
      { "dlgRHRemove", "Remover furo selec." },
      { "dlgRHLabelH", "Furo " },
      { "dlgRHLabelV", "Vértice " },

      // Remove Objects Dialog
      { "dlgROTitle", "Remover objetos" },
      { "dlgROVertex", "Vértice" },
      { "dlgRORemove", "Remover" },
      { "dlgROEdge", "Aresta" },
      { "dlgROFace", "Face" },
      { "dlgRORemoveAll", "Remover tudo" },
      { "dlgROError", "Erro na entrada de dados" },
      { "dlgROError1", "ID inválido" },

      // Rotate Object Dialog
      { "dlgRotOTitle", "Rotacionar objetos" },
      { "dlgRotORotAxis", "Eixo de rotação" },
      { "dlgRotOAxisPosition", "Posição dos eixos" },
      { "dlgRotORotAngle", "Ângulo de rotação (graus)" },
      { "dlgRotOMakeCopies", "Fazer cópias" },
      { "dlgRotOError", "Erro na entrada de dados" },
      { "dlgRotOError1", "1- As coordenadas devem ser números reais;" },
      { "dlgRotOError2", "\n2- O ângulo deve ser diferente de zero." },

      // Scale Objects Dialog
      { "dlgSOTitle", "Escalonar objetos" },
      { "dlgSOScaleFactor", "Fator de escala" },
      { "dlgSOUniform", "Escala uniforme" },
      { "dlgSOError", "Erro na entrada de dados" },
      { "dlgSOError1", "1- As escalas devem ser números reais positivos;" },
      { "dlgSOError2", "\n2- As coordenadas do ponto base devem ser números reais." },

      // Select By Name Dialog
      { "dlgSBNTitle", "Selecionar por nome" },
      { "dlgSBNPanelObj", "Nó selecionados" },
      { "dlgSBNPanelSel", "Selecionados" },
      { "dlgSBNPanelShow", "Mostrar/esconder (listas)" },
      { "dlgSBNCheckV", "Vértices" },
      { "dlgSBNCheckV_Ctrl", "Pts. de controle" },
      { "dlgSBNCheckE", "Arestas" },
      { "dlgSBNCheckE_S", "Linhas retas" },
      { "dlgSBNCheckE_C", "Círculos" },
      { "dlgSBNCheckE_A", "Arcos" },
      { "dlgSBNCheckE_Q", "Curvas quadráticas" },
      { "dlgSBNCheckE_Cu", "Curvas cúbicas" },
      { "dlgSBNCheckF_C", "Completas" },
      { "dlgSBNCheckF_W", "Com furo" },

      // Settings Dialog
      { "dlgSTitle", "Configurações" },
      { "dlgSApply", "Aplicar mudanças a todas as vistas" },
      { "dlgSGeneral", "Geral" },
      { "dlgSShowV", "Mostrar vértices" },
      { "dlgSShowE", "Mostrar arestas" },
      { "dlgSShowF", "Mostrar faces" },
      { "dlgSSelecV", "Vértices selecionáveis" },
      { "dlgSSelecE", "Arestas selecionáveis" },
      { "dlgSSelecF", "Faces selecionáveis" },
      { "dlgSMarkSize", "Tam. da marca:" },
      { "dlgSShowCoords", "Mostrar coordenadas" },
      { "dlgSColors", "Cores" },
      { "dlgSUnselected", "Nó selecionado" },
      { "dlgSSelected", "Selecionado" },
      { "dlgSID", "Identificação" },
      { "dlgSIDOnOff", "ID ligado / desligado" },
      { "dlgSFontSize", "Tam. da fonte:" },
      { "dlgSFontS", "pequena" },
      { "dlgSFontR", "normal" },
      { "dlgSFontL", "grande" },
      { "dlgSThickness", "Espessura:" },
      { "dlgSShowCtrl", "Mostrar pontos de controle" },
      { "dlgSOpaqueColors", "Cores opacas" },
      { "dlgSTransparency", "Transparência:" },

      // Vertex Info Dialog
      { "dlgVITitle", "Info vértices" },
      { "dlgVIGetCoords", "Obter coord." },
      { "dlgVIGetVID", "Obter ID" },
      { "dlgVIError", "Erro na entrada de dados" },
      { "dlgVIError1", "ID inválido." },
      { "dlgVIError2", "Coordenadas inválidas." },

      // Mouse Commands

      // Commons
      { "cmdRight", "Clique com o botão direito para finalizar o comando." },
      { "cmdSelect", "Selecione alguns objetos." },
      { "cmdOR", "[ou] " },

      // Break Edge At Intersection Command
      { "cmdBEAIMsg1", "Não há ponto de interseção." },
      { "cmdBEAIMsg2", "Selecione apenas duas arestas que se interceptam." },

      // Break Edge Relative Command
      { "cmdBERMsg1", "Não é possível quebrar arestas curvas." },
      { "cmdBERMsg2", "Selecione uma aresta." },
      { "cmdBERMsg3", "Selecione apenas uma aresta." },
      { "cmdBERError", "Erro na entrada de dados" },
      { "cmdBERError1", "A distância deve ser um número real entre zero " 
        + "e o comprimento da barra" },

      // Break Edge Using Vertex Command
      { "cmdBEUVMsg", "Selecione apenas uma aresta e um vértice." },

      // Copy Objects Mouse Command
      { "cmdCOMsg1", "Selecione o ponto de base para a cópia." },
      { "cmdCOMsg2", "Selecione o ponto final para a cópia." },

      // Draw Arc Mouse Command
      { "cmdDAMsg1", "Selecione o ponto central do arco." },
      { "cmdDAMsg2", "Selecione o ponto inicial do arco." },
      { "cmdDAMsg3", "Selecione o ponto final para terminar o arco." },

      // Draw Circle Mouse Command
      { "cmdDCMsg1", "Selecione o ponto central do círculo." },
      { "cmdDCMsg2", "Determine o raio do círculo para terminar." },

      // Draw Cubic Mouse Command
      { "cmdDCuMsg1", "Selecione o ponto inicial da cúbica." },
      { "cmdDCuMsg2", "Selecione o primeiro ponto de controle da cúbica." },
      { "cmdDCuMsg3", "Selecione o segundo ponto de controle da cúbica." },
      { "cmdDCuMsg4", "Selecione o ponto final da cúbica para terminar." },

      // Draw Edge Mouse Command
      { "cmdDEMsg1", "Selecione o ponto inicial da aresta." },
      { "cmdDEMsg2", "Selecione o ponto final da aresta para terminar." },

      // Draw Face Circle Mouse Command
      { "cmdDFCMsg1", "Selecione o ponto central da face circular." },
      { "cmdDFCMsg2", "Determine o raio da face circular para terminar." },

      // Draw Face Rectangle Mouse Command
      { "cmdDFRMsg1", "Selecione o ponto inicial da face retangular." },
      { "cmdDFRMsg2", "Selecione o ponto final da face retangular para terminar." },

      // Draw Multiline Mouse Command
      { "cmdDMMsg1", "Selecione o ponto inicial." },
      { "cmdDMMsg2", "Selecione outros pontos para continuar a multilinha." },

      // Draw Quad Mouse Command
      { "cmdDQMsg1", "Selecione o ponto inicial da quádrica." },
      { "cmdDQMsg2", "Selecione o ponto de controle da quádrica." },
      { "cmdDQMsg3", "Selecione o ponto final da quádrica para terminar." },

      // Draw Rectangle Mouse Command
      { "cmdDRMsg1", "Selecione o ponto inicial do retângulo." },
      { "cmdDRMsg2", "Selecione o ponto final do retângulo para terminar." },

      // Draw Region Selected Command
      { "cmdDReMsg1", "Erro!!!" },
      { "cmdDReMsg2", "Você deve selecionar um polígono fechado para compor uma face!" },
      { "cmdDReMsg3", "Você deve selecionar ao menos 3 vértices para compor uma face!" },

      // Draw Vertex Mouse Command
      { "cmdDVMsg", "Selecione um ponto para desenhar um vértice." },

      // Join Edges Command
      { "cmdJEMsg1", "O comando não pode ser executado devido a um dos seguintes problemas:\n" },
      { "cmdJEMsg1_1", "1) As duas arestas selecionadas não possuem um vértice em comum;\n" },
      { "cmdJEMsg1_2", "2) As duas arestas selecionadas possuem mais de um vértice em comum em "
        + "suas pontas ou\n" },
      { "cmdJEMsg1_3", "3) O vértice em comum não está na ponta das arestas." },
      { "cmdJEMsg2", "Selecione apenas duas arestas para unir." },
      { "cmdJEMsg3", "Selecione duas arestas para unir." },

      // Make Circular Hole Mouse Command
      { "cmdMCHMsg1", "Selecione uma face para fazer o furo." },
      { "cmdMCHMsg2", "Selecione o ponto central do furo circular." },
      { "cmdMCHMsg3", "Determine o raio do furo circular para terminar." },

      // Make Polygonal Hole Mouse Command
      { "cmdMPHMsg1", "Selecione uma face para fazer o furo." },
      { "cmdMPHMsg2", "Selecione o ponto inicial do furo poligonal." },
      { "cmdMPHMsg3", "Selecione outros pontos para continuar o polígono." },

      // Make Rectangular Hole Mouse Command
      { "cmdMRHMsg1", "Selecione uma face para fazer o furo." },
      { "cmdMRHMsg2", "Selecione o ponto inicial do furo retangular." },
      { "cmdMRHMsg3", "Selecione o ponto final do furo retangular para terminar." },
      { "cmdMRHMsg4", "Selecione uma face!" },

      // Move Objects Mouse Command
      { "cmdMOMsg1", "Selecione o ponto de base para mover." },
      { "cmdMOMsg2", "Selecione o ponto final para mover." },

      // Move Edge Command
      { "cmdMEMsg", "Selecione pelo menos uma aresta." },

      // Move Vertex Command
      { "cmdMVMsg", "Selecione pelo menos um vértice." },

      // Objects Info Selected Command
      { "cmdOIS1", "-- início --\n\n" },
      { "cmdOIS2", " objeto selecionado.\n\n" },
      { "cmdOIS3", " objetos selecionados.\n\n" },
      { "cmdOIS4", "1 vértice selecionado, " },
      { "cmdOIS5", " vértices selecionados, " },
      { "cmdOIS6", "1 aresta selecionada" },
      { "cmdOIS7", " arestas selecionadas" },
      { "cmdOIS8", " e 1 face selecionada.\n" },
      { "cmdOIS9", " e faces selecionadas.\n" },
      { "cmdOIS10", "Vértice " },
      { "cmdOIS11", " >> coordenadas ( " },
      { "cmdOIS12", "Aresta " },
      { "cmdOIS13", " >> vértice 1 (ID: " },
      { "cmdOIS14", "), vértice 2 (ID: " },
      { "cmdOIS15", ">> arestas " },
      { "cmdOIS16", "/ vértices " },
      { "cmdOIS17", "-- fim --" },

      // Remove Objects Selected Command
      { "cmdROSMsg", "Objetos removidos." },

      // Scale Objects None Selected Command
      { "cmdSOMsg", "Selecione algumas arestas." },
      { "cmdSOMsg2", "Não é possível dividir arestas curvas." },

      // Show Distance Between Vertices Command
      { "cmdSDMsg1", "Selecione dois vértices." },
      { "cmdSDMsg2", "Distâncias ----> " },
      { "cmdSDMsg3", "Distância total entre os vértices: " },
      { "cmdSDMsg4", "Selecione apenas dois vértices." },

      // Isoparametric mapping by dividing the edge
      { "cmdIsoMappMsg", "Selecione uma aresta." }, };

}
