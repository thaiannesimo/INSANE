/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 *
 * Author's email :     insane@dees.ufmg.br
 * Author's Website :   http://www.insane.dees.ufmg.br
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
package br.ufmg.dees.insane.ui.rich.postp.view.dialog;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.LinkedList;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JPanel;

import br.ufmg.dees.insane.commons.view.ViewState;
import br.ufmg.dees.insane.ui.rich.postp.InternalInterfacePostp;
import br.ufmg.dees.insane.ui.rich.postp.view.ColorsPalette;
import br.ufmg.dees.insane.ui.rich.postp.view.PostpViewState;

/**
 * A class representing creation dialog on screen.<br>
 * @author Penna, Samuel & Pitangueira, Roque
 * @since september 2004
 */
public final class ColorsPalete32ChooserDialog extends JFrame{

    /**
     * Comment for <code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 1L;
    private final InternalInterfacePostp parent;
    private final JPanel contentPane;
    private final JButton okButton;
    private final JButton cancelButton;
    private final JCheckBox full32ColorsPaletteCheckBox = new JCheckBox("Full Palette");
    private final JCheckBox bwr32ColorsPaletteCheckBox = new JCheckBox("RWB Palette");
    private final JCheckBox grayScale32ColorsPaletteCheckBox = new JCheckBox("Gray Palette");
    private final ViewState state;

    /**
     * Constructor method, calling super with the especific title.
     * @param parent The parent of the class.
     * @see gui.Interface
     */
    public ColorsPalete32ChooserDialog(InternalInterfacePostp parent, ViewState vs){
        this.parent = parent;
        this.state = vs;
        Image ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
        this.setIconImage(ico);
        this.setSize(new Dimension(500, 500));
        this.setResizable(false);
        this.setAlwaysOnTop(true);
        this.setLocationRelativeTo(this);
        this.setTitle("Colors Palette Chooser");
        contentPane = (JPanel)this.getContentPane();

        ActionListener list1 = new ChoiceListenerFullPaletteCheckBoxOn();
        full32ColorsPaletteCheckBox.addActionListener(list1);
        ActionListener list2 = new ChoiceListenerBWRPaletteCheckBoxOn();
        bwr32ColorsPaletteCheckBox.addActionListener(list2);
        ActionListener list3 = new ChoiceListenerGrayScalePaletteCheckBoxOn();
        grayScale32ColorsPaletteCheckBox.addActionListener(list3);

        okButton = new JButton("    OK    ");
        cancelButton = new JButton("Cancel");

        ColorsPalete32Panel colors = new ColorsPalete32Panel();
        Line32ColorsPanel line = new Line32ColorsPanel();

        okButton.addActionListener(new ActionListener(){
            public void actionPerformed(ActionEvent event){
                approvedPerform();
                Close(event);
            }
        });

        cancelButton.addActionListener(new ActionListener(){
            public void actionPerformed(ActionEvent event){
                Close(event);
            }
        });

        contentPane.setLayout(null);
        addComponent(contentPane, colors, 20, 5, 400, 200);
        addComponent(contentPane, this.full32ColorsPaletteCheckBox, 20, 210, 125, 30);
        addComponent(contentPane, this.bwr32ColorsPaletteCheckBox, 160, 210, 125, 30);
        addComponent(contentPane, this.grayScale32ColorsPaletteCheckBox, 300, 210, 125, 30);
        addComponent(contentPane, line, 0, 250, 500, 10);
        addComponent(contentPane, okButton, 115, 265, 80, 30);
        addComponent(contentPane, cancelButton, 205, 265, 80, 30);

        if(((PostpViewState)this.state).getScaleColorsViewState().getPalette().equals("BWR32Colors")){
            this.bwr32ColorsPaletteCheckBox.setSelected(true);
        }else if(((PostpViewState)this.state).getScaleColorsViewState().getPalette().equals("Full32Colors")){
            this.full32ColorsPaletteCheckBox.setSelected(true);
        }else if(((PostpViewState)this.state).getScaleColorsViewState().getPalette().equals("Gray32Colors")){
            this.grayScale32ColorsPaletteCheckBox.setSelected(true);
        }

        this.setVisible(true);
        this.setSize(new Dimension(400, 340));
        this.setResizable(true);
    }

    /** Add Component Without a Layout Manager (Absolute Positioning) */
    private void addComponent(Container container, Component c, int x, int y, int width, int height){
        c.setBounds(x, y, width, height);
        container.add(c);
    }

    public void Close(ActionEvent event){
        this.dispose();
    }

    /**
     * This method is executed on OK button click.
     */
    public void approvedPerform(){
        try{
            if(this.bwr32ColorsPaletteCheckBox.isSelected()){
                ((PostpViewState)this.state).getScaleColorsViewState().setPalette("BWR32Colors");
                this.parent.getView().getController().compose();
                this.parent.getView().getDrawingArea().repaint();
            }else if(this.full32ColorsPaletteCheckBox.isSelected()){
                ((PostpViewState)this.state).getScaleColorsViewState().setPalette("Full32Colors");
                this.parent.getView().getController().compose();
                this.parent.getView().getDrawingArea().repaint();
            }else if(this.grayScale32ColorsPaletteCheckBox.isSelected()){
                ((PostpViewState)this.state).getScaleColorsViewState().setPalette("Gray32Colors");
                this.parent.getView().getController().compose();
                this.parent.getView().getDrawingArea().repaint();
            }

        }catch(Exception err){
            Toolkit.getDefaultToolkit().beep();
            this.setVisible(false);
        }
        this.parent.getView().getController().compose();
        this.parent.getView().getDrawingArea().repaint();
    }

    private class ChoiceListenerFullPaletteCheckBoxOn implements ActionListener{
        public void actionPerformed(ActionEvent event){
            if(full32ColorsPaletteCheckBox.isSelected()){
                full32ColorsPaletteCheckBox.setSelected(true);
                bwr32ColorsPaletteCheckBox.setSelected(false);
                grayScale32ColorsPaletteCheckBox.setSelected(false);
            }
        }
    }

    private class ChoiceListenerBWRPaletteCheckBoxOn implements ActionListener{
        public void actionPerformed(ActionEvent event){
            if(bwr32ColorsPaletteCheckBox.isSelected()){
                full32ColorsPaletteCheckBox.setSelected(false);
                bwr32ColorsPaletteCheckBox.setSelected(true);
                grayScale32ColorsPaletteCheckBox.setSelected(false);
            }
        }
    }

    private class ChoiceListenerGrayScalePaletteCheckBoxOn implements ActionListener{
        public void actionPerformed(ActionEvent event){
            if(grayScale32ColorsPaletteCheckBox.isSelected()){
                full32ColorsPaletteCheckBox.setSelected(false);
                bwr32ColorsPaletteCheckBox.setSelected(false);
                grayScale32ColorsPaletteCheckBox.setSelected(true);
            }
        }
    }
}//end of ColorsPalete32Chooser

class ColorsPalete32Panel extends JPanel{
    private static final long serialVersionUID = 1L;
    @Override
    public void paintComponent(Graphics g){
        LinkedList<Color> palete = ColorsPalette.colorsPaletteFull32();
        int deltaY = 0;
        for(int i = 0;i < palete.size();i++){
            g.setColor(palete.get(i));
            g.fillRect(0, deltaY, 40, 6);
            deltaY += 6;
        }
        g.setColor(Color.BLACK);
        g.drawRect(0, 0, 40, 192);

        palete = ColorsPalette.colorsPaletteBWR32();
        deltaY = 0;
        for(int i = 0;i < palete.size();i++){
            g.setColor(palete.get(i));
            g.fillRect(140, deltaY, 40, 6);
            deltaY += 6;
        }
        g.setColor(Color.BLACK);
        g.drawRect(140, 0, 40, 192);

        palete = ColorsPalette.colorsPaletteGrayScale32();
        deltaY = 0;
        for(int i = 0;i < palete.size();i++){
            g.setColor(palete.get(i));
            g.fillRect(280, deltaY, 40, 6);
            deltaY += 6;
        }
        g.setColor(Color.BLACK);
        g.drawRect(280, 0, 40, 192);
    }
}// end of this class

class Line32ColorsPanel extends JPanel{
    private static final long serialVersionUID = 1L;
    @Override
    public void paintComponent(Graphics g){
        g.setColor(Color.GRAY);
        g.drawLine(0, 0, 1000, 0);
    }
}// end of this class
