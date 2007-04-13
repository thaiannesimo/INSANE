/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2006
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 *
 * Author's email :     insane@dees.ufmg.br
 * Author's Website :   http://www.dees.ufmg.br/insane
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
 *
 */

package br.ufmg.dees.insane.ui.rich.full.view.command;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Locale;
import java.util.Properties;
import java.util.ResourceBundle;

import javax.swing.JFrame;
import javax.swing.UIManager;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.ui.rich.full.view.InsaneInterface;

/**
 *
 * @author Fonseca, Flavio & Pitangueira, Roque
 * @since March 2006
 */
public class SetToPortugueseCommand implements Command {
	
	private InsaneInterface parent;
	
//	*****************************************************************************
	
	/** Creates new settingCommand */
	public SetToPortugueseCommand(JFrame parent) {
		this.parent = (InsaneInterface)parent;
	}
	
//	*****************************************************************************
	
	public void execute() {
		parent.setLocale(new Locale("pt", "", ""));
		parent.setAllLabels();
		this.updateUI();
		this.savePropertiesFile();
		parent.addOutputText("Idioma alterado para o portugu\u00EAs.");
	}
	
//	*****************************************************************************
	
	public void undo() {
	}
	
//	*****************************************************************************
	
	public void redo() {
	}
	
//	*****************************************************************************
	
	public void updateUI(){
		
		UIManager.put("ColorChooser.sampleText","Texto Exemplo");
		UIManager.put("ColorChooser.swatchesNameText","Escolher");
		UIManager.put("ColorChooser.resetText", "Restaurar");
		UIManager.put("ColorChooser.previewText", "Pr\u00e9-Visualizar");
		UIManager.put("ColorChooser.cancelText", "Cancelar");
		UIManager.put("ColorChooser.swatchesRecentText", "Recentes:");
		UIManager.put("ColorChooser.rgbBlueText", "Azul");
		UIManager.put("ColorChooser.rgbGreenText", "Verde");
		UIManager.put("ColorChooser.rgbRedText", "Vermelho");
		//OptionPane
		UIManager.put("OptionPane.cancelButtonText", "Cancelar");
		UIManager.put("OptionPane.noButtonText", "N\u00e3o");
		UIManager.put("OptionPane.okButtonText", "OK");
		UIManager.put("OptionPane.yesButtonText", "Sim");
		//FileChooser
		UIManager.put("FileChooser.acceptAllFileFilterText", "Todos os Arquivos (*.*)");
		UIManager.put("FileChooser.cancelButtonText", "Cancelar");
		UIManager.put("FileChooser.cancelButtonToolTipText", "Abortar di\u00e1logo de escolha de arquivos");
		UIManager.put("FileChooser.detailsViewButtonAccessibleName", "Detalhes");
		UIManager.put("FileChooser.detailsViewButtonToolTipText", "Detalhes");
		UIManager.put("FileChooser.directoryDescriptionText", "Diret\u00f3rio");
		UIManager.put("FileChooser.fileDescriptionText", "Arquivo Gen\u00e9rico");
		UIManager.put("FileChooser.fileNameLabelText", "Nome do Arquivo:");
		UIManager.put("FileChooser.filesOfTypeLabelText", "Arquivos do tipo:");
		UIManager.put("FileChooser.helpButtonText", "Ajuda");
		UIManager.put("FileChooser.helpButtonToolTipText", "Ajuda do di\u00e1logo de escolha de arquivo");
		UIManager.put("FileChooser.homeFolderAccessibleName", "Home");
		UIManager.put("FileChooser.homeFolderToolTipText", "Home");
		UIManager.put("FileChooser.listViewButtonAccessibleName", "Listar");
		UIManager.put("FileChooser.listViewButtonToolTipText", "Listar");
		UIManager.put("FileChooser.lookInLabelText", "Procurar em:");
		UIManager.put("FileChooser.saveInLabelText", "Salvar em:");
		UIManager.put("FileChooser.newFolderAccessibleNam", "Nova Pasta");
		UIManager.put("FileChooser.newFolderErrorText", "Erro ao criar nova pasta:");
		UIManager.put("FileChooser.newFolderToolTipText", "Criar Nova Pasta");
		UIManager.put("FileChooser.openButtonText", "Abrir");
		UIManager.put("FileChooser.openButtonToolTipText", "Abrir arquivo selecionado");
		UIManager.put("FileChooser.saveButtonText", "Salvar");
		UIManager.put("FileChooser.saveButtonToolTipText", "Salvar arquivo selecionado");
		UIManager.put("FileChooser.updateButtonText", "Atualizar");
		UIManager.put("FileChooser.updateButtonToolTipText", "Atualizar lista de diret\u00f3rios");
		UIManager.put("FileChooser.upFolderAccessibleName", "Acima");
		UIManager.put("FileChooser.upFolderToolTipText", "Um n\u00edvel acima");
		
	}
	
//	*****************************************************************************
	
	public void savePropertiesFile() {
		try { 
			String userPath = System.getProperty("user.home");
			File insanePath = new File(userPath, ".insane");
			if (!insanePath.exists())
				insanePath.mkdir();
			Properties properties = new Properties();
			properties.setProperty("language", "portuguese");
			File propertiesFile = new File(insanePath, "Insane.properties");
			properties.store(new FileOutputStream(propertiesFile), "#Insane properties file");
		} catch (IOException e) {
			ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.InsaneLangPack-ui-rich-full", parent.getLocale());
			parent.addOutputText(bundle.getString("cmSavingFile"));
		}
	}
	
//	*****************************************************************************
}
