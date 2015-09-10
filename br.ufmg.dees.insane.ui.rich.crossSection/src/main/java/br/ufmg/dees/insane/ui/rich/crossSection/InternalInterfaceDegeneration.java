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
package br.ufmg.dees.insane.ui.rich.crossSection;

import java.awt.Dimension;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Locale;

import javax.swing.ImageIcon;
import javax.swing.JMenu;
import javax.swing.JToolBar;
import javax.swing.KeyStroke;

import br.ufmg.dees.insane.commons.CmdButton;
import br.ufmg.dees.insane.commons.CmdMenu;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.LoadXmlCommand;
import br.ufmg.dees.insane.commons.command.SaveAsXmlCommand;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.jogl.DrawingAreaJOGL;
import br.ufmg.dees.insane.ui.rich.crossSection.view.command.DrawCBeamCommand2;
import br.ufmg.dees.insane.ui.rich.crossSection.view.command.DrawLBeamCommand2;
import br.ufmg.dees.insane.ui.rich.crossSection.view.command.DrawTBeamCommand2;
import br.ufmg.dees.insane.ui.rich.crossSection.view.command.DrawUniversalBeamCommand2;
import br.ufmg.dees.insane.ui.rich.geo.PlaneInternalInterfaceGeo;
import br.ufmg.dees.insane.ui.rich.geo.view.GeoJOGLView;
import br.ufmg.dees.insane.ui.rich.geo.view.command.SaveFileGeoCommand;

/**
 * The Internal Interface CrossSection.
 * @author Penna, Samuel & Cordeiro, Debora; Edited: Procopio, Carlos & Amorim, Maria & Sales, Gabriel;
 * @since 02/07/2015
 */
public class InternalInterfaceDegeneration extends PlaneInternalInterfaceGeo {

	private static final long serialVersionUID = 1L;
	
	//Menu Draw Beam
	private static JMenu menuDrawB = new JMenu();
	
	private static CmdMenu drawUniversalBeamM = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/CrossSection16.gif")));
	private static CmdMenu drawTBeamM = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/CrossSectionT.gif")));
	private static CmdMenu drawLBeamM = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/CrossSectionL.gif")));
	private static CmdMenu drawCBeamM = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/CrossSectionC.gif")));
	
	//Draw Tool Bar Beam
	private static JToolBar drawBToolBar = new JToolBar();
		
	private static CmdButton drawUniversalBeamCommand = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/CrossSection16.gif")));
	private static CmdButton drawTBeamCommand = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/CrossSectionT.gif")));
	private static CmdButton drawLBeamCommand = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/CrossSectionL.gif")));
	private static CmdButton drawCBeamCommand = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/CrossSectionC.gif")));
	
	//XML Tool Bar
	private static JToolBar xmlToolBar = new JToolBar();
	
	private static CmdButton saveAsXmlCommand = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Save16.gif")));
	private static CmdButton loadXmlCommand = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Open16.gif")));
	
	//Command Draw Beam
	private Command addCmdIbeam = new DrawUniversalBeamCommand2(this);
	private Command addCmdTbeam = new DrawTBeamCommand2(this);
	private Command addCmdLbeam = new DrawLBeamCommand2(this);
	private Command addCmdCbeam = new DrawCBeamCommand2(this);

	
	//Command Save As Xml
	private Command addCmdSaveXml = new SaveAsXmlCommand(this);
	private Command addCmdLoadXml = new LoadXmlCommand(this);	
	
	
	/** {@inheritDoc} */
	public ArrayList<JMenu> getMenuList() {
		ArrayList<JMenu> menus = new ArrayList<JMenu>();
		menus = super.getMenuList();
		menus.add(getMenuDrawB());
		
		((DrawingAreaJOGL) ((GeoJOGLView) this.getView()).getDrawingAreaJOGL()).removeAllCommands();
		this.setStateButtons();
		
		return menus;
	}
	/**
	 * Makes the Draw Beam menu with its components.
	 * @return menuDrawB
	 */
	private JMenu getMenuDrawB() {
				
		menuDrawB.add(drawUniversalBeamM);
		drawUniversalBeamM.setCommand(addCmdIbeam);
		drawUniversalBeamM.removeListeners();
		drawUniversalBeamM.addActionListener(this);
		drawUniversalBeamM.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_U, InputEvent.SHIFT_MASK));
				
		menuDrawB.add(drawTBeamM);
		drawTBeamM.setCommand(addCmdTbeam);
		drawTBeamM.removeListeners();
		drawTBeamM.addActionListener(this);
		drawTBeamM.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_T, InputEvent.SHIFT_MASK));

		menuDrawB.add(drawLBeamM);
		drawLBeamM.setCommand(addCmdLbeam);
		drawLBeamM.removeListeners();
		drawLBeamM.addActionListener(this);
		drawLBeamM.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_L, InputEvent.SHIFT_MASK));
		
		menuDrawB.add(drawCBeamM);
		drawCBeamM.setCommand(addCmdCbeam);
		drawCBeamM.removeListeners();
		drawCBeamM.addActionListener(this);
		drawCBeamM.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_C, InputEvent.SHIFT_MASK));
		
		menuDrawB.addSeparator();
		
		return menuDrawB;
	}
	
	/** {@inheritDoc} */
	public ArrayList<JToolBar> getNorthToolBarList() {
		ArrayList<JToolBar> tbs = super.getNorthToolBarList();
		tbs.add(getToolBarDrawB());
//		tbs.add(getToolBarXml());
		return tbs;
	}
	
	/**
	 * Makes the ToolBar Draw Beam with its components.
	 * @return drawBToolBar
	 */
	private JToolBar getToolBarDrawB() {
		drawBToolBar.removeAll();
		drawBToolBar.setFloatable(true);
	
	drawBToolBar.removeAll();
	drawBToolBar.setFloatable(true);
	
	drawBToolBar.add(drawUniversalBeamCommand);
	setDimensionButtons(drawUniversalBeamCommand);
	drawUniversalBeamCommand.setCommand(addCmdIbeam);
	drawUniversalBeamCommand.removeListeners();
	drawUniversalBeamCommand.addActionListener(this);

	drawBToolBar.add(drawTBeamCommand);
	setDimensionButtons(drawTBeamCommand);
	drawTBeamCommand.setCommand(addCmdTbeam);
	drawTBeamCommand.removeListeners();
	drawTBeamCommand.addActionListener(this);

	drawBToolBar.add(drawLBeamCommand);
	setDimensionButtons(drawLBeamCommand);
	drawLBeamCommand.setCommand(addCmdLbeam);
	drawLBeamCommand.removeListeners();
	drawLBeamCommand.addActionListener(this);

	drawBToolBar.add(drawCBeamCommand);
	setDimensionButtons(drawCBeamCommand);
	drawCBeamCommand.setCommand(addCmdCbeam);
	drawCBeamCommand.removeListeners();
	drawCBeamCommand.addActionListener(this);
	
	return drawBToolBar;
	}
	
	/**
	 * Makes the ToolBar Xml with its components.
	 * @return XmlToolBar
	 */	
	//Get Xml Tool Bar
//	private JToolBar getToolBarXml() {
//		xmlToolBar.removeAll();
//		xmlToolBar.setFloatable(true);
//		
//		xmlToolBar.add(saveAsXmlCommand);
//		setDimensionButtons(saveAsXmlCommand);
//		saveAsXmlCommand.setCommand(addCmdSaveXml);
//		saveAsXmlCommand.removeListeners();
//		saveAsXmlCommand.addActionListener(this);	
//		
//		xmlToolBar.add(loadXmlCommand);
//		setDimensionButtons(loadXmlCommand);
//		loadXmlCommand.setCommand(addCmdLoadXml);
//		loadXmlCommand.removeListeners();
//		loadXmlCommand.addActionListener(this);	
//		
//		return xmlToolBar;
//	}
	
	/** {@inheritDoc} */
	public void setAllLabels(Locale currentLoc) {
		super.setAllLabels(currentLoc);
		//this.currentLocale = super.currentLocale;
		//ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", currentLocale);
		
		this.setTitle("Cross Section: " + this.getModelName());
		
		//Menu Draw Beam
		menuDrawB.setText("Draw Beam");
		drawBToolBar.setName("Draw Beam");
		drawUniversalBeamM.setText("Draw Universal Beam");
		drawTBeamM.setText("Draw T Beam");
		drawLBeamM.setText("Draw L Beam");
		drawCBeamM.setText("Draw C Beam");
		
		//Tool Bar Draw Beam
		drawUniversalBeamCommand.setToolTipText("Universal Beam");
		drawTBeamCommand.setToolTipText("T Beam");
		drawCBeamCommand.setToolTipText("C Beam");
		drawLBeamCommand.setToolTipText("L Beam");
		
		//Tool Bar Xml
		saveAsXmlCommand.setToolTipText("Save as Xml");
		loadXmlCommand.setToolTipText("Load Xml File");

	}
	
	/** Sets the StateButtons of this Interface. */
	

		

	private void setStateButtons() {
		
		InsaneInterface frame = (InsaneInterface) this.getOwner();
//		if (module == InsaneConstants.MODULE_NONE) {
		
		frame.getStatusBar().enableStateButtons();
		frame.getStatusBar().setStateButtons();

		frame.getStatusBar().getGridButton().setEnabled(true);	// REVISAO: false --> true
		frame.getStatusBar().getGridButton().setSelected(false);

		frame.getStatusBar().getSnapButton().setEnabled(true);	// REVISAO: false --> true
		frame.getStatusBar().getSnapButton().setSelected(false);

		frame.getStatusBar().getKeyBoardButton().setEnabled(true);
		frame.getStatusBar().getKeyBoardButton().setSelected(false);

		frame.getStatusBar().getMeshBtn().setEnabled(false);
		frame.getStatusBar().getMeshBtn().setSelected(false);
		}
	
	
	/** 
	 * This method sets the button's dimensions.
	 * @param btn the CdmButton
	 */
	private void setDimensionButtons(CmdButton btn) {
		Dimension dim = new Dimension(30, 30);
		btn.setSize(dim);
		btn.setPreferredSize(dim);
		btn.setMinimumSize(dim);
		btn.setMaximumSize(dim);
	}
} // end of this class
