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

package br.ufmg.dees.insane.langpack;

import java.util.ListResourceBundle;

/**
 * Class containing localized settings for package
 * br.dees.ufmg.insane.commons<br>
 * Default (English) version.
 * 
 * @author Flavio Fonseca
 * @since April 2007
 */
public class Commons_pt extends ListResourceBundle {

  /**
   * {@inheritDoc}.
   **/
  @Override
  protected Object[][] getContents() {
    return CONTENTS;
  }

  static final Object[][] CONTENTS = {

      // Insert key/value pairs here

      // GUI
      { "gLoading", "Carregando" },
      { "gClear", "Limpar" },
      { "gHistory", "Histórico" },
      { "gCmdHistory", "Histórico de comandos" },
      { "gVersion", "Versão" },

      // About text
      { "about1", "INSANE é oferecido para você por" },
      { "about2", "A equipe INSANE" },
      { "about3", "Para fazer comentários e sugestões ou relatar erros," },
      { "about4", "por favor envie um e-mail para" },
      { "about5", "Pelo apoio financeiro, gostaríamos de agradecer a" },
      { "about6", "Gostaríamos também de agradecer aos usuários pela" },
      { "about7", "ajuda em testar e desenvolver este programa." },{ "about8", "Brasil" },

      // Months names
      { "month1", "Janeiro" },
      { "month2", "Fevereiro" },
      { "month3", "Março" },
      { "month4", "Abril" },
      { "month5", "Maio" },
      { "month6", "Junho" },
      { "month7", "Julho" },
      { "month8", "Agosto" },
      { "month9", "Setembro" },
      { "month10", "Outubro" },
      { "month11", "Novembro" },
      { "month12", "Dezembro" },

      // ------------------------------------------------------------------------------
      // Commands
      // ------------------------------------------------------------------------------

      { "cmdZoomWindow_msg1", "Vista c/ janela: indique um canto..." },
      { "cmdZoomWindow_msg2", "Vista c/ janela: indique o outro canto." },
      { "cmdZoomIn", "Ampliar vista." },
      { "cmdZoomOut", "Reduzir vista." },
      { "cmdZoomAll", "Vista: enquadrar nos limites." },
      { "cmdZoomExtents", "Vista: enquadrar nos extremos." },
      { "cmdZoomPrevious", "Vista: anterior." },
      { "cmdPan", "Enquadrar: clique e arraste..." },
      { "cmdRedraw", "Redesenha. \nComando:" },
      { "cmdCancel", "Comando:" },

      // ------------------------------------------------------------------------------
      // Buttons
      // ------------------------------------------------------------------------------

      { "btnOk", "Aceitar" },
      { "btnCancel", "Cancelar" },
      { "btnApply", "Aplicar" },
      { "btnCaptureLimits", "Capturar" },
      { "btnBackgroundChoose", "Escolher" },
      { "btnGridColorChoose", "Escolher" },

      // ------------------------------------------------------------------------------
      // Settings Dialog
      // ------------------------------------------------------------------------------

      // Settings Dialog
      { "uiSettingsDialog", "Diálogo de configurações" },

      // Label Settings Panel
      { "uilabelLabelSettings", "Nome" },
      { "uiFontLabelSettings", "Fonte" },
      { "uiSizeLabelSettings", "Tam." },
      { "uiPlainLabelSettings", "Plano" },
      { "uiBoldLabelSettings", "Negrito" },
      { "uiItalicLabelSettings", "Itálico" },
      { "uiLabelOnLabelSettings", "Nome ligado" },
      { "uiColorLabelSettings", "Cor" },
      { "uiChooseLabelColorLabelSettings", "Escolha a cor do nome" },

      // Mark Settings Panel
      { "uiMarkTypeSettings", "Tipo Marca" },
      { "uiChooseMarkColorSettings", "Escolha a cor da marca" },

      // Axis XYZ Settings Panel
      { "uiAxisXYZSettings", "Eixos XYZ" },
      { "uiFeaturesAxisXYZSettings", "Atributos" },
      { "uiVisibleAxisXYZSettings", "Visível" },
      { "uiSizeAxisXYZSettings", "Tamanho" },
      { "uiPositionAxisXYZSettings", "Posição" },
      { "uiAtModelAxisXYZSettings", "No baricentro do modelo" },

      // LimitsSetting Dialog
      { "dlgLimDialog_msg0", "Área de desenho" },
      { "dlgLimDialog_msg1", "Limites do desenho" },
      { "dlgLimDialog_msg2", "X inicial" },
      { "dlgLimDialog_msg3", "Y inicial" },
      { "dlgLimDialog_msg4", "Z inicial" },
      { "dlgLimDialog_msg5", "Largura" },
      { "dlgLimDialog_msg6", "Altura" },
      { "dlgLimDialog_msg7", "Profundidade" },
      { "dlgLimDialog_msg8", "Grade" },
      { "dlgLimDialog_msg9", "Fundo" },
      { "dlgLimDialog_msg10", "Limites correntes" },
      { "btnOk2", "OK" }, { "btnClose", "Fechar" },

      // Grid Dialog
      { "dlgGrid_msg1", "Grid" },
      { "dlgGrid_msg2", "Dimensões da grade" },
      { "dlgGrid_msg3", "Cor" },
      { "dlgGrid_msg4", "Largura" },
      { "dlgGrid_msg5", "Altura" },

      // Grid Settings Panel
      { "uiGridSettings", "Gride" },
      { "uiLimitsGridSettings", "Limites" },
      { "uiXinitialGridSettings", "X inicial" },
      { "uiYinitialGridSettings", "Y inicial" },
      { "uiHeightGridSettings", "Altura" },
      { "uiWidthGridSettings", "Largura" },
      { "uiDimensionsGridSettings", "Dimensões" },
      { "uiColorsGridSettings", "Cores" },
      { "uiBackGroundGridSettings", "Fundo" },
      { "uiBackGroundColorGridSettings", "Escolha a cor do fundo" },
      { "uiGridColorGridSettings", "Escolha a cor da grade" },

      // Face Settings Panel
      { "uiFillTypeFaceSettings", "Tipo de preench." },
      { "uiIntensityFaceSettings", "Intens." },
      { "uiColorFaceSettings", "Escolha a cor da face" },

      // File chooser
      { "fcSave", "Salvar" },
      { "fcExport", "Exportar" },
      { "fcTextFiles", "Arquivo texto" },
      { "fcFileExists01", "O arquivo" },
      { "fcFileExists02", "existe.\nDeseja sobrescrevê-lo?" },
      { "fcWarning", "Aviso" },
      { "fcError", "Erro" },
      { "fcErrorOccurred", "Ocorreu um erro ao salvar o arquivo." },

      // Notepad
      { "notepad01", "Bloco de notas" },
      { "notepad02", "Selecionar Tudo" },
      { "notepad03", "Localizar" },
      { "notepad04", "Localizar próxima" },
      { "notepad05", "Não foi possível localizar" },

      // END OF LOCALIZED KEY/VALUE PAIRS
  };
}
