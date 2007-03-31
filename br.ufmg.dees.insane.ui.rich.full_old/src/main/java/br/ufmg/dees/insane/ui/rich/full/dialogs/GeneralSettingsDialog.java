/*
* INSANE - Interactive Structural Analysis Environment
*
* Copyright (C) 2003-2005
* Universidade Federal de Minas Gerais
* Escola de Engenharia
* Departamento de Engenharia de Estruturas
* 
* Author's email :    insane@dees.ufmg.br
* Author's website :  http://www.dees.ufmg.br/insane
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
package br.ufmg.dees.insane.ui.rich.full_old.dialogs;

import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JColorChooser;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import br.ufmg.dees.insane.commons.dialogs.SimpleDialog;
import br.ufmg.dees.insane.model.ModelState;
import br.ufmg.dees.insane.ui.rich.full_old.InsaneInternalInterface;
import br.ufmg.dees.insane.ui.rich.full_old.command.LastZoomCommand;

/**
 * A class representing creation dialog on screen.<br>
 *
 * @author Fonseca, Flavio & Pitangueira, Roque
 * @see gui.InsaneInternalInterface
 * @since July 2004
 */
public final class GeneralSettingsDialog extends SimpleDialog {
	
	private static final long serialVersionUID = 1L;
	private InsaneInternalInterface parent;
    private JPanel generalPane = new JPanel();
    private JPanel colorsPane = new JPanel();
    private JPanel genPane = new JPanel();
    
	private JTextField backColorField = new JTextField();
    private JTextField pointColorField = new JTextField();
    private JTextField lineColorField = new JTextField();
    private JTextField markColorField = new JTextField();
    private JTextField controlPointColorField = new JTextField();
    private JTextField divisionNodeColorField = new JTextField();
    private JTextField previewLineColorField = new JTextField();
    private JTextField globalAxisColorField = new JTextField();
	private JTextField localAxisColorField = new JTextField();
	private JTextField deformColorField = new JTextField();
	
	private JButton chooseBackColor = new JButton();
    private JButton choosePointColor = new JButton();
    private JButton chooseLineColor = new JButton();
    private JButton chooseMarkColor = new JButton();
    private JButton chooseControlPointColor = new JButton();
    private JButton chooseDivisionNodeColor = new JButton();
    private JButton choosePreviewLineColor = new JButton();
	private JButton chooseGlobalAxisColor = new JButton();
	private JButton chooseLocalAxisColor = new JButton();
	private JButton chooseDeformColor = new JButton();
	
    private String[] precisionStr = {"0", "0.0", "0.00", "0.000", "0.0000", "0.00000", "0.000000", "0.0000000", "0.00000000"};
    private JComboBox precision = new JComboBox(precisionStr);
    private NumberFormat numberFormat;
    private ModelState state;
	
//*****************************************************************************
	
    /**
     * Constructor method, calling super with the especific title.
     *
     * @param parent The parent of the class.
     * @see gui.InsaneInternalInterface
     */
    public GeneralSettingsDialog(InsaneInternalInterface parent, ModelState s) {
    	this.parent = parent;
        state = s;
		
		chooseBackColor.setText(parent.getResourceBundle().getString("gChooseButton"));
		choosePointColor.setText(parent.getResourceBundle().getString("gChooseButton"));
		chooseLineColor.setText(parent.getResourceBundle().getString("gChooseButton"));
		chooseMarkColor.setText(parent.getResourceBundle().getString("gChooseButton"));
		chooseControlPointColor.setText(parent.getResourceBundle().getString("gChooseButton"));
		chooseDivisionNodeColor.setText(parent.getResourceBundle().getString("gChooseButton"));
		choosePreviewLineColor.setText(parent.getResourceBundle().getString("gChooseButton"));
		chooseGlobalAxisColor.setText(parent.getResourceBundle().getString("gChooseButton"));
		chooseLocalAxisColor.setText(parent.getResourceBundle().getString("gChooseButton"));
		chooseDeformColor.setText(parent.getResourceBundle().getString("gChooseButton"));
		
        setUpFormat();
		
        //Sets fields according to model
        precision.setSelectedIndex(state.getPrecision());
        
		//Sets the colors panel
        colorsPane.setLayout(new GridLayout(10,3,2,2));
        colorsPane.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createTitledBorder(parent.getResourceBundle().getString("dGenSDialog01")),
        BorderFactory.createEmptyBorder(2,2,2,2)));
		colorsPane.setMaximumSize(new Dimension(500,300));
        
		colorsPane.add(new JLabel(parent.getResourceBundle().getString("dGenSDialog02")));
        backColorField.setEditable(false);
        backColorField.setBackground(state.getBackground());
        colorsPane.add(backColorField);
        colorsPane.add(chooseBackColor);
        chooseBackColor.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                backColorActionPerformed(e);
            }
        } );
        colorsPane.add(new JLabel(parent.getResourceBundle().getString("dGenSDialog03")));
        pointColorField.setEditable(false);
        pointColorField.setBackground(state.pointColor);
        colorsPane.add(pointColorField);
        colorsPane.add(choosePointColor);
        choosePointColor.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                pointColorActionPerformed(e);
            }
        } );
        colorsPane.add(new JLabel(parent.getResourceBundle().getString("dGenSDialog04")));
        lineColorField.setEditable(false);
        lineColorField.setBackground(state.lineColor);
        colorsPane.add(lineColorField);
        colorsPane.add(chooseLineColor);
        chooseLineColor.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                lineColorActionPerformed(e);
            }
        } );
        colorsPane.add(new JLabel(parent.getResourceBundle().getString("dGenSDialog05")));
        markColorField.setEditable(false);
        markColorField.setBackground(state.markColor);
        colorsPane.add(markColorField);
        colorsPane.add(chooseMarkColor);
        chooseMarkColor.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                markColorActionPerformed(e);
            }
        } );
		colorsPane.add(new JLabel(parent.getResourceBundle().getString("dGenSDialog06")));
        controlPointColorField.setEditable(false);
        controlPointColorField.setBackground(state.controlPointColor);
        colorsPane.add(controlPointColorField);
        colorsPane.add(chooseControlPointColor);
        chooseControlPointColor.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                controlPointColorActionPerformed(e);
            }
        } );
		colorsPane.add(new JLabel(parent.getResourceBundle().getString("dGenSDialog07")));
        divisionNodeColorField.setEditable(false);
        divisionNodeColorField.setBackground(state.divisionNodeColor);
        colorsPane.add(divisionNodeColorField);
        colorsPane.add(chooseDivisionNodeColor);
        chooseDivisionNodeColor.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                divisionNodeColorActionPerformed(e);
            }
        } );
		colorsPane.add(new JLabel(parent.getResourceBundle().getString("dGenSDialog08")));
        previewLineColorField.setEditable(false);
        previewLineColorField.setBackground(state.previewElementColor);
        colorsPane.add(previewLineColorField);
        colorsPane.add(choosePreviewLineColor);
        choosePreviewLineColor.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                previewLineColorActionPerformed(e);
            }
        } );
		colorsPane.add(new JLabel(parent.getResourceBundle().getString("dGenSDialog09")));
        globalAxisColorField.setEditable(false);
        globalAxisColorField.setBackground(state.globalAxisColor);
        colorsPane.add(globalAxisColorField);
        colorsPane.add(chooseGlobalAxisColor);
        chooseGlobalAxisColor.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                globalAxisColorActionPerformed(e);
            }
        } );
		colorsPane.add(new JLabel(parent.getResourceBundle().getString("dGenSDialog10")));
        localAxisColorField.setEditable(false);
        localAxisColorField.setBackground(state.localAxisColor);
        colorsPane.add(localAxisColorField);
        colorsPane.add(chooseLocalAxisColor);
        chooseLocalAxisColor.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                localAxisColorActionPerformed(e);
            }
        } );
		colorsPane.add(new JLabel(parent.getResourceBundle().getString("dGenSDialog11")));
        deformColorField.setEditable(false);
        deformColorField.setBackground(state.deformColor);
        colorsPane.add(deformColorField);
        colorsPane.add(chooseDeformColor);
        chooseDeformColor.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                deformColorActionPerformed(e);
            }
        } );
		
        //Sets internal general panel
        genPane.setLayout(new GridLayout(1,2,2,2));
        genPane.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createTitledBorder(parent.getResourceBundle().getString("dGenSDialog12")),
        BorderFactory.createEmptyBorder(2,2,2,2)));
		genPane.setMaximumSize(new Dimension(500,55));
        genPane.add(new JLabel(parent.getResourceBundle().getString("dGenSDialog12") + ":"));
        genPane.add(precision);
		
        //Sets general panel
        generalPane.setLayout(new BoxLayout(generalPane, BoxLayout.Y_AXIS));
        generalPane.add(genPane);
		generalPane.setMaximumSize(new Dimension(500,55));
        generalPane.add(colorsPane);
		
		setPane(generalPane);
		
    }
	
//*****************************************************************************
    
    public int showDialog() {
    	return super.showDialog(parent, parent.getResourceBundle().getString("dGenSDialog13"));
    }
	
//*****************************************************************************
	
    /**
     * This method is executed on OK button click.
     *
     */
    public void approvedPerform() {
        try {
            
			state.setBackground(backColorField.getBackground());
            state.pointColor = pointColorField.getBackground();
            state.lineColor = lineColorField.getBackground();
            state.markColor = markColorField.getBackground();
            state.controlPointColor = controlPointColorField.getBackground();
			state.divisionNodeColor = divisionNodeColorField.getBackground();
			state.previewElementColor = previewLineColorField.getBackground();
			state.globalAxisColor = globalAxisColorField.getBackground();
			state.localAxisColor = localAxisColorField.getBackground();
			state.deformColor = deformColorField.getBackground();
			
			state.setPrecision(precision.getSelectedIndex());
			
			parent.setModel(parent.getModel());
            this.setVisible(false);
			
			LastZoomCommand cmd = new LastZoomCommand(parent);
			cmd.execute();
			
        } catch (Exception err) {
            Toolkit.getDefaultToolkit().beep();
            this.setVisible(false);
        }
    }
    
//*****************************************************************************

    private void backColorActionPerformed(ActionEvent e) {
        backColorField.setBackground(JColorChooser.showDialog(this, parent.getResourceBundle().getString("dGenSDialog14"), backColorField.getBackground()));
    }
    
//*****************************************************************************
	
    private void pointColorActionPerformed(ActionEvent e) {
        pointColorField.setBackground(JColorChooser.showDialog(this, parent.getResourceBundle().getString("dGenSDialog15"), pointColorField.getBackground()));
    }
    
//*****************************************************************************
	
    private void lineColorActionPerformed(ActionEvent e) {
        lineColorField.setBackground(JColorChooser.showDialog(this, parent.getResourceBundle().getString("dGenSDialog16"), lineColorField.getBackground()));
    }
	
//*****************************************************************************
	
    private void markColorActionPerformed(ActionEvent e) {
        markColorField.setBackground(JColorChooser.showDialog(this, parent.getResourceBundle().getString("dGenSDialog17"), markColorField.getBackground()));
    }
    
//*****************************************************************************
	
	private void controlPointColorActionPerformed(ActionEvent e) {
        controlPointColorField.setBackground(JColorChooser.showDialog(this, parent.getResourceBundle().getString("dGenSDialog18"), controlPointColorField.getBackground()));
    }
    
//*****************************************************************************
	
	private void divisionNodeColorActionPerformed(ActionEvent e) {
        divisionNodeColorField.setBackground(JColorChooser.showDialog(this, parent.getResourceBundle().getString("dGenSDialog19"), divisionNodeColorField.getBackground()));
    }
    
//*****************************************************************************
	
	private void previewLineColorActionPerformed(ActionEvent e) {
        previewLineColorField.setBackground(JColorChooser.showDialog(this, parent.getResourceBundle().getString("dGenSDialog20"), previewLineColorField.getBackground()));
    }
	
//*****************************************************************************
	
	private void globalAxisColorActionPerformed(ActionEvent e) {
        globalAxisColorField.setBackground(JColorChooser.showDialog(this, parent.getResourceBundle().getString("dGenSDialog21"), globalAxisColorField.getBackground()));
    }
	
//*****************************************************************************
	
	private void localAxisColorActionPerformed(ActionEvent e) {
        localAxisColorField.setBackground(JColorChooser.showDialog(this, parent.getResourceBundle().getString("dGenSDialog22"), localAxisColorField.getBackground()));
    }
	
//*****************************************************************************
	
	private void deformColorActionPerformed(ActionEvent e) {
        deformColorField.setBackground(JColorChooser.showDialog(this, parent.getResourceBundle().getString("dGenSDialog23"), deformColorField.getBackground()));
    }
    
//*****************************************************************************
	
    /**
     * Sets the number formater
     */
    private void setUpFormat() {
        numberFormat = (DecimalFormat)NumberFormat.getNumberInstance(Locale.UK);
        numberFormat.setMaximumFractionDigits(3);
    }
	
//*****************************************************************************
}
