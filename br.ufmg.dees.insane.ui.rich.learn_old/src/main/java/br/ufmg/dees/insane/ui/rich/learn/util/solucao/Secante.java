 /* Created on 08/05/2005  */
package br.ufmg.dees.insane.ui.rich.learn.util.solucao;

import br.ufmg.dees.insane.ui.rich.learn.util.funcao.Funcao;
import br.ufmg.dees.insane.ui.rich.learn.util.util.NotacaoCientifica;

/** Classe que obtem a raiz de uma funcao em um intervalo dado
 * pelo metodo da Secante
 * 
 * @author Camara, Luciana
 * @since 10/05/05 
 * @version 1.0 */

public class Secante {
  
  /** Metodo que obtem a raiz de uma funcao em um intervalo
   * @param f Funcao da qual se quer obter a raiz      
   * @param xa Valor de x a esquerda do intervalo
   * @param xb Valor de x a direita do intervalo
   * @param conv Instancia da classe convergencia para controle
   * @return o valor da raiz no intervalo (se existir)     
   * @throws Exception em caso de divisao por zero */
  public static double getRaiz 
  (Funcao f,double xa,double xb,Convergencia conv) throws Exception {
    try {    
      double erro=conv.getErro();
      double y0=f.calculaValor(xa);
      double y1=f.calculaValor(xb);
      double x=xb-y1*(xb-xa)/(y1-y0);  // se y1-y0 for zero, lança exceção
      erro=y1-y0;
      conv.setErro(erro);
      conv.setFy(f.calculaValor(x));
      conv.setPasso(conv.getPasso()+1);
      conv.addLogtxt("Passo= "+conv.getPasso()+"   x= ");
      conv.addLogtxt(NotacaoCientifica.norma(x,5));
      conv.addLogtxt("   f(x)= "+NotacaoCientifica.norma(f.calculaValor(x),3));
      conv.addLogtxt("   erro= ");
      conv.addLogtxt(NotacaoCientifica.norma(Math.abs(erro),3)+"\n");
      while(!conv.AnaliseConvergencia()){
        x=getRaiz(f,xb,x,conv);
      }
      return x;
    }
    catch (Exception e) {
      throw new Exception
      ("Divisão por zero!\n\nEscolha outro intervalo inicial.");
    }
  }// fim de getRaiz()
  
}// fim de Newton
