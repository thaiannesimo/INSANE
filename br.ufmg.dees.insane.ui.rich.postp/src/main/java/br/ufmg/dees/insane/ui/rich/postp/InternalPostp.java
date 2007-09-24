/*
 * INSANE - Interactive Structural Analysis Environment
 * 
 * Copyright (C) 2003-2004 Universidade Federal de Minas Gerais Escola de Engenharia Departamento de
 * Engenharia de Estruturas
 * 
 * Author's email : insane@dees.ufmg.br Author's Website : http://www.dees.ufmg.br/insane
 * 
 * This program is free software; you can redistribute it and/or modify it under the terms of the
 * GNU General Public License as published by the Free Software Foundation; either version 2 of the
 * License, or any later version.
 * 
 * This program is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without
 * even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
 * General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License along with this program; if
 * not, write to the Free Software Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA 02111-
 * 1307, USA.
 */
package br.ufmg.dees.insane.ui.rich.postp;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.JMenu;
import javax.swing.JPanel;
import javax.swing.JToolBar;
import javax.swing.WindowConstants;

import br.ufmg.dees.insane.commons.InsaneConstants;
import br.ufmg.dees.insane.commons.InsaneProperties;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InsaneInternalInterface;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.model.postp.PostpModel;
import br.ufmg.dees.insane.model.postp.StepPostp;
import br.ufmg.dees.insane.parser.ParserHalfEdge;
import br.ufmg.dees.insane.ui.rich.postp.postp_controller.PostpController;
import br.ufmg.dees.insane.ui.rich.postp.postp_view.PostpView;
import br.ufmg.dees.insane.ui.rich.postp.postp_view.PostpViewState;

public class InternalPostp extends InsaneInternalInterface{
	
	/**
	 *
	 */
	private static final long serialVersionUID = 1L;
	
	private PostpView view = new PostpView(this);
	private InsaneProperties properties = new InsaneProperties();
	private ParserHalfEdge parser;
	private ArrayList<HalfEdgeDataStructure> halfEdgeModelList;
	private PostpModel postpModel;
	private StepPostp stepPostp;
	private JPanel drawArea = new JPanel();
	private NumberFormat numberFormat;
	
	/**
	 * The Constructor: construct this internal inteface
	 */
	public InternalPostp(){
		try{
			init();
		}catch(Exception e){
			e.printStackTrace();
		}
	}
	
	/**
	 * It's called by the constructor. <br>
	 * Sets Panels, components and provides a window listener.
	 */
	private void init() throws Exception{
		setUpFormat();
		this.setTitle("INSANE POSTP " + this.getProperties().getVersion());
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
	
	@Override
	public int getModule(){
		return InsaneConstants.MODULE_POSTPROCESSOR;
	}
	
	/**
	 * Sets the Model.
	 * @param mdl The Model to be set.
	 */
	public void setModel(StepPostp stepPostp){
		this.stepPostp = stepPostp;
		parser = new ParserHalfEdge(stepPostp);
		this.halfEdgeModelList = parser.getHalfEdgeList();
		if(this.halfEdgeModelList != null){
			((PostpController)this.view.getController()).setModel(this.halfEdgeModelList);
		}
		((PostpController)this.view.getController()).setView(this.view);
		(this.view).getDrawingArea().setZoom(((PostpViewState)this.view.getViewState()).getLimits());
		(this.view).getDrawingArea().setPrecision(((PostpViewState)this.view.getViewState()).getPrecision());
		(this.view).getDrawingArea().setSnap(false);
		(this.view).getDrawingArea().setGridColor(((PostpViewState)this.view.getViewState()).gridColor);
		(this.view).getDrawingArea().setGrid((this.view.getViewState()).isGridOn());
		(this.view).getDrawingArea().setGrid(false);
		(this.view).getDrawingArea().setGridIncs(((PostpViewState)this.view.getViewState()).getGridXInc(), ((PostpViewState)this.view.getViewState()).getGridYInc());
		(this.view).getDrawingArea().setBackground(((PostpViewState)this.view.getViewState()).bgcolor);
		this.getView().getViewState().setDistort(false);
		this.getView().getDrawingArea().setDistort(false);
		this.view.getController().compose();
		this.view.getController().fit();
	} 
	
	public synchronized void setStep(StepPostp stepPostp){
		parser = new ParserHalfEdge(stepPostp);
		this.stepPostp = stepPostp;
		this.halfEdgeModelList = parser.getHalfEdgeList();
		((PostpController)this.view.getController()).setModel(this.halfEdgeModelList);
		this.getView().getViewState().setDistort(false);
		this.getView().getDrawingArea().setDistort(false);
		this.view.getController().compose();
		this.view.getDrawingArea().repaint();
	}
	
	/**
	 * Returns the properties.
	 * @return The properties.
	 */
	public InsaneProperties getProperties(){
		return properties;
	}
	
	@Override
	public ArrayList<JMenu> getMenuList(){
		// Setting Menus
		ArrayList<JMenu> menus = new ArrayList<JMenu>();
		return menus;
	}
	
	@Override
	public ArrayList<JToolBar> getNorthToolBarList(){
		// Setting tools
		ArrayList<JToolBar> tbs = new ArrayList<JToolBar>();
		return tbs;
	}
	
	@Override
	public ArrayList<JToolBar> getEastToolBarList(){
		ArrayList<JToolBar> tbs = new ArrayList<JToolBar>();
		return tbs;
	}
	
	@Override
	public ArrayList<JToolBar> getWestToolBarList(){
		ArrayList<JToolBar> tbs = new ArrayList<JToolBar>();
		return tbs;
	}
	
	@Override
	public void setInitialInterface(){
		((PostpViewState)this.view.getViewState()).setDistort(true);
		(this.view).getDrawingArea().setDistort(true);
		(this.view).getDrawingArea().setRepainting(true);
		(this.view).getDrawingArea().repaint();
		drawArea.removeAll();
		drawArea.add((this.view).getDrawingArea(), BorderLayout.CENTER);
		(this.view).getDrawingArea().removeAllCommands();
		(this.view).getDrawingArea().setCursor();
		drawArea.repaint();
		drawArea.updateUI();
		this.repaint();
	}
	
	public void setAllLabels(Locale arg0){
		// TODO Auto-generated method stub
	}
	
	/**
	 * Adds a Command to the undoList.
	 * @param cmd a the desired command
	 */
	public void addToUndo(Command cmd){
		
	}
	
	/**
	 * Adds a Command to the redoList.
	 * @param cmd a the desired command
	 */
	public void addToRedo(Command cmd){
		
	}
	
	/** Disables the redo command. */
	public void nothingToRedo(){
		
	}
	
	/** Disables the undo command. */
	public void nothingToUndo(){
		
	}
	
	/**
	 * Sets the Status Bar coord text.
	 * @param x The first "X" coordinate.
	 * @param y The second "Y" coordinate.
	 */
	public void setCoord(String x, String y){
		InsaneInterface owner = ((InsaneInterface)this.getOwner());
		owner.setCoord("", "", "");
	}
	
	/**
	 * Sets the Status Bar message.
	 * @param str The text to be shown
	 */
	public void setMessage(String str){
		// this.messageField.setText(str);
	}
	
	/**
	 * Sets the number formater
	 */
	private void setUpFormat(){
		numberFormat = NumberFormat.getNumberInstance(Locale.UK);
		numberFormat.setMaximumFractionDigits(0);
	}
	
	/** Sets the StateButtons of this Interface. */
	public void setStateButtons(){
		
	}
	
	/**
	 * The method return the model.
	 * @return Returns The model.
	 */
	public StepPostp getModel(){
		return this.stepPostp;
	}
	
	/**
	 * The method return the postpModel.
	 * @return Returns The postpModel.
	 */
	public PostpModel getPostpModel(){
		return postpModel;
	}
	
	/**
	 * The method set the field postpModel from the parameter postpModel.
	 * @param postpModel The postpModel to set.
	 */
	public void setPostpModel(PostpModel postpModel){
		this.postpModel = postpModel;
	}
	
	@Override
	public PostpView getView(){
		return view;
	}
	
	public void setView(PostpView view){
		this.view = view;
	}
	
	@Override
	public void setStateUndoRedo(){
		// TODO Auto-generated method stub
		
	}
// *************************************************************************
}// end of this class
