package br.ufmg.dees.insane.ui.rich.learn.learn_view;

import java.util.ResourceBundle;

import javax.swing.GroupLayout;
import javax.swing.JCheckBox;
import javax.swing.JPanel;

import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.SettingsPanel;
import br.ufmg.dees.insane.ui.rich.learn.learn_controller.ElementsComposer;
import br.ufmg.dees.insane.ui.rich.learn.learn_controller.EquationsComposer;
import br.ufmg.dees.insane.ui.rich.learn.learn_controller.GaussComposer;
import br.ufmg.dees.insane.ui.rich.learn.learn_controller.NodesComposer;
import br.ufmg.dees.insane.ui.rich.learn.learn_controller.PointsComposer;
import br.ufmg.dees.insane.ui.rich.learn.learn_controller.RestraintsComposer;

public class ComposerPanelSettings extends SettingsPanel{
	
	private static final long serialVersionUID = 1L;
	
	private InternalInterface parent;
	private ResourceBundle bundle;
	
	private JPanel composersPanel= new JPanel();
    private JCheckBox elementsCheckBox = new JCheckBox();
    private JCheckBox equationsCheckBox = new JCheckBox();
    private JCheckBox gaussCheckBox = new JCheckBox();
    private JCheckBox nodesCheckBox = new JCheckBox();
    private JCheckBox pointsCheckBox = new JCheckBox();
    private JCheckBox restraintsCheckBox = new JCheckBox();
    
	public ComposerPanelSettings(InternalInterface parent){
		this.parent = parent;
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichLearn", parent.getOwner().getLocale());
		this.setLabel(bundle.getString("uiComposersSettingsDialog"));
		
		mountComposersPanel();
		GroupLayout layout = new GroupLayout(this);
		this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(composersPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(composersPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
	}

	private void mountComposersPanel(){
        composersPanel.setBorder(javax.swing.BorderFactory.createTitledBorder(bundle.getString("uiComposersSettingsDialog")));

        nodesCheckBox.setText(bundle.getString("uiNodesComposersSettings"));
        nodesCheckBox.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        nodesCheckBox.setMargin(new java.awt.Insets(0, 0, 0, 0));
        nodesCheckBox.setSelected(parent.getView().getController().getComposer(NodesComposer.NODES_COMPOSER).isOn());
        
        gaussCheckBox.setText(bundle.getString("uiGaussComposersSettings"));
        gaussCheckBox.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        gaussCheckBox.setMargin(new java.awt.Insets(0, 0, 0, 0));
        gaussCheckBox.setSelected(parent.getView().getController().getComposer(GaussComposer.GAUSS_COMPOSER).isOn());
        
        pointsCheckBox.setText(bundle.getString("uiPointsComposersSettings"));
        pointsCheckBox.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        pointsCheckBox.setMargin(new java.awt.Insets(0, 0, 0, 0));
        pointsCheckBox.setSelected(parent.getView().getController().getComposer(PointsComposer.POINTS_COMPOSER).isOn());
        
        elementsCheckBox.setText(bundle.getString("uiElementsComposersSettings"));
        elementsCheckBox.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        elementsCheckBox.setMargin(new java.awt.Insets(0, 0, 0, 0));
        elementsCheckBox.setSelected(parent.getView().getController().getComposer(ElementsComposer.ELEMENTS_COMPOSER).isOn());
        
        equationsCheckBox.setText(bundle.getString("uiEquationsComposersSettings"));
        equationsCheckBox.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        equationsCheckBox.setMargin(new java.awt.Insets(0, 0, 0, 0));
        equationsCheckBox.setSelected(parent.getView().getController().getComposer(EquationsComposer.EQUATIONS_COMPOSER).isOn());
        
        restraintsCheckBox.setText(bundle.getString("uiRestraintsComposersSettings"));
        restraintsCheckBox.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        restraintsCheckBox.setMargin(new java.awt.Insets(0, 0, 0, 0));
        restraintsCheckBox.setSelected(parent.getView().getController().getComposer(RestraintsComposer.RESTRAINTS_COMPOSER).isOn());
        
        javax.swing.GroupLayout composersPanelLayout = new javax.swing.GroupLayout(composersPanel);
        composersPanel.setLayout(composersPanelLayout);
        composersPanelLayout.setHorizontalGroup(
            composersPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(composersPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(composersPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            		.addComponent(restraintsCheckBox)
            		.addComponent(equationsCheckBox)
                    .addComponent(elementsCheckBox)
                    .addComponent(pointsCheckBox)
                    .addComponent(gaussCheckBox)
                    .addComponent(nodesCheckBox))
                .addContainerGap(181, Short.MAX_VALUE))
        );
        composersPanelLayout.setVerticalGroup(
            composersPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(composersPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(nodesCheckBox)
                .addGap(14, 14, 14)
                .addComponent(gaussCheckBox)
                .addGap(14, 14, 14)
                .addComponent(pointsCheckBox)
                .addGap(15, 15, 15)
                .addComponent(elementsCheckBox)
                .addGap(15, 15, 15)
                .addComponent(equationsCheckBox)
                .addGap(15, 15, 15)
                .addComponent(restraintsCheckBox)
                .addContainerGap(79, Short.MAX_VALUE))
        );
	}
	
	public void approvedPerform(){
		parent.getView().getController().getComposer(NodesComposer.NODES_COMPOSER).setIsOn(nodesCheckBox.isSelected());
		
		parent.getView().getController().getComposer(GaussComposer.GAUSS_COMPOSER).setIsOn(gaussCheckBox.isSelected());
		
        parent.getView().getController().getComposer(PointsComposer.POINTS_COMPOSER).setIsOn(pointsCheckBox.isSelected());
        
        parent.getView().getController().getComposer(ElementsComposer.ELEMENTS_COMPOSER).setIsOn(elementsCheckBox.isSelected());
        
        parent.getView().getController().getComposer(EquationsComposer.EQUATIONS_COMPOSER).setIsOn(equationsCheckBox.isSelected());
        
        parent.getView().getController().getComposer(RestraintsComposer.RESTRAINTS_COMPOSER).setIsOn(restraintsCheckBox.isSelected());
	}

}
