package com.JR.SistemaEstoque.Telas;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.util.List;

import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import org.springframework.stereotype.Component;

import com.JR.SistemaEstoque.Model.ItemOrcamento;
import com.JR.SistemaEstoque.Model.Produto;
import com.JR.SistemaEstoque.Service.ProdutoService;

@Component
public class ManFrame extends JFrame {

	private static final long serialVersionUID = 1L;
	

	private final ProdutoService produtoService;

	private JTextField Campobuscar;
	private JTextField nome;
	private JTextField quantidade;
	private JTextField preço;
	
	private DefaultListModel<Produto> meuModelo;  // modelo da lista
	private JList<Produto> jListProdutos;  

	private DefaultListModel<ItemOrcamento> modeloOrcamento;  
	private JList<ItemOrcamento> jListOrcamento;
	  @SuppressWarnings("unused")
	private JLabel lblTotal;
	    
	public ManFrame(ProdutoService produtoService) {
		this.produtoService = produtoService;
		

		// Inicialização do modelo e da lista
		meuModelo = new DefaultListModel<>();
		
		setBackground(new Color(255, 255, 255));
		getContentPane().setBackground(new Color(0, 0, 0));
        setTitle("Tela Principal");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); //centralização
        getContentPane().setLayout(null);
        
        JPanel painelBuscar = new JPanel();
        painelBuscar.setBackground(new Color(0, 255, 128));
        painelBuscar.setBounds(13, 57, 369, 208);
        getContentPane().add(painelBuscar);
        painelBuscar.setLayout(null);
        
        JLabel lblNewLabel = new JLabel("Buscar");
        lblNewLabel.setFont(new Font("Arial Black", Font.PLAIN, 10));
        lblNewLabel.setBounds(10, 0, 58, 26);
        painelBuscar.add(lblNewLabel);
        
        Campobuscar = new JTextField();
        Campobuscar.setFont(new Font("Arial Black", Font.PLAIN, 10));
        Campobuscar.setBounds(11, 23, 336, 19);
        painelBuscar.add(Campobuscar);
        Campobuscar.setColumns(10);
        
     // Listener para busca dinâmica
        Campobuscar.getDocument().addDocumentListener(new DocumentListener() {
            private void updateSuggestions() {
                String texto = Campobuscar.getText().trim().toLowerCase();
                meuModelo.clear();
                if (!texto.isEmpty()) {
                    List<Produto> encontrados = produtoService.buscarPorName(texto);
                    for (Produto p : encontrados) {
                        meuModelo.addElement(p);
                    }
                }
            }

            @Override
            public void insertUpdate(DocumentEvent e) { updateSuggestions(); }
            @Override
            public void removeUpdate(DocumentEvent e) { updateSuggestions(); }
            @Override
            public void changedUpdate(DocumentEvent e) { updateSuggestions(); }
        });
        
        JButton btnADDItem = new JButton("Adicionar");
        btnADDItem.setFont(new Font("Arial Black", Font.PLAIN, 10));
        btnADDItem.addActionListener(e -> {
            Produto selecionado = jListProdutos.getSelectedValue();
            if (selecionado != null) {
                String qtdStr = JOptionPane.showInputDialog(this, "Quantidade do produto:");
                try {
                    int qtd = Integer.parseInt(qtdStr);
                    if (qtd <= 0) {
                        JOptionPane.showMessageDialog(this, "Quantidade deve ser maior que 0!");
                        return;
                    }
                    ItemOrcamento item = new ItemOrcamento(selecionado, qtd);
                    modeloOrcamento.addElement(item);
                    atualizarTotal();
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Digite um número válido para a quantidade.");
                }
            } else {
                JOptionPane.showMessageDialog(this, "Selecione um produto para adicionar ao orçamento!");
            }
        });
        btnADDItem.setBounds(248, 177, 98, 21);
        painelBuscar.add(btnADDItem);
        
        JButton bntApagar = new JButton("Apagar");
        bntApagar.setFont(new Font("Verdana", Font.BOLD, 10));
        bntApagar.setBounds(10, 177, 85, 21);
        painelBuscar.add(bntApagar);
        		
        		
        		JScrollPane scrollListaProdutos = new JScrollPane();
        		scrollListaProdutos.setBounds(10, 46, 336, 121);
        		painelBuscar.add(scrollListaProdutos);
        		jListProdutos = new JList<>(meuModelo);
        		jListProdutos.setFont(new Font("Arial Black", Font.PLAIN, 10));
        		scrollListaProdutos.setViewportView(jListProdutos);
        		jListProdutos.setVisibleRowCount(5); // mostra 5 itens
        		jListProdutos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        		
        				jListProdutos.setCellRenderer((listOrçamento, value, index, isSelected, cellHasFocus) -> {
        					 String texto = String.format("%s | Quantidade: %d | Preço: R$ %.2f",
        					            value.getNome(),
        					            value.getQuantidade(),
        					            value.getPreco());
        				    JLabel label = new JLabel(texto);
        				    if (isSelected) {
        				        label.setBackground(Color.LIGHT_GRAY);
        				        label.setOpaque(true);
        				    }
        				    return label;
        				});
        				
        				JButton bntAtualizar = new JButton("Atualizar");
        				bntAtualizar.setFont(new Font("Arial Black", Font.PLAIN, 10));
        				bntAtualizar.setBounds(129, 177, 85, 21);
        				painelBuscar.add(bntAtualizar);
        				
        				bntAtualizar.addActionListener(e -> {
        				    Produto selecionado = jListProdutos.getSelectedValue();

        				    if (selecionado != null) {
        				        // Pede os novos valores
        				        String novoNome = JOptionPane.showInputDialog(this, "Novo nome:", selecionado.getNome());
        				        String novaQtdStr = JOptionPane.showInputDialog(this, "Nova quantidade:", selecionado.getQuantidade());
        				        String novoPrecoStr = JOptionPane.showInputDialog(this, "Novo preço:", selecionado.getPreco());

        				        try {
        				            int novaQtd = Integer.parseInt(novaQtdStr);
        				            BigDecimal novoPreco = new BigDecimal(novoPrecoStr);

        				            // Atualiza os dados do objeto selecionado
        				            selecionado.setNome(novoNome);
        				            selecionado.setQuantidade(novaQtd);
        				            selecionado.setPreco(novoPreco);

        				            // Salva no banco
        				            produtoService.save(selecionado);

        				            // Atualiza a lista
        				            jListProdutos.repaint();

        				            JOptionPane.showMessageDialog(this, "Produto atualizado com sucesso!");
        				        } catch (NumberFormatException ex1) {
        				            JOptionPane.showMessageDialog(this, "Quantidade e preço devem ser numéricos.");
        				        } catch (Exception ex2) {
        				            JOptionPane.showMessageDialog(this, "Erro ao atualizar produto: " + ex2.getMessage());
        				        }
        				    } else {
        				        JOptionPane.showMessageDialog(this, "Selecione um produto para atualizar!");
        				    }
        				});
        
       
        		bntApagar.addActionListener(e -> {
        		    Produto selecionado = jListProdutos.getSelectedValue(); // pega na hora do clique
        		    if (selecionado != null) {
        		        produtoService.delete(selecionado.getId());
        		        meuModelo.removeElement(selecionado);
        		        JOptionPane.showMessageDialog(this, "Produto apagado com sucesso!");
        		    } else {
        		        JOptionPane.showMessageDialog(this, "Selecione um item antes de apagar!");
        		    }
        		});

        
        //orçamento
        JPanel panel_1 = new JPanel();
        panel_1.setBackground(new Color(0, 255, 128));
        panel_1.setBounds(392, 57, 384, 208);
        getContentPane().add(panel_1);
        panel_1.setLayout(null);
        
        JLabel lblNewLabel_1 = new JLabel("Orçamento");
        lblNewLabel_1.setFont(new Font("Arial Black", Font.PLAIN, 10));
        lblNewLabel_1.setBounds(10, 10, 69, 13);
        panel_1.add(lblNewLabel_1);
        
     // Inicializando o modelo e lista do orçamento
        modeloOrcamento = new DefaultListModel<>();
        jListOrcamento = new JList<>(modeloOrcamento);
        jListOrcamento.setFont(new Font("Arial Black", Font.PLAIN, 10));

        JScrollPane scrollPane = new JScrollPane(jListOrcamento);
        scrollPane.setBounds(10, 33, 364, 134);
        panel_1.add(scrollPane);

        // Render do orçamento igual o de produtos
        jListOrcamento.setCellRenderer((list, value, index, isSelected, cellHasFocus) -> {
            // value é do tipo ItemOrcamento
            String texto = String.format("%s | Qtd: %d | Unit: R$ %.2f | Total: R$ %.2f",
                    value.getProduto().getNome(),       // pega o nome do produto
                    value.getQuantidade(),              // quantidade escolhida
                    value.getPrecoUnitario(),           // preço unitário
                    value.getValortotal());             // total = qtd * unit

            JLabel label = new JLabel(texto);

            if (isSelected) {
                label.setOpaque(true);
                label.setBackground(list.getSelectionBackground());
                label.setForeground(list.getSelectionForeground());
            }

            return label;
        });
        JButton btnImpeimir = new JButton("Imprimir");
        btnImpeimir.setFont(new Font("Arial Black", Font.PLAIN, 10));
        btnImpeimir.addActionListener(new ActionListener() {
        	public void actionPerformed(ActionEvent e) {
        	}
        });
        btnImpeimir.setBounds(289, 177, 85, 21);
        panel_1.add(btnImpeimir);
        
        JButton btnNewButtonCompartilhar = new JButton("Compartilhar");
        btnNewButtonCompartilhar.setFont(new Font("Arial Black", Font.PLAIN, 10));
        btnNewButtonCompartilhar.addActionListener(new ActionListener() {
        	public void actionPerformed(ActionEvent e) {
        	}
        });
        btnNewButtonCompartilhar.setBounds(135, 177, 106, 21);
        panel_1.add(btnNewButtonCompartilhar);
        
        @SuppressWarnings("rawtypes")
		JList listOrcamento = new JList();
        listOrcamento.setBounds(10, 33, 364, 134);
        panel_1.add(listOrcamento);
        
        JButton btnRemover = new JButton("Remover");
        btnRemover.setFont(new Font("Arial Black", Font.PLAIN, 10));
        btnRemover.setBounds(10, 177, 85, 21);
        panel_1.add(btnRemover);
        
        btnRemover.addActionListener(e -> {
            ItemOrcamento selecionado = jListOrcamento.getSelectedValue();
            if (selecionado != null) {
                modeloOrcamento.removeElement(selecionado);
                atualizarTotal(); // atualiza o valor total depois de remover
            } else {
                JOptionPane.showMessageDialog(this, "Selecione um item para remover do orçamento.");
            }
        });
        
        JScrollPane scrollPane1 = new JScrollPane();
        scrollPane1.setBounds(10, 33, 364, 134);
        panel_1.add(scrollPane1);
        
        JPanel panelCadastro = new JPanel();
        panelCadastro.setBackground(new Color(0, 255, 128));
        panelCadastro.setBounds(13, 275, 763, 278);
        getContentPane().add(panelCadastro);
        panelCadastro.setLayout(null);
        
        //Painel de Cadastro
        JLabel lblNewLabel_2 = new JLabel("Cadastrar produto");
        lblNewLabel_2.setFont(new Font("Arial Black", Font.PLAIN, 20));
        lblNewLabel_2.setBounds(271, 24, 234, 33);
        panelCadastro.add(lblNewLabel_2);
        
        JLabel lblNewLabel_3 = new JLabel("Nome");
        lblNewLabel_3.setFont(new Font("Arial Black", Font.PLAIN, 10));
        lblNewLabel_3.setBounds(117, 75, 73, 19);
        panelCadastro.add(lblNewLabel_3);
        
        JLabel lblNewLabel_4 = new JLabel("Quantidade");
        lblNewLabel_4.setFont(new Font("Arial Black", Font.PLAIN, 10));
        lblNewLabel_4.setBounds(115, 130, 85, 13);
        panelCadastro.add(lblNewLabel_4);
        
        JLabel lblNewLabel_5 = new JLabel("Preço");
        lblNewLabel_5.setFont(new Font("Arial Black", Font.PLAIN, 10));
        lblNewLabel_5.setBounds(117, 181, 45, 13);
        panelCadastro.add(lblNewLabel_5);
        
        nome = new JTextField();
        nome.setFont(new Font("Arial Black", Font.PLAIN, 10));
        nome.setBounds(117, 101, 482, 19);
        panelCadastro.add(nome);
        nome.setColumns(10);
        
        quantidade = new JTextField();
        quantidade.setFont(new Font("Arial Black", Font.PLAIN, 10));
        quantidade.setBounds(117, 152, 482, 19);
        panelCadastro.add(quantidade);
        quantidade.setColumns(10);
        
        preço = new JTextField();
        preço.setFont(new Font("Arial Black", Font.PLAIN, 10));
        preço.setBounds(117, 198, 482, 19);
        panelCadastro.add(preço);
        preço.setColumns(10);
        
        JButton btnsave = new JButton("save");
        btnsave.setFont(new Font("Arial Black", Font.PLAIN, 10));
        btnsave.setBounds(514, 230, 85, 21);
        panelCadastro.add(btnsave);
        
        btnsave.addActionListener(e -> salvarProduto());
        
        JPanel panel_4 = new JPanel();
        panel_4.setBackground(new Color(0, 255, 128));
        panel_4.setBounds(13, 10, 763, 37);
        getContentPane().add(panel_4);
        panel_4.setLayout(null);
        
        JLabel lblNewLabel_6 = new JLabel("Agro Rações");
        lblNewLabel_6.setFont(new Font("Arial Black", Font.PLAIN, 24));
        lblNewLabel_6.setBounds(280, 0, 261, 37);
        panel_4.add(lblNewLabel_6);
    }
	
	 private void atualizarTotal() {
		// TODO Auto-generated method stub
		
	}

	private void salvarProduto() {
	        try {
	            String nomeProduto = nome.getText().trim();
	            int quantidadeProduto = Integer.parseInt(quantidade.getText().trim());
	            BigDecimal valor = new BigDecimal(preço.getText().trim());

	            Produto produto = new Produto();
	            produto.setNome(nomeProduto);
	            produto.setPreco(valor);
	            produto.setQuantidade(quantidadeProduto);	            

	            produtoService.save(produto);

	            JOptionPane.showMessageDialog(this, "Produto salvo com sucesso!");
	            nome.setText("");
	            quantidade.setText("");
	            preço.setText("");

	        } catch (NumberFormatException ex) {
	            JOptionPane.showMessageDialog(this, "Quantidade e preço devem ser numéricos.");
	        } catch (Exception ex) {
	            JOptionPane.showMessageDialog(this, "Erro ao salvar produto: " + ex.getMessage());
	        }
	    }

	    
	public DefaultListModel<Produto> getListModel() {
		return meuModelo;
	}


	public void setListModel(DefaultListModel<Produto> listModel) {
		this.meuModelo = listModel;
	}
}
