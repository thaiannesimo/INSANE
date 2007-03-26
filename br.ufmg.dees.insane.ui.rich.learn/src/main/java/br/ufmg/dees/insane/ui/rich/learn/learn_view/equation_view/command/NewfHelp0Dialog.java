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
package br.ufmg.dees.insane.ui.rich.learn.learn_view.equation_view.command;

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.JToolBar;
import javax.swing.UIManager;

/**
 * Class representing Help0Dialog
 * @author roque
 * @since Aug 10, 2005
 */

public class NewfHelp0Dialog extends JFrame implements ActionListener {
	  
	private static final long serialVersionUID = 1L;
	// Componentes Swing
	  JMenuBar menu;
	  JMenu menuAjuda;
	  JMenuItem menuAjudaConteudo;
	  JToolBar toolbarAjuda;
	  JButton botaoAjuda;
	  JTextField textHelpSet, textTOC;
	  JPanel painelPrincipal;
	  
	  // Componentes JavaHelp
	  //HelpSet helpset;
	 // HelpBroker helpbroker;
	  
	  public NewfHelp0Dialog() {
	    super("Java Magazine - JavaHelp na Prática");
	    inicializaComponentes();
	   // adicionaHelp("help/helpset.hs");
	   // associaHelp();
	  }
	  
	  public void inicializaComponentes() {
	    // Cria barra de menu, opção de menu e item de menu
	    menu = new JMenuBar();
	    JMenu menuArquivo = new JMenu("Arquivo");
	    JMenuItem menuArquivoSair = new JMenuItem("Sair");
	    menuArquivoSair.addActionListener(this);
	    menuArquivo.add(menuArquivoSair);
	    menuAjuda = new JMenu("Ajuda");
	    menuAjudaConteudo = new JMenuItem("Conteúdo");
	    menuAjuda.add(menuAjudaConteudo);
	    menu.add(menuArquivo);
	    menu.add(menuAjuda);
	    setJMenuBar(menu);
	    
	    botaoAjuda = new JButton(
	      new ImageIcon(this.getClass().getResource("/help/icones/cursor_ajuda.gif")));

	    toolbarAjuda = new JToolBar();
	    toolbarAjuda.setBorderPainted(true);
	    toolbarAjuda.add(botaoAjuda);
	    
	    getContentPane().setLayout(new BorderLayout());
	    getContentPane().add(toolbarAjuda, BorderLayout.PAGE_START);
	    
	    painelPrincipal = new JPanel();
	    getContentPane().add(painelPrincipal, BorderLayout.CENTER);
	    
	    JLabel labelHelpSet = new JLabel("HelpSet");
	    painelPrincipal.add(labelHelpSet);
	    textHelpSet = new JTextField(5);
	    painelPrincipal.add(textHelpSet);
	    
	    JLabel labelTOC = new JLabel("TOC");
	    painelPrincipal.add(labelTOC);
	    textTOC = new JTextField(5);
	    painelPrincipal.add(textTOC);
	    
	    setSize(300,150);
	    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
	  }
	  
	 /* 
	  public void adicionaHelp(String nomeHelpSet) {
	    // Encontra o arquivo HelpSet e cria o HelpBroker
	    ClassLoader loader = NewfHelp0Dialog.class.getClassLoader();
	    try {
	      URL url = HelpSet.findHelpSet(loader, nomeHelpSet);
	      helpset = new HelpSet(loader, url);
	      helpbroker = helpset.createHelpBroker();
	    } catch (Exception e) {
	      /* Tratar */
	 /*   }
	  }
	  
	  public void associaHelp() {
	    // Associa o tópico 'indice' ao clique do menu Ajuda/Conteúdo
	    helpbroker.enableHelpOnButton(menuAjudaConteudo, "indice", helpset);
	    
	    // Associa o tópico 'topico1' ao pressionamento da tecla F1 no painel principal
	    helpbroker.enableHelpKey(this.getRootPane(), "criacao.helpset", helpset);
	    // Associa o tópico 'topico2' ao pressionamento da tecla F1 no textTopico2
	    helpbroker.enableHelpKey(textTOC, "criacao.toc", helpset);
	    
	    botaoAjuda.addActionListener(
	      new CSH.DisplayHelpAfterTracking(helpbroker)); 
	  }
	   */
	  public void actionPerformed(ActionEvent ae){
	    System.exit(0); // Encerra a aplicação ao clicar no menu Arquivo/Sair
	  }
	 
	  public void showDialog() {
	    try { // Usa o Look&Feel nativo do S.0.
	      UIManager.setLookAndFeel(
	          UIManager.getSystemLookAndFeelClassName());
	    } catch (Exception e) { }
	    new NewfHelp0Dialog().setVisible(true);
	  }
	}