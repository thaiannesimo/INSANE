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

package br.ufmg.dees.insane.xyplot.xyplot_view.dialog;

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

import br.ufmg.dees.insane.commons.view.ViewState;
import br.ufmg.dees.insane.xyplot.xyplot_controller.XYPlotController;
import br.ufmg.dees.insane.xyplot.xyplot_view.InternalInterfaceXYPlot;
import br.ufmg.dees.insane.xyplot.xyplot_view.XYPlotView;
import br.ufmg.dees.insane.xyplot.xyplot_view.XYPlotViewState;

/**
 * A class representing creation dialog on screen.<br>
 * @author  Penna, Samuel & Pitangueira, Roque
 * @see xyplot_view.InternalInterfaceXYPlot
 * @since  april 2005
 */
public final class GeneralSettingsDialog extends SimpleDialog {

    /**
	 * Comment for <code>serialVersionUID</code> 
	 */
	private static final long serialVersionUID = 1L;
	
	private InternalInterfaceXYPlot parent;
    private JPanel backColorsPane = new JPanel();
    private JPanel colorsTitlePane = new JPanel();
    private JPanel boundLineColorPane = new JPanel();
    private JTextField backColorField = new JTextField();
    private JTextField titleColorField = new JTextField();
    private JTextField xyPlotTitleField = new JTextField();
    private JTextField boundLineColorField = new JTextField();
    private DecimalField titleSizeDecimalField;
    private DecimalField positionXField;
    private DecimalField positionYField;
    private DecimalField lineWidthDecimalField; 
    private String[] precisionStr = {"0", "0.0", "0.00", "0.000", "0.0000", "0.00000", "0.000000", "0.0000000", "0.00000000"};
    private String[] textFontStr;
    private String[] textStyle;
    //private String[] lineTypeStr;
    private JComboBox precision = new JComboBox(precisionStr);
    private JComboBox titleFontCombo;
    private JComboBox titleStyleCombo;
    //private JComboBox lineTypeCombo;
    private JButton chooseTitleColor = new JButton("Choose");
	private JButton chooseBackColor = new JButton("Choose");
	private JButton chooseBoundLineColor = new JButton("Choose");
	//private JColorChooser colorChooser = new JColorChooser();
	private NumberFormat numberFormat;
    private XYPlotViewState state;
    private double positionX;
    private double positionY;
    
    /**
     * Constructor method, calling super with the especific title.
     *
     * @param parent The parent of the class.
     * @see xyplot_view.Interface
     */
    public GeneralSettingsDialog(InternalInterfaceXYPlot parent, ViewState s) {
        this.parent = parent;
        state = (XYPlotViewState)s;
        setUpFormat();
        
        //Sets up the main panel
        JPanel mainPane = new JPanel();
        mainPane.setLayout(new GridLayout(2,2,2,2));          
        mainPane.setPreferredSize(new Dimension(350,430));
        mainPane.setMaximumSize(new Dimension(350,430));
        mainPane.setLayout(new BoxLayout(mainPane,BoxLayout.Y_AXIS));      
     
        //Sets fields according to state
        precision.setSelectedIndex(state.getPrecision());
        //set the precisionPane
        JPanel precisionPane = new JPanel();
        precisionPane.setLayout(new GridLayout(1,2,2,2));
        precisionPane.setBorder(BorderFactory.createCompoundBorder(
        		BorderFactory.createTitledBorder("Precision"),
        		BorderFactory.createEmptyBorder(2,2,2,2)));
        precisionPane.setMaximumSize(new Dimension(500,55));
        precisionPane.add(new JLabel("Precision:"));
        precisionPane.add(precision);
        
        //set up the titlePane
        JPanel titlePane = new JPanel();
        titlePane.setLayout(new GridLayout(5,2,2,2));          
        titlePane.setPreferredSize(new Dimension(350,175));
        titlePane.setMaximumSize(new Dimension(350,185));
        titlePane.setBorder(BorderFactory.createCompoundBorder(
        		BorderFactory.createTitledBorder("Grafic Title"),
        		BorderFactory.createEmptyBorder(2,2,2,2)));
        // title field 
        titlePane.add(new JLabel("Title:"));
        xyPlotTitleField.setMaximumSize(new Dimension(75,26));
        xyPlotTitleField.setPreferredSize(new Dimension(75,26));
        xyPlotTitleField.setMinimumSize(new Dimension(75,26));
        xyPlotTitleField.setSize(new Dimension(75,26));  
        xyPlotTitleField.setText(((XYPlotController)parent.getView().getController()).getModel().getTitle());
        titlePane.add(xyPlotTitleField);
        // title font
        textFontStr = new String[5];
        textFontStr[0] = "Arial";
        textFontStr[1] = "Monospaced";
        textFontStr[2] = "SansSerif";
        textFontStr[3] = "Time"; 
        textFontStr[4] = "NONE"; 
        titleFontCombo = new JComboBox(textFontStr);
        titlePane.add(new JLabel("Title font:"));
        titleFontCombo.setMaximumSize(new Dimension(75,26));
        titleFontCombo.setPreferredSize(new Dimension(75,26));
        titleFontCombo.setMinimumSize(new Dimension(75,26));
        titleFontCombo.setSize(new Dimension(75,26));  
        titleFontCombo.setSelectedItem((String)state.getTitleViewState().getTitleFont());
        titlePane.add(titleFontCombo); 
        // title font size
        titlePane.add(new JLabel("Size"));
        titleSizeDecimalField = new DecimalField(state.getTitleViewState().getTitleSize(),10,numberFormat);
        titleSizeDecimalField.setMaximumSize(new Dimension(75,26));
        titleSizeDecimalField.setPreferredSize(new Dimension(75,26));
        titleSizeDecimalField.setMinimumSize(new Dimension(75,26));
        titleSizeDecimalField.setSize(new Dimension(75,26));  
        titleSizeDecimalField.setEditable(true);
        titlePane.add(titleSizeDecimalField);
       // title font Style
        textStyle = new String[3];
        textStyle[0] = "Plain";
        textStyle[1] = "Bold";
        textStyle[2] = "Italic";
        titleStyleCombo = new JComboBox(textStyle);
        titlePane.add(new JLabel("Font Style:"));
        titleStyleCombo.setMaximumSize(new Dimension(75,26));
        titleStyleCombo.setPreferredSize(new Dimension(75,26));
        titleStyleCombo.setMinimumSize(new Dimension(75,26));
        titleStyleCombo.setSize(new Dimension(75,26));  
        titleStyleCombo.setSelectedIndex(state.getTitleViewState().getTitleStyle());
        titlePane.add(titleStyleCombo); 
        // title position X  
        JPanel positionXPanel = new JPanel();
        positionXPanel.setLayout(new GridLayout(1,2,2,2));  
        positionXPanel.setMaximumSize(new Dimension(75,26));
        positionXPanel.setPreferredSize(new Dimension(75,26));
        positionXPanel.setMinimumSize(new Dimension(75,26));
        positionXPanel.setSize(new Dimension(75,26));  
        positionXPanel.add(new JLabel("Position X"));
        positionXField = new DecimalField(positionX,10,numberFormat);
        positionXField.setMaximumSize(new Dimension(75,26));
        positionXField.setPreferredSize(new Dimension(75,26));
        positionXField.setMinimumSize(new Dimension(75,26));
        positionXField.setSize(new Dimension(75,26));  
        positionXField.setValue(state.getTitleViewState().getXCenterPosition());
        positionXPanel.add(positionXField);
        titlePane.add(positionXPanel);
        // title position Y
        JPanel positionYPanel = new JPanel();
        positionYPanel.setLayout(new GridLayout(1,2,2,2));  
        positionYPanel.setMaximumSize(new Dimension(75,26));
        positionYPanel.setPreferredSize(new Dimension(75,26));
        positionYPanel.setMinimumSize(new Dimension(75,26));
        positionYPanel.setSize(new Dimension(75,26));  
        positionYPanel.add(new JLabel("Position Y"));
        positionYField = new DecimalField(positionY,10,numberFormat);
        positionYField.setMaximumSize(new Dimension(75,26));
        positionYField.setPreferredSize(new Dimension(75,26));
        positionYField.setMinimumSize(new Dimension(75,26));
        positionYField.setValue(state.getTitleViewState().getYCenterPosition());
        positionYPanel.add(positionYField);
        titlePane.add(positionYPanel);
        //Setting subpanel colors Title panel 
        colorsTitlePane = new JPanel();
        colorsTitlePane.setLayout(new BoxLayout(colorsTitlePane, BoxLayout.Y_AXIS));
        colorsTitlePane.setMaximumSize(new Dimension(350,60));
        colorsTitlePane.setBorder(BorderFactory.createCompoundBorder(
        		BorderFactory.createTitledBorder(""),
        		BorderFactory.createEmptyBorder(2,2,2,2)));
        colorsTitlePane.setLayout(new GridLayout(1,3,3,3));
        colorsTitlePane.add(new JLabel("Title Color"));
        titleColorField = new JTextField();
        titleColorField.setEditable(false);
        titleColorField.setBackground(state.getTitleViewState().getColor());
        colorsTitlePane.add(titleColorField);
        chooseTitleColor = new JButton("Choose");
        colorsTitlePane.add(chooseTitleColor);
        chooseTitleColor.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                   titleColorActionPerformed(e);
                }
            } );
      
        //Sets the background colors panel
        backColorsPane = new JPanel();
        backColorsPane.setLayout(new BoxLayout(colorsTitlePane, BoxLayout.Y_AXIS));
        backColorsPane.setMaximumSize(new Dimension(350,60));
        backColorsPane.setBorder(BorderFactory.createCompoundBorder(
        		BorderFactory.createTitledBorder(""),
        		BorderFactory.createEmptyBorder(2,2,2,2)));
        backColorsPane.setLayout(new GridLayout(1,3,3,3));
        backColorsPane.add(new JLabel("Background Color"));
        backColorField = new JTextField();
        backColorField.setEditable(false);
        backColorField.setBackground(state.bgcolor);
        backColorsPane.add(backColorField);
        chooseBackColor = new JButton("Choose");
        backColorsPane.add(chooseBackColor);
        chooseBackColor.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
            	backColorActionPerformed(e);
                }
            } );
        
        //set the sequence linePane
        JPanel boundaryPane = new JPanel();
        boundaryPane.setLayout(new GridLayout(1,2,2,2));          
        boundaryPane.setMaximumSize(new Dimension(350,85));
        boundaryPane.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createTitledBorder("Boundary"),
        BorderFactory.createEmptyBorder(2,2,2,2)));
        // line width
        boundaryPane.add(new JLabel("Line Width:"));
        lineWidthDecimalField = new DecimalField(state.boundaryLineWidth,10,numberFormat);
        lineWidthDecimalField.setMaximumSize(new Dimension(75,25));
        lineWidthDecimalField.setPreferredSize(new Dimension(75,25));
        lineWidthDecimalField.setMinimumSize(new Dimension(75,25));
        lineWidthDecimalField.setSize(new Dimension(75,25));  
        lineWidthDecimalField.setEditable(true);
        lineWidthDecimalField.setValue(state.boundaryLineWidth);
        boundaryPane.add(lineWidthDecimalField);
        //Setting subpanel colors line panel 
        boundLineColorPane = new JPanel();
        boundLineColorPane.setLayout(new BoxLayout(boundLineColorPane, BoxLayout.Y_AXIS));
        boundLineColorPane.setMaximumSize(new Dimension(350,60));
        boundLineColorPane.setBorder(BorderFactory.createCompoundBorder(
        		BorderFactory.createTitledBorder(""),
        		BorderFactory.createEmptyBorder(2,2,2,2)));
        boundLineColorPane.setLayout(new GridLayout(1,3,3,3));
        boundLineColorPane.add(new JLabel("Line Color:"));
        boundLineColorField = new JTextField();
        boundLineColorField.setEditable(false);
        boundLineColorField.setBackground(state.boundaryColor );
        boundLineColorPane.add(boundLineColorField);
        chooseBoundLineColor = new JButton("Choose");
        boundLineColorPane.add(chooseBoundLineColor);
        chooseBoundLineColor.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                    boundlineColorActionPerformed(e);
                }
            } );      
        
        mainPane.add(precisionPane);
        mainPane.add(titlePane);
        mainPane.add(colorsTitlePane);
        mainPane.add(backColorsPane);
        mainPane.add(boundaryPane);
        mainPane.add(boundLineColorPane);
        setPane(mainPane);
    }
    
    public int showDialog() {
        return super.showDialog(parent, "General Settings");
    }
	
    /**
     * This method is executed on OK button click.
     *
     */
    public void approvedPerform() {
        try {
			state.setPrecision(precision.getSelectedIndex());
			((XYPlotController)parent.getView().getController()).getModel().setTitle((String)this.xyPlotTitleField.getText());
			state.getTitleViewState().setTitleFont((String)this.titleFontCombo.getSelectedItem());
			state.getTitleViewState().setTitleSize((int)this.titleSizeDecimalField.getValue());
			state.getTitleViewState().setTitleStyle((byte)this.titleStyleCombo.getSelectedIndex());
			state.getTitleViewState().setXCenterPosition((double)this.positionXField.getValue());
			state.getTitleViewState().setYCenterPosition((double)this.positionYField.getValue());
			state.getTitleViewState().setColor(this.titleColorField.getBackground());
			state.bgcolor = backColorField.getBackground();
            state.boundaryLineWidth = this.lineWidthDecimalField.getValue();
            state.boundaryColor = this.boundLineColorField.getBackground();
			//parent.setModel(parent.getModel());
            this.setVisible(false);
            ((XYPlotView)parent.getView()).getDrawingArea().repaint();
		//	LastZoomCommand cmd = new LastZoomCommand(parent);
		//	cmd.execute();
			
        } catch (Exception err) {
            Toolkit.getDefaultToolkit().beep();
            this.setVisible(false);
        }
    }
    
    private void titleColorActionPerformed(ActionEvent e) {
        titleColorField.setBackground(JColorChooser.showDialog(this, "Choose Title Color", titleColorField.getBackground()));
    }
    
    private void backColorActionPerformed(ActionEvent e) {
        backColorField.setBackground(JColorChooser.showDialog(this, "Choose Background Color", backColorField.getBackground()));
    }
    
    private void boundlineColorActionPerformed(ActionEvent e) {
       boundLineColorField.setBackground(JColorChooser.showDialog(this, "Choose Background Color", backColorField.getBackground()));
    }
    
    /**
     * Sets the number formater
     */
    private void setUpFormat() {
        numberFormat = (DecimalFormat)NumberFormat.getNumberInstance(Locale.UK);
        numberFormat.setMaximumFractionDigits(10);
    }
	
}
