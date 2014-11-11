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
package br.ufmg.dees.insane.xyzPlotJOGL.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.geom.Rectangle2D;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Observable;
import java.util.Observer;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JMenu;
import javax.swing.JPanel;
import javax.swing.JToolBar;
import javax.swing.WindowConstants;
import javax.swing.event.InternalFrameEvent;
import javax.swing.event.InternalFrameListener;

import br.ufmg.dees.insane.commons.CmdButton;
import br.ufmg.dees.insane.commons.InsaneConstants;
import br.ufmg.dees.insane.commons.InsaneProperties;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.CommandHolder;
import br.ufmg.dees.insane.commons.command.LastZoomCommand;
import br.ufmg.dees.insane.commons.command.RedrawCommandJOGL;
import br.ufmg.dees.insane.commons.command.SetMoveMouseCommandJOGL;
import br.ufmg.dees.insane.commons.command.SetRotationMouseCommandJOGL;
import br.ufmg.dees.insane.commons.command.ZoomAllCommand;
import br.ufmg.dees.insane.commons.command.ZoomCommand;
import br.ufmg.dees.insane.commons.command.ZoomExtentsCommandJOGL;
import br.ufmg.dees.insane.commons.command.ZoomInJOGLCommand;
import br.ufmg.dees.insane.commons.command.ZoomOutJOGLCommand;
import br.ufmg.dees.insane.commons.command.ZoomWheelCommand;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InsaneInternalInterface;
import br.ufmg.dees.insane.commons.view.jogl.IViewJOGL;
import br.ufmg.dees.insane.commons.view.jogl.PrintableGridCanvasJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.util.plotModel.PlotModel;
import br.ufmg.dees.insane.xyzPlotJOGL.controller.XYZPlotControllerJOGL;
import br.ufmg.dees.insane.xyzPlotJOGL.view.command.AddSequencesCommand;
import br.ufmg.dees.insane.xyzPlotJOGL.view.command.ControlSequencesDialogCommand;
import br.ufmg.dees.insane.xyzPlotJOGL.view.command.ListDataCommand;
import br.ufmg.dees.insane.xyzPlotJOGL.view.command.OpenMaxValuesCommand;
import br.ufmg.dees.insane.xyzPlotJOGL.view.command.OpenSequenceCommand;
import br.ufmg.dees.insane.xyzPlotJOGL.view.command.SaveSequencesAsCommand;

/**
 * @author Samuel Silva Penna
 */
public class InternalInterfaceXYZPlotJOGL extends InsaneInternalInterface implements ActionListener, InternalFrameListener, Observer {

	private static final long serialVersionUID = 1L;

	private Locale currentLocale;
	private InsaneProperties properties = new InsaneProperties();
	private IViewJOGL view = new XYZPlotViewJOGL(this);
	private JPanel drawArea = new JPanel();
	private PlotModel model;
	private NumberFormat numberFormat;

	// Commands
	private final Command saveSequencesAsCommandCmd = new SaveSequencesAsCommand(this);
	private final Command addSequencesCommandCmd = new AddSequencesCommand(this);
	private final Command listDataCmd = new ListDataCommand(this);
	private final Command controlSeqsCmd = new ControlSequencesDialogCommand(this);
	private final Command openSequencesCmd = new OpenSequenceCommand(this);
	private final Command openMaxValuesCmd = new OpenMaxValuesCommand(this);

	// Command Zoom
	private Command redrawCmd = new RedrawCommandJOGL(this);
	private Command zoomCmd = new ZoomCommand(this);
	private Command zoomInCmd = new ZoomInJOGLCommand(this);
	private Command zoomOutCmd = new ZoomOutJOGLCommand(this);
	private Command fitCmd = new ZoomExtentsCommandJOGL(this);
	private Command zoomAllCmd = new ZoomAllCommand(this);
	private Command lastZoomCmd = new LastZoomCommand(this);
	
//	private Command setScaleMouseCmd = new SetScaleMouseCommand(this);
	private Command setRotationMouseCmd = new SetRotationMouseCommandJOGL(this);
//	private Command setSpinMouseCmd = new SetSpinMouseCommand(this);
	private Command setMoveMouseCmd = new SetMoveMouseCommandJOGL(this);
	
	
	private static JToolBar settingsBar = new JToolBar();
	// Buttons
	private static CmdButton saveSeqs = new CmdButton("SaveSeqs");
	private static CmdButton addSeqs = new CmdButton("LoadSeqs");
	private static CmdButton listData = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/iNotePadIcon.gif")));
	private static CmdButton controlSeqs = new CmdButton("ControlSeqs");
	private static CmdButton openSequences = new CmdButton("OpenSequences");
	private static CmdButton openMaxValues = new CmdButton("OpenMaxValues");
	
	// Tool bar zoom
	private static JToolBar zoomToolBar = new JToolBar();
	private static CmdButton fit = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomExtents16.gif")));
	private static CmdButton zoom = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Zoom16.gif")));
	private static CmdButton zoomIn = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomIn16.gif")));
	private static CmdButton zoomOut = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomOut16.gif")));
	private static CmdButton zoomAll = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomAll16.gif")));
	private static CmdButton zoomPrevious = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomPrevious16.gif")));
	private static CmdButton redraw = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Redraw16.gif")));
	
	
	// Tool bar plan
	private static JToolBar mouseToolBar = new JToolBar();
	private static CmdButton moveButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/PanOpenIcon.gif")));
	private static CmdButton scaleButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ScaleIcon.gif")));
	private static CmdButton spinButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SpinIcon.gif")));
	private static CmdButton rotationButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/RotateIcon.gif")));
	
	
	

	/**
	 * The constructor method. <br>
	 * Calls the init() method throwing an exception.
	 */
	public InternalInterfaceXYZPlotJOGL() {
		try {
			init();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	/**
	 * It's called by the constructor. <br>
	 * Sets Panels, components and provides a window listener.
	 * @throws Exception An Exception can be thrown
	 */
	private void init() throws Exception {
		
		setUpFormat();
		this.setFonts();
		this.setTitle("INSANE XYZPLOT " + InsaneProperties.getVersion());
		this.setMaximizable(true);
		this.setClosable(true);
		this.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
		this.getContentPane().setLayout(new BorderLayout());
		this.drawArea.setLayout(new GridLayout());
		this.drawArea.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
		this.drawArea.add(((IViewJOGL) this.view).getDrawingAreaJOGL(), BorderLayout.CENTER);
		this.view.getViewStateJOGL().setBgcolor(Color.BLACK);
		this.getContentPane().add(drawArea, BorderLayout.CENTER);
		this.setInitialInterface();
		((XYZPlotControllerJOGL) ((IViewJOGL) this.view).getControllerJOGL()).init();
		
	}

	/**
	 * Sets the Model.
	 * @param mdl The Model to be set.
	 */
	public void setPlotModel(PlotModel mdl) {
		
		this.model = mdl;
		((XYZPlotControllerJOGL) ((XYZPlotViewJOGL) this.view).getControllerJOGL()).setPlotModel(mdl);
		((XYZPlotControllerJOGL) ((XYZPlotViewJOGL) this.view).getControllerJOGL()).setView(view);
		((IViewJOGL) this.view).getControllerJOGL().init();
		Rectangle2D.Double limits = ((IViewJOGL) this.view).getControllerJOGL().findMinMax();
		double w = Math.abs(limits.width - limits.x);
		double h = Math.abs(limits.height - limits.y);
		double d = 0.0;
		if (w >= h) {
			d = w;
		} else {
			d = h;
		}
		((IViewJOGL) this.view).getViewStateJOGL().setLimits(1.1 * w, 1.1 * h, 10 * d);
		((IViewJOGL) this.view).getDrawingAreaJOGL().setLimits(1.1 * w, 1.1 * h, 10 * d);

		((IViewJOGL) this.view).getViewStateJOGL().getGeneralVisualizable().setDrawUnit(d / 800.0);

		this.view.getDrawingAreaJOGL().setWheelCommand(new ZoomWheelCommand(this));
		
		((PrintableGridCanvasJOGL) ((XYZPlotViewJOGL) this.view).getDrawingAreaJOGL()).setDistort(true);
		((XYZPlotViewJOGL) this.view).getDrawingAreaJOGL().display();
		

	}

	/**
	 * Returns the properties.
	 * @return The properties.
	 */
	public InsaneProperties getProperties() {
		return properties;
	}

	/** {@inheritDoc} */
	public IViewJOGL getView() {
		return (XYZPlotViewJOGL) this.view;
	}

	/** {@inheritDoc} */
	@Override
	public void setInitialInterface() {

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
			this.getView().getControllerJOGL().fit();
		} catch (Exception e) {

		}
	}

	/**
	 * The method return the model.
	 * @return Returns The model.
	 */
	public PlotModel getPlotModel() {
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

		// Setting Zoom bar
		zoomToolBar.removeAll();
		zoomToolBar.setFloatable(true);

		zoomToolBar.add(redraw);
		setDimensionButtons(redraw);
		redraw.setToolTipText("Redraw");
		redraw.setCommand(redrawCmd);
		redraw.removeListeners();
		redraw.addActionListener(this);

		zoomToolBar.add(zoom);
		setDimensionButtons(zoom);
		zoom.setToolTipText("Zoom Window");
		zoom.setCommand(zoomCmd);
		zoom.removeListeners();
		zoom.addActionListener(this);

		zoomToolBar.add(zoomIn);
		setDimensionButtons(zoomIn);
		zoomIn.setToolTipText("Zoom In");
		zoomIn.setCommand(zoomInCmd);
		zoomIn.removeListeners();
		zoomIn.addActionListener(this);

		zoomToolBar.add(zoomOut);
		setDimensionButtons(zoomOut);
		zoomOut.setToolTipText("Zoom Out");
		zoomOut.setCommand(zoomOutCmd);
		zoomOut.removeListeners();
		zoomOut.addActionListener(this);

		zoomToolBar.add(zoomAll);
		setDimensionButtons(zoomAll);
		zoomAll.setToolTipText("Zoom All");
		zoomAll.setCommand(zoomAllCmd);
		zoomAll.removeListeners();
		zoomAll.addActionListener(this);

		zoomToolBar.add(fit);
		setDimensionButtons(fit);
		fit.setToolTipText("Zoom Extents");
		fit.setCommand(fitCmd);
		fit.removeListeners();
		fit.addActionListener(this);

		zoomToolBar.add(zoomPrevious);
		setDimensionButtons(zoomPrevious);
		zoomPrevious.setToolTipText("Zoom Last");
		zoomPrevious.setCommand(lastZoomCmd);
		zoomPrevious.removeListeners();
		zoomPrevious.addActionListener(this);

		// Setting tool bar
		mouseToolBar.removeAll();
		mouseToolBar.setFloatable(true);

		mouseToolBar.add(scaleButton);
		setDimensionButtons(scaleButton);
		scaleButton.setToolTipText("Scale");
//		scaleButton.setCommand(setScaleMouseCmd);
		scaleButton.removeListeners();
		scaleButton.addActionListener(this);

		mouseToolBar.add(spinButton);
		setDimensionButtons(spinButton);
		spinButton.setToolTipText("Spin");
//		spinButton.setCommand(setSpinMouseCmd);
		spinButton.removeListeners();
		spinButton.addActionListener(this);

		mouseToolBar.add(rotationButton);
		setDimensionButtons(rotationButton);
		rotationButton.setToolTipText("Rotate");
		rotationButton.setCommand(setRotationMouseCmd);
		rotationButton.removeListeners();
		rotationButton.addActionListener(this);

		mouseToolBar.add(moveButton);
		setDimensionButtons(moveButton);
		moveButton.setToolTipText("Move");
		moveButton.setCommand(setMoveMouseCmd);
		moveButton.removeListeners();
		moveButton.addActionListener(this);

		tbs.add(zoomToolBar);
		tbs.add(mouseToolBar);

		return tbs;
	}

	/** {@inheritDoc} */
	@Override
	public ArrayList<JMenu> getMenuList() {
		// Setting Menus
		ArrayList<JMenu> menus = new ArrayList<JMenu>();

		return menus;
	}

	/** {@inheritDoc} */
	@Override
	public ArrayList<JToolBar> getNorthToolBarList() {
		// Setting tool bar
		ArrayList<JToolBar> tbs = new ArrayList<JToolBar>();

		// Setting settings bar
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

		settingsBar.add(listData);
		listData.setToolTipText("List Data");
		listData.setCommand(listDataCmd);
		listData.removeListeners();
		listData.addActionListener(this);
		
		settingsBar.add(controlSeqs);
		controlSeqs.setToolTipText("Control Sequences");
		controlSeqs.setCommand(controlSeqsCmd);
		controlSeqs.removeListeners();
		controlSeqs.addActionListener(this);
		
		settingsBar.add(openSequences);
		openSequences.setToolTipText("Open Sequences");
		openSequences.setCommand(openSequencesCmd);
		openSequences.removeListeners();
		openSequences.addActionListener(this);
		
		settingsBar.add(openMaxValues);
		openMaxValues.setToolTipText("Open MaxValues");
		openMaxValues.setCommand(openMaxValuesCmd);
		openMaxValues.removeListeners();
		openMaxValues.addActionListener(this);

		tbs.add(settingsBar);

		return tbs;
	}

	/**
	 * The method set the dimensions of a button.
	 * @param btn The button.
	 */
	private void setDimensionButtons(CmdButton btn) {
		Dimension dim = new Dimension(30, 30);
		btn.setSize(dim);
		btn.setPreferredSize(dim);
		btn.setMinimumSize(dim);
		btn.setMaximumSize(dim);
	}
	
	/** {@inheritDoc} */
	@Override
	public ArrayList<JToolBar> getWestToolBarList() {
		// Setting tool bar
		ArrayList<JToolBar> tbs = new ArrayList<JToolBar>();

		return tbs;
	}

	/**
	 * Sets all labels.
	 * @param currentLocale current locale
	 */
	public void setAllLabels(Locale currentLocale) {

	}

	/** {@inheritDoc} */
	@Override
	public void setStateUndoRedo() {

	}

	/**
	 * @return the currentLocale
	 */
	public Locale getCurrentLocale() {
		return currentLocale;
	}

	/**
	 * @param currentLocale the currentLocale to set
	 */
	public void setCurrentLocale(Locale currentLocale) {
		this.currentLocale = currentLocale;
	}

	/**(non-Javadoc).
	 * @see javax.swing.event.InternalFrameListener#internalFrameActivated(javax.swing.event.InternalFrameEvent)
	 * @param arg0 arg.
	 */
	public void internalFrameActivated(InternalFrameEvent arg0) {
		this.getView().getDrawingAreaJOGL().display();
	}

	/**(non-Javadoc).
	 * @see javax.swing.event.InternalFrameListener#internalFrameClosed(javax.swing.event.InternalFrameEvent)
	 * @param arg0 arg.
	 */
	public void internalFrameClosed(InternalFrameEvent arg0) {
		this.getView().getDrawingAreaJOGL().display();
	}

	/**(non-Javadoc).
	 * @see javax.swing.event.InternalFrameListener#internalFrameClosing(javax.swing.event.InternalFrameEvent)
	 * @param arg0 arg.
	 */
	public void internalFrameClosing(InternalFrameEvent arg0) {
		this.getView().getDrawingAreaJOGL().display();
	}

	/**(non-Javadoc).
	 * @see javax.swing.event.InternalFrameListener#internalFrameDeactivated(javax.swing.event.InternalFrameEvent)
	 * @param arg0 arg.
	 */
	public void internalFrameDeactivated(InternalFrameEvent arg0) {
		this.getView().getDrawingAreaJOGL().display();
	}

	/**(non-Javadoc).
	 * @see javax.swing.event.InternalFrameListener#internalFrameDeiconified(javax.swing.event.InternalFrameEvent)
	 * @param arg0 arg.
	 */
	public void internalFrameDeiconified(InternalFrameEvent arg0) {
		this.getView().getDrawingAreaJOGL().display();
	}

	/**(non-Javadoc).
	 * @see javax.swing.event.InternalFrameListener#internalFrameIconified(javax.swing.event.InternalFrameEvent)
	 * @param arg0 arg.
	 */
	public void internalFrameIconified(InternalFrameEvent arg0) {
		this.getView().getDrawingAreaJOGL().display();
	}

	/**(non-Javadoc).
	 * @see javax.swing.event.InternalFrameListener#internalFrameOpened(javax.swing.event.InternalFrameEvent)
	 * @param arg0 arg.
	 */
	public void internalFrameOpened(InternalFrameEvent arg0) {
		this.getView().getDrawingAreaJOGL().display();
	}


	
	@Override
	public void setModel(HalfEdgeDataStructure model) {
		// TODO Auto-generated method stub
		
	}

	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.commons.view.InternalInterface#getModel()
	 * @return HEDS
	 */
	public HalfEdgeDataStructure getModel() {
		// TODO Auto-generated method stub
		return null;
	}



}
