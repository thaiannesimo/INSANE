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
package br.ufmg.dees.insane.ui.rich.full.view.dialogs;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ResourceBundle;
import java.util.StringTokenizer;
import java.util.Vector;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;

import br.ufmg.dees.insane.commons.dialogs.EnhancedDialog;
import br.ufmg.dees.insane.ui.rich.full.view.InsaneInterface;

/**
 * @author Fonseca, Flavio & Pitangueira, Roque
 * @since July 2004
 */
public class AboutDialog extends EnhancedDialog {
	
	private static final long serialVersionUID = 1L;
	private JButton close;
	
//*****************************************************************************
	
	/**Constructor*/
	public AboutDialog(InsaneInterface parent) {
		
		super(parent, "", true);
		
		ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.InsaneLangPack-ui-rich-full", parent.getLocale());
		
		this.setTitle(bundle.getString("aboutTitle"));
		JPanel content = new JPanel(new BorderLayout());
		content.setBorder(new EmptyBorder(12,12,12,12));
		setContentPane(content);
		
		content.add(BorderLayout.CENTER,new AboutPanel(parent));
		
		JPanel buttonPanel = new JPanel();
		buttonPanel.setLayout(new BoxLayout(buttonPanel,BoxLayout.X_AXIS));
		buttonPanel.setBorder(new EmptyBorder(12,0,0,0));
		
		buttonPanel.add(Box.createGlue());
		close = new JButton(bundle.getString("aboutClose"));
		close.addActionListener(new ActionHandler());
		getRootPane().setDefaultButton(close);
		buttonPanel.add(close);
		buttonPanel.add(Box.createGlue());
		content.add(BorderLayout.SOUTH,buttonPanel);
		
		pack();
		setResizable(false);
		setLocationRelativeTo(parent);
		this.setVisible(true);
	}
	
//*****************************************************************************
	
	/**ok() method*/
	public void ok() {
		dispose();
	}
	
//*****************************************************************************
	
	/**cancel() method*/
	public void cancel() {
		dispose();
	}
	
//*****************************************************************************
	
	//ActionHandler class
	class ActionHandler implements ActionListener {
		public void actionPerformed(ActionEvent evt) {
			dispose();
		}
	}
	
//*****************************************************************************
	
	//AboutPanel class
	static class AboutPanel extends JComponent {
		
		private static final long serialVersionUID = 1L;
		
		InsaneInterface parent;
		ImageIcon image;
		Vector<String> text;
		int scrollPosition;
		AnimationThread thread;
		int maxWidth;
		FontMetrics fm;
		
		public static int TOP = 100;
		public static int BOTTOM = 30;
		
	//*****************************************************************************
		
		AboutPanel(InsaneInterface parent) {
			this.parent = parent;
			setFont(UIManager.getFont("Label.font"));
			fm = getFontMetrics(getFont());
			
			setForeground(new Color(96,96,96));
			image = new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/About.jpg"));
			
			setBorder(new MatteBorder(1,1,1,1,Color.gray));
			
			text = new Vector<String>(50);
			
			String str = this.parent.getProperties().getAboutText(parent.getLocale());
			StringTokenizer st = new StringTokenizer(str,"||");
			while(st.hasMoreTokens()) {
				String line = st.nextToken();
				text.addElement(line);
				maxWidth = Math.max(maxWidth,
					fm.stringWidth(line) + 10);
			}
			
			scrollPosition = -270;
			
			thread = new AnimationThread();
		}
		
	//*****************************************************************************
		
		public void paintComponent(Graphics g) {
			//g.setColor(new Color(96,96,96));
			g.setColor(Color.BLACK);
			
			image.paintIcon(this,g,1,1);
			
			FontMetrics fm = g.getFontMetrics();
			
			String version = "INSANE " + parent.getProperties().getVersion();
			g.drawString(version,(getWidth() - fm.stringWidth(version)) / 2, getHeight() - 5);
			
			g = g.create((getWidth() - maxWidth) / 2,TOP,maxWidth, getHeight() - TOP - BOTTOM);
			
			int height = fm.getHeight();
			int firstLine = scrollPosition / height;
			
			int firstLineOffset = height - scrollPosition % height;
			int lines = (getHeight() - TOP - BOTTOM) / height;
			
			int y = firstLineOffset;
			
			for(int i = 0; i <= lines; i++) {
				if(i + firstLine >= 0 && i + firstLine < text.size()) {
					String line = (String)text.get(i + firstLine);
					g.drawString(line,(maxWidth - fm.stringWidth(line))/2,y);
				}
				y += fm.getHeight();
			}
		}
		
	//*****************************************************************************
		
		public Dimension getPreferredSize() {
			return new Dimension(1 + image.getIconWidth(),
				1 + image.getIconHeight());
		}
		
	//*****************************************************************************
		
		public void addNotify() {
			super.addNotify();
			thread.start();
		}
		
	//*****************************************************************************
		
		public void removeNotify() {
			super.removeNotify();
			thread.kill();
		}
		
	//*****************************************************************************
		
		class AnimationThread extends Thread {
			private boolean running = true;
			
		//*****************************************************************************
			
			AnimationThread() {
				super("About box animation thread");
				setPriority(Thread.MIN_PRIORITY);
			}
			
		//*****************************************************************************
			
			public void kill() {
				running = false;
			}
			
		//*****************************************************************************
			
			public void run() {
				FontMetrics fm = getFontMetrics(getFont());
				int max = (text.size() * fm.getHeight());
				
				while (running)	{
					scrollPosition += 2;
					
					if(scrollPosition > max)
						scrollPosition = -250;
					
					try	{
						Thread.sleep(100);
					}
					catch(Exception e){}
					
					repaint(getWidth() / 2 - maxWidth, TOP,maxWidth * 2, getHeight() - TOP - BOTTOM);
				}
			}
			
		//*****************************************************************************
		}
		
	//*****************************************************************************
	}
	
//*****************************************************************************
}