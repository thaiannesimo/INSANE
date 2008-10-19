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
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;

import javax.media.opengl.GLJPanel;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JMenu;
import javax.swing.JPanel;
import javax.swing.JToolBar;
import javax.swing.WindowConstants;
import javax.swing.event.InternalFrameEvent;
import javax.swing.event.InternalFrameListener;

import br.ufmg.dees.insane.commons.InsaneConstants;
import br.ufmg.dees.insane.commons.InsaneProperties;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.CommandHolder;
import br.ufmg.dees.insane.commons.view.CmdButton;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InsaneInternalInterface;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.ui.rich.crossSection.view.CrossSectionView;
import br.ufmg.dees.insane.ui.rich.crossSection.view.command.ChangeColorCommand;
import br.ufmg.dees.insane.ui.rich.crossSection.view.command.CrossSectionPropertiesCommand;
import br.ufmg.dees.insane.ui.rich.crossSection.view.command.DiscretizeCrossSectionCommand;
import br.ufmg.dees.insane.ui.rich.crossSection.view.command.DrawCBeamCommand;
import br.ufmg.dees.insane.ui.rich.crossSection.view.command.DrawCircleCommand;
import br.ufmg.dees.insane.ui.rich.crossSection.view.command.DrawLBeamCommand;
import br.ufmg.dees.insane.ui.rich.crossSection.view.command.DrawPolygonCommand;
import br.ufmg.dees.insane.ui.rich.crossSection.view.command.DrawRectangleCommand;
import br.ufmg.dees.insane.ui.rich.crossSection.view.command.DrawTBeamCommand;
import br.ufmg.dees.insane.ui.rich.crossSection.view.command.DrawUniversalBeamCommand;
import br.ufmg.dees.insane.ui.rich.crossSection.view.command.FitLimitsCommand;
import br.ufmg.dees.insane.ui.rich.crossSection.view.command.SetLimitsCommand;

/**
 * @author Penna, Samuel
 * @since 29/05/2007
 *
 */
public class InternalInterfaceCrossSection extends InsaneInternalInterface implements InternalFrameListener {

	private static final long serialVersionUID = 1L;

	private Locale currentLocale;
	private IView view = new CrossSectionView(this);
	private InsaneProperties properties = new InsaneProperties();
	private NumberFormat numberFormat;
	private GLJPanel drawArea = new GLJPanel();
	//private ArrayList<Command> undoList = new ArrayList<Command>();
	private static JToolBar northtoolBar = new JToolBar();
	private static JToolBar toolBar = new JToolBar();

	//undo
	//private static CmdButton undoButton = new CmdButton("U");
	//private Command undoCmd = new UndoCommand(this.getOwner());

	//change color
	private static CmdButton changeColor = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Colors16.gif")));
	private Command addCmdC = new ChangeColorCommand(this);

	//set limits
	private static CmdButton setLimitsCommand = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/PerspectivePlate.gif")));
	private Command addCmdL = new SetLimitsCommand(this);

	//fit
	private static CmdButton fitLimitisCommand = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/PerspectivePlate.gif")));
	private Command addCmdF = new FitLimitsCommand(this);

	//get properties
	private static CmdButton crossSectionPropertiesCommand = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/PerspectivePlate.gif")));
	private Command addCmdProp = new CrossSectionPropertiesCommand(this);

	//discretize
	private static CmdButton DiscretizeCrossSectionCommand = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/PerspectivePlate.gif")));
	private Command addCmdD = new DiscretizeCrossSectionCommand(this);

	//draw rectangle
	private static CmdButton drawRectangleCommand = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Rectangle.gif")));
	private Command addCmdR = new DrawRectangleCommand(this);

	//draw polygon
	private static CmdButton drawPolygonCommand = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Rectangle.gif")));
	private Command addCmdP = new DrawPolygonCommand(this);

	//draw circle
	private static CmdButton drawCircleCommand = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/CircleS16.gif")));
	private Command addCmdCircle = new DrawCircleCommand(this);

	//draw universal beam (I-beam)
	private static CmdButton drawUniversalBeamCommand = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/CrossSection16.gif")));
	private Command addCmdIbeam = new DrawUniversalBeamCommand(this);

	//draw T-beam
	private static CmdButton drawTBeamCommand = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/CrossSection16.gif")));
	private Command addCmdTbeam = new DrawTBeamCommand(this);

	//draw L-beam
	private static CmdButton drawLBeamCommand = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/CrossSection16.gif")));
	private Command addCmdLbeam = new DrawLBeamCommand(this);

	//draw C-beam
	private static CmdButton drawCBeamCommand = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/CrossSection16.gif")));
	private Command addCmdCbeam = new DrawCBeamCommand(this);

	public InternalInterfaceCrossSection() {
		try {
			init();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	/**
	 *  It's called by the constructor. <br>
	 *  Sets Panels, components and provides a window listener.
	 */
	private void init() throws Exception {
		setUpFormat();
		this.setFonts();
		this.setTitle("INSANE Cross Section " + InsaneProperties.getVersion());
		this.setMaximizable(true);
		this.setClosable(true);
		this.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
		this.getContentPane().setLayout(new BorderLayout());

		this.drawArea.setLayout(new GridLayout());
		this.drawArea.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
		this.drawArea.add(((IViewJOGL) this.view).getDrawingAreaJOGL(), BorderLayout.CENTER);
		this.getContentPane().add(drawArea, BorderLayout.CENTER);
		this.addInternalFrameListener(this);
		this.setInitialInterface();

		((IViewJOGL) this.view).getControllerJOGL().init();
		((IViewJOGL) this.view).getViewStateJOGL().setLimits(((IViewJOGL) this.view).getViewStateJOGL().getWidth(), ((IViewJOGL) this.view).getViewStateJOGL().getHeight(), ((IViewJOGL) this.view).getViewStateJOGL().getDepth());
		((IViewJOGL) this.view).getDrawingAreaJOGL().setLimits(((IViewJOGL) this.view).getViewStateJOGL().getWidth(), ((IViewJOGL) this.view).getViewStateJOGL().getHeight(), ((IViewJOGL) this.view).getViewStateJOGL().getDepth());

	}

	@Override
	public int getModule() {
		return InsaneConstants.MODULE_PROCESSOR;
	}

	/** Returns the properties.
	 *@return The properties.
	 */
	public InsaneProperties getProperties() {
		return properties;
	}

	@Override
	public ArrayList<JMenu> getMenuList() {
		ArrayList<JMenu> menus = new ArrayList<JMenu>();

		return menus;
	}

	@Override
	public ArrayList<JToolBar> getNorthToolBarList() {
		//Setting tools
		ArrayList<JToolBar> tbs = new ArrayList<JToolBar>();

		northtoolBar.removeAll();
		northtoolBar.setFloatable(false);

		//		northtoolBar.add(undoButton);
		//		setDimensionButtons(undoButton);
		//		undoButton.setToolTipText("Undo");
		//		undoButton.setCommand(((InsaneInterface) this.getOwner()).getUndoCmd());
		//		undoButton.removeListeners();
		//		undoButton.addActionListener(this);

		northtoolBar.add(setLimitsCommand);
		setDimensionButtons(setLimitsCommand);
		setLimitsCommand.setToolTipText("Sets Limits");
		setLimitsCommand.setCommand(addCmdL);
		setLimitsCommand.removeListeners();
		setLimitsCommand.addActionListener(this);

		northtoolBar.add(fitLimitisCommand);
		setDimensionButtons(fitLimitisCommand);
		fitLimitisCommand.setToolTipText("Fits Limits");
		fitLimitisCommand.setCommand(addCmdF);
		fitLimitisCommand.removeListeners();
		fitLimitisCommand.addActionListener(this);

		northtoolBar.add(crossSectionPropertiesCommand);
		setDimensionButtons(crossSectionPropertiesCommand);
		crossSectionPropertiesCommand.setToolTipText("Gives the cross section properties");
		crossSectionPropertiesCommand.setCommand(addCmdProp);
		crossSectionPropertiesCommand.removeListeners();
		crossSectionPropertiesCommand.addActionListener(this);

		northtoolBar.add(DiscretizeCrossSectionCommand);
		setDimensionButtons(DiscretizeCrossSectionCommand);
		DiscretizeCrossSectionCommand.setToolTipText("Discretizes the cross section");
		DiscretizeCrossSectionCommand.setCommand(addCmdD);
		DiscretizeCrossSectionCommand.removeListeners();
		DiscretizeCrossSectionCommand.addActionListener(this);

		tbs.add(northtoolBar);
		return tbs;
	}

	@Override
	public ArrayList<JToolBar> getEastToolBarList() {
		ArrayList<JToolBar> tbs = new ArrayList<JToolBar>();

		toolBar.removeAll();
		toolBar.setFloatable(false);

		toolBar.add(drawRectangleCommand);
		setDimensionButtons(drawRectangleCommand);
		drawRectangleCommand.setToolTipText("Draws Rectangle");
		drawRectangleCommand.setCommand(addCmdR);
		drawRectangleCommand.removeListeners();
		drawRectangleCommand.addActionListener(this);

		toolBar.add(drawPolygonCommand);
		setDimensionButtons(drawPolygonCommand);
		drawPolygonCommand.setToolTipText("Draws Polygon");
		drawPolygonCommand.setCommand(addCmdP);
		drawPolygonCommand.removeListeners();
		drawPolygonCommand.addActionListener(this);

		toolBar.add(drawCircleCommand);
		setDimensionButtons(drawCircleCommand);
		drawCircleCommand.setToolTipText("Draws Circle");
		drawCircleCommand.setCommand(addCmdCircle);
		drawCircleCommand.removeListeners();
		drawCircleCommand.addActionListener(this);

		toolBar.add(changeColor);
		setDimensionButtons(changeColor);
		changeColor.setToolTipText("Changes Color");
		changeColor.setCommand(addCmdC);
		changeColor.removeListeners();
		changeColor.addActionListener(this);

		toolBar.add(drawUniversalBeamCommand);
		setDimensionButtons(drawUniversalBeamCommand);
		drawUniversalBeamCommand.setToolTipText("Draws Universal Beam");
		drawUniversalBeamCommand.setCommand(addCmdIbeam);
		drawUniversalBeamCommand.removeListeners();
		drawUniversalBeamCommand.addActionListener(this);

		toolBar.add(drawTBeamCommand);
		setDimensionButtons(drawTBeamCommand);
		drawTBeamCommand.setToolTipText("Draws T-Beam");
		drawTBeamCommand.setCommand(addCmdTbeam);
		drawTBeamCommand.removeListeners();
		drawTBeamCommand.addActionListener(this);

		toolBar.add(drawLBeamCommand);
		setDimensionButtons(drawLBeamCommand);
		drawLBeamCommand.setToolTipText("Draws L-Beam");
		drawLBeamCommand.setCommand(addCmdLbeam);
		drawLBeamCommand.removeListeners();
		drawLBeamCommand.addActionListener(this);

		toolBar.add(drawCBeamCommand);
		setDimensionButtons(drawCBeamCommand);
		drawCBeamCommand.setToolTipText("Draws C-Beam");
		drawCBeamCommand.setCommand(addCmdCbeam);
		drawCBeamCommand.removeListeners();
		drawCBeamCommand.addActionListener(this);

		tbs.add(toolBar);
		return tbs;
	}

	@Override
	public ArrayList<JToolBar> getWestToolBarList() {
		ArrayList<JToolBar> tbs = new ArrayList<JToolBar>();

		return tbs;
	}

	@Override
	public void setInitialInterface() {

	}

	public void setAllLabels(Locale arg0) {

	}

	/** Adds a Command to the undoList.
	 * @param cmd a the desired command
	 **/
	public void addToUndo(Command cmd) {

	}

	/** Adds a Command to the redoList.
	 * @param cmd a the desired command
	 */
	public void addToRedo(Command cmd) {

	}

	/** Disables the redo command.*/
	public void nothingToRedo() {

	}

	/** Disables the undo command.*/
	public void nothingToUndo() {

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

	/**
	 * Sets the Status Bar message.
	 * @param str The text to be shown
	 */
	public void setMessage(String str) {
		//	this.messageField.setText(str);
	}

	/**
	 * Sets the number formatter
	 */
	private void setUpFormat() {
		numberFormat = NumberFormat.getNumberInstance(Locale.UK);
		numberFormat.setMaximumFractionDigits(0);
	}

	/** Method which executes the desired action to each command.*/
	@Override
	public void actionPerformed(ActionEvent evt) {

		CommandHolder obj = (CommandHolder) evt.getSource();
		obj.getCommand().execute();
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

	@Override
	public IView getView() {
		return view;
	}

	public void setViewL(IView viewGL) {
		this.view = viewGL;
	}

	@Override
	public void setStateUndoRedo() {
		// TODO Auto-generated method stub

	}

	public void internalFrameActivated(InternalFrameEvent e) {
		// TODO Auto-generated method stub

	}

	public void internalFrameClosed(InternalFrameEvent e) {
		// TODO Auto-generated method stub

	}

	public void internalFrameClosing(InternalFrameEvent e) {
		// TODO Auto-generated method stub

	}

	public void internalFrameDeactivated(InternalFrameEvent e) {
		// TODO Auto-generated method stub

	}

	public void internalFrameDeiconified(InternalFrameEvent e) {
		// TODO Auto-generated method stub

	}

	public void internalFrameIconified(InternalFrameEvent e) {
		// TODO Auto-generated method stub

	}

	public void internalFrameOpened(InternalFrameEvent e) {
		// TODO Auto-generated method stub

	}

	//	/**
	//	 * @return the undoList
	//	 */
	//	public ArrayList<Command> getUndoList() {
	//		return undoList;
	//	}
	//
	//	/**
	//	 * @param undoList the undoList to set
	//	 */
	//	public void setUndoList(ArrayList<Command> undoList) {
	//		this.undoList = undoList;
	//	}

}//end of this class
