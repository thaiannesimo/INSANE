/*
 * HtmlMSFormatter.java
 *
 * Created on November 14, 2001, 8:40 PM
 */

package br.ufmg.dees.insane.ui.rich.learn.learn_view.displacements_view.command;

import java.net.URL;

import br.ufmg.dees.insane.ui.rich.learn.learn_view.MatrixSystemFormatter;

/**
 *
 * @author  krishna
 * @version
 */
public class HtmlDisplacementsFormatter extends MatrixSystemFormatter {
    
   
	private URL arg = ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Form.gif");
	private URL arg1 = ClassLoader.getSystemResource("br/ufmg/dees/insane/images/FormElement.gif");
	
	
    /** Creates new HtmlMSFormatter */
    public HtmlDisplacementsFormatter() {
        
    }
    
    
    @Override
	public String format() {
        StringBuffer str = new StringBuffer("<HTML>");
        
        str.append("<HEAD>");
        str.append("<TITLE>INSANE for LEARN HELP</TITLE>");
        str.append("</HEAD>");
        
        str.append("<BODY>");
        str.append("<br>");
        str.append("<H1>INSANE FOR LEARN HELP - VERSION 0.1</H1>");
        str.append("<br>");
        str.append("<H2>DISPLACEMENTS HELP - VERSION 0.1</H2>");
        str.append("<br>");
        str.append("<P> A função de aproximação está intimamente relacionada com o tipo de elemento e com o número de nós do mesmo.");
        str.append("<br>");
        str.append("<P> Tal função é definida localmente para cada sub-domínio dos elementos finitos.");
        str.append("<br>");
        str.append("<P> A escolha mais comum é o uso de funções polinimiais.");
        str.append("<br>");
        str.append("<P> O primeiro botão Matricial Shape  "+"<IMG SRC=" + arg + ">"+"  apresenta as funções de formas para cada ponto de Gauss selecionado do elemento.");
        str.append("<br>");
        str.append("<P> O segundo botão Get U  "+"<IMG SRC=" + arg1 + ">"+" apresenta os deslocamentos referentes ao ponto de Gauss selecionado, a partir do cálculo dos deslocamentos nodais.");
        str.append("<br>");
       
        str.append("</BODY>");
        
        str.append("</HTML>");
        return str.toString();
    }
    
}
