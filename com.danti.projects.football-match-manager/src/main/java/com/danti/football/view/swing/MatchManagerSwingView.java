package com.danti.football.view.swing;

import java.awt.Color;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.List;

import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.WindowConstants;
import javax.swing.border.EmptyBorder;

import com.danti.football.controller.MatchController;
import com.danti.football.controller.TeamController;
import com.danti.football.model.Match;
import com.danti.football.model.Team;
import com.danti.football.view.MatchManagerView;

public class MatchManagerSwingView extends JFrame implements MatchManagerView {

	private static final long serialVersionUID = 1L;

	private final JPanel contentPane;
	private final JTextField txtTeamId;
	private final JTextField txtTeamName;
	private final JButton btnAddTeam;
	private final JLabel lblHomeTeam;
	private final JComboBox<Team> comboBoxHomeTeam;
	private final JLabel lblHomeScore;
	private final JTextField txtHomeScore;
	private final JLabel lblAwayTeam;
	private final JComboBox<Team> comboBoxAwayTeam;
	private final JLabel lblAwayScore;
	private final JTextField txtAwayScore;
	private final JList<Match> listMatches;
	private final JLabel lblMatchId;
	private final JTextField txtMatchId;
	private final JButton btnAddMatch;
	private final JLabel lblErrorMessage;
	private final DefaultComboBoxModel<Team> homeTeamComboModel;
	private final DefaultComboBoxModel<Team> awayTeamComboModel;
	private final DefaultListModel<Match> listMatchesModel;
	private final JScrollPane scrollPane;
	private final JButton btnDeleteSelected;

	private transient TeamController teamController;
	private transient MatchController matchController;

	public void setTeamController(TeamController teamController) {
		this.teamController = teamController;
	}

	public void setMatchController(MatchController matchController) {
		this.matchController = matchController;
	}

	DefaultComboBoxModel<Team> getHomeTeamComboModel() {
		return homeTeamComboModel;
	}

	DefaultComboBoxModel<Team> getAwayTeamComboModel() {
		return awayTeamComboModel;
	}

	DefaultListModel<Match> getListMatchesModel() {
		return listMatchesModel;
	}

	/**
	 * Create the frame.
	 */
	public MatchManagerSwingView() {
		setTitle("Football Match Manager View");
		setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
		setBounds(100, 100, 450, 300);
		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		setContentPane(contentPane);
		GridBagLayout gbl_contentPane = new GridBagLayout();
		gbl_contentPane.columnWidths = new int[] { 0, 0, 0, 0, 0 };
		gbl_contentPane.rowHeights = new int[] { 0, 0, 0, 0, 0, 0, 71, 0, 0 };
		gbl_contentPane.columnWeights = new double[] { 0.0, 1.0, 0.0, 1.0, Double.MIN_VALUE };
		gbl_contentPane.rowWeights = new double[] { 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 1.0, 0.0, Double.MIN_VALUE };
		contentPane.setLayout(gbl_contentPane);

		JLabel lblNewLabel = new JLabel("Team id");
		GridBagConstraints gbc_lblNewLabel = new GridBagConstraints();
		gbc_lblNewLabel.insets = new Insets(0, 0, 5, 5);
		gbc_lblNewLabel.anchor = GridBagConstraints.EAST;
		gbc_lblNewLabel.gridx = 0;
		gbc_lblNewLabel.gridy = 0;
		contentPane.add(lblNewLabel, gbc_lblNewLabel);

		txtTeamId = new JTextField();
		KeyAdapter btnAddTeamEnabler = new KeyAdapter() {
			@Override
			public void keyReleased(KeyEvent e) {
				btnAddTeam.setEnabled(
						!txtTeamId.getText().trim().isEmpty() &&
						!txtTeamName.getText().trim().isEmpty());
			}
		};
		txtTeamId.addKeyListener(btnAddTeamEnabler);
		txtTeamId.setName("teamIdTextBox");
		GridBagConstraints gbc_textField = new GridBagConstraints();
		gbc_textField.gridwidth = 3;
		gbc_textField.insets = new Insets(0, 0, 5, 0);
		gbc_textField.fill = GridBagConstraints.HORIZONTAL;
		gbc_textField.gridx = 1;
		gbc_textField.gridy = 0;
		contentPane.add(txtTeamId, gbc_textField);
		txtTeamId.setColumns(10);

		JLabel lblTeamName = new JLabel("Team name");
		GridBagConstraints gbc_lblTeamName = new GridBagConstraints();
		gbc_lblTeamName.anchor = GridBagConstraints.EAST;
		gbc_lblTeamName.insets = new Insets(0, 0, 5, 5);
		gbc_lblTeamName.gridx = 0;
		gbc_lblTeamName.gridy = 1;
		contentPane.add(lblTeamName, gbc_lblTeamName);

		txtTeamName = new JTextField();
		txtTeamName.addKeyListener(btnAddTeamEnabler);
		txtTeamName.setName("teamNameTextBox");
		GridBagConstraints gbc_textField_1 = new GridBagConstraints();
		gbc_textField_1.gridwidth = 3;
		gbc_textField_1.insets = new Insets(0, 0, 5, 0);
		gbc_textField_1.fill = GridBagConstraints.HORIZONTAL;
		gbc_textField_1.gridx = 1;
		gbc_textField_1.gridy = 1;
		contentPane.add(txtTeamName, gbc_textField_1);
		txtTeamName.setColumns(10);

		btnAddTeam = new JButton("Add team");
		btnAddTeam.setEnabled(false);
		btnAddTeam.addActionListener(e ->
			teamController.newTeam(new Team(txtTeamId.getText(), txtTeamName.getText())));
		GridBagConstraints gbc_btnNewButton = new GridBagConstraints();
		gbc_btnNewButton.insets = new Insets(0, 0, 5, 0);
		gbc_btnNewButton.gridwidth = 4;
		gbc_btnNewButton.gridx = 0;
		gbc_btnNewButton.gridy = 2;
		contentPane.add(btnAddTeam, gbc_btnNewButton);

		KeyAdapter btnAddMatchEnabler = new KeyAdapter() {
			@Override
			public void keyReleased(KeyEvent e) {
				updateAddMatchButtonState();
			}
		};

		lblHomeTeam = new JLabel("Home team");
		GridBagConstraints gbc_lblHomeTeam = new GridBagConstraints();
		gbc_lblHomeTeam.anchor = GridBagConstraints.EAST;
		gbc_lblHomeTeam.insets = new Insets(0, 0, 5, 5);
		gbc_lblHomeTeam.gridx = 0;
		gbc_lblHomeTeam.gridy = 3;
		contentPane.add(lblHomeTeam, gbc_lblHomeTeam);

		homeTeamComboModel = new DefaultComboBoxModel<>();
		comboBoxHomeTeam = new JComboBox<>(homeTeamComboModel);
		comboBoxHomeTeam.addActionListener(e -> updateAddMatchButtonState());
		comboBoxHomeTeam.setName("homeTeamComboBox");
		GridBagConstraints gbc_comboBox = new GridBagConstraints();
		gbc_comboBox.insets = new Insets(0, 0, 5, 5);
		gbc_comboBox.fill = GridBagConstraints.HORIZONTAL;
		gbc_comboBox.gridx = 1;
		gbc_comboBox.gridy = 3;
		contentPane.add(comboBoxHomeTeam, gbc_comboBox);

		lblAwayTeam = new JLabel("Away team");
		GridBagConstraints gbc_lblAwayTeam = new GridBagConstraints();
		gbc_lblAwayTeam.anchor = GridBagConstraints.EAST;
		gbc_lblAwayTeam.insets = new Insets(0, 0, 5, 5);
		gbc_lblAwayTeam.gridx = 2;
		gbc_lblAwayTeam.gridy = 3;
		contentPane.add(lblAwayTeam, gbc_lblAwayTeam);

		awayTeamComboModel = new DefaultComboBoxModel<>();
		comboBoxAwayTeam = new JComboBox<>(awayTeamComboModel);
		comboBoxAwayTeam.addActionListener(e -> updateAddMatchButtonState());
		comboBoxAwayTeam.setName("awayTeamComboBox");
		GridBagConstraints gbc_comboBox_1 = new GridBagConstraints();
		gbc_comboBox_1.insets = new Insets(0, 0, 5, 0);
		gbc_comboBox_1.fill = GridBagConstraints.HORIZONTAL;
		gbc_comboBox_1.gridx = 3;
		gbc_comboBox_1.gridy = 3;
		contentPane.add(comboBoxAwayTeam, gbc_comboBox_1);

		lblHomeScore = new JLabel("Home score");
		GridBagConstraints gbc_lblNewLabel_1 = new GridBagConstraints();
		gbc_lblNewLabel_1.anchor = GridBagConstraints.EAST;
		gbc_lblNewLabel_1.insets = new Insets(0, 0, 5, 5);
		gbc_lblNewLabel_1.gridx = 0;
		gbc_lblNewLabel_1.gridy = 4;
		contentPane.add(lblHomeScore, gbc_lblNewLabel_1);

		txtHomeScore = new JTextField();
		txtHomeScore.addKeyListener(btnAddMatchEnabler);
		txtHomeScore.setName("homeScoreTextBox");
		GridBagConstraints gbc_textField_2 = new GridBagConstraints();
		gbc_textField_2.fill = GridBagConstraints.HORIZONTAL;
		gbc_textField_2.insets = new Insets(0, 0, 5, 5);
		gbc_textField_2.gridx = 1;
		gbc_textField_2.gridy = 4;
		contentPane.add(txtHomeScore, gbc_textField_2);
		txtHomeScore.setColumns(10);

		lblAwayScore = new JLabel("Away score");
		GridBagConstraints gbc_lblAwayScore = new GridBagConstraints();
		gbc_lblAwayScore.anchor = GridBagConstraints.EAST;
		gbc_lblAwayScore.insets = new Insets(0, 0, 5, 5);
		gbc_lblAwayScore.gridx = 2;
		gbc_lblAwayScore.gridy = 4;
		contentPane.add(lblAwayScore, gbc_lblAwayScore);

		txtAwayScore = new JTextField();
		txtAwayScore.addKeyListener(btnAddMatchEnabler);
		txtAwayScore.setName("awayScoreTextBox");
		GridBagConstraints gbc_textField_3 = new GridBagConstraints();
		gbc_textField_3.fill = GridBagConstraints.HORIZONTAL;
		gbc_textField_3.insets = new Insets(0, 0, 5, 0);
		gbc_textField_3.gridx = 3;
		gbc_textField_3.gridy = 4;
		contentPane.add(txtAwayScore, gbc_textField_3);
		txtAwayScore.setColumns(10);

		lblMatchId = new JLabel("Match id");
		GridBagConstraints gbc_lblMatchId = new GridBagConstraints();
		gbc_lblMatchId.anchor = GridBagConstraints.EAST;
		gbc_lblMatchId.insets = new Insets(0, 0, 5, 5);
		gbc_lblMatchId.gridx = 0;
		gbc_lblMatchId.gridy = 5;
		contentPane.add(lblMatchId, gbc_lblMatchId);

		txtMatchId = new JTextField();
		txtMatchId.addKeyListener(btnAddMatchEnabler);
		txtMatchId.setName("matchIdTextBox");
		GridBagConstraints gbc_textField_4 = new GridBagConstraints();
		gbc_textField_4.insets = new Insets(0, 0, 5, 5);
		gbc_textField_4.fill = GridBagConstraints.HORIZONTAL;
		gbc_textField_4.gridx = 1;
		gbc_textField_4.gridy = 5;
		contentPane.add(txtMatchId, gbc_textField_4);
		txtMatchId.setColumns(10);

		btnAddMatch = new JButton("Add match");
		btnAddMatch.setEnabled(false);
		btnAddMatch.addActionListener(
				e -> matchController.newMatch(new Match(
						txtMatchId.getText(),
						comboBoxHomeTeam.getItemAt(comboBoxHomeTeam.getSelectedIndex()).getId(),
						comboBoxAwayTeam.getItemAt(comboBoxAwayTeam.getSelectedIndex()).getId(),
						Integer.parseInt(txtHomeScore.getText()),
						Integer.parseInt(txtAwayScore.getText()))));

		GridBagConstraints gbc_btnAddMatch = new GridBagConstraints();
		gbc_btnAddMatch.insets = new Insets(0, 0, 5, 0);
		gbc_btnAddMatch.gridx = 3;
		gbc_btnAddMatch.gridy = 5;
		contentPane.add(btnAddMatch, gbc_btnAddMatch);

		listMatchesModel = new DefaultListModel<>();

		scrollPane = new JScrollPane();
		GridBagConstraints gbc_scrollPane = new GridBagConstraints();
		gbc_scrollPane.fill = GridBagConstraints.BOTH;
		gbc_scrollPane.gridwidth = 2;
		gbc_scrollPane.insets = new Insets(0, 0, 5, 5);
		gbc_scrollPane.gridx = 1;
		gbc_scrollPane.gridy = 6;
		contentPane.add(scrollPane, gbc_scrollPane);
		listMatches = new JList<>(listMatchesModel);
		scrollPane.setViewportView(listMatches);
		listMatches.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		listMatches.setName("matchList");

		btnDeleteSelected = new JButton("Delete selected");
		btnDeleteSelected.setEnabled(false);
		btnDeleteSelected.addActionListener(e ->
			matchController.deleteMatch(listMatches.getSelectedValue()));
		GridBagConstraints gbc_btnDeleteSelected = new GridBagConstraints();
		gbc_btnDeleteSelected.insets = new Insets(0, 0, 5, 0);
		gbc_btnDeleteSelected.gridx = 3;
		gbc_btnDeleteSelected.gridy = 6;
		contentPane.add(btnDeleteSelected, gbc_btnDeleteSelected);

		listMatches.addListSelectionListener(e ->
		btnDeleteSelected.setEnabled(listMatches.getSelectedIndex() != -1));

		lblErrorMessage = new JLabel(" ");
		lblErrorMessage.setName("errorMessageLabel");
		lblErrorMessage.setForeground(Color.RED);
		GridBagConstraints gbc_label = new GridBagConstraints();
		gbc_label.gridwidth = 4;
		gbc_label.gridx = 0;
		gbc_label.gridy = 7;
		contentPane.add(lblErrorMessage, gbc_label);

	}

	private void updateAddMatchButtonState() {
		btnAddMatch.setEnabled(
				comboBoxHomeTeam.getSelectedIndex() != -1 &&
				comboBoxAwayTeam.getSelectedIndex() != -1 &&
				!txtMatchId.getText().trim().isEmpty() &&
				!txtHomeScore.getText().trim().isEmpty() &&
				!txtAwayScore.getText().trim().isEmpty());
	}

	@Override
	public void showAllTeams(List<Team> teams) {
		teams.forEach(homeTeamComboModel::addElement);
		teams.forEach(awayTeamComboModel::addElement);
	}

	@Override
	public void teamAdded(Team team) {
		homeTeamComboModel.addElement(team);
		awayTeamComboModel.addElement(team);
		resetErrorLabel();
	}

	private void resetErrorLabel() {
		lblErrorMessage.setText(" ");
	}

	@Override
	public void showTeamError(String message, Team team) {
		lblErrorMessage.setText(message + ": " + team);
	}

	@Override
	public void showAllMatches(List<Match> matches) {
		matches.forEach(listMatchesModel::addElement);
	}

	@Override
	public void matchAdded(Match match) {
		listMatchesModel.addElement(match);
		resetErrorLabel();
	}

	@Override
	public void matchRemoved(Match match) {
		listMatchesModel.removeElement(match);
		resetErrorLabel();
	}

	@Override
	public void showMatchError(String message, Match match) {
		lblErrorMessage.setText(message + ": " + match);
	}

}
