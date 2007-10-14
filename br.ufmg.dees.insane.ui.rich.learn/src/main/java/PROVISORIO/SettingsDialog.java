package PROVISORIO;

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ResourceBundle;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

import br.ufmg.dees.insane.commons.view.InternalInterface;

public class SettingsDialog extends JDialog implements ActionListener {

	private static final long serialVersionUID = 1L;

	private InternalInterface parent;
	private ResourceBundle bundle;
	private ComposerPanelSettings composerPanelSettings;
	private GridPanelSettings gridPanelSettings;
	private ElementPanelSettings elementPanelSettings;
	private NodePanelSettings nodePanelSettings;
	private GaussPanelSettings gaussPanelSettings;
	private PointPanelSettings pointPanelSettings;
	private EquationPanelSettings equationPanelSettings;

	public SettingsDialog(InternalInterface parent) {
		this.parent = parent;
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichLearn", parent.getOwner().getLocale());
		this.composerPanelSettings = new ComposerPanelSettings(parent);
		this.gridPanelSettings = new GridPanelSettings(parent);
		this.elementPanelSettings = new ElementPanelSettings(parent);
		this.nodePanelSettings = new NodePanelSettings(parent);
		this.gaussPanelSettings = new GaussPanelSettings(parent);
		this.pointPanelSettings = new PointPanelSettings(parent);
		this.equationPanelSettings = new EquationPanelSettings(parent);
		init();
	}

	private void init(){
		JTabbedPane tabbedPane = new JTabbedPane();
		tabbedPane.setTabLayoutPolicy(JTabbedPane.SCROLL_TAB_LAYOUT);
		tabbedPane.add(bundle.getString("uiComposersSettingsDialog"), composerPanelSettings);
		tabbedPane.add(bundle.getString("uiGridSettingsDialog"), gridPanelSettings);
		tabbedPane.add(bundle.getString("uiNodesSettingsDialog"), nodePanelSettings);
		tabbedPane.add(bundle.getString("uiGaussSettingsDialog"), gaussPanelSettings);
		tabbedPane.add(bundle.getString("uiPointsSettingsDialog"), pointPanelSettings);
		tabbedPane.add(bundle.getString("uiElementsSettingsDialog"), elementPanelSettings);
		tabbedPane.add(bundle.getString("uiEquationsSettingsDialog"), equationPanelSettings);

		JPanel buttonsPanel = new JPanel();
		JButton okButton = new JButton("OK");
		okButton.addActionListener(this);
		JButton cancelButton = new JButton("Cancel");
		cancelButton.addActionListener(this);
		JButton applyButton = new JButton(bundle.getString("uiApplySettingsDialog"));
		applyButton.addActionListener(this);
		buttonsPanel.add(okButton);
		buttonsPanel.add(cancelButton);
		buttonsPanel.add(applyButton);
		
		this.getContentPane().add(tabbedPane, BorderLayout.CENTER);
		this.getContentPane().add(buttonsPanel, BorderLayout.SOUTH);
	}

	public void actionPerformed(ActionEvent e) {
		JButton btn = (JButton)e.getSource();
		if(btn.getActionCommand() == "OK"){
			elementPanelSettings.approvedPerform();
			nodePanelSettings.approvedPerform();
			gaussPanelSettings.approvedPerform();
			pointPanelSettings.approvedPerform();
			equationPanelSettings.approvedPerform();
			composerPanelSettings.approvedPerform();
			gridPanelSettings.approvedPerform();
			this.dispose();
		}
		if(btn.getActionCommand() == "Cancel"){
			this.dispose();
		}
		if(btn.getActionCommand() == bundle.getString("uiApplySettingsDialog")){
			elementPanelSettings.approvedPerform();
			nodePanelSettings.approvedPerform();
			gaussPanelSettings.approvedPerform();
			pointPanelSettings.approvedPerform();
			equationPanelSettings.approvedPerform();
			composerPanelSettings.approvedPerform();
			gridPanelSettings.approvedPerform();
		}
		parent.getView().getController().compose();
		parent.getView().getDrawingArea().repaint();
	}

	public void showDialog(){
		this.setTitle(bundle.getString("uiSettingsDialog"));
		this.setLocationRelativeTo(parent.getOwner());
		this.setSize(370, 350);
		this.setResizable(false);
		this.setModal(true);
		this.validate();
		this.setVisible(true);
	}
}
