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
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.beans.PropertyVetoException;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.JButton;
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
import br.ufmg.dees.insane.commons.dialogs.SimpleDialog;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.model.prep.GeoPrepModel;
import br.ufmg.dees.insane.ui.rich.prep.view.InternalInterfacePrep;
import br.ufmg.dees.insane.ui.rich.prep.view.ModelList;
import br.ufmg.dees.insane.ui.rich.prep.view.command.SaveOnExitCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.TileViewCommand;

/**
 * A class representing creation dialog on screen.<br>
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since october 2006
 */
public final class ModelSelectionDialog extends SimpleDialog {

    /**
	 * Comment for <code>serialVersionUID</code>
	 */
	private static final long serialVersionUID = 1L;
	public static final int OK_OPTION = 0;
    public static final int CANCEL_OPTION = 1;
    
	private InsaneInterface frame;
	private InternalInterfacePrep intFrame;
    
	private JPanel panelModel = new JPanel();
	private JPanel panelView = new JPanel();
	private JPanel panelButton = new JPanel();
	private JList  panelViewList, panelModelList;
	
	private JButton toFrontBtn, closeViewBtn, addViewBtn, deleteModelBtn,
	                renameViewBtn, closeAllViewBtn;
	private JScrollPane panelScrollView, panelScrollModel;
	
	private int nViewsDtk, nViewsMdl, nModels;
	
	private String[] modelNames, modelViewsName;
	
	private GeoPrepModel current;
	
	private JInternalFrame desktopViews[];
	
    private NumberFormat numberFormat;
    
    private ResourceBundle bundle;
    
//  ****************************************************************************
	
    /**
     * Constructor method, calling super with the especific title.
     *
     * @param parent The parent of the class.
     * @see gui.Interface
     */
    public ModelSelectionDialog(InternalInterfacePrep parent)
    {
    	this.intFrame = parent;
    	this.frame = (InsaneInterface)intFrame.getOwner();
        bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", frame.getLocale());


        if (ModelList.modelList.size() == 0)
        	current = null;
        else
        	current = ModelList.modelList.get(0);
        
        setUpFormat();

        JPanel mainPane = new JPanel();
        mainPane.setLayout(new BorderLayout());
        mainPane.add(getPanelModel(),  BorderLayout.WEST);
        mainPane.add(getPanelView(),   BorderLayout.EAST);
        mainPane.add(getPanelButton(), BorderLayout.SOUTH);
        setPane(mainPane);
        
        // listeners
        addViewBtn.addActionListener(
				new ActionListener(){
					public void actionPerformed(ActionEvent event){
						
						if(panelModelList.getSelectedValues().length!=0)
					    {
					        String view_name = JOptionPane.showInputDialog(frame, 
					        		bundle.getString("dlgMdlSelect_msg2") + current.getName(), 
					        		bundle.getString("dlgMdlSelect_msg3"), JOptionPane.QUESTION_MESSAGE);
					        
					        if (view_name != null)
					        {
					        
					    	InternalInterfacePrep intFrame = new InternalInterfacePrep();
							intFrame.setModel(current);
							intFrame.setTitle(current.getName() + " - " + view_name);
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
							
							((InsaneInterface)intFrame.getOwner()).getStatusBar().addText(bundle.getString("dlgMdlSelect_msg5") +
									"  [ " + view_name + " ]  " + bundle.getString("dlgMdlSelect_msg6") + "  [ " + current.getName() + " ]. ");
					        }// if button ok 
						}
						else
						{
							String message = bundle.getString("dlgMdlSelect_msg7");
							JOptionPane.showMessageDialog(frame, message, 
									bundle.getString("dlgErrorMsg"), JOptionPane.ERROR_MESSAGE);
						}
					}
				});
        
        deleteModelBtn.addActionListener(
				new ActionListener(){
					public void actionPerformed(ActionEvent event){
						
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
				});            

        
        toFrontBtn.addActionListener(
				new ActionListener(){
					public void actionPerformed(ActionEvent event){
						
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
									((InsaneInterface)intFrame.getOwner()).getStatusBar().addText(bundle.getString("dlgMdlSelect_msg9") 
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
				});
        
        
        renameViewBtn.addActionListener(
				new ActionListener(){
					public void actionPerformed(ActionEvent event){
						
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
					            	   view.setTitle(current.getName() + " - " + new_name);
					            	   ((InsaneInterface)intFrame.getOwner()).getStatusBar().addText(bundle.getString("dlgMdlSelect_msg9") + 
					            			   " [ " + old_name + " ] " + bundle.getString("dlgMdlSelect_msg14") + ": " + new_name);
									   updateModelViewsNames();
									   panelViewList.setListData(modelViewsName);
									   panelViewList.repaint();
					                }
					               else
					            	   ((InsaneInterface)intFrame.getOwner()).getStatusBar().addText(bundle.getString("dlgMdlSelect_msg15"));	
					                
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
				});        
        
        
        
        closeViewBtn.addActionListener(
				new ActionListener(){
					public void actionPerformed(ActionEvent event){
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
										((InsaneInterface)intFrame.getOwner()).getStatusBar().addText(bundle.getString("dlgMdlSelect_msg9") + " [ " + view.getName() + " ]  " +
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
				}); 
        
        
        closeAllViewBtn.addActionListener(
				new ActionListener(){
					public void actionPerformed(ActionEvent event){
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
							((InsaneInterface)intFrame.getOwner()).getStatusBar().addText( bundle.getString("dlgMdlSelect_msg17") + 
									" [ " + current.getName() + " ] " +  bundle.getString("dlgMdlSelect_msg18"));
						}
						else
						{
							String message = bundle.getString("dlgMdlSelect_msg7");
							JOptionPane.showMessageDialog(frame, message, 
									bundle.getString("dlgErrorMsg"), JOptionPane.ERROR_MESSAGE);
						}
					}
				});        
        
        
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
        
        
    } // end of the constructor
    
//  ****************************************************************************  
    
    private void updateModelNames()
    {    	    	
   	   ArrayList modelList = new ArrayList();
       modelList = ModelList.modelList;
       
       nModels = modelList.size();
       
       modelNames = new String[nModels];
       GeoPrepModel temp;
       
       for(int i=0; i<nModels; i++)
       { 
       	temp = (GeoPrepModel)modelList.get(i);
       	modelNames[i] = temp.getName();
       }
   }    
    
//  ****************************************************************************
    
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

//  ****************************************************************************   
     
     private JPanel getPanelModel()
     {
        panelModel.setLayout(new GridLayout(1,1,1,1));
        panelModel.setPreferredSize(new Dimension(200,150));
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
        panelScrollModel = new JScrollPane(panelModelList);
     	panelModel.add(panelScrollModel);
        
 		return panelModel;
     }  
     
//  **************************************************************************** 
     
     private JPanel getPanelView()
     {
        panelView.setLayout(new GridLayout(1,1,1,1));
        panelView.setPreferredSize(new Dimension(200,150));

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
     
     private JPanel getPanelButton()
     {   

 		panelButton.setLayout(new GridLayout(2,3,5,5));
		panelButton.setPreferredSize(new Dimension(250,65));
		panelButton.setBorder(BorderFactory.createTitledBorder(""));	
		addViewBtn      = new JButton(bundle.getString("dlgMdlSelect_btn1"));
		toFrontBtn      = new JButton(bundle.getString("dlgMdlSelect_btn2"));
		renameViewBtn   = new JButton(bundle.getString("dlgMdlSelect_btn3"));
		closeViewBtn    = new JButton(bundle.getString("dlgMdlSelect_btn4"));
		closeAllViewBtn = new JButton(bundle.getString("dlgMdlSelect_btn5"));
		deleteModelBtn  = new JButton(bundle.getString("dlgMdlSelect_btn6"));

		
		panelButton.add(addViewBtn);
		panelButton.add(toFrontBtn);
		panelButton.add(renameViewBtn);
		panelButton.add(closeViewBtn);
		panelButton.add(closeAllViewBtn);
		panelButton.add(deleteModelBtn);

  		return panelButton;
     }
	
//  ****************************************************************************
    
    public int showDialog()
    {
        return super.showDialog(frame , bundle.getString("dlgMdlSelect_msg1"));
    }
	
//  ****************************************************************************
	
    /**
     * This method is executed on OK button click.
     *
     */
    public void approvedPerform() {
        try {
			
        } catch (Exception err) {
            Toolkit.getDefaultToolkit().beep();
            this.setVisible(false);
        }
    }
        
//  ****************************************************************************
    
    /**
     * Sets the number formater
     */
    private void setUpFormat() {
        numberFormat = (DecimalFormat)NumberFormat.getNumberInstance(Locale.UK);
        numberFormat.setMaximumFractionDigits(3);
    }
 
//  ****************************************************************************
    
    /** Closes the Model. */
    private void closeModel(GeoPrepModel model)
    {
		String msg = "Close the  [ " + model.getName() + " ]  and its views ?";
		int resp = JOptionPane.showConfirmDialog(null, msg, "Confirmation", 0);
	
		if (resp == 0)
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
    }        
	
//  ****************************************************************************
}
