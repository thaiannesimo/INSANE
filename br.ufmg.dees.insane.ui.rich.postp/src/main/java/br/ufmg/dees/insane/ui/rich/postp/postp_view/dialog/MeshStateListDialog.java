/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2004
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
 * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-
 * 1307, USA.
 *
 */

package br.ufmg.dees.insane.ui.rich.postp.postp_view.dialog;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JInternalFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;

import br.ufmg.dees.insane.commons.view.ViewState;
import br.ufmg.dees.insane.model.postp.PostpModel;
import br.ufmg.dees.insane.model.postp.StepPostp;
import br.ufmg.dees.insane.ui.rich.postp.postp_controller.PostpController;
import br.ufmg.dees.insane.ui.rich.postp.postp_view.DesktopPostp;
import br.ufmg.dees.insane.ui.rich.postp.postp_view.InterfacePostp;
import br.ufmg.dees.insane.ui.rich.postp.postp_view.PostpViewState;

public class MeshStateListDialog extends JFrame {
	
	/**   */
	private static final long serialVersionUID = 1L;
	
	private DesktopPostp desktop;
	private JInternalFrame intFrame;
	private PostpViewState state;
	private PostpModel postpModel;
	private StepPostp stepPostp;
	
	private Container container;
	private GridBagLayout layout;
	private GridBagConstraints constraints;
	
	private JList panelList;
	
	private JLabel label1;
	private JLabel label2;
	private JLabel label3;
	
	private JButton copyButton1;
	private JButton copyButton2;
	private JButton copyButton3;
	private JButton setScalesButton;
	private JButton viewButton;
	private JButton okButton;
	private JButton cancelButton;
	
	private JTextField textField1;
	private JTextField textField2;
	private JTextField textField3;
	
	private JCheckBox openNewWindowCheckBox = new JCheckBox("Open In a New Window");
	
	private String[] keysList;
	
	private JScrollPane scroll;
	
	public MeshStateListDialog(String[] keys, ViewState vs){
		super("Mesh State");
		this.keysList = new String[keys.length+1];
		this.keysList = keys;
		this.keysList[keysList.length-1] = "";
		this.state = (PostpViewState)vs;
		new Thread(new Runnable(){
			public void run() {
				init();
			}
		}).start();
	}
	
	public void init(){
		Image ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		this.setIconImage(ico);
		
		container = this.getContentPane();
		this.setResizable(false);
		
		layout = new GridBagLayout();
		container.setLayout(layout);
		
		constraints = new GridBagConstraints();
		
		JPanel listPane = new JPanel();
		
		panelList = new JList(keysList);
		panelList.setSize(100,100);
		panelList.setBackground(Color.BLACK);
		panelList.setForeground(Color.GREEN);
		panelList.setVisibleRowCount(5);
		panelList.setFixedCellHeight(20);
		panelList.setFixedCellWidth(300);
		panelList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		panelList.setAutoscrolls(true);
		scroll = new JScrollPane(panelList);
		listPane.add(scroll);
		
		copyButton1 = new JButton(">> Copy   >>");
		copyButton2 = new JButton(">> Copy   >>");
		copyButton3 = new JButton(">> Copy   >>");
		setScalesButton = new JButton("Scales");
		viewButton = new JButton("View");
		okButton = new JButton("    OK    ");
		cancelButton = new JButton("Cancel");
		
		textField1 = new JTextField();
		textField1.setBackground(Color.BLACK);
		textField1.setForeground(Color.GREEN);
		textField1.setEditable(false);
		textField1.setPreferredSize(new Dimension(150,20));
		textField2 = new JTextField();
		textField2.setBackground(Color.BLACK);
		textField2.setForeground(Color.GREEN);
		textField2.setEditable(false);
		textField2.setPreferredSize(new Dimension(150,20));
		textField3 = new JTextField();
		textField3.setBackground(Color.BLACK);
		textField3.setForeground(Color.GREEN);
		textField3.setEditable(false);
		textField3.setPreferredSize(new Dimension(150,20));
		label1 = new JLabel("      X:  ");
		label2 = new JLabel("      Y:  ");
		label3 = new JLabel("      Z:  ");
		
		//adicionando scroll 
		constraints.fill = GridBagConstraints.BOTH;
		addComponent(listPane,0,0,4,6);
		//adicionando espaço vertical entre scroll e os buttons
		constraints.fill = GridBagConstraints.BOTH;
		addComponent(new JLabel("   "),0,5,1,6);
		//adicionando copyButton1 
		constraints.fill = GridBagConstraints.BOTH;
		addComponent(copyButton1,0,6,1,1);
		//adicionando espaços 
		constraints.fill = GridBagConstraints.BOTH;
		addComponent(new JLabel("   "),1,6,1,1);
		//adicionando copyButton2 
		constraints.fill = GridBagConstraints.BOTH;
		addComponent(copyButton2,2,6,1,1);
		//adicionando espaços 
		constraints.fill = GridBagConstraints.BOTH;
		addComponent(new JLabel("   "),3,6,1,1);
		//adicionando copyButton3
		constraints.fill = GridBagConstraints.BOTH;
		addComponent(copyButton3,4,6,1,1);
		//adicionando label1 
		constraints.fill = GridBagConstraints.BOTH;
		addComponent(label1,0,7,1,1);
		//adicionando label2 
		constraints.fill = GridBagConstraints.BOTH;
		addComponent(label2,2,7,1,1);
		//adicionando label3 
		constraints.fill = GridBagConstraints.BOTH;
		addComponent(label3,4,7,1,1);
		//adicionando textField1 
		constraints.fill = GridBagConstraints.BOTH;
		addComponent(textField1,0,8,3,1);
		//adicionando espaços 
		constraints.fill = GridBagConstraints.BOTH;
		addComponent(new JLabel("  "),1,8,1,1);
		//adicionando textField2 
		constraints.fill = GridBagConstraints.BOTH;
		addComponent(textField2,2,8,3,1);
		//adicionando espaços 
		constraints.fill = GridBagConstraints.BOTH;
		addComponent(new JLabel("  "),3,8,1,1);
		//adicionando textField3 
		constraints.fill = GridBagConstraints.BOTH;
		addComponent(textField3,4,8,3,1);
		//adicionando espaços 
		constraints.fill = GridBagConstraints.BOTH;
		addComponent(new JLabel("  "),7,0,1,2);
		
		//adicionando checkBox 
		constraints.fill = GridBagConstraints.BOTH;
		addComponent(openNewWindowCheckBox,8,0,2,1);
		//adicionando espaços 
		constraints.fill = GridBagConstraints.BOTH;
		addComponent(new JLabel("  "),9,0,1,1);
		//adicionando JLabel Scales Settings 
		constraints.fill = GridBagConstraints.BOTH;
		addComponent(new JLabel("  Scales Settings: "),10,0,1,1);
		//adicionando setScalesButton 
		constraints.fill = GridBagConstraints.BOTH;
		addComponent(setScalesButton,10,1,1,1);
		//adicionando espaços 
		constraints.fill = GridBagConstraints.BOTH;
		addComponent(new JLabel("  View Mesh State: "),10,2,1,1);
		//adicionando viewButton 
		constraints.fill = GridBagConstraints.BOTH;
		addComponent(viewButton,10,3,1,1);
		//adicionando espaços 
		constraints.fill = GridBagConstraints.BOTH;
		addComponent(new JLabel("  "),10,4,1,1);
		
		//adicionando espaços 
		constraints.fill = GridBagConstraints.BOTH;
		addComponent(new JLabel("  "),10,5,1,1);
		//adicionando okButton 
		constraints.fill = GridBagConstraints.BOTH;
		addComponent(okButton,10,8,1,1);
		//adicionando espaços 
		constraints.fill = GridBagConstraints.BOTH;
		addComponent(new JLabel("   "),10,8,1,1);
		//adicionando cancelButton 
		constraints.fill = GridBagConstraints.BOTH;
		addComponent(cancelButton,10,9,1,1);
		
		copyButton1.addActionListener(
				new ActionListener(){
					public void actionPerformed(ActionEvent event){
						textField1.setText(addText(panelList));
					}
				});
		
		copyButton2.addActionListener(
				new ActionListener(){
					public void actionPerformed(ActionEvent event){
						textField2.setText(addText(panelList));
					}
				});
		
		copyButton3.addActionListener(
				new ActionListener(){
					public void actionPerformed(ActionEvent event){
						textField3.setText(addText(panelList));
					}
				});
		
		setScalesButton.addActionListener(
				new ActionListener(){
					public void actionPerformed(ActionEvent event){
						new MeshStateScalesDialog(desktop,state);
					}
				});
		
		viewButton.addActionListener(
				new ActionListener(){
					public void actionPerformed(ActionEvent event){
						View(event);
					}
				});
		
		okButton.addActionListener(
				new ActionListener(){
					public void actionPerformed(ActionEvent event){
						//if(textField1.getText().equals("")||textField2.getText().equals("")){
						//		showErrMessage(event);
						//	}else{
						approvedPerform();
						Close(event);
						//	}
					}
				});
		
		cancelButton.addActionListener(
				new ActionListener(){
					public void actionPerformed(ActionEvent event){
						Close(event);
					}
				});
		
		this.setSize(675,250);
		this.setLocation(200,200);
		this.setAlwaysOnTop(true);
		this.setVisible(true);
		this.repaint();
		
	}
	
	public String addText(JList list){
		String text="";
		
		for(int i=0;i<list.getSelectedValues().length;i++){
			text+=((String)list.getSelectedValues()[i]);
		}
		
		return text;
	}
	
	
	private void addComponent(Component component, int row, int column, int width, int height){
		constraints.gridx = column;
		constraints.gridy = row;
		
		constraints.gridwidth = width;
		constraints.gridheight = height;
		
		layout.setConstraints(component, constraints);
		container.add(component);
		
		
	}
	
	public void Close(ActionEvent event){
		this.dispose();
	}
	
	public void View(ActionEvent event){
		this.state.setDeformedOn(true);
		this.state.getMeshStateViewState().setMeshStateOnOff(true);
		this.state.getMeshStateViewState().setXKey(this.textField1.getText());
		this.state.getMeshStateViewState().setYKey(this.textField2.getText());
		this.state.getMeshStateViewState().setZKey(this.textField3.getText());
		((PostpController)((InterfacePostp)((DesktopPostp)this.desktop).getDesktop().getSelectedFrame()).getView().getController()).compose();
		((InterfacePostp)((DesktopPostp)this.desktop).getDesktop().getSelectedFrame()).getView().getDrawingArea().repaint();
		//	((InterfacePostp)((DesktopPostp)this.desktop).getDesktop().getSelectedFrame()).setMeshStateCheckBoxes();
	}
	
	public void showErrMessage(ActionEvent event){
		JOptionPane.showMessageDialog(this, "Set the X and Y fields at least!", "Error Message", JOptionPane.ERROR_MESSAGE);
	}
	
	public void approvedPerform(){
		this.state.setDeformedOn(true);
		if(this.openNewWindowCheckBox.isSelected()){
			InterfacePostp intFrame = new InterfacePostp();
			intFrame.validate();
			intFrame.setPostpModel(this.postpModel);
			intFrame.setModel(this.stepPostp);
			intFrame.setTitle(postpModel.getLabel());
			((DesktopPostp)this.desktop).addInternalFrame(intFrame);
			intFrame.toFront();
			this.state = (PostpViewState)((InterfacePostp)intFrame).getView().getViewState();
			this.state.getMeshStateViewState().setMeshStateOnOff(true);
			this.state.getMeshStateViewState().setXKey(this.textField1.getText());
			this.state.getMeshStateViewState().setYKey(this.textField2.getText());
			this.state.getMeshStateViewState().setZKey(this.textField3.getText());
			intFrame.getView().getController().compose();
			intFrame.getView().getDrawingArea().repaint();
		}else{
			this.state.getMeshStateViewState().setMeshStateOnOff(true);
			this.state.getMeshStateViewState().setXKey(this.textField1.getText());
			this.state.getMeshStateViewState().setYKey(this.textField2.getText());
			this.state.getMeshStateViewState().setZKey(this.textField3.getText());
			((InterfacePostp)((DesktopPostp)this.desktop).getDesktop().getSelectedFrame()).getView().getController().compose();
			((InterfacePostp)((DesktopPostp)this.desktop).getDesktop().getSelectedFrame()).getView().getDrawingArea().repaint();
		}
		//((InterfacePostp)((DesktopPostp)this.desktop).getDesktop().getSelectedFrame()).setMeshStateCheckBoxes();
	}
	
	/**
	 * The method return the intFrame.
	 * @return Returns The intFrame.
	 */
	public JInternalFrame getIntFrame() {
		return intFrame;
	}
	
	/**
	 * The method set the field intFrame from the parameter intFrame.
	 * @param intFrame The intFrame to set.
	 */
	public void setIntFrame(JInternalFrame intFrame) {
		this.intFrame = intFrame;
	}
	
	/**
	 * The method return the parent.
	 * @return Returns The parent.
	 */
	public DesktopPostp getDesktop() {
		return desktop;
	}
	
	/**
	 * The method set the field desktop from the parameter desktop.
	 * @param desktop The desktop to set.
	 */
	public void setDesktop(DesktopPostp desktop) {
		this.desktop = desktop;
	}
	
	/**
	 * The method return the postpModel.
	 * @return Returns The postpModel.
	 */
	public PostpModel getPostpModel() {
		return postpModel;
	}
	
	/**
	 * The method set the field postpModel from the parameter postpModel.
	 * @param postpModel The postpModel to set.
	 */
	public void setPostpModel(PostpModel postpModel) {
		this.postpModel = postpModel;
	}
	
	/**
	 * The method return the stePostp.
	 * @return Returns The stePostp.
	 */
	public StepPostp getStePostp() {
		return stepPostp;
	}
	
	/**
	 * The method set the field stePostp from the parameter stePostp.
	 * @param stePostp The stePostp to set.
	 */
	public void setStePostp(StepPostp stePostp) {
		this.stepPostp = stePostp;
	}
	
	
	
}




