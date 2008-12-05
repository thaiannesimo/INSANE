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

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JMenu;
import javax.swing.JPanel;
import javax.swing.JToolBar;
import javax.swing.WindowConstants;
import javax.swing.event.InternalFrameEvent;
import javax.swing.event.InternalFrameListener;

import br.ufmg.dees.insane.commons.InsaneProperties;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.CmdButton;
import br.ufmg.dees.insane.commons.view.CmdMenu;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InsaneInternalInterface;
import br.ufmg.dees.insane.drawingAreaJOGL.command.SelectMouseCommandJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.ui.rich.crossSection.controller.DiscreteCrossSectionController;
import br.ufmg.dees.insane.ui.rich.crossSection.model.DiscreteCrossSectionModel;
import br.ufmg.dees.insane.ui.rich.crossSection.view.DiscreteCrossSectionView;
import br.ufmg.dees.insane.ui.rich.crossSection.view.command.ChoseCrossSectionMaterialCommand;
import br.ufmg.dees.insane.ui.rich.crossSection.view.command.DiscreteCrossSectionPropertiesCommand;

/**
 * @author Débora Cordeiro
 * @since 2008
 */
public class InternalInterfaceDiscreteCrossSection extends InsaneInternalInterface {

	private static final long serialVersionUID = 1L;
	private Locale currentLocale;
	private ResourceBundle bundle;
	private IView view = new DiscreteCrossSectionView(this);
	private InsaneProperties properties = new InsaneProperties();
	private JPanel drawArea = new JPanel();
	private static JToolBar northtoolBar = new JToolBar();
	private static JToolBar toolBar = new JToolBar();
	private NumberFormat numberFormat;
	private DiscreteCrossSectionModel model;
	
	//menus
	private static JMenu menu = new JMenu("Discrete Cross Section");
	
	private static CmdMenu discreteCrossSectionPropertiesM = new CmdMenu();
	private static CmdMenu chooseMaterialsM = new CmdMenu();
	
	//buttons
	//get properties (through discretization) 
	private static CmdButton discreteCrossSectionPropertiesCommand = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/PerspectivePlate.gif")));
	//Chose material points material 
	private static CmdButton chooseCrossSectionMaterialCommand = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/PerspectivePlate.gif")));
	
	private static CmdButton selectButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Selection.gif")));
	//Commands
	private Command addCmdDisProp = new DiscreteCrossSectionPropertiesCommand(this);
	private Command addCmdCM = new ChoseCrossSectionMaterialCommand(this);
	private Command addCmdSel = new SelectMouseCommandJOGL(this);
	
	/**
	 * The Constructor method for this class.
   	 */ 
	public InternalInterfaceDiscreteCrossSection() {
		try {
			init();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	/**
	 * It's called by the constructor. <br>
	 * Sets Panels, components and provides a window listener.
	 */
	private void init() throws Exception {
		setUpFormat();
		this.setTitle("INSANE Discrete Cross Section " + InsaneProperties.getVersion());
		this.setFonts();
		this.setMaximizable(true);
		this.setClosable(true);
		this.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
		this.getContentPane().setLayout(new BorderLayout());

		this.drawArea.setLayout(new BorderLayout());
		this.drawArea.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
		this.drawArea.add(((IViewJOGL) view).getDrawingAreaJOGL(), BorderLayout.CENTER);
		this.getContentPane().add(drawArea, BorderLayout.CENTER);

		this.addInternalFrameListener(new IntFrameListner());
		this.setInitialInterface();
		((IViewJOGL) view).getControllerJOGL().init();
	}

	/**
	 * @param model the model to set
	 */
	public void setModel(DiscreteCrossSectionModel model) {

		this.setTitle("" + InsaneProperties.getVersion());
		this.setFonts();
		this.setMaximizable(true);
		this.setClosable(true);
		this.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
		this.getContentPane().setLayout(new BorderLayout());

		this.drawArea.setLayout(new BorderLayout());
		this.drawArea.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
		this.drawArea.add(((IViewJOGL) view).getDrawingAreaJOGL(), BorderLayout.CENTER);
		this.getContentPane().add(drawArea, BorderLayout.CENTER);

		((DiscreteCrossSectionController) ((IViewJOGL) view).getControllerJOGL()).setModel(model);

		// this.addInternalFrameListener(new IntFrameListner());
		this.setInitialInterface();
		((IViewJOGL) view).getControllerJOGL().init();
		(((IViewJOGL) view).getDrawingAreaJOGL()).setLimits(50, 50, 50);

		this.model = model;
	}

	/**
	 * @return the model
	 */
	public DiscreteCrossSectionModel getModel() {
		return model;
	}

	@Override
	public int getModule() {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public ArrayList<JToolBar> getEastToolBarList() {
		ArrayList<JToolBar> toolBars = new ArrayList<JToolBar>();

		return toolBars;
	}

	@Override
	public ArrayList<JMenu> getMenuList() {
		ArrayList<JMenu> menus = new ArrayList<JMenu>();
		
		menu.removeAll();
		
		menu.add(discreteCrossSectionPropertiesM);
		discreteCrossSectionPropertiesM.setCommand(addCmdDisProp);
		discreteCrossSectionPropertiesM.setText(bundle.getString("textDiscreteCrossSectionPropertiesM"));
		discreteCrossSectionPropertiesM.removeListeners();
		discreteCrossSectionPropertiesM.addActionListener(this);
		
		menu.add(chooseMaterialsM);
		chooseMaterialsM.setCommand(addCmdCM);
		chooseMaterialsM.setText(bundle.getString("textChooseCrossSectionMaterialsM"));
		chooseMaterialsM.removeListeners();
		chooseMaterialsM.addActionListener(this);
		
		menus.add(menu);
		return menus;
	}

	@Override
	public ArrayList<JToolBar> getNorthToolBarList() {
		ArrayList<JToolBar> tbs = new ArrayList<JToolBar>();

		northtoolBar.removeAll();
		northtoolBar.setFloatable(false);
		
		northtoolBar.add(discreteCrossSectionPropertiesCommand);
		setDimensionButtons(discreteCrossSectionPropertiesCommand);
		discreteCrossSectionPropertiesCommand.setToolTipText(bundle.getString("toolTipDiscreteCrossSectionproperties"));
		discreteCrossSectionPropertiesCommand.setCommand(addCmdDisProp);
		discreteCrossSectionPropertiesCommand.removeListeners();
		discreteCrossSectionPropertiesCommand.addActionListener(this);
		
		northtoolBar.add(chooseCrossSectionMaterialCommand);
		setDimensionButtons(chooseCrossSectionMaterialCommand);
		chooseCrossSectionMaterialCommand.setToolTipText(bundle.getString("textChooseCrossSectionMaterialsM"));
		chooseCrossSectionMaterialCommand.setCommand(addCmdCM);
		chooseCrossSectionMaterialCommand.removeListeners();
		chooseCrossSectionMaterialCommand.addActionListener(this);

		tbs.add(northtoolBar);
		return tbs;
	}

	@Override
	public ArrayList<JToolBar> getWestToolBarList() {
		ArrayList<JToolBar> tbs = new ArrayList<JToolBar>();

		toolBar.removeAll();
		toolBar.setFloatable(true);

		toolBar.add(selectButton);
		setDimensionButtons(selectButton);
		selectButton.setToolTipText("Select");
		selectButton.setCommand(addCmdSel);
		selectButton.removeListeners();
		selectButton.addActionListener(this);

		tbs.add(toolBar);
		return tbs;
	}

	private void setUpFormat() {
		numberFormat = NumberFormat.getNumberInstance(Locale.UK);
		numberFormat.setMaximumFractionDigits(0);
	}

	class IntFrameListner implements InternalFrameListener {

		public void internalFrameOpened(InternalFrameEvent e) {

		}

		public void internalFrameClosing(InternalFrameEvent e) {

		}

		public void internalFrameClosed(InternalFrameEvent e) {

		}

		public void internalFrameIconified(InternalFrameEvent e) {

		}

		public void internalFrameDeiconified(InternalFrameEvent e) {

		}

		public void internalFrameActivated(InternalFrameEvent e) {

		}

		public void internalFrameDeactivated(InternalFrameEvent e) {

		}

	}

	public IView getView() {
		return view;
	}

	public void setView(IView viewGL) {
		this.view = viewGL;
	}

	@Override
	public void setInitialInterface() {
		// TODO Auto-generated method stub

	}

	@Override
	public void setStateUndoRedo() {
		// TODO Auto-generated method stub

	}
	
	/** {@inheritDoc} */
	public void setAllLabels(Locale currentLoc) {
		this.currentLocale = currentLoc;
		bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichCrossSection", currentLocale);
		
		this.setTitle(bundle.getString("INSANEDiscreteCrossSectionTitle") + InsaneProperties.getVersion());
		
		menu.setText(bundle.getString("menuDiscreteCrossSection"));
			

	}

	/**
	 * Sets the Status Bar message.
	 * @param str The text to be shown
	 */
	public void setMessage(String str) {
		// this.messageField.setText(str);
	}

	/**
	 * Sets the Status Bar coord text.
	 * @param x The first "X" coordinate.
	 * @param y The second "Y" coordinate.
	 */
	public void setCoord(String x, String y) {
		InsaneInterface owner = ((InsaneInterface) this.getOwner());
		owner.setCoord("", "", "");
	}

	/** Sets the StateButtons of this Interface. */
	public void setStateButtons() {
		InsaneInterface frame = (InsaneInterface) this.getOwner();
		frame.getStatusBar().enableStateButtons();
		frame.getStatusBar().setStateButtons();

		frame.getStatusBar().getGridButton().setEnabled(true);
		frame.getStatusBar().getGridButton().setSelected(false);

		frame.getStatusBar().getSnapButton().setEnabled(false);
		frame.getStatusBar().getSnapButton().setSelected(false);

		frame.getStatusBar().getKeyBoardButton().setEnabled(false);
		frame.getStatusBar().getKeyBoardButton().setSelected(false);
	}
	
	private void setDimensionButtons(CmdButton btn) {
		Dimension dim = new Dimension(40, 30);
		btn.setSize(dim);
		btn.setPreferredSize(dim);
		btn.setMinimumSize(dim);
		btn.setMaximumSize(dim);
	}

}