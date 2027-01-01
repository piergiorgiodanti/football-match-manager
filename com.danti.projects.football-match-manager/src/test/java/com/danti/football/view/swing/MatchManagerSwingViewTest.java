package com.danti.football.view.swing;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

import java.util.Arrays;

import javax.swing.DefaultListModel;

import org.assertj.swing.annotation.GUITest;
import org.assertj.swing.core.matcher.JButtonMatcher;
import org.assertj.swing.core.matcher.JLabelMatcher;
import org.assertj.swing.edt.GuiActionRunner;
import org.assertj.swing.fixture.FrameFixture;
import org.assertj.swing.fixture.JButtonFixture;
import org.assertj.swing.fixture.JComboBoxFixture;
import org.assertj.swing.fixture.JTextComponentFixture;
import org.assertj.swing.junit.runner.GUITestRunner;
import org.assertj.swing.junit.testcase.AssertJSwingJUnitTestCase;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.danti.football.controller.MatchController;
import com.danti.football.controller.TeamController;
import com.danti.football.model.Match;
import com.danti.football.model.Team;

@RunWith(GUITestRunner.class)
public class MatchManagerSwingViewTest extends AssertJSwingJUnitTestCase {

	private MatchManagerSwingView managerSwingView;

	private FrameFixture window;

	@Mock
	private TeamController teamController;

	@Mock
	private MatchController matchController;

	private AutoCloseable closeable;

	private static final String HOME_TEAM_ID = "1";

	private static final String AWAY_TEAM_ID = "2";

	@Override
	protected void onSetUp() throws Exception {
		closeable = MockitoAnnotations.openMocks(this);
		GuiActionRunner.execute(() -> {
			managerSwingView = new MatchManagerSwingView();
			managerSwingView.setTeamController(teamController);
			managerSwingView.setMatchController(matchController);
			return managerSwingView;
		});
		window = new FrameFixture(robot(), managerSwingView);
		window.show();
	}

	@Override
	protected void onTearDown() throws Exception {
		closeable.close();
	}

	@Test @GUITest
	public void testControlsInitialStates() {
		window.label(JLabelMatcher.withText("Team id"));
		window.textBox("teamIdTextBox").requireEnabled();
		window.label(JLabelMatcher.withText("Team name"));
		window.textBox("teamNameTextBox").requireEnabled();
		window.button(JButtonMatcher.withText("Add team")).requireDisabled();
		window.label(JLabelMatcher.withText("Home team"));
		window.comboBox("homeTeamComboBox").requireEnabled();
		window.label(JLabelMatcher.withText("Home score"));
		window.textBox("homeScoreTextBox").requireEnabled();
		window.label(JLabelMatcher.withText("Away team"));
		window.comboBox("awayTeamComboBox").requireEnabled();
		window.label(JLabelMatcher.withText("Away score"));
		window.textBox("awayScoreTextBox").requireEnabled();
		window.label(JLabelMatcher.withText("Match id"));
		window.textBox("matchIdTextBox").requireEnabled();
		window.button(JButtonMatcher.withText("Add match")).requireDisabled();
		window.list("matchList");
		window.button(JButtonMatcher.withText("Delete selected")).requireDisabled();
		window.label("errorMessageLabel").requireText(" ");
	}

	@Test @GUITest
	public void testWhenTeamIdAndNameAreNonEmptyThenAddTeamButtonShouldBeEnabled() {
		window.textBox("teamIdTextBox").enterText("1");
		window.textBox("teamNameTextBox").enterText("team");
		window.button(JButtonMatcher.withText("Add team")).requireEnabled();
	}

	@Test @GUITest
	public void testWhenEitherTeamIdOrNameAreBlankThenAddTeamButtonShouldBeDisabled() {
		JTextComponentFixture idTextBox = window.textBox("teamIdTextBox");
		JTextComponentFixture nameTextBox = window.textBox("teamNameTextBox");

		idTextBox.enterText("1");
		nameTextBox.enterText(" ");
		window.button(JButtonMatcher.withText("Add team")).requireDisabled();

		idTextBox.setText("");
		nameTextBox.setText("");

		idTextBox.enterText(" ");
		nameTextBox.enterText("team");
		window.button(JButtonMatcher.withText("Add team")).requireDisabled();
	}

	@Test @GUITest
	public void testWhenAllMatchFieldsAreNonEmptyThenAddMatchButtonShouldBeEnabled() {
		GuiActionRunner.execute(() -> {
			managerSwingView.getHomeTeamComboModel().addElement(new Team("1", "a team"));
			managerSwingView.getAwayTeamComboModel().addElement(new Team("2", "another team"));
		});
		window.comboBox("homeTeamComboBox").selectItem(0);
		window.comboBox("awayTeamComboBox").selectItem(0);
		window.textBox("homeScoreTextBox").enterText("1");
		window.textBox("awayScoreTextBox").enterText("2");
		window.textBox("matchIdTextBox").enterText("1");
		window.button(JButtonMatcher.withText("Add match")).requireEnabled();
	}

	@Test @GUITest
	public void testWhenEitherTeamIsNotSelectedThenAddMatchButtonShouldBeDisabled() {
		GuiActionRunner.execute(() -> {
			managerSwingView.getHomeTeamComboModel().addElement(new Team("1", "a team"));
			managerSwingView.getAwayTeamComboModel().addElement(new Team("2", "another team"));
		});

		JComboBoxFixture homeTeamCombo = window.comboBox("homeTeamComboBox");
		JComboBoxFixture awayTeamCombo = window.comboBox("awayTeamComboBox");

		window.textBox("homeScoreTextBox").enterText("1");
		window.textBox("awayScoreTextBox").enterText("2");
		window.textBox("matchIdTextBox").enterText("1");

		homeTeamCombo.clearSelection();
		awayTeamCombo.selectItem(0);
		window.button(JButtonMatcher.withText("Add match")).requireDisabled();

		homeTeamCombo.selectItem(0);
		awayTeamCombo.clearSelection();
		window.button(JButtonMatcher.withText("Add match")).requireDisabled();
	}

	@Test @GUITest
	public void testWhenAnyMatchTextFieldIsBlankThenAddMatchButtonShouldBeDisabled() {
		GuiActionRunner.execute(() -> {
			managerSwingView.getHomeTeamComboModel().addElement(new Team("1", "a team"));
			managerSwingView.getAwayTeamComboModel().addElement(new Team("2", "another team"));
		});

		window.comboBox("homeTeamComboBox").selectItem(0);
		window.comboBox("awayTeamComboBox").selectItem(0);

		JTextComponentFixture homeScoreTextBox = window.textBox("homeScoreTextBox");
		JTextComponentFixture awayScoreTextBox = window.textBox("awayScoreTextBox");
		JTextComponentFixture matchIdTextBox = window.textBox("matchIdTextBox");

		homeScoreTextBox.enterText(" ");
		awayScoreTextBox.enterText("2");
		matchIdTextBox.enterText("1");
		window.button(JButtonMatcher.withText("Add match")).requireDisabled();

		homeScoreTextBox.setText("");
		awayScoreTextBox.setText("");
		matchIdTextBox.setText("");

		homeScoreTextBox.enterText("1");
		awayScoreTextBox.enterText(" ");
		matchIdTextBox.enterText("1");
		window.button(JButtonMatcher.withText("Add match")).requireDisabled();

		homeScoreTextBox.setText("");
		awayScoreTextBox.setText("");
		matchIdTextBox.setText("");

		homeScoreTextBox.enterText("1");
		awayScoreTextBox.enterText("2");
		matchIdTextBox.enterText(" ");
		window.button(JButtonMatcher.withText("Add match")).requireDisabled();
	}

	@Test @GUITest
	public void testDeleteButtonShouldBeEnabledOnlyWhenAMatchIsSelected() {
		GuiActionRunner.execute(() ->
			managerSwingView.getListMatchesModel()
			.addElement(new Match("1", HOME_TEAM_ID, AWAY_TEAM_ID, 1, 0)));
		window.list("matchList").selectItem(0);
		JButtonFixture deleteButton = window.button(JButtonMatcher.withText("Delete selected"));
		deleteButton.requireEnabled();
		window.list("matchList").clearSelection();
		deleteButton.requireDisabled();
	}

	@Test @GUITest
	public void testShowAllTeamsShouldAddTeamDescriptionsToTheComboBoxes() {
		Team team1 = new Team("1", "a team");
		Team team2 = new Team("2", "another team");
		GuiActionRunner.execute(() ->
			managerSwingView.showAllTeams(Arrays.asList(team1, team2)));
		assertThat(window.comboBox("homeTeamComboBox").contents())
			.containsExactly(team1.toString(), team2.toString());
		assertThat(window.comboBox("awayTeamComboBox").contents())
			.containsExactly(team1.toString(), team2.toString());
	}

	@Test @GUITest
	public void testShowTeamErrorShouldShowTheMessageInTheErrorLabel() {
		Team team = new Team("1", "team");
		GuiActionRunner.execute(() ->
			managerSwingView.showTeamError("error message", team));
		window.label("errorMessageLabel")
			.requireText("error message: " + team);
	}

	@Test @GUITest
	public void testTeamAddedShouldAddTheTeamToTheComboBoxesAndResetTheErrorLabel() {
		Team team = new Team("1", "team");
		GuiActionRunner.execute(() ->
			managerSwingView.teamAdded(new Team("1", "team")));
		assertThat(window.comboBox("homeTeamComboBox").contents())
			.containsExactly(team.toString());
		assertThat(window.comboBox("awayTeamComboBox").contents())
			.containsExactly(team.toString());
		window.label("errorMessageLabel").requireText(" ");
	}

	@Test @GUITest
	public void testShowAllMatchesShouldAddMatchDescriptionsToTheList() {
		Match match1 = new Match("1", HOME_TEAM_ID, AWAY_TEAM_ID, 2, 1);
		Match match2 = new Match("2", HOME_TEAM_ID, AWAY_TEAM_ID, 2, 1);
		GuiActionRunner.execute(() ->
			managerSwingView.showAllMatches(Arrays.asList(match1, match2)));
		assertThat(window.list("matchList").contents())
			.containsExactly(match1.toString(), match2.toString());
	}

	@Test @GUITest
	public void testShowMatchErrorShouldShowTheMessageInTheErrorLabel() {
		Match match = new Match("1", HOME_TEAM_ID, AWAY_TEAM_ID, 2, 1);
		GuiActionRunner.execute(() ->
			managerSwingView.showMatchError("error message", match));
		window.label("errorMessageLabel")
			.requireText("error message: " + match);
	}

	@Test @GUITest
	public void testMatchAddedShouldAddTheMatchToTheListAndResetTheErrorLabel() {
		Match match = new Match("1", HOME_TEAM_ID, AWAY_TEAM_ID, 2, 1);
		GuiActionRunner.execute(() ->
			managerSwingView.matchAdded(new Match("1", HOME_TEAM_ID, AWAY_TEAM_ID, 2, 1)));
		assertThat(window.list("matchList").contents())
			.containsExactly(match.toString());
		window.label("errorMessageLabel").requireText(" ");
	}

	@Test @GUITest
	public void testMatchRemovedShouldRemoveTheMatchFromTheListAndResetTheErrorLabel() {
		Match match1 = new Match("1", HOME_TEAM_ID, AWAY_TEAM_ID, 2, 1);
		Match match2 = new Match("2", HOME_TEAM_ID, AWAY_TEAM_ID, 2, 1);
		GuiActionRunner.execute(
			() -> {
				DefaultListModel<Match> listMatchesModel =
						managerSwingView.getListMatchesModel();
				listMatchesModel.addElement(match1);
				listMatchesModel.addElement(match2);
			}
		);
		GuiActionRunner.execute(() ->
			managerSwingView.matchRemoved(new Match("1", HOME_TEAM_ID, AWAY_TEAM_ID, 2, 1))
		);
		String[] listContents = window.list("matchList").contents();
		assertThat(listContents).containsExactly(match2.toString());
		window.label("errorMessageLabel").requireText(" ");
	}

	@Test @GUITest
	public void testAddTeamButtonShouldDelegateToTeamControllerNewTeam() {
		window.textBox("teamIdTextBox").enterText("1");
		window.textBox("teamNameTextBox").enterText("team");
		window.button(JButtonMatcher.withText("Add team")).click();
		verify(teamController).newTeam(new Team("1", "team"));
	}

	@Test @GUITest
	public void testAddMatchButtonShouldDelegateToMatchControllerNewMatch() {
		GuiActionRunner.execute(() -> {
			managerSwingView.getHomeTeamComboModel().addElement(new Team("1", "a team"));
			managerSwingView.getAwayTeamComboModel().addElement(new Team("2", "another team"));
		});
		window.comboBox("homeTeamComboBox").selectItem(0);
		window.comboBox("awayTeamComboBox").selectItem(0);
		window.textBox("homeScoreTextBox").enterText("2");
		window.textBox("awayScoreTextBox").enterText("1");
		window.textBox("matchIdTextBox").enterText("1");
		window.button(JButtonMatcher.withText("Add match")).click();
		verify(matchController)
			.newMatch(new Match("1", HOME_TEAM_ID, AWAY_TEAM_ID, 2, 1));
	}

	@Test @GUITest
	public void testDeleteButtonShouldDelegateToMatchControllerDeleteMatch() {
		Match match1 = new Match("1", HOME_TEAM_ID, AWAY_TEAM_ID, 2, 1);
		Match match2 = new Match("2", HOME_TEAM_ID, AWAY_TEAM_ID, 2, 1);
		GuiActionRunner.execute(
			() -> {
				DefaultListModel<Match> listMatchesModel =
						managerSwingView.getListMatchesModel();
				listMatchesModel.addElement(match1);
				listMatchesModel.addElement(match2);
			}
		);
		window.list("matchList").selectItem(1);
		window.button(JButtonMatcher.withText("Delete selected")).click();
		verify(matchController).deleteMatch(match2);
	}

}
