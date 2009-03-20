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
 * Class containig localized settings for package br.dees.ufmg.insane.drawingAreaJOGL<br>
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
		{"dlgVertexID", "ID do v\u00e9rtice"},
		{"dlgCoordX", "Coord. X"},
		{"dlgCoordX2", "Coord. X"},
		{"dlgCoordY", "Coord. Y"},
		{"dlgCoordY2", "Coord. Y"},
		{"dlgCoordZ", "Coord. Z"},
		{"dlgCoordZ2", "Coord. Z"},
		{"dlgEdgeID", "ID da aresta"},
		{"dlgFaceID", "ID da face"},

		{"dlgStart", "Inicial"},
		{"dlgEnd", "Final"},
		{"dlgCenter", "Centro"},

		{"dlgFill", "Preencher pol\u00edgono (face)"},
		{"dlgExisting", "Usar v\u00e9rtice existente"},
		{"dlgCreateNew", "Criar novo v\u00e9rtice"},

		{"dlgApply", "Aplicar"},
		{"dlgAccept", "Aceitar"},
		{"dlgCancel", "Cancelar"},
		{"dlgClose", "Fechar"},
		{"dlgNull", "nulo"},

		// Configure Elements Dialog
		{"dlgCETitle", "Configurar Elementos"},
		{"dlgCEPanelVertices", "V\u00e9rtices"},
		{"dlgCEVerticesColor", "Cor"},
		{"dlgCEVerticesShow", "Mostrar"},
		{"dlgCEVerticesID", "ID ligado"},
		{"dlgCEVerticesSelectable", "Selecion\u00e1vel"},
		{"dlgCEVerticesFontSize", "Tam. da fonte"},
		{"dlgCEVerticesMarkSize", "Tam. da marca"},
		{"dlgCEVerticesShowCoords", "Mostrar coordenadas"},
		{"dlgCEPanelEdges", "Arestas"},
		{"dlgCEEdgesColor", "Cor"},
		{"dlgCEEdgesShow", "Mostrar"},
		{"dlgCEEdgesID", "ID ligado"},
		{"dlgCEEdgesSelectable", "Selecion\u00e1vel"},
		{"dlgCEEdgesFontSize", "Tam. da fonte"},
		{"dlgCEEdgesShowCtrl", "Mostrar pts. de controle"},
		{"dlgCEPanelFaces", "Faces"},
		{"dlgCEFacesColor", "Cor"},
		{"dlgCEFacesShow", "Mostrar"},
		{"dlgCEFacesID", "ID ligado"},
		{"dlgCEFacesSelectable", "Selecion\u00e1vel"},
		{"dlgCEFacesFontSize", "Tam. da fonte"},
		{"dlgCEFacesFilling", "Preenchimento"},

		// Copy Object Dialog
		{"dlgCOTitle", "Copiar Objetos"},
		{"dlgCOPanelVertices", "V\u00e9rtices a copiar"},
		{"dlgCOPanelEdges", "Arestas a copiar"},
		{"dlgCOPanelFaces", "Faces a copiar"},
		{"dlgCOSelect", "Selec."},
		{"dlgCOPanelBase", "Ponto base"},
		{"dlgCOGetBasePoint", "Pegar ponto base"},
		{"dlgCOPanelFinal", "Ponto final"},
		{"dlgCOGetFinalPoint", "Pegar ponto final"},
		{"dlgCOExistingVertex", "V\u00e9rtice existente"},
		{"dlgCONonExistingVertex", "V\u00e9rtice n\u00e3o existente"},
		{"dlgCOGetPointFromView", "Pegar ponto da vista"},

		// Divide Edges Dialog
		{"dlgDETitle", "Dividir Arestas"},
		{"dlgDEPanelCharacteristics", "Caracter\u00edsticas"},
		{"dlgDEDivideIn", "Dividir em"},
		{"dlgDESegments", "segmentos."},
		{"dlgDEOnlyNew", "Apenas inserir novos v\u00e9rtices."},
		{"dlgDEBreak", "Quebrar nas interse\u00e7\u00f5es."},
		{"dlgDEMsg1", "ATEN\u00c7\u00c3O: Este comando apenas cria novas"},
		{"dlgDEMsg2", "arestas retas, usando os pontos inicial e final"},
		{"dlgDEMsg3", "da aresta original."},

		// Draw Arc Dialog
		{"dlgDATitle", "Desenhar Arco"},
		{"dlgDAMakeCircularRegion", "Formar regi\u00e3o circular (pol\u00edgono fechado)"},
		{"dlgDAMsg1", "ATEN\u00c7\u00c3O: As dist\u00e2ncias entre o centro e o v\u00e9rtice inicial e o v\u00e9rtice final devem ser iguais!"},
		{"dlgDAMsg2", "                Se n\u00e3o, use os comandos 'Desenhar Curva C\u00fabica' ou 'Desenhar Curva Quadr\u00e1tica'."},
		{"dlgDAMsgDist1", "Distance CENTER-START = "},
		{"dlgDAMsgDist2", "\nDistance CENTER-END = "},
		{"dlgDAMsgDist3", "\n\nThe distances between the pairs [center-start]\nand [center-end] are different!"},

		// Draw Circle Dialog
		{"dlgDCTitle", "Desenhar C\u00edrculo"},
		{"dlgDCUseExisting", "Usar v\u00e9rtice existente como centro."},
		{"dlgDCCreateNew", "Criar novo v\u00e9rtice para usar como centro."},
		{"dlgDCPanelExisting", "V\u00e9rtice Existente"},
		{"dlgDCPanelNew", "Novo V\u00e9rtice"},
		{"dlgDCRay", "Raio"},
		{"dlgDCEdgePosition", "Posi\u00e7\u00e3o do V\u00e9rtice"},
		{"dlgDCRight", "Direita"},
		{"dlgDCLeft", "Esq."},
		{"dlgDCUp", "Acima"},
		{"dlgDCDown", "Abaixo"},

		// Draw Cubic Curve Dialog
		{"dlgDCCTitle", "Desenhar Curva C\u00fabica"},
		{"dlgDCCControl1", "Controle 1"},
		{"dlgDCCControl2", "Controle 2"},
		{"dlgDCCClosePoly", "Formar regi\u00e3o circular (pol\u00edgono fechado) usando o ponto Controle 1"},

		// Draw Edge Dialog
		{"dlgDETitle", "Desenhar Aresta"},
		{"dlgDEPanelV1", "V\u00e9rtice 1"},
		{"dlgDEPanelV2", "V\u00e9rtice 2"},




	};

}
