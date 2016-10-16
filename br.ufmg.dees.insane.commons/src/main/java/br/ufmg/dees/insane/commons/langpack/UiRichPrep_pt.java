/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.insane.dees.ufmg.br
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

package br.ufmg.dees.insane.commons.langpack;

import java.util.ListResourceBundle;

/**
 * Class containing localized settings for package
 * br.dees.ufmg.insane.ui.rich.prep<br>
 * Portuguese version.
 *
 */
public class UiRichPrep_pt extends ListResourceBundle {

  /**
   * {@inheritDoc}.
   **/
  @Override
  protected Object[][] getContents() {
    return CONTENTS;
  }

  static final Object[][] CONTENTS = {

      // Insert key/value pairs here

      { "geometry", "Geometria" },
      { "mesh", "Malha" },
      { "attributes", "Atributos" },

      // Menu Help
      { "mHelp", "Ajuda" },
      { "mHelpTopics", "Tópicos da ajuda" },
      { "mLanguageS", "Idioma" },
      { "mBugReport", "Relatar erro" },
      { "mAbout", "Sobre" },

      // Menu Help mnemonics
      { "mneHelp", "65" },
      { "mneHelpTopics", "84" },
      { "mneLanguageS", "73" },
      { "mneBugReport", "82" },
      { "mneAbout", "83" },

      // GUI
      { "gCoords", "Coordenadas" },
      { "gGrid", "Grade" },
      { "gSnap", "Alinhar à grade" },
      { "gKeyboard", "Teclado" },
      { "gNotFound", "não encontrado." },
      { "gIntFrameGeo", "Geometria:  " },
      { "gIntFrameMesh", "Malha:  " },
      { "gWaitMessage", "Aguarde..." },
      { "uiShowAxisCoords", "Mostrar eixos" },

      // Save properties file
      { "cmSavingFile", "Erro gravando arquivo" },

      // Menu File
      { "uiMnuFile", "Arquivo" },
      { "uiItemNew", "Novo" },
      { "uiOpen", "Abrir" },
      { "uiSave", "Salvar" },
      { "uiSave As", "Salvar como" },
      { "uiClose", "Fechar" },
      { "uiPrint", "Imprimir" },
      { "uiExit", "Sair" },

      // Menu Modify
      { "uiMnuModify", "Modificar" },
      { "uiParallel", "Copiar em 3D" },
      { "uiCopyObj", "Copiar" },
      { "uiMoveObj", "Mover" },
      { "uiMove", "Mover arestas" },
      { "uiMoveNodes", "Mover vértices" },
      { "uiJoin", "Juntar duas arestas" },
      { "uiReflexion", "Espelhar" },
      { "uiRotation", "Rotacionar" },
      { "uiScale", "Escalonar" },
      { "uiStretch", "Esticar / mover" },
      { "uiRegion", "Criar região" },
      { "uiMakeHole", "Inserir furo poligonal" },
      { "uiMakeHoleCir", "Inserir furo circular" },
      { "uiMakeHoleRet", "Inserir furo retangular" },
      { "uiRemoveHole", "Remover furo" },
      { "uiDivide", "Dividir em N partes" },
      { "uiIsoMapping", "Mapeamento isoparamétrico pela divisão da aresta" },
      { "uiDivideFrame", "Dividir elemento de barra" },
      { "uiDivideBoundary", "Dividir contorno de elemento" },
      { "uiBreak", "Quebrar na posição indicada" },

      // Menu Model
      { "uiModel", "Modelo" },
      { "uiModel_DataStructute", "Listar a estrutura de dados (V, A, F)" },
      { "uiModel_CheckDate", "Verificar a consistência dos dados" },
      { "uiModel_BuiltFEM", "Construir o modelo de elementos finitos" },
      { "uiModel_ExportFEM", "Exportar o modelo de elementos finitos" },

      // Menu Mesh
      { "uiMesh", "Malha" },
      { "uiMesh_SetAttributes", "Definir modelo de análise e atributos..." },
      { "uiMesh_MkMesh", "Gerar malha (fronteiras automáticas)" },
      { "uiMesh_MkBoundary", "Definir fronteira para região" },
      { "uiMesh_DelBoundary", "Remover fronteira da região" },
      { "uiMesh_MkRegion2", "Map. transfinito lofting" },
      { "uiMesh_MkRegion3", "Map. transfinito trilinear" },
      { "uiMesh_MkRegion4", "Map. transfinito bilinear" },
      { "uiMesh_L2ToL3OrL4", "Transform. L2 em L3/L4..." },
      { "uiMeshTriangulate", "Dividir região em triângulos." },
      { "uiRemoveElem", "Remover nó ou elemento" },

      // Menu Node
      { "uiFem_Node", "Nó" },
      { "uiFem_NodeAtt", "Atributos dos nós..." },
      { "uiFem_Restraints", "Restrições..." },
      { "uiFem_PreDisplac", "Deslocamentos pré-definidos..." },
      { "uiFem_Spring", "Molas..." },

      // Menu Element
      { "uiFem_Element", "Elemento" }, 
      { "uiFem_MaterialList", "Definir lista de materiais..." },
      { "uiFem_SectionList", "Definir lista de seções..." },
      { "uiFem_EndReleases", "Liberações nas extremidades..." },
      { "uiFem_TempChanges", "Variação de temperatura..." },
      { "uiFem_PreStrains", "Deformações pré-definidas..." },
      { "uiFem_IniEquiNodeForces", "Força nodal equivalente inicial..." },
      { "uiFem_ElasticConnec", "Conexões elásticas..." },
      { "uiFem_ElemAtt", "Atributos do elemento..." },

      // Menu Load
      { "uiFem_Load", "Cargas" },
      { "uiFem_Combin", "Definir carregamentos e combinações..." },
      { "uiFem_NForces", "Aplicar cargas concentradas no nó" },
      { "uiFem_ECForces", "Aplicar cargas concentradas em elementos de barra" },
      { "uiFem_PECForces", "Aplicar cargas concentradas em arestas de elementos planos" },
      { "uiFem_EDForces", "Aplicar cargas de linha em elementos de barra" },
      { "uiFem_PEDForces", "Aplicar cargas de linha em arestas de elementos planos" },
      { "uiFem_EPlnLoad", "Aplicar cargas de linha em elementos planos" },
      { "uiFem_ESForces", "Aplicar cargas de área em elementos planos" },
      { "uiFem_EPtForces", "Aplicar cargas concentradas no interior de elementos planos" },

      // Menu Break
      { "uiMnuBreak", "Quebrar" },
      { "uiBreakAt", "a aresta no vértice indicado." },
      { "uiBreakRelative", "a aresta na posição indicada..." },
      { "uiBreakAtLineInters", "na interseção de duas arestas." },

      // Menu Inquiry
      { "uiMnuInquiry", "Investigar" },
      { "uiDistance", "Verificar distância entre vértices" },
      { "uiSelectElement", "Informações sobre o objeto selecionado" },
      { "uiPlanarSubdivision", "Listar dados do modelo..." },

      // Menu Window
      { "uiMnuWindow", "Janela" },
      { "uiCascade", "Cascata" },
      { "uiTile", "Lado a lado" },

      // Menu Settings
      { "uiMnuSettings", "Atribuir" },
      { "uiShowAxis", "Eixos XYZ" },
      { "uiToolBars", "Barras de ferramentas" },
      { "uiGridSpacing", "Grade" },
      { "uiDrawingArea", "Área de desenho" },
      { "uiVEF", "Vértices / arestas / faces" },
      { "uiFVEF", "Vértices / arestas" },
      { "uiColors", "Cores" },

      // Menu Draw
      { "uiMnuDraw", "Desenhar" },
      { "uiBuildUpStructures", "Estruturas" },
      { "uiVertex", "Ponto" },
      { "uiEdge", "Linha" },
      { "uiFace", "Região retangular" },
      { "uiFaceC", "Região circular" },
      { "uiPolyline", "Multilinha" },
      { "uiRectangle", "Retângulo" },
      { "uiQuadraticCurve", "Curva quadrática" },
      { "uiCubicCurve", "Curva cúbica" },
      { "uiCircle", "Círculo" },
      { "uiArc", "Arco (centro, início, fim)" },
      { "uiFSphericalD", "Domo esférico reticulado" },
      { "uiFCylindricalShell", "Cilindro reticulado" },
      { "uiBeam", "Viga" },
      { "uiGrid", "Grelha" },
      { "uiZPlane", "Fixar Z= " },
      { "uiPFrame", "Pórtico plano" },
      { "uiSFrame", "Pórtico espacial" },
      { "uiPTruss", "Treliça Pratt" },
      { "uiRPTruss", "Treliça Pratt retangular" },
      { "uiHTruss", "Treliça Howe" },
      { "uiRHTruss", "Treliça Howe retangular" },

      // Menu Edit
      { "uiMnuEdit", "Editar" },
      { "uiUndo", "Desfazer" },
      { "uiRedo", "Refazer" },
      { "uiCut", "Cortar" },
      { "uiCopy", "Copiar" },
      { "uiPaste", "Colar" },
      { "uiErase", "Apagar" },
      { "uiCancel", "Cancelar" },

      // Menu Select
      { "uiMnuSelect", "Selecionar" },
      { "uiSelect", "Um por um" },
      { "uiSelectBoundary", "Selecionar fronteira" },
      { "uiSelectByLine", "Através de uma linha" },
      { "uiSelectByWindow", "Através de uma janela" },
      { "uiSelectByName", "Através do nome" },
      { "uiSelectAllFaces", "Todas as regiões" },
      { "uiSelectAllEdges", "Todas as arestas" },
      { "uiSelectAllVertex", "Todos os vértices" },
      { "uiSelectAllNodes", "Todos os nós" },
      { "uiSelectAllBarElem", "Todos os elem. de barra" },
      { "uiSelectAllParElem", "Todos os elem. planos" },
      { "uiSelectAllBoundary", "Todas as fronteiras" },
      { "uiSelectAll", "Todos os elementos" },
      { "uiUnselectAll", "Remove seleção" },

      // Menu View
      { "uiMnuView", "Vista" },
      { "uiAddView", "Adiciona uma vista" },
      { "uiModelsAndViews", "Modelos e vistas..." },
      { "uiShowSelected", "Mostrar apenas os selecionados" },
      { "uiHideSelected", "Esconde os selecionados" },
      { "uiShowAll", "Mostra todos" },
      { "uiPan", "Mover" },
      { "uiWindow", "Aproximar com janela" },
      { "uiIn", "Aproximar mais" },
      { "uiOut", "Afastar" },
      { "uiExtents", "Enquadrar nos extremos" },
      { "uiAll", "Enquadrar nos limites" },
      { "uiLast", "Última aproximação" },
      { "uiRedraw", "Redesenha" },
      { "uiProjectionXY", "Projeção no plano XY" },
      { "uiProjectionXZ", "Projeção no plano XZ" },
      { "uiProjectionYZ", "Projeção no plano YZ" },
      { "uiIsometricSWView", "Perspectiva SW" },
      { "uiIsometricSEView", "Perspectiva SE" },
      { "uiRotateinXaxis", "Rotação no eixo X" },
      { "uiRotateinYaxis", "Rotação no eixo Y" },
      { "uiRotateinZaxis", "Rotação no eixo Z" },
      { "uiTransfor", "Transformações..." },
      { "uiAngIncr", "Incremento do ângulo" },
      { "uiViewScale", "Escalonar" },
      { "uiViewSpin", "Rotacionar no plano XY" },
      { "uiViewRotation", "Rotacionar" },

      // ToolBars
      { "uiFileToolBar", "Arquivo" },
      { "uiSelectToolBar", "Seleção" },
      { "uiZoomToolBar", "Ampliar" },
      { "uiViewToolBar", "Vista" },
      { "uiDrawToolBar", "Desenho" },
      { "uiModifyToolBar", "Modificar" },
      { "uiInquiryToolBar", "Investigar" },
      { "uiSettingsToolBar", "Atribuir" },
      { "uiWorkPlaneToolBar", "Plano de trabalho" },
      { "uiSecMatToolBar", "Seções/materiais" },

      // ToolBars Show
      { "uiShowNodeLabels", "Mostrar identificador dos nós." },
      { "uiShowNodeCoords", "Mostrar coordenadas dos nós." },
      { "uiShowElementCoords", "Mostrar identificador dos elementos." },
      { "uiShowAxisCoords", "Mostrar eixo local do elemento." },
      { "uiShowSectionId", "Mostrar identificador das seções transversais." },

      // ------------------------------------------------------------------------------
      // Buttons
      // ------------------------------------------------------------------------------

      // Buttons Ok / Cancel
      { "btnOk", "Aceitar" },
      { "btnCancel", "Cancelar" },
      { "btnApply", "Aplicar" },
      { "btnUpdate", "Atualizar" },
      { "btnClose", "Fechar" },
      { "btnExample", "Exemplo" },
      { "btnChangeColor", "Alterar..." },
      { "btnNew", "Novo..." },
      { "btnModify", "Modificar..." },
      { "btnRemove", "Remover" },
      { "btnRemove...", "Remover..." },
      { "btnRemovePtLoad", "Remover carga pontual" },
      { "btnAdd", "Adicionar" },
      { "btnAdd...", "Adicionar..." },
      { "btnAddPtLoad", "Adicionar carga pontual" },
      { "btnCoords...", "X,Y,Z..." },
      { "btnClearLoads...", "Limpar..." },

      // Modules buttons
      { "modGeometry", "Geometria" },
      { "modMesh", "Malha" },
      { "modProcessor", "Processador" },
      { "modPostProcessor", "Pós-processador" },

      // ------------------------------------------------------------------------------
      // Dialogs
      // ------------------------------------------------------------------------------

      // Dialog messages
      { "dlgAlertMsg1", "Mensagem de alerta" },
      { "dlgAlertMsg2", "Um valor não é válido. Verifique!" },
      { "dlgErrorMsg", "Mensagem de erro" },
      { "dlgInfoMsg", "Informação" },
      { "dlgSelectMsg", "Selecione alguns elementos." },
      { "dlgSelectFramedEl", "Selecione alguns elementos de barra." },
      { "dlgSelectEl", "Selecione elementos de barra." },
      { "dlgSelectPlaneEl", "Selecione alguns elementos planos." },
      { "dlgSelect1PlaneEl", "Selecione apenas um elemento plano." },
      { "dlgSelectNode", "Selecione alguns nós." },
      { "dlgSelectFace", "Selecione duas faces para criar um furo." },
      { "dlgSelectHole", "Selecione o furo a ser removido." },
      { "dlgExistFace", "Já existe uma face ou furo dentro desta região." },

      { "NotImplemented", "Este recurso ainda não foi implementado." },
      { "dlgExistModel", "Um modelo com o mesmo nome já está aberto!" },
      { "dlgSelectEdge", "Selecione a aresta a ser dividida." },

      // Bug report dialog
      { "bug1", "Para fazer comentários e sugestões ou relatar erros, "
        + "por favor envie um e-mail para:" },
      { "bug2", "Relatar erro INSANE" },

      // AboutDialog
      { "aboutClose", "Fechar" },
      { "aboutTitle", "Sobre o INSANE" },

      // Dialog NewStartMenuDialog
      { "dlgNSMDTitle", "Novo projeto" },

      // Model Name Dialog
      { "dlgModelName_msg0", "Nova pasta e novo modelo geométrico" },
      { "dlgModelName_msg1", "Modelo " },
      { "dlgModelName_msg2", "Nome" },
      { "dlgModelName_msg3", "Já existe um modelo com este nome." },
      { "dlgModelName_msg4", "Malha " },
      { "dlgModelName_msg5", "Sem nome" },
      { "dlgModelName_msg6", "O arquivo não pode ser aberto como modelo reticulado." },
      { "dlgModelName_msg7", "O arquivo já existe." },

      // Mirror Dialog
      { "dlgMirror_msg1", "Espelhar" },
      { "dlgMirror_msg2", "Posicionar espelho no eixo" },
      { "dlgMirror_msg3", "Apagar objetos selecionados." },
      { "dlgMirror_msg4", "Plano do espelho" },
      { "dlgMirror_msg5", "Detalhes" },

      // Work Plane Dialog
      { "dlgWorkPlane_msg1", "Plano de desenho" },
      { "dlgWorkPlane_msg2", "Posicionar o plano em" },
      { "dlgWorkPlane_msg3", "Desenhar no plano" },
      { "dlgWorkPlane_msg4", "Detalhes" },

      // Rotate Dialog
      { "dlgRotate_msg1", "Rotacionar" },
      { "dlgRotate_msg2", "Ângulo de rotação:" },
      { "dlgRotate_msg3", "Apagar objetos selecionados." },
      { "dlgRotate_msg4", "Eixo de rotação" },
      { "dlgRotate_msg5", "Posição do eixo" },
      { "dlgRotate_msg6", "Detalhes" },
      { "dlgRotate_msg7", "graus" },

      // Scale Dialog
      { "dlgScale_msg1", "Escalar" },
      { "dlgScale_msg2", "Fator de escala" },
      { "dlgScale_msg3", "Ponto base" },
      { "dlgScale_msg4", "Escala uniforme" },

      // ModelSelection Dialog
      { "dlgMdlSelect_msg1", "Modelos e vistas" },
      { "dlgMdlSelect_msg2", "O modelo atual é  " },
      { "dlgMdlSelect_msg3", "Nova vista" },
      { "dlgMdlSelect_msg4", " Vistas" },
      { "dlgMdlSelect_msg5", "Uma vista" },
      { "dlgMdlSelect_msg6", "foi adicionada para o" },
      { "dlgMdlSelect_msg7", "Um modelo deve ser selecionado." },
      { "dlgMdlSelect_msg8", "Uma vista deve ser selecionada." },
      { "dlgMdlSelect_msg9", "A vista " },
      { "dlgMdlSelect_msg10", "foi trazida para frente." },
      { "dlgMdlSelect_msg11", "Renomear" },
      { "dlgMdlSelect_msg12", "para" },
      { "dlgMdlSelect_msg13", "Renomear a vista" },
      { "dlgMdlSelect_msg14", "foi renomeada para" },
      { "dlgMdlSelect_msg15", "O comando que renomeia a vista foi cancelado." },
      { "dlgMdlSelect_msg16", "foi removida do modelo" },
      { "dlgMdlSelect_msg17", "Todas as vistas do" },
      { "dlgMdlSelect_msg18", "foram fechadas." },
      { "dlgMdlSelect_msg19", " Modelos " },
      { "dlgMdlSelect_msg20", "Opções" },
      { "dlgMdlSelect_btn1", "Nova vista..." },
      { "dlgMdlSelect_btn2", "Para frente" },
      { "dlgMdlSelect_btn3", "Renomear..." },
      { "dlgMdlSelect_btn4", "Fechar vista" },
      { "dlgMdlSelect_btn5", "Fechar todas" },
      { "dlgMdlSelect_btn6", "Fechar modelo" },
      { "dlgMdlSelect_btn7", "Novo modelo..." },

      // FrameGenerator Dialog
      { "dlgFrameGen_msg1", "Gerador de pórtico" },
      { "dlgFrameGen_msg2", "Número de colunas" },
      { "dlgFrameGen_msg3", "Número de níveis" },
      { "dlgFrameGen_msg4", "Número de planos Z" },
      { "dlgFrameGen_msg5", "Largura" },
      { "dlgFrameGen_msg6", "Altura" },
      { "dlgFrameGen_msg7", "Profundidade" },
      { "dlgFrameGen_msg8", "Características" },
      { "dlgFrameGen_msg9", "Posicionar em" },
      { "dlgFrameGen_msg10", "Pórtico plano" },
      { "dlgFrameGen_msg11", "Pórtico espacial" },
      { "dlgFrameGen_msg12", "Exemplo" },

      // GridGenerator Dialog
      { "dlgGridGen_msg1", "Desenha uma grelha" },
      { "dlgGridGen_msg2", "dividir em" },
      { "dlgGridGen_msg3", "dividir em" },
      { "dlgGridGen_msg4", "Lx" },
      { "dlgGridGen_msg5", "Lz" },
      { "dlgGridGen_msg6", "Características" },
      { "dlgGridGen_msg7", "Posicionar em" },
      { "dlgGridGen_msg8", "partes.  Esp X =" },
      { "dlgGridGen_msg9", "partes.  Esp Z =" },
      { "dlgGridGen_msg10", "Criar regiões entre arestas." },
      { "dlgGridGen_msg11", "Atualizar esp." },

      // LimitsSetting Dialog
      { "dlgLimDialog_msg0", "Área de desenho" },
      { "dlgLimDialog_msg1", "Limites do desenho" },
      { "dlgLimDialog_msg2", "X inicial" },
      { "dlgLimDialog_msg3", "Y inicial" },
      { "dlgLimDialog_msg4", "Largura" },
      { "dlgLimDialog_msg5", "Altura" },
      { "dlgLimDialog_msg6", "Cores" },
      { "dlgLimDialog_msg7", "Grade" },
      { "dlgLimDialog_msg8", "Fundo" },

      // Grid Dialog
      { "dlgGrid_msg1", "Grade" },
      { "dlgGrid_msg2", "Dimensões da grade" },
      { "dlgGrid_msg3", "Cor" },
      { "dlgGrid_msg4", "Largura" },
      { "dlgGrid_msg5", "Altura" },

      // Axis Dialog
      { "dlgAxis_msg1", "Eixos XYZ" },
      { "dlgAxis_msg2", "Visível" },
      { "dlgAxis_msg3", "Posição" },
      { "dlgAxis_msg4", "No baricentro do modelo" },
      { "dlgAxis_msg5", "Tamanho" },
      { "dlgAxis_msg6", "Características" },

      // Colors Dialog
      { "dlgColors_msg1", "Atribuição de cores" },
      { "dlgColors_msg2", "Cores" },
      { "dlgColors_msg3", "Elementos" },
      { "dlgColors_msg4", " Vértices" },
      { "dlgColors_msg5", " Pontos de controle" },
      { "dlgColors_msg6", " Arestas" },
      { "dlgColors_msg7", " Faces fechadas" },
      { "dlgColors_msg8", " ID faces" },
      { "dlgColors_msg9", " Área de desenho" },
      { "dlgColors_msg10", " Grade" },
      { "dlgColors_msg11", " Seleções" },
      { "dlgColors_msg12", " Faces abertas" },

      // BreakAt Dialog
      { "dlgBreakAt_msg0", "Quebrar a aresta " },
      { "dlgBreakAt_msg1", "Inserir" },
      { "dlgBreakAt_msg2", "Informações" },
      { "dlgBreakAt_msg3", "Características" },
      { "dlgBreakAt_msg4", "Comprimento" },
      { "dlgBreakAt_msg5", "Início" },
      { "dlgBreakAt_msg6", "Fim" },
      { "dlgBreakAt_msg7", "Distância" },
      { "dlgBreakAt_msg8", "Meio" },
      { "dlgBreakAt_msg9", "Referência" },
      { "dlgBreakAt_msg10", "Vértice inicial" },
      { "dlgBreakAt_msg11", "Vértice final" },
      { "dlgBreakAt_msg12", "Distância relativa > comprimento da aresta." },
      { "dlgBreakAt_msg13", "O valor não é válido. Verifique." },
      { "dlgBreakAt_msg14", "A aresta foi quebrada." },
      { "dlgBreakAt_msg15", "Selecione a aresta a ser quebrada." },
      { "dlgBreakAt_msg16", "Quebrar esta aresta na interseção." },
      { "dlgBreakAt_msg17", "Selecione a aresta a ser quebrada e um vértice sobre a mesma." },

      // OffSet Dialog
      { "dlgOffSet_msg1", "Cópia paralela" },
      { "dlgOffSet_msg2", "Distância (+/-)" },
      { "dlgOffSet_msg3", "Num. de cópias" },
      { "dlgOffSet_msg4", "Características" },
      { "dlgOffSet_msg5", "Cópia paralela:  Eixo [ " },
      { "dlgOffSet_msg6", " ]  /  Distância [ " },
      { "dlgOffSet_msg7", "vértices sobrepostos em arestas." },
      { "dlgOffSet_msg8", "Eixo" },

      // Divide Dialog
      { "dlgDivide_msg1", "Dividir" },
      { "dlgDivide_msg2", "Segmentos" },
      { "dlgDivide_msg3", "Dividir em" },
      { "dlgDivide_msg4", "Características" },
      { "dlgDivide_msg5", "Apenas inserir vértices" },
      { "dlgDivide_msg6", "Quebrar nas interseções" },
      { "dlgDivide_msg7", "O valor não é um inteiro." },

      // DivideInL3OrL4 Dialog
      { "dlgL3OrL4_msg1", "Tranformar L2" },
      { "dlgL3OrL4_msg2", "Novo elemento" },
      { "dlgL3OrL4_msg3", "com 3 nós" },
      { "dlgL3OrL4_msg4", "com 4 nós" },
      { "dlgL3OrL4_msg5", "O elemento selecionado não é um L2!" },

      // Draw Circle Dialog
      { "dlgCircle_msg1", "Círculo" },
      { "dlgCircle_msg2", "Raio =" },
      { "dlgCircle_msg3", "Dimensão" },

      // Draw Rectangle Dialog
      { "dlgRectangle_msg1", "Retângulo" },
      { "dlgRectangle_msg2", "Dimensões" },
      { "dlgRectangle_msg3", "Largura" },
      { "dlgRectangle_msg4", "   Altura" },

      // Analisys Model Dialog
      { "dlgAnalysis_msg0", "Modelo de análise" },
      { "dlgAnalysis_msg1", "Viga" },
      { "dlgAnalysis_msg2", "Pórtico plano" },
      { "dlgAnalysis_msg3", "Treliça plana" },
      { "dlgAnalysis_msg4", "Grelha" },
      { "dlgAnalysis_msg5", "Pórtico espacial" },
      { "dlgAnalysis_msg6", "Treliça espacial" },
      { "dlgAnalysis_msg7", "Estado plano de tensão" },
      { "dlgAnalysis_msg8", "Estado plano de deformação" },
      { "dlgAnalysis_msg9", "Axissimétrico" },
      { "dlgAnalysis_msg10", "Pórtico espacial de Euler" },
      { "dlgAnalysis_msg11", "Pórtico espacial de Timoshenko" },
      { "dlgAnalysis_msg12", "Placa espessa de Reissner-Mindlin " },
      { "dlgAnalysis_msg13", "Placa fina de Reissner-Mindlin com integração reduzida" },
      { "dlgAnalysis_msg14", "Placa fina de Reissner-Mindlin com integração seletiva" },
      { "dlgAnalysis_msg15", "Placa fina de Reissner-Mindlin com deformação "
        + "de cisalhamento imposta" },
      { "dlgAnalysis_msg16", "Placa fina de Reissner-Mindlin com heterosis" },
      { "dlgAnalysis_msg17", "Placa fina de Reissner-Mindlin com heterosis e integração reduzida" },
      { "dlgAnalysis_msg18", "Placa fina de Kirchhoff com elemento MZC e integração numérica" },
      { "dlgAnalysis_msg19", "Placa fina de Kirchhoff com elemento MZC e integração analítica" },
      { "dlgAnalysis_msg20", "Placa fina de Kirchhoff com elemento BFS e integração numérica" },
      { "dlgAnalysis_msg21", "Placa fina de Kirchhoff com elemento BFS e integração analítica" },
      { "dlgAnalysis_msg22", "Placa fina de Kirchhoff com elemento CKZ e integração numérica" },
      { "dlgAnalysis_msg23", "Placa fina de Kirchhoff com elemento CKZ e integração analítica" },
      { "dlgAnalysis_msg24", "Placa fina de Kirchhoff com elemento Cowper e integração numérica" },
      { "dlgAnalysis_msg25", "Placa fina de Kirchhoff com elemento Cowper e integração analítica" },
      { "dlgAnalysis_msg26", "Linha reta 1D" },
      { "dlgAnalysis_msg27", "Linha reta 2D" },
      { "dlgAnalysis_msg28", "Linha reta 3D" },
      { "dlgAnalysis_msg29", "Sólido" },
      { "dlgAnalysis_msg30", "Estado plano de Tensão em meio contínuo micropolar" },
      { "dlgAnalysis_msg31", "Estado plano de deformação em meio contínuo micropolar" },

      { "dlgAnalysis_msg1001", "Pórtico espacial de Timoshenko + placa espessa de "
        + "Reissne- Mindlin" },
      { "dlgAnalysis_msg1002", "Pórtico espacial de Euler + placa fina de Kirchhoff "
        + "com elemento MZC" },
      { "dlgAnalysis_msg1003", "Pórtico plano + estado plano de tensão" },

      { "dlgAnalysis_msg99", "Para o modelo de análise: " },
      { "dlgAnalysis_msg100", "\nnão é possível combinar elementos." },
      { "dlgAnalysis_msg101", "\n\nRemova os elementos de barra." },
      { "dlgAnalysis_msg102", "\n\nRemova os elementos planos." },
      { "dlgAnalysis_msg103", "\no Modelo precisa ter elementos de barra e elementos planos." },

      { "dlgAnalysis_msg104", "Os elementos encontrados na malha não são" 
        + "\nválidos para esse modelo de análise." },

      { "dlgAnalysis_msg105", "\n\nEscolha outro modelo de análise ou refaça a malha" 
        + "\ncom elementos do tipo: " },

      { "dlgAnalysis_msg201", "Grupo de elementos" },
      { "dlgAnalysis_msg202", "Elementos de barra" },
      { "dlgAnalysis_msg203", "Placas de Reissner-Mindlin" },
      { "dlgAnalysis_msg204", "Placas de Kirchhoff" },
      { "dlgAnalysis_msg205", "Elementos planos" },
      { "dlgAnalysis_msg206", "Elementos unidimensionais" },
      { "dlgAnalysis_msg207", "Elementos combinados" },

      { "dlgAnalysis_msg301", "Tipos de análise" },
      { "dlgAnalysis_msg302", "Verificar solução x modelo de análise" },

      { "dlgAnalysis_msg401", "Modelo de análise do elemento" },

      // Vertex, Edge, Face Dialog
      { "dlgVEF_msg0", "Configuração dos elementos" },
      { "dlgVEF_msg1", "Vértices / nós" },
      { "dlgVEF_msg2", "Arestas / barras" },
      { "dlgVEF_msg3", "Faces / elem." },
      { "dlgVEF_msg4", "IS ligado" },
      { "dlgVEF_msg5", "Mostrar coordenadas" },
      { "dlgVEF_msg6", "Selecionável" },
      { "dlgVEF_msg7", "Mostrar pontos de controle" },
      { "dlgVEF_msg8", "Nenhum" },
      { "dlgVEF_msg9", "Transparente" },
      { "dlgVEF_msg10", "Opaco" },
      { "dlgVEF_msg11", "Tam. fonte" },
      { "dlgVEF_msg12", "Tam. marca" },
      { "dlgVEF_msg13", "Preenchimento" },
      { "dlgVEF_msg14", "Cor dos vértices / nós" },
      { "dlgVEF_msg15", "Cor das arestas / barras" },
      { "dlgVEF_msg16", "Cor das faces / elementos" },
      { "dlgVEF_msg17", "Algum tamanho de fonte não é válido. Verifique." },
      { "dlgVEF_msg18", "Incrementos" },

      // Node Attributes Dialog
      { "dlgNodeAttr_msg0", "Atributos dos nós" },
      { "dlgNodeAttr_msg1", "Restrições" },
      { "dlgNodeAttr_msg2", "Mola" },
      { "dlgNodeAttr_msg3", "Massa" },
      { "dlgNodeAttr_msg4", "Amortecimento" },
      { "dlgNodeAttr_msg5", "Deslocamentos prescritos" },
      { "dlgNodeAttr_msg6", "Ângulo" },
      { "dlgNodeAttr_msg7", "Impedir deslocamento na direção do eixo X" },
      { "dlgNodeAttr_msg8", "Impedir deslocamento na direção do eixo Y" },
      { "dlgNodeAttr_msg9", "Impedir deslocamento na direção do eixo Z" },
      { "dlgNodeAttr_msg10", "Impedir rotação em torno do eixo X" },
      { "dlgNodeAttr_msg11", "Impedir rotação em torno do eixo Y" },
      { "dlgNodeAttr_msg12", "Impedir rotação em torno do eixo Z" },
      { "dlgNodeAttr_msg13", "Kx:  coef. de mola à translação em X" },
      { "dlgNodeAttr_msg14", "Ky:  coef. de mola à translação em Y" },
      { "dlgNodeAttr_msg15", "Kz:  coef. de mola à translação em Z" },
      { "dlgNodeAttr_msg16", "Krx:  coef. de mola à rotação em X" },
      { "dlgNodeAttr_msg17", "Kry:  coef. de mola à rotação em Y" },
      { "dlgNodeAttr_msg18", "Krz:  coef. de mola à rotação em Z" },
      { "dlgNodeAttr_msg19", "Dx:  deslocamento X" },
      { "dlgNodeAttr_msg20", "Dy:  deslocamento Y" },
      { "dlgNodeAttr_msg21", "Dz:  deslocamento Z" },
      { "dlgNodeAttr_msg22", "Rx: rotação em X" },
      { "dlgNodeAttr_msg23", "Ry: rotação em Y" },
      { "dlgNodeAttr_msg24", "Rz: rotação em Z" },
      { "dlgNodeAttr_msg25", "Msx:  direção X" },
      { "dlgNodeAttr_msg26", "Msy:  direção Y" },
      { "dlgNodeAttr_msg27", "Msz:  direção Z" },
      { "dlgNodeAttr_msg28", "Msrx: rotação em X" },
      { "dlgNodeAttr_msg29", "Msry: rotação em Y" },
      { "dlgNodeAttr_msg30", "Msrz: rotação em Z" },
      { "dlgNodeAttr_msg31", "Cx:  direção X" },
      { "dlgNodeAttr_msg32", "Cy:  direção Y" },
      { "dlgNodeAttr_msg33", "Cz:  direção Z" },
      { "dlgNodeAttr_msg34", "Crx: rotação em X" },
      { "dlgNodeAttr_msg35", "Cry: rotação em Y" },
      { "dlgNodeAttr_msg36", "Crz: rotação em Z" },
      { "dlgNodeAttr_msg37", "x / X: ângulo entre eixo x local e X global" },
      { "dlgNodeAttr_msg38", "y / Y: ângulo entre eixo y local e Y global" },
      { "dlgNodeAttr_msg39", "z / Z: ângulo entre eixo z local e Z global" },
      { "dlgNodeAttr_msg40", "Wxx: curvatura em X" },
      { "dlgNodeAttr_msg41", "Wxy: curvatura de torção" },
      { "dlgNodeAttr_msg42", "Wyy: curvatura em Y" },
      { "dlgNodeAttr_msg43", "Curvaturas" },

      // Cross Section Dialog
      { "dlgCrossSec_msg0", "Seção transversal" },
      { "dlgCrossSec_msg1", "Lista de Seções" },
      { "dlgCrossSec_msg2", "Propriedades" },
      { "dlgCrossSec_msg3", "Opções" },
      { "dlgCrossSec_msg4", "Nome" },
      { "dlgCrossSec_msg5", "Seção" },
      { "dlgCrossSec_msg6", "Remover a seção:  " },
      { "dlgCrossSec_msg7", "Nova seção" },
      { "dlgCrossSec_msg8", "Já existe uma seção com este nome." },
      { "dlgCrossSec_msg9", "Tipo" },
      { "dlgCrossSec_msg10", "Genérica" },
      { "dlgCrossSec_msg11", "Retangular" },
      { "dlgCrossSec_msg12", "Discreta" },
      { "dlgCrossSec_msg13", "Espessura" },
      { "dlgCrossSec_msg14", "Camadas" },
      { "dlgCrossSec_msg15", "Opções" },
      { "dlgCrossSec_msg16", "Seção genérica." },
      { "dlgCrossSec_msg17", "Seção retângular ( b, h = ? )" },
      { "dlgCrossSec_msg18", "Seção circular ( R = ? )" },
      { "dlgCrossSec_msg19", "Seção tipo I ( bf, tf, d, tw = ? )" },
      { "dlgCrossSec_msg20", "Seção gerada através de um editor." },
      { "dlgCrossSec_msg21", "Seção com apenas uma camada ( t = ? )." },
      { "dlgCrossSec_msg22", "Seção com várias camadas ( t = t1+t2+...tn )." },
      { "dlgCrossSec_msg23", "Dimensões" },
      { "dlgCrossSec_msg24", "Circular" },
      { "dlgCrossSec_msg25", "Perfil I" },
      { "dlgCrossSec_msg26", "Nenhuma" },
      { "dlgCrossSec_msg27", "Nome ligado" },
      { "dlgCrossSec_msg28", "A lista de seções foi atualizada." },
      { "dlgCrossSec_msg29", "Seção para microplanos" },
      { "dlgCrossSec_msg30", "Microplanos" },

      // Section Generic Dialog
      { "dlgSecGeneric_msg1", "Área da seção" },
      { "dlgSecGeneric_msg2", "Mom. de inércia à torção ( Ix )" },
      { "dlgSecGeneric_msg3", "Mom. de inércia à flexão y ( Iy )" },
      { "dlgSecGeneric_msg4", "Mom. de inércia à flexão z ( Iz )" },
      { "dlgSecGeneric_msg5", "Altura da seção" },
      { "dlgSecGeneric_msg6", "Fator de forma Y" },
      { "dlgSecGeneric_msg7", "Fator de forma Z" },

      // Section Thickness Dialog
      { "dlgSecThickness_msg1", "Espessura" },

      // Section Microplane Dialog
      { "dlgSecMicroplane_msg1", "Núm. microplanos" },
      { "dlgSecMicroplane_msg2", "Raio" },
      { "dlgSecMicroplane_msg3", "Espessura" },

      // Section Layers Dialog
      { "dlgSecLayers_msg1", "C" },
      { "dlgSecLayers_msg2", "Camadas" },
      { "dlgSecLayers_msg3", "Escolha..." },

      // Material Dialog
      { "dlgMaterial_msg0", "Material" },
      { "dlgMaterial_msg1", "Meio material" },
      { "dlgMaterial_msg2", "Incluído no modelo" },
      { "dlgMaterial_msg3", "Propriedades" },
      { "dlgMaterial_msg4", "Opções" },
      { "dlgMaterial_msg5", "Descrição" },
      { "dlgMaterial_msg6", "Valor" },
      { "dlgMaterial_msg7", "Remover o material:  " },
      { "dlgMaterial_msg8", "Novo material" },
      { "dlgMaterial_msg9", "Nome" },
      { "dlgMaterial_msg10", "Já existe um material com este nome." },
      { "dlgMaterial_msg11", "Esse campo precisa de um número real." },
      { "dlgMaterial_msg12", "Ainda não definidos." },
      { "dlgMaterial_msg13", "Os materiais ainda não foram definidos!" },
      { "dlgMaterial_msg14", "Este material está definido em algumas seções." },
      { "dlgMaterial_msg15", "Nenhum" },

      // Loading Dialog
      { "dlgLoading_msg0", "Carregamentos e combinações" },
      { "dlgLoading_msg1", "Nome/descrição" },
      { "dlgLoading_msg2", "Escolha..." },
      { "dlgLoading_msg3", "Opções" },
      { "dlgLoading_msg4", "Remover carregamento:  " },
      { "dlgLoading_msg5", "<< Nenhum >>" },
      { "dlgLoading_msg6", "Peso próprio" },
      { "dlgLoading_msg7", "Permanente" },
      { "dlgLoading_msg8", "Sobrecarga" },
      { "dlgLoading_msg9", "Vento" },
      { "dlgLoading_msg10", "Dinâmico" },
      { "dlgLoading_msg11", "Terremoto" },
      { "dlgLoading_msg12", "Neve" },
      { "dlgLoading_msg13", "Outro" },
      { "dlgLoading_msg14", "Combinações" },
      { "dlgLoading_msg15", "Nova combinação" },
      { "dlgLoading_msg16", "Nome" },
      { "dlgLoading_msg17", "Comb " },
      { "dlgLoading_msg18", "Já existe uma combinação com este nome." },
      { "dlgLoading_msg19", "Remover combinação:  " },
      { "dlgLoading_msg20", "Casos de carga da combinação selecionada" },
      { "dlgLoading_msg21", "Caso" },
      { "dlgLoading_msg22", "Caso de carga" },
      { "dlgLoading_msg23", "Combinação / caso de carga" },
      { "dlgLoading_msg24", "Tipo de função" },
      { "dlgLoading_msg25", "Constante" },
      { "dlgLoading_msg26", "Harmónica" },
      { "dlgLoading_msg27", "Rampa" },
      { "dlgLoading_msg28", "Passo" },
      { "dlgLoading_msg29", "Amplitude" },
      { "dlgLoading_msg30", "Duração" },
      { "dlgLoading_msg31", "Amplitude final" },
      { "dlgLoading_msg32", "Frequência" },
      { "dlgLoading_msg33", "Período" },
      { "dlgLoading_msg34", "Ângulo da fase" },
      { "dlgLoading_msg35", "Função escalar" },
      { "dlgLoading_msg36", "Carregamento incremental" },
      { "dlgLoading_msg37", "Escolha um nome!" },
      { "dlgLoading_msg38", "Modificar caso selecionado..." },
      { "dlgLoading_msg39", "Os carregamentos ainda não foram definidos." },
      { "dlgLoading_msg40", "Início" },
      { "dlgLoading_msg41", "Fim" },

      // Nodal Loads Dialog
      { "dlgNodalLoads_msg0", "Carregamentos no nó." },
      { "dlgNodalLoads_msg1", "Carregamento" },
      { "dlgNodalLoads_msg3", "Remover cargas de todos os carregamentos?" },

      // Element Point Loads Dialog
      { "dlgElPtLoads_msg0", "Cargas pontuais no elemento" },
      { "dlgElPtLoads_msg1", "Pontos de carga por carregamento" },
      { "dlgElPtLoads_msg2", "Cargas pontuais para o carregamento selecionado" },
      { "dlgElPtLoads_msg3", "Exemplo" },
      { "dlgElPtLoads_msg4", "Selecione uma carga na tabela." },
      { "dlgElPtLoads_msg5", "Atenção: verifique as coordenadas!" },
      { "dlgElPtLoads_msg6", "Representação" },
      { "dlgElPtLoads_msg7", "Mostrar as coordenadas sob a carga." },
      { "dlgElPtLoads_msg8", "\nO ponto [" },
      { "dlgElPtLoads_msg9", "] está fora do elemento." },

      // Element Line Loads Dialog
      { "dlgElLineLoads_msg0", "Cargas lineares no elemento" },
      { "dlgElLineLoads_msg1", "Cargas de linha por carregamento" },
      { "dlgElLineLoads_msg2", "Cargas pontuais para a carga de linha selecionada" },
      { "dlgElLineLoads_msg3", "Exemplo" },
      { "dlgElLineLoads_msg4", "Selecione um ponto na tabela." },
      { "dlgElLineLoads_msg5", "Cargas de linha." },
      { "dlgElLineLoads_msg6", "Elem ref: " },
      { "dlgElLineLoads_msg7", "- carga de linha nº " },
      { "dlgElLineLoads_msg8", "Segmento: " },
      { "dlgElLineLoads_msg9", "No contorno" },

      // Element Area Loads Dialog
      { "dlgElAreaLoads_msg0", "Cargas de área no elemento" },
      { "dlgElAreaLoads_msg1", "Cargas de área por carregamento" },
      { "dlgElAreaLoads_msg2", "Cargas pontuais para a carga de área selecionada" },
      { "dlgElAreaLoads_msg3", "Exemplo" },
      { "dlgElAreaLoads_msg4", "Selecione um ponto na tabela." },
      { "dlgElAreaLoads_msg5", "Cargas de área" },
      { "dlgElAreaLoads_msg6", "Elem ref: " },
      { "dlgElAreaLoads_msg7", "- carga de área nº " },
      { "dlgElAreaLoads_msg8", "Uniforme" },

      // ReferencePoint Dialog
      { "dlgRefPoint_msg1", "Ponto de aplicação" },
      { "dlgRefPoint_msg2", "Informações" },
      { "dlgRefPoint_msg3", "Características" },
      { "dlgRefPoint_msg4", "Comprimento" },
      { "dlgRefPoint_msg5", "Início" },
      { "dlgRefPoint_msg6", "Fim" },
      { "dlgRefPoint_msg7", "Distância" },
      { "dlgRefPoint_msg8", "Meio" },
      { "dlgRefPoint_msg9", "Referência" },
      { "dlgRefPoint_msg10", "Nó inicial" },
      { "dlgRefPoint_msg11", "Nó final" },
      { "dlgRefPoint_msg12", "Distância relativa > comprimento do elemento." },
      { "dlgRefPoint_msg13", "O valor não é válido. Verifique." },

      // Bean Generator Dialog
      { "dlgBeanGenerator_msg0", "Gerador de viga Contínua." },
      { "dlgBeanGenerator_msg1", "Exemplo" },
      { "dlgBeanGenerator_msg2", "Dimensão dos vãos" },
      { "dlgBeanGenerator_msg3", "Adicionar vão" },
      { "dlgBeanGenerator_msg4", "Remover vão" },
      { "dlgBeanGenerator_msg5", "Compr" },
      { "dlgBeanGenerator_msg6", "A geometria de uma viga foi gerada." },

      // Make Boundary Dialog
      { "dlgMakeBoundary_msg0", "Definição de fronteira" },
      { "dlgMakeBoundary_msg1", "Representação" },
      { "dlgMakeBoundary_msg2", "A fronteira será representada apenas por este ponto." },
      { "dlgMakeBoundary_msg3", "A fronteira começa e termina neste ponto (uma volta)." },

      // Processor Dialog
      { "dlgProcessor_msg0", "Processador" },
      { "dlgProcessor_msg1", "Tipo de análise" },
      { "dlgProcessor_msg2", "Tipo de processador" },
      { "dlgProcessor_msg3", "Automático" },
      { "dlgProcessor_msg4", "Interativo" },
      { "dlgProcessor_msg5", "Modos de persistencia" },
      { "dlgProcessor_msg6", "O modelo de elementos finitos ainda não foi gerado." },
      { "dlgProcessor_msg7", "Arquivo binário" },
      { "dlgProcessor_msg8", "Arquivo XML" },
      { "dlgProcessor_msg9", "O modelo foi solucionado." },
      { "dlgProcessor_msg10", "Salve o modelo antes de processar." },
      { "dlgProcessor_msg11", "Remoto" },
      { "dlgProcessor_msg12", "Os parâmetros da solução ainda não foram definidos." },
      { "cmdVerifyDataProblem", "Os dados estão incorretos!" },
      { "warning", "Atenção" },

      // Processor Dialog Solution List
      { "dlgSolution_msg0", "Tipo de solução" },

      { "dlgSolution_msg1", "Análise linear estática" },
      { "dlgSolution_msg2", "Análise fisicamente não-linear" },
      { "dlgSolution_msg3", "Análise geometricamente não-linear (LT)" },
      { "dlgSolution_msg4", "Análise geometricamente não-linear (LA)" },
      { "dlgSolution_msg5", "Análise dinâmica linear" },
      { "dlgSolution_msg50", "Análise dinâmica geometricamente não-linear" },
      { "dlgSolution_msg51", "Análise dinâmica geometricamente não-linear (barras)" },

      { "dlgSolution_msg6", "Controle de carga" },
      { "dlgSolution_msg7", "Controle direto de deslocamento" },
      { "dlgSolution_msg8", "Controle de deslocamento generalizado" },
      { "dlgSolution_msg9", "Controle de resíduo ortogonal" },
      { "dlgSolution_msg10", "Controle por trabalho" },
      { "dlgSolution_msg11", "Controle de comprimento de arco cilíndrico" },
      { "dlgSolution_msg12", "Controle de comprimento de arco ortogonal à tangente inicial" },
      { "dlgSolution_msg13", "Controle de comprimento de arco ortogonal à tangente anterior" },
      { "dlgSolution_msg14", "Vibração modal" },
      { "dlgSolution_msg15", "Superposição de deslocamentos" },
      { "dlgSolution_msg16", "Superposição de acelerações" },
      { "dlgSolution_msg17", "Newmark-β" },
      { "dlgSolution_msg18", "Wilson-θ" },
      { "dlgSolution_msg19", "Diferença central" },

      { "dlgSolution_msg20", "Passo" },
      { "dlgSolution_msg21", "Newton-Raphson padrão" },
      { "dlgSolution_msg22", "Newton-Raphson modificado" },
      { "dlgSolution_msg23", "Newton-Raphson padrão - resíduo ortogonal" },

      { "dlgSolution_msg24", "Tipo de amortecimento" },
      { "dlgSolution_msg25", "Prescrito" },
      { "dlgSolution_msg26", "Material" },
      { "dlgSolution_msg27", "Rayleigh" },

      { "dlgSolution_msg28", "Problema modal" },
      { "dlgSolution_msg29", "Iteração inversa" },
      { "dlgSolution_msg30", "Iteração no subespaço" },

      { "dlgSolution_msg31", "Direção de controle" },
      { "dlgSolution_msg32", "Direção X" },
      { "dlgSolution_msg33", "Direção Y" },
      { "dlgSolution_msg34", "Direção Z" },

      { "dlgSolution_msg201", "Tempo final" },
      { "dlgSolution_msg202", "Duração do passo de tempo" },
      { "dlgSolution_msg203", "Precisão" },
      { "dlgSolution_msg204", "Número de modos" },
      { "dlgSolution_msg205", "α" }, // alpha
      { "dlgSolution_msg206", "β" }, // beta
      { "dlgSolution_msg207", "θ" }, // theta
      { "dlgSolution_msg208", "γ" }, // gamma

      { "dlgSolution_msg209", "Número máximo de passos" },
      { "dlgSolution_msg210", "Número máximo de iterações" },
      { "dlgSolution_msg211", "Tolerância" },
      { "dlgSolution_msg212", "Fator de carga" },
      { "dlgSolution_msg213", "Nó controlado" },
      { "dlgSolution_msg214", "Passo de tempo atual" },
      { "dlgSolution_msg215", "Comprimento de arco" },
      { "dlgSolution_msg216", "λ" }, // lambda
      { "dlgSolution_msg217", "q" },

      { "dlgSolution_msg218", "Tipo de convergência" },
      { "dlgSolution_msg219", "Força" },
      { "dlgSolution_msg220", "Deslocamento" },
      { "dlgSolution_msg221", "Força e deslocamento" },

      { "dlgSolution_msg222", "Incr. no passo da cópia" },

      { "dlgSolution_msg000", "Vetor de amortecimento modal" },
      { "dlgSolution_msg000", "Tipo de convergência" },
      { "dlgSolution_msg000", "Deslocamento máximo" },

      { "dlgSolution_msg101", "Controle de comprimento de arco" },
      { "dlgSolution_msg102", "Frequências e modos de vibração" },
      { "dlgSolution_msg103", "Histórico" },
      { "dlgSolution_msg104", "Parâmetros" },

      { "dlgSolution_msg301", "Esse tipo de solução não é possível" 
        + "\npara o modelo de análise adotado." },

      { "dlgSolution_msg302", "A solução é possível." 
        + "\nVerifique parametros a definir." },

      { "dlgSolution_msg303", "A combinação [ " },
      { "dlgSolution_msg304", " ] não possui carregamento incremental." },
      { "dlgSolution_msg305", "Verifique no histórico as combinações sem carregamento "
        + "incremental." },

      // Framed Solver type
      { "dlgSolverType_0", "Tipo de solucionador" },
      { "dlgSolverType_1", "Método de Cholesky" },
      { "dlgSolverType_2", "Método dos gradientes conjugados" },
      { "dlgSolverType_3", "Procedimento para MEFG" },

      // Framed Attributes Dialog
      { "dlgFramedAttr_msg0", "Atributos para elementos de barra" },
      { "dlgFramedAttr_msg1", "Ts: Temperatura na fibra superior" },
      { "dlgFramedAttr_msg2", "Tn: Temperatura na fibra neutra" },
      { "dlgFramedAttr_msg3", "Ti: Temperatura na fibra inferior" },
      { "dlgFramedAttr_msg4", "Nó inicial" },
      { "dlgFramedAttr_msg5", "Nó final" },
      { "dlgFramedAttr_msg6", "Imagem" },
      { "dlgFramedAttr_msg7", "Carregamento" },
      { "dlgFramedAttr_msg8", "Variação de temperatura" },

      // Isoparametric Mesh Dialog
      { "dlgIsoMapping_msg0", "Gerar malha isoparamétrica" },
      { "dlgIsoMapping_msg1", "Dividir aresta em" },
      { "dlgIsoMapping_msg2", "partes." },
      { "dlgClose", "Fechar" },

      // ------------------------------------------------------------------------------
      // Commands
      // ------------------------------------------------------------------------------

      // Command Draw Line / Polyline
      { "cmdLine_msg0", "Desenhando múltiplas arestas..." },
      { "cmdLine_msg1", "Desenhando arestas..." },
      { "cmdLine_msg2", "Indique o primeiro vértice..." },
      { "cmdLine_msg3", "Indique o próximo vértice." },
      { "cmdLine_msg4", "Existente: " },
      { "cmdLine_msg5", "Vértice adicionado em " },
      { "cmdLine_msg6", "Inserir vértice na aresta " },
      { "cmdLine_msg7", "Indique o segundo vértice: " },
      { "cmdLine_msg8", "O vértice deve ser diferente..." },
      { "cmdLine_msg9", "Já existe uma aresta entre estes vértices!" },
      { "cmdLine_msg10", "Total de arestas existentes: " },
      { "cmdLine_msg11", "Já existe uma curva com esses vértices e pontos de controle!" },

      // Command Draw Circle
      { "cmdCircle_msg1",
          "Desenhar Circulo: Indique o centro do círculo ou [ botão direito para finalizar ]." },
      { "cmdCircle_msg2", "Desenhar círculo: indique o raio." },
      { "cmdCircle_msg3", "Desenhar círculo: já existe um círculo nesta posição." },
      { "cmdCircle_msg4", "Desenhar círculo: os pontos para centro e raio devem ser diferentes." },

      // Command Draw Arc
      { "cmdArc_msg1", "Desenhar arco: Indique o centro do arco ou "
        + "[ botão direito para finalizar ]" },
      { "cmdArc_msg2", "Desenhar arco: indique o ponto de partida..." },
      { "cmdArc_msg3", "Desenhar arco: indique o ponto de chegada (anti-horário)." },
      { "cmdArc_msg4", "Desenhar arco: já existe um arco nesta posição." },
      { "cmdArc_msg5", "Desenhar arco: os pontos para centro, início e fim devem ser diferentes." },

      // Command Draw QuadraticCurve
      { "cmdQuadCurve_msg1", "Desenhar curva quadrática: indique o primeiro ponto ou "
        + "[ botão direito para finalizar ]." },
      { "cmdQuadCurve_msg2", "Desenhar curva quadrática: indique um ponto de controle." },
      { "cmdQuadCurve_msg3", "Desenhar curva quadrática: indique o ponto final." },
      { "cmdQuadCurve_msg4", "Desenhar curva quadrática: os pontos inicial e final devem ser "
        + "diferentes." },

      // Command Draw CubicCurve
      { "cmdCubicCurve_msg1",
          "Desenhar curva cúbica: indique o primeiro ponto ou [ botão direito para finalizar ]." },
      { "cmdCubicCurve_msg2", "Desenhar curva cúbica: indique o primeiro ponto de controle." },
      { "cmdCubicCurve_msg3", "Desenhar curva cúbica: indique o segundo ponto de controle." },
      { "cmdCubicCurve_msg4", "Desenhar curva cúbica: indique o ponto final." },
      { "cmdCubicCurve_msg5", "Desenhar curva cúbica: os pontos inicial e final devem ser "
        + "diferentes." },

      // Command Draw Point
      { "cmdPoint_msg1", "Desenhar vértice: um vértice foi adicionado em:  " },
      { "cmdPoint_msg2", "Desenhar vértice: este vértice já existe no modelo." },
      { "cmdPoint_msg3", "Desenhar vértice: já existe um vértice nesta posição." },
      { "cmdPoint_msg4", "Desenhar vértice: inserindo vértices... " },

      // Command Cancel
      { "cmdCancel_msg1", "Comando:" },
      { "cmdCancel_msg2", "Comando cancelado." },
      { "cmdAddPtCancel_msg2", "  [ botão esquerdo = adiciona Ponto  /  "
        + "botão direito = cancela ]." },

      // Command Draw Rectangle
      { "cmdRectangle_msg1", "Retângulo: primeiro Canto..." },
      { "cmdRectangle_msg2", "Retângulo: outro canto (botão direito para cancelar)." },
      { "cmdRectangle_msg3", "Já existe uma aresta nesta posição." },

      // Command Draw Face / Draw Region
      { "cmdFace_msg1", "Face: primeiro canto..." },
      { "cmdFace_msg2", "Face: outro canto (botão direito para cancelar)." },
      { "cmdFace_msg3", "As arestas selecionadas não formam um polígono fechado." },
      { "cmdFace_msg4", "Selecione as arestas numa sequência horária ou anti-horária." },
      { "cmdFace_msg5", "Selecione pelo menos 3 arestas." },
      { "cmdFace_msg6", "Uma região foi criada." },

      // Command Snap
      { "cmdSnap_msg1", "A captura foi ativada novamente." },

      // Command Select
      { "cmdSelect_msg0", "[ botão direito = seleção por janela ]" },
      { "cmdSelect_msg1", "[ botão direito = seleção individual ]" },
      { "cmdSelect_msg2", "Seleção através de uma linha: indique o ponto inicial..." },
      { "cmdSelect_msg3", "Seleção através de uma linha: indique o ponto final." },
      { "cmdSelect_msg4", " objetos foram selecionados." },
      { "cmdSelect_msg5", "A linha não intercepta nenhum elemento." },
      { "cmdSelect_msg6", "Seleção por janela: indique o primeiro canto..." },
      { "cmdSelect_msg7", "Seleção por janela: indique o outro canto." },
      { "cmdSelect_msg8", "Todos os elementos foram selecionados." },
      { "cmdSelect_msg9", "Todas as arestas foram selecionadas." },
      { "cmdSelect_msg10", "Todas as faces foram selecionadas." },
      { "cmdSelect_msg11", "Todos os vértices foram selecionados." },
      { "cmdSelect_msg12", "As seleções foram removidas." },
      { "cmdSelect_msg13", "Selecione objetos:  " },
      { "cmdSelect_msg14", " selecionado(s)" },
      { "cmdSelect_msg15", "Selecione as arestas que definem o contorno do furo..." },
      { "cmdSelect_msg16", "[ botão direito = cria furo ]." },
      { "cmdSelect_msg17", "Selecione objetos antes de aplicar o comando." },
      { "cmdSelect_msg18", "Selecione alguns vértices..." },
      { "cmdSelect_msg19", "Selecione algumas arestas..." },
      { "cmdSelect_msg20", "Selecionar apenas vértice" },
      { "cmdSelect_msg21", "Selecionar apenas aresta" },
      { "cmdSelect_msg22", "Selecionar apenas região" },
      { "cmdSelect_msg23", "Selecionar apenas nó" },
      { "cmdSelect_msg24", "Selecionar apenas elemento de barra" },
      { "cmdSelect_msg25", "Selecionar apenas elemento plano" },
      { "cmdSelect_msg26", "Dividir em N partes.\nSelecione apenas elementos planos." },
      { "cmdSelect_msg27", "Todas as fronteiras foram selecionadas." },
      { "cmdSelect_msg28",
        "Para definir uma fronteira, selecione uma região e alguns dos seus vértices.\n\n"
        + "A escolha dos vértices pode ser feita das seguintes maneiras:\n\n"
        + "a) Selecione < apenas um vértice > para definir uma fronteira cíclica (ela começa e \n"
        + "termina no mesmo vértice) ou para definir uma fronteira representada apenas por ele;\n\n"
        + "b) Selecione < dois vértices >: um para definir o início e outro para o final;\n\n"
        + "c) Selecione < um a um > no sentido anti-horário.\n\n"
        + "Selecionando apenas a região, a fronteira será representada pelo centro da mesma.\n\n\n"
        + "As fronteiras serão utilizadas para o Mapeamento Transfinito: \n\n"
        + "a) Lofting:   possível após a definição de duas fronteiras;\n"
        + "b) Trilinear: possível após a definição de três fronteiras;\n"
        + "c) Bilinear:  possível após a definição de quatro fronteiras." },
      { "cmdSelect_msg29", "Selecionar apenas fronteira." },
      { "cmdSelect_msg30", "Dividir em N partes.\nSelecione apenas elementos de barra." },
      { "cmdSelect_msg31", "Não existem objetos selecionados." },
      { "cmdSelect_msg32", "Selecione uma região para o mapeamento." },
      { "cmdSelect_msg33", "Selecione uma região para a triangulação." },
      { "cmdSelect_msg34", "Selecione uma região triangular ou quadrilateral"
        + "\n que possua pelo menos um vértice por lado." },
      { "cmdSelect_msg35", "Selecione um elemento do tipo T3 ou Q4 para triangulação." },
      { "cmdSelect_msg36", "[ botão direito = Remove todos objetos selecionados. ]" },

      // Command Triangulate
      { "cmdTriang_msg1", "A região selecionada foi triagulada." },

      // Command New
      { "cmdNew_msg1", "Um modelo  [ " },
      { "cmdNew_msg2", " ]  foi criado." },
      { "cmdNew_msg3", "Comando  'novo modelo'  cancelado." },

      // Command Distance
      { "cmdDistance_msg1", "Distância >> indique o primeiro ponto:  " },
      { "cmdDistance_msg2", "Distância >> indique o segundo ponto:  " },
      { "cmdDistance_msg3", "O ponto deve ser diferente..." },
      { "cmdDistance_msg4", "Distância = " },
      { "cmdDistance_msg5", "Ponto:  " },

      // Command Inquiry
      { "cmdInquiry_msg1", "v" },
      { "cmdInquiry_msg2", "Aresta " },
      { "cmdInquiry_msg3", "Face " },
      { "cmdInquiry_msg4", "  compr. = " },
      { "cmdInquiry_msg5", "Investigando < " },
      { "cmdInquiry_msg6", " > elementos:" },
      { "cmdInquiry_msg7", "  /  raio = " },
      { "cmdInquiry_msg8", "  /  ângulo inicial = " },
      { "cmdInquiry_msg9", "  /  ângulo final = " },
      { "cmdInquiry_msg10", "Curva quadrática." },
      { "cmdInquiry_msg11", "Curva cúbica." },
      { "cmdInquiry_msg12", "Círculo: " },
      { "cmdInquiry_msg13", "Arco: " },
      { "cmdInquiry_msg14", "Linha: " },
      { "cmdInquiry_msg15", "  centro: " },

      // Command Redraw
      { "cmdRedraw_msg1", "Comando: redesenha." },

      // Command MakeHole
      { "cmdMakeHole_msg0",
        "Instruções:" + "\n1- Selecione a face onde o furo será criado. "
        + "\n2- Selecione as arestas que definem o contorno do furo."
        + "\n3- Após a seleção, use o botão direito para finalizar." },
      { "cmdMakeHole_msg1", "Selecione a face onde o furo será criado..." },
      { "cmdMakeHole_msg2", "Selecione as arestas que definem o contorno do furo..." },
      { "cmdMakeHole_msg3", "O furo foi criado." },
      { "cmdMakeHole_msg4", "A seleção não define um poligono fechado. "
        + "Selecione as arestas no sentido horário ou anti-horário." },
      { "cmdMakeHole_msg5", "Selecione pelo menos 2 objetos." },
      { "cmdMakeHole_msg6", "O objeto selecionado não é uma face." },
      { "cmdMakeHole_msg7", "O furo foi removido." },
      { "cmdMakeHole_msg8", "Desenhe o furo circular..." },
      { "cmdMakeHole_msg9", "Instruções:\n1- Selecione a face onde o furo será criado. "
        + "\n2- Indique o centro e raio do círculo." },
      { "cmdMakeHole_msg10", "Instruções:" 
        + "\n1- Selecione a face onde o furo será criado. \n2- Desenhe o retângulo." },
      { "cmdMakeHole_msg11", "Desenhe o furo retangular..." },
      { "cmdMakeHole_msg12", "Furo retangular: indique um canto ou [ botão direito para sair]. " },
      { "cmdMakeHole_msg13", "Furo retangular: indique o outro canto." },
      { "cmdMakeHole_msg14", "Furo circular: indique o centro ou "
        + "[ botão direito para finalizar ]." },
      { "cmdMakeHole_msg15", "Furo circular: indique o raio." },

      // Command RemoveHole
      { "cmdRemoveHole_msg0", "Dê um clique dentro do furo ou [ botão direito para sair]." },
      { "cmdRemoveHole_msg1", "Furo removido " },
      { "cmdRemoveHole_msg2", "A região indicada não representa um furo." },

      // Command Draw Frame
      { "cmdDrawFrame_msg1", "Quadro desenhado: colunas= " },
      { "cmdDrawFrame_msg2", "  Níveis= " },
      { "cmdDrawFrame_msg3", "  Planos Z = " },
      { "cmdDrawFrame_msg4", "  Largura= " },
      { "cmdDrawFrame_msg5", "  Altura= " },
      { "cmdDrawFrame_msg6", "  Profundidade= " },
      { "cmdDrawFrame_msg7", "Arestas estão se sobrepondo (ao todo: " },
      { "cmdDrawFrame_msg8", " ) e não serão geradas." },

      // Command Draw Grid
      { "cmdDrawGrid_msg1", "Grelha desenhada: Lx = " },
      { "cmdDrawGrid_msg2", "  Lz = " },
      { "cmdDrawGrid_msg3", "  eX = " },
      { "cmdDrawGrid_msg4", "  eZ = " },

      // Command Open
      { "cmdOpen_msg1", "Arquivo aberto:  " },
      { "cmdOpen_msg2", "O arquivo" },
      { "cmdOpen_msg3", "já está aberto." },
      { "cmdOpen_msg4", "O arquivo não pode ser aberto." },
      { "cmdOpen_msg5", "não existe." },

      // Command Close
      { "cmdClose_msg1", "O modelo " },
      { "cmdClose_msg2", "foi fechado. " },

      // Command Pan
      { "cmdPan_msg1", "Mover vista: clique e arraste [ botão direito para cancelar ]." },

      // Command Stretch
      { "cmdStretch_msg0", "Esticar / mover: selecione uma aresta "
        + "[ botão direito para cancelar ]." },
      { "cmdStretch_msg1", "Esticar / mover: indique um ponto base (na aresta ou um vértice ou "
        + "outro ponto)..." },
      { "cmdStretch_msg2", "Esticar / mover: mova e indique o ponto de destino." },

      // Command CopyObj
      { "cmdCopyObj_msg0", "Copiar: indique um ponto base [ botão direito para cancelar ]." },
      { "cmdCopyObj_msg1", "Copiar: mova e indique o ponto de destino "
        + "[ botão direito para cancelar ]." },

      // Command MoveObj
      { "cmdMoveObj_msg0", "Mover: indique um ponto base [ botão direito para cancelar ]." },
      { "cmdMoveObj_msg1", "Mover: mova e indique o ponto de destino "
        + "[ botão direito para cancelar ]." },

      // Command SetWorkPlane
      { "cmdSetWorkPlane_msg1", "Plano" },

      // Command Break
      { "cmdBreak_msg0", "Selecione duas arestas que se interceptam." },
      { "cmdBreak_msg1", "As arestas selecionadas são parallelas." },
      { "cmdBreak_msg2", "As arestas selecionadas são coincidentes." },
      { "cmdBreak_msg3", "A interseção destas arestas está no ponto: " },
      { "cmdBreak_msg4", "Não é possível quebrar arestas curvas." },
      { "cmdBreak_msg5", "A quebra na interseção vale somente para arestas sem curva." },
      { "cmdBreak_msg6", "O elemento selecionado não é um L2." },

      // Command Move Vertex
      { "cmdMove_msg1", "O vértice " },
      { "cmdMove_msg2", "não pode ser movido. Já existe outro com as mesmas coordenadas." },
      { "cmdMove_msg3", "Comando mover desfeito." },
      { "cmdMove_msg4", "Deslocamentos adotados >>" },
      { "cmdMove_msg5", "Mover vértices" },
      { "cmdMove_msg6", "Mover arestas" },

      // Command TransformToFemModel
      { "cmdTransfTo_msg1", "A malha foi transformada em um modelo de elementos finitos." },
      { "cmdTransfTo_msg2", "Agora defina atributos para os elementos." },
      { "cmdTransfTo_msg3", "O modelo de elementos finitos foi removido." },
      { "cmdTransfTo_msg4", "Agora a malha pode ser editada novamente." },
      { "cmdTransfTo_msg5", "Use o comando [ malha >> transformar para FEM... ]." },

      // Command SetAttributesToMesh
      { "cmdSetAttributesTo_msg1", "A malha está pronta para receber atributos." },
      { "cmdSetAttributesTo_msg2", "A definição dos atributos foi cancelada." },
      { "cmdSetAttributesTo_msg3", "Agora a malha pode ser editada novamente." },
      { "cmdSetAttributesTo_msg4", "Use o comando [ malha >> definir atributos... ]." },
      { "cmdSetAttributesTo_msg5", "Verifique as curvas que ainda não foram discretizadas." },
      { "cmdSetAttributesTo_msg6", "As regiões ainda não foram discretizadas." },

      // Command Divide
      { "cmdDivide_msg1", "A aresta foi dividida em [ " },
      { "cmdDivide_msg2", " ] partes." },
      { "cmdDivide_msg3", " novos vértices foram inseridos sobre a aresta." },
      { "cmdDivide_msg4", "O elemento " },
      { "cmdDivide_msg5",
        " é do tipo L2 e faz fronteira com um elemento plano."
        + "\nPrimeiro, use o comando [dividir elemento de barra]." },

      // Command Show/Hide
      { "cmdShow_msg1", "Todos os elementos estão visíveis agora." },
      { "cmdShow_msg2", "Alguns elementos foram definidos como invisíveis." },
      { "cmdShow_msg3", "Alguns elementos foram definidos como visíveis." },

      // ParserGeoToMesh
      { "cmdParserGM_msg0", "Parser: geometria / malha" },
      { "cmdParserGM_msg1", "Dados do modelo geométrico" },
      { "cmdParserGM_msg2", "Vértices = " },
      { "cmdParserGM_msg3", "Arestas = " },
      { "cmdParserGM_msg4", "Regiões = " },
      { "cmdParserGM_msg5", "Composição da malha" },
      { "cmdParserGM_msg6", "Utilizar apenas elementos de barras" },
      { "cmdParserGM_msg7", "Utilizar apenas elementos planos" },
      { "cmdParserGM_msg8", "Combinar elementos: barras + planos" },
      { "cmdParserGM_msg9", "Primeiro você deve usar o comando DIVIDE sobre os círculos." },

      // MakeBoundary
      { "cmdMakeBoundary_msg0", "Selecione uma fronteira." },
      { "cmdMakeBoundary_msg1", "Uma nova fronteira foi criada com os vértices: | " },
      { "cmdMakeBoundary_msg2", "Uma fronteira foi removida." },
      { "cmdMakeBoundary_msg3", "As fronteiras estão definidas. Faça o mapeamento." },
      { "cmdMakeBoundary_msg4", "A fronteira [" },
      { "cmdMakeBoundary_msg5", "] não pertence a esta região." },
      { "cmdMakeBoundary_msg6", "A divisão das fronteiras não está consistente." },
      { "cmdMakeBoundary_msg7", "F1 diferente de F3  ou  F2 diferente de F4." },
      { "cmdMakeBoundary_msg8", "F" },
      { "cmdMakeBoundary_msg9", " ponto(s)." },
      { "cmdMakeBoundary_msg10", "F1 diferente de F2." },
      { "cmdMakeBoundary_msg11", "F1 diferente de F2 e de F3." },
      { "cmdMakeBoundary_msg12", "O elemento [  " },
      { "cmdMakeBoundary_msg13", " ] não é uma boa escolha.\nUse o comando desfazer." },

      // Make Region
      { "cmdMakeRegion_msg0", "Mapeamento" },
      { "cmdMakeRegion_msg1", "Uma região lofting foi mapeada com elementos " },
      { "cmdMakeRegion_msg2", "Uma região trilinear foi mapeada com elementos " },
      { "cmdMakeRegion_msg3", "Uma região bilinear foi mapeada com elementos " },
      { "cmdMakeRegion_msg4", "Forma do elemento" },
      { "cmdMakeRegion_msg5", "Direção transversal" },
      { "cmdMakeRegion_msg6", "Número de elementos" },
      { "cmdMakeRegion_msg7", "Divisor linear" },
      { "cmdMakeRegion_msg8", "Imagem" },
      { "cmdMakeRegion_msg9", "A malha foi gerada!" 
        + "\nO objeto selecionado não é uma região." },

      // SaveAs
      { "cmdSaveAsTitle", "Salvar como" },
      { "cmdSaveAsWarning", "ATENÇÃO" },
      { "cmdSaveAsWarning1", "O arquivo \"" },
      { "cmdSaveAsWarning2", "\" já existe." },
      { "cmdSaveAsWarning3", "\nDeseja substitui-lo?" },
      { "cmdSaveAsSavedFile", "Arquivo salvo" },

      // CloseFrameGeoCommand
      { "cmdCloseFrameGeoTitle", "Fechar" },
      { "cmdCloseFrameGeoMessage", "Salvar o modelo antes de fechar?" },

      // ExitGeoFrameCommand
      { "cmdExitGeoFrameTitle", "Sair" },
      { "cmdExitGeoFrameMessage", "Salvar o modelo antes de sair?" },

      // SaveAs
      { "cmdSaveSavedFile", "Arquivo salvo" },

      // OpenFrameGeoCommand
      { "cmdOpenFrameWarning", "Erro" },
      { "cmdOpenFrameWarning1", "O arquivo \"" },
      { "cmdOpenFrameWarning2", "\" não existe." },
      { "cmdOpenFrameWarning3", "Não é possível abrir o arquivo." },

      // Check Model
      { "cmdCheckModel_msg1", "\nVerificando os dados do modelo:" },
      { "cmdCheckModel_msg2", "Dados do modelo:  erros encontrados = [ " },
      { "cmdCheckModel_msg3", " ]. \nVerifique o relatório de erros através do histórico." },
      { "cmdCheckModel_msg4", "Os dados do modelo estão corretos!" },
      { "cmdCheckModel_msg5", "MeshModel ok.  Gerando o FemModel..." },

      // ------------------------------------------------------------------------------
      // Commands to FEM Model
      // ------------------------------------------------------------------------------

      // NodalAttributes
      { "cmdNodalAttributes_msg1", "Definindo atributos para os nós..." },
      { "cmdNodalAttributes_msg2", "Algumas restrições foram aplicadas." },
      { "cmdNodalAttributes_msg3", "Algumas molas foram definidas." },
      { "cmdNodalAttributes_msg4", "Carregamento aplicado." },
      { "cmdNodalAttributes_msg5", "Alguns deslocamentos foram impostos." },
      { "cmdNodalAttributes_msg6", "Atributos para os nós cancelado" },

      // ElementAttributes
      { "cmdElemAttributes_msg0", "Atributos do elemento" },
      { "cmdElemAttributes_msg1", "Definindo atributos para os elementos..." },
      { "cmdElemAttributes_msg2", "Carregamento aplicado." },
      { "cmdElemAttributes_msg3", "Atributos definidos para alguns elementos." },
      { "cmdElemAttributes_msg4", "Elemento" },
      { "cmdElemAttributes_msg5", "Tipo de seção" },
      { "cmdElemAttributes_msg6", "Material da seção" },
      { "cmdElemAttributes_msg7", "Modelo de análise" },
      { "cmdElemAttributes_msg8", "Definido por camada" },
      { "cmdElemAttributes_msg9", "Seções transversais ainda não foram definidas no modelo." },
      { "cmdElemAttributes_msg10", "Modelo constitutivo" },
      { "cmdElemAttributes_msg11", "Variação de temperatura" },
      { "cmdElemAttributes_msg12", "Liberação nas extremidades" },
      { "cmdElemAttributes_msg13", "Deformações prescritas" },
      { "cmdElemAttributes_msg14", "Força nodal equivalente" },
      { "cmdElemAttributes_msg15", "Ordem de integração" },
      { "cmdElemAttributes_msg16", "Automática" },
      { "cmdElemAttributes_msg17", "Linear" },
      { "cmdElemAttributes_msg18", "Quadrática" },
      { "cmdElemAttributes_msg19", "Cúbica" },
      { "cmdElemAttributes_msg20", "Quártica" },
      { "cmdElemAttributes_msg21", "Controlador do problema" },

      // Make FemModelCommand
      { "cmdMakeFEM_msg1", "O modelo de elementos finitos foi criado." 
        + "\nPara solucionar, pressione o botão [PROCESSADOR]." },
      { "cmdMakeFEM_msg2", "O INSANE não está habilitado para processar" 
        + "\nmodelos com elementos combinados." },

      // ------------------------------------------------------------------------------
      // END OF LOCALIZED KEY/VALUE PAIRS
  };
}
