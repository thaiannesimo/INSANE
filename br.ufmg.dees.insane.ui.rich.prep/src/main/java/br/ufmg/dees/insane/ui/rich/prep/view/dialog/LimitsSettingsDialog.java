/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2006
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
 * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
 *
 */
 
package br.ufmg.dees.insane.ui.rich.prep.view.dialog;

import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Toolkit;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JInternalFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.commons.dialogs.SimpleDialog;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.Interface;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.ui.rich.prep.view.InternalInterfacePrep;
import br.ufmg.dees.insane.ui.rich.prep.view.PrepViewState;


/**
 * A class representing creation dialog on screen.<br>
 *
 * @author Fonseca, Flavio & Pitangueira, Roque & Ferreira, Reginaldo
 * @see gui.Interface
 * @since July 2004
 * @version 09/06/2007
 */
public final class LimitsSettingsDialog extends SimpleDialog {

	private static final long serialVersionUID = 1L;
	private InternalInterfacePrep intFrame;
    private InsaneInterface frame;
    private JPanel limitsPane = new JPanel();
	private DecimalField xField;
    private DecimalField yField;
    private DecimalField widthField;
    private DecimalField heightField;
    private ResourceBundle bundle;
	private java.awt.geom.Rectangle2D.Double limits = new java.awt.geom.Rectangle2D.Double();
    private NumberFormat numberFormat;
	
//*****************************************************************************
	
    /**
     * Constructor method, calling super with the especific title.
     *
     * @param parent The parent of the class.
     * @see gui.Interface
     */
    public LimitsSettingsDialog(Interface parent)
    {
    	this.frame = (InsaneInterface)parent;
    	this.intFrame = (InternalInterfacePrep)frame.getActiveInternalFrame();
    	bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", frame.getLocale());
    	PrepViewState viewState = (PrepViewState)intFrame.getView().getViewState();
		
		
        setUpFormat();
		
        //Sets fields according to model
        limits.setRect(viewState.getLimits());
        xField = new DecimalField(limits.x, 10, numberFormat);
        yField = new DecimalField(limits.y, 10, numberFormat);
        widthField  = new DecimalField(limits.width, 10, numberFormat);
        heightField = new DecimalField(limits.height, 10, numberFormat);
        
		// Sets up the limits panel
        
        JPanel limPane = new JPanel();
        limPane.setLayout(new BoxLayout(limPane, BoxLayout.Y_AXIS));
        limPane.add(limitsPane);
        limitsPane.setLayout(new GridLayout(4,2,2,2));
        limitsPane.setMaximumSize(new Dimension(500,120));
        limitsPane.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createTitledBorder(bundle.getString("dlgLimDialog_msg1")),
        BorderFactory.createEmptyBorder(2,2,2,2)));
        limitsPane.add(new JLabel(bundle.getString("dlgLimDialog_msg2")));
        limitsPane.add(new JLabel(bundle.getString("dlgLimDialog_msg3")));
        limitsPane.add(xField);
        limitsPane.add(yField);
        limitsPane.add(new JLabel(bundle.getString("dlgLimDialog_msg4")));
        limitsPane.add(new JLabel(bundle.getString("dlgLimDialog_msg5")));
        limitsPane.add(widthField);
        limitsPane.add(heightField);
        
        setPane(limitsPane);
        
    }
	
//*****************************************************************************
    
    public int showDialog() {
        return super.showDialog(frame, bundle.getString("dlgLimDialog_msg0"));
    }
	
//*****************************************************************************
	
    /**
     * This method is executed on OK button click.
     *
     */
    public void approvedPerform() {
        try {
            limits.x = xField.getValue();
            limits.y = yField.getValue();
            limits.height = heightField.getValue();
            limits.width = widthField.getValue();

			JInternalFrame[] desktopViews = frame.getDesktop().getAllFrames();
			int nViewsDtk = desktopViews.length;
			InternalInterface intF;
		
			for (int i=0; i<nViewsDtk; i++)
			{
				intF = (InternalInterface)desktopViews[i];
				
				if (intF instanceof InternalInterfacePrep)
				{
					intF.getView().getViewState().setLimits(limits);
					intF.getView().getDrawingArea().setZoom(limits);
					intF.getView().getDrawingArea().repaint();
				}
			}	
            this.setVisible(false);
        } 
        catch (Exception err) {
            Toolkit.getDefaultToolkit().beep();
            this.setVisible(false);
        }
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
