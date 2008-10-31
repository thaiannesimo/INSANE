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
package br.ufmg.dees.insane.xyplot.view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.geom.Rectangle2D;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Observable;
import java.util.Observer;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JMenu;
import javax.swing.JPanel;
import javax.swing.JToolBar;
import javax.swing.KeyStroke;
import javax.swing.WindowConstants;

import br.ufmg.dees.insane.commons.InsaneConstants;
import br.ufmg.dees.insane.commons.InsaneProperties;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.CommandHolder;
import br.ufmg.dees.insane.commons.command.FitCommand;
import br.ufmg.dees.insane.commons.command.LastZoomCommand;
import br.ufmg.dees.insane.commons.command.LimitsSettingsCommand;
import br.ufmg.dees.insane.commons.command.RedrawCommand;
import br.ufmg.dees.insane.commons.command.SetMoveMouseCommand;
import br.ufmg.dees.insane.commons.command.SetWheelMoveMouseCommand;
import br.ufmg.dees.insane.commons.command.ZoomAllCommand;
import br.ufmg.dees.insane.commons.command.ZoomCommand;
import br.ufmg.dees.insane.commons.command.ZoomInCommand;
import br.ufmg.dees.insane.commons.command.ZoomOutCommand;
import br.ufmg.dees.insane.commons.command.ZoomWheelCommand;
import br.ufmg.dees.insane.commons.view.CmdButton;
import br.ufmg.dees.insane.commons.view.CmdMenu;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InsaneInternalInterface;
import br.ufmg.dees.insane.commons.view.PrintableGridCanvas;
import br.ufmg.dees.insane.util.plotModel.PlotModel;
import br.ufmg.dees.insane.xyplot.controller.XYPlotController;
import br.ufmg.dees.insane.xyplot.view.command.AddSequencesCommand;
import br.ufmg.dees.insane.xyplot.view.command.AxisSettingsCommand;
import br.ufmg.dees.insane.xyplot.view.command.AxisSettingsNewCommand;
import br.ufmg.dees.insane.xyplot.view.command.CaptionCommand;
import br.ufmg.dees.insane.xyplot.view.command.GeneralSettingsCommand;
import br.ufmg.dees.insane.xyplot.view.command.GridSettingsCommand;
import br.ufmg.dees.insane.xyplot.view.command.ListDataCommand;
import br.ufmg.dees.insane.xyplot.view.command.SaveSequencesAsCommand;
import br.ufmg.dees.insane.xyplot.view.command.SelectCommand;
import br.ufmg.dees.insane.xyplot.view.command.SequenceSettingsCommand;

/**
 * @author Samuel Silva Penna
 */
public class InternalInterfaceXYPlot extends InsaneInternalInterface implements ActionListener, Observer {

	private static final long serialVersionUID = 1L;

	private final XYPlotView view = new XYPlotView(this);
	private final InsaneProperties properties = new InsaneProperties();
	private PlotModel model;
	private NumberFormat numberFormat;
	private static Locale currentLocale;

	//Main panels
	private final JPanel drawArea = new JPanel();

	//Commands
	private final Command zoomCmd = new ZoomCommand(this);
	private final Command zoomInCmd = new ZoomInCommand(this);
	private final Command zoomOutCmd = new ZoomOutCommand(this);
	private final Command fitCmd = new FitCommand(this);
	private final Command zoomAllCmd = new ZoomAllCommand(this);
	private final Command lastZoomCmd = new LastZoomCommand(this);
	private final Command setMoveMouseCmd = new SetMoveMouseCommand(this);

	private final Command genSettingsCmd = new GeneralSettingsCommand(this);
	private final Command seqSettingsCmd = new SequenceSettingsCommand(this);
	private final Command captionSettingsCmd = new CaptionCommand(this);
	private final Command limSettingsCmd = new LimitsSettingsCommand(this);
	private final Command gridSettingsCmd = new GridSettingsCommand(this);
	private final Command axisSettingsCmd = new AxisSettingsCommand(this);
	private final Command axisSettingsNewCmd = new AxisSettingsNewCommand(this);
	private final Command listDataCmd = new ListDataCommand(this);
	
	private final Command saveSequencesAsCommandCmd = new SaveSequencesAsCommand(this);
	private final Command addSequencesCommandCmd = new AddSequencesCommand(this);

	//Menu
	private static JMenu menuView = new JMenu("View");
	private static JMenu menuZoom = new JMenu("Zoom");
	private static CmdMenu itemWindow = new CmdMenu("Window", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Zoom16.gif")));
	private static CmdMenu itemZoomIn = new CmdMenu("In", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomIn16.gif")));
	private static CmdMenu itemZoomOut = new CmdMenu("Out", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomOut16.gif")));
	private static CmdMenu itemExtents = new CmdMenu("Extents", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomExtents16.gif")));
	private static CmdMenu itemAll = new CmdMenu("All", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomAll16.gif")));
	private static CmdMenu itemLastZoom = new CmdMenu("Last", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomPrevious16.gif")));

	private final JMenu menuSettings = new JMenu("Settings");
	private static CmdMenu itemGenSettings = new CmdMenu("General Settings");
	private static CmdMenu itemSeqSettings = new CmdMenu("Sequences Settings");
	private static CmdMenu itemCaptionSettings = new CmdMenu("Caption Settings");
	private static CmdMenu itemLimSettings = new CmdMenu("Limits Settings");
	private static CmdMenu itemGridSettings = new CmdMenu("Grid Settings");
	private static CmdMenu itemAxisSettings = new CmdMenu("Axis Settings");
	private static CmdMenu itemListData = new CmdMenu("List Data");

	//Tools
	private static JToolBar zoomToolBar = new JToolBar();
	private static CmdButton fit = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomExtents16.gif")));
	private static CmdButton zoom = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Zoom16.gif")));
	private static CmdButton zoomIn = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomIn16.gif")));
	private static CmdButton zoomOut = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomOut16.gif")));
	private static CmdButton zoomAll = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomAll16.gif")));
	private static CmdButton zoomPrevious = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomPrevious16.gif")));
	private static CmdButton moveButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/PanOpenIcon.gif")));
	//Menu

	private static JToolBar settingsBar = new JToolBar();

	private static CmdButton saveSeqs = new CmdButton("SaveSeqs");
	private static CmdButton addSeqs = new CmdButton("LoadSeqs");
	private static CmdButton generalSettings = new CmdButton("GenSets");
	private static CmdButton sequenceSettings = new CmdButton("Sequences");
	private static CmdButton captionSettings = new CmdButton("Caption");
	private static CmdButton limitsSettings = new CmdButton("Limits");
	private static CmdButton gridSettings = new CmdButton("Grid");
	private static CmdButton axisSettings = new CmdButton("Axis");
	private static CmdButton axisSettingsBtn = new CmdButton("Axis Settings");
	private static CmdButton listData = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/iNotePadIcon.gif")));

	/**
	 * The constructor method. <br>
	 * Calls the init() method throwing an exception.
	 */
	public InternalInterfaceXYPlot() {
		try {
			init();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	/**
	 *  It's called by the constructor. <br>
	 *  Sets Panels, components and provides a window listener.
	 *  @throws Exception An Exception can be thrown
	 */
	private void init() throws Exception {
		setUpFormat();
		this.setFonts();
		this.setSize(new Dimension(800, 640));
		this.setMaximizable(true);
		this.setClosable(true);
		this.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
		this.getContentPane().setLayout(new BorderLayout());

		this.getView().getDrawingArea().setSize(this.getSize());
		this.getView().getDrawingArea().setPreferredSize(this.getSize());
		this.getView().getDrawingArea().setMaximumSize(this.getSize());
		this.getView().getDrawingArea().setMinimumSize(this.getSize());
		this.getView().getDrawingArea().setSize(this.getSize());

		this.drawArea.setLayout(new BorderLayout());
		this.drawArea.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
		this.drawArea.add(this.view.getDrawingArea(), BorderLayout.CENTER);
		this.getContentPane().add(drawArea, BorderLayout.CENTER);
		this.setInitialInterface();
	}

	/** 
	 * Sets the Model.
	 * @param mdl The Model to be set.
	 */
	public void setModel(PlotModel mdl) {
		this.model = mdl;
		for (int i = 0; i < mdl.getSequencesList().size(); i++) {
			((XYPlotViewState) this.view.getViewState()).addSequenceState(new SequenceViewState());
		}
		((XYPlotController) this.view.getController()).setModel(mdl);
		((XYPlotController) this.view.getController()).init();
		((XYPlotController) this.view.getController()).setDefaultView();

		this.view.getDrawingArea().setWheelCommand(new ZoomWheelCommand(this));
		this.view.getDrawingArea().setMouseWheelDraggedCmd(new SetWheelMoveMouseCommand(this));
		
		this.view.getDrawingArea().setClickedCommand(new SelectCommand(this));
		this.view.getDrawingArea().setRightClickedCommand(new RedrawCommand(this));

		Rectangle2D.Double limits = ((XYPlotViewState) this.view.getViewState()).getLimits();
		this.view.getViewState().setInitialLimits(new Rectangle2D.Double(limits.x + 0.1 * limits.x, limits.y + 0.1 * limits.x, 1.1 * limits.width, 1.1 * limits.height));
		this.view.getDrawingArea().setZoom(limits);
		
		(this.view).getDrawingArea().setPrecision(((XYPlotViewState) this.view.getViewState()).getPrecision());
		(this.view).getDrawingArea().setSnap(false);
		(this.view).getDrawingArea().setGridColor(((XYPlotViewState) this.view.getViewState()).getGridColor());
		(this.view).getDrawingArea().setGrid(((XYPlotViewState) this.view.getViewState()).isGridOn());
		(this.view).getDrawingArea().setGrid(false);
		(this.view).getDrawingArea().setGridIncs(((XYPlotViewState) this.view.getViewState()).getGridXInc(), ((XYPlotViewState) this.view.getViewState()).getGridYInc());
		(this.view).getDrawingArea().setBackground(((XYPlotViewState) this.view.getViewState()).getBgcolor());

		((PrintableGridCanvas) this.view.getDrawingArea()).setDistort(true);
		this.view.getController().fit();

	}

	/**
	 * Returns the properties.
	 * @return  The properties.
	 */
	public InsaneProperties getProperties() {
		return properties;
	}

	/** {@inheritDoc} */
	@Override
	public XYPlotView getView() {
		return this.view;
	}

	/** {@inheritDoc} */
	@Override
	public void setInitialInterface() {
		(this.view).getDrawingArea().setSnap(true);
		((XYPlotViewState) this.view.getViewState()).setSnap(true);
		(this.view).getDrawingArea().setSnap(true);
		(this.view).getDrawingArea().repaint();
		drawArea.removeAll();
		drawArea.add(((this.view).getDrawingArea()), BorderLayout.CENTER);
		(this.view).getDrawingArea().removeAllCommands();
		(this.view).getDrawingArea().setClickedCommand(new SelectCommand(this));
		(this.view).getDrawingArea().setCursor();
	}

	/** 
	 * Adds a Command to the undoList.
	 * @param cmd a the desired command
	 */
	public void addToUndo(Command cmd) {

	}

	/** 
	 * Adds a Command to the redoList.
	 * @param cmd a the desired command
	 */
	public void addToRedo(Command cmd) {

	}

	/** 
	 * Disables the redo command.
	 */
	public void nothingToRedo() {

	}

	/** 
	 * Disables the undo command.
	 */
	public void nothingToUndo() {

	}

	/**
	 * Sets the Status Bar coord text.
	 * @param x The first "X" coordinate.
	 * @param y The second "Y" coordinate.
	 */
	public void setCoord(String x, String y) {
		InsaneInterface owner = ((InsaneInterface) this.getOwner());
		owner.setCoord(x, y, "0");
	}

	/**
	 * Sets the Status Bar message.
	 * @param str The text to be shown
	 */
	public void setMessage(String str) {
	}

	/**
	 * Sets the number formater.
	 */
	private void setUpFormat() {
		numberFormat = NumberFormat.getNumberInstance(Locale.UK);
		numberFormat.setMaximumFractionDigits(0);
	}

	/** {@inheritDoc} */
	@Override
	public void actionPerformed(ActionEvent evt) {
		CommandHolder obj = (CommandHolder) evt.getSource();
		obj.getCommand().execute();
	}

	/** 
	 * Sets the StateButtons of this Interface. 
	 */
	public void stateButtons() {
		InsaneInterface frame = (InsaneInterface) this.getOwner();
		frame.getStatusBar().setEnabled(false);
	}

	/** {@inheritDoc} */
	@Override
	public void update(Observable arg0, Object arg1) {
		try {
			this.getView().getController().fit();
		} catch (Exception e) {

		}
	}

	/**
	 * The method return the model.
	 * @return Returns The model.
	 */
	public PlotModel getModel() {
		return model;
	}

	/** {@inheritDoc} */
	@Override
	public int getModule() {
		return InsaneConstants.MODULE_POSTPROCESSOR;
	}

	/** {@inheritDoc} */
	@Override
	public ArrayList<JToolBar> getEastToolBarList() {
		ArrayList<JToolBar> tbs = new ArrayList<JToolBar>();
		return tbs;
	}

	/** {@inheritDoc} */
	@Override
	public ArrayList<JMenu> getMenuList() {
		//Setting Menus
		ArrayList<JMenu> menus = new ArrayList<JMenu>();

		//Setting menu view
		menuView.removeAll();
		menuView.setMnemonic(KeyEvent.VK_V);

		//Setting menu Zoom
		menuZoom.removeAll();
		menuZoom.setMnemonic(KeyEvent.VK_Z);

		menuZoom.add(itemWindow);
		itemWindow.setCommand(zoomCmd);
		itemWindow.removeListeners();
		itemWindow.addActionListener(this);
		itemWindow.setMnemonic(KeyEvent.VK_W);
		itemWindow.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Z, ActionEvent.SHIFT_MASK));

		menuZoom.add(itemZoomIn);
		itemZoomIn.setCommand(zoomInCmd);
		itemZoomIn.removeListeners();
		itemZoomIn.addActionListener(this);
		itemZoomIn.setMnemonic(KeyEvent.VK_I);
		itemZoomIn.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_EQUALS, ActionEvent.SHIFT_MASK));

		menuZoom.add(itemZoomOut);
		itemZoomOut.setCommand(zoomOutCmd);
		itemZoomOut.removeListeners();
		itemZoomOut.addActionListener(this);
		itemZoomOut.setMnemonic(KeyEvent.VK_O);
		itemZoomOut.setAccelerator(KeyStroke.getKeyStroke("MINUS"));

		menuZoom.add(itemAll);
		itemAll.setCommand(zoomAllCmd);
		itemAll.removeListeners();
		itemAll.addActionListener(this);
		itemAll.setMnemonic(KeyEvent.VK_A);
		itemAll.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_A, ActionEvent.SHIFT_MASK));

		menuZoom.add(itemExtents);
		itemExtents.setCommand(fitCmd);
		itemExtents.removeListeners();
		itemExtents.addActionListener(this);
		itemExtents.setMnemonic(KeyEvent.VK_E);
		itemExtents.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_E, ActionEvent.SHIFT_MASK));

		menuZoom.add(itemLastZoom);
		itemLastZoom.setCommand(lastZoomCmd);
		itemLastZoom.removeListeners();
		itemLastZoom.addActionListener(this);
		itemLastZoom.setMnemonic(KeyEvent.VK_L);
		itemLastZoom.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_L, ActionEvent.SHIFT_MASK));

		menuView.add(menuZoom);

		//Setting menu settings
		menuSettings.removeAll();
		menuSettings.setMnemonic(KeyEvent.VK_S);

		menuSettings.add(itemGenSettings);
		itemGenSettings.setCommand(genSettingsCmd);
		itemGenSettings.setMnemonic(KeyEvent.VK_G);
		itemGenSettings.removeListeners();
		itemGenSettings.addActionListener(this);

		menuSettings.add(itemSeqSettings);
		itemSeqSettings.setCommand(seqSettingsCmd);
		itemSeqSettings.setMnemonic(KeyEvent.VK_G);
		itemSeqSettings.removeListeners();
		itemSeqSettings.addActionListener(this);

		menuSettings.add(itemCaptionSettings);
		itemCaptionSettings.setCommand(captionSettingsCmd);
		itemCaptionSettings.setMnemonic(KeyEvent.VK_G);
		itemCaptionSettings.removeListeners();
		itemCaptionSettings.addActionListener(this);

		menuSettings.add(itemLimSettings);
		itemLimSettings.setCommand(limSettingsCmd);
		itemLimSettings.setMnemonic(KeyEvent.VK_L);
		itemLimSettings.addActionListener(this);

		menuSettings.add(itemGridSettings);
		itemGridSettings.setCommand(gridSettingsCmd);
		itemGridSettings.setMnemonic(KeyEvent.VK_G);
		itemGridSettings.removeListeners();
		itemGridSettings.addActionListener(this);

		menuSettings.add(itemAxisSettings);
		itemAxisSettings.setCommand(axisSettingsCmd);
		itemAxisSettings.setMnemonic(KeyEvent.VK_G);
		itemAxisSettings.removeListeners();
		itemAxisSettings.addActionListener(this);

		menuSettings.add(itemListData);
		itemListData.setCommand(listDataCmd);
		itemListData.setMnemonic(KeyEvent.VK_G);
		itemListData.removeListeners();
		itemListData.addActionListener(this);

		menus.add(menuView);
		menus.add(menuSettings);

		return menus;
	}

	/** {@inheritDoc} */
	@Override
	public ArrayList<JToolBar> getNorthToolBarList() {
		//Setting tool bar
		ArrayList<JToolBar> tbs = new ArrayList<JToolBar>();

		//Setting settings bar
		settingsBar.removeAll();
		
		
		settingsBar.add(saveSeqs);
		saveSeqs.setToolTipText("Save Sequences");
		saveSeqs.setCommand(saveSequencesAsCommandCmd);
		saveSeqs.removeListeners();
		saveSeqs.addActionListener(this);
		
		settingsBar.add(addSeqs);
		addSeqs.setToolTipText("Add Sequences");
		addSeqs.setCommand(addSequencesCommandCmd);
		addSeqs.removeListeners();
		addSeqs.addActionListener(this);
		
		settingsBar.add(generalSettings);
		generalSettings.setToolTipText("General Settings");
		generalSettings.setCommand(genSettingsCmd);
		generalSettings.removeListeners();
		generalSettings.addActionListener(this);
		
		settingsBar.add(generalSettings);
		generalSettings.setToolTipText("General Settings");
		generalSettings.setCommand(genSettingsCmd);
		generalSettings.removeListeners();
		generalSettings.addActionListener(this);

		settingsBar.add(sequenceSettings);
		sequenceSettings.setToolTipText("Sequences Settings");
		sequenceSettings.setCommand(seqSettingsCmd);
		sequenceSettings.removeListeners();
		sequenceSettings.addActionListener(this);

		settingsBar.add(captionSettings);
		captionSettings.setToolTipText("Caption Settings");
		captionSettings.setCommand(captionSettingsCmd);
		captionSettings.removeListeners();
		captionSettings.addActionListener(this);

		settingsBar.add(limitsSettings);
		limitsSettings.setToolTipText("Limits Settings");
		limitsSettings.setCommand(limSettingsCmd);
		limitsSettings.removeListeners();
		limitsSettings.addActionListener(this);

		settingsBar.add(gridSettings);
		gridSettings.setToolTipText("Grid Settings");
		gridSettings.setCommand(gridSettingsCmd);
		gridSettings.removeListeners();
		gridSettings.addActionListener(this);

		settingsBar.add(axisSettings);
		axisSettings.setToolTipText("Axis Settings");
		axisSettings.setCommand(axisSettingsCmd);
		axisSettings.removeListeners();
		axisSettings.addActionListener(this);
		
		settingsBar.add(axisSettingsBtn);
		axisSettingsBtn.setToolTipText("Axis Settings");
		axisSettingsBtn.setCommand(axisSettingsNewCmd);
		axisSettingsBtn.removeListeners();
		axisSettingsBtn.addActionListener(this);

		settingsBar.add(listData);
		listData.setToolTipText("List Data");
		listData.setCommand(listDataCmd);
		listData.removeListeners();
		listData.addActionListener(this);

		tbs.add(settingsBar);

		return tbs;
	}

	/** {@inheritDoc} */
	@Override
	public ArrayList<JToolBar> getWestToolBarList() {
		//Setting tool bar
		ArrayList<JToolBar> tbs = new ArrayList<JToolBar>();

		//Setting zoom tool bar
		zoomToolBar.removeAll();

		zoomToolBar.add(zoom);
		zoom.setToolTipText("Zoom Window");
		zoom.setCommand(zoomCmd);
		zoom.removeListeners();
		zoom.addActionListener(this);

		zoomToolBar.add(zoomIn);
		zoomIn.setToolTipText("Zoom In");
		zoomIn.setCommand(zoomInCmd);
		zoomIn.removeListeners();
		zoomIn.addActionListener(this);

		zoomToolBar.add(zoomOut);
		zoomOut.setToolTipText("Zoom Out");
		zoomOut.setCommand(zoomOutCmd);
		zoomOut.removeListeners();
		zoomOut.addActionListener(this);

		zoomToolBar.add(zoomAll);
		zoomAll.setToolTipText("Zoom All");
		zoomAll.setCommand(zoomAllCmd);
		zoomAll.removeListeners();
		zoomAll.addActionListener(this);

		zoomToolBar.add(fit);
		fit.setToolTipText("Zoom Extents");
		fit.setCommand(fitCmd);
		fit.removeListeners();
		fit.addActionListener(this);

		zoomToolBar.add(zoomPrevious);
		zoomPrevious.setToolTipText("Zoom Last");
		zoomPrevious.setCommand(lastZoomCmd);
		zoomPrevious.removeListeners();
		zoomPrevious.addActionListener(this);
		
		zoomToolBar.add(moveButton);
		moveButton.setToolTipText("Move");
		moveButton.setCommand(setMoveMouseCmd);
		moveButton.removeListeners();
		moveButton.addActionListener(this);

		tbs.add(zoomToolBar);

		return tbs;
	}

	/**
	 * Sets all labels.
	 * @param currentLocale current locale
	 */
	public void setAllLabels(Locale currentLocale) {
		InternalInterfaceXYPlot.currentLocale = currentLocale;
		ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.XyPlot", InternalInterfaceXYPlot.currentLocale);
		
		this.setTitle(bundle.getString("graphic") + ": " + this.getModel().getParentModelTitle());
	}

	/** {@inheritDoc} */
	@Override
	public void setStateUndoRedo() {
	
	}

}
