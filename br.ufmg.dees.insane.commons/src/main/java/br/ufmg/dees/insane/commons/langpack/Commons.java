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
 * br.dees.ufmg.insane.commons<br>
 * Default (English) version.
 * 
 * @author Flavio Fonseca
 * @since April 2007
 */
public class Commons extends ListResourceBundle {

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
      { "gLoading", "Loading" },
      { "gClear", "Clear" },
      { "gHistory", "History" },
      { "gCmdHistory", "Command History" },
      { "gVersion", "Version" },

      // About text
      { "about1", "INSANE is brought to you by" },
      { "about2", "The INSANE team" },
      { "about3", "For comments, feedback and bug reports," },
      { "about4", "please send a mail to" },
      { "about5", "For their financial support, we'd like to thank" },
      { "about6", "We'd also like to thank the users for their" },
      { "about7", "help in testing and improving this program." },
      { "about8", "Brazil" },

      // Months names
      { "month1", "January" },
      { "month2", "February" },
      { "month3", "March" },
      { "month4", "April" },
      { "month5", "May" },
      { "month6", "June" },
      { "month7", "July" },
      { "month8", "August" },
      { "month9", "September" },
      { "month10", "October" },
      { "month11", "November" },
      { "month12", "December" },

      // ------------------------------------------------------------------------------
      // Commands
      // ------------------------------------------------------------------------------

      { "cmdZoomWindow_msg1", "Zoom Window: specify a corner..." },
      { "cmdZoomWindow_msg2", "Zoom Window: specify another corner." },
      { "cmdZoomIn", "Zoom in." },
      { "cmdZoomOut", "Zoom out." },
      { "cmdZoomAll", "Zoom all." },
      { "cmdZoomExtents", "Zoom extents." },
      { "cmdZoomPrevious", "Zoom previous." },
      { "cmdPan", "Pan: click and drag..." },
      { "cmdRedraw", "Redraw. \nCommand:" },
      { "cmdCancel", "Command:" },

      // ------------------------------------------------------------------------------
      // Buttons
      // ------------------------------------------------------------------------------

      { "btnOk", "Ok" },
      { "btnCancel", "Cancel" },
      { "btnApply", "Apply" },
      { "btnCaptureLimits", "Capture" },
      { "btnBackgroundChoose", "Choose" },
      { "btnGridColorChoose", "Choose" },

      // ------------------------------------------------------------------------------
      // Settings Dialog
      // ------------------------------------------------------------------------------

      // Settings Dialog
      { "uiSettingsDialog", "Settings dialog" },

      // Label Settings Panel
      { "uilabelLabelSettings", "Label" },
      { "uiFontLabelSettings", "Font" },
      { "uiSizeLabelSettings", "Size" },
      { "uiPlainLabelSettings", "Plain" },
      { "uiBoldLabelSettings", "Bold" },
      { "uiItalicLabelSettings", "Italic" },
      { "uiLabelOnLabelSettings", "Label On" },
      { "uiColorLabelSettings", "Color" },
      { "uiChooseLabelColorLabelSettings", "Choose label's color" },

      // Mark Settings Panel
      { "uiMarkTypeSettings", "Mark type" },
      { "uiChooseMarkColorSettings", "Choose mark's color" },

      // Axis XYZ Settings Panel
      { "uiAxisXYZSettings", "Axis XYZ" },
      { "uiFeaturesAxisXYZSettings", "Features" },
      { "uiVisibleAxisXYZSettings", "Visible" },
      { "uiSizeAxisXYZSettings", "Size" },
      { "uiPositionAxisXYZSettings", "Position" },
      { "uiAtModelAxisXYZSettings", "At model's baricenter" },

      // LimitsSetting Dialog
      { "dlgLimDialog_msg0", "Drawing area" },
      { "dlgLimDialog_msg1", "Limits of the drawing" },
      { "dlgLimDialog_msg2", "X start" },
      { "dlgLimDialog_msg3", "Y start" },
      { "dlgLimDialog_msg4", "Z start" },
      { "dlgLimDialog_msg5", "Width" },
      { "dlgLimDialog_msg6", "Height" },
      { "dlgLimDialog_msg7", "Depht" },
      { "dlgLimDialog_msg8", "Grid" },
      { "dlgLimDialog_msg9", "Background" },
      { "dlgLimDialog_msg10", "Current limits" },
      { "btnOk2", "OK" },
      { "btnClose", "Close" },

      // Grid Dialog
      { "dlgGrid_msg1", "Grid" },
      { "dlgGrid_msg2", "Grid dimension" },
      { "dlgGrid_msg3", "Color" },
      { "dlgGrid_msg4", "Width" },
      { "dlgGrid_msg5", "Height" },

      // Grid Settings Panel
      { "uiGridSettings", "Grid" },
      { "uiLimitsGridSettings", "Limits" },
      { "uiXinitialGridSettings", "X initial" },
      { "uiYinitialGridSettings", "Y initial" },
      { "uiHeightGridSettings", "Height" },
      { "uiWidthGridSettings", "Width" },
      { "uiDimensionsGridSettings", "Dimensions" },
      { "uiColorsGridSettings", "Colors" },
      { "uiBackGroundGridSettings", "Background" },
      { "uiBackGroundColorGridSettings", "Choose background color" },
      { "uiGridColorGridSettings", "Choose grid's color" },

      // Face Settings Panel
      { "uiFillTypeFaceSettings", "Fill type" },
      { "uiIntensityFaceSettings", "Intensity" },
      { "uiColorFaceSettings", "Choose face's color" },

      // File chooser
      { "fcSave", "Save" },
      { "fcExport", "Export" },
      { "fcTextFiles", "Text File" },
      { "fcFileExists01", "File" },
      { "fcFileExists02", "exists.\nDo you want to replace it?" },
      { "fcWarning", "Warning" }, { "fcError", "Error" },
      { "fcErrorOccurred", "An error has occurred while saving file." },

      // Notepad
      { "notepad01", "Notepad" },
      { "notepad02", "Select all" },
      { "notepad03", "Find" },
      { "notepad04", "Find next" },
      { "notepad05", "Couldn't find" },

      // END OF LOCALIZED KEY/VALUE PAIRS
  };
}
