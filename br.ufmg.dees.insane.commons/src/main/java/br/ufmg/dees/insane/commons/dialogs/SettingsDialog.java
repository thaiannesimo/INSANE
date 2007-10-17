package br.ufmg.dees.insane.commons.dialogs;

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.ResourceBundle;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.SettingsPanel;

public class SettingsDialog extends JDialog implements ActionListener{

	private static final long serialVersionUID = 1L;

	private InternalInterface parent;
	private ResourceBundle bundle;
	private ArrayList<SettingsPanel> settingsPanel = new ArrayList<SettingsPanel>();

	public SettingsDialog(InternalInterface parent) {
		this.parent = parent;
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.Commons", parent.getOwner().getLocale());
	}

	private void init(){
		JTabbedPane tabbedPane = new JTabbedPane();
		tabbedPane.setTabLayoutPolicy(JTabbedPane.SCROLL_TAB_LAYOUT);
		for(int i = 0; i<settingsPanel.size(); i++){
			tabbedPane.add(settingsPanel.get(i).getLabel(), settingsPanel.get(i));
		}

		JPanel buttonsPanel = new JPanel();
		JButton okButton = new JButton(bundle.getString("btnOk"));
		okButton.addActionListener(this);
		JButton cancelButton = new JButton(bundle.getString("btnCancel"));
		cancelButton.addActionListener(this);
		JButton applyButton = new JButton(bundle.getString("btnApply"));
		applyButton.addActionListener(this);
		buttonsPanel.add(okButton);
		buttonsPanel.add(cancelButton);
		buttonsPanel.add(applyButton);
		
		this.getContentPane().add(tabbedPane, BorderLayout.CENTER);
		this.getContentPane().add(buttonsPanel, BorderLayout.SOUTH);
	}

	public void actionPerformed(ActionEvent e) {
		JButton btn = (JButton)e.getSource();
		if(btn.getActionCommand() == bundle.getString("btnOk")){
			for(int i = 0; i<settingsPanel.size(); i++){
				settingsPanel.get(i).approvedPerform();
			}
			this.dispose();
		}
		if(btn.getActionCommand() == bundle.getString("btnCancel")){
			this.dispose();
		}
		if(btn.getActionCommand() == bundle.getString("btnApply")){
			for(int i = 0; i<settingsPanel.size(); i++){
				settingsPanel.get(i).approvedPerform();
			}
		}
		parent.getView().getController().compose();
		parent.getView().getDrawingArea().repaint();
	}

	public void showDialog(){
		init();
		this.setTitle(bundle.getString("uiSettingsDialog"));
		this.setLocationRelativeTo(parent.getOwner());
		this.setSize(370, 350);
		this.setResizable(false);
		this.setModal(true);
		this.validate();
		this.setVisible(true);
	}

	public ArrayList<SettingsPanel> getSettingsPanel() {
		return settingsPanel;
	}

	public void setSettingsPanel(ArrayList<SettingsPanel> settingsPanel) {
		this.settingsPanel = settingsPanel;
	}
	
	public void addSettingsPanel(SettingsPanel settingsPanel) {
		this.settingsPanel.add(settingsPanel);
	}
	
	public void removeSettingsPanel(SettingsPanel settingsPanel) {
		this.settingsPanel.remove(settingsPanel);
	}
}
