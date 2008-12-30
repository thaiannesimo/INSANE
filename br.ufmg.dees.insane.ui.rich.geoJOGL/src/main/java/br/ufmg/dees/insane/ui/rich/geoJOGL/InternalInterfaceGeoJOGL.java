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

package br.ufmg.dees.insane.ui.rich.geoJOGL;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;

import javax.media.opengl.GLJPanel;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JMenu;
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
import br.ufmg.dees.insane.drawingAreaJOGL.command.SelectMouseCommandJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.ui.rich.geoJOGL.view.GeoJOGLView;
import br.ufmg.dees.insane.ui.rich.geoJOGL.view.command.DrawArcCommand;
import br.ufmg.dees.insane.ui.rich.geoJOGL.view.command.DrawCircleCommand;
import br.ufmg.dees.insane.ui.rich.geoJOGL.view.command.DrawCubicCommand;
import br.ufmg.dees.insane.ui.rich.geoJOGL.view.command.DrawEdgeCommand;
import br.ufmg.dees.insane.ui.rich.geoJOGL.view.command.DrawFaceCommand;
import br.ufmg.dees.insane.ui.rich.geoJOGL.view.command.DrawMultilineCommand;
import br.ufmg.dees.insane.ui.rich.geoJOGL.view.command.DrawQuadCommand;
import br.ufmg.dees.insane.ui.rich.geoJOGL.view.command.DrawVertexCommand;
import br.ufmg.dees.insane.ui.rich.geoJOGL.view.command.ObjectsInfoCommand;
import br.ufmg.dees.insane.ui.rich.geoJOGL.view.command.RemoveObjectsCommand;
import br.ufmg.dees.insane.ui.rich.geoJOGL.view.command.SetMoveMouseCommand;
import br.ufmg.dees.insane.ui.rich.geoJOGL.view.command.ShowIDsCommand;

/**
 * @author Vilela, Carlos Henrique Belém
 * @since 17 out 2008
 */
public class InternalInterfaceGeoJOGL extends InsaneInternalInterface {

	private static final long serialVersionUID = 1L;
	private IViewJOGL view = new GeoJOGLView(this);
	private InsaneProperties properties = new InsaneProperties();
	private NumberFormat numberFormat;
	private GLJPanel drawArea = new GLJPanel();
	private ArrayList<Command> undoList = new ArrayList<Command>();

	private static JToolBar northToolBar = new JToolBar();
	private static JToolBar eastToolBar = new JToolBar();
	private static JToolBar westToolBar = new JToolBar();
	
	//remove objects
	private static CmdButton removeObjectsCommand = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Delete16.gif")));
	private Command addCmdRO = new RemoveObjectsCommand(this);
	
	//objects info
	private static CmdButton objectsInfoCommand = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Information24.gif")));
	private Command addCmdOI = new ObjectsInfoCommand(this);
	
	//show IDs
	private static CmdButton showIDsCommand = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Information24.gif")));
	private Command addCmdS = new ShowIDsCommand(this);

	//move mouse
	private static CmdButton moveButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/PanOpenIcon.gif")));
	private Command setMoveMouseCmd = new SetMoveMouseCommand(this);
	
	//select
	private static CmdButton selectButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Selection.gif")));
	private Command selectMouseCommand = new SelectMouseCommandJOGL(this);
	
	//draw vertex
	private static CmdButton drawVertexCommand = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Point16.gif")));
	private Command addCmdV = new DrawVertexCommand(this);

	//draw edge
	private static CmdButton drawEdgeCommand = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Line16.gif")));
	private Command addCmdE = new DrawEdgeCommand(this);

	//draw multiline
	private static CmdButton drawMultilineCommand = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Polyline16.gif")));
	private Command addCmdM = new DrawMultilineCommand(this);

	//draw quadratic curve
	private static CmdButton drawQuadCommand = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Quad16.gif")));
	private Command addCmdQ = new DrawQuadCommand(this);
	
	//draw cubic curve
	private static CmdButton drawCubicCommand = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Cubic16.gif")));
	private Command addCmdCC = new DrawCubicCommand(this);
	
	//draw arc
	private static CmdButton drawArcCommand = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ArcCSE.gif")));
	private Command addCmdA = new DrawArcCommand(this);
	
	//draw face
	private static CmdButton drawFaceCommand = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Face.gif")));
	private Command addCmdF = new DrawFaceCommand(this);
	
	//draw circle
	private static CmdButton drawCircleCommand = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Circle.gif")));
	private Command addCmdC = new DrawCircleCommand(this);
	
	/**
	 * 
	 */
	public InternalInterfaceGeoJOGL() {
		try {
			init();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	/**
	 *  It's called by the constructor. <br>
	 *  Sets Panels, components and provides a window listener.
	 *  @throws Exception an exception
	 */
	private void init() throws Exception {
		setUpFormat();
		this.setTitle("INSANE Geometry " + InsaneProperties.getVersion());
		this.setFonts();
		this.setMaximizable(true);
		this.setClosable(true);
		this.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
		this.getContentPane().setLayout(new BorderLayout());

		this.drawArea.setLayout(new BorderLayout());
		this.drawArea.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
		this.drawArea.add(((IViewJOGL) this.view).getDrawingAreaJOGL(), BorderLayout.CENTER);
		this.getContentPane().add(drawArea, BorderLayout.CENTER);
		this.addInternalFrameListener(new IntFrameListner());
		this.setInitialInterface();
		
		((IViewJOGL) this.view).getControllerJOGL().init();
		(((IViewJOGL) this.view).getDrawingAreaJOGL()).setLimits(50, 50, 50);
		
	}

	/** {@inheritDoc} */
	public int getModule() {
		return InsaneConstants.MODULE_PROCESSOR;
	}

	/** {@inheritDoc} */
	public InsaneProperties getProperties() {
		return properties;
	}

	/** {@inheritDoc} */
	public ArrayList<JMenu> getMenuList() {
		ArrayList<JMenu> menus = new ArrayList<JMenu>();
		this.setStateButtons();

		return menus;
	}

	/** {@inheritDoc} */
	public ArrayList<JToolBar> getNorthToolBarList() {
		//Setting tools
		ArrayList<JToolBar> tbs = new ArrayList<JToolBar>();

		northToolBar.removeAll();
		northToolBar.setFloatable(false);

		//Draw Vertex
		northToolBar.add(drawVertexCommand);
		setDimensionButtons(drawVertexCommand);
		drawVertexCommand.setToolTipText("Draw Vertex");
		drawVertexCommand.setCommand(addCmdV);
		drawVertexCommand.removeListeners();
		drawVertexCommand.addActionListener(this);

		//Draw Edge
		northToolBar.add(drawEdgeCommand);
		setDimensionButtons(drawEdgeCommand);
		drawEdgeCommand.setToolTipText("Draw Edge");
		drawEdgeCommand.setCommand(addCmdE);
		drawEdgeCommand.removeListeners();
		drawEdgeCommand.addActionListener(this);
		
		//Draw Multiline
		northToolBar.add(drawMultilineCommand);
		setDimensionButtons(drawMultilineCommand);
		drawMultilineCommand.setToolTipText("Draw Multiline");
		drawMultilineCommand.setCommand(addCmdM);
		drawMultilineCommand.removeListeners();
		drawMultilineCommand.addActionListener(this);

		//Draw Quadratic Curve
		northToolBar.add(drawQuadCommand);
		setDimensionButtons(drawQuadCommand);
		drawQuadCommand.setToolTipText("Draw Quadratic Curve");
		drawQuadCommand.setCommand(addCmdQ);
		drawQuadCommand.removeListeners();
		drawQuadCommand.addActionListener(this);
		
		//Draw Cubic Curve
		northToolBar.add(drawCubicCommand);
		setDimensionButtons(drawCubicCommand);
		drawCubicCommand.setToolTipText("Draw Cubic Curve");
		drawCubicCommand.setCommand(addCmdCC);
		drawCubicCommand.removeListeners();
		drawCubicCommand.addActionListener(this);
		
		//Draw Arc
		northToolBar.add(drawArcCommand);
		setDimensionButtons(drawArcCommand);
		drawArcCommand.setToolTipText("Draw Arc");
		drawArcCommand.setCommand(addCmdA);
		drawArcCommand.removeListeners();
		drawArcCommand.addActionListener(this);
		
		//Draw Face
		northToolBar.add(drawFaceCommand);
		setDimensionButtons(drawFaceCommand);
		drawFaceCommand.setToolTipText("Draw Face");
		drawFaceCommand.setCommand(addCmdF);
		drawFaceCommand.removeListeners();
		drawFaceCommand.addActionListener(this);

		//Draw Circle
		northToolBar.add(drawCircleCommand);
		setDimensionButtons(drawCircleCommand);
		drawCircleCommand.setToolTipText("Draw Circle");
		drawCircleCommand.setCommand(addCmdC);
		drawCircleCommand.removeListeners();
		drawCircleCommand.addActionListener(this);
		
		tbs.add(northToolBar);
		return tbs;
	}

	/** {@inheritDoc} */
	public ArrayList<JToolBar> getEastToolBarList() {
		ArrayList<JToolBar> tbs = new ArrayList<JToolBar>();

		eastToolBar.removeAll();
		eastToolBar.setFloatable(false);

		tbs.add(eastToolBar);
		return tbs;
	}

	/** {@inheritDoc} */
	public ArrayList<JToolBar> getWestToolBarList() {
		ArrayList<JToolBar> tbs = new ArrayList<JToolBar>();

		westToolBar.removeAll();
		westToolBar.setFloatable(false);

		//Remove Objects
		westToolBar.add(removeObjectsCommand);
		setDimensionButtons(removeObjectsCommand);
		removeObjectsCommand.setToolTipText("Remove Objects");
		removeObjectsCommand.setCommand(addCmdRO);
		removeObjectsCommand.removeListeners();
		removeObjectsCommand.addActionListener(this);
		
		//Objects Info
		westToolBar.add(objectsInfoCommand);
		setDimensionButtons(objectsInfoCommand);
		objectsInfoCommand.setToolTipText("Objects Info");
		objectsInfoCommand.setCommand(addCmdOI);
		objectsInfoCommand.removeListeners();
		objectsInfoCommand.addActionListener(this);
		
		//Move Mouse
		westToolBar.add(moveButton);
		setDimensionButtons(moveButton);
		moveButton.setToolTipText("Move");
		moveButton.setCommand(setMoveMouseCmd);
		moveButton.removeListeners();
		moveButton.addActionListener(this);
		moveButton.setEnabled(false);
		
		//Select
		westToolBar.add(selectButton);
		setDimensionButtons(selectButton);
		selectButton.setToolTipText("Select");
		selectButton.setCommand(selectMouseCommand);
		selectButton.removeListeners();
		selectButton.addActionListener(this);
		
		//Show IDs
		westToolBar.add(showIDsCommand);
		setDimensionButtons(showIDsCommand);
		showIDsCommand.setToolTipText("Show IDs");
		showIDsCommand.setCommand(addCmdS);
		showIDsCommand.removeListeners();
		showIDsCommand.addActionListener(this);
		
		tbs.add(westToolBar);
		return tbs;
	}

	/** {@inheritDoc} */
	public void setInitialInterface() {

	}

	/**
	 * @param arg0 the argument
	 */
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
	 * @param x The "X" coord
	 * @param y The "Y" coord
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
	 * Sets the number formatter.
	 */
	private void setUpFormat() {
		numberFormat = NumberFormat.getNumberInstance(Locale.UK);
		numberFormat.setMaximumFractionDigits(0);
	}

	/** Method which executes the desired action to each command.
	 * @param evt the action event 
	 */
	public void actionPerformed(ActionEvent evt) {

		CommandHolder obj = (CommandHolder) evt.getSource();
		obj.getCommand().execute();
	}

	/** Sets the StateButtons of this Interface. */
	private void setStateButtons() {
		InsaneInterface frame = (InsaneInterface) this.getOwner();
		frame.getStatusBar().enableStateButtons();
		frame.getStatusBar().setStateButtons();
		
		frame.getStatusBar().getGridButton().setEnabled(false);
		frame.getStatusBar().getGridButton().setSelected(false);
		
		frame.getStatusBar().getSnapButton().setEnabled(false);
		frame.getStatusBar().getSnapButton().setSelected(false);
		
		frame.getStatusBar().getKeyBoardButton().setEnabled(true);
		frame.getStatusBar().getKeyBoardButton().setSelected(false);
	}

	@SuppressWarnings("unused")
	private void setDimensionButtons(CmdButton btn) {
		Dimension dim = new Dimension(40, 30);
		btn.setSize(dim);
		btn.setPreferredSize(dim);
		btn.setMinimumSize(dim);
		btn.setMaximumSize(dim);
	}

	/**
	 * This class adds an internal frame listener on this internal interface.
	 * @author Penna, Samuel
	 *
	 */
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

	}// end of this class

	public IView getView() {
		return view;
	}

	public void setViewGL(IView viewGL) {
		this.view = (IViewJOGL) viewGL;
	}

	@Override
	public void setStateUndoRedo() {
		// TODO Auto-generated method stub

	}

	/**
	 * @return the undoList
	 */
	public ArrayList<Command> getUndoList() {
		return undoList;
	}

	/**
	 * @param undoList the undoList to set
	 */
	public void setUndoList(ArrayList<Command> undoList) {
		this.undoList = undoList;
	}

} //end of this class
