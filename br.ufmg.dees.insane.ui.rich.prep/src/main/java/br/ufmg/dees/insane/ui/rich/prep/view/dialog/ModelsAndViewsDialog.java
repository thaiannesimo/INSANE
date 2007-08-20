/*
 * > /*
>  * INSANE - Interactive Structural Analysis Environment
>  *
>  * Copyright (C) 2003-2004
>  * Universidade Federal de Minas Gerais
>  * Escola de Engenharia
>  * Departamento de Engenharia de Estruturas
>  *
>  * Author's email :     insane@dees.ufmg.br
>  * Author's Website :   http://www.dees.ufmg.br/insane
>  *
>  * This program is free software; you can redistribute it and/or
>  * modify it under the terms of the GNU General Public License
>  * as published by the Free Software Foundation; either version 2
>  * of the License, or any later version.
>  *
>  * This program is distributed in the hope that it will be useful,
>  * but WITHOUT ANY WARRANTY; without even the implied warranty of
>  * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
>  * GNU General Public License for more details.
>  *
>  * You should have received a copy of the GNU General Public License
>  * along with this program; if not, write to the Free Software
>  * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-
> 1307, USA.
 *
 */

package br.ufmg.dees.insane.ui.rich.prep.view.dialog;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.beans.PropertyVetoException;
import java.util.ArrayList;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JInternalFrame;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

import br.ufmg.dees.insane.commons.InsaneConstants;
import br.ufmg.dees.insane.commons.command.DoesNothingCommand;
import br.ufmg.dees.insane.commons.command.TileViewCommand;
import br.ufmg.dees.insane.commons.view.CmdButton;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.model.prep.GeoPrepModel;
import br.ufmg.dees.insane.model.prep.MeshPrepModel;
import br.ufmg.dees.insane.model.prep.ModelList;
import br.ufmg.dees.insane.model.prep.PrepModel;
import br.ufmg.dees.insane.ui.rich.prep.view.InternalInterfacePrep;
import br.ufmg.dees.insane.ui.rich.prep.view.command.SaveOnExitCommand;

/**
 * A class representing creation dialog on screen.<br>
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since october 2006
 * @version 13/08/2007
 */
public final class ModelsAndViewsDialog extends JDialog implements ActionListener{

    /**
	 * Comment for <code>serialVersionUID</code>
	 */
	private static final long serialVersionUID = 1L;
	
	public static final int OK_OPTION = 0;
    public static final int CANCEL_OPTION = 1;
    private CmdButton btn_Close;
	private InsaneInterface frame;
	private JPanel panelModel = new JPanel();
	private JPanel panelView = new JPanel();
	private JList  panelViewList, panelModelList; 
	private JButton toFrontBtn, closeViewBtn, addViewBtn, deleteModelBtn,
	                renameViewBtn, closeAllViewBtn, newModelBtn;
	private JScrollPane panelScrollView, panelScrollModel;
	private int nViewsDtk, nViewsMdl, nModels;
	private String[] modelNames, modelViewsName;
	private PrepModel current;
	private JInternalFrame desktopViews[];
    private ResourceBundle bundle;
    private Container container;
    
//  ****************************************************************************
	
    /**
     * Constructor method, calling super with the especific title.
     *
     * @param parent The parent of the class.
     * @see gui.Interface
     */
    public ModelsAndViewsDialog(JFrame owner)
    {
    	super(owner, null, true);
    	
    	this.frame = (InsaneInterface)owner;
        bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", frame.getLocale());

        this.setTitle(bundle.getString("dlgMdlSelect_msg1"));

        if (ModelList.modelList.size() == 0)
        	current = null;
        else
        	current = ModelList.modelList.get(0);
        
        initialize();
    }
    
//  ****************************************************************************  
    
    /** Initializes the components (buttons, panels...). */
    private void initialize()
    {
        this.setDimensionComponent(this, new Dimension(380,270));
        this.setLocationRelativeTo(frame); 
        this.setResizable(false);
        this.validate();
        container = getContentPane();
        container.setLayout(new BorderLayout());
        container.add(getPanelModel(),  BorderLayout.WEST);
        container.add(getPanelView(),   BorderLayout.EAST);
        container.add(getPanelButtons(), BorderLayout.SOUTH);
    }  
    
//  ****************************************************************************   
    
    /** Makes the Model panel. */
    private JPanel getPanelModel()
    {
       panelModel.setLayout(new GridLayout(1,1,1,1));
       this.setDimensionComponent(panelModel, new Dimension(185,150));
       panelModel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgMdlSelect_msg19")));
       
       this.updateModelNames();
       panelModelList = new JList(modelNames);
    	panelModelList.setSelectedIndex(0);
    	panelModelList.setSize(120,150);
    	panelModelList.setBackground(Color.WHITE);
    	panelModelList.setForeground(Color.BLUE);
    	panelModelList.setVisibleRowCount(5);
    	panelModelList.setFixedCellHeight(20);
    	panelModelList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    	panelModelList.setAutoscrolls(true);
    	panelModelList.setAutoscrolls(true);
        panelModelList.addListSelectionListener(
               new ListSelectionListener() {
            	   public void valueChanged(ListSelectionEvent e) {

						if(panelModelList.getSelectedValues().length!=0)
					    {
							int i = panelModelList.getSelectedIndex();
					        current = ModelList.modelList.get(i);
					        updateModelViewsNames();
					        panelModelList.repaint();
							panelViewList.setListData(modelViewsName);
							panelViewList.repaint();
							panelView.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgMdlSelect_msg4") + 
									                                             "  [ " + nViewsMdl + " ] "));
						}
					}
				});
    	
       panelScrollModel = new JScrollPane(panelModelList);
    	panelModel.add(panelScrollModel);
       
		return panelModel;
    }      
    
//  **************************************************************************** 
    
    /** Makes the View panel. */
    private JPanel getPanelView()
    {
       panelView.setLayout(new GridLayout(1,1,1,1));
       this.setDimensionComponent(panelView, new Dimension(185,150));

       this.updateModelViewsNames();
       panelView.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgMdlSelect_msg4") + " [ " + nViewsMdl + " ] "));
       panelViewList = new JList(modelViewsName);
       panelViewList.setSize(250,200);
       panelViewList.setBackground(Color.WHITE);
       panelViewList.setForeground(Color.BLACK);
       panelViewList.setVisibleRowCount(5);
       panelViewList.setFixedCellHeight(20);
       panelViewList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
       panelViewList.setAutoscrolls(true); 
       panelScrollView  = new JScrollPane(panelViewList);
       panelView.add(panelScrollView);

		return panelView;    	 
    }    
    
//  ****************************************************************************
    
    /** Makes the Buttons panel. */
    private JPanel getPanelButtons()
    {     
		addViewBtn      = new JButton(bundle.getString("dlgMdlSelect_btn1"));
    	addViewBtn.addActionListener(this);
    	
		toFrontBtn      = new JButton(bundle.getString("dlgMdlSelect_btn2"));
		toFrontBtn.addActionListener(this);
		
		renameViewBtn   = new JButton(bundle.getString("dlgMdlSelect_btn3"));
		renameViewBtn.addActionListener(this);
		
		closeViewBtn    = new JButton(bundle.getString("dlgMdlSelect_btn4"));
		closeViewBtn.addActionListener(this);
		
		closeAllViewBtn = new JButton(bundle.getString("dlgMdlSelect_btn5"));
		closeAllViewBtn.addActionListener(this);
		
		deleteModelBtn  = new JButton(bundle.getString("dlgMdlSelect_btn6"));
		deleteModelBtn.addActionListener(this);
		
        newModelBtn = new CmdButton(bundle.getString("dlgMdlSelect_btn7"));
        newModelBtn.addActionListener(this);
        
        JPanel panelButtons1 = new JPanel();
 		panelButtons1.setLayout(new GridLayout(2,2,5,5));
 		this.setDimensionComponent(panelButtons1, new Dimension(370,80));
 		panelButtons1.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgMdlSelect_msg20")));	
		panelButtons1.add(newModelBtn);
 		panelButtons1.add(addViewBtn);
		panelButtons1.add(deleteModelBtn);
		panelButtons1.add(closeViewBtn);
		//panelButtons1.add(closeAllViewBtn);
		//panelButtons1.add(renameViewBtn);


        // -------------------------------------------------------------------		
    	Dimension dimButtons = new Dimension(120,25);
    	
        btn_Close = new CmdButton(bundle.getString("btnCancel"));
        this.setDimensionComponent(btn_Close, dimButtons);
        btn_Close.addActionListener(this);
        
        JPanel panelButtons2 = new JPanel();
		FlowLayout layout = new FlowLayout(FlowLayout.CENTER);
		layout.setHgap(20);
        panelButtons2.setLayout(layout);
        this.setDimensionComponent(panelButtons2, new Dimension(370,35));
        panelButtons2.add(btn_Close);
		
		//-------------------------------------------------------------------
        JPanel panelButtons = new JPanel();
        panelButtons.setLayout(new BoxLayout(panelButtons, BoxLayout.Y_AXIS));
        this.setDimensionComponent(panelButtons, new Dimension(370,120));
        panelButtons.add(panelButtons1);
        panelButtons.add(panelButtons2);
        
    	return panelButtons;
    }    

//  ****************************************************************************        

    /** Method called from the button CloseAllView. */
    private void closeAllView()
    {
    	if(panelModelList.getSelectedValues().length!=0)
    	{
    		int i = panelModelList.getSelectedIndex();
    		current = ModelList.modelList.get(i);

    		InternalInterface view;

    		for (int k=0; k<nViewsDtk; k++)
    		{
    			view = ((InternalInterface)desktopViews[k]);

    			if (view instanceof InternalInterfacePrep)
    			{
    				if (((InternalInterfacePrep)view).getModel().equals(current) == true)
    				{
    					frame.getDesktop().remove(view);
    				}
    			}
    		}				
    		current.deleteObservers();
    		frame.getDesktop().repaint();
    		updateModelViewsNames();
    		panelViewList.setListData(modelViewsName);
    		panelViewList.repaint();
    		panelView.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgMdlSelect_msg4") +
    				"  [ " + nViewsMdl + " ] "));
    		frame.getStatusBar().addText( bundle.getString("dlgMdlSelect_msg17") + 
    				" [ " + current.getName() + " ] " +  bundle.getString("dlgMdlSelect_msg18"));
    	}
    	else
    	{
    		String message = bundle.getString("dlgMdlSelect_msg7");
    		JOptionPane.showMessageDialog(frame, message, 
    				bundle.getString("dlgErrorMsg"), JOptionPane.ERROR_MESSAGE);
    	}
    }

//  ****************************************************************************
    
    /** Method called from the button CloseView. */
    private void closeView()
    {
    	if(panelViewList.getSelectedValues().length!=0)
    	{
    		int i = panelViewList.getSelectedIndex();
    		String mdl_vn = modelViewsName[i];

    		InternalInterface view;

    		for (int k=0; k<nViewsDtk; k++)
    		{
    			view = ((InternalInterface)desktopViews[k]);
    			if (view instanceof InternalInterfacePrep)
    			{
    				if (mdl_vn.equalsIgnoreCase(view.getName()) == true)
    				{
    					frame.getDesktop().remove(view);
    					frame.getDesktop().repaint();
    					((InternalInterfacePrep)view).getModel().deleteObserver(view);
    					updateModelViewsNames();
    					panelViewList.setListData(modelViewsName);
    					panelViewList.repaint();
    					panelView.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgMdlSelect_msg4") + " [ " + nViewsMdl + " ] "));
    					frame.getStatusBar().addText(bundle.getString("dlgMdlSelect_msg9") + " [ " + view.getName() + " ]  " +
    							bundle.getString("dlgMdlSelect_msg16") + " [ " + current.getName() + " ]. ");
    				}
    			}
    		}
    	}
    	else
    	{
    		String message = bundle.getString("dlgMdlSelect_msg8");
    		JOptionPane.showMessageDialog(frame, message, 
    				bundle.getString("dlgErrorMsg"), JOptionPane.ERROR_MESSAGE);
    	}
    }

    
//  ****************************************************************************
    
    /** Method called from the button RenameView. */
    private void renameView()
    {			
    	if(panelViewList.getSelectedValues().length!=0)
    	{
    		int i = panelViewList.getSelectedIndex();
    		String mdl_vn = modelViewsName[i];

    		InternalInterface view;
    		for (int k=0; k<nViewsDtk; k++)
    		{
    			view = ((InternalInterface)desktopViews[k]);
    			if (mdl_vn.equalsIgnoreCase(view.getName()) == true)
    			{
    				String old_name = view.getName();
    				String new_name = JOptionPane.showInputDialog(frame, 
    						bundle.getString("dlgMdlSelect_msg11") + " < " + old_name + " > " +
    						bundle.getString("dlgMdlSelect_msg12") + ":", 
    						bundle.getString("dlgMdlSelect_msg13"), JOptionPane.QUESTION_MESSAGE);
    				if (new_name != null)
    				{
    					view.setName(new_name);
    					view.setTitle(bundle.getString("gIntFrameGeo") + current.getName() + " - " + new_name);
    					frame.getStatusBar().addText(bundle.getString("dlgMdlSelect_msg9") + 
    							" [ " + old_name + " ] " + bundle.getString("dlgMdlSelect_msg14") + ": " + new_name);
    					updateModelViewsNames();
    					panelViewList.setListData(modelViewsName);
    					panelViewList.repaint();
    				}
    				else
    					frame.getStatusBar().addText(bundle.getString("dlgMdlSelect_msg15"));	

    				frame.getDesktop().repaint();
    			}
    		}
    	}
    	else
    	{
    		String message = bundle.getString("dlgMdlSelect_msg8");
    		JOptionPane.showMessageDialog(frame, message, 
    				bundle.getString("dlgErrorMsg"), JOptionPane.ERROR_MESSAGE);
    	}
    }
  
//  ****************************************************************************
    
    /** Method called from the button ToFront. */
    private void setIntFrameToFront()
    {
    	if(panelViewList.getSelectedValues().length!=0)
    	{
    		int i = panelViewList.getSelectedIndex();
    		String mdl_vn = modelViewsName[i];

    		InternalInterface view;
    		for (int k=0; k<nViewsDtk; k++)
    		{
    			view = ((InternalInterface)desktopViews[k]);
    			if (mdl_vn.equalsIgnoreCase(view.getName()) == true)
    			{
    				view.toFront();
    				frame.getDesktop().repaint();
    				frame.getStatusBar().addText(bundle.getString("dlgMdlSelect_msg9") 
    						+ "  [ " + view.getName() + " ] " + bundle.getString("dlgMdlSelect_msg10"));
    			}
    		}
    	}
    	else
    	{
    		String message = bundle.getString("dlgMdlSelect_msg8");
    		JOptionPane.showMessageDialog(frame, message, 
    				bundle.getString("dlgErrorMsg"), JOptionPane.ERROR_MESSAGE);
    	}
    }
        
//  ****************************************************************************
  
    /** Method called from the button DeleteModel. */
    private void deleteModel()
    {
    	if(panelModelList.getSelectedValues().length!=0)
    	{
    		closeModel(current);

    		if (ModelList.modelList.size() == 0)
    			current = null;
    		else
    			current = ModelList.modelList.get(0);

    		updateModelNames();
    		panelModelList.setListData(modelNames);
    		panelModelList.repaint();

    		updateModelViewsNames();
    		panelViewList.setListData(modelViewsName);
    		panelViewList.repaint();
    		panelView.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgMdlSelect_msg4") 
    				+ " [ " + nViewsDtk + " ] "));
    	}
    	else
    	{
    		String message = bundle.getString("dlgMdlSelect_msg7");
    		JOptionPane.showMessageDialog(frame, message, 
    				bundle.getString("dlgErrorMsg"), JOptionPane.ERROR_MESSAGE);
    	}
	}
    
//  ****************************************************************************
    
    /** Method called from the button AddModel. */
    private void newModel()
    {	
		// Input the model and view name;
		ModelNameDialog dlg = new ModelNameDialog(frame);

		if (dlg.getOptionButton() == 0)
		{
			GeoPrepModel mdl = new GeoPrepModel();
			mdl.setName(dlg.getModelName());

			// makes the Intenal Frame
			InternalInterfacePrep newIntFrame = new InternalInterfacePrep();
			newIntFrame.setModel(mdl);
	    	newIntFrame.setTitle(bundle.getString("gIntFrameGeo") + dlg.getModelName() + " - v1");
	    	newIntFrame.setName("v1");
			
			mdl.addObserver(newIntFrame);
			frame.addInternalFrame(newIntFrame);
			ModelList.modelList.add(mdl);
			
    		updateModelNames();
    		updateModelViewsNames();
    		panelModelList.setListData(modelNames);
    		panelModelList.repaint();
			frame.getStatusBar().addText(bundle.getString("cmdNew_msg1") + dlg.getModelName() + bundle.getString("cmdNew_msg2"));
		}
		else
		{
			this.frame.getStatusBar().addText(bundle.getString("cmdNew_msg3"));
		}
    }    
       
//  ****************************************************************************
    
    /** Method called from the button AddView. */
    private void addNewView()
    {				
    	if(panelModelList.getSelectedValues().length!=0)
    	{
    		String view_name = JOptionPane.showInputDialog(frame, 
    				bundle.getString("dlgMdlSelect_msg2") + current.getName(), 
    				bundle.getString("dlgMdlSelect_msg3"), JOptionPane.QUESTION_MESSAGE);

    		if (view_name != null)
    		{

    			InternalInterfacePrep intFrame = new InternalInterfacePrep();
    			intFrame.setModel(current);
    			intFrame.setTitle(bundle.getString("gIntFrameGeo") + current.getName() + " - " + view_name);
    			intFrame.setName(view_name);

    			current.addObserver(intFrame);

    			frame.addInternalFrame(intFrame);

    			// organiza as janelas
    			TileViewCommand cmd = new TileViewCommand(intFrame);
    			cmd.execute();

    			updateModelViewsNames();

    			panelViewList.setListData(modelViewsName);
    			panelViewList.repaint();
    			panelView.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgMdlSelect_msg4") +
    					" [ " + nViewsMdl + " ]"));

    			frame.getStatusBar().addText(bundle.getString("dlgMdlSelect_msg5") +
    					"  [ " + view_name + " ]  " + bundle.getString("dlgMdlSelect_msg6") + "  [ " + current.getName() + " ]. ");
    		}
    	}
    	else
    	{
    		String message = bundle.getString("dlgMdlSelect_msg7");
    		JOptionPane.showMessageDialog(frame, message, 
    				bundle.getString("dlgErrorMsg"), JOptionPane.ERROR_MESSAGE);
    	}
	}
    
//	****************************************************************************
	 
    /** The actionPerformed method. */
    public void actionPerformed(ActionEvent e) {
        
        if(e.getSource() == addViewBtn)     	{ this.addNewView(); }
        if(e.getSource() == deleteModelBtn) 	{ this.deleteModel(); }
        if(e.getSource() == toFrontBtn) 		{ this.setIntFrameToFront(); }
        if(e.getSource() == renameViewBtn) 		{ this.renameView(); }
        if(e.getSource() == closeViewBtn)   	{ this.closeView(); }
        if(e.getSource() == closeAllViewBtn)	{ this.closeAllView(); }
        if(e.getSource() == newModelBtn) 	    { this.newModel(); }
        if(e.getSource() == btn_Close) 	    	{ this.setVisible(false); }
    }    
    
//  ****************************************************************************  
    
    /** It's update the name of the Models. */
    private void updateModelNames()
    {    	    	
    	   ArrayList<PrepModel> modelList = ModelList.modelList;
           
           nModels = modelList.size();
           
           modelNames = new String[nModels];
           PrepModel model;
           
           for(int i=0; i<nModels; i++)
           { 
           		model = modelList.get(i);
           		String type = "";
           		if (model instanceof GeoPrepModel)  { type = " < geo >"; }
           		if (model instanceof MeshPrepModel) { type = " < msh >"; }
           		modelNames[i] = model.getName() + type; 
           }
   }    
    
//  ****************************************************************************
    
    /** It's update the name of the Views. */
    private void updateModelViewsNames()
    {
        desktopViews = frame.getDesktop().getAllFrames();
        nViewsDtk = desktopViews.length;

 	    // gets all observers of the current model
        if (current != null)
        	nViewsMdl = current.countObservers();
        else
        	nViewsMdl = 0;
        modelViewsName = new String[nViewsMdl];
        
        int j = 0;
        InternalInterface view;
        
        for (int k=0; k<nViewsDtk; k++)
        {
        	view = ((InternalInterface)desktopViews[k]);
        	
			if (view instanceof InternalInterfacePrep)
			{
				if ( ((InternalInterfacePrep)view).getModel().equals(current) == true)
				{
					modelViewsName[j] = view.getName();
					j++;
				}
			}
        }  
    }
 
//   ****************************************************************************
   	
   	/** Sets the dimensions for the components. */
   	private void setDimensionComponent(Component comp, Dimension dim)
   	{
   		comp.setSize(dim);
   		comp.setPreferredSize(dim);
   		comp.setMinimumSize(dim);
   		comp.setMaximumSize(dim);
  	}   
   	
//  ****************************************************************************
    
    /** Closes the Model. */
    private void closeModel(PrepModel model)
    {
    	if (model.isModified() == true)
    	{
    		int value = 10;
    		value = JOptionPane.showConfirmDialog(frame,
    				"Save the changes in " + model.getName() + " before close it ?", "Save changes and Close",
    				JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

    		if (value == JOptionPane.YES_OPTION)
    		{
    			SaveOnExitCommand save = new SaveOnExitCommand(frame, model);
    			save.execute();
    		}
    	}

    	JInternalFrame[] desktopViews = frame.getDesktop().getAllFrames();
    	int nViewsDtk = desktopViews.length;
    	InternalInterface view;

    	for (int k=0; k<nViewsDtk; k++)
    	{
    		view = (InternalInterface)desktopViews[k];

    		if (view instanceof InternalInterfacePrep)
    		{
    			if ( ((InternalInterfacePrep)view).getModel().equals(model) == true)
    				frame.getDesktop().remove(view);
    		}
    	}
    	model.deleteObservers();
    	ModelList.modelList.remove(model);

    	frame.getDesktop().repaint();
    	frame.getStatusBar().addText("The model  [ " + model.getName() + " ]  was closed.");

    	desktopViews = frame.getDesktop().getAllFrames();

    	if (desktopViews.length != 0)
    	{
    		InternalInterface currentView = (InternalInterface)desktopViews[0];
    		try{
    			currentView.setSelected(true);
    		}catch (PropertyVetoException e){
    			e.printStackTrace();
    		}
    	}

    	if (ModelList.modelList.size() == 0)
    	{
    		frame.getStatusBar().disableStateButtons();
    		frame.getItemClose().setCommand(new DoesNothingCommand());
    		frame.getItemSave().setCommand(new DoesNothingCommand());
    		frame.getItemSaveAs().setCommand(new DoesNothingCommand());
    		if (desktopViews.length == 0)
    		{
    			frame.setInitialInterface();
    			frame.getStatusBar().setModuleButtons(InsaneConstants.MODULE_NONE);
    		}
    	}
    }        
	
//  ****************************************************************************
}
