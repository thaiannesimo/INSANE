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
package br.ufmg.dees.insane.langPack;

import java.util.ListResourceBundle;

/**
 * Class containig localized settings for package
 * br.dees.ufmg.insane.drawingAreaJOGL<br>
 * Portuguese version.
 * 
 * @author Vilela, Carlos Henrique Belem
 * @since 19 mar 09
 */
public class DrawingAreaJOGL_pt extends ListResourceBundle {

	/** {@inheritDoc} */
	@Override
	protected Object[][] getContents() {
		return CONTENTS;
	}

	static final Object[][] CONTENTS = {

			// Dialogs

			// Commons
			{ "dlgVertexID", "ID do v\u00e9rtice" },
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

			{ "dlgFill", "Preencher pol\u00edgono (face)" },
			{ "dlgExisting", "Usar v\u00e9rtice existente" },
			{ "dlgExisting2", "V\u00e9rtice existente" },
			{ "dlgCreateNew", "Criar novo v\u00e9rtice" },
			{ "dlgFit", "Enquadrar o desenho automaticamente." },

			{ "dlgApply", "Aplicar" },
			{ "dlgAccept", "Aceitar" },
			{ "dlgCancel", "Cancelar" },
			{ "dlgClose", "Fechar" },
			{ "dlgNull", "nulo" },
			{ "dlgSelect", "Selec." },

			{ "dlgVertexExists", "Este v\u00e9rtice j\u00e1 existe!" },
			{ "dlgEdgeExists", "Esta aresta j\u00e1 existe!" },
			{ "dlgFaceExists", "Esta face j\u00e1 existe!" },

			// Lock Z Dialog
			{ "dlgLockZTitle", "Fixar Coordenada Z" },
			{ "dlgLockZPR", "Escolher Refer\u00eancia" },
			{ "dlgLockZUR", "Usar Refer\u00eancia" },

			// Break Edge Relative Dialog
			{ "dlgBERTitle", "Quebrar Relativo" },
			{ "dlgBERPanelInfo", "Informa\u00e7\u00f5es" },
			{ "dlgBERLenght", "Comprim." },
			{ "dlgBERPanelFeat", "Caracter\u00edsticas" },
			{ "dlgBERRefV", "V. de refer\u00eancia:" },
			{ "dlgBERStart", "inicial" },
			{ "dlgBEREnd", "final" },
			{ "dlgBERDist", "Dist\u00e2ncia" },
			{ "dlgBERHalf", "Meio" },

			// Select Vertex
			{ "dlgSVDTitle", "Selecionar v\u00e9rtice" },
			{ "dlgSVDMessage1", "Esses v\u00e9rtices foram selecionados: " },
			{ "dlgSVDMessage2", " Escolha um entre eles" },

			// Color Settings Dialog
			{ "dlgCSTitle", "Configura\u00e7\u00f5es de Cor" },
			{ "dlgCSElements", "Elementos" },
			{ "dlgCSVertices", "V\u00e9rtices" },
			{ "dlgCSCtrl", "Pts. de controle" },
			{ "dlgCSEdges", "Arestas" },
			{ "dlgCSFID", "ID de faces" },
			{ "dlgCSDA", "\u00c1rea de desenho" },
			{ "dlgCSGrid", "Grade" },
			{ "dlgCSSelV", "V\u00e9rtices selecionados" },
			{ "dlgCSSelE", "Arestas selecionadas" },
			{ "dlgCSSelF", "Faces selecionadas" },

			// Configure Elements Dialog
			{ "dlgCETitle", "Configurar Elementos" },
			{ "dlgCEPanelVertices", "V\u00e9rtices" },
			{ "dlgCEVerticesColor", "Cor" },
			{ "dlgCEVerticesShow", "Mostrar" },
			{ "dlgCEVerticesID", "ID ligado" },
			{ "dlgCEVerticesSelectable", "Selecion\u00e1vel" },
			{ "dlgCEVerticesFontSize", "Tam. da fonte" },
			{ "dlgCEVerticesMarkSize", "Tam. da marca" },
			{ "dlgCEVerticesShowCoords", "Mostrar coordenadas" },
			{ "dlgCEPanelEdges", "Arestas" },
			{ "dlgCEEdgesColor", "Cor" },
			{ "dlgCEEdgesShow", "Mostrar" },
			{ "dlgCEEdgesID", "ID ligado" },
			{ "dlgCEEdgesSelectable", "Selecion\u00e1vel" },
			{ "dlgCEEdgesFontSize", "Tam. da fonte" },
			{ "dlgCEEdgesShowCtrl", "Mostrar pts. de controle" },
			{ "dlgCEPanelFaces", "Faces" },
			{ "dlgCEFacesColor", "Cor" },
			{ "dlgCEFacesShow", "Mostrar" },
			{ "dlgCEFacesID", "ID ligado" },
			{ "dlgCEFacesSelectable", "Selecion\u00e1vel" },
			{ "dlgCEFacesFontSize", "Tam. da fonte" },
			{ "dlgCEFacesFilling", "Preenchimento" },
			{ "dlgCEPanelAttributes", "Atributos" },
			{ "dlgCEPanelNode", "N\ufffd" },
			{ "dlgCEShowRestraints", "Mostrar restri\ufffd\ufffdes" },
			{ "dlgCEShowSprings", "Mostrar molas" },
			{ "dlgCEShowPreDisp", "Mostrar pr\ufffd-deslocamentos" },
			{ "dlgCEShowNodalLoads", "Mostrar carregamento nodal" },
			{ "dlgCEPanelElement", "Elemento" },
			{ "dlgCEShowReleases", "Mostrar libera\ufffd\ufffdes" },
			{ "dlgCEShowTemperature", "Mostrar varia\ufffd\ufffdes de temperatura" },
			{ "dlgCEShowCrossSection", "Mostrar ID das se\ufffd\ufffdes transversais" },
			{ "dlgCEShowElementLoads", "Mostrar carregamento no elemento" },

			// Copy Object Dialog
			{ "dlgCOTitle", "Copiar Objetos" },
			{ "dlgCOPanelVertices", "V\u00e9rtices a copiar" },
			{ "dlgCOPanelEdges", "Arestas a copiar" },
			{ "dlgCOPanelFaces", "Faces a copiar" },
			{ "dlgCOPanelBase", "Ponto base" },
			{ "dlgCOGetBasePoint", "Pegar ponto base" },
			{ "dlgCOPanelFinal", "Ponto final" },
			{ "dlgCOGetFinalPoint", "Pegar ponto final" },
			{ "dlgCOExistingVertex", "V\u00e9rtice existente" },
			{ "dlgCONonExistingVertex", "V\u00e9rt. n\u00e3o existente" },
			{ "dlgCOGetPointFromView", "Pegar ponto da vista" },
			{ "dlgCOError", "Erro na entrada de dados" },
			{ "dlgCOError1", "1- As coordenadas do v\u00e9rtice devem ser n\u00fameros reais;" },
			{ "dlgCOError2", "\n2- O ID deve ser v\u00e1lido." },
			{ "dlgCOError3", "Os v\u00e9rtices devem ser diferentes." },
			{ "dlgCOError4", "Nenhum objeto foi selecionado." },

			// Divide Edges Dialog
			{ "dlgDETitle", "Dividir Arestas" },
			{ "dlgDEPanelCharacteristics", "Caracter\u00edsticas" },
			{ "dlgDEDivideIn", "Dividir em" },
			{ "dlgDESegments", "segmentos." },
			{ "dlgDEOnlyNew", "Apenas inserir novos v\u00e9rtices." },
			{ "dlgDEBreak", "Quebrar nas interse\u00e7\u00f5es." },
			{ "dlgDEMsg1", "ATEN\u00c7\u00c3O: Quando se quebra a aresta" },
			{ "dlgDEMsg2", "original, este comando cria arestas retas" },
			{ "dlgDEMsg3", "conectando seus v\u00e9rtices." },
			{ "dlgDEError", "Erro na entrada de dados" },
			{ "dlgDEError1", "O n\u00famero de segmentos deve ser um inteiro positivo" },

			// Draw Arc Dialog
			{ "dlgDATitle", "Desenhar Arco" },
			{ "dlgDAMakeCircularRegion", "Formar regi\u00e3o circular (pol\u00edgono fechado)" },
			{ "dlgDAMsg1", "ATEN\u00c7\u00c3O: As dist\u00e2ncias entre o centro e o v\u00e9rtice inicial e o v\u00e9rtice final devem ser iguais." },
			{ "dlgDAMsg2", "Se n\u00e3o, use os comandos 'Desenhar Curva C\u00fabica' ou 'Desenhar Curva Quadr\u00e1tica'." },
			{ "dlgDAError", "Erro na entrada de dados" },
			{ "dlgDAError1", "1-  As coordenadas do v\u00e9rtice devem ser n\u00fameros " + "reais;" },
			{ "dlgDAError2", "\n2- O ID deve ser v\u00e1lido." },
			{ "dlgDAError3", "Os v\u00e9rtices devem ser diferentes." },
			{ "dlgDAMsgDist1", "\nDist\u00e2nica CENTRO-INICIAL = " },
			{ "dlgDAMsgDist2", "\nDist\u00e2ncia CENTRO-FINAL = " },
			{ "dlgDAMsgDist3", "As dist\u00e2ncias entre os pares [centro-inicial] e [centro-final] s\u00e3o diferentes:" },

			// Draw Circle Dialog
			{ "dlgDCTitle", "Desenhar C\u00edrculo" },
			{ "dlgDCUseExisting", "Usar v\u00e9rtice existente" },
			{ "dlgDCVertexID", "ID do v\u00e9rtice" },
			{ "dlgDCCreateNew", "Criar novo v\u00e9rtice" },
			{ "dlgDCPanelExisting", "V\u00e9rtice Existente" },
			{ "dlgDCPanelNew", "Novo V\u00e9rtice" },
			{ "dlgDCRay", "Raio" },
			{ "dlgDCEdgePosition", "Posi\u00e7\u00e3o do V\u00e9rtice" },
			{ "dlgDCRight", "Direita" },
			{ "dlgDCLeft", "Esquerda" },
			{ "dlgDCUp", "Acima" },
			{ "dlgDCDown", "Abaixo" },
			{ "dlgDCError", "Erro na entrada de dados" },
			{ "dlgDCError2", "\n2- As coordenadas do v\u00e9rtice devem ser n\u00fameros" + " reais." },
			{ "dlgDCError1", "1- O raio deve ser um n\u00famero real positivo;" },
			{ "dlgDCError3", "\n2- O ID deve ser v\u00e1lido." },

			// Draw Cubic Curve Dialog
			{ "dlgDCCTitle", "Desenhar Curva C\u00fabica" },
			{ "dlgDCCControl1", "Controle 1" },
			{ "dlgDCCControl2", "Controle 2" },
			{ "dlgDCCClosePoly", "Formar regi\u00e3o circular (pol\u00edgono fechado) usando o ponto Controle 1." },
			{ "dlgDCCError", "Erro na entrada de dados" },
			{ "dlgDCCError1", "1- As coordenadas do v\u00e9rtice devem ser n\u00fameros reais;" },
			{ "dlgDCCError2", "\n2- O ID deve ser v\u00e1lido;" },
			{ "dlgDCCError3", "\n3- Os v\u00e9rtices devem ser diferentes." },
			
			// Draw L3 Curve Dialog
			{ "dlgDL3CTitle", "Desenhar Curva L3" },
						
			// Draw L4 Curve Dialog
			{ "dlgDL4CTitle", "Desenhar Curva L4" },

			// Draw Edge Dialog
			{ "dlgDEdTitle", "Desenhar Aresta" },
			{ "dlgDEPanelV1", "V\u00e9rtice 1" },
			{ "dlgDEPanelV2", "V\u00e9rtice 2" },
			{ "dlgDEdError", "Erro na entrada de dados" },
			{ "dlgDEdError1", "1- As coordenadas do v\u00e9rtice devem ser n\u00fameros reais;" },
			{ "dlgDEdError2", "\n2- O ID deve ser v\u00e1lido." },
			{ "dlgDEdError3", "Os v\u00e9rtices devem ser diferentes" },

			// Draw Circular Face Dialog (DrawFaceCirDialog)
			{ "dlgDCFTitle", "Desenhar Face Circular" },

			// Draw Rectangular Face Dialog (DrawFaceRecDialog)
			{ "dlgDRFTitle", "Desenhar Face Retangular" },
			{ "dlgDRFPanelV1", "V\u00e9rtice 1 (centro)" },
			{ "dlgDRFPanelV2", "V\u00e9rtice 2 (borda)" },
			{ "dlgDRFMsg", "ATEN\u00c7\u00c3O: Os v\u00e9rtices formam a diagonal do ret\u00e2ngulo." },

			// Draw Wall (DrawWallDialog)
			{ "dlgDWTitle", "Desenhar Chapa" },
			{ "dlgDWMsg", "ATEN\u00c7\u00c3O: Os v\u00e9rtices formam a diagonal da chapa." },
			{ "dlgDWSub", "Subdivis\u00f5es" },
			{ "dlgDWHor", "Horizontal" },
			{ "dlgDWVer", "Vertical" },
			{ "dlgDWPanelV1", "V\u00e9rtice 1" },
			{ "dlgDWPanelV2", "V\u00e9rtice 2" },

			// Draw Frame Wall (DrawFrameWallDialog)
			{ "dlgDFWTitle", "Desenhar Chapa Reticulada" },
			{ "dlgDFWMsg", "ATEN\u00c7\u00c3O: Os v\u00e9rtices formam a diagonal da chapa." },
			{ "dlgDFWSub", "Subdivis\u00f5es" },
			{ "dlgDFWHor", "Horizontal" },
			{ "dlgDFWVer", "Vertical" },
			{ "dlgDFWPanelV1", "V\u00e9rtice 1" },
			{ "dlgDFWPanelV2", "V\u00e9rtice 2" },

			// Draw Slab (DrawSlabDialog)
			{ "dlgDSTitle", "Desenhar Placa" },
			{ "dlgDSMsg", "ATEN\u00c7\u00c3O: Os v\u00e9rtices formam a diagonal da placa." },
			{ "dlgDSSub", "Subdivis\u00f5es" },
			{ "dlgDSAxisX", "Eixo X" },
			{ "dlgDSAxisY", "Eixo Y" },

			// Draw Frame Slab (DrawFrameSlabDialog)
			{ "dlgDFSTitle", "Desenhar Placa Reticulada" },
			{ "dlgDFSMsg", "ATEN\u00c7\u00c3O: Os v\u00e9rtices formam a diagonal da placa." },
			{ "dlgDFSSub", "Subdivis\u00f5es" },
			{ "dlgDFSAxisX", "Eixo X" },
			{ "dlgDFSAxisY", "Eixo Y" },

			// Draw Spherical Dome (DrawSphericalDomeDialog)
			{ "dlgDSDTitle", "Desenhar Domo Esf\u00e9rico" },
			{ "dlgDSDVertexCenter", "V\u00e9rtice (centro)" },
			{ "dlgDSDRay", "Raio" },
			{ "dlgDSDRaySize", "Tamanho" },
			{ "dlgDSDOrientation", "Orienta\u00e7\u00e3o (eixo Z)" },
			{ "dlgDSDZPositive", "Z Positivo" },
			{ "dlgDSDZNegative", "Z Negativo" },
			{ "dlgDSDSub", "Subdivis\u00f5es" },
			{ "dlgDSDTrop", "Tr\u00f3picos" },
			{ "dlgDSDMeridian", "Meridianos" },
			{ "dlgDSDError1", "ERRO: o formato dos n\u00fameros est\u00e1 errado!" },
			{ "dlgDSDError2", "\n\n1- As coordenadas do centro e o raio devem ser n\u00fameros reais." },
			{ "dlgDSDError3", "\n2- O raio deve ser positivo." },
			{ "dlgDSDError4", "\n3- As subdivis\u00f5es (tr\u00f3picos e meridianos) " + "devem ser n\u00fameros inteiros: tr\u00f3picos >= 0 e meridianos >= 4." },

			// Draw Frame Spherical Dome (DrawFrameSphericalDomeDialog)
			{ "dlgDFSDTitle", "Desenhar Domo Esf\u00e9rico Reticulado" },
			{ "dlgDFSDVertexCenter", "V\u00e9rtice (centro)" },
			{ "dlgDFSDRay", "Raio" },
			{ "dlgDFSDRaySize", "Tamanho" },
			{ "dlgDFSDOrientation", "Orienta\u00e7\u00e3o (eixo Z)" },
			{ "dlgDFSDZPositive", "Z Positivo" },
			{ "dlgDFSDZNegative", "Z Negativo" },
			{ "dlgDFSDDim", "Dimens\u00f5es angulares" },
			{ "dlgDFSDHor", "Horizontal" },
			{ "dlgDFSDVer", "Vertical" },
			{ "dlgDFSDSub", "Subdivis\u00f5es" },
			{ "dlgDFSDTrop", "Tr\u00f3picos" },
			{ "dlgDFSDMeridian", "Meridianos" },
			{ "dlgDFSDError1", "ERRO: o formato dos n\u00fameros est\u00e1 errado!" },
			{ "dlgDFSDError2", "1- As coordenadas do centro e o raio devem ser n\u00fameros reais;" },
			{ "dlgDFSDError3", "\n2- O raio deve ser positivo;" },
			{ "dlgDFSDError4", "\n3- As dimens\u00f5es angulares (horizontal e vertical) " + "devem ser n\u00fameros reais (0 < horizontal <= 360 \n    e 0 < vertical <= 90);" },
			{ "dlgDFSDError5", "\n4- As subdivis\u00f5es (tr\u00f3picos e meridianos) " + "devem ser n\u00fameros inteiros (tr\u00f3picos >= 1 e meridianos >= 3)." },
			{ "dlgDSDWMsg", "ATEN\u00c7\u00c3O: este atalho apagar\u00e1 toda a geometria atual" },

			// Draw Plane Shell (DrawPlaneShellDialog)
			{ "dlgDPSTitle", "Desenhar Casca Plana" },
			{ "dlgDPSVertex1", "V\u00e9rtice 1" },
			{ "dlgDPSVertex2", "V\u00e9rtice 2" },
			{ "dlgDPSSubdivisions", "Subdivis\u00f5es" },
			{ "dlgDPSSubHor", "Horizontal" },
			{ "dlgDPSSubVer", "Vertical" },
			{ "dlgDPSSpace", "Espa\u00e7o" },
			{ "dlgDPSXY", "Plano XY" },
			{ "dlgDPSYZ", "Plano YZ" },
			{ "dlgDPSXZ", "Plano XZ" },
			{ "dlgDPSError", "ERRO: o formato dos n\u00fameros est\u00e1 errado!" },
			{ "dlgDPSError1", "\n\n1- As coordenadas dos v\u00e9rtices devem ser n\u00fameros reais." },
			{ "dlgDPSError2", "\n2- As subdivis\u00f5es (horizontal e vertical) devem ser " + "inteiros positivos." },
			{ "dlgDPSError3", "ERRO: n\u00e3o \u00e9 poss\u00edvel fazer, nesse plano, um " + "ret\u00e2ngulo com os v\u00e9rtices dados." },

			// Draw Frame Plane Shell (DrawFramePlaneShellDialog)
			{ "dlgDFPSTitle", "Desenhar Casca Plana Reticulada" },
			{ "dlgDFPSVertex1", "V\u00e9rtice 1" },
			{ "dlgDFPSVertex2", "V\u00e9rtice 2" },
			{ "dlgDFPSSubdivisions", "Subdivis\u00f5es" },
			{ "dlgDFPSSubHor", "Horizontal" },
			{ "dlgDFPSSubVer", "Vertical" },
			{ "dlgDFPSSpace", "Espa\u00e7o" },
			{ "dlgDFPSXY", "Plano XY" },
			{ "dlgDFPSYZ", "Plano YZ" },
			{ "dlgDFPSXZ", "Plano XZ" },
			{ "dlgDFPSError", "ERRO: o formato dos n\u00fameros est\u00e1 errado!" },
			{ "dlgDFPSError1", "\n\n1- As coordenadas dos v\u00e9rtices devem ser n\u00fameros reais." },
			{ "dlgDFPSError2", "\n2- As subdivis\u00f5es (horizontal e vertical) devem ser " + "inteiros positivos." },
			{ "dlgDFPSError3", "ERRO: n\u00e3o \u00e9 poss\u00edvel fazer, nesse plano, um " + "ret\u00e2ngulo com os v\u00e9rtices dados." },

			// Draw Cylindrical Shell (DrawCylindricalShellDialog)
			{ "dlgDCYSTitle", "Desenhar Casca Cil\u00edndrica" },
			{ "dlgDCYSVertex", "V\u00e9rtice (eixo de rot.)" },
			{ "dlgDCYSSubdivisions", "Subdivis\u00f5es" },
			{ "dlgDCYSSubHor", "Horizontal" },
			{ "dlgDCYSSubVer", "Vertical" },
			{ "dlgDCYSDim", "Dimens\u00f5es" },
			{ "dlgDCYSAngle", "\u00c2ngulo" },
			{ "dlgDCYSAngleD", "\u00b0" },
			{ "dlgDCYSSize", "Comprimento" },
			{ "dlgDCYSRay", "Raio" },
			{ "dlgDCYSError", "Erro na entrada de dados" },
			{ "dlgDCYSError1", "\n\n1- As coordenadas do v\u00e9rtice e o raio devem ser n\u00fameros" + " reais (raio > 0)." },
			{ "dlgDCYSError2", "\n2- As subdivis\u00f5es (horizontal e vertical) devem ser " + "inteiros positivos." },
			{ "dlgDCYSError3", "\n3- O \u00e2ngulo e o comprimento do cil\u00edndro devem" + " ser n\u00fameros reais (\u00e2ngulo != 0  e  comprimento > 0)." },

			// Draw Frame Cylinder (DrawFrameCylindricalShellDialog)
			{ "dlgDFCYSTitle", "Desenhar Casca Cil\u00edndrica Reticulada" },
			{ "dlgDFCYSVertex", "V\u00e9rtice (eixo)" },
			{ "dlgDFCYSSubdivisions", "Subdivis\u00f5es" },
			{ "dlgDFCYSSubHor", "Horizontal" },
			{ "dlgDFCYSSubVer", "Vertical" },
			{ "dlgDFCYSDim", "Dimens\u00f5es" },
			{ "dlgDFCYSAngle", "\u00c2ngulo" },
			{ "dlgDFCYSAngleD", "\u00b0" },
			{ "dlgDFCYSSize", "Comprimento" },
			{ "dlgDFCYSRay", "Raio" },
			{ "dlgDFCYSError", "ERRO: o formato dos n\u00fameros est\u00e1 errado!" },
			{ "dlgDFCYSError1", "1- As coordenadas do v\u00e9rtice e o raio devem ser n\u00fameros" + " reais (raio > 0);" },
			{ "dlgDFCYSError2", "\n2- As subdivis\u00f5es (horizontal e vertical) devem ser " + "inteiros positivos (vertical >= 3);" },
			{ "dlgDFCYSError3", "\n3- O \u00e2ngulo e o comprimento do cil\u00edndro devem" + " ser n\u00fameros reais (\u00e2ngulo != 0  e  comprimento > 0)." },
			{ "dlgDCYSWMsg", "ATEN\u00c7\u00c3O: este atalho apagar\u00e1 toda a geometria atual" },

			// Draw Section (DrawSectionDialog)
			{ "dlgDSectionTitle", "Desenhar Perfil" },
			{ "dlgDSectionVertex", "V\u00e9rtice" },
			{ "dlgDSectionDim", "Dimens\u00f5es" },
			{ "dlgDSectionLength", "Comprimento" },
			{ "dlgDSectionBreadth", "Largura" },
			{ "dlgDSectionHeight", "Altura" },
			{ "dlgDSectionModels", "Modelo" },
			{ "dlgDSectionModelT", " T" },
			{ "dlgDSectionModelI", " I" },
			{ "dlgDSectionModelC", " C" },
			{ "dlgDSectionModelL", " L" },
			{ "dlgDSectionSub", "Subdivis\u00f5es" },
			{ "dlgDSectionError", "Erro: entrada de dados." },
			{ "dlgDSectionError2", "Erro: o n\u00famero de subdivis\u00f5es no campo Largura" + " deve ser um inteiro par." },

			// Draw Plane Frame Dialog (DrawPlaneFrameDialog)
			{ "dlgDPFrameTitle", "Desenhar P\u00f3rtico Plano" },
			{ "dlgDPFVertex", "V\u00e9rtice" },
			{ "dlgPFPanelDist", "Dist\u00e2ncias" },
			{ "dlgDPFHor", "Horizontal" },
			{ "dlgDPFVer", "Vertical" },
			{ "dlgPFSub", "Subdivis\u00f5es" },
			{ "dlgPFError", "Erro na entrada de dados" },
			{ "dlgPFError1", "1- As coordenadas do v\u00e9rtice devem ser n\u00fameros" + " reais;" },
			{ "dlgPFError2", "\n2- As dist\u00e2ncias (horizontal e vertical) devem ser" + " n\u00fameros reais positivos;" },
			{ "dlgPFError3", "\n3- As subdivis\u00f5es (horizontal e vertical) devem ser " + "inteiros positivos." },
			{ "dlgDPFWMsg", "ATEN\u00c7\u00c3O: este atalho apagar\u00e1 toda a geometria atual" },

			// Draw Space Frame Dialog (DrawSpaceFrameDialog)
			{ "dlgDSFrameTitle", "Desenhar P\u00f3rtico Espacial" },
			{ "dlgDSFVertex", "V\u00e9rtice" },
			{ "dlgPSPanelDist", "Dist\u00e2ncias" },
			{ "dlgDSFX", "dx" },
			{ "dlgDSFY", "dy" },
			{ "dlgDSFZ", "dz" },
			{ "dlgSFSub", "Subdivis\u00f5es segundo os eixos" },
			{ "dlgDSFAX", "X" },
			{ "dlgDSFAY", "Y" },
			{ "dlgDSFAZ", "Z" },
			{ "dlgSFError", "Erro na entrada de dados" },
			{ "dlgSFError1", "1- As coordenadas do v\u00e9rtice devem ser n\u00fameros" + " reais;" },
			{ "dlgSFError2", "\n2- As dist\u00e2ncias (dx, dx e dz) devem ser n\u00fameros " + "reais positivos;" },
			{ "dlgSFError3", "\n3- As subdivis\u00f5es (eixos X, Y e Z) devem ser " + "inteiros positivos." },
			{ "dlgSPFWMsg", "ATEN\u00c7\u00c3O: este atalho apagar\u00e1 toda a geometria atual" },

			// Draw Grid Dialog (DrawGridDialog)
			{ "dlgDGridTitle", "Desenhar Grelha" },
			{ "dlgDGVertex", "V\u00e9rtice" },
			{ "dlgDGPanelDist", "Dist\u00e2ncias" },
			{ "dlgDGDistHor", "dx" },
			{ "dlgDGDistVer", "dz" },
			{ "dlgDGSub", "Subdivis\u00f5es" },
			{ "dlgDGHor", "X" },
			{ "dlgDGVer", "Z" },
			{ "dlgDGError", "Erro na entrada de dados" },
			{ "dlgDGError1", "1- As coordenadas do v\u00e9rtice devem ser n\u00fameros" + " reais;" },
			{ "dlgDGError2", "\n2- As dist\u00e2ncias (dx e dz) devem ser" + " n\u00fameros reais positivos;" },
			{ "dlgDGError3", "\n3- As subdivis\u00f5es (eixos X e Z) devem ser " + "inteiros positivos." },
			{ "dlgDGWMsg", "ATEN\u00c7\u00c3O: este atalho apagar\u00e1 toda a geometria atual" },

			// Draw Beam Dialog (DrawBeamDialog)
			{ "dlgDBeamTitle", "Desenhar Viga" },
			{ "dlgDBVertex", "V\u00e9rtice" },
			{ "dlgDBPanelDetails", "Detalhes" },
			{ "dlgDBLength", "Comprimento" },
			{ "dlgDBSub", "Subdivis\u00f5es" },
			{ "dlgDBSpan", "V\u00e3o" },
			{ "dlgDBSameSpans", "V\u00e3os iguais" },
			{ "dlgDBDifferentSpans", "V\u00e3os diferentes" },
			{ "dlgDBAdd", "Adicionar" },
			{ "dlgDBError", "Erro na entrada de dados" },
			{ "dlgDBError1", "1- As coordenadas do v\u00e9rtice devem ser n\u00fameros" + " reais;" },
			{ "dlgDBError2", "\n2- O comprimento deve ser um n\u00famero real positivo;" },
			{ "dlgDBError3", "\n3- O n\u00famero de subdivis\u00f5es deve ser um inteiro positivo." },
			{ "dlgDBError4", "\n2- O comprimento do v\u00e3o deve ser um n\u00famero real positivo." },
			{ "dlgDBWMsg", "ATEN\u00c7\u00c3O: este atalho apagar\u00e1 toda a geometria atual" },

			// Draw Truss
			{ "dlgDPTTitle", "Desenhar Treli\u00e7a Pratt" },
			{ "dlgDRPTTitle", "Desenhar Treli\u00e7a Pratt Retangular" },
			{ "dlgDHTTitle", "Desenhar Treli\u00e7a Howe" },
			{ "dlgDRHTTitle", "Desenhar Treli\u00e7a Howe Retangular" },
			{ "dlgDPTVertex", "V\u00e9rtice" },
			{ "dlgDPTPanelDetails", "Detalhes" },
			{ "dlgDPTLength", "Comprimento" },
			{ "dlgDPTSub", "Subdivis\u00f5es" },
			{ "dlgDPTHeight", "Altura" },
			{ "dlgDPTError", "Erro na entrada de dados" },
			{ "dlgDPTError1", "1- As coordenadas do v\u00e9rtice devem ser n\u00fameros" + " reais;" },
			{ "dlgDPTError2", "\n2- O comprimento e a altura devem ser n\u00fameros reais positivos;" },
			{ "dlgDPTError3", "\n3- O n\u00famero de subdivis\u00f5es deve ser um inteiro par positivo." },
			{ "dlgDPTWMsg", "ATEN\u00c7\u00c3O: este atalho apagar\u00e1 toda a geometria atual" },

			// Draw Frame Section (DrawFrameSectionDialog)
			{ "dlgDFSectionTitle", "Desenhar Perfil Reticulado" },
			{ "dlgDFSectionVertex", "V\u00e9rtice" },
			{ "dlgDFSectionDim", "Dimens\u00f5es" },
			{ "dlgDFSectionLength", "Comprimento" },
			{ "dlgDFSectionBreadth", "Largura" },
			{ "dlgDFSectionHeight", "Altura" },
			{ "dlgDFSectionModels", "Modelo" },
			{ "dlgDFSectionModelT", " T" },
			{ "dlgDFSectionModelI", " I" },
			{ "dlgDFSectionModelC", " C" },
			{ "dlgDFSectionModelL", " L" },
			{ "dlgDFSectionSub", "Subdivis\u00f5es" },
			{ "dlgDFSectionError", "Erro: entrada de dados." },
			{ "dlgDFSectionError2", "Erro: o n\u00famero de subdivis\u00f5es no campo Largura" + " deve ser um inteiro par." },

			// Draw Multiline Dialog
			{ "dlgDMTitle", "Des. Multilinha" },
			{ "dlgDMPanelVCoords", "Coordenadas" },
			{ "dlgDMAddV", "+ V\u00e9rtice" },
			{ "dlgDMClosePoly", "Fechar Pol." },
			{ "dlgDMMakeFace", "Formar Face" },
			{ "dlgDMMsg", "Devem existir ao menos 3 arestas para compor uma face!" },
			{ "dlgDMError", "Erro: entrada de dados." },
			{ "dlgDMError1", "As coordenadas do v\u00e9rtice devem ser n\u00fameros" + " reais" },

			// Draw Quad Dialog
			{ "dlgDQCTitle", "Desenhar Curva Qu\u00e1drica" },
			{ "dlgDQCControl", "Controle" },
			{ "dlgDQCID", "ID do v\ufffdrtice" },
			{ "dlgDQCX", "Coord. X" },
			{ "dlgDQCY", "Coord. Y" },
			{ "dlgDQCZ", "Coord. Z" },
			{ "dlgDQCClosePoly", "Fechar pol\u00edgono (com uma aresta reta)" },
			{ "dlgDQDExisting", "V\u00e9rtice existente" },
			{ "dlgDQError", "Erro na entrada de dados" },
			{ "dlgDQError1", "1- As coordenadas do v\u00e9rtice devem ser n\u00fameros reais;" },
			{ "dlgDQError2", "\n2- O ID deve ser v\u00e1lido;" },
			{ "dlgDQError3", "\n3- Os v\u00e9rtices devem ser diferentes." },

			// Draw Rectangle Dialog
			{ "dlgDRTitle", "Desenhar Ret\u00e2ngulo" },
			{ "dlgDRError", "Erro na entrada de dados" },
			{ "dlgDRError1", "1- As coordenadas do v\u00e9rtice devem ser n\u00fameros reais;" },
			{ "dlgDRError2", "\n2- O ID deve ser v\u00e1lido." },
			{ "dlgDRError3", "Imposs\u00edvel criar nos planos fundamentais um ret\u00e2ngulo" + " com os v\u00e9rtices fornecidos." },

			// Draw Region Dialog
			{ "dlgDReTitle", "Desenhar Regi\u00e3o" },
			{ "dlgDRePanelMethod", "M\u00e9todo de cria\u00e7\u00e3o da face" },
			{ "dlgDReMsg4", "OBS.: A face \u00e9 criada usando apenas arestas retas." },
			{ "dlgDRePanelEdges", "Criar por Arestas" },
			{ "dlgDReAddEdge", "+ Aresta" },
			{ "dlgDReClear", "Limpar" },
			{ "dlgDReFinish", "Terminar!" },
			{ "dlgDRePanelSelectedEdges", "Arestas Selec." },
			{ "dlgDRePanelVertex", "Criar por V\u00e9rtices" },
			{ "dlgDReAddVertex", "+ V\u00e9rtice" },
			{ "dlgDRePanelSelectedVertices", "V\u00e9rtices Selec." },
			{ "dlgDReByEdges", "Por arestas" },
			{ "dlgDReByVertices", "Por v\u00e9rtices" },
			{ "dlgDReMsg1", "ATEN\u00c7\u00c3O: Ao usar o m\u00e9todo 'Criar por v\u00e9rtices', tenha" },
			{ "dlgDReMsg2", "a certeza de que os v\u00e9rtices s\u00e3o selecionados na" },
			{ "dlgDReMsg3", "ordem correta (hor\u00e1ria ou anti-hor\u00e1ria)." },
			{ "dlgDReMsg4", "Voc\u00ea deve selecionar um pol\u00edgono fechado para criar uma face!" },
			{ "dlgDReMsg5", "Voc\u00ea deve selecionar ao menos 3 v\u00e9rtices para compor uma face!" },

			// Draw Vertex Dialog
			{ "dlgDVTitle", "Des. V\u00e9rtice" },
			{ "dlgDVCoords", "Coordenadas" },
			{ "dlgDVError", "Erro na entrada de dados" },
			{ "dlgDVError1", "As coordenadas do v\u00e9rtice devem ser n\u00fameros reais" },

			// Edge Info Dialog
			{ "dlgEITitle", "Info Arestas" },
			{ "dlgEIPanelIFV", "V\u00e9rtices Inicial/Final" },
			{ "dlgEIGetV", "Obter v\u00e9rtices" },
			{ "dlgEIIniV", "ID v\u00e9rt. inicial: " },
			{ "dlgEIFinV", "ID v\u00e9rt. final: " },
			{ "dlgEISwap", "Trocar v\u00e9rtices" },
			{ "dlgEIFirstVID", "ID 1\u00b0 v\u00e9rtice" },
			{ "dlgEISecVID", "ID 2\u00b0 v\u00e9rtice" },
			{ "dlgEIGetEID", "Obter ID" },
			{ "dlgEIError", "Erro na entrada de dados" },
			{ "dlgEIError1", "ID inv\u00e1lido." },

			// Face Info Dialog
			{ "dlgFITitle", "Info Faces" },
			{ "dlgFIGetInfo", "Obter Info" },
			{ "dlgFIVertices", "V\u00e9rtices" },
			{ "dlgFIEdges", "Arestas" },

			// Make Circular Hole Dialog
			{ "dlgMCHTitle", "Desenhar Furo Circular" },
			{ "dlgMCHFaceSelection", "Sele\u00e7\u00e3o da Face" },
			{ "dlgMCHMsg", "Voc\u00ea deve selecionar uma face existente!" },

			// Make Polygonal Hole Dialog
			{ "dlgMPHTitle", "Desenhar Furo Poligonal" },
			{ "dlgMPHOFace", "Face Original" },
			{ "dlgMPHPolyVCoords", "Coord. do v\u00e9rtice do pol\u00edg." },
			{ "dlgMPHMakeHole", "Formar Furo" },
			{ "dlgMPHMsg", "Devem existir ao menos 3 arestas para formar o furo!" },

			// Make Rectangular Hole Dialog
			{ "dlgMRHTitle", "Desenhar Furo Retangular" },

			// Mirror Object Dialog
			{ "dlgMOTitle", "Espelhar Objetos" },
			{ "dlgMOPanelPlane", "Plano de espelhamento" },
			{ "dlgMOPositionZ", "Posi\u00e7\u00e3o do plano no eixo Z   =" },
			{ "dlgMOPositionY", "Posi\u00e7\u00e3o do plano no eixo Y   =" },
			{ "dlgMOPositionX", "Posi\u00e7\u00e3o do plano no eixo X   =" },
			{ "dlgMOPanelDetails", "Detalhes" },
			{ "dlgMODelete", "Deletar os objetos originais." },
			{ "dlgMOError", "Erro na entrada de dados" },
			{ "dlgMOError1", "A posi\u00e7\u00e3o deve ser um n\u00famero real." },
			{ "dlgMOError2", "Voc\u00ea deve discretizar o arco antes de espelhar." },

			// Move Edge Dialog
			{ "dlgMETitle", "Mov. Arestas" },
			{ "dlgMEMove", "Mover" },
			{ "dlgMEError", "Erro na entrada de dados" },
			{ "dlgMEError1", "Os deltas devem ser n\u00fameros reais." },
			{ "dlgMError2", "Ao menos um dos deltas deve ser diferente de zero." },

			// Move Object Dialog
			{ "dlgMoObTitle", "Mover Objetos" },
			{ "dlgMoObPanelV", "V\u00e9rtices a Mover" },
			{ "dlgMoObPanelE", "Arestas a Mover" },
			{ "dlgMoObPanelF", "Faces a Mover" },
			{ "dlgMoObError", "Erro na entrada de dados" },
			{ "dlgMoObError1", "1- As coordenadas do v\u00e9rtice devem ser n\u00fameros reais;" },
			{ "dlgMoObError2", "\n2- O ID deve ser v\u00e1lido." },
			{ "dlgMoObError3", "Os v\u00e9rtices devem ser diferentes." },
			{ "dlgMoObError4", "Nenhum objeto foi selecionado." },

			// Move Vertex Dialog
			{ "dlgMVTitle", "Mover V\u00e9rt." },
			{ "dlgMVError", "Erro na entrada de dados" },
			{ "dlgMVError1", "Os deltas devem ser n\u00fameros reais." },
			{ "dlgMVError2", "Ao menos um dos deltas deve ser diferente de zero." },

			// Objects Info Dialog
			{ "dlgOITitle", "Info Objetos" },
			{ "dlgOINumberV", "N\u00famero de v\u00e9rtices: " },
			{ "dlgOINumberE", "N\u00famero de arestas: " },
			{ "dlgOINumberF", "N\u00famero de faces: " },
			{ "dlgOIRefreshPanel", "Atualizar Painel" },
			{ "dlgOIRenumber", "Renumerar Objetos" },

			// Offset Object Dialog
			{ "dlgOfOTitle", "Copiar Objetos em 3D" }, { "dlgOfOPanelAxis", "Eixo" },
			{ "dlgOfONumberOfCopies", "N\u00famero de c\u00f3pias:" },
			{ "dlgOfODistance", "Dist\u00e2ncia (+/-):" },
			{ "dlgOfOError", "Erro na entrada de dados" },
			{ "dlgOfOError1", "1- O n\u00famero de c\u00f3pias deve ser um inteiro positivo;" },
			{ "dlgOfOError2", "\n2- A dist\u00e2ncia deve ser um n\u00famero real." },

			// Remove Hole Dialog
			{ "dlgRHTitle", "Remover Furo" },
			{ "dlgRHHoles", "Furos" },
			{ "dlgRHVertices", "V\u00e9rtices" },
			{ "dlgRHRemove", "Remover Furo Selec." },
			{ "dlgRHLabelH", "Furo " },
			{ "dlgRHLabelV", "V\u00e9rtice " },

			// Remove Objects Dialog
			{ "dlgROTitle", "Remover Objetos" }, { "dlgROVertex", "V\u00e9rtice" }, { "dlgRORemove", "Remover" },
			{ "dlgROEdge", "Aresta" },
			{ "dlgROFace", "Face" },
			{ "dlgRORemoveAll", "Remover tudo" },
			{ "dlgROError", "Erro na entrada de dados" },
			{ "dlgROError1", "ID inv\u00e1lido" },

			// Rotate Object Dialog
			{ "dlgRotOTitle", "Rotacionar Objetos" }, { "dlgRotORotAxis", "Eixo de Rota\u00e7\u00e3o" }, { "dlgRotOAxisPosition", "Posi\u00e7\u00e3o dos Eixos" },
			{ "dlgRotORotAngle", "\u00c2ngulo de rota\u00e7\u00e3o (graus)" },
			{ "dlgRotOMakeCopies", "Fazer c\u00f3pias" },
			{ "dlgRotOError", "Erro na entrada de dados" },
			{ "dlgRotOError1", "1- As coordenadas devem ser n\u00fameros reais;" },
			{ "dlgRotOError2", "\n2- O \u00e2ngulo deve ser diferente de zero." },

			// Scale Objects Dialog
			{ "dlgSOTitle", "Escalonar Objetos" }, { "dlgSOScaleFactor", "Fator de Escala" },
			{ "dlgSOUniform", "Escala uniforme" },
			{ "dlgSOError", "Erro na entrada de dados" },
			{ "dlgSOError1", "1- As escalas devem ser n\u00fameros reais positivos;" },
			{ "dlgSOError2", "\n2- As coordenadas do ponto base devem ser n\u00fameros reais." },

			// Select By Name Dialog
			{ "dlgSBNTitle", "Selecionar por Nome" }, { "dlgSBNPanelObj", "N\u00e3o selecionados" }, { "dlgSBNPanelSel", "Selecionados" }, { "dlgSBNPanelShow", "Mostrar/Esconder (listas)" }, { "dlgSBNCheckV", "V\u00e9rtices" }, { "dlgSBNCheckV_Ctrl", "Pts. de controle" }, { "dlgSBNCheckE", "Arestas" }, { "dlgSBNCheckE_S", "Linhas retas" }, { "dlgSBNCheckE_C", "C\u00edrculos" },
			{ "dlgSBNCheckE_A", "Arcos" }, { "dlgSBNCheckE_Q", "Curvas quadr\u00e1ticas" },
			{ "dlgSBNCheckE_Cu", "Curvas c\u00fabicas" },
			{ "dlgSBNCheckF_C", "Completas" },
			{ "dlgSBNCheckF_W", "Com furo" },

			// Settings Dialog
			{ "dlgSTitle", "Configura\u00e7\u00f5es" }, { "dlgSApply", "Aplicar mudan\u00e7as a todas as vistas" }, { "dlgSGeneral", "Geral" }, { "dlgSShowV", "Mostrar v\u00e9rtices" }, { "dlgSShowE", "Mostrar arestas" }, { "dlgSShowF", "Mostrar faces" }, { "dlgSSelecV", "V\u00e9rtices selecion\u00e1veis" }, { "dlgSSelecE", "Arestas selecion\u00e1veis" },
			{ "dlgSSelecF", "Faces selecion\u00e1veis" }, { "dlgSMarkSize", "Tam. da marca:" }, { "dlgSShowCoords", "Mostrar coordenadas" }, { "dlgSColors", "Cores" }, { "dlgSUnselected", "N\u00e3o selecionado" }, { "dlgSSelected", "Selecionado" }, { "dlgSID", "Identifica\u00e7\u00e3o" }, { "dlgSIDOnOff", "ID ligado / desligado" }, { "dlgSFontSize", "Tam. da fonte:" }, { "dlgSFontS", "pequena" },
			{ "dlgSFontR", "normal" }, { "dlgSFontL", "grande" }, { "dlgSThickness", "Espessura:" }, { "dlgSShowCtrl", "Mostrar pontos de controle" }, { "dlgSOpaqueColors", "Cores opacas" },
			{ "dlgSTransparency", "Transpar\u00eancia:" },

			// Vertex Info Dialog
			{ "dlgVITitle", "Info V\u00e9rtices" }, { "dlgVIGetCoords", "Obter coord." }, { "dlgVIGetVID", "Obter ID" },
			{ "dlgVIError", "Erro na entrada de dados" },
			{ "dlgVIError1", "ID inv\u00e1lido." },
			{ "dlgVIError2", "Coordenadas inv\u00e1lidas." },

			// Mouse Commands

			// Commons
			{ "cmdRight", "Clique com o bot\u00e3o direito para finalizar o comando." }, { "cmdSelect", "Selecione alguns objetos." },
			{ "cmdOR", "[ou] " },

			// Break Edge At Intersection Command
			{ "cmdBEAIMsg1", "N\u00e3o h\u00e1 ponto de interse\u00e7\u00e3o." },
			{ "cmdBEAIMsg2", "Selecione apenas duas arestas que se interceptam." },

			// Break Edge Relative Command
			{ "cmdBERMsg1", "N\u00e3o \u00e9 poss\u00edvel quebrar arestas curvas." }, { "cmdBERMsg2", "Selecione uma aresta." }, { "cmdBERMsg3", "Selecione apenas uma aresta." },
			{ "cmdBERError", "Erro na entrada de dados" },
			{ "cmdBERError1", "A dist\u00e2ncia deve ser um n\u00famero real entre zero " + "e o comprimento da barra" },

			// Break Edge Using Vertex Command
			{ "cmdBEUVMsg", "Selecione apenas uma aresta e um v\u00e9rtice." },

			// Copy Objects Mouse Command
			{ "cmdCOMsg1", "Selecione o ponto de base para a c\u00f3pia." },
			{ "cmdCOMsg2", "Selecione o ponto final para a c\u00f3pia." },

			// Draw Arc Mouse Command
			{ "cmdDAMsg1", "Selecione o ponto central do arco." }, { "cmdDAMsg2", "Selecione o ponto inicial do arco." },
			{ "cmdDAMsg3", "Selecione o ponto final para terminar o arco." },

			// Draw Circle Mouse Command
			{ "cmdDCMsg1", "Selecione o ponto central do c\u00edrculo." },
			{ "cmdDCMsg2", "Determine o raio do c\u00edrculo para terminar." },

			// Draw Cubic Mouse Command
			{ "cmdDCuMsg1", "Selecione o ponto inicial da c\u00fabica." }, { "cmdDCuMsg2", "Selecione o primeiro ponto de controle da c\u00fabica." }, { "cmdDCuMsg3", "Selecione o segundo ponto de controle da c\u00fabica." },
			{ "cmdDCuMsg4", "Selecione o ponto final da c\u00fabica para terminar." },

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
			{ "cmdDQMsg1", "Selecione o ponto inicial da qu\u00e1drica." }, { "cmdDQMsg2", "Selecione o ponto de controle da qu\u00e1drica." },
			{ "cmdDQMsg3", "Selecione o ponto final da qu\u00e1drica para terminar." },

			// Draw Rectangle Mouse Command
			{ "cmdDRMsg1", "Selecione o ponto inicial do ret\u00e2ngulo." },
			{ "cmdDRMsg2", "Selecione o ponto final do ret\u00e2ngulo para terminar." },

			// Draw Region Selected Command
			{ "cmdDReMsg1", "Erro!!!" },
			{ "cmdDReMsg2", "Voc\u00ea deve selecionar um pol\u00edgono fechado para compor uma face!" },
			{ "cmdDReMsg3", "Voc\u00ea deve selecionar ao menos 3 v\u00e9rtices para compor uma face!" },

			// Draw Vertex Mouse Command
			{ "cmdDVMsg", "Selecione um ponto para desenhar um v\u00e9rtice." },

			// Join Edges Command
			{ "cmdJEMsg1", "O comando n\u00e3o pode ser executado devido a um dos seguintes problemas:\n" }, { "cmdJEMsg1_1", "1) As duas arestas selecionadas n\u00e3o possuem um v\u00e9rtice em comum;\n" }, { "cmdJEMsg1_2", "2) As duas arestas selecionadas possuem mais de um v\u00e9rtice em comum em suas pontas ou\n" },
			{ "cmdJEMsg1_3", "3) O v\u00e9rtice em comum n\u00e3o est\u00e1 na ponta das arestas." }, { "cmdJEMsg2", "Selecione apenas duas arestas para unir." }, { "cmdJEMsg3", "Selecione duas arestas para unir." },

			// Make Circular Hole Mouse Command
			{ "cmdMCHMsg1", "Selecione uma face para fazer o furo." }, { "cmdMCHMsg2", "Selecione o ponto central do furo circular." }, { "cmdMCHMsg3", "Determine o raio do furo circular para terminar." },

			// Make Polygonal Hole Mouse Command
			{ "cmdMPHMsg1", "Selecione uma face para fazer o furo." }, { "cmdMPHMsg2", "Selecione o ponto inicial do furo poligonal." }, { "cmdMPHMsg3", "Selecione outros pontos para continuar o pol\u00edgono." },

			// Make Rectangular Hole Mouse Command
			{ "cmdMRHMsg1", "Selecione uma face para fazer o furo." }, { "cmdMRHMsg2", "Selecione o ponto inicial do furo retangular." }, { "cmdMRHMsg3", "Selecione o ponto final do furo retangular para terminar." }, { "cmdMRHMsg4", "Selecione uma face!" },

			// Move Objects Mouse Command
			{ "cmdMOMsg1", "Selecione o ponto de base para mover." }, { "cmdMOMsg2", "Selecione o ponto final para mover." },

			// Move Edge Command
			{ "cmdMEMsg", "Selecione pelo menos uma aresta." },

			// Move Vertex Command
			{ "cmdMVMsg", "Selecione pelo menos um v\u00e9rtice." },

			// Objects Info Selected Command
			{ "cmdOIS1", "-- in\u00edcio --\n\n" }, { "cmdOIS2", " objeto selecionado.\n\n" }, { "cmdOIS3", " objetos selecionados.\n\n" }, { "cmdOIS4", "1 v\u00e9rtice selecionado, " }, { "cmdOIS5", " v\u00e9rtices selecionados, " }, { "cmdOIS6", "1 aresta selecionada" }, { "cmdOIS7", " arestas selecionadas" }, { "cmdOIS8", " e 1 face selecionada.\n" }, { "cmdOIS9", " e faces selecionadas.\n" },
			{ "cmdOIS10", "V\u00e9rtice " }, { "cmdOIS11", " >> coordenadas ( " }, { "cmdOIS12", "Aresta " }, { "cmdOIS13", " >> v\u00e9rtice 1 (ID: " }, { "cmdOIS14", "), v\u00e9rtice 2 (ID: " }, { "cmdOIS15", ">> arestas " }, { "cmdOIS16", "/ v\u00e9rtices " }, { "cmdOIS17", "-- fim --" },

			// Remove Objects Selected Command
			{ "cmdROSMsg", "Objetos removidos." },

			// Scale Objects None Selected Command
			{ "cmdSOMsg", "Selecione algumas arestas." }, { "cmdSOMsg2", "N\u00e3o \u00e9 poss\u00edvel dividir arestas curvas." },

			// Show Distance Between Vertices Command
			{ "cmdSDMsg1", "Selecione dois v\u00e9rtices." }, { "cmdSDMsg2", "Dist\u00e2ncias ----> " }, { "cmdSDMsg3", "Dist\u00e2ncia total entre os v\u00e9rtices: " }, { "cmdSDMsg4", "Selecione apenas dois v\u00e9rtices." },

			// Isoparametric mapping by dividing the edge
			{ "cmdIsoMappMsg", "Selecione uma aresta." },
	};

}
