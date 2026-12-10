package io.github.ahisql.arcadia.view;

import io.github.ahisql.arcadia.graph.SchedulingAlgorithm;
import io.github.ahisql.arcadia.model.InstanceGraph;
import java.io.File;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.UIManager;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;

/**
 * Main application window.
 *
 * @author HALOUI Amine (ahi)
 * @author JALOUZET Jeremie
 * @author XU Jiahuan
 */
public final class MainWindow extends javax.swing.JFrame
{
	private static final long serialVersionUID = 1L;

	private transient InstanceGraph instanceGraph;

	public MainWindow()
	{
		initComponents();
		shortestPathPanel.setVisible(false);
		fileChooser.setFileFilter(new FileNameExtensionFilter("Instance", "dat"));
		fileChooser.setCurrentDirectory(new File("." + File.separator));
	}

	private void chooseInstanceFile()
	{
		if (fileChooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION)
		{
			return;
		}

		try
		{
			instanceGraph = new InstanceGraph(fileChooser.getSelectedFile());
		}
		catch (IOException ex)
		{
			showError("Cannot read the instance file", ex);
			return;
		}

		nodesLabel.setText(String.valueOf(instanceGraph.getNumberOfNodes()));
		arcsLabel.setText(String.valueOf(instanceGraph.getNumberOfArcs()));

		((DefaultTableModel) minimalCostsTable.getModel()).setRowCount(0);
		DefaultTableModel edgeListModel = (DefaultTableModel) edgeListTable.getModel();
		edgeListModel.setRowCount(0);
		nodesComboBox.removeAllItems();

		int[][] adjacencyMatrix = instanceGraph.getAdjacencyMatrix();
		for (int origin = 0; origin < adjacencyMatrix.length; origin++)
		{
			for (int destination = 0; destination < adjacencyMatrix[origin].length; destination++)
			{
				if (adjacencyMatrix[origin][destination] != InstanceGraph.INFINITE_COST)
				{
					edgeListModel.addRow(new Object[] {origin, destination, adjacencyMatrix[origin][destination]});
				}
			}
		}

		for (int node = 0; node < instanceGraph.getNumberOfNodes(); node++)
		{
			nodesComboBox.addItem(String.valueOf(node));
		}

		shortestPathPanel.setVisible(true);
	}

	private void displayMinimalCosts(int initialNode, int[] costs)
	{
		DefaultTableModel minimalCostsModel = (DefaultTableModel) minimalCostsTable.getModel();
		minimalCostsModel.setRowCount(0);

		for (int node = 0; node < costs.length; node++)
		{
			Object cost = costs[node] == InstanceGraph.INFINITE_COST ? "unreachable" : costs[node];
			minimalCostsModel.addRow(new Object[] {initialNode, node, cost});
		}
	}

	private void runShortestPathAlgorithm(boolean useBellman)
	{
		if (instanceGraph == null || nodesComboBox.getSelectedItem() == null)
		{
			return;
		}

		int initialNode = Integer.parseInt((String) nodesComboBox.getSelectedItem());
		try
		{
			int[] costs = useBellman
					? instanceGraph.runBellmanAlgorithm(initialNode)
					: instanceGraph.runDijkstraAlgorithm(initialNode);
			displayMinimalCosts(initialNode, costs);
		}
		catch (IllegalStateException ex)
		{
			showError("Cannot compute the shortest paths", ex);
		}
	}

	private void computeMinimumDuration()
	{
		if (fileChooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION)
		{
			return;
		}

		try
		{
			SchedulingAlgorithm schedulingAlgorithm = new SchedulingAlgorithm(fileChooser.getSelectedFile());
			minimumDurationLabel.setText(String.format(
					"The minimum duration for this project is: %d", schedulingAlgorithm.findMinimumDuration()));
		}
		catch (IOException ex)
		{
			minimumDurationLabel.setText("");
			showError("Cannot read the scheduling file", ex);
		}
		catch (IllegalStateException ex)
		{
			minimumDurationLabel.setText("");
			showError("Cannot compute the minimum duration", ex);
		}
	}

	private void showError(String title, Exception ex)
	{
		JOptionPane.showMessageDialog(this, ex.getMessage(), title, JOptionPane.ERROR_MESSAGE);
	}

	@SuppressWarnings("unchecked")
	private void initComponents()
	{
		fileChooser = new javax.swing.JFileChooser();
		mainTabbedPane = new javax.swing.JTabbedPane();
		shortestPathTab = new javax.swing.JPanel();
		shortestPathPanel = new javax.swing.JPanel();
		nodesPanel = new javax.swing.JPanel();
		nodesLabel = new javax.swing.JLabel();
		arcsPanel = new javax.swing.JPanel();
		arcsLabel = new javax.swing.JLabel();
		edgeListScrollPane = new javax.swing.JScrollPane();
		edgeListTable = new javax.swing.JTable();
		edgeListLabel = new javax.swing.JLabel();
		originVertexLabel = new javax.swing.JLabel();
		nodesComboBox = new javax.swing.JComboBox<String>();
		runBellmanButton = new javax.swing.JButton();
		runDijkstraButton = new javax.swing.JButton();
		shortestPathsLabel = new javax.swing.JLabel();
		minimalCostsScrollPane = new javax.swing.JScrollPane();
		minimalCostsTable = new javax.swing.JTable();
		chooseInstanceFileButton = new javax.swing.JButton();
		projectSchedulingTab = new javax.swing.JPanel();
		chooseSchedulingFileButton = new javax.swing.JButton();
		minimumDurationLabel = new javax.swing.JLabel();
		headerPanel = new javax.swing.JPanel();
		titlePanel = new javax.swing.JPanel();
		projectTitleLabel = new javax.swing.JLabel();
		authorsPanel = new javax.swing.JPanel();
		authorsLabel = new javax.swing.JLabel();

		setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
		setTitle("Arcadia");
		setResizable(false);

		shortestPathPanel.setBorder(javax.swing.BorderFactory.createEtchedBorder());

		nodesPanel.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Number of nodes", javax.swing.border.TitledBorder.CENTER, javax.swing.border.TitledBorder.DEFAULT_POSITION));

		nodesLabel.setFont(new java.awt.Font("Tahoma", 1, 12));
		nodesLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
		nodesLabel.setText("0");

		javax.swing.GroupLayout nodesPanelLayout = new javax.swing.GroupLayout(nodesPanel);
		nodesPanel.setLayout(nodesPanelLayout);
		nodesPanelLayout.setHorizontalGroup(
			nodesPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
			.addGroup(nodesPanelLayout.createSequentialGroup()
				.addContainerGap()
				.addComponent(nodesLabel, javax.swing.GroupLayout.DEFAULT_SIZE, 106, Short.MAX_VALUE)
				.addContainerGap())
		);
		nodesPanelLayout.setVerticalGroup(
			nodesPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
			.addGroup(nodesPanelLayout.createSequentialGroup()
				.addComponent(nodesLabel)
				.addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
		);

		arcsPanel.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Number of arcs", javax.swing.border.TitledBorder.CENTER, javax.swing.border.TitledBorder.DEFAULT_POSITION));
		arcsPanel.setPreferredSize(new java.awt.Dimension(138, 53));

		arcsLabel.setFont(new java.awt.Font("Tahoma", 1, 12));
		arcsLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
		arcsLabel.setText("0");

		javax.swing.GroupLayout arcsPanelLayout = new javax.swing.GroupLayout(arcsPanel);
		arcsPanel.setLayout(arcsPanelLayout);
		arcsPanelLayout.setHorizontalGroup(
			arcsPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
			.addGroup(javax.swing.GroupLayout.Alignment.TRAILING, arcsPanelLayout.createSequentialGroup()
				.addContainerGap()
				.addComponent(arcsLabel, javax.swing.GroupLayout.DEFAULT_SIZE, 104, Short.MAX_VALUE)
				.addContainerGap())
		);
		arcsPanelLayout.setVerticalGroup(
			arcsPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
			.addGroup(arcsPanelLayout.createSequentialGroup()
				.addComponent(arcsLabel)
				.addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
		);

		edgeListTable.setModel(new javax.swing.table.DefaultTableModel(
			new Object [][] {

			},
			new String [] {
				"Origin", "Destination", "Cost"
			}
		) {
			Class<?>[] types = new Class<?>[] {
				java.lang.Integer.class, java.lang.Integer.class, java.lang.Integer.class
			};

			@Override
			public Class<?> getColumnClass(int columnIndex)
			{
				return types[columnIndex];
			}
		});
		edgeListTable.getTableHeader().setReorderingAllowed(false);
		edgeListScrollPane.setViewportView(edgeListTable);

		edgeListLabel.setFont(new java.awt.Font("Tahoma", 1, 11));
		edgeListLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
		edgeListLabel.setText("Edge list");

		originVertexLabel.setText("Origin vertex: ");

		runBellmanButton.setText("Run Bellman-Ford algorithm");
		runBellmanButton.addActionListener(new java.awt.event.ActionListener()
		{
			public void actionPerformed(java.awt.event.ActionEvent evt)
			{
				runBellmanButtonActionPerformed(evt);
			}
		});

		runDijkstraButton.setText("Run Dijkstra algorithm");
		runDijkstraButton.addActionListener(new java.awt.event.ActionListener()
		{
			public void actionPerformed(java.awt.event.ActionEvent evt)
			{
				runDijkstraButtonActionPerformed(evt);
			}
		});

		shortestPathsLabel.setFont(new java.awt.Font("Tahoma", 1, 11));
		shortestPathsLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
		shortestPathsLabel.setText("Shortest paths");

		minimalCostsTable.setModel(new javax.swing.table.DefaultTableModel(
			new Object [][] {

			},
			new String [] {
				"Origin", "Destination", "Minimum cost"
			}
		) {
			Class<?>[] types = new Class<?>[] {
				java.lang.Integer.class, java.lang.Integer.class, java.lang.Integer.class
			};

			@Override
			public Class<?> getColumnClass(int columnIndex)
			{
				return types[columnIndex];
			}
		});
		minimalCostsTable.getTableHeader().setReorderingAllowed(false);
		minimalCostsScrollPane.setViewportView(minimalCostsTable);

		javax.swing.GroupLayout shortestPathPanelLayout = new javax.swing.GroupLayout(shortestPathPanel);
		shortestPathPanel.setLayout(shortestPathPanelLayout);
		shortestPathPanelLayout.setHorizontalGroup(
			shortestPathPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
			.addGroup(shortestPathPanelLayout.createSequentialGroup()
				.addContainerGap()
				.addGroup(shortestPathPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
					.addComponent(edgeListLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 269, javax.swing.GroupLayout.PREFERRED_SIZE)
					.addGroup(shortestPathPanelLayout.createSequentialGroup()
						.addGroup(shortestPathPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
							.addGroup(javax.swing.GroupLayout.Alignment.LEADING, shortestPathPanelLayout.createSequentialGroup()
								.addComponent(nodesPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
								.addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
								.addComponent(arcsPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
							.addComponent(edgeListScrollPane, javax.swing.GroupLayout.Alignment.LEADING, 0, 0, Short.MAX_VALUE))
						.addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
						.addGroup(shortestPathPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
							.addComponent(shortestPathsLabel, javax.swing.GroupLayout.DEFAULT_SIZE, 329, Short.MAX_VALUE)
							.addComponent(runBellmanButton, javax.swing.GroupLayout.DEFAULT_SIZE, 329, Short.MAX_VALUE)
							.addGroup(shortestPathPanelLayout.createSequentialGroup()
								.addComponent(originVertexLabel)
								.addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
								.addComponent(nodesComboBox, 0, 202, Short.MAX_VALUE))
							.addComponent(runDijkstraButton, javax.swing.GroupLayout.DEFAULT_SIZE, 329, Short.MAX_VALUE)
							.addComponent(minimalCostsScrollPane, javax.swing.GroupLayout.DEFAULT_SIZE, 329, Short.MAX_VALUE))))
				.addContainerGap())
		);
		shortestPathPanelLayout.setVerticalGroup(
			shortestPathPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
			.addGroup(shortestPathPanelLayout.createSequentialGroup()
				.addContainerGap()
				.addGroup(shortestPathPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
					.addComponent(nodesPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
					.addComponent(arcsPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
					.addGroup(shortestPathPanelLayout.createSequentialGroup()
						.addGroup(shortestPathPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
							.addComponent(originVertexLabel)
							.addComponent(nodesComboBox, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
						.addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
						.addComponent(runBellmanButton)))
				.addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
				.addGroup(shortestPathPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
					.addComponent(edgeListLabel)
					.addComponent(runDijkstraButton))
				.addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
				.addGroup(shortestPathPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
					.addGroup(shortestPathPanelLayout.createSequentialGroup()
						.addComponent(shortestPathsLabel)
						.addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
						.addComponent(minimalCostsScrollPane, javax.swing.GroupLayout.DEFAULT_SIZE, 77, Short.MAX_VALUE))
					.addComponent(edgeListScrollPane, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 99, Short.MAX_VALUE))
				.addGap(51, 51, 51))
		);

		chooseInstanceFileButton.setText("Choose an instance file");
		chooseInstanceFileButton.addActionListener(new java.awt.event.ActionListener()
		{
			public void actionPerformed(java.awt.event.ActionEvent evt)
			{
				chooseInstanceFileButtonActionPerformed(evt);
			}
		});

		javax.swing.GroupLayout shortestPathTabLayout = new javax.swing.GroupLayout(shortestPathTab);
		shortestPathTab.setLayout(shortestPathTabLayout);
		shortestPathTabLayout.setHorizontalGroup(
			shortestPathTabLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
			.addGroup(shortestPathTabLayout.createSequentialGroup()
				.addContainerGap()
				.addGroup(shortestPathTabLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
					.addComponent(shortestPathPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
					.addComponent(chooseInstanceFileButton))
				.addContainerGap())
		);
		shortestPathTabLayout.setVerticalGroup(
			shortestPathTabLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
			.addGroup(shortestPathTabLayout.createSequentialGroup()
				.addContainerGap()
				.addComponent(chooseInstanceFileButton)
				.addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
				.addComponent(shortestPathPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
				.addContainerGap())
		);

		mainTabbedPane.addTab("Shortest Path", shortestPathTab);

		chooseSchedulingFileButton.setText("Choose an instance file");
		chooseSchedulingFileButton.addActionListener(new java.awt.event.ActionListener()
		{
			public void actionPerformed(java.awt.event.ActionEvent evt)
			{
				chooseSchedulingFileButtonActionPerformed(evt);
			}
		});

		minimumDurationLabel.setFont(new java.awt.Font("Lucida Grande", 1, 13));
		minimumDurationLabel.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);

		javax.swing.GroupLayout projectSchedulingTabLayout = new javax.swing.GroupLayout(projectSchedulingTab);
		projectSchedulingTab.setLayout(projectSchedulingTabLayout);
		projectSchedulingTabLayout.setHorizontalGroup(
			projectSchedulingTabLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
			.addGroup(projectSchedulingTabLayout.createSequentialGroup()
				.addContainerGap()
				.addGroup(projectSchedulingTabLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
					.addComponent(minimumDurationLabel, javax.swing.GroupLayout.DEFAULT_SIZE, 661, Short.MAX_VALUE)
					.addComponent(chooseSchedulingFileButton))
				.addContainerGap())
		);
		projectSchedulingTabLayout.setVerticalGroup(
			projectSchedulingTabLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
			.addGroup(projectSchedulingTabLayout.createSequentialGroup()
				.addContainerGap()
				.addComponent(chooseSchedulingFileButton)
				.addGap(11, 11, 11)
				.addComponent(minimumDurationLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 14, javax.swing.GroupLayout.PREFERRED_SIZE)
				.addContainerGap(279, Short.MAX_VALUE))
		);

		mainTabbedPane.addTab("Project Scheduling", projectSchedulingTab);

		headerPanel.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(102, 102, 102), 1, true));

		titlePanel.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(102, 102, 102), 1, true));

		projectTitleLabel.setFont(new java.awt.Font("Calibri", 1, 24));
		projectTitleLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
		projectTitleLabel.setText("Arcadia");

		javax.swing.GroupLayout titlePanelLayout = new javax.swing.GroupLayout(titlePanel);
		titlePanel.setLayout(titlePanelLayout);
		titlePanelLayout.setHorizontalGroup(
			titlePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
			.addGroup(titlePanelLayout.createSequentialGroup()
				.addContainerGap()
				.addComponent(projectTitleLabel, javax.swing.GroupLayout.DEFAULT_SIZE, 182, Short.MAX_VALUE)
				.addContainerGap())
		);
		titlePanelLayout.setVerticalGroup(
			titlePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
			.addGroup(titlePanelLayout.createSequentialGroup()
				.addContainerGap()
				.addComponent(projectTitleLabel, javax.swing.GroupLayout.DEFAULT_SIZE, 53, Short.MAX_VALUE)
				.addContainerGap())
		);

		authorsPanel.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(102, 102, 102), 1, true));

		authorsLabel.setText("<html><ul><li>HALOUI Amine</li><li>JALOUZET Jeremie</li><li>XU Jiahuan</li></ul></html>");

		javax.swing.GroupLayout authorsPanelLayout = new javax.swing.GroupLayout(authorsPanel);
		authorsPanel.setLayout(authorsPanelLayout);
		authorsPanelLayout.setHorizontalGroup(
			authorsPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
			.addGroup(authorsPanelLayout.createSequentialGroup()
				.addContainerGap()
				.addComponent(authorsLabel, javax.swing.GroupLayout.DEFAULT_SIZE, 414, Short.MAX_VALUE)
				.addContainerGap())
		);
		authorsPanelLayout.setVerticalGroup(
			authorsPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
			.addGroup(javax.swing.GroupLayout.Alignment.TRAILING, authorsPanelLayout.createSequentialGroup()
				.addContainerGap(22, Short.MAX_VALUE)
				.addComponent(authorsLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE)
				.addContainerGap())
		);

		javax.swing.GroupLayout headerPanelLayout = new javax.swing.GroupLayout(headerPanel);
		headerPanel.setLayout(headerPanelLayout);
		headerPanelLayout.setHorizontalGroup(
			headerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
			.addGroup(headerPanelLayout.createSequentialGroup()
				.addContainerGap()
				.addComponent(titlePanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
				.addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
				.addComponent(authorsPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
				.addContainerGap())
		);
		headerPanelLayout.setVerticalGroup(
			headerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
			.addGroup(headerPanelLayout.createSequentialGroup()
				.addContainerGap()
				.addGroup(headerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
					.addComponent(titlePanel, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
					.addComponent(authorsPanel, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
				.addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
		);

		javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
		getContentPane().setLayout(layout);
		layout.setHorizontalGroup(
			layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
			.addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
				.addContainerGap()
				.addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
					.addComponent(mainTabbedPane, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 722, Short.MAX_VALUE)
					.addComponent(headerPanel, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
				.addContainerGap())
		);
		layout.setVerticalGroup(
			layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
			.addGroup(layout.createSequentialGroup()
				.addContainerGap()
				.addComponent(headerPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
				.addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
				.addComponent(mainTabbedPane, javax.swing.GroupLayout.DEFAULT_SIZE, 396, Short.MAX_VALUE)
				.addContainerGap())
		);

		java.awt.Dimension screenSize = java.awt.Toolkit.getDefaultToolkit().getScreenSize();
		setBounds((screenSize.width - 762) / 2, (screenSize.height - 585) / 2, 762, 585);
	}

	private void chooseInstanceFileButtonActionPerformed(java.awt.event.ActionEvent evt)
	{
		chooseInstanceFile();
	}

	private void runBellmanButtonActionPerformed(java.awt.event.ActionEvent evt)
	{
		runShortestPathAlgorithm(true);
	}

	private void runDijkstraButtonActionPerformed(java.awt.event.ActionEvent evt)
	{
		runShortestPathAlgorithm(false);
	}

	private void chooseSchedulingFileButtonActionPerformed(java.awt.event.ActionEvent evt)
	{
		computeMinimumDuration();
	}

	public static void main(String[] args)
	{
		try
		{
			UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
		}
		catch (Exception ex)
		{
			Logger.getLogger(MainWindow.class.getName()).log(Level.SEVERE, null, ex);
		}

		java.awt.EventQueue.invokeLater(new Runnable()
		{
			@Override
			public void run()
			{
				new MainWindow().setVisible(true);
			}
		});
	}

	private javax.swing.JPanel arcsPanel;
	private javax.swing.JLabel arcsLabel;
	private javax.swing.JLabel authorsLabel;
	private javax.swing.JPanel authorsPanel;
	private javax.swing.JButton chooseInstanceFileButton;
	private javax.swing.JButton chooseSchedulingFileButton;
	private javax.swing.JTable edgeListTable;
	private javax.swing.JLabel edgeListLabel;
	private javax.swing.JScrollPane edgeListScrollPane;
	private javax.swing.JFileChooser fileChooser;
	private javax.swing.JPanel headerPanel;
	private javax.swing.JTabbedPane mainTabbedPane;
	private javax.swing.JScrollPane minimalCostsScrollPane;
	private javax.swing.JTable minimalCostsTable;
	private javax.swing.JLabel minimumDurationLabel;
	private javax.swing.JComboBox<String> nodesComboBox;
	private javax.swing.JLabel nodesLabel;
	private javax.swing.JPanel nodesPanel;
	private javax.swing.JLabel originVertexLabel;
	private javax.swing.JPanel projectSchedulingTab;
	private javax.swing.JLabel projectTitleLabel;
	private javax.swing.JButton runBellmanButton;
	private javax.swing.JButton runDijkstraButton;
	private javax.swing.JLabel shortestPathsLabel;
	private javax.swing.JPanel shortestPathPanel;
	private javax.swing.JPanel shortestPathTab;
	private javax.swing.JPanel titlePanel;
}
