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
 * Class containig localized settings for package br.dees.ufmg.insane.commons<br>
 * Default (english) version.
 * 
 * @author Flavio Fonseca
 * @since April 2007
 */
public class Commons_pt extends ListResourceBundle {

	/** {@inheritDoc} */
	@Override
	protected Object[][] getContents() {
		return CONTENTS;
	}

	static final Object[][] CONTENTS = {

		// Insert key/value pairs here

		//GUI
		{"gLoading", "Carregando"},
		{"gClear", "Limpar"},
		{"gHistory", "Hist\u00f3rico"},
		{"gCmdHistory", "Hist\u00f3rico de Comandos"},
		{"gVersion", "Vers\u00e3o"},

		//About text
		{"about1", "INSANE \u00e9 oferecido para voc\u00ea por"},
		{"about2", "A equipe INSANE"},
		{"about3", "Para fazer coment\u00e1rios e sugest\u00f5es ou relatar erros,"},
		{"about4", "por favor envie um e-mail para"},
		{"about5", "Pelo apoio financeiro, gostar\u00edamos de agradecer a"},
		{"about6", "Gostar\u00edamos tamb\u00e9m de agradecer aos usu\u00e1rios pela"},
		{"about7", "ajuda em testar e desenvolver este programa."},
		{"about8", "Brasil"},

		//Months names
		{"month1", "Janeiro"},
		{"month2", "Fevereiro"},
		{"month3", "Mar\u00e7o"},
		{"month4", "Abril"},
		{"month5", "Maio"},
		{"month6", "Junho"},
		{"month7", "Julho"},
		{"month8", "Agosto"},
		{"month9", "Setembro"},
		{"month10", "Outubro"},
		{"month11", "Novembro"},
		{"month12", "Dezembro"},

//		------------------------------------------------------------------------------
//		Commands
//		------------------------------------------------------------------------------

		{"cmdZoomWindow_msg1", "Vista c/ janela: Indique um canto..."},
		{"cmdZoomWindow_msg2", "Vista c/ janela: Indique o outro canto."},
		{"cmdZoomIn",  "Ampliar vista."},
		{"cmdZoomOut", "Reduzir vista."},
		{"cmdZoomAll", "Vista: Enquadrar nos limites."},
		{"cmdZoomExtents", "Vista: Enquadrar nos extremos."},
		{"cmdZoomPrevious", "Vista: Anterior."},
		{"cmdPan", "Enquadrar: Clique e arraste..."},
		{"cmdRedraw", "Redesenha. \nComando:"},
		{"cmdCancel", "Comando:"},

//		------------------------------------------------------------------------------
//		Buttons
//		------------------------------------------------------------------------------					

		{"btnOk", "Aceitar"},
		{"btnOk2", "OK"},
		{"btnCancel", "Cancelar"},	
		{"btnClose", "Fechar"},
		{"btnApply", "Aplicar"},		
		{"btnCaptureLimits", "Capturar"},
		{"btnBackgroundChoose", "Escolher"},
		{"btnGridColorChoose", "Escolher"},	

//		------------------------------------------------------------------------------
//		Settings Dialog
//		------------------------------------------------------------------------------	

		//Settings Dialod 
		{"uiSettingsDialog", "Di\u00e1logo de Configura\u00e7\u00f5es"}, 

		//Label Settings Panel
		{"uilabelLabelSettings", "Nome"},
		{"uiFontLabelSettings", "Fonte"},
		{"uiSizeLabelSettings", "Tam."},
		{"uiPlainLabelSettings", "Plano"},
		{"uiBoldLabelSettings", "Negrito"},
		{"uiItalicLabelSettings", "It\u00e1lico"},
		{"uiLabelOnLabelSettings", "Nome Ligado"},
		{"uiColorLabelSettings", "Cor"},
		{"uiChooseLabelColorLabelSettings", "Escolha a Cor do Nome"},

		//Mark Settings Panel
		{"uiMarkTypeSettings", "Tipo Marca"},
		{"uiChooseMarkColorSettings", "Escolha a Cor da Marca"},

		//Axis XYZ Settings Panel
		{"uiAxisXYZSettings", "Eixos XYZ"},
		{"uiFeaturesAxisXYZSettings", "Atributos"},
		{"uiVisibleAxisXYZSettings", "Vis\u00edvel"},
		{"uiSizeAxisXYZSettings", "Tamanho"},
		{"uiPositionAxisXYZSettings", "Posi\u00e7\u00e3o"},
		{"uiAtModelAxisXYZSettings", "No baricentro do modelo"},

		// LimitsSetting Dialog
		{"dlgLimDialog_msg5", "Width"},
		{"dlgLimDialog_msg6", "Height"},
		{"dlgLimDialog_msg7", "Depth"},
		{"dlgLimDialog_msg0", "\u00c1rea de Desenho"},
		{"dlgLimDialog_msg1", "Limites do desenho"},
		{"dlgLimDialog_msg2", "X inicial"},
		{"dlgLimDialog_msg3", "Y inicial"},
		{"dlgLimDialog_msg4", "Z inicial"},
		{"dlgLimDialog_msg5", "Largura"},
		{"dlgLimDialog_msg6", "Altura"},
		{"dlgLimDialog_msg52", "Largura"},
		{"dlgLimDialog_msg62", "Altura"},
		{"dlgLimDialog_msg7", "Profundidade"},
		{"dlgLimDialog_msg8", "  Fundo"},
		{"dlgLimDialog_msg9", "  Grade"},
		{"dlgLimDialog_msg10", "Limites correntes"},
		{"dlgLimDialog_msg11", "Aplicar a todas as vistas"},
		{"dlgLimDialog_msgError", "Erro na entrada de dados"},
		{"dlgLimDialog_msgError1", "Os valores fornecidos no painel Limites do desenho devem ser" 
				+ " n\u00fameros reais."},

		// Grid Dialog
		{"dlgGrid_msg1", "Grid"},
		{"dlgGrid_msg2", "Dimens\u00f5es da grade"},
		{"dlgGrid_msg3", "Cor"},
		{"dlgGrid_msg4", "Largura"},
		{"dlgGrid_msg5", "Altura"},

		//Grid Settings Panel 
		{"uiGridSettings", "Gride"}, 
		{"uiLimitsGridSettings", "Limites"}, 
		{"uiXinitialGridSettings", "X inicial"}, 
		{"uiYinitialGridSettings", "Y inicial"}, 
		{"uiHeightGridSettings", "Altura"}, 
		{"uiWidthGridSettings", "Largura"}, 
		{"uiDimensionsGridSettings", "Dimens\u00c3\u00b5es"}, 
		{"uiColorsGridSettings", "Cores"}, 
		{"uiBackGroundGridSettings", "Fundo"}, 
		{"uiBackGroundColorGridSettings", "Escolha a Cor do Fundo"}, 
		{"uiGridColorGridSettings", "Escolha a Cor da Grade"}, 

		//Face Settings Panel 
		{"uiFillTypeFaceSettings", "Tipo Preench."}, 
		{"uiIntensityFaceSettings", "Intens."}, 
		{"uiColorFaceSettings", "Escolha a Cor da Face"}, 
		
		//File chooser
		{"fcSave", "Salvar"},
		{"fcExport", "Exportar"},
		{"fcTextFiles", "Arquivo Texto"},
		{"fcFileExists01", "O arquivo"},
		{"fcFileExists02", "existe.\nDeseja sobrescrev\u00ea-lo?"},
		{"fcWarning", "Aviso"},
		{"fcError", "Erro"},
		{"fcErrorOccurred", "An error has occurred while saving file."},
		
		//Notepad
		{"notepad01", "Bloco de Notas"}, 
		{"notepad02", "Selecionar Tudo"},
		{"notepad03", "Localizar"},
		{"notepad04", "Localizar Pr\u00f3xima"},
		{"notepad05", "N\u00e3o foi poss\u00edvel localizar"},

		// END OF LOCALIZED KEY/VALUE PAIRS
	};
}
